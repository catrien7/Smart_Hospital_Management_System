package com.mycompany.smarthospitalmanagmentsystem.domain.pharmacy;
import java.io.Serializable;

import com.mycompany.smarthospitalmanagmentsystem.validation.Validator;

public class PrescriptionItem implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String medicationId;
    private final String dosage;
    private final int durationDays;
    private final int quantityPrescribed;
    private final int quantityDispensed;

    public PrescriptionItem(
            String medicationId,
            String dosage,
            int durationDays,
            int quantityPrescribed,
            int quantityDispensed
            ) {

        this.medicationId = Validator.requiredText(
                medicationId, "Medication ID");

        this.dosage = Validator.requiredText(
                dosage, "Dosage");

        if (durationDays <= 0) {
            throw new IllegalArgumentException(
                    "Duration must be greater than zero.");
        }

        if (quantityPrescribed <= 0) {
            throw new IllegalArgumentException(
                    "Prescribed quantity must be greater than zero.");
        }

        if (quantityDispensed < 0) {
            throw new IllegalArgumentException(
                    "Dispensed quantity cannot be negative.");
        }

        if (quantityDispensed > quantityPrescribed) {
            throw new IllegalArgumentException(
                    "Dispensed quantity cannot exceed prescribed quantity.");
        }

        this.durationDays = durationDays;
        this.quantityPrescribed = quantityPrescribed;
        this.quantityDispensed = quantityDispensed;

  
    }

    // Getters

    public String getMedicationId() {
        return medicationId;
    }

    public String getDosage() {
        return dosage;
    }

    public int getDurationDays() {
        return durationDays;
    }

    public int getQuantityPrescribed() {
        return quantityPrescribed;
    }

    public int getQuantityDispensed() {
        return quantityDispensed;
    }


    public int getRemainingQuantity() {
        return quantityPrescribed - quantityDispensed;
    }

    public boolean isFullyDispensed() {
        return quantityDispensed == quantityPrescribed;
    }

    @Override
    public String toString() {
        return medicationId + " | " + dosage + " | remaining: " + getRemainingQuantity();
    }

    public PrescriptionItem withDispensedQuantity(int newQuantity) {
        return new PrescriptionItem(
                medicationId,
                dosage,
                durationDays,
                quantityPrescribed,
                newQuantity
        );
    }
}
