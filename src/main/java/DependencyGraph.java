import java.util.*;

public class DependencyGraph {
   private final Map<String,Set<String>> adjacency=new HashMap<>();
   private final List<Dependency> details=new ArrayList<>();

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

    public void addDetailed(Dependency d){
       addDependency(d.getSource(),d.getTarget());
       details.addLast(d);
    }

    public List<Dependency> getDetails(String sourceName){
       List<Dependency> answer=new ArrayList<>();
       for(Dependency name:details){
           if(name.getSource().equals(sourceName)){
               answer.addLast(name);
           }
       }
       return answer;
    }

    public List<Dependency> getAllDetails() {
        return new ArrayList<>(details);
    }

    public Set<String> getDependents(String class_name){
       Set<String> answer=new HashSet<>();
       for(String s:getAllClasses()){
           Set<String> dependency=getDependencies(s);
           if(dependency.contains(class_name)){
               answer.add(s);
           }
       }
       return answer;
    }

    public int fanIn(String class_name){
       return getDependents(class_name).size();
    }

    public int fanOut(String class_name){
        return getDependencies(class_name).size();
    }

    public Map<String,Integer> getImpact(String class_name){
       Map<String,Integer> answer=new HashMap<>();
       Deque<String> waiting=new ArrayDeque<>();
       if(!getAllClasses().contains(class_name)){
           return answer;
       }
        waiting.addLast(class_name);

       while(!waiting.isEmpty()){
           String current= waiting.removeFirst();
           int currentRing;
           if(current.equals(class_name)){
               currentRing=0;
           }else{
               currentRing=answer.get(current);
           }
           for(String dependent:getDependents(current)){
               if(!dependent.equals(class_name) && !answer.containsKey(dependent)){
                   answer.put(dependent,currentRing+1);
                   waiting.addLast(dependent);
               }
           }
       }
       return answer;
    }


    public List<String> finishOrder() {
        Set<String> visited = new HashSet<>();
        List<String> order = new ArrayList<>();
        for (String node : new TreeSet<>(getAllClasses())) {
            if (!visited.contains(node)) {
                finishVisit(node, visited, order);
            }
        }
        return order;
    }

    private void finishVisit(String node, Set<String> visited, List<String> order) {
        visited.add(node);
        for (String next : new TreeSet<>(getDependencies(node))) {
            if (!visited.contains(next)) {
                finishVisit(next, visited, order);
            }
        }
        order.add(node);
    }

    public List<Set<String>> stronglyConnectedGroups() {
        List<String> reversedOrder = new ArrayList<>(finishOrder());
        Collections.reverse(reversedOrder);
        Set<String> assigned = new HashSet<>();
        List<Set<String>> groups = new ArrayList<>();

        for (String node : reversedOrder) {
            if (!assigned.contains(node)) {
                Set<String> group = new TreeSet<>();
                collectGroup(node, assigned, group);
                groups.add(group);
            }
        }
        return groups;
    }

    private void collectGroup(String node, Set<String> assigned, Set<String> group) {
        assigned.add(node);
        group.add(node);

        for (String dependent : new TreeSet<>(getDependents(node))) {
            if (!assigned.contains(dependent)) {
                collectGroup(dependent, assigned, group);
            }
        }
    }

    public Set<String> classesInCycles() {
        Set<String> answer = new TreeSet<>();
        for (Set<String> group : stronglyConnectedGroups()) {
            if (group.size() > 1) {
                answer.addAll(group);
            }
        }
        return answer;
    }

    public List<Set<String>> cycleGroups() {
        List<Set<String>> answer = new ArrayList<>();
        for (Set<String> group : stronglyConnectedGroups()) {
            if (group.size() > 1) {
                answer.add(group);
            }
        }
        return answer;
    }

    public List<String> shortestPath(String from, String to) {
        if (!getAllClasses().contains(from)
                || !getAllClasses().contains(to)) {
            return new ArrayList<>();
        }

        if (from.equals(to)) {
            return new ArrayList<>(List.of(from));
        }
        Deque<String> queue = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();
        Map<String, String> cameFrom = new HashMap<>();
        queue.addLast(from);
        visited.add(from);

        while (!queue.isEmpty()) {
            String current = queue.removeFirst();
            for (String next : new TreeSet<>(getDependencies(current))) {
                if (!visited.contains(next)) {
                    visited.add(next);
                    cameFrom.put(next, current);
                    if (next.equals(to)) {
                        return buildPath(cameFrom, from, to);
                    }
                    queue.addLast(next);
                }
            }
        }
        return new ArrayList<>();
    }

    private List<String> buildPath(Map<String, String> cameFrom, String from, String to) {
        List<String> path = new ArrayList<>();
        String current = to;
        path.add(current);

        while (!current.equals(from)) {
            current = cameFrom.get(current);
            path.add(current);
        }
        Collections.reverse(path);
        return path;
    }
}

