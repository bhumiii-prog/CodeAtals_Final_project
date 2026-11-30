import java.io.IOException;
import java.util.*;
import java.nio.file.Files;
import java.nio.file.Path;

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

    static String names(List<ClassReport> reports) {
        List<String> result = new ArrayList<>();
        for (ClassReport report : reports) {
            result.add(report.getClass_name());
        }
        return String.join(", ", result);
    }

    static void checkRealData(String folder) throws IOException {
        AnalysisResult result = new GraphBuilder().build("samples/" + folder);
        List<Finding> findings = new AnalysisRunner().runAll(result);
        List<ClassReport> reports = ReportBuilder.build(result, findings);
        String prefix = folder + ": ";

        // Check 1: Every graph class has one report.
        expect(prefix + "report count matches graph class count", String.valueOf(result.getGraph().getAllClasses().size()), String.valueOf(reports.size()));

        // Check 2: WMC is in descending order.
        boolean descending = true;

        for (int i = 1; i < reports.size(); i++) {
            if (reports.get(i).getWmc() > reports.get(i - 1).getWmc()) {
                descending = false;
                break;
            }
        }

        List<ClassReport> ranked = Ranker.topK(reports, Ranker.BY_COMPLEXITY, reports.size());

        expect(prefix + "WMC ranking is descending", "true", String.valueOf(descending));

        // Check 3: Smells has Big first with WMC 21.
        if ("Smells".equals(folder)) {
            boolean bigFirst = !ranked.isEmpty() && "Big".equals(ranked.get(0).getClass_name()) && ranked.get(0).getWmc() == 21;
            expect("Smells: Big ranks first with WMC 21", "true", String.valueOf(bigFirst));
        }

        // Check 4: Cycle classes A, B and C are marked in cycles.
        if ("Cycle".equals(folder)) {
            for (String name : Arrays.asList("A", "B", "C")) {
                ClassReport report = null;
                for (ClassReport item : reports) {
                    if (name.equals(item.getClass_name())) {
                        report = item;
                        break;
                    }
                }
                boolean inCycle = report != null && report.isInCycle();
                expect("Cycle: " + name + " is in cycle", "true", String.valueOf(inCycle));
            }
        }
    }

    static void testRanking() {
        List<ClassReport> reports = new ArrayList<>();
        reports.add(new ClassReport("A", 5, 1, 0, 0, 0, false,0));
        reports.add(new ClassReport("B", 9, 0, 0, 0, 0, false,0));
        reports.add(new ClassReport("C", 9, 3, 0, 0, 0, false,0));
        reports.add(new ClassReport("D", 1, 7, 0, 0, 0, false,0));
        reports.add(new ClassReport("E", 0, 7, 0, 0, 0, false,0));

        expect("Ranking complexity k=5", "B, C, A, D, E", names(Ranker.topK(reports, Ranker.BY_COMPLEXITY, 5)));
        expect("Ranking fan-in k=5", "D, E, C, A, B", names(Ranker.topK(reports, Ranker.BY_FAN_IN, 5)));
        expect("Ranking complexity k=2", "B, C", names(Ranker.topK(reports, Ranker.BY_COMPLEXITY, 2)));
        expect("Ranking k=0", "", names(Ranker.topK(reports, Ranker.BY_COMPLEXITY, 0)));
        expect("Ranking k=100", "B, C, A, D, E", names(Ranker.topK(reports, Ranker.BY_COMPLEXITY, 100)));
        expect("Ranking empty list", "", names(Ranker.topK(new ArrayList<>(), Ranker.BY_COMPLEXITY, 5)));
    }

    static long countByMetric(List<Finding> findings, String metric) {
        return findings.stream().filter(f -> metric.equals(f.getMetric())).count();
    }

    private static void testOutlierStatistics() {
        System.out.println("\n=== STEP 33: OUTLIER STATISTICS ===");

        List<Integer> values = List.of(2, 4, 4, 4, 5, 5, 7, 9);

        double mean =Statistics.mean(values);
        double stdDev = Statistics.stdDev(values);

        System.out.println("Mean: " + mean);
        System.out.println("Standard deviation: " + stdDev);

        double zeroStdZ = Statistics.zScore(7.0, 5.0, 0.0);

        System.out.println("zScore(7, 5, 0): " + zeroStdZ);

        List<Integer> zValues = List.of(3, 8, 8, 1, 12, 5);

        double zMean = Statistics.mean(zValues);
        double zStdDev = Statistics.stdDev(zValues);

        List<Double> standardized = zValues.stream()
                .map(value -> Statistics.zScore(
                        value, zMean, zStdDev)).toList();

        double standardizedMean = Statistics.mean(standardized);
        double standardizedStdDev = Statistics.stdDev(standardized);

        System.out.println("Standardized z-scores: " + standardized);
        System.out.println("Z-score mean: " + standardizedMean);
        System.out.println("Z-score standard deviation: " + standardizedStdDev);
    }

    static List<Finding> bugFindingsInFolder(String folder) throws IOException {
        List<Finding> allFindings = new ArrayList<>();
        BugPatternAnalyzer analyzer = new BugPatternAnalyzer();

        try (var paths = Files.walk(Path.of(folder))) {
            for (Path file : paths
                    .filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".java"))
                    .toList()) {

                AnalysisResult result = new GraphBuilder().build(file.toString());
                allFindings.addAll(analyzer.analyze(result));
            }
        }
        return allFindings;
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
        expect("Types: Status dependency kind", "FIELD", statusDetail.getKind().name());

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
        boolean hasRelativePath = !skipped.isEmpty()
                && "Broken.java".equals(skipped.get(0).getPath());

        expect("BrokenTest: skipped path is relative",
                "true", String.valueOf(hasRelativePath));

        boolean hasSourceLine = !skipped.isEmpty()
                && skipped.get(0).getSourceLine() != null
                && !skipped.get(0).getSourceLine().isEmpty();

        expect("BrokenTest: skipped file contains source line",
                "true", String.valueOf(hasSourceLine));
        boolean caughtIOException = false;

        try {
            new GraphBuilder().build("samples/nothing");
        } catch (IOException e) {
            caughtIOException = true;
        }
        expect("Missing folder throws IOException", "yes", caughtIOException ? "yes" : "no");
        testRanking();

        System.out.println("\n==============================");
        System.out.println(passed + " of " + total + " passed");
        if (passed == total) {
            System.out.println("All checks passed!");
        } else {
            System.out.println((total - passed) + " check(s) failed.");
        }

        System.out.println("\n--- BugPatternAnalyzer Tests ---");

        List<Finding> bugFindings =
                bugFindingsInFolder("samples/Bugs");

        expect("Bugs: empty-catch total",
                "5",
                String.valueOf(countByMetric(bugFindings, "empty-catch")));

        expect("Bugs: unclosed-resource total",
                "2",
                String.valueOf(countByMetric(bugFindings, "unclosed-resource")));

        expect("Bugs: string-equals total",
                "3",
                String.valueOf(countByMetric(bugFindings, "string-equals")));

        testOutlierStatistics();

    }
}