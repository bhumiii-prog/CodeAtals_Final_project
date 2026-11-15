import java.util.ArrayList;
import java.util.List;
public class MaxFanOutRule implements ArchitectureRule{
    private final int limit;

    public MaxFanOutRule(int limit) {
        this.limit = limit;
    }

    @Override
    public String getName() {
        return "Maximum fan-out limit: " + limit;
    }

    @Override
    public List<Violation> check(DependencyGraph graph) {
        List<Violation> violations = new ArrayList<>();

        for (String className : graph.getAllClasses()) {
            int fanOut = graph.fanOut(className);

            if (fanOut > limit) {
                Violation violation = new Violation(
                        getName(),
                        className,
                        "-",
                        0,
                        fanOut + " is above the limit"
                );

                violations.add(violation);
            }
        }

        return violations;
    }
}

