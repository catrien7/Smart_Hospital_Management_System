package com.mycompany.smarthospitalmanagmentsystem.domain.people.Patient;

import com.mycompany.smarthospitalmanagmentsystem.domain.people.Person.*;
import java.util.Objects;

public class Patient extends Person {
    private static final long serialVersionUID = 1L;

    private final String patientId;      // "P-001"

    public Patient(String patientId, String name, int age, String phoneNumber,
                   String address, String email) {
        super(name, age, phoneNumber, address, email);
        this.patientId = Objects.requireNonNull(patientId);
    }

    public String getPatientId() { return patientId; }

    @Override public boolean equals(Object o) {
        return o instanceof Patient p && patientId.equals(p.patientId);
    }
    @Override public int hashCode() { return patientId.hashCode(); }
}