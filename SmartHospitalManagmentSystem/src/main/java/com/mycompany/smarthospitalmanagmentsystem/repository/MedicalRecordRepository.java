package com.mycompany.smarthospitalmanagmentsystem.repository;
import com.mycompany.smarthospitalmanagmentsystem.domain.clinical.MedicalRecord;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class MedicalRecordRepository {

    private final Map<String, MedicalRecord> medicalRecords = new LinkedHashMap<>();

    public void save(MedicalRecord medicalRecord) {
        medicalRecords.put(medicalRecord.getRecordId(), medicalRecord);
    }

    public Optional<MedicalRecord> findById(String recordId) {
        return Optional.ofNullable(medicalRecords.get(recordId));
    }

    public List<MedicalRecord> findAll() {
        return new ArrayList<>(medicalRecords.values());
    }

    
    public boolean deleteById(String recordId) {
        return medicalRecords.remove(recordId) != null;
    }

    public Optional<MedicalRecord> findByPatientId(String patientId) {
    return medicalRecords.values()
            .stream()
            .filter(record -> record.getPatientId().equals(patientId))
            .findFirst();
    }
}
