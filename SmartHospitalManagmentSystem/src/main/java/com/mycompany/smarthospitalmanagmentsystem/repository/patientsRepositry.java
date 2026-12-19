package com.mycompany.smarthospitalmanagmentsystem.repository;

import java.util.HashMap;
import java.awt.List;
import java.util.Collections;
import com.mycompany.smarthospitalmanagmentsystem.DataPreservation.FileHandler;
import com.mycompany.smarthospitalmanagmentsystem.DataPreservation.Storage;
import com.mycompany.smarthospitalmanagmentsystem.domain.Patient.Patient;
import com.mycompany.smarthospitalmanagmentsystem.validation.GenerateID;
import java.util.ArrayList;


public class patientsRepositry {

    private HashMap<Integer, Patient> patients;

    private Storage<HashMap<Integer, Patient>> Patientstorage = new FileHandler<>();

    public boolean addPatient(Patient p) {
        if (doesExist(p)) {
            return false;
        }
        patients.put(p.getPatientid(), p);
        savePatients();
        return true;
    }

    public void deletePatient(int id) {
        patients.remove(id);
        savePatients();
    }

    public Boolean doesExist(int id) {
        return patients.containsKey(id);
    }

    public Boolean doesExist(Patient p) {
        return patients.containsValue(p);
    }
    public java.util.List<Patient> getAllPatients() {
    return new ArrayList<>(patients.values());
}
    
    public void loadPatients() {
        HashMap<Integer, Patient> loaded = Patientstorage.load("patients.ser");
        if (loaded == null) {
            patients = new HashMap<>();
        } else {
            patients = loaded;
        }
        if (!patients.isEmpty()) {
            int maxKey = Collections.max(patients.keySet());
            GenerateID.setNumOfPatients(maxKey);
        }

    }

    public void savePatients() {
        Patientstorage.save(patients, "patients.ser");
    }

    public int count() {
        return patients.size();
    }

}
