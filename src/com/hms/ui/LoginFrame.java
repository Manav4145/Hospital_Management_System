package com.hms.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import com.hms.model.User;
import com.hms.model.Role;
import com.hms.service.UserService;
import com.hms.util.CustomExceptions.AuthenticationException;
import com.hms.util.CustomExceptions.ValidationException;

public class LoginFrame extends JFrame {
    private final UserService userService = new UserService();

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JTextField txtEmail; // For registration
    private JComboBox<Role> cbRole; // For registration
    private JButton btnLogin;
    private JButton btnRegister;
    private JButton btnToggleMode;
    private JLabel lblTitle;
    private JLabel lblEmail;
    private JLabel lblRole;

    private boolean isLoginMode = true;

    public LoginFrame() {
        super("Hospital Management System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(null);
        setResizable(false);

        initUI();
    }

    private void initUI() {
        // Main Container splits into Branding (Left) and Form (Right)
        JPanel container = new JPanel(new GridLayout(1, 2));
        
        // Left Branding Panel (Vibrant Gradient Background)
        JPanel leftPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gp = new GradientPaint(0, 0, new Color(30, 58, 138), 0, getHeight(), new Color(59, 130, 246));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        leftPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbcLeft = new GridBagConstraints();
        gbcLeft.gridx = 0;
        gbcLeft.gridy = 0;
        gbcLeft.insets = new Insets(10, 20, 10, 20);

        JLabel lblBrandName = new JLabel("Hospital Management System");
        lblBrandName.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblBrandName.setForeground(Color.WHITE);
        leftPanel.add(lblBrandName, gbcLeft);

        gbcLeft.gridy++;
        JLabel lblSlogan = new JLabel("Secure Hospital Management Suite");
        lblSlogan.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblSlogan.setForeground(new Color(219, 234, 254));
        leftPanel.add(lblSlogan, gbcLeft);

        // Right Form Panel
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 20, 8, 20);

        lblTitle = new JLabel("Sign In");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(new Color(30, 41, 59));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        rightPanel.add(lblTitle, gbc);

        gbc.gridwidth = 1;
        gbc.gridy++;
        rightPanel.add(new JLabel("Username:"), gbc);
        txtUsername = new JTextField(20);
        gbc.gridx = 1;
        rightPanel.add(txtUsername, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        rightPanel.add(new JLabel("Password:"), gbc);
        txtPassword = new JPasswordField(20);
        gbc.gridx = 1;
        rightPanel.add(txtPassword, gbc);

        // Registration Fields (Hidden initially)
        gbc.gridx = 0;
        gbc.gridy++;
        lblEmail = new JLabel("Email:");
        rightPanel.add(lblEmail, gbc);
        txtEmail = new JTextField(20);
        gbc.gridx = 1;
        rightPanel.add(txtEmail, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        lblRole = new JLabel("Role:");
        rightPanel.add(lblRole, gbc);
        cbRole = new JComboBox<>(Role.values());
        gbc.gridx = 1;
        rightPanel.add(cbRole, gbc);

        // Action Buttons
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 20, 5, 20);
        btnLogin = new JButton("Login");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setBackground(new Color(59, 130, 246));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.addActionListener(this::handleLogin);
        rightPanel.add(btnLogin, gbc);

        btnRegister = new JButton("Register");
        btnRegister.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnRegister.setBackground(new Color(16, 185, 129));
        btnRegister.setForeground(Color.WHITE);
        btnRegister.setFocusPainted(false);
        btnRegister.addActionListener(this::handleRegister);
        rightPanel.add(btnRegister, gbc);

        gbc.insets = new Insets(5, 20, 5, 20);
        gbc.gridy++;
        btnToggleMode = new JButton("Need an account? Register here");
        btnToggleMode.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnToggleMode.setBorderPainted(false);
        btnToggleMode.setContentAreaFilled(false);
        btnToggleMode.setFocusPainted(false);
        btnToggleMode.setForeground(new Color(37, 99, 235));
        btnToggleMode.addActionListener(e -> toggleMode());
        rightPanel.add(btnToggleMode, gbc);

        container.add(leftPanel);
        container.add(rightPanel);
        add(container);

        // Check if DB is empty to prompt for Admin configuration
        checkSystemUsers();
        updateUIState();
    }

    private void checkSystemUsers() {
        try {
            boolean hasUsers = userService.hasAdmin();
            if (!hasUsers) {
                JOptionPane.showMessageDialog(this,
                    "No user accounts found in the database.\nThe system will enter initial Administrator Registration mode.",
                    "First Run Setup", JOptionPane.INFORMATION_MESSAGE);
                isLoginMode = false;
                cbRole.setSelectedItem(Role.ADMIN);
                cbRole.setEnabled(false); // Force admin role for the first user
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Failed to connect to MySQL database.\nPlease make sure MySQL is running and credentials in DBConnection are correct.",
                "Database Connection Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateUIState() {
        lblEmail.setVisible(!isLoginMode);
        txtEmail.setVisible(!isLoginMode);
        lblRole.setVisible(!isLoginMode);
        cbRole.setVisible(!isLoginMode);
        btnLogin.setVisible(isLoginMode);
        btnRegister.setVisible(!isLoginMode);

        if (isLoginMode) {
            lblTitle.setText("Sign In");
            btnToggleMode.setText("Need an account? Register here");
        } else {
            lblTitle.setText("Initial Admin Setup");
            btnToggleMode.setText("Already have an account? Sign In");
            if (userService.hasAdmin()) {
                lblTitle.setText("Create User Account");
                cbRole.setEnabled(true);
            }
        }
        revalidate();
        repaint();
    }

    private void toggleMode() {
        isLoginMode = !isLoginMode;
        updateUIState();
    }

    private void handleLogin(ActionEvent e) {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        try {
            User user = userService.login(username, password);
            JOptionPane.showMessageDialog(this, "Welcome " + user.getUsername() + "! Logged in as " + user.getRole(), "Login Successful", JOptionPane.INFORMATION_MESSAGE);
            
            // Open main dashboard
            new MainDashboardFrame(user).setVisible(true);
            dispose();
        } catch (ValidationException | AuthenticationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Authentication Failed", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "An error occurred: " + ex.getMessage(), "System Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleRegister(ActionEvent e) {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String email = txtEmail.getText().trim();
        Role role = (Role) cbRole.getSelectedItem();

        try {
            int userId = userService.register(username, password, email, role);
            if (userId != -1) {
                JOptionPane.showMessageDialog(this, "Account registered successfully for '" + username + "'. You can now login.", "Registration Successful", JOptionPane.INFORMATION_MESSAGE);
                isLoginMode = true;
                txtPassword.setText("");
                updateUIState();
            }
        } catch (ValidationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "An error occurred: " + ex.getMessage(), "System Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
