package com.propertymanagement.models;

import java.time.LocalDate;

public class MaintenanceRequest implements Displayable {
    private int id;
    private int propertyId;
    private String description;
    private LocalDate requestDate;
    private boolean isResolved;

    public MaintenanceRequest() {}

    public MaintenanceRequest(int id, int propertyId, String description, LocalDate requestDate, boolean isResolved) {
        this.id = id;
        this.propertyId = propertyId;
        this.description = description;
        this.requestDate = requestDate;
        this.isResolved = isResolved;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getPropertyId() { return propertyId; }
    public void setPropertyId(int propertyId) { this.propertyId = propertyId; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDate getRequestDate() { return requestDate; }
    public void setRequestDate(LocalDate requestDate) { this.requestDate = requestDate; }

    public boolean isResolved() { return isResolved; }
    public void setResolved(boolean resolved) { isResolved = resolved; }

    @Override
    public String getDisplayText() {
        return "Maintenance ID: " + id + ", Property: " + propertyId + ", Description: " + description + ", Resolved: " + isResolved;
    }
}