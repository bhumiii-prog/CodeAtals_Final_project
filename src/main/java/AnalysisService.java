import java.io.IOException;
import java.util.*;

public class AnalysisService {

    public ProjectReport analyze(String folder, RuleEngine ruleEngine) throws IOException {
        AnalysisResult result = new GraphBuilder().build(folder);
        System.out.println(
                "DEBUG: Graph classes = " + result.getGraph().getAllClasses()
        );
        List<Finding> findings = new AnalysisRunner().runAll(result);
        List<ClassReport> reports = ReportBuilder.build(result, findings);
        RiskScorer scorer = new HeuristicRiskScorer();
        Map<String, RiskScore> scores = new HashMap<>();

        for (ClassReport report : reports) {
            scores.put(report.getClass_name(), scorer.score(report));
        }

        List<Outlier> outliers =OutlierDetector.detect(reports);
        List<Set<String>> cycleGroups = result.getGraph().cycleGroups();
        DependencyGraph packageGraph = PackageAnalyzer.buildPackageGraph(result.getGraph());
        List<Set<String>> packageCycleGroups = packageGraph.cycleGroups();
        Map<String, Map<String, Integer>> impact = new HashMap<>();
        for (String className : result.getGraph().getAllClasses()) {
            impact.put(
                    className,
                    result.getGraph().getImpact(className)
            );
        }
        List<Violation> violations = ruleEngine.run(result.getGraph());
        List<Dependency> details = new ArrayList<>();

        for (String className : result.getGraph().getAllClasses()) {
            details.addAll(result.getGraph().getDetails(className));
        }
        return new ProjectReport(folder, reports, scores, details, findings, outliers, cycleGroups, packageCycleGroups, violations, result.getSkipped(),impact);
    }
}
