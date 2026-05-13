package com.propertymanagement.components;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.Rectangle2D;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;

/**
 * Paints a background image scaled to cover the panel, with a dark overlay.
 */
public class BackgroundImagePanel extends JPanel {
    private final Image image;
    private final Color overlay;

    public BackgroundImagePanel(String imagePath, Color overlay) {
        this.image = loadImage(imagePath);
        this.overlay = overlay;
        setOpaque(false);
    }

    private Image loadImage(String imagePath) {
        if (imagePath == null || imagePath.isBlank()) return null;

        // 1) Try filesystem path first (useful when running from source).
        try {
            File f = new File(imagePath);
            if (f.exists()) {
                return ImageIO.read(f);
            }
        } catch (IOException ignored) {
        }

        // If the caller provided a classpath-style path (leading "/"),
        // also try the common local filesystem location under ./resources.
        try {
            if (imagePath.startsWith("/")) {
                File f = new File("resources" + imagePath);
                if (f.exists()) {
                    return ImageIO.read(f);
                }
            }
        } catch (IOException ignored) {
        }

        // 2) Fallback to classpath resource (bundled under Maven resources).
        try {
            String resourcePath = imagePath.startsWith("/") ? imagePath : "/" + imagePath;
            InputStream is = BackgroundImagePanel.class.getResourceAsStream(resourcePath);
            if (is != null) {
                try {
                    return ImageIO.read(is);
                } finally {
                    is.close();
                }
            }
        } catch (IOException ignored) {
        }

        return null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (image != null) {
                int panelW = getWidth();
                int panelH = getHeight();

                double imgW = image.getWidth(this);
                double imgH = image.getHeight(this);
                if (imgW > 0 && imgH > 0 && panelW > 0 && panelH > 0) {
                    double scale = Math.max(panelW / imgW, panelH / imgH);
                    int drawW = (int) Math.round(imgW * scale);
                    int drawH = (int) Math.round(imgH * scale);
                    int x = (panelW - drawW) / 2;
                    int y = (panelH - drawH) / 2;
                    g2.drawImage(image, x, y, drawW, drawH, this);
                }
            }

            // Dark overlay for readability
            g2.setColor(overlay);
            g2.fill(new Rectangle2D.Double(0, 0, getWidth(), getHeight()));
        } finally {
            g2.dispose();
        }
        super.paintComponent(g);
    }
}

