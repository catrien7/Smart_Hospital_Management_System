package com.mycompany.smarthospitalmanagmentsystem.repository;

import com.mycompany.smarthospitalmanagmentsystem.DataPreservation.FileHandler;
import com.mycompany.smarthospitalmanagmentsystem.domain.clinical.Consultation;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** File-backed repository. A successful save/delete is written immediately. */
public class ConsultationRepository {
    private final Map<String, Consultation> consultations;
    private final FileHandler<Map<String, Consultation>> storage = new FileHandler<>();
    private final String fileName;

    public ConsultationRepository() { this("data/clinical/consultations.dat"); }

    public ConsultationRepository(String fileName) {
        this.fileName = fileName;
        Map<String, Consultation> loaded = storage.load(fileName);
        this.consultations = loaded == null
                ? new LinkedHashMap<>() : new LinkedHashMap<>(loaded);
    }

    public synchronized void save(Consultation consultation) {
        String id = consultation.getConsultationId();
        Consultation previous = consultations.put(id, consultation);
        try { persist(); }
        catch (RuntimeException ex) {
            if (previous == null) consultations.remove(id);
            else consultations.put(id, previous);
            throw ex;
        }
    }

    public synchronized Optional<Consultation> findById(String id) {
        return Optional.ofNullable(consultations.get(id));
    }
    public synchronized List<Consultation> findAll() {
        return new ArrayList<>(consultations.values());
    }
    public synchronized List<Consultation> findByPatientId(String patientId) {
        return consultations.values().stream()
                .filter(c -> c.getPatientId().equals(patientId)).toList();
    }
    public synchronized boolean deleteById(String id) {
        Consultation old = consultations.remove(id);
        if (old == null) return false;
        try { persist(); return true; }
        catch (RuntimeException ex) { consultations.put(id, old); throw ex; }
    }
    private void persist() { storage.save(new LinkedHashMap<>(consultations), fileName); }
}
