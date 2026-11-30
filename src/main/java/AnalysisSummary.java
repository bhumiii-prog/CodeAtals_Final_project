public class AnalysisSummary {
    private final long id;
    private final String label;
    private final String createdAt;
    private final int classCount;
    private final int cycleGroups;
    private final int skippedFiles;
    private final int maxRisk;

    public AnalysisSummary(
            long id,
            String label,
            String createdAt,
            int classCount,
            int cycleGroups,
            int skippedFiles,
            int maxRisk
    ) {
        this.id = id;
        this.label = label;
        this.createdAt = createdAt;
        this.classCount = classCount;
        this.cycleGroups = cycleGroups;
        this.skippedFiles = skippedFiles;
        this.maxRisk = maxRisk;
    }

    public long getId() {
        return id;
    }

    public String getLabel() {
        return label;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public int getClassCount() {
        return classCount;
    }

    public int getCycleGroups() {
        return cycleGroups;
    }

    public int getSkippedFiles() {
        return skippedFiles;
    }

    public int getMaxRisk() {
        return maxRisk;
    }

    @Override
    public String toString() {
        return "AnalysisSummary{" +
                "id=" + id +
                ", label='" + label + '\'' +
                ", createdAt='" + createdAt + '\'' +
                ", classCount=" + classCount +
                ", cycleGroups=" + cycleGroups +
                ", skippedFiles=" + skippedFiles +
                ", maxRisk=" + maxRisk +
                '}';
    }
}
