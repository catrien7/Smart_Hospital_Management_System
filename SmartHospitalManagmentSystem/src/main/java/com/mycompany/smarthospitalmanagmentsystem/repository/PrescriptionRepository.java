package com.mycompany.smarthospitalmanagmentsystem.repository;

import com.mycompany.smarthospitalmanagmentsystem.DataPreservation.FileHandler;
import com.mycompany.smarthospitalmanagmentsystem.domain.pharmacy.Prescription;
import java.util.*;

/** File-backed prescription repository. */
public class PrescriptionRepository {
    private final Map<String, Prescription> prescriptions;
    private final FileHandler<Map<String, Prescription>> storage = new FileHandler<>();
    private final String fileName;

    public PrescriptionRepository() { this("data/pharmacy/prescriptions.dat"); }
    public PrescriptionRepository(String fileName) {
        this.fileName=Objects.requireNonNull(fileName);
        Map<String, Prescription> loaded=storage.load(fileName);
        this.prescriptions=loaded==null?new LinkedHashMap<>():new LinkedHashMap<>(loaded);
    }
    public void save(Prescription prescription) { Objects.requireNonNull(prescription); String id=prescription.getPrescriptionId(); Prescription previous=prescriptions.put(id,prescription); try{persist();}catch(RuntimeException ex){if(previous==null)prescriptions.remove(id);else prescriptions.put(id,previous);throw ex;} }
    public Optional<Prescription> findById(String id) { return Optional.ofNullable(prescriptions.get(id)); }
    public List<Prescription> findAll() { return new ArrayList<>(prescriptions.values()); }
    public List<Prescription> findByConsultationId(String id) { return prescriptions.values().stream().filter(p->p.getConsultationId().equals(id)).toList(); }
    public boolean deleteById(String id) { Prescription previous=prescriptions.remove(id);if(previous==null)return false;try{persist();return true;}catch(RuntimeException ex){prescriptions.put(id,previous);throw ex;} }
    private void persist(){storage.save(new LinkedHashMap<>(prescriptions),fileName);}
}
