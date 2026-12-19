/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.billing;

/**
 *
 * @author youssra67
 */
import com.mycompany.smarthospitalmanagmentsystem.billing.ItemType;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public final class InvoiceItem implements Serializable {
    @Serial private static final long serialVersionUID = 1L;

    private final String description;
    private final ItemType type;
    private final BigDecimal unitPrice;
    private final int quantity;

    public InvoiceItem(String description, ItemType type, BigDecimal unitPrice, int quantity) {
        if (description == null || description.isBlank())
            throw new IllegalArgumentException("description is required");
        if (unitPrice == null || unitPrice.signum() < 0)
            throw new IllegalArgumentException("unit price must not be negative");
        if (quantity <= 0)
            throw new IllegalArgumentException("quantity must be positive");
        this.description = description.trim();
        this.type = Objects.requireNonNull(type);
        this.unitPrice = unitPrice.setScale(2, RoundingMode.HALF_UP);
        this.quantity = quantity;
    }

    public String getDescription() { return description; }
    public ItemType getType()      { return type; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public int getQuantity()       { return quantity; }

    public BigDecimal getTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
