package com.propertymanagement.components;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;

public final class UIStyles {
    // Dark theme palette (Maedot Supermarket-like)
    public static final Color BG = new Color(24, 38, 50); // deep teal/blue
    public static final Color CARD_BG = new Color(34, 48, 67);
    public static final Color CARD_BORDER = new Color(60, 80, 100);

    // Primary (used only for non-gradient fallbacks)
    public static final Color PRIMARY = new Color(28, 163, 139); // Teal green
    public static final Color PRIMARY_HOVER = new Color(22, 128, 109);

    public static final Color TEXT_MAIN = new Color(240, 246, 255);
    public static final Color TEXT_MUTED = new Color(155, 169, 180);

    private UIStyles() {
    }

    public static void stylePanel(JComponent panel) {
        panel.setBackground(BG);
        panel.setOpaque(true);
    }

    public static Border cardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER, 1),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        );
    }

    public static void styleCard(JComponent card) {
        card.setBackground(CARD_BG);
        card.setOpaque(true);
        card.setBorder(cardBorder());
    }

    public static void styleTitle(javax.swing.JLabel label, int size) {
        label.setFont(new Font("Segoe UI", Font.BOLD, size));
        label.setForeground(TEXT_MAIN);
    }

    public static void styleMuted(javax.swing.JLabel label) {
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        label.setForeground(TEXT_MUTED);
    }

    public static void styleField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBackground(new Color(25, 36, 50)); // Darker blue for fields
        field.setForeground(TEXT_MAIN);
        field.setCaretColor(PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(40, 55, 75), 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
    }

    public static void styleButton(JButton button) {
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBackground(new Color(40, 52, 72));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setBackground(CARD_BG);
        table.setForeground(TEXT_MAIN);

        table.setSelectionBackground(new Color(55, 92, 140));
        table.setSelectionForeground(TEXT_MAIN);
        table.setGridColor(new Color(54, 69, 98));
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(new Color(20, 32, 58));
        header.setForeground(TEXT_MAIN);
    }

    public static void installLookAndFeelDefaults() {
        UIManager.put("Panel.background", BG);
        UIManager.put("Label.foreground", TEXT_MAIN);
        UIManager.put("TextField.background", new Color(25, 36, 50));
        UIManager.put("TextField.foreground", TEXT_MAIN);
        UIManager.put("ComboBox.background", new Color(25, 36, 50));
        UIManager.put("ComboBox.foreground", TEXT_MAIN);
    }
}
