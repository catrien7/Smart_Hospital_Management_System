package com.mycompany.smarthospitalmanagmentsystem.domain.pharmacy;
import com.mycompany.smarthospitalmanagmentsystem.validation.Validator;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class Prescription implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String prescriptionId;
    private final String consultationId;
    private final LocalDateTime createdAt;
    private final List<PrescriptionItem> items;
    private final PrescriptionStatus status;
    private final String rejectionReason;

    public Prescription(
            String prescriptionId,
            String consultationId,
            LocalDateTime createdAt,
            List<PrescriptionItem> items,
            PrescriptionStatus status,
            String rejectionReason) {

        this.prescriptionId = Validator.requiredText(
                prescriptionId, "Prescription ID");

        this.consultationId = Validator.requiredText(
                consultationId, "Consultation ID");

        this.createdAt = Objects.requireNonNull(
                createdAt, "Creation date cannot be null");

        Objects.requireNonNull(
                items, "Prescription items cannot be null");

        if (items.isEmpty()) {
            throw new IllegalArgumentException(
                    "A prescription must contain at least one item.");
        }

        this.items = List.copyOf(items);

        this.status = Objects.requireNonNull(
                status, "Prescription status cannot be null");

        this.rejectionReason = rejectionReason == null
                ? ""
                : rejectionReason.trim();

        
        if (status == PrescriptionStatus.REJECTED
                && this.rejectionReason.isBlank()) {

            throw new IllegalArgumentException(
                    "A rejection reason is required.");
        }

        if (status != PrescriptionStatus.REJECTED
                && !this.rejectionReason.isBlank()) {

            throw new IllegalArgumentException(
                    "A rejection reason can only be provided for rejected prescriptions.");
        }

        
        validateStatusConsistency();
    }

    private void validateStatusConsistency() {

        if (status == PrescriptionStatus.REJECTED) {
            return;
        }

        boolean allDispensed = items.stream()
                .allMatch(PrescriptionItem::isFullyDispensed);

        boolean noneDispensed = items.stream()
                .allMatch(item -> item.getQuantityDispensed() == 0);

        if (status == PrescriptionStatus.FULFILLED && !allDispensed) {
            throw new IllegalArgumentException(
                    "All items must be dispensed for a fulfilled prescription.");
        }

        if (status == PrescriptionStatus.PENDING && !noneDispensed) {
            throw new IllegalArgumentException(
                    "A pending prescription cannot have dispensed items.");
        }

        if (status == PrescriptionStatus.PARTIALLY_FULFILLED
                && (allDispensed || noneDispensed)) {

            throw new IllegalArgumentException(
                    "A partially fulfilled prescription must have some remaining quantities.");
        }
    }

    public String getPrescriptionId() {
        return prescriptionId;
    }

    public String getConsultationId() {
        return consultationId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<PrescriptionItem> getItems() {
        return items;
    }

    public PrescriptionStatus getStatus() {
        return status;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public boolean isRejected() {
        return status == PrescriptionStatus.REJECTED;
    }

    public boolean isFulfilled() {
        return status == PrescriptionStatus.FULFILLED;
    }

    public Prescription withUpdatedItemsAndStatus(
            List<PrescriptionItem> updatedItems,
            PrescriptionStatus newStatus) {

        return new Prescription(
                prescriptionId,
                consultationId,
                createdAt,
                updatedItems,
                newStatus,
                ""
        );
    }

    public Prescription reject(String reason) {

        return new Prescription(
                prescriptionId,
                consultationId,
                createdAt,
                items,
                PrescriptionStatus.REJECTED,
                reason
        );
    }
}
