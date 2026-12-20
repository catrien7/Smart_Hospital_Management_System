package com.mycompany.smarthospitalmanagmentsystem.gui.reports;

import com.mycompany.smarthospitalmanagmentsystem.facade.ReportsFacade;
import com.mycompany.smarthospitalmanagmentsystem.proxy.Session;
import com.mycompany.smarthospitalmanagmentsystem.proxy.permission.Permissions;
import com.mycompany.smarthospitalmanagmentsystem.staff.User;
import com.mycompany.smarthospitalmanagmentsystem.util.Result;
import com.mycompany.smarthospitalmanagmentsystem.report.reportGUI.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;

public class ReportsPanel extends JPanel {

    private final ReportsFacade reportsFacade;

    // Dashboard KPI labels
    private final JLabel lblRegisteredPatients = new JLabel("—");
    private final JLabel lblTodaysAppointments = new JLabel("—");
    private final JLabel lblWaitingPatients = new JLabel("—");
    private final JLabel lblCompletedCancelled = new JLabel("—");
    private final JLabel lblRevenueToday = new JLabel("—");
    private final JLabel lblOutstandingBalance = new JLabel("—");

    // Report filter controls
    private final JComboBox<ReportType> cmbReportType = new JComboBox<>();
    private final JTextField txtStartDate = new JTextField(10);
    private final JTextField txtEndDate = new JTextField(10);
    private final JTextField txtSearchFilter = new JTextField(14);
    private final JButton btnRunReport = new JButton("Run Report");
    private final JButton btnRefreshDashboard = new JButton("Refresh Dashboard");

    // Report table, title, summary & status
    private final JLabel lblReportTitle = new JLabel("Report Output");
    private final DefaultTableModel tableModel = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable reportTable = new JTable(tableModel);
    private final JTextArea txtSummary = new JTextArea(3, 40);
    private final JLabel lblStatus = new JLabel("Ready");

    public ReportsPanel(ReportsFacade reportsFacade, Session session) {
        this.reportsFacade = Objects.requireNonNull(reportsFacade, "reportsFacade must not be null");
        Objects.requireNonNull(session, "session must not be null");
        fillReportTypes(session);
        initLayout();
        initListeners();
        loadInitialData();
    }

    private void initLayout() {
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(16, 16, 16, 16));
        setBackground(new Color(245, 247, 250));

