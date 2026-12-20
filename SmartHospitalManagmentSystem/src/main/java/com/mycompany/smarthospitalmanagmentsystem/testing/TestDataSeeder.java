package com.mycompany.smarthospitalmanagmentsystem.testing;

import com.mycompany.smarthospitalmanagmentsystem.domain.people.patient.Patient;
import com.mycompany.smarthospitalmanagmentsystem.domain.people.patient.PatientBuilder;
import com.mycompany.smarthospitalmanagmentsystem.domain.pharmacy.Medication;
import com.mycompany.smarthospitalmanagmentsystem.repository.MedicationRepository;
import com.mycompany.smarthospitalmanagmentsystem.repository.patientsRepositry;

/**
 * Inserts a small, repeatable set of fictional test patients and medications.
 * Existing IDs are skipped, so running this class more than once won't duplicate them.
 * Run only against a development/test data directory, not production data.
 */
public final class TestDataSeeder {
    private TestDataSeeder() { }

    public static void main(String[] args) {
        patientsRepositry patients = new patientsRepositry();
        MedicationRepository medications = new MedicationRepository();

        int patientsAdded = seedPatients(patients);
        int medicationsAdded = seedMedications(medications);

        System.out.println("Test data seeding completed.");
        System.out.println("Patients added: " + patientsAdded);
        System.out.println("Patients already present: " + patients.getAllPatients().size());
        System.out.println("Medications added: " + medicationsAdded);
        System.out.println("Total medications: " + medications.findAll().size());
    }

    private static int seedPatients(patientsRepositry repository) {
        Object[][] data = {
            {"TST-P001", "Ahmed Mohamed", 25, "01010000001", "Smouha, Alexandria", "ahmed.m@test.local"},
            {"TST-P002", "Mariam Hassan", 31, "01010000002", "Sidi Gaber, Alexandria", "mariam.h@test.local"},
            {"TST-P003", "Omar Ali", 42, "01010000003", "Miami, Alexandria", "omar.a@test.local"},
            {"TST-P004", "Nour Khaled", 19, "01010000004", "Stanley, Alexandria", "nour.k@test.local"},
            {"TST-P005", "Youssef Ibrahim", 56, "01010000005", "Roushdy, Alexandria", "youssef.i@test.local"},
            {"TST-P006", "Salma Adel", 28, "01010000006", "Glim, Alexandria", "salma.a@test.local"},
            {"TST-P007", "Karim Mostafa", 36, "01010000007", "Agami, Alexandria", "karim.m@test.local"},
            {"TST-P008", "Farah Samir", 23, "01010000008", "Fleming, Alexandria", "farah.s@test.local"},
            {"TST-P009", "Hana Mahmoud", 47, "01010000009", "Ibrahimia, Alexandria", "hana.m@test.local"},
            {"TST-P010", "Adam Tarek", 8, "01010000010", "Sporting, Alexandria", "adam.t@test.local"},
            {"TST-P011", "Laila Ashraf", 63, "01010000011", "Kafr Abdo, Alexandria", "laila.a@test.local"},
            {"TST-P012", "Ziad Sameh", 34, "01010000012", "Mandara, Alexandria", "ziad.s@test.local"},
            {"TST-P013", "Dina Wael", 39, "01010000013", "Victoria, Alexandria", "dina.w@test.local"},
            {"TST-P014", "Amr Fathy", 51, "01010000014", "Bolkly, Alexandria", "amr.f@test.local"},
            {"TST-P015", "Jana Hossam", 16, "01010000015", "Louran, Alexandria", "jana.h@test.local"}
        };

        int added = 0;
        for (Object[] row : data) {
            String id = (String) row[0];
            if (repository.doesExist(id)) continue;
            Patient patient = new PatientBuilder()
                    .setId(id)
                    .setName((String) row[1])
                    .setAge((Integer) row[2])
                    .setPhoneNum((String) row[3])
                    .setAddress((String) row[4])
                    .setEmail((String) row[5])
                    .build();
            if (repository.addPatient(patient)) added++;
        }
        return added;
    }

    private static int seedMedications(MedicationRepository repository) {
        Object[][] data = {
            {"TST-M001", "Paracetamol", "500 mg", "Tablet", "As directed", 25.00, 100, 20, "For pain or fever; follow clinician instructions."},
            {"TST-M002", "Ibuprofen", "200 mg", "Tablet", "As directed", 32.50, 8, 15, "Take only as directed by a clinician."},
            {"TST-M003", "Cetirizine", "10 mg", "Tablet", "Once daily", 18.00, 60, 10, "Use according to the package or clinician instructions."},
            {"TST-M004", "Amoxicillin", "500 mg", "Capsule", "As prescribed", 75.00, 40, 10, "Prescription medication; use only when prescribed."},
            {"TST-M005", "Vitamin C", "500 mg", "Tablet", "As directed", 40.00, 90, 20, "Follow package instructions."},
            {"TST-M006", "Omeprazole", "20 mg", "Capsule", "As prescribed", 55.00, 5, 12, "Use according to clinician instructions."},
            {"TST-M007", "Saline Nasal Spray", "0.9%", "Spray", "As directed", 45.00, 35, 8, "For nasal use only."},
            {"TST-M008", "Metformin", "500 mg", "Tablet", "As prescribed", 30.00, 70, 15, "Prescription medication; follow clinician instructions."},
            {"TST-M009", "Hydrocortisone Cream", "1%", "Cream", "As directed", 28.00, 25, 5, "For external use only; follow clinician instructions."},
            {"TST-M010", "Oral Rehydration Salts", " sachet", "Powder", "As directed", 12.00, 3, 10, "Dissolve and use as directed on the package."}
        };

        int added = 0;
        for (Object[] row : data) {
            String id = (String) row[0];
            if (repository.findById(id).isPresent()) continue;
            Medication medication = new Medication(
                    id, (String) row[1], (String) row[2], (String) row[3],
                    (String) row[4], (Double) row[5], (Integer) row[6],
                    (Integer) row[7], true, (String) row[8]);
            repository.save(medication);
            added++;
        }
        return added;
    }
}
