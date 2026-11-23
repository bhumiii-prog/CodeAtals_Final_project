import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.NodeList;
import com.github.javaparser.ast.body.TypeDeclaration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BugPatternAnalyzer implements Analyzer{
    public static final String NAME="bug-pattern";
    private final List<BugRule> rules;

    public BugPatternAnalyzer() {
        rules =new ArrayList<>();
        rules.add(new EmptyCatchRule());
        rules.add(new UnclosedResourceRule());
        rules.add(new StringEqualsRule());
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public List<Finding> analyze(AnalysisResult result) {
       List<Finding> findings=new ArrayList<>();
       for(CompilationUnit tree:result.getTrees()){
           NodeList<TypeDeclaration<?>> types=tree.getTypes();
           for(TypeDeclaration<?> type:types){
               Optional<String> name=type.getFullyQualifiedName();
               if(name.isEmpty()){
                   continue;
               }
               for(BugRule rule:rules){
                   findings.addAll(rule.check(type,name.get()));
               }
           }
       }
       return findings;
    }
}
