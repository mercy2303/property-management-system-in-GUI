package com.propertymanagement.services;

import com.propertymanagement.database.TenantDAO;
import com.propertymanagement.models.Tenant;

import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

public class TenantService {
    private TenantDAO tenantDAO;

    public TenantService() {
        try {
            this.tenantDAO = new TenantDAO();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize TenantService", e);
        }
    }

    public void addTenant(Tenant tenant) {
        try {
            tenantDAO.create(tenant);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to add tenant", e);
        }
    }

    public Tenant getTenant(int id) {
        try {
            return tenantDAO.read(id);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch tenant", e);
        }
    }

    public Tenant getTenantById(int id) {
        return getTenant(id);
    }

    public List<Tenant> getAllTenants() {
        try {
            return tenantDAO.readAll();
        } catch (SQLException e) {
            return Collections.emptyList();
        }
    }

    public void updateTenant(Tenant tenant) {
        try {
            tenantDAO.update(tenant);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update tenant", e);
        }
    }

    public void deleteTenant(int id) {
        try {
            tenantDAO.delete(id);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete tenant", e);
        }
    }
}