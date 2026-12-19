package com.mycompany.smarthospitalmanagmentsystem.domain.queue;

import com.mycompany.smarthospitalmanagmentsystem.validation.Validator;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

public class QueueEntry implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String token;
    private final String patientId;
    private final String appointmentId;
    private final String doctorId;

    private final Priority priority;
    private final LocalDateTime arrivalTime;

    private QueueStatus status;

    private LocalDateTime calledTime;
    private LocalDateTime serviceStartTime;
    private LocalDateTime completionTime;

    public QueueEntry(String token, String patientId, String appointmentId, String doctorId, Priority priority) {

        this.token = Validator.requiredText(token, "Token");
        this.patientId = Validator.requiredText(patientId, "Patient ID");
        this.appointmentId = Validator.requiredText(appointmentId, "Appointment ID");
        this.doctorId = Validator.requiredText(doctorId, "Doctor ID");
        this.priority = Objects.requireNonNull(priority);

        this.arrivalTime = LocalDateTime.now();
        this.status = QueueStatus.WAITING;
    }

    public void call() {

        if (status != QueueStatus.WAITING) {
            throw new IllegalStateException(
                "Only waiting patients can be called."
            );
        }

        status = QueueStatus.CALLED;
        calledTime = LocalDateTime.now();
    }

    public void startService() {

        if (status != QueueStatus.CALLED) {
            throw new IllegalStateException(
                "Patient must be called before starting service."
            );
        }

        status = QueueStatus.IN_SERVICE;
        serviceStartTime = LocalDateTime.now();
    }

    public void complete() {

        if (status != QueueStatus.IN_SERVICE) {
            throw new IllegalStateException(
                "Patient must be in service before completion."
            );
        }

        status = QueueStatus.COMPLETED;
        completionTime = LocalDateTime.now();
    }

    public void markSkipped() {

        if (status != QueueStatus.CALLED) {
            throw new IllegalStateException(
                "Only called patients can be marked as skipped."
            );
        }

        status = QueueStatus.SKIPPED;
    }

    public void cancel() {

        if (status != QueueStatus.WAITING
                && status != QueueStatus.CALLED) {

            throw new IllegalStateException(
                "Cannot cancel this queue entry."
            );
        }

        status = QueueStatus.CANCELLED;
    }

    public String getToken() {
        return token;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getAppointmentId() {
        return appointmentId;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public Priority getPriority() {
        return priority;
    }

    public QueueStatus getStatus() {
        return status;
    }

    public LocalDateTime getArrivalTime() {
        return arrivalTime;
    }

    public LocalDateTime getCalledTime() {
        return calledTime;
    }

    public LocalDateTime getServiceStartTime() {
        return serviceStartTime;
    }

    public LocalDateTime getCompletionTime() {
        return completionTime;
    }

    public long getWaitingTimeMinutes() {

        LocalDateTime endTime =
            (serviceStartTime != null)
                ? serviceStartTime
                : LocalDateTime.now();

        return java.time.Duration.between(
            arrivalTime,
            endTime
        ).toMinutes();
    }
}
