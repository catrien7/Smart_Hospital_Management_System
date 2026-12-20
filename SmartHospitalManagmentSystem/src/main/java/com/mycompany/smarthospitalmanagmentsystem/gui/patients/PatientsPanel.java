/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.gui.patients;

/**
 *
 * @author youssra67
 */
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.Theme;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.UIConstants;
import com.mycompany.smarthospitalmanagmentsystem.proxy.PatientsProxy;
import com.mycompany.smarthospitalmanagmentsystem.gui.components.MessageDialog;
import com.mycompany.smarthospitalmanagmentsystem.domain.people.Patient.Patient;
import com.mycompany.smarthospitalmanagmentsystem.util.IdGenerator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PatientsPanel extends JPanel {

    private final PatientsProxy patientsProxy;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private IdGenerator idGenerator;

    private final JButton btnAdd = new JButton("Add Patient");
    private final JButton btnEdit = new JButton("Edit Patient");
    private final JButton btnDelete = new JButton("Delete Patient");
    private final JButton btnRefresh = new JButton("Refresh");

    public PatientsPanel(PatientsProxy patientsProxy, IdGenerator idGenerator) {
        this.patientsProxy = patientsProxy;
        this.idGenerator = idGenerator;

        setLayout(new BorderLayout(12, 12));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        String[] columns = {"ID", "Name", "Phone Number"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(26);
        table.setFont(UIConstants.FONT_REGULAR);
        table.getTableHeader().setFont(UIConstants.FONT_MEDIUM);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(Theme.BORDER));

        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonBar.setBackground(Theme.BACKGROUND);
        buttonBar.add(btnRefresh);
        buttonBar.add(btnAdd);
        buttonBar.add(btnEdit);
        buttonBar.add(btnDelete);

        add(scrollPane, BorderLayout.CENTER);
        add(buttonBar, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> refreshPatients());
        btnAdd.addActionListener(e -> openAddDialog());
        btnEdit.addActionListener(e -> openEditDialog());
        btnDelete.addActionListener(e -> deleteSelectedPatient());

        updatePermissions();
        refreshPatients();
    }

    public void updatePermissions() {
        boolean canManage = patientsProxy != null && patientsProxy.canManagePatients();
        btnAdd.setEnabled(canManage);
        btnEdit.setEnabled(canManage);
        btnDelete.setEnabled(canManage);
    }

    public void refreshPatients() {
        updatePermissions();
        tableModel.setRowCount(0);

        if (patientsProxy == null || !patientsProxy.isAuthenticated()) {
            return;
        }

        try {
            List<?> patients = patientsProxy.getAllPatients();
            for (Object p : patients) {
                // Replace with your Patient getters, e.g.:
                Patient patient = (Patient) p;
                tableModel.addRow(new Object[]{patient.getPatientId(), patient.getName(), patient.getPhoneNumber()});
            }
        } catch (SecurityException ex) {
            MessageDialog.showError(this, "Access Denied", ex.getMessage());
        }
    }

    private String selectedPatientId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            MessageDialog.showInfo(this, "No Selection", "Please select a patient first.");
            return null;
        }
        return String.valueOf(tableModel.getValueAt(row, 0));
    }

    private void openAddDialog() {
        if (!patientsProxy.canManagePatients()) {
            MessageDialog.showError(this, "Access Denied", "Only Receptionist or Administrator can add patients.");
            return;
        }

        JTextField txtName = new JTextField(18);
        JSpinner spnAge = new JSpinner(new SpinnerNumberModel(25, 0, 130, 1));
        JTextField txtPhone = new JTextField(16);
        JTextField txtAddress = new JTextField(18);
        JTextField txtEmail = new JTextField(18);

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        String id = idGenerator.next("PAT");

        JTextField txtId = new JTextField(id, 16);
        txtId.setEditable(false);

        form.add(new JLabel("Patient ID:"));
        form.add(txtId);

        form.add(new JLabel("Name:"));
        form.add(txtName);
        form.add(new JLabel("Age:"));
        form.add(spnAge);
        form.add(new JLabel("Phone Number:"));
        form.add(txtPhone);
        form.add(new JLabel("Address:"));
        form.add(txtAddress);
        form.add(new JLabel("Email:"));
        form.add(txtEmail);

        int choice = JOptionPane.showConfirmDialog(
                this, form, "Add Patient", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        String name = txtName.getText().trim();
        int age = (Integer) spnAge.getValue();
        String phone = txtPhone.getText().trim();
        String address = txtAddress.getText().trim();
        String email = txtEmail.getText().trim();

        if (id.isEmpty() || name.isEmpty() || phone.isEmpty()) {
            MessageDialog.showError(this, "Validation Error", "ID, Name, and Phone Number are required.");
            return;
        }

        try {
            Patient patient = new Patient(id, name, age, phone, address, email);
            boolean added = patientsProxy.addPatient(patient);

            if (!added) {
                MessageDialog.showError(this, "Add Failed", "A patient with ID '" + id + "' already exists.");
                return;
            }
            refreshPatients();
            MessageDialog.showInfo(this, "Success", "Patient added.");
        } catch (Exception ex) {
            MessageDialog.showError(this, "Add Failed", ex.getMessage());
        }
    }

    private void openEditDialog() {
        if (!patientsProxy.canManagePatients()) {
            MessageDialog.showError(this, "Access Denied", "Only Receptionist or Administrator can edit patients.");
            return;
        }

        String id = selectedPatientId();
        if (id == null) {
            return;
        }

        patientsProxy.findById(id).ifPresent(existing -> {
            JTextField txtName = new JTextField(existing.getName(), 18);
            JSpinner spnAge = new JSpinner(new SpinnerNumberModel(existing.getAge(), 0, 130, 1));
            JTextField txtPhone = new JTextField(existing.getPhoneNumber(), 16);
            JTextField txtAddress = new JTextField(
                    existing.getAddress() != null ? existing.getAddress() : "", 18
            );
            JTextField txtEmail = new JTextField(
                    existing.getEmail() != null ? existing.getEmail() : "", 18
            );

            JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
            form.add(new JLabel("Name:"));
            form.add(txtName);
            form.add(new JLabel("Age:"));
            form.add(spnAge);
            form.add(new JLabel("Phone Number:"));
            form.add(txtPhone);
            form.add(new JLabel("Address:"));
            form.add(txtAddress);
            form.add(new JLabel("Email:"));
            form.add(txtEmail);

            int choice = JOptionPane.showConfirmDialog(
                    this, form, "Edit Patient (" + id + ")", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
            );
            if (choice != JOptionPane.OK_OPTION) {
                return;
            }

            String name = txtName.getText().trim();
            int age = (Integer) spnAge.getValue();
            String phone = txtPhone.getText().trim();
            String address = txtAddress.getText().trim();
            String email = txtEmail.getText().trim();

            if (name.isEmpty() || phone.isEmpty()) {
                MessageDialog.showError(this, "Validation Error", "Name and Phone Number are required.");
                return;
            }

            try {
                Patient updated = new Patient(id, name, age, phone, address, email);
                boolean ok = patientsProxy.updatePatient(updated);
                if (!ok) {
                    MessageDialog.showError(this, "Update Failed", "Could not update patient.");
                    return;
                }
                refreshPatients();
                MessageDialog.showInfo(this, "Success", "Patient updated.");
            } catch (Exception ex) {
                MessageDialog.showError(this, "Update Failed", ex.getMessage());
            }
        });
    }

    private void deleteSelectedPatient() {
        if (!patientsProxy.canManagePatients()) {
            MessageDialog.showError(this, "Access Denied", "Only Receptionist or Administrator can delete patients.");
            return;
        }

        String id = selectedPatientId();
        if (id == null) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete patient " + id + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            patientsProxy.deletePatient(id);
            refreshPatients();
            MessageDialog.showInfo(this, "Deleted", "Patient deleted.");
        } catch (Exception ex) {
            MessageDialog.showError(this, "Delete Failed", ex.getMessage());
        }
    }
}
