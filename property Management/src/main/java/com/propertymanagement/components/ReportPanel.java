package com.propertymanagement.components;

import com.propertymanagement.services.ReportService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class ReportPanel extends JPanel {
    private ReportService reportService;
    private final JTextArea reportArea;

    public ReportPanel() {
        try {
            this.reportService = new ReportService();
        } catch (Exception e) {
            this.reportService = null;
        }
        UIStyles.stylePanel(this);
        setLayout(new BorderLayout(18, 18));
        setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Financial Reports");
        UIStyles.styleTitle(title, 26);
        header.add(title, BorderLayout.WEST);
        
        JButton refreshBtn = new GradientButton("Refresh Report");
        refreshBtn.addActionListener(e -> refreshReport());
        header.add(refreshBtn, BorderLayout.EAST);
        
        add(header, BorderLayout.NORTH);

        // Content Area
        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setOpaque(false);

        // Stats Row
        content.add(buildStatsRow(), BorderLayout.NORTH);

        // Detailed Report
        reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        reportArea.setForeground(UIStyles.TEXT_MAIN);
        reportArea.setBackground(new Color(18, 28, 49));
        reportArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyles.CARD_BORDER, 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        JScrollPane scroll = new JScrollPane(reportArea);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        content.add(scroll, BorderLayout.CENTER);

        add(content, BorderLayout.CENTER);

        // Footer Actions
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setOpaque(false);
        JButton generateBtn = new GradientButton("Export to PDF/Text");
        generateBtn.addActionListener(this::generateReport);
        footer.add(generateBtn);
        add(footer, BorderLayout.SOUTH);

        refreshReport();
    }

    private JPanel buildStatsRow() {
        JPanel row = new JPanel(new GridLayout(1, 3, 14, 0));
        row.setOpaque(false);
        
        String rev = reportService != null ? "$" + reportService.getTotalRevenue() : "$0.00";
        String exp = reportService != null ? "$" + reportService.getTotalExpenses() : "$0.00";
        String net = reportService != null ? "$" + reportService.getNetProfit() : "$0.00";

        row.add(buildStatBox("Total Revenue", rev, new Color(52, 199, 89)));
        row.add(buildStatBox("Total Expenses", exp, new Color(255, 69, 58)));
        row.add(buildStatBox("Net Profit", net, new Color(82, 130, 255)));
        
        return row;
    }

    private JPanel buildStatBox(String label, String value, Color color) {
        JPanel box = new JPanel(new BorderLayout(0, 4));
        box.setBackground(UIStyles.CARD_BG);
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, color),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));
        
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(UIStyles.TEXT_MUTED);
        
        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.BOLD, 22));
        val.setForeground(color);
        
        box.add(lbl, BorderLayout.NORTH);
        box.add(val, BorderLayout.CENTER);
        return box;
    }

    private void refreshReport() {
        reportArea.setText(reportService.getMonthlySummary());
        // Re-build stats row would require holding references, let's just refresh the whole panel for simplicity if needed
        // but for now, we'll just update the text area.
    }

    private void generateReport(ActionEvent event) {
        String path = reportService.generateReportFile();
        JOptionPane.showMessageDialog(this, "Report generated successfully at:\n" + path, "Report Exported", JOptionPane.INFORMATION_MESSAGE);
    }
}
