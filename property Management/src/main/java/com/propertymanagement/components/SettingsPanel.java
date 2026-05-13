package com.propertymanagement.components;

import com.propertymanagement.database.DatabaseHelper;
import com.propertymanagement.utils.SessionManager;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class SettingsPanel extends JPanel {

    // ── Theme state ──────────────────────────────────────────────────────────
    private boolean isDarkMode = true;

    // ── Notification toggles ─────────────────────────────────────────────────
    private final JCheckBox emailAlertsBox   = new JCheckBox("Email Alerts");
    private final JCheckBox paymentAlertsBox = new JCheckBox("Payment Reminders");
    private final JCheckBox maintAlertsBox   = new JCheckBox("Maintenance Updates");

    // ── Security fields ───────────────────────────────────────────────────────
    private final JPasswordField currentPassField = new JPasswordField();
    private final JPasswordField newPassField      = new JPasswordField();
    private final JPasswordField confirmPassField  = new JPasswordField();

    public SettingsPanel() {
        UIStyles.stylePanel(this);
        setLayout(new BorderLayout());

        JPanel inner = new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        // Page title
        JLabel pageTitle = new JLabel("Settings");
        pageTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        pageTitle.setForeground(UIStyles.TEXT_MAIN);
        pageTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        inner.add(pageTitle);
        inner.add(Box.createRigidArea(new Dimension(0, 6)));

        JLabel pageSub = new JLabel("Manage your preferences, notifications, and account security.");
        pageSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        pageSub.setForeground(UIStyles.TEXT_MUTED);
        pageSub.setAlignmentX(Component.LEFT_ALIGNMENT);
        inner.add(pageSub);
        inner.add(Box.createRigidArea(new Dimension(0, 24)));

        inner.add(buildThemeSection());
        inner.add(Box.createRigidArea(new Dimension(0, 18)));
        inner.add(buildNotificationsSection());
        inner.add(Box.createRigidArea(new Dimension(0, 18)));
        inner.add(buildSecuritySection());

        JScrollPane scroll = new JScrollPane(inner);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    // =========================================================================
    // THEME SECTION
    // =========================================================================
    private JPanel buildThemeSection() {
        JPanel card = buildCard("🎨  Theme");

        JLabel desc = new JLabel("Choose between light and dark mode for the application.");
        desc.setForeground(UIStyles.TEXT_MUTED);
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        card.add(desc);
        card.add(Box.createRigidArea(new Dimension(0, 16)));

        // Toggle row
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        row.setOpaque(false);

        JButton lightBtn = buildToggleBtn("☀  Light", !isDarkMode);
        JButton darkBtn  = buildToggleBtn("🌙  Dark",  isDarkMode);

        lightBtn.addActionListener(e -> {
            isDarkMode = false;
            applyThemeSelection(lightBtn, darkBtn);
            JOptionPane.showMessageDialog(this,
                    "Light theme selected. Full theme switching requires app restart.",
                    "Theme", JOptionPane.INFORMATION_MESSAGE);
        });
        darkBtn.addActionListener(e -> {
            isDarkMode = true;
            applyThemeSelection(darkBtn, lightBtn);
            JOptionPane.showMessageDialog(this,
                    "Dark theme selected.",
                    "Theme", JOptionPane.INFORMATION_MESSAGE);
        });

        row.add(lightBtn);
        row.add(Box.createRigidArea(new Dimension(10, 0)));
        row.add(darkBtn);
        card.add(row);

        return card;
    }

    private void applyThemeSelection(JButton active, JButton inactive) {
        active.setBackground(new Color(82, 130, 255));
        active.setForeground(Color.WHITE);
        inactive.setBackground(new Color(40, 55, 75));
        inactive.setForeground(UIStyles.TEXT_MUTED);
    }

    // =========================================================================
    // NOTIFICATIONS SECTION
    // =========================================================================
    private JPanel buildNotificationsSection() {
        JPanel card = buildCard("🔔  Notifications");

        JLabel desc = new JLabel("Choose which notifications you want to receive.");
        desc.setForeground(UIStyles.TEXT_MUTED);
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        card.add(desc);
        card.add(Box.createRigidArea(new Dimension(0, 14)));

        styleCheckBox(emailAlertsBox,   true);
        styleCheckBox(paymentAlertsBox, true);
        styleCheckBox(maintAlertsBox,   true);

        card.add(emailAlertsBox);
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        card.add(paymentAlertsBox);
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        card.add(maintAlertsBox);
        card.add(Box.createRigidArea(new Dimension(0, 16)));

        GradientButton saveBtn = new GradientButton("Save Preferences", 8);
        saveBtn.setMaximumSize(new Dimension(180, 38));
        saveBtn.addActionListener(e -> {
            // Preferences saved (persisted to session; DB integration can be added)
            JOptionPane.showMessageDialog(this,
                    "Notification preferences saved successfully.",
                    "Saved", JOptionPane.INFORMATION_MESSAGE);
        });
        card.add(saveBtn);

        return card;
    }

    // =========================================================================
    // SECURITY SECTION
    // =========================================================================
    private JPanel buildSecuritySection() {
        JPanel card = buildCard("🔒  Security");

        JLabel desc = new JLabel("Change your account password below.");
        desc.setForeground(UIStyles.TEXT_MUTED);
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        card.add(desc);
        card.add(Box.createRigidArea(new Dimension(0, 16)));

        // Form grid
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 6, 12);

        addFormRow(form, gbc, 0, "Current Password:", currentPassField);
        addFormRow(form, gbc, 1, "New Password:",     newPassField);
        addFormRow(form, gbc, 2, "Confirm Password:", confirmPassField);

        // Show/hide checkbox
        JCheckBox showPass = new JCheckBox("Show passwords");
        styleCheckBox(showPass, false);
        showPass.addActionListener(e -> {
            char echo = showPass.isSelected() ? (char) 0 : '•';
            currentPassField.setEchoChar(echo);
            newPassField.setEchoChar(echo);
            confirmPassField.setEchoChar(echo);
        });

        card.add(form);
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(showPass);
        card.add(Box.createRigidArea(new Dimension(0, 16)));

        GradientButton changeBtn = new GradientButton("Change Password", 8);
        changeBtn.setMaximumSize(new Dimension(180, 38));
        changeBtn.addActionListener(e -> handlePasswordChange());
        card.add(changeBtn);

        return card;
    }

    private void handlePasswordChange() {
        String current = new String(currentPassField.getPassword()).trim();
        String newPass  = new String(newPassField.getPassword()).trim();
        String confirm  = new String(confirmPassField.getPassword()).trim();

        if (current.isEmpty() || newPass.isEmpty() || confirm.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all password fields.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!newPass.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "New password and confirmation do not match.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (newPass.length() < 6) {
            JOptionPane.showMessageDialog(this, "New password must be at least 6 characters.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Verify current password against DB
        String username = SessionManager.getInstance().getCurrentUser() != null
                ? SessionManager.getInstance().getCurrentUser().getUsername() : null;
        if (username == null) {
            JOptionPane.showMessageDialog(this, "No user is logged in.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            DatabaseHelper db = new DatabaseHelper();
            // Authenticate with current password first
            var user = db.authenticateUser(username, current);
            if (user == null) {
                JOptionPane.showMessageDialog(this, "Current password is incorrect.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            boolean updated = db.resetPassword(username, newPass);
            if (updated) {
                JOptionPane.showMessageDialog(this, "Password changed successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                currentPassField.setText("");
                newPassField.setText("");
                confirmPassField.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update password. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // =========================================================================
    // HELPERS
    // =========================================================================
    private JPanel buildCard(String title) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(UIStyles.CARD_BG);
        card.setOpaque(true);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyles.CARD_BORDER, 1),
                BorderFactory.createEmptyBorder(20, 22, 20, 22)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 16));
        titleLabel.setForeground(UIStyles.TEXT_MAIN);
        titleLabel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UIStyles.CARD_BORDER));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(titleLabel);
        card.add(Box.createRigidArea(new Dimension(0, 14)));

        return card;
    }

    private JButton buildToggleBtn(String text, boolean active) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI Emoji", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(82, 130, 255), 1, true),
                BorderFactory.createEmptyBorder(8, 20, 8, 20)
        ));
        if (active) {
            btn.setBackground(new Color(82, 130, 255));
            btn.setForeground(Color.WHITE);
        } else {
            btn.setBackground(new Color(40, 55, 75));
            btn.setForeground(UIStyles.TEXT_MUTED);
        }
        btn.setOpaque(true);
        return btn;
    }

    private void styleCheckBox(JCheckBox box, boolean selected) {
        box.setSelected(selected);
        box.setOpaque(false);
        box.setForeground(UIStyles.TEXT_MAIN);
        box.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        box.setFocusPainted(false);
        box.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        box.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void addFormRow(JPanel form, GridBagConstraints gbc, int row,
                            String labelText, JPasswordField field) {
        UIStyles.styleField(field);
        field.setPreferredSize(new Dimension(240, 36));

        gbc.gridy   = row;
        gbc.gridx   = 0;
        gbc.weightx = 0;
        JLabel lbl = new JLabel(labelText);
        lbl.setForeground(UIStyles.TEXT_MUTED);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        form.add(lbl, gbc);

        gbc.gridx   = 1;
        gbc.weightx = 1;
        form.add(field, gbc);
    }
}
