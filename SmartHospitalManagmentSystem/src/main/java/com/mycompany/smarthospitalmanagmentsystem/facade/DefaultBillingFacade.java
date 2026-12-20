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
import com.mycompany.smarthospitalmanagmentsystem.billing.discount.*;
import com.mycompany.smarthospitalmanagmentsystem.billing.discount.DiscountStrategy;
import com.mycompany.smarthospitalmanagmentsystem.domain.people.patient.Patient;
import com.mycompany.smarthospitalmanagmentsystem.services.BillingService;
import com.mycompany.smarthospitalmanagmentsystem.util.Result;
import com.mycompany.smarthospitalmanagmentsystem.util.errors.InvoiceError;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public class DefaultBillingFacade implements BillingFacade {

    private final BillingService billing;

    public DefaultBillingFacade(BillingService billing) {
        this.billing = Objects.requireNonNull(billing);
    }

    @Override
    public Result<Invoice> generateInvoice(String patientId, String consultationId,
            List<InvoiceItem> items, DiscountStrategy discount) {
        return SafeCall.run(() -> billing.generateInvoice(patientId, consultationId, items, discount));
    }

    @Override
    public Result<DiscountStrategy> percentageDiscount(BigDecimal percent) {
        return SafeCall.run(() -> billing.percentageDiscount(percent));
    }

    @Override
    public Result<DiscountStrategy> fixedDiscount(BigDecimal amount) {
        return SafeCall.run(() -> billing.fixedDiscount(amount));
    }

    @Override
    public Result<List<Patient>> searchPatients(String text) {
        return SafeCall.run(() -> Result.ok(billing.searchPatients(text)));
    }

    @Override
    public Result<Patient> findPatient(String patientId) {
        return SafeCall.run(() -> billing.findPatient(patientId)
                .map(Result::ok)
                .orElseGet(() -> Result.fail(InvoiceError.PATIENT_NOT_FOUND)));
    }

    @Override
    public Result<Invoice> addItem(String invoiceId, InvoiceItem item) {
        return SafeCall.run(() -> billing.addItem(invoiceId, item));
    }

    @Override
    public Result<Invoice> recordPayment(String invoiceId, BigDecimal amount, PaymentMethod method) {
        return SafeCall.run(() -> billing.recordPayment(invoiceId, amount, method));
    }

    @Override
    public Result<Invoice> getInvoice(String invoiceId) {
        return SafeCall.run(() -> billing.findById(invoiceId)
                .map(Result::ok)
                .orElseGet(() -> Result.fail(InvoiceError.NOT_FOUND)));
    }

    @Override
    public Result<List<Invoice>> getAllInvoices() {
        return SafeCall.run(() -> Result.ok(billing.getAllInvoices()));
    }

    @Override
    public Result<List<Invoice>> getInvoicesByPatient(String patientId) {
        return SafeCall.run(() -> Result.ok(billing.getInvoicesByPatient(patientId)));
    }

    @Override
    public Result<List<Invoice>> getUnpaidInvoices() {
        return SafeCall.run(() -> Result.ok(billing.getUnpaidInvoices()));
    }

    @Override
    public Result<BigDecimal> getTotalOutstanding() {
        return SafeCall.run(() -> Result.ok(billing.getTotalOutstanding()));
    }

    @Override
    public Result<List<Payment>> getPaymentHistory(String invoiceId) {
        return SafeCall.run(() -> billing.getPaymentHistory(invoiceId));
    }
}