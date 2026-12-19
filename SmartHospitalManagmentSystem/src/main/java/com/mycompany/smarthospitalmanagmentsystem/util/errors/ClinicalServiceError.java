package com.mycompany.smarthospitalmanagmentsystem.util.errors;

public enum ClinicalServiceError implements ErrorCode {

    CONSULTATION_NOT_FOUND("Consultation not found."),
    CONSULTATION_ALREADY_EXISTS("Consultation ID already exists."),
    CONSULTATION_ALREADY_COMPLETED("Consultation is already completed."),
    CONSULTATION_COMPLETED("Cannot modify a completed consultation."),
    PATIENT_ID_REQUIRED("Patient ID cannot be empty."),
    CONSULTATION_ID_REQUIRED("Consultation ID cannot be empty."),
    MEDICAL_RECORD_NOT_FOUND("Medical record not found."),
    TEST_REQUEST_ALREADY_EXISTS("Test request ID already exists."),
    PRESCRIPTION_ALREADY_EXISTS("Prescription ID already exists."),
    INVALID_DATA("Invalid clinical data."),
    ACCESS_DENIED("You do not have permission to access this medical record.");

    private final String message;

    ClinicalServiceError(String message) {
        this.message = message;
    }

    @Override
    public String message() {
        return message;
    }
}