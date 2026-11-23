import java.util.List;

public class RiskScore {
    private final int total;
    private final List<RiskFactor> factors;

    public RiskScore(int total, List<RiskFactor> factors) {
        this.total = total;
        this.factors = List.copyOf(factors);
    }

    public int getTotal() {
        return total;
    }

    public List<RiskFactor> getFactors() {
        return factors;
    }
}
