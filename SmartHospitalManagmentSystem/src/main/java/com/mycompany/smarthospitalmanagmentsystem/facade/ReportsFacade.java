/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.facade;

/**
 *
 * @author youssra67
 */

import com.mycompany.smarthospitalmanagmentsystem.report.reportGUI.DashboardSnapshot;
import com.mycompany.smarthospitalmanagmentsystem.report.reportGUI.DateRange;
import com.mycompany.smarthospitalmanagmentsystem.report.reportGUI.ReportResult;
import com.mycompany.smarthospitalmanagmentsystem.report.reportGUI.ReportType;
import com.mycompany.smarthospitalmanagmentsystem.util.Result;

import java.time.LocalDate;

/** What the GUI may ask of the reports module. */
public interface ReportsFacade {

    Result<ReportResult> runReport(ReportType type, DateRange range);

    Result<ReportResult> runReport(ReportType type, LocalDate start, LocalDate end);

    Result<DashboardSnapshot> getDashboard();
}