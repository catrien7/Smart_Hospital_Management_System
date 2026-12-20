
package com.mycompany.smarthospitalmanagmentsystem.gui.queue;

import com.mycompany.smarthospitalmanagmentsystem.domain.queue.Priority;
import com.mycompany.smarthospitalmanagmentsystem.domain.clinical.Consultation;
import com.mycompany.smarthospitalmanagmentsystem.domain.queue.QueueEntry;
import com.mycompany.smarthospitalmanagmentsystem.domain.queue.QueueStatus;
import com.mycompany.smarthospitalmanagmentsystem.proxy.PatientQueueProxy;

import com.mycompany.smarthospitalmanagmentsystem.gui.components.*;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.Theme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.util.List;
import java.util.function.Consumer;

public class PatientQueuePanel extends BasePanel {

    private final PatientQueueProxy proxy;
    private final Consumer<Consultation> onOpenConsultation;

    private final JTextField doctorField = new JTextField(12);

    private final DefaultTableModel model =
            new DefaultTableModel(
                    new String[]{
                        "Token",
                        "Patient ID",
                        "Appointment ID",
                        "Doctor ID",
                        "Priority",
                        "Status"
                    }, 0) {

                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final JTable table = new JTable(model);

    private final StatCard waitingCard =
            new StatCard("Waiting", "0", Theme.WARNING);

    private final StatCard calledCard =
            new StatCard("Called", "0", Theme.PRIMARY);

    private final StatCard serviceCard =
            new StatCard("In Consultation", "0", Theme.SUCCESS);

    private final StatCard totalCard =
            new StatCard("Total Patients", "0", new Color(130, 105, 195));

    private List<QueueEntry> entries = List.of();

    public PatientQueuePanel(PatientQueueProxy proxy, Consumer<Consultation> onOpenConsultation) {

        super("Patient Queue",
                "Monitor waiting patients and manage consultation flow.");

        this.proxy = proxy;
        this.onOpenConsultation = onOpenConsultation;

        createStats();
        createToolbar();
        createTable();
        createActions();
    }

    private void createStats() {

        JPanel panel = new JPanel(new GridLayout(1, 4, 12, 0));
        panel.setBackground(Theme.BACKGROUND);

        panel.add(waitingCard);
        panel.add(calledCard);
        panel.add(serviceCard);
        panel.add(totalCard);

        addSection(panel);
    }

    private void createToolbar() {

        JPanel panel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 5));

        panel.setBackground(Theme.WHITE);

        JButton loadButton = new PrimaryButton("Load Queue");
        JButton addButton = new PrimaryButton("+ Add Patient");
        JButton callButton = new PrimaryButton("Call Next Patient");

        panel.add(new JLabel("Doctor ID:"));
        panel.add(doctorField);
        panel.add(loadButton);
        panel.add(addButton);
        panel.add(callButton);

        loadButton.addActionListener(e -> loadQueue());
        addButton.addActionListener(e -> addPatient());
        callButton.addActionListener(e -> callNextPatient());

