import com.github.javaparser.JavaParser;
import com.github.javaparser.Problem;
import com.github.javaparser.TokenRange;
import com.github.javaparser.ast.*;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import java.io.File;
import java.io.IOException;
import java.util.*;
import com.github.javaparser.*;
import com.github.javaparser.ast.type.ClassOrInterfaceType;

import java.nio.file.Files;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) throws IOException {
        ProjectScanner files = new ProjectScanner();
        JavaParser parser = new JavaParser();//created object of javaparser class from JavaParser library which is used to parse java code and understand the code structure
        List<Path> skipped =new ArrayList<>();
        Set<String> known = new HashSet<>();
        List<CompilationUnit> trees = new ArrayList<>();

        for (Path file : files.findJavaFiles("samples/Diamond")) {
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
//                       System.out.println("Postion of error:(line " + exactPosition.line + ",col " + exactPosition.column + ")");
//                       System.out.println("Line of error:\n\n" + errorLine.get(exactPosition.line - 1));
//                       int extraSpace = exactPosition.column;
//                       System.out.println(" ".repeat(exactPosition.column) + "^^");
//                   }
//               }
//           }
//        }
//                DependencyGraph ad = new DependencyGraph();
//                ad.addDependency("Car", "Engine");
//                ad.addDependency("Engine", "Plane");
//                System.out.println(ad.getDependencies("Car"));
//                System.out.println(ad.getAllClasses());
//
//                DependencyGraph loop = new DependencyGraph();
//                loop.addDependency("A", "B");
//                loop.addDependency("B", "C");
//                loop.addDependency("C", "A");
//                for (String s : loop.getAllClasses()) {
//                    System.out.println(s + "->" + loop.getDependencies(s));
//                }
//
//                System.out.println(loop.getAllClasses());
//                System.out.println(loop.findCycles());
//
//                DependencyGraph sample = new DependencyGraph();
//                sample.addDependency("X", "A");
//                sample.addDependency("A", "B");
//                sample.addDependency("B", "C");
//                sample.addDependency("C", "A");
//                for (String s : sample.getAllClasses()) {
//                    System.out.println(s + "->" + sample.getDependencies(s));
//                }
//                System.out.println(sample.findCycles());
//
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
                for(ClassOrInterfaceType t1:t){
                    if(known.contains(t1.getNameAsString()) && !c.equals(t1.getNameAsString())){
                        System.out.println(c.getNameAsString()+" uses "+t1.getNameAsString());
                        graph.addDependency(c.getNameAsString(),t1.getNameAsString());
                    }
                }

            }
        }

        for(String name: graph.getAllClasses()){
            System.out.println(name+"->"+graph.getDependencies(name));
        }
        System.out.println(graph.findCycles());
    }
}
