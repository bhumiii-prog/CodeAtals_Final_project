import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;

public class ApiServer {
    private static final int MAX_FILES = 2000;
    private static final long MAX_FILE_BYTES = 1_000_000L;
    private static final long MAX_TOTAL_BYTES = 20_000_000L;

    public static void main(String[] args) {
        AnalysisStore analysisStore = new AnalysisStore();
        try {
            analysisStore.init();
        } catch (java.sql.SQLException e) {
            throw new RuntimeException("Could not initialize CodeAtlas database.", e);
        }
        Javalin app = Javalin.create(config -> {
            config.staticFiles.add("/static", Location.CLASSPATH);

            config.http.maxRequestSize = 21L * 1024 * 1024;

            config.jetty.multipartConfig.maxFileSize(
                    1L, io.javalin.config.SizeUnit.MB
            );

            config.jetty.multipartConfig.maxTotalRequestSize(
                    21L, io.javalin.config.SizeUnit.MB
            );

            config.routes.post("/api/upload", ctx -> {
                if (!ctx.isMultipartFormData()) {
                    ctx.status(400).json(
                            Map.of("error", "Please upload Java files using multipart form data.")
                    );
                    return;
                }

                var files = ctx.uploadedFiles("files");
                var paths = ctx.formParams("paths");

                if (files.size() > MAX_FILES) {
                    ctx.status(413).json(
                            Map.of("error", "Too many uploaded files. Maximum: " + MAX_FILES)
                    );
                    return;
                }


                if (files.isEmpty()) {
                    ctx.status(400).json(Map.of("error", "No Java files were uploaded."));
                    return;
                }

                if (files.size() != paths.size()) {
                    ctx.status(400).json(
                            Map.of("error", "Uploaded files and their paths do not match.")
                    );
                    return;
                }

                Path tempRoot = null;

                try {
                    tempRoot = Files.createTempDirectory("codeatlas-upload-");
                    long totalBytes = 0;
                    int savedJavaFiles = 0;
                    int ignoredFiles = 0;
                    Set<String> seenPaths = new HashSet<>();

                    for (int i = 0; i < files.size(); i++) {
                        var uploadedFile = files.get(i);
                        long fileSize = uploadedFile.size();

                        if (fileSize > MAX_FILE_BYTES) {
                            ctx.status(413).json(
                                    Map.of("error", "An uploaded file exceeds the size limit.")
                            );
                            return;
                        }
                        totalBytes += fileSize;

                        if (totalBytes > MAX_TOTAL_BYTES) {
                            ctx.status(413).json(
                                    Map.of("error", "Total uploaded files exceed the size limit.")
                            );
                            return;
                        }

                        String relativeName = paths.get(i);
                        String normalizedName = relativeName == null
                                ? ""
                                : relativeName.replace('\\', '/');

                        if (hasUnsafePathSyntax(normalizedName)) {
                            ctx.status(400).json(
                                    Map.of("error", "Invalid uploaded file path.")
                            );
                            return;
                        }
                        String pathKey = normalizedName.toLowerCase(
                                java.util.Locale.ROOT
                        );

                        if (!seenPaths.add(pathKey)) {
                            ctx.status(400).json(
                                    Map.of("error", "Duplicate uploaded file path.")
                            );
                            return;
                        }
                        if (!normalizedName.toLowerCase(java.util.Locale.ROOT).endsWith(".java")) {
                            ignoredFiles++;
                            continue;
                        }

                        Path relativePath = cleanPath(normalizedName);

                        if (relativePath == null) {
                            ctx.status(400).json(
                                    Map.of("error", "Invalid uploaded file path.")
                            );
                            return;
                        }


                        Path destination = tempRoot.resolve(relativePath).normalize();

                        if (!destination.startsWith(tempRoot)) {
                            ctx.status(400).json(
                                    Map.of("error", "Invalid uploaded file path.")
                            );
                            return;
                        }

                        Files.createDirectories(destination.getParent());

                        try (InputStream input = uploadedFile.content()) {
                            Files.copy(input, destination);
                            savedJavaFiles++;
                        }
                    }
                    if (savedJavaFiles == 0) {
                        ctx.status(400).json(
                                Map.of(
                                        "error", "No Java files found.",
                                        "ignoredFiles", ignoredFiles
                                )
                        );
                        return;
                    }

                    RuleEngine ruleEngine = new RuleEngine();
                    ruleEngine.addRule(new MaxFanOutRule(15));
                    ruleEngine.addRule(new PackageCycleRule());

                    AnalysisService service = new AnalysisService();
                    String label = paths.stream()
                            .filter(p -> p != null && p.toLowerCase().endsWith(".java"))
                            .map(p -> Path.of(p.replace('\\', '/')).getFileName().toString())
                            .findFirst()
                            .orElse("Uploaded Java Project");

                    String firstUploadedPath = paths.get(0).replace('\\', '/');
                    int firstSlash = firstUploadedPath.indexOf('/');

                    if (firstSlash > 0) {
                        String candidateName = firstUploadedPath.substring(0, firstSlash);
                        boolean allFilesShareRoot = paths.stream().allMatch(uploadPath ->
                                uploadPath != null &&
                                        uploadPath.replace('\\', '/').startsWith(candidateName + "/")
                        );

                        if (allFilesShareRoot) {
                            label = candidateName;
                        }
                    }

                    ProjectReport report = service.analyze(
                            tempRoot,
                            label,
                            ruleEngine
                    );
                    try {
                        analysisStore.save(label, report);
                    } catch (Exception saveError) {
                        System.err.println(
                                "Could not save uploaded analysis: "
                                        + saveError.getMessage()
                        );
                    }

                    ctx.json(report);

                } catch (java.nio.file.FileAlreadyExistsException e) {
                    ctx.status(400).json(
                            Map.of("error", "Duplicate uploaded file path.")
                    );
                }
                catch (IOException e) {
                    System.err.println("Upload analysis failed: " + e.getMessage());

                    ctx.status(400).json(
                            Map.of("error", "Could not read the uploaded files.")
                    );
                } finally {
                    deleteTree(tempRoot);
                }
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
                            absoluteRequestedPath, folder, ruleEngine
                    );

                    try {
                        analysisStore.save(folder, report);
                    } catch (Exception saveError) {
                        System.err.println(
                                "Could not save analysis history: "
                                        + saveError.getMessage()
                        );
                    }

                    ctx.json(report);
                } catch (IOException e) {
                    ctx.status(400).json(
                            Map.of("error", "Could not analyze folder: " + folder)
                    );
                }
            });

            config.routes.delete("/api/analyses", ctx -> {
                try {
                    int deleted = analysisStore.deleteAll();
                    ctx.json(Map.of("deleted", deleted));
                } catch (java.sql.SQLException e) {
                    ctx.status(500).json(
                            Map.of("error", "Could not clear history.")
                    );
                }
            });

            config.routes.get("/api/analyses", ctx -> {
                try {
                    ctx.json(analysisStore.list());
                } catch (java.sql.SQLException e) {
                    System.err.println(
                            "Could not load analysis history: " + e.getMessage()
                    );

                    ctx.status(500).json(
                            Map.of("error", "Could not load analysis history.")
                    );
                }
            });

            config.routes.get("/api/analyses/{id}", ctx -> {
                long id;

                try {
                    id = Long.parseLong(ctx.pathParam("id"));

                    if (id <= 0) {
                        throw new NumberFormatException("ID must be positive");
                    }
                } catch (NumberFormatException e) {
                    ctx.status(400).json(
                            Map.of("error", "Invalid analysis ID.")
                    );
                    return;
                }

                try {
                    String reportJson = analysisStore.loadJson(id);

                    if (reportJson == null) {
                        ctx.status(404).json(
                                Map.of("error", "Analysis not found.")
                        );
                        return;
                    }

                    ctx.contentType("application/json").result(reportJson);

                } catch (java.sql.SQLException e) {
                    System.err.println(
                            "Could not load analysis: " + e.getMessage()
                    );

                    ctx.status(500).json(
                            Map.of("error", "Could not load analysis.")
                    );
                }
            });

            config.routes.delete("/api/analyses/{id}", ctx -> {
                long id;

                try {
                    id = Long.parseLong(ctx.pathParam("id"));

                    if (id <= 0) {
                        throw new NumberFormatException("ID must be positive");
                    }
                } catch (NumberFormatException e) {
                    ctx.status(400).json(
                            Map.of("error", "Invalid analysis ID.")
                    );
                    return;
                }

                try {
                    boolean deleted = analysisStore.delete(id);

                    if (!deleted) {
                        ctx.status(404).json(
                                Map.of("error", "Analysis not found.")
                        );
                        return;
                    }

                    ctx.status(200).json(
                            Map.of("message", "Analysis deleted successfully.")
                    );

                } catch (java.sql.SQLException e) {
                    System.err.println(
                            "Could not delete analysis: " + e.getMessage()
                    );

                    ctx.status(500).json(
                            Map.of("error", "Could not delete analysis.")
                    );
                }
            });
        }).start(7071);

    }
    private static boolean hasUnsafePathSyntax(String input) {
        if (input == null || input.isEmpty()) {
            return true;
        }

        String cleaned = input.replace('\\', '/');

        if (cleaned.startsWith("/")
                || cleaned.contains(":")
                || cleaned.indexOf('\0') >= 0) {
            return true;
        }

        for (String part : cleaned.split("/", -1)) {
            if (part.isEmpty()
                    || part.equals(".")
                    || part.equals("..")) {
                return true;
            }
        }

        return false;
    }

    private static Path cleanPath(String input) {
        if (input == null || input.isEmpty()) {
            return null;
        }

        String cleaned = input.replace('\\', '/');

        if (cleaned.startsWith("/")
                || cleaned.contains(":")
                || cleaned.indexOf('\0') >= 0) {
            return null;
        }

        String[] parts = cleaned.split("/", -1);

        for (String part : parts) {
            if (part.isEmpty()
                    || part.equals(".")
                    || part.equals("..")) {
                return null;
            }
        }

        if (!cleaned.toLowerCase(java.util.Locale.ROOT).endsWith(".java")) {
            return null;
        }

        return Path.of(cleaned);
    }

    private static void deleteTree(Path root) {
        if (root == null) {
            return;
        }

        try (var paths = Files.walk(root)) {
            paths.sorted(Comparator.reverseOrder())
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (IOException e) {
                            System.err.println(
                                    "Could not delete temporary file: "
                                            + e.getMessage()
                            );
                        }
                    });
        } catch (IOException e) {
            System.err.println(
                    "Could not clean temporary upload directory: "
                            + e.getMessage()
            );
        }
    }

}
