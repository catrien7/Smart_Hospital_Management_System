
package com.mycompany.smarthospitalmanagmentsystem.facade;

import com.mycompany.smarthospitalmanagmentsystem.domain.appointment.Appointment;
import com.mycompany.smarthospitalmanagmentsystem.domain.queue.Priority;
import com.mycompany.smarthospitalmanagmentsystem.domain.queue.QueueEntry;

import com.mycompany.smarthospitalmanagmentsystem.service.AppointmentService;
import com.mycompany.smarthospitalmanagmentsystem.service.QueueService;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class PatientQueueFacade {

    private final QueueService queueService;
    private final AppointmentService appointmentService;

    public PatientQueueFacade(
            QueueService queueService,
            AppointmentService appointmentService) {

        this.queueService = Objects.requireNonNull(queueService);
        this.appointmentService =
                Objects.requireNonNull(appointmentService);
    }

    public QueueEntry addToQueue(
            String appointmentId,
            Priority priority) {

        Appointment appointment =
                appointmentService.getAppointment(appointmentId);

        return queueService.addToQueue(appointment, priority);
    }

    public List<QueueEntry> getQueue(String doctorId) {
        return queueService.getQueue(doctorId);
    }

    public Optional<QueueEntry> callNext(String doctorId) {
        return queueService.callNext(doctorId);
    }

    public void startService(String token) {
        queueService.startService(token);
    }

    public void completeService(String token) {
        queueService.completeService(token);
    }

    public void markNoResponse(String token) {
        queueService.markNoResponse(token);
    }

    public void cancelQueueEntry(String token) {
        queueService.cancelQueueEntry(token);
    }
}
