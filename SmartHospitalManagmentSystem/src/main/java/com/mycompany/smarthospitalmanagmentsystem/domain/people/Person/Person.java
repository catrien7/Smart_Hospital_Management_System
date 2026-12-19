package com.mycompany.smarthospitalmanagmentsystem.domain.people.Person;

import java.io.Serializable;

public abstract class Person implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String name;
    private final int age;
    private final String phoneNumber;
    private final String address;
    private final String email;

    public Person(String name, int age, String phoneNumber, String address, String email) {
        this.name = name;
        this.age = age;
        this.phoneNumber = phoneNumber;
        this.address = address;
        this.email = email;
    }

    public String getName()        { return name; }
    public int getAge()            { return age; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getAddress()     { return address; }
    public String getEmail()       { return email; }
}

