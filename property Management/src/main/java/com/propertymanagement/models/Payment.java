package com.propertymanagement.models;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Payment implements Displayable {
    private int id;
    private int leaseId;
    private BigDecimal amount;
    private LocalDate paymentDate;
    private PaymentStatus status;

    public Payment() {}

    public Payment(int id, int leaseId, BigDecimal amount, LocalDate paymentDate, PaymentStatus status) {
        this.id = id;
        this.leaseId = leaseId;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.status = status;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getLeaseId() { return leaseId; }
    public void setLeaseId(int leaseId) { this.leaseId = leaseId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public LocalDate getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }

    public PaymentStatus getStatus() { return status; }
    public void setStatus(PaymentStatus status) { this.status = status; }

    @Override
    public String getDisplayText() {
        return "Payment ID: " + id + ", Lease: " + leaseId + ", Amount: $" + amount + ", Status: " + status;
    }
}