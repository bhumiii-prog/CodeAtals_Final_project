import java.util.List;

public class Statistics {

    static final double EPSILON = 0.000000001;

    public static double mean(List<? extends Number> num) {
        if (num.isEmpty()) {
            return 0.0;
        }

        double sum = num.stream()
                .mapToDouble(Number::doubleValue)
                .sum();

        return sum / num.size();
    }

    public static double stdDev(List<? extends Number> num) {
        if (num.isEmpty()) {
            return 0.0;
        }

        double average = mean(num);
        double sum = 0.0;

        for (Number i : num) {
            double x = i.doubleValue() - average;
            double y = x * x;
            sum += y;
        }

        return Math.sqrt(sum / num.size());
    }

    public static double zScore(double val, double mean, double std) {
        if (std < EPSILON) {
            return 0.0;
        }

        return (val - mean) / std;
    }
}