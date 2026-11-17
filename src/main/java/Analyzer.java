import java.util.List;

public interface Analyzer {
    String getName();
    List<Finding> analyze(AnalysisResult result);
}
