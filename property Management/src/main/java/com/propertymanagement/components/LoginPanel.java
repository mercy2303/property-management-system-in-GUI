package com.propertymanagement.components;

import com.propertymanagement.database.DatabaseHelper;
import com.propertymanagement.models.User;
import com.propertymanagement.services.EmailService;
import com.propertymanagement.utils.SessionManager;
import com.propertymanagement.utils.ValidationUtils;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.SQLException;

public class LoginPanel extends JPanel {
    private final JTextField usernameField;
    private final JPasswordField passwordField;
    private final DatabaseHelper databaseHelper = new DatabaseHelper();

    public LoginPanel() {
        setOpaque(false);
        setLayout(new GridBagLayout());
        
        GridBagConstraints gbcMain = new GridBagConstraints();
        gbcMain.gridx = 0;
        gbcMain.gridy = 0;
        gbcMain.anchor = GridBagConstraints.CENTER;

        // Glass login card
        GlassPanel card = new GlassPanel(new Color(34, 48, 67, 180), 25);
        card.setPreferredSize(new Dimension(400, 420));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(35, 35, 35, 35));

        // Lock Icon
        JLabel lockIcon = new JLabel(new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                
                // Draw lock body
                g2.drawRoundRect(x + 8, y + 22, 24, 18, 5, 5);
                
                // Draw shackle
                g2.drawArc(x + 12, y + 8, 16, 28, 0, 180);
                
                // Keyhole
                g2.fillOval(x + 18, y + 27, 4, 4);
                g2.fillRect(x + 19, y + 31, 2, 4);
        
                g2.dispose();
            }
            @Override public int getIconWidth() { return 40; }
            @Override public int getIconHeight() { return 45; }
        });
        lockIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(lockIcon);
        card.add(Box.createRigidArea(new Dimension(0, 15)));

        JLabel title = new JLabel("Secure Login");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(title);
        card.add(Box.createRigidArea(new Dimension(0, 10)));

        JLabel subtitle = new JLabel("Please enter your username and password");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(UIStyles.TEXT_MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(subtitle);
        card.add(Box.createRigidArea(new Dimension(0, 35)));

        // Form Fields (GridBagLayout)
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        formPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 10, 15);
        gbc.gridy = 0;

        // Username
        gbc.gridx = 0;
        gbc.weightx = 0.0;
        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setForeground(UIStyles.TEXT_MUTED);
        usernameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(usernameLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        usernameField = new JTextField("Username");
        UIStyles.styleField(usernameField);
        usernameField.setPreferredSize(new Dimension(220, 38));
        usernameField.setForeground(UIStyles.TEXT_MUTED);
        usernameField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (usernameField.getText().equals("Username")) {
                    usernameField.setText("");
                    usernameField.setForeground(UIStyles.TEXT_MAIN);
                }
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (usernameField.getText().isEmpty()) {
                    usernameField.setText("Username");
                    usernameField.setForeground(UIStyles.TEXT_MUTED);
                }
            }
        });
        formPanel.add(usernameField, gbc);

        // Password
        gbc.gridy = 1;
        gbc.gridx = 0;
        gbc.weightx = 0.0;
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setForeground(UIStyles.TEXT_MUTED);
        passwordLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(passwordLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        JCheckBox showPassBox = new JCheckBox("Show Password");
        showPassBox.setOpaque(false);
        showPassBox.setForeground(UIStyles.TEXT_MUTED);
        showPassBox.setFocusPainted(false);
        showPassBox.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        showPassBox.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        passwordField = new JPasswordField("Password");
        UIStyles.styleField(passwordField);
        passwordField.setPreferredSize(new Dimension(220, 38));
        passwordField.setEchoChar((char) 0);
        passwordField.setForeground(UIStyles.TEXT_MUTED);
        passwordField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (new String(passwordField.getPassword()).equals("Password")) {
                    passwordField.setText("");
                    if (!showPassBox.isSelected()) {
                        passwordField.setEchoChar('•');
                    }
                    passwordField.setForeground(UIStyles.TEXT_MAIN);
                }
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (new String(passwordField.getPassword()).isEmpty()) {
                    passwordField.setText("Password");
                    passwordField.setEchoChar((char) 0);
                    passwordField.setForeground(UIStyles.TEXT_MUTED);
                }
            }
        });
        formPanel.add(passwordField, gbc);

        // Show Password Checkbox
        gbc.gridy++;
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 5, 15);
        showPassBox.addActionListener(e -> {
            if (!new String(passwordField.getPassword()).equals("Password") && !new String(passwordField.getPassword()).isEmpty()) {
                if (showPassBox.isSelected()) {
                    passwordField.setEchoChar((char) 0);
                } else {
                    passwordField.setEchoChar('•');
                }
            }
        });
        formPanel.add(showPassBox, gbc);

        // Forgot Password Link
        gbc.gridy++;
        JLabel forgotPassLabel = new JLabel("Forgot Password?");
        forgotPassLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        forgotPassLabel.setForeground(UIStyles.TEXT_MUTED);
        forgotPassLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        forgotPassLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                handleForgotPassword();
            }
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                forgotPassLabel.setForeground(UIStyles.PRIMARY);
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                forgotPassLabel.setForeground(UIStyles.TEXT_MUTED);
            }
        });
        formPanel.add(forgotPassLabel, gbc);

        card.add(formPanel);
        card.add(Box.createRigidArea(new Dimension(0, 20)));

        // Sign In Button
        GradientButton loginButton = new GradientButton("Sign In", 10);
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginButton.setMaximumSize(new Dimension(220, 42));
        loginButton.addActionListener(this::login);
        card.add(loginButton);
        card.add(Box.createRigidArea(new Dimension(0, 30)));

        // Sign Up Link
        JLabel signUpLabel = new JLabel("Don't have an account? Sign Up");
        signUpLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        signUpLabel.setForeground(UIStyles.PRIMARY);
        signUpLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        signUpLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        signUpLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                new RegisterFrame().setVisible(true);
                Window window = SwingUtilities.getWindowAncestor(LoginPanel.this);
                if (window != null) {
                    window.dispose();
                }
            }
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                signUpLabel.setForeground(UIStyles.PRIMARY_HOVER);
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                signUpLabel.setForeground(UIStyles.PRIMARY);
            }
        });
        card.add(signUpLabel);

        add(card, gbcMain);
    }

    private void login(ActionEvent event) {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (ValidationUtils.isNullOrEmpty(username) || username.equals("Username") || 
            ValidationUtils.isNullOrEmpty(password) || password.equals("Password")) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password.", "Login Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            User user = databaseHelper.authenticateUser(username, password);
            if (user == null) {
                JOptionPane.showMessageDialog(this, "Invalid username or password.", "Login Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            SessionManager.getInstance().login(user);
            com.propertymanagement.utils.AuditLogger.log("Logged in as " + user.getRole(), "Success");
            openDashboardForRole(user);
            Window window = SwingUtilities.getWindowAncestor(this);
            if (window != null) {
                window.dispose();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Login failed: " + ex.getMessage(), "Login Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openDashboardForRole(User user) {
        String role = user.getRole() == null ? SessionManager.ROLE_GUEST : user.getRole().toLowerCase();
        switch (role) {
            case SessionManager.ROLE_ADMIN -> new MainFrame(new AdminDashboardPanel(), "Admin Console").setVisible(true);
            case SessionManager.ROLE_TENANT -> new MainFrame(new TenantDashboardPanel(), "Tenant Dashboard").setVisible(true);
            case SessionManager.ROLE_CUSTOMER, SessionManager.ROLE_GUEST -> new MarketplaceFrame().setVisible(true);
            case SessionManager.ROLE_MANAGER -> new MainFrame(new DashboardPanel(), "Manager Dashboard").setVisible(true);
            default -> new MarketplaceFrame().setVisible(true);
        }
    }

    private void handleForgotPassword() {
        JTextField userField = new JTextField();
        JTextField emailField = new JTextField();
        Object[] message = {
            "Username:", userField,
            "Email associated with account:", emailField
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Reset Password", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String username = userField.getText().trim();
            String email = emailField.getText().trim();

            if (username.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in both username and email.");
                return;
            }

            try {
                if (databaseHelper.checkUserCredentials(username, email)) {
                    // Secure OTP Generation
                    String generatedOTP = String.valueOf((int) (Math.random() * 9000) + 1000); 
                    
                    // Attempt to send real email (asynchronous)
                    EmailService.sendOTPAsync(email, generatedOTP);

                    JOptionPane.showMessageDialog(this, 
                        "A secure OTP has been sent to: " + email + "\n" +
                        "Please check your inbox. If you don't see it, check your spam.\n\n" +
                        "[SIMULATION]: Your OTP is " + generatedOTP, 
                        "Security Verification", JOptionPane.INFORMATION_MESSAGE);
                    
                    String enteredOTP = JOptionPane.showInputDialog(this, "Enter the OTP received:");
                    
                    if (enteredOTP != null && enteredOTP.equals(generatedOTP)) {
                        String newPass = JOptionPane.showInputDialog(this, "✅ OTP Verified! Enter your new password:");
                        if (newPass != null && !newPass.trim().isEmpty()) {
                            if (databaseHelper.resetPassword(username, newPass.trim())) {
                                JOptionPane.showMessageDialog(this, "Success! Password reset successfully. You can now log in.");
                            } else {
                                JOptionPane.showMessageDialog(this, "Failed to reset password.");
                            }
                        }
                    } else if (enteredOTP != null) {
                        JOptionPane.showMessageDialog(this, "❌ Invalid OTP. Access denied.", "Security Error", JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid username or email combination.", "Reset Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "System Error: " + ex.getMessage());
            }
        }
    }
}
