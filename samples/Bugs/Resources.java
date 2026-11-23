import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

class Resources {
    // Expected: 1 unclosed-resource finding
    void leak(String path) throws IOException {
        FileReader reader = new FileReader(path);
        reader.read();
    }
    // Expected: 0 findings
    void closed(String path) throws IOException {
        FileReader reader = new FileReader(path);
        reader.close();
    }
    // Expected: 0 findings
    void twr(String path) throws IOException {
        try (FileReader reader = new FileReader(path)) {
            reader.read();
        }
    }
    // Expected: 0 findings
    void wrapped(String path) throws IOException {
        try (BufferedReader reader =
                     new BufferedReader(new FileReader(path))) {
            reader.readLine();
        }
    }
    // Expected: 1 finding on new FileReader(path)
    void wrappedLeak(String path) throws IOException {
        BufferedReader reader =
                new BufferedReader(new FileReader(path));
        reader.readLine();
    }
    // Expected: 0 findings
    FileReader returned(String path) throws IOException {
        return new FileReader(path);
    }
    // Expected: 0 findings
    void notResource() {
        StringBuilder builder = new StringBuilder();
        builder.append("hello");
    }
}
