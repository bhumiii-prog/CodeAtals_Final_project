import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

public class CouplingAnalyzer implements Analyzer{
    public String getName(){
        return "coupling";
    }

    public List<Finding> analyze(AnalysisResult result){
        List<Finding> findings=new ArrayList<>();
        DependencyGraph graph= result.getGraph();
        for(String name:graph.getAllClasses()){
            int fan_in=graph.fanIn(name);
            findings.add(new Finding(getName(),name,"","fan-in",0,fan_in,"Number of classes that depends on this class:"+fan_in));

            int fan_out=graph.fanOut(name);
            findings.add(new Finding(getName(),name,"","fan-out",0,fan_out,"Number of classes this class depends on:"+fan_out));

            TreeSet<String> coupledClasses=new TreeSet<>();
            coupledClasses.addAll(graph.getDependencies(name));
            coupledClasses.addAll(graph.getDependents(name));
            int CBO=coupledClasses.size();
            findings.add(new Finding(getName(),name,"","CBO",0,CBO,"Number of distinct classes connected to this class in either direction:"+CBO));
        }
        return findings;
    }
}
