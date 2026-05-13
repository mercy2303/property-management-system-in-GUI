package com.propertymanagement.components;

import com.propertymanagement.models.Property;
import com.propertymanagement.services.PropertyService;
import com.propertymanagement.utils.SessionManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.util.List;

public class PropertyPanel extends JPanel {
    private final PropertyService service = new PropertyService();
    private final DefaultTableModel tableModel = new DefaultTableModel();
    private final JButton refreshButton;
    private final JLabel titleLabel;
    private final JTable table;

    public PropertyPanel() {
        UIStyles.stylePanel(this);
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        tableModel.setColumnIdentifiers(new String[]{"ID", "Address", "Type", "Rent", "Available"});

        titleLabel = new JLabel("Property List");
        table = new JTable(tableModel);
        UIStyles.styleTitle(titleLabel, 22);
        UIStyles.styleTable(table);

        refreshButton = new GradientButton("Refresh");
        refreshButton.addActionListener(e -> reload());

        JPanel buttonPanel = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(refreshButton);

        // Only admin and manager can add, edit, or delete properties
        boolean canManage = SessionManager.getInstance().isAdmin()
                         || SessionManager.getInstance().isManager();

        if (canManage) {
            JButton addButton = new GradientButton("Add Property");
            addButton.addActionListener(e -> showAddPropertyDialog());
            buttonPanel.add(addButton);

            JButton editButton = new GradientButton("Edit Property");
            editButton.addActionListener(e -> editSelectedProperty());
            buttonPanel.add(editButton);

            JButton deleteButton = new GradientButton("Delete Property");
            deleteButton.addActionListener(e -> deleteSelectedProperty());
            buttonPanel.add(deleteButton);
        }

        add(titleLabel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
        reload();
    }

    // -------------------------------------------------------------------------
    // Add
    // -------------------------------------------------------------------------
    private void showAddPropertyDialog() {
        JTextField addressField = new JTextField();
        JComboBox<com.propertymanagement.models.PropertyType> typeBox =
                new JComboBox<>(com.propertymanagement.models.PropertyType.values());
        JTextField rentField = new JTextField();
        JTextField imageField = new JTextField();
        imageField.setEditable(false);
        JButton browseBtn = new JButton("Browse...");
        browseBtn.addActionListener(ev -> {
            JFileChooser fc = new JFileChooser();
            fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                    "Image files", "jpg", "jpeg", "png", "bmp", "gif"));
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                imageField.setText(fc.getSelectedFile().getAbsolutePath());
            }
        });
        JCheckBox availableBox = new JCheckBox("Available", true);

        // Image row panel
        JPanel imageRow = new JPanel(new BorderLayout(5, 0));
        imageRow.setOpaque(false);
        imageRow.add(imageField, BorderLayout.CENTER);
        imageRow.add(browseBtn, BorderLayout.EAST);

        JPanel form = new JPanel(new java.awt.GridLayout(0, 1, 5, 5));
        form.add(new JLabel("Address:"));
        form.add(addressField);
        form.add(new JLabel("Type:"));
        form.add(typeBox);
        form.add(new JLabel("Rent Amount:"));
        form.add(rentField);
        form.add(new JLabel("Property Image (optional):"));
        form.add(imageRow);
        form.add(availableBox);

        int choice = JOptionPane.showConfirmDialog(this, form, "Add New Property",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) return;

        String address = addressField.getText().trim();
        String rentText = rentField.getText().trim();
        if (address.isEmpty() || rentText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Address and Rent are required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Property property = new Property();
            property.setAddress(address);
            property.setType((com.propertymanagement.models.PropertyType) typeBox.getSelectedItem());
            property.setRentAmount(new java.math.BigDecimal(rentText));
            property.setAvailable(availableBox.isSelected());

            String imagePath = imageField.getText().trim();
            if (!imagePath.isEmpty()) {
                property.setImagePath(imagePath);
            }

            service.addProperty(property);
            com.propertymanagement.utils.AuditLogger.log("Added Property: " + address);
            reload();
            JOptionPane.showMessageDialog(this, "Property added successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Rent must be a valid number.", "Validation", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error adding property: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // -------------------------------------------------------------------------
    // Edit
    // -------------------------------------------------------------------------
    private void editSelectedProperty() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a property to edit.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (int) tableModel.getValueAt(selectedRow, 0);
        Property property = service.getProperty(id);
        if (property == null) return;

        JTextField addressField = new JTextField(property.getAddress());
        JComboBox<com.propertymanagement.models.PropertyType> typeBox =
                new JComboBox<>(com.propertymanagement.models.PropertyType.values());
        typeBox.setSelectedItem(property.getType());
        JTextField rentField = new JTextField(property.getRentAmount().toString());
        JCheckBox availableBox = new JCheckBox("Available", property.isAvailable());

        JPanel form = new JPanel(new java.awt.GridLayout(0, 1, 5, 5));
        form.add(new JLabel("Address:"));
        form.add(addressField);
        form.add(new JLabel("Type:"));
        form.add(typeBox);
        form.add(new JLabel("Rent:"));
        form.add(rentField);
        form.add(availableBox);

        int choice = JOptionPane.showConfirmDialog(this, form, "Edit Property",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) return;

        try {
            property.setAddress(addressField.getText().trim());
            property.setType((com.propertymanagement.models.PropertyType) typeBox.getSelectedItem());
            property.setRentAmount(new java.math.BigDecimal(rentField.getText().trim()));
            property.setAvailable(availableBox.isSelected());
            service.updateProperty(property);
            com.propertymanagement.utils.AuditLogger.log("Updated Property #" + property.getId() + ": " + property.getAddress());
            reload();
            JOptionPane.showMessageDialog(this, "Property updated successfully.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error updating property: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // -------------------------------------------------------------------------
    // Delete
    // -------------------------------------------------------------------------
    private void deleteSelectedProperty() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a property to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (int) tableModel.getValueAt(selectedRow, 0);
        String address = (String) tableModel.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete the property at: " + address + "?",
                "Confirm Deletion", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                service.deleteProperty(id);
                com.propertymanagement.utils.AuditLogger.log("Deleted Property #" + id + ": " + address);
                reload();
                JOptionPane.showMessageDialog(this, "Property deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Failed to delete property: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // -------------------------------------------------------------------------
    // Load data
    // -------------------------------------------------------------------------
    private void reload() {
        setLoading(true);
        SwingWorker<List<Property>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Property> doInBackground() {
                return service.getAllProperties();
            }

            @Override
            protected void done() {
                try {
                    List<Property> properties = get();
                    tableModel.setRowCount(0);
                    for (Property p : properties) {
                        tableModel.addRow(new Object[]{
                                p.getId(),
                                p.getAddress(),
                                p.getType(),
                                String.format("$%.2f", p.getRentAmount()),
                                p.isAvailable() ? "Yes" : "No"
                        });
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(PropertyPanel.this,
                            "Failed to load properties: " + ex.getMessage(),
                            "Loading Error", JOptionPane.ERROR_MESSAGE);
                } finally {
                    setLoading(false);
                }
            }
        };
        worker.execute();
    }

    private void setLoading(boolean loading) {
        Cursor cursor = loading
                ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR)
                : Cursor.getDefaultCursor();
        setCursor(cursor);
        table.setCursor(cursor);
        titleLabel.setCursor(cursor);
        refreshButton.setEnabled(!loading);
        refreshButton.setCursor(loading
                ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR)
                : Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        Component root = SwingUtilities.getRoot(this);
        if (root != null) root.setCursor(cursor);
    }
}
