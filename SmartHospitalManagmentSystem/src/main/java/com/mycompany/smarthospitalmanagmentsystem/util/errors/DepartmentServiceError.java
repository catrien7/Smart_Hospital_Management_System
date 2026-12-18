/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.util.errors;

/**
 *
 * @author youssra67
 */
public enum DepartmentServiceError implements ErrorCode {
    NAME_REQUIRED("Department name is required."),
    DUPLICATE_NAME("A department with this name already exists."),
    NOT_FOUND("Department not found.");

    private final String message;
    DepartmentServiceError(String message) { this.message = message; }
    @Override public String message() { return message; }
}