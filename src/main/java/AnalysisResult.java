import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class AnalysisResult {
    private final DependencyGraph graph;
    private final List<Path> skipped;

    public AnalysisResult(DependencyGraph graph,List<Path> skipped) {
        this.skipped=skipped;
        this.graph=graph;
    }

    public DependencyGraph getGraph() {
        return graph;
    }

    public List<Path> getSkipped() {
        return skipped;
    }
}
