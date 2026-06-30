package com.hms.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import com.hms.dao.PatientDAO;
import com.hms.model.Patient;
import com.hms.util.InputValidator;
import com.hms.util.CustomExceptions.ValidationException;

public class PatientService {
    private final PatientDAO patientDAO = new PatientDAO();

    public List<Patient> getAllPatients() {
        return patientDAO.getAll();
    }

    public Patient getPatientById(int id) {
        return patientDAO.getById(id);
    }

    public List<Patient> searchPatients(String query) {
        if (!InputValidator.isNonEmpty(query)) {
            return patientDAO.getAll();
        }
        return patientDAO.search(query.trim());
    }

    public int createPatient(String name, LocalDate dob, String gender, String phone, String email, String address, String history) {
        validatePatient(name, dob, gender, phone, email);

        Patient patient = new Patient();
        patient.setName(name);
        patient.setDateOfBirth(dob);
        patient.setGender(gender.toUpperCase());
        patient.setPhone(phone);
        patient.setEmail(email);
        patient.setAddress(address);
        patient.setMedicalHistory(history);

        return patientDAO.create(patient);
    }

    public boolean updatePatient(int id, String name, LocalDate dob, String gender, String phone, String email, String address, String history) {
        validatePatient(name, dob, gender, phone, email);

        Patient patient = new Patient(id, name, dob, gender.toUpperCase(), phone, email, address, history, null);
        return patientDAO.update(patient);
    }

    public boolean deletePatient(int id) {
        return patientDAO.delete(id);
    }

    public Map<String, List<Map<String, Object>>> getPatientMedicalHistory(int patientId) {
        return patientDAO.getPatientMedicalHistoryReport(patientId);
    }

    private void validatePatient(String name, LocalDate dob, String gender, String phone, String email) {
        if (!InputValidator.isNonEmpty(name)) {
            throw new ValidationException("Patient name cannot be empty.");
        }
        if (dob == null || dob.isAfter(LocalDate.now())) {
            throw new ValidationException("Date of birth is invalid or cannot be in the future.");
        }
        if (!InputValidator.isNonEmpty(gender) || 
            (!gender.equalsIgnoreCase("MALE") && !gender.equalsIgnoreCase("FEMALE") && !gender.equalsIgnoreCase("OTHER"))) {
            throw new ValidationException("Gender must be MALE, FEMALE, or OTHER.");
        }
        if (!InputValidator.isValidPhone(phone)) {
            throw new ValidationException("Invalid phone number format.");
        }
        if (!InputValidator.isValidEmail(email)) {
            throw new ValidationException("Invalid email format.");
        }
    }
}
