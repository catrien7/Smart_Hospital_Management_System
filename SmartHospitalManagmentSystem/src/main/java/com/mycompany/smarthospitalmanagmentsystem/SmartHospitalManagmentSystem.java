
package com.mycompany.smarthospitalmanagmentsystem;

import com.mycompany.smarthospitalmanagmentsystem.facade.ClinicalPharmacyFacade;
import com.mycompany.smarthospitalmanagmentsystem.facade.PatientFacade;
import com.mycompany.smarthospitalmanagmentsystem.gui.common.LoginFrame;
import com.mycompany.smarthospitalmanagmentsystem.gui.common.MainFrame;
import com.mycompany.smarthospitalmanagmentsystem.proxy.MedicalRecordProxy;
import com.mycompany.smarthospitalmanagmentsystem.proxy.RealMedicalRecordAccess;
import com.mycompany.smarthospitalmanagmentsystem.repository.*;
import com.mycompany.smarthospitalmanagmentsystem.services.*;
import com.mycompany.smarthospitalmanagmentsystem.staff.User;
import com.mycompany.smarthospitalmanagmentsystem.util.Role;
import com.mycompany.smarthospitalmanagmentsystem.validation.passwordHasher;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

// public class SmartHospitalManagmentSystem {

//     public static void main(String[] args) {

//         System.out.println("Starting Smart Hospital Management System...");

//         SwingUtilities.invokeLater(() -> {

//             try {

//                 // 1. Initialize repositories

//                 patientsRepositry patientRepository =
//                         new patientsRepositry();

//                 ConsultationRepository consultationRepository =
//                         new ConsultationRepository();

//                 MedicalRecordRepository medicalRecordRepository =
//                         new MedicalRecordRepository();

//                 TestRequestRepository testRequestRepository =
//                         new TestRequestRepository();

//                 PrescriptionRepository prescriptionRepository =
//                         new PrescriptionRepository();

//                 MedicationRepository medicationRepository =
//                         new MedicationRepository();


//                 // 2. Initialize services

//                 ConsultationService consultationService =
//                         new ConsultationService(
//                                 consultationRepository,
//                                 medicalRecordRepository,
//                                 testRequestRepository,
//                                 prescriptionRepository,
//                                 patientRepository
//                         );

//                 InventoryService inventoryService =
//                         new InventoryService(medicationRepository);

//                 PharmacyService pharmacyService =
//                         new PharmacyService(
//                                 prescriptionRepository,
//                                 inventoryService
//                         );
                 
//                  patientService pService=new patientService(patientRepository);      

//                 // 3. Initialize Medical Record Proxy

//                 MedicalRecordProxy medicalRecordProxy =
//                         new MedicalRecordProxy(
//                                 new RealMedicalRecordAccess(
//                                         consultationService
//                                 )
//                         );


//                 // 4. Initialize Facade

//                 ClinicalPharmacyFacade clinicalFacade =
//                         new ClinicalPharmacyFacade(
//                                 consultationService,
//                                 inventoryService,
//                                 pharmacyService,
//                                 medicalRecordProxy
//                         );

//                 PatientFacade patientFacade=new PatientFacade(pService);
                
                
                
                
//                 // 5. Temporary test user
//                 // Replace with your actual login integration later.

//                 User testDoctor = new User(
//                         "DOC-001",
//                         "Dr. Test Doctor",
//                         "testdoctor",
//                         "temporary",
//                         "01000000000",
//                         "doctor@test.com",
//                         Role.DOCTOR
//                 );


//    // 6. Open the main application window

//                 MainFrame frame = new MainFrame(
//                         clinicalFacade,
//                         patientFacade
//                         ,testDoctor
//                 );

//                 frame.setLocationRelativeTo(null);
//                 frame.setVisible(true);

//                 System.out.println("Application window opened successfully.");

//             } catch (Exception e) {

//                 System.err.println("Failed to start the application:");
//                 e.printStackTrace();

//             }

//         });
//     }
// }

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

                patientService pService =
                        new patientService(patientRepository);


                // 3. Initialize Medical Record Proxy

                MedicalRecordProxy medicalRecordProxy =
                        new MedicalRecordProxy(
                                new RealMedicalRecordAccess(consultationService)
                        );


                // 4. Initialize Facades

                ClinicalPharmacyFacade clinicalFacade =
                        new ClinicalPharmacyFacade(
                                consultationService,
                                inventoryService,
                                pharmacyService,
                                medicalRecordProxy
                        );

                PatientFacade patientFacade =
                        new PatientFacade(pService);


                // 5. Initialize User Repository

                UserRepository userRepository =
                        new FileUserRepository("data/users/users.ser");


                // 6. Create temporary test user if not exists

                if (!userRepository.existsByUsername("testdoctor")) {

                    passwordHasher hasher = new passwordHasher();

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


                // 7. Initialize Authentication Service

                authService auth =
                        new authService(
                                userRepository,
                                new passwordHasher()
                        );


                // 8. Open Login Window

                JFrame loginWindow = new JFrame("Smart Hospital - Login");

                LoginFrame loginPanel = new LoginFrame(auth);

                loginPanel.setOnLoginSuccess(() -> {

                    User loggedInUser = auth.getCurrentUser();

                    loginWindow.dispose();

                    MainFrame frame = new MainFrame(
                            clinicalFacade,
                            patientFacade,
                            loggedInUser
                    );

                    frame.setLocationRelativeTo(null);
                    frame.setVisible(true);
                });

                loginWindow.setContentPane(loginPanel);
                loginWindow.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                loginWindow.pack();
                loginWindow.setLocationRelativeTo(null);
                loginWindow.setVisible(true);


            } catch (Exception e) {

                System.err.println("Failed to start the application:");
                e.printStackTrace();

                JOptionPane.showMessageDialog(
                        null,
                        "Failed to start the application:\n" + e.getMessage(),
                        "Startup Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}
