import com.github.javaparser.*;
import com.github.javaparser.ast.*;
import com.github.javaparser.ast.body.*;
import com.github.javaparser.ast.expr.*;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.github.javaparser.ast.type.ReferenceType;
import com.github.javaparser.ast.type.Type;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class GraphBuilder {
    public static int lineOf(Node ref) {
        int line;
        Optional<TokenRange> loc = ref.getTokenRange();
        if (loc.isEmpty()) {
            line = 0;
        } else {
            TokenRange r = loc.get();
            JavaToken pos = r.getBegin();
            Optional<Range> range = pos.getRange();

            if (range.isPresent()) {
                Range exactRange = range.get();
                Position exactPosition = exactRange.begin;
                line = exactPosition.line;
            } else {
                line = 0;
            }
        }
        return line;
    }

    public static DependencyKind kindOf(ClassOrInterfaceType r) {
        Optional<Node> parent= r.getParentNode();
        if(parent.isPresent()){
            Node p=parent.get();
            if(p instanceof Parameter){
                return DependencyKind.METHOD_PARAMETER;
            } else if (p instanceof ObjectCreationExpr) {
                return DependencyKind.OBJECT_CREATION;
            } else if (p instanceof MethodDeclaration) {
                MethodDeclaration m=(MethodDeclaration) p;
                if(m.getType()==r){
                    return DependencyKind.RETURN_TYPE;
                }
                for(ReferenceType t:m.getThrownExceptions()){
                    if(t==r){
                        return DependencyKind.THROWS;
                    }
                }
            }else if(p instanceof VariableDeclarator){
                Optional<Node> elder=p.getParentNode();
                if(elder.isPresent()){
                    Node e= elder.get();
                    if(e instanceof FieldDeclaration){
                        return DependencyKind.FIELD;
                    }
                    if(e instanceof VariableDeclarationExpr){
                        return DependencyKind.LOCAL_VARIABLE;
                    }
                }

            } else if (p instanceof EnumDeclaration || p instanceof RecordDeclaration){
                return DependencyKind.IMPLEMENTS;
            } else if (p instanceof ConstructorDeclaration){
                ConstructorDeclaration c=(ConstructorDeclaration)p;
                for(ReferenceType f:c.getThrownExceptions()){
                    if(f==r) {
                        return DependencyKind.THROWS;
                    }
                }
            } else if (p instanceof ClassOrInterfaceType){
                ClassOrInterfaceType outer=(ClassOrInterfaceType)p;
                Optional<NodeList<Type>> t=outer.getTypeArguments();
                if(t.isPresent()){
                    NodeList<Type> type=t.get();
                    for(Type y:type){
                        if(y==r){
                            return DependencyKind.GENERIC_ARGUMENT;
                        }
                    }
                }
            }
        }

        return DependencyKind.OTHER;
    }
    public AnalysisResult build(String path)throws IOException {
        ProjectScanner files = new ProjectScanner();
        //created object of javaparser class from JavaParser library which is used to parse java code and understand the code structure
        ParserConfiguration parse=new ParserConfiguration();
        parse.setLanguageLevel(ParserConfiguration.LanguageLevel.JAVA_17);
        JavaParser parser = new JavaParser(parse);
        List<SkippedFile> skipped =new ArrayList<>();
        Set<String> known = new HashSet<>();
        List<CompilationUnit> trees = new ArrayList<>();
        Path root = Path.of(path);
        String file_name=path;

        for (Path file : files.findJavaFiles(file_name)) {
            Path absoluteFile = file.toAbsolutePath().normalize();

            String displayPath;
            if (Files.isDirectory(root.toAbsolutePath().normalize())) {
                Path absoluteRoot = root.toAbsolutePath().normalize();
                displayPath = absoluteFile.startsWith(absoluteRoot)
                        ? absoluteRoot.relativize(absoluteFile).toString()
                        : absoluteFile.getFileName().toString();
            } else {
                displayPath = absoluteFile.getFileName().toString();
            }

            ParseResult<CompilationUnit> result =
                    parser.parse(absoluteFile.toFile());

            List<String> sourceLines = Files.readAllLines(absoluteFile);

            // IMPORTANT: use a recovered compilation tree even if parsing
            // reported problems. A syntax error does not always mean that
            // the entire file is unrecoverable.
            Optional<CompilationUnit> recovered = result.getResult();

            if (recovered.isPresent()) {
                CompilationUnit cu = recovered.get();
                trees.add(cu);

                String packageName = cu.getPackageDeclaration()
                        .map(p -> p.getNameAsString() + ".")
                        .orElse("");

                // Register every top-level class, interface, enum, and record.
                for (TypeDeclaration<?> declaration : cu.getTypes()) {
                    String className =
                            packageName + declaration.getNameAsString();

                    known.add(className);
                }
            }

            // Record a single skipped-file entry if parsing reported errors.
            if (!result.isSuccessful()) {
                List<Problem> issues = result.getProblems();

                int line = 0;
                int column = 0;
                String message = "Unknown parse error";
                String sourceLine="";

                if (!issues.isEmpty()) {
                    Problem problem = issues.get(0);
                    message = problem.getMessage();

                    Optional<TokenRange> location = problem.getLocation();

                    if (location.isPresent()) {
                        JavaToken token = location.get().getBegin();
                        Optional<Range> tokenRange = token.getRange();

                        if (tokenRange.isPresent()) {
                            Position position = tokenRange.get().begin;
                            line = position.line;
                            column = position.column;
                        }
                    }
                }

                if (line >= 1 && line <= sourceLines.size()) {
                    sourceLine = sourceLines.get(line - 1);
                }
                SkippedFile skippedFile = new SkippedFile(
                        Path.of(displayPath),
                        line,
                        column,
                        message,
                        sourceLine
                );
                skipped.add(skippedFile);

                System.out.println("File: " + displayPath);
                System.out.println("Position of error: (line " + line + ", col " + column + ")");
                System.out.println("Line of error:"+sourceLine);
                System.out.println("Reason: " + message);

                if (!sourceLine.isEmpty()) {
                    System.out.println(sourceLine);

                    if (column > 0) {
                        System.out.println(" ".repeat(column - 1) + "^^");
                    }
                }
            }
        }

        System.out.println("DEBUG: Known classes = " + known);

        DependencyGraph graph = new DependencyGraph();

        for (String className : known) {
            graph.addClass(className);
        }

        System.out.println(
                "DEBUG: Classes inside graph = " + graph.getAllClasses()
        );

        for(CompilationUnit cu:trees){

            for (TypeDeclaration<?> type: cu.getTypes()){
                List<ClassOrInterfaceType> t=type.findAll(ClassOrInterfaceType.class);
                Optional<String> naam=type.getFullyQualifiedName();
                String myName;
                if(naam.isEmpty()){
                    continue;
                }else{
                    myName=naam.get();
                }
                if(type instanceof ClassOrInterfaceDeclaration) {
                    ClassOrInterfaceDeclaration cls=(ClassOrInterfaceDeclaration)type;
                    for (ClassOrInterfaceType parent : cls.getExtendedTypes()) {
                        String target = resolve(cu, parent.getNameAsString(), known);
                        if (target == null || target.equals(myName)) {
                            continue;
                        } else {
                            Dependency sup = new Dependency(myName, target, DependencyKind.EXTENDS, lineOf(parent), "the " + myName + " extends " + target);
                            graph.addDetailed(sup);
                        }
                    }

                    for (ClassOrInterfaceType behave : cls.getImplementedTypes()) {
                        String target = resolve(cu, behave.getNameAsString(), known);
                        if (target == null || target.equals(myName)) {
                            continue;
                        } else {
                            Dependency temp = new Dependency(myName, target, DependencyKind.IMPLEMENTS, lineOf(behave), "the " + myName + " implements " + target);
                            graph.addDetailed(temp);
                        }
                    }
                }
                for(ClassOrInterfaceType t1:t){
                   Optional<Node> parent=t1.getParentNode();
                   if(parent.isPresent()){
                       Node n=parent.get();
                       if(n instanceof ClassOrInterfaceDeclaration){
                           continue;
                       }
                   }
                    String target=resolve(cu, t1.getNameAsString(), known);
                    if(target==null || target.equals(myName)){
                        continue;
                    }else {
                        Dependency k = new Dependency(myName, target, kindOf(t1), lineOf(t1), myName + " uses " + target + " as " + kindOf(t1));
                        graph.addDetailed(k);
                    }
                }

                for(NameExpr ne:type.findAll(NameExpr.class)){
                    boolean isScope=false;
                    Optional<Node> p=ne.getParentNode();
                    if(p.isPresent()){
                        Node parent=p.get();
                        if(parent instanceof MethodCallExpr){
                            MethodCallExpr a=(MethodCallExpr)parent;
                            Optional<Expression> e=a.getScope();
                            if(e.isPresent()){
                                Expression expression=e.get();
                                if(expression==ne){
                                    isScope=true;
                                }
                            }
                        } else if (parent instanceof FieldAccessExpr){
                           Expression x=((FieldAccessExpr) parent).getScope();
                           if(x==ne){
                               isScope=true;
                           }
                        }
                        if(!isScope){
                            continue;
                        }
                    }

                    String target=resolve(cu,ne.getNameAsString(),known);
                    if(target==null||target.equals(myName)){
                        continue;
                    }else{
                        Dependency d=new Dependency(myName,target,DependencyKind.STATIC_ACCESS,lineOf(ne),myName+" uses static member of "+target);
                        graph.addDetailed(d);
                    }
                }
            }
        }
        return new AnalysisResult(graph,skipped,trees);
    }

    private static String resolve(CompilationUnit tree,String short_name,Set<String> known){
        NodeList<ImportDeclaration> imports=tree.getImports();
        for(ImportDeclaration i:imports) {
            if (!i.isAsterisk() && !i.isStatic()) {
                String pack = i.getNameAsString();
                if (pack.endsWith("." + short_name) && known.contains(pack)) {
                    return pack;
                }
            }
        }
            Optional<PackageDeclaration> dec = tree.getPackageDeclaration();
            String route;
            if (dec.isPresent()) {
                route = dec.get().getNameAsString() + "." + short_name;
            } else {
                route = short_name;
            }
            if (known.contains(route)) {
                return route;
            }

            for(ImportDeclaration i:imports) {
                if (i.isAsterisk() && !i.isStatic()) {
                    String p = i.getNameAsString()+"." + short_name;
                    if (known.contains(p)) {
                        return p;
                    }
                }
            }
        return null;
    }
}
