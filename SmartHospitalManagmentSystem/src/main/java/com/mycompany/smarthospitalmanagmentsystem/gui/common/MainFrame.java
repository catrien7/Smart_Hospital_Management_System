package com.mycompany.smarthospitalmanagmentsystem.gui.common;

import com.mycompany.smarthospitalmanagmentsystem.domain.clinical.Consultation;

import com.mycompany.smarthospitalmanagmentsystem.facade.*;

import com.mycompany.smarthospitalmanagmentsystem.gui.appointments.AppointmentsPanel;
import com.mycompany.smarthospitalmanagmentsystem.gui.billing.BillingPanel;
import com.mycompany.smarthospitalmanagmentsystem.gui.clinical.*;
import com.mycompany.smarthospitalmanagmentsystem.gui.patients.viewPatientsPanel;
import com.mycompany.smarthospitalmanagmentsystem.gui.pharmacy.PharmacyPanel;
import com.mycompany.smarthospitalmanagmentsystem.gui.queue.PatientQueuePanel;
import com.mycompany.smarthospitalmanagmentsystem.gui.reports.ReportsPanel;

import com.mycompany.smarthospitalmanagmentsystem.gui.theme.Theme;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.UIConstants;

import com.mycompany.smarthospitalmanagmentsystem.proxy.*;
import com.mycompany.smarthospitalmanagmentsystem.staff.User;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public class MainFrame extends JFrame {

    private final SidebarPanel sidebar;
    private final TopBarPanel topBar;

    private final JPanel contentPanel;
    private final CardLayout cardLayout;

    private final Map<String, JPanel> pages =
            new LinkedHashMap<>();

    private final ClinicalPharmacyFacade clinicalFacade;
    private final PatientFacade patientFacade;

    private final AppointmentsProxy appointmentsProxy;
    private final PatientQueueProxy queueProxy;
    private final BillingFacade billingFacade;
    private final ReportsFacade reportsFacade;

    private final Session session;
    private final User currentUser;


    public MainFrame(
            ClinicalPharmacyFacade clinicalFacade,
            PatientFacade patientFacade,
            AppointmentsProxy appointmentsProxy,
            PatientQueueProxy queueProxy,
            BillingFacade billingFacade,
            ReportsFacade reportsFacade,
            Session session,
            User currentUser) {

        this.clinicalFacade = Objects.requireNonNull(clinicalFacade);
        this.patientFacade = Objects.requireNonNull(patientFacade);

        this.appointmentsProxy = Objects.requireNonNull(appointmentsProxy);
        this.queueProxy = Objects.requireNonNull(queueProxy);

        this.billingFacade = Objects.requireNonNull(billingFacade);
        this.reportsFacade = Objects.requireNonNull(reportsFacade);

        this.session = Objects.requireNonNull(session);
        this.currentUser = Objects.requireNonNull(currentUser);

        setTitle("Smart Hospital Management System");

        setSize(
                UIConstants.WINDOW_WIDTH,
                UIConstants.WINDOW_HEIGHT
        );

        setMinimumSize(
                new Dimension(
                        UIConstants.MIN_WINDOW_WIDTH,
                        UIConstants.MIN_WINDOW_HEIGHT
                )
        );

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        sidebar = new SidebarPanel(this::showPage);

        topBar = new TopBarPanel();

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);

        initializeLayout();
        createPages();

        showPage("Dashboard");
    }


    private void initializeLayout() {

        JPanel mainContainer =
                new JPanel(new BorderLayout());

        mainContainer.setBackground(Theme.BACKGROUND);

        contentPanel.setBackground(Theme.BACKGROUND);

        JPanel rightPanel =
                new JPanel(new BorderLayout());

        rightPanel.setBackground(Theme.BACKGROUND);

        rightPanel.add(topBar, BorderLayout.NORTH);
        rightPanel.add(contentPanel, BorderLayout.CENTER);

        mainContainer.add(sidebar, BorderLayout.WEST);
        mainContainer.add(rightPanel, BorderLayout.CENTER);

        setContentPane(mainContainer);
    }


    private void createPages() {

        addPage(
                "Dashboard",
                new MainDashboardPanel(reportsFacade)
        );

        addPage(
                "Patients",
                new viewPatientsPanel(patientFacade)
        );

        addPage(
                "Appointments",
                new AppointmentsPanel(appointmentsProxy)
        );

        addPage(
                "Queue",
                new PatientQueuePanel(queueProxy, this::openConsultationWorkspace)
        );

        addPage(
                "Clinical",
                new ConsultationPanel(
                        clinicalFacade,
                        this::openConsultationWorkspace
                )
        );

        addPage(
                "Pharmacy",
                new PharmacyPanel(clinicalFacade)
        );

        addPage(
                "Billing",
                new BillingPanel(billingFacade, session)
        );

        addPage(
                "Reports",
                new ReportsPanel(reportsFacade)
        );

        // Staff GUI is not currently implemented
        addPlaceholderPage("Staff");
    }


    private void addPage(String name, JPanel panel) {

        JPanel oldPage = pages.put(name, panel);

        if (oldPage != null) {
            contentPanel.remove(oldPage);
        }

        contentPanel.add(panel, name);
    }


    private void openConsultationWorkspace(
            Consultation consultation) {

        ConsultationWorkspacePanel workspace =
                new ConsultationWorkspacePanel(
                        clinicalFacade,
                        consultation,
                        currentUser,
                        () -> showPage("Clinical")
                );

        addPage("Consultation Workspace", workspace);

        showPage("Consultation Workspace");
    }


    private void addPlaceholderPage(String name) {

        JPanel panel = new JPanel(new BorderLayout());

        panel.setBackground(Theme.BACKGROUND);

        JLabel message = new JLabel(
                name + " module is not implemented yet.",
                SwingConstants.CENTER
        );

        message.setFont(UIConstants.FONT_TITLE);

        panel.add(message, BorderLayout.CENTER);

        addPage(name, panel);
    }


    public void showPage(String pageName) {

        if (!pages.containsKey(pageName)) {
            return;
        }

        cardLayout.show(contentPanel, pageName);

        // Consultation records may have been created from the Queue page
        // after this panel was first initialized. Reload them on navigation.
        if ("Clinical".equals(pageName)) {
            JPanel clinicalPage = pages.get("Clinical");
            if (clinicalPage instanceof ConsultationPanel consultationPanel) {
                consultationPanel.refreshData();
            }
        }

        topBar.setPageTitle(pageName);

        sidebar.setActivePage(pageName);
    }
}