/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.mycompany.smarthospitalmanagmentsystem.billing.billingDomain;

/**
 *
 * @author youssra67
 */
public enum PaymentMethod {
    CASH("Cash"),
    CARD("Card"),
    BANK_TRANSFER("Bank transfer");

    private final String label;
    PaymentMethod(String label) { this.label = label; }

    @Override public String toString() { return label; }   // GUI dropdowns show the label
}
