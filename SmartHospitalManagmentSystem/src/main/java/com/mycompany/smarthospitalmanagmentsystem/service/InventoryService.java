package com.mycompany.smarthospitalmanagmentsystem.service;

import com.mycompany.smarthospitalmanagmentsystem.util.Result;
import com.mycompany.smarthospitalmanagmentsystem.domain.pharmacy.Medication;
import com.mycompany.smarthospitalmanagmentsystem.repository.MedicationRepository;

import java.util.List;
import java.util.Optional;

public class InventoryService {

    private final MedicationRepository medicationRepository;

    public InventoryService(MedicationRepository medicationRepository) {
        this.medicationRepository = medicationRepository;
    }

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
                return Result.failure("Medication ID already exists.");
            }

            medicationRepository.save(medication);

            return Result.success(medication);

        } catch (IllegalArgumentException ex) {
            return Result.failure(ex.getMessage());
        }
    }

    public Result<Medication> getMedicationById(String medicationId) {

        if (medicationId == null || medicationId.isBlank()) {
            return Result.failure("Medication ID cannot be empty.");
        }

        Optional<Medication> medication =
                medicationRepository.findById(medicationId.trim());

        if (medication.isEmpty()) {
            return Result.failure("Medication not found.");
        }

        return Result.success(medication.get());
    }

    public Result<List<Medication>> getAllMedications() {

        List<Medication> medications = medicationRepository.findAll();

        return Result.success(medications);
    }

    public Result<Medication> updateStock(
            String medicationId,
            int quantityChange) {

        Result<Medication> searchResult =
                getMedicationById(medicationId);

        if (!searchResult.isSuccess()) {
            return Result.failure(searchResult.getErrorMessage());
        }

        if (quantityChange == 0) {
            return Result.failure("Stock change cannot be zero.");
        }

        Medication medication = searchResult.getData();

        try {
            int newQuantity = Math.addExact(
                    medication.getQuantityInStock(),
                    quantityChange
            );

            if (newQuantity < 0) {
                return Result.failure(
                        "Insufficient stock. Stock cannot become negative."
                );
            }

            Medication updatedMedication =
                    medication.withStockQuantity(newQuantity);

            medicationRepository.save(updatedMedication);

            return Result.success(updatedMedication);

        } catch (ArithmeticException ex) {
            return Result.failure("Stock quantity is too large.");
        }
    }

    public Result<List<Medication>> getLowStockMedications() {

        List<Medication> lowStockMedications =
                medicationRepository.findAll()
                        .stream()
                        .filter(Medication::isLowStock)
                        .toList();

        return Result.success(lowStockMedications);
    }

    public Result<Boolean> checkAvailability(
            String medicationId,
            int requestedQuantity) {

        if (requestedQuantity <= 0) {
            return Result.failure(
                    "Requested quantity must be greater than zero."
            );
        }

        Result<Medication> searchResult =
                getMedicationById(medicationId);

        if (!searchResult.isSuccess()) {
            return Result.failure(searchResult.getErrorMessage());
        }

        Medication medication = searchResult.getData();

        if (!medication.isActive()) {
            return Result.failure("Medication is currently inactive.");
        }

        boolean available =
                medication.getQuantityInStock() >= requestedQuantity;

        return Result.success(available);
    }
}