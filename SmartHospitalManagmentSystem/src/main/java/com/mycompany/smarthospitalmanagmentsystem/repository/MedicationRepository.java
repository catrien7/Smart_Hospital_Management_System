package com.mycompany.smarthospitalmanagmentsystem.repository;

import com.mycompany.smarthospitalmanagmentsystem.DataPreservation.FileHandler;
import com.mycompany.smarthospitalmanagmentsystem.domain.pharmacy.Medication;
import java.util.*;

/** File-backed repository. Every successful mutation is persisted immediately. */
public class MedicationRepository {
    private final Map<String, Medication> medications;
    private final FileHandler<Map<String, Medication>> storage = new FileHandler<>();
    private final String fileName;

    public MedicationRepository() { this("data/pharmacy/medications.dat"); }

    public MedicationRepository(String fileName) {
        this.fileName = Objects.requireNonNull(fileName);
        Map<String, Medication> loaded = storage.load(fileName);
        this.medications = loaded == null ? new LinkedHashMap<>() : new LinkedHashMap<>(loaded);
    }

    public void save(Medication medication) {
        Objects.requireNonNull(medication);
        String id = medication.getMedicationId();
        Medication previous = medications.put(id, medication);
        try { persist(); } catch (RuntimeException ex) { if (previous == null) medications.remove(id); else medications.put(id, previous); throw ex; }
    }
    public Optional<Medication> findById(String id) { return Optional.ofNullable(medications.get(id)); }
    public List<Medication> findAll() { return new ArrayList<>(medications.values()); }
    public List<Medication> findByName(String name) {
        if (name == null) return List.of();
        return medications.values().stream().filter(m -> m.getName().equalsIgnoreCase(name.trim())).toList();
    }
    public boolean deleteById(String id) { Medication previous=medications.remove(id); if(previous==null)return false; try{persist();return true;}catch(RuntimeException ex){medications.put(id,previous);throw ex;} }
    private void persist() { storage.save(new LinkedHashMap<>(medications), fileName); }
}
