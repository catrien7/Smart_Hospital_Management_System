/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.billing.discount;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 *
 * @author youssra67
 */
public class FixedDiscount implements DiscountStrategy {

    private final BigDecimal amount;

    public FixedDiscount(BigDecimal amount) {
        if (amount == null) {
            throw new IllegalArgumentException("amount is required");
        }
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("amount must not be negative");
        }
        this.amount = amount.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal apply(BigDecimal subtotal) {
        return amount.min(subtotal);
    }
}
