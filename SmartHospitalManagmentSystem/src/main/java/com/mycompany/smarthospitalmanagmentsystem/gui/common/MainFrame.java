package com.mycompany.smarthospitalmanagmentsystem.gui.common;

import com.mycompany.smarthospitalmanagmentsystem.domain.clinical.Consultation;
import com.mycompany.smarthospitalmanagmentsystem.facade.BillingFacade;
import com.mycompany.smarthospitalmanagmentsystem.facade.ClinicalPharmacyFacade;
import com.mycompany.smarthospitalmanagmentsystem.facade.ReportsFacade;
import com.mycompany.smarthospitalmanagmentsystem.gui.billing.BillingPanel;
import com.mycompany.smarthospitalmanagmentsystem.gui.clinical.ConsultationPanel;
import com.mycompany.smarthospitalmanagmentsystem.gui.clinical.ConsultationWorkspacePanel;
import com.mycompany.smarthospitalmanagmentsystem.gui.pharmacy.PharmacyPanel;
import com.mycompany.smarthospitalmanagmentsystem.gui.reports.ReportsPanel;
import com.mycompany.smarthospitalmanagmentsystem.gui.staff.StaffPanel;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.Theme;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.UIConstants;
import com.mycompany.smarthospitalmanagmentsystem.proxy.*;
import com.mycompany.smarthospitalmanagmentsystem.staff.User;
import com.mycompany.smarthospitalmanagmentsystem.repository.*;
import com.mycompany.smarthospitalmanagmentsystem.gui.patients.PatientsPanel;
import com.mycompany.smarthospitalmanagmentsystem.util.IdGenerator;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public class MainFrame extends JFrame {

    // Main GUI components
    private final SidebarPanel sidebar;
    private final TopBarPanel topBar;

    // Page navigation
    private final JPanel contentPanel;
    private final CardLayout cardLayout;

    // Stores application pages
    private final Map<String, JPanel> pages = new LinkedHashMap<>();

    // Backend, session, and current user
    private final ClinicalPharmacyFacade clinicalFacade;
    private final BillingFacade billingFacade;
    private final ReportsFacade reportsFacade;
    private final Session session;
    private final User currentUser;

    private StaffPanel staffPanel;
    private BillingPanel billingPanel;
    private ReportsPanel reportsPanel;
    private PatientsPanel patientsPanel;
    private FileDepartmentRepository departmentRepository;

    private final NavigationProxy navigationProxy;
    private IdGenerator idGenerator;
    public void setDepartmentRepository(FileDepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    // ==========================================
    // CONSTRUCTORS
    // ==========================================
    public MainFrame(
            ClinicalPharmacyFacade clinicalFacade,
            User currentUser) {
        this(clinicalFacade, null, null, null, currentUser);

    }

    public MainFrame(
            ClinicalPharmacyFacade clinicalFacade,
            BillingFacade billingFacade,
            ReportsFacade reportsFacade,
            Session session,
            User currentUser) {

        this.clinicalFacade = Objects.requireNonNull(
                clinicalFacade,
                "Clinical Pharmacy Facade cannot be null."
        );

        this.billingFacade = billingFacade;
        this.reportsFacade = reportsFacade;
        this.session = session;

        this.currentUser = Objects.requireNonNull(
                currentUser,
                "Current user cannot be null."
        );

        this.navigationProxy = new NavigationProxy(session);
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

        // Initialize GUI components
        sidebar = new SidebarPanel(this::showPage);

        topBar = new TopBarPanel(session);

        cardLayout = new CardLayout();

        contentPanel = new JPanel(cardLayout);

        // Build application
        initializeLayout();

        createPages();

        showPage("Dashboard");
    }

    public void setStaffPanel(StaffPanel staffPanel) {
        this.staffPanel = staffPanel;
        if (staffPanel != null) {
            addPage("Staff", staffPanel);
        } else {
            addPlaceholderPage("Staff");
        }
    }

    public void setStaffProxy(StaffProxy staffProxy) {
        if (staffProxy != null && session != null) {
            setStaffPanel(new StaffPanel(staffProxy, session, departmentRepository));
        }
    }

    public void setPatientsPanel(PatientsPanel patientsPanel) {
        this.patientsPanel = patientsPanel;
        if (patientsPanel != null) {
            addPage("Patients", patientsPanel);
        } else {
            addPlaceholderPage("Patients");
        }
    }

    public void setPatientsProxy(PatientsProxy patientsProxy) {
        if (patientsProxy != null) {
            setPatientsPanel(new PatientsPanel(patientsProxy,idGenerator));
        }
    }

    // ==========================================
    // MAIN LAYOUT
    // ==========================================
    private void initializeLayout() {

        JPanel mainContainer = new JPanel(
                new BorderLayout()
        );

        mainContainer.setBackground(Theme.BACKGROUND);

        contentPanel.setBackground(Theme.BACKGROUND);

        JPanel rightPanel = new JPanel(
                new BorderLayout()
        );

        rightPanel.setBackground(Theme.BACKGROUND);

        rightPanel.add(
                topBar,
                BorderLayout.NORTH
        );

        rightPanel.add(
                contentPanel,
                BorderLayout.CENTER
        );

        mainContainer.add(
                sidebar,
                BorderLayout.WEST
        );

        mainContainer.add(
                rightPanel,
                BorderLayout.CENTER
        );

        setContentPane(mainContainer);
    }

    // ==========================================
    // CREATE APPLICATION PAGES
    // ==========================================
    private void createPages() {

        // Dashboard
        addPage(
                "Dashboard",
                new MainDashboardPanel()
        );

        // Clinical consultations
        addPage(
                "Clinical",
                new ConsultationPanel(
                        clinicalFacade,
                        this::openConsultationWorkspace
                )
        );

        // Temporary placeholders
        addPlaceholderPage("Patients");

        addPlaceholderPage("Appointments");

        addPlaceholderPage("Queue");

        addPage("Pharmacy", new PharmacyPanel(clinicalFacade));

        addPlaceholderPage("Staff");

        if (billingFacade != null && session != null) {
            billingPanel = new BillingPanel(billingFacade, session);
            addPage("Billing", billingPanel);
        } else {
            addPlaceholderPage("Billing");
        }

        if (reportsFacade != null) {
            reportsPanel = new ReportsPanel(reportsFacade, session);
            addPage("Reports", reportsPanel);
        } else {
            addPlaceholderPage("Reports");
        }
    }

    // ==========================================
    // ADD PAGE
    // ==========================================
    private void addPage(
            String pageName,
            JPanel panel) {

        JPanel oldPage = pages.put(
                pageName,
                panel
        );

        if (oldPage != null) {
            contentPanel.remove(oldPage);
        }

        contentPanel.add(
                panel,
                pageName
        );

        contentPanel.revalidate();

        contentPanel.repaint();
    }

    // ==========================================
    // OPEN CONSULTATION WORKSPACE
    // ==========================================
    private void openConsultationWorkspace(
            Consultation consultation) {

        String pageName = "Consultation Workspace";

        ConsultationWorkspacePanel workspace
                = new ConsultationWorkspacePanel(
                        clinicalFacade,
                        consultation,
                        currentUser,
                        () -> showPage("Clinical")
                );

        addPage(
                pageName,
                workspace
        );

        showPage(pageName);
    }

    // ==========================================
    // PLACEHOLDER PAGES
    // ==========================================
    private void addPlaceholderPage(
            String pageName) {

        JPanel panel = new JPanel(
                new BorderLayout()
        );

        panel.setBackground(Theme.BACKGROUND);

        panel.setBorder(
                BorderFactory.createEmptyBorder(
                        UIConstants.MAIN_PADDING,
                        UIConstants.MAIN_PADDING,
                        UIConstants.MAIN_PADDING,
                        UIConstants.MAIN_PADDING
                )
        );

        JPanel placeholder = new JPanel();

        placeholder.setLayout(
                new BoxLayout(
                        placeholder,
                        BoxLayout.Y_AXIS
                )
        );

        placeholder.setBackground(Theme.WHITE);

        placeholder.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                Theme.BORDER
                        ),
                        BorderFactory.createEmptyBorder(
                                25, 25, 25, 25
                        )
                )
        );

        JLabel title = new JLabel(pageName);

        title.setFont(UIConstants.FONT_TITLE);

        title.setForeground(Theme.TEXT_PRIMARY);

        JLabel description = new JLabel(
                "The " + pageName + " module is not integrated yet."
        );

        description.setFont(UIConstants.FONT_REGULAR);

        description.setForeground(Theme.TEXT_SECONDARY);

        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        description.setAlignmentX(Component.LEFT_ALIGNMENT);

        placeholder.add(title);

        placeholder.add(
                Box.createVerticalStrut(12)
        );

        placeholder.add(description);

        panel.add(
                placeholder,
                BorderLayout.NORTH
        );

        addPage(
                pageName,
                panel
        );
    }

    // ==========================================
    // NAVIGATION
    // ==========================================
    public void showPage(String pageName) {

        if (!pages.containsKey(pageName)) {
            return;
        }

        if (navigationProxy != null && !navigationProxy.canOpenPage(pageName)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Access denied for role: " + session.getCurrentUser().getRole(),
                    "Access Denied",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        if ("Staff".equals(pageName) && staffPanel != null) {
            staffPanel.refreshUsers();
        } else if ("Billing".equals(pageName) && billingPanel != null) {
            billingPanel.refreshData();
        } else if ("Reports".equals(pageName) && reportsPanel != null) {
            reportsPanel.loadDashboard();
        }

        if ("Staff".equals(pageName) && staffPanel != null) {
            staffPanel.refreshUsers();
        } else if ("Patients".equals(pageName) && patientsPanel != null) {
            patientsPanel.refreshPatients();
        } else if ("Billing".equals(pageName) && billingPanel != null) {
            billingPanel.refreshData();
        } else if ("Reports".equals(pageName) && reportsPanel != null) {
            reportsPanel.loadDashboard();
        }

        cardLayout.show(contentPanel, pageName);
        topBar.setPageTitle(pageName);
        topBar.refreshUser(session);
        sidebar.setActivePage(pageName);
    }

}