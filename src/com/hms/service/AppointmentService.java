package com.hms.service;

import java.time.LocalDateTime;
import java.util.List;
import com.hms.dao.AppointmentDAO;
import com.hms.model.Appointment;
import com.hms.util.CustomExceptions.ValidationException;

public class AppointmentService {
    private final AppointmentDAO appointmentDAO = new AppointmentDAO();

    public List<Appointment> getAllAppointments() {
        return appointmentDAO.getAll();
    }

    public Appointment getAppointmentById(int id) {
        return appointmentDAO.getById(id);
    }

    public List<Appointment> getActiveAppointments() {
        return appointmentDAO.getActiveAppointments();
    }

    public List<Appointment> getAppointmentsByDoctor(int doctorId) {
        return appointmentDAO.getByDoctorId(doctorId);
    }

    public int bookAppointment(int patientId, int doctorId, LocalDateTime dateTime, String symptoms) {
        if (dateTime == null || dateTime.isBefore(LocalDateTime.now())) {
            throw new ValidationException("Appointment date/time must be in the future.");
        }

        // Business Logic: Check Doctor Availability (concurrency safety)
        boolean available = appointmentDAO.checkDoctorAvailability(doctorId, dateTime);
        if (!available) {
            throw new ValidationException("The doctor is not available at the selected date and time. (Has another appointment scheduled within 30 minutes).");
        }

        Appointment appt = new Appointment();
        appt.setPatientId(patientId);
        appt.setDoctorId(doctorId);
        appt.setAppointmentDate(dateTime);
        appt.setStatus("SCHEDULED");
        appt.setSymptoms(symptoms);

        return appointmentDAO.create(appt);
    }

    public boolean completeAppointment(int appointmentId) {
        // This status update triggers the after_appointment_completed trigger in MySQL to automatically generate the bill.
        return appointmentDAO.updateStatus(appointmentId, "COMPLETED");
    }

    public boolean cancelAppointment(int appointmentId) {
        return appointmentDAO.updateStatus(appointmentId, "CANCELLED");
    }

    public boolean deleteAppointment(int id) {
        return appointmentDAO.delete(id);
    }
}
