package com.mycompany.smarthospitalmanagmentsystem.gui.clinical;

import com.mycompany.smarthospitalmanagmentsystem.domain.clinical.MedicalRecord;
import com.mycompany.smarthospitalmanagmentsystem.facade.ClinicalPharmacyFacade;
import com.mycompany.smarthospitalmanagmentsystem.gui.components.BasePanel;
import com.mycompany.smarthospitalmanagmentsystem.gui.components.MessageDialog;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.Theme;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.UIConstants;
import com.mycompany.smarthospitalmanagmentsystem.staff.User;
import com.mycompany.smarthospitalmanagmentsystem.util.Result;

import javax.swing.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class MedicalRecordPanel extends BasePanel {

    private final ClinicalPharmacyFacade facade;
    private final User currentUser;
    private final String patientId;

    private final JPanel detailsPanel;

    public MedicalRecordPanel(
            ClinicalPharmacyFacade facade,
            User currentUser,
            String patientId) {

        super(
                "Medical Record",
                "View the patient's medical history and information."
        );

        this.facade = Objects.requireNonNull(facade);
        this.currentUser = Objects.requireNonNull(currentUser);
        this.patientId = Objects.requireNonNull(patientId);

        detailsPanel = new JPanel();
        detailsPanel.setLayout(new BoxLayout(
                detailsPanel,
                BoxLayout.Y_AXIS
        ));

        detailsPanel.setBackground(Theme.WHITE);

        addSection(detailsPanel);

        loadMedicalRecord();
    }

    private void loadMedicalRecord() {

        // Retrieve the record through the Facade and Proxy.
        Result<MedicalRecord> result =
                facade.getMedicalRecord(patientId, currentUser);

        if (!result.isOk()) {

            MessageDialog.showError(
                    this,
                    "Medical Record",
                    "Unable to retrieve medical record: "
                            + result.getError()
            );

            return;
        }

        MedicalRecord record = result.getValue();

        displayRecord(record);
    }

    private void displayRecord(MedicalRecord record) {

        detailsPanel.removeAll();

        addDetail("Patient ID", record.getPatientId());

        addDetail(
                "Allergies",
                String.join(", ", record.getAllergies())
        );

        addDetail(
                "Chronic Conditions",
                String.join(", ", record.getChronicConditions())
        );

        addDetail(
                "Medical Notes",
                record.getMedicalNotes()
        );

        addDetail(
                "Last Updated",
                record.getUpdatedAt().format(
                        DateTimeFormatter.ofPattern(
                                "dd MMM yyyy, hh:mm a"
                        )
                )
        );

        detailsPanel.revalidate();
        detailsPanel.repaint();
    }

    private void addDetail(String title, String value) {

        JPanel row = new JPanel(new BorderLayout(10, 5));

        row.setBackground(Theme.WHITE);
        row.setBorder(BorderFactory.createEmptyBorder(
                12, 10, 12, 10
        ));

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(UIConstants.FONT_MEDIUM);
        titleLabel.setForeground(Theme.TEXT_SECONDARY);

        JLabel valueLabel = new JLabel(
                value == null || value.isBlank()
                        ? "Not recorded"
                        : value
        );

        valueLabel.setFont(UIConstants.FONT_REGULAR);
        valueLabel.setForeground(Theme.TEXT_PRIMARY);

        row.add(titleLabel, BorderLayout.NORTH);
        row.add(valueLabel, BorderLayout.CENTER);

        detailsPanel.add(row);
    }
}
