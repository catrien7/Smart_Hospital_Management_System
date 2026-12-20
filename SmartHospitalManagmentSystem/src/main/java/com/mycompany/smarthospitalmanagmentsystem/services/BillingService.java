/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.services;

/**
 *
 * @author youssra67
 */
import com.mycompany.smarthospitalmanagmentsystem.billing.billingDomain.PaymentMethod;
import com.mycompany.smarthospitalmanagmentsystem.billing.billingDomain.InvoiceItem;
import com.mycompany.smarthospitalmanagmentsystem.billing.billingDomain.Payment;
import com.mycompany.smarthospitalmanagmentsystem.billing.billingDomain.Invoice;
import com.mycompany.smarthospitalmanagmentsystem.billing.billingDomain.InvoiceBuilder;
import com.mycompany.smarthospitalmanagmentsystem.billing.discount.PercentageDiscount;
import com.mycompany.smarthospitalmanagmentsystem.billing.discount.DiscountStrategy;
import com.mycompany.smarthospitalmanagmentsystem.billing.discount.FixedDiscount;
import com.mycompany.smarthospitalmanagmentsystem.billing.invoiceState.InvoiceStatusEnum;
import com.mycompany.smarthospitalmanagmentsystem.domain.people.patient.Patient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import com.mycompany.smarthospitalmanagmentsystem.repository.InvoiceRepository;
import com.mycompany.smarthospitalmanagmentsystem.repository.patientsRepositry;
import com.mycompany.smarthospitalmanagmentsystem.util.IdGenerator;
import com.mycompany.smarthospitalmanagmentsystem.util.Result;
import com.mycompany.smarthospitalmanagmentsystem.util.errors.InvoiceError;
import com.mycompany.smarthospitalmanagmentsystem.util.errors.PaymentError;

public class BillingService {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final InvoiceRepository invoices;
    private final patientsRepositry patients;
    private final IdGenerator ids;
    private final Clock clock;

    public BillingService(InvoiceRepository invoices, patientsRepositry patients,
            IdGenerator ids, Clock clock) {
        this.invoices = invoices;
        this.patients = patients;
        this.ids = ids;
        this.clock = clock;
    }

    // creating invoices
    public Result<Invoice> generateInvoice(String patientId, String consultationId,
            List<InvoiceItem> items, DiscountStrategy discount) {
        if (patientId == null || patientId.isBlank()) {
            return Result.fail(InvoiceError.PATIENT_REQUIRED);
        }
        if (patients.findById(patientId).isEmpty()) {
            return Result.fail(InvoiceError.PATIENT_NOT_FOUND);
        }
        InvoiceBuilder builder = new InvoiceBuilder(ids)
                .forPatient(patientId)
                .forConsultation(consultationId)
                .withDiscount(discount)
                .createdAt(LocalDateTime.now(clock));
        if (items != null) {
            items.forEach(builder::addItem);
        }

        Result<Invoice> built = builder.build();
        if (!built.isOk()) {
            return built;
        }

        invoices.save(built.getValue());
        return built;
    }

    public Result<DiscountStrategy> percentageDiscount(BigDecimal percent) {
        if (percent == null || percent.signum() < 0 || percent.compareTo(HUNDRED) > 0) {
            return Result.fail(InvoiceError.DISCOUNT_OUT_OF_RANGE);
        }
        return Result.ok(new PercentageDiscount(percent));
    }

    public Result<DiscountStrategy> fixedDiscount(BigDecimal amount) {
        if (amount == null || amount.signum() < 0) {
            return Result.fail(InvoiceError.DISCOUNT_OUT_OF_RANGE);
        }
        return Result.ok(new FixedDiscount(amount));
    }

    public Result<Invoice> addItem(String invoiceId, InvoiceItem item) {
        Optional<Invoice> found = invoices.findById(invoiceId);
        if (found.isEmpty()) {
            return Result.fail(InvoiceError.NOT_FOUND);
        }
        if (!found.get().canAcceptPayment()) {
            return Result.fail(InvoiceError.INVOICE_CLOSED);
        }

        Invoice copy = found.get().copy();
        copy.addItem(item);
        invoices.save(copy);
        return Result.ok(copy);
    }

    // payments
    public Result<Invoice> recordPayment(String invoiceId, BigDecimal amount, PaymentMethod method) {
        Optional<Invoice> found = invoices.findById(invoiceId);
        if (found.isEmpty()) {
            return Result.fail(InvoiceError.NOT_FOUND);
        }
        Invoice original = found.get();

        if (!original.canAcceptPayment()) {
            return Result.fail(PaymentError.INVOICE_ALREADY_PAID);
        }
        if (amount == null) {
            return Result.fail(PaymentError.AMOUNT_REQUIRED);
        }
        if (method == null) {
            return Result.fail(PaymentError.METHOD_REQUIRED);
        }

        BigDecimal rounded = amount.setScale(2, RoundingMode.HALF_UP);
        if (rounded.signum() <= 0) {
            return Result.fail(PaymentError.AMOUNT_NOT_POSITIVE);
        }
        if (rounded.compareTo(original.getRemainingBalance()) > 0) {
            return Result.fail(PaymentError.EXCEEDS_BALANCE);
        }

        Payment payment = new Payment(ids.next("PAY"), invoiceId, rounded, method,
                LocalDateTime.now(clock));

        Invoice copy = original.copy();
        copy.addPayment(payment);         // state transition happens inside the copy
        invoices.save(copy);              // if this throws, the original is untouched
        return Result.ok(copy);
    }

    // patients (used by the billing screen to pick who an invoice is for)
    public List<Patient> searchPatients(String text) {
        return patients.search(text);
    }

    public Optional<Patient> findPatient(String patientId) {
        return patients.findById(patientId);
    }

    public Optional<Invoice> findById(String id) {
        return invoices.findById(id);
    }

    public List<Invoice> getAllInvoices() {
        return invoices.findAll().stream()
                .sorted(Comparator.comparing(Invoice::getCreatedAt).reversed())
                .toList();
    }

    public List<Invoice> getInvoicesByPatient(String patientId) {
        return invoices.findByPatientId(patientId).stream()
                .sorted(Comparator.comparing(Invoice::getCreatedAt).reversed())
                .toList();
    }

    public List<Invoice> getUnpaidInvoices() {
        return invoices.findAll().stream()
                .filter(i -> i.getStatus() != InvoiceStatusEnum.PAID)
                .sorted(Comparator.comparing(Invoice::getCreatedAt))
                .toList();
    }

    public BigDecimal getTotalOutstanding() {
        return getUnpaidInvoices().stream()
                .map(Invoice::getRemainingBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Result<List<Payment>> getPaymentHistory(String invoiceId) {
        return invoices.findById(invoiceId)
                .map(i -> Result.ok(i.getPayments()))
                .orElseGet(() -> Result.fail(InvoiceError.NOT_FOUND));
    }
}