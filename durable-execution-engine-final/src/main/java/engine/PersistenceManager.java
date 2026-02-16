package engine;

import java.sql.*;
import java.time.Instant;

public class PersistenceManager {

    private final String dbUrl = "jdbc:sqlite:workflow.db";

    public PersistenceManager() throws Exception {
        try (Connection conn = getConnection()) {
            conn.createStatement().execute(
                "CREATE TABLE IF NOT EXISTS steps (" +
                "workflow_id TEXT NOT NULL," +
                "step_key TEXT NOT NULL," +
                "status TEXT NOT NULL," +
                "output TEXT," +
                "updated_at INTEGER," +
                "PRIMARY KEY(workflow_id, step_key))"
            );
        }
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(dbUrl);
    }

    public StepRecord findStep(String workflowId, String stepKey) throws Exception {
        try (Connection conn = getConnection()) {
            PreparedStatement stmt = conn.prepareStatement(
                "SELECT status, output, updated_at FROM steps WHERE workflow_id=? AND step_key=?"
            );
            stmt.setString(1, workflowId);
            stmt.setString(2, stepKey);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new StepRecord(
                        workflowId,
                        stepKey,
                        StepStatus.valueOf(rs.getString("status")),
                        rs.getString("output"),
                        Instant.ofEpochMilli(rs.getLong("updated_at"))
                );
            }
            return null;
        }
    }

    public void upsertPending(String workflowId, String stepKey) throws Exception {
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            PreparedStatement stmt = conn.prepareStatement(
                "INSERT OR REPLACE INTO steps(workflow_id, step_key, status, updated_at) VALUES(?,?,?,?)"
            );
            stmt.setString(1, workflowId);
            stmt.setString(2, stepKey);
            stmt.setString(3, StepStatus.PENDING.name());
            stmt.setLong(4, Instant.now().toEpochMilli());
            stmt.executeUpdate();
            conn.commit();
        }
    }

    public void markCompleted(String workflowId, String stepKey, String output) throws Exception {
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            PreparedStatement stmt = conn.prepareStatement(
                "UPDATE steps SET status=?, output=?, updated_at=? WHERE workflow_id=? AND step_key=?"
            );
            stmt.setString(1, StepStatus.COMPLETED.name());
            stmt.setString(2, output);
            stmt.setLong(3, Instant.now().toEpochMilli());
            stmt.setString(4, workflowId);
            stmt.setString(5, stepKey);
            stmt.executeUpdate();
            conn.commit();
        }
    }
}