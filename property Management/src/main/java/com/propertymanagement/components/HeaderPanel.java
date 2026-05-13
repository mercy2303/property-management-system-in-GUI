package com.propertymanagement.components;

import com.propertymanagement.utils.SessionManager;

import javax.swing.*;
import java.awt.*;

public class HeaderPanel extends JPanel {
    public HeaderPanel() {
        UIStyles.stylePanel(this);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JLabel titleLabel = new JLabel("Property Management");
        UIStyles.styleTitle(titleLabel, 24);

        String username = SessionManager.getInstance().getCurrentUser() != null
                ? SessionManager.getInstance().getCurrentUser().getUsername()
                : "Guest";
        JLabel userLabel = new JLabel("Logged in as: " + username);
        UIStyles.styleMuted(userLabel);

        add(titleLabel, BorderLayout.WEST);
        add(userLabel, BorderLayout.EAST);
    }
}
