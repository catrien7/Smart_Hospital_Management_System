package com.mycompany.smarthospitalmanagmentsystem.domain.appointment;

/**
 * Represents an appointment that has been cancelled.
 *
 * This is a terminal state.
 *
 * No further state transitions are allowed.
 * The appointment cannot be checked in, started,
 * completed, or cancelled again.
 */

public class CancelledState extends AppointmentState{
    
    public CancelledState(Appointment appointment) {
        super(appointment);
    }

    @Override
    public void checkIn() {
        throw new IllegalStateException(
            "Cannot check in a cancelled appointment."
        );
    }

    @Override
    public void start() {
        throw new IllegalStateException(
            "Cannot start a cancelled appointment."
        );
    }

    @Override
    public void complete() {
        throw new IllegalStateException(
            "Cannot complete a cancelled appointment."
        );
    }

    @Override
    public void cancel() {
        throw new IllegalStateException(
            "Appointment is already cancelled."
        );
    }

    @Override
    public void markNoShow() {
        throw new IllegalStateException(
            "Appointment is already cancelled."
        );
    }

    @Override
    public AppointmentStatus getStatus() {
        return AppointmentStatus.CANCELLED;
    }
}
