package com.mycompany.smarthospitalmanagmentsystem.service;

import com.mycompany.smarthospitalmanagmentsystem.domain.appointment.Appointment;
import com.mycompany.smarthospitalmanagmentsystem.domain.appointment.AppointmentStatus;

import com.mycompany.smarthospitalmanagmentsystem.repository.appointment.AppointmentRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final AvailabilityService availabilityService;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            AvailabilityService availabilityService) {

        this.appointmentRepository =
            Objects.requireNonNull(appointmentRepository);

        this.availabilityService =
            Objects.requireNonNull(availabilityService);
    }

    // Book a new appointment.
    public Appointment bookAppointment(
            String patientId,
            String doctorId,
            LocalDateTime dateTime,
            int durationMinutes) {

        Objects.requireNonNull(patientId);
        Objects.requireNonNull(doctorId);
        Objects.requireNonNull(dateTime);

        if (patientId.isBlank() || doctorId.isBlank()) {
            throw new IllegalArgumentException(
                "Patient ID and Doctor ID are required."
            );
        }

        if (durationMinutes <= 0) {
            throw new IllegalArgumentException(
                "Duration must be positive."
            );
        }

        if (!dateTime.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                "Appointment must be in the future."
            );
        }

        if (!availabilityService.isAvailable(
                doctorId,
                dateTime,
                durationMinutes,
                null)) {

            throw new IllegalStateException(
                "This appointment slot is not available."
            );
        }

        Appointment appointment = new Appointment(
            patientId,
            doctorId,
            dateTime,
            durationMinutes
        );

        appointmentRepository.save(appointment);

        return appointment;
    }

    // Reschedule an existing appointment.
    public void rescheduleAppointment(
            String appointmentId,
            LocalDateTime newDateTime) {

        Objects.requireNonNull(newDateTime);

        Appointment appointment = getAppointment(appointmentId);

        if (!newDateTime.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                "New appointment time must be in the future."
            );
        }

        if (!availabilityService.isAvailable(
                appointment.getDoctorId(),
                newDateTime,
                appointment.getDurationMinutes(),
                appointment.getId())) {

            throw new IllegalStateException(
                "New appointment slot is not available."
            );
        }

        appointment.reschedule(newDateTime);

        appointmentRepository.update(appointment);
    }

    // Cancel an appointment.
    public void cancelAppointment(String appointmentId) {

        Appointment appointment = getAppointment(appointmentId);

        appointment.cancel();

        appointmentRepository.update(appointment);
    }

    // Check in a patient.
    public void checkIn(String appointmentId) {

        Appointment appointment = getAppointment(appointmentId);

        appointment.checkIn();

        appointmentRepository.update(appointment);
    }

    // Start a consultation.
    public void startAppointment(String appointmentId) {

        Appointment appointment = getAppointment(appointmentId);

        appointment.start();

        appointmentRepository.update(appointment);
    }

    // Complete an appointment.
    public void completeAppointment(String appointmentId) {

        Appointment appointment = getAppointment(appointmentId);

        appointment.complete();

        appointmentRepository.update(appointment);
    }

    // Mark an appointment as no-show.
    public void markNoShow(String appointmentId) {

        Appointment appointment = getAppointment(appointmentId);

        appointment.markNoShow();

        appointmentRepository.update(appointment);
    }

    // Get appointment by ID.
    public Appointment getAppointment(String appointmentId) {

        return appointmentRepository.findById(appointmentId)
            .orElseThrow(() ->
                new IllegalArgumentException(
                    "Appointment not found: " + appointmentId
                )
            );
    }

    // Get all patient appointments.
    public List<Appointment> getPatientAppointments(
            String patientId) {

        return appointmentRepository.findByPatientId(patientId);
    }

    // Get all doctor appointments.
    public List<Appointment> getDoctorAppointments(
            String doctorId) {

        return appointmentRepository.findByDoctorId(doctorId);
    }
}
