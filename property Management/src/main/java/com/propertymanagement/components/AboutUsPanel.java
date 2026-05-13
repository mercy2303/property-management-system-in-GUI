package com.propertymanagement.components;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import java.awt.BorderLayout;

public class AboutUsPanel extends JPanel {
    public AboutUsPanel() {
        UIStyles.stylePanel(this);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTextArea aboutText = new JTextArea(
                "Property Management\n\n" +
                        "This demo application manages properties, tenants, leases, payments, " +
                        "and maintenance requests. It uses Java Swing for the UI and a simple " +
                        "service layer to keep the code organized."
        );
        aboutText.setLineWrap(true);
        aboutText.setWrapStyleWord(true);
        aboutText.setEditable(false);
        aboutText.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14));
        aboutText.setBorder(UIStyles.cardBorder());
        aboutText.setBackground(UIStyles.CARD_BG);

        add(aboutText, BorderLayout.CENTER);
    }
}
