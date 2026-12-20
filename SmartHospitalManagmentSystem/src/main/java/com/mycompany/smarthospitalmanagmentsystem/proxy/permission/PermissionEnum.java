/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.proxy.permission;

/**
 *
 * @author youssra67
 */

public enum PermissionEnum {
    // billing
    INVOICE_CREATE,
    INVOICE_ADD_ITEM,
    PAYMENT_RECORD,
    INVOICE_VIEW,            // invoices, payment history
    BILLING_SUMMARY,         // unpaid invoices, total outstanding

    // reports
    REPORT_REVENUE,
    REPORT_APPOINTMENTS,
    REPORT_DOCTOR_SCHEDULE,
    REPORT_LOW_STOCK,

    // overview shown to every logged-in user
    DASHBOARD_VIEW
}