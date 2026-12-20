/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.billing.invoiceState;

import java.math.BigDecimal;
import java.io.Serializable;
/**
 *
 * @author youssra67
 */
public interface InvoiceState extends Serializable{

    boolean canAcceptPayment();

    InvoiceState afterPayment(BigDecimal remainingBalance);   // which state comes next

    InvoiceStatusEnum status();                                   // enum for the GUI
}
