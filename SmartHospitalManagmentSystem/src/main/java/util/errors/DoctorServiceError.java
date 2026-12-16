/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util.errors;

/**
 *
 * @author youssra67
 */
public enum DoctorServiceError implements ErrorCode {
    NAME_REQUIRED("Doctor name is required."),
    USERNAME_REQUIRED("Username is required."),
    USERNAME_TAKEN("This username is already in use."),
    PASSWORD_REQUIRED("Password is required."),
    DEPARTMENT_NOT_FOUND("Selected department does not exist."),
    SPECIALTY_REQUIRED("Specialty is required."),
    INVALID_FEE("Consultation fee must be greater than zero."),
    INVALID_SLOT("Appointment duration must be between 5 and 120 minutes."),
    INVALID_HOURS("Start time must be before end time."),
    NOT_FOUND("Doctor not found.");

    private final String message;
    DoctorServiceError(String message) { this.message = message; }
    @Override public String message() { return message; }
}
