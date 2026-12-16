package com.mycompany.smarthospitalmanagmentsystem.people.Patient;
import com.mycompany.smarthospitalmanagmentsystem.validation.GenerateID;
import com.mycompany.smarthospitalmanagmentsystem.people.Person.*;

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
