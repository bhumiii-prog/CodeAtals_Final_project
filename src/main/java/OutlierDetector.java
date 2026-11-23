import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.ToIntFunction;

public class OutlierDetector {
    private static final double Z_THRESHOLD=2.0;
    private static final int MIN_CLASSES=8;
    private static void detectMetric(List<ClassReport> reports, String metric, ToIntFunction<ClassReport> getter,List<Outlier> answer){
        List<Integer> num=new ArrayList<>();
        for(ClassReport r:reports){
            num.add(getter.applyAsInt(r));
        }
        double mean=Statistics.mean(num);
        double stdDev=Statistics.stdDev(num);

        for(ClassReport report:reports){
            int val=getter.applyAsInt(report);
            double zScore=Statistics.zScore(val,mean,stdDev);
            if(zScore>=Z_THRESHOLD){
                answer.add(new Outlier(report.getClass_name(), metric,val,mean,stdDev,zScore," "+metric+ "value "+String.valueOf(val)+" project average "+String.format("%.1f",mean)+",standard deviation "+String.format("%.1f",stdDev)+" z-score "+String.format("%.1f",zScore)+"unusually high compared with the rest of this project"));
            }
        }
    }
    public static List<Outlier> detect(List<ClassReport> report){
      List<Outlier> answers=new ArrayList<>();
      if(report.size()<MIN_CLASSES){
          return answers;
      }
      detectMetric(report,"WMC",ClassReport::getWmc,answers);
      detectMetric(report,"CBO",ClassReport::getCbo,answers);
      detectMetric(report,"fan-in",ClassReport::getFanIn,answers);
      detectMetric(report,"fan-out",ClassReport::getFanOut,answers);

      answers.sort(Comparator.comparingDouble(Outlier::getzScore).reversed().thenComparing(Outlier::getClassName).reversed().thenComparing(Outlier::getMetric));
      return answers;
    }
}
