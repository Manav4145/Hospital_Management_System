package com.hms.model;

public class Doctor {
    private int id;
    private Integer userId; // Optional link to a user account
    private Integer departmentId;
    private String name;
    private String specialization;
    private String phone;
    private String email;
    private double consultationFee;
    private String departmentName; // Transient field for convenience

    public Doctor() {}

    public Doctor(int id, Integer userId, Integer departmentId, String name, String specialization, String phone, String email, double consultationFee) {
        this.id = id;
        this.userId = userId;
        this.departmentId = departmentId;
        this.name = name;
        this.specialization = specialization;
        this.phone = phone;
        this.email = email;
        this.consultationFee = consultationFee;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public Integer getDepartmentId() { return departmentId; }
    public void setDepartmentId(Integer departmentId) { this.departmentId = departmentId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public double getConsultationFee() { return consultationFee; }
    public void setConsultationFee(double consultationFee) { this.consultationFee = consultationFee; }

    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }

    @Override
    public String toString() {
        return name + " (" + (specialization != null ? specialization : "General") + ")";
    }
}
