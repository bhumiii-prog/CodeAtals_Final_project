import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Map;

public class AnalysisStore {

    private final String databaseUrl;

    public AnalysisStore() {
        this("jdbc:sqlite:codeatlas.db");
    }

    public AnalysisStore(String databaseUrl) {
        this.databaseUrl = databaseUrl;
    }

    private Connection open() throws SQLException {
        Connection connection =
                DriverManager.getConnection(databaseUrl);

        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
            statement.execute("PRAGMA busy_timeout = 5000");
        } catch (SQLException e) {
            connection.close();
            throw e;
        }

        return connection;
    }

    public void init() throws SQLException {
        String createAnalysis = """
            CREATE TABLE IF NOT EXISTS analysis (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                label TEXT NOT NULL,
                created_at TEXT NOT NULL,
                class_count INTEGER NOT NULL,
                cycle_groups INTEGER NOT NULL,
                skipped_files INTEGER NOT NULL,
                max_risk INTEGER NOT NULL,
                report_json TEXT NOT NULL
            )
            """;

        String createClassRisk = """
            CREATE TABLE IF NOT EXISTS class_risk (
                analysis_id INTEGER NOT NULL,
                class_name TEXT NOT NULL,
                risk INTEGER NOT NULL,
                wmc INTEGER NOT NULL,
                cbo INTEGER NOT NULL,
                fan_in INTEGER NOT NULL,
                fan_out INTEGER NOT NULL,
                in_cycle INTEGER NOT NULL,
                PRIMARY KEY (analysis_id, class_name),
                FOREIGN KEY (analysis_id)
                    REFERENCES analysis(id)
                    ON DELETE CASCADE
            )
            """;

        try (Connection connection = open();
             Statement statement = connection.createStatement()) {

            statement.execute(createAnalysis);
            statement.execute(createClassRisk);
        }
    }

    public long save(String label, ProjectReport report) throws Exception {
        String reportJson = new ObjectMapper().writeValueAsString(report);
        String createdAt = Instant.now().toString();

        int maxRisk = report.getScores().values().stream()
                .mapToInt(RiskScore::getTotal)
                .max()
                .orElse(0);

        String insertAnalysis = """
            INSERT INTO analysis
            (label, created_at, class_count, cycle_groups,
             skipped_files, max_risk, report_json)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        String insertClassRisk = """
            INSERT INTO class_risk
            (analysis_id, class_name, risk, wmc, cbo,
             fan_in, fan_out, in_cycle)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection connection = open()) {
            connection.setAutoCommit(false);

            try {
                long analysisId;

                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     insertAnalysis,
                                     java.sql.Statement.RETURN_GENERATED_KEYS)) {

                    statement.setString(1, label);
                    statement.setString(2, createdAt);
                    statement.setInt(3, report.getClasses().size());
                    statement.setInt(4, report.getCycleGroups().size());
                    statement.setInt(5, report.getSkipped().size());
                    statement.setInt(6, maxRisk);
                    statement.setString(7, reportJson);
                    statement.executeUpdate();

                    try (ResultSet keys = statement.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Failed to create analysis ID");
                        }
                        analysisId = keys.getLong(1);
                    }
                }

                try (PreparedStatement statement =
                             connection.prepareStatement(insertClassRisk)) {

                    for (ClassReport classReport : report.getClasses()) {
                        RiskScore score =
                                report.getScores().get(classReport.getClass_name());

                        statement.setLong(1, analysisId);
                        statement.setString(2, classReport.getClass_name());
                        statement.setInt(3, score == null ? 0 : score.getTotal());
                        statement.setInt(4, classReport.getWmc());
                        statement.setInt(5, classReport.getCbo());
                        statement.setInt(6, classReport.getFanIn());
                        statement.setInt(7, classReport.getFanOut());
                        statement.setInt(8, classReport.isInCycle() ? 1 : 0);
                        statement.addBatch();
                    }

                    statement.executeBatch();
                }

                try (PreparedStatement statement = connection.prepareStatement(
                        "DELETE FROM analysis WHERE id IN " +
                                "(SELECT id FROM analysis ORDER BY id DESC LIMIT -1 OFFSET 50)")) {
                    statement.executeUpdate();
                }

                connection.commit();
                return analysisId;

            } catch (Exception e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public List<AnalysisSummary> list() throws SQLException {
        String sql = """
            SELECT id, label, created_at, class_count,
                   cycle_groups, skipped_files, max_risk
            FROM analysis
            ORDER BY id DESC
            """;

        List<AnalysisSummary> summaries = new java.util.ArrayList<>();

        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                summaries.add(new AnalysisSummary(
                        result.getLong("id"),
                        result.getString("label"),
                        result.getString("created_at"),
                        result.getInt("class_count"),
                        result.getInt("cycle_groups"),
                        result.getInt("skipped_files"),
                        result.getInt("max_risk")
                ));
            }
        }

        return summaries;
    }

    public String loadJson(long id) throws SQLException {
        String sql = "SELECT report_json FROM analysis WHERE id = ?";

        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return result.getString("report_json");
                }

                return null;
            }
        }
    }
    public boolean delete(long id) throws SQLException {
        String sql = "DELETE FROM analysis WHERE id = ?";

        try (Connection connection = open();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            return statement.executeUpdate() > 0;
        }
    }

    public int deleteAll() throws SQLException {
        try (Connection connection = open();
             Statement statement = connection.createStatement()) {
            connection.setAutoCommit(false);
            try {
                statement.executeUpdate("DELETE FROM class_risk");
                int deleted = statement.executeUpdate("DELETE FROM analysis");
                connection.commit();
                return deleted;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }
}
