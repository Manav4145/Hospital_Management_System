package com.hms.service;

import com.hms.dao.PrescriptionDAO;
import com.hms.dao.MedicineDAO;
import com.hms.model.Prescription;
import com.hms.model.PrescriptionDetail;
import com.hms.model.Medicine;
import com.hms.util.CustomExceptions.ValidationException;
import com.hms.util.CustomExceptions.StockException;

public class PrescriptionService {
    private final PrescriptionDAO prescriptionDAO = new PrescriptionDAO();
    private final MedicineDAO medicineDAO = new MedicineDAO();

    public Prescription getPrescriptionByAppointment(int appointmentId) {
        return prescriptionDAO.getByAppointmentId(appointmentId);
    }

    /**
     * Writes a prescription, ensuring that medicine stocks are sufficient.
     */
    public int writePrescription(Prescription pr) {
        if (pr.getDetails() == null || pr.getDetails().isEmpty()) {
            throw new ValidationException("Prescription must contain at least one medicine.");
        }
        if (pr.getDiagnosis() == null || pr.getDiagnosis().trim().isEmpty()) {
            throw new ValidationException("Diagnosis is required.");
        }

        // 1. Validate Stock levels for all prescribed medicines
        for (PrescriptionDetail detail : pr.getDetails()) {
            Medicine med = medicineDAO.getById(detail.getMedicineId());
            if (med == null) {
                throw new ValidationException("Prescribed medicine not found.");
            }
            if (med.getStockQuantity() < detail.getQuantity()) {
                throw new StockException("Insufficient stock for medicine: " + med.getName() + 
                                         ". Available: " + med.getStockQuantity() + 
                                         ", Prescribed: " + detail.getQuantity());
            }
        }

        // 2. Perform database transaction to save prescription headers and details
        return prescriptionDAO.savePrescriptionWithDetails(pr);
    }
}
