/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.util.errors;

/**
 *
 * @author youssra67
 */
public enum PaymentError implements ErrorCode {
    AMOUNT_REQUIRED("Payment amount is required."),
    AMOUNT_NOT_POSITIVE("Payment amount must be greater than zero."),
    EXCEEDS_BALANCE("Payment exceeds the remaining balance."),
    INVOICE_ALREADY_PAID("This invoice is already fully paid."),
    METHOD_REQUIRED("Payment method is required.");

    private final String message;

    PaymentError(String message) {
        this.message = message;
    }

    @Override
    public String message() {
        return message;
    }
}
