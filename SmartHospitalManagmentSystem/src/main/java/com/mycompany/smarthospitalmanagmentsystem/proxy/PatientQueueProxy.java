
package com.mycompany.smarthospitalmanagmentsystem.proxy;

import com.mycompany.smarthospitalmanagmentsystem.domain.queue.Priority;
import com.mycompany.smarthospitalmanagmentsystem.domain.queue.QueueEntry;

import java.util.List;
import java.util.Optional;
import java.util.Objects;

public class PatientQueueProxy {

    private final PatientQueueFacade facade;

    public PatientQueueProxy(PatientQueueFacade facade) {
        this.facade = Objects.requireNonNull(facade);
    }

    public QueueEntry addToQueue(
            String appointmentId,
            Priority priority) {

        return facade.addToQueue(appointmentId, priority);
    }

    public List<QueueEntry> getQueue(String doctorId) {
        return facade.getQueue(doctorId);
    }

    public Optional<QueueEntry> callNext(String doctorId) {
        return facade.callNext(doctorId);
    }

    public void startService(String token) {
        facade.startService(token);
    }

    public void completeService(String token) {
        facade.completeService(token);
    }

    public void markNoResponse(String token) {
        facade.markNoResponse(token);
    }

    public void cancelQueueEntry(String token) {
        facade.cancelQueueEntry(token);
    }
}
