package com.mycompany.smarthospitalmanagmentsystem.repository.queue;

import com.mycompany.smarthospitalmanagmentsystem.domain.queue.QueueEntry;

import java.util.List;
import java.util.Optional;

public interface QueueRepository {

    void save(QueueEntry entry);

    void update(QueueEntry entry);

    Optional<QueueEntry> findByToken(String token);

    List<QueueEntry> findByDoctorId(String doctorId);

    Optional<QueueEntry> findByAppointmentId(
        String appointmentId
    );
}
