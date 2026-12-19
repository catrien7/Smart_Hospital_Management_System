package com.mycompany.smarthospitalmanagmentsystem.repository;

import java.util.HashMap;
import com.mycompany.smarthospitalmanagmentsystem.DataPreservation.FileHandler;
import com.mycompany.smarthospitalmanagmentsystem.DataPreservation.Storage;

import com.mycompany.smarthospitalmanagmentsystem.domain.people.Patient.Patient;
import java.util.Optional;
import java.util.List;
import java.util.Comparator;

public class patientsRepositry {

    private static final String FILE = "data/patients.ser";

    private HashMap<String, Patient> patients = new HashMap<>();

    private final Storage<HashMap<String, Patient>> patientStorage = new FileHandler<>();

    public boolean addPatient(Patient p) {
        if (doesExist(p.getPatientId())) {
            return false;
        }
        patients.put(p.getPatientId(), p);
        savePatients();
        return true;
    }

    public void deletePatient(String id) {
        patients.remove(id);
        savePatients();
    }

    public Boolean doesExist(String id) {
        return patients.containsKey(id);
    }

    public void loadPatients() {
        HashMap<String, Patient> loaded = patientStorage.load(FILE);
        patients = (loaded == null) ? new HashMap<>() : loaded;
    }

    public void savePatients() {
        patientStorage.save(patients, FILE);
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
}
