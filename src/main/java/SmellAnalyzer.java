
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.TypeDeclaration;
import com.github.javaparser.Range;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SmellAnalyzer implements Analyzer {
    private static final int LONG_METHOD_MAX_LINES = 30;
    private static final int LARGE_CLASS_MAX_METHODS = 20;
    private static final int DEEP_NESTING_MAX_DEPTH = 4;

    public String getName() {
        return "smell";
    }

    public List<Finding> analyze(AnalysisResult result) {
        List<Finding> findings = new ArrayList<>();
        for (CompilationUnit tree : result.getTrees()) {
            for (TypeDeclaration<?> type : tree.getTypes()) {
                Optional<String> name = type.getFullyQualifiedName();
                if (name.isEmpty()) {
                    continue;
                }

                // Large class
                List<MethodDeclaration> methods = type.findAll(MethodDeclaration.class);
                if(methods.isEmpty()){
                    continue;
                }
                int methodCount = methods.size();
                if (methodCount > LARGE_CLASS_MAX_METHODS) {
                    for(MethodDeclaration method:methods) {
                        findings.add(new Finding(getName(), name.get(), "", "large-class", methodCount, GraphBuilder.lineOf(method), "This class has " + methodCount + " methods, above the usual " + LARGE_CLASS_MAX_METHODS));
                    }
                }

                // Inspect methods for long-method and deep-nesting smells
                for (MethodDeclaration method : methods) {
                    if (method.getBody().isEmpty()) {
                        continue;
                    }
                    String member = method.getNameAsString();

                    // Long method
                    Optional<Range> range = method.getRange();
                    if (range.isPresent()) {
                        int lines = range.get().end.line - range.get().begin.line + 1;
                        if (lines > LONG_METHOD_MAX_LINES) {
                            findings.add(new Finding(getName(), name.get(), member, "long-method", lines, range.get().begin.line, "This method has " + lines + " lines, above the usual " + LONG_METHOD_MAX_LINES));
                        }
                    }

                    // Deep nesting
                    int depth = NestingDepth.maxDepth(method);
                    if (depth > DEEP_NESTING_MAX_DEPTH) {
                        findings.add(new Finding(getName(), name.get(), member, "deep-nesting", depth,GraphBuilder.lineOf(method), "This method has nesting depth " + depth + ", above the usual " + DEEP_NESTING_MAX_DEPTH));
                    }
                }
            }
        }
        return findings;
    }
}

