package com.hms.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.hms.model.Bill;
import com.hms.util.CustomExceptions.DatabaseException;

public class BillDAO {

    public List<Bill> getAll() {
        List<Bill> list = new ArrayList<>();
        String sql = "SELECT b.*, p.name AS patient_name, d.name AS doctor_name, a.appointment_date " +
                     "FROM bills b " +
                     "JOIN appointments a ON b.appointment_id = a.id " +
                     "JOIN patients p ON a.patient_id = p.id " +
                     "JOIN doctors d ON a.doctor_id = d.id " +
                     "ORDER BY b.billing_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToBill(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving billing list", e);
        }
        return list;
    }

    public Bill getById(int id) {
        String sql = "SELECT b.*, p.name AS patient_name, d.name AS doctor_name, a.appointment_date " +
                     "FROM bills b " +
                     "JOIN appointments a ON b.appointment_id = a.id " +
                     "JOIN patients p ON a.patient_id = p.id " +
                     "JOIN doctors d ON a.doctor_id = d.id " +
                     "WHERE b.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToBill(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving bill ID " + id, e);
        }
        return null;
    }

    public Bill getByAppointmentId(int appointmentId) {
        String sql = "SELECT b.*, p.name AS patient_name, d.name AS doctor_name, a.appointment_date " +
                     "FROM bills b " +
                     "JOIN appointments a ON b.appointment_id = a.id " +
                     "JOIN patients p ON a.patient_id = p.id " +
                     "JOIN doctors d ON a.doctor_id = d.id " +
                     "WHERE b.appointment_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, appointmentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToBill(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving bill for appointment ID " + appointmentId, e);
        }
        return null;
    }

    public List<Map<String, Object>> getRevenueSummaryReport() {
        List<Map<String, Object>> report = new ArrayList<>();
        // Fetch from revenue_summary_view
        String sql = "SELECT * FROM revenue_summary_view";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("billing_date", rs.getDate("billing_date"));
                row.put("total_bills_generated", rs.getInt("total_bills_generated"));
                row.put("total_revenue", rs.getDouble("total_revenue"));
                row.put("collected_revenue", rs.getDouble("collected_revenue"));
                row.put("outstanding_revenue", rs.getDouble("outstanding_revenue"));
                report.add(row);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving revenue summary from view", e);
        }
        return report;
    }

    public boolean updateOtherCharges(int billId, double otherCharges) {
        String sql = "UPDATE bills SET other_charges = ?, total_amount = consultation_fee + medicine_charges + ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, otherCharges);
            ps.setDouble(2, otherCharges);
            ps.setInt(3, billId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating other charges for bill ID " + billId, e);
        }
    }

    private Bill mapResultSetToBill(ResultSet rs) throws SQLException {
        Bill b = new Bill();
        b.setId(rs.getInt("id"));
        b.setAppointmentId(rs.getInt("appointment_id"));
        b.setConsultationFee(rs.getDouble("consultation_fee"));
        b.setMedicineCharges(rs.getDouble("medicine_charges"));
        b.setOtherCharges(rs.getDouble("other_charges"));
        b.setTotalAmount(rs.getDouble("total_amount"));
        b.setBillingDate(rs.getTimestamp("billing_date"));
        b.setStatus(rs.getString("status"));
        
        // Transient fields
        b.setPatientName(rs.getString("patient_name"));
        b.setDoctorName(rs.getString("doctor_name"));
        b.setAppointmentDate(rs.getTimestamp("appointment_date"));
        return b;
    }
}
