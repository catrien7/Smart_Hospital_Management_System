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
import java.util.List;

public class SmartHospitalManagmentSystem {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            // ==========================================
            // 1. CREATE REPOSITORIES
            // ==========================================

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


            // ==========================================
            // 2. CREATE SERVICES
            // ==========================================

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


            // ==========================================
            // 3. INITIALIZE DEMONSTRATION MEDICATIONS
            // ==========================================

            seedDemoMedications(inventoryService);


            // ==========================================
            // 4. CREATE MEDICAL RECORD PROXY
            // ==========================================

            MedicalRecordProxy medicalRecordProxy =
                    new MedicalRecordProxy(
                            new RealMedicalRecordAccess(
                                    consultationService
                            )
                    );


            // ==========================================
            // 5. CREATE FACADE
            // ==========================================

            ClinicalPharmacyFacade clinicalFacade =
                    new ClinicalPharmacyFacade(
                            consultationService,
                            inventoryService,
                            pharmacyService,
                            medicalRecordProxy
                    );


            // ==========================================
            // 6. TEMPORARY TEST USER
            // Keep this until login integration is ready.
            // ==========================================

            User testDoctor = new User(
                    "DOC-001",
                    "Dr. Test Doctor",
                    "testdoctor",
                    "temporary",
                    "01000000000",
                    "doctor@test.com",
                    Role.DOCTOR
            );


            // ==========================================
            // 7. LAUNCH APPLICATION
            // ==========================================

            MainFrame frame = new MainFrame(
                    clinicalFacade,
                    testDoctor
            );

            frame.setVisible(true);

        });
    }


    // ==========================================
    // INITIALIZE MEDICATIONS ONLY ON FIRST RUN
    // ==========================================

    private static void seedDemoMedications(
            InventoryService inventoryService) {

        var result = inventoryService.getAllMedications();

        if (!result.isOk()) {
            System.err.println(
                    "Could not load medication inventory."
            );
            return;
        }

        // Do not insert the demonstration data again
        // if medications already exist.
        if (!result.getValue().isEmpty()) {
            return;
        }

        System.out.println(
                "Initializing demonstration medication inventory..."
        );

        inventoryService.addMedication(
                "MED-001",
                "Paracetamol",
                "500 mg",
                "Tablet",
                "As prescribed",
                2.50,
                100,
                20,
                true,
                "Demonstration data"
        );

        inventoryService.addMedication(
                "MED-002",
                "Ibuprofen",
                "400 mg",
                "Tablet",
                "As prescribed",
                3.00,
                80,
                15,
                true,
                "Demonstration data"
        );

        inventoryService.addMedication(
                "MED-003",
                "Omeprazole",
                "20 mg",
                "Capsule",
                "As prescribed",
                4.00,
                60,
                10,
                true,
                "Demonstration data"
        );

        inventoryService.addMedication(
                "MED-004",
                "Amoxicillin",
                "250 mg",
                "Capsule",
                "As prescribed",
                5.00,
                50,
                10,
                true,
                "Demonstration data"
        );

        System.out.println(
                "Demonstration medications initialized."
        );
    }
}