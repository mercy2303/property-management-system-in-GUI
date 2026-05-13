package com.propertymanagement.models;

import java.math.BigDecimal;

public class Property implements Displayable {
    private int id;
    private String address;
    private PropertyType type;
    private BigDecimal rentAmount;
    private boolean isAvailable;
    private String description;
    private String imagePath;

    public Property() {}

    public Property(int id, String address, PropertyType type, BigDecimal rentAmount, boolean isAvailable) {
        this.id = id;
        this.address = address;
        this.type = type;
        this.rentAmount = rentAmount;
        this.isAvailable = isAvailable;
        this.description = "";
        this.imagePath = "";
    }

    public Property(int id, String address, PropertyType type, BigDecimal rentAmount, boolean isAvailable, String imagePath) {
        this.id = id;
        this.address = address;
        this.type = type;
        this.rentAmount = rentAmount;
        this.isAvailable = isAvailable;
        this.description = "";
        this.imagePath = imagePath == null ? "" : imagePath;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public PropertyType getType() { return type; }
    public void setType(PropertyType type) { this.type = type; }

    public BigDecimal getRentAmount() { return rentAmount; }
    public void setRentAmount(BigDecimal rentAmount) { this.rentAmount = rentAmount; }
    public BigDecimal getMonthlyRent() { return rentAmount; }
    public void setMonthlyRent(BigDecimal monthlyRent) { this.rentAmount = monthlyRent; }

    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { isAvailable = available; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath == null ? "" : imagePath; }

    @Override
    public String getDisplayText() {
        return "Property ID: " + id + ", Address: " + address + ", Type: " + type + ", Rent: $" + rentAmount;
    }
}