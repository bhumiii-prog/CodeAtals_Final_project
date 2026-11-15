public class PackageAnalyzer {

    public static String packageOf(String class_name){
        int index=class_name.lastIndexOf('.');
        if(index==-1){
            return "(default)";
        }else{
            return class_name.substring(0,index);
        }
    }

    public static DependencyGraph buildPackageGraph(DependencyGraph d){
        DependencyGraph packageGraph=new DependencyGraph();

        for(String className:d.getAllClasses()){
            String packageName=packageOf(className);
            packageGraph.addClass(packageName);
        }

        for(String name:d.getAllClasses()){
            String sourceName=packageOf(name);
            for(String dependency:d.getDependencies(name)){
                String targetName=packageOf(dependency);

                if(!sourceName.equals(targetName)){
                    packageGraph.addDependency(sourceName,targetName);
                }
            }
        }
        return packageGraph;
    }
}


