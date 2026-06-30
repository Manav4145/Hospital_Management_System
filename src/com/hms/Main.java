package com.hms;

import javax.swing.*;
import java.awt.Insets;
import com.formdev.flatlaf.FlatLightLaf;
import com.hms.ui.LoginFrame;

public class Main {
    public static void main(String[] args) {
        // Set Look and Feel to modern FlatLaf
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
            
            // Adjust some look and feel parameters for premium style
            UIManager.put("Button.arc", 6);
            UIManager.put("Component.arc", 6);
            UIManager.put("TextComponent.arc", 6);
            UIManager.put("ScrollBar.thumbArc", 999);
            UIManager.put("TableHeader.cellMargins", new Insets(8, 10, 8, 10));
            
        } catch (UnsupportedLookAndFeelException e) {
            System.err.println("FlatLaf could not be initialized, defaulting to standard Swing theme.");
        }

        // Run the GUI application in the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}
