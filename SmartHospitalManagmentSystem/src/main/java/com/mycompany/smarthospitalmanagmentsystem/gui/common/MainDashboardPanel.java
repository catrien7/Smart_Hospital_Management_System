package com.mycompany.smarthospitalmanagmentsystem.gui.common;

import com.mycompany.smarthospitalmanagmentsystem.domain.appointment.Appointment;
import com.mycompany.smarthospitalmanagmentsystem.gui.components.StatCard;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.Theme;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.UIConstants;
import com.mycompany.smarthospitalmanagmentsystem.repository.FileInvoiceRepository;
import com.mycompany.smarthospitalmanagmentsystem.repository.MedicationRepository;
import com.mycompany.smarthospitalmanagmentsystem.repository.appointment.FileAppointmentRepository;
import com.mycompany.smarthospitalmanagmentsystem.repository.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class MainDashboardPanel extends JPanel {

    private static final int LOW_STOCK_THRESHOLD = 10;
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("hh:mm a");

    private final patientsRepositry patientRepository;
    private final FileAppointmentRepository appointmentRepository;
    private final MedicationRepository medicationRepository;
    private final FileInvoiceRepository invoiceRepository;
    private final UserRepository userRepository; // optional, used to resolve doctor names

    private StatCard patientsCard;
    private StatCard appointmentsCard;
    private StatCard waitingCard;
    private StatCard revenueCard;

    private DefaultTableModel appointmentsTableModel;
    private JPanel alertsListPanel;

    public MainDashboardPanel() {
        this(null, null, null, null, null);
    }

    public MainDashboardPanel(
            patientsRepositry patientRepository,
            FileAppointmentRepository appointmentRepository,
            MedicationRepository medicationRepository,
            FileInvoiceRepository invoiceRepository,
            UserRepository userRepository) {

        this.patientRepository = patientRepository;
        this.appointmentRepository = appointmentRepository;
        this.medicationRepository = medicationRepository;
        this.invoiceRepository = invoiceRepository;
        this.userRepository = userRepository;

        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel dashboardContent = new JPanel();
        dashboardContent.setLayout(new BoxLayout(dashboardContent, BoxLayout.Y_AXIS));
        dashboardContent.setBackground(Theme.BACKGROUND);

        dashboardContent.add(createWelcomeSection());
        dashboardContent.add(Box.createVerticalStrut(25));
        dashboardContent.add(createStatisticsSection());
        dashboardContent.add(Box.createVerticalStrut(25));
        dashboardContent.add(createInformationSection());

        add(dashboardContent, BorderLayout.NORTH);

        refreshDashboard();
    }

    public void refreshDashboard() {
        LocalDate today = LocalDate.now();

        // 1. Total Patients
        int totalPatients = (patientRepository != null) ? patientRepository.count() : 0;
        patientsCard.setValue(String.valueOf(totalPatients));

        // 2. Today's Appointments & Waiting Count
        List<Appointment> todaysAppointments = (appointmentRepository != null)
                ? appointmentRepository.findAll().stream()
                        .filter(a -> a.getDateTime() != null && today.equals(a.getDateTime().toLocalDate()))
                        .sorted(Comparator.comparing(Appointment::getDateTime))
                        .toList()
                : List.of();

        appointmentsCard.setValue(String.valueOf(todaysAppointments.size()));

        long waitingCount = todaysAppointments.stream()
                .filter(a -> a.getStatus() != null && "WAITING".equalsIgnoreCase(a.getStatus().name()))
                .count();
        waitingCard.setValue(String.valueOf(waitingCount));

        // Populate Today's Appointments table
        appointmentsTableModel.setRowCount(0);
        for (Appointment a : todaysAppointments) {
            String patientName = resolvePatientName(a.getPatientId());
            String doctorName = resolveDoctorName(a.getDoctorId());
            String timeStr = a.getDateTime().format(TIME_FORMATTER);
            String statusStr = formatEnumLabel(a.getStatus() != null ? a.getStatus().name() : "");
            appointmentsTableModel.addRow(new Object[]{patientName, doctorName, timeStr, statusStr});
        }

        // 3. Today's Revenue (adjust date/amount getters to match Invoice)
        BigDecimal todayRevenue = BigDecimal.ZERO;
        if (invoiceRepository != null) {
            // Example if Invoice has getIssuedDate() / getDate() and getTotalAmount():
            // todayRevenue = invoiceRepository.findAll().stream()
            //         .filter(inv -> today.equals(inv.getDate()))
            //         .map(Invoice::getTotalAmount)
            //         .filter(Objects::nonNull)
            //         .reduce(BigDecimal.ZERO, BigDecimal::add);
        }
        revenueCard.setValue(formatEgp(todayRevenue));

        // 4. Pharmacy Low-Stock Alerts (adjust quantity getter to match Medication)
        refreshLowStockAlerts();
    }

    private void refreshLowStockAlerts() {
        alertsListPanel.removeAll();

        if (medicationRepository == null) {
            alertsListPanel.add(createEmptyAlertLabel("No medication data available."));
        } else {
            // Replace med.getQuantity() with your Medication stock getter (e.g., getStock() / getQuantityInStock())
            var lowStockMeds = medicationRepository.findAll().stream()
                    .filter(m -> false /* replace with: m.getQuantity() <= LOW_STOCK_THRESHOLD */)
                    .toList();

            if (lowStockMeds.isEmpty()) {
                alertsListPanel.add(createEmptyAlertLabel("All medications are well stocked."));
            } else {
                for (int i = 0; i < lowStockMeds.size(); i++) {
                    var med = lowStockMeds.get(i);
                    int qty = 0; // replace with: med.getQuantity()
                    Color color = qty <= 5 ? Theme.ERROR : Theme.WARNING;
                    alertsListPanel.add(createStockItem(med.getName(), qty + " units remaining", color));
                    if (i < lowStockMeds.size() - 1) {
                        alertsListPanel.add(Box.createVerticalStrut(15));
                    }
                }
            }
        }

        alertsListPanel.revalidate();
        alertsListPanel.repaint();
    }

    private String resolvePatientName(String patientId) {
        if (patientRepository == null || patientId == null) return patientId;
        return patientRepository.findById(patientId)
                .map(p -> p.getName() != null && !p.getName().isBlank() ? p.getName() : patientId)
                .orElse(patientId);
    }

    private String resolveDoctorName(String doctorId) {
        if (userRepository == null || doctorId == null) return doctorId;
        return userRepository.findById(doctorId)
                .map(u -> {
                    String name = (u.getFullName() != null && !u.getFullName().isBlank())
                            ? u.getFullName()
                            : u.getUsername();
                    return name.startsWith("Dr.") ? name : "Dr. " + name;
                })
                .orElse(doctorId);
    }

    private String formatEgp(BigDecimal amount) {
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.US);
        nf.setMinimumFractionDigits(0);
        nf.setMaximumFractionDigits(2);
        return nf.format(amount) + " EGP";
    }

    private String formatEnumLabel(String raw) {
        if (raw == null || raw.isBlank()) return "";
        String[] parts = raw.toLowerCase().split("_");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (!part.isEmpty()) {
                if (sb.length() > 0) sb.append(" ");
                sb.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
            }
        }
        return sb.toString();
    }

    private JLabel createEmptyAlertLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UIConstants.FONT_SUBTITLE);
        label.setForeground(Theme.TEXT_SECONDARY);
        return label;
    }

    private JPanel createWelcomeSection() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Theme.BACKGROUND);

        JLabel welcome = new JLabel("Hospital Overview");
        welcome.setFont(UIConstants.FONT_TITLE);
        welcome.setForeground(Theme.TEXT_PRIMARY);

        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy"));
        JLabel dateLabel = new JLabel(date);
        dateLabel.setFont(UIConstants.FONT_SUBTITLE);
        dateLabel.setForeground(Theme.TEXT_SECONDARY);

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setBackground(Theme.BACKGROUND);
        textPanel.add(welcome);
        textPanel.add(Box.createVerticalStrut(6));
        textPanel.add(dateLabel);

        panel.add(textPanel, BorderLayout.WEST);
        return panel;
    }

    private JPanel createStatisticsSection() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 16, 0));
        panel.setBackground(Theme.BACKGROUND);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 125));

        patientsCard = new StatCard("Total Patients", "0", Theme.PRIMARY);
        appointmentsCard = new StatCard("Today's Appointments", "0", Theme.SECONDARY);
        waitingCard = new StatCard("Waiting Patients", "0", Theme.WARNING);
        revenueCard = new StatCard("Today's Revenue", "0 EGP", Theme.PRIMARY);

        panel.add(patientsCard);
        panel.add(appointmentsCard);
        panel.add(waitingCard);
        panel.add(revenueCard);

        return panel;
    }

    private JPanel createInformationSection() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 20, 0));
        panel.setBackground(Theme.BACKGROUND);

        panel.add(createAppointmentsPanel());
        panel.add(createLowStockPanel());

        return panel;
    }

    private JPanel createAppointmentsPanel() {
        JPanel panel = createWhitePanel();
        panel.setLayout(new BorderLayout(0, 15));

        JLabel title = new JLabel("Today's Appointments");
        title.setFont(UIConstants.FONT_MEDIUM);
        title.setForeground(Theme.TEXT_PRIMARY);

        String[] columns = {"Patient", "Doctor", "Time", "Status"};
        appointmentsTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(appointmentsTableModel);
        table.setRowHeight(38);
        table.setFont(UIConstants.FONT_REGULAR);
        table.setForeground(Theme.TEXT_PRIMARY);
        table.setBackground(Theme.WHITE);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader header = table.getTableHeader();
        header.setFont(UIConstants.FONT_MEDIUM);
        header.setBackground(Theme.BACKGROUND);
        header.setForeground(Theme.TEXT_SECONDARY);
        header.setPreferredSize(new Dimension(0, 40));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Theme.WHITE);

        panel.add(title, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createLowStockPanel() {
        JPanel panel = createWhitePanel();
        panel.setLayout(new BorderLayout(0, 15));

        JLabel title = new JLabel("Pharmacy Alerts");
        title.setFont(UIConstants.FONT_MEDIUM);
        title.setForeground(Theme.TEXT_PRIMARY);

        alertsListPanel = new JPanel();
        alertsListPanel.setLayout(new BoxLayout(alertsListPanel, BoxLayout.Y_AXIS));
        alertsListPanel.setBackground(Theme.WHITE);

        panel.add(title, BorderLayout.NORTH);
        panel.add(alertsListPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createStockItem(String medication, String quantity, Color statusColor) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Theme.WHITE);

        JLabel nameLabel = new JLabel(medication);
        nameLabel.setFont(UIConstants.FONT_MEDIUM);
        nameLabel.setForeground(Theme.TEXT_PRIMARY);

        JLabel quantityLabel = new JLabel(quantity);
        quantityLabel.setFont(UIConstants.FONT_SUBTITLE);
        quantityLabel.setForeground(statusColor);

        panel.add(nameLabel, BorderLayout.NORTH);
        panel.add(quantityLabel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createWhitePanel() {
        JPanel panel = new JPanel();
        panel.setBackground(Theme.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        return panel;
    }
}
