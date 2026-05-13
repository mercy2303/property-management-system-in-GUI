package com.propertymanagement.components;

import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * Semi-transparent rounded container to create a glassmorphism look.
 */
public class GlassPanel extends JPanel {
    private final Color glassColor;
    private final int arc;

    public GlassPanel(Color glassColor) {
        this(glassColor, 20);
    }

    public GlassPanel(Color glassColor, int arc) {
        this.glassColor = glassColor;
        this.arc = arc;
        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(14, 14, 14, 14));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // Rounded translucent background
            g2.setColor(glassColor);
            g2.fill(new RoundRectangle2D.Double(0, 0, w, h, arc, arc));

            // Subtle border stroke
            g2.setColor(new Color(255, 255, 255, 35));
            g2.setStroke(new BasicStroke(1f));
            g2.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, arc, arc));

            super.paintComponent(g);
        } finally {
            g2.dispose();
        }
    }
}