        JPanel topSection = new JPanel();
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));
        topSection.setOpaque(false);

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel title = new JLabel("Reports & Dashboard");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        JLabel subtitle = new JLabel("Real-time hospital metrics and operational reports");
        subtitle.setForeground(new Color(90, 102, 118));

        JPanel titleStack = new JPanel();
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));
        titleStack.setOpaque(false);
        titleStack.add(title);
        titleStack.add(Box.createVerticalStrut(2));
        titleStack.add(subtitle);

        headerPanel.add(titleStack, BorderLayout.WEST);
        headerPanel.add(btnRefreshDashboard, BorderLayout.EAST);
        topSection.add(headerPanel);
        topSection.add(Box.createVerticalStrut(12));

        // KPI Cards
        JPanel kpiGrid = new JPanel(new GridLayout(2, 3, 12, 12));
        kpiGrid.setOpaque(false);
        kpiGrid.add(createKpiCard("Registered Patients", lblRegisteredPatients, new Color(37, 99, 235)));
        kpiGrid.add(createKpiCard("Today's Appointments", lblTodaysAppointments, new Color(13, 148, 136)));
        kpiGrid.add(createKpiCard("Waiting Patients", lblWaitingPatients, new Color(217, 119, 6)));
        kpiGrid.add(createKpiCard("Completed / Cancelled Today", lblCompletedCancelled, new Color(22, 163, 74)));
        kpiGrid.add(createKpiCard("Revenue Today", lblRevenueToday, new Color(124, 58, 237)));
        kpiGrid.add(createKpiCard("Outstanding Balance", lblOutstandingBalance, new Color(220, 38, 38)));
        topSection.add(kpiGrid);
        topSection.add(Box.createVerticalStrut(14));

        // Filter & Run Bar
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        filterPanel.setBackground(Color.WHITE);
        filterPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                new EmptyBorder(6, 10, 6, 10)
        ));

        LocalDate today = LocalDate.now();
        txtStartDate.setText(today.withDayOfMonth(1).toString());
        txtEndDate.setText(today.toString());

        btnRunReport.setBackground(new Color(37, 99, 235));
        btnRunReport.setForeground(Color.WHITE);
        btnRunReport.setFocusPainted(false);

        filterPanel.add(new JLabel("Report:"));
        filterPanel.add(cmbReportType);
        filterPanel.add(new JLabel("Start (YYYY-MM-DD):"));
        filterPanel.add(txtStartDate);
        filterPanel.add(new JLabel("End (YYYY-MM-DD):"));
        filterPanel.add(txtEndDate);
        filterPanel.add(new JLabel("Filter:"));
        filterPanel.add(txtSearchFilter);
        filterPanel.add(btnRunReport);

        topSection.add(filterPanel);
        add(topSection, BorderLayout.NORTH);

        // Center: Table + Summary
        JPanel centerPanel = new JPanel(new BorderLayout(8, 8));
        centerPanel.setOpaque(false);

        lblReportTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblReportTitle.setForeground(new Color(30, 41, 59));
        centerPanel.add(lblReportTitle, BorderLayout.NORTH);

        reportTable.setFillsViewportHeight(true);
        reportTable.setRowHeight(26);
        reportTable.setAutoCreateRowSorter(true);

        txtSummary.setEditable(false);
        txtSummary.setLineWrap(true);
        txtSummary.setWrapStyleWord(true);
        txtSummary.setBackground(new Color(248, 250, 252));
        txtSummary.setBorder(new EmptyBorder(8, 10, 8, 10));

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(reportTable),
                new JScrollPane(txtSummary)
        );
        splitPane.setResizeWeight(0.82);
        centerPanel.add(splitPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // Bottom status bar
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setOpaque(false);
        lblStatus.setForeground(new Color(71, 85, 105));
        statusBar.add(lblStatus, BorderLayout.WEST);
        add(statusBar, BorderLayout.SOUTH);
    }

    private JPanel createKpiCard(String labelText, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(6, 4));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(226, 232, 240)),
                        new EmptyBorder(10, 12, 10, 12)
                )
        ));

        JLabel titleLabel = new JLabel(labelText);
        titleLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        titleLabel.setForeground(new Color(100, 116, 139));

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        valueLabel.setForeground(new Color(15, 23, 42));

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private void initListeners() {
        btnRefreshDashboard.addActionListener(e -> loadDashboard());
        btnRunReport.addActionListener(e -> executeReport());
        txtSearchFilter.addActionListener(e -> executeReport());
    }

    /** Offers only the report types the logged-in role may run. */
    private void fillReportTypes(Session session) {
        User user = session.getCurrentUser();
        for (ReportType type : ReportType.values()) {
            if (user != null && Permissions.canRunReport(user.getRole(), type)) {
                cmbReportType.addItem(type);
            }
        }
        boolean any = cmbReportType.getItemCount() > 0;
        btnRunReport.setEnabled(any);
        txtStartDate.setEnabled(any);
        txtEndDate.setEnabled(any);
        txtSearchFilter.setEnabled(any);
    }

    private void loadInitialData() {
        loadDashboard();
        if (cmbReportType.getItemCount() > 0) {
            executeReport();
        } else {
            lblStatus.setText("No reports are available for your role.");
        }
    }

    public void loadDashboard() {
        Result<DashboardSnapshot> res = reportsFacade.getDashboard();
        if (res.isOk() && res.getValue() != null) {
            DashboardSnapshot snap = res.getValue();
            lblRegisteredPatients.setText(String.valueOf(snap.registeredPatients()));
            lblTodaysAppointments.setText(String.valueOf(snap.todaysAppointments()));
            lblWaitingPatients.setText(String.valueOf(snap.waitingPatients()));
            lblCompletedCancelled.setText(snap.completedToday() + " / " + snap.cancelledToday());
            lblRevenueToday.setText(formatEgp(snap.revenueToday()));
            lblOutstandingBalance.setText(formatEgp(snap.outstandingBalance()));

            String timestamp = snap.generatedAt() != null
                    ? snap.generatedAt().toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
                    : LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));

            int lowStockCount = snap.lowStock() != null ? snap.lowStock().size() : 0;
            int scheduleCount = snap.todaysSchedule() != null ? snap.todaysSchedule().size() : 0;
            lblStatus.setText(String.format(
                    "Dashboard refreshed at %s | Low stock: %d | Today's schedule: %d",
                    timestamp, lowStockCount, scheduleCount
            ));
        } else {
            String msg = res.getError().message() != null ? res.getError().message() : "Unable to load dashboard.";
            lblStatus.setText("Dashboard error: " + msg);
            JOptionPane.showMessageDialog(this, msg, "Dashboard Error", JOptionPane.WARNING_MESSAGE);
        }
    }

    public void executeReport() {
        ReportType selectedType = (ReportType) cmbReportType.getSelectedItem();
        if (selectedType == null) {
            JOptionPane.showMessageDialog(this, "Please select a report type.", "Missing Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate start;
        LocalDate end;
        try {
            start = LocalDate.parse(txtStartDate.getText().trim());
            end = LocalDate.parse(txtEndDate.getText().trim());
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter valid dates in YYYY-MM-DD format.",
                    "Invalid Date Format",
                    JOptionPane.ERROR_MESSAGE
            );
            lblStatus.setText("Invalid date format.");
            return;
        }

        Result<ReportResult> res = reportsFacade.runReport(selectedType, start, end);
        if (!res.isOk() || res.getValue() == null) {
            String errorMsg = res.getError().message() != null ? res.getError().message() : "Failed to run report.";
            lblStatus.setText("Report error: " + errorMsg);
            JOptionPane.showMessageDialog(this, errorMsg, "Report Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        ReportResult filtered = res.getValue().filtered(txtSearchFilter.getText());
        lblReportTitle.setText(
                filtered.getTitle() != null && !filtered.getTitle().isBlank()
                        ? filtered.getTitle()
                        : selectedType.toString()
        );

        List<String> cols = filtered.getColumns();
        List<List<Object>> rows = filtered.getRows();

        String[] columnNames = cols.toArray(String[]::new);
        Object[][] data = new Object[rows.size()][columnNames.length];
        for (int r = 0; r < rows.size(); r++) {
            List<Object> rowCells = rows.get(r);
            for (int c = 0; c < columnNames.length; c++) {
                data[r][c] = c < rowCells.size() ? rowCells.get(c) : "";
            }
        }

        tableModel.setDataVector(data, columnNames);
        txtSummary.setText(
                filtered.isEmpty()
                        ? "No records match the selected report or filter."
                        : filtered.getSummary()
        );
        lblStatus.setText(String.format(
                "Showing %d row(s) for %s (%s to %s)",
                rows.size(), selectedType, start, end
        ));
    }

    private static String formatEgp(BigDecimal amount) {
        BigDecimal safe = amount != null ? amount : BigDecimal.ZERO;
        return String.format("EGP %,.2f", safe);
    }
}