package com.propertymanagement.models;

public class Manager extends User {
    private String department;

    public Manager() {}

    public Manager(int id, String username, String password, String role, String department) {
        super(id, username, password, role);
        this.department = department;
    }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
}