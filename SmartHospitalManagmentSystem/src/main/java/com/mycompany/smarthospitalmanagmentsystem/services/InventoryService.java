package com.mycompany.smarthospitalmanagmentsystem.services;

import com.mycompany.smarthospitalmanagmentsystem.domain.pharmacy.Medication;
import com.mycompany.smarthospitalmanagmentsystem.repository.MedicationRepository;
import com.mycompany.smarthospitalmanagmentsystem.util.Result;
import com.mycompany.smarthospitalmanagmentsystem.util.errors.InventoryServiceError;

import java.util.List;

public class InventoryService {

    private final MedicationRepository medicationRepository;

    public InventoryService(MedicationRepository medicationRepository) {
        this.medicationRepository = medicationRepository;
    }

    // 1. Add medication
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

        try {
            Medication medication = new Medication(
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

            if (medicationRepository.findById(
                    medication.getMedicationId()).isPresent()) {

                return Result.fail(
                        InventoryServiceError.DUPLICATE_MEDICATION_ID);
            }

            medicationRepository.save(medication);

            return Result.ok(medication);

        } catch (IllegalArgumentException ex) {
            return Result.fail(
                    InventoryServiceError.INVALID_MEDICATION_DATA);
        }
    }

    // 2. Get medication by ID
    public Result<Medication> getMedicationById(String medicationId) {

        if (medicationId == null || medicationId.isBlank()) {
            return Result.fail(
                    InventoryServiceError.INVALID_MEDICATION_ID);
        }

        return medicationRepository.findById(medicationId.trim())
                .map(Result::ok)
                .orElseGet(() ->
                        Result.fail(
                                InventoryServiceError.MEDICATION_NOT_FOUND));
    }

    // 3. Get all medications
    public Result<List<Medication>> getAllMedications() {

        return Result.ok(medicationRepository.findAll());
    }

    // 4. Update stock
    public Result<Medication> updateStock(
            String medicationId,
            int quantityChange) {

        Result<Medication> searchResult =
                getMedicationById(medicationId);

        if (!searchResult.isOk()) {
            return Result.fail(searchResult.getError());
        }

        if (quantityChange == 0) {
            return Result.fail(
                    InventoryServiceError.INVALID_STOCK_CHANGE);
        }

        Medication medication = searchResult.getValue();

        try {
            int newQuantity = Math.addExact(
                    medication.getQuantityInStock(),
                    quantityChange
            );

            if (newQuantity < 0) {
                return Result.fail(
                        InventoryServiceError.INSUFFICIENT_STOCK);
            }

            Medication updatedMedication =
                    medication.withStockQuantity(newQuantity);

            medicationRepository.save(updatedMedication);

            return Result.ok(updatedMedication);

        } catch (ArithmeticException ex) {
            return Result.fail(
                    InventoryServiceError.STOCK_OVERFLOW);
        } catch (IllegalArgumentException ex) {
            return Result.fail(
                    InventoryServiceError.INVALID_MEDICATION_DATA);
        }
    }

    // 5. Get low-stock medications
    public Result<List<Medication>> getLowStockMedications() {

        List<Medication> lowStockMedications =
                medicationRepository.findAll()
                        .stream()
                        .filter(Medication::isLowStock)
                        .toList();

        return Result.ok(lowStockMedications);
    }

    // 6. Check medication availability
    public Result<Boolean> checkAvailability(
            String medicationId,
            int requestedQuantity) {

        if (requestedQuantity <= 0) {
            return Result.fail(
                    InventoryServiceError.INVALID_QUANTITY);
        }

        Result<Medication> searchResult =
                getMedicationById(medicationId);

        if (!searchResult.isOk()) {
            return Result.fail(searchResult.getError());
        }

        Medication medication = searchResult.getValue();

        if (!medication.isActive()) {
            return Result.fail(
                    InventoryServiceError.INACTIVE_MEDICATION);
        }

        boolean available =
                medication.getQuantityInStock() >= requestedQuantity;

        return Result.ok(available);
    }

    // 7. Restore medication snapshot (used by Memento rollback)
    void restoreMedicationSnapshot(Medication medication) {
        medicationRepository.save(medication);
    }
}