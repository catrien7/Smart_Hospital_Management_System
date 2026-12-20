package com.mycompany.smarthospitalmanagmentsystem;

import com.mycompany.smarthospitalmanagmentsystem.facade.*;
import com.mycompany.smarthospitalmanagmentsystem.gui.common.*;

import com.mycompany.smarthospitalmanagmentsystem.proxy.*;

import com.mycompany.smarthospitalmanagmentsystem.repository.*;
import com.mycompany.smarthospitalmanagmentsystem.repository.appointment.*;
import com.mycompany.smarthospitalmanagmentsystem.repository.queue.*;

import com.mycompany.smarthospitalmanagmentsystem.services.*;
import com.mycompany.smarthospitalmanagmentsystem.service.*;

import com.mycompany.smarthospitalmanagmentsystem.staff.*;
import com.mycompany.smarthospitalmanagmentsystem.staff.strategy.queue.FifoStrategy;

import com.mycompany.smarthospitalmanagmentsystem.util.*;
import com.mycompany.smarthospitalmanagmentsystem.validation.passwordHasher;

import javax.swing.*;

import java.time.Clock;


public class SmartHospitalManagmentSystem {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {

                initializeApplication();

            } catch (Exception e) {

                e.printStackTrace();

                JOptionPane.showMessageDialog(
                        null,
                        "Application initialization failed:\n"
                                + e.getMessage(),
                        "Startup Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }


    private static void initializeApplication() {

        // =========================================
        // 1. REPOSITORIES
        // =========================================

        patientsRepositry patientRepository =
                new patientsRepositry();

        ConsultationRepository consultationRepository =
                new ConsultationRepository();

        MedicalRecordRepository medicalRecordRepository =
                new MedicalRecordRepository();

        TestRequestRepository testRequestRepository =
                new TestRequestRepository();

        PrescriptionRepository prescriptionRepository =
                new PrescriptionRepository();

        MedicationRepository medicationRepository =
                new MedicationRepository();

        UserRepository userRepository =
                new FileUserRepository("data/users/users.ser");

        AppointmentRepository appointmentRepository =
                new FileAppointmentRepository();

        QueueRepository queueRepository =
                new FileQueueRepository();

        InvoiceRepository invoiceRepository =
                new FileInvoiceRepository("data/invoices/invoices.ser");

        DoctorRepository docRepo = new FileDoctorRepository();


        // =========================================
        // 2. ID GENERATOR
        // =========================================

        IdGenerator ids = new IdGenerator(
                new com.mycompany.smarthospitalmanagmentsystem.DataPreservation.FileHandler<>(),
                "data/id-counters.ser"
        );


        // =========================================
        // 3. PATIENT SERVICE AND FACADE
        // =========================================

        patientService patientService =
                new patientService(patientRepository);

        PatientFacade patientFacade =
                new PatientFacade(patientService);


        // =========================================
        // 4. CLINICAL AND PHARMACY
        // =========================================

        ConsultationService consultationService =
                new ConsultationService(
                        consultationRepository,
                        medicalRecordRepository,
                        testRequestRepository,
                        prescriptionRepository,
                        patientRepository
                );

        InventoryService inventoryService =
                new InventoryService(medicationRepository);

        PharmacyService pharmacyService =
                new PharmacyService(
                        prescriptionRepository,
                        inventoryService
                );

        MedicalRecordProxy medicalRecordProxy =
                new MedicalRecordProxy(
                        new RealMedicalRecordAccess(
                                consultationService
                        )
                );

        ClinicalPharmacyFacade clinicalFacade =
                new ClinicalPharmacyFacade(
                        consultationService,
                        inventoryService,
                        pharmacyService,
                        medicalRecordProxy
                );


        // =========================================
        // 5. APPOINTMENTS
        // =========================================

        AvailabilityService availabilityService =
                new AvailabilityService(appointmentRepository,docRepo);

        AppointmentService appointmentService =
                new AppointmentService(
                        appointmentRepository,
                        availabilityService
                );


        // =========================================
        // 6. QUEUE
        // =========================================

        QueueService queueService =
                new QueueService(
                        queueRepository,
                        new TokenGenerator(),
                        new FifoStrategy(),
                        appointmentService
                );


        // =========================================
        // 7. BILLING
        // =========================================

        BillingService billingService =
                new BillingService(
                        invoiceRepository,
                        patientRepository,
                        ids,
                        Clock.systemDefaultZone()
                );

        BillingFacade realBillingFacade =
                new DefaultBillingFacade(billingService);


        // =========================================
        // 8. AUTHENTICATION
        // =========================================

        passwordHasher hasher = new passwordHasher();

        // Create a test doctor only if the username
        // does not already exist.

        if (!userRepository.existsByUsername("testdoctor")) {

            User testDoctor = new User(
                    "DOC-001",
                    "Dr. Test Doctor",
                    "testdoctor",
                    hasher.hashPassword("123456"),
                    "01000000000",
                    "doctor@test.com",
                    Role.DOCTOR
            );

            userRepository.save(testDoctor);
        }

        authService auth =
                new authService(userRepository, hasher);


        // =========================================
        // 9. REPORTING
        // =========================================

        ReportService reportService =
                new ReportService(
                        invoiceRepository,
                        userRepository,
                        medicationRepository,
                        patientRepository,

                        // Appointment information
                        range -> appointmentRepository.findAll()
                                .stream()
                                .filter(a -> range.contains(a.getDateTime()))
                                .map(a ->
                                        new com.mycompany.smarthospitalmanagmentsystem.report.reportGUI.AppointmentInfo(
                                                a.getId(),
                                                a.getDateTime().toLocalDate(),
                                                a.getDateTime().toLocalTime(),
                                                a.getDoctorId(),
                                                a.getPatientId(),
                                                a.getStatus().toString()
                                        )
                                )
                                .toList(),

                        // Waiting queue count
                        () -> 0,

                        Clock.systemDefaultZone()
                );

        ReportsFacade reportsFacade =
                new DefaultReportsFacade(reportService);


        // =========================================
        // 10. LOGIN WINDOW AND SESSION
        // =========================================

        Session session = new Session();

        JFrame loginWindow =
                new JFrame("Smart Hospital - Login");

        LoginFrame loginPanel =
                new LoginFrame(auth);

        loginPanel.setOnLoginSuccess(() -> {

            User loggedInUser = auth.getCurrentUser();

            if (loggedInUser == null) {
                JOptionPane.showMessageDialog(
                        loginWindow,
                        "Unable to retrieve the logged-in user.",
                        "Login Error",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            // Start authenticated session
            session.login(loggedInUser);

            // Close login window
            loginWindow.dispose();


            // =====================================
            // 11. CREATE PROXIES
            // =====================================

            AppointmentsProxy appointmentsProxy =
                    new AppointmentsProxy(
                            appointmentService,
                            session
                    );

            PatientQueueProxy queueProxy =
                    new PatientQueueProxy(
                            queueService,
                            appointmentService,
                            session
                    );

            BillingFacade billingProxy =
                    new BillingFacadeProxy(
                            realBillingFacade,
                            session
                    );


            // =====================================
            // 12. OPEN MAIN APPLICATION
            // =====================================

            MainFrame frame = new MainFrame(
                    clinicalFacade,
                    patientFacade,
                    appointmentsProxy,
                    queueProxy,
                    billingProxy,
                    reportsFacade,
                    session,
                    loggedInUser
            );

            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });


        loginWindow.setContentPane(loginPanel);

        loginWindow.setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
        );

        loginWindow.pack();

        loginWindow.setLocationRelativeTo(null);

        loginWindow.setVisible(true);
    }
}