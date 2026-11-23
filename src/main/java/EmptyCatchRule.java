import com.github.javaparser.ast.body.CallableDeclaration;
import com.github.javaparser.ast.body.TypeDeclaration;
import com.github.javaparser.ast.stmt.CatchClause;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EmptyCatchRule implements BugRule{
    public String getName(){
        return "empty-catch";
    }

    public List<Finding> check(TypeDeclaration<?> type, String className) {
        List<Finding> findings=new ArrayList<>();
        List<CatchClause> catches=type.findAll(CatchClause.class);
        for(CatchClause clause:catches){
            String member;
            Optional<CallableDeclaration> ancestor=clause.findAncestor(CallableDeclaration.class);
            if(ancestor.isPresent()){
                member=ancestor.get().getNameAsString();
            }else{
                member="(intializer)";
            }
            if(clause.getBody().getStatements().isEmpty()){
                findings.add(new Finding(BugPatternAnalyzer.NAME,className,member,getName(),GraphBuilder.lineOf(clause),1,"this catch-block is empty,so the exception is silently ignored."));
            }
        }
        return findings;
    }
}
