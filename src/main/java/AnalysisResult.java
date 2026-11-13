import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class AnalysisResult {
    private final DependencyGraph graph;
    private final List<SkippedFile> skipped;

    public AnalysisResult(DependencyGraph graph,List<SkippedFile> skipped) {
        this.skipped=skipped;
        this.graph=graph;
    }

    public DependencyGraph getGraph() {
        return graph;
    }

    public List<SkippedFile> getSkipped() {
        return skipped;
    }
}
