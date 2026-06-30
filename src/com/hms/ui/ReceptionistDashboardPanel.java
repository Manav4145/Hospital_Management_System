package com.hms.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import com.hms.model.Patient;
import com.hms.model.Doctor;
import com.hms.model.Appointment;
import com.hms.model.Bill;
import com.hms.service.PatientService;
import com.hms.service.DoctorService;
import com.hms.service.AppointmentService;
import com.hms.service.BillingService;
import com.hms.ui.components.CustomTable;
import com.hms.util.CustomExceptions.ValidationException;

public class ReceptionistDashboardPanel extends JPanel {
    private final PatientService patientService = new PatientService();
    private final DoctorService doctorService = new DoctorService();
    private final AppointmentService appointmentService = new AppointmentService();
    private final BillingService billingService = new BillingService();

    private JTabbedPane tabbedPane;

    // Patients Tab
    private CustomTable tblPatients;
    private DefaultTableModel patientModel;
    private JTextField txtSearchPatient;

    // Appointments Tab
    private CustomTable tblAppointments;
    private DefaultTableModel appointmentModel;

    // Billing Tab
    private CustomTable tblBills;
    private DefaultTableModel billModel;

    public ReceptionistDashboardPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(248, 250, 252));
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));

        tabbedPane.addTab("Patients Registry", createPatientsPanel());
        tabbedPane.addTab("Appointments Scheduling", createAppointmentsPanel());
        tabbedPane.addTab("Billings & Payments", createBillingPanel());

        add(tabbedPane, BorderLayout.CENTER);
    }

    // 1. PATIENTS REGISTRY TAB
    private JPanel createPatientsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setOpaque(false);

        // Search Bar
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        searchPanel.setOpaque(false);
        searchPanel.add(new JLabel("Search Patient (Name/Phone/Email):"));
        txtSearchPatient = new JTextField(20);
        JButton btnSearch = new JButton("Search");
        btnSearch.setBackground(new Color(59, 130, 246));
        btnSearch.setForeground(Color.WHITE);
        btnSearch.addActionListener(e -> searchPatients());
        
        JButton btnClear = new JButton("Clear");
        btnClear.addActionListener(e -> {
            txtSearchPatient.setText("");
            loadPatientsData();
        });

        searchPanel.add(txtSearchPatient);
        searchPanel.add(btnSearch);
        searchPanel.add(btnClear);

        panel.add(searchPanel, BorderLayout.NORTH);

        patientModel = new DefaultTableModel(new String[]{"ID", "Name", "Date of Birth", "Gender", "Phone", "Email", "Address"}, 0);
        tblPatients = new CustomTable(patientModel);
        panel.add(new JScrollPane(tblPatients), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        btnPanel.setOpaque(false);

        JButton btnAdd = new JButton("Register Patient");
        btnAdd.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnAdd.setBackground(new Color(16, 185, 129));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.addActionListener(this::handleRegisterPatient);

        JButton btnEdit = new JButton("Edit Details");
        btnEdit.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnEdit.addActionListener(this::handleEditPatient);

        JButton btnDelete = new JButton("Deregister Patient");
        btnDelete.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnDelete.setBackground(new Color(239, 68, 68));
        btnDelete.setForeground(Color.WHITE);
        btnDelete.addActionListener(this::handleDeletePatient);

        btnPanel.add(btnAdd);
        btnPanel.add(btnEdit);
        btnPanel.add(btnDelete);

        panel.add(btnPanel, BorderLayout.SOUTH);

        loadPatientsData();
        return panel;
    }

    private void loadPatientsData() {
        patientModel.setRowCount(0);
        List<Patient> list = patientService.getAllPatients();
        for (Patient p : list) {
            patientModel.addRow(new Object[]{p.getId(), p.getName(), p.getDateOfBirth(), p.getGender(), p.getPhone(), p.getEmail(), p.getAddress()});
        }
    }

    private void searchPatients() {
        patientModel.setRowCount(0);
        List<Patient> list = patientService.searchPatients(txtSearchPatient.getText());
        for (Patient p : list) {
            patientModel.addRow(new Object[]{p.getId(), p.getName(), p.getDateOfBirth(), p.getGender(), p.getPhone(), p.getEmail(), p.getAddress()});
        }
    }

    private void handleRegisterPatient(ActionEvent e) {
        JTextField txtName = new JTextField();
        JTextField txtDob = new JTextField("yyyy-MM-dd");
        JComboBox<String> cbGender = new JComboBox<>(new String[]{"MALE", "FEMALE", "OTHER"});
        JTextField txtPhone = new JTextField();
        JTextField txtEmail = new JTextField();
        JTextField txtAddr = new JTextField();
        JTextArea txtHist = new JTextArea(3, 20);

        Object[] fields = {
            "Patient Full Name:", txtName,
            "Date of Birth (yyyy-MM-dd):", txtDob,
            "Gender:", cbGender,
            "Phone Number:", txtPhone,
            "Email Address:", txtEmail,
            "Residential Address:", txtAddr,
            "Medical History / Allergies:", new JScrollPane(txtHist)
        };

        int option = JOptionPane.showConfirmDialog(this, fields, "Register New Patient", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                String n = txtName.getText().trim();
                LocalDate dob = LocalDate.parse(txtDob.getText().trim(), DateTimeFormatter.ISO_LOCAL_DATE);
                String g = (String) cbGender.getSelectedItem();
                String p = txtPhone.getText().trim();
                String em = txtEmail.getText().trim();
                String ad = txtAddr.getText().trim();
                String h = txtHist.getText().trim();

                patientService.createPatient(n, dob, g, p, em, ad, h);
                JOptionPane.showMessageDialog(this, "Patient profile registered!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadPatientsData();
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Invalid Date of Birth format. Please use yyyy-MM-dd.", "Error", JOptionPane.WARNING_MESSAGE);
            } catch (ValidationException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void handleEditPatient(ActionEvent e) {
        int selectedRow = tblPatients.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a patient to edit.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int patientId = (Integer) tblPatients.getValueAt(selectedRow, 0);
        Patient patient = patientService.getPatientById(patientId);

        JTextField txtName = new JTextField(patient.getName());
        JTextField txtDob = new JTextField(patient.getDateOfBirth().toString());
        JComboBox<String> cbGender = new JComboBox<>(new String[]{"MALE", "FEMALE", "OTHER"});
        cbGender.setSelectedItem(patient.getGender());
        JTextField txtPhone = new JTextField(patient.getPhone());
        JTextField txtEmail = new JTextField(patient.getEmail());
        JTextField txtAddr = new JTextField(patient.getAddress());
        JTextArea txtHist = new JTextArea(patient.getMedicalHistory(), 3, 20);

        Object[] fields = {
            "Patient Full Name:", txtName,
            "Date of Birth (yyyy-MM-dd):", txtDob,
            "Gender:", cbGender,
            "Phone Number:", txtPhone,
            "Email Address:", txtEmail,
            "Residential Address:", txtAddr,
            "Medical History / Allergies:", new JScrollPane(txtHist)
        };

        int option = JOptionPane.showConfirmDialog(this, fields, "Edit Patient Details", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                String n = txtName.getText().trim();
                LocalDate dob = LocalDate.parse(txtDob.getText().trim(), DateTimeFormatter.ISO_LOCAL_DATE);
                String g = (String) cbGender.getSelectedItem();
                String p = txtPhone.getText().trim();
                String em = txtEmail.getText().trim();
                String ad = txtAddr.getText().trim();
                String h = txtHist.getText().trim();

                patientService.updatePatient(patientId, n, dob, g, p, em, ad, h);
                JOptionPane.showMessageDialog(this, "Patient details updated!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadPatientsData();
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Invalid Date of Birth format. Please use yyyy-MM-dd.", "Error", JOptionPane.WARNING_MESSAGE);
            } catch (ValidationException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void handleDeletePatient(ActionEvent e) {
        int selectedRow = tblPatients.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a patient to deregister.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int patientId = (Integer) tblPatients.getValueAt(selectedRow, 0);
        String name = (String) tblPatients.getValueAt(selectedRow, 1);

        int choice = JOptionPane.showConfirmDialog(this, "Are you sure you want to deregister patient '" + name + "'?", "Confirm Deregistration", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            patientService.deletePatient(patientId);
            loadPatientsData();
        }
    }

    // 2. APPOINTMENTS TAB
    private JPanel createAppointmentsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setOpaque(false);

        appointmentModel = new DefaultTableModel(new String[]{"Appt ID", "Patient Name", "Doctor Name", "Specialization", "Date & Time", "Status", "Symptoms"}, 0);
        tblAppointments = new CustomTable(appointmentModel);
        panel.add(new JScrollPane(tblAppointments), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        btnPanel.setOpaque(false);

        JButton btnBook = new JButton("Book Appointment");
        btnBook.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnBook.setBackground(new Color(59, 130, 246));
        btnBook.setForeground(Color.WHITE);
        btnBook.addActionListener(this::handleBookAppointment);

        JButton btnCancel = new JButton("Cancel Appointment");
        btnCancel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnCancel.setBackground(new Color(239, 68, 68));
        btnCancel.setForeground(Color.WHITE);
        btnCancel.addActionListener(this::handleCancelAppointment);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRefresh.addActionListener(e -> loadAppointmentsData());

        btnPanel.add(btnBook);
        btnPanel.add(btnCancel);
        btnPanel.add(btnRefresh);

        panel.add(btnPanel, BorderLayout.SOUTH);

        loadAppointmentsData();
        return panel;
    }

    private void loadAppointmentsData() {
        appointmentModel.setRowCount(0);
        List<Appointment> list = appointmentService.getAllAppointments();
        for (Appointment a : list) {
            appointmentModel.addRow(new Object[]{
                a.getId(), a.getPatientName(), a.getDoctorName(), a.getDepartmentName(),
                a.getAppointmentDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")), 
                a.getStatus(), a.getSymptoms()
            });
        }
    }

    private void handleBookAppointment(ActionEvent e) {
        List<Patient> patients = patientService.getAllPatients();
        JComboBox<Patient> cbPatient = new JComboBox<>(patients.toArray(new Patient[0]));

        List<Doctor> doctors = doctorService.getAllDoctors();
        JComboBox<Doctor> cbDoctor = new JComboBox<>(doctors.toArray(new Doctor[0]));

        JTextField txtDateTime = new JTextField(LocalDateTime.now().plusDays(1).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        JTextField txtSymptoms = new JTextField();

        Object[] fields = {
            "Select Patient:", cbPatient,
            "Select Doctor:", cbDoctor,
            "Date & Time (yyyy-MM-dd HH:mm):", txtDateTime,
            "Patient Symptoms:", txtSymptoms
        };

        int option = JOptionPane.showConfirmDialog(this, fields, "Schedule Appointment Slot", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                Patient patient = (Patient) cbPatient.getSelectedItem();
                Doctor doctor = (Doctor) cbDoctor.getSelectedItem();
                
                if (patient == null || doctor == null) {
                    JOptionPane.showMessageDialog(this, "Please select both a patient and a doctor.", "Warning", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                LocalDateTime dt = LocalDateTime.parse(txtDateTime.getText().trim(), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
                String symptoms = txtSymptoms.getText().trim();

                appointmentService.bookAppointment(patient.getId(), doctor.getId(), dt, symptoms);
                JOptionPane.showMessageDialog(this, "Appointment scheduled successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadAppointmentsData();
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Invalid Date & Time format. Please use: yyyy-MM-dd HH:mm", "Error", JOptionPane.WARNING_MESSAGE);
            } catch (ValidationException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Scheduling Conflict", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void handleCancelAppointment(ActionEvent e) {
        int selectedRow = tblAppointments.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an appointment to cancel.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int apptId = (Integer) tblAppointments.getValueAt(selectedRow, 0);
        String status = (String) tblAppointments.getValueAt(selectedRow, 5);

        if (!"SCHEDULED".equals(status)) {
            JOptionPane.showMessageDialog(this, "Only scheduled appointments can be cancelled.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this, "Are you sure you want to cancel appointment #" + apptId + "?", "Confirm Cancellation", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            appointmentService.cancelAppointment(apptId);
            loadAppointmentsData();
        }
    }

    // 3. BILLING & PAYMENTS TAB
    private JPanel createBillingPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setOpaque(false);

        billModel = new DefaultTableModel(new String[]{
            "Bill ID", "Patient Name", "Doctor Fee ($)", "Med Charges ($)", "Other Charges ($)", "Total Sum ($)", "Bill Date", "Status"
        }, 0);
        tblBills = new CustomTable(billModel);
        panel.add(new JScrollPane(tblBills), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        btnPanel.setOpaque(false);

        JButton btnCharges = new JButton("Add Other Charges");
        btnCharges.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnCharges.addActionListener(this::handleAddOtherCharges);

        JButton btnPay = new JButton("Record Payment");
        btnPay.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnPay.setBackground(new Color(16, 185, 129));
        btnPay.setForeground(Color.WHITE);
        btnPay.addActionListener(this::handleRecordPayment);

        JButton btnReceipt = new JButton("Print Invoice Receipt");
        btnReceipt.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnReceipt.setBackground(new Color(59, 130, 246));
        btnReceipt.setForeground(Color.WHITE);
        btnReceipt.addActionListener(this::handlePrintReceipt);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRefresh.addActionListener(e -> loadBillingData());

        btnPanel.add(btnCharges);
        btnPanel.add(btnPay);
        btnPanel.add(btnReceipt);
        btnPanel.add(btnRefresh);

        panel.add(btnPanel, BorderLayout.SOUTH);

        loadBillingData();
        return panel;
    }

    private void loadBillingData() {
        billModel.setRowCount(0);
        List<Bill> list = billingService.getAllBills();
        for (Bill b : list) {
            billModel.addRow(new Object[]{
                b.getId(), b.getPatientName(), b.getConsultationFee(), b.getMedicineCharges(),
                b.getOtherCharges(), b.getTotalAmount(), 
                b.getBillingDate().toLocalDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")), 
                b.getStatus()
            });
        }
    }

    private void handleAddOtherCharges(ActionEvent e) {
        int selectedRow = tblBills.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a bill.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String status = (String) tblBills.getValueAt(selectedRow, 7);
        if ("PAID".equals(status)) {
            JOptionPane.showMessageDialog(this, "Cannot add charges to a paid bill.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int billId = (Integer) tblBills.getValueAt(selectedRow, 0);

        String input = JOptionPane.showInputDialog(this, "Enter other service charges (e.g. ward, lab checks, scan):");
        if (input != null && !input.trim().isEmpty()) {
            try {
                double charges = Double.parseDouble(input.trim());
                billingService.updateOtherCharges(billId, charges);
                JOptionPane.showMessageDialog(this, "Bill updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadBillingData();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid amount.", "Formatting Error", JOptionPane.WARNING_MESSAGE);
            } catch (ValidationException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void handleRecordPayment(ActionEvent e) {
        int selectedRow = tblBills.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a bill to process.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String status = (String) tblBills.getValueAt(selectedRow, 7);
        if ("PAID".equals(status)) {
            JOptionPane.showMessageDialog(this, "This bill has already been paid.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int billId = (Integer) tblBills.getValueAt(selectedRow, 0);
        double totalAmt = (Double) tblBills.getValueAt(selectedRow, 5);

        JComboBox<String> cbMethod = new JComboBox<>(new String[]{"CASH", "CARD", "UPI", "INSURANCE"});
        Object[] fields = {
            "Total Bill Amount Outstanding: $" + String.format("%.2f", totalAmt),
            "Select Payment Method:", cbMethod
        };

        int option = JOptionPane.showConfirmDialog(this, fields, "Record Payment Transaction", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String method = (String) cbMethod.getSelectedItem();
            try {
                // Record payment as atomic transaction
                billingService.payBill(billId, method);
                JOptionPane.showMessageDialog(this, "Payment recorded successfully. Bill marked PAID.", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadBillingData();
            } catch (ValidationException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error Processing Payment", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handlePrintReceipt(ActionEvent e) {
        int selectedRow = tblBills.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a bill to generate invoice.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int billId = (Integer) tblBills.getValueAt(selectedRow, 0);
        Bill b = billingService.getBillById(billId);

        // Fetch medical prescriptions if exists to detail medicines in the invoice!
        com.hms.model.Prescription pr = new com.hms.service.PrescriptionService().getPrescriptionByAppointment(b.getAppointmentId());

        StringBuilder html = new StringBuilder();
        html.append("<html><body style='font-family: Segoe UI, sans-serif; margin: 15px; width: 400px;'>");
        html.append("<div style='text-align: center; margin-bottom: 20px;'>");
        html.append("<h2 style='margin: 0; color: #1e3a8a;'>HOSPITAL MANAGEMENT SYSTEM</h2>");
        html.append("<p style='margin: 3px; font-size: 11px; color: #6b7280;'>100 Medical Square, NY &bull; Tel: 555-0199</p>");
        html.append("<h3 style='margin-top: 10px; margin-bottom: 0; border-top: 1px dashed #1e293b; padding-top: 10px;'>OFFICIAL INVOICE</h3>");
        html.append("</div>");

        // Receipt Details
        html.append("<table style='width: 100%; font-size: 12px; margin-bottom: 15px;'>");
        html.append("<tr><td><b>Invoice ID:</b> #").append(b.getId()).append("</td><td style='text-align: right;'><b>Date:</b> ").append(b.getBillingDate().toLocalDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))).append("</td></tr>");
        html.append("<tr><td><b>Patient Name:</b> ").append(b.getPatientName()).append("</td><td style='text-align: right;'><b>Status:</b> <span style='color: ").append(b.getStatus().equals("PAID") ? "green" : "red").append("; font-weight: bold;'>").append(b.getStatus()).append("</span></td></tr>");
        html.append("<tr><td colspan='2'><b>Consultant Doctor:</b> ").append(b.getDoctorName()).append("</td></tr>");
        html.append("</table>");

        // Cost Breakdown Table
        html.append("<table border='0' cellspacing='0' cellpadding='5' style='width: 100%; font-size: 12px; border-top: 1px solid #1e293b; border-bottom: 1px solid #1e293b; margin-bottom: 15px;'>");
        html.append("<tr style='font-weight: bold;'><td>Service Description</td><td style='text-align: right;'>Amount</td></tr>");
        
        // Consultation
        html.append("<tr><td>Consultation Fee</td><td style='text-align: right;'>$").append(String.format("%.2f", b.getConsultationFee())).append("</td></tr>");
        
        // Medicines details (if prescription exists)
        if (pr != null && pr.getDetails() != null && !pr.getDetails().isEmpty()) {
            html.append("<tr><td colspan='2' style='font-size: 11px; color: #4b5563; padding-left: 10px;'><i>Prescribed Medicines:</i></td></tr>");
            for (com.hms.model.PrescriptionDetail det : pr.getDetails()) {
                // Approximate cost details
                html.append("<tr><td style='font-size: 11px; padding-left: 15px;'>- ").append(det.getMedicineName()).append(" (x").append(det.getQuantity()).append(")</td><td></td></tr>");
            }
            html.append("<tr><td style='padding-left: 10px;'>Medicine Charges Total</td><td style='text-align: right;'>$").append(String.format("%.2f", b.getMedicineCharges())).append("</td></tr>");
        } else if (b.getMedicineCharges() > 0) {
            html.append("<tr><td>Pharmacy Charge</td><td style='text-align: right;'>$").append(String.format("%.2f", b.getMedicineCharges())).append("</td></tr>");
        }

        // Other Charges
        if (b.getOtherCharges() > 0) {
            html.append("<tr><td>Other Charges / Facility Fees</td><td style='text-align: right;'>$").append(String.format("%.2f", b.getOtherCharges())).append("</td></tr>");
        }

        // Total
        html.append("<tr style='font-weight: bold; font-size: 14px; border-top: 1px dashed #6b7280;'>");
        html.append("<td style='padding-top: 10px;'>NET PAYABLE</td>");
        html.append("<td style='text-align: right; padding-top: 10px;'>$").append(String.format("%.2f", b.getTotalAmount())).append("</td>");
        html.append("</tr>");
        html.append("</table>");

        html.append("<div style='text-align: center; font-size: 11px; color: #4b5563; margin-top: 20px;'>");
        html.append("<p>Thank you for choosing our Hospital Services.<br>Wish you a speedy recovery!</p>");
        html.append("</div>");
        html.append("</body></html>");

        JEditorPane invoicePane = new JEditorPane();
        invoicePane.setContentType("text/html");
        invoicePane.setText(html.toString());
        invoicePane.setEditable(false);

        JScrollPane scrollPane = new JScrollPane(invoicePane);
        scrollPane.setPreferredSize(new Dimension(450, 480));
        
        JOptionPane.showMessageDialog(this, scrollPane, "Print Invoice - Bill #" + b.getId(), JOptionPane.PLAIN_MESSAGE);
    }
}
