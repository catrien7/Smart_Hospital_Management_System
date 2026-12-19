package com.mycompany.smarthospitalmanagmentsystem.repository.queue;

import com.mycompany.smarthospitalmanagmentsystem.domain.queue.QueueEntry;

import java.io.*;
import java.util.*;

public class FileQueueRepository implements QueueRepository {

    private final String filePath;
    private Map<String, QueueEntry> entries = new HashMap<>();

    public FileQueueRepository(String filePath) {
        this.filePath = Objects.requireNonNull(filePath, "File path cannot be null.");
        loadAll();
    }

    public FileQueueRepository() {
        this("queue_entries.dat");
    }

    @Override
    public void save(QueueEntry entry) {
        Objects.requireNonNull(entry);

        if (entries.containsKey(entry.getToken())) {
            throw new IllegalArgumentException(
                "Queue entry already exists."
            );
        }

        entries.put(entry.getToken(), entry);
        saveAll();
    }

    @Override
    public void update(QueueEntry entry) {
        Objects.requireNonNull(entry);

        if (!entries.containsKey(entry.getToken())) {
            throw new IllegalArgumentException(
                "Queue entry not found."
            );
        }

        entries.put(entry.getToken(), entry);
        saveAll();
    }

    @Override
    public Optional<QueueEntry> findByToken(String token) {
        return Optional.ofNullable(entries.get(token));
    }

    @Override
    public List<QueueEntry> findByDoctorId(String doctorId) {
        List<QueueEntry> result = new ArrayList<>();

        for (QueueEntry entry : entries.values()) {
            if (entry.getDoctorId().equals(doctorId)) {
                result.add(entry);
            }
        }

        return result;
    }

    @Override
    public Optional<QueueEntry> findByAppointmentId(String appointmentId) {
        return entries.values().stream()
            .filter(entry -> entry.getAppointmentId().equals(appointmentId))
            .findFirst();
    }

    // ================= Serialization Methods =================

    private void loadAll() {
        File file = new File(filePath);

        if (!file.exists() || file.length() == 0) {
            entries = new HashMap<>();
            return;
        }

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            entries = (Map<String, QueueEntry>) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to load queue entries from file: " + filePath, e);
        }
    }

    private void saveAll() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(filePath))) {
            out.writeObject(entries);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save queue entries to file: " + filePath, e);
        }
    }
}
