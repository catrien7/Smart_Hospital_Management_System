package com.mycompany.smarthospitalmanagmentsystem.domain.appointment;

import java.util.Objects;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serializable;
//import java.time.LocalDate;
import java.time.LocalDateTime;

public class Appointment implements Serializable{

    private static final long serialVersionUID = 1L;

    private static int noOfApp;
    private final String id;
    private final String patientId;
    private final  String doctorId;
    private LocalDateTime dateTime;
    private int durationMinutes; 
    private AppointmentStatus status;
    private transient AppointmentState state;

    // Constructor
    public Appointment(String patientId, String doctorId, LocalDateTime dateTime, int duration) {
        id = newId();
        this.status = AppointmentStatus.BOOKED;
        this.state = status.createState(this);

        this.patientId = Objects.requireNonNull(patientId);
        this.doctorId = Objects.requireNonNull(doctorId);


        if (duration <= 0) {
            throw new IllegalArgumentException(
                "Duration must be positive."
            );
        }

        this.dateTime = Objects.requireNonNull(dateTime);
        this.durationMinutes = durationMinutes;

        this.status = AppointmentStatus.BOOKED;
        this.state = status.createState(this);
  
    }
    
    public void checkIn() {
        state.checkIn();
    }

    public void cancel() {
        state.cancel();
    }

    public void start() {
        state.start();
    }

    public void complete() {
        state.complete();
    }

    public void markNoShow() {
        state.markNoShow();
    }

    public void transitionTo(AppointmentStatus newStatus) {
        this.status = Objects.requireNonNull(newStatus);
        this.state = newStatus.createState(this);
    }

    public void reschedule(LocalDateTime newDateTime) {

        if (status != AppointmentStatus.BOOKED) {
            throw new IllegalStateException(
                "Only booked appointments can be rescheduled."
            );
        }

        this.dateTime = Objects.requireNonNull(newDateTime);
    }

    private String newId() {
        return String.format("APT-%03d", noOfApp++); //ex. APT-003
    }

    // Setters ===================================
    public void setStatus(AppointmentStatus status) {
        this.status = status;
    }

    public void setState(AppointmentState state) {
        this.state = state;
    }

    public void setDurationMinutes(int duration) {
        if (duration <= 0) {
            throw new IllegalArgumentException(
                "Duration must be positive."
            );
        }
        this.durationMinutes = duration;
    }

    public static void setNoOfApp(int noOfApp) {
        Appointment.noOfApp = noOfApp;
    }

    private void readObject(ObjectInputStream in)
        throws IOException, ClassNotFoundException {

            in.defaultReadObject();
            state = status.createState(this);
    }

    //Getters ==================================
    public String getId() { return id; }
    public String getPatientId() { return patientId; }
    public String getDoctorId() { return doctorId; }
    public LocalDateTime getDateTime() { return dateTime; }
    public int getDuration() { return durationMinutes; }

    public AppointmentStatus getStatus() {
        return this.status;
    }

    public AppointmentState getState() {
        return state;
    }
    
    public int getDurationMinutes() {
        return durationMinutes;
    }

    public static int getNoOfApp() {
        return noOfApp;
    }



}

