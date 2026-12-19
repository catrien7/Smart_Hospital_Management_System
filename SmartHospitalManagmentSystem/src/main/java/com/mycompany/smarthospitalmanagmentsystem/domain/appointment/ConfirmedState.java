package com.mycompany.smarthospitalmanagmentsystem.domain.appointment;

/**
 * Represents an appointment where the patient has
 * successfully checked in.
 *
 * Allowed operations:
 * - Start the consultation.
 * - Cancel the appointment.
 *
 * Disallowed operations:
 * - Check in again.
 * - Complete the appointment before it starts.
 * - Mark the patient as no-show after check-in.
 */

public class ConfirmedState extends AppointmentState {
    
    public ConfirmedState(Appointment appointment) {
        super(appointment);
    }

    @Override
    public void checkIn() {
        throw new IllegalStateException(
            "Patient is already checked in."
        );
    }

    @Override
    public void start() {
        appointment.transitionTo(AppointmentStatus.IN_PROGRESS);
    }

    @Override
    public void complete() {
        throw new IllegalStateException(
            "Consultation has not started."
        );
    }

    @Override
    public void cancel() {
        appointment.transitionTo(AppointmentStatus.CANCELLED);
    }

    @Override
    public void markNoShow() {
        appointment.transitionTo(AppointmentStatus.NO_SHOW);
    }

    @Override
    public AppointmentStatus getStatus() {
        return AppointmentStatus.CHECKED_IN;
    }
}
