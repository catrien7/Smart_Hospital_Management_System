package com.mycompany.smarthospitalmanagmentsystem.services;

import com.mycompany.smarthospitalmanagmentsystem.util.Result;
import com.mycompany.smarthospitalmanagmentsystem.util.errors.PharmacyServiceError;

import com.mycompany.smarthospitalmanagmentsystem.domain.pharmacy.*;
import com.mycompany.smarthospitalmanagmentsystem.repository.PrescriptionRepository;

import com.mycompany.smarthospitalmanagmentsystem.memento.UndoScope;
import com.mycompany.smarthospitalmanagmentsystem.memento.originator.*;

import java.util.ArrayList;
import java.util.List;

public class PharmacyService {

    private final PrescriptionRepository prescriptionRepository;
    private final InventoryService inventoryService;

    public PharmacyService(
            PrescriptionRepository prescriptionRepository,
            InventoryService inventoryService) {

        this.prescriptionRepository = prescriptionRepository;
        this.inventoryService = inventoryService;
    }

    // 1. Get prescription by ID
    public Result<Prescription> getPrescriptionById(
            String prescriptionId) {

        if (prescriptionId == null || prescriptionId.isBlank()) {
            return Result.fail(
                    PharmacyServiceError.INVALID_PRESCRIPTION_ID);
        }

        return prescriptionRepository.findById(prescriptionId.trim())
                .map(Result::ok)
                .orElseGet(() ->
                        Result.fail(
                                PharmacyServiceError.PRESCRIPTION_NOT_FOUND));
    }

    // 2. Get all prescriptions
    public Result<List<Prescription>> getAllPrescriptions() {

        return Result.ok(prescriptionRepository.findAll());
    }

    // 3. Get pending prescriptions
    public Result<List<Prescription>> getPendingPrescriptions() {

        List<Prescription> pending =
                prescriptionRepository.findAll()
                        .stream()
                        .filter(p ->
                                p.getStatus() == PrescriptionStatus.PENDING
                                || p.getStatus() == PrescriptionStatus.PARTIALLY_FULFILLED)
                        .toList();

        return Result.ok(pending);
    }

    // 4. Get prescriptions by consultation
    public Result<List<Prescription>> getPrescriptionsByConsultation(
            String consultationId) {

        if (consultationId == null || consultationId.isBlank()) {
            return Result.fail(
                    PharmacyServiceError.INVALID_PRESCRIPTION_ID);
        }

        return Result.ok(
                prescriptionRepository.findByConsultationId(
                        consultationId.trim()));
    }

