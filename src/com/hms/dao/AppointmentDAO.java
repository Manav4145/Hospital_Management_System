package com.hms.dao;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import com.hms.model.Appointment;
import com.hms.util.CustomExceptions.DatabaseException;

public class AppointmentDAO {

    public List<Appointment> getAll() {
        List<Appointment> list = new ArrayList<>();
        String sql = "SELECT a.*, p.name AS patient_name, d.name AS doctor_name, dept.name AS department_name " +
                     "FROM appointments a " +
                     "JOIN patients p ON a.patient_id = p.id " +
                     "JOIN doctors d ON a.doctor_id = d.id " +
                     "LEFT JOIN departments dept ON d.department_id = dept.id " +
                     "ORDER BY a.appointment_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToAppointment(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving appointments", e);
        }
        return list;
    }

    public Appointment getById(int id) {
        String sql = "SELECT a.*, p.name AS patient_name, d.name AS doctor_name, dept.name AS department_name " +
                     "FROM appointments a " +
                     "JOIN patients p ON a.patient_id = p.id " +
                     "JOIN doctors d ON a.doctor_id = d.id " +
                     "LEFT JOIN departments dept ON d.department_id = dept.id " +
                     "WHERE a.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToAppointment(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving appointment ID " + id, e);
        }
        return null;
    }

    public List<Appointment> getActiveAppointments() {
        List<Appointment> list = new ArrayList<>();
        // Querying the active_appointments_view
        String sql = "SELECT * FROM active_appointments_view";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Appointment appt = new Appointment();
                appt.setId(rs.getInt("appointment_id"));
                Timestamp ts = rs.getTimestamp("appointment_date");
                appt.setAppointmentDate(ts != null ? ts.toLocalDateTime() : null);
                appt.setPatientName(rs.getString("patient_name"));
                appt.setDoctorName(rs.getString("doctor_name"));
                appt.setDepartmentName(rs.getString("department_name"));
                appt.setStatus(rs.getString("status"));
                list.add(appt);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving active appointments from view", e);
        }
        return list;
    }

    public List<Appointment> getByDoctorId(int doctorId) {
        List<Appointment> list = new ArrayList<>();
        String sql = "SELECT a.*, p.name AS patient_name, d.name AS doctor_name, dept.name AS department_name " +
                     "FROM appointments a " +
                     "JOIN patients p ON a.patient_id = p.id " +
                     "JOIN doctors d ON a.doctor_id = d.id " +
                     "LEFT JOIN departments dept ON d.department_id = dept.id " +
                     "WHERE a.doctor_id = ? " +
                     "ORDER BY a.appointment_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToAppointment(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving appointments for doctor ID " + doctorId, e);
        }
        return list;
    }

    public int create(Appointment appt) {
        String sql = "INSERT INTO appointments (patient_id, doctor_id, appointment_date, status, symptoms) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, appt.getPatientId());
            ps.setInt(2, appt.getDoctorId());
            ps.setTimestamp(3, Timestamp.valueOf(appt.getAppointmentDate()));
            ps.setString(4, appt.getStatus());
            ps.setString(5, appt.getSymptoms());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error booking appointment", e);
        }
        return -1;
    }

    public boolean update(Appointment appt) {
        String sql = "UPDATE appointments SET patient_id = ?, doctor_id = ?, appointment_date = ?, status = ?, symptoms = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, appt.getPatientId());
            ps.setInt(2, appt.getDoctorId());
            ps.setTimestamp(3, Timestamp.valueOf(appt.getAppointmentDate()));
            ps.setString(4, appt.getStatus());
            ps.setString(5, appt.getSymptoms());
            ps.setInt(6, appt.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating appointment ID " + appt.getId(), e);
        }
    }

    public boolean updateStatus(int appointmentId, String status) {
        String sql = "UPDATE appointments SET status = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, appointmentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating status for appointment ID " + appointmentId, e);
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM appointments WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error deleting appointment ID " + id, e);
        }
    }

    public boolean checkDoctorAvailability(int doctorId, LocalDateTime dateTime) {
        // Query to check if the doctor has an appointment scheduled within a 30 minute window
        String sql = "SELECT COUNT(*) FROM appointments " +
                     "WHERE doctor_id = ? " +
                     "AND status = 'SCHEDULED' " +
                     "AND ABS(TIMESTAMPDIFF(MINUTE, appointment_date, ?)) < 30";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            ps.setTimestamp(2, Timestamp.valueOf(dateTime));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) == 0; // True if count is 0 (available)
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error checking doctor availability", e);
        }
        return false;
    }

    private Appointment mapResultSetToAppointment(ResultSet rs) throws SQLException {
        Appointment a = new Appointment();
        a.setId(rs.getInt("id"));
        a.setPatientId(rs.getInt("patient_id"));
        a.setDoctorId(rs.getInt("doctor_id"));
        
        Timestamp ts = rs.getTimestamp("appointment_date");
        a.setAppointmentDate(ts != null ? ts.toLocalDateTime() : null);
        
        a.setStatus(rs.getString("status"));
        a.setSymptoms(rs.getString("symptoms"));
        a.setCreatedAt(rs.getTimestamp("created_at"));
        
        // Transient fields
        a.setPatientName(rs.getString("patient_name"));
        a.setDoctorName(rs.getString("doctor_name"));
        a.setDepartmentName(rs.getString("department_name"));
        
        return a;
    }
}
