package com.propertymanagement.components;

import com.propertymanagement.models.User;
import com.propertymanagement.utils.SessionManager;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class MarketplaceFrame extends JFrame {
    private final JPanel contentPanel = new JPanel(new CardLayout());
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();

    public MarketplaceFrame() {
        UIStyles.installLookAndFeelDefaults();

        setTitle("Property Management");
        setSize(1100, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLayout(new BorderLayout());

        // Marketplace hero background with a stronger dark overlay for better readability.
        String bgPath = "/images/property_icon.png";
        BackgroundImagePanel background = new BackgroundImagePanel(bgPath, new Color(8, 18, 36, 190));
        background.setLayout(new BorderLayout());
        setContentPane(background);

        add(createTopNavigation(), BorderLayout.NORTH);

        contentPanel.setOpaque(false);
        contentPanel.add(new MarketplacePanel(), "Products");
        contentPanel.add(createCategoriesPanel(), "Categories");
        contentPanel.add(new AboutUsPanel(), "About Us");
        contentPanel.add(createContactUsPanel(), "Contact Us");
        contentPanel.add(new LoginPanel(), "Login");
        contentPanel.add(new RegisterPanel(), "Register");
        add(contentPanel, BorderLayout.CENTER);

        activateMenu("Products");
    }

    private JComponent createTopNavigation() {
        JPanel nav = new JPanel(new BorderLayout());
        nav.setOpaque(true);
        nav.setBackground(new Color(78, 89, 217));
        nav.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));

        JLabel title = new JLabel("PROPERTY MANAGEMENT", SwingConstants.LEFT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(Color.WHITE);

        JPanel centerMenu = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        centerMenu.setOpaque(false);
        for (String item : new String[] {"Products", "Categories", "About Us", "Contact Us"}) {
            JButton menuItem = new JButton(item);
            menuItem.setFont(new Font("Segoe UI", Font.BOLD, 13));
            menuItem.setFocusPainted(false);
            menuItem.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
            menuItem.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            menuItem.addActionListener(e -> activateMenu(item));
            styleMenuButton(menuItem, false);
            navButtons.put(item, menuItem);
            centerMenu.add(menuItem);
        }

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        User currentUser = SessionManager.getInstance().getCurrentUser();
        if (currentUser == null || SessionManager.getInstance().hasRole(SessionManager.ROLE_GUEST)) {
            GradientButton loginBtn = new GradientButton("Login");
            GradientButton registerBtn = new GradientButton("Register");
            Dimension btnSize = new Dimension(110, 32);
            loginBtn.setPreferredSize(btnSize);
            registerBtn.setPreferredSize(btnSize);
            loginBtn.addActionListener(e -> activateMenu("Login"));
            registerBtn.addActionListener(e -> activateMenu("Register"));
            right.add(loginBtn);
            right.add(registerBtn);
        } else {
            JLabel welcome = new JLabel("Welcome, " + currentUser.getUsername() + "!");
            welcome.setFont(new Font("Segoe UI", Font.BOLD, 13));
            welcome.setForeground(Color.WHITE);
            GradientButton logoutBtn = new GradientButton("Logout");
            logoutBtn.setPreferredSize(new Dimension(110, 32));
            logoutBtn.addActionListener(e -> {
                SessionManager.getInstance().logout();
                dispose();
                new MarketplaceFrame().setVisible(true);
            });
            right.add(welcome);
            right.add(logoutBtn);
        }

        nav.add(title, BorderLayout.WEST);
        nav.add(centerMenu, BorderLayout.CENTER);
        nav.add(right, BorderLayout.EAST);
        return nav;
    }

    private void activateMenu(String menuName) {
        CardLayout layout = (CardLayout) contentPanel.getLayout();
        layout.show(contentPanel, menuName);
        navButtons.forEach((name, button) -> styleMenuButton(button, name.equals(menuName)));
    }

    private void styleMenuButton(AbstractButton button, boolean active) {
        if (active) {
            button.setBackground(new Color(255, 180, 72));
            button.setForeground(new Color(17, 30, 56));
            button.setOpaque(true);
            button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(255, 210, 148), 1, true),
                    BorderFactory.createEmptyBorder(6, 12, 6, 12)
            ));
        } else {
            button.setBackground(new Color(255, 255, 255, 18));
            button.setForeground(Color.WHITE);
            button.setOpaque(true);
            button.setBorder(BorderFactory.createEmptyBorder(7, 13, 7, 13));
        }
    }

    private JComponent createCategoriesPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(26, 26, 26, 26));

        JLabel title = new JLabel("Categories");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(255, 180, 72));

        JTextArea body = new JTextArea(
                "Explore property categories available in the marketplace:\n\n" +
                        "- Apartment\n" +
                        "- House\n" +
                        "- Commercial\n" +
                        "- Office Space\n\n" +
                        "Open Products to browse all listings."
        );
        body.setLineWrap(true);
        body.setWrapStyleWord(true);
        body.setEditable(false);
        body.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        body.setForeground(UIStyles.TEXT_MAIN);
        body.setBackground(new Color(18, 28, 49, 170));
        body.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        panel.add(title, BorderLayout.NORTH);
        panel.add(body, BorderLayout.CENTER);
        return panel;
    }

    private JComponent createContactUsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(26, 26, 26, 26));

        JLabel title = new JLabel("Contact Us");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(255, 180, 72));

        JTextArea contact = new JTextArea(
                "Property Management\n\n" +
                        "Phone: +251 911 000 000\n" +
                        "Email: support@mihretproperty.com\n" +
                        "Address: Addis Ababa, Ethiopia\n\n" +
                        "Working Hours: Monday - Saturday, 8:30 AM - 6:00 PM"
        );
        contact.setLineWrap(true);
        contact.setWrapStyleWord(true);
        contact.setEditable(false);
        contact.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        contact.setForeground(UIStyles.TEXT_MAIN);
        contact.setBackground(new Color(18, 28, 49, 170));
        contact.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        panel.add(title, BorderLayout.NORTH);
        panel.add(contact, BorderLayout.CENTER);
        return panel;
    }
}

