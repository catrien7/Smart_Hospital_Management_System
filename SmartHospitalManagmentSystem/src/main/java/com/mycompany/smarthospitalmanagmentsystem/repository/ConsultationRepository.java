package com.mycompany.smarthospitalmanagmentsystem.repository;

import com.mycompany.smarthospitalmanagmentsystem.domain.clinical.Consultation;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ConsultationRepository {

    private final Map<String, Consultation> consultations = new LinkedHashMap<>();

    public void save(Consultation consultation) {
        consultations.put(consultation.getConsultationId(), consultation);
    }

    public Optional<Consultation> findById(String consultationId) {
        return Optional.ofNullable(consultations.get(consultationId));
    }

    public List<Consultation> findAll() {
        return new ArrayList<>(consultations.values());
    }

    public List<Consultation> findByPatientId(String patientId) {
        return consultations.values()
                .stream()
                .filter(consultation -> consultation.getPatientId().equals(patientId))
                .toList();
    }

    public boolean deleteById(String consultationId) {
        return consultations.remove(consultationId) != null;
    }
}
