package com.propertymanagement.components;

import com.propertymanagement.models.MaintenanceRequest;
import com.propertymanagement.models.Payment;
import com.propertymanagement.models.User;
import com.propertymanagement.services.MaintenanceService;
import com.propertymanagement.services.PaymentService;
import com.propertymanagement.services.PropertyService;
import com.propertymanagement.services.TenantService;
import com.propertymanagement.utils.SessionManager;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DashboardPanel extends JPanel {

    // Accent colours
    private static final Color ACCENT_BLUE   = new Color(82, 130, 255);
    private static final Color ACCENT_GREEN  = new Color(52, 199, 89);
    private static final Color ACCENT_ORANGE = new Color(255, 159, 64);
    private static final Color ACCENT_PURPLE = new Color(175, 82, 222);
    private static final Color CARD_BG       = UIStyles.CARD_BG;
    private static final Color CARD_HOVER    = new Color(26, 40, 68);
    private static final Color SECTION_TITLE = new Color(240, 246, 255);

    public DashboardPanel() {
        UIStyles.stylePanel(this);
        setLayout(new BorderLayout(0, 0));

        // Outer scroll
        JPanel innerPanel = new JPanel(new BorderLayout(0, 18));
        innerPanel.setOpaque(false);
        innerPanel.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));

        // ---- Header ----
        innerPanel.add(buildHeader(), BorderLayout.NORTH);

        // ---- Body (stats + activity) ----
        JPanel body = new JPanel(new BorderLayout(0, 18));
        body.setOpaque(false);
        body.add(buildStatsRow(), BorderLayout.NORTH);
        body.add(buildActivityAndQuickActions(), BorderLayout.CENTER);
        innerPanel.add(body, BorderLayout.CENTER);

        JScrollPane scroll = new JScrollPane(innerPanel);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    // -------------------------------------------------------------------------
    // Header  (profile banner + greeting)
    // -------------------------------------------------------------------------
    private JPanel buildHeader() {
        User user = SessionManager.getInstance().getCurrentUser();
        String name     = (user != null) ? user.getUsername() : "Guest";
        String role     = (user != null && user.getRole() != null) ? user.getRole() : "guest";
        String greeting = getGreeting();

        // outer card
        JPanel header = new JPanel(new BorderLayout(18, 0));
        header.setOpaque(true);
        header.setBackground(new Color(18, 28, 49));
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, ACCENT_BLUE),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UIStyles.CARD_BORDER, 1),
                        BorderFactory.createEmptyBorder(18, 22, 18, 22)
                )
        ));

        // avatar circle (initials with gradient)
        final String initials = getInitials(name);
        JPanel avatarPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, ACCENT_BLUE, getWidth(), getHeight(),
                        new Color(175, 82, 222));
                g2.setPaint(gp);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 24));
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth()  - fm.stringWidth(initials)) / 2;
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(initials, x, y);
                g2.dispose();
            }
        };
        avatarPanel.setPreferredSize(new Dimension(68, 68));
        avatarPanel.setOpaque(false);

        JPanel avatarWrapper = new JPanel(new GridBagLayout());
        avatarWrapper.setOpaque(false);
        avatarWrapper.add(avatarPanel);

        // name + role badge
        JLabel nameLabel = new JLabel(capitalize(name));
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        nameLabel.setForeground(UIStyles.TEXT_MAIN);

        JLabel roleLabel = new JLabel("  " + capitalize(role) + "  ");
        roleLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        roleLabel.setForeground(ACCENT_BLUE);
        roleLabel.setOpaque(true);
        roleLabel.setBackground(new Color(82, 130, 255, 30));
        roleLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(82, 130, 255, 90), 1, true),
                BorderFactory.createEmptyBorder(2, 6, 2, 6)
        ));

        JLabel greetLabel = new JLabel(greeting + "! Here's your portfolio overview.");
        greetLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        greetLabel.setForeground(UIStyles.TEXT_MUTED);

        JPanel nameBadgeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        nameBadgeRow.setOpaque(false);
        nameBadgeRow.add(nameLabel);
        nameBadgeRow.add(roleLabel);

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 4));
        textPanel.setOpaque(false);
        textPanel.add(nameBadgeRow);
        textPanel.add(greetLabel);

        // date (right side)
        String dateStr = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy"));
        JLabel dateLabel = new JLabel(dateStr, SwingConstants.RIGHT);
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        dateLabel.setForeground(UIStyles.TEXT_MUTED);

        header.add(avatarWrapper, BorderLayout.WEST);
        header.add(textPanel,    BorderLayout.CENTER);
        header.add(dateLabel,    BorderLayout.EAST);
        return header;
    }

    /** Returns up to 2 initials from the username. */
    private String getInitials(String username) {
        if (username == null || username.isEmpty()) return "?";
        String[] parts = username.split("[\\s_\\-]+");
        if (parts.length >= 2)
            return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase();
        return username.substring(0, Math.min(2, username.length())).toUpperCase();
    }


    // -------------------------------------------------------------------------
    // Stats row
    // -------------------------------------------------------------------------
    private JPanel buildStatsRow() {
        // Load data safely
        int propCount = 0, tenantCount = 0, paymentCount = 0, maintCount = 0;
        BigDecimal totalRevenue = BigDecimal.ZERO;
        try {
            propCount   = new PropertyService().getAllProperties().size();
            tenantCount = new TenantService().getAllTenants().size();
            List<Payment> payments = new PaymentService().getAllPayments();
            paymentCount = payments.size();
            for (Payment p : payments) {
                if (p.getAmount() != null) totalRevenue = totalRevenue.add(p.getAmount());
            }
            maintCount = (int) new MaintenanceService().getAllRequests()
                    .stream().filter(r -> !r.isResolved()).count();
        } catch (Exception ignored) {}

        JPanel row = new JPanel(new GridLayout(1, 4, 14, 0));
        row.setOpaque(false);
        row.add(buildStatCard("Properties",      String.valueOf(propCount),   "🏢", ACCENT_BLUE,   new PropertyPanel()));
        row.add(buildStatCard("Tenants",          String.valueOf(tenantCount), "👥", ACCENT_GREEN,  new TenantPanel()));
        row.add(buildStatCard("Total Payments",   String.valueOf(paymentCount),"💳", ACCENT_ORANGE, new PaymentPanel()));
        row.add(buildStatCard("Pending Repairs",  String.valueOf(maintCount),  "🔧", ACCENT_PURPLE, new MaintenancePanel()));
        return row;
    }

    private JPanel buildStatCard(String title, String value, String emoji, Color accent, JPanel targetPanel) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(CARD_BG);
        card.setOpaque(true);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UIStyles.CARD_BORDER, 1),
                        BorderFactory.createEmptyBorder(16, 16, 16, 16)
                )
        ));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel emojiLabel = new JLabel(emoji + "  " + title);
        emojiLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        emojiLabel.setForeground(UIStyles.TEXT_MUTED);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        valueLabel.setForeground(accent);
        valueLabel.setHorizontalAlignment(SwingConstants.LEFT);

        card.add(emojiLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        // Hover & Click
        card.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { card.setBackground(CARD_HOVER); }
            @Override public void mouseExited(MouseEvent e)  { card.setBackground(CARD_BG);    }
            @Override public void mouseClicked(MouseEvent e) { navigateTo(targetPanel); }
        });
        return card;
    }

    // -------------------------------------------------------------------------
    // Activity + Quick Actions
    // -------------------------------------------------------------------------
    private JPanel buildActivityAndQuickActions() {
        JPanel wrapper = new JPanel(new GridLayout(1, 2, 14, 0));
        wrapper.setOpaque(false);
        wrapper.add(buildRecentPaymentsPanel());
        JPanel rightCol = new JPanel(new BorderLayout(0, 18));
        rightCol.setOpaque(false);
        rightCol.add(buildAnalyticsPanel(), BorderLayout.NORTH);
        rightCol.add(buildRightColumn(), BorderLayout.CENTER);
        wrapper.add(rightCol);
        return wrapper;
    }

    private JPanel buildAnalyticsPanel() {
        JPanel panel = buildSectionCard("📊  Financial Overview");
        Map<String, BigDecimal> data = new LinkedHashMap<>();
        
        BigDecimal revenue = BigDecimal.ZERO;
        BigDecimal expenses = BigDecimal.ZERO;
        try {
            List<Payment> payments = new PaymentService().getAllPayments();
            for (Payment p : payments) {
                if (p.getStatus() == com.propertymanagement.models.PaymentStatus.COMPLETED) {
                    revenue = revenue.add(p.getAmount());
                }
            }
            expenses = new com.propertymanagement.services.ExpenseService().getAllExpenses()
                    .stream().map(com.propertymanagement.models.Expense::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        } catch (Exception ignored) {}

        data.put("Revenue", revenue);
        data.put("Expenses", expenses);

        panel.add(new SimpleBarChart(data), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildRecentPaymentsPanel() {
        JPanel panel = buildSectionCard("💳  Recent Payments");

        String[] cols = {"Lease ID", "Amount", "Date", "Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        try {
            List<Payment> payments = new PaymentService().getAllPayments();
            int limit = Math.min(payments.size(), 7);
            for (int i = 0; i < limit; i++) {
                Payment p = payments.get(i);
                model.addRow(new Object[]{
                        p.getLeaseId(),
                        p.getAmount() != null ? "$" + p.getAmount() : "—",
                        p.getPaymentDate() != null ? p.getPaymentDate().toString() : "—",
                        p.getStatus() != null ? p.getStatus().toString() : "—"
                });
            }
        } catch (Exception ignored) {}

        if (model.getRowCount() == 0) {
            model.addRow(new Object[]{"—", "—", "—", "No data"});
        }

        JTable table = buildStyledTable(model);
        // Colour the Status column
        table.getColumnModel().getColumn(3).setCellRenderer(new StatusCellRenderer());

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getViewport().setBackground(CARD_BG);

        panel.add(sp, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildRightColumn() {
        JPanel col = new JPanel(new BorderLayout(0, 14));
        col.setOpaque(false);
        col.add(buildPendingMaintenancePanel(), BorderLayout.NORTH);
        col.add(buildQuickActionsPanel(), BorderLayout.CENTER);
        return col;
    }

    private JPanel buildPendingMaintenancePanel() {
        JPanel panel = buildSectionCard("🔧  Pending Maintenance");

        String[] cols = {"Property ID", "Description", "Date"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        try {
            List<MaintenanceRequest> requests = new MaintenanceService().getAllRequests();
            int limit = 0;
            for (MaintenanceRequest r : requests) {
                if (!r.isResolved() && limit < 5) {
                    model.addRow(new Object[]{
                            r.getPropertyId(),
                            truncate(r.getDescription(), 30),
                            r.getRequestDate() != null ? r.getRequestDate().toString() : "—"
                    });
                    limit++;
                }
            }
        } catch (Exception ignored) {}

        if (model.getRowCount() == 0) {
            model.addRow(new Object[]{"—", "All clear", "—"});
        }

        JTable table = buildStyledTable(model);
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getViewport().setBackground(CARD_BG);
        sp.setPreferredSize(new Dimension(0, 160));

        panel.add(sp, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildQuickActionsPanel() {
        JPanel panel = buildSectionCard("⚡  Quick Actions");
        JPanel grid = new JPanel(new GridLayout(0, 2, 10, 10));
        grid.setOpaque(false);
        grid.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        grid.add(buildQuickBtn("Add Property",   ACCENT_BLUE,   e -> navigateTo(new PropertyPanel())));
        grid.add(buildQuickBtn("Add Tenant",      ACCENT_GREEN,  e -> navigateTo(new TenantPanel())));
        grid.add(buildQuickBtn("Record Payment",  ACCENT_ORANGE, e -> navigateTo(new PaymentPanel())));
        grid.add(buildQuickBtn("Maintenance",     ACCENT_PURPLE, e -> navigateTo(new MaintenancePanel())));
        grid.add(buildQuickBtn("Log Expense",     new Color(255, 69, 58), e -> navigateTo(new ExpensePanel())));

        panel.add(grid, BorderLayout.CENTER);
        return panel;
    }

    private JButton buildQuickBtn(String text, Color color, java.awt.event.ActionListener listener) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(color.darker().darker());
        btn.setOpaque(true);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color, 1),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        btn.addActionListener(listener);
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(color); }
            @Override public void mouseExited(MouseEvent e)  { btn.setBackground(color.darker().darker()); }
        });
        return btn;
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------
    private JPanel buildSectionCard(String title) {
        JPanel panel = new JPanel(new BorderLayout(0, 0));
        panel.setBackground(CARD_BG);
        panel.setOpaque(true);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyles.CARD_BORDER, 1),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));

        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font("Segoe UI Emoji", Font.BOLD, 15));
        lbl.setForeground(SECTION_TITLE);
        lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UIStyles.CARD_BORDER));

        panel.add(lbl, BorderLayout.NORTH);
        return panel;
    }

    private JTable buildStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        UIStyles.styleTable(table);
        table.setRowHeight(26);
        table.setIntercellSpacing(new Dimension(0, 2));
        table.setShowGrid(false);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(center);
        }

        table.getTableHeader().setReorderingAllowed(false);
        return table;
    }

    private void navigateTo(JPanel panel) {
        // Walk up the component tree to find MainFrame and call switchPanel via reflection
        Container parent = getParent();
        while (parent != null && !(parent instanceof MainFrame)) {
            parent = parent.getParent();
        }
        if (parent instanceof MainFrame mf) {
            mf.switchPanel(panel);
        }
    }

    private String getGreeting() {
        int hour = LocalDateTime.now().getHour();
        if (hour < 12) return "Good morning";
        if (hour < 18) return "Good afternoon";
        return "Good evening";
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private String truncate(String s, int maxLen) {
        if (s == null) return "—";
        return s.length() <= maxLen ? s : s.substring(0, maxLen - 3) + "...";
    }

    // -------------------------------------------------------------------------
    // Status cell renderer
    // -------------------------------------------------------------------------
    private static class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
            lbl.setHorizontalAlignment(SwingConstants.CENTER);
            String v = value == null ? "" : value.toString().toUpperCase();
            if (!isSelected) {
                switch (v) {
                    case "COMPLETED" -> { lbl.setForeground(new Color(52, 199, 89));  lbl.setBackground(new Color(52,199,89,40)); }
                    case "PENDING"   -> { lbl.setForeground(new Color(255,214,10));   lbl.setBackground(new Color(255,214,10,40)); }
                    case "FAILED"    -> { lbl.setForeground(new Color(255, 69, 58));  lbl.setBackground(new Color(255,69,58,40)); }
                    default          -> { lbl.setForeground(UIStyles.TEXT_MUTED);     lbl.setBackground(UIStyles.CARD_BG); }
                }
                lbl.setOpaque(true);
            }
            return lbl;
        }
    }
}