    // 5. Dispense medication
    public Result<Prescription> dispenseMedication(
            String prescriptionId,
            String medicationId,
            int quantity) {

        if (medicationId == null || medicationId.isBlank()) {
            return Result.fail(
                    PharmacyServiceError.INVALID_MEDICATION_ID);
        }

        if (quantity <= 0) {
            return Result.fail(
                    PharmacyServiceError.INVALID_QUANTITY);
        }

        Result<Prescription> prescriptionResult =
                getPrescriptionById(prescriptionId);

        if (!prescriptionResult.isOk()) {
            return Result.fail(prescriptionResult.getError());
        }

        Prescription prescription = prescriptionResult.getValue();

        if (prescription.isRejected()) {
            return Result.fail(
                    PharmacyServiceError.REJECTED_PRESCRIPTION);
        }

        if (prescription.isFulfilled()) {
            return Result.fail(
                    PharmacyServiceError.FULFILLED_PRESCRIPTION);
        }

        // Find the requested medication in the prescription
        PrescriptionItem targetItem = prescription.getItems()
                .stream()
                .filter(item ->
                        item.getMedicationId().equals(medicationId.trim()))
                .findFirst()
                .orElse(null);

        if (targetItem == null) {
            return Result.fail(
                    PharmacyServiceError.MEDICATION_NOT_IN_PRESCRIPTION);
        }

        if (quantity > targetItem.getRemainingQuantity()) {
            return Result.fail(
                    PharmacyServiceError.EXCEEDS_REMAINING_QUANTITY);
        }

        // Check inventory availability
        Result<Boolean> availability =
                inventoryService.checkAvailability(
                        medicationId, quantity);

        if (!availability.isOk()) {
            return Result.fail(availability.getError());
        }

        if (!availability.getValue()) {
            return Result.fail(
                    PharmacyServiceError.INSUFFICIENT_STOCK);
        }

        // Retrieve original medication
        Result<Medication> medicationResult =
                inventoryService.getMedicationById(medicationId);

        if (!medicationResult.isOk()) {
            return Result.fail(medicationResult.getError());
        }

        Medication medication = medicationResult.getValue();

        // Create Memento originators
        MedicationOriginator medicationOriginator =
                new MedicationOriginator(medication);

        PrescriptionOriginator prescriptionOriginator =
                new PrescriptionOriginator(prescription);

        // Capture original states
        UndoScope undoScope = new UndoScope();

        undoScope.capture(medicationOriginator);
        undoScope.capture(prescriptionOriginator);

        // Keep the original snapshots for repository restoration
        Medication originalMedication =
                medicationOriginator.saveState();

        Prescription originalPrescription =
                prescriptionOriginator.saveState();

        try {

            // Step 1: Deduct medication stock
            Result<Medication> stockResult =
                    inventoryService.updateStock(
                            medicationId, -quantity);

            if (!stockResult.isOk()) {
                undoScope.undo();
                return Result.fail(stockResult.getError());
            }

            // Step 2: Update prescription items
            List<PrescriptionItem> updatedItems =
                    new ArrayList<>();

            for (PrescriptionItem item : prescription.getItems()) {

                if (item.getMedicationId().equals(medicationId.trim())) {

                    updatedItems.add(
                            item.withDispensedQuantity(
                                    item.getQuantityDispensed() + quantity)
                    );

                } else {
                    updatedItems.add(item);
                }
            }

            // Step 3: Determine new prescription status
            boolean allDispensed = updatedItems.stream()
                    .allMatch(PrescriptionItem::isFullyDispensed);

            boolean noneDispensed = updatedItems.stream()
                    .allMatch(item ->
                            item.getQuantityDispensed() == 0);

            PrescriptionStatus newStatus;

            if (allDispensed) {
                newStatus = PrescriptionStatus.FULFILLED;
            } else if (noneDispensed) {
                newStatus = PrescriptionStatus.PENDING;
            } else {
                newStatus = PrescriptionStatus.PARTIALLY_FULFILLED;
            }

            // Step 4: Create updated prescription
            Prescription updatedPrescription =
                    prescription.updatePrescription(
                            updatedItems,
                            newStatus
                    );

            // Step 5: Save updated prescription
            prescriptionRepository.save(updatedPrescription);

            // Commit Memento operation
            undoScope.commit();

            return Result.ok(updatedPrescription);

        } catch (RuntimeException ex) {

            // Restore originator states
            undoScope.undo();

            // Restore original repository contents
            inventoryService.restoreMedicationSnapshot(
                    originalMedication);

            prescriptionRepository.save(originalPrescription);

            return Result.fail(
                    PharmacyServiceError.DISPENSING_FAILED);
        }
    }

    // 6. Reject prescription
    public Result<Prescription> rejectPrescription(
            String prescriptionId,
            String reason) {

        Result<Prescription> searchResult =
                getPrescriptionById(prescriptionId);

        if (!searchResult.isOk()) {
            return Result.fail(searchResult.getError());
        }

        if (reason == null || reason.isBlank()) {
            return Result.fail(
                    PharmacyServiceError.REJECTION_REASON_REQUIRED);
        }

        Prescription prescription = searchResult.getValue();

        if (prescription.isRejected()) {
            return Result.fail(
                    PharmacyServiceError.PRESCRIPTION_ALREADY_REJECTED);
        }

        if (prescription.isFulfilled()) {
            return Result.fail(
                    PharmacyServiceError.CANNOT_REJECT_FULFILLED);
        }

        try {
            Prescription rejectedPrescription =
                    prescription.reject(reason);

            prescriptionRepository.save(rejectedPrescription);

            return Result.ok(rejectedPrescription);

        } catch (IllegalArgumentException ex) {
            return Result.fail(
                    PharmacyServiceError.REJECTION_REASON_REQUIRED);
        }
    }
}