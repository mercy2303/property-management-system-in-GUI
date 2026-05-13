package com.propertymanagement.components;

import com.propertymanagement.models.Property;

import javax.swing.*;
import java.awt.*;

public class PropertyDetailsPanel extends JPanel {
    private final JLabel addressLabel;
    private final JLabel typeLabel;
    private final JLabel rentLabel;
    private final JLabel descriptionLabel;
    private final JLabel availabilityLabel;

    public PropertyDetailsPanel() {
        UIStyles.stylePanel(this);
        setLayout(new GridLayout(5, 1, 10, 10));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        addressLabel = new JLabel("Address: ");
        typeLabel = new JLabel("Type: ");
        rentLabel = new JLabel("Rent: ");
        descriptionLabel = new JLabel("Description: ");
        availabilityLabel = new JLabel("Available: ");
        for (JLabel label : new JLabel[]{addressLabel, typeLabel, rentLabel, descriptionLabel, availabilityLabel}) {
            label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        }

        add(addressLabel);
        add(typeLabel);
        add(rentLabel);
        add(descriptionLabel);
        add(availabilityLabel);
    }

    public void showProperty(Property property) {
        if (property == null) {
            addressLabel.setText("Address: -");
            typeLabel.setText("Type: -");
            rentLabel.setText("Rent: -");
            descriptionLabel.setText("Description: -");
            availabilityLabel.setText("Available: -");
            return;
        }

        addressLabel.setText("Address: " + property.getAddress());
        typeLabel.setText("Type: " + property.getType());
        rentLabel.setText("Rent: $" + property.getMonthlyRent());
        descriptionLabel.setText("Description: " + property.getDescription());
        availabilityLabel.setText("Available: " + (property.isAvailable() ? "Yes" : "No"));
    }
}
