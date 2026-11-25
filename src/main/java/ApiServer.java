import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;

public class ApiServer {
    public static void main(String[] args) {
        Javalin app = Javalin.create(config -> {
            config.staticFiles.add("/static", Location.CLASSPATH);

            config.http.maxRequestSize = 25L * 1024 * 1024;

            config.jetty.multipartConfig.maxFileSize(
                    20L, io.javalin.config.SizeUnit.MB
            );

            config.jetty.multipartConfig.maxTotalRequestSize(
                    25L, io.javalin.config.SizeUnit.MB
            );
            config.routes.post("/api/upload-analyze", ctx -> {
                if (!ctx.isMultipartFormData()) {
                    ctx.status(400).json(
                            Map.of("error", "Please upload files using multipart form data")
                    );
                    return;
                }

                var files = ctx.uploadedFiles("files");

                if (files.isEmpty()) {
                    ctx.status(400).json(
                            Map.of("error", "No files were uploaded")
                    );
                    return;
                }

                List<String> names = files.stream()
                        .map(file -> file.filename()
                                .replace("\\", "/"))
                        .map(name -> name.substring(name.lastIndexOf("/") + 1))
                        .toList();

                ctx.json(Map.of(
                        "message", "Files received successfully",
                        "files", names
                ));
            });
            config.routes.get("/api/analyze", ctx -> {
                String folder = ctx.queryParam("folder");

                if (folder == null || folder.isBlank()) {
                    ctx.status(400).json(
                            Map.of("error", "Missing folder parameter")
                    );
                    return;
                }

                Path requestedPath = Path.of(folder).normalize();
                Path samplesPath = Path.of("samples").toAbsolutePath().normalize();
                Path absoluteRequestedPath = requestedPath.toAbsolutePath().normalize();

                if (!absoluteRequestedPath.startsWith(samplesPath)) {
                    ctx.status(400).json(
                            Map.of("error", "folder must be inside samples")
                    );
                    return;
                }

                RuleEngine ruleEngine = new RuleEngine();
                ruleEngine.addRule(new MaxFanOutRule(15));
                ruleEngine.addRule(new PackageCycleRule());

                AnalysisService service = new AnalysisService();

                try {
                    ProjectReport report = service.analyze(
                            absoluteRequestedPath.toString(),
                            ruleEngine
                    );

                    ctx.json(report);

                } catch (IOException e) {
                    ctx.status(400).json(
                            Map.of("error", "Could not analyze folder: " + folder)
                    );
                }

            });
        }).start(7071);

    }
}
