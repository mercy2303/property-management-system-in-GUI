package com.propertymanagement.models;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Lease implements Displayable {
    private int id;
    private int propertyId;
    private int tenantId;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal monthlyRent;
    private boolean active = true;

    public Lease() {}

    public Lease(int id, int propertyId, int tenantId, LocalDate startDate, LocalDate endDate, BigDecimal monthlyRent) {
        this.id = id;
        this.propertyId = propertyId;
        this.tenantId = tenantId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.monthlyRent = monthlyRent;
    }

    public Lease(int id, int propertyId, int tenantId, LocalDate startDate, LocalDate endDate, double monthlyRent, boolean active) {
        this(id, propertyId, tenantId, startDate, endDate, BigDecimal.valueOf(monthlyRent));
        this.active = active;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getPropertyId() { return propertyId; }
    public void setPropertyId(int propertyId) { this.propertyId = propertyId; }

    public int getTenantId() { return tenantId; }
    public void setTenantId(int tenantId) { this.tenantId = tenantId; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public BigDecimal getMonthlyRent() { return monthlyRent; }
    public void setMonthlyRent(BigDecimal monthlyRent) { this.monthlyRent = monthlyRent; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    @Override
    public String getDisplayText() {
        return "Lease ID: " + id + ", Property: " + propertyId + ", Tenant: " + tenantId + ", Start: " + startDate + ", End: " + endDate;
    }
}