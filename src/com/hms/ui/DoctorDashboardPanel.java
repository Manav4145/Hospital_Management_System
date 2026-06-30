package com.hms.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import com.hms.model.User;
import com.hms.model.Doctor;
import com.hms.model.Appointment;
import com.hms.model.Prescription;
import com.hms.model.PrescriptionDetail;
import com.hms.model.Medicine;
import com.hms.service.DoctorService;
import com.hms.service.AppointmentService;
import com.hms.service.PrescriptionService;
import com.hms.service.MedicineService;
import com.hms.service.PatientService;
import com.hms.ui.components.CustomTable;
import com.hms.util.CustomExceptions.ValidationException;
import com.hms.util.CustomExceptions.StockException;

public class DoctorDashboardPanel extends JPanel {
    private final User currentUser;
    private Doctor currentDoctor;

    private final DoctorService doctorService = new DoctorService();
    private final AppointmentService appointmentService = new AppointmentService();
    private final PrescriptionService prescriptionService = new PrescriptionService();
    private final MedicineService medicineService = new MedicineService();
    private final PatientService patientService = new PatientService();

    private CustomTable tblAppointments;
    private DefaultTableModel appointmentModel;

    public DoctorDashboardPanel(User user) {
        this.currentUser = user;
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(248, 250, 252));
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // Load doctor profile associated with this user
        loadDoctorProfile();

        if (currentDoctor == null) {
            JLabel lblError = new JLabel("Warning: No Doctor profile linked to user '" + currentUser.getUsername() + "'", SwingConstants.CENTER);
            lblError.setFont(new Font("Segoe UI", Font.BOLD, 16));
            lblError.setForeground(Color.RED);
            add(lblError, BorderLayout.CENTER);
            return;
        }

