package com.mycompany.smarthospitalmanagmentsystem.gui.components;

import com.mycompany.smarthospitalmanagmentsystem.gui.theme.Theme;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.UIConstants;

import javax.swing.*;
import java.awt.*;

public class PrimaryButton extends JButton {

    public PrimaryButton(String text) {

        super(text);

        setFont(UIConstants.FONT_MEDIUM);
        setForeground(Color.WHITE);
        setBackground(Theme.PRIMARY);

        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(true);

        setCursor(new Cursor(Cursor.HAND_CURSOR));

        setBorder(BorderFactory.createEmptyBorder(
                10, 20, 10, 20
        ));

        setOpaque(true);
    }
}