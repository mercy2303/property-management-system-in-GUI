package com.propertymanagement.services;

import com.propertymanagement.database.PropertyDAO;
import com.propertymanagement.models.Property;

import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

public class PropertyService {
    private PropertyDAO propertyDAO;

    public PropertyService() {
        try {
            this.propertyDAO = new PropertyDAO();
        } catch (Exception e) {
            this.propertyDAO = null;
        }
    }

    public void addProperty(Property property) {
        try {
            propertyDAO.create(property);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to add property", e);
        }
    }

    public Property getProperty(int id) {
        try {
            if (propertyDAO == null) return null;
            return propertyDAO.read(id);
        } catch (SQLException e) {
            return null;
        }
    }

    public Property getPropertyById(int id) {
        return getProperty(id);
    }

    public List<Property> getAllProperties() {
        try {
            return propertyDAO.readAll();
        } catch (SQLException e) {
            return Collections.emptyList();
        }
    }

    public void updateProperty(Property property) {
        try {
            propertyDAO.update(property);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update property", e);
        }
    }

    public void deleteProperty(int id) {
        try {
            if (propertyDAO == null) return;
            propertyDAO.delete(id);
        } catch (SQLException e) {
            // Log error
        }
    }
}