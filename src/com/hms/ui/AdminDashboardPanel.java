package com.hms.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;
import java.util.Map;
import com.hms.model.User;
import com.hms.model.Doctor;
import com.hms.model.Department;
import com.hms.model.Role;
import com.hms.service.UserService;
import com.hms.service.DoctorService;
import com.hms.service.DepartmentService;
import com.hms.service.BillingService;
import com.hms.ui.components.CustomTable;
import com.hms.ui.components.ModernCard;
import com.hms.util.CustomExceptions.ValidationException;

public class AdminDashboardPanel extends JPanel {
    private final UserService userService = new UserService();
    private final DoctorService doctorService = new DoctorService();
    private final DepartmentService departmentService = new DepartmentService();
    private final BillingService billingService = new BillingService();

    private JTabbedPane tabbedPane;

    // Overview components
    private ModernCard cardUsers, cardDoctors, cardDepts, cardRevenue;

    // User Accounts components
    private CustomTable tblUsers;
    private DefaultTableModel userModel;

    // Doctor Management components
    private CustomTable tblDoctors;
    private DefaultTableModel doctorModel;

    // Department Management components
    private CustomTable tblDepartments;
    private DefaultTableModel departmentModel;

    // Report components
    private CustomTable tblRevenueReports;
    private DefaultTableModel revenueReportModel;
    private CustomTable tblWorkloadReports;
    private DefaultTableModel workloadReportModel;

