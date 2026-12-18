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

    public ConsultationService(
            ConsultationRepository consultationRepository,
            MedicalRecordRepository medicalRecordRepository,
            TestRequestRepository testRequestRepository,
            PrescriptionRepository prescriptionRepository) {

        this.consultationRepository = consultationRepository;
        this.medicalRecordRepository = medicalRecordRepository;
        this.testRequestRepository = testRequestRepository;
        this.prescriptionRepository = prescriptionRepository;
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

    // 3. Get patient consultations
    public Result<List<Consultation>> getPatientConsultations(
            String patientId) {

        if (patientId == null || patientId.isBlank()) {
            return Result.fail(
                    ClinicalServiceError.PATIENT_ID_REQUIRED);
        }

        return Result.ok(
                consultationRepository.findByPatientId(patientId.trim()));
    }

    // 4. Get patient's medical record
    public Result<MedicalRecord> getMedicalRecord(String patientId) {

        if (patientId == null || patientId.isBlank()) {
            return Result.fail(
                    ClinicalServiceError.PATIENT_ID_REQUIRED);
        }

        return medicalRecordRepository.findByPatientId(patientId.trim())
                .map(Result::ok)
                .orElseGet(() ->
                        Result.fail(
                                ClinicalServiceError.MEDICAL_RECORD_NOT_FOUND));
    }

    // 5. Update medical record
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

    // 6. Create test request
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

    // 7. Get consultation test requests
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

    // 8. Create prescription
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

    // 9. Complete consultation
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
}