package com.mycompany.smarthospitalmanagmentsystem.repository;

import com.mycompany.smarthospitalmanagmentsystem.DataPreservation.FileHandler;
import com.mycompany.smarthospitalmanagmentsystem.domain.clinical.MedicalRecord;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * File-backed repository for patient medical records.
 */
public class MedicalRecordRepository {

    private final Map<String, MedicalRecord> medicalRecords;

    private final FileHandler<Map<String, MedicalRecord>> storage =
            new FileHandler<>();

    private final String fileName;

    // Default storage location
    public MedicalRecordRepository() {
        this("data/clinical/medical-records.dat");
    }

    // Constructor with a custom storage location
    public MedicalRecordRepository(String fileName) {

        this.fileName = fileName;

        Map<String, MedicalRecord> loaded =
                storage.load(fileName);

        this.medicalRecords = loaded == null
                ? new LinkedHashMap<>()
                : new LinkedHashMap<>(loaded);
    }

    // Save a medical record
    public synchronized void save(MedicalRecord record) {

        if (record == null) {
            throw new IllegalArgumentException(
                    "Medical record cannot be null.");
        }

        String recordId = record.getRecordId();
        String patientId = record.getPatientId();

        // Check whether another record already exists for this patient.
        Optional<MedicalRecord> existingPatientRecord =
                findByPatientId(patientId);

        if (existingPatientRecord.isPresent()
                && !existingPatientRecord.get()
                        .getRecordId().equals(recordId)) {

            throw new IllegalArgumentException(
                    "A medical record already exists for this patient.");
        }

        // Keep the previous record in case saving fails.
        MedicalRecord previousRecord =
                medicalRecords.put(recordId, record);

        try {
            persist();

        } catch (RuntimeException ex) {

            if (previousRecord == null) {
                medicalRecords.remove(recordId);
            } else {
                medicalRecords.put(recordId, previousRecord);
            }

            throw ex;
        }
    }

    // Find a medical record by its ID
    public synchronized Optional<MedicalRecord> findById(
            String recordId) {

        return Optional.ofNullable(
                medicalRecords.get(recordId));
    }

    // Return all medical records
    public synchronized List<MedicalRecord> findAll() {

        return new ArrayList<>(medicalRecords.values());
    }

    // Delete a medical record by its ID
    public synchronized boolean deleteById(String recordId) {

        MedicalRecord oldRecord =
                medicalRecords.remove(recordId);

        if (oldRecord == null) {
            return false;
        }

        try {
            persist();
            return true;

        } catch (RuntimeException ex) {

            medicalRecords.put(recordId, oldRecord);
            throw ex;
        }
    }

    // Find a medical record using the patient's ID
    public synchronized Optional<MedicalRecord> findByPatientId(
            String patientId) {

        return medicalRecords.values()
                .stream()
                .filter(record ->
                        record.getPatientId().equals(patientId))
                .findFirst();
    }

    // Save the current collection to the storage file
    private void persist() {

        storage.save(
                new LinkedHashMap<>(medicalRecords),
                fileName
        );
    }
}