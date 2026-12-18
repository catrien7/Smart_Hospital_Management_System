package com.mycompany.smarthospitalmanagmentsystem.domain.people.Patient;
import com.mycompany.smarthospitalmanagmentsystem.domain.people.Person.*;
import com.mycompany.smarthospitalmanagmentsystem.validation.GenerateID;

public class Patient extends Person {
    private int Patientid;
    
    public Patient(String name,int age, int phoneNumber, String address, String email) {
        super(name,age, phoneNumber, address, email);
        Patientid=GenerateID.generatePatientId();    
    
    }

    public int getPatientid() {
        return Patientid;
    }
    



}
