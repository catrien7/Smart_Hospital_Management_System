package com.mycompany.smarthospitalmanagmentsystem.gui.patients;

import javax.swing.*;
import java.awt.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import com.mycompany.smarthospitalmanagmentsystem.domain.people.patient.Patient;
import com.mycompany.smarthospitalmanagmentsystem.facade.PatientFacade;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.Theme;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.UIConstants;


public class viewPatientsPanel extends JPanel {

    private final PatientFacade patientFacade;

    private DefaultTableModel tableModel;

    private JPanel contentPanel;
    private CardLayout contentLayout;

    private AddPatientPanel addPatientPanel;

    public viewPatientsPanel(PatientFacade patientFacade) {

        this.patientFacade = patientFacade;

        // Main Panel
        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);

        setBorder(BorderFactory.createEmptyBorder(
            UIConstants.MAIN_PADDING,
            UIConstants.MAIN_PADDING,
            UIConstants.MAIN_PADDING,
            UIConstants.MAIN_PADDING
        ));

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(
            new BoxLayout(headerPanel, BoxLayout.Y_AXIS)
        );

        JLabel titleLabel = new JLabel("View patients");
        titleLabel.setFont(UIConstants.FONT_TITLE);
        titleLabel.setForeground(Theme.TEXT_PRIMARY);

        headerPanel.add(titleLabel);
        headerPanel.setBackground(Theme.BACKGROUND);

        // Toolbar
        JPanel toolbarPanel = new JPanel(
            new BorderLayout(16, 0)
        );

        toolbarPanel.setBackground(Theme.BACKGROUND);

        JButton addbutton = new JButton("Add");

        addbutton.setFocusable(false);
        addbutton.setBackground(Theme.PRIMARY);
        addbutton.setForeground(Theme.WHITE);
        addbutton.setFont(UIConstants.FONT_MEDIUM);
        addbutton.setOpaque(true);
        addbutton.setBorderPainted(false);
        addbutton.setPreferredSize(new Dimension(130, 40));

        JTextField searchField = new JTextField(20);

        toolbarPanel.add(searchField, BorderLayout.CENTER);
        toolbarPanel.add(addbutton, BorderLayout.EAST);

        // Top Panel
        JPanel topPanel = new JPanel();

        topPanel.setLayout(
            new BoxLayout(topPanel, BoxLayout.Y_AXIS)
        );

        topPanel.add(headerPanel);
        topPanel.add(toolbarPanel);
        topPanel.add(Box.createVerticalStrut(20));

        topPanel.setBackground(Theme.BACKGROUND);

        add(topPanel, BorderLayout.NORTH);

        // Card Layout
        contentLayout = new CardLayout();
        contentPanel = new JPanel(contentLayout);

        contentPanel.setBackground(Theme.BACKGROUND);

        add(contentPanel, BorderLayout.CENTER);

        // Table Model
        String[] columns = {
            "Patient ID", "Name", "Age", "Phone"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // Patients Table
        JTable patientsTable = new JTable(tableModel);

        patientsTable.setFont(UIConstants.FONT_REGULAR);
        patientsTable.setForeground(Theme.TEXT_PRIMARY);
        patientsTable.setBackground(Theme.CARD_BACKGROUND);
        patientsTable.setRowHeight(40);
        patientsTable.setSelectionBackground(Theme.PRIMARY);
        patientsTable.setSelectionForeground(Theme.WHITE);
        patientsTable.setGridColor(Theme.BORDER);

        JTableHeader header = patientsTable.getTableHeader();

        header.setFont(UIConstants.FONT_MEDIUM);
        header.setBackground(Theme.NAVY);
        header.setForeground(Theme.WHITE);
        header.setPreferredSize(new Dimension(0, 45));

        JScrollPane patientsScroll = new JScrollPane(patientsTable);

        // Add Table Card
        contentPanel.add(patientsScroll, "TABLE");

        // Add Patient Card
        addPatientPanel = new AddPatientPanel(patientFacade);

        contentPanel.add(addPatientPanel, "ADD_PATIENT");

        // Add Button Action
        addbutton.addActionListener(e ->
            contentLayout.show(contentPanel, "ADD_PATIENT")
        );

        // Cancel Button Action
        addPatientPanel.getCancelButton().addActionListener(e ->
            contentLayout.show(contentPanel, "TABLE")
        );

        // Successful Addition Callback
        addPatientPanel.setOnPatientAdded(() -> {
            loadPatientsIntoTable();
            contentLayout.show(contentPanel, "TABLE");
        });

        // Initial Display
        contentLayout.show(contentPanel, "TABLE");

        // Load Patients
        loadPatientsIntoTable();
    }

    private void loadPatientsIntoTable() {

        tableModel.setRowCount(0);

        java.util.List<Patient> loaded =
            patientFacade.getAllPatients();

        for (Patient p : loaded) {

            tableModel.addRow(new Object[]{
                p.getPatientId(),
                p.getName(),
                p.getAge(),
                p.getPhoneNumber()
            });
        }
    }
}
