package com.mycompany.smarthospitalmanagmentsystem.domain.appointment;

/**
 * Represents an appointment where the consultation
 * is currently in progress.
 *
 * Allowed operations:
 * - Complete the consultation.
 *
 * Disallowed operations:
 * - Check in again.
 * - Start the consultation again.
 * - Cancel the appointment.
 * - Mark the patient as no-show.
 */

public class InProgressState extends AppointmentState{

    public InProgressState(Appointment appointment) {
        super(appointment);
    }

    @Override
    public void checkIn() {
        throw new IllegalStateException(
            "Appointment is already in progress."
        );
    }

    @Override
    public void start() {
        throw new IllegalStateException(
            "Appointment has already started."
        );
    }

    @Override
    public void complete() {
        appointment.transitionTo(AppointmentStatus.COMPLETED);
    }

    @Override
    public void cancel() {
        throw new IllegalStateException(
            "Cannot cancel an appointment in progress."
        );
    }

    @Override
    public void markNoShow() {
        throw new IllegalStateException(
            "Patient is already being examined."
        );
    }

    @Override
    public AppointmentStatus getStatus() {
        return AppointmentStatus.IN_PROGRESS;
    }
}
