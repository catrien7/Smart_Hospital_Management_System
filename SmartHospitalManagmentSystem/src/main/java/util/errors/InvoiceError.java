/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util.errors;

/**
 *
 * @author youssra67
 */

public enum InvoiceError implements ErrorCode {
    PATIENT_REQUIRED("A patient is required to create an invoice."),
    NO_ITEMS("An invoice needs at least one item."),
    TOTAL_NOT_POSITIVE("The invoice total must be greater than zero."),
    NOT_FOUND("Invoice not found."),
    DISCOUNT_OUT_OF_RANGE("Discount percentage must be between 0 and 100."),
    INVOICE_CLOSED("Items cannot be added to a fully paid invoice.");

    private final String message;
    InvoiceError(String message) { this.message = message; }

    @Override public String message() { return message; }
}