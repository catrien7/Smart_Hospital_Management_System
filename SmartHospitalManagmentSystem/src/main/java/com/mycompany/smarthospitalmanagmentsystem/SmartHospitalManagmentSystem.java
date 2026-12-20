
package com.mycompany.smarthospitalmanagmentsystem;


import com.mycompany.smarthospitalmanagmentsystem.DataPreservation.FileHandler;
import com.mycompany.smarthospitalmanagmentsystem.DataPreservation.Storage;
import com.mycompany.smarthospitalmanagmentsystem.billing.billingDomain.Invoice;
import com.mycompany.smarthospitalmanagmentsystem.facade.BillingFacade;

import com.mycompany.smarthospitalmanagmentsystem.facade.ClinicalPharmacyFacade;
import com.mycompany.smarthospitalmanagmentsystem.facade.DefaultBillingFacade;
import com.mycompany.smarthospitalmanagmentsystem.facade.DefaultReportsFacade;
import com.mycompany.smarthospitalmanagmentsystem.facade.DefaultStaffFacade;
import com.mycompany.smarthospitalmanagmentsystem.facade.ReportsFacade;
import com.mycompany.smarthospitalmanagmentsystem.facade.StaffFacade;
import com.mycompany.smarthospitalmanagmentsystem.gui.appointment.AppointmentsPanel;
import com.mycompany.smarthospitalmanagmentsystem.gui.common.LoginPanel;
import com.mycompany.smarthospitalmanagmentsystem.gui.common.MainFrame;
import com.mycompany.smarthospitalmanagmentsystem.gui.queue.PatientQueuePanel;
import com.mycompany.smarthospitalmanagmentsystem.gui.staff.StaffPanel;
import com.mycompany.smarthospitalmanagmentsystem.proxy.MedicalRecordProxy;
import com.mycompany.smarthospitalmanagmentsystem.proxy.RealMedicalRecordAccess;
import com.mycompany.smarthospitalmanagmentsystem.proxy.Session;
import com.mycompany.smarthospitalmanagmentsystem.proxy.StaffProxy;
import com.mycompany.smarthospitalmanagmentsystem.report.reportGUI.AppointmentInfo;
import com.mycompany.smarthospitalmanagmentsystem.report.reportGUI.DateRange;
import com.mycompany.smarthospitalmanagmentsystem.repository.*;
import com.mycompany.smarthospitalmanagmentsystem.services.*;
import com.mycompany.smarthospitalmanagmentsystem.staff.*;
import com.mycompany.smarthospitalmanagmentsystem.util.IdGenerator;

import main.java.com.mycompany.smarthospitalmanagmentsystem.facade.PatientQueueFacade;
import main.java.com.mycompany.smarthospitalmanagmentsystem.proxy.PatientQueueProxy;

import com.mycompany.smarthospitalmanagmentsystem.util.*;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.time.Clock;
import java.util.HashMap;
import java.util.List;
import java.util.function.Function;
import java.util.function.IntSupplier;

public class SmartHospitalManagmentSystem {

