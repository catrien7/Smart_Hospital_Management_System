package com.mycompany.smarthospitalmanagmentsystem.repository;

import com.mycompany.smarthospitalmanagmentsystem.domain.pharmacy.Medication;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class MedicationRepository {

    private final Map<String, Medication> medications = new LinkedHashMap<>();

    public void save(Medication medication) {
        medications.put(medication.getMedicationId(), medication);
    }

    public Optional<Medication> findById(String medicationId) {
        return Optional.ofNullable(medications.get(medicationId));
    }

    public List<Medication> findAll() {
        return new ArrayList<>(medications.values());
    }

    public List<Medication> findByName(String name) {
        return medications.values()
                .stream()
                .filter(medication ->
                        medication.getName().equalsIgnoreCase(name.trim()))
                .toList();
    }

    public boolean deleteById(String medicationId) {
        return medications.remove(medicationId) != null;
    }
}