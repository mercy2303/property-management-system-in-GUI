package com.propertymanagement.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class PDFGenerator {
    public static void generateReport(String filePath, String content) {
        try {
            Path target = Path.of(filePath);
            if (target.getParent() != null) {
                Files.createDirectories(target.getParent());
            }
            Files.writeString(target, content);
            System.out.println("Report generated: " + filePath);
        } catch (IOException e) {
            throw new RuntimeException("Failed to generate report file", e);
        }
    }
}