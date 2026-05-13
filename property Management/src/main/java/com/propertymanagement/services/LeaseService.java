package com.propertymanagement.services;

import com.propertymanagement.database.LeaseDAO;
import com.propertymanagement.models.Lease;

import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

public class LeaseService {
    private final LeaseDAO leaseDAO;

    public LeaseService() {
        try {
            this.leaseDAO = new LeaseDAO();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize LeaseService", e);
        }
    }

    public List<Lease> getAllLeases() {
        try {
            return leaseDAO.readAll();
        } catch (SQLException e) {
            return Collections.emptyList();
        }
    }

    public Lease createLease(Lease lease) {
        try {
            leaseDAO.create(lease);
            return lease;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create lease", e);
        }
    }

    public Lease getLeaseById(int id) {
        try {
            return leaseDAO.read(id);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch lease", e);
        }
    }
}
