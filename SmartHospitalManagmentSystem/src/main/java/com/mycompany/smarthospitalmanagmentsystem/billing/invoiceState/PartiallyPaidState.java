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
public class PartiallyPaidState implements InvoiceState {

    @Override
    public boolean canAcceptPayment() {
        return true;
    }

    @Override
    public InvoiceState afterPayment(BigDecimal remaining) {
        return remaining.signum() == 0 ? new PaidState() : new PartiallyPaidState();
    }

    @Override
    public InvoiceStatusEnum status() {
        return InvoiceStatusEnum.PARTIALLY_PAID;
    }
}
