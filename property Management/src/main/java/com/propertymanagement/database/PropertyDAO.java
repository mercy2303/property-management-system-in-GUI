package com.propertymanagement.database;

import com.propertymanagement.models.Property;
import com.propertymanagement.models.PropertyType;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PropertyDAO {
    public PropertyDAO() throws SQLException {
        createTableIfNotExists();
        ensureImageColumnExists();
    }

    private Connection getConnection() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    private void createTableIfNotExists() throws SQLException {
        String query = "CREATE TABLE IF NOT EXISTS properties (" +
                       "id INT AUTO_INCREMENT PRIMARY KEY, " +
                       "address VARCHAR(255) NOT NULL, " +
                       "type VARCHAR(50) NOT NULL, " +
                       "rent_amount DECIMAL(10,2) NOT NULL, " +
                       "is_available BOOLEAN DEFAULT TRUE, " +
                       "image_url VARCHAR(512))";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(query);
        }
    }

    public void create(Property property) throws SQLException {
        String sql = "INSERT INTO properties (address, type, rent_amount, is_available, image_url) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, property.getAddress());
            stmt.setString(2, property.getType().name());
            stmt.setBigDecimal(3, property.getRentAmount());
            stmt.setBoolean(4, property.isAvailable());
            stmt.setString(5, property.getImagePath());
            stmt.executeUpdate();
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                property.setId(rs.getInt(1));
            }
        }
    }

    public Property read(int id) throws SQLException {
        String sql = "SELECT * FROM properties WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Property(
                    rs.getInt("id"),
                    rs.getString("address"),
                    PropertyType.valueOf(rs.getString("type")),
                    rs.getBigDecimal("rent_amount"),
                    rs.getBoolean("is_available"),
                    rs.getString("image_url")
                );
            }
        }
        return null;
    }

    public List<Property> readAll() throws SQLException {
        List<Property> properties = new ArrayList<>();
        String sql = "SELECT * FROM properties";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement(); 
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                properties.add(new Property(
                    rs.getInt("id"),
                    rs.getString("address"),
                    PropertyType.valueOf(rs.getString("type")),
                    rs.getBigDecimal("rent_amount"),
                    rs.getBoolean("is_available"),
                    rs.getString("image_url")
                ));
            }
        }
        return properties;
    }

    public void update(Property property) throws SQLException {
        String sql = "UPDATE properties SET address = ?, type = ?, rent_amount = ?, is_available = ?, image_url = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, property.getAddress());
            stmt.setString(2, property.getType().name());
            stmt.setBigDecimal(3, property.getRentAmount());
            stmt.setBoolean(4, property.isAvailable());
            stmt.setString(5, property.getImagePath());
            stmt.setInt(6, property.getId());
            stmt.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM properties WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    private void ensureImageColumnExists() throws SQLException {
        Connection conn = getConnection();
        DatabaseMetaData meta = conn.getMetaData();
        try (ResultSet columns = meta.getColumns(conn.getCatalog(), null, "properties", "image_url")) {
            if (!columns.next()) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.executeUpdate("ALTER TABLE properties ADD COLUMN image_url VARCHAR(512) DEFAULT ''");
                }
            }
        }
    }
}