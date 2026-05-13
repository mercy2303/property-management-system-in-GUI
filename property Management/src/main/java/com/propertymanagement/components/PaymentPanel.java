package com.propertymanagement.components;

import com.propertymanagement.services.PaymentService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class PaymentPanel extends JPanel {
    private final PaymentService service = new PaymentService();
    private final DefaultTableModel tableModel;
    private final JTable paymentTable;

    public PaymentPanel() {
        UIStyles.stylePanel(this);
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Payments Management");
        UIStyles.styleTitle(title, 22);
        header.add(title, BorderLayout.WEST);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);

        JButton addBtn = new GradientButton("Record Payment");
        addBtn.addActionListener(e -> showAddPaymentDialog());

        JButton editBtn = new GradientButton("Edit Payment");
        editBtn.addActionListener(e -> showEditPaymentDialog());

        JButton deleteBtn = new GradientButton("Delete Payment");
        deleteBtn.addActionListener(e -> deleteSelectedPayment());

        JButton refreshBtn = new GradientButton("Refresh");
        refreshBtn.addActionListener(e -> reload());

        JButton receiptBtn = new GradientButton("Generate Receipt");
        receiptBtn.addActionListener(e -> generateReceipt());

        buttonPanel.add(refreshBtn);
        buttonPanel.add(receiptBtn);
        buttonPanel.add(addBtn);
        buttonPanel.add(editBtn);
        buttonPanel.add(deleteBtn);

        header.add(buttonPanel, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new Object[]{"ID", "Lease ID", "Amount", "Date", "Status"}, 0);
        paymentTable = new JTable(tableModel);
        UIStyles.styleTable(paymentTable);
        add(new JScrollPane(paymentTable), BorderLayout.CENTER);

        reload();
    }

    private void showAddPaymentDialog() {
        JTextField leaseIdField = new JTextField();
        JTextField amountField = new JTextField();
        JComboBox<com.propertymanagement.models.PaymentStatus> statusBox = new JComboBox<>(com.propertymanagement.models.PaymentStatus.values());

        JPanel form = new JPanel(new GridLayout(0, 1, 5, 5));
        form.add(new JLabel("Lease ID:"));
        form.add(leaseIdField);
        form.add(new JLabel("Amount:"));
        form.add(amountField);
        form.add(new JLabel("Status:"));
        form.add(statusBox);

        int choice = JOptionPane.showConfirmDialog(this, form, "Record Payment", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice == JOptionPane.OK_OPTION) {
            try {
                com.propertymanagement.models.Payment payment = new com.propertymanagement.models.Payment();
                payment.setLeaseId(Integer.parseInt(leaseIdField.getText().trim()));
                payment.setAmount(new java.math.BigDecimal(amountField.getText().trim()));
                payment.setPaymentDate(java.time.LocalDate.now());
                payment.setStatus((com.propertymanagement.models.PaymentStatus) statusBox.getSelectedItem());
                service.addPayment(payment);
                com.propertymanagement.utils.AuditLogger.log(
                    "Recorded Payment: $" + payment.getAmount() + " for Lease #" + payment.getLeaseId() + " [" + payment.getStatus() + "]");
                reload();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error recording payment: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showEditPaymentDialog() {
        int row = paymentTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a payment to edit.");
            return;
        }

        int id = (int) tableModel.getValueAt(row, 0);
        try {
            com.propertymanagement.models.Payment payment = service.getAllPayments().stream().filter(p -> p.getId() == id).findFirst().orElse(null);
            if (payment == null) return;

            JTextField amountField = new JTextField(payment.getAmount().toString());
            JComboBox<com.propertymanagement.models.PaymentStatus> statusBox = new JComboBox<>(com.propertymanagement.models.PaymentStatus.values());
            statusBox.setSelectedItem(payment.getStatus());

            JPanel form = new JPanel(new GridLayout(0, 1, 5, 5));
            form.add(new JLabel("Amount:"));
            form.add(amountField);
            form.add(new JLabel("Status:"));
            form.add(statusBox);

            int choice = JOptionPane.showConfirmDialog(this, form, "Edit Payment", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (choice == JOptionPane.OK_OPTION) {
                payment.setAmount(new java.math.BigDecimal(amountField.getText().trim()));
                payment.setStatus((com.propertymanagement.models.PaymentStatus) statusBox.getSelectedItem());
                service.updatePayment(payment);
                reload();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error updating payment: " + ex.getMessage());
        }
    }

    private void deleteSelectedPayment() {
        int row = paymentTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a payment to delete.");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this payment record?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                service.deletePayment(id);
                reload();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error deleting payment: " + ex.getMessage());
            }
        }
    }

    private void generateReceipt() {
        int row = paymentTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a payment to generate receipt for.");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        try {
            com.propertymanagement.models.Payment payment = service.getAllPayments().stream().filter(p -> p.getId() == id).findFirst().orElse(null);
            if (payment == null) return;
            
            java.io.File dir = new java.io.File("receipts");
            if (!dir.exists()) dir.mkdirs();
            
            java.io.File receiptFile = new java.io.File(dir, "Receipt_" + id + ".txt");
            try (java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.FileWriter(receiptFile))) {
                writer.println("*************************************************");
                writer.println("*           PROPERTY MANAGEMENT SYSTEM          *");
                writer.println("*                OFFICIAL RECEIPT               *");
                writer.println("*************************************************");
                writer.println();
                writer.println(String.format("%-20s: %s", "Receipt Number", id));
                writer.println(String.format("%-20s: %s", "Transaction Date", payment.getPaymentDate()));
                writer.println(String.format("%-20s: %s", "Lease ID", payment.getLeaseId()));
                writer.println("-------------------------------------------------");
                writer.println(String.format("%-20s: $%,.2f", "AMOUNT PAID", payment.getAmount()));
                writer.println(String.format("%-20s: %s", "PAYMENT STATUS", payment.getStatus()));
                writer.println("-------------------------------------------------");
                writer.println();
                writer.println("Verified By: System Administrator");
                writer.println("Generated At: " + java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                writer.println();
                writer.println("      Thank you for choosing our services!       ");
                writer.println("*************************************************");
            }
            
            JOptionPane.showMessageDialog(this, "Receipt generated successfully at:\n" + receiptFile.getAbsolutePath(), "Receipt Generated", JOptionPane.INFORMATION_MESSAGE);
            
            if (java.awt.Desktop.isDesktopSupported()) {
                java.awt.Desktop.getDesktop().open(receiptFile);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error generating receipt: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void reload() {
        tableModel.setRowCount(0);
        try {
            service.getAllPayments().forEach(payment -> {
                tableModel.addRow(new Object[]{
                        payment.getId(),
                        payment.getLeaseId(),
                        String.format("$%.2f", payment.getAmount()),
                        payment.getPaymentDate(),
                        payment.getStatus()
                });
            });
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to load payments: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
