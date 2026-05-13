package com.propertymanagement.components;

import com.propertymanagement.utils.SessionManager;

import javax.swing.*;
import java.awt.*;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainFrame extends JFrame {
    private final GlassPanel contentContainer;
    private final JPanel cardPanel;
    private final CardLayout cardLayout;
    private final List<JButton> sidebarButtons = new ArrayList<>();
    private final Map<String, JPanel> panelCache = new HashMap<>();
    private JButton activeButton;

    public MainFrame() {
        this(buildInitialDashboard(), "Dashboard");
    }

    /** Returns the correct dashboard panel for the currently logged-in role. */
    private static JPanel buildInitialDashboard() {
        SessionManager sm = SessionManager.getInstance();
        if (sm.isAdmin())   return new AdminDashboardPanel();
        if (sm.isTenant())  return new TenantDashboardPanel();
        return new DashboardPanel(); // manager / guest
    }

    public MainFrame(JPanel initialPanel, String titleSuffix) {
        UIStyles.installLookAndFeelDefaults();
        setTitle("Property Management" + (titleSuffix == null || titleSuffix.isBlank() ? "" : " - " + titleSuffix));
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Real-world background image + dark overlay for readability.
        String bgPath = "/images/property_icon.png";
        BackgroundImagePanel background = new BackgroundImagePanel(bgPath, new Color(0, 0, 0, 160));
        background.setLayout(new BorderLayout());
        setContentPane(background);

        // Glass shell for main content
        Color glass = new Color(18, 28, 49, 150);
        contentContainer = new GlassPanel(glass);
        background.add(contentContainer, BorderLayout.CENTER);

        // CardLayout container for panels
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        cardPanel.setOpaque(false);
        contentContainer.add(cardPanel, BorderLayout.CENTER);

        // Sidebar
        background.add(createSidebar(), BorderLayout.WEST);

        // Default panel
        switchPanel(initialPanel);

        // Logout on close
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                SessionManager.getInstance().logout();
            }
        });
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(14, 22, 40));
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        JLabel brandLabel = new JLabel("PM");
        brandLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        brandLabel.setForeground(new Color(82, 130, 255));
        brandLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel brandSub = new JLabel("Property Mgmt");
        brandSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        brandSub.setForeground(UIStyles.TEXT_MUTED);
        brandSub.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(brandLabel);
        sidebar.add(brandSub);
        sidebar.add(Box.createRigidArea(new Dimension(0, 20)));

        // Dashboard label varies by role
        String dashLabel = "Dashboard";
        if (SessionManager.getInstance().isAdmin())   dashLabel = "Admin Console";
        else if (SessionManager.getInstance().isTenant()) dashLabel = "My Dashboard";

        JButton dashBtn = createSidebarButton(dashLabel, e -> navigateToSection("Dashboard"));
        sidebar.add(dashBtn);
        setActiveButton(dashBtn); // Default highlight
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        JSeparator sep = new JSeparator(JSeparator.HORIZONTAL);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setForeground(UIStyles.CARD_BORDER);
        sidebar.add(sep);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));

        if (canViewProperties()) {
            sidebar.add(createSidebarButton("Properties", e -> navigateToSection("Properties")));
            sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        if (canViewTenants()) {
            sidebar.add(createSidebarButton("Tenants", e -> navigateToSection("Tenants")));
            sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        if (canViewPayments()) {
            sidebar.add(createSidebarButton("Payments", e -> navigateToSection("Payments")));
            sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
            sidebar.add(createSidebarButton("Expenses", e -> navigateToSection("Expenses")));
            sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
            sidebar.add(createSidebarButton("Reports", e -> navigateToSection("Reports")));
            sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        if (canViewMaintenance()) {
            sidebar.add(createSidebarButton("Maintenance", e -> navigateToSection("Maintenance")));
            sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        if (SessionManager.getInstance().isTenant()) {
            // Tenants might have fewer sidebar options
        }

        sidebar.add(createSidebarButton("Profile", e -> navigateToSection("Profile")));
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(createSidebarButton("Notifications", e -> navigateToSection("Notifications")));
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        
        if (SessionManager.getInstance().isAdmin()) {
            sidebar.add(createSidebarButton("Settings", e -> navigateToSection("Settings")));
            sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        }
        
        sidebar.add(createSidebarButton("Logout", e -> logoutToMarketplace()));

        return sidebar;
    }

    private void navigateToSection(String name) {
        JPanel panel = panelCache.get(name);
        if (panel == null) {
            panel = createPanelForSection(name);
            panelCache.put(name, panel);
            cardPanel.add(panel, name);
        }
        cardLayout.show(cardPanel, name);
        
        for (JButton btn : sidebarButtons) {
            if (btn.getText().equalsIgnoreCase(name)) {
                setActiveButton(btn);
                break;
            }
        }
    }

    private JPanel createPanelForSection(String name) {
        switch (name) {
            case "Dashboard": 
                // Route each role to their specific dashboard
                if (SessionManager.getInstance().isAdmin()) {
                    return new AdminDashboardPanel();
                } else if (SessionManager.getInstance().isTenant()) {
                    return new TenantDashboardPanel();
                } else if (SessionManager.getInstance().isManager()) {
                    return new DashboardPanel(); // Manager dashboard
                } else {
                    return new DashboardPanel(); // Default/guest dashboard
                }
            case "Properties": return new PropertyPanel();
            case "Tenants": return new TenantPanel();
            case "Payments": return new PaymentPanel();
            case "Expenses": return new ExpensePanel();
            case "Reports": return new ReportPanel();
            case "Maintenance": return new MaintenancePanel();
            case "Profile": return new ProfilePanel();
            case "Notifications": return new NotificationPanel();
            case "Settings": return new SettingsPanel();
            case "AuditLogs": return new AuditLogPanel();
            default: 
                // Default routing based on role
                if (SessionManager.getInstance().isAdmin()) {
                    return new AdminDashboardPanel();
                } else if (SessionManager.getInstance().isTenant()) {
                    return new TenantDashboardPanel();
                } else {
                    return new DashboardPanel();
                }
        }
    }

    private JButton createSidebarButton(String text, java.awt.event.ActionListener listener) {
        JButton btn = new JButton(text);
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Short.MAX_VALUE, 40));
        btn.setFocusPainted(false);
        btn.setBackground(new Color(20, 30, 50));
        btn.setForeground(UIStyles.TEXT_MUTED);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));
        
        btn.addActionListener(e -> {
            setActiveButton(btn);
            listener.actionPerformed(e);
        });

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (btn != activeButton) {
                    btn.setBackground(new Color(45, 65, 105));
                    btn.setForeground(Color.WHITE);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (btn != activeButton) {
                    btn.setBackground(new Color(20, 30, 50));
                    btn.setForeground(UIStyles.TEXT_MUTED);
                }
            }
        });

        sidebarButtons.add(btn);
        return btn;
    }

    private void setActiveButton(JButton btn) {
        if (activeButton != null) {
            activeButton.setBackground(new Color(20, 30, 50));
            activeButton.setForeground(UIStyles.TEXT_MUTED);
        }
        activeButton = btn;
        if (activeButton != null) {
            activeButton.setBackground(new Color(82, 130, 255));
            activeButton.setForeground(Color.WHITE);
        }
    }

    public void switchPanel(JPanel panel) {
        String name = "Dashboard";
        if (panel instanceof DashboardPanel) name = "Dashboard";
        else if (panel instanceof PropertyPanel) name = "Properties";
        else if (panel instanceof TenantPanel) name = "Tenants";
        else if (panel instanceof PaymentPanel) name = "Payments";
        else if (panel instanceof ExpensePanel) name = "Expenses";
        else if (panel instanceof ReportPanel) name = "Reports";
        else if (panel instanceof MaintenancePanel) name = "Maintenance";
        else if (panel instanceof ProfilePanel) name = "Profile";
        else if (panel instanceof NotificationPanel) name = "Notifications";
        else if (panel instanceof SettingsPanel) name = "Settings";
        else if (panel instanceof AuditLogPanel) name = "AuditLogs";
        
        // Update cache with this specific instance if it's new
        panelCache.put(name, panel);
        cardPanel.add(panel, name);
        navigateToSection(name);
    }

    private boolean canViewProperties() {
        return SessionManager.getInstance().isLoggedIn();
    }

    private boolean canViewTenants() {
        return SessionManager.getInstance().isAdmin() || SessionManager.getInstance().isManager();
    }

    private boolean canViewPayments() {
        return SessionManager.getInstance().isLoggedIn();
    }

    private boolean canViewMaintenance() {
        return SessionManager.getInstance().isLoggedIn();
    }

    private void logoutToMarketplace() {
        SessionManager.getInstance().logout();
        new MarketplaceFrame().setVisible(true);
        dispose();
    }

    public static void main(String[] args) {
        initializeFlatLaf();
        SwingUtilities.invokeLater(() -> {
            // Always open Marketplace first (as requested)
            new MarketplaceFrame().setVisible(true);
        });
    }

    private static void initializeFlatLaf() {
        // Optional: if FlatLaf jar is available, enable it.
        try {
            Class<?> darkLaf = Class.forName("com.formdev.flatlaf.FlatDarkLaf");
            darkLaf.getMethod("setup").invoke(null);
        } catch (Throwable ignored) {
            // Keep existing Swing styles if FlatLaf isn't on the classpath.
        }
    }
}