package com.hms.ui.components;

import javax.swing.*;
import javax.swing.table.TableModel;
import java.awt.*;

public class CustomTable extends JTable {
    public CustomTable(TableModel model) {
        super(model);
        setRowHeight(35);
        setFont(new Font("Segoe UI", Font.PLAIN, 13));
        setSelectionBackground(new Color(59, 130, 246)); // Vibrant brand blue
        setSelectionForeground(Color.WHITE);
        
        // Style the table header
        getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        getTableHeader().setReorderingAllowed(false);
        getTableHeader().setBackground(new Color(243, 244, 246));
        getTableHeader().setForeground(new Color(31, 41, 55));
        
        setGridColor(new Color(229, 231, 235));
        setFillsViewportHeight(true);
        setShowVerticalLines(false);
        setShowHorizontalLines(true);
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return false; // All tables are read-only in the UI lists
    }
}
