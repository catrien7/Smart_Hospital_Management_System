package com.mycompany.smarthospitalmanagmentsystem.gui.common;

import com.mycompany.smarthospitalmanagmentsystem.gui.theme.Theme;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.UIConstants;
import com.mycompany.smarthospitalmanagmentsystem.proxy.Session;
import com.mycompany.smarthospitalmanagmentsystem.staff.User;

import javax.swing.*;
import java.awt.*;

public class TopBarPanel extends JPanel {

    private final JLabel pageTitle;
    private final JLabel pageSubtitle;
    private final JLabel userName;
    private final JLabel userRole;

    public TopBarPanel(Session session) {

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

        userName = new JLabel("User");

        userName.setFont(UIConstants.FONT_MEDIUM);
        userName.setForeground(Theme.TEXT_PRIMARY);

        userRole = new JLabel("");

        userRole.setFont(UIConstants.FONT_SUBTITLE);
        userRole.setForeground(Theme.TEXT_SECONDARY);

        userPanel.add(userName);
        userPanel.add(Box.createVerticalStrut(3));
        userPanel.add(userRole);

        add(titlePanel, BorderLayout.WEST);
        add(userPanel, BorderLayout.EAST);

        refreshUser(session);
    }

    public void refreshUser(Session session) {
        if (session != null && session.getCurrentUser() != null) {
            User current = session.getCurrentUser();
            String name = current.getFullName() != null && !current.getFullName().isBlank()
                    ? current.getFullName()
                    : current.getUsername();
            String role = current.getRole() != null
                    ? formatRole(current.getRole().name())
                    : "";
            setUserInformation(name, role);
        } else {
            setUserInformation("Guest", "");
        }
    }

    private String formatRole(String rawRole) {
        String[] parts = rawRole.toLowerCase().split("_");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (!part.isEmpty()) {
                if (sb.length() > 0) sb.append(" ");
                sb.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
            }
        }
        return sb.toString();
    }

    public void setPageTitle(String title) {

        pageTitle.setText(title);

        pageSubtitle.setText(
                "Smart Hospital Management System / " + title
        );
    }

    public void setUserInformation(String name, String role) {
        userName.setText(name != null ? name : "");
        userRole.setText(role != null ? role : "");
    }
}
