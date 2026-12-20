
package com.mycompany.smarthospitalmanagmentsystem.facade;

import com.mycompany.smarthospitalmanagmentsystem.domain.appointment.Appointment;
import com.mycompany.smarthospitalmanagmentsystem.service.AppointmentService;
import com.mycompany.smarthospitalmanagmentsystem.service.AvailabilityService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;

public class AppointmentsFacade {

    private final AppointmentService appointmentService;
    private final AvailabilityService availabilityService;

    public AppointmentsFacade(
            AppointmentService appointmentService,
            AvailabilityService availabilityService) {

        this.appointmentService =
                Objects.requireNonNull(appointmentService);

        this.availabilityService =
                Objects.requireNonNull(availabilityService);
    }

    public Appointment bookAppointment(
            String patientId,
            String doctorId,
            LocalDateTime dateTime,
            int duration) {

        return appointmentService.bookAppointment(
                patientId, doctorId, dateTime, duration);
    }

    public void rescheduleAppointment(
            String appointmentId,
            LocalDateTime newDateTime) {

        appointmentService.rescheduleAppointment(
                appointmentId, newDateTime);
    }

    public void cancelAppointment(String appointmentId) {
        appointmentService.cancelAppointment(appointmentId);
    }

    public void checkIn(String appointmentId) {
        appointmentService.checkIn(appointmentId);
    }

    public List<Appointment> getDoctorAppointments(String doctorId) {
        return appointmentService.getDoctorAppointments(doctorId);
    }

    public List<Appointment> getPatientAppointments(String patientId) {
        return appointmentService.getPatientAppointments(patientId);
    }

    public List<LocalDateTime> getAvailableSlots(
            String doctorId,
            LocalDate date,
            LocalTime start,
            LocalTime end,
            int duration) {

        return availabilityService.getAvailableSlots(
                doctorId, date, start, end, duration);
    }
}
