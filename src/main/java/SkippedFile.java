import java.nio.file.Path;

public class SkippedFile {
    private final Path path;
    private final int line;
    private final int column;
    private final String message;

    public SkippedFile(Path path, int line, int column, String message) {
        this.path = path;
        this.line = line;
        this.column = column;
        this.message = message;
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

    @Override
    public String toString() {
        return "SkippedFile{" +
                "path=" + path +
                ", line=" + line +
                ", column=" + column +
                "\n, message='" + message + '\'' +
                '}';
    }
}
