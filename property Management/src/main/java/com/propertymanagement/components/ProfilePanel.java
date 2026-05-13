package com.propertymanagement.components;

import com.propertymanagement.database.DatabaseHelper;
import com.propertymanagement.models.User;
import com.propertymanagement.utils.SessionManager;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Properties;

/**
 * Full-featured profile panel with:
 *  - Circular photo upload (click avatar to browse)
 *  - Editable email field
 *  - Save / Cancel controls
 *  - Persistent photo path stored in a local .properties file
 */
public class ProfilePanel extends JPanel {

    // ── Colours ──────────────────────────────────────────────────────────────
    private static final Color ACCENT     = new Color(82, 130, 255);
    private static final Color ACCENT2    = new Color(175, 82, 222);
    private static final Color CARD_BG    = UIStyles.CARD_BG;
    private static final Color CARD_HOVER = new Color(26, 40, 68);
    private static final Color FIELD_BG   = new Color(14, 22, 40);
    private static final Color SUCCESS    = new Color(52, 199, 89);

    // ── Prefs file for storing photo path ────────────────────────────────────
    private static final String PREFS_FILE = System.getProperty("user.home")
            + File.separator + ".pm_profile.properties";

    // ── State ─────────────────────────────────────────────────────────────────
    private BufferedImage profilePhoto   = null;   // null → show initials
    private boolean       editMode       = false;

    // ── Widgets kept as fields ────────────────────────────────────────────────
    private JPanel        avatarPanel;
    private JTextField    emailField;
    private JLabel        statusLabel;
    private JButton       editSaveBtn;
    private JButton       cancelBtn;
    private JPanel        avatarCard;   // left card (refreshed on photo change)

    public ProfilePanel() {
        UIStyles.stylePanel(this);
        setLayout(new BorderLayout(0, 0));
        loadPhotoFromPrefs();
        rebuild();
    }

