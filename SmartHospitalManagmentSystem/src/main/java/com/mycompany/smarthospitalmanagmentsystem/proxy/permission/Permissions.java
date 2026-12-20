/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.proxy.permission;

/**
 *
 * @author youssra67
 */

import com.mycompany.smarthospitalmanagmentsystem.report.reportGUI.ReportType;
import com.mycompany.smarthospitalmanagmentsystem.util.Role;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * The single role-to-permission table. Proxies ask this class; they never
 * hard-code roles. To change who may do what, edit only this table.
 */
public final class Permissions {

    private static final Map<Role, Set<PermissionEnum>> TABLE = new EnumMap<>(Role.class);

    static {
        TABLE.put(Role.ADMINISTRATOR, EnumSet.allOf(PermissionEnum.class));

        TABLE.put(Role.ACCOUNTANT, EnumSet.of(
                PermissionEnum.INVOICE_CREATE,
                PermissionEnum.INVOICE_ADD_ITEM,
                PermissionEnum.PAYMENT_RECORD,
                PermissionEnum.INVOICE_VIEW,
                PermissionEnum.BILLING_SUMMARY,
                PermissionEnum.REPORT_REVENUE,
                PermissionEnum.DASHBOARD_VIEW));

        TABLE.put(Role.RECEPTIONIST, EnumSet.of(
                PermissionEnum.INVOICE_VIEW,                 // read-only
                PermissionEnum.DASHBOARD_VIEW));

        TABLE.put(Role.DOCTOR, EnumSet.of(
                PermissionEnum.DASHBOARD_VIEW));

        TABLE.put(Role.PHARMACIST, EnumSet.of(
                PermissionEnum.REPORT_LOW_STOCK,
                PermissionEnum.DASHBOARD_VIEW));
    }

    private Permissions() {}

    public static boolean isAllowed(Role role, PermissionEnum permission) {
        if (role == null || permission == null) return false;
        return TABLE.getOrDefault(role, Set.of()).contains(permission);
    }

    public static PermissionEnum forReport(ReportType type) {
        return switch (type) {
            case REVENUE         -> PermissionEnum.REPORT_REVENUE;
            case APPOINTMENTS    -> PermissionEnum.REPORT_APPOINTMENTS;
            case DOCTOR_SCHEDULE -> PermissionEnum.REPORT_DOCTOR_SCHEDULE;
            case LOW_STOCK       -> PermissionEnum.REPORT_LOW_STOCK;
        };
    }

    public static boolean canRunReport(Role role, ReportType type) {
        return type != null && isAllowed(role, forReport(type));
    }
}
