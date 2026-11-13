import com.github.javaparser.*;
import com.github.javaparser.ast.*;
import com.github.javaparser.ast.body.*;
import com.github.javaparser.ast.expr.ObjectCreationExpr;
import com.github.javaparser.ast.expr.VariableDeclarationExpr;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.github.javaparser.ast.type.ReferenceType;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

public class GraphBuilder {
    private static int lineOf(ClassOrInterfaceType ref) {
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

    static DependencyKind kindOf(ClassOrInterfaceType r) {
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
        List<Path> skipped =new ArrayList<>();
        Set<String> known = new HashSet<>();
        List<CompilationUnit> trees = new ArrayList<>();
        String file_name=path;
        for (Path file : files.findJavaFiles(file_name)) {
            ParseResult<CompilationUnit> result = parser.parse(new File(file.toString()));

            if (result.isSuccessful()) {
                CompilationUnit cu = result.getResult().get();
                List<ClassOrInterfaceDeclaration> foundClasses = cu.findAll(ClassOrInterfaceDeclaration.class);
                NodeList<TypeDeclaration<?>> type=cu.getTypes();
                trees.addLast(cu);
                for (TypeDeclaration<?> c : type) {
                    Optional<String> name=c.getFullyQualifiedName();
                    if(name.isPresent()) {
                        known.add(name.get());
                    }
                }
            }else{
                skipped.addLast(file);
//            List<String> errorLine=Files.readAllLines(Path.of(fileName));
//           List<Problem> issues= result.getProblems();
//           for (Problem p: issues){
//               Optional<TokenRange> s=p.getLocation();
//               if(s.isPresent()) {
//                   TokenRange range = s.get();
//                   JavaToken position = range.getBegin();
//                   Optional<Range> r = position.getRange();
//                   if (r.isPresent()) {
//                       Range exactRange = r.get();
//                       Position exactPosition = exactRange.begin;
//                       System.out.println("Position of error:(line " + exactPosition.line + ",col " + exactPosition.column + ")");
//                       System.out.println("Line of error:\n\n" + errorLine.get(exactPosition.line - 1));
//                       int extraSpace = exactPosition.column;
//                       System.out.println(" ".repeat(exactPosition.column) + "^^");
//                   }
//               }
//           }
//        }

            }
        }

        DependencyGraph graph=new DependencyGraph();
        for(String classes:known){
            graph.addClass(classes);
        }
        System.out.println(known);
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

            }
        }
        return new AnalysisResult(graph,skipped);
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
