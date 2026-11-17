import com.github.javaparser.ast.*;
import com.github.javaparser.ast.body.*;
import java.io.IOException;
import java.util.*;
import com.github.javaparser.*;

public class Main {

    private static void printCycleResults(String label, DependencyGraph graph) {
        System.out.println("\n========== " + label + " ==========");
        System.out.println("findCycles(): " + graph.findCycles());
        System.out.println("stronglyConnectedGroups(): " + graph.stronglyConnectedGroups());
        System.out.println("classesInCycles(): " + graph.classesInCycles());
        System.out.println("cycleGroups(): " + graph.cycleGroups());
        boolean finderDetectsCycle = !graph.findCycles().isEmpty();
        boolean sccDetectsCycle = !graph.classesInCycles().isEmpty();
        System.out.println("Agreement: " + (finderDetectsCycle == sccDetectsCycle));
    }

    public static void main(String[] args) throws IOException {
//        GraphBuilder map=new GraphBuilder();
//        AnalysisResult result=map.build("samples/LayerBad");
//        DependencyGraph graph=result.getGraph();
//
//        for(String n: graph.getAllClasses()){
//            System.out.println(n+"->"+graph.getDependencies(n));
//            System.out.println(n+" dependents:"+graph.getDependents(n)+",fan-in:"+graph.fanIn(n)+",fan-out:"+graph.fanOut(n));
//            System.out.println(graph.getImpact(n));
//            System.out.println(PackageAnalyzer.packageOf(n));
//            System.out.println(PackageAnalyzer.buildPackageGraph(graph));
//        }
//        System.out.println(graph.findCycles());
//        System.out.println(result.getSkipped());
//        for(String all:graph.getAllClasses()) {
//            System.out.println("Class:"+all);
//            System.out.println(graph.getDetails(all).size());
//            if (graph.getDetails(all).isEmpty()) {
//                System.out.println("no dependency");
//            } else {
//                for(int i=0;i<graph.getDetails(all).size();i++) {
//                    System.out.println(graph.getDetails(all).get(i).getKind()+",");
//                    System.out.println(graph.getDetails(all).get(i).getReason());
//                }
//            }
//        }
//
//
//        DependencyGraph packageGraph = PackageAnalyzer.buildPackageGraph(graph);
//        for (String p : packageGraph.getAllClasses()) {
//            System.out.println(p + " -> " + packageGraph.getDependencies(p));
//            System.out.println("Fan-in: " + packageGraph.fanIn(p)
//                    + ", Fan-out: " + packageGraph.fanOut(p));
//        }
//
//        System.out.println("Package cycles: " + packageGraph.findCycles());
//
//        RuleEngine engine = new RuleEngine();
//        engine.addRule(new ForbiddenDependencyRule("repository", "controller"));
//        engine.addRule(new ForbiddenDependencyRule("controller", "repository"));
//        engine.addRule(new MaxFanOutRule(1));
//        List<Violation> violations = engine.run(graph);
//        for (Violation v : violations) {
//            System.out.println("Rule: " + v.getRuleName());
//            System.out.println("Source: " + v.getSource());
//            System.out.println("Target: " + v.getTarget());
//            System.out.println("Line: " + v.getLine());
//            System.out.println("Message: " + v.getMessage());
//        }

//        DependencyGraph testGraph = new DependencyGraph();
//        testGraph.addDependency("A", "B");
//        testGraph.addDependency("A", "C");
//        testGraph.addDependency("B", "D");
//        testGraph.addDependency("C", "D");
//        testGraph.addDependency("D", "A");
//        System.out.println("Cycles found: " + testGraph.findCycles());
//        Set<String> cycleClasses = new HashSet<>();
//
//        for (List<String> cycle : testGraph.findCycles()) {
//            for (String name : cycle) {
//                cycleClasses.add(name);
//            }
//        }
//        System.out.println("Classes in reported cycles: " + cycleClasses);


//        DependencyGraph chain = new DependencyGraph();
//        chain.addDependency("A", "B");
//        chain.addDependency("B", "C");
//        System.out.println("Chain: " + chain.finishOrder());
//
//        DependencyGraph fiveArrow = new DependencyGraph();
//        fiveArrow.addDependency("A", "B");
//        fiveArrow.addDependency("A", "C");
//        fiveArrow.addDependency("B", "D");
//        fiveArrow.addDependency("C", "D");
//        fiveArrow.addDependency("D", "A");
//        System.out.println("Five-arrow: " + fiveArrow.finishOrder());
//
//        DependencyGraph twoGroups = new DependencyGraph();
//        twoGroups.addDependency("A", "B");
//        twoGroups.addDependency("B", "C");
//        twoGroups.addDependency("C", "A");
//        twoGroups.addDependency("C", "D");
//        twoGroups.addDependency("D", "E");
//        twoGroups.addDependency("E", "D");
//        System.out.println("Two groups: " + twoGroups.finishOrder());
//
//        DependencyGraph cycleGraph = new GraphBuilder().build("samples/cycle").getGraph();
//        System.out.println("Cycle groups: "+ cycleGraph.stronglyConnectedGroups());
//
//        DependencyGraph diamondGraph = new GraphBuilder().build("samples/Diamond").getGraph();
//        System.out.println("Diamond groups: " + diamondGraph.stronglyConnectedGroups());

//        // TEST 1: Chain
//        DependencyGraph chain = new DependencyGraph();
//        chain.addDependency("A", "B");
//        chain.addDependency("B", "C");
//        printCycleResults("Chain", chain);
//
//        // TEST 2: Five-arrow graph
//        DependencyGraph fiveArrow = new DependencyGraph();
//        fiveArrow.addDependency("A", "B");
//        fiveArrow.addDependency("A", "C");
//        fiveArrow.addDependency("B", "D");
//        fiveArrow.addDependency("C", "D");
//        fiveArrow.addDependency("D", "A");
//        printCycleResults("Five-arrow", fiveArrow);
//
//        // TEST 3: Two groups
//        DependencyGraph twoGroups = new DependencyGraph();
//        twoGroups.addDependency("A", "B");
//        twoGroups.addDependency("B", "C");
//        twoGroups.addDependency("C", "A");
//        twoGroups.addDependency("C", "D");
//        twoGroups.addDependency("D", "E");
//        twoGroups.addDependency("E", "D");
//        printCycleResults("Two groups", twoGroups);
//
//        // TEST 4: Cycle sample folder
//        GraphBuilder builder = new GraphBuilder();
//        AnalysisResult cycleResult = builder.build("samples/cycle");
//        DependencyGraph cycleGraph = cycleResult.getGraph();
//        printCycleResults("cycle folder", cycleGraph);
//
//        // TEST 5: Diamond sample folder
//        AnalysisResult diamondResult = builder.build("samples/Diamond");
//        DependencyGraph diamondGraph = diamondResult.getGraph();
//        printCycleResults("Diamond folder", diamondGraph);
//
//        // TEST 6: Layers package graph
//        AnalysisResult layersResult = builder.build("samples/Layer");
//        DependencyGraph layersGraph = layersResult.getGraph();
//        DependencyGraph layersPackageGraph = PackageAnalyzer.buildPackageGraph(layersGraph);
//        printCycleResults("Layer package graph", layersPackageGraph);
//
//        // TEST 7: LayersBad package graph
//        AnalysisResult badResult = builder.build("samples/LayerBad");
//        DependencyGraph badGraph = badResult.getGraph();
//        DependencyGraph badPackageGraph = PackageAnalyzer.buildPackageGraph(badGraph);
//        printCycleResults("LayerBad package graph", badPackageGraph);

//                // Test 1 and 2: Chain A -> B -> C
//                DependencyGraph chain = new DependencyGraph();
//                chain.addDependency("A", "B");
//                chain.addDependency("B", "C");
//
//                testPath(chain, "Chain: A to C", "A", "C");
//                testPath(chain, "Chain: C to A", "C", "A");
//
//
//                // Test 3: Diamond A -> B, A -> C, B -> D, C -> D
//                DependencyGraph diamond = new DependencyGraph();
//                diamond.addDependency("A", "B");
//                diamond.addDependency("A", "C");
//                diamond.addDependency("B", "D");
//                diamond.addDependency("C", "D");
//
//                testPath(diamond, "Diamond: A to D", "A", "D");
//
//
//                // Test 4 and 5: Cycle A -> B -> C -> A
//                DependencyGraph cycle = new DependencyGraph();
//                cycle.addDependency("A", "B");
//                cycle.addDependency("B", "C");
//                cycle.addDependency("C", "A");
//
//                testPath(cycle, "Cycle: A to C", "A", "C");
//                testPath(cycle, "Cycle: C to B", "C", "B");
//
//
//                // Test 6: Same start and destination
//                testPath(cycle, "Cycle: A to A", "A", "A");
//
//
//                // Test 7: Destination does not exist
//                testPath(cycle, "Missing destination", "A", "Z");
//
//
//                // Test 8: Layers folder
//                try {
//                    GraphBuilder builder = new GraphBuilder();
//                    AnalysisResult result = builder.build("samples/Layer");
//                    DependencyGraph layers = result.getGraph();
//                    testPath(
//                            layers,
//                            "Layer: Controller to Repository",
//                            "controller.OrderController",
//                            "repository.OrderRepository"
//                    );
//
//                } catch (Exception e) {
//                    System.out.println("Layers test could not run: " + e.getMessage());
//                }
//            }
//
//            private static void testPath(
//                    DependencyGraph graph,
//                    String label,
//                    String from,
//                    String to) {
//
//                List<String> path = graph.shortestPath(from, to);
//
//                System.out.println("\n" + label);
//                System.out.println("Path: " + path);
//
//                if (path.isEmpty()) {
//                    System.out.println("Depth: no path");
//                } else {
//                    System.out.println("Depth: " + (path.size() - 1));
//                }

        GraphBuilder graph=new GraphBuilder();
        AnalysisResult result=graph.build("samples/kind");
        Analyzer a=new MethodCountAnalyzer();
        System.out.print(a.analyze(result));

    }
}

