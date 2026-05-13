package com.propertymanagement.components;

import com.propertymanagement.models.Lease;
import com.propertymanagement.models.Property;
import com.propertymanagement.models.PropertyType;
import com.propertymanagement.models.Tenant;
import com.propertymanagement.services.LeaseService;
import com.propertymanagement.services.PropertyService;
import com.propertymanagement.services.TenantService;
import com.propertymanagement.utils.SessionManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.math.BigDecimal;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;

public class MarketplacePanel extends JPanel {
    private final JPanel cardsWrap;
    private volatile String loadError;
    
    private JTextField searchField;
    private JComboBox<String> typeFilter;
    private JComboBox<String> priceFilter;

    public MarketplacePanel() {
        setOpaque(false);
        setLayout(new BorderLayout());

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));

        JPanel hero = buildHeroSection();
        content.add(hero, BorderLayout.NORTH);

        JPanel filterBar = buildFilterBar();
        content.add(filterBar, BorderLayout.CENTER); // Will move cards below this

        // Wrap container to center cards (FlowLayout supports wrapping)
        cardsWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 18));
        cardsWrap.setOpaque(false);

        JPanel mainScrollContent = new JPanel(new BorderLayout());
        mainScrollContent.setOpaque(false);
        mainScrollContent.add(filterBar, BorderLayout.NORTH);
        mainScrollContent.add(cardsWrap, BorderLayout.CENTER);

        JScrollPane scrollPane = new JScrollPane(mainScrollContent);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        content.add(scrollPane, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        loadProperties();
    }

    private JPanel buildHeroSection() {
        JPanel hero = new JPanel(new BorderLayout());
        hero.setOpaque(false);

        JLabel title = new JLabel("Marketplace");
        title.setFont(new Font("Segoe UI", Font.BOLD, 40));
        title.setForeground(new Color(255, 180, 72));

        JLabel subtitle = new JLabel("Browse premium listings in a modern marketplace layout.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(Color.WHITE);

        JPanel textWrap = new JPanel();
        textWrap.setOpaque(false);
        textWrap.setLayout(new BoxLayout(textWrap, BoxLayout.Y_AXIS));
        textWrap.add(title);
        textWrap.add(Box.createVerticalStrut(8));
        textWrap.add(subtitle);

        hero.add(textWrap, BorderLayout.WEST);

        // Only admin and manager can add properties from the marketplace
        boolean canManage = SessionManager.getInstance().isAdmin()
                         || SessionManager.getInstance().isManager();
        if (canManage) {
            GradientButton addProductBtn = new GradientButton("Add Property");
            addProductBtn.setPreferredSize(new Dimension(150, 34));
            addProductBtn.addActionListener(e -> showAddProductDialog());
            hero.add(addProductBtn, BorderLayout.EAST);
        }
        return hero;
    }

    private JPanel buildFilterBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        bar.setOpaque(false);
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(255, 255, 255, 30)));

        searchField = new JTextField(15);
        searchField.putClientProperty("JTextField.placeholderText", "Search address...");
        
        typeFilter = new JComboBox<>(new String[]{"All Types", "APARTMENT", "HOUSE", "CONDO", "OFFICE"});
        
        priceFilter = new JComboBox<>(new String[]{"All Prices", "Under $1000", "$1000 - $2000", "$2000 - $3000", "Over $3000"});

        JButton applyBtn = new GradientButton("Apply Filters");
        applyBtn.setPreferredSize(new Dimension(110, 28));
        applyBtn.addActionListener(e -> loadProperties());

        bar.add(new JLabel("Search:"));
        bar.add(searchField);
        bar.add(new JLabel("Type:"));
        bar.add(typeFilter);
        bar.add(new JLabel("Price:"));
        bar.add(priceFilter);
        bar.add(applyBtn);

        return bar;
    }

    private void showAddProductDialog() {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Add New Property", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        dialog.setSize(480, 520);
        dialog.setLocationRelativeTo(SwingUtilities.getWindowAncestor(this));
        
        JPanel background = new JPanel(new BorderLayout());
        background.setBackground(UIStyles.BG);
        background.setBorder(BorderFactory.createLineBorder(UIStyles.CARD_BORDER, 2));
        dialog.setContentPane(background);
        
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
        JLabel title = new JLabel("Add New Property Listing");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);
        
        JButton closeBtn = new JButton("X");
        closeBtn.setOpaque(false);
        closeBtn.setContentAreaFilled(false);
        closeBtn.setBorderPainted(false);
        closeBtn.setForeground(UIStyles.TEXT_MUTED);
        closeBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        closeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        closeBtn.addActionListener(e -> dialog.dispose());
        header.add(closeBtn, BorderLayout.EAST);
        background.add(header, BorderLayout.NORTH);

        // Body
        GlassPanel card = new GlassPanel(new Color(34, 48, 67, 180), 20);
        card.setLayout(new GridBagLayout());
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 15);
        gbc.gridy = 0;
        
        // Fields
        JTextField addressField = new JTextField();
        UIStyles.styleField(addressField);
        JComboBox<PropertyType> typeBox = new JComboBox<>(PropertyType.values());
        typeBox.setBackground(new Color(25, 36, 50));
        typeBox.setForeground(UIStyles.TEXT_MAIN);
        typeBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JTextField rentField = new JTextField();
        UIStyles.styleField(rentField);
        JTextField imageField = new JTextField();
        UIStyles.styleField(imageField);
        GradientButton browseBtn = new GradientButton("Browse", 8);
        browseBtn.setPreferredSize(new Dimension(80, 35));
        JCheckBox availableBox = new JCheckBox("Available", true);
        availableBox.setOpaque(false);
        availableBox.setForeground(UIStyles.TEXT_MAIN);
        availableBox.setFocusPainted(false);

        browseBtn.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Images", "jpg", "png", "jpeg", "bmp"));
            if (fc.showOpenDialog(dialog) == JFileChooser.APPROVE_OPTION) {
                imageField.setText(fc.getSelectedFile().getAbsolutePath());
            }
        });

        // Add Address
        gbc.gridx = 0; gbc.weightx = 0.0;
        JLabel addrLabel = new JLabel("Property Address:");
        addrLabel.setForeground(UIStyles.TEXT_MUTED);
        card.add(addrLabel, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        addressField.setPreferredSize(new Dimension(220, 35));
        card.add(addressField, gbc);
        gbc.gridy++;

        // Add Type
        gbc.gridx = 0; gbc.weightx = 0.0;
        JLabel typeLabel = new JLabel("Type:");
        typeLabel.setForeground(UIStyles.TEXT_MUTED);
        card.add(typeLabel, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        typeBox.setPreferredSize(new Dimension(220, 35));
        card.add(typeBox, gbc);
        gbc.gridy++;

        // Add Rent
        gbc.gridx = 0; gbc.weightx = 0.0;
        JLabel rentLabel = new JLabel("Monthly Rent ($):");
        rentLabel.setForeground(UIStyles.TEXT_MUTED);
        card.add(rentLabel, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        rentField.setPreferredSize(new Dimension(220, 35));
        card.add(rentField, gbc);
        gbc.gridy++;

        // Add Image
        gbc.gridx = 0; gbc.weightx = 0.0;
        JLabel imgLabel = new JLabel("Property Image:");
        imgLabel.setForeground(UIStyles.TEXT_MUTED);
        card.add(imgLabel, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        JPanel imgPanel = new JPanel(new BorderLayout(5, 0));
        imgPanel.setOpaque(false);
        imgPanel.add(imageField, BorderLayout.CENTER);
        imgPanel.add(browseBtn, BorderLayout.EAST);
        card.add(imgPanel, gbc);
        gbc.gridy++;
        
        // Add Available
        gbc.gridx = 1;
        card.add(availableBox, gbc);
        gbc.gridy++;
        
        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setOpaque(false);
        
        GradientButton saveBtn = new GradientButton("Save Listing", 10);
        saveBtn.setPreferredSize(new Dimension(130, 35));
        
        GradientButton cancelBtn = new GradientButton("Cancel", 10);
        cancelBtn.setPreferredSize(new Dimension(100, 35));
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        btnPanel.add(cancelBtn);
        btnPanel.add(saveBtn);
        
        gbc.gridx = 0; gbc.gridwidth = 2; gbc.insets = new Insets(25, 0, 0, 0);
        card.add(btnPanel, gbc);

        // Wrapper for centering the card
        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setOpaque(false);
        GridBagConstraints wrapGbc = new GridBagConstraints();
        wrapGbc.insets = new Insets(0, 20, 20, 20);
        wrapGbc.fill = GridBagConstraints.BOTH;
        wrapGbc.weightx = 1.0; wrapGbc.weighty = 1.0;
        wrap.add(card, wrapGbc);
        
        background.add(wrap, BorderLayout.CENTER);

        // Save action
        saveBtn.addActionListener(e -> {
            String address = addressField.getText().trim();
            String rentText = rentField.getText().trim();
            String imagePath = imageField.getText().trim();
            if (address.isEmpty() || rentText.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Address and monthly rent are required.", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                BigDecimal rent = new BigDecimal(rentText);
                if (rent.signum() < 0) {
                    throw new NumberFormatException("Negative value");
                }

                Property property = new Property();
                property.setAddress(address);
                property.setType((PropertyType) typeBox.getSelectedItem());
                property.setRentAmount(rent);
                property.setAvailable(availableBox.isSelected());
                
                if (imagePath.isEmpty()) {
                    imagePath = switch (property.getType()) {
                        case APARTMENT -> "resources/images/aaa.png";
                        case HOUSE -> "resources/images/hhh.png";
                        case CONDO -> "resources/images/ccc.png";
                        case OFFICE -> "resources/images/ooo.png";
                    };
                }
                property.setImagePath(imagePath);

                new PropertyService().addProperty(property);
                loadProperties();

                JOptionPane.showMessageDialog(dialog, "Property added successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Monthly rent must be a valid positive number.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Failed to add property: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.setVisible(true);
    }

    private void setLoading(boolean loading) {
        Cursor cursor = loading
                ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR)
                : Cursor.getDefaultCursor();
        setCursor(cursor);

        // Also update the actual window cursor
        Container root = SwingUtilities.getWindowAncestor(this);
        if (root != null) {
            root.setCursor(cursor);
        }
    }

    private void loadProperties() {
        setLoading(true);
        loadError = null;
        cardsWrap.removeAll();
        revalidate();
        repaint();

        SwingWorker<List<Property>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Property> doInBackground() {
                try {
                    PropertyService service = new PropertyService();
                    List<Property> all = service.getAllProperties();
                    
                    String query = searchField.getText().trim().toLowerCase();
                    String type = (String) typeFilter.getSelectedItem();
                    String price = (String) priceFilter.getSelectedItem();

                    return all.stream().filter(p -> {
                        boolean matchesSearch = query.isEmpty() || p.getAddress().toLowerCase().contains(query);
                        boolean matchesType = type.equals("All Types") || p.getType().name().equals(type);
                        
                        boolean matchesPrice = true;
                        double val = p.getRentAmount().doubleValue();
                        if (price.equals("Under $1000")) matchesPrice = val < 1000;
                        else if (price.equals("$1000 - $2000")) matchesPrice = val >= 1000 && val <= 2000;
                        else if (price.equals("$2000 - $3000")) matchesPrice = val >= 2000 && val <= 3000;
                        else if (price.equals("Over $3000")) matchesPrice = val > 3000;
                        
                        return matchesSearch && matchesType && matchesPrice;
                    }).toList();
                } catch (Exception ex) {
                    loadError = ex.getMessage();
                    return List.of();
                }
            }

            @Override
            protected void done() {
                try {
                    List<Property> properties = get();
                    if (loadError != null) {
                        JLabel error = new JLabel("Failed to load properties.");
                        error.setForeground(UIStyles.TEXT_MUTED);
                        cardsWrap.add(error);
                        return;
                    }
                    if (properties.isEmpty()) {
                        JLabel empty = new JLabel("No properties available.");
                        UIStyles.styleTitle(empty, 18);
                        empty.setForeground(UIStyles.TEXT_MUTED);
                        cardsWrap.add(empty);
                    } else {
                        for (Property property : properties) {
                            cardsWrap.add(new PropertyCard(property));
                        }
                    }
                } catch (Exception ex) {
                    JLabel error = new JLabel("Failed to load properties.");
                    error.setForeground(UIStyles.TEXT_MAIN);
                    cardsWrap.add(error);
                } finally {
                    setLoading(false);
                    revalidate();
                    repaint();
                }
            }
        };
        worker.execute();
    }

    private static class PropertyCard extends JPanel {
        private final Property cardProperty;
        private boolean hovering = false;

        PropertyCard(Property property) {
            this.cardProperty = property;
            setOpaque(false);
            setPreferredSize(new Dimension(270, 290));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setLayout(new BorderLayout(8, 8));

            JPanel inner = new JPanel(new BorderLayout(6, 6));
            inner.setOpaque(false);
            JPanel imageBlock = createImageBlock(cardProperty);
            imageBlock.setPreferredSize(new Dimension(240, 120));
            inner.add(imageBlock, BorderLayout.NORTH);

            JLabel address = new JLabel(cardProperty.getAddress(), SwingConstants.LEFT);
            address.setFont(new Font("Segoe UI", Font.BOLD, 14));
            address.setForeground(UIStyles.TEXT_MAIN);

            JLabel meta = new JLabel("Type: " + cardProperty.getType(), SwingConstants.LEFT);
            meta.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            meta.setForeground(UIStyles.TEXT_MUTED);

            JLabel price = new JLabel("$" + cardProperty.getMonthlyRent(), SwingConstants.LEFT);
            price.setFont(new Font("Segoe UI", Font.BOLD, 20));
            price.setForeground(new Color(133, 143, 255));

            JLabel availability = new JLabel(cardProperty.isAvailable() ? "Available" : "Rented", SwingConstants.LEFT);
            availability.setFont(new Font("Segoe UI", Font.BOLD, 12));
            availability.setForeground(cardProperty.isAvailable() ? new Color(80, 200, 120) : new Color(210, 90, 60));

            JPanel textBlock = new JPanel();
            textBlock.setOpaque(false);
            textBlock.setLayout(new BoxLayout(textBlock, BoxLayout.Y_AXIS));
            textBlock.add(address);
            textBlock.add(Box.createVerticalStrut(6));
            textBlock.add(meta);
            textBlock.add(Box.createVerticalStrut(8));
            textBlock.add(price);
            textBlock.add(Box.createVerticalStrut(8));
            textBlock.add(availability);

            inner.add(textBlock, BorderLayout.CENTER);

            JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
            actions.setOpaque(false);

            GradientButton details = new GradientButton("Details");
            details.setPreferredSize(new Dimension(100, 28));
            details.addActionListener(e -> showPropertyDetails(cardProperty));

            GradientButton rentNow = new GradientButton("Rent Now");
            rentNow.setPreferredSize(new Dimension(110, 28));
            rentNow.setEnabled(cardProperty.isAvailable());
            rentNow.addActionListener(e -> showRentDialog(cardProperty));

            actions.add(details);
            actions.add(rentNow);

            inner.add(actions, BorderLayout.SOUTH);

            add(inner, BorderLayout.CENTER);

            addHoverEffect();
        }

        private void showPropertyDetails(Property p) {
            JPanel detailPanel = new JPanel(new GridLayout(0, 2, 10, 8));
            detailPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            String[][] rows = {
                {"Property ID",  String.valueOf(p.getId())},
                {"Address",      p.getAddress()},
                {"Type",         p.getType() != null ? p.getType().name() : "—"},
                {"Monthly Rent", "$" + p.getMonthlyRent()},
                {"Status",       p.isAvailable() ? "✅ Available" : "🔴 Rented"},
                {"Description",  p.getDescription() != null && !p.getDescription().isBlank()
                                     ? p.getDescription() : "—"}
            };
            for (String[] row : rows) {
                JLabel key = new JLabel(row[0] + ":");
                key.setFont(new Font("Segoe UI", Font.BOLD, 13));
                JLabel val = new JLabel(row[1]);
                val.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                detailPanel.add(key);
                detailPanel.add(val);
            }

            JOptionPane.showMessageDialog(
                SwingUtilities.getWindowAncestor(PropertyCard.this),
                detailPanel,
                "Property Details — " + p.getAddress(),
                JOptionPane.PLAIN_MESSAGE
            );
        }

        private void showRentDialog(Property p) {
            if (!p.isAvailable()) {
                JOptionPane.showMessageDialog(
                    SwingUtilities.getWindowAncestor(PropertyCard.this),
                    "This property is already rented.",
                    "Not Available",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            // --- Form fields ---
            JTextField nameField  = new JTextField();
            JTextField phoneField = new JTextField();
            JTextField emailField = new JTextField();
            JSpinner   monthsSpinner = new JSpinner(new SpinnerNumberModel(6, 1, 60, 1));

            // Pre-fill from session if logged in
            var currentUser = SessionManager.getInstance().getCurrentUser();
            if (currentUser != null) {
                nameField.setText(currentUser.getUsername());
                if (currentUser.getEmail() != null) emailField.setText(currentUser.getEmail());
            }

            JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
            form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            form.add(new JLabel("Property:"));   form.add(new JLabel(p.getAddress()));
            form.add(new JLabel("Monthly Rent:")); form.add(new JLabel("$" + p.getMonthlyRent()));
            form.add(new JSeparator()); form.add(new JSeparator());
            form.add(new JLabel("Full Name: *")); form.add(nameField);
            form.add(new JLabel("Phone: *"));    form.add(phoneField);
            form.add(new JLabel("Email:"));       form.add(emailField);
            form.add(new JLabel("Duration (months): *")); form.add(monthsSpinner);

            int res = JOptionPane.showConfirmDialog(
                SwingUtilities.getWindowAncestor(PropertyCard.this),
                form,
                "Rent Application — " + p.getAddress(),
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
            );
            if (res != JOptionPane.OK_OPTION) return;

            // Validate
            String name  = nameField.getText().trim();
            String phone = phoneField.getText().trim();
            if (name.isEmpty() || phone.isEmpty()) {
                JOptionPane.showMessageDialog(
                    SwingUtilities.getWindowAncestor(PropertyCard.this),
                    "Name and Phone are required.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            int months = (int) monthsSpinner.getValue();
            LocalDate startDate = LocalDate.now();
            LocalDate endDate   = startDate.plusMonths(months);

            try {
                // 1. Create or reuse a Tenant record
                TenantService tenantService = new TenantService();
                int tenantId = 1; // fallback for demo
                try {
                    Tenant tenant = new Tenant();
                    tenant.setName(name);
                    tenant.setPhone(phone);
                    tenant.setEmail(emailField.getText().trim());
                    tenantService.addTenant(tenant);
                    if (tenant.getId() > 0) {
                        tenantId = tenant.getId();
                    } else {
                        List<Tenant> all = tenantService.getAllTenants();
                        if (!all.isEmpty()) tenantId = all.get(all.size() - 1).getId();
                    }
                } catch (Exception ex) {
                    System.err.println("Tenant creation failed: " + ex.getMessage());
                }

                // 2. Create lease
                Lease lease = new Lease();
                lease.setPropertyId(p.getId());
                lease.setTenantId(tenantId);
                lease.setStartDate(startDate);
                lease.setEndDate(endDate);
                lease.setMonthlyRent(p.getMonthlyRent());
                lease.setActive(true);
                new LeaseService().createLease(lease);

                // 3. Mark property as rented
                p.setAvailable(false);
                new PropertyService().updateProperty(p);

                // 4. Refresh cards
                JPanel parent = (JPanel) getParent();
                if (parent != null) parent.repaint();

                JOptionPane.showMessageDialog(
                    SwingUtilities.getWindowAncestor(PropertyCard.this),
                    "🎉 Lease created successfully!\n\n" +
                    "Property : " + p.getAddress() + "\n" +
                    "Tenant   : " + name + "\n" +
                    "Period   : " + startDate + "  →  " + endDate + "\n" +
                    "Rent     : $" + p.getMonthlyRent() + " / month",
                    "Lease Confirmed",
                    JOptionPane.INFORMATION_MESSAGE
                );

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                    SwingUtilities.getWindowAncestor(PropertyCard.this),
                    "Could not create lease:\n" + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        }

        private void addHoverEffect() {
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovering = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovering = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                int arc = 20;

                Color base = new Color(18, 28, 49, hovering ? 205 : 175);
                g2.setColor(base);
                g2.fillRoundRect(0, 0, w, h, arc, arc);

                // subtle highlight
                g2.setColor(new Color(255, 255, 255, hovering ? 45 : 22));
                g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);

                super.paintComponent(g);
            } finally {
                g2.dispose();
            }
        }

        private JPanel createImageBlock(Property property) {
            String imagePath = property.getImagePath();
            Image scaled = loadScaledImage(imagePath, 240, 120);
            if (scaled != null) {
                JPanel wrapper = new JPanel(new BorderLayout());
                wrapper.setOpaque(false);
                JLabel imageLabel = new JLabel(new ImageIcon(scaled));
                imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
                wrapper.add(imageLabel, BorderLayout.CENTER);
                return wrapper;
            }

            return new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    try {
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        GradientPaint paint = new GradientPaint(
                                0, 0, new Color(33, 43, 70),
                                getWidth(), getHeight(), new Color(18, 28, 49)
                        );
                        g2.setPaint(paint);
                        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                        g2.setColor(new Color(255, 255, 255, 22));
                        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);

                        g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                        g2.setColor(new Color(255, 255, 255, 185));
                        g2.drawString(cardProperty.getType().name(), 12, 22);
                        g2.drawString("No Image", 12, 40);
                    } finally {
                        g2.dispose();
                    }
                    super.paintComponent(g);
                }
            };
        }

        private Image loadScaledImage(String path, int width, int height) {
            if (path == null || path.isBlank()) {
                return null;
            }
            try {
                BufferedImage source = null;
                if (path.startsWith("http://") || path.startsWith("https://")) {
                    source = javax.imageio.ImageIO.read(new URL(path));
                } else {
                    // Try as file first
                    File file = new File(path);
                    if (file.exists()) {
                        source = javax.imageio.ImageIO.read(file);
                    } else {
                        // Try as resource (strip 'resources/' if present for resource loading)
                        String resPath = path;
                        if (resPath.startsWith("resources/")) {
                            resPath = resPath.substring(9); // remove "resources"
                        }
                        if (!resPath.startsWith("/")) {
                            resPath = "/" + resPath;
                        }
                        java.net.URL resUrl = getClass().getResource(resPath);
                        if (resUrl != null) {
                            source = javax.imageio.ImageIO.read(resUrl);
                        }
                    }
                }
                if (source == null) {
                    return null;
                }
                return source.getScaledInstance(width, height, Image.SCALE_SMOOTH);
            } catch (Exception ignored) {
                return null;
            }
        }
    }
}
