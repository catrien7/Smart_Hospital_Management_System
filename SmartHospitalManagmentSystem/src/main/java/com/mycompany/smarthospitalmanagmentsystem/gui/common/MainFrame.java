package com.mycompany.smarthospitalmanagmentsystem.gui.common;

import com.mycompany.smarthospitalmanagmentsystem.gui.patients.viewPatientsPanel;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.Theme;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.UIConstants;
import com.mycompany.smarthospitalmanagmentsystem.repository.patientsRepositry;
import com.mycompany.smarthospitalmanagmentsystem.repository.userRepositry;
import com.mycompany.smarthospitalmanagmentsystem.services.authService;
import com.mycompany.smarthospitalmanagmentsystem.services.patientService;
import com.mycompany.smarthospitalmanagmentsystem.staff.User;
import com.mycompany.smarthospitalmanagmentsystem.util.Role;
import com.mycompany.smarthospitalmanagmentsystem.validation.passwordHasher;
import com.mycompany.smarthospitalmanagmentsystem.facade.*;
import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainFrame extends JFrame {

    private final SidebarPanel sidebar;

    private final TopBarPanel topBar;

    private final JPanel contentPanel;

    private final CardLayout cardLayout;

    private final Map<String, JPanel> pages = new LinkedHashMap<>();
    private final PatientFacade patientFacade;

    public MainFrame(PatientFacade patientFacade) {
        
        this.patientFacade = patientFacade;

        setTitle("Smart Hospital Management System");

        setSize(
                UIConstants.WINDOW_WIDTH,
                UIConstants.WINDOW_HEIGHT
        );

        setMinimumSize(new Dimension(
                UIConstants.MIN_WINDOW_WIDTH,
                UIConstants.MIN_WINDOW_HEIGHT
        ));

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLocationRelativeTo(null);

        JPanel mainContainer = new JPanel(new BorderLayout());

        mainContainer.setBackground(Theme.BACKGROUND);

        sidebar = new SidebarPanel(this::showPage);

        topBar = new TopBarPanel();

        cardLayout = new CardLayout();

        contentPanel = new JPanel(cardLayout);

        contentPanel.setBackground(Theme.BACKGROUND);

        createPages();

        JPanel rightPanel = new JPanel(new BorderLayout());

        rightPanel.add(topBar, BorderLayout.NORTH);
        rightPanel.add(contentPanel, BorderLayout.CENTER);

        mainContainer.add(sidebar, BorderLayout.WEST);
        mainContainer.add(rightPanel, BorderLayout.CENTER);

        setContentPane(mainContainer);

        showPage("Dashboard");

        setVisible(true);
    }

    private void createPages() {

        addPage("Dashboard");
        addPage("Patients", new viewPatientsPanel(patientFacade));
        addPage("Appointments");
        addPage("Queue");
        addPage("Clinical");
        addPage("Pharmacy");
        addPage("Staff");
        addPage("Billing");
        addPage("Reports");
    }
    private void addPage(String pageName) {

        JPanel panel = new JPanel(new BorderLayout());

        panel.setBackground(Theme.BACKGROUND);

        panel.setBorder(BorderFactory.createEmptyBorder(
                UIConstants.MAIN_PADDING,
                UIConstants.MAIN_PADDING,
                UIConstants.MAIN_PADDING,
                UIConstants.MAIN_PADDING
        ));

        JLabel title = new JLabel(pageName);

        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);

        JLabel description = new JLabel(
                "The " + pageName + " module will appear here."
        );

        description.setFont(UIConstants.FONT_REGULAR);
        description.setForeground(Theme.TEXT_SECONDARY);

        JPanel placeholder = new JPanel();

        placeholder.setLayout(new BoxLayout(
                placeholder, BoxLayout.Y_AXIS
        ));

        placeholder.setBackground(Theme.CARD_BACKGROUND);

        placeholder.setBorder(BorderFactory.createCompoundBorder(

                BorderFactory.createLineBorder(Theme.BORDER),

                BorderFactory.createEmptyBorder(
                        25, 25, 25, 25
                )
        ));

        placeholder.add(title);
        placeholder.add(Box.createVerticalStrut(12));
        placeholder.add(description);

        panel.add(placeholder, BorderLayout.NORTH);

        contentPanel.add(panel, pageName);

        pages.put(pageName, panel);
    }

   private void addPage(String pageName, JPanel panel) {
    contentPanel.add(panel, pageName);
    pages.put(pageName, panel);
   }
  
  
  
  
    public void showPage(String pageName) {

        if (!pages.containsKey(pageName)) {
            return;
        }

        cardLayout.show(contentPanel, pageName);

        topBar.setPageTitle(pageName);

        sidebar.setActivePage(pageName);
    }



public static void main(String[] args) {
    patientsRepositry pr=new patientsRepositry();
    pr.loadPatients();
    patientService ps=new patientService(pr);
    PatientFacade p=new PatientFacade(ps);
    userRepositry userRepo = new userRepositry();

userRepo.loadUsers();

passwordHasher hasher = new passwordHasher();

if (userRepo.findAll().isEmpty()) {

    User admin = new User(
        "ADMIN-001",
        "System Administrator",
        "admin",
        hasher.hashPassword("admin123"),
        "01000000000",
        "admin@hospital.com",
        Role.ADMINISTRATOR
    );

    userRepo.save(admin);
}
   authService auth = new authService(userRepo, hasher);

SwingUtilities.invokeLater(() -> {

    JFrame loginWindow = new JFrame("Smart Hospital - Login");

    LoginFrame loginPanel = new LoginFrame(auth);

    loginWindow.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    loginWindow.setSize(500, 450);
    loginWindow.setLocationRelativeTo(null);

    loginWindow.add(loginPanel);

    loginPanel.setOnLoginSuccess(() -> {
        loginWindow.dispose();
        new MainFrame(p);
    });

    loginWindow.setVisible(true);
});

}}