
package com.mycompany.smarthospitalmanagmentsystem.gui.clinical;

import com.mycompany.smarthospitalmanagmentsystem.domain.clinical.*;
import com.mycompany.smarthospitalmanagmentsystem.facade.ClinicalPharmacyFacade;
import com.mycompany.smarthospitalmanagmentsystem.gui.components.BasePanel;
import com.mycompany.smarthospitalmanagmentsystem.gui.components.MessageDialog;
import com.mycompany.smarthospitalmanagmentsystem.gui.components.ConfirmationDialog;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.Theme;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.UIConstants;
import com.mycompany.smarthospitalmanagmentsystem.staff.User;
import com.mycompany.smarthospitalmanagmentsystem.util.Result;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

public class ConsultationWorkspacePanel extends BasePanel {

    private final ClinicalPharmacyFacade facade;
    private final Consultation consultation;
    private final User currentUser;
    private final Runnable onBack;

    private JTextArea notesArea;

    private JComboBox<TestType> testTypeCombo;
    private JTextArea testDescriptionArea;

    private JTable testTable;
    private DefaultTableModel testTableModel;

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    public ConsultationWorkspacePanel(
            ClinicalPharmacyFacade facade,
            Consultation consultation,
            User currentUser,
            Runnable onBack) {

        super(
                "Consultation Workspace",
                "Review patient information and manage clinical activities."
        );

        this.facade = Objects.requireNonNull(facade);
        this.consultation = Objects.requireNonNull(consultation);
        this.currentUser = Objects.requireNonNull(currentUser);
        this.onBack = onBack == null ? () -> {} : onBack;

        initializeComponents();
        loadTestRequests();
    }

    // ---------------- INITIALIZATION ----------------

    private void initializeComponents() {

        createHeaderActions();
        createPatientInformationSection();
        createVitalSignsSection();
        createClinicalNotesSection();
        createMedicalRecordSection();
        createTestRequestSection();
        createCompleteConsultationSection();
    }

    // ---------------- HEADER ACTIONS ----------------

    private void createHeaderActions() {

        JPanel panel = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

        panel.setBackground(Theme.BACKGROUND);

        JButton backButton = new JButton("Back to Consultations");

        backButton.addActionListener(e -> onBack.run());

        panel.add(backButton);

        addSection(panel);
    }

    // ---------------- PATIENT INFORMATION ----------------

    private void createPatientInformationSection() {

        JPanel card = createCard();

        card.setLayout(new GridLayout(0, 2, 20, 12));

        addInformation(
                card,
                "Consultation ID",
                consultation.getConsultationId()
        );

        addInformation(
                card,
                "Appointment ID",
                consultation.getAppointmentId()
        );

        addInformation(
                card,
                "Patient ID",
                consultation.getPatientId()
        );

        addInformation(
                card,
                "Doctor ID",
                consultation.getDoctorId()
        );

        addInformation(
                card,
                "Consultation Date",
                consultation.getConsultationDate().format(DATE_FORMAT)
        );

        addInformation(
                card,
                "Status",
                consultation.getStatus().name().replace("_", " ")
        );

        addInformation(
                card,
                "Chief Complaint",
                consultation.getChiefComplaint()
        );

        addSection(card);
    }

    private void addInformation(
            JPanel panel,
            String title,
            String value) {

        JPanel information = new JPanel();

        information.setLayout(new BoxLayout(
                information,
                BoxLayout.Y_AXIS
        ));

        information.setBackground(Theme.WHITE);

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(UIConstants.FONT_SUBTITLE);
        titleLabel.setForeground(Theme.TEXT_SECONDARY);

        JLabel valueLabel = new JLabel(
                value == null || value.isBlank()
                        ? "Not recorded"
                        : value
        );

        valueLabel.setFont(UIConstants.FONT_MEDIUM);
        valueLabel.setForeground(Theme.TEXT_PRIMARY);

        information.add(titleLabel);
        information.add(Box.createVerticalStrut(5));
        information.add(valueLabel);

        panel.add(information);
    }

    // ---------------- VITAL SIGNS ----------------

