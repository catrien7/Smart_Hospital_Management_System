
package com.mycompany.smarthospitalmanagmentsystem;

import com.mycompany.smarthospitalmanagmentsystem.facade.ClinicalPharmacyFacade;
import com.mycompany.smarthospitalmanagmentsystem.gui.common.MainFrame;
import com.mycompany.smarthospitalmanagmentsystem.proxy.MedicalRecordProxy;
import com.mycompany.smarthospitalmanagmentsystem.proxy.RealMedicalRecordAccess;
import com.mycompany.smarthospitalmanagmentsystem.repository.*;
import com.mycompany.smarthospitalmanagmentsystem.services.*;
import com.mycompany.smarthospitalmanagmentsystem.staff.User;
import com.mycompany.smarthospitalmanagmentsystem.util.Role;

import javax.swing.SwingUtilities;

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


                // 2. Initialize services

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


                // 3. Initialize Medical Record Proxy

                MedicalRecordProxy medicalRecordProxy =
                        new MedicalRecordProxy(
                                new RealMedicalRecordAccess(
                                        consultationService
                                )
                        );


                // 4. Initialize Facade

                ClinicalPharmacyFacade clinicalFacade =
                        new ClinicalPharmacyFacade(
                                consultationService,
                                inventoryService,
                                pharmacyService,
                                medicalRecordProxy
                        );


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


                // 6. Open the main application window

                MainFrame frame = new MainFrame(
                        clinicalFacade,
                        testDoctor
                );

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
