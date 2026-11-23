
import java.util.ArrayList;
import java.util.List;

public class AnalyzerFactory {
    private static final List<String> NAMES = List.of("complexity", "coupling", "smell", "loop-hint",BugPatternAnalyzer.NAME);

    public static Analyzer create(String name) {
        switch (name) {
            case "complexity": return new ComplexityAnalyzer();
            case "coupling": return new CouplingAnalyzer();
            case "smell": return new SmellAnalyzer();
            case "loop-hint": return new LoopHintAnalyzer();
            case "bug-pattern":return new BugPatternAnalyzer();
            default: throw new UnknownAnalyzerException("Unknown analyzer: " + name + ". Valid analyzers: " + NAMES);
        }
    }

    public static List<String> names() {
        return NAMES;
    }

    public static List<Analyzer> createAll() {
        List<Analyzer> analyzers = new ArrayList<>();
        for (String name : names()) {
            analyzers.add(create(name));
        }
        return analyzers;
    }
}

