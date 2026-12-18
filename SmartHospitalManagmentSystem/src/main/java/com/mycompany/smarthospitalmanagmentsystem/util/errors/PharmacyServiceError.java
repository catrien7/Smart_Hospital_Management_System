package com.mycompany.smarthospitalmanagmentsystem.util.errors;

public enum PharmacyServiceError implements ErrorCode {

    PRESCRIPTION_NOT_FOUND("Prescription not found."),
    INVALID_PRESCRIPTION_ID("Prescription ID cannot be empty."),
    INVALID_MEDICATION_ID("Medication ID cannot be empty."),
    INVALID_QUANTITY("Dispensed quantity must be greater than zero."),
    REJECTED_PRESCRIPTION("Cannot dispense a rejected prescription."),
    FULFILLED_PRESCRIPTION("Prescription is already fulfilled."),
    MEDICATION_NOT_IN_PRESCRIPTION(
            "Medication does not belong to this prescription."),
    EXCEEDS_REMAINING_QUANTITY(
            "Requested quantity exceeds remaining prescribed quantity."),
    INSUFFICIENT_STOCK("Insufficient medication stock."),
    REJECTION_REASON_REQUIRED("A rejection reason is required."),
    PRESCRIPTION_ALREADY_REJECTED("Prescription is already rejected."),
    CANNOT_REJECT_FULFILLED(
            "A fulfilled prescription cannot be rejected."),
    DISPENSING_FAILED("Dispensing failed.");

    private final String message;

    PharmacyServiceError(String message) {
        this.message = message;
    }

    @Override
    public String message() {
        return message;
    }
}