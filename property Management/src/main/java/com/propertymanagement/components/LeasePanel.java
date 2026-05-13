package com.propertymanagement.components;

import com.propertymanagement.models.Lease;
import com.propertymanagement.models.Property;
import com.propertymanagement.models.Tenant;
import com.propertymanagement.services.LeaseService;
import com.propertymanagement.services.PropertyService;
import com.propertymanagement.services.TenantService;
import com.propertymanagement.utils.DateUtils;
import com.propertymanagement.utils.ValidationUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.time.LocalDate;
import java.util.List;

public class LeasePanel extends JPanel {
    private final LeaseService leaseService = new LeaseService();
    private final PropertyService propertyService = new PropertyService();
    private final TenantService tenantService = new TenantService();

    private final DefaultTableModel tableModel;
    private final JTable leaseTable;
    private final JComboBox<Property> propertySelector;
    private final JComboBox<Tenant> tenantSelector;
    private final JTextField startDateField;
    private final JTextField endDateField;
    private final JTextField rentField;

    public LeasePanel() {
        UIStyles.stylePanel(this);
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        tableModel = new DefaultTableModel(new Object[]{"ID", "Property", "Tenant", "Start", "End", "Rent", "Active"}, 0);
        leaseTable = new JTable(tableModel);
        UIStyles.styleTable(leaseTable);
        add(new JScrollPane(leaseTable), BorderLayout.CENTER);

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 8, 8));
        UIStyles.styleCard(formPanel);
        propertySelector = new JComboBox<>(propertyService.getAllProperties().toArray(new Property[0]));
        tenantSelector = new JComboBox<>(tenantService.getAllTenants().toArray(new Tenant[0]));
        startDateField = new JTextField("2026-01-01");
        endDateField = new JTextField("2027-01-01");
        rentField = new JTextField();
        propertySelector.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tenantSelector.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        UIStyles.styleField(startDateField);
        UIStyles.styleField(endDateField);
        UIStyles.styleField(rentField);

        JLabel propertyLabel = new JLabel("Property:");
        UIStyles.styleMuted(propertyLabel);
        formPanel.add(propertyLabel);
        formPanel.add(propertySelector);
        JLabel tenantLabel = new JLabel("Tenant:");
        UIStyles.styleMuted(tenantLabel);
        formPanel.add(tenantLabel);
        formPanel.add(tenantSelector);
        JLabel startLabel = new JLabel("Start Date (YYYY-MM-DD):");
        UIStyles.styleMuted(startLabel);
        formPanel.add(startLabel);
        formPanel.add(startDateField);
        JLabel endLabel = new JLabel("End Date (YYYY-MM-DD):");
        UIStyles.styleMuted(endLabel);
        formPanel.add(endLabel);
        formPanel.add(endDateField);
        JLabel rentLabel = new JLabel("Monthly Rent:");
        UIStyles.styleMuted(rentLabel);
        formPanel.add(rentLabel);
        formPanel.add(rentField);

        JButton addButton = new GradientButton("Create Lease");
        addButton.addActionListener(this::createLease);
        add(addButton, BorderLayout.SOUTH);

        add(formPanel, BorderLayout.NORTH);
        refreshTable();
    }

    private void createLease(ActionEvent event) {
        Property property = (Property) propertySelector.getSelectedItem();
        Tenant tenant = (Tenant) tenantSelector.getSelectedItem();
        String startText = startDateField.getText().trim();
        String endText = endDateField.getText().trim();
        String rentText = rentField.getText().trim();

        if (property == null || tenant == null || ValidationUtils.isNullOrEmpty(startText) || ValidationUtils.isNullOrEmpty(endText) || !ValidationUtils.isPositiveDouble(rentText)) {
            JOptionPane.showMessageDialog(this, "Please complete all lease fields with valid values.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate start = DateUtils.parseDate(startText);
        LocalDate end = DateUtils.parseDate(endText);
        double rent = Double.parseDouble(rentText);

        if (start == null || end == null || end.isBefore(start)) {
            JOptionPane.showMessageDialog(this, "Enter a valid lease period.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Lease lease = new Lease(0, property.getId(), tenant.getId(), start, end, rent, true);
        leaseService.createLease(lease);
        refreshTable();
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        List<Lease> leases = leaseService.getAllLeases();
        for (Lease lease : leases) {
            Property property = propertyService.getPropertyById(lease.getPropertyId());
            Tenant tenant = tenantService.getTenantById(lease.getTenantId());
            tableModel.addRow(new Object[]{lease.getId(), property != null ? property.getAddress() : "Unknown", tenant != null ? tenant.getName() : "Unknown", lease.getStartDate(), lease.getEndDate(), lease.getMonthlyRent(), lease.isActive()});
        }
    }
}
