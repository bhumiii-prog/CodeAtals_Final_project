import com.github.javaparser.ast.*;
import com.github.javaparser.ast.body.*;
import java.io.IOException;
import java.util.*;
import com.github.javaparser.*;

public class Main {
    public static void main(String[] args) throws IOException {
        GraphBuilder map=new GraphBuilder();
        AnalysisResult result=map.build("samples/kind");
        DependencyGraph graph=result.getGraph();
        for(String n: graph.getAllClasses()){
            System.out.println(n+"->"+graph.getDependencies(n));
            System.out.println(n+" dependents:"+graph.getDependents(n)+",fan-in:"+graph.fanIn(n)+",fan-out:"+graph.fanOut(n));
        }
        System.out.println(graph.findCycles());
        System.out.println(result.getSkipped());
        for(String all:graph.getAllClasses()) {
            System.out.println("Class:"+all);
            System.out.println(graph.getDetails(all).size());
            if (graph.getDetails(all).isEmpty()) {
                System.out.println("no dependency");
            } else {
                for(int i=0;i<graph.getDetails(all).size();i++) {
                    System.out.println(graph.getDetails(all).get(i).getKind()+",");
                    System.out.println(graph.getDetails(all).get(i).getReason());
                }
            }
        }
    }
}
