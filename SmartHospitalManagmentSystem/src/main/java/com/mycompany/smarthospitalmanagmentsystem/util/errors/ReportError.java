/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.util.errors;

/**
 *
 * @author youssra67
 */
public enum ReportError implements ErrorCode {
    UNKNOWN_REPORT("This report does not exist."),
    INVALID_RANGE("Please choose a valid date range (start date must not be after end date).");

    private final String message;

    ReportError(String message) {
        this.message = message;
    }

    @Override
    public String message() {
        return message;
    }
}
