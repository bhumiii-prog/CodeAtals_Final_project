public class Violation {
    private final String ruleName;
    private final String source;
    private final String target;
    private final int line;
    private final String message;

    public Violation(String ruleName, String source, String target, int line, String message) {
        this.ruleName = ruleName;
        this.source = source;
        this.target = target;
        this.line = line;
        this.message = message;
    }

    public String getRuleName() {
        return ruleName;
    }

    public String getSource() {
        return source;
    }

    public String getTarget() {
        return target;
    }

    public int getLine() {
        return line;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return "Violation{" +
                "ruleName='" + ruleName + '\'' +
                ", source='" + source + '\'' +
                ", target='" + target + '\'' +
                ", line=" + line +
                ", message='" + message + '\'' +
                '}';
    }
}
