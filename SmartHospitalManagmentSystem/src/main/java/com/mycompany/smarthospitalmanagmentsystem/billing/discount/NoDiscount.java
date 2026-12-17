/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.billing.discount;

import java.math.BigDecimal;
/**
 *
 * @author youssra67
 */
public class NoDiscount implements DiscountStrategy {

    @Override
    public BigDecimal apply(BigDecimal subtotal) {
        return BigDecimal.ZERO;
    }
}
