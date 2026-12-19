package com.mycompany.smarthospitalmanagmentsystem.gui.clinical;

import com.mycompany.smarthospitalmanagmentsystem.domain.clinical.MedicalRecord;
import com.mycompany.smarthospitalmanagmentsystem.facade.ClinicalPharmacyFacade;
import com.mycompany.smarthospitalmanagmentsystem.gui.components.MessageDialog;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.Theme;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.UIConstants;
import com.mycompany.smarthospitalmanagmentsystem.staff.User;
import com.mycompany.smarthospitalmanagmentsystem.util.Result;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class MedicalRecordDialog extends JDialog {

    private final ClinicalPharmacyFacade facade;
    private final User currentUser;
    private final String patientId;

    private JTextField allergiesField;
    private JTextField conditionsField;
    private JTextArea notesArea;

    private MedicalRecord currentRecord;

    public MedicalRecordDialog(
            Window owner,
            ClinicalPharmacyFacade facade,
            User currentUser,
            String patientId) {

        super(owner, "Patient Medical Record", ModalityType.APPLICATION_MODAL);

        this.facade = Objects.requireNonNull(facade);
        this.currentUser = Objects.requireNonNull(currentUser);
        this.patientId = Objects.requireNonNull(patientId);

        setSize(650, 550);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        initializeComponents();
        loadMedicalRecord();
    }

    private void initializeComponents() {

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(Theme.WHITE);

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 30, 25, 30)
        );

        JLabel patientLabel = new JLabel("Patient ID: " + patientId);
        patientLabel.setFont(UIConstants.FONT_MEDIUM);
        patientLabel.setForeground(Theme.TEXT_PRIMARY);

        allergiesField = new JTextField();

        conditionsField = new JTextField();

        notesArea = new JTextArea(7, 35);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        notesArea.setFont(UIConstants.FONT_REGULAR);

        mainPanel.add(patientLabel);
        mainPanel.add(Box.createVerticalStrut(20));

        addField(mainPanel, "Allergies", allergiesField);
        addField(mainPanel, "Chronic Conditions", conditionsField);

        JLabel notesLabel = new JLabel("Medical Notes");
        notesLabel.setFont(UIConstants.FONT_MEDIUM);

        mainPanel.add(notesLabel);
        mainPanel.add(Box.createVerticalStrut(8));

        mainPanel.add(new JScrollPane(notesArea));

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        buttonPanel.setBackground(Theme.WHITE);

        JButton closeButton = new JButton("Close");

        JButton saveButton = new JButton("Save Changes");

        closeButton.addActionListener(e -> dispose());

        saveButton.addActionListener(e -> saveMedicalRecord());

        buttonPanel.add(closeButton);
        buttonPanel.add(saveButton);

        add(mainPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void addField(
            JPanel panel,
            String label,
            JTextField field) {

        JLabel title = new JLabel(label);

        title.setFont(UIConstants.FONT_MEDIUM);
        title.setForeground(Theme.TEXT_PRIMARY);

        field.setFont(UIConstants.FONT_REGULAR);

        panel.add(title);
        panel.add(Box.createVerticalStrut(8));
        panel.add(field);
        panel.add(Box.createVerticalStrut(18));
    }

    private void loadMedicalRecord() {

        Result<MedicalRecord> result =
                facade.getMedicalRecord(patientId, currentUser);

        if (!result.isOk()) {

            MessageDialog.showError(
                    this,
                    "Medical Record Error",
                    "Unable to load medical record: " + result.getError()
            );

            dispose();
            return;
        }

        currentRecord = result.getValue();

        allergiesField.setText(
                String.join(", ", currentRecord.getAllergies())
        );

        conditionsField.setText(
                String.join(", ", currentRecord.getChronicConditions())
        );

        notesArea.setText(currentRecord.getMedicalNotes());
    }

    private void saveMedicalRecord() {

        if (currentRecord == null) {
            return;
        }

        List<String> allergies = parseList(allergiesField.getText());

        List<String> conditions = parseList(conditionsField.getText());

        String notes = notesArea.getText().trim();

        if (notes.isBlank()) {

            MessageDialog.showError(
                    this,
                    "Invalid Data",
                    "Medical notes cannot be empty."
            );

            return;
        }

        Result<MedicalRecord> result =
                facade.updateMedicalRecord(
                        patientId,
                        allergies,
                        conditions,
                        notes,
                        currentUser
                );

        if (!result.isOk()) {

            MessageDialog.showError(
                    this,
                    "Update Failed",
                    "Unable to update medical record: " + result.getError()
            );

            return;
        }

        MessageDialog.showSuccess(
                this,
                "Success",
                "Medical record updated successfully."
        );

        dispose();
    }

    private List<String> parseList(String text) {

        if (text == null || text.isBlank()) {
            return List.of();
        }

        return Arrays.stream(text.split(","))
                .map(String::trim)
                .filter(value -> !value.isBlank())
                .collect(Collectors.toList());
    }
}