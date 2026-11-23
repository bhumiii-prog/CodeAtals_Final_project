public class RiskFactor {
    private final String name;
    private final int value;
    private final double points;
    private final String explanation;

    public RiskFactor(String name, int value, double points, String explanation) {
        this.name = name;
        this.value = value;
        this.points = points;
        this.explanation = explanation;
    }

    public String getName() {
        return name;
    }

    public int getValue() {
        return value;
    }

    public double getPoints() {
        return points;
    }

    public String getExplanation() {
        return explanation;
    }

    @Override
    public String toString() {
        return "RiskFactor{" +
                "name='" + name + '\'' +
                ", value=" + value +
                ", points=" + points +
                ", explanation='" + explanation + '\'' +
                '}';
    }
}
