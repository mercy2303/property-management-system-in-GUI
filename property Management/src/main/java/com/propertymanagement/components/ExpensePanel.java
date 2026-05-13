package com.propertymanagement.components;

import com.propertymanagement.models.Expense;
import com.propertymanagement.models.Property;
import com.propertymanagement.services.ExpenseService;
import com.propertymanagement.services.PropertyService;
import com.propertymanagement.utils.ValidationUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class ExpensePanel extends JPanel {
    private final ExpenseService expenseService;
    private final PropertyService propertyService;
    private final DefaultTableModel tableModel;
    private final JTable expenseTable;
    
    private final JComboBox<Property> propertySelector;
    private final JTextField amountField;
    private final JComboBox<String> categorySelector;
    private final JTextArea descriptionField;

    public ExpensePanel() {
        UIStyles.stylePanel(this);
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        this.tableModel = new DefaultTableModel(new Object[]{"ID", "Property", "Amount", "Date", "Category", "Description"}, 0);
        this.expenseTable = new JTable(tableModel);
        UIStyles.styleTable(expenseTable);
        add(new JScrollPane(expenseTable), BorderLayout.CENTER);

        ExpenseService es = null;
        PropertyService ps = null;
        try {
            es = new ExpenseService();
            ps = new PropertyService();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Expense System Error: " + ex.getMessage(), "Connection Error", JOptionPane.ERROR_MESSAGE);
        }
        this.expenseService = es;
        this.propertyService = ps;

        JPanel formPanel = new JPanel(new GridBagLayout());
        UIStyles.styleCard(formPanel);
        
        this.propertySelector = new JComboBox<>(getProperties());
        this.propertySelector.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        
        this.amountField = new JTextField(10);
        UIStyles.styleField(this.amountField);
        
        this.categorySelector = new JComboBox<>(new String[]{"Maintenance", "Taxes", "Utilities", "Insurance", "Other"});
        this.categorySelector.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        
        this.descriptionField = new JTextArea(3, 20);
        this.descriptionField.setLineWrap(true);
        this.descriptionField.setWrapStyleWord(true);
        this.descriptionField.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Row 1
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel propLabel = new JLabel("Property:");
        UIStyles.styleMuted(propLabel);
        formPanel.add(propLabel, gbc);
        
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(propertySelector, gbc);

        gbc.gridx = 2; gbc.weightx = 0.0;
        JLabel catLabel = new JLabel("Category:");
        UIStyles.styleMuted(catLabel);
        formPanel.add(catLabel, gbc);
        
        gbc.gridx = 3; gbc.weightx = 1.0;
        formPanel.add(categorySelector, gbc);

        // Row 2
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0;
        JLabel amtLabel = new JLabel("Amount ($):");
        UIStyles.styleMuted(amtLabel);
        formPanel.add(amtLabel, gbc);
        
        gbc.gridx = 1; gbc.weightx = 1.0;
        formPanel.add(amountField, gbc);
        
        gbc.gridx = 2; gbc.weightx = 0.0;
        JLabel descLabel = new JLabel("Description:");
        UIStyles.styleMuted(descLabel);
        formPanel.add(descLabel, gbc);
        
        gbc.gridx = 3; gbc.weightx = 1.0;
        formPanel.add(new JScrollPane(descriptionField), gbc);

        // Buttons Row
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 4; gbc.fill = GridBagConstraints.NONE; gbc.anchor = GridBagConstraints.EAST;
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        
        JButton refreshBtn = new GradientButton("Refresh");
        refreshBtn.addActionListener(e -> refreshTable());
        
        JButton submitBtn = new GradientButton("Log Expense");
        submitBtn.addActionListener(this::submitExpense);
        
        actions.add(refreshBtn);
        actions.add(submitBtn);
        
        formPanel.add(actions, gbc);

        add(formPanel, BorderLayout.NORTH);
        refreshTable();
    }

    private Property[] getProperties() {
        if (propertyService == null) return new Property[0];
        return propertyService.getAllProperties().toArray(new Property[0]);
    }

    private void submitExpense(ActionEvent event) {
        Property property = (Property) propertySelector.getSelectedItem();
        String amountText = amountField.getText().trim();
        String category = (String) categorySelector.getSelectedItem();
        String description = descriptionField.getText().trim();

        if (property == null || ValidationUtils.isNullOrEmpty(amountText)) {
            JOptionPane.showMessageDialog(this, "Property and Amount are required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            BigDecimal amount = new BigDecimal(amountText);
            if (amount.signum() < 0) throw new NumberFormatException();

            Expense exp = new Expense(0, property.getId(), amount, LocalDate.now(), category, description);
            expenseService.addExpense(exp);
            refreshTable();
            
            amountField.setText("");
            descriptionField.setText("");
            JOptionPane.showMessageDialog(this, "Expense logged successfully.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid positive amount.", "Validation Error", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error saving expense: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshTable() {
        if (expenseService == null || propertyService == null) return;
        tableModel.setRowCount(0);
        try {
            List<Expense> expenses = expenseService.getAllExpenses();
            for (Expense exp : expenses) {
                Property property = propertyService.getProperty(exp.getPropertyId());
                tableModel.addRow(new Object[]{
                        exp.getId(),
                        property != null ? property.getAddress() : "Unknown",
                        "$" + exp.getAmount(),
                        exp.getExpenseDate(),
                        exp.getCategory(),
                        exp.getDescription()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading expenses: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
