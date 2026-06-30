package com.hms.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.hms.model.Doctor;
import com.hms.util.CustomExceptions.DatabaseException;

public class DoctorDAO {

    public List<Doctor> getAll() {
        List<Doctor> list = new ArrayList<>();
        String sql = "SELECT d.*, dept.name AS department_name FROM doctors d " +
                     "LEFT JOIN departments dept ON d.department_id = dept.id " +
                     "ORDER BY d.name ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Doctor doc = mapResultSetToDoctor(rs);
                doc.setDepartmentName(rs.getString("department_name"));
                list.add(doc);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving doctors list", e);
        }
        return list;
    }

    public Doctor getById(int id) {
        String sql = "SELECT d.*, dept.name AS department_name FROM doctors d " +
                     "LEFT JOIN departments dept ON d.department_id = dept.id " +
                     "WHERE d.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Doctor doc = mapResultSetToDoctor(rs);
                    doc.setDepartmentName(rs.getString("department_name"));
                    return doc;
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving doctor ID " + id, e);
        }
        return null;
    }

    public Doctor getByUserId(int userId) {
        String sql = "SELECT d.*, dept.name AS department_name FROM doctors d " +
                     "LEFT JOIN departments dept ON d.department_id = dept.id " +
                     "WHERE d.user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Doctor doc = mapResultSetToDoctor(rs);
                    doc.setDepartmentName(rs.getString("department_name"));
                    return doc;
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving doctor for user ID " + userId, e);
        }
        return null;
    }

    public int create(Doctor doc) {
        String sql = "INSERT INTO doctors (user_id, department_id, name, specialization, phone, email, consultation_fee) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (doc.getUserId() != null) ps.setInt(1, doc.getUserId());
            else ps.setNull(1, Types.INTEGER);
            
            if (doc.getDepartmentId() != null) ps.setInt(2, doc.getDepartmentId());
            else ps.setNull(2, Types.INTEGER);

            ps.setString(3, doc.getName());
            ps.setString(4, doc.getSpecialization());
            ps.setString(5, doc.getPhone());
            ps.setString(6, doc.getEmail());
            ps.setDouble(7, doc.getConsultationFee());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error creating doctor record " + doc.getName(), e);
        }
        return -1;
    }

    public boolean update(Doctor doc) {
        String sql = "UPDATE doctors SET user_id = ?, department_id = ?, name = ?, specialization = ?, " +
                     "phone = ?, email = ?, consultation_fee = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (doc.getUserId() != null) ps.setInt(1, doc.getUserId());
            else ps.setNull(1, Types.INTEGER);
            
            if (doc.getDepartmentId() != null) ps.setInt(2, doc.getDepartmentId());
            else ps.setNull(2, Types.INTEGER);

            ps.setString(3, doc.getName());
            ps.setString(4, doc.getSpecialization());
            ps.setString(5, doc.getPhone());
            ps.setString(6, doc.getEmail());
            ps.setDouble(7, doc.getConsultationFee());
            ps.setInt(8, doc.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating doctor ID " + doc.getId(), e);
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM doctors WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error deleting doctor ID " + id, e);
        }
    }

    public Map<String, Integer> getDoctorWorkloadReport() {
        Map<String, Integer> report = new HashMap<>();
        String sql = "SELECT d.name, COUNT(a.id) AS appointment_count " +
                     "FROM doctors d " +
                     "LEFT JOIN appointments a ON d.id = a.doctor_id " +
                     "GROUP BY d.id, d.name " +
                     "ORDER BY appointment_count DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                report.put(rs.getString("name"), rs.getInt("appointment_count"));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error generating doctor workload report", e);
        }
        return report;
    }

    private Doctor mapResultSetToDoctor(ResultSet rs) throws SQLException {
        Doctor doc = new Doctor();
        doc.setId(rs.getInt("id"));
        int uId = rs.getInt("user_id");
        doc.setUserId(rs.wasNull() ? null : uId);
        int deptId = rs.getInt("department_id");
        doc.setDepartmentId(rs.wasNull() ? null : deptId);
        doc.setName(rs.getString("name"));
        doc.setSpecialization(rs.getString("specialization"));
        doc.setPhone(rs.getString("phone"));
        doc.setEmail(rs.getString("email"));
        doc.setConsultationFee(rs.getDouble("consultation_fee"));
        return doc;
    }
}
