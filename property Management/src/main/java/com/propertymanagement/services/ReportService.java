package com.propertymanagement.services;

import com.propertymanagement.database.PaymentDAO;
import com.propertymanagement.database.PropertyDAO;
import com.propertymanagement.database.TenantDAO;
import com.propertymanagement.models.Expense;
import com.propertymanagement.models.Payment;
import com.propertymanagement.models.Property;
import com.propertymanagement.utils.PDFGenerator;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

public class ReportService {
    private PropertyDAO propertyDAO;
    private TenantDAO tenantDAO;
    private PaymentDAO paymentDAO;
    private ExpenseService expenseService;

    public ReportService() {
        try {
            this.propertyDAO = new PropertyDAO();
            this.tenantDAO = new TenantDAO();
            this.paymentDAO = new PaymentDAO();
            this.expenseService = new ExpenseService();
        } catch (Exception e) {
            // Silently fail, UI will handle nulls
        }
    }

    public int getTotalProperties() {
        try {
            if (propertyDAO == null) return 0;
            return propertyDAO.readAll().size();
        } catch (SQLException e) {
            return 0;
        }
    }

    public int getTotalTenants() {
        try {
            if (tenantDAO == null) return 0;
            return tenantDAO.readAll().size();
        } catch (SQLException e) {
            return 0;
        }
    }

    public BigDecimal getTotalRevenue() {
        try {
            if (paymentDAO == null) return BigDecimal.ZERO;
            List<Payment> payments = paymentDAO.readAll();
            return payments.stream()
                    .filter(p -> p.getStatus() == com.propertymanagement.models.PaymentStatus.COMPLETED)
                    .map(Payment::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        } catch (SQLException e) {
            return BigDecimal.ZERO;
        }
    }

    public List<Property> getAvailableProperties() {
        try {
            return propertyDAO.readAll().stream()
                    .filter(Property::isAvailable)
                    .toList();
        } catch (SQLException e) {
            return Collections.emptyList();
        }
    }

    public BigDecimal getTotalExpenses() {
        try {
            if (expenseService == null) return BigDecimal.ZERO;
            List<Expense> expenses = expenseService.getAllExpenses();
            return expenses.stream()
                    .map(Expense::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        } catch (SQLException e) {
            return BigDecimal.ZERO;
        }
    }

    public BigDecimal getNetProfit() {
        return getTotalRevenue().subtract(getTotalExpenses());
    }

    public String getMonthlySummary() {
        BigDecimal revenue = getTotalRevenue();
        BigDecimal expenses = getTotalExpenses();
        BigDecimal profit = revenue.subtract(expenses);

        return "Monthly Summary (" + LocalDate.now() + ")\n"
                + "=====================================\n"
                + "Total Properties: " + getTotalProperties() + "\n"
                + "Total Tenants: " + getTotalTenants() + "\n"
                + "Available Properties: " + getAvailableProperties().size() + "\n"
                + "-------------------------------------\n"
                + "Completed Revenue: $" + revenue + "\n"
                + "Total Expenses:    $" + expenses + "\n"
                + "-------------------------------------\n"
                + "Net Profit:        $" + profit + "\n"
                + "=====================================\n";
    }

    public String generateReportFile() {
        String filePath = "out/reports/monthly-summary-" + LocalDate.now() + ".txt";
        PDFGenerator.generateReport(filePath, getMonthlySummary());
        return filePath;
    }
}