    private void createVitalSignsSection() {

        JPanel card = createCard();

        card.setLayout(new BorderLayout());

        JLabel title = createSectionTitle("Vital Signs");

        card.add(title, BorderLayout.NORTH);

        VitalSigns vitalSigns = consultation.getVitalSigns();

        if (vitalSigns == null) {

            JLabel emptyLabel = new JLabel(
                    "No vital signs have been recorded."
            );

            emptyLabel.setFont(UIConstants.FONT_REGULAR);
            emptyLabel.setForeground(Theme.TEXT_SECONDARY);

            card.add(emptyLabel, BorderLayout.CENTER);

        } else {

            JPanel values = new JPanel(
                    new GridLayout(0, 2, 20, 12)
            );

            values.setBackground(Theme.WHITE);

            addInformation(
                    values,
                    "Temperature",
                    vitalSigns.getTemperatureCelsius() + " °C"
            );

            addInformation(
                    values,
                    "Blood Pressure",
                    vitalSigns.getSystolicPressure()
                    + " / "
                    + vitalSigns.getDiastolicPressure()
                    + " mmHg"
            );

            addInformation(
                    values,
                    "Heart Rate",
                    vitalSigns.getHeartRate() + " bpm"
            );

            addInformation(
                    values,
                    "Respiratory Rate",
                    vitalSigns.getRespiratoryRate() + " breaths/min"
            );

            addInformation(
                    values,
                    "Oxygen Saturation",
                    vitalSigns.getOxygenSaturation() + "%"
            );

            addInformation(
                    values,
                    "Weight",
                    vitalSigns.getWeightKg() + " kg"
            );

            addInformation(
                    values,
                    "Height",
                    vitalSigns.getHeightCm() + " cm"
            );

            card.add(values, BorderLayout.CENTER);
        }

        addSection(card);
    }

    // ---------------- CLINICAL NOTES ----------------

    private void createClinicalNotesSection() {

        JPanel card = createCard();

        card.setLayout(new BorderLayout(10, 12));

        JLabel title = createSectionTitle("Clinical Notes");

        notesArea = new JTextArea(
                consultation.getNotes(),
                5,
                40
        );

        notesArea.setFont(UIConstants.FONT_REGULAR);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);

        notesArea.setEditable(false);

        JScrollPane scrollPane = new JScrollPane(notesArea);

        card.add(title, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);

