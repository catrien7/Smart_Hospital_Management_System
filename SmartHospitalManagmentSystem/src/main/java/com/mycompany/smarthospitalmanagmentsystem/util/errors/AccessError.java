/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.util.errors;

/**
 *
 * @author youssra67
 */

public enum AccessError implements ErrorCode {
    NOT_LOGGED_IN("Please log in to continue."),
    ACCOUNT_INACTIVE("Your account is deactivated."),
    ACCESS_DENIED("You do not have permission to perform this action.");

    private final String message;

    AccessError(String message) {
        this.message = message;
    }

    @Override
    public String message() {
        return message;
    }
}