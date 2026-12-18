package com.mycompany.smarthospitalmanagmentsystem.util.errors;

public enum InventoryServiceError implements ErrorCode {

    MEDICATION_NOT_FOUND("Medication not found."),
    DUPLICATE_MEDICATION_ID("Medication ID already exists."),
    INVALID_MEDICATION_ID("Medication ID cannot be empty."),
    INVALID_MEDICATION_DATA("Invalid medication data."),
    INVALID_STOCK_CHANGE("Stock change cannot be zero."),
    INSUFFICIENT_STOCK("Insufficient medication stock."),
    INVALID_QUANTITY("Requested quantity must be greater than zero."),
    INACTIVE_MEDICATION("Medication is currently inactive."),
    STOCK_OVERFLOW("Stock quantity is too large.");

    private final String message;

    InventoryServiceError(String message) {
        this.message = message;
    }

    @Override
    public String message() {
        return message;
    }
}