package com.propertymanagement.database;

import com.propertymanagement.models.Payment;
import com.propertymanagement.models.PaymentStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PaymentDAO {
    public PaymentDAO() throws SQLException {
    }

    private Connection getConnection() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    public void create(Payment payment) throws SQLException {
        String sql = "INSERT INTO payments (lease_id, amount, payment_date, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, payment.getLeaseId());
            stmt.setBigDecimal(2, payment.getAmount());
            stmt.setDate(3, Date.valueOf(payment.getPaymentDate()));
            stmt.setString(4, payment.getStatus().name());
            stmt.executeUpdate();
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                payment.setId(rs.getInt(1));
            }
        }
    }

    public Payment read(int id) throws SQLException {
        String sql = "SELECT * FROM payments WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Date pDate = rs.getDate("payment_date");
                return new Payment(
                    rs.getInt("id"),
                    rs.getInt("lease_id"),
                    rs.getBigDecimal("amount"),
                    pDate != null ? pDate.toLocalDate() : null,
                    PaymentStatus.valueOf(rs.getString("status"))
                );
            }
        }
        return null;
    }

    public List<Payment> readAll() throws SQLException {
        List<Payment> payments = new ArrayList<>();
        String sql = "SELECT * FROM payments";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement(); 
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Date pDate = rs.getDate("payment_date");
                payments.add(new Payment(
                    rs.getInt("id"),
                    rs.getInt("lease_id"),
                    rs.getBigDecimal("amount"),
                    pDate != null ? pDate.toLocalDate() : null,
                    PaymentStatus.valueOf(rs.getString("status"))
                ));
            }
        }
        return payments;
    }

    public void update(Payment payment) throws SQLException {
        String sql = "UPDATE payments SET lease_id = ?, amount = ?, payment_date = ?, status = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, payment.getLeaseId());
            stmt.setBigDecimal(2, payment.getAmount());
            stmt.setDate(3, Date.valueOf(payment.getPaymentDate()));
            stmt.setString(4, payment.getStatus().name());
            stmt.setInt(5, payment.getId());
            stmt.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM payments WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }
}