package com.propertymanagement.components;

import javax.swing.*;
import java.awt.*;

public class NotificationPanel extends JPanel {
    public NotificationPanel() {
        UIStyles.stylePanel(this);
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Notifications");
        UIStyles.styleTitle(title, 24);

        DefaultListModel<String> notifications = new DefaultListModel<>();
        notifications.addElement("Lease #1 is due in 5 days.");
        notifications.addElement("Payment #2 was recorded successfully.");
        notifications.addElement("New maintenance request submitted.");

        JList<String> list = new JList<>(notifications);
        list.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        list.setBorder(UIStyles.cardBorder());
        add(title, BorderLayout.NORTH);
        add(new JScrollPane(list), BorderLayout.CENTER);
    }
}
