/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.proxy;

/**
 *
 * @author youssra67
 */

import com.mycompany.smarthospitalmanagmentsystem.facade.ReportsFacade;
import com.mycompany.smarthospitalmanagmentsystem.report.reportGUI.DashboardSnapshot;
import com.mycompany.smarthospitalmanagmentsystem.report.reportGUI.DateRange;
import com.mycompany.smarthospitalmanagmentsystem.report.reportGUI.ReportResult;
import com.mycompany.smarthospitalmanagmentsystem.report.reportGUI.ReportType;
import com.mycompany.smarthospitalmanagmentsystem.staff.User;
import com.mycompany.smarthospitalmanagmentsystem.util.Result;
import com.mycompany.smarthospitalmanagmentsystem.util.errors.AccessError;
import com.mycompany.smarthospitalmanagmentsystem.util.errors.ErrorCode;
import com.mycompany.smarthospitalmanagmentsystem.util.errors.ReportError;
import com.mycompany.smarthospitalmanagmentsystem.proxy.permission.*;

import java.time.LocalDate;
import java.util.Objects;

/** Protection proxy for reports. Which report is allowed depends on the report type. */
public class ReportsFacadeProxy implements ReportsFacade {

    private final ReportsFacade real;
    private final Session session;

    public ReportsFacadeProxy(ReportsFacade real, Session session) {
        this.real = Objects.requireNonNull(real);
        this.session = Objects.requireNonNull(session);
    }

    /** Returns why the current user is refused, or null if the call may go ahead. */
    private ErrorCode denial(PermissionEnum permission) {
        User user = session.getCurrentUser();
        if (user == null) {
            return AccessError.NOT_LOGGED_IN;
        }
        if (!Permissions.isAllowed(user.getRole(), permission)) {
            return AccessError.ACCESS_DENIED;
        }
        return null;
    }

    @Override
    public Result<ReportResult> runReport(ReportType type, DateRange range) {
        if (session.getCurrentUser() == null) {
            return Result.fail(AccessError.NOT_LOGGED_IN);
        }
        if (type == null) {
            return Result.fail(ReportError.UNKNOWN_REPORT);
        }
        ErrorCode denied = denial(Permissions.forReport(type));
        if (denied != null) {
            return Result.fail(denied);
        }
        return real.runReport(type, range);
    }

    @Override
    public Result<ReportResult> runReport(ReportType type, LocalDate start, LocalDate end) {
        if (session.getCurrentUser() == null) {
            return Result.fail(AccessError.NOT_LOGGED_IN);
        }
        if (type == null) {
            return Result.fail(ReportError.UNKNOWN_REPORT);
        }
        ErrorCode denied = denial(Permissions.forReport(type));
        if (denied != null) {
            return Result.fail(denied);
        }
        return real.runReport(type, start, end);
    }

    @Override
    public Result<DashboardSnapshot> getDashboard() {
        ErrorCode denied = denial(PermissionEnum.DASHBOARD_VIEW);
        if (denied != null) {
            return Result.fail(denied);
        }
        return real.getDashboard();
    }
}