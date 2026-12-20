package com.mycompany.smarthospitalmanagmentsystem.gui.common;

import com.mycompany.smarthospitalmanagmentsystem.gui.theme.Theme;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.UIConstants;
import com.mycompany.smarthospitalmanagmentsystem.util.Role;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

public class SidebarPanel extends JPanel {

    private final Map<String, JButton> navigationButtons =
            new LinkedHashMap<>();

    private final Consumer<String> navigationListener;

    private final Role currentRole;

    private JButton activeButton;


    public SidebarPanel(
            Consumer<String> navigationListener,
            Role currentRole) {

        this.navigationListener = navigationListener;
        this.currentRole = currentRole;

        setLayout(new BorderLayout());

        setBackground(Theme.NAVY);

        setPreferredSize(
                new Dimension(UIConstants.SIDEBAR_WIDTH, 0)
        );

        createHeader();
        createNavigation();
        createFooter();
    }


    private void createHeader() {

        JPanel header = new JPanel();

        header.setLayout(
                new BoxLayout(header, BoxLayout.Y_AXIS)
        );

        header.setBackground(Theme.NAVY);

        header.setBorder(
                BorderFactory.createEmptyBorder(
                        30, 24, 35, 15
                )
        );

        JLabel hospitalName =
                new JLabel("SMART HOSPITAL");

        hospitalName.setFont(
                new Font("Segoe UI", Font.BOLD, 19)
        );

        hospitalName.setForeground(Theme.WHITE);

        JLabel subtitle =
                new JLabel("Management System");

        subtitle.setFont(UIConstants.FONT_SUBTITLE);
        subtitle.setForeground(Theme.SECONDARY);

        header.add(hospitalName);

        header.add(Box.createVerticalStrut(6));

        header.add(subtitle);

        add(header, BorderLayout.NORTH);
    }


    private void createNavigation() {

        JPanel navigation = new JPanel();

        navigation.setLayout(
                new BoxLayout(navigation, BoxLayout.Y_AXIS)
        );

        navigation.setBackground(Theme.NAVY);

        navigation.setBorder(
                BorderFactory.createEmptyBorder(
                        0, 14, 0, 14
                )
        );

        addAllowedButton(navigation, "Dashboard");
        addAllowedButton(navigation, "Patients");
        addAllowedButton(navigation, "Appointments");
        addAllowedButton(navigation, "Queue");
        addAllowedButton(navigation, "Clinical");
        addAllowedButton(navigation, "Pharmacy");
        addAllowedButton(navigation, "Staff");
        addAllowedButton(navigation, "Billing");
        addAllowedButton(navigation, "Reports");

        add(navigation, BorderLayout.CENTER);
    }


    private void addAllowedButton(
            JPanel parent,
            String pageName) {

        if (!isAllowed(pageName)) {
            return;
        }

        JButton button = new JButton(pageName);

        button.setFont(UIConstants.FONT_SIDEBAR);

        button.setForeground(Theme.SIDEBAR_TEXT);
        button.setBackground(Theme.NAVY);

        button.setHorizontalAlignment(
                SwingConstants.LEFT
        );

        button.setBorder(
                BorderFactory.createEmptyBorder(
                        12, 18, 12, 10
                )
        );

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);

        button.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 46)
        );

        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        button.addActionListener(e -> {

            setActiveButton(button);

            navigationListener.accept(pageName);
        });

        navigationButtons.put(pageName, button);

        parent.add(button);

        parent.add(Box.createVerticalStrut(7));
    }


    private boolean isAllowed(String page) {

        if (currentRole == null) {
            return false;
        }

        if (currentRole == Role.ADMINISTRATOR) {
            return true;
        }

        return switch (currentRole) {

            case DOCTOR -> Set.of(
                    "Dashboard",
                    "Patients",
                    "Appointments",
                    "Queue",
                    "Clinical"
            ).contains(page);

            case RECEPTIONIST -> Set.of(
                    "Dashboard",
                    "Patients",
                    "Appointments",
                    "Queue"
            ).contains(page);

            case PHARMACIST -> Set.of(
                    "Dashboard",
                    "Pharmacy"
            ).contains(page);

            case ACCOUNTANT -> Set.of(
                    "Dashboard",
                    "Billing",
                    "Reports"
            ).contains(page);

            default -> false;
        };
    }


    public void setActiveButton(JButton selectedButton) {

        if (activeButton != null) {

            activeButton.setBackground(Theme.NAVY);
            activeButton.setForeground(Theme.WHITE);
        }

        activeButton = selectedButton;

        activeButton.setBackground(Theme.PRIMARY);
        activeButton.setForeground(Theme.WHITE);
    }


    public void setActivePage(String pageName) {

        JButton button = navigationButtons.get(pageName);

        if (button != null) {
            setActiveButton(button);
        }
    }


    private void createFooter() {

        JPanel footer = new JPanel(new BorderLayout());

        footer.setBackground(Theme.NAVY);

        footer.setBorder(
                BorderFactory.createEmptyBorder(
                        18, 24, 22, 15
                )
        );

        JLabel footerLabel =
                new JLabel("Hospital System v1.0");

        footerLabel.setFont(
                new Font("Segoe UI", Font.PLAIN, 11)
        );

        footerLabel.setForeground(Theme.TEXT_SECONDARY);

        footer.add(footerLabel, BorderLayout.WEST);

        add(footer, BorderLayout.SOUTH);
    }
}