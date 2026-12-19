package com.mycompany.smarthospitalmanagmentsystem;

import com.mycompany.smarthospitalmanagmentsystem.DataPreservation.FileHandler;
import com.mycompany.smarthospitalmanagmentsystem.DataPreservation.Storage;
import com.mycompany.smarthospitalmanagmentsystem.billing.billingDomain.Invoice;
import com.mycompany.smarthospitalmanagmentsystem.facade.ClinicalPharmacyFacade;
import com.mycompany.smarthospitalmanagmentsystem.facade.DefaultReportsFacade;
import com.mycompany.smarthospitalmanagmentsystem.facade.ReportsFacade;
import com.mycompany.smarthospitalmanagmentsystem.gui.common.MainFrame;
import com.mycompany.smarthospitalmanagmentsystem.gui.reports.ReportsPanel;
import com.mycompany.smarthospitalmanagmentsystem.proxy.MedicalRecordProxy;
import com.mycompany.smarthospitalmanagmentsystem.proxy.RealMedicalRecordAccess;
import com.mycompany.smarthospitalmanagmentsystem.report.reportGUI.AppointmentInfo;
import com.mycompany.smarthospitalmanagmentsystem.report.reportGUI.DateRange;
import com.mycompany.smarthospitalmanagmentsystem.repository.*;
import com.mycompany.smarthospitalmanagmentsystem.services.*;
import com.mycompany.smarthospitalmanagmentsystem.staff.User;
import com.mycompany.smarthospitalmanagmentsystem.util.Role;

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

                Storage<HashMap<String, Invoice>> invoiceStorage =
                        new FileHandler<>() {};

                InvoiceRepository invoiceRepository =
                        new FileInvoiceRepository(invoiceStorage, "invoices.dat");

                Storage<HashMap<String, User>> userStorage =
                        new FileHandler<>() {};

                UserRepository userRepository =
                        new FileUserRepository(userStorage, "users.dat") {
                            @Override
                            public List<User> findAll() {
                                return List.of();
                            }
                        };


                // 2. Initialize services

                ConsultationService consultationService =
                        new ConsultationService(
                                consultationRepository,
                                medicalRecordRepository,
                                testRequestRepository,
                                prescriptionRepository
                        );

                InventoryService inventoryService =
                        new InventoryService(medicationRepository);

                PharmacyService pharmacyService =
                        new PharmacyService(
                                prescriptionRepository,
                                inventoryService
                        );

                Function<DateRange, List<AppointmentInfo>> appointmentsSupplier =
                        range -> List.of();

                IntSupplier waitingCountSupplier = () -> 0;

                Clock clock = Clock.systemDefaultZone();

                ReportService reportService =
                        new ReportService(
                                invoiceRepository,
                                userRepository,
                                medicationRepository,
                                patientRepository,
                                appointmentsSupplier,
                                waitingCountSupplier,
                                clock
                        );


                // 3. Initialize Medical Record Proxy

                MedicalRecordProxy medicalRecordProxy =
                        new MedicalRecordProxy(
                                new RealMedicalRecordAccess(
                                        consultationService
                                )
                        );


                // 4. Initialize Facades

                ClinicalPharmacyFacade clinicalFacade =
                        new ClinicalPharmacyFacade(
                                consultationService,
                                inventoryService,
                                pharmacyService,
                                medicalRecordProxy
                        );

                ReportsFacade reportsFacade =
                        new DefaultReportsFacade(reportService);


                // 5. Temporary test user
                // Replace with your actual login integration later.

                User testDoctor = new User(
                        "DOC-001",
                        "Dr. Test Doctor",
                        "testdoctor",
                        "temporary",
                        "01000000000",
                        "doctor@test.com",
                        Role.DOCTOR
                );


                // 6. Open MainFrame and hook ReportsPanel into your existing Reports button

                MainFrame frame = new MainFrame(
                        clinicalFacade,
                        testDoctor
                );

                ReportsPanel reportsPanel = new ReportsPanel(reportsFacade);
                // Inside MainFrame, register `reportsPanel` in your content card/tab panel
                // and attach `reportsPanel.loadDashboard()` + view switch to your existing Reports button.

                frame.setLocationRelativeTo(null);
                frame.setVisible(true);

                System.out.println("Application window opened successfully.");

            } catch (Exception e) {

                System.err.println("Failed to start the application:");
                e.printStackTrace();

            }

        });
    }
}
