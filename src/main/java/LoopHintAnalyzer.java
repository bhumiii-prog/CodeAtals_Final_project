
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.TypeDeclaration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LoopHintAnalyzer implements Analyzer {
    private static final String ONE_LOOP_HINT = "one loop level: likely grows linearly";
    private static final String TWO_LOOP_HINT = "two nested loop levels: may grow quadratically";
    private static final String MANY_LOOPS_HINT = "three or more nested loop levels: may grow very fast";
    private static final String RECURSION_HINT = "calls itself: growth depends on its arguments";
    private static final String CAVEAT = " Estimated from code shape only; loop limits and library calls are not analysed.";

    public String getName() {
        return "loop-hint";
    }

    public List<Finding> analyze(AnalysisResult result) {
        List<Finding> findings = new ArrayList<>();
        for (CompilationUnit tree : result.getTrees()) {
            for (TypeDeclaration<?> type : tree.getTypes()) {
                Optional<String> name = type.getFullyQualifiedName();
                if (name.isEmpty()) {
                    continue;
                }
                for (MethodDeclaration method : type.findAll(MethodDeclaration.class)) {
                    if (method.getBody().isEmpty()) {
                        continue;
                    }

                    int depth = NestingDepth.maxLoopDepth(method);
                    boolean recursive = NestingDepth.callsItself(method);
                    int line = GraphBuilder.lineOf(method);
                    String member = method.getNameAsString();

                    if (depth > 0) {
                        String hint;
                        if (depth == 1) {
                            hint = ONE_LOOP_HINT;
                        } else if (depth == 2) {
                            hint = TWO_LOOP_HINT;
                        } else {
                            hint = MANY_LOOPS_HINT;
                        }
                        findings.add(new Finding(getName(), name.get(), member, "loop-depth", depth, line, hint + CAVEAT));
                    }

                    if (recursive) {
                        findings.add(new Finding(getName(), name.get(), member, "recursion", 1, line,RECURSION_HINT + CAVEAT));
                    }
                }
            }
        }
        return findings;
    }
}

