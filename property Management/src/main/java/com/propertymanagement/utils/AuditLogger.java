package com.propertymanagement.utils;

import com.propertymanagement.database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Utility class for writing audit log entries to the database.
 * Call AuditLogger.log(action, status) from anywhere in the app.
 */
public class AuditLogger {

    private AuditLogger() {}

    /** Ensures the audit_logs table exists (called once on first use). */
    private static volatile boolean tableReady = false;

    private static void ensureTable() {
        if (tableReady) return;
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            String sql = "CREATE TABLE IF NOT EXISTS audit_logs (" +
                         "id INT AUTO_INCREMENT PRIMARY KEY, " +
                         "timestamp DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
                         "username VARCHAR(100) NOT NULL, " +
                         "action VARCHAR(255) NOT NULL, " +
                         "status VARCHAR(50) NOT NULL" +
                         ")";
            try (Statement stmt = conn.createStatement()) {
                stmt.execute(sql);
            }
            tableReady = true;
        } catch (Exception ignored) {
            // If DB is unavailable, silently skip audit logging
        }
    }

    /**
     * Logs an action for the currently logged-in user.
     *
     * @param action  Human-readable description, e.g. "Added Property: 123 Main St"
     * @param status  e.g. "Success", "Failed", "Pending"
     */
    public static void log(String action, String status) {
        ensureTable();
        String username = "System";
        try {
            var user = SessionManager.getInstance().getCurrentUser();
            if (user != null) username = user.getUsername();
        } catch (Exception ignored) {}

        final String finalUsername = username;
        // Run in background thread — never block the UI
        Thread t = new Thread(() -> {
            try {
                Connection conn = DatabaseConnection.getInstance().getConnection();
                String sql = "INSERT INTO audit_logs (username, action, status) VALUES (?, ?, ?)";
                try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setString(1, finalUsername);
                    stmt.setString(2, action);
                    stmt.setString(3, status);
                    stmt.executeUpdate();
                }
            } catch (SQLException ignored) {}
        });
        t.setDaemon(true);
        t.start();
    }

    /** Convenience overload — defaults status to "Success". */
    public static void log(String action) {
        log(action, "Success");
    }
}
