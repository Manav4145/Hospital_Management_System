package com.hms.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.hms.model.Payment;
import com.hms.util.CustomExceptions.DatabaseException;

public class PaymentDAO {

    public List<Payment> getPaymentsByBillId(int billId) {
        List<Payment> list = new ArrayList<>();
        String sql = "SELECT * FROM payments WHERE bill_id = ? ORDER BY payment_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, billId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Payment(
                        rs.getInt("id"),
                        rs.getInt("bill_id"),
                        rs.getDouble("amount_paid"),
                        rs.getTimestamp("payment_date"),
                        rs.getString("payment_method"),
                        rs.getString("transaction_id")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving payments for bill ID " + billId, e);
        }
        return list;
    }

    /**
     * Executes the payment process as an ACID transaction.
     * Inserts the payment record and marks the bill as PAID.
     */
    public boolean processPayment(Payment payment) {
        String insertPaymentSql = "INSERT INTO payments (bill_id, amount_paid, payment_method, transaction_id) VALUES (?, ?, ?, ?)";
        String updateBillSql = "UPDATE bills SET status = 'PAID' WHERE id = ?";
        
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); // Begin Transaction

            // 1. Insert Payment
            try (PreparedStatement psPayment = conn.prepareStatement(insertPaymentSql)) {
                psPayment.setInt(1, payment.getBillId());
                psPayment.setDouble(2, payment.getAmountPaid());
                psPayment.setString(3, payment.getPaymentMethod());
                psPayment.setString(4, payment.getTransactionId());
                psPayment.executeUpdate();
            }

            // 2. Update Bill Status
            try (PreparedStatement psBill = conn.prepareStatement(updateBillSql)) {
                psBill.setInt(1, payment.getBillId());
                int rowsUpdated = psBill.executeUpdate();
                if (rowsUpdated == 0) {
                    throw new SQLException("Updating bill status failed, no rows affected.");
                }
            }

            conn.commit(); // Commit Transaction
            return true;

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback(); // Rollback on error
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw new DatabaseException("Failed to process payment transaction for bill ID " + payment.getBillId(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
