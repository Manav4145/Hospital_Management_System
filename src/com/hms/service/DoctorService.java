package com.hms.service;

import java.util.List;
import java.util.Map;
import com.hms.dao.DoctorDAO;
import com.hms.model.Doctor;
import com.hms.util.InputValidator;
import com.hms.util.CustomExceptions.ValidationException;

public class DoctorService {
    private final DoctorDAO doctorDAO = new DoctorDAO();

    public List<Doctor> getAllDoctors() {
        return doctorDAO.getAll();
    }

    public Doctor getDoctorById(int id) {
        return doctorDAO.getById(id);
    }

    public Doctor getDoctorByUserId(int userId) {
        return doctorDAO.getByUserId(userId);
    }

    public int createDoctor(Integer userId, Integer departmentId, String name, String specialization, String phone, String email, double fee) {
        validateDoctor(name, phone, email, fee);
        
        Doctor doc = new Doctor();
        doc.setUserId(userId);
        doc.setDepartmentId(departmentId);
        doc.setName(name);
        doc.setSpecialization(specialization);
        doc.setPhone(phone);
        doc.setEmail(email);
        doc.setConsultationFee(fee);

        return doctorDAO.create(doc);
    }

    public boolean updateDoctor(int id, Integer userId, Integer departmentId, String name, String specialization, String phone, String email, double fee) {
        validateDoctor(name, phone, email, fee);
        
        Doctor doc = new Doctor(id, userId, departmentId, name, specialization, phone, email, fee);
        return doctorDAO.update(doc);
    }

    public boolean deleteDoctor(int id) {
        return doctorDAO.delete(id);
    }

    public Map<String, Integer> getDoctorWorkloadReport() {
        return doctorDAO.getDoctorWorkloadReport();
    }

    private void validateDoctor(String name, String phone, String email, double fee) {
        if (!InputValidator.isNonEmpty(name)) {
            throw new ValidationException("Doctor name cannot be empty.");
        }
        if (!InputValidator.isValidPhone(phone)) {
            throw new ValidationException("Invalid phone number format.");
        }
        if (!InputValidator.isValidEmail(email)) {
            throw new ValidationException("Invalid email format.");
        }
        if (fee < 0) {
            throw new ValidationException("Consultation fee cannot be negative.");
        }
    }
}
