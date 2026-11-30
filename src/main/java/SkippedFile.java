
import java.nio.file.Path;

public class SkippedFile {
    private final Path path;
    private final int line;
    private final int column;
    private final String message;
    private final String sourceLine;

    public SkippedFile(Path path, int line, int column, String message, String sourceLine) {
        this.path = path;
        this.line = line;
        this.column = column;
        this.message = message;
        this.sourceLine = sourceLine;
    }

    public String getPath() {
        return path.toString();
    }

    public int getLine() {
        return line;
    }

    public int getColumn() {
        return column;
    }

    public String getMessage() {
        return message;
    }

    public String getSourceLine() {
        return sourceLine;
    }

    @Override
    public String toString() {
        return "SkippedFile{" +
                "path=" + path +
                ", line=" + line +
                ", column=" + column +
                ", message='" + message + '\'' +
                ", sourceLine='" + sourceLine + '\'' +
                '}';
    }
}
