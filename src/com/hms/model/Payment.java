package com.hms.model;

import java.sql.Timestamp;

public class Payment {
    private int id;
    private int billId;
    private double amountPaid;
    private Timestamp paymentDate;
    private String paymentMethod; // CASH, CARD, INSURANCE, UPI
    private String transactionId;

    public Payment() {}

    public Payment(int id, int billId, double amountPaid, Timestamp paymentDate, String paymentMethod, String transactionId) {
        this.id = id;
        this.billId = billId;
        this.amountPaid = amountPaid;
        this.paymentDate = paymentDate;
        this.paymentMethod = paymentMethod;
        this.transactionId = transactionId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getBillId() { return billId; }
    public void setBillId(int billId) { this.billId = billId; }

    public double getAmountPaid() { return amountPaid; }
    public void setAmountPaid(double amountPaid) { this.amountPaid = amountPaid; }

    public Timestamp getPaymentDate() { return paymentDate; }
    public void setPaymentDate(Timestamp paymentDate) { this.paymentDate = paymentDate; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
}
