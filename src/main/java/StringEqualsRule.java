import com.github.javaparser.ast.body.CallableDeclaration;
import com.github.javaparser.ast.body.TypeDeclaration;
import com.github.javaparser.ast.expr.BinaryExpr;
import com.github.javaparser.ast.expr.StringLiteralExpr;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StringEqualsRule implements BugRule{
    @Override
    public String getName() {
        return "string-equals";
    }

    @Override
    public List<Finding> check(TypeDeclaration<?> type, String className) {
        List<Finding> findings=new ArrayList<>();
        for(BinaryExpr b:type.findAll(BinaryExpr.class)){
            if(b.getOperator()==BinaryExpr.Operator.EQUALS||b.getOperator()==BinaryExpr.Operator.NOT_EQUALS){
                continue;
            }
            if(b.getLeft() instanceof StringLiteralExpr||b.getRight() instanceof StringLiteralExpr){
                continue;
            }
            Optional<CallableDeclaration> ancestor=b.findAncestor(CallableDeclaration.class);
            String member="(initializer)";
            if(ancestor.isPresent()){
                member=ancestor.get().getNameAsString();
            }
            findings.add(new Finding(BugPatternAnalyzer.NAME,className,member,getName(),GraphBuilder.lineOf(b),1,"text is compared to ==;use .equals() instead"));
        }
        return findings;
    }
}
