/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.billing.invoiceState;

/**
 *
 * @author youssra67
 */
public enum InvoiceStatusEnum {
    UNPAID("Unpaid"),
    PARTIALLY_PAID("Partially paid"),
    PAID("Paid");

    private final String label;
    InvoiceStatusEnum(String label) { this.label = label; }

    @Override public String toString() { return label; }
}
