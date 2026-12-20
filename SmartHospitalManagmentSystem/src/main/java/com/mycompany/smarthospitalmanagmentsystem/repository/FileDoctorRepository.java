
package com.mycompany.smarthospitalmanagmentsystem.repository;

import com.mycompany.smarthospitalmanagmentsystem.staff.Doctor;

import java.io.*;
import java.util.*;

public class FileDoctorRepository implements DoctorRepository {

    private final String filePath;

    private Map<String, Doctor> doctors = new HashMap<>();

    public FileDoctorRepository(String filePath) {
        this.filePath = Objects.requireNonNull(filePath);
        loadAll();
    }

    public FileDoctorRepository() {
        this("doctors.dat");
    }

    @Override
    public void save(Doctor doctor) {
        Objects.requireNonNull(doctor);

        if (doctors.containsKey(doctor.getId())) {
            throw new IllegalArgumentException("Doctor already exists.");
        }

        doctors.put(doctor.getId(), doctor);
        saveAll();
    }

    @Override
    public void update(Doctor doctor) {
        Objects.requireNonNull(doctor);

        if (!doctors.containsKey(doctor.getId())) {
            throw new IllegalArgumentException("Doctor not found.");
        }

        doctors.put(doctor.getId(), doctor);
        saveAll();
    }

    @Override
    public Optional<Doctor> findById(String doctorId) {
        return Optional.ofNullable(doctors.get(doctorId));
    }

    @Override
    public List<Doctor> findAll() {
        return new ArrayList<>(doctors.values());
    }

    @Override
    public void delete(String doctorId) {
        if (doctors.remove(doctorId) == null) {
            throw new IllegalArgumentException("Doctor not found.");
        }

        saveAll();
    }

    @SuppressWarnings("unchecked")
    private void loadAll() {
        File file = new File(filePath);

        if (!file.exists() || file.length() == 0) {
            doctors = new HashMap<>();
            return;
        }

        try (ObjectInputStream in =
                new ObjectInputStream(new FileInputStream(file))) {

            doctors = (Map<String, Doctor>) in.readObject();

        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException(
                "Failed to load doctors from file.", e
            );
        }
    }

    private void saveAll() {
        try (ObjectOutputStream out =
                new ObjectOutputStream(new FileOutputStream(filePath))) {

            out.writeObject(doctors);

        } catch (IOException e) {
            throw new RuntimeException(
                "Failed to save doctors to file.", e
            );
        }
    }
}
