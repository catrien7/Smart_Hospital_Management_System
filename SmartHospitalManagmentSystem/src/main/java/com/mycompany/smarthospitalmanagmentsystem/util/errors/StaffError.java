/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.util.errors;

/**
 *
 * @author youssra67
 */

public enum StaffError implements ErrorCode {
    NAME_REQUIRED("Name is required."),
    USERNAME_REQUIRED("Username is required."),
    USERNAME_TAKEN("This username is already in use."),
    PASSWORD_REQUIRED("Password is required."),
    ROLE_REQUIRED("Role is required."),
    NOT_FOUND("User not found."),
    NOT_A_DOCTOR("This operation is only for doctors."),
    DOCTOR_DETAILS_REQUIRED("Doctor details are required for the doctor role."),
    DETAILS_NOT_ALLOWED("Doctor details are only allowed for the doctor role."),
    DEPARTMENT_NOT_FOUND("Selected department does not exist."),
    SPECIALTY_REQUIRED("Specialty is required."),
    INVALID_FEE("Consultation fee must be greater than zero."),
    INVALID_SLOT("Appointment duration must be between 5 and 120 minutes."),
    INVALID_HOURS("Start time must be before end time."),
    ACCOUNT_DISABLED("account is disabled"),
    INVALID_PASSWORD("enter correct password");
    private final String message;
    StaffError(String message) { this.message = message; }
    @Override public String message() { return message; }
}