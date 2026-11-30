import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

public class ProjectScanner {

    public List<Path> findJavaFiles(String input) throws IOException {
        Path start = Path.of(input).toAbsolutePath().normalize();

        if (!Files.exists(start)) {
            throw new IOException("Path does not exist: " + input);
        }

        if (!Files.isReadable(start)) {
            throw new IOException("Path is not readable: " + input);
        }

        if (Files.isRegularFile(start)) {
            if (start.getFileName().toString()
                    .toLowerCase(java.util.Locale.ROOT)
                    .endsWith(".java")) {
                return List.of(start);
            }

            throw new IOException("Please select a .java file or a project folder.");
        }

        if (!Files.isDirectory(start)) {
            throw new IOException("Path is neither a file nor a directory: " + input);
        }

        try (Stream<Path> files = Files.walk(start)) {
            return files
                    .filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString()
                            .toLowerCase(java.util.Locale.ROOT)
                            .endsWith(".java"))
                    .sorted()
                    .toList();
        }
    }
}
