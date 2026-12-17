/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.staff;

import java.math.BigDecimal;

/**
 *
 * @author youssra67
 */
public record DoctorDetails(String departmentId, String specialty,
        BigDecimal fee, int slotMinutes) {}
