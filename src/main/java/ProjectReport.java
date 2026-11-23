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

    public ProjectReport(String folder, List<ClassReport> classes, Map<String, RiskScore> scores, List<Dependency> details, List<Finding> findings, List<Outlier> outliers, List<Set<String>> cycleGroups, List<Set<String>> packageCycleGroups, List<Violation> violations, List<SkippedFile> skipped) {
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

    @Override
    public String toString() {
        return "ProjectReport{" +
                "folder='" + folder + '\'' +
                ", classes=" + classes.size() +
                ", scores=" + scores.size() +
                ", findings=" + findings.size() +
                ", outliers=" + outliers.size() +
                ", cycleGroups=" + cycleGroups.size() +
                ", packageCycleGroups=" + packageCycleGroups.size() +
                ", violations=" + violations.size() +
                ", skipped=" + skipped.size() +
                '}';
    }
}
