
package com.mycompany.smarthospitalmanagmentsystem.gui.patients;

import java.awt.*;

import com.mycompany.smarthospitalmanagmentsystem.util.Result;
import javax.swing.*;

import com.mycompany.smarthospitalmanagmentsystem.domain.Patient.Patient;
import com.mycompany.smarthospitalmanagmentsystem.facade.PatientFacade;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.Theme;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.UIConstants;

public class AddPatientPanel extends JPanel {
    private final PatientFacade patientFacade;
    private JTextField nameField;
    private JTextField ageField;
    private JTextField phoneField;
    private JTextField addressField;
    private JTextField emailField;

    private JButton saveButton;
    private JButton cancelButton;
    private Runnable onPatientAdded;
    
    public AddPatientPanel(PatientFacade patientFacade) {
       this.patientFacade = patientFacade;
        setLayout(new BorderLayout(0, 20));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        // Header
        JLabel title = new JLabel("Add New Patient");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);

        add(title, BorderLayout.NORTH);

        // Form
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 15, 18));
        formPanel.setBackground(Theme.CARD_BACKGROUND);
        formPanel.setBorder(
            BorderFactory.createEmptyBorder(30, 30, 30, 30)
        );

        nameField = new JTextField();
        ageField = new JTextField();
        phoneField = new JTextField();
        addressField = new JTextField();
        emailField = new JTextField();

        addFormRow(formPanel, "Full Name", nameField);
        addFormRow(formPanel, "Age", ageField);
        addFormRow(formPanel, "Phone Number", phoneField);
        addFormRow(formPanel, "Address", addressField);
        addFormRow(formPanel, "Email", emailField);

        add(formPanel, BorderLayout.CENTER);

        // Buttons
        JPanel buttonsPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 15, 0)
        );
        buttonsPanel.setBackground(Theme.BACKGROUND);

        saveButton = new JButton("Save Patient");
        saveButton.addActionListener(e -> savePatient());
        cancelButton = new JButton("Cancel");

        styleButton(saveButton, Theme.PRIMARY, Theme.WHITE);
        styleButton(cancelButton, Theme.WHITE, Theme.TEXT_PRIMARY);

        buttonsPanel.add(cancelButton);
        buttonsPanel.add(saveButton);

        add(buttonsPanel, BorderLayout.SOUTH);
    }

    private void addFormRow(
        JPanel panel, String labelText, JTextField field
    ) {
        JLabel label = new JLabel(labelText);
        label.setFont(UIConstants.FONT_MEDIUM);
        label.setForeground(Theme.TEXT_PRIMARY);

        field.setFont(UIConstants.FONT_REGULAR);
        field.setPreferredSize(new Dimension(200, 38));

        panel.add(label);
        panel.add(field);
    }

    private void styleButton(
        JButton button, Color background, Color foreground
    ) {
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



    // Getters
    public String getPatientName() {
        return nameField.getText().trim();
    }

    public String getPatientAge() {
        return ageField.getText().trim();
    }

    public String getPatientPhone() {
        return phoneField.getText().trim();
    }

    public String getPatientAddress() {
        return addressField.getText().trim();
    }

    public String getPatientEmail() {
        return emailField.getText().trim();
    }

    public JButton getSaveButton() {
        return saveButton;
    }

    public JButton getCancelButton() {
        return cancelButton;
    }
  
  private void savePatient() {

    String name = getPatientName();
    String ageText = getPatientAge();
    String phoneText = getPatientPhone();
    String address = getPatientAddress();
    String email = getPatientEmail();
    System.out.println("Age = " + ageText);
    System.out.println("Phone = " + phoneText);
    try {
        int age = Integer.parseInt(ageText);
        int phone = Integer.parseInt(phoneText);

        Result<Patient> result = patientFacade.addPatient(
            name, age, phone, address, email
        );

       if (result.isOk()) {

    JOptionPane.showMessageDialog(
        this,
        "Patient added successfully!"
    );

    if (onPatientAdded != null) {
        onPatientAdded.run();
    }

} else {

    JOptionPane.showMessageDialog(
        this,
        result.getError().toString(),
        "Error",
        JOptionPane.ERROR_MESSAGE
    );
}

    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(
            this,
            "Age and Phone must contain valid numbers.",
            "Invalid Input",
            JOptionPane.ERROR_MESSAGE
        );
    }
}






}
