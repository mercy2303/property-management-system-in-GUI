package com.propertymanagement.components;

import com.propertymanagement.database.DatabaseHelper;
import com.propertymanagement.utils.ValidationUtils;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.SQLException;

public class RegisterFrame extends JFrame {
    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JTextField emailField = new JTextField();
    private final JComboBox<String> roleSelector = new JComboBox<>(new String[] {
            "tenant", "manager"
    });
    private final DatabaseHelper databaseHelper = new DatabaseHelper();

    public RegisterFrame() {
        UIStyles.installLookAndFeelDefaults();
        setTitle("Register - Property Management");
        setSize(420, 310);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(UIStyles.BG);

        GlassPanel container = new GlassPanel(new Color(18, 28, 49, 215), 20);
        container.setLayout(new BorderLayout());

        JPanel panel = new JPanel(new GridLayout(6, 2, 8, 8));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JLabel usernameLabel = new JLabel("Username:");
        UIStyles.styleMuted(usernameLabel);
        panel.add(usernameLabel);
        UIStyles.styleField(usernameField);
        panel.add(usernameField);
        JLabel passwordLabel = new JLabel("Password:");
        UIStyles.styleMuted(passwordLabel);
        panel.add(passwordLabel);
        UIStyles.styleField(passwordField);
        panel.add(passwordField);

        panel.add(new JLabel()); // Empty filler
        JCheckBox showPassBox = new JCheckBox("Show Password");
        showPassBox.setOpaque(false);
        showPassBox.setForeground(UIStyles.TEXT_MUTED);
        showPassBox.setFocusPainted(false);
        showPassBox.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        char defaultEcho = passwordField.getEchoChar();
        showPassBox.addActionListener(e -> {
            if (showPassBox.isSelected()) {
                passwordField.setEchoChar((char) 0);
            } else {
                passwordField.setEchoChar(defaultEcho);
            }
        });
        panel.add(showPassBox);

        JLabel emailLabel = new JLabel("Email:");
        UIStyles.styleMuted(emailLabel);
        panel.add(emailLabel);
        UIStyles.styleField(emailField);
        panel.add(emailField);

        JLabel roleLabel = new JLabel("Role:");
        UIStyles.styleMuted(roleLabel);
        panel.add(roleLabel);
        roleSelector.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        roleSelector.setBackground(new Color(13, 22, 40));
        roleSelector.setForeground(UIStyles.TEXT_MAIN);
        panel.add(roleSelector);

        GradientButton submitButton = new GradientButton("Register");
        submitButton.addActionListener(this::handleRegister);
        panel.add(new JLabel());
        panel.add(submitButton);

        container.add(panel, BorderLayout.CENTER);
        add(container, BorderLayout.CENTER);
    }

    private void handleRegister(ActionEvent event) {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String email = emailField.getText().trim();
        String role = String.valueOf(roleSelector.getSelectedItem());

        if (!ValidationUtils.isFilled(username) || !ValidationUtils.isFilled(password) || !ValidationUtils.isEmail(email)) {
            JOptionPane.showMessageDialog(this, "Please provide a valid username, password, and email.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            databaseHelper.registerUser(username, password, email, role);
            JOptionPane.showMessageDialog(this, "Registration successful for role: " + role + ". Please login.", "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (SQLException ex) {
            if (ex.getMessage().toLowerCase().contains("duplicate")) {
                JOptionPane.showMessageDialog(this, "Username already exists. Please choose another.", "Registration Error", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to register user: " + ex.getMessage(), "Registration Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
