import java.util.*;

public class DependencyGraph {
   private final Map<String,Set<String>> adjacency=new HashMap<>();

   public void addClass(String name){
       adjacency.putIfAbsent(name,new HashSet<>());
   }

   public void addDependency(String from, String to) {
      addClass(from);
      addClass(to);
      adjacency.get(from).add(to);
   }

   public Set<String> getDependencies(String className){
      return adjacency.getOrDefault(className,Set.of());
   }

   public Set<String> getAllClasses(){
      return adjacency.keySet();
   }

   public List<List<String>> findCycles(){
    Deque<String> trail=new ArrayDeque<>();
    Set<String> onTrail=new HashSet<>();
    Set<String> finished=new HashSet<>();
    List<List<String>> results=new ArrayList<>();

       for(String name:getAllClasses()){
           if(!finished.contains(name)){
               visit(name,trail,onTrail,finished,results);
           }
       }
    return results;
   }

    private void visit(String node,Deque<String> trail,Set<String> onTrail,Set<String> finished,List<List<String>> results){
        System.out.println("Visiting "+node);
        trail.addLast(node);
        onTrail.add(node);
        for(String next:getDependencies(node)){
            if(onTrail.contains(next)){
                List<String> path=new ArrayList<>(trail);
                int start=path.indexOf(next);
                List<String> cycle=new ArrayList<>(path);
                cycle.addLast(next);
                results.add(cycle);
                System.out.println("Loop found reached "+next+" again");
            }else if(!finished.contains(next)) {
                visit(next, trail, onTrail, finished, results);
            }
        }
        trail.removeLast();
        onTrail.remove(node);
        finished.add(node);
    }
}

