package com.mycompany.smarthospitalmanagmentsystem.domain.appointment;

/**
 * Represents an appointment that has been successfully completed.
 *
 * This is a terminal state.
 *
 * No further state transitions are allowed.
 * All appointment modification operations are rejected.
 */

public class CompletedState extends AppointmentState{

    public CompletedState(Appointment appointment) {
        super(appointment);
    }

    @Override
    public void checkIn() {
        throw new IllegalStateException(
            "Appointment is already completed."
        );
    }

    @Override
    public void start() {
        throw new IllegalStateException(
            "Appointment is already completed."
        );
    }

    @Override
    public void complete() {
        throw new IllegalStateException(
            "Appointment is already completed."
        );
    }

    @Override
    public void cancel() {
        throw new IllegalStateException(
            "Cannot cancel a completed appointment."
        );
    }

    @Override
    public void markNoShow() {
        throw new IllegalStateException(
            "Appointment is already completed."
        );
    }

    @Override
    public AppointmentStatus getStatus() {
        return AppointmentStatus.COMPLETED;
    }
    
}
