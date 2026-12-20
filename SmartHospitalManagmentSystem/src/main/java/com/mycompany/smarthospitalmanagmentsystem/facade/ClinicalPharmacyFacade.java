package com.mycompany.smarthospitalmanagmentsystem.facade;

import com.mycompany.smarthospitalmanagmentsystem.domain.clinical.*;
import com.mycompany.smarthospitalmanagmentsystem.domain.pharmacy.*;
import com.mycompany.smarthospitalmanagmentsystem.services.*;
import com.mycompany.smarthospitalmanagmentsystem.proxy.MedicalRecordAccess;
import com.mycompany.smarthospitalmanagmentsystem.staff.User;
import com.mycompany.smarthospitalmanagmentsystem.util.Result;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class ClinicalPharmacyFacade {

    private final ConsultationService consultationService;
    private final InventoryService inventoryService;
    private final PharmacyService pharmacyService;
    private final MedicalRecordAccess medicalRecordAccess;

  
    public ClinicalPharmacyFacade(
            ConsultationService consultationService,
            InventoryService inventoryService,
            PharmacyService pharmacyService,
            MedicalRecordAccess medicalRecordAccess) {

        this.consultationService =
                Objects.requireNonNull(consultationService);

        this.inventoryService =
                Objects.requireNonNull(inventoryService);

        this.pharmacyService =
                Objects.requireNonNull(pharmacyService);

        this.medicalRecordAccess =
                Objects.requireNonNull(medicalRecordAccess);
    }

    //CONSULTATION 

    public Result<Consultation> createConsultation(
            String consultationId,
            String appointmentId,
            String patientId,
            String doctorId,
            LocalDateTime consultationDate,
            String chiefComplaint,
            String notes,
            VitalSigns vitalSigns) {

        return consultationService.createConsultation(
                consultationId,
                appointmentId,
                patientId,
                doctorId,
                consultationDate,
                chiefComplaint,
                notes,
                vitalSigns
        );
    }

    public Result<Consultation> getConsultationById(
            String consultationId) {

        return consultationService.getConsultationById(
                consultationId);
    }

    public Result<List<Consultation>> getPatientConsultations(
            String patientId) {

        return consultationService.getPatientConsultations(
                patientId);
    }

    //MEDICAL RECORD 

    public Result<MedicalRecord> getMedicalRecord(
            String patientId,
            User currentUser) {

        return medicalRecordAccess.getMedicalRecord(
                patientId,
                currentUser
        );
    }

    public Result<MedicalRecord> updateMedicalRecord(
            String patientId,
            List<String> allergies,
            List<String> chronicConditions,
            String medicalNotes,
            User currentUser) {

        return medicalRecordAccess.updateMedicalRecord(
                patientId,
                allergies,
                chronicConditions,
                medicalNotes,
                currentUser
        );
    }

    //TEST REQUESTS 
    public Result<TestRequest> createTestRequest(
            String requestId,
            String consultationId,
            TestType testType,
            String description,
            LocalDateTime requestDate) {

        return consultationService.createTestRequest(
                requestId,
                consultationId,
                testType,
                description,
                requestDate
        );
    }

    public Result<List<TestRequest>> getConsultationTestRequests(
            String consultationId) {

        return consultationService.getConsultationTestRequests(
                consultationId);
    }

    public Result<List<Consultation>> getAllConsultations() {

    return consultationService.getAllConsultations();
}

    //PRESCRIPTIONS

    public Result<Prescription> createPrescription(
            String prescriptionId,
            String consultationId,
            LocalDateTime createdAt,
            List<PrescriptionItem> items) {

        return consultationService.createPrescription(
                prescriptionId,
                consultationId,
                createdAt,
                items
        );
    }

    public Result<Consultation> completeConsultation(
            String consultationId) {

        return consultationService.completeConsultation(
                consultationId);
    }

    //INVENTORY

    public Result<Medication> addMedication(
            String medicationId,
            String name,
            String strength,
            String dosageForm,
            String frequency,
            double unitPrice,
            int quantityInStock,
            int reorderLevel,
            boolean active,
            String instructions) {

        return inventoryService.addMedication(
                medicationId,
                name,
                strength,
                dosageForm,
                frequency,
                unitPrice,
                quantityInStock,
                reorderLevel,
                active,
                instructions
        );
    }

    public Result<Medication> getMedicationById(
            String medicationId) {

        return inventoryService.getMedicationById(
                medicationId);
    }

    public Result<List<Medication>> getAllMedications() {

        return inventoryService.getAllMedications();
    }

    public Result<Medication> updateStock(
            String medicationId,
            int quantityChange) {

        return inventoryService.updateStock(
                medicationId,
                quantityChange
        );
    }

    public Result<List<Medication>> getLowStockMedications() {

        return inventoryService.getLowStockMedications();
    }

    public Result<Boolean> checkAvailability(
            String medicationId,
            int requestedQuantity) {

        return inventoryService.checkAvailability(
                medicationId,
                requestedQuantity
        );
    }

    //PHARMACY 

    public Result<Prescription> getPrescriptionById(
            String prescriptionId) {

        return pharmacyService.getPrescriptionById(
                prescriptionId);
    }

    public Result<List<Prescription>> getAllPrescriptions() {

        return pharmacyService.getAllPrescriptions();
    }

    public Result<List<Prescription>> getPendingPrescriptions() {

        return pharmacyService.getPendingPrescriptions();
    }

    public Result<List<Prescription>> getPrescriptionsByConsultation(
            String consultationId) {

        return pharmacyService.getPrescriptionsByConsultation(
                consultationId
        );
    }

    public Result<Prescription> dispenseMedication(
            String prescriptionId,
            String medicationId,
            int quantity) {

        return pharmacyService.dispenseMedication(
                prescriptionId,
                medicationId,
                quantity
        );
    }

    public Result<Prescription> rejectPrescription(
            String prescriptionId,
            String reason) {

        return pharmacyService.rejectPrescription(
                prescriptionId,
                reason
        );
    }
}