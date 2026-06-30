package com.hms.service;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import com.hms.dao.BillDAO;
import com.hms.dao.PaymentDAO;
import com.hms.model.Bill;
import com.hms.model.Payment;
import com.hms.util.CustomExceptions.ValidationException;

public class BillingService {
    private final BillDAO billDAO = new BillDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();

    public List<Bill> getAllBills() {
        return billDAO.getAll();
    }

    public Bill getBillById(int id) {
        return billDAO.getById(id);
    }

    public Bill getBillByAppointmentId(int appointmentId) {
        return billDAO.getByAppointmentId(appointmentId);
    }

    public boolean updateOtherCharges(int billId, double otherCharges) {
        if (otherCharges < 0) {
            throw new ValidationException("Other charges cannot be negative.");
        }
        Bill bill = billDAO.getById(billId);
        if (bill == null) {
            throw new ValidationException("Bill not found.");
        }
        if ("PAID".equals(bill.getStatus())) {
            throw new ValidationException("Cannot modify details of a paid bill.");
        }
        return billDAO.updateOtherCharges(billId, otherCharges);
    }

    /**
     * Processes a payment for a specific bill, wrapping the operation inside an ACID transaction.
     */
    public boolean payBill(int billId, String paymentMethod) {
        Bill bill = billDAO.getById(billId);
        if (bill == null) {
            throw new ValidationException("Bill not found.");
        }
        if ("PAID".equals(bill.getStatus())) {
            throw new ValidationException("This bill is already fully paid.");
        }

        Payment payment = new Payment();
        payment.setBillId(billId);
        payment.setAmountPaid(bill.getTotalAmount());
        payment.setPaymentMethod(paymentMethod);
        
        // Generate a unique transaction ID for tracking
        String transactionId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        payment.setTransactionId(transactionId);

        return paymentDAO.processPayment(payment);
    }

    public List<Map<String, Object>> getRevenueSummary() {
        return billDAO.getRevenueSummaryReport();
    }
}
