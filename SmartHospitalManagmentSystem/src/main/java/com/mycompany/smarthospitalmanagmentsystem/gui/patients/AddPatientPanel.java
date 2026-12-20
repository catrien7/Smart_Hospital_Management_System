package com.mycompany.smarthospitalmanagmentsystem.gui.patients;

import java.awt.*;
import javax.swing.*;

import com.mycompany.smarthospitalmanagmentsystem.util.Result;
import com.mycompany.smarthospitalmanagmentsystem.domain.people.patient.Patient;
import com.mycompany.smarthospitalmanagmentsystem.facade.PatientFacade;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.Theme;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.UIConstants;

public class AddPatientPanel extends JPanel {
    private final PatientFacade patientFacade;

    private final JTextField nameField = new JTextField();
    private final JTextField ageField = new JTextField();
    private final JTextField phoneField = new JTextField();
    private final JTextField addressField = new JTextField();
    private final JTextField emailField = new JTextField();

    private final JButton saveButton = new JButton("Save Patient");
    private final JButton cancelButton = new JButton("Cancel");

    private Runnable onPatientAdded;

    public AddPatientPanel(PatientFacade patientFacade) {
        this.patientFacade = patientFacade;

        setLayout(new BorderLayout(0, 20));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        JLabel title = new JLabel("Add New Patient");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);
        add(title, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 15, 18));
        formPanel.setBackground(Theme.CARD_BACKGROUND);
        formPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        addFormRow(formPanel, "Full Name", nameField);
        addFormRow(formPanel, "Age", ageField);
        addFormRow(formPanel, "Phone Number", phoneField);
        addFormRow(formPanel, "Address", addressField);
        addFormRow(formPanel, "Email", emailField);
        add(formPanel, BorderLayout.CENTER);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        buttonsPanel.setBackground(Theme.BACKGROUND);

        styleButton(saveButton, Theme.PRIMARY, Theme.WHITE);
        styleButton(cancelButton, Theme.WHITE, Theme.TEXT_PRIMARY);

        saveButton.addActionListener(e -> savePatient());

        buttonsPanel.add(cancelButton);
        buttonsPanel.add(saveButton);
        add(buttonsPanel, BorderLayout.SOUTH);
    }

    private void addFormRow(JPanel panel, String labelText, JTextField field) {
        JLabel label = new JLabel(labelText);
        label.setFont(UIConstants.FONT_MEDIUM);
        label.setForeground(Theme.TEXT_PRIMARY);

        field.setFont(UIConstants.FONT_REGULAR);
        field.setPreferredSize(new Dimension(200, 38));

        panel.add(label);
        panel.add(field);
    }

    private void styleButton(JButton button, Color background, Color foreground) {
        button.setFont(UIConstants.FONT_MEDIUM);
        button.setBackground(background);
        button.setForeground(foreground);
        button.setPreferredSize(new Dimension(140, 40));
        button.setFocusable(false);
        button.setOpaque(true);
        button.setBorderPainted(false);
    }

    public void setOnPatientAdded(Runnable callback) {
        this.onPatientAdded = callback;
    }

    public JButton getCancelButton() {
        return cancelButton;
    }

    private void savePatient() {
        String name = nameField.getText().trim();
        String ageText = ageField.getText().trim();
        String phone = phoneField.getText().trim();
        String address = addressField.getText().trim();
        String email = emailField.getText().trim();

        if (name.isEmpty() || ageText.isEmpty() || phone.isEmpty()
                || address.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please fill in all fields.",
                    "Missing Information", JOptionPane.WARNING_MESSAGE);
            return;
        }

        final int age;
        try {
            age = Integer.parseInt(ageText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Age must contain a valid whole number.",
                    "Invalid Age", JOptionPane.ERROR_MESSAGE);
            return;
        }

        saveButton.setEnabled(false);
        try {
            Result<Patient> result =
                    patientFacade.addPatient(name, age, phone, address, email);

            if (result != null && result.isOk()) {
                Patient savedPatient = result.getValue();
                JOptionPane.showMessageDialog(this,
                        "Patient added successfully!\nPatient ID: "
                                + savedPatient.getPatientId(),
                        "Success", JOptionPane.INFORMATION_MESSAGE);

                clearForm();

                if (onPatientAdded != null) {
                    onPatientAdded.run();
                }
            } else {
                String error = result == null || result.getError() == null
                        ? "The patient could not be added."
                        : result.getError().toString();

                JOptionPane.showMessageDialog(this, error,
                        "Unable to Add Patient", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Saving the patient failed:\n" + ex.getMessage()
                            + "\n\nCheck the Run/Terminal output for details.",
                    "Save Failed", JOptionPane.ERROR_MESSAGE);
        } finally {
            saveButton.setEnabled(true);
        }
    }

    private void clearForm() {
        nameField.setText("");
        ageField.setText("");
        phoneField.setText("");
        addressField.setText("");
        emailField.setText("");
    }
}
