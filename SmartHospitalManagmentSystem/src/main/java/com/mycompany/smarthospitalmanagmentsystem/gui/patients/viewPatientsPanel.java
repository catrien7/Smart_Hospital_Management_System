package com.mycompany.smarthospitalmanagmentsystem.gui.patients;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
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
    private final JTextField searchField = new JTextField(20);
    private List<Patient> allPatients = new ArrayList<>();
    private final JPanel contentPanel;
    private final CardLayout contentLayout;
    private final AddPatientPanel addPatientPanel;

    public viewPatientsPanel(PatientFacade patientFacade) {
        this.patientFacade = patientFacade;

        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(
                UIConstants.MAIN_PADDING, UIConstants.MAIN_PADDING,
                UIConstants.MAIN_PADDING, UIConstants.MAIN_PADDING));

        JLabel titleLabel = new JLabel("View patients");
        titleLabel.setFont(UIConstants.FONT_TITLE);
        titleLabel.setForeground(Theme.TEXT_PRIMARY);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Theme.BACKGROUND);
        headerPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel toolbarPanel = new JPanel(new BorderLayout(16, 0));
        toolbarPanel.setBackground(Theme.BACKGROUND);

        searchField.setFont(UIConstants.FONT_REGULAR);
        searchField.setToolTipText("Search by patient ID, name or phone number");
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));

        JButton addButton = new JButton("Add");
        addButton.setFocusable(false);
        addButton.setBackground(Theme.PRIMARY);
        addButton.setForeground(Theme.WHITE);
        addButton.setFont(UIConstants.FONT_MEDIUM);
        addButton.setOpaque(true);
        addButton.setBorderPainted(false);
        addButton.setPreferredSize(new Dimension(130, 40));

        toolbarPanel.add(searchField, BorderLayout.CENTER);
        toolbarPanel.add(addButton, BorderLayout.EAST);

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setBackground(Theme.BACKGROUND);
        topPanel.add(headerPanel);
        topPanel.add(Box.createVerticalStrut(15));
        topPanel.add(toolbarPanel);
        topPanel.add(Box.createVerticalStrut(20));
        add(topPanel, BorderLayout.NORTH);

        contentLayout = new CardLayout();
        contentPanel = new JPanel(contentLayout);
        contentPanel.setBackground(Theme.BACKGROUND);
        add(contentPanel, BorderLayout.CENTER);

        String[] columns = {"Patient ID", "Name", "Age", "Phone"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable patientsTable = new JTable(tableModel);
        patientsTable.setFont(UIConstants.FONT_REGULAR);
        patientsTable.setForeground(Theme.TEXT_PRIMARY);
        patientsTable.setBackground(Theme.CARD_BACKGROUND);
        patientsTable.setRowHeight(40);
        patientsTable.setSelectionBackground(Theme.PRIMARY);
        patientsTable.setSelectionForeground(Theme.WHITE);
        patientsTable.setGridColor(Theme.BORDER);

        JTableHeader tableHeader = patientsTable.getTableHeader();
        tableHeader.setFont(UIConstants.FONT_MEDIUM);
        tableHeader.setBackground(Theme.NAVY);
        tableHeader.setForeground(Theme.WHITE);
        tableHeader.setPreferredSize(new Dimension(0, 45));

        contentPanel.add(new JScrollPane(patientsTable), "TABLE");

        addPatientPanel = new AddPatientPanel(patientFacade);
        contentPanel.add(addPatientPanel, "ADD_PATIENT");

        addButton.addActionListener(e -> contentLayout.show(contentPanel, "ADD_PATIENT"));
        addPatientPanel.getCancelButton().addActionListener(
                e -> contentLayout.show(contentPanel, "TABLE"));

        addPatientPanel.setOnPatientAdded(() -> {
            reloadPatients();
            searchField.setText("");
            contentLayout.show(contentPanel, "TABLE");
        });

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filterPatients(); }
            public void removeUpdate(DocumentEvent e) { filterPatients(); }
            public void changedUpdate(DocumentEvent e) { filterPatients(); }
        });

        contentLayout.show(contentPanel, "TABLE");
        reloadPatients();
    }

    private void reloadPatients() {
        allPatients = patientFacade.getAllPatients();
        filterPatients();
    }

    private void filterPatients() {
        String query = searchField.getText().trim().toLowerCase();
        tableModel.setRowCount(0);

        for (Patient patient : allPatients) {
            boolean matches = query.isEmpty()
                    || safe(patient.getPatientId()).contains(query)
                    || safe(patient.getName()).contains(query)
                    || safe(patient.getPhoneNumber()).contains(query);

            if (matches) {
                tableModel.addRow(new Object[]{
                    patient.getPatientId(),
                    patient.getName(),
                    patient.getAge(),
                    patient.getPhoneNumber()
                });
            }
        }
    }

    private String safe(String value) {
        return value == null ? "" : value.toLowerCase();
    }
}
