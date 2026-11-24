import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;
import io.javalin.Javalin;

public class ApiServer {
    public static void main(String[] args) {
        Javalin app = Javalin.create(config -> {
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
