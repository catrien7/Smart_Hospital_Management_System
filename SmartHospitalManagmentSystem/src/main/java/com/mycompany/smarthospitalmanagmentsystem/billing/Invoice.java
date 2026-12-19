/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.billing;

/**
 *
 * @author youssra67
 */
import com.mycompany.smarthospitalmanagmentsystem.billing.InvoiceItem;
import com.mycompany.smarthospitalmanagmentsystem.billing.Payment;
import com.mycompany.smarthospitalmanagmentsystem.billing.discount.NoDiscount;
import com.mycompany.smarthospitalmanagmentsystem.billing.invoiceState.InvoiceState;
import com.mycompany.smarthospitalmanagmentsystem.billing.invoiceState.UnpaidState;
import com.mycompany.smarthospitalmanagmentsystem.billing.invoiceState.InvoiceStatusEnum;
import com.mycompany.smarthospitalmanagmentsystem.billing.discount.DiscountStrategy;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Invoice implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String id;                 // "INV-001"
    private final String patientId;
    private final String consultationId;
    private final LocalDateTime createdAt;
    private final List<InvoiceItem> items = new ArrayList<>();
    private final List<Payment> payments = new ArrayList<>();
    private final DiscountStrategy discount;
    private InvoiceState state = new UnpaidState();

    public Invoice(String id, String patientId, String consultationId,
            LocalDateTime createdAt, List<InvoiceItem> items, DiscountStrategy discount) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("an invoice needs at least one item");
        }
        this.id = Objects.requireNonNull(id);
        this.patientId = Objects.requireNonNull(patientId);
        this.consultationId = consultationId;
        this.createdAt = Objects.requireNonNull(createdAt);
        this.items.addAll(items);
        this.discount = discount == null ? new NoDiscount() : discount;
    }

    public Invoice copy() {
        Invoice c = new Invoice(id, patientId, consultationId, createdAt, items, discount);
        c.payments.addAll(payments);
        c.state = state;
        return c;
    }

    public BigDecimal getSubtotal() {
        BigDecimal sum = BigDecimal.ZERO;
        for (InvoiceItem item : items) {
            sum = sum.add(item.getTotal());
        }
        return money(sum);
    }

    public BigDecimal getDiscountAmount() {
        BigDecimal subtotal = getSubtotal();
        BigDecimal d = money(discount.apply(subtotal));
        if (d.signum() < 0) {
            d = BigDecimal.ZERO.setScale(2);
        }
        return d.min(subtotal);                     // never more than the subtotal
    }

    public BigDecimal getTotal() {
        return getSubtotal().subtract(getDiscountAmount());
    }

    public BigDecimal getPaidAmount() {
        BigDecimal sum = BigDecimal.ZERO;
        for (Payment p : payments) {
            sum = sum.add(p.getAmount());
        }
        return money(sum);
    }

    public BigDecimal getRemainingBalance() {
        return getTotal().subtract(getPaidAmount());
    }

    public boolean canAcceptPayment() {
        return state.canAcceptPayment();
    }

    public void addPayment(Payment payment) {
        if (!canAcceptPayment()) {
            throw new IllegalStateException("invoice " + id + " does not accept payments");
        }
        if (!payment.getInvoiceId().equals(id)) {
            throw new IllegalArgumentException("payment belongs to another invoice");
        }
        if (payment.getAmount().compareTo(getRemainingBalance()) > 0) {
            throw new IllegalArgumentException("payment exceeds remaining balance");
        }

        payments.add(payment);
        state = state.afterPayment(getRemainingBalance());
    }

    // For additional services Only allowed while the invoice is still open 
    public void addItem(InvoiceItem item) {
        if (!canAcceptPayment()) {
            throw new IllegalStateException("cannot add items to a paid invoice");
        }
        items.add(Objects.requireNonNull(item));
    }

    // Getters
    public String getId() {
        return id;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getConsultationId() {
        return consultationId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public InvoiceStatusEnum getStatus() {
        return state.status();
    }

    public List<InvoiceItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public List<Payment> getPayments() {
        return Collections.unmodifiableList(payments);
    }

    private static BigDecimal money(BigDecimal v) {
        return v.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Invoice i && id.equals(i.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
