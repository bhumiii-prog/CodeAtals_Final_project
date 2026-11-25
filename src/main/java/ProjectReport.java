import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ProjectReport {
    private final String folder;
    private final List<ClassReport> classes;
    private final Map<String, RiskScore> scores;
    private final List<Dependency> details;
    private final List<Finding> findings;
    private final List<Outlier> outliers;
    private final List<Set<String>> cycleGroups;
    private final List<Set<String>> packageCycleGroups;
    private final List<Violation> violations;
    private final List<SkippedFile> skipped;
    private final Map<String, Map<String, Integer>> impact;

    public ProjectReport(String folder, List<ClassReport> classes, Map<String, RiskScore> scores, List<Dependency> details, List<Finding> findings, List<Outlier> outliers, List<Set<String>> cycleGroups, List<Set<String>> packageCycleGroups, List<Violation> violations, List<SkippedFile> skipped,Map<String, Map<String, Integer>> impact) {
        this.folder = folder;
        this.classes = List.copyOf(classes);
        this.scores = Map.copyOf(scores);
        this.details = List.copyOf(details);
        this.findings = List.copyOf(findings);
        this.outliers = List.copyOf(outliers);
        this.cycleGroups = cycleGroups.stream().map(Set::copyOf).toList();
        this.packageCycleGroups = packageCycleGroups.stream().map(Set::copyOf).toList();
        this.violations = List.copyOf(violations);
        this.skipped = List.copyOf(skipped);
        Map<String, Map<String, Integer>> impactCopy = new HashMap<>();
        impact.forEach((className, affectedClasses) ->
                impactCopy.put(className, Map.copyOf(affectedClasses)));
        this.impact = Map.copyOf(impactCopy);
    }

    public String getFolder() {
        return folder;
    }

    public List<ClassReport> getClasses() {
        return classes;
    }

    public Map<String, RiskScore> getScores() {
        return scores;
    }

    public List<Dependency> getDetails() {
        return details;
    }

    public List<Finding> getFindings() {
        return findings;
    }

    public List<Outlier> getOutliers() {
        return outliers;
    }

    public List<Set<String>> getCycleGroups() {
        return cycleGroups;
    }

    public List<Set<String>> getPackageCycleGroups() {
        return packageCycleGroups;
    }

    public List<Violation> getViolations() {
        return violations;
    }

    public List<SkippedFile> getSkipped() {
        return skipped;
    }

    public Map<String, Map<String, Integer>> getImpact() {
        return impact;
    }

    @Override
    public String toString() {
        return "ProjectReport{" +
                "folder='" + folder + '\'' +
                ", classes=" + classes +
                ", scores=" + scores +
                ", details=" + details +
                ", findings=" + findings +
                ", outliers=" + outliers +
                ", cycleGroups=" + cycleGroups +
                ", packageCycleGroups=" + packageCycleGroups +
                ", violations=" + violations +
                ", skipped=" + skipped +
                ", impact=" + impact +
                '}';
    }
}
