package com.mycompany.smarthospitalmanagmentsystem.domain.pharmacy;
import com.mycompany.smarthospitalmanagmentsystem.validation.Validator;

import java.io.Serializable;
import java.util.Objects;

public class Medication implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String medicationId;
    private final String name;
    private final String strength;
    private final String dosageForm;
    private final String frequency;
    private final double unitPrice;
    private final int quantityInStock;
    private final int reorderLevel;
    private final boolean active;
    private final String instructions;

    public Medication(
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

        this.medicationId = Validator.requiredText(
                medicationId, "Medication ID");

        this.name = Validator.requiredText(
                name, "Medication name");

        this.strength = Validator.requiredText(
                strength, "Medication strength");

        this.dosageForm = Validator.requiredText(
                dosageForm, "Dosage form");

        this.frequency = Validator.requiredText(
                frequency, "Frequency");


        this.unitPrice = Objects.requireNonNull(
                unitPrice, "Unit price cannot be null");

       if (!Double.isFinite(unitPrice) || unitPrice < 0) {
            throw new IllegalArgumentException(
                  "Unit price must be finite and cannot be negative.");
        }

        if (quantityInStock < 0) {
            throw new IllegalArgumentException(
                    "Stock quantity cannot be negative.");
        }

        if (reorderLevel < 0) {
            throw new IllegalArgumentException(
                    "Reorder level cannot be negative.");
        }

        this.quantityInStock = quantityInStock;
        this.reorderLevel = reorderLevel;
        this.active = active;

        this.instructions = instructions == null
                ? ""
                : instructions.trim();
    }
    public String getMedicationId() {
        return medicationId;
    }

    public String getName() {
        return name;
    }

    public String getFrequency() {
      return frequency;
    }
    public String getInstructions() {
      return instructions;
    }
    public String getStrength() {
        return strength;
    }

    public String getDosageForm() {
        return dosageForm;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public int getQuantityInStock() {
        return quantityInStock;
    }

    public int getReorderLevel() {
        return reorderLevel;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isLowStock() {
        return quantityInStock <= reorderLevel;
    }

    public Medication withStockQuantity(int newQuantity) {
        return new Medication(
                medicationId,
                name,
                strength,
                dosageForm,
                frequency,
                unitPrice,
                newQuantity,
                reorderLevel,
                active,
                instructions
        );
    }
}
