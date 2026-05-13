package com.propertymanagement.components;

import com.propertymanagement.database.DatabaseHelper;
import com.propertymanagement.utils.ValidationUtils;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.SQLException;

public class RegisterPanel extends JPanel {
    private final JTextField usernameField;
    private final JPasswordField passwordField;
    private final JTextField emailField;
    private final JComboBox<String> roleSelector;
    private final DatabaseHelper databaseHelper = new DatabaseHelper();

    public RegisterPanel() {
        setOpaque(false);
        setLayout(new GridBagLayout());
        
        GridBagConstraints gbcMain = new GridBagConstraints();
        gbcMain.gridx = 0;
        gbcMain.gridy = 0;
        gbcMain.anchor = GridBagConstraints.CENTER;

        // Glass register card
        GlassPanel card = new GlassPanel(new Color(34, 48, 67, 180), 25);
        card.setPreferredSize(new Dimension(420, 580));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(30, 35, 30, 35));

        // User/Register Icon (using a simple user silhouette icon)
        JLabel userIcon = new JLabel(new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                
                // Head
                g2.drawOval(x + 12, y + 5, 16, 16);
                // Body
                g2.drawArc(x + 5, y + 22, 30, 30, 0, 180);
                
                g2.dispose();
            }
            @Override public int getIconWidth() { return 40; }
            @Override public int getIconHeight() { return 45; }
        });
        userIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(userIcon);
        card.add(Box.createRigidArea(new Dimension(0, 10)));

        JLabel title = new JLabel("Create Account");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(title);
        card.add(Box.createRigidArea(new Dimension(0, 8)));

        JLabel subtitle = new JLabel("Join us to manage your properties");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(UIStyles.TEXT_MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(subtitle);
        card.add(Box.createRigidArea(new Dimension(0, 25)));

        // Form Fields (GridBagLayout)
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        formPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 15);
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
        gbc.gridy++;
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
        gbc.insets = new Insets(0, 0, 8, 15);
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
        
        // Reset insets for Email
        gbc.insets = new Insets(8, 0, 8, 15);

        // Email
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.weightx = 0.0;
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setForeground(UIStyles.TEXT_MUTED);
        emailLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(emailLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        emailField = new JTextField("Email");
        UIStyles.styleField(emailField);
        emailField.setPreferredSize(new Dimension(220, 38));
        emailField.setForeground(UIStyles.TEXT_MUTED);
        emailField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (emailField.getText().equals("Email")) {
                    emailField.setText("");
                    emailField.setForeground(UIStyles.TEXT_MAIN);
                }
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (emailField.getText().isEmpty()) {
                    emailField.setText("Email");
                    emailField.setForeground(UIStyles.TEXT_MUTED);
                }
            }
        });
        formPanel.add(emailField, gbc);

        // Role
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.weightx = 0.0;
        JLabel roleLabel = new JLabel("Role:");
        roleLabel.setForeground(UIStyles.TEXT_MUTED);
        roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(roleLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        roleSelector = new JComboBox<>(new String[]{"tenant", "manager"});
        roleSelector.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        roleSelector.setBackground(new Color(25, 36, 50));
        roleSelector.setForeground(UIStyles.TEXT_MAIN);
        roleSelector.setPreferredSize(new Dimension(220, 38));
        formPanel.add(roleSelector, gbc);

        card.add(formPanel);
        card.add(Box.createRigidArea(new Dimension(0, 25)));

        // Sign Up Button
        GradientButton registerButton = new GradientButton("Register", 10);
        registerButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerButton.setMaximumSize(new Dimension(220, 42));
        registerButton.addActionListener(this::handleRegister);
        card.add(registerButton);
        card.add(Box.createRigidArea(new Dimension(0, 25)));

        // Sign In Link
        JLabel signInLabel = new JLabel("Already have an account? Sign In");
        signInLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        signInLabel.setForeground(UIStyles.PRIMARY);
        signInLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        signInLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        signInLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                Container parent = getParent();
                if (parent != null && parent.getLayout() instanceof CardLayout) {
                    ((CardLayout) parent.getLayout()).show(parent, "Login");
                }
            }
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                signInLabel.setForeground(UIStyles.PRIMARY_HOVER);
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                signInLabel.setForeground(UIStyles.PRIMARY);
            }
        });
        card.add(signInLabel);

        add(card, gbcMain);
    }

    private void handleRegister(ActionEvent event) {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String email = emailField.getText().trim();
        String role = String.valueOf(roleSelector.getSelectedItem());

        if (!ValidationUtils.isFilled(username) || username.equals("Username") || 
            !ValidationUtils.isFilled(password) || password.equals("Password") || 
            !ValidationUtils.isEmail(email) || email.equals("Email")) {
            JOptionPane.showMessageDialog(this, "Please provide a valid username, password, and email.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            databaseHelper.registerUser(username, password, email, role);
            JOptionPane.showMessageDialog(this, "Registration successful for role: " + role + ". Please login.", "Success", JOptionPane.INFORMATION_MESSAGE);
            Container parent = getParent();
            if (parent != null && parent.getLayout() instanceof CardLayout) {
                ((CardLayout) parent.getLayout()).show(parent, "Login");
            }
        } catch (SQLException ex) {
            if (ex.getMessage().toLowerCase().contains("duplicate")) {
                JOptionPane.showMessageDialog(this, "Username already exists. Please choose another.", "Registration Error", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to register user: " + ex.getMessage(), "Registration Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
