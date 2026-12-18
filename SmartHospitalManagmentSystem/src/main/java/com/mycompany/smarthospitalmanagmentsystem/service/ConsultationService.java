package com.mycompany.smarthospitalmanagmentsystem.service;

import com.mycompany.smarthospitalmanagmentsystem.domain.clinical.*;
import com.mycompany.smarthospitalmanagmentsystem.domain.pharmacy.*;
import com.mycompany.smarthospitalmanagmentsystem.repository.*;
import com.mycompany.smarthospitalmanagmentsystem.validation.Result;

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
            if (consultationRepository.findById(consultationId).isPresent()) {
                return Result.failure("Consultation ID already exists.");
            }

            Consultation consultation = new Consultation(
                    consultationId,
                    appointmentId,
                    patientId,
                    doctorId,
                    consultationDate,
                    chiefComplaint,
                    notes,
                    vitalSigns
            );

            consultationRepository.save(consultation);

            return Result.success(consultation);

        } catch (IllegalArgumentException ex) {
            return Result.failure(ex.getMessage());
        }
    }

    public Result<Consultation> getConsultationById(String consultationId) {

        return consultationRepository.findById(consultationId).map(Result::success).orElseGet(() ->Result.failure("Consultation not found."));
    }

    public Result<List<Consultation>> getPatientConsultations(String patientId) {

        if (patientId == null || patientId.isBlank()) {
            return Result.failure("Patient ID cannot be empty.");
        }

        return Result.success(
                consultationRepository.findByPatientId(patientId.trim())
        );
    }

    
    public Result<MedicalRecord> getMedicalRecord(String patientId) {

        return medicalRecordRepository.findByPatientId(patientId)
                .map(Result::success)
                .orElseGet(() ->
                        Result.failure("Medical record not found."));
    }

    
    public Result<MedicalRecord> updateMedicalRecord(
            String patientId,
            List<String> allergies,
            List<String> chronicConditions,
            String medicalNotes) {

        var existingRecord =
                medicalRecordRepository.findByPatientId(patientId);

        if (existingRecord.isEmpty()) {
            return Result.failure("Medical record not found.");
        }

        try {
            MedicalRecord updatedRecord =
                    existingRecord.get().updateMedicalRecord(
                            allergies,
                            chronicConditions,
                            medicalNotes,
                            LocalDateTime.now()
                    );

            medicalRecordRepository.save(updatedRecord);

            return Result.success(updatedRecord);

        } catch (IllegalArgumentException ex) {
            return Result.failure(ex.getMessage());
        }
    }

    
    public Result<TestRequest> createTestRequest(
            String requestId,
            String consultationId,
            TestType testType,
            String description,
            LocalDateTime requestDate) {

        var consultation =
                consultationRepository.findById(consultationId);

        if (consultation.isEmpty()) {
            return Result.failure("Consultation not found.");
        }

        if (consultation.get().getStatus() != ConsultationStatus.IN_PROGRESS) {
            return Result.failure("Cannot request tests for a completed consultation.");
        }

        try {
            TestRequest request = new TestRequest(
                    requestId,
                    consultationId,
                    testType,
                    description,
                    requestDate
            );

            testRequestRepository.save(request);

            return Result.success(request);

        } catch (IllegalArgumentException ex) {
            return Result.failure(ex.getMessage());
        }
    }

    public Result<List<TestRequest>> getConsultationTestRequests(
            String consultationId) {

        if (consultationRepository.findById(consultationId).isEmpty()) {
            return Result.failure("Consultation not found.");
        }

        return Result.success(
                testRequestRepository.findByConsultationId(consultationId)
        );
    }

    
    public Result<Prescription> createPrescription(
            String prescriptionId,
            String consultationId,
            LocalDateTime createdAt,
            List<PrescriptionItem> items) {

        var consultation =
                consultationRepository.findById(consultationId);

        if (consultation.isEmpty()) {
            return Result.failure("Consultation not found.");
        }

        if (consultation.get().getStatus() != ConsultationStatus.IN_PROGRESS) {
            return Result.failure("Cannot prescribe medication for a completed consultation.");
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

            prescriptionRepository.save(prescription);

            return Result.success(prescription);

        } catch (IllegalArgumentException ex) {
            return Result.failure(ex.getMessage());
        }
    }

    public Result<Consultation> completeConsultation(String consultationId) {

        var existingConsultation =
                consultationRepository.findById(consultationId);

        if (existingConsultation.isEmpty()) {
            return Result.failure("Consultation not found.");
        }

        Consultation consultation = existingConsultation.get();

        if (consultation.getStatus() == ConsultationStatus.COMPLETED) {
            return Result.failure("Consultation is already completed.");
        }

        Consultation completedConsultation =
                consultation.withStatus(ConsultationStatus.COMPLETED);

        consultationRepository.save(completedConsultation);

        return Result.success(completedConsultation);
    }
}