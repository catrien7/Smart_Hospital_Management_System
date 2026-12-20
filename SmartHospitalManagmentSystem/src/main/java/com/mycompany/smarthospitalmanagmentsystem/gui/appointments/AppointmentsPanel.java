package com.mycompany.smarthospitalmanagmentsystem.gui.appointments;

import com.mycompany.smarthospitalmanagmentsystem.domain.appointment.Appointment;
import com.mycompany.smarthospitalmanagmentsystem.domain.appointment.AppointmentStatus;
import com.mycompany.smarthospitalmanagmentsystem.gui.components.*;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.Theme;
import com.mycompany.smarthospitalmanagmentsystem.proxy.AppointmentsProxy;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

public class AppointmentsPanel extends BasePanel {
    private final AppointmentsProxy proxy;
    private final JTextField doctorField = new JTextField(12);
    private final SearchBar searchBar = new SearchBar("Search appointment ID");

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Appointment ID", "Patient ID", "Doctor ID",
                "Date & Time", "Duration", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(model);
    private final StatCard totalCard = new StatCard("Total Appointments", "0", Theme.PRIMARY);
    private final StatCard bookedCard = new StatCard("Booked", "0", new Color(45, 145, 190));
    private final StatCard completedCard = new StatCard("Completed", "0", Theme.SUCCESS);
    private final StatCard cancelledCard = new StatCard("Cancelled", "0", Theme.ERROR);
    private List<Appointment> appointments = List.of();

    public AppointmentsPanel(AppointmentsProxy proxy) {
        super("Appointments", "Manage doctor schedules and patient appointments.");
        this.proxy = proxy;
        createStats();
        createToolbar();
        createTable();
        createActions();
    }

