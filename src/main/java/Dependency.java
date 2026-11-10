public class Dependency {
    private final String source;
    private final String target;
    private final String reason;
    private final DependencyKind kind;
    private final int line;

    Dependency(String source,String target,DependencyKind kind,int line,String reason){
        this.source=source;
        this.target=target;
        this.kind=kind;
        this.line=line;
        this.reason=reason;
    }

    public String getSource() {
        return source;
    }

    public String getTarget() {
        return target;
    }

    public String getReason() {
        return reason;
    }

    public DependencyKind getKind() {
        return kind;
    }

    @Override
    public String toString() {
        return "Dependency{" +
                "source='" + source + '\'' +
                ", target='" + target + '\'' +
                ", reason='" + reason + '\'' +
                ", kind=" + kind +
                ", line=" + line +
                '}';
    }

    public int getLine() {
        return line;
    }
}
