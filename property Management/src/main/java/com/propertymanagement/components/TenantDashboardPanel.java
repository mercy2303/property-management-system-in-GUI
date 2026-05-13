package com.propertymanagement.components;

import com.propertymanagement.database.DatabaseConnection;
import com.propertymanagement.models.User;
import com.propertymanagement.utils.SessionManager;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TenantDashboardPanel extends JPanel {

    private static final Color ACCENT_BLUE   = new Color(82, 130, 255);
    private static final Color ACCENT_GREEN  = new Color(52, 199, 89);
    private static final Color ACCENT_ORANGE = new Color(255, 159, 64);
    private static final Color CARD_BG       = UIStyles.CARD_BG;
    private static final Color SECTION_TITLE = new Color(240, 246, 255);

    // Stat labels — updated after DB load
    private final JLabel propertyValueLabel  = makeValueLabel("Loading...");
    private final JLabel nextPaymentLabel    = makeValueLabel("Loading...");
    private final JLabel repairCountLabel    = makeValueLabel("Loading...");

    // Table models
    private final DefaultTableModel paymentsModel    = new DefaultTableModel(
            new String[]{"Date", "Amount", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final DefaultTableModel maintenanceModel = new DefaultTableModel(
            new String[]{"Description", "Date", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    public TenantDashboardPanel() {
        UIStyles.stylePanel(this);
        setLayout(new BorderLayout());

        JPanel innerPanel = new JPanel(new BorderLayout(0, 20));
        innerPanel.setOpaque(false);
        innerPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        innerPanel.add(buildHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 20));
        body.setOpaque(false);
        body.add(buildStatsRow(), BorderLayout.NORTH);
        body.add(buildMainContent(), BorderLayout.CENTER);

        innerPanel.add(body, BorderLayout.CENTER);

        JScrollPane scroll = new JScrollPane(innerPanel);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        add(scroll, BorderLayout.CENTER);

        // Load real data from DB
        loadTenantData();
    }

    // =========================================================================
    // Header
    // =========================================================================
    private JPanel buildHeader() {
        User user = SessionManager.getInstance().getCurrentUser();
        String name = user != null ? user.getUsername() : "Tenant";

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel welcome = new JLabel("Welcome back, " + name + "!");
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 26));
        welcome.setForeground(UIStyles.TEXT_MAIN);

        JLabel subtitle = new JLabel("Manage your residency and stay updated with your property.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(UIStyles.TEXT_MUTED);

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        textPanel.setOpaque(false);
        textPanel.add(welcome);
        textPanel.add(subtitle);

        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy"));
        JLabel dateLabel = new JLabel(dateStr, SwingConstants.RIGHT);
        dateLabel.setForeground(UIStyles.TEXT_MUTED);
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        header.add(textPanel, BorderLayout.WEST);
        header.add(dateLabel, BorderLayout.EAST);
        return header;
    }

    // =========================================================================
    // Stats row — labels are pre-created and updated after DB load
    // =========================================================================
    private JPanel buildStatsRow() {
        JPanel row = new JPanel(new GridLayout(1, 3, 20, 0));
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(0, 120));

        row.add(buildStatCard("🏠  My Property",    propertyValueLabel,  ACCENT_BLUE));
        row.add(buildStatCard("💳  Next Payment",   nextPaymentLabel,    ACCENT_GREEN));
        row.add(buildStatCard("🔧  Repair Requests", repairCountLabel,   ACCENT_ORANGE));

        return row;
    }

    private JPanel buildStatCard(String title, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 5));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        JLabel tLabel = new JLabel(title);
        tLabel.setForeground(UIStyles.TEXT_MUTED);
        tLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));

        card.add(tLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private static JLabel makeValueLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(Color.WHITE);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 20));
        return lbl;
    }

    // =========================================================================
    // Main content — payments + maintenance tables
    // =========================================================================
    private JPanel buildMainContent() {
        JPanel wrapper = new JPanel(new GridLayout(1, 2, 20, 0));
        wrapper.setOpaque(false);
        wrapper.add(buildRecentPayments());
        wrapper.add(buildMaintenanceSection());
        return wrapper;
    }

    private JPanel buildRecentPayments() {
        JPanel panel = buildSection("Recent Payments");

        JTable table = new JTable(paymentsModel);
        UIStyles.styleTable(table);
        table.getColumnModel().getColumn(2).setCellRenderer(new StatusRenderer());

        JScrollPane sp = new JScrollPane(table);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        panel.add(sp, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildMaintenanceSection() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel lbl = new JLabel("Maintenance Requests");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lbl.setForeground(SECTION_TITLE);

        GradientButton requestBtn = new GradientButton("New Request", 8);
        requestBtn.setPreferredSize(new Dimension(120, 30));
        requestBtn.addActionListener(e -> navigateTo(new MaintenancePanel()));

        header.add(lbl, BorderLayout.WEST);
        header.add(requestBtn, BorderLayout.EAST);
        panel.add(header, BorderLayout.NORTH);

        JTable table = new JTable(maintenanceModel);
        UIStyles.styleTable(table);
        table.getColumnModel().getColumn(2).setCellRenderer(new StatusRenderer());

        JScrollPane sp = new JScrollPane(table);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        panel.add(sp, BorderLayout.CENTER);
        return panel;
    }

    // =========================================================================
    // DB loading — runs in background thread
    // =========================================================================
    private void loadTenantData() {
        User user = SessionManager.getInstance().getCurrentUser();
        if (user == null) {
            setFallback("Not logged in");
            return;
        }

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            // Results collected in background
            String propertyText  = "No active lease";
            String nextPayment   = "—";
            String repairText    = "0 Pending";
            int    tenantId      = -1;

            @Override
            protected Void doInBackground() {
                try {
                    Connection conn = DatabaseConnection.getInstance().getConnection();

                    // 1. Find tenant ID by matching username or email
                    tenantId = resolveTenantId(conn, user);
                    if (tenantId == -1) return null;

                    // 2. Active lease → property address
                    String leaseQuery =
                        "SELECT l.id AS lease_id, l.monthly_rent, p.address " +
                        "FROM leases l " +
                        "JOIN properties p ON l.property_id = p.id " +
                        "WHERE l.tenant_id = ? " +
                        "ORDER BY l.start_date DESC LIMIT 1";
                    int leaseId = -1;
                    try (PreparedStatement ps = conn.prepareStatement(leaseQuery)) {
                        ps.setInt(1, tenantId);
                        ResultSet rs = ps.executeQuery();
                        if (rs.next()) {
                            propertyText = rs.getString("address");
                            leaseId      = rs.getInt("lease_id");
                            BigDecimal rent = rs.getBigDecimal("monthly_rent");
                            nextPayment = rent != null ? "$" + String.format("%.2f", rent) : "—";
                        }
                    }

                    // 3. Recent payments for this tenant's lease(s)
                    String payQuery =
                        "SELECT p.payment_date, p.amount, p.status " +
                        "FROM payments p " +
                        "JOIN leases l ON p.lease_id = l.id " +
                        "WHERE l.tenant_id = ? " +
                        "ORDER BY p.payment_date DESC LIMIT 5";
                    try (PreparedStatement ps = conn.prepareStatement(payQuery)) {
                        ps.setInt(1, tenantId);
                        ResultSet rs = ps.executeQuery();
                        while (rs.next()) {
                            paymentsModel.addRow(new Object[]{
                                rs.getString("payment_date"),
                                "$" + rs.getBigDecimal("amount").toPlainString(),
                                rs.getString("status")
                            });
                        }
                    }
                    if (paymentsModel.getRowCount() == 0) {
                        paymentsModel.addRow(new Object[]{"—", "—", "No payments yet"});
                    }

                    // 4. Maintenance requests for tenant's property
                    if (leaseId != -1) {
                        String maintQuery =
                            "SELECT mr.description, mr.request_date, mr.is_resolved " +
                            "FROM maintenance_requests mr " +
                            "JOIN leases l ON mr.property_id = l.property_id " +
                            "WHERE l.tenant_id = ? " +
                            "ORDER BY mr.request_date DESC LIMIT 10";
                        int pending = 0;
                        try (PreparedStatement ps = conn.prepareStatement(maintQuery)) {
                            ps.setInt(1, tenantId);
                            ResultSet rs = ps.executeQuery();
                            while (rs.next()) {
                                boolean resolved = rs.getBoolean("is_resolved");
                                if (!resolved) pending++;
                                maintenanceModel.addRow(new Object[]{
                                    rs.getString("description"),
                                    rs.getString("request_date"),
                                    resolved ? "RESOLVED" : "PENDING"
                                });
                            }
                        }
                        repairText = pending + " Pending";
                    }
                    if (maintenanceModel.getRowCount() == 0) {
                        maintenanceModel.addRow(new Object[]{"No requests", "—", "—"});
                    }

                } catch (Exception ex) {
                    propertyText = "DB error";
                    nextPayment  = "—";
                    repairText   = "—";
                }
                return null;
            }

            @Override
            protected void done() {
                propertyValueLabel.setText(propertyText);
                nextPaymentLabel.setText(nextPayment);
                repairCountLabel.setText(repairText);
            }
        };
        worker.execute();
    }

    /**
     * Tries to find the tenants.id for the logged-in user.
     * Matches by email first, then by username == name.
     */
    private int resolveTenantId(Connection conn, User user) throws SQLException {
        // Try email match
        if (user.getEmail() != null && !user.getEmail().isBlank()) {
            String sql = "SELECT id FROM tenants WHERE email = ? LIMIT 1";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, user.getEmail());
                ResultSet rs = ps.executeQuery();
                if (rs.next()) return rs.getInt("id");
            }
        }
        // Try name match (username == tenant name)
        String sql = "SELECT id FROM tenants WHERE name = ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("id");
        }
        return -1;
    }

    private void setFallback(String msg) {
        propertyValueLabel.setText(msg);
        nextPaymentLabel.setText("—");
        repairCountLabel.setText("—");
    }

    // =========================================================================
    // Navigation
    // =========================================================================
    private void navigateTo(JPanel target) {
        Container parent = getParent();
        while (parent != null && !(parent instanceof MainFrame)) {
            parent = parent.getParent();
        }
        if (parent instanceof MainFrame mf) {
            mf.switchPanel(target);
        }
    }

    private JPanel buildSection(String title) {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(CARD_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lbl.setForeground(SECTION_TITLE);
        panel.add(lbl, BorderLayout.NORTH);
        return panel;
    }

    // =========================================================================
    // Status cell renderer
    // =========================================================================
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
                    case "COMPLETED", "RESOLVED" ->
                        { lbl.setForeground(new Color(52, 199, 89));  lbl.setBackground(new Color(52,199,89,30)); }
                    case "PENDING" ->
                        { lbl.setForeground(new Color(255, 214, 10)); lbl.setBackground(new Color(255,214,10,30)); }
                    case "FAILED" ->
                        { lbl.setForeground(new Color(255, 69, 58));  lbl.setBackground(new Color(255,69,58,30)); }
                    default ->
                        { lbl.setForeground(UIStyles.TEXT_MUTED);     lbl.setBackground(UIStyles.CARD_BG); }
                }
                lbl.setOpaque(true);
            }
            return lbl;
        }
    }
}
