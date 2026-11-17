import com.github.javaparser.ast.CompilationUnit;

import java.util.List;

public class AnalysisResult {
    private final DependencyGraph graph;
    private final List<SkippedFile> skipped;
    private final List<CompilationUnit> trees;

    public AnalysisResult(DependencyGraph graph,List<SkippedFile> skipped,List<CompilationUnit> trees) {
        this.skipped=skipped;
        this.graph=graph;
        this.trees=trees;
    }

    public DependencyGraph getGraph() {
        return graph;
    }

    public List<SkippedFile> getSkipped() {
        return skipped;
    }

    public List<CompilationUnit> getTrees() {
        return trees;
    }
}
