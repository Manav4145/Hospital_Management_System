package com.hms.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.hms.model.Medicine;
import com.hms.util.CustomExceptions.DatabaseException;

public class MedicineDAO {

    public List<Medicine> getAll() {
        List<Medicine> list = new ArrayList<>();
        String sql = "SELECT * FROM medicines ORDER BY name ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToMedicine(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving medicines list", e);
        }
        return list;
    }

    public Medicine getById(int id) {
        String sql = "SELECT * FROM medicines WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToMedicine(rs);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error retrieving medicine ID " + id, e);
        }
        return null;
    }

    public int create(Medicine med) {
        String sql = "INSERT INTO medicines (name, description, unit_price, stock_quantity) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, med.getName());
            ps.setString(2, med.getDescription());
            ps.setDouble(3, med.getUnitPrice());
            ps.setInt(4, med.getStockQuantity());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error creating medicine " + med.getName(), e);
        }
        return -1;
    }

    public boolean update(Medicine med) {
        String sql = "UPDATE medicines SET name = ?, description = ?, unit_price = ?, stock_quantity = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, med.getName());
            ps.setString(2, med.getDescription());
            ps.setDouble(3, med.getUnitPrice());
            ps.setInt(4, med.getStockQuantity());
            ps.setInt(5, med.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating medicine ID " + med.getId(), e);
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM medicines WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error deleting medicine ID " + id, e);
        }
    }

    public boolean checkStockAvailable(int medicineId, int qtyNeeded) {
        String sql = "SELECT stock_quantity FROM medicines WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, medicineId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("stock_quantity") >= qtyNeeded;
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error checking stock availability for medicine ID " + medicineId, e);
        }
        return false;
    }

    private Medicine mapResultSetToMedicine(ResultSet rs) throws SQLException {
        return new Medicine(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("description"),
            rs.getDouble("unit_price"),
            rs.getInt("stock_quantity")
        );
    }
}
