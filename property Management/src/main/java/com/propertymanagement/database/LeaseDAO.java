package com.propertymanagement.database;

import com.propertymanagement.models.Lease;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LeaseDAO {
    public LeaseDAO() throws SQLException {
    }

    private Connection getConnection() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    public void create(Lease lease) throws SQLException {
        String sql = "INSERT INTO leases (property_id, tenant_id, start_date, end_date, monthly_rent) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, lease.getPropertyId());
            stmt.setInt(2, lease.getTenantId());
            stmt.setDate(3, Date.valueOf(lease.getStartDate()));
            stmt.setDate(4, Date.valueOf(lease.getEndDate()));
            stmt.setBigDecimal(5, lease.getMonthlyRent());
            stmt.executeUpdate();
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                lease.setId(rs.getInt(1));
            }
        }
    }

    public Lease read(int id) throws SQLException {
        String sql = "SELECT * FROM leases WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Lease(
                    rs.getInt("id"),
                    rs.getInt("property_id"),
                    rs.getInt("tenant_id"),
                    rs.getDate("start_date").toLocalDate(),
                    rs.getDate("end_date").toLocalDate(),
                    rs.getBigDecimal("monthly_rent")
                );
            }
        }
        return null;
    }

    public List<Lease> readAll() throws SQLException {
        List<Lease> leases = new ArrayList<>();
        String sql = "SELECT * FROM leases";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement(); 
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                leases.add(new Lease(
                    rs.getInt("id"),
                    rs.getInt("property_id"),
                    rs.getInt("tenant_id"),
                    rs.getDate("start_date").toLocalDate(),
                    rs.getDate("end_date").toLocalDate(),
                    rs.getBigDecimal("monthly_rent")
                ));
            }
        }
        return leases;
    }

    public void update(Lease lease) throws SQLException {
        String sql = "UPDATE leases SET property_id = ?, tenant_id = ?, start_date = ?, end_date = ?, monthly_rent = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, lease.getPropertyId());
            stmt.setInt(2, lease.getTenantId());
            stmt.setDate(3, Date.valueOf(lease.getStartDate()));
            stmt.setDate(4, Date.valueOf(lease.getEndDate()));
            stmt.setBigDecimal(5, lease.getMonthlyRent());
            stmt.setInt(6, lease.getId());
            stmt.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM leases WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }
}