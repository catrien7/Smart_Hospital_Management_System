package com.mycompany.smarthospitalmanagmentsystem.repository;

import com.mycompany.smarthospitalmanagmentsystem.domain.pharmacy.Prescription;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class PrescriptionRepository {

    private final Map<String, Prescription> prescriptions = new LinkedHashMap<>();

    public void save(Prescription prescription) {
        prescriptions.put(prescription.getPrescriptionId(), prescription);
    }

    public Optional<Prescription> findById(String prescriptionId) {
        return Optional.ofNullable(prescriptions.get(prescriptionId));
    }

    public List<Prescription> findAll() {
        return new ArrayList<>(prescriptions.values());
    }

    public List<Prescription> findByConsultationId(String consultationId) {
        return prescriptions.values()
                .stream()
                .filter(prescription ->
                        prescription.getConsultationId().equals(consultationId))
                .toList();
    }

    public boolean deleteById(String prescriptionId) {
        return prescriptions.remove(prescriptionId) != null;
    }
}