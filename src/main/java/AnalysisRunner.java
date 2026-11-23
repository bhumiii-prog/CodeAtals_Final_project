import java.util.ArrayList;
import java.util.List;

public class AnalysisRunner {
    public static List<Finding> runAll(AnalysisResult result) {
        List<Finding> findings = new ArrayList<>();
        for (Analyzer analyzer : AnalyzerFactory.createAll()) {
            findings.addAll(analyzer.analyze(result));
        }
        return findings;
    }
}

