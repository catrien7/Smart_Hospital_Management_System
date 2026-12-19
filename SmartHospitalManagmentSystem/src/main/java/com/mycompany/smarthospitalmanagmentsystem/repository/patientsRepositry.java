package com.mycompany.smarthospitalmanagmentsystem.repository;

import java.util.HashMap;
import com.mycompany.smarthospitalmanagmentsystem.DataPreservation.FileHandler;
import com.mycompany.smarthospitalmanagmentsystem.DataPreservation.Storage;

import com.mycompany.smarthospitalmanagmentsystem.domain.people.Patient.Patient;


public class patientsRepositry {

    private static final String FILE = "data/patients.ser";

    private HashMap<String, Patient> patients = new HashMap<>();   

    private final Storage<HashMap<String, Patient>> patientStorage = new FileHandler<>();

    public boolean addPatient(Patient p) {
        if (doesExist(p.getPatientId())) return false;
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
}