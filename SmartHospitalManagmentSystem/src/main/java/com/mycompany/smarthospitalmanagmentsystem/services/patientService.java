package com.mycompany.smarthospitalmanagmentsystem.services;

import java.util.List;
import java.util.UUID;

import com.mycompany.smarthospitalmanagmentsystem.domain.people.patient.Patient;
import com.mycompany.smarthospitalmanagmentsystem.domain.people.patient.PatientBuilder;
import com.mycompany.smarthospitalmanagmentsystem.repository.patientsRepositry;
import com.mycompany.smarthospitalmanagmentsystem.util.Result;
import com.mycompany.smarthospitalmanagmentsystem.util.errors.PatientError;
import com.mycompany.smarthospitalmanagmentsystem.validation.Validator;

public class patientService {
    private final patientsRepositry patRepositry;

    public patientService(patientsRepositry patRepositry) {
        this.patRepositry = patRepositry;
    }

    public Result<Patient> addSPatient(
            String name, int age, String phoneNumber,
            String address, String email) {

        if (isBlank(name) || !Validator.validateName(name)) {
            return Result.fail(PatientError.INVALID_PATIENT_NAME);
        }

        if (age <= 0 || age > 100) {
            return Result.fail(PatientError.INVALID_PATIENT_AGE);
        }

        // Egyptian mobile numbers: 010, 011, 012 or 015 + 8 digits.
        String normalizedPhone = phoneNumber == null
                ? "" : phoneNumber.replaceAll("[\\s-]", "");

        if (!normalizedPhone.matches("01[0125][0-9]{8}")) {
            return Result.fail(PatientError.INVALID_PATIENT_PHONE);
        }

        if (isBlank(address)) {
            return Result.fail(PatientError.INVALID_PATIENT_ADDRESS);
        }

        if (isBlank(email) ||
                !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            return Result.fail(PatientError.INVALID_PATIENT_EMAIL);
        }

        // PatientBuilder requires an ID. The previous implementation never set it.
        String patientId = "PAT-" +
                UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Patient created = new PatientBuilder()
                .setId(patientId)
                .setName(name.trim())
                .setAge(age)
                .setPhoneNum(normalizedPhone)
                .setAddress(address.trim())
                .setEmail(email.trim())
                .build();

        boolean saved = patRepositry.addPatient(created);
        if (!saved) {
            throw new IllegalStateException(
                    "Patient could not be saved. The generated ID may already exist.");
        }

        return Result.ok(created);
    }

    public List<Patient> getAllPatients() {
        return patRepositry.getAllPatients();
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
