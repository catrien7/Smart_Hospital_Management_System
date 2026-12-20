package com.mycompany.smarthospitalmanagmentsystem.gui.common;

import com.mycompany.smarthospitalmanagmentsystem.gui.components.StatCard;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.Theme;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.UIConstants;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class MainDashboardPanel extends JPanel {

    public MainDashboardPanel() {

        setLayout(new BorderLayout());

        setBackground(Theme.BACKGROUND);

        setBorder(BorderFactory.createEmptyBorder(
                24, 28, 24, 28
        ));

      
        JPanel dashboardContent = new JPanel();

        dashboardContent.setLayout(new BoxLayout(
                dashboardContent, BoxLayout.Y_AXIS
        ));

        dashboardContent.setBackground(Theme.BACKGROUND);

   
        dashboardContent.add(createWelcomeSection());

        dashboardContent.add(Box.createVerticalStrut(25));

        dashboardContent.add(createStatisticsSection());

        dashboardContent.add(Box.createVerticalStrut(25));

        dashboardContent.add(createInformationSection());

        add(dashboardContent, BorderLayout.NORTH);
    }

    

    private JPanel createWelcomeSection() {

        JPanel panel = new JPanel(new BorderLayout());

        panel.setBackground(Theme.BACKGROUND);

        JLabel welcome = new JLabel("Hospital Overview");

        welcome.setFont(UIConstants.FONT_TITLE);
        welcome.setForeground(Theme.TEXT_PRIMARY);

        String date = LocalDate.now().format(
                DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy")
        );

        JLabel dateLabel = new JLabel(date);

        dateLabel.setFont(UIConstants.FONT_SUBTITLE);
        dateLabel.setForeground(Theme.TEXT_SECONDARY);

        JPanel textPanel = new JPanel();

        textPanel.setLayout(new BoxLayout(
                textPanel, BoxLayout.Y_AXIS
        ));

        textPanel.setBackground(Theme.BACKGROUND);

        textPanel.add(welcome);

        textPanel.add(Box.createVerticalStrut(6));

        textPanel.add(dateLabel);

        panel.add(textPanel, BorderLayout.WEST);

        return panel;
    }

  

    private JPanel createStatisticsSection() {

        JPanel panel = new JPanel(new GridLayout(1, 4, 16, 0));

        panel.setBackground(Theme.BACKGROUND);

        panel.setMaximumSize(new Dimension(
                Integer.MAX_VALUE, 125
        ));

        StatCard patientsCard = new StatCard(
                "Total Patients",
                "245",
                Theme.PRIMARY
        );

        StatCard appointmentsCard = new StatCard(
                "Today's Appointments",
                "38",
                Theme.SECONDARY
        );

        StatCard waitingCard = new StatCard(
                "Waiting Patients",
                "12",
                Theme.WARNING
        );

        StatCard revenueCard = new StatCard(
                "Today's Revenue",
                "12,500 EGP",
                Theme.PRIMARY
        );

        panel.add(patientsCard);
        panel.add(appointmentsCard);
        panel.add(waitingCard);
        panel.add(revenueCard);

        return panel;
    }


    private JPanel createInformationSection() {

        JPanel panel = new JPanel(new GridLayout(1, 2, 20, 0));

        panel.setBackground(Theme.BACKGROUND);

        panel.add(createAppointmentsPanel());

        panel.add(createLowStockPanel());

        return panel;
    }

  

    private JPanel createAppointmentsPanel() {

        JPanel panel = createWhitePanel();

        panel.setLayout(new BorderLayout(0, 15));

        JLabel title = new JLabel("Today's Appointments");

        title.setFont(UIConstants.FONT_MEDIUM);
        title.setForeground(Theme.TEXT_PRIMARY);

        String[] columns = {
            "Patient",
            "Doctor",
            "Time",
            "Status"
        };

        Object[][] data = {
            {"Ahmed Hassan", "Dr. Ali", "09:00 AM", "Booked"},
            {"Sara Mohamed", "Dr. Mona", "10:00 AM", "Completed"},
            {"Omar Ahmed", "Dr. Ali", "11:00 AM", "Booked"},
            {"Mariam Adel", "Dr. Hany", "12:00 PM", "Waiting"}
        };

        DefaultTableModel model = new DefaultTableModel(
                data, columns
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);

        table.setRowHeight(38);

        table.setFont(UIConstants.FONT_REGULAR);

        table.setForeground(Theme.TEXT_PRIMARY);

        table.setBackground(Theme.WHITE);

        table.setShowGrid(false);

        table.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader header = table.getTableHeader();

        header.setFont(UIConstants.FONT_MEDIUM);

        header.setBackground(Theme.BACKGROUND);

        header.setForeground(Theme.TEXT_SECONDARY);

        header.setPreferredSize(new Dimension(0, 40));

        JScrollPane scrollPane = new JScrollPane(table);

        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        scrollPane.getViewport().setBackground(Theme.WHITE);

        panel.add(title, BorderLayout.NORTH);

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }


    private JPanel createLowStockPanel() {

        JPanel panel = createWhitePanel();

        panel.setLayout(new BorderLayout(0, 15));

        JLabel title = new JLabel("Pharmacy Alerts");

        title.setFont(UIConstants.FONT_MEDIUM);

        title.setForeground(Theme.TEXT_PRIMARY);

        JPanel itemsPanel = new JPanel();

        itemsPanel.setLayout(new BoxLayout(
                itemsPanel, BoxLayout.Y_AXIS
        ));

        itemsPanel.setBackground(Theme.WHITE);

        itemsPanel.add(createStockItem(
                "Paracetamol",
                "5 units remaining",
                Theme.ERROR
        ));

        itemsPanel.add(Box.createVerticalStrut(15));

        itemsPanel.add(createStockItem(
                "Amoxicillin",
                "8 units remaining",
                Theme.WARNING
        ));

        itemsPanel.add(Box.createVerticalStrut(15));

        itemsPanel.add(createStockItem(
                "Ibuprofen",
                "3 units remaining",
                Theme.ERROR
        ));

        panel.add(title, BorderLayout.NORTH);

        panel.add(itemsPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createStockItem(
            String medication,
            String quantity,
            Color statusColor) {

        JPanel panel = new JPanel(new BorderLayout());

        panel.setBackground(Theme.WHITE);

        JLabel nameLabel = new JLabel(medication);

        nameLabel.setFont(UIConstants.FONT_MEDIUM);

        nameLabel.setForeground(Theme.TEXT_PRIMARY);

        JLabel quantityLabel = new JLabel(quantity);

        quantityLabel.setFont(UIConstants.FONT_SUBTITLE);

        quantityLabel.setForeground(statusColor);

        panel.add(nameLabel, BorderLayout.NORTH);

        panel.add(quantityLabel, BorderLayout.SOUTH);

        return panel;
    }

   
    private JPanel createWhitePanel() {

        JPanel panel = new JPanel();

        panel.setBackground(Theme.WHITE);

        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        return panel;
    }
}