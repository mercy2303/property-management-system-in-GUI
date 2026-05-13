package com.propertymanagement.utils;

import com.propertymanagement.models.User;

public class SessionManager {
    private static SessionManager instance;
    private User currentUser;

    public static final String ROLE_ADMIN = "admin";
    public static final String ROLE_MANAGER = "manager";
    public static final String ROLE_TENANT = "tenant";
    public static final String ROLE_CUSTOMER = "customer";
    public static final String ROLE_GUEST = "guest";

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public void login(User user) {
        this.currentUser = user;
    }

    public void logout() {
        this.currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public static User getCurrentUserStatic() {
        return getInstance().getCurrentUser();
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public String getCurrentRole() {
        return currentUser != null ? currentUser.getRole() : ROLE_GUEST;
    }

    public boolean hasRole(String role) {
        return role != null && role.equalsIgnoreCase(getCurrentRole());
    }

    public boolean isAdmin() {
        return hasRole(ROLE_ADMIN);
    }

    public boolean isManager() {
        return hasRole(ROLE_MANAGER);
    }

    public boolean isTenant() {
        return hasRole(ROLE_TENANT);
    }

    public boolean isCustomer() {
        return hasRole(ROLE_CUSTOMER);
    }
}