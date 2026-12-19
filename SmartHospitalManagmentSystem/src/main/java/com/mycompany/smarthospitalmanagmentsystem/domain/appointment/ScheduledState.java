package com.mycompany.smarthospitalmanagmentsystem.domain.appointment;

//import com.mycompany.smarthospitalmanagmentsystem.domain.appointment.Appointment;
//import com.hospital.domain.appointment.model.AppointmentStatus;

/**
 * Represents an appointment that has been booked but
 * the patient has not checked in yet.
 *
 * Allowed operations:
 * - Check in the patient.
 * - Cancel the appointment.
 * - Mark the appointment as no-show.
 *
 * Disallowed operations:
 * - Start the consultation before check-in.
 * - Complete the appointment before it starts.
 */

public class ScheduledState extends AppointmentState {

    public ScheduledState(Appointment appointment) {
        super(appointment);
    }

    @Override
    public void checkIn() {
        appointment.transitionTo(AppointmentStatus.CHECKED_IN);
    }

    @Override
    public void start() {
        throw new IllegalStateException(
            "Patient must check in first."
        );
    }

    @Override
    public void complete() {
        throw new IllegalStateException(
            "Appointment has not started."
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
        return AppointmentStatus.BOOKED;
    }
}
