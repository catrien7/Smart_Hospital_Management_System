package com.mycompany.smarthospitalmanagmentsystem.gui.components;

import com.mycompany.smarthospitalmanagmentsystem.gui.theme.Theme;

import javax.swing.*;

public class ConfirmationDialog {

    private ConfirmationDialog() {
    }

    public static boolean confirm(
            java.awt.Component parent,
            String title,
            String message
    ) {

        int result = JOptionPane.showConfirmDialog(
                parent,
                message,
                title,
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        return result == JOptionPane.YES_OPTION;
    }
}