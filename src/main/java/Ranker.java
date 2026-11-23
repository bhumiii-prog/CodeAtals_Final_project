import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

public class Ranker {
    public static final Comparator<ClassReport> BY_COMPLEXITY=Comparator.comparingInt(ClassReport::getWmc).reversed().thenComparing(ClassReport::getClass_name);
    public static final Comparator<ClassReport> BY_FAN_IN=Comparator.comparingInt(ClassReport::getFanIn).reversed().thenComparing(ClassReport::getClass_name);

    public static Comparator<ClassReport> byRisk(RiskScorer scorer){
       return Comparator.comparingInt((ClassReport report)->scorer.score(report).getTotal()).reversed().thenComparing(ClassReport::getClass_name);
    }
    public static List<ClassReport> topK(List<ClassReport> reports, Comparator<ClassReport> rule,int k){
        PriorityQueue<ClassReport> queue=new PriorityQueue<>(rule);
        for(ClassReport r:reports){
            queue.add(r);
        }
        List<ClassReport> answer=new ArrayList<>();
        while (!queue.isEmpty()&&answer.size()<k){
            ClassReport next=queue.poll();
            answer.add(next);
        }
        return answer;
    }
}
