package com.mycompany.smarthospitalmanagmentsystem.proxy;

import com.mycompany.smarthospitalmanagmentsystem.billing.billingDomain.Invoice;
import com.mycompany.smarthospitalmanagmentsystem.billing.billingDomain.InvoiceItem;
import com.mycompany.smarthospitalmanagmentsystem.billing.billingDomain.Payment;
import com.mycompany.smarthospitalmanagmentsystem.billing.billingDomain.PaymentMethod;
import com.mycompany.smarthospitalmanagmentsystem.billing.discount.DiscountStrategy;
import com.mycompany.smarthospitalmanagmentsystem.domain.people.patient.Patient;
import com.mycompany.smarthospitalmanagmentsystem.domain.people.patient.PatientBuilder;
import com.mycompany.smarthospitalmanagmentsystem.facade.BillingFacade;
import com.mycompany.smarthospitalmanagmentsystem.staff.User;
import com.mycompany.smarthospitalmanagmentsystem.util.Result;
import com.mycompany.smarthospitalmanagmentsystem.util.errors.AccessError;
import com.mycompany.smarthospitalmanagmentsystem.util.errors.ErrorCode;
import com.mycompany.smarthospitalmanagmentsystem.proxy.permission.*;
import com.mycompany.smarthospitalmanagmentsystem.util.Result;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/** Protection proxy: checks the current user's role, then forwards to the real facade. */
public class BillingFacadeProxy implements BillingFacade {

    private final BillingFacade real;
    private final Session session;

    public BillingFacadeProxy(BillingFacade real, Session session) {
        this.real = Objects.requireNonNull(real);
        this.session = Objects.requireNonNull(session);
    }

    /** Returns why the current user is refused, or null if the call may go ahead. */
    private ErrorCode denial(PermissionEnum permission) {
        User user = session.getCurrentUser();
        if (user == null) {
            return AccessError.NOT_LOGGED_IN;
        }
        if (!Permissions.isAllowed(user.getRole(), permission)) {
            return AccessError.ACCESS_DENIED;
        }
        return null;
    }

    @Override
    public Result<Invoice> generateInvoice(String patientId, String consultationId,
            List<InvoiceItem> items, DiscountStrategy discount) {
        ErrorCode denied = denial(PermissionEnum.INVOICE_CREATE);
        if (denied != null) {
            return Result.fail(denied);
        }
        return real.generateInvoice(patientId, consultationId, items, discount);
    }

    @Override
    public Result<DiscountStrategy> percentageDiscount(BigDecimal percent) {
        ErrorCode denied = denial(PermissionEnum.INVOICE_CREATE);
        if (denied != null) {
            return Result.fail(denied);
        }
        return real.percentageDiscount(percent);
    }

    @Override
    public Result<DiscountStrategy> fixedDiscount(BigDecimal amount) {
        ErrorCode denied = denial(PermissionEnum.INVOICE_CREATE);
        if (denied != null) {
            return Result.fail(denied);
        }
        return real.fixedDiscount(amount);
    }

    @Override
    public Result<List<Patient>> searchPatients(String text) {
        ErrorCode denied = denial(PermissionEnum.INVOICE_CREATE);
        if (denied != null) {
            return Result.fail(denied);
        }
        return real.searchPatients(text);
    }

    @Override
    public Result<Patient> findPatient(String patientId) {
        ErrorCode denied = denial(PermissionEnum.INVOICE_CREATE);
        if (denied != null) {
            return Result.fail(denied);
        }
        return real.findPatient(patientId);
    }

    @Override
    public Result<Invoice> addItem(String invoiceId, InvoiceItem item) {
        ErrorCode denied = denial(PermissionEnum.INVOICE_ADD_ITEM);
        if (denied != null) {
            return Result.fail(denied);
        }
        return real.addItem(invoiceId, item);
    }

    @Override
    public Result<Invoice> recordPayment(String invoiceId, BigDecimal amount, PaymentMethod method) {
        ErrorCode denied = denial(PermissionEnum.PAYMENT_RECORD);
        if (denied != null) {
            return Result.fail(denied);
        }
        return real.recordPayment(invoiceId, amount, method);
    }

    @Override
    public Result<Invoice> getInvoice(String invoiceId) {
        ErrorCode denied = denial(PermissionEnum.INVOICE_VIEW);
        if (denied != null) {
            return Result.fail(denied);
        }
        return real.getInvoice(invoiceId);
    }

    @Override
    public Result<List<Invoice>> getAllInvoices() {
        ErrorCode denied = denial(PermissionEnum.INVOICE_VIEW);
        if (denied != null) {
            return Result.fail(denied);
        }
        return real.getAllInvoices();
    }

    @Override
    public Result<List<Invoice>> getInvoicesByPatient(String patientId) {
        ErrorCode denied = denial(PermissionEnum.INVOICE_VIEW);
        if (denied != null) {
            return Result.fail(denied);
        }
        return real.getInvoicesByPatient(patientId);
    }

    @Override
    public Result<List<Invoice>> getUnpaidInvoices() {
        ErrorCode denied = denial(PermissionEnum.BILLING_SUMMARY);
        if (denied != null) {
            return Result.fail(denied);
        }
        return real.getUnpaidInvoices();
    }

    @Override
    public Result<BigDecimal> getTotalOutstanding() {
        ErrorCode denied = denial(PermissionEnum.BILLING_SUMMARY);
        if (denied != null) {
            return Result.fail(denied);
        }
        return real.getTotalOutstanding();
    }

    @Override
    public Result<List<Payment>> getPaymentHistory(String invoiceId) {
        ErrorCode denied = denial(PermissionEnum.INVOICE_VIEW);
        if (denied != null) {
            return Result.fail(denied);
        }
        return real.getPaymentHistory(invoiceId);
    }
}