        initUI();
    }

    private void loadDoctorProfile() {
        try {
            currentDoctor = doctorService.getDoctorByUserId(currentUser.getId());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void initUI() {
        // Welcome Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JLabel lblWelcome = new JLabel("Practitioner Profile: " + currentDoctor.getName() + " | Speciality: " + currentDoctor.getSpecialization());
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblWelcome.setForeground(new Color(30, 41, 59));
        headerPanel.add(lblWelcome, BorderLayout.WEST);

        // Appointment List Panel
        JPanel listPanel = new JPanel(new BorderLayout(10, 10));
        listPanel.setOpaque(false);
        listPanel.setBorder(BorderFactory.createTitledBorder("My Appointments List"));

        appointmentModel = new DefaultTableModel(new String[]{"Appt ID", "Patient Name", "Scheduled Date", "Status", "Symptoms"}, 0);
        tblAppointments = new CustomTable(appointmentModel);
        listPanel.add(new JScrollPane(tblAppointments), BorderLayout.CENTER);

        // Action Buttons Panel
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        btnPanel.setOpaque(false);

        JButton btnComplete = new JButton("Diagnose & Prescribe");
        btnComplete.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnComplete.setBackground(new Color(16, 185, 129));
        btnComplete.setForeground(Color.WHITE);
        btnComplete.addActionListener(this::handleCompleteAppointment);

        JButton btnHistory = new JButton("View Medical History");
        btnHistory.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnHistory.setBackground(new Color(59, 130, 246));
        btnHistory.setForeground(Color.WHITE);
        btnHistory.addActionListener(this::handleViewHistory);

        JButton btnRefresh = new JButton("Refresh List");
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRefresh.addActionListener(e -> loadAppointmentsData());

        btnPanel.add(btnComplete);
        btnPanel.add(btnHistory);
        btnPanel.add(btnRefresh);

        add(headerPanel, BorderLayout.NORTH);
        add(listPanel, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);

        loadAppointmentsData();
    }

    private void loadAppointmentsData() {
        appointmentModel.setRowCount(0);
        try {
            List<Appointment> list = appointmentService.getAppointmentsByDoctor(currentDoctor.getId());
            for (Appointment a : list) {
                appointmentModel.addRow(new Object[]{
                    a.getId(), a.getPatientName(), 
                    a.getAppointmentDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")), 
                    a.getStatus(), a.getSymptoms()
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void handleViewHistory(ActionEvent e) {
        int selectedRow = tblAppointments.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an appointment to view the patient's history.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int apptId = (Integer) tblAppointments.getValueAt(selectedRow, 0);
        Appointment appt = appointmentService.getAppointmentById(apptId);
        int patientId = appt.getPatientId();

        try {
            Map<String, List<Map<String, Object>>> history = patientService.getPatientMedicalHistory(patientId);
            
            // Build a clean HTML medical record chart
            StringBuilder html = new StringBuilder();
            html.append("<html><body style='font-family: Segoe UI, sans-serif; margin: 15px;'>");
            html.append("<h1 style='color: #1e3a8a; border-bottom: 2px solid #3b82f6; padding-bottom: 5px;'>Medical Record Chart</h1>");
            
            // Patient details
            List<Map<String, Object>> patientList = history.get("patient");
            if (patientList != null && !patientList.isEmpty()) {
                Map<String, Object> p = patientList.get(0);
                html.append("<p><b>Name:</b> ").append(p.get("name")).append(" &nbsp;&nbsp;|&nbsp;&nbsp; ");
                html.append("<b>Date of Birth:</b> ").append(p.get("date_of_birth")).append(" &nbsp;&nbsp;|&nbsp;&nbsp; ");
                html.append("<b>Gender:</b> ").append(p.get("gender")).append("<br>");
                html.append("<b>Phone:</b> ").append(p.get("phone")).append(" &nbsp;&nbsp;|&nbsp;&nbsp; ");
                html.append("<b>Email:</b> ").append(p.get("email")).append("<br>");
                html.append("<b>Address:</b> ").append(p.get("address")).append("<br>");
                html.append("<b>General History:</b> ").append(p.get("medical_history")).append("</p>");
            }

            // Appointments Section
            html.append("<h3 style='color: #2563eb;'>1. Appointment History</h3>");
            List<Map<String, Object>> appts = history.get("appointments");
            if (appts == null || appts.isEmpty()) {
                html.append("<p style='color: #6b7280;'>No past appointments found.</p>");
            } else {
                html.append("<table border='1' cellspacing='0' cellpadding='6' style='width: 100%; border-collapse: collapse; border-color: #e5e7eb;'>");
                html.append("<tr style='background-color: #f3f4f6;'><th>Date</th><th>Doctor</th><th>Symptoms</th><th>Status</th></tr>");
                for (Map<String, Object> a : appts) {
                    html.append("<tr>");
                    html.append("<td>").append(a.get("appointment_date")).append("</td>");
                    html.append("<td>").append(a.get("doctor_name")).append("</td>");
                    html.append("<td>").append(a.get("symptoms")).append("</td>");
                    html.append("<td>").append(a.get("status")).append("</td>");
                    html.append("</tr>");
                }
                html.append("</table>");
            }

            // Prescriptions Section
            html.append("<h3 style='color: #2563eb;'>2. Prescriptions</h3>");
            List<Map<String, Object>> prescriptions = history.get("prescriptions");
            List<Map<String, Object>> meds = history.get("medicines");
            
            if (prescriptions == null || prescriptions.isEmpty()) {
                html.append("<p style='color: #6b7280;'>No prescriptions written.</p>");
            } else {
                for (Map<String, Object> pr : prescriptions) {
                    html.append("<div style='background-color: #f8fafc; border: 1px solid #e2e8f0; padding: 10px; margin-bottom: 10px; border-radius: 4px;'>");
                    html.append("<b>Date:</b> ").append(pr.get("prescription_date")).append(" &nbsp;&nbsp;|&nbsp;&nbsp; ");
                    html.append("<b>Doctor:</b> ").append(pr.get("doctor_name")).append("<br>");
                    html.append("<b>Diagnosis:</b> ").append(pr.get("diagnosis")).append("<br>");
                    html.append("<b>Instructions:</b> ").append(pr.get("instructions")).append("<br>");
                    
                    // List medicines in this prescription
                    int prId = (Integer) pr.get("id");
                    html.append("<ul style='margin-top: 5px; margin-bottom: 0;'>");
                    for (Map<String, Object> m : meds) {
                        if (m.get("prescription_id").equals(prId)) {
                            html.append("<li>").append(m.get("medicine_name")).append(" - ").append(m.get("dosage"));
                            html.append(" (").append(m.get("frequency")).append(" for ").append(m.get("duration"));
                            html.append(", Qty: ").append(m.get("quantity")).append(")</li>");
                        }
                    }
                    html.append("</ul></div>");
                }
            }

            // Billing history
            html.append("<h3 style='color: #2563eb;'>3. Billing & Payments</h3>");
            List<Map<String, Object>> bills = history.get("billing");
            if (bills == null || bills.isEmpty()) {
                html.append("<p style='color: #6b7280;'>No billing records found.</p>");
            } else {
                html.append("<table border='1' cellspacing='0' cellpadding='6' style='width: 100%; border-collapse: collapse; border-color: #e5e7eb;'>");
                html.append("<tr style='background-color: #f3f4f6;'><th>Bill ID</th><th>Consult Fee</th><th>Meds Charge</th><th>Other Charge</th><th>Total ($)</th><th>Status</th></tr>");
                for (Map<String, Object> b : bills) {
                    html.append("<tr>");
                    html.append("<td>#").append(b.get("bill_id")).append("</td>");
                    html.append("<td>").append(b.get("consultation_fee")).append("</td>");
                    html.append("<td>").append(b.get("medicine_charges")).append("</td>");
                    html.append("<td>").append(b.get("other_charges")).append("</td>");
                    html.append("<td><b>").append(b.get("total_amount")).append("</b></td>");
                    html.append("<td style='color: ").append(b.get("bill_status").equals("PAID") ? "green" : "red").append(";'>").append(b.get("bill_status")).append("</td>");
                    html.append("</tr>");
                }
                html.append("</table>");
            }

            html.append("</body></html>");

            // Display in scrollable EditorPane dialog
            JEditorPane editorPane = new JEditorPane();
            editorPane.setContentType("text/html");
            editorPane.setText(html.toString());
            editorPane.setEditable(false);
            editorPane.setCaretPosition(0);

            JScrollPane scrollPane = new JScrollPane(editorPane);
            scrollPane.setPreferredSize(new Dimension(650, 500));
            JOptionPane.showMessageDialog(this, scrollPane, "Patient Medical Chart - " + appt.getPatientName(), JOptionPane.PLAIN_MESSAGE);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error fetching medical history: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleCompleteAppointment(ActionEvent e) {
        int selectedRow = tblAppointments.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an appointment first.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String status = (String) tblAppointments.getValueAt(selectedRow, 3);
        if (!"SCHEDULED".equals(status)) {
            JOptionPane.showMessageDialog(this, "This appointment has already been completed or cancelled.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int apptId = (Integer) tblAppointments.getValueAt(selectedRow, 0);
        Appointment appt = appointmentService.getAppointmentById(apptId);

        // Open Dialog to enter Diagnosis & Prescription details
        showPrescriptionDialog(appt);
    }

    private void showPrescriptionDialog(Appointment appt) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Diagnose & Prescribe", true);
        dialog.setSize(600, 550);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.gridx = 0;
        gbc.gridy = 0;

        // Diagnosis
        formPanel.add(new JLabel("Diagnosis:"), gbc);
        JTextArea txtDiagnosis = new JTextArea(3, 30);
        txtDiagnosis.setLineWrap(true);
        gbc.gridx = 1;
        formPanel.add(new JScrollPane(txtDiagnosis), gbc);

        // Instructions
        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("Instructions:"), gbc);
        JTextArea txtInstructions = new JTextArea(3, 30);
        txtInstructions.setLineWrap(true);
        gbc.gridx = 1;
        formPanel.add(new JScrollPane(txtInstructions), gbc);

        // Prescription detail / Medicines lists
        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("Add Medicine:"), gbc);

        // Dropdown to fetch medicines
        List<Medicine> medicinesList = medicineService.getAllMedicines();
        JComboBox<Medicine> cbMed = new JComboBox<>(medicinesList.toArray(new Medicine[0]));
        gbc.gridx = 1;
        formPanel.add(cbMed, gbc);

        // Prescription detail details
        JPanel medDetailsPane = new JPanel(new GridLayout(1, 4, 5, 5));
        JTextField txtDosage = new JTextField("1 tab");
        JTextField txtFreq = new JTextField("Twice daily");
        JTextField txtDur = new JTextField("5 days");
        JTextField txtQty = new JTextField("10");

        medDetailsPane.add(new JLabel("Dosage:"));
        medDetailsPane.add(txtDosage);
        medDetailsPane.add(new JLabel("Freq:"));
        medDetailsPane.add(txtFreq);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        formPanel.add(medDetailsPane, gbc);

        JPanel medDetailsPane2 = new JPanel(new GridLayout(1, 4, 5, 5));
        medDetailsPane2.add(new JLabel("Duration:"));
        medDetailsPane2.add(txtDur);
        medDetailsPane2.add(new JLabel("Qty (Int):"));
        medDetailsPane2.add(txtQty);

        gbc.gridy++;
        formPanel.add(medDetailsPane2, gbc);

        // Sub Medicine table
        gbc.gridy++;
        DefaultTableModel addedMedsModel = new DefaultTableModel(new String[]{"Med ID", "Name", "Dosage", "Qty"}, 0);
        CustomTable tblAddedMeds = new CustomTable(addedMedsModel);
        tblAddedMeds.setPreferredScrollableViewportSize(new Dimension(400, 100));
        formPanel.add(new JScrollPane(tblAddedMeds), gbc);

        // Add Medicine Button
        gbc.gridy++;
        JButton btnAddMed = new JButton("Add Medicine to Script");
        btnAddMed.setBackground(new Color(59, 130, 246));
        btnAddMed.setForeground(Color.WHITE);
        List<PrescriptionDetail> localDetailsList = new ArrayList<>();
        
        btnAddMed.addActionListener(e -> {
            Medicine med = (Medicine) cbMed.getSelectedItem();
            if (med == null) return;
            
            try {
                int q = Integer.parseInt(txtQty.getText().trim());
                if (q <= 0) throw new NumberFormatException();
                
                if (q > med.getStockQuantity()) {
                    JOptionPane.showMessageDialog(dialog, "Insufficient stock! Available: " + med.getStockQuantity(), "Stock Warning", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                String dosage = txtDosage.getText().trim();
                String freq = txtFreq.getText().trim();
                String dur = txtDur.getText().trim();

                if (dosage.isEmpty() || freq.isEmpty() || dur.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Please fill dosage, frequency, and duration.", "Warning", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // Add to table
                addedMedsModel.addRow(new Object[]{med.getId(), med.getName(), dosage, q});
                
                PrescriptionDetail detail = new PrescriptionDetail();
                detail.setMedicineId(med.getId());
                detail.setDosage(dosage);
                detail.setFrequency(freq);
                detail.setDuration(dur);
                detail.setQuantity(q);
                localDetailsList.add(detail);
                
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Quantity must be a positive integer.", "Warning", JOptionPane.WARNING_MESSAGE);
            }
        });
        formPanel.add(btnAddMed, gbc);

        // Bottom submit
        JPanel bottomControl = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnSubmit = new JButton("Submit & Complete Diagnosis");
        btnSubmit.setBackground(new Color(16, 185, 129));
        btnSubmit.setForeground(Color.WHITE);
        btnSubmit.setFont(new Font("Segoe UI", Font.BOLD, 12));

        btnSubmit.addActionListener(e -> {
            String diag = txtDiagnosis.getText().trim();
            String inst = txtInstructions.getText().trim();

            if (diag.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Diagnosis cannot be empty.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (localDetailsList.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "You must prescribe at least one medicine.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                // 1. Create prescription model
                Prescription pr = new Prescription();
                pr.setAppointmentId(appt.getId());
                pr.setDoctorId(currentDoctor.getId());
                pr.setPatientId(appt.getPatientId());
                pr.setPrescriptionDate(LocalDate.now());
                pr.setDiagnosis(diag);
                pr.setInstructions(inst);
                pr.setDetails(localDetailsList);

                // 2. Submit prescription (this handles stocks validation and transaction)
                prescriptionService.writePrescription(pr);

                // 3. Mark appointment COMPLETED (triggers billing view and bills trigger)
                appointmentService.completeAppointment(appt.getId());

                JOptionPane.showMessageDialog(this, "Appointment marked COMPLETED. Bill and prescriptions generated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                loadAppointmentsData();
            } catch (ValidationException | StockException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Error writing prescription", JOptionPane.ERROR_MESSAGE);
            }
        });

        bottomControl.add(btnSubmit);
        dialog.add(new JScrollPane(formPanel), BorderLayout.CENTER);
        dialog.add(bottomControl, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
}
