package com.mycompany.smarthospitalmanagmentsystem.gui.components;

import javax.swing.*;
import java.awt.*;

public class MessageDialog {

    private MessageDialog() {
    }

    public static void showSuccess(
            Component parent,
            String title,
            String message
    ) {

        JOptionPane.showMessageDialog(
                parent,
                message,
                title,
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    public static void showError(
            Component parent,
            String title,
            String message
    ) {

        JOptionPane.showMessageDialog(
                parent,
                message,
                title,
                JOptionPane.ERROR_MESSAGE
        );
    }

    public static void showInfo(
            Component parent,
            String title,
            String message
    ) {

        JOptionPane.showMessageDialog(
                parent,
                message,
                title,
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}