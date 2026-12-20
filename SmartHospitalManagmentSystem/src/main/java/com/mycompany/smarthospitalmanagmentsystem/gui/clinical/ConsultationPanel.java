package com.mycompany.smarthospitalmanagmentsystem.gui.clinical;

import com.mycompany.smarthospitalmanagmentsystem.domain.clinical.Consultation;
import com.mycompany.smarthospitalmanagmentsystem.domain.clinical.ConsultationStatus;
import com.mycompany.smarthospitalmanagmentsystem.facade.ClinicalPharmacyFacade;
import com.mycompany.smarthospitalmanagmentsystem.gui.components.*;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.Theme;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.UIConstants;
import com.mycompany.smarthospitalmanagmentsystem.util.Result;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ConsultationPanel extends BasePanel {

    private final ClinicalPharmacyFacade facade;
    private final Consumer<Consultation> onOpenConsultation;

    private JTable consultationTable;
    private DefaultTableModel tableModel;

    private SearchBar searchBar;
    private JComboBox<String> statusFilter;

    private JLabel totalValue;
    private JLabel progressValue;
    private JLabel completedValue;

    private List<Consultation> consultations = new ArrayList<>();

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    public ConsultationPanel(
            ClinicalPharmacyFacade facade,
            Consumer<Consultation> onOpenConsultation) {

        super(
                "Clinical Consultations",
                "Manage patient consultations and clinical visits."
        );

        this.facade = facade;
        this.onOpenConsultation = onOpenConsultation;

        initializeComponents();
        loadConsultations();
    }

    private void initializeComponents() {

        createStatisticsSection();
        createSearchSection();
        createConsultationTable();
    }

    // ---------------- STATISTICS ----------------

    private void createStatisticsSection() {

        JPanel statisticsPanel = new JPanel(
                new GridLayout(1, 3, UIConstants.COMPONENT_GAP, 0)
        );

        statisticsPanel.setBackground(Theme.BACKGROUND);

        totalValue = new JLabel("0");
        progressValue = new JLabel("0");
        completedValue = new JLabel("0");

        statisticsPanel.add(
                createStatisticCard("Total Consultations", totalValue)
        );

        statisticsPanel.add(
                createStatisticCard("In Progress", progressValue)
        );

        statisticsPanel.add(
                createStatisticCard("Completed", completedValue)
        );

        addSection(statisticsPanel);
    }

    private JPanel createStatisticCard(String title, JLabel value) {

        JPanel card = new JPanel(new BorderLayout(0, 12));

        card.setBackground(Theme.WHITE);

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(UIConstants.FONT_SUBTITLE);
        titleLabel.setForeground(Theme.TEXT_SECONDARY);

        value.setFont(new Font("Segoe UI", Font.BOLD, 27));
        value.setForeground(Theme.TEXT_PRIMARY);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);

        return card;
    }

    // ---------------- SEARCH AND FILTER ----------------

    private void createSearchSection() {

        JPanel searchPanel = new JPanel(new BorderLayout(12, 0));

        searchPanel.setBackground(Theme.BACKGROUND);

        searchBar = new SearchBar(
                "Search by consultation or patient ID..."
        );

        statusFilter = new JComboBox<>(new String[]{
                "All Statuses",
                "In Progress",
                "Completed"
        });

        statusFilter.setFont(UIConstants.FONT_REGULAR);

        statusFilter.addActionListener(
                e -> filterConsultations()
        );

        searchBar.getSearchField().getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {

                    @Override
                    public void insertUpdate(
                            javax.swing.event.DocumentEvent e) {
                        filterConsultations();
                    }

                    @Override
                    public void removeUpdate(
                            javax.swing.event.DocumentEvent e) {
                        filterConsultations();
                    }

                    @Override
                    public void changedUpdate(
                            javax.swing.event.DocumentEvent e) {
                        filterConsultations();
                    }
                }
        );

        JButton refreshButton = new JButton("Refresh");

        refreshButton.addActionListener(
                e -> loadConsultations()
        );

        JPanel rightPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0)
        );

        rightPanel.setBackground(Theme.BACKGROUND);

        rightPanel.add(statusFilter);
        rightPanel.add(refreshButton);

        searchPanel.add(searchBar, BorderLayout.CENTER);
        searchPanel.add(rightPanel, BorderLayout.EAST);

        addSection(searchPanel);
    }

    // ---------------- CONSULTATION TABLE ----------------

    private void createConsultationTable() {

        String[] columns = {
                "Consultation ID",
                "Appointment ID",
                "Patient ID",
                "Doctor ID",
                "Date",
                "Chief Complaint",
                "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        consultationTable = new JTable(tableModel);

        consultationTable.setRowHeight(42);
        consultationTable.setFont(UIConstants.FONT_REGULAR);

        consultationTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        consultationTable.setShowGrid(false);
        consultationTable.setIntercellSpacing(
                new Dimension(0, 0)
        );

        consultationTable.getTableHeader().setFont(
                UIConstants.FONT_MEDIUM
        );

        consultationTable.getTableHeader().setBackground(
                Theme.WHITE
        );

        consultationTable.getTableHeader().setForeground(
                Theme.TEXT_SECONDARY
        );

        consultationTable.getTableHeader().setPreferredSize(
                new Dimension(0, 42)
        );

        JScrollPane scrollPane = new JScrollPane(consultationTable);

        scrollPane.setBorder(
                BorderFactory.createLineBorder(Theme.BORDER)
        );

        scrollPane.getViewport().setBackground(Theme.WHITE);

        JPanel tablePanel = new JPanel(new BorderLayout());

        tablePanel.setBackground(Theme.WHITE);

        tablePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel tableTitle = new JLabel("Consultation Records");

        tableTitle.setFont(UIConstants.FONT_MEDIUM);
        tableTitle.setForeground(Theme.TEXT_PRIMARY);

        tableTitle.setBorder(
                BorderFactory.createEmptyBorder(0, 0, 15, 0)
        );

        tablePanel.add(tableTitle, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        JButton openButton = new JButton("Open Consultation");

        openButton.addActionListener(
                e -> openSelectedConsultation()
        );

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        buttonPanel.setBackground(Theme.WHITE);
        buttonPanel.add(openButton);

        tablePanel.add(buttonPanel, BorderLayout.SOUTH);

        addSection(tablePanel);
    }

    // ---------------- LOAD CONSULTATIONS ----------------

    /** Reload records whenever the Clinical page is opened. */
    public void refreshData() {
        loadConsultations();
    }

    private void loadConsultations() {

        Result<List<Consultation>> result =
                facade.getAllConsultations();

        if (!result.isOk()) {

            MessageDialog.showError(
                    this,
                    "Loading Error",
                    "Unable to load consultations."
            );

            return;
        }

        consultations = result.getValue();

        updateStatistics();
        filterConsultations();
    }

    // ---------------- UPDATE STATISTICS ----------------

    private void updateStatistics() {

        int total = consultations.size();

        int inProgress = 0;
        int completed = 0;

        for (Consultation consultation : consultations) {

            if (consultation.getStatus()
                    == ConsultationStatus.IN_PROGRESS) {

                inProgress++;

            } else if (consultation.getStatus()
                    == ConsultationStatus.COMPLETED) {

                completed++;
            }
        }

        totalValue.setText(String.valueOf(total));
        progressValue.setText(String.valueOf(inProgress));
        completedValue.setText(String.valueOf(completed));
    }

    // ---------------- FILTER ----------------

    private void filterConsultations() {

        tableModel.setRowCount(0);

        String query = searchBar.getSearchText().toLowerCase();

        String selectedStatus =
                (String) statusFilter.getSelectedItem();

        for (Consultation consultation : consultations) {

            boolean matchesSearch =
                    consultation.getConsultationId()
                            .toLowerCase().contains(query)

                    || consultation.getAppointmentId()
                            .toLowerCase().contains(query)

                    || consultation.getPatientId()
                            .toLowerCase().contains(query)

                    || consultation.getDoctorId()
                            .toLowerCase().contains(query);

            boolean matchesStatus = true;

            if ("In Progress".equals(selectedStatus)) {

                matchesStatus =
                        consultation.getStatus()
                                == ConsultationStatus.IN_PROGRESS;

            } else if ("Completed".equals(selectedStatus)) {

                matchesStatus =
                        consultation.getStatus()
                                == ConsultationStatus.COMPLETED;
            }

            if (matchesSearch && matchesStatus) {

                tableModel.addRow(new Object[]{

                        consultation.getConsultationId(),

                        consultation.getAppointmentId(),

                        consultation.getPatientId(),

                        consultation.getDoctorId(),

                        consultation.getConsultationDate()
                                .format(DATE_FORMAT),

                        consultation.getChiefComplaint(),

                        consultation.getStatus()
                                .name().replace("_", " ")
                });
            }
        }
    }

    // ---------------- OPEN CONSULTATION ----------------

    private void openSelectedConsultation() {

        int selectedRow = consultationTable.getSelectedRow();

        if (selectedRow == -1) {

            MessageDialog.showInfo(
                    this,
                    "No Selection",
                    "Please select a consultation first."
            );

            return;
        }

        int modelRow =
                consultationTable.convertRowIndexToModel(selectedRow);

        String consultationId = tableModel.getValueAt(
                modelRow, 0
        ).toString();

        Result<Consultation> result =
                facade.getConsultationById(consultationId);

        if (!result.isOk()) {

            MessageDialog.showError(
                    this,
                    "Error",
                    "Unable to retrieve consultation details."
            );

            return;
        }

        Consultation consultation = result.getValue();

        // Send the selected consultation to MainFrame.
        onOpenConsultation.accept(consultation);
    }
}