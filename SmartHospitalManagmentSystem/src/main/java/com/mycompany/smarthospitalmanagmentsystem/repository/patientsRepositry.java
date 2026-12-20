package com.mycompany.smarthospitalmanagmentsystem.repository;

import java.util.HashMap;
import java.util.Map;
import com.mycompany.smarthospitalmanagmentsystem.DataPreservation.FileHandler;
import com.mycompany.smarthospitalmanagmentsystem.DataPreservation.Storage;
import com.mycompany.smarthospitalmanagmentsystem.domain.people.Patient.Patient;

import java.util.Optional;
import java.util.List;
import java.util.Comparator;

/**
 * Existing project spelling retained to avoid breaking current imports.
 */
public class patientsRepositry {

    private static final String FILE = "data/patients/patients.ser";
    private Map<String, Patient> patients;
    private final Storage<HashMap<String, Patient>> patientStorage = new FileHandler<>();

    public patientsRepositry() {
        loadPatients();
    }

    public synchronized boolean addPatient(Patient patient) {
        if (patient == null || patients.containsKey(patient.getPatientId())) {
            return false;
        }
        patients.put(patient.getPatientId(), patient);
        try {
            savePatients();
            return true;
        } catch (RuntimeException ex) {
            patients.remove(patient.getPatientId());
            throw ex;
        }

    }

    public synchronized void deletePatient(String id) {
        Patient old = patients.remove(id);
        if (old == null) {
            return;
        }
        try {
            savePatients();
        } catch (RuntimeException ex) {
            patients.put(id, old);
            throw ex;
        }
    }

    public synchronized Boolean doesExist(String id) {
        return patients.containsKey(id);
    }

    public synchronized void loadPatients() {
        HashMap<String, Patient> loaded = patientStorage.load(FILE);
        patients = loaded == null ? new HashMap<>() : new HashMap<>(loaded);
    }

    public synchronized void savePatients() {
        patientStorage.save(new HashMap<>(patients), FILE);
    }

    public int count() {
        return patients.size();
    }

    public synchronized Optional<Patient> findById(String patientId) {
        if (patientId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(patients.get(patientId.trim()));
    }

    public synchronized List<Patient> search(String text) {
        String needle = text == null ? "" : text.trim().toLowerCase();
        return patients.values().stream()
                .filter(p -> needle.isEmpty() || matches(p, needle))
                .sorted(Comparator.comparing(Patient::getName, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    private static boolean matches(Patient p, String needle) {
        return contains(p.getName(), needle)
                || contains(p.getPhoneNumber(), needle)
                || contains(p.getPatientId(), needle);
    }

    private static boolean contains(String value, String needle) {
        return value != null && value.toLowerCase().contains(needle);
    }

    public synchronized List<Patient> findAll() {
        return search("");
    }

    public synchronized boolean updatePatient(Patient updated) {
        if (updated == null || updated.getPatientId() == null) {
            return false;
        }
        String id = updated.getPatientId();
        Patient previous = patients.get(id);
        if (previous == null) {
            return false;
        }
        patients.put(id, updated);
        try {
            savePatients();
            return true;
        } catch (RuntimeException ex) {
            patients.put(id, previous);
            throw ex;
        }
    }

}
