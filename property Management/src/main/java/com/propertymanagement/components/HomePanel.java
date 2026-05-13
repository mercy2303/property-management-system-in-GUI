package com.propertymanagement.components;

import com.propertymanagement.services.PaymentService;
import com.propertymanagement.services.PropertyService;
import com.propertymanagement.services.ReportService;
import com.propertymanagement.services.TenantService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class HomePanel extends JPanel {
    private static final Color CARD_BG = UIStyles.CARD_BG;
    private static final Color CARD_HOVER_BG = new Color(26, 45, 80);

    public HomePanel() {
        UIStyles.stylePanel(this);
        setLayout(new BorderLayout(0, 20));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        com.propertymanagement.models.User user = com.propertymanagement.utils.SessionManager.getInstance().getCurrentUser();
        add(createProfileBanner(user), BorderLayout.NORTH);

        JPanel gridPanel = new JPanel(new GridLayout(2, 2, 14, 14));
        gridPanel.setOpaque(false);

        PropertyService propertyService = new PropertyService();
        TenantService tenantService = new TenantService();
        PaymentService paymentService = new PaymentService();
        ReportService reportService = new ReportService();

        gridPanel.add(createCard("Properties", String.valueOf(propertyService.getAllProperties().size()),
                "resources/images/property_icon.png"));
        gridPanel.add(createCard("Tenants", String.valueOf(tenantService.getAllTenants().size()),
                "resources/images/tenant_icon.png"));
        gridPanel.add(createCard("Payments", String.valueOf(paymentService.getAllPayments().size()), null));
        gridPanel.add(createCard("Reports", reportService.getMonthlySummary().length() > 0 ? "Ready" : "No data", null));
        
        add(gridPanel, BorderLayout.CENTER);
    }

    private JPanel createProfileBanner(com.propertymanagement.models.User user) {
        JPanel banner = new JPanel(new BorderLayout());
        UIStyles.styleCard(banner);
        banner.setBackground(CARD_BG);
        banner.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        if (user != null) {
            JLabel welcomeLabel = new JLabel("Welcome back, " + user.getUsername() + "!");
            welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
            welcomeLabel.setForeground(UIStyles.TEXT_MAIN);

            String roleStr = user.getRole() != null ? user.getRole().substring(0, 1).toUpperCase() + user.getRole().substring(1) : "Guest";
            JLabel roleLabel = new JLabel("Role: " + roleStr + "   |   Email: " + user.getEmail());
            roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            UIStyles.styleMuted(roleLabel);

            JPanel textPanel = new JPanel(new GridLayout(2, 1, 5, 5));
            textPanel.setOpaque(false);
            textPanel.add(welcomeLabel);
            textPanel.add(roleLabel);

            banner.add(textPanel, BorderLayout.CENTER);
        } else {
            JLabel welcomeLabel = new JLabel("Welcome to Property Management");
            welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
            welcomeLabel.setForeground(UIStyles.TEXT_MAIN);
            banner.add(welcomeLabel, BorderLayout.CENTER);
            
            JLabel loginLabel = new JLabel("Please log in to see your profile.");
            loginLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            UIStyles.styleMuted(loginLabel);
            banner.add(loginLabel, BorderLayout.SOUTH);
        }

        return banner;
    }

    private JPanel createCard(String title, String content, String iconPath) {
        JPanel card = new JPanel(new BorderLayout());
        UIStyles.styleCard(card);
        card.setBackground(CARD_BG);
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        headerPanel.setOpaque(false);

        if (iconPath != null) {
            java.io.File file = new java.io.File(iconPath);
            if (file.exists()) {
                try {
                    java.awt.image.BufferedImage img = javax.imageio.ImageIO.read(file);
                    java.awt.Image scaled = img.getScaledInstance(24, 24, java.awt.Image.SCALE_SMOOTH);
                    headerPanel.add(new JLabel(new ImageIcon(scaled)));
                } catch (Exception e) {
                    // Ignore missing or invalid image
                }
            }
        }

        JLabel titleLabel = new JLabel(title);
        UIStyles.styleMuted(titleLabel);
        headerPanel.add(titleLabel);

        JLabel valueLabel = new JLabel(content);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        valueLabel.setForeground(UIStyles.TEXT_MAIN);

        card.add(headerPanel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBackground(CARD_HOVER_BG);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setBackground(CARD_BG);
            }
        });
        return card;
    }
}
