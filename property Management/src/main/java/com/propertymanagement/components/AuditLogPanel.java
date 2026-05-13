package com.propertymanagement.components;

import com.propertymanagement.database.DatabaseConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class AuditLogPanel extends JPanel {

    private final DefaultTableModel tableModel;
    private final JLabel statusLabel;

    public AuditLogPanel() {
        UIStyles.stylePanel(this);
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        // ── Header ────────────────────────────────────────────────────────────
        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);

        JLabel title = new JLabel("System Audit Logs");
        UIStyles.styleTitle(title, 26);
        headerRow.add(title, BorderLayout.WEST);

        statusLabel = new JLabel("", SwingConstants.RIGHT);
        statusLabel.setForeground(UIStyles.TEXT_MUTED);
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        headerRow.add(statusLabel, BorderLayout.EAST);

        add(headerRow, BorderLayout.NORTH);

        // ── Table ─────────────────────────────────────────────────────────────
        String[] cols = {"Timestamp", "User", "Action", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(tableModel);
        UIStyles.styleTable(table);
        table.setRowHeight(28);
        table.getTableHeader().setReorderingAllowed(false);

        // Color-code the Status column
        table.getColumnModel().getColumn(3).setCellRenderer(new StatusRenderer());

        // Wider Action column
        table.getColumnModel().getColumn(0).setPreferredWidth(160);
        table.getColumnModel().getColumn(1).setPreferredWidth(100);
        table.getColumnModel().getColumn(2).setPreferredWidth(380);
        table.getColumnModel().getColumn(3).setPreferredWidth(90);

        add(new JScrollPane(table), BorderLayout.CENTER);

        // ── Footer buttons ────────────────────────────────────────────────────
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);

        GradientButton refreshBtn = new GradientButton("Refresh", 8);
        refreshBtn.addActionListener(e -> loadLogs());
        footer.add(refreshBtn);

        GradientButton backBtn = new GradientButton("Back to Dashboard", 10);
        backBtn.addActionListener(e -> {
            Container parent = getParent();
            while (parent != null && !(parent instanceof MainFrame)) {
                parent = parent.getParent();
            }
            if (parent instanceof MainFrame mf) {
                mf.switchPanel(new AdminDashboardPanel());
            }
        });
        footer.add(backBtn);

        add(footer, BorderLayout.SOUTH);

        // Load real data
        loadLogs();
    }

    private void loadLogs() {
        statusLabel.setText("Loading...");
        tableModel.setRowCount(0);

        SwingWorker<List<Object[]>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Object[]> doInBackground() {
                List<Object[]> rows = new ArrayList<>();
                try {
                    // Ensure table exists before querying
                    ensureAuditTable();
                    Connection conn = DatabaseConnection.getInstance().getConnection();
                    String sql = "SELECT timestamp, username, action, status " +
                                 "FROM audit_logs ORDER BY timestamp DESC LIMIT 200";
                    try (Statement stmt = conn.createStatement();
                         ResultSet rs = stmt.executeQuery(sql)) {
                        while (rs.next()) {
                            rows.add(new Object[]{
                                rs.getString("timestamp"),
                                rs.getString("username"),
                                rs.getString("action"),
                                rs.getString("status")
                            });
                        }
                    }
                } catch (Exception ex) {
                    rows.add(new Object[]{"—", "—", "No audit data available: " + ex.getMessage(), "—"});
                }
                return rows;
            }

            @Override
            protected void done() {
                try {
                    List<Object[]> rows = get();
                    for (Object[] row : rows) {
                        tableModel.addRow(row);
                    }
                    int count = tableModel.getRowCount();
                    statusLabel.setText(count + " record" + (count == 1 ? "" : "s") + " found");
                } catch (Exception ex) {
                    statusLabel.setText("Error loading logs");
                }
            }
        };
        worker.execute();
    }

    private void ensureAuditTable() {
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            String sql = "CREATE TABLE IF NOT EXISTS audit_logs (" +
                         "id INT AUTO_INCREMENT PRIMARY KEY, " +
                         "timestamp DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
                         "username VARCHAR(100) NOT NULL, " +
                         "action VARCHAR(255) NOT NULL, " +
                         "status VARCHAR(50) NOT NULL" +
                         ")";
            try (Statement stmt = conn.createStatement()) {
                stmt.execute(sql);
            }
        } catch (Exception ignored) {}
    }

    // ── Status cell renderer ──────────────────────────────────────────────────
    private static class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int col) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, col);
            lbl.setHorizontalAlignment(SwingConstants.CENTER);
            if (!isSelected) {
                String v = value == null ? "" : value.toString().toUpperCase();
                switch (v) {
                    case "SUCCESS"   -> { lbl.setForeground(new Color(52, 199, 89));  lbl.setBackground(new Color(52,199,89,30)); }
                    case "FAILED"    -> { lbl.setForeground(new Color(255, 69, 58));  lbl.setBackground(new Color(255,69,58,30)); }
                    case "PENDING"   -> { lbl.setForeground(new Color(255, 214, 10)); lbl.setBackground(new Color(255,214,10,30)); }
                    case "COMPLETED" -> { lbl.setForeground(new Color(52, 199, 89));  lbl.setBackground(new Color(52,199,89,30)); }
                    default          -> { lbl.setForeground(UIStyles.TEXT_MUTED);     lbl.setBackground(UIStyles.CARD_BG); }
                }
                lbl.setOpaque(true);
            }
            return lbl;
        }
    }
}
