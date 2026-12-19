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
import com.mycompany.smarthospitalmanagmentsystem.billing.discount.DiscountStrategy;
import com.mycompany.smarthospitalmanagmentsystem.billing.discount.NoDiscount;
import com.mycompany.smarthospitalmanagmentsystem.util.IdGenerator;
import com.mycompany.smarthospitalmanagmentsystem.util.Result;
import com.mycompany.smarthospitalmanagmentsystem.util.errors.InvoiceError;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


public class InvoiceBuilder {
    private final IdGenerator ids;

    private String patientId;
    private String consultationId;                        
    private LocalDateTime createdAt;                      
    private DiscountStrategy discount = new NoDiscount(); 
    private final List<InvoiceItem> items = new ArrayList<>();

    public InvoiceBuilder(IdGenerator ids) {
        this.ids = Objects.requireNonNull(ids);
    }

    public InvoiceBuilder forPatient(String patientId) {
        this.patientId = patientId;
        return this;
    }

    public InvoiceBuilder forConsultation(String consultationId) {
        this.consultationId = consultationId;
        return this;
    }

    public InvoiceBuilder addItem(InvoiceItem item) {
        items.add(Objects.requireNonNull(item)); 
        return this;
    }

    public InvoiceBuilder withDiscount(DiscountStrategy discount) {
        this.discount = discount == null ? new NoDiscount() : discount;
        return this;
    }

    public InvoiceBuilder createdAt(LocalDateTime createdAt) { 
        this.createdAt = createdAt;
        return this;
    }

    public Result<Invoice> build() {
        if (patientId == null || patientId.isBlank())
            return Result.fail(InvoiceError.PATIENT_REQUIRED);
        if (items.isEmpty())
            return Result.fail(InvoiceError.NO_ITEMS);

        Invoice invoice = new Invoice(
                ids.next("INV"),
                patientId.trim(),
                consultationId,
                createdAt != null ? createdAt : LocalDateTime.now(),
                items,                         
                discount);

        if (invoice.getTotal().signum() <= 0)  
            return Result.fail(InvoiceError.TOTAL_NOT_POSITIVE);

        return Result.ok(invoice);
    }
}
