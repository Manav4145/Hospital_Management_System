package com.hms.ui;

import javax.swing.*;
import java.awt.*;
import com.hms.model.User;
import com.hms.model.Role;

public class MainDashboardFrame extends JFrame {
    private final User currentUser;

    private JPanel sidebarPanel;
    private JPanel mainContentPanel;
    private JLabel lblHeaderTitle;
    private CardLayout cardLayout;

    public MainDashboardFrame(User user) {
        super("Hospital Management System - Dashboard");
        this.currentUser = user;
        
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH); // Maximized screen

        initUI();
    }

    private void initUI() {
        JPanel mainWrapper = new JPanel(new BorderLayout());
        
        // 1. Sidebar Panel (Left) - Sleek Navy Slate Style
        sidebarPanel = new JPanel();
        sidebarPanel.setLayout(new BoxLayout(sidebarPanel, BoxLayout.Y_AXIS));
        sidebarPanel.setBackground(new Color(15, 23, 42)); // Slate 900
        sidebarPanel.setPreferredSize(new Dimension(250, 0));
        sidebarPanel.setBorder(BorderFactory.createEmptyBorder(20, 15, 20, 15));

        // Sidebar Branding Header
        JLabel lblLogo = new JLabel("HMS PORTAL");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebarPanel.add(lblLogo);
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        // Profile Display
        JLabel lblUser = new JLabel(currentUser.getUsername().toUpperCase());
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblUser.setForeground(new Color(241, 245, 249)); // Slate 100
        lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebarPanel.add(lblUser);

        JLabel lblRole = new JLabel(currentUser.getRole().toString());
        lblRole.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblRole.setForeground(new Color(148, 163, 184)); // Slate 400
        lblRole.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebarPanel.add(lblRole);
        
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 40)));
        sidebarPanel.add(new JSeparator(JSeparator.HORIZONTAL));
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // 2. Main Content Card Layout (Center)
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        mainContentPanel.setBackground(new Color(248, 250, 252)); // Slate 50

        // Create Header (Top of main area)
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(226, 232, 240)));
        headerPanel.setPreferredSize(new Dimension(0, 60));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        lblHeaderTitle = new JLabel("Dashboard Overview");
        lblHeaderTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblHeaderTitle.setForeground(new Color(15, 23, 42));
        headerPanel.add(lblHeaderTitle, BorderLayout.WEST);

        JButton btnLogout = new JButton("Logout");
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnLogout.setFocusPainted(false);
        btnLogout.setBackground(new Color(239, 68, 68)); // Tailwind Red 500
        btnLogout.setForeground(Color.WHITE);
        btnLogout.addActionListener(e -> handleLogout());
        headerPanel.add(btnLogout, BorderLayout.EAST);

        // 3. Assemble components based on User Role
        setupRoleDashboards();

        JPanel rightPaneWrapper = new JPanel(new BorderLayout());
        rightPaneWrapper.add(headerPanel, BorderLayout.NORTH);
        rightPaneWrapper.add(mainContentPanel, BorderLayout.CENTER);

        mainWrapper.add(sidebarPanel, BorderLayout.WEST);
        mainWrapper.add(rightPaneWrapper, BorderLayout.CENTER);
        add(mainWrapper);
    }

    private void setupRoleDashboards() {
        if (currentUser.getRole() == Role.ADMIN) {
            AdminDashboardPanel adminPanel = new AdminDashboardPanel();
            mainContentPanel.add(adminPanel, "ADMIN_DASHBOARD");
            cardLayout.show(mainContentPanel, "ADMIN_DASHBOARD");
            lblHeaderTitle.setText("Administrator Console");
            
            // Add sidebar tabs
            addSidebarButton("Admin Panel", "ADMIN_DASHBOARD");
        } else if (currentUser.getRole() == Role.DOCTOR) {
            DoctorDashboardPanel doctorPanel = new DoctorDashboardPanel(currentUser);
            mainContentPanel.add(doctorPanel, "DOCTOR_DASHBOARD");
            cardLayout.show(mainContentPanel, "DOCTOR_DASHBOARD");
            lblHeaderTitle.setText("Medical Practice Console");

            addSidebarButton("Doctor Panel", "DOCTOR_DASHBOARD");
        } else if (currentUser.getRole() == Role.RECEPTIONIST) {
            ReceptionistDashboardPanel recepPanel = new ReceptionistDashboardPanel();
            mainContentPanel.add(recepPanel, "RECEP_DASHBOARD");
            cardLayout.show(mainContentPanel, "RECEP_DASHBOARD");
            lblHeaderTitle.setText("Reception Desk Management");

            addSidebarButton("Reception Panel", "RECEP_DASHBOARD");
        }
    }

    private void addSidebarButton(String text, String cardName) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(30, 41, 59)); // Active style
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(220, 40));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        btn.addActionListener(e -> {
            cardLayout.show(mainContentPanel, cardName);
            lblHeaderTitle.setText(text);
        });
        sidebarPanel.add(btn);
        sidebarPanel.add(Box.createRigidArea(new Dimension(0, 10)));
    }

    private void handleLogout() {
        int choice = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Confirm Logout", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            new LoginFrame().setVisible(true);
            dispose();
        }
    }
}
