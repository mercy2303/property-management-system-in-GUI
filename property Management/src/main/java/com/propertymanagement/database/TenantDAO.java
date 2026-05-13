package com.propertymanagement.database;

import com.propertymanagement.models.Tenant;

import java.sql.*;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class TenantDAO {
    public TenantDAO() throws SQLException {
    }

    private Connection getConnection() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    public void create(Tenant tenant) throws SQLException {
        String sql = "INSERT INTO tenants (name, email, phone, date_of_birth) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, tenant.getName());
            stmt.setString(2, tenant.getEmail());
            stmt.setString(3, tenant.getPhone());
            if (tenant.getDateOfBirth() != null) {
                stmt.setDate(4, Date.valueOf(tenant.getDateOfBirth()));
            } else {
                stmt.setNull(4, Types.DATE);
            }
            stmt.executeUpdate();
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                tenant.setId(rs.getInt(1));
            }
        }
    }

    public Tenant read(int id) throws SQLException {
        String sql = "SELECT * FROM tenants WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Date dob = rs.getDate("date_of_birth");
                return new Tenant(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    dob != null ? dob.toLocalDate() : null
                );
            }
        }
        return null;
    }

    public List<Tenant> readAll() throws SQLException {
        List<Tenant> tenants = new ArrayList<>();
        String sql = "SELECT * FROM tenants";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement(); 
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Date dob = rs.getDate("date_of_birth");
                tenants.add(new Tenant(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    dob != null ? dob.toLocalDate() : null
                ));
            }
        }
        return tenants;
    }

    public void update(Tenant tenant) throws SQLException {
        String sql = "UPDATE tenants SET name = ?, email = ?, phone = ?, date_of_birth = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, tenant.getName());
            stmt.setString(2, tenant.getEmail());
            stmt.setString(3, tenant.getPhone());
            if (tenant.getDateOfBirth() != null) {
                stmt.setDate(4, Date.valueOf(tenant.getDateOfBirth()));
            } else {
                stmt.setNull(4, Types.DATE);
            }
            stmt.setInt(5, tenant.getId());
            stmt.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM tenants WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }
}