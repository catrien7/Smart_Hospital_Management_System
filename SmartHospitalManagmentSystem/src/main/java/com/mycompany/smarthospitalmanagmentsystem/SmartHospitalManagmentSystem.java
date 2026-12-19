package com.mycompany.smarthospitalmanagmentsystem;

import com.mycompany.smarthospitalmanagmentsystem.domain.clinical.MedicalRecord;
import com.mycompany.smarthospitalmanagmentsystem.domain.clinical.VitalSigns;
import com.mycompany.smarthospitalmanagmentsystem.facade.ClinicalPharmacyFacade;
import com.mycompany.smarthospitalmanagmentsystem.gui.common.MainFrame;
import com.mycompany.smarthospitalmanagmentsystem.proxy.MedicalRecordProxy;
import com.mycompany.smarthospitalmanagmentsystem.proxy.RealMedicalRecordAccess;
import com.mycompany.smarthospitalmanagmentsystem.repository.*;
import com.mycompany.smarthospitalmanagmentsystem.services.*;
import com.mycompany.smarthospitalmanagmentsystem.staff.User;
import com.mycompany.smarthospitalmanagmentsystem.util.Role;

import javax.swing.SwingUtilities;
import java.time.LocalDateTime;
import java.util.List;

public class SmartHospitalManagmentSystem {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            // ==========================================
            // 1. CREATE REPOSITORIES
            // ==========================================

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
                            prescriptionRepository
                    );

            InventoryService inventoryService =
                    new InventoryService(medicationRepository);

            PharmacyService pharmacyService =
                    new PharmacyService(
                            prescriptionRepository,
                            inventoryService
                    );


            // ==========================================
            // 3. CREATE MEDICAL RECORD PROXY
            // ==========================================

            MedicalRecordProxy medicalRecordProxy =
                    new MedicalRecordProxy(
                            new RealMedicalRecordAccess(consultationService)
                    );


            // ==========================================
            // 4. CREATE FACADE
            // ==========================================

            ClinicalPharmacyFacade clinicalFacade =
                    new ClinicalPharmacyFacade(
                            consultationService,
                            inventoryService,
                            pharmacyService,
                            medicalRecordProxy
                    );


            // ==========================================
            // 5. CREATE TEMPORARY TEST USER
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
            // 6. INSERT TEST MEDICAL RECORDS
            // ==========================================

            medicalRecordRepository.save(
                    new MedicalRecord(
                            "MR-001",
                            "PAT-001",
                            List.of("Dust"),
                            List.of("None"),
                            "Patient has a history of recurring headaches.",
                            LocalDateTime.now()
                    )
            );

            medicalRecordRepository.save(
                    new MedicalRecord(
                            "MR-002",
                            "PAT-002",
                            List.of("Penicillin"),
                            List.of("Asthma"),
                            "Patient has a history of asthma.",
                            LocalDateTime.now()
                    )
            );


            // ==========================================
            // 7. INSERT TEST CONSULTATIONS
            // ==========================================

            VitalSigns normalVitals = new VitalSigns(
                    37.0,
                    120,
                    80,
                    75,
                    16,
                    98.0,
                    65.0,
                    170.0
            );

            VitalSigns highVitals = new VitalSigns(
                    38.2,
                    140,
                    90,
                    95,
                    20,
                    94.0,
                    70.0,
                    175.0
            );


            var consultation1 = clinicalFacade.createConsultation(
                    "CON-001",
                    "APT-001",
                    "PAT-001",
                    "DOC-001",
                    LocalDateTime.now(),
                    "Headache and dizziness",
                    "Patient reports recurring headaches.",
                    normalVitals
            );


            var consultation2 = clinicalFacade.createConsultation(
                    "CON-002",
                    "APT-002",
                    "PAT-002",
                    "DOC-002",
                    LocalDateTime.now().minusDays(1),
                    "Fever and fatigue",
                    "Patient reports fever and general fatigue.",
                    highVitals
            );


            // ==========================================
            // 8. CHECK TEST DATA
            // ==========================================

            if (consultation1.isOk()) {
                System.out.println("CON-001 created successfully.");
            } else {
                System.out.println(
                        "Failed to create CON-001: "
                        + consultation1.getError()
                );
            }

            if (consultation2.isOk()) {
                System.out.println("CON-002 created successfully.");
            } else {
                System.out.println(
                        "Failed to create CON-002: "
                        + consultation2.getError()
                );
            }


            // ==========================================
            // 9. LAUNCH GUI
            // ==========================================

            MainFrame frame = new MainFrame(
                    clinicalFacade,
                    testDoctor
            );

            frame.setVisible(true);

        });
    }
}