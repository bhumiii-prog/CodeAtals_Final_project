public class Finding {
    private final String analyzer;
    private final String className;
    private final String member;
    private final String metric;
    private final int line;
    private final int value;
    private final String message;

    public Finding(String analyzer, String className, String member, String metric, int line, int value, String message) {
        this.analyzer = analyzer;
        this.className = className;
        this.member = member;
        this.metric = metric;
        this.line = line;
        this.value = value;
        this.message = message;
    }

    public String getAnalyzer() {
        return analyzer;
    }

    public String getClassName() {
        return className;
    }

    public String getMember() {
        return member;
    }

    public String getMetric() {
        return metric;
    }

    public int getLine() {
        return line;
    }

    public int getValue() {
        return value;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return "Finding{" +
                "analyzer='" + analyzer + '\'' +
                ", className='" + className + '\'' +
                ", member='" + member + '\'' +
                ", metric='" + metric + '\'' +
                ", line=" + line +
                ", complexity=" + value +
                ", message='" + message + '\'' +
                '}';
    }
}
