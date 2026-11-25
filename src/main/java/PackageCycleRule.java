import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class PackageCycleRule implements ArchitectureRule {

    @Override
    public String getName() {
        return "Package Cycle";
    }

    @Override
    public List<Violation> check(DependencyGraph graph) {
        List<Violation> violations = new ArrayList<>();

        DependencyGraph packageGraph =
                PackageAnalyzer.buildPackageGraph(graph);

        List<Set<String>> cycleGroups = packageGraph.cycleGroups();

        for (Set<String> group : cycleGroups) {
            String cycleDescription = String.join(", ", group);

            for (String className : graph.getAllClasses()) {
                String packageName = PackageAnalyzer.packageOf(className);

                if (group.contains(packageName)) {
                    violations.add(
                            new Violation(
                                    getName(),
                                    className,
                                    cycleDescription,
                                    0,
                                    "Package '" + packageName
                                            + "' participates in a package dependency cycle: "
                                            + cycleDescription
                            )
                    );
                }
            }
        }

        return violations;
    }
}
