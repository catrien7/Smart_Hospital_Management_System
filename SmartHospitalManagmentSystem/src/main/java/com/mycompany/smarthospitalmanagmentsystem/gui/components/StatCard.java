package com.mycompany.smarthospitalmanagmentsystem.gui.components;

import com.mycompany.smarthospitalmanagmentsystem.gui.theme.Theme;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.UIConstants;

import javax.swing.*;
import java.awt.*;

public class StatCard extends JPanel {

    private final JLabel valueLabel;

    public StatCard(String title, String value, Color accentColor) {

        setLayout(new BorderLayout());

        setBackground(Theme.WHITE);

        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));

        
        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(UIConstants.FONT_SUBTITLE);
        titleLabel.setForeground(Theme.TEXT_SECONDARY);

      
        valueLabel = new JLabel(value);

        valueLabel.setFont(new Font(
                "Segoe UI", Font.BOLD, 27
        ));

        valueLabel.setForeground(Theme.TEXT_PRIMARY);

       
        JPanel accent = new JPanel();

        accent.setBackground(accentColor);

        accent.setPreferredSize(new Dimension(5, 40));

        
        JPanel textPanel = new JPanel();

        textPanel.setLayout(new BoxLayout(
                textPanel, BoxLayout.Y_AXIS
        ));

        textPanel.setBackground(Theme.WHITE);

        textPanel.add(titleLabel);
        textPanel.add(Box.createVerticalStrut(12));
        textPanel.add(valueLabel);

        add(accent, BorderLayout.WEST);
        add(textPanel, BorderLayout.CENTER);
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }
}