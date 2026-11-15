import java.util.ArrayList;
import java.util.List;
public class RuleEngine {
    private final List<ArchitectureRule> rules = new ArrayList<>();

    public void addRule(ArchitectureRule rule) {
        rules.add(rule);
    }

    public List<Violation> run(DependencyGraph graph) {
        List<Violation> answer = new ArrayList<>();

        for (ArchitectureRule rule : rules) {
            answer.addAll(rule.check(graph));
        }

        return answer;
    }
}
