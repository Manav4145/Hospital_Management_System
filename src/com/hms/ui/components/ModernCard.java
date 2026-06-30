package com.hms.ui.components;

import javax.swing.*;
import java.awt.*;

public class ModernCard extends JPanel {
    private final JLabel valueLabel;

    public ModernCard(String title, String initialValue, Color accentColor) {
        setLayout(new BorderLayout(15, 10));
        setBackground(Color.WHITE);
        
        // Compound border for padding and shadow-like borders
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(229, 231, 235), 1, true),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        // Top/Side Accent Bar
        JPanel accentBar = new JPanel();
        accentBar.setBackground(accentColor);
        accentBar.setPreferredSize(new Dimension(6, 0));
        add(accentBar, BorderLayout.WEST);

        // Core Labels Panel
        JPanel labelPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        labelPanel.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        titleLabel.setForeground(new Color(107, 114, 128)); // Soft grey
        labelPanel.add(titleLabel);

        valueLabel = new JLabel(initialValue);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        valueLabel.setForeground(new Color(17, 24, 39)); // Dark charcoal
        labelPanel.add(valueLabel);

        add(labelPanel, BorderLayout.CENTER);
    }

    public void setValue(String val) {
        valueLabel.setText(val);
    }
}