    // =========================================================================
    // Build / Rebuild
    // =========================================================================
    private void rebuild() {
        removeAll();
        User user = SessionManager.getInstance().getCurrentUser();

        JPanel inner = new JPanel(new BorderLayout(0, 18));
        inner.setOpaque(false);
        inner.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));

        // Page title row
        inner.add(buildTitleRow(), BorderLayout.NORTH);

        if (user == null) {
            JLabel noUser = new JLabel("No user is currently signed in.", SwingConstants.CENTER);
            noUser.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            noUser.setForeground(UIStyles.TEXT_MUTED);
            inner.add(noUser, BorderLayout.CENTER);
        } else {
            JPanel body = new JPanel(new BorderLayout(18, 0));
            body.setOpaque(false);
            avatarCard = buildAvatarCard(user);
            body.add(avatarCard,            BorderLayout.WEST);
            body.add(buildDetailsCard(user), BorderLayout.CENTER);
            inner.add(body, BorderLayout.CENTER);
        }

        JScrollPane scroll = new JScrollPane(inner);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        revalidate();
        repaint();
    }

    // =========================================================================
    // Title row  (My Profile  +  Edit / Save / Cancel buttons)
    // =========================================================================
    private JPanel buildTitleRow() {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);

        JLabel title = new JLabel("My Profile");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(UIStyles.TEXT_MAIN);

        // Status label (shows "Saved!" after save)
        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        statusLabel.setForeground(SUCCESS);

        // Edit / Save button
        editSaveBtn = makeBtn(editMode ? "💾  Save" : "✏️  Edit Profile", ACCENT);
        editSaveBtn.addActionListener(e -> {
            if (!editMode) {
                enterEditMode();
            } else {
                saveChanges();
            }
        });

        // Cancel button
        cancelBtn = makeBtn("✕  Cancel", new Color(120, 60, 60));
        cancelBtn.setVisible(editMode);
        cancelBtn.addActionListener(e -> cancelEdit());

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setOpaque(false);
        btnRow.add(statusLabel);
        btnRow.add(cancelBtn);
        btnRow.add(editSaveBtn);

        row.add(title,  BorderLayout.WEST);
        row.add(btnRow, BorderLayout.EAST);
        return row;
    }

    // =========================================================================
    // Avatar card  (left column)
    // =========================================================================
    private JPanel buildAvatarCard(User user) {
        JPanel card = new JPanel(new BorderLayout(0, 14));
        card.setBackground(CARD_BG);
        card.setOpaque(true);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyles.CARD_BORDER, 1),
                BorderFactory.createEmptyBorder(28, 24, 28, 24)
        ));
        card.setPreferredSize(new Dimension(230, 0));

        // ── Avatar circle ─────────────────────────────────────────────────────
        final String initials = getInitials(user.getUsername());
        avatarPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int d = Math.min(getWidth(), getHeight());
                int x = (getWidth()  - d) / 2;
                int y = (getHeight() - d) / 2;

                if (profilePhoto != null) {
                    // Clip to circle, draw photo
                    g2.setClip(new Ellipse2D.Float(x, y, d, d));
                    g2.drawImage(profilePhoto, x, y, d, d, null);
                    g2.setClip(null);
                    // Border
                    g2.setColor(ACCENT);
                    g2.setStroke(new BasicStroke(3));
                    g2.drawOval(x + 1, y + 1, d - 3, d - 3);
                } else {
                    // Gradient initials circle
                    GradientPaint gp = new GradientPaint(x, y, ACCENT, x + d, y + d, ACCENT2);
                    g2.setPaint(gp);
                    g2.fillOval(x, y, d, d);
                    g2.setColor(Color.WHITE);
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 30));
                    FontMetrics fm = g2.getFontMetrics();
                    int tx = (getWidth()  - fm.stringWidth(initials)) / 2;
                    int ty = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                    g2.drawString(initials, tx, ty);
                }

                // Camera overlay in edit mode
                if (editMode) {
                    g2.setColor(new Color(0, 0, 0, 110));
                    g2.fillOval(x, y, d, d);
                    g2.setColor(Color.WHITE);
                    g2.setFont(new Font("Segoe UI Emoji", Font.BOLD, 22));
                    FontMetrics fm = g2.getFontMetrics();
                    String cam = "📷";
                    int tx = (getWidth()  - fm.stringWidth(cam)) / 2;
                    int ty = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                    g2.drawString(cam, tx, ty);
                }

                g2.dispose();
            }
        };
        avatarPanel.setPreferredSize(new Dimension(100, 100));
        avatarPanel.setMaximumSize(new Dimension(100, 100));
        avatarPanel.setOpaque(false);
        avatarPanel.setCursor(editMode
                ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                : Cursor.getDefaultCursor());
        avatarPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (editMode) pickPhoto();
            }
        });

        JPanel avatarWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        avatarWrapper.setOpaque(false);
        avatarWrapper.add(avatarPanel);

        // Hint label below avatar
        JLabel hintLabel = new JLabel(editMode ? "Click to change photo" : " ", SwingConstants.CENTER);
        hintLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        hintLabel.setForeground(UIStyles.TEXT_MUTED);

        // Name & role
        JLabel nameLabel = new JLabel(capitalize(user.getUsername()), SwingConstants.CENTER);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        nameLabel.setForeground(UIStyles.TEXT_MAIN);

        JLabel roleLabel = new JLabel("  " + capitalize(
                user.getRole() != null ? user.getRole() : "guest") + "  ", SwingConstants.CENTER);
        roleLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        roleLabel.setForeground(ACCENT);
        roleLabel.setOpaque(true);
        roleLabel.setBackground(new Color(82, 130, 255, 30));
        roleLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(82, 130, 255, 90), 1, true),
                BorderFactory.createEmptyBorder(3, 10, 3, 10)
        ));
        JPanel roleWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        roleWrapper.setOpaque(false);
        roleWrapper.add(roleLabel);

        JPanel textBlock = new JPanel(new GridLayout(4, 1, 0, 4));
        textBlock.setOpaque(false);
        textBlock.add(avatarWrapper);
        textBlock.add(hintLabel);
        textBlock.add(nameLabel);
        textBlock.add(roleWrapper);

        card.add(textBlock, BorderLayout.NORTH);
        return card;
    }

    // =========================================================================
    // Details card  (right column)
    // =========================================================================
    private JPanel buildDetailsCard(User user) {
        JPanel card = new JPanel(new BorderLayout(0, 14));
        card.setBackground(CARD_BG);
        card.setOpaque(true);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyles.CARD_BORDER, 1),
                BorderFactory.createEmptyBorder(22, 22, 22, 22)
        ));

        JLabel sectionTitle = new JLabel("Account Details");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        sectionTitle.setForeground(UIStyles.TEXT_MAIN);
        sectionTitle.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UIStyles.CARD_BORDER));

        JPanel fieldsPanel = new JPanel(new GridLayout(0, 1, 0, 10));
        fieldsPanel.setOpaque(false);
        fieldsPanel.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));

        // Read-only fields
        fieldsPanel.add(buildReadRow("👤  Username",   user.getUsername()));
        fieldsPanel.add(buildReadRow("🔑  Role",       capitalize(user.getRole() != null ? user.getRole() : "guest")));
        fieldsPanel.add(buildReadRow("🆔  Account ID", "#" + String.format("%04d", user.getId())));
        fieldsPanel.add(buildReadRow("📅  Member Since",
                LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM d, yyyy"))));

        // Editable email field
        fieldsPanel.add(buildEmailRow(user));

        fieldsPanel.add(buildReadRow("✅  Status", "Active"));

        card.add(sectionTitle,  BorderLayout.NORTH);
        card.add(fieldsPanel,   BorderLayout.CENTER);
        return card;
    }

    private JPanel buildReadRow(String label, String value) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(true);
        row.setBackground(FIELD_BG);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyles.CARD_BORDER, 1),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        lbl.setForeground(UIStyles.TEXT_MUTED);
        lbl.setPreferredSize(new Dimension(160, 0));
        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.BOLD, 13));
        val.setForeground(UIStyles.TEXT_MAIN);
        row.add(lbl, BorderLayout.WEST);
        row.add(val, BorderLayout.CENTER);
        row.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { row.setBackground(CARD_HOVER); }
            @Override public void mouseExited(MouseEvent e)  { row.setBackground(FIELD_BG);   }
        });
        return row;
    }

    private JPanel buildEmailRow(User user) {
        String emailValue = (user.getEmail() != null && !user.getEmail().isBlank())
                ? user.getEmail()
                : user.getUsername() + "@propertymanagement.com";

        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setOpaque(true);
        row.setBackground(FIELD_BG);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(editMode ? ACCENT : UIStyles.CARD_BORDER, 1),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)
        ));

        JLabel lbl = new JLabel("✉️  Email");
        lbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        lbl.setForeground(UIStyles.TEXT_MUTED);
        lbl.setPreferredSize(new Dimension(160, 0));

        emailField = new JTextField(emailValue);
        emailField.setFont(new Font("Segoe UI", Font.BOLD, 13));
        emailField.setForeground(UIStyles.TEXT_MAIN);
        emailField.setBackground(editMode ? new Color(20, 32, 58) : FIELD_BG);
        emailField.setCaretColor(ACCENT);
        emailField.setEditable(editMode);
        emailField.setBorder(editMode
                ? BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ACCENT, 1),
                        BorderFactory.createEmptyBorder(2, 6, 2, 6))
                : BorderFactory.createEmptyBorder(2, 0, 2, 0));
        emailField.setOpaque(editMode);

        row.add(lbl,        BorderLayout.WEST);
        row.add(emailField, BorderLayout.CENTER);
        return row;
    }

    // =========================================================================
    // Edit / Save / Cancel logic
    // =========================================================================
    private void enterEditMode() {
        editMode = true;
        statusLabel.setText(" ");
        editSaveBtn.setText("💾  Save");
        cancelBtn.setVisible(true);
        rebuild();
    }

    private void saveChanges() {
        User user = SessionManager.getInstance().getCurrentUser();
        if (user == null) return;

        String newEmail = emailField.getText().trim();
        if (newEmail.isEmpty() || !newEmail.contains("@")) {
            statusLabel.setForeground(new Color(255, 69, 58));
            statusLabel.setText("⚠ Invalid email");
            return;
        }

        // Persist to DB
        try {
            new DatabaseHelper().updateUserEmail(user.getId(), newEmail);
        } catch (Exception ignored) {
            // Demo mode: no DB — just update the session object
        }

        // Update session
        user.setEmail(newEmail);

        editMode = false;
        statusLabel.setForeground(SUCCESS);
        statusLabel.setText("✔ Saved!");
        editSaveBtn.setText("✏️  Edit Profile");
        cancelBtn.setVisible(false);
        rebuild();

        // Clear status after 3 seconds
        new Timer(3000, e -> {
            statusLabel.setText(" ");
            ((Timer) e.getSource()).stop();
        }).start();
    }

    private void cancelEdit() {
        editMode = false;
        statusLabel.setText(" ");
        editSaveBtn.setText("✏️  Edit Profile");
        cancelBtn.setVisible(false);
        rebuild();
    }

    // =========================================================================
    // Photo picker
    // =========================================================================
    private void pickPhoto() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Choose Profile Photo");
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Image files (jpg, jpeg, png, bmp)", "jpg", "jpeg", "png", "bmp"));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File selected = fc.getSelectedFile();
        try {
            BufferedImage img = ImageIO.read(selected);
            if (img == null) throw new Exception("Not a valid image");
            profilePhoto = img;
            savePhotoPathToPrefs(selected.getAbsolutePath());
            avatarPanel.repaint();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not load the selected image:\n" + ex.getMessage(),
                    "Image Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // =========================================================================
    // Prefs helpers (persist photo path between sessions)
    // =========================================================================
    private void loadPhotoFromPrefs() {
        try {
            Properties p = new Properties();
            File f = new File(PREFS_FILE);
            if (!f.exists()) return;
            try (FileInputStream fis = new FileInputStream(f)) {
                p.load(fis);
            }
            User user = SessionManager.getInstance().getCurrentUser();
            if (user == null) return;
            String key  = "photo." + user.getId();
            String path = p.getProperty(key);
            if (path == null) return;
            File img = new File(path);
            if (img.exists()) profilePhoto = ImageIO.read(img);
        } catch (Exception ignored) {}
    }

    private void savePhotoPathToPrefs(String path) {
        try {
            Properties p = new Properties();
            File f = new File(PREFS_FILE);
            if (f.exists()) {
                try (FileInputStream fis = new FileInputStream(f)) {
                    p.load(fis);
                }
            }
            User user = SessionManager.getInstance().getCurrentUser();
            if (user == null) return;
            p.setProperty("photo." + user.getId(), path);
            try (FileOutputStream fos = new FileOutputStream(f)) {
                p.store(fos, "Property Management profile prefs");
            }
        } catch (Exception ignored) {}
    }

    // =========================================================================
    // Utilities
    // =========================================================================
    private JButton makeBtn(String text, Color accent) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI Emoji", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(accent.darker());
        btn.setOpaque(true);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accent, 1),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)
        ));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(accent); }
            @Override public void mouseExited(MouseEvent e)  { btn.setBackground(accent.darker()); }
        });
        return btn;
    }

    private String getInitials(String username) {
        if (username == null || username.isEmpty()) return "?";
        String[] parts = username.split("[\\s_\\-]+");
        if (parts.length >= 2)
            return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase();
        return username.substring(0, Math.min(2, username.length())).toUpperCase();
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
