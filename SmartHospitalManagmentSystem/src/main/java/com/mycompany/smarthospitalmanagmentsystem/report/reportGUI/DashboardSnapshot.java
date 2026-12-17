/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.report.reportGUI;

/**
 *
 * @author youssra67
 */
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import com.mycompany.smarthospitalmanagmentsystem.domain.pharmacy.Medication;

public record DashboardSnapshot(
        int registeredPatients,
        int todaysAppointments,
        int waitingPatients,
        int completedToday,
        int cancelledToday,
        BigDecimal revenueToday,
        BigDecimal outstandingBalance,
        List<Medication> lowStock,
        List<AppointmentInfo> todaysSchedule,
        LocalDateTime generatedAt) {}
