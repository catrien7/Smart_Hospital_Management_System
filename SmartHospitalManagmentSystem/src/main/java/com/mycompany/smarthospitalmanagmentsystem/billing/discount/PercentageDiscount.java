/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.billing.discount;

import java.math.BigDecimal;
import java.io.Serial;
import java.math.RoundingMode;

/**
 *
 * @author youssra67
 */
public final class PercentageDiscount implements DiscountStrategy {

    @Serial
    private static final long serialVersionUID = 1L;

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final BigDecimal percent;

    public PercentageDiscount(BigDecimal percent) {
        if (percent == null) {
            throw new IllegalArgumentException("percent is required");
        }
        if (percent.signum() < 0 || percent.compareTo(HUNDRED) > 0) {
            throw new IllegalArgumentException("percent must be between 0 and 100");
        }
        this.percent = percent;
    }

    @Override
    public BigDecimal apply(BigDecimal subtotal) {
        return subtotal.multiply(percent)
                .divide(HUNDRED, 2, RoundingMode.HALF_UP);
    }

    public BigDecimal getPercent() {
        return percent;
    }
}
