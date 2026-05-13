package com.propertymanagement.database;

import com.propertymanagement.models.MaintenanceRequest;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MaintenanceDAO {
    public MaintenanceDAO() throws SQLException {
    }

    private Connection getConnection() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    public void create(MaintenanceRequest request) throws SQLException {
        String sql = "INSERT INTO maintenance_requests (property_id, description, request_date, is_resolved) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, request.getPropertyId());
            stmt.setString(2, request.getDescription());
            stmt.setDate(3, Date.valueOf(request.getRequestDate()));
            stmt.setBoolean(4, request.isResolved());
            stmt.executeUpdate();
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                request.setId(rs.getInt(1));
            }
        }
    }

    public MaintenanceRequest read(int id) throws SQLException {
        String sql = "SELECT * FROM maintenance_requests WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new MaintenanceRequest(
                    rs.getInt("id"),
                    rs.getInt("property_id"),
                    rs.getString("description"),
                    rs.getDate("request_date").toLocalDate(),
                    rs.getBoolean("is_resolved")
                );
            }
        }
        return null;
    }

    public List<MaintenanceRequest> readAll() throws SQLException {
        List<MaintenanceRequest> requests = new ArrayList<>();
        String sql = "SELECT * FROM maintenance_requests";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement(); 
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                requests.add(new MaintenanceRequest(
                    rs.getInt("id"),
                    rs.getInt("property_id"),
                    rs.getString("description"),
                    rs.getDate("request_date").toLocalDate(),
                    rs.getBoolean("is_resolved")
                ));
            }
        }
        return requests;
    }

    public void update(MaintenanceRequest request) throws SQLException {
        String sql = "UPDATE maintenance_requests SET property_id = ?, description = ?, request_date = ?, is_resolved = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, request.getPropertyId());
            stmt.setString(2, request.getDescription());
            stmt.setDate(3, Date.valueOf(request.getRequestDate()));
            stmt.setBoolean(4, request.isResolved());
            stmt.setInt(5, request.getId());
            stmt.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM maintenance_requests WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }
}