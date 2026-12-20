package com.mycompany.smarthospitalmanagmentsystem.domain.appointment;

public abstract class AppointmentState {
    protected Appointment appointment;

    abstract void checkIn();
    abstract void cancel();
    abstract void start();
    abstract void complete();
    abstract void markNoShow();

    AppointmentState (Appointment appointment){
        this.appointment= appointment;
    }

    protected AppointmentStatus getStatus(){
        return appointment.getStatus();
    }
}