package com.propertymanagement.services;

import com.propertymanagement.database.DatabaseConnection;
import com.propertymanagement.models.Expense;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ExpenseService {
    public ExpenseService() throws SQLException {
        createTableIfNotExists();
    }

    private void createTableIfNotExists() throws SQLException {
        String query = "CREATE TABLE IF NOT EXISTS expenses (" +
                       "id INT AUTO_INCREMENT PRIMARY KEY, " +
                       "property_id INT NOT NULL, " +
                       "amount DECIMAL(10,2) NOT NULL, " +
                       "expense_date DATE NOT NULL, " +
                       "category VARCHAR(100), " +
                       "description TEXT)";
        Connection conn = DatabaseConnection.getInstance().getConnection();
        if (conn == null) throw new SQLException("Could not establish database connection.");
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(query);
        }
    }

    public void addExpense(Expense expense) throws SQLException {
        String query = "INSERT INTO expenses (property_id, amount, expense_date, category, description) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, expense.getPropertyId());
            stmt.setBigDecimal(2, expense.getAmount());
            stmt.setDate(3, Date.valueOf(expense.getExpenseDate()));
            stmt.setString(4, expense.getCategory());
            stmt.setString(5, expense.getDescription());
            
            stmt.executeUpdate();
            
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    expense.setId(rs.getInt(1));
                }
            }
        }
    }

    public List<Expense> getAllExpenses() throws SQLException {
        List<Expense> expenses = new ArrayList<>();
        String query = "SELECT id, property_id, amount, expense_date, category, description FROM expenses ORDER BY expense_date DESC";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                Expense exp = new Expense();
                exp.setId(rs.getInt("id"));
                exp.setPropertyId(rs.getInt("property_id"));
                exp.setAmount(rs.getBigDecimal("amount"));
                exp.setExpenseDate(rs.getDate("expense_date").toLocalDate());
                exp.setCategory(rs.getString("category"));
                exp.setDescription(rs.getString("description"));
                expenses.add(exp);
            }
        }
        return expenses;
    }
    
    public void deleteExpense(int id) throws SQLException {
        String query = "DELETE FROM expenses WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }
}
