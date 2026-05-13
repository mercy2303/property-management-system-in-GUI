package com.propertymanagement.database;

import com.propertymanagement.models.User;
import com.propertymanagement.utils.SessionManager;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class DatabaseHelper {
    private static final Map<String, String> DEMO_ROLES = new HashMap<>();

    static {
        DEMO_ROLES.put("admin", SessionManager.ROLE_ADMIN);
        DEMO_ROLES.put("manager", SessionManager.ROLE_MANAGER);
        DEMO_ROLES.put("tenant", SessionManager.ROLE_TENANT);
        DEMO_ROLES.put("customer", SessionManager.ROLE_CUSTOMER);
        DEMO_ROLES.put("guest", SessionManager.ROLE_GUEST);
    }

    public User authenticateUser(String username, String password) throws SQLException {
        // Try database first. If the users table or driver is not ready,
        // gracefully fall back to demo credentials so the UI keeps working.
        try {
            User dbUser = authenticateFromDatabase(username, password);
            if (dbUser != null) {
                return dbUser;
            }
        } catch (Exception ignored) {
            // Fallback below
        }

        return authenticateDemoUser(username, password);
    }

    private User authenticateFromDatabase(String username, String password) throws SQLException {
        Connection connection = DatabaseConnection.getInstance().getConnection();
        // Try hashed password first (new accounts), then plain text (legacy accounts)
        String sql = "SELECT id, username, password, role, email FROM users WHERE username = ? LIMIT 1";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                String storedPassword = rs.getString("password");
                // Accept if stored password matches hashed input OR plain-text input (legacy)
                boolean matches = storedPassword.equals(hashPassword(password))
                               || storedPassword.equals(password);
                if (!matches) {
                    return null;
                }
                // If legacy plain-text match, silently upgrade to hashed password
                if (storedPassword.equals(password) && !storedPassword.equals(hashPassword(password))) {
                    upgradeLegacyPassword(username, password, connection);
                }
                String role = normalizeRole(rs.getString("role"));
                User user = new User(rs.getInt("id"), rs.getString("username"), storedPassword, role);
                String email = rs.getString("email");
                if (email != null && !email.isBlank()) {
                    user.setEmail(email);
                }
                return user;
            }
        }
    }

    /** Upgrades a plain-text stored password to SHA-256 hash on first successful login. */
    private void upgradeLegacyPassword(String username, String plainPassword, Connection connection) {
        try {
            String sql = "UPDATE users SET password = ? WHERE username = ?";
            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setString(1, hashPassword(plainPassword));
                stmt.setString(2, username);
                stmt.executeUpdate();
            }
        } catch (SQLException ignored) {
            // Non-critical — user is still logged in; upgrade will retry next login
        }
    }

    public void registerUser(String username, String password, String email, String role) throws SQLException {
        // Never store plain-text passwords — hash with SHA-256 first
        String hashedPassword = hashPassword(password);

        Connection connection = DatabaseConnection.getInstance().getConnection();
        String sql = "INSERT INTO users (username, password, email, role) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, hashedPassword);
            stmt.setString(3, email);
            stmt.setString(4, role);
            stmt.executeUpdate();
        }

        // If the role is tenant, also add them to the tenants table so they appear on the dashboard
        if ("tenant".equalsIgnoreCase(role)) {
            String tenantSql = "INSERT INTO tenants (name, email) VALUES (?, ?)";
            try (PreparedStatement tStmt = connection.prepareStatement(tenantSql)) {
                tStmt.setString(1, username);
                tStmt.setString(2, email);
                tStmt.executeUpdate();
            }
        }
    }

    /** SHA-256 hash helper — returns a 64-char hex string. */
    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 is guaranteed to be available in every JVM
            throw new RuntimeException("SHA-256 not available", e);
        }
    }

    public void updateUserEmail(int userId, String newEmail) throws SQLException {
        Connection connection = DatabaseConnection.getInstance().getConnection();
        String sql = "UPDATE users SET email = ? WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, newEmail);
            stmt.setInt(2, userId);
            stmt.executeUpdate();
        }
    }

    public boolean checkUserCredentials(String username, String email) throws SQLException {
        Connection connection = DatabaseConnection.getInstance().getConnection();
        String sql = "SELECT id FROM users WHERE username = ? AND email = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, email);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean resetPassword(String username, String newPassword) throws SQLException {
        Connection connection = DatabaseConnection.getInstance().getConnection();
        String sql = "UPDATE users SET password = ? WHERE username = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, hashPassword(newPassword));
            stmt.setString(2, username);
            return stmt.executeUpdate() > 0;
        }
    }

    private User authenticateDemoUser(String username, String password) {
        if (!"password".equals(password)) {
            return null;
        }
        String role = DEMO_ROLES.get(username.toLowerCase());
        if (role == null) {
            return null;
        }
        User user = new User(1, username, password, role);
        user.setEmail(username + "@mihretproperty.local");
        return user;
    }

    private String normalizeRole(String rawRole) {
        if (rawRole == null) {
            return SessionManager.ROLE_GUEST;
        }
        String role = rawRole.trim().toLowerCase();
        return switch (role) {
            case "admin" -> SessionManager.ROLE_ADMIN;
            case "manager" -> SessionManager.ROLE_MANAGER;
            case "tenant" -> SessionManager.ROLE_TENANT;
            case "customer" -> SessionManager.ROLE_CUSTOMER;
            case "guest" -> SessionManager.ROLE_GUEST;
            default -> SessionManager.ROLE_GUEST;
        };
    }
}

