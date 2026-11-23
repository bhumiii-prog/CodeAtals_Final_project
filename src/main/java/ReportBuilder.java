import java.util.*;

public class ReportBuilder {
    public static List<ClassReport> build(AnalysisResult result,List<Finding> findings){
        Map<String, Map<String,Integer>> map=new HashMap<>();
        List<ClassReport> reports=new ArrayList<>();
        DependencyGraph graph=result.getGraph();
        for(Finding finding:findings){
            if(finding.getMember()==null||finding.getMember().isEmpty()){
                String className=finding.getClassName();
                String metric=finding.getMetric();
                map.putIfAbsent(className,new HashMap<>());
                map.get(className).put(metric,finding.getValue());
            }
        }

        Map<String,Integer> smell=new HashMap<>();
        for(Finding finding:findings){
            if(finding.getMetric().equals("long-method")||finding.getMetric().equals("large-class")||finding.getMetric().equals("deep-nesting")){
                String classname=finding.getClassName();
                smell.putIfAbsent(classname, smell.getOrDefault(classname,0)+1);
            }
        }

        for(String name:graph.getAllClasses()){
            Map<String,Integer> classMetrics=map.getOrDefault(name,new HashMap<>());
            int wmc=classMetrics.getOrDefault("wmc",0);
            int fanIn=classMetrics.getOrDefault("fan-in",0);
            int fanOut=classMetrics.getOrDefault("fan-out",0);
            int cbo=classMetrics.getOrDefault("cbo",0);
            int smellCount=smell.getOrDefault(name,0);
            boolean inCycle=graph.classesInCycles().contains(name);
            ClassReport report=new ClassReport(name,wmc,fanIn,fanOut,cbo,smellCount,inCycle,classMetrics.getOrDefault(name,0)+1);
            reports.add(report);
        }
        Comparator<ClassReport> comparator=new Comparator<ClassReport>() {
            @Override
            public int compare(ClassReport o1, ClassReport o2) {
                return Integer.compare(o1.getWmc(),o2.getWmc());
            }
        };

        Collections.sort(reports,comparator);
        return reports;
    }
}
