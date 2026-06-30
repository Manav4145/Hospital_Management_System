package com.hms.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Prescription {
    private int id;
    private int appointmentId;
    private int doctorId;
    private int patientId;
    private LocalDate prescriptionDate;
    private String diagnosis;
    private String instructions;

    // Transient UI helper fields
    private String patientName;
    private String doctorName;

    // A list containing the specific medicine details for this prescription
    private List<PrescriptionDetail> details = new ArrayList<>();

    public Prescription() {}

    public Prescription(int id, int appointmentId, int doctorId, int patientId, LocalDate prescriptionDate, String diagnosis, String instructions) {
        this.id = id;
        this.appointmentId = appointmentId;
        this.doctorId = doctorId;
        this.patientId = patientId;
        this.prescriptionDate = prescriptionDate;
        this.diagnosis = diagnosis;
        this.instructions = instructions;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getAppointmentId() { return appointmentId; }
    public void setAppointmentId(int appointmentId) { this.appointmentId = appointmentId; }

    public int getDoctorId() { return doctorId; }
    public void setDoctorId(int doctorId) { this.doctorId = doctorId; }

    public int getPatientId() { return patientId; }
    public void setPatientId(int patientId) { this.patientId = patientId; }

    public LocalDate getPrescriptionDate() { return prescriptionDate; }
    public void setPrescriptionDate(LocalDate prescriptionDate) { this.prescriptionDate = prescriptionDate; }

    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }

    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public List<PrescriptionDetail> getDetails() { return details; }
    public void setDetails(List<PrescriptionDetail> details) { this.details = details; }
    public void addDetail(PrescriptionDetail detail) { this.details.add(detail); }
}
