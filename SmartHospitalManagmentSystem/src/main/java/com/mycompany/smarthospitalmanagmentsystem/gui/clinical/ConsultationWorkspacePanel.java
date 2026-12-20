package com.mycompany.smarthospitalmanagmentsystem.gui.clinical;

import com.mycompany.smarthospitalmanagmentsystem.domain.clinical.*;
import com.mycompany.smarthospitalmanagmentsystem.facade.ClinicalPharmacyFacade;
import com.mycompany.smarthospitalmanagmentsystem.gui.components.BasePanel;
import com.mycompany.smarthospitalmanagmentsystem.gui.components.MessageDialog;
import com.mycompany.smarthospitalmanagmentsystem.gui.components.ConfirmationDialog;
import com.mycompany.smarthospitalmanagmentsystem.gui.components.PrimaryButton;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.Theme;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.UIConstants;
import com.mycompany.smarthospitalmanagmentsystem.staff.User;
import com.mycompany.smarthospitalmanagmentsystem.util.Result;

import javax.swing.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class ConsultationWorkspacePanel extends BasePanel {

    private final ClinicalPharmacyFacade facade;
    private final Consultation consultation;
    private final User currentUser;
    private final Runnable onBack;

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
    }

    private void initializeComponents() {

        createNavigationSection();
        createPatientInformationSection();
        createVitalSignsSection();
        createClinicalNotesSection();
        createMedicalRecordSection();
        createTestRequestSection();
        createPrescriptionSection();
        createCompleteConsultationSection();
    }

    private void createNavigationSection() {

        JPanel panel = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

        panel.setBackground(Theme.BACKGROUND);

        JButton backButton =
                new JButton("Back to Consultations");

        backButton.addActionListener(e -> onBack.run());

        panel.add(backButton);

        addSection(panel);
    }

    private void createPatientInformationSection() {

        JPanel card = createCard();

        card.setLayout(new GridLayout(0, 2, 20, 15));

        addInformation(card, "Consultation ID",
                consultation.getConsultationId());

        addInformation(card, "Appointment ID",
                consultation.getAppointmentId());

        addInformation(card, "Patient ID",
                consultation.getPatientId());

        addInformation(card, "Doctor ID",
                consultation.getDoctorId());

        addInformation(card, "Consultation Date",
                consultation.getConsultationDate().format(DATE_FORMAT));

        addInformation(card, "Status",
                consultation.getStatus().name());

        addInformation(card, "Chief Complaint",
                consultation.getChiefComplaint());

        addSection(card);
    }

    private void createVitalSignsSection() {

        JPanel card = createCard();

        card.setLayout(new BorderLayout(10, 10));

        JLabel title = createSectionTitle("Vital Signs");

        card.add(title, BorderLayout.NORTH);

        VitalSigns vitalSigns = consultation.getVitalSigns();

        if (vitalSigns == null) {

            card.add(
                    new JLabel("No vital signs recorded."),
                    BorderLayout.CENTER
            );

        } else {

            JPanel values = new JPanel(
                    new GridLayout(0, 2, 15, 15)
            );

            values.setBackground(Theme.WHITE);

            addInformation(values, "Temperature",
                    vitalSigns.getTemperatureCelsius() + " °C");

            addInformation(values, "Blood Pressure",
                    vitalSigns.getSystolicPressure()
                            + " / "
                            + vitalSigns.getDiastolicPressure()
                            + " mmHg");

            addInformation(values, "Heart Rate",
                    vitalSigns.getHeartRate() + " bpm");

            addInformation(values, "Respiratory Rate",
                    vitalSigns.getRespiratoryRate() + " breaths/min");

            addInformation(values, "Oxygen Saturation",
                    vitalSigns.getOxygenSaturation() + "%");

            addInformation(values, "Weight",
                    vitalSigns.getWeightKg() + " kg");

            addInformation(values, "Height",
                    vitalSigns.getHeightCm() + " cm");

            card.add(values, BorderLayout.CENTER);
        }

        addSection(card);
    }

    private void createClinicalNotesSection() {

        JPanel card = createCard();

        card.setLayout(new BorderLayout(10, 10));

        JLabel title = createSectionTitle("Clinical Notes");

        JTextArea notesArea = new JTextArea(
                consultation.getNotes(),
                5,
                40
        );

        notesArea.setEditable(false);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        notesArea.setFont(UIConstants.FONT_REGULAR);

        card.add(title, BorderLayout.NORTH);
        card.add(new JScrollPane(notesArea), BorderLayout.CENTER);

        addSection(card);
    }

    private void createMedicalRecordSection() {

        JPanel card = createCard();

        card.setLayout(new BorderLayout(10, 10));

        JLabel title = createSectionTitle("Medical Record");

        JLabel description = new JLabel(
                "View or update the patient's medical history."
        );

        JButton openButton =
                new JButton("Open Medical Record");

        openButton.addActionListener(e -> {

            MedicalRecordDialog dialog =
                    new MedicalRecordDialog(
                            SwingUtilities.getWindowAncestor(this),
                            facade,
                            currentUser,
                            consultation.getPatientId()
                    );

            dialog.setVisible(true);
        });

        card.add(title, BorderLayout.NORTH);
        card.add(description, BorderLayout.CENTER);
        card.add(openButton, BorderLayout.SOUTH);

        addSection(card);
    }

    private void createTestRequestSection() {

        JPanel card = createCard();

        card.setLayout(new BorderLayout(10, 10));

        JLabel title = createSectionTitle("Test Requests");

        JLabel description = new JLabel(
                "Create and manage diagnostic test requests."
        );

        JButton openButton =
                new JButton("Manage Test Requests");

        openButton.addActionListener(e -> {

            if (!isConsultationActive()) {
                return;
            }

            openChildPanel(
                    new TestRequestPanel(
                            facade,
                            consultation.getConsultationId()
                    ),
                    "Test Requests"
            );
        });

        card.add(title, BorderLayout.NORTH);
        card.add(description, BorderLayout.CENTER);
        card.add(openButton, BorderLayout.SOUTH);

        addSection(card);
    }

    private void createPrescriptionSection() {

        JPanel card = createCard();

        card.setLayout(new BorderLayout(10, 10));

        JLabel title = createSectionTitle("Prescriptions");

        JLabel description = new JLabel(
                "Create prescriptions using available pharmacy medications."
        );

        JButton openButton =
                new JButton("Create Prescription");

        openButton.addActionListener(e -> {

            if (!isConsultationActive()) {
                return;
            }

            openChildPanel(
                    new PrescriptionFormPanel(
                            facade,
                            consultation.getConsultationId()
                    ),
                    "Create Prescription"
            );
        });

        card.add(title, BorderLayout.NORTH);
        card.add(description, BorderLayout.CENTER);
        card.add(openButton, BorderLayout.SOUTH);

        addSection(card);
    }

    private void createCompleteConsultationSection() {

        JPanel card = createCard();

        card.setLayout(new BorderLayout(10, 10));

        JLabel title =
                createSectionTitle("Complete Consultation");

        JLabel description = new JLabel(
                "Complete this consultation when clinical activities are finished."
        );

        JButton completeButton =
                new PrimaryButton("Complete Consultation");

        completeButton.addActionListener(
                e -> completeConsultation()
        );

        if (consultation.getStatus() == ConsultationStatus.COMPLETED) {

            completeButton.setEnabled(false);

            description.setText(
                    "This consultation has already been completed."
            );
        }

        card.add(title, BorderLayout.NORTH);
        card.add(description, BorderLayout.CENTER);
        card.add(completeButton, BorderLayout.SOUTH);

        addSection(card);
    }

    private void addInformation(
            JPanel panel,
            String title,
            String value) {

        JPanel information = new JPanel();

        information.setLayout(
                new BoxLayout(information, BoxLayout.Y_AXIS)
        );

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

    private void openChildPanel(
            JPanel childPanel,
            String title) {

        JFrame frame = new JFrame(title);

        frame.setDefaultCloseOperation(
                JFrame.DISPOSE_ON_CLOSE
        );

        frame.setSize(1100, 750);
        frame.setMinimumSize(new Dimension(850, 600));
        frame.setLocationRelativeTo(this);

        frame.setContentPane(childPanel);
        frame.setVisible(true);
    }

    private boolean isConsultationActive() {

        if (consultation.getStatus()
                == ConsultationStatus.COMPLETED) {

            MessageDialog.showError(
                    this,
                    "Consultation Completed",
                    "You cannot modify a completed consultation."
            );

            return false;
        }

        return true;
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
                    "Completion Failed",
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

    private JPanel createCard() {

        JPanel card = new JPanel();

        card.setBackground(Theme.WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Theme.BORDER),
                        BorderFactory.createEmptyBorder(20, 20, 20, 20)
                )
        );

        return card;
    }

    private JLabel createSectionTitle(String text) {

        JLabel title = new JLabel(text);

        title.setFont(UIConstants.FONT_MEDIUM);
        title.setForeground(Theme.TEXT_PRIMARY);

        return title;
    }
}