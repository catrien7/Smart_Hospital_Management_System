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
import com.mycompany.smarthospitalmanagmentsystem.services.ReportService;
import com.mycompany.smarthospitalmanagmentsystem.util.Result;
import com.mycompany.smarthospitalmanagmentsystem.util.errors.ReportError;

import java.time.LocalDate;
import java.util.Objects;

public class DefaultReportsFacade implements ReportsFacade {

    private final ReportService reports;

    public DefaultReportsFacade(ReportService reports) {
        this.reports = Objects.requireNonNull(reports);
    }

    @Override
    public Result<ReportResult> runReport(ReportType type, DateRange range) {
        if (type == null) return Result.fail(ReportError.UNKNOWN_REPORT);
        if (range == null) return Result.fail(ReportError.INVALID_RANGE);
        return SafeCall.run(() -> reports.run(type, range));
    }

    @Override
    public Result<ReportResult> runReport(ReportType type, LocalDate start, LocalDate end) {
        // plain validation, so DateRange's constructor never has to throw
        if (start == null || end == null || start.isAfter(end)) {
            return Result.fail(ReportError.INVALID_RANGE);
        }
        return runReport(type, new DateRange(start, end));
    }

    @Override
    public Result<DashboardSnapshot> getDashboard() {
        return SafeCall.run(() -> Result.ok(reports.dashboard()));
    }
}