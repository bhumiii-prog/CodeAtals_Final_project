import java.util.List;
public interface ArchitectureRule {
    String getName();
    List<Violation> check(DependencyGraph graph);
}
