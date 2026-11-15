import java.util.ArrayList;
import java.util.List;
public class ForbiddenDependencyRule implements ArchitectureRule {
        private final String fromPackage;
        private final String toPackage;

        public ForbiddenDependencyRule(String fromPackage, String toPackage) {
            this.fromPackage = fromPackage;
            this.toPackage = toPackage;
        }

        public String getName() {
            return fromPackage + " must not depend on " + toPackage;
        }

        public List<Violation> check(DependencyGraph graph) {
            List<Violation> violations = new ArrayList<>();

            for (Dependency detail : graph.getAllDetails()) {
                String sourcePackage = PackageAnalyzer.packageOf(detail.getSource());
                String targetPackage = PackageAnalyzer.packageOf(detail.getTarget());
                if (sourcePackage.equals(fromPackage) && targetPackage.equals(toPackage)) {
                    Violation violation = new Violation(
                            getName(),
                            detail.getSource(),
                            detail.getTarget(),
                            detail.getLine(),
                            fromPackage + " must not depend on " + toPackage
                    );
                    violations.add(violation);
                }
            }
            return violations;
        }
}
