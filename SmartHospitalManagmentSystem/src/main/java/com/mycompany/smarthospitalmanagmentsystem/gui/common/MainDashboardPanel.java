package com.mycompany.smarthospitalmanagmentsystem.gui.common;

import com.mycompany.smarthospitalmanagmentsystem.facade.ReportsFacade;
import com.mycompany.smarthospitalmanagmentsystem.report.reportGUI.DashboardSnapshot;
import com.mycompany.smarthospitalmanagmentsystem.util.Result;
import com.mycompany.smarthospitalmanagmentsystem.gui.components.StatCard;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.Theme;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.UIConstants;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class MainDashboardPanel extends JPanel {

    private final ReportsFacade reportsFacade;

    private final StatCard patientsCard =
            new StatCard("Registered Patients", "0", Theme.PRIMARY);

    private final StatCard appointmentsCard =
            new StatCard("Today's Appointments", "0", Theme.SECONDARY);

    private final StatCard waitingCard =
            new StatCard("Waiting Patients", "0", Theme.WARNING);

    private final StatCard revenueCard =
            new StatCard("Today's Revenue", "0 EGP", Theme.SUCCESS);

    private final JLabel statusLabel =
            new JLabel("Loading dashboard...");

    private final JButton refreshButton =
            new JButton("Refresh");

    public MainDashboardPanel(ReportsFacade reportsFacade) {

        this.reportsFacade = reportsFacade;

        setLayout(new BorderLayout());

        setBackground(Theme.BACKGROUND);

        setBorder(BorderFactory.createEmptyBorder(
                24, 28, 24, 28
        ));

        createDashboard();

        loadDashboard();
    }


    private void createDashboard() {

        JPanel content = new JPanel();

        content.setLayout(
                new BoxLayout(content, BoxLayout.Y_AXIS)
        );

        content.setBackground(Theme.BACKGROUND);

        content.add(createHeader());

        content.add(Box.createVerticalStrut(25));

        content.add(createStatistics());

        content.add(Box.createVerticalStrut(25));

        content.add(createInformationPanel());

        add(content, BorderLayout.NORTH);
    }


    private JPanel createHeader() {

        JPanel panel =
                new JPanel(new BorderLayout());

        panel.setBackground(Theme.BACKGROUND);

        JPanel titlePanel = new JPanel();

        titlePanel.setLayout(
                new BoxLayout(titlePanel, BoxLayout.Y_AXIS)
        );

        titlePanel.setBackground(Theme.BACKGROUND);

        JLabel title = new JLabel("Hospital Overview");

        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);

        JLabel date = new JLabel(
                LocalDate.now().format(
                        DateTimeFormatter.ofPattern(
                                "EEEE, dd MMMM yyyy"
                        )
                )
        );

        date.setFont(UIConstants.FONT_SUBTITLE);
        date.setForeground(Theme.TEXT_SECONDARY);

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(date);

        refreshButton.addActionListener(
                e -> loadDashboard()
        );

        panel.add(titlePanel, BorderLayout.WEST);
        panel.add(refreshButton, BorderLayout.EAST);

        return panel;
    }


    private JPanel createStatistics() {

        JPanel panel =
                new JPanel(new GridLayout(1, 4, 16, 0));

        panel.setBackground(Theme.BACKGROUND);

        panel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 125)
        );

        panel.add(patientsCard);
        panel.add(appointmentsCard);
        panel.add(waitingCard);
        panel.add(revenueCard);

        return panel;
    }


    private JPanel createInformationPanel() {

        JPanel panel =
                new JPanel(new BorderLayout());

        panel.setBackground(Theme.WHITE);

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Theme.BORDER),
                        BorderFactory.createEmptyBorder(
                                20, 20, 20, 20
                        )
                )
        );

        JLabel title =
                new JLabel("Dashboard Information");

        title.setFont(UIConstants.FONT_MEDIUM);
        title.setForeground(Theme.TEXT_PRIMARY);

        statusLabel.setFont(UIConstants.FONT_REGULAR);
        statusLabel.setForeground(Theme.TEXT_SECONDARY);

        panel.add(title, BorderLayout.NORTH);
        panel.add(statusLabel, BorderLayout.CENTER);

        return panel;
    }


    public void loadDashboard() {

        refreshButton.setEnabled(false);

        Result<DashboardSnapshot> result =
                reportsFacade.getDashboard();

        refreshButton.setEnabled(true);

        if (result == null || !result.isOk()
                || result.getValue() == null) {

            statusLabel.setText(
                    "Unable to load dashboard information."
            );

            return;
        }

        DashboardSnapshot snapshot = result.getValue();

        patientsCard.setValue(
                String.valueOf(snapshot.registeredPatients())
        );

        appointmentsCard.setValue(
                String.valueOf(snapshot.todaysAppointments())
        );

        waitingCard.setValue(
                String.valueOf(snapshot.waitingPatients())
        );

        BigDecimal revenue = snapshot.revenueToday();

        revenueCard.setValue(
                (revenue == null ? "0" : revenue.toPlainString())
                        + " EGP"
        );

        int lowStock = snapshot.lowStock() == null
                ? 0
                : snapshot.lowStock().size();

        statusLabel.setText(
                "Dashboard updated successfully. "
                + "Low-stock medications: "
                + lowStock
                + "."
        );

        revalidate();
        repaint();
    }
}