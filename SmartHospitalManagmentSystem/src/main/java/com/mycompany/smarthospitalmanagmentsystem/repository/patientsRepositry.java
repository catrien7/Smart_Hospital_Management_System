package com.mycompany.smarthospitalmanagmentsystem.repository;

import java.util.HashMap;
import java.util.Map;
import com.mycompany.smarthospitalmanagmentsystem.DataPreservation.FileHandler;
import com.mycompany.smarthospitalmanagmentsystem.DataPreservation.Storage;
import com.mycompany.smarthospitalmanagmentsystem.domain.Patient.Patient;

/** Existing project spelling retained to avoid breaking current imports. */
public class patientsRepositry {
    private static final String FILE = "data/patients/patients.ser";
    private Map<String, Patient> patients;
    private final Storage<HashMap<String, Patient>> patientStorage = new FileHandler<>();

    public patientsRepositry() { loadPatients(); }

    public synchronized boolean addPatient(Patient patient) {
        if (patient == null || patients.containsKey(patient.getPatientStringid())) return false;
        patients.put(patient.getPatientStringid(), patient);
        try { savePatients(); return true; }
        catch (RuntimeException ex) { patients.remove(patient.getPatientStringid()); throw ex; }
    }

    public synchronized void deletePatient(String id) {
        Patient old = patients.remove(id);
        if (old == null) return;
        try { savePatients(); }
        catch (RuntimeException ex) { patients.put(id, old); throw ex; }
    }

    public synchronized Boolean doesExist(String id) { return patients.containsKey(id); }

    public synchronized void loadPatients() {
        HashMap<String, Patient> loaded = patientStorage.load(FILE);
        patients = loaded == null ? new HashMap<>() : new HashMap<>(loaded);
    }

    public synchronized void savePatients() {
        patientStorage.save(new HashMap<>(patients), FILE);
    }

    public synchronized int count() { return patients.size(); }


  public synchronized HashMap<String, Patient> getAllPatients() {
    return new HashMap<>(patients);
}


}
