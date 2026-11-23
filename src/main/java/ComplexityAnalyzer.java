import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.NodeList;
import com.github.javaparser.ast.body.ConstructorDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.TypeDeclaration;
import com.github.javaparser.ast.expr.BinaryExpr;
import com.github.javaparser.ast.expr.ConditionalExpr;
import com.github.javaparser.ast.stmt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ComplexityAnalyzer implements Analyzer {
    private static final int LOW_COMPLEXITY_MAX=10;
    private static final int MODERATE_COMPLEXITY_MAX=20;

    static String complexityMessage(int complexity){
        if(complexity<LOW_COMPLEXITY_MAX){
            return "Low complexity signal";
        } else if (complexity<=MODERATE_COMPLEXITY_MAX){
            return "Moderate complexity signal";
        }else{
            return "High complexity signal";
        }
    }
    private static int complexityOf(Node n1){
       int complexity=1;

       complexity+=n1.findAll(IfStmt.class).size();
       complexity+=n1.findAll(ForStmt.class).size();
       complexity+=n1.findAll(ForEachStmt.class).size();
       complexity+=n1.findAll(WhileStmt.class).size();
       complexity+=n1.findAll(DoStmt.class).size();
       complexity+=n1.findAll(CatchClause.class).size();
       complexity+=n1.findAll(ConditionalExpr.class).size();

       for(SwitchEntry entry:n1.findAll(SwitchEntry.class)){
           if(!entry.getLabels().isEmpty()){
               complexity++;
           }
        }

       for(BinaryExpr expr:n1.findAll(BinaryExpr.class)){
           BinaryExpr.Operator operator=expr.getOperator();
           if(operator==BinaryExpr.Operator.AND || operator== BinaryExpr.Operator.OR){
               complexity++;
           }
       }
       return complexity;
    }

    public String getName(){
        return "complexity";
    }

    public List<Finding> analyze(AnalysisResult result){
        List<Finding> member=new ArrayList<>();
        for(CompilationUnit tree:result.getTrees()){
            NodeList<TypeDeclaration<?>> types=tree.getTypes();
            for(TypeDeclaration<?> type:types){
                int total=0;
               Optional<String> name=type.getFullyQualifiedName();
               if(name.isEmpty()){
                   continue;
               }
              for(MethodDeclaration method:type.findAll(MethodDeclaration.class)) {
                  if (method.getBody().isEmpty()) {
                      continue;
                  }
                  int complexity = complexityOf(method);
                  total += complexity;

                  member.add(new Finding(getName(),name.get(),method.getSignature().asString(),"cyclomatic",GraphBuilder.lineOf(method),complexity,complexityMessage(complexity)));
              }
              for(ConstructorDeclaration cons:type.findAll(ConstructorDeclaration.class)){
                  if(cons.getBody().isEmpty()){
                      continue;
                  }
                  int complexity=complexityOf(cons);
                  total+=complexity;
                  member.add(new Finding(getName(),name.get(),cons.getSignature().asString(),"cyclomatic",GraphBuilder.lineOf(cons),complexity,complexityMessage(complexity)));
              }
              member.add(new Finding(getName(),name.get(),"","WMC",GraphBuilder.lineOf(type),total,complexityMessage(total)));
            }
        }
        return member;
    }
}
