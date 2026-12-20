package com.mycompany.smarthospitalmanagmentsystem.services;

import com.mycompany.smarthospitalmanagmentsystem.domain.clinical.*;
import com.mycompany.smarthospitalmanagmentsystem.domain.pharmacy.*;
import com.mycompany.smarthospitalmanagmentsystem.repository.*;
import com.mycompany.smarthospitalmanagmentsystem.util.Result;
import com.mycompany.smarthospitalmanagmentsystem.util.errors.ClinicalServiceError;

import java.time.LocalDateTime;
import java.util.List;

public class ConsultationService {

    private final ConsultationRepository consultationRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final TestRequestRepository testRequestRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final patientsRepositry patientRepository;

    // Original constructor retained for compatibility.
    // Patient existence validation is not performed when this constructor is used.
    public ConsultationService(
            ConsultationRepository consultationRepository,
            MedicalRecordRepository medicalRecordRepository,
            TestRequestRepository testRequestRepository,
            PrescriptionRepository prescriptionRepository) {

        this(
                consultationRepository,
                medicalRecordRepository,
                testRequestRepository,
                prescriptionRepository,
                null
        );
    }

    // Constructor with patient repository.
    public ConsultationService(
            ConsultationRepository consultationRepository,
            MedicalRecordRepository medicalRecordRepository,
            TestRequestRepository testRequestRepository,
            PrescriptionRepository prescriptionRepository,
            patientsRepositry patientRepository) {

        this.consultationRepository = consultationRepository;
        this.medicalRecordRepository = medicalRecordRepository;
        this.testRequestRepository = testRequestRepository;
        this.prescriptionRepository = prescriptionRepository;
        this.patientRepository = patientRepository;
    }

    // 1. Create consultation
    public Result<Consultation> createConsultation(
            String consultationId,
            String appointmentId,
            String patientId,
            String doctorId,
            LocalDateTime consultationDate,
            String chiefComplaint,
            String notes,
            VitalSigns vitalSigns) {

        // Validate that the patient exists.
        if (patientRepository != null) {

            if (patientId == null || patientId.isBlank()
                    || !patientRepository.doesExist(patientId.trim())) {

                return Result.fail(ClinicalServiceError.INVALID_DATA);
            }
        }

        try {
            Consultation consultation = new Consultation(
                    consultationId,
                    appointmentId,
                    patientId,
                    doctorId,
                    consultationDate,
                    chiefComplaint,
                    notes,
                    vitalSigns,
                    ConsultationStatus.IN_PROGRESS
            );

            if (consultationRepository
                    .findById(consultation.getConsultationId())
                    .isPresent()) {

                return Result.fail(
                        ClinicalServiceError.CONSULTATION_ALREADY_EXISTS);
            }

            consultationRepository.save(consultation);

            return Result.ok(consultation);

        } catch (IllegalArgumentException ex) {
            return Result.fail(ClinicalServiceError.INVALID_DATA);
        }
    }

    // 2. Get consultation by ID
    public Result<Consultation> getConsultationById(
            String consultationId) {

        if (consultationId == null || consultationId.isBlank()) {
            return Result.fail(
                    ClinicalServiceError.CONSULTATION_ID_REQUIRED);
        }

        return consultationRepository.findById(consultationId.trim())
                .map(Result::ok)
                .orElseGet(() ->
                        Result.fail(
                                ClinicalServiceError.CONSULTATION_NOT_FOUND));
    }

    // 3. Get all consultations for a patient
    public Result<List<Consultation>> getPatientConsultations(
            String patientId) {

        if (patientId == null || patientId.isBlank()) {
            return Result.fail(
                    ClinicalServiceError.PATIENT_ID_REQUIRED);
        }

        return Result.ok(
                consultationRepository.findByPatientId(patientId.trim()));
    }

    // 4. Get a patient's medical record
    public Result<MedicalRecord> getMedicalRecord(String patientId) {

        if (patientId == null || patientId.isBlank()) {
            return Result.fail(
                    ClinicalServiceError.PATIENT_ID_REQUIRED);
        }

        String normalizedPatientId = patientId.trim();

        // A patient may not have a medical record yet (for example, when
        // the patient was registered before medical-record creation was added).
        // Create the first record on demand so the doctor can open and edit it.
        if (patientRepository != null
                && !patientRepository.doesExist(normalizedPatientId)) {
            return Result.fail(ClinicalServiceError.INVALID_DATA);
        }

        var existingRecord =
                medicalRecordRepository.findByPatientId(normalizedPatientId);

        if (existingRecord.isPresent()) {
            return Result.ok(existingRecord.get());
        }

        try {
            LocalDateTime now = LocalDateTime.now();
            MedicalRecord newRecord = new MedicalRecord(
                    "MR-" + normalizedPatientId,
                    normalizedPatientId,
                    List.of(),
                    List.of(),
                    "No medical notes recorded yet.",
                    now
            );

            medicalRecordRepository.save(newRecord);
            return Result.ok(newRecord);

        } catch (IllegalArgumentException ex) {
            return Result.fail(ClinicalServiceError.INVALID_DATA);
        }
    }

