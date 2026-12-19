package com.mycompany.smarthospitalmanagmentsystem.gui.components;

import com.mycompany.smarthospitalmanagmentsystem.gui.theme.Theme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class StatusBadge extends JLabel {

    public StatusBadge(String status) {

        super(status);

        setFont(new Font("Segoe UI", Font.BOLD, 11));
        setHorizontalAlignment(SwingConstants.CENTER);

        setOpaque(true);

        setBorder(new EmptyBorder(5, 10, 5, 10));

        updateStatus(status);
    }

    public void updateStatus(String status) {

        setText(status);

        String normalized = status.toUpperCase().replace(" ", "_");

        switch (normalized) {

            case "ACTIVE":
            case "COMPLETED":
            case "PAID":
            case "DISPENSED":
            case "IN_STOCK":
                setForeground(new Color(35, 130, 95));
                setBackground(new Color(224, 248, 238));
                break;

            case "WAITING":
            case "PENDING":
            case "PARTIALLY_PAID":
            case "LOW_STOCK":
                setForeground(new Color(180, 120, 30));
                setBackground(new Color(255, 243, 218));
                break;

            case "CANCELLED":
            case "INACTIVE":
            case "REJECTED":
            case "OUT_OF_STOCK":
            case "UNPAID":
                setForeground(new Color(190, 65, 75));
                setBackground(new Color(255, 230, 232));
                break;

            default:
                setForeground(Theme.TEXT_SECONDARY);
                setBackground(Theme.BACKGROUND);
                break;
        }
    }
}