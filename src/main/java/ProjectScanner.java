import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toList;

public class ProjectScanner {
    public List<Path> findJavaFiles(String folder) throws IOException {

        Path start=Path.of(folder);
         try (Stream<Path> files= Files.walk(start)){
            return files.filter(path ->path.toString().endsWith(".java")).toList();

         }



    }
}
