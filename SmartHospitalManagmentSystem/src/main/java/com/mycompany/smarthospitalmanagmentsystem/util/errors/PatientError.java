package com.mycompany.smarthospitalmanagmentsystem.util.errors;

public enum PatientError implements ErrorCode {

    PATIENT_NOT_FOUND("Patient not found."),
    DUPLICATE_PATIENT_ID("Patient ID already exists."),
    INVALID_PATIENT_ID("Patient ID cannot be empty."),
    INVALID_PATIENT_NAME("Patient name cannot be empty."),
    INVALID_PATIENT_AGE("Patient age must be greater than zero."),
    INVALID_PATIENT_PHONE("Invalid patient phone number."),
    INVALID_PATIENT_EMAIL("Invalid patient email."),
    INVALID_PATIENT_ADDRESS("Patient address cannot be empty."),
    INVALID_PATIENT_DATA("Invalid patient data.");
    

    private final String message;

    PatientError(String message) {
        this.message = message;
    }

    @Override
    public String message() {
        return message;
    }
}
