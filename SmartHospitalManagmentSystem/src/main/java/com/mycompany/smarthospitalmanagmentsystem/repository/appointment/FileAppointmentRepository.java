package com.mycompany.smarthospitalmanagmentsystem.repository.appointment;

import com.mycompany.smarthospitalmanagmentsystem.domain.appointment.Appointment;

import java.io.*;
import java.time.LocalDate;
import java.util.*;

public class FileAppointmentRepository implements AppointmentRepository {

    private final String filePath;
    private Map<String, Appointment> appointments = new HashMap<>();

    public FileAppointmentRepository(String filePath) {
        this.filePath = Objects.requireNonNull(filePath, "File path cannot be null.");
        loadAll();
    }

    public FileAppointmentRepository() {
        this("appointments.dat");
    }

    @Override
    public void save(Appointment appointment) {
        Objects.requireNonNull(appointment);

        if (appointments.containsKey(appointment.getId())) {
            throw new IllegalArgumentException(
                "Appointment already exists."
            );
        }

        appointments.put(appointment.getId(), appointment);
        saveAll();
    }

    @Override
    public void update(Appointment appointment) {
        Objects.requireNonNull(appointment);

        if (!appointments.containsKey(appointment.getId())) {
            throw new IllegalArgumentException(
                "Appointment not found."
            );
        }

        appointments.put(appointment.getId(), appointment);
        saveAll();
    }

    @Override
    public Optional<Appointment> findById(String id) {
        return Optional.ofNullable(appointments.get(id));
    }

    @Override
    public List<Appointment> findAll() {
        return new ArrayList<>(appointments.values());
    }

    @Override
    public List<Appointment> findByPatientId(String patientId) {
        List<Appointment> result = new ArrayList<>();

        for (Appointment a : appointments.values()) {
            if (a.getPatientId().equals(patientId)) {
                result.add(a);
            }
        }

        return result;
    }

    @Override
    public List<Appointment> findByDoctorId(String doctorId) {
        List<Appointment> result = new ArrayList<>();

        for (Appointment a : appointments.values()) {
            if (a.getDoctorId().equals(doctorId)) {
                result.add(a);
            }
        }

        return result;
    }

    @Override
    public List<Appointment> findByDoctorIdAndDate(String doctorId, LocalDate date) {
        List<Appointment> result = new ArrayList<>();

        for (Appointment a : appointments.values()) {
            if (a.getDoctorId().equals(doctorId) && a.getDateTime().toLocalDate().equals(date)) {
                result.add(a);
            }
        }

        return result;
    }

    @Override
    public boolean existsById(String id) {
        return appointments.containsKey(id);
    }

    // ================= Serialization Methods =================

    private void loadAll() {
        File file = new File(filePath);

        if (!file.exists() || file.length() == 0) {
            appointments = new HashMap<>();
            return;
        }

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            appointments = (Map<String, Appointment>) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to load appointments from file: " + filePath, e);
        }
    }

    private void saveAll() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(filePath))) {
            out.writeObject(appointments);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save appointments to file: " + filePath, e);
        }
    }
}
