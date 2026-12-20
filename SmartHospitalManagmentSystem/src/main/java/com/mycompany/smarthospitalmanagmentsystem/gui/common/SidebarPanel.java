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
    private final Role userRole;

    private JButton activeButton;

    public SidebarPanel(
            Consumer<String> navigationListener,
            Role userRole) {

        this.navigationListener = navigationListener;
        this.userRole = userRole;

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
                        30, 24, 25, 15
                )
        );

        JLabel hospitalName =
                new JLabel("SMART HOSPITAL");

        hospitalName.setFont(
                new Font("Segoe UI", Font.BOLD, 19)
        );

        hospitalName.setForeground(Theme.WHITE);

        hospitalName.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle =
                new JLabel("Management System");

        subtitle.setFont(UIConstants.FONT_SUBTITLE);
        subtitle.setForeground(Theme.SECONDARY);

        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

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
                        0, 14, 10, 14
                )
        );

        for (String page : getAllowedPages()) {
            addNavigationButton(navigation, page);
        }

        JScrollPane scrollPane =
                new JScrollPane(navigation);

        scrollPane.setBorder(null);

        scrollPane.setHorizontalScrollBarPolicy(
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );

        scrollPane.setVerticalScrollBarPolicy(
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        scrollPane.getViewport().setBackground(Theme.NAVY);
        scrollPane.setBackground(Theme.NAVY);

        JScrollBar verticalBar =
                scrollPane.getVerticalScrollBar();

        verticalBar.setUnitIncrement(16);

        verticalBar.setPreferredSize(
                new Dimension(8, 0)
        );

        add(scrollPane, BorderLayout.CENTER);
    }

    private Set<String> getAllowedPages() {

        switch (userRole) {

            case ADMINISTRATOR:
                return Set.of(
                        "Dashboard",
                        "Patients",
                        "Appointments",
                        "Queue",
                        "Clinical",
                        "Pharmacy",
                        "Staff",
                        "Billing",
                        "Reports"
                );

            case DOCTOR:
                return Set.of(
                        "Dashboard",
                        "Patients",
                        "Appointments",
                        "Queue",
                        "Clinical"
                );

            case RECEPTIONIST:
                return Set.of(
                        "Dashboard",
                        "Patients",
                        "Appointments",
                        "Queue"
                );

            case PHARMACIST:
                return Set.of(
                        "Dashboard",
                        "Pharmacy"
                );

            case ACCOUNTANT:
                return Set.of(
                        "Dashboard",
                        "Billing",
                        "Reports"
                );

            default:
                return Set.of("Dashboard");
        }
    }

    private void addNavigationButton(
            JPanel parent,
            String name) {

        JButton button = new JButton(name);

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

        button.setPreferredSize(
                new Dimension(190, 46)
        );

        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        button.addMouseListener(
                new java.awt.event.MouseAdapter() {

                    @Override
                    public void mouseEntered(
                            java.awt.event.MouseEvent e) {

                        if (button != activeButton) {
                            button.setBackground(Theme.HOVER);
                        }
                    }

                    @Override
                    public void mouseExited(
                            java.awt.event.MouseEvent e) {

                        if (button != activeButton) {
                            button.setBackground(Theme.NAVY);
                        }
                    }
                }
        );

        button.addActionListener(e -> {

            setActiveButton(button);

            navigationListener.accept(name);
        });

        navigationButtons.put(name, button);

        parent.add(button);

        parent.add(Box.createVerticalStrut(7));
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

    public boolean canAccess(String pageName) {
        return navigationButtons.containsKey(pageName);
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