public class Outlier {
    private final String className;
    private final String metric;
    private final int value;
    private final double mean;
    private final double stdDev;
    private final double zScore;
    private final String message;

    public Outlier(String className, String metric, int value, double mean, double stdDev, double zScore, String message) {
        this.className = className;
        this.metric = metric;
        this.value = value;
        this.mean = mean;
        this.stdDev = stdDev;
        this.zScore = zScore;
        this.message = message;
    }

    public String getClassName() {
        return className;
    }

    public String getMetric() {
        return metric;
    }

    public int getValue() {
        return value;
    }

    public double getMean() {
        return mean;
    }

    public double getStdDev() {
        return stdDev;
    }

    public double getzScore() {
        return zScore;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return "Outlier{" +
                "className='" + className + '\'' +
                ", metric='" + metric + '\'' +
                ", value=" + value +
                ", mean=" + mean +
                ", stdDev=" + stdDev +
                ", zScore=" + zScore +
                ", message='" + message + '\'' +
                '}';
    }
}
