/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.util.errors;

/**
 *
 * @author youssra67
 */
public enum CommonError implements ErrorCode {
    STORAGE_FAILURE("Could not save data. Please try again."),
    UNEXPECTED("Something went wrong. No changes were made.");

    private final String message;
    CommonError(String message) { this.message = message; }
    @Override public String message() { return message; }
}