package com.propertymanagement.components;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Rounded orange->red gradient button (Maedot Supermarket-like).
 * No external look-and-feel dependency required.
 */
public class GradientButton extends JButton {
    private final int arc;
    private Color from;
    private Color to;
    private Color fromHover;
    private Color toHover;

    private boolean hovering = false;
    
    public GradientButton(String text) {
        this(text, 15);
    }

    public GradientButton(String text, int arc) {
        super(text);
        this.arc = arc;

        // Default gradient (teal green)
        this.from = new Color(42, 184, 156);
        this.to = new Color(28, 163, 139);
        this.fromHover = new Color(52, 194, 166);
        this.toHover = new Color(38, 173, 149);

        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFocusPainted(false);
        setContentAreaFilled(false); // we paint ourselves
        setBorderPainted(false);
        setOpaque(false);

        setFont(new Font("Segoe UI", Font.BOLD, 13));
        setForeground(Color.WHITE);

        // Nice default height
        setPreferredSize(new Dimension(Math.max(120, getPreferredSize().width), 34));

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

            Color paintFrom = hovering ? fromHover : from;
            Color paintTo = hovering ? toHover : to;

            GradientPaint gradient = new GradientPaint(
                    0, 0, paintFrom,
                    getWidth(), 0, paintTo
            );

            g2.setPaint(gradient);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), arc, arc));

            // Subtle edge highlight
            g2.setColor(new Color(255, 255, 255, 35));
            g2.draw(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, arc, arc));

            super.paintComponent(g);
        } finally {
            g2.dispose();
        }
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        // Fade when disabled (hover also ignored by paint colors)
        setForeground(enabled ? Color.WHITE : new Color(255, 255, 255, 170));
        repaint();
    }
}

