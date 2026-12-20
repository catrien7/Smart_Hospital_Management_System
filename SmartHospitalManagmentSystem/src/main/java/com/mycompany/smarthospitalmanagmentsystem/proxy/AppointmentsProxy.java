package com.mycompany.smarthospitalmanagmentsystem.proxy;

import com.mycompany.smarthospitalmanagmentsystem.domain.appointment.Appointment;
import com.mycompany.smarthospitalmanagmentsystem.service.AppointmentService;
import com.mycompany.smarthospitalmanagmentsystem.service.QueueService;
import com.mycompany.smarthospitalmanagmentsystem.domain.queue.Priority;
import com.mycompany.smarthospitalmanagmentsystem.domain.queue.QueueEntry;
import com.mycompany.smarthospitalmanagmentsystem.domain.appointment.AppointmentStatus;
import com.mycompany.smarthospitalmanagmentsystem.staff.User;
import com.mycompany.smarthospitalmanagmentsystem.util.Role;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class AppointmentsProxy {

    private final AppointmentService appointmentService;
    private final QueueService queueService;
    private final Session session;

    public AppointmentsProxy(
            AppointmentService appointmentService,
            QueueService queueService,
            Session session) {

        this.appointmentService =
                Objects.requireNonNull(appointmentService);

        this.queueService = Objects.requireNonNull(queueService);
        this.session = Objects.requireNonNull(session);
    }

    private boolean isAuthorized() {

        User user = session.getCurrentUser();

        if (user == null || !user.isActive()) {
            return false;
        }

        Role role = user.getRole();

        return role == Role.ADMINISTRATOR
                || role == Role.RECEPTIONIST
                || role == Role.DOCTOR;
    }

    private void checkAccess() {

        if (!isAuthorized()) {
            throw new SecurityException(
                    "You are not authorized to manage appointments."
            );
        }
    }

    public Appointment bookAppointment(
            String patientId,
            String doctorId,
            LocalDateTime dateTime,
            int durationMinutes) {

        checkAccess();

        return appointmentService.bookAppointment(
                patientId,
                doctorId,
                dateTime,
                durationMinutes
        );
    }

    public List<Appointment> getDoctorAppointments(
            String doctorId) {

        checkAccess();

        return appointmentService.getDoctorAppointments(doctorId);
    }

    public List<Appointment> getPatientAppointments(
            String patientId) {

        checkAccess();

        return appointmentService.getPatientAppointments(patientId);
    }

    public void rescheduleAppointment(
            String appointmentId,
            LocalDateTime newDateTime) {

        checkAccess();

        appointmentService.rescheduleAppointment(
                appointmentId,
                newDateTime
        );
    }

    public void cancelAppointment(String appointmentId) {

        checkAccess();

        appointmentService.cancelAppointment(appointmentId);
    }

    public QueueEntry checkIn(String appointmentId) {

        checkAccess();

        Appointment appointment =
                appointmentService.getAppointment(appointmentId);

        // If this is the first check-in, update the appointment first.
        // If a previous queue save failed, allow a retry without duplicating it.
        if (appointment.getStatus() == AppointmentStatus.BOOKED) {
            appointmentService.checkIn(appointmentId);
            appointment = appointmentService.getAppointment(appointmentId);
        } else if (appointment.getStatus() != AppointmentStatus.CHECKED_IN) {
            throw new IllegalStateException(
                    "Only booked appointments can be checked in. Current status: "
                    + appointment.getStatus()
            );
        }

        return queueService.addToQueueIfAbsent(appointment, Priority.NORMAL);
    }
}