        addSection(panel);
    }

    private void createTable() {

        table.setRowHeight(40);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        table.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 13));

        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(table);

        scrollPane.setPreferredSize(new Dimension(900, 380));

        scrollPane.setBorder(
                BorderFactory.createLineBorder(Theme.BORDER));

        addSection(scrollPane);
    }

    private void createActions() {

        JPanel panel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 5));

        panel.setBackground(Theme.BACKGROUND);

        JButton startButton = new PrimaryButton("Start Consultation");
        JButton skipButton = new PrimaryButton("No Response");
        JButton cancelButton = new PrimaryButton("Cancel Entry");
        JButton refreshButton = new PrimaryButton("Refresh");

        panel.add(startButton);
        panel.add(skipButton);
        panel.add(cancelButton);
        panel.add(refreshButton);

        startButton.addActionListener(e -> startService());
        skipButton.addActionListener(e -> markNoResponse());
        cancelButton.addActionListener(e -> cancelEntry());
        refreshButton.addActionListener(e -> loadQueue());

        addSection(panel);
    }

    private void loadQueue() {

        String doctorId = doctorField.getText().trim();

        if (doctorId.isEmpty()) {
            MessageDialog.showError(
                    this, "Validation", "Enter a Doctor ID.");
            return;
        }

        try {

            entries = proxy.getQueue(doctorId);

            model.setRowCount(0);

            for (QueueEntry entry : entries) {

                model.addRow(new Object[]{
                    entry.getToken(),
                    entry.getPatientId(),
                    entry.getAppointmentId(),
                    entry.getDoctorId(),
                    entry.getPriority(),
                    entry.getStatus()
                });
            }

            updateStats();

        } catch (Exception ex) {

            MessageDialog.showError(
                    this, "Error", ex.getMessage());
        }
    }

    private void updateStats() {

        int waiting = 0;
        int called = 0;
        int inService = 0;

        for (QueueEntry entry : entries) {

            if (entry.getStatus() == QueueStatus.WAITING)
                waiting++;

            if (entry.getStatus() == QueueStatus.CALLED)
                called++;

            if (entry.getStatus() == QueueStatus.IN_SERVICE)
                inService++;
        }

        waitingCard.setValue(String.valueOf(waiting));
        calledCard.setValue(String.valueOf(called));
        serviceCard.setValue(String.valueOf(inService));
        totalCard.setValue(String.valueOf(entries.size()));
    }

    private void addPatient() {

        JTextField appointmentId = new JTextField();

        JComboBox<Priority> priorityBox =
                new JComboBox<>(Priority.values());

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));

        form.add(new JLabel("Appointment ID:"));
        form.add(appointmentId);

        form.add(new JLabel("Priority:"));
        form.add(priorityBox);

        int result = JOptionPane.showConfirmDialog(
                this,
                form,
                "Add Patient to Queue",
                JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION)
            return;

        try {

            QueueEntry entry = proxy.addToQueue(
                    appointmentId.getText().trim(),
                    (Priority) priorityBox.getSelectedItem()
            );

            MessageDialog.showSuccess(
                    this,
                    "Success",
                    "Patient added to queue.\nToken: " +
                            entry.getToken());

            loadQueue();

        } catch (Exception ex) {

            MessageDialog.showError(
                    this, "Cannot Add Patient", ex.getMessage());
        }
    }

    private String getSelectedToken() {

        int row = table.getSelectedRow();

        if (row == -1) {

            MessageDialog.showInfo(
                    this, "Selection",
                    "Select a patient from the queue first.");

            return null;
        }

        return model.getValueAt(row, 0).toString();
    }

    private void callNextPatient() {

        String doctorId = doctorField.getText().trim();

        if (doctorId.isEmpty()) {
            MessageDialog.showError(
                    this, "Validation", "Enter a Doctor ID.");
            return;
        }

        try {

            var result = proxy.callNext(doctorId);

            if (result.isPresent()) {

                QueueEntry entry = result.get();

                MessageDialog.showSuccess(
                        this,
                        "Patient Called",
                        "Token: " + entry.getToken() +
                        "\nPatient ID: " + entry.getPatientId());

            } else {

                MessageDialog.showInfo(
                        this, "Queue Empty",
                        "There are no waiting patients.");
            }

            loadQueue();

        } catch (Exception ex) {

            MessageDialog.showError(
                    this, "Error", ex.getMessage());
        }
    }

    private void startService() {

        String token = getSelectedToken();

        if (token == null)
            return;

        String chiefComplaint = JOptionPane.showInputDialog(
                this,
                "Enter the patient's chief complaint:",
                "Start Consultation",
                JOptionPane.QUESTION_MESSAGE
        );

        if (chiefComplaint == null) return;
        if (chiefComplaint.trim().isEmpty()) {
            MessageDialog.showError(this, "Required", "Chief complaint cannot be empty.");
            return;
        }

        try {

            Consultation consultation = proxy.startService(token, chiefComplaint.trim());

            MessageDialog.showSuccess(
                    this, "Success",
                    "Consultation created successfully.\nConsultation ID: "
                            + consultation.getConsultationId());

            loadQueue();
            onOpenConsultation.accept(consultation);

        } catch (Exception ex) {

            MessageDialog.showError(
                    this, "Error", ex.getMessage());
        }
    }

    private void completeService() {

        String token = getSelectedToken();

        if (token == null)
            return;

        try {

            proxy.completeService(token);

            MessageDialog.showSuccess(
                    this, "Success",
                    "Consultation completed.");

            loadQueue();

        } catch (Exception ex) {

            MessageDialog.showError(
                    this, "Error", ex.getMessage());
        }
    }

    private void markNoResponse() {

        String token = getSelectedToken();

        if (token == null)
            return;

        if (!ConfirmationDialog.confirm(
                this, "No Response",
                "Mark this patient as not responding?"))
            return;

        try {

            proxy.markNoResponse(token);

            MessageDialog.showSuccess(
                    this, "Updated",
                    "Patient marked as skipped.");

            loadQueue();

        } catch (Exception ex) {

            MessageDialog.showError(
                    this, "Error", ex.getMessage());
        }
    }

    private void cancelEntry() {

        String token = getSelectedToken();

        if (token == null)
            return;

        if (!ConfirmationDialog.confirm(
                this, "Cancel Queue Entry",
                "Are you sure you want to cancel this entry?"))
            return;

        try {

            proxy.cancelQueueEntry(token);

            MessageDialog.showSuccess(
                    this, "Success",
                    "Queue entry cancelled.");

            loadQueue();

        } catch (Exception ex) {

            MessageDialog.showError(
                    this, "Error", ex.getMessage());
        }
    }
}
