package com.propertymanagement.components;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;

public class RoundedImagePanel extends JPanel {
    private BufferedImage image;

    public RoundedImagePanel(String imagePath) {
        try {
            URL resource = getClass().getResource(imagePath);
            if (resource != null) {
                image = ImageIO.read(resource);
            }
        } catch (IOException ignored) {
        }

        setPreferredSize(new Dimension(100, 100));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (image == null) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Ellipse2D.Double circle = new Ellipse2D.Double(0, 0, getWidth(), getHeight());
        g2.setClip(circle);
        g2.drawImage(image, 0, 0, getWidth(), getHeight(), null);
        g2.dispose();
    }
}