    public static void main(String[] args) {

        System.out.println("Starting Smart Hospital Management System...");

        SwingUtilities.invokeLater(() -> {

            try {

                // 1. Initialize repositories

                patientsRepositry patientRepository
                        = new patientsRepositry();

                ConsultationRepository consultationRepository
                        = new ConsultationRepository();

                MedicalRecordRepository medicalRecordRepository
                        = new MedicalRecordRepository();

                TestRequestRepository testRequestRepository
                        = new TestRequestRepository();

                PrescriptionRepository prescriptionRepository
                        = new PrescriptionRepository();


                MedicationRepository medicationRepository
                        = new MedicationRepository();

                Storage<HashMap<String, Department>> departmentStorage
                        = new FileHandler<>() {
                };
                DepartmentRepository departmentRepository
                        = new FileDepartmentRepository(departmentStorage, "departments.dat");

                Storage<HashMap<String, Invoice>> invoiceStorage
                        = new FileHandler<>() {
                };

                InvoiceRepository invoiceRepository
                        = new FileInvoiceRepository(invoiceStorage, "invoices.dat");

                Storage<HashMap<String, User>> userStorage
                        = new FileHandler<>() {
                };

                UserRepository userRepository
                        = new FileUserRepository(userStorage, "users.dat") {
                };

                // 2. Initialize services & utilities
                Storage<HashMap<String, Integer>> idStorage = new FileHandler<>() {
                };
                IdGenerator idGenerator = new IdGenerator(idStorage, "ids.dat");
                PasswordHasher passwordHasher = new PlainTextPasswordHasher();
                Clock billingClock = Clock.systemDefaultZone();

                ConsultationService consultationService
                        = new ConsultationService(
                                consultationRepository,
                                medicalRecordRepository,
                                testRequestRepository,
                                prescriptionRepository
                        );

                InventoryService inventoryService
                        = new InventoryService(medicationRepository);

                PharmacyService pharmacyService
                        = new PharmacyService(
                                prescriptionRepository,
                                inventoryService
                        );

                BillingService billingService
                        = new BillingService(
                                invoiceRepository,
                                patientRepository,
                                idGenerator,
                                billingClock
                        );

                StaffService staffService
                        = new StaffService(
                                userRepository,
                                departmentRepository,
                                passwordHasher,
                                idGenerator
                        );

                Function<DateRange, List<AppointmentInfo>> appointmentsSupplier
                        = range -> List.of();

                IntSupplier waitingCountSupplier = () -> 0;

                Clock clock = Clock.systemDefaultZone();

                ReportService reportService
                        = new ReportService(
                                invoiceRepository,
                                userRepository,
                                medicationRepository,
                                patientRepository,
                                appointmentsSupplier,
                                waitingCountSupplier,
                                clock
                        );

                // 3. Initialize Session & Proxies
                Session session = new Session();

                MedicalRecordProxy medicalRecordProxy
                        = new MedicalRecordProxy(
                                new RealMedicalRecordAccess(
                                        consultationService
                                )
                        );

                // 4. Initialize Facades & StaffProxy
                ClinicalPharmacyFacade clinicalFacade
                        = new ClinicalPharmacyFacade(
                                consultationService,
                                inventoryService,
                                pharmacyService,
                                medicalRecordProxy
                        );

                BillingFacade billingFacade
                        = new DefaultBillingFacade(billingService);

                ReportsFacade reportsFacade
                        = new DefaultReportsFacade(reportService);

                StaffFacade staffFacade
                        = new DefaultStaffFacade(staffService);

                StaffProxy staffProxy
                        = new StaffProxy(staffFacade, session);

                //=========================================================================

                // 1. Create Facades

                AppointmentsFacade appointmentsFacade =
                        new AppointmentsFacade(
                                appointmentService,
                                availabilityService
                        );
                
                PatientQueueFacade queueFacade =
                        new PatientQueueFacade(
                                queueService,
                                appointmentService
                        );
                
                // 2. Create Proxies
                
                AppointmentsProxy appointmentsProxy =
                        new AppointmentsProxy(appointmentsFacade);
                
                PatientQueueProxy queueProxy =
                        new PatientQueueProxy(queueFacade);
                
                // 3. Create GUI Panels
                
                AppointmentsPanel appointmentsPanel =
                        new AppointmentsPanel(appointmentsProxy);
                
                PatientQueuePanel patientQueuePanel =
                        new PatientQueuePanel(queueProxy);

                //===========================================================


                // 5. Show Login JFrame first, then launch MainFrame on success
                AuthService authService = new AuthService(userRepository, session);

                JFrame loginFrame = new JFrame("Smart Hospital Management System - Login");
                loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                loginFrame.setSize(480, 360);
                loginFrame.setLocationRelativeTo(null);

                LoginPanel loginPanel = new LoginPanel(authService, loggedInUser -> {
                    loginFrame.dispose();

                    StaffPanel staffPanel = new StaffPanel(staffProxy, session, departmentRepository);

                    // 6. Open the main application window with the active session user
                    MainFrame frame = new MainFrame(
                            clinicalFacade,
                            billingFacade,
                            reportsFacade,
                            session,
                            session.getCurrentUser()
                    );

                    frame.setStaffPanel(staffPanel);

                    frame.setAppointmentsPanel(appointmentsPanel);
                    frame.setPatientQueuePanel(patientQueuePanel);

                    frame.setLocationRelativeTo(null);
                    frame.setVisible(true);

                    System.out.println("Application window opened successfully.");
                });

                loginFrame.setContentPane(loginPanel);
                loginFrame.setVisible(true);


            } catch (Exception e) {

                System.err.println("Failed to start the application:");
                e.printStackTrace();

            }

        });
    }
}
