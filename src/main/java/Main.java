import com.github.javaparser.JavaParser;
import com.github.javaparser.Problem;
import com.github.javaparser.TokenRange;
import com.github.javaparser.ast.*;
import com.github.javaparser.ast.body.*;
import java.io.File;
import java.io.IOException;
import java.util.*;
import com.github.javaparser.*;
import com.github.javaparser.ast.expr.ObjectCreationExpr;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import java.nio.file.Path;




public class Main {

    static int lineOf(ClassOrInterfaceType ref) {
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
                }else if(p instanceof VariableDeclarator){
                    Optional<Node> elder=p.getParentNode();
                    if(elder.isPresent()){
                        Node e= elder.get();
                        if(e instanceof FieldDeclaration){
                            return DependencyKind.FIELD;
                        }
                    }

                }
            }

            return DependencyKind.OTHER;
        }

    public static void main(String[] args) throws IOException {
        ProjectScanner files = new ProjectScanner();
        JavaParser parser = new JavaParser();//created object of javaparser class from JavaParser library which is used to parse java code and understand the code structure
        List<Path> skipped =new ArrayList<>();
        Set<String> known = new HashSet<>();
        List<CompilationUnit> trees = new ArrayList<>();
        String file_name="samples/kind";
        for (Path file : files.findJavaFiles(file_name)) {
            ParseResult<CompilationUnit> result = parser.parse(new File(file.toString()));

            if (result.isSuccessful()) {
                CompilationUnit cu = result.getResult().get();
                List<ClassOrInterfaceDeclaration> foundClasses = cu.findAll(ClassOrInterfaceDeclaration.class);
                trees.addLast(cu);
                for (ClassOrInterfaceDeclaration c : foundClasses) {
                    System.out.println("Found Classes:" + c.getNameAsString());
                    known.add(c.getNameAsString());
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
        System.out.println("skipped list:"+ skipped);
        System.out.println(known);
        DependencyGraph graph=new DependencyGraph();

        for(String classes:known){
            graph.addClass(classes);
        }

        for(CompilationUnit cu:trees){
            List<ClassOrInterfaceDeclaration> foundClasses = cu.findAll(ClassOrInterfaceDeclaration.class);
            for (ClassOrInterfaceDeclaration c : foundClasses){
                List<ClassOrInterfaceType> t=c.findAll(ClassOrInterfaceType.class);
                for(ClassOrInterfaceType parent:c.getExtendedTypes()) {
                    if (known.contains(parent.getNameAsString()) && !c.getNameAsString().equals(parent.getNameAsString())) {

                        Dependency sup = new Dependency(c.getNameAsString(), parent.getNameAsString(), DependencyKind.EXTENDS, lineOf(parent), "the " + c.getNameAsString() + " extends " + parent.getNameAsString());
                        graph.addDetailed(sup);
                    }
                }

                for(ClassOrInterfaceType behave:c.getImplementedTypes()) {
                    if (known.contains(behave.getNameAsString()) && !c.getNameAsString().equals(behave.getNameAsString())) {
                        ;
                        Dependency temp = new Dependency(c.getNameAsString(), behave.getNameAsString(), DependencyKind.IMPLEMENTS, lineOf(behave), "the " + c.getNameAsString() + " implements " + behave.getNameAsString());
                        graph.addDetailed(temp);
                    }
                }

                for(ClassOrInterfaceType t1:t){
                    if(known.contains(t1.getNameAsString()) && !c.getNameAsString().equals(t1.getNameAsString())){
                        Dependency k=new Dependency(c.getNameAsString(), t1.getNameAsString(), kindOf(t1),lineOf(t1),c.getNameAsString()+" uses "+t1.getNameAsString()+" as "+kindOf(t1));
                        graph.addDetailed(k);
                    }
                }

            }
        }

        for(String name: graph.getAllClasses()){
            System.out.println(name+"->"+graph.getDependencies(name));
        }
        System.out.println(graph.findCycles());

        for(String all:graph.getAllClasses()) {
            System.out.println("Class:"+all);
            System.out.println(graph.getDetails(all).size());
            if (graph.getDetails(all).isEmpty()) {
                System.out.println("no dependency");
            } else {
                for(int i=0;i<graph.getDetails(all).size();i++) {
                    System.out.println(graph.getDetails(all).get(i).getKind()+",");
                }
            }
        }

        for(String n:graph.getAllClasses()){
            System.out.print(graph.getDetails(n)+",");
        }

    }
}