        addSection(card);
    }

    // ---------------- MEDICAL RECORD ----------------

    private void createMedicalRecordSection() {

        JPanel card = createCard();

        card.setLayout(new BorderLayout(10, 10));

        JLabel title = createSectionTitle("Patient Medical Record");

        JLabel description = new JLabel(
                "Access the patient's allergies, chronic conditions "
                + "and medical history."
        );

        description.setFont(UIConstants.FONT_REGULAR);
        description.setForeground(Theme.TEXT_SECONDARY);

        JButton viewRecordButton = new JButton(
                "View Medical Record"
        );

        viewRecordButton.addActionListener(
                e -> viewMedicalRecord()
        );

        JPanel content = new JPanel(
                new BorderLayout(10, 10)
        );

        content.setBackground(Theme.WHITE);

        content.add(description, BorderLayout.CENTER);
        content.add(viewRecordButton, BorderLayout.EAST);

        card.add(title, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);

        addSection(card);
    }

    private void viewMedicalRecord() {

        Result<MedicalRecord> result =
                facade.getMedicalRecord(
                        consultation.getPatientId(),
                        currentUser
                );

        if (!result.isOk()) {

            MessageDialog.showError(
                    this,
                    "Medical Record Error",
                    "Unable to access the patient's medical record: "
                    + result.getError()
            );

            return;
        }

        MedicalRecord record = result.getValue();

        String message =
                "Patient ID: " + record.getPatientId()
                + "\n\nAllergies:\n"
                + String.join(", ", record.getAllergies())
                + "\n\nChronic Conditions:\n"
                + String.join(", ", record.getChronicConditions())
                + "\n\nMedical Notes:\n"
                + record.getMedicalNotes();

        JTextArea recordArea = new JTextArea(message, 12, 40);

        recordArea.setEditable(false);
        recordArea.setLineWrap(true);
        recordArea.setWrapStyleWord(true);
        recordArea.setFont(UIConstants.FONT_REGULAR);

        JOptionPane.showMessageDialog(
                this,
                new JScrollPane(recordArea),
                "Patient Medical Record",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    // ---------------- TEST REQUESTS ----------------

    private void createTestRequestSection() {

        JPanel card = createCard();

        card.setLayout(new BorderLayout(10, 15));

        JLabel title = createSectionTitle("Test Requests");

        // Test selection

        testTypeCombo = new JComboBox<>(
                TestType.values()
        );

        testTypeCombo.setFont(UIConstants.FONT_REGULAR);

        // Test description

        testDescriptionArea = new JTextArea(3, 30);

        testDescriptionArea.setLineWrap(true);
        testDescriptionArea.setWrapStyleWord(true);
        testDescriptionArea.setFont(UIConstants.FONT_REGULAR);

        JScrollPane descriptionScroll = new JScrollPane(
                testDescriptionArea
        );

        // Form

        JPanel form = new JPanel(
                new GridLayout(0, 1, 5, 8)
        );

        form.setBackground(Theme.WHITE);

        form.add(new JLabel("Test Type"));
        form.add(testTypeCombo);

        form.add(new JLabel("Description"));
        form.add(descriptionScroll);

        JButton createButton = new JButton(
                "Create Test Request"
        );

        createButton.addActionListener(
                e -> createTestRequest()
        );

        form.add(createButton);

        // Test requests table

        String[] columns = {
                "Request ID",
                "Test Type",
                "Description",
                "Request Date"
        };

        testTableModel = new DefaultTableModel(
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

        testTable = new JTable(testTableModel);

        testTable.setRowHeight(35);
        testTable.setFont(UIConstants.FONT_REGULAR);

        JScrollPane tableScroll = new JScrollPane(testTable);

        JPanel tableSection = new JPanel(
                new BorderLayout(0, 10)
        );

        tableSection.setBackground(Theme.WHITE);

        JLabel tableTitle = new JLabel(
                "Requested Tests"
        );

        tableTitle.setFont(UIConstants.FONT_MEDIUM);
        tableTitle.setForeground(Theme.TEXT_PRIMARY);

        tableSection.add(tableTitle, BorderLayout.NORTH);
        tableSection.add(tableScroll, BorderLayout.CENTER);

        card.add(title, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        card.add(tableSection, BorderLayout.SOUTH);

        addSection(card);
    }

    private void createTestRequest() {

        if (consultation.getStatus()
                == ConsultationStatus.COMPLETED) {

            MessageDialog.showError(
                    this,
                    "Consultation Completed",
                    "You cannot create test requests "
                    + "for a completed consultation."
            );

            return;
        }

        TestType selectedType =
                (TestType) testTypeCombo.getSelectedItem();

        String description =
                testDescriptionArea.getText().trim();

        String requestId =
                "TR-" + System.currentTimeMillis();

        Result<TestRequest> result =
                facade.createTestRequest(
                        requestId,
                        consultation.getConsultationId(),
                        selectedType,
                        description,
                        LocalDateTime.now()
                );

        if (!result.isOk()) {

            MessageDialog.showError(
                    this,
                    "Test Request Error",
                    "Unable to create test request: "
                    + result.getError()
            );

            return;
        }

        MessageDialog.showSuccess(
                this,
                "Success",
                "Test request created successfully."
        );

        testDescriptionArea.setText("");

        loadTestRequests();
    }

    private void loadTestRequests() {

        Result<List<TestRequest>> result =
                facade.getConsultationTestRequests(
                        consultation.getConsultationId()
                );

        if (!result.isOk()) {

            MessageDialog.showError(
                    this,
                    "Loading Error",
                    "Unable to load test requests."
            );

            return;
        }

        testTableModel.setRowCount(0);

        for (TestRequest request : result.getValue()) {

            testTableModel.addRow(new Object[]{

                    request.getRequestId(),

                    request.getTestType(),

                    request.getDescription(),

                    request.getRequestDate().format(DATE_FORMAT)
            });
        }
    }

    // ---------------- COMPLETE CONSULTATION ----------------

    private void createCompleteConsultationSection() {

        JPanel card = createCard();

        card.setLayout(new BorderLayout(10, 10));

        JLabel title = createSectionTitle(
                "Complete Consultation"
        );

        JLabel description = new JLabel(
                "Completing this consultation will change its status "
                + "to COMPLETED."
        );

        description.setFont(UIConstants.FONT_REGULAR);
        description.setForeground(Theme.TEXT_SECONDARY);

        JButton completeButton = new JButton(
                "Complete Consultation"
        );

        completeButton.addActionListener(
                e -> completeConsultation()
        );

        card.add(title, BorderLayout.NORTH);
        card.add(description, BorderLayout.CENTER);
        card.add(completeButton, BorderLayout.SOUTH);

        if (consultation.getStatus()
                == ConsultationStatus.COMPLETED) {

            completeButton.setEnabled(false);

            description.setText(
                    "This consultation has already been completed."
            );
        }

        addSection(card);
    }

    private void completeConsultation() {

        boolean confirmed = ConfirmationDialog.confirm(
                this,
                "Complete Consultation",
                "Are you sure you want to complete this consultation?"
        );

        if (!confirmed) {
            return;
        }

        Result<Consultation> result =
                facade.completeConsultation(
                        consultation.getConsultationId()
                );

        if (!result.isOk()) {

            MessageDialog.showError(
                    this,
                    "Error",
                    "Unable to complete consultation: "
                    + result.getError()
            );

            return;
        }

        MessageDialog.showSuccess(
                this,
                "Success",
                "Consultation completed successfully."
        );

        onBack.run();
    }

    // ---------------- REUSABLE GUI HELPERS ----------------

    private JPanel createCard() {

        JPanel card = new JPanel();

        card.setBackground(Theme.WHITE);

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        return card;
    }

    private JLabel createSectionTitle(String text) {

        JLabel title = new JLabel(text);

        title.setFont(UIConstants.FONT_MEDIUM);
        title.setForeground(Theme.TEXT_PRIMARY);

        return title;
    }
}