    private void createStats() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 12, 0));
        panel.setBackground(Theme.BACKGROUND);
        panel.add(totalCard);
        panel.add(bookedCard);
        panel.add(completedCard);
        panel.add(cancelledCard);
        addSection(panel);
    }

    private void createToolbar() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panel.setBackground(Theme.WHITE);
        JButton loadButton = new PrimaryButton("Load Schedule");
        JButton bookButton = new PrimaryButton("+ Book Appointment");

        panel.add(new JLabel("Doctor ID:"));
        panel.add(doctorField);
        panel.add(loadButton);
        panel.add(searchBar);
        panel.add(bookButton);

        loadButton.addActionListener(e -> loadAppointments());
        bookButton.addActionListener(e -> bookAppointment());
        searchBar.getSearchField().addActionListener(e -> searchAppointment());
        addSection(panel);
    }

    private void createTable() {
        table.setRowHeight(38);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(900, 380));
        scrollPane.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        addSection(scrollPane);
    }

    private void createActions() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panel.setBackground(Theme.BACKGROUND);

        JButton rescheduleButton = new PrimaryButton("Reschedule");
        JButton cancelButton = new PrimaryButton("Cancel");
        JButton checkInButton = new PrimaryButton("Check In");
        JButton refreshButton = new PrimaryButton("Refresh");

        panel.add(rescheduleButton);
        panel.add(cancelButton);
        panel.add(checkInButton);
        panel.add(refreshButton);

        rescheduleButton.addActionListener(e -> rescheduleAppointment());
        cancelButton.addActionListener(e -> cancelAppointment());
        checkInButton.addActionListener(e -> checkInAppointment());
        refreshButton.addActionListener(e -> loadAppointments());
        addSection(panel);
    }

    private void loadAppointments() {
        String doctorId = doctorField.getText().trim();
        if (doctorId.isEmpty()) {
            MessageDialog.showError(this, "Validation", "Enter a Doctor ID.");
            return;
        }

        try {
            appointments = proxy.getDoctorAppointments(doctorId);
            model.setRowCount(0);
            for (Appointment a : appointments) {
                model.addRow(new Object[]{
                    a.getId(), a.getPatientId(), a.getDoctorId(),
                    a.getDateTime().toString().replace("T", " "),
                    a.getDurationMinutes() + " min", a.getStatus()
                });
            }
            updateStats();
        } catch (Exception ex) {
            MessageDialog.showError(this, "Error", ex.getMessage());
        }
    }

    private void updateStats() {
        int booked = 0, completed = 0, cancelled = 0;
        for (Appointment a : appointments) {
            if (a.getStatus() == AppointmentStatus.BOOKED) booked++;
            if (a.getStatus() == AppointmentStatus.COMPLETED) completed++;
            if (a.getStatus() == AppointmentStatus.CANCELLED) cancelled++;
        }
        totalCard.setValue(String.valueOf(appointments.size()));
        bookedCard.setValue(String.valueOf(booked));
        completedCard.setValue(String.valueOf(completed));
        cancelledCard.setValue(String.valueOf(cancelled));
    }

    // Native date/time spinner avoids manually typing ISO date strings.
    private JSpinner createDateTimeSpinner(LocalDateTime initialValue) {
        Date initialDate = Date.from(initialValue.atZone(ZoneId.systemDefault()).toInstant());
        SpinnerDateModel model = new SpinnerDateModel(initialDate, null, null,
                java.util.Calendar.MINUTE);
        JSpinner spinner = new JSpinner(model);
        spinner.setEditor(new JSpinner.DateEditor(spinner, "dd/MM/yyyy HH:mm"));
        spinner.setPreferredSize(new Dimension(170, 28));
        return spinner;
    }

    private LocalDateTime getDateTime(JSpinner spinner) {
        Date date = (Date) spinner.getValue();
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime()
                .withSecond(0).withNano(0);
    }

    private void bookAppointment() {
        JTextField patient = new JTextField(15);
        JTextField doctor = new JTextField(doctorField.getText(), 15);
        JSpinner dateTime = createDateTimeSpinner(LocalDateTime.now().plusDays(1)
                .withSecond(0).withNano(0));
        JTextField duration = new JTextField("30", 15);

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Patient ID:"));
        form.add(patient);
        form.add(new JLabel("Doctor ID:"));
        form.add(doctor);
        form.add(new JLabel("Date & Time:"));
        form.add(dateTime);
        form.add(new JLabel("Duration (minutes):"));
        form.add(duration);
        form.add(new JLabel("Date format:"));
        form.add(new JLabel("dd/MM/yyyy HH:mm"));

        int result = JOptionPane.showConfirmDialog(
                this, form, "Book Appointment", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) return;

        try {
            int minutes = Integer.parseInt(duration.getText().trim());
            Appointment a = proxy.bookAppointment(
                    patient.getText().trim(), doctor.getText().trim(),
                    getDateTime(dateTime), minutes);

            MessageDialog.showSuccess(this, "Success",
                    "Appointment booked successfully.\nID: " + a.getId());
            doctorField.setText(doctor.getText().trim());
            loadAppointments();
        } catch (Exception ex) {
            MessageDialog.showError(this, "Booking Failed", ex.getMessage());
        }
    }

    private String getSelectedAppointmentId() {
        int row = table.getSelectedRow();
        if (row == -1) {
            MessageDialog.showInfo(this, "Selection", "Select an appointment first.");
            return null;
        }
        return model.getValueAt(row, 0).toString();
    }

    private void rescheduleAppointment() {
        String id = getSelectedAppointmentId();
        if (id == null) return;

        JSpinner dateTime = createDateTimeSpinner(LocalDateTime.now().plusDays(1)
                .withSecond(0).withNano(0));
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("New date & time:"));
        form.add(dateTime);

        int choice = JOptionPane.showConfirmDialog(
                this, form, "Reschedule Appointment", JOptionPane.OK_CANCEL_OPTION);
        if (choice != JOptionPane.OK_OPTION) return;

        try {
            proxy.rescheduleAppointment(id, getDateTime(dateTime));
            MessageDialog.showSuccess(this, "Success", "Appointment rescheduled.");
            loadAppointments();
        } catch (Exception ex) {
            MessageDialog.showError(this, "Error", ex.getMessage());
        }
    }

    private void cancelAppointment() {
        String id = getSelectedAppointmentId();
        if (id == null) return;
        if (!ConfirmationDialog.confirm(this, "Cancel Appointment",
                "Are you sure you want to cancel this appointment?")) return;

        try {
            proxy.cancelAppointment(id);
            MessageDialog.showSuccess(this, "Success", "Appointment cancelled.");
            loadAppointments();
        } catch (Exception ex) {
            MessageDialog.showError(this, "Error", ex.getMessage());
        }
    }

    private void checkInAppointment() {
        String id = getSelectedAppointmentId();
        if (id == null) return;
        try {
            com.mycompany.smarthospitalmanagmentsystem.domain.queue.QueueEntry entry =
                    proxy.checkIn(id);
            MessageDialog.showSuccess(
                    this,
                    "Check-in Complete",
                    "Patient checked in and added to the doctor's queue.\n"
                    + "Queue token: " + entry.getToken()
            );
            loadAppointments();
        } catch (Exception ex) {
            MessageDialog.showError(this, "Check In Failed", ex.getMessage());
        }
    }

    private void searchAppointment() {
        String search = searchBar.getSearchText();
        if (search.isEmpty()) return;

        for (int i = 0; i < model.getRowCount(); i++) {
            String id = model.getValueAt(i, 0).toString();
            if (id.equalsIgnoreCase(search)) {
                table.setRowSelectionInterval(i, i);
                table.scrollRectToVisible(table.getCellRect(i, 0, true));
                return;
            }
        }
        MessageDialog.showInfo(this, "Search", "Appointment not found.");
    }
}
