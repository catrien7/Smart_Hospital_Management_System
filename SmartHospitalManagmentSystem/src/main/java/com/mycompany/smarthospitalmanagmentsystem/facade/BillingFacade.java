/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.facade;

/**
 *
 * @author youssra67
 */
import com.mycompany.smarthospitalmanagmentsystem.billing.billingDomain.Invoice;
import com.mycompany.smarthospitalmanagmentsystem.billing.billingDomain.InvoiceItem;
import com.mycompany.smarthospitalmanagmentsystem.billing.billingDomain.Payment;
import com.mycompany.smarthospitalmanagmentsystem.billing.billingDomain.PaymentMethod;
import com.mycompany.smarthospitalmanagmentsystem.billing.discount.DiscountStrategy;
import com.mycompany.smarthospitalmanagmentsystem.domain.people.Patient.Patient;
import com.mycompany.smarthospitalmanagmentsystem.util.Result;

import java.math.BigDecimal;
import java.util.List;

public interface BillingFacade {

    Result<Invoice> generateInvoice(String patientId, String consultationId,
            List<InvoiceItem> items, DiscountStrategy discount);

    Result<DiscountStrategy> percentageDiscount(BigDecimal percent);

    Result<DiscountStrategy> fixedDiscount(BigDecimal amount);

    /** Patients matching the text (name, phone or ID); blank text returns everyone. */
    Result<List<Patient>> searchPatients(String text);

    Result<Patient> findPatient(String patientId);

    Result<Invoice> addItem(String invoiceId, InvoiceItem item);

    Result<Invoice> recordPayment(String invoiceId, BigDecimal amount, PaymentMethod method);

    Result<Invoice> getInvoice(String invoiceId);

    Result<List<Invoice>> getAllInvoices();

    Result<List<Invoice>> getInvoicesByPatient(String patientId);

    Result<List<Invoice>> getUnpaidInvoices();

    Result<BigDecimal> getTotalOutstanding();

    Result<List<Payment>> getPaymentHistory(String invoiceId);
}