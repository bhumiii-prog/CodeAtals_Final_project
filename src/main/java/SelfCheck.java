import java.io.IOException;
import java.util.*;
public class SelfCheck {
    static int passed = 0;
    static int total = 0;

    static void expect(String label, String expected, String actual) {
        total++;
        if (expected.equals(actual)) {
            passed++;
            System.out.println("PASS: " + label);
        } else {
            System.out.println("FAIL: " + label);
            System.out.println("  Expected: " + expected);
            System.out.println("  Actual:   " + actual);
        }
    }

    static DependencyGraph graphOf(String folder) throws IOException {
        GraphBuilder builder = new GraphBuilder();
        AnalysisResult result = builder.build("samples/" + folder);
        return result.getGraph();
    }

    static String sortedSet(Collection<String> values) {
        return new TreeSet<>(values).toString();
    }

    static Dependency detailTo(DependencyGraph graph, String source, String target) {
        for (Dependency d : graph.getDetails(source)) {
            if (d.getTarget().equals(target)) {
                return d;
            }
        }
        return null;
    }

    static int countKind(DependencyGraph graph, String className, DependencyKind kind) {
        int count = 0;
        for (Dependency d : graph.getDetails(className)) {
            if (d.getKind() == kind) {
                count++;
            }
        }
        return count;
    }

    static int packageRuleViolations(DependencyGraph classGraph) {
        DependencyGraph packages = PackageAnalyzer.buildPackageGraph(classGraph);
        int violations = 0;
        if (packages.getDependencies("controller")
                .contains("repository")) {
            violations++;
        }
        if (packages.getDependencies("repository")
                .contains("controller")) {
            violations++;
        }
        return violations;
    }

    public static void main(String[] args) throws IOException {
        Violation v = new Violation("repository must not depend on controller", "repository.OrderRepository", "controller.OrderController", 8, "Forbidden dependency between packages");
        expect("Violation: rule name", "repository must not depend on controller", v.getRuleName());
        expect("Violation: source", "repository.OrderRepository", v.getSource());
        expect("Violation: target", "controller.OrderController", v.getTarget());
        expect("Violation: line", "8", String.valueOf(v.getLine()));
        expect("Violation: message", "Forbidden dependency between packages", v.getMessage());

        DependencyGraph cycle = graphOf("cycle");
        expect("Cycle: classes in cycles", "[A, B, C]", sortedSet(cycle.classesInCycles()));
        expect("Cycle: dependencies of A", "[B]", sortedSet(cycle.getDependencies("A")));
        expect("Cycle: shortest path C to B", "[C, A, B]", cycle.shortestPath("C", "B").toString());

        DependencyGraph diamond = graphOf("Diamond");
        expect("Diamond: classes in cycles", "[]", sortedSet(diamond.classesInCycles()));
        expect("Diamond: fan-in of D", "2", String.valueOf(diamond.fanIn("D")));
        expect("Diamond: fan-out of A", "2", String.valueOf(diamond.fanOut("A")));
        expect("Diamond: impact of D", "{A=2, B=1, C=1}", new TreeMap<>(diamond.getImpact("D")).toString());

        DependencyGraph chain = graphOf("Chain");
        expect("Chain: impact of C", "{A=2, B=1}", new TreeMap<>(chain.getImpact("C")).toString());
        expect("Chain: shortest path C to A", "[]", chain.shortestPath("C", "A").toString());

        DependencyGraph inheritance = graphOf("Inheritance");
        List<Dependency> dogDetails = inheritance.getDetails("Dog");
        expect("Inheritance: Dog detail count", "1", String.valueOf(dogDetails.size()));
        expect("Inheritance: Dog dependency kind", "EXTENDS", dogDetails.isEmpty() ? "MISSING" : dogDetails.get(0).getKind().toString());
        List<Dependency> robotDetails = inheritance.getDetails("Robot");

        expect("Inheritance: Robot detail count", "1", String.valueOf(robotDetails.size()));
        expect("Inheritance: Robot dependency kind", "IMPLEMENTS", robotDetails.isEmpty() ? "MISSING" : robotDetails.get(0).getKind().toString());

        DependencyGraph kinds = graphOf("kind");
        expect("Kinds: Car detail count", "13", String.valueOf(kinds.getDetails("Car").size()));
        expect("Kinds: Car STATIC_ACCESS count", "2", String.valueOf(countKind(kinds, "Car", DependencyKind.STATIC_ACCESS)));
        expect("Kinds: Car fan-out", "2", String.valueOf(kinds.fanOut("Car")));

        DependencyGraph sameNames = graphOf("SameNames");
        expect("SameNames: class count", "4", String.valueOf(sameNames.getAllClasses().size()));
        expect("SameNames: dependencies of a.User", "[a.Node]", sortedSet(sameNames.getDependencies("a.User")));
        expect("SameNames: dependencies of c.Client", "[b.Node]", sortedSet(sameNames.getDependencies("c.Client")));

        DependencyGraph types = graphOf("Types");
        expect("Types: dependencies of Task", "[Point, Status]", sortedSet(types.getDependencies("Task")));
        Dependency statusDetail = detailTo(types, "Task", "Status");
        expect("Types: Status dependency kind", "IMPLEMENTS", statusDetail == null ? "MISSING" : statusDetail.getKind().toString());

        DependencyGraph layers = graphOf("Layer");
        expect("Layers: package rule violations", "0", String.valueOf(packageRuleViolations(layers)));

        DependencyGraph layersBad = graphOf("LayerBad");
        expect("LayersBad: package rule violations", "1", String.valueOf(packageRuleViolations(layersBad)));
        List<Set<String>> packageCycles = PackageAnalyzer.buildPackageGraph(layersBad).cycleGroups();

        boolean oneThreeNodeGroup = packageCycles.size() == 1 && packageCycles.get(0).size() == 3;
        expect("LayersBad: one package cycle group of 3", "true", String.valueOf(oneThreeNodeGroup));

        AnalysisResult brokenResult = new GraphBuilder().build("samples/Broken.java");
        List<SkippedFile> skipped = brokenResult.getSkipped();
        expect("BrokenTest: skipped file count", "1", String.valueOf(skipped.size()));
        boolean hasPositiveLine = !skipped.isEmpty() && skipped.stream().anyMatch(s -> s.getLine() > 0);
        expect("BrokenTest: skipped file has line above 0", "true", String.valueOf(hasPositiveLine));
        boolean caughtIOException = false;

        try {
            new GraphBuilder().build("samples/nothing");
        } catch (IOException e) {
            caughtIOException = true;
        }
        expect("Missing folder throws IOException", "yes", caughtIOException ? "yes" : "no");

        System.out.println("\n==============================");
        System.out.println(passed + " of " + total + " passed");
        if (passed == total) {
            System.out.println("All checks passed!");
        } else {
            System.out.println((total - passed) + " check(s) failed.");
        }

    }
}