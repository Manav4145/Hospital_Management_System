package com.hms.dao;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.hms.model.Patient;
import com.hms.util.CustomExceptions.DatabaseException;

public class PatientDAO {

    public List<Patient> getAll() {
        List<Patient> list = new ArrayList<>();
        String sql = "SELECT * FROM patients ORDER BY name ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToPatient(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving patients", e);
        }
        return list;
    }

    public Patient getById(int id) {
        String sql = "SELECT * FROM patients WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToPatient(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving patient ID " + id, e);
        }
        return null;
    }

    public int create(Patient patient) {
        String sql = "INSERT INTO patients (name, date_of_birth, gender, phone, email, address, medical_history) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, patient.getName());
            ps.setDate(2, Date.valueOf(patient.getDateOfBirth()));
            ps.setString(3, patient.getGender());
            ps.setString(4, patient.getPhone());
            ps.setString(5, patient.getEmail());
            ps.setString(6, patient.getAddress());
            ps.setString(7, patient.getMedicalHistory());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error creating patient " + patient.getName(), e);
        }
        return -1;
    }

    public boolean update(Patient patient) {
        String sql = "UPDATE patients SET name = ?, date_of_birth = ?, gender = ?, phone = ?, email = ?, address = ?, medical_history = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, patient.getName());
            ps.setDate(2, Date.valueOf(patient.getDateOfBirth()));
            ps.setString(3, patient.getGender());
            ps.setString(4, patient.getPhone());
            ps.setString(5, patient.getEmail());
            ps.setString(6, patient.getAddress());
            ps.setString(7, patient.getMedicalHistory());
            ps.setInt(8, patient.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating patient ID " + patient.getId(), e);
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM patients WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error deleting patient ID " + id, e);
        }
    }

    public List<Patient> search(String query) {
        List<Patient> list = new ArrayList<>();
        String sql = "SELECT * FROM patients WHERE name LIKE ? OR phone LIKE ? OR email LIKE ? ORDER BY name ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String searchPattern = "%" + query + "%";
            ps.setString(1, searchPattern);
            ps.setString(2, searchPattern);
            ps.setString(3, searchPattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToPatient(rs));
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error searching patients with query: " + query, e);
        }
        return list;
    }

    /**
     * Executes the stored procedure get_patient_medical_history and returns a Map containing all history records.
     */
    public Map<String, List<Map<String, Object>>> getPatientMedicalHistoryReport(int patientId) {
        Map<String, List<Map<String, Object>>> historyReport = new HashMap<>();
        String sql = "{call get_patient_medical_history(?)}";
        
        try (Connection conn = DBConnection.getConnection();
             CallableStatement cs = conn.prepareCall(sql)) {
            
            cs.setInt(1, patientId);
            boolean hasResults = cs.execute();
            int resultSetIndex = 1;
            
            while (hasResults) {
                try (ResultSet rs = cs.getResultSet()) {
                    ResultSetMetaData md = rs.getMetaData();
                    int columns = md.getColumnCount();
                    List<Map<String, Object>> rows = new ArrayList<>();
                    
                    while (rs.next()) {
                        Map<String, Object> row = new HashMap<>();
                        for (int i = 1; i <= columns; i++) {
                            row.put(md.getColumnLabel(i), rs.getObject(i));
                        }
                        rows.add(row);
                    }
                    
                    // Map result sets to meaningful keys
                    switch (resultSetIndex) {
                        case 1 -> historyReport.put("patient", rows);
                        case 2 -> historyReport.put("appointments", rows);
                        case 3 -> historyReport.put("prescriptions", rows);
                        case 4 -> historyReport.put("medicines", rows);
                        case 5 -> historyReport.put("billing", rows);
                    }
                }
                resultSetIndex++;
                hasResults = cs.getMoreResults();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving medical history for patient ID " + patientId, e);
        }
        return historyReport;
    }

    private Patient mapResultSetToPatient(ResultSet rs) throws SQLException {
        Patient p = new Patient();
        p.setId(rs.getInt("id"));
        p.setName(rs.getString("name"));
        Date dob = rs.getDate("date_of_birth");
        p.setDateOfBirth(dob != null ? dob.toLocalDate() : null);
        p.setGender(rs.getString("gender"));
        p.setPhone(rs.getString("phone"));
        p.setEmail(rs.getString("email"));
        p.setAddress(rs.getString("address"));
        p.setMedicalHistory(rs.getString("medical_history"));
        p.setCreatedAt(rs.getTimestamp("created_at"));
        return p;
    }
}
