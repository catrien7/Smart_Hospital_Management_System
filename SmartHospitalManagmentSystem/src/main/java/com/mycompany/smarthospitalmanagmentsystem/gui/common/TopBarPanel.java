package com.mycompany.smarthospitalmanagmentsystem.gui.common;

import com.mycompany.smarthospitalmanagmentsystem.gui.theme.Theme;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.UIConstants;

import javax.swing.*;
import java.awt.*;

public class TopBarPanel extends JPanel {

    private final JLabel pageTitle;

    private final JLabel pageSubtitle;

    public TopBarPanel() {

        setLayout(new BorderLayout());

        setBackground(Theme.WHITE);

        setPreferredSize(new Dimension(
                0, UIConstants.TOPBAR_HEIGHT
        ));

        setBorder(BorderFactory.createCompoundBorder(

                BorderFactory.createMatteBorder(
                        0, 0, 1, 0, Theme.BORDER
                ),

                BorderFactory.createEmptyBorder(
                        10, 28, 10, 28
                )
        ));

        JPanel titlePanel = new JPanel();

        titlePanel.setLayout(new BoxLayout(
                titlePanel, BoxLayout.Y_AXIS
        ));

        titlePanel.setBackground(Theme.WHITE);

        pageTitle = new JLabel("Dashboard");

        pageTitle.setFont(UIConstants.FONT_TITLE);
        pageTitle.setForeground(Theme.TEXT_PRIMARY);

        pageSubtitle = new JLabel(
                "Welcome to Smart Hospital Management System"
        );

        pageSubtitle.setFont(UIConstants.FONT_SUBTITLE);
        pageSubtitle.setForeground(Theme.TEXT_SECONDARY);

        titlePanel.add(pageTitle);
        titlePanel.add(Box.createVerticalStrut(3));
        titlePanel.add(pageSubtitle);

        
        JPanel userPanel = new JPanel();

        userPanel.setLayout(new BoxLayout(
                userPanel, BoxLayout.Y_AXIS
        ));

        userPanel.setBackground(Theme.WHITE);

        JLabel userName = new JLabel("Administrator");

        userName.setFont(UIConstants.FONT_MEDIUM);
        userName.setForeground(Theme.TEXT_PRIMARY);

        JLabel userRole = new JLabel("System Administrator");

        userRole.setFont(UIConstants.FONT_SUBTITLE);
        userRole.setForeground(Theme.TEXT_SECONDARY);

        userPanel.add(userName);
        userPanel.add(Box.createVerticalStrut(3));
        userPanel.add(userRole);

        add(titlePanel, BorderLayout.WEST);
        add(userPanel, BorderLayout.EAST);
    }


    public void setPageTitle(String title) {

        pageTitle.setText(title);

        pageSubtitle.setText(
                "Smart Hospital Management System / " + title
        );
    }

    public void setUserInformation(
            String name, String role) {

        
    }
}