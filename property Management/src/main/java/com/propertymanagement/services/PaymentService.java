package com.propertymanagement.services;

import com.propertymanagement.database.PaymentDAO;
import com.propertymanagement.models.Payment;

import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

public class PaymentService {
    private PaymentDAO paymentDAO;

    public PaymentService() {
        try {
            this.paymentDAO = new PaymentDAO();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize PaymentService", e);
        }
    }

    public void addPayment(Payment payment) {
        try {
            paymentDAO.create(payment);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to add payment", e);
        }
    }

    public Payment getPayment(int id) {
        try {
            return paymentDAO.read(id);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch payment", e);
        }
    }

    public List<Payment> getAllPayments() {
        try {
            return paymentDAO.readAll();
        } catch (SQLException e) {
            return Collections.emptyList();
        }
    }

    public void updatePayment(Payment payment) {
        try {
            paymentDAO.update(payment);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update payment", e);
        }
    }

    public void deletePayment(int id) {
        try {
            paymentDAO.delete(id);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete payment", e);
        }
    }
}