package com.mycompany.smarthospitalmanagmentsystem.gui.patients;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener.*;

import javax.swing.event.DocumentListener;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import com.mycompany.smarthospitalmanagmentsystem.domain.people.patient.Patient;
import com.mycompany.smarthospitalmanagmentsystem.facade.PatientFacade;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.Theme;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.UIConstants;

public class viewPatientsPanel extends JPanel {

    private final PatientFacade patientFacade;

    private final DefaultTableModel tableModel;

    private final JTextField searchField =
            new JTextField(20);

    private final JLabel resultLabel =
            new JLabel(" ");

    private List<Patient> allPatients =
            new ArrayList<>();

    private final JPanel contentPanel;

    private final CardLayout contentLayout;

    private final AddPatientPanel addPatientPanel;

    private final JButton addButton;

    private final JButton clearButton;

    private final JButton refreshButton;

    public viewPatientsPanel(
            PatientFacade patientFacade) {

        this(patientFacade, true);
    }

    public viewPatientsPanel(
            PatientFacade patientFacade,
            boolean canAddPatients) {

        this.patientFacade = patientFacade;

        setLayout(new BorderLayout());

        setBackground(Theme.BACKGROUND);

        setBorder(
                BorderFactory.createEmptyBorder(
                        UIConstants.MAIN_PADDING,
                        UIConstants.MAIN_PADDING,
                        UIConstants.MAIN_PADDING,
                        UIConstants.MAIN_PADDING
                )
        );

        // =========================
        // HEADER
        // =========================

        JLabel titleLabel =
                new JLabel("Patients");

        titleLabel.setFont(UIConstants.FONT_TITLE);

        titleLabel.setForeground(Theme.TEXT_PRIMARY);

        JLabel subtitle =
                new JLabel("Search and manage patient records");

        subtitle.setFont(UIConstants.FONT_SUBTITLE);

        subtitle.setForeground(Theme.TEXT_SECONDARY);

        JPanel headerPanel =
                new JPanel();

        headerPanel.setLayout(
                new BoxLayout(headerPanel, BoxLayout.Y_AXIS)
        );

        headerPanel.setBackground(Theme.BACKGROUND);

        headerPanel.add(titleLabel);

        headerPanel.add(Box.createVerticalStrut(5));

        headerPanel.add(subtitle);

        // =========================
        // SEARCH BAR
        // =========================

        searchField.setFont(UIConstants.FONT_REGULAR);

        searchField.setToolTipText(
                "Search by patient ID, name or phone number"
        );

        searchField.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                Theme.BORDER
                        ),
                        BorderFactory.createEmptyBorder(
                                8, 10, 8, 10
                        )
                )
        );

        clearButton = new JButton("Clear");

        refreshButton = new JButton("Refresh");

        addButton = new JButton("Add Patient");

        styleButton(clearButton);

        styleButton(refreshButton);

        styleButton(addButton);

        JPanel searchActions =
                new JPanel(new FlowLayout(
                        FlowLayout.RIGHT, 8, 0
                ));

        searchActions.setBackground(Theme.BACKGROUND);

        searchActions.add(clearButton);

        searchActions.add(refreshButton);

        if (canAddPatients) {
            searchActions.add(addButton);
        }

        JPanel toolbarPanel =
                new JPanel(new BorderLayout(10, 0));

        toolbarPanel.setBackground(Theme.BACKGROUND);

        toolbarPanel.add(
                searchField,
                BorderLayout.CENTER
        );

        toolbarPanel.add(
                searchActions,
                BorderLayout.EAST
        );

        // =========================
        // TOP PANEL
        // =========================

        JPanel topPanel = new JPanel();

        topPanel.setLayout(
                new BoxLayout(topPanel, BoxLayout.Y_AXIS)
        );

        topPanel.setBackground(Theme.BACKGROUND);

        topPanel.add(headerPanel);

        topPanel.add(Box.createVerticalStrut(18));

        topPanel.add(toolbarPanel);

        topPanel.add(Box.createVerticalStrut(12));

        resultLabel.setFont(UIConstants.FONT_SUBTITLE);

        resultLabel.setForeground(Theme.TEXT_SECONDARY);

        topPanel.add(resultLabel);

        topPanel.add(Box.createVerticalStrut(12));

        add(topPanel, BorderLayout.NORTH);

        // =========================
        // TABLE
        // =========================

        contentLayout = new CardLayout();

        contentPanel = new JPanel(contentLayout);

        contentPanel.setBackground(Theme.BACKGROUND);

        add(contentPanel, BorderLayout.CENTER);

        String[] columns = {
                "Patient ID",
                "Name",
                "Age",
                "Phone"
        };

        tableModel = new DefaultTableModel(
                columns,
                0
        ) {

            @Override
            public boolean isCellEditable(
                    int row,
                    int column) {

                return false;
            }
        };

        JTable patientsTable =
                new JTable(tableModel);

        patientsTable.setFont(UIConstants.FONT_REGULAR);

        patientsTable.setForeground(Theme.TEXT_PRIMARY);

        patientsTable.setBackground(
                Theme.CARD_BACKGROUND
        );

        patientsTable.setRowHeight(40);

        patientsTable.setSelectionBackground(
                Theme.PRIMARY
        );

        patientsTable.setSelectionForeground(
                Theme.WHITE
        );

        patientsTable.setGridColor(Theme.BORDER);

        patientsTable.setAutoCreateRowSorter(true);

        JTableHeader tableHeader =
                patientsTable.getTableHeader();

        tableHeader.setFont(UIConstants.FONT_MEDIUM);

        tableHeader.setBackground(Theme.NAVY);

        tableHeader.setForeground(Theme.WHITE);

        tableHeader.setPreferredSize(
                new Dimension(0, 45)
        );

        JScrollPane tableScroll =
                new JScrollPane(patientsTable);

        contentPanel.add(tableScroll, "TABLE");

        // =========================
        // ADD PATIENT PANEL
        // =========================

        addPatientPanel =
                new AddPatientPanel(patientFacade);

        contentPanel.add(
                addPatientPanel,
                "ADD_PATIENT"
        );

        if (canAddPatients) {

            addButton.addActionListener(e ->
                    contentLayout.show(
                            contentPanel,
                            "ADD_PATIENT"
                    )
            );

            addPatientPanel.getCancelButton()
                    .addActionListener(e ->
                            contentLayout.show(
                                    contentPanel,
                                    "TABLE"
                            )
                    );

            addPatientPanel.setOnPatientAdded(() -> {

                reloadPatients();

                searchField.setText("");

                contentLayout.show(
                        contentPanel,
                        "TABLE"
                );
            });
        }

        // =========================
        // SEARCH LISTENER
        // =========================

        searchField.getDocument().addDocumentListener(
                new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        filterPatients();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        filterPatients();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        filterPatients();
                    }
                }
        );

        clearButton.addActionListener(e -> {
            searchField.setText("");
            searchField.requestFocusInWindow();
        });

        refreshButton.addActionListener(e ->
                reloadPatients()
        );

        contentLayout.show(contentPanel, "TABLE");

        reloadPatients();
    }

    private void styleButton(JButton button) {

        button.setFocusable(false);

        button.setFont(UIConstants.FONT_MEDIUM);

        button.setBackground(Theme.PRIMARY);

        button.setForeground(Theme.WHITE);

        button.setOpaque(true);

        button.setBorderPainted(false);

        button.setPreferredSize(
                new Dimension(110, 40)
        );
    }

    private void reloadPatients() {

        try {

            allPatients =
                    patientFacade.getAllPatients();

            if (allPatients == null) {
                allPatients = new ArrayList<>();
            }

            filterPatients();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not load patients:\n" + e.getMessage(),
                    "Loading Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void filterPatients() {

        String query =
                searchField.getText()
                        .trim()
                        .toLowerCase();

        tableModel.setRowCount(0);

        int matches = 0;

        for (Patient patient : allPatients) {

            boolean matchesQuery =
                    query.isEmpty()
                    || safe(patient.getPatientId()).contains(query)
                    || safe(patient.getName()).contains(query)
                    || safe(patient.getPhoneNumber()).contains(query);

            if (matchesQuery) {

                tableModel.addRow(
                        new Object[]{
                                patient.getPatientId(),
                                patient.getName(),
                                patient.getAge(),
                                patient.getPhoneNumber()
                        }
                );

                matches++;
            }
        }

        if (matches == 0) {

            resultLabel.setText(
                    "No patients found."
            );

        } else {

            resultLabel.setText(
                    "Showing " + matches
                    + " patient(s)"
            );
        }
    }

    private String safe(String value) {

        return value == null
                ? ""
                : value.toLowerCase();
    }
}