package com.mycompany.smarthospitalmanagmentsystem.domain.people.Patient;


public class PatientBuilder {

    private String id;
    private String name;
    private int age;
    private String phoneNumber;
    private String address;
    private String email;

    public PatientBuilder setId(String id) {
        this.id = id;
        return this;
    }

    public PatientBuilder setName(String name) {
        this.name = name;
        return this;
    }

    public PatientBuilder setAge(int age) {
        this.age = age;
        return this;
    }

    public PatientBuilder setPhoneNum(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        return this;
    }

    public PatientBuilder setAddress(String address) {
        this.address = address;
        return this;
    }

    public PatientBuilder setEmail(String email) {
        this.email = email;
        return this;
    }

    public Patient build() {
        if (id == null || id.isBlank()) {
            throw new IllegalStateException("Patient ID is required. Use setId(ids.next(\"P\")).");
        }
        return new Patient(id, name, age, phoneNumber, address, email);
    }
}