    // 5. Update a patient's medical record
    public Result<MedicalRecord> updateMedicalRecord(
            String patientId,
            List<String> allergies,
            List<String> chronicConditions,
            String medicalNotes) {

        Result<MedicalRecord> searchResult =
                getMedicalRecord(patientId);

        if (!searchResult.isOk()) {
            return Result.fail(searchResult.getError());
        }

        try {
            MedicalRecord existingRecord = searchResult.getValue();

            MedicalRecord updatedRecord =
                    existingRecord.updateMedicalRecord(
                            allergies,
                            chronicConditions,
                            medicalNotes,
                            LocalDateTime.now()
                    );

            medicalRecordRepository.save(updatedRecord);

            return Result.ok(updatedRecord);

        } catch (IllegalArgumentException ex) {
            return Result.fail(ClinicalServiceError.INVALID_DATA);
        }
    }

    // 6. Create a test request
    public Result<TestRequest> createTestRequest(
            String requestId,
            String consultationId,
            TestType testType,
            String description,
            LocalDateTime requestDate) {

        Result<Consultation> searchResult =
                getConsultationById(consultationId);

        if (!searchResult.isOk()) {
            return Result.fail(searchResult.getError());
        }

        Consultation consultation = searchResult.getValue();

        if (consultation.getStatus() != ConsultationStatus.IN_PROGRESS) {
            return Result.fail(
                    ClinicalServiceError.CONSULTATION_COMPLETED);
        }

        try {
            TestRequest request = new TestRequest(
                    requestId,
                    consultationId,
                    testType,
                    description,
                    requestDate
            );

            if (testRequestRepository.findById(
                    request.getRequestId()).isPresent()) {

                return Result.fail(
                        ClinicalServiceError.TEST_REQUEST_ALREADY_EXISTS);
            }

            testRequestRepository.save(request);

            return Result.ok(request);

        } catch (IllegalArgumentException ex) {
            return Result.fail(ClinicalServiceError.INVALID_DATA);
        }
    }

    // 7. Get test requests for a consultation
    public Result<List<TestRequest>> getConsultationTestRequests(
            String consultationId) {

        Result<Consultation> searchResult =
                getConsultationById(consultationId);

        if (!searchResult.isOk()) {
            return Result.fail(searchResult.getError());
        }

        return Result.ok(
                testRequestRepository.findByConsultationId(
                        consultationId.trim()));
    }

    // 8. Create a prescription
    public Result<Prescription> createPrescription(
            String prescriptionId,
            String consultationId,
            LocalDateTime createdAt,
            List<PrescriptionItem> items) {

        Result<Consultation> searchResult =
                getConsultationById(consultationId);

        if (!searchResult.isOk()) {
            return Result.fail(searchResult.getError());
        }

        Consultation consultation = searchResult.getValue();

        if (consultation.getStatus() != ConsultationStatus.IN_PROGRESS) {
            return Result.fail(
                    ClinicalServiceError.CONSULTATION_COMPLETED);
        }

        try {
            Prescription prescription = new Prescription(
                    prescriptionId,
                    consultationId,
                    createdAt,
                    items,
                    PrescriptionStatus.PENDING,
                    ""
            );

            if (prescriptionRepository.findById(
                    prescription.getPrescriptionId()).isPresent()) {

                return Result.fail(
                        ClinicalServiceError.PRESCRIPTION_ALREADY_EXISTS);
            }

            prescriptionRepository.save(prescription);

            return Result.ok(prescription);

        } catch (IllegalArgumentException ex) {
            return Result.fail(ClinicalServiceError.INVALID_DATA);
        }
    }

    // 9. Complete a consultation
    public Result<Consultation> completeConsultation(
            String consultationId) {

        Result<Consultation> searchResult =
                getConsultationById(consultationId);

        if (!searchResult.isOk()) {
            return Result.fail(searchResult.getError());
        }

        Consultation consultation = searchResult.getValue();

        if (consultation.getStatus() == ConsultationStatus.COMPLETED) {
            return Result.fail(
                    ClinicalServiceError.CONSULTATION_ALREADY_COMPLETED);
        }

        Consultation completedConsultation =
                consultation.withStatus(ConsultationStatus.COMPLETED);

        consultationRepository.save(completedConsultation);

        return Result.ok(completedConsultation);
    }

    // 10. Get all consultations
    public Result<List<Consultation>> getAllConsultations() {

        return Result.ok(consultationRepository.findAll());
    }
}