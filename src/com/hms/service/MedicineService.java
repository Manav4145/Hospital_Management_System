package com.hms.service;

import java.util.List;
import com.hms.dao.MedicineDAO;
import com.hms.model.Medicine;
import com.hms.util.InputValidator;
import com.hms.util.CustomExceptions.ValidationException;

public class MedicineService {
    private final MedicineDAO medicineDAO = new MedicineDAO();

    public List<Medicine> getAllMedicines() {
        return medicineDAO.getAll();
    }

    public Medicine getMedicineById(int id) {
        return medicineDAO.getById(id);
    }

    public int createMedicine(String name, String description, double price, int stock) {
        validateMedicine(name, price, stock);
        Medicine med = new Medicine(0, name, description, price, stock);
        return medicineDAO.create(med);
    }

    public boolean updateMedicine(int id, String name, String description, double price, int stock) {
        validateMedicine(name, price, stock);
        Medicine med = new Medicine(id, name, description, price, stock);
        return medicineDAO.update(med);
    }

    public boolean deleteMedicine(int id) {
        return medicineDAO.delete(id);
    }

    private void validateMedicine(String name, double price, int stock) {
        if (!InputValidator.isNonEmpty(name)) {
            throw new ValidationException("Medicine name cannot be empty.");
        }
        if (price < 0) {
            throw new ValidationException("Medicine unit price cannot be negative.");
        }
        if (stock < 0) {
            throw new ValidationException("Stock quantity cannot be negative.");
        }
    }
}
