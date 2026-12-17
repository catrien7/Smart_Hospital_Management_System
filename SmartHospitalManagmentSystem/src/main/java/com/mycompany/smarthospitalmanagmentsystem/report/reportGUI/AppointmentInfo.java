/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.report.reportGUI;

import java.time.*;
/**
 *
 * @author youssra67
 */
public record AppointmentInfo(String id, LocalDate date, LocalTime time,
                              String doctorId, String patientId, String status) {}