import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException {

        // 1. Set up architecture rules
        RuleEngine ruleEngine = new RuleEngine();
        ruleEngine.addRule(new MaxFanOutRule(15));

        // 2. Analyze the project
        AnalysisService service = new AnalysisService();
        ProjectReport report = service.analyze(Path.of("samples/kind"),"samples/kind", ruleEngine);

        // 3. Print project overview
        System.out.println("=== CodeAtlas Project Report ===");
        System.out.println("Folder: " + report.getFolder());
        System.out.println("Number of classes: " + report.getClasses().size());
        System.out.println("Classes:"+report.getClasses());

        // 4. Print top 3 classes by risk
        System.out.println("\n=== Top 3 Classes by Risk ===");
        List<ClassReport> topThree = Ranker.topK(report.getClasses(), Ranker.byRisk(new HeuristicRiskScorer()), 3);

        for (ClassReport classReport : topThree) {
            RiskScore score = report.getScores().get(classReport.getClass_name());
            System.out.println(classReport.getClass_name() + " | Risk: " + (score == null ? "N/A" : score.getTotal()));
        }

        // 5. Print analysis summary
        System.out.println("\n=== Analysis Summary ===");
        System.out.println(
                "Findings: " + report.getFindings().size()
        );
        System.out.println(
                "Outliers: " + report.getOutliers().size()
        );
        System.out.println(
                "Class cycle groups: " + report.getCycleGroups().size()
        );
        System.out.println(
                "Package cycle groups: "
                        + report.getPackageCycleGroups().size()
        );
        System.out.println(
                "Rule violations: " + report.getViolations().size()
        );
        System.out.println(
                "Skipped files: " + report.getSkipped().size()
        );
    }
}
