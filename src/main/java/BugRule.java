import com.github.javaparser.ast.body.TypeDeclaration;

import java.util.List;

public interface BugRule {
    String getName();
    List<Finding> check(TypeDeclaration<?> type,String className);
}
