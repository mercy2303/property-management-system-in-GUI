package com.propertymanagement.components;

import com.propertymanagement.models.MaintenanceRequest;
import com.propertymanagement.models.Property;
import com.propertymanagement.services.MaintenanceService;
import com.propertymanagement.services.PropertyService;
import com.propertymanagement.utils.ValidationUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class MaintenancePanel extends JPanel {
    private final MaintenanceService maintenanceService;
    private final PropertyService propertyService;
    private final DefaultTableModel tableModel;
    private final JTable requestTable;
    private final JComboBox<Property> propertySelector;
    private final JTextArea issueField;

    public MaintenancePanel() {
        UIStyles.stylePanel(this);
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        this.tableModel = new DefaultTableModel(new Object[]{"ID", "Property", "Description", "Status", "Date"}, 0);
        this.requestTable = new JTable(tableModel);
        UIStyles.styleTable(requestTable);
        add(new JScrollPane(requestTable), BorderLayout.CENTER);

        MaintenanceService ms = null;
        PropertyService ps = null;
        try {
            ms = new MaintenanceService();
            ps = new PropertyService();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Maintenance System Error: " + ex.getMessage(), "Connection Error", JOptionPane.ERROR_MESSAGE);
        }
        this.maintenanceService = ms;
        this.propertyService = ps;

        JPanel formPanel = new JPanel(new GridLayout(3, 2, 8, 8));
        UIStyles.styleCard(formPanel);
        this.propertySelector = new JComboBox<>(getProperties());
        this.issueField = new JTextArea(3, 20);
        this.propertySelector.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        issueField.setLineWrap(true);
        issueField.setWrapStyleWord(true);
        issueField.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JLabel propertyLabel = new JLabel("Property:");
        UIStyles.styleMuted(propertyLabel);
        formPanel.add(propertyLabel);
        formPanel.add(propertySelector);
        JLabel issueLabel = new JLabel("Issue:");
        UIStyles.styleMuted(issueLabel);
        formPanel.add(issueLabel);
        formPanel.add(new JScrollPane(issueField));

        GradientButton submitButton = new GradientButton("Submit Request");
        submitButton.addActionListener(this::submitRequest);

        JButton resolveButton = new GradientButton("Toggle Resolved");
        resolveButton.addActionListener(e -> toggleRequestStatus());

        JButton refreshBtn = new GradientButton("Refresh");
        refreshBtn.addActionListener(e -> refreshTable());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(refreshBtn);
        actions.add(resolveButton);
        actions.add(submitButton);

        formPanel.add(new JLabel());
        formPanel.add(actions);

        add(formPanel, BorderLayout.NORTH);
        refreshTable();
    }

    private void toggleRequestStatus() {
        int row = requestTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a request to update.");
            return;
        }

        int id = (int) tableModel.getValueAt(row, 0);
        try {
            MaintenanceRequest req = maintenanceService.getAllRequests().stream().filter(r -> r.getId() == id).findFirst().orElse(null);
            if (req != null) {
                req.setResolved(!req.isResolved());
                maintenanceService.updateRequest(req);
                refreshTable();
                JOptionPane.showMessageDialog(this, "Status updated to " + (req.isResolved() ? "Resolved" : "Pending"));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error updating status: " + ex.getMessage());
        }
    }

    private Property[] getProperties() {
        if (propertyService == null) return new Property[0];
        return propertyService.getAllProperties().toArray(new Property[0]);
    }

    private void submitRequest(ActionEvent event) {
        Property property = (Property) propertySelector.getSelectedItem();
        String issue = issueField.getText().trim();

        if (property == null || ValidationUtils.isNullOrEmpty(issue)) {
            JOptionPane.showMessageDialog(this, "Select a property and describe the issue.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        MaintenanceRequest request = new MaintenanceRequest(0, property.getId(), issue, LocalDate.now(), false);
        try {
            maintenanceService.addRequest(request);
            refreshTable();
            issueField.setText("");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error submitting request: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshTable() {
        if (maintenanceService == null || propertyService == null) return;
        tableModel.setRowCount(0);
        try {
            List<MaintenanceRequest> requests = maintenanceService.getAllRequests();
            for (MaintenanceRequest request : requests) {
                Property property = propertyService.getProperty(request.getPropertyId());
                tableModel.addRow(new Object[]{
                        request.getId(),
                        property != null ? property.getAddress() : "Unknown",
                        request.getDescription(),
                        request.isResolved() ? "Resolved" : "Pending",
                        request.getRequestDate()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading requests: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
