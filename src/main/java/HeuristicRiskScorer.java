import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class HeuristicRiskScorer implements RiskScorer{
    private static final int WMC_WEIGHT=25;
    private static final int CBO_WEIGHT=20;
    private static final int SMELL_WEIGHT=15;
    private static final int BUG_WEIGHT=25;
    private static final int CYCLE_WEIGHT=15;
    private static final int WMC_CAP=50;
    private static final int CBO_CAP=50;
    private static final int SMELL_CAP=50;
    private static final int BUG_CAP=50;

    private double points(int value,int cap,int weight){
        return Math.min(weight*(double)value/cap,weight);
    }

    @Override
    public RiskScore score(ClassReport report) {
        List<RiskFactor> risk=new ArrayList<>();
        double complxtypts=points(report.getWmc(), WMC_CAP,WMC_WEIGHT);
        double couplingpts=points(report.getCbo(), CBO_CAP,CBO_WEIGHT);
        double smellpts=points(report.getSmellCount(), SMELL_CAP,SMELL_WEIGHT);
        double bugpts=points(report.getBugCount(), BUG_CAP,BUG_WEIGHT);
        int point;
        if(report.isInCycle()){
            point=CYCLE_WEIGHT;
        }else{
            point=0;
        }
        if(complxtypts>0){
           risk.add(new RiskFactor("complexity", report.getWmc(), complxtypts,"complexity(WMC) is "+report.getWmc()+",adds "+String.format("%.1f",complxtypts)+" points"));
        }
        if(couplingpts>0){
            risk.add(new RiskFactor("coupling", report.getCbo(), couplingpts,"coupling(CBO) is "+report.getCbo()+",adds "+String.format("%.1f",couplingpts)+" points"));
        }
        if(smellpts>0){
            risk.add(new RiskFactor("smells", report.getSmellCount(), smellpts,"Smell is "+report.getSmellCount()+",adds "+String.format("%.1f",smellpts)+" points"));
        }
        if(bugpts>0){
            risk.add(new RiskFactor("bug-patterns", report.getBugCount(),bugpts,"Bug pattern is "+report.getBugCount()+",adds "+String.format("%.1f",bugpts)+" points"));
        }
        risk.add(new RiskFactor("cycle", 1, point,
                "Cycle is " + (report.isInCycle() ? 1 : 0)
                        + ", adds " + String.format("%.1f", (double) point)
                        + " points"));

        risk.sort(Comparator.comparingDouble(RiskFactor::getPoints).reversed());
        int total=Math.min((int)Math.round(complxtypts+couplingpts+smellpts+bugpts+point),100);

        return new RiskScore(total,risk);
    }
}
