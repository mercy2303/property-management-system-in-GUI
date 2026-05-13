package com.propertymanagement.services;

import com.propertymanagement.database.MaintenanceDAO;
import com.propertymanagement.models.MaintenanceRequest;

import java.sql.SQLException;
import java.util.List;

public class MaintenanceService {
    private final MaintenanceDAO maintenanceDAO;

    public MaintenanceService() throws SQLException {
        this.maintenanceDAO = new MaintenanceDAO();
    }

    public void addRequest(MaintenanceRequest request) throws SQLException {
        maintenanceDAO.create(request);
    }

    public MaintenanceRequest getRequest(int id) throws SQLException {
        return maintenanceDAO.read(id);
    }

    public List<MaintenanceRequest> getAllRequests() throws SQLException {
        return maintenanceDAO.readAll();
    }

    public void updateRequest(MaintenanceRequest request) throws SQLException {
        maintenanceDAO.update(request);
    }

    public void deleteRequest(int id) throws SQLException {
        maintenanceDAO.delete(id);
    }
}
