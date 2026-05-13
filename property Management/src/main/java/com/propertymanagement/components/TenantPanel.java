package com.propertymanagement.components;

import com.propertymanagement.models.Tenant;
import com.propertymanagement.services.TenantService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class TenantPanel extends JPanel {
    private final DefaultTableModel tableModel;
    private final JTable tenantTable;
    private final TenantService service = new TenantService();

    public TenantPanel() {
        UIStyles.stylePanel(this);
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Tenant Management");
        UIStyles.styleTitle(title, 22);
        header.add(title, BorderLayout.WEST);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);

        JButton addBtn = new GradientButton("Add Tenant");
        addBtn.addActionListener(e -> showAddTenantDialog());
        
        JButton editBtn = new GradientButton("Edit Tenant");
        editBtn.addActionListener(e -> showEditTenantDialog());

        JButton deleteBtn = new GradientButton("Delete Tenant");
        deleteBtn.addActionListener(e -> deleteSelectedTenant());

        JButton refreshBtn = new GradientButton("Refresh");
        refreshBtn.addActionListener(e -> reload());

        buttonPanel.add(refreshBtn);
        buttonPanel.add(addBtn);
        buttonPanel.add(editBtn);
        buttonPanel.add(deleteBtn);

        header.add(buttonPanel, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new Object[]{"ID", "Name", "Email", "Phone"}, 0);
        tenantTable = new JTable(tableModel);
        UIStyles.styleTable(tenantTable);
        add(new JScrollPane(tenantTable), BorderLayout.CENTER);

        reload();
    }

    private void showAddTenantDialog() {
        JTextField nameField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField phoneField = new JTextField();

        JPanel form = new JPanel(new GridLayout(0, 1, 5, 5));
        form.add(new JLabel("Name:"));
        form.add(nameField);
        form.add(new JLabel("Email:"));
        form.add(emailField);
        form.add(new JLabel("Phone:"));
        form.add(phoneField);

        int choice = JOptionPane.showConfirmDialog(this, form, "Add Tenant", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice == JOptionPane.OK_OPTION) {
            try {
                Tenant tenant = new Tenant();
                tenant.setName(nameField.getText().trim());
                tenant.setEmail(emailField.getText().trim());
                tenant.setPhone(phoneField.getText().trim());
                service.addTenant(tenant);
                reload();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error adding tenant: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showEditTenantDialog() {
        int row = tenantTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a tenant to edit.");
            return;
        }

        int id = (int) tableModel.getValueAt(row, 0);
        try {
            Tenant tenant = service.getAllTenants().stream().filter(t -> t.getId() == id).findFirst().orElse(null);
            if (tenant == null) return;

            JTextField nameField = new JTextField(tenant.getName());
            JTextField emailField = new JTextField(tenant.getEmail());
            JTextField phoneField = new JTextField(tenant.getPhone());

            JPanel form = new JPanel(new GridLayout(0, 1, 5, 5));
            form.add(new JLabel("Name:"));
            form.add(nameField);
            form.add(new JLabel("Email:"));
            form.add(emailField);
            form.add(new JLabel("Phone:"));
            form.add(phoneField);

            int choice = JOptionPane.showConfirmDialog(this, form, "Edit Tenant", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (choice == JOptionPane.OK_OPTION) {
                tenant.setName(nameField.getText().trim());
                tenant.setEmail(emailField.getText().trim());
                tenant.setPhone(phoneField.getText().trim());
                service.updateTenant(tenant);
                reload();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error updating tenant: " + ex.getMessage());
        }
    }

    private void deleteSelectedTenant() {
        int row = tenantTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a tenant to delete.");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this tenant?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                service.deleteTenant(id);
                reload();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error deleting tenant: " + ex.getMessage());
            }
        }
    }

    private void reload() {
        tableModel.setRowCount(0);
        try {
            for (Tenant tenant : service.getAllTenants()) {
                tableModel.addRow(new Object[]{
                        tenant.getId(),
                        tenant.getName(),
                        tenant.getEmail(),
                        tenant.getPhone()
                });
            }
        } catch (Exception ignored) {}
    }
}
