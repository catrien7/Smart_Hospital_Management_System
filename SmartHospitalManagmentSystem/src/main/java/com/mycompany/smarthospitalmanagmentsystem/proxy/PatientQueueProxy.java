package com.mycompany.smarthospitalmanagmentsystem.proxy;

import com.mycompany.smarthospitalmanagmentsystem.domain.appointment.Appointment;
import com.mycompany.smarthospitalmanagmentsystem.domain.queue.Priority;
import com.mycompany.smarthospitalmanagmentsystem.domain.queue.QueueEntry;
import com.mycompany.smarthospitalmanagmentsystem.domain.clinical.Consultation;
import com.mycompany.smarthospitalmanagmentsystem.service.AppointmentService;
import com.mycompany.smarthospitalmanagmentsystem.service.QueueService;
import com.mycompany.smarthospitalmanagmentsystem.staff.User;
import com.mycompany.smarthospitalmanagmentsystem.util.Role;

import java.util.List;
import java.util.Optional;
import java.util.Objects;

public class PatientQueueProxy {

    private final QueueService queueService;
    private final AppointmentService appointmentService;
    private final Session session;

    public PatientQueueProxy(
            QueueService queueService,
            AppointmentService appointmentService,
            Session session) {

        this.queueService = Objects.requireNonNull(queueService);

        this.appointmentService =
                Objects.requireNonNull(appointmentService);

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
                    "You are not authorized to manage the patient queue."
            );
        }
    }

    public QueueEntry addToQueue(
            String appointmentId,
            Priority priority) {

        checkAccess();

        Appointment appointment =
                appointmentService.getAppointment(appointmentId);

        return queueService.addToQueue(appointment, priority);
    }

    public List<QueueEntry> getQueue(String doctorId) {

        checkAccess();

        return queueService.getQueue(doctorId);
    }

    public Optional<QueueEntry> callNext(String doctorId) {

        checkAccess();

        return queueService.callNext(doctorId);
    }

    public Consultation startService(String token, String chiefComplaint) {

        checkAccess();

        return queueService.startService(token, chiefComplaint);
    }

    public void completeService(String token) {

        checkAccess();

        queueService.completeService(token);
    }

    public void markNoResponse(String token) {

        checkAccess();

        queueService.markNoResponse(token);
    }

    public void cancelQueueEntry(String token) {

        checkAccess();

        queueService.cancelQueueEntry(token);
    }
}