package com.propertymanagement.components;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

public class SimpleBarChart extends JPanel {
    private final Map<String, BigDecimal> data;
    private final Color[] colors = {
        new Color(82, 130, 255),  // Revenue
        new Color(255, 69, 58)    // Expenses
    };

    public SimpleBarChart(Map<String, BigDecimal> data) {
        this.data = data;
        setOpaque(false);
        setPreferredSize(new Dimension(0, 200));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int padding = 40;
        int chartWidth = width - (padding * 2);
        int chartHeight = height - (padding * 2);

        // Find max value for scaling
        BigDecimal maxVal = BigDecimal.ONE;
        for (BigDecimal val : data.values()) {
            if (val.compareTo(maxVal) > 0) maxVal = val;
        }

        int barWidth = (chartWidth / data.size()) - 40;
        int x = padding + 20;

        int i = 0;
        for (Map.Entry<String, BigDecimal> entry : data.entrySet()) {
            double ratio = entry.getValue().doubleValue() / maxVal.doubleValue();
            int barHeight = (int) (chartHeight * ratio);
            
            // Bar gradient
            Color c = colors[i % colors.length];
            GradientPaint gp = new GradientPaint(x, height - padding - barHeight, c, 
                                               x, height - padding, c.darker());
            g2.setPaint(gp);
            g2.fillRoundRect(x, height - padding - barHeight, barWidth, barHeight, 8, 8);

            // Label
            g2.setColor(UIStyles.TEXT_MUTED);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            FontMetrics fm = g2.getFontMetrics();
            int labelX = x + (barWidth - fm.stringWidth(entry.getKey())) / 2;
            g2.drawString(entry.getKey(), labelX, height - padding + 20);

            // Value
            String valStr = "$" + entry.getValue().setScale(0, RoundingMode.HALF_UP);
            int valX = x + (barWidth - fm.stringWidth(valStr)) / 2;
            g2.setColor(Color.WHITE);
            g2.drawString(valStr, valX, height - padding - barHeight - 10);

            x += barWidth + 40;
            i++;
        }

        g2.dispose();
    }
}
