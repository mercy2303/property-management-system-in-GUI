package com.propertymanagement.components;

import com.propertymanagement.services.PaymentService;
import com.propertymanagement.services.PropertyService;
import com.propertymanagement.services.TenantService;
import com.propertymanagement.utils.SessionManager;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AdminDashboardPanel extends JPanel {

    private static final Color ACCENT_BLUE   = new Color(82, 130, 255);
    private static final Color ACCENT_PURPLE = new Color(175, 82, 222);
    private static final Color ACCENT_RED    = new Color(255, 69, 58);
    private static final Color CARD_BG       = UIStyles.CARD_BG;

    public AdminDashboardPanel() {
        UIStyles.stylePanel(this);
        setLayout(new BorderLayout());

        JPanel innerPanel = new JPanel(new BorderLayout(0, 25));
        innerPanel.setOpaque(false);
        innerPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        innerPanel.add(buildHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 25));
        body.setOpaque(false);
        body.add(buildAdminStats(), BorderLayout.NORTH);
        body.add(buildSystemStatus(), BorderLayout.CENTER);
        
        innerPanel.add(body, BorderLayout.CENTER);

        add(innerPanel, BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("System Administrator Console");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(UIStyles.TEXT_MAIN);

        JLabel subtitle = new JLabel("Global overview of property management system resources.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(UIStyles.TEXT_MUTED);

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        textPanel.setOpaque(false);
        textPanel.add(title);
        textPanel.add(subtitle);

        header.add(textPanel, BorderLayout.WEST);
        return header;
    }

    private JPanel buildAdminStats() {
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        statsPanel.setOpaque(false);
        statsPanel.setPreferredSize(new Dimension(0, 130));

        try {
            PropertyService propertyService = new PropertyService();
            TenantService tenantService = new TenantService();
            PaymentService paymentService = new PaymentService();
            
            statsPanel.add(createAdminStatCard("Total Assets", String.valueOf(propertyService.getAllProperties().size()), "🏢", ACCENT_BLUE));
            statsPanel.add(createAdminStatCard("Active Users", String.valueOf(tenantService.getAllTenants().size() + 2), "👥", ACCENT_PURPLE));
            statsPanel.add(createAdminStatCard("System Logs", "24 Alerts", "🔔", ACCENT_RED));
        } catch (Exception ex) {
            statsPanel.add(createAdminStatCard("System Status", "Offline", "⚠️", ACCENT_RED));
        }
        
        return statsPanel;
    }

    private JPanel createAdminStatCard(String title, String value, String icon, Color accent) {
        JPanel card = new JPanel(new BorderLayout(10, 0));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        
        JPanel infoPanel = new JPanel(new GridLayout(2, 1));
        infoPanel.setOpaque(false);
        JLabel tLabel = new JLabel(title);
        tLabel.setForeground(UIStyles.TEXT_MUTED);
        JLabel vLabel = new JLabel(value);
        vLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        vLabel.setForeground(Color.WHITE);
        infoPanel.add(tLabel);
        infoPanel.add(vLabel);

        card.add(iconLabel, BorderLayout.WEST);
        card.add(infoPanel, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildSystemStatus() {
        JPanel statusPanel = new JPanel(new BorderLayout(0, 15));
        statusPanel.setBackground(CARD_BG);
        statusPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("System Health & Security");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        statusPanel.add(title, BorderLayout.NORTH);

        JPanel list = new JPanel(new GridLayout(0, 1, 0, 10));
        list.setOpaque(false);
        list.add(createStatusRow("Database Connectivity", "Operational", Color.GREEN));
        list.add(createStatusRow("RMI Server Status", "Active", Color.GREEN));
        list.add(createStatusRow("Last Backup", "2 hours ago", ACCENT_BLUE));
        list.add(createStatusRow("Security Patches", "Up to date", Color.GREEN));

        statusPanel.add(list, BorderLayout.CENTER);
        
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionPanel.setOpaque(false);
        
        JButton settingsBtn = new GradientButton("System Settings", 8);
        settingsBtn.addActionListener(e -> navigateTo(new SettingsPanel()));
        
        JButton auditBtn = new GradientButton("User Audit Logs", 8);
        auditBtn.addActionListener(e -> navigateTo(new AuditLogPanel()));

        actionPanel.add(settingsBtn);
        actionPanel.add(auditBtn);
        statusPanel.add(actionPanel, BorderLayout.SOUTH);

        return statusPanel;
    }

    private void navigateTo(JPanel panel) {
        Container parent = getParent();
        while (parent != null && !(parent instanceof MainFrame)) {
            parent = parent.getParent();
        }
        if (parent instanceof MainFrame mf) {
            mf.switchPanel(panel);
        }
    }

    private JPanel createStatusRow(String label, String value, Color statusColor) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        JLabel lbl = new JLabel(label);
        lbl.setForeground(UIStyles.TEXT_MUTED);
        JLabel val = new JLabel(value);
        val.setForeground(statusColor);
        val.setFont(new Font("Segoe UI", Font.BOLD, 13));
        row.add(lbl, BorderLayout.WEST);
        row.add(val, BorderLayout.EAST);
        row.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(255,255,255,20)));
        return row;
    }
}
