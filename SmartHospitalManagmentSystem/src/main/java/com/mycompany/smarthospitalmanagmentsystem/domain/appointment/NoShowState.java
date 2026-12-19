package com.mycompany.smarthospitalmanagmentsystem.domain.appointment;

/**
 * Represents an appointment where the patient
 * failed to attend the scheduled appointment.
 *
 * This is a terminal state.
 *
 * No further state transitions are allowed.
 * The appointment cannot be checked in, started,
 * completed, or cancelled again.
 */

public class NoShowState extends AppointmentState {
    
    public NoShowState(Appointment appointment) {
        super(appointment);
    }

    @Override
    public void checkIn() {
        throw new IllegalStateException(
            "Appointment is marked as no-show."
        );
    }

    @Override
    public void start() {
        throw new IllegalStateException(
            "Cannot start a no-show appointment."
        );
    }

    @Override
    public void complete() {
        throw new IllegalStateException(
            "Cannot complete a no-show appointment."
        );
    }

    @Override
    public void cancel() {
        throw new IllegalStateException(
            "Appointment is already marked as no-show."
        );
    }

    @Override
    public void markNoShow() {
        throw new IllegalStateException(
            "Appointment is already marked as no-show."
        );
    }

    @Override
    public AppointmentStatus getStatus() {
        return AppointmentStatus.NO_SHOW;
    }
    
}
