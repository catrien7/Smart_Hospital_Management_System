/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.billing.invoiceState;

import java.math.BigDecimal;

/**
 *
 * @author youssra67
 */
public class PaidState implements InvoiceState {

    @Override
    public boolean canAcceptPayment() {
        return false;
    }

    @Override
    public InvoiceState afterPayment(BigDecimal remaining) {
        return this;
    }

    @Override
    public InvoiceStatusEnum status() {
        return InvoiceStatusEnum.PAID;
    }
}
