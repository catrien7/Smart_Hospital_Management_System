/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.billing.discount;

/**
 *
 * @author youssra67
 */

import java.io.Serializable;
import java.math.BigDecimal;

public interface DiscountStrategy extends Serializable {
    BigDecimal apply(BigDecimal subtotal);
}
