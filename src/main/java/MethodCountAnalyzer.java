import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.NodeList;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.TypeDeclaration;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MethodCountAnalyzer implements Analyzer{
    public String getName(){
        return "method_count";
    }

    public List<Finding> analyze(AnalysisResult result){
        List<Finding> methodCount=new ArrayList<>();
       for(CompilationUnit t: result.getTrees()){
          NodeList<TypeDeclaration<?>> types=t.getTypes();
          for(TypeDeclaration<?> type:types){
              Optional<String> n=type.getFullyQualifiedName();
              if(n.isPresent()){
                  String name=n.get();
                  List<MethodDeclaration> method=type.getMethods();
                  int count= method.size();
                  Finding member=new Finding(getName(),name,"","methods",GraphBuilder.lineOf(type),count,name+" has "+count+" methods.");
                  methodCount.addLast(member);
              }
          }
      }
       return methodCount;
    }
}
