/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.report.reportGUI;

/**
 *
 * @author youssra67
 */
public enum ReportType {
    REVENUE("Revenue"),
    APPOINTMENTS("Appointments"),
    LOW_STOCK("Low stock"),
    DOCTOR_SCHEDULE("Doctor schedule");

    private final String label;
    ReportType(String label) { this.label = label; }
    @Override public String toString() { return label; }   // the GUI dropdown shows the label
}
