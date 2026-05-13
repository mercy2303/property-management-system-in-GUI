package com.propertymanagement.models;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Expense implements Displayable {
    private int id;
    private int propertyId;
    private BigDecimal amount;
    private LocalDate expenseDate;
    private String category;
    private String description;

    public Expense() {}

    public Expense(int id, int propertyId, BigDecimal amount, LocalDate expenseDate, String category, String description) {
        this.id = id;
        this.propertyId = propertyId;
        this.amount = amount;
        this.expenseDate = expenseDate;
        this.category = category;
        this.description = description;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getPropertyId() { return propertyId; }
    public void setPropertyId(int propertyId) { this.propertyId = propertyId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public LocalDate getExpenseDate() { return expenseDate; }
    public void setExpenseDate(LocalDate expenseDate) { this.expenseDate = expenseDate; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String getDisplayText() {
        return category + " - $" + amount;
    }
}
