package com.mycompany.smarthospitalmanagmentsystem.service;

import com.mycompany.smarthospitalmanagmentsystem.domain.appointment.Appointment;
import com.mycompany.smarthospitalmanagmentsystem.domain.appointment.AppointmentStatus;

import com.mycompany.smarthospitalmanagmentsystem.domain.queue.QueueEntry;
import com.mycompany.smarthospitalmanagmentsystem.domain.queue.QueueStatus;
import com.mycompany.smarthospitalmanagmentsystem.domain.queue.Priority;

import com.mycompany.smarthospitalmanagmentsystem.repository.queue.QueueRepository;
import com.mycompany.smarthospitalmanagmentsystem.staff.strategy.queue.QueueStrategy;

import java.util.List;
import java.util.Queue;
import java.util.ArrayList;
import java.util.Optional;
import java.util.Objects;

public class QueueService {

    private final QueueRepository queueRepository;
    private final TokenGenerator tokenGenerator;
    private QueueStrategy queueStrategy;

    private final AppointmentService appointmentService;

    public QueueService(QueueRepository queueRepository, TokenGenerator tokenGenerator, QueueStrategy queueStrategy, AppointmentService appointmentService) {

        this.queueRepository = Objects.requireNonNull(queueRepository);

        this.tokenGenerator = Objects.requireNonNull(tokenGenerator);

        this.queueStrategy = Objects.requireNonNull(queueStrategy);

        this.appointmentService= Objects.requireNonNull(appointmentService);
    }

    // Add a checked-in patient to the queue.
    public QueueEntry addToQueue(Appointment appointment, Priority priority) {

        Objects.requireNonNull(appointment);
        Objects.requireNonNull(priority);

        if (appointment.getStatus() != AppointmentStatus.CHECKED_IN) {

            throw new IllegalStateException(
                "Patient must check in before joining the queue."
            );
        }

        if (queueRepository.findByAppointmentId(appointment.getId()).isPresent()) {
            throw new IllegalStateException(
                "Appointment already exists in the queue."
            );
        }

        QueueEntry entry = new QueueEntry(
            tokenGenerator.generateToken(),
            appointment.getPatientId(),
            appointment.getId(),
            appointment.getDoctorId(),
            priority
        );

        queueRepository.save(entry);

        return entry;
    }

    // Build a queue using the currently selected strategy.
    private Queue<QueueEntry> buildQueue(String doctorId) {

        List<QueueEntry> entries =
            queueRepository.findByDoctorId(doctorId);

        return queueStrategy.createQueue(entries);
    }

    // Call the next patient.
    public Optional<QueueEntry> callNext(String doctorId) {

        List<QueueEntry> entries =
            queueRepository.findByDoctorId(doctorId);

        boolean doctorBusy = entries.stream()
            .anyMatch(entry ->
                entry.getStatus() == QueueStatus.CALLED ||
                entry.getStatus() == QueueStatus.IN_SERVICE
            );

        if (doctorBusy) {
            throw new IllegalStateException(
                "Doctor must finish the current patient first."
            );
        }

        Queue<QueueEntry> queue = buildQueue(doctorId);

        QueueEntry nextPatient = queue.poll();

        if (nextPatient == null) {
            return Optional.empty();
        }

        nextPatient.call();

        queueRepository.update(nextPatient);

        return Optional.of(nextPatient);
    }

    // Start the consultation.
    public void startService(String token) {

        QueueEntry entry = getEntry(token);

        appointmentService.startAppointment(entry.getAppointmentId());

        entry.startService();

        queueRepository.update(entry);
    }

    // Complete the consultation.
    public void completeService(String token) {

        QueueEntry entry = getEntry(token);

        appointmentService.completeAppointment(entry.getAppointmentId());

        entry.complete();

        queueRepository.update(entry);
    }

    // Skip a patient who does not respond.
    public void markNoResponse(String token) {

        QueueEntry entry = getEntry(token);

        entry.markSkipped();

        queueRepository.update(entry);
    }

    // Cancel a queue entry.
    public void cancelQueueEntry(String token) {

        QueueEntry entry = getEntry(token);

        entry.cancel();

        queueRepository.update(entry);
    }

    // Return patients in the selected strategy order.
    public List<QueueEntry> getQueue(String doctorId) {

        Queue<QueueEntry> queue = buildQueue(doctorId);

        List<QueueEntry> orderedEntries =
            new ArrayList<>();

        while (!queue.isEmpty()) {
            orderedEntries.add(queue.poll());
        }

        return orderedEntries;
    }

    // Change the queue ordering strategy.
    public void setQueueStrategy(QueueStrategy strategy) {

        this.queueStrategy =
            Objects.requireNonNull(strategy);
    }

    private QueueEntry getEntry(String token) {

        return queueRepository.findByToken(token)
            .orElseThrow(() ->
                new IllegalArgumentException(
                    "Queue entry not found: " + token
                )
            );
    }
}

