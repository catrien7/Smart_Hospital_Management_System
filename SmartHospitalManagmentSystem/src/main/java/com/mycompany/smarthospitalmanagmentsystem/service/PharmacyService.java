package com.mycompany.smarthospitalmanagmentsystem.service;

import com.mycompany.smarthospitalmanagmentsystem.common.Result;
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

    public Result<Prescription> getPrescriptionById(String prescriptionId) {

        if (prescriptionId == null || prescriptionId.isBlank()) {
            return Result.failure("Prescription ID cannot be empty.");
        }

        return prescriptionRepository.findById(prescriptionId.trim())
                .map(Result::success)
                .orElseGet(() ->
                        Result.failure("Prescription not found."));
    }

    public Result<List<Prescription>> getAllPrescriptions() {

        return Result.success(prescriptionRepository.findAll());
    }

    public Result<List<Prescription>> getPendingPrescriptions() {

        List<Prescription> pending = prescriptionRepository.findAll()
                .stream()
                .filter(p -> p.getStatus() == PrescriptionStatus.PENDING
                        || p.getStatus() == PrescriptionStatus.PARTIALLY_FULFILLED)
                .toList();

        return Result.success(pending);
    }

    public Result<List<Prescription>> getPrescriptionsByConsultation(
            String consultationId) {

        if (consultationId == null || consultationId.isBlank()) {
            return Result.failure("Consultation ID cannot be empty.");
        }

        List<Prescription> prescriptions =
                prescriptionRepository.findByConsultationId(
                        consultationId.trim());

        return Result.success(prescriptions);
    }

    public Result<Prescription> dispenseMedication(
            String prescriptionId,
            String medicationId,
            int quantity) {

        if (quantity <= 0) {
            return Result.failure(
                    "Dispensed quantity must be greater than zero.");
        }

        Result<Prescription> prescriptionResult =
                getPrescriptionById(prescriptionId);

        if (!prescriptionResult.isSuccess()) {
            return Result.failure(
                    prescriptionResult.getErrorMessage());
        }

        Prescription prescription = prescriptionResult.getData();

        if (prescription.isRejected()) {
            return Result.failure(
                    "Cannot dispense a rejected prescription.");
        }

        if (prescription.isFulfilled()) {
            return Result.failure(
                    "Prescription is already fulfilled.");
        }

        PrescriptionItem targetItem = prescription.getItems()
                .stream()
                .filter(item ->
                        item.getMedicationId().equals(medicationId))
                .findFirst()
                .orElse(null);

        if (targetItem == null) {
            return Result.failure(
                    "Medication does not belong to this prescription.");
        }

        if (quantity > targetItem.getRemainingQuantity()) {
            return Result.failure(
                    "Requested quantity exceeds remaining prescribed quantity.");
        }

        Result<Boolean> availability =
                inventoryService.checkAvailability(medicationId, quantity);

        if (!availability.isSuccess()) {
            return Result.failure(availability.getErrorMessage());
        }

        if (!availability.getData()) {
            return Result.failure("Insufficient medication stock.");
        }

        Result<Medication> medicationResult =
                inventoryService.getMedicationById(medicationId);

        if (!medicationResult.isSuccess()) {
            return Result.failure(medicationResult.getErrorMessage());
        }

        Medication medication = medicationResult.getData();

        MedicationOriginator medicationOriginator =
                new MedicationOriginator(medication);

        PrescriptionOriginator prescriptionOriginator =
                new PrescriptionOriginator(prescription);

        UndoScope undoScope = new UndoScope();

        undoScope.capture(medicationOriginator);
        undoScope.capture(prescriptionOriginator);

        try {

         
            Result<Medication> stockResult =
                    inventoryService.updateStock(
                            medicationId, -quantity);

            if (!stockResult.isSuccess()) {
                return Result.failure(stockResult.getErrorMessage());
            }

            List<PrescriptionItem> updatedItems = new ArrayList<>();

            for (PrescriptionItem item : prescription.getItems()) {

                if (item.getMedicationId().equals(medicationId)) {

                    updatedItems.add(
                            item.withDispensedQuantity(
                                    item.getQuantityDispensed() + quantity)
                    );

                } else {
                    updatedItems.add(item);
                }
            }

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

            Prescription updatedPrescription =
                    prescription.updatePrescription(
                            updatedItems, newStatus);

            prescriptionRepository.save(updatedPrescription);

            undoScope.commit();

            return Result.success(updatedPrescription);

        } catch (RuntimeException ex) {

          
            undoScope.undo();

          
            medicationResult.getData();

            inventoryService.updateStock(
                    medicationId, quantity);

            prescriptionRepository.save(
                    prescriptionOriginator.saveState());

            return Result.failure(
                    "Dispensing failed: " + ex.getMessage());
        }
    }

    public Result<Prescription> rejectPrescription(
            String prescriptionId,
            String reason) {

        Result<Prescription> result =
                getPrescriptionById(prescriptionId);

        if (!result.isSuccess()) {
            return Result.failure(result.getErrorMessage());
        }

        if (reason == null || reason.isBlank()) {
            return Result.failure(
                    "A rejection reason is required.");
        }

        Prescription prescription = result.getData();

        if (prescription.isRejected()) {
            return Result.failure(
                    "Prescription is already rejected.");
        }

        if (prescription.isFulfilled()) {
            return Result.failure(
                    "A fulfilled prescription cannot be rejected.");
        }

        try {
            Prescription rejectedPrescription =
                    prescription.reject(reason);

            prescriptionRepository.save(rejectedPrescription);

            return Result.success(rejectedPrescription);

        } catch (IllegalArgumentException ex) {
            return Result.failure(ex.getMessage());
        }
    }
}