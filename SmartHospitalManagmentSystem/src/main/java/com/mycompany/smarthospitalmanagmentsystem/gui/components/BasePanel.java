package com.mycompany.smarthospitalmanagmentsystem.gui.components;

import com.mycompany.smarthospitalmanagmentsystem.gui.theme.Theme;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.UIConstants;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
//you should implement this in any panel
public class BasePanel extends JPanel {

    private final JPanel contentPanel;

    public BasePanel(String title, String description) {

        setLayout(new BorderLayout(UIConstants.COMPONENT_GAP, 0));
        setBackground(Theme.BACKGROUND);

        setBorder(new EmptyBorder(
                UIConstants.MAIN_PADDING,
                UIConstants.MAIN_PADDING,
                UIConstants.MAIN_PADDING,
                UIConstants.MAIN_PADDING
        ));

        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(
                headerPanel, BoxLayout.Y_AXIS
        ));

        headerPanel.setBackground(Theme.BACKGROUND);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(UIConstants.FONT_TITLE);
        titleLabel.setForeground(Theme.TEXT_PRIMARY);

        JLabel descriptionLabel = new JLabel(description);
        descriptionLabel.setFont(UIConstants.FONT_SUBTITLE);
        descriptionLabel.setForeground(Theme.TEXT_SECONDARY);

        headerPanel.add(titleLabel);
        headerPanel.add(Box.createVerticalStrut(6));
        headerPanel.add(descriptionLabel);

       
        contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(
                contentPanel, BoxLayout.Y_AXIS
        ));

        contentPanel.setBackground(Theme.BACKGROUND);

        JScrollPane scrollPane = new JScrollPane(contentPanel);

        scrollPane.setBorder(null);
        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scrollPane.getViewport().setBackground(Theme.BACKGROUND);

        add(headerPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    protected JPanel getContentPanel() {
        return contentPanel;
    }

    protected void addSection(JComponent component) {

        component.setAlignmentX(Component.LEFT_ALIGNMENT);

        contentPanel.add(component);
        contentPanel.add(
                Box.createVerticalStrut(UIConstants.COMPONENT_GAP)
        );
    }
}