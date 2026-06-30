package com.hms.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.hms.model.Prescription;
import com.hms.model.PrescriptionDetail;
import com.hms.util.CustomExceptions.DatabaseException;

public class PrescriptionDAO {

    public Prescription getByAppointmentId(int appointmentId) {
        String sql = "SELECT pr.*, p.name AS patient_name, d.name AS doctor_name " +
                     "FROM prescriptions pr " +
                     "JOIN patients p ON pr.patient_id = p.id " +
                     "JOIN doctors d ON pr.doctor_id = d.id " +
                     "WHERE pr.appointment_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, appointmentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Prescription pr = mapResultSetToPrescription(rs);
                    pr.setDetails(getDetails(pr.getId()));
                    return pr;
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving prescription for appointment ID " + appointmentId, e);
        }
        return null;
    }

    public List<PrescriptionDetail> getDetails(int prescriptionId) {
        List<PrescriptionDetail> list = new ArrayList<>();
        String sql = "SELECT pd.*, m.name AS medicine_name " +
                     "FROM prescription_details pd " +
                     "JOIN medicines m ON pd.medicine_id = m.id " +
                     "WHERE pd.prescription_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, prescriptionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PrescriptionDetail detail = new PrescriptionDetail(
                        rs.getInt("prescription_id"),
                        rs.getInt("medicine_id"),
                        rs.getString("dosage"),
                        rs.getString("frequency"),
                        rs.getString("duration"),
                        rs.getInt("quantity")
                    );
                    detail.setMedicineName(rs.getString("medicine_name"));
                    list.add(detail);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving details for prescription ID " + prescriptionId, e);
        }
        return list;
    }

    /**
     * Saves a prescription and all of its details as an atomic transaction (ACID).
     */
    public int savePrescriptionWithDetails(Prescription pr) {
        String insertPrescriptionSql = "INSERT INTO prescriptions (appointment_id, doctor_id, patient_id, prescription_date, diagnosis, instructions) VALUES (?, ?, ?, ?, ?, ?)";
        String insertDetailSql = "INSERT INTO prescription_details (prescription_id, medicine_id, dosage, frequency, duration, quantity) VALUES (?, ?, ?, ?, ?, ?)";
        
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); // Begin Transaction

            int prescriptionId = -1;
            // 1. Insert Prescription
            try (PreparedStatement ps = conn.prepareStatement(insertPrescriptionSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, pr.getAppointmentId());
                ps.setInt(2, pr.getDoctorId());
                ps.setInt(3, pr.getPatientId());
                ps.setDate(4, Date.valueOf(pr.getPrescriptionDate()));
                ps.setString(5, pr.getDiagnosis());
                ps.setString(6, pr.getInstructions());
                ps.executeUpdate();
                
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        prescriptionId = rs.getInt(1);
                    }
                }
            }

            if (prescriptionId == -1) {
                throw new SQLException("Prescription ID generation failed.");
            }

            // 2. Insert Prescription Details
            try (PreparedStatement psDetail = conn.prepareStatement(insertDetailSql)) {
                for (PrescriptionDetail detail : pr.getDetails()) {
                    psDetail.setInt(1, prescriptionId);
                    psDetail.setInt(2, detail.getMedicineId());
                    psDetail.setString(3, detail.getDosage());
                    psDetail.setString(4, detail.getFrequency());
                    psDetail.setString(5, detail.getDuration());
                    psDetail.setInt(6, detail.getQuantity());
                    psDetail.addBatch();
                }
                psDetail.executeBatch();
            }

            conn.commit(); // Commit Transaction
            return prescriptionId;

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback(); // Rollback Transaction on error
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw new DatabaseException("Failed to save prescription and details transaction", e);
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

    private Prescription mapResultSetToPrescription(ResultSet rs) throws SQLException {
        Prescription pr = new Prescription();
        pr.setId(rs.getInt("id"));
        pr.setAppointmentId(rs.getInt("appointment_id"));
        pr.setDoctorId(rs.getInt("doctor_id"));
        pr.setPatientId(rs.getInt("patient_id"));
        Date d = rs.getDate("prescription_date");
        pr.setPrescriptionDate(d != null ? d.toLocalDate() : null);
        pr.setDiagnosis(rs.getString("diagnosis"));
        pr.setInstructions(rs.getString("instructions"));
        
        // Transient fields
        pr.setPatientName(rs.getString("patient_name"));
        pr.setDoctorName(rs.getString("doctor_name"));
        return pr;
    }
}
