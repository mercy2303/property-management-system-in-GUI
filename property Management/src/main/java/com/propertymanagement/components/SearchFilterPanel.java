package com.propertymanagement.components;

import com.propertymanagement.models.PropertyType;

import javax.swing.*;
import java.awt.*;

public class SearchFilterPanel extends JPanel {
    public SearchFilterPanel() {
        UIStyles.stylePanel(this);
        setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));
        setBorder(BorderFactory.createTitledBorder("Search & Filter"));

        JLabel searchLabel = new JLabel("Search:");
        UIStyles.styleMuted(searchLabel);
        add(searchLabel);
        JTextField searchField = new JTextField(16);
        UIStyles.styleField(searchField);
        add(searchField);
        JLabel typeLabel = new JLabel("Type:");
        UIStyles.styleMuted(typeLabel);
        add(typeLabel);
        JComboBox<PropertyType> typeCombo = new JComboBox<>(PropertyType.values());
        typeCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        add(typeCombo);
        JButton applyButton = new GradientButton("Apply");
        add(applyButton);
    }
}
