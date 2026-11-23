import com.github.javaparser.ast.body.CallableDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.TypeDeclaration;
import com.github.javaparser.ast.expr.Expression;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.expr.ObjectCreationExpr;
import com.github.javaparser.ast.stmt.ReturnStmt;
import com.github.javaparser.ast.stmt.TryStmt;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UnclosedResourceRule implements BugRule{
    private static final List<String> RESOURCE_TYPE=List.of("FileReader", "FileWriter", "FileInputStream"," FileOutputStream");
    public String getName(){
        return"unclosed-resource";
    }

    @Override
    public List<Finding> check(TypeDeclaration<?> type, String className) {
        List<Finding> findings=new ArrayList<>();
        for(ObjectCreationExpr e:type.findAll(ObjectCreationExpr.class)){
            if(!RESOURCE_TYPE.contains(e.getType().getNameAsString())){
                continue;
            }
            Optional<ReturnStmt> ancestor=e.findAncestor(ReturnStmt.class);
            if(ancestor.isPresent()){
                continue;
            }
            Optional<TryStmt> parent=e.findAncestor(TryStmt.class);
            if(parent.isPresent()){
                for(Expression expr:parent.get().getResources()){
                    if(expr.isAncestorOf(e)||expr==e){
                        continue;
                    }
                }
            }
            Optional<CallableDeclaration> callable=e.findAncestor(CallableDeclaration.class);
            String member="(initializer)";
            if(callable.isPresent()){
                member=callable.get().getNameAsString();
               boolean hasClose=callable.get().findAll(MethodCallExpr.class).stream().anyMatch(methodCallExpr -> methodCallExpr.getNameAsString().equals("close"));
               if(hasClose){
                   continue;
               }
            }
            findings.add(new Finding(BugPatternAnalyzer.NAME,className,member,getName(),GraphBuilder.lineOf(e),1,"a file is opened here,but never closed in this method"));
        }
        return findings;
    }
}
