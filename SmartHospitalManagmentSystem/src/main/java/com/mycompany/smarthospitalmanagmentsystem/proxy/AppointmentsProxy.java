
package com.mycompany.smarthospitalmanagmentsystem.proxy;

import com.mycompany.smarthospitalmanagmentsystem.domain.appointment.Appointment;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;

public class AppointmentsProxy {

    private final AppointmentsFacade facade;

    public AppointmentsProxy(AppointmentsFacade facade) {
        this.facade = Objects.requireNonNull(facade);
    }

    public Appointment bookAppointment(
            String patientId,
            String doctorId,
            LocalDateTime dateTime,
            int duration) {

        return facade.bookAppointment(
                patientId, doctorId, dateTime, duration);
    }

    public void rescheduleAppointment(
            String appointmentId,
            LocalDateTime dateTime) {

        facade.rescheduleAppointment(appointmentId, dateTime);
    }

    public void cancelAppointment(String appointmentId) {
        facade.cancelAppointment(appointmentId);
    }

    public void checkIn(String appointmentId) {
        facade.checkIn(appointmentId);
    }

    public List<Appointment> getDoctorAppointments(String doctorId) {
        return facade.getDoctorAppointments(doctorId);
    }

    public List<Appointment> getPatientAppointments(String patientId) {
        return facade.getPatientAppointments(patientId);
    }

    public List<LocalDateTime> getAvailableSlots(
            String doctorId,
            LocalDate date,
            LocalTime start,
            LocalTime end,
            int duration) {

        return facade.getAvailableSlots(
                doctorId, date, start, end, duration);
    }
}