    public AdminDashboardPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(248, 250, 252));
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));

        // Add Tabs
        tabbedPane.addTab("Overview Dashboard", createOverviewPanel());
        tabbedPane.addTab("User Accounts", createUserAccountsPanel());
        tabbedPane.addTab("Doctor Management", createDoctorManagementPanel());
        tabbedPane.addTab("Departments", createDepartmentPanel());
        tabbedPane.addTab("Reports & Revenue", createReportsPanel());

        add(tabbedPane, BorderLayout.CENTER);
        refreshOverviewData();
    }

    // 1. OVERVIEW PANEL
    private JPanel createOverviewPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setOpaque(false);

        // Stats Row (Modern Cards Grid)
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 15, 15));
        statsPanel.setOpaque(false);

        cardUsers = new ModernCard("Total Users", "0", new Color(59, 130, 246));
        cardDoctors = new ModernCard("Active Doctors", "0", new Color(16, 185, 129));
        cardDepts = new ModernCard("Departments", "0", new Color(139, 92, 246));
        cardRevenue = new ModernCard("Total Revenue", "$0.00", new Color(245, 158, 11));

        statsPanel.add(cardUsers);
        statsPanel.add(cardDoctors);
        statsPanel.add(cardDepts);
        statsPanel.add(cardRevenue);

        panel.add(statsPanel, BorderLayout.NORTH);

        // Branding and instructions inside overview
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(Color.WHITE);
        centerPanel.setBorder(BorderFactory.createLineBorder(new Color(229, 231, 235), 1, true));
        
        JLabel lblWelcome = new JLabel("Welcome to the Hospital Administration Portal");
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblWelcome.setForeground(new Color(30, 41, 59));
        
        centerPanel.add(lblWelcome);
        panel.add(centerPanel, BorderLayout.CENTER);

        return panel;
    }

    private void refreshOverviewData() {
        try {
            int users = userService.getAllUsers().size();
            int doctors = doctorService.getAllDoctors().size();
            int depts = departmentService.getAllDepartments().size();
            
            double revenueSum = 0;
            List<Map<String, Object>> revenueList = billingService.getRevenueSummary();
            for (Map<String, Object> row : revenueList) {
                revenueSum += (Double) row.get("collected_revenue");
            }

            cardUsers.setValue(String.valueOf(users));
            cardDoctors.setValue(String.valueOf(doctors));
            cardDepts.setValue(String.valueOf(depts));
            cardRevenue.setValue(String.format("$%.2f", revenueSum));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 2. USER ACCOUNTS PANEL
    private JPanel createUserAccountsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setOpaque(false);

        userModel = new DefaultTableModel(new String[]{"ID", "Username", "Email", "Role", "Created At"}, 0);
        tblUsers = new CustomTable(userModel);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        btnPanel.setOpaque(false);

        JButton btnAdd = new JButton("Create User Account");
        btnAdd.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnAdd.setBackground(new Color(59, 130, 246));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.addActionListener(this::handleCreateUser);

        JButton btnDelete = new JButton("Delete User");
        btnDelete.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnDelete.setBackground(new Color(239, 68, 68));
        btnDelete.setForeground(Color.WHITE);
        btnDelete.addActionListener(this::handleDeleteUser);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRefresh.addActionListener(e -> loadUsersData());

        btnPanel.add(btnAdd);
        btnPanel.add(btnDelete);
        btnPanel.add(btnRefresh);

        panel.add(new JScrollPane(tblUsers), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        loadUsersData();
        return panel;
    }

    private void loadUsersData() {
        userModel.setRowCount(0);
        List<User> list = userService.getAllUsers();
        for (User u : list) {
            userModel.addRow(new Object[]{u.getId(), u.getUsername(), u.getEmail(), u.getRole(), u.getCreatedAt()});
        }
    }

    private void handleCreateUser(ActionEvent e) {
        JTextField txtUser = new JTextField();
        JPasswordField txtPass = new JPasswordField();
        JTextField txtMail = new JTextField();
        JComboBox<Role> cbR = new JComboBox<>(Role.values());

        Object[] fields = {
            "Username:", txtUser,
            "Password:", txtPass,
            "Email:", txtMail,
            "Role:", cbR
        };

        int option = JOptionPane.showConfirmDialog(this, fields, "Create User Account", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                String u = txtUser.getText().trim();
                String p = new String(txtPass.getPassword()).trim();
                String m = txtMail.getText().trim();
                Role r = (Role) cbR.getSelectedItem();

                userService.register(u, p, m, r);
                JOptionPane.showMessageDialog(this, "User created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadUsersData();
                refreshOverviewData();
            } catch (ValidationException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void handleDeleteUser(ActionEvent e) {
        int selectedRow = tblUsers.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user to delete.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int userId = (Integer) tblUsers.getValueAt(selectedRow, 0);
        String username = (String) tblUsers.getValueAt(selectedRow, 1);

        int choice = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete user '" + username + "'?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            userService.deleteUser(userId);
            loadUsersData();
            refreshOverviewData();
        }
    }

    // 3. DOCTOR MANAGEMENT PANEL
    private JPanel createDoctorManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setOpaque(false);

        doctorModel = new DefaultTableModel(new String[]{"ID", "Name", "Specialization", "Department", "Email", "Phone", "Fee ($)"}, 0);
        tblDoctors = new CustomTable(doctorModel);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        btnPanel.setOpaque(false);

        JButton btnAdd = new JButton("Add Doctor");
        btnAdd.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnAdd.setBackground(new Color(59, 130, 246));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.addActionListener(this::handleCreateDoctor);

        JButton btnEdit = new JButton("Edit Details");
        btnEdit.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnEdit.addActionListener(this::handleEditDoctor);

        JButton btnDelete = new JButton("Delete Doctor");
        btnDelete.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnDelete.setBackground(new Color(239, 68, 68));
        btnDelete.setForeground(Color.WHITE);
        btnDelete.addActionListener(this::handleDeleteDoctor);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRefresh.addActionListener(e -> loadDoctorsData());

        btnPanel.add(btnAdd);
        btnPanel.add(btnEdit);
        btnPanel.add(btnDelete);
        btnPanel.add(btnRefresh);

        panel.add(new JScrollPane(tblDoctors), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        loadDoctorsData();
        return panel;
    }

    private void loadDoctorsData() {
        doctorModel.setRowCount(0);
        List<Doctor> list = doctorService.getAllDoctors();
        for (Doctor d : list) {
            doctorModel.addRow(new Object[]{
                d.getId(), d.getName(), d.getSpecialization(), 
                d.getDepartmentName(), d.getEmail(), d.getPhone(), d.getConsultationFee()
            });
        }
    }

    private void handleCreateDoctor(ActionEvent e) {
        JTextField txtName = new JTextField();
        JTextField txtSpec = new JTextField();
        JTextField txtPhone = new JTextField();
        JTextField txtEmail = new JTextField();
        JTextField txtFee = new JTextField("500.00");

        // Load Departments dropdown
        List<Department> depts = departmentService.getAllDepartments();
        JComboBox<Department> cbDept = new JComboBox<>(depts.toArray(new Department[0]));
        
        // Load Unassigned Users of role DOCTOR dropdown
        List<User> users = userService.getAllUsers();
        JComboBox<User> cbUser = new JComboBox<>();
        cbUser.addItem(null); // Optional link
        for (User u : users) {
            if (u.getRole() == Role.DOCTOR) {
                cbUser.addItem(u);
            }
        }

        Object[] fields = {
            "Linked Doctor Account:", cbUser,
            "Department:", cbDept,
            "Doctor Name:", txtName,
            "Specialization:", txtSpec,
            "Phone Number:", txtPhone,
            "Email Address:", txtEmail,
            "Consultation Fee ($):", txtFee
        };

        int option = JOptionPane.showConfirmDialog(this, fields, "Add Doctor Profile", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                User selUser = (User) cbUser.getSelectedItem();
                Integer uId = (selUser != null) ? selUser.getId() : null;

                Department selDept = (Department) cbDept.getSelectedItem();
                Integer dId = (selDept != null) ? selDept.getId() : null;

                String n = txtName.getText().trim();
                String sp = txtSpec.getText().trim();
                String p = txtPhone.getText().trim();
                String em = txtEmail.getText().trim();
                double f = Double.parseDouble(txtFee.getText().trim());

                doctorService.createDoctor(uId, dId, n, sp, p, em, f);
                JOptionPane.showMessageDialog(this, "Doctor profile created!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadDoctorsData();
                refreshOverviewData();
            } catch (ValidationException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Fee must be a valid number.", "Formatting Error", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void handleEditDoctor(ActionEvent e) {
        int selectedRow = tblDoctors.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a doctor to edit.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int docId = (Integer) tblDoctors.getValueAt(selectedRow, 0);
        Doctor doc = doctorService.getDoctorById(docId);

        JTextField txtName = new JTextField(doc.getName());
        JTextField txtSpec = new JTextField(doc.getSpecialization());
        JTextField txtPhone = new JTextField(doc.getPhone());
        JTextField txtEmail = new JTextField(doc.getEmail());
        JTextField txtFee = new JTextField(String.valueOf(doc.getConsultationFee()));

        List<Department> depts = departmentService.getAllDepartments();
        JComboBox<Department> cbDept = new JComboBox<>(depts.toArray(new Department[0]));
        for (Department d : depts) {
            if (d.getId() == doc.getDepartmentId()) {
                cbDept.setSelectedItem(d);
                break;
            }
        }

        Object[] fields = {
            "Department:", cbDept,
            "Doctor Name:", txtName,
            "Specialization:", txtSpec,
            "Phone Number:", txtPhone,
            "Email Address:", txtEmail,
            "Consultation Fee ($):", txtFee
        };

        int option = JOptionPane.showConfirmDialog(this, fields, "Edit Doctor Profile", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                Department selDept = (Department) cbDept.getSelectedItem();
                Integer dId = (selDept != null) ? selDept.getId() : null;

                String n = txtName.getText().trim();
                String sp = txtSpec.getText().trim();
                String p = txtPhone.getText().trim();
                String em = txtEmail.getText().trim();
                double f = Double.parseDouble(txtFee.getText().trim());

                doctorService.updateDoctor(docId, doc.getUserId(), dId, n, sp, p, em, f);
                JOptionPane.showMessageDialog(this, "Doctor details updated!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadDoctorsData();
            } catch (ValidationException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Fee must be a valid number.", "Formatting Error", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void handleDeleteDoctor(ActionEvent e) {
        int selectedRow = tblDoctors.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a doctor to delete.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int docId = (Integer) tblDoctors.getValueAt(selectedRow, 0);
        String name = (String) tblDoctors.getValueAt(selectedRow, 1);

        int choice = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete doctor profile '" + name + "'?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            doctorService.deleteDoctor(docId);
            loadDoctorsData();
            refreshOverviewData();
        }
    }

    // 4. DEPARTMENT MANAGEMENT PANEL
    private JPanel createDepartmentPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setOpaque(false);

        departmentModel = new DefaultTableModel(new String[]{"ID", "Name", "Description"}, 0);
        tblDepartments = new CustomTable(departmentModel);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        btnPanel.setOpaque(false);

        JButton btnAdd = new JButton("Create Department");
        btnAdd.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnAdd.setBackground(new Color(59, 130, 246));
        btnAdd.setForeground(Color.WHITE);
        btnAdd.addActionListener(this::handleCreateDepartment);

        JButton btnEdit = new JButton("Edit Department");
        btnEdit.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnEdit.addActionListener(this::handleEditDepartment);

        JButton btnDelete = new JButton("Delete Department");
        btnDelete.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnDelete.setBackground(new Color(239, 68, 68));
        btnDelete.setForeground(Color.WHITE);
        btnDelete.addActionListener(this::handleDeleteDepartment);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRefresh.addActionListener(e -> loadDepartmentsData());

        btnPanel.add(btnAdd);
        btnPanel.add(btnEdit);
        btnPanel.add(btnDelete);
        btnPanel.add(btnRefresh);

        panel.add(new JScrollPane(tblDepartments), BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        loadDepartmentsData();
        return panel;
    }

    private void loadDepartmentsData() {
        departmentModel.setRowCount(0);
        List<Department> list = departmentService.getAllDepartments();
        for (Department d : list) {
            departmentModel.addRow(new Object[]{d.getId(), d.getName(), d.getDescription()});
        }
    }

    private void handleCreateDepartment(ActionEvent e) {
        JTextField txtName = new JTextField();
        JTextArea txtDesc = new JTextArea(4, 20);
        txtDesc.setLineWrap(true);

        Object[] fields = {
            "Department Name:", txtName,
            "Description:", new JScrollPane(txtDesc)
        };

        int option = JOptionPane.showConfirmDialog(this, fields, "Create Department", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                String n = txtName.getText().trim();
                String d = txtDesc.getText().trim();

                departmentService.createDepartment(n, d);
                JOptionPane.showMessageDialog(this, "Department created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadDepartmentsData();
                refreshOverviewData();
            } catch (ValidationException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void handleEditDepartment(ActionEvent e) {
        int selectedRow = tblDepartments.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a department to edit.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int deptId = (Integer) tblDepartments.getValueAt(selectedRow, 0);
        String name = (String) tblDepartments.getValueAt(selectedRow, 1);
        String desc = (String) tblDepartments.getValueAt(selectedRow, 2);

        JTextField txtName = new JTextField(name);
        JTextArea txtDesc = new JTextArea(desc, 4, 20);
        txtDesc.setLineWrap(true);

        Object[] fields = {
            "Department Name:", txtName,
            "Description:", new JScrollPane(txtDesc)
        };

        int option = JOptionPane.showConfirmDialog(this, fields, "Edit Department", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                String n = txtName.getText().trim();
                String d = txtDesc.getText().trim();

                departmentService.updateDepartment(deptId, n, d);
                JOptionPane.showMessageDialog(this, "Department updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadDepartmentsData();
            } catch (ValidationException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void handleDeleteDepartment(ActionEvent e) {
        int selectedRow = tblDepartments.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a department to delete.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int deptId = (Integer) tblDepartments.getValueAt(selectedRow, 0);
        String name = (String) tblDepartments.getValueAt(selectedRow, 1);

        int choice = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete department '" + name + "'?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            departmentService.deleteDepartment(deptId);
            loadDepartmentsData();
            refreshOverviewData();
        }
    }

    // 5. REPORTS PANEL
    private JPanel createReportsPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 15, 15));
        panel.setOpaque(false);

        // Top Half: Daily Revenue summary from database View
        JPanel revenuePane = new JPanel(new BorderLayout(5, 5));
        revenuePane.setOpaque(false);
        revenuePane.setBorder(BorderFactory.createTitledBorder("Daily Revenue Summary (from DB View)"));

        revenueReportModel = new DefaultTableModel(new String[]{
            "Billing Date", "Bills Generated", "Total Sales ($)", "Revenue Collected ($)", "Outstanding Bill Amount ($)"
        }, 0);
        tblRevenueReports = new CustomTable(revenueReportModel);
        revenuePane.add(new JScrollPane(tblRevenueReports), BorderLayout.CENTER);

        // Bottom Half: Doctor workloads
        JPanel workloadPane = new JPanel(new BorderLayout(5, 5));
        workloadPane.setOpaque(false);
        workloadPane.setBorder(BorderFactory.createTitledBorder("Doctor Patient Workloads"));

        workloadReportModel = new DefaultTableModel(new String[]{"Doctor Name", "Total Appointments Handled"}, 0);
        tblWorkloadReports = new CustomTable(workloadReportModel);
        workloadPane.add(new JScrollPane(tblWorkloadReports), BorderLayout.CENTER);

        panel.add(revenuePane);
        panel.add(workloadPane);

        // Add load/refresh button inside panel
        JPanel bottomControl = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomControl.setOpaque(false);
        JButton btnLoadReports = new JButton("Reload Reports");
        btnLoadReports.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnLoadReports.setBackground(new Color(16, 185, 129));
        btnLoadReports.setForeground(Color.WHITE);
        btnLoadReports.addActionListener(e -> loadReportsData());
        bottomControl.add(btnLoadReports);

        JPanel mainReportPanel = new JPanel(new BorderLayout(10, 10));
        mainReportPanel.setOpaque(false);
        mainReportPanel.add(panel, BorderLayout.CENTER);
        mainReportPanel.add(bottomControl, BorderLayout.SOUTH);

        loadReportsData();
        return mainReportPanel;
    }

    private void loadReportsData() {
        // Load Revenue from View
        revenueReportModel.setRowCount(0);
        try {
            List<Map<String, Object>> list = billingService.getRevenueSummary();
            for (Map<String, Object> row : list) {
                revenueReportModel.addRow(new Object[]{
                    row.get("billing_date"),
                    row.get("total_bills_generated"),
                    row.get("total_revenue"),
                    row.get("collected_revenue"),
                    row.get("outstanding_revenue")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Load Doctor Workload
        workloadReportModel.setRowCount(0);
        try {
            Map<String, Integer> workload = doctorService.getDoctorWorkloadReport();
            for (Map.Entry<String, Integer> entry : workload.entrySet()) {
                workloadReportModel.addRow(new Object[]{entry.getKey(), entry.getValue()});
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
