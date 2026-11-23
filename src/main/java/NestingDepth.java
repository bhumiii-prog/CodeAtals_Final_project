
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.stmt.*;
import java.util.Optional;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.expr.MethodCallExpr;

public class NestingDepth {
    private static boolean isControlStatement(Node node) {
        return node instanceof IfStmt
                || node instanceof ForStmt
                || node instanceof ForEachStmt
                || node instanceof WhileStmt
                || node instanceof DoStmt
                || node instanceof SwitchStmt
                || node instanceof TryStmt;
    }

    private static boolean isLoop(Node node) {
        return node instanceof ForStmt
                || node instanceof ForEachStmt
                || node instanceof WhileStmt
                || node instanceof DoStmt;
    }

    public static int maxDepth(Node method) {
        int best = 0;

        for (Statement statement : method.findAll(Statement.class)) {
            if (!isControlStatement(statement)) {
                continue;
            }

            int depth = 1;
            Node current = statement;

            while (current != method) {
                Optional<Node> parentOptional = current.getParentNode();
                if (parentOptional.isEmpty()) {
                    break;
                }
                Node parent = parentOptional.get();

                if (parent == method) {
                    break;
                }

                if (isControlStatement(parent)) {
                    boolean isElseIf = false;

                    if (parent instanceof IfStmt) {
                        IfStmt parentIf = (IfStmt) parent;

                        Optional<Statement> elseBranch = parentIf.getElseStmt();

                        isElseIf = elseBranch.isPresent()
                                && elseBranch.get() == current;
                    }

                    if (!isElseIf) {
                        depth++;
                    }
                }

                current = parent;
            }

            best = Math.max(best, depth);
        }

        return best;
    }

    public static int maxLoopDepth(Node method) {
        int best = 0;
        for (Node loop : method.findAll(Node.class)) {
            if (!isLoop(loop)) {
                continue;
            }
            int depth = 1;
            Node current = loop;
            while (current != method) {
                Optional<Node> parentOptional = current.getParentNode();
                if (parentOptional.isEmpty()) {
                    break;
                }
                Node parent = parentOptional.get();
                if (parent == method) {
                    break;
                }
                if (isLoop(parent)) {
                    depth++;
                }
                current = parent;
            }
            best = Math.max(best, depth);
        }
        return best;
    }

    public static boolean callsItself(MethodDeclaration method) {
        String methodName = method.getNameAsString();
        for (MethodCallExpr call : method.findAll(MethodCallExpr.class)) {
            if (!call.getNameAsString().equals(methodName)) {
                continue;
            }

            Optional<Node> scope = call.getScope().map(s -> (Node) s);
            if (scope.isEmpty() || scope.get().toString().equals("this")) {
                return true;
            }
        }
        return false;
    }
}

