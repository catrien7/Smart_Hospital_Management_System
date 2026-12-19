/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.billing;

/**
 *
 * @author youssra67
 */
import com.mycompany.smarthospitalmanagmentsystem.billing.PaymentMethod;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Objects;

public final class Payment implements Serializable {
    @Serial private static final long serialVersionUID = 1L;

    private final String id;            // "PAY-001"
    private final String invoiceId;
    private final BigDecimal amount;
    private final PaymentMethod method;
    private final LocalDateTime paidAt;

    public Payment(String id, String invoiceId, BigDecimal amount,
                   PaymentMethod method, LocalDateTime paidAt) {
        if (amount == null || amount.signum() <= 0)
            throw new IllegalArgumentException("payment amount must be positive");
        this.id = Objects.requireNonNull(id);
        this.invoiceId = Objects.requireNonNull(invoiceId);
        this.amount = amount.setScale(2, RoundingMode.HALF_UP);
        this.method = Objects.requireNonNull(method);
        this.paidAt = Objects.requireNonNull(paidAt);
    }

    public String getId()            { return id; }
    public String getInvoiceId()     { return invoiceId; }
    public BigDecimal getAmount()    { return amount; }
    public PaymentMethod getMethod() { return method; }
    public LocalDateTime getPaidAt() { return paidAt; }
}
