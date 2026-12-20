package com.mycompany.smarthospitalmanagmentsystem.domain.Patient;

import java.io.Serializable;

import com.mycompany.smarthospitalmanagmentsystem.validation.GenerateID;

  public class Patient implements Serializable {
    private String name;
    private int age; 
    private int phoneNumber; 
    private String address; 
    private String email;
    private int Patientid;
    
    public Patient(String name, int age, int phoneNumber, String address, String email) {
        this.name = name;
        this.age = age;
        this.phoneNumber = phoneNumber;
        this.address = address;
        this.email = email;
        Patientid = GenerateID.generatePatientId();
    }

   
    public Patient(String id, String name2, int age2, String phoneNumber2, String address2, String email2) {
        //TODO Auto-generated constructor stub
    }


    public String getName() {
        return name;
    }


    public int getAge() {
        return age;
    }


    public int getPhoneNumber() {
        return phoneNumber;
    }

    public String getAddress() {
        return address;
    }
    public String getEmail() {
        return email;
    }
    public int getPatientid() {
        return Patientid;
    }

    public String getPatientStringid() {
    return String.valueOf(Patientid);
}
    // public Object getPatientId() {
    //     // TODO Auto-generated method stub
    //     throw new UnsupportedOperationException("Unimplemented method 'getPatientId'");
    // }


    // public Object getPatientId() {
    //     // TODO Auto-generated method stub
    //     throw new UnsupportedOperationException("Unimplemented method 'getPatientId'");
    // }


    // public String getPatientId() {
    //     // TODO Auto-generated method stub
    //     throw new UnsupportedOperationException("Unimplemented method 'getPatientId'");
    // }


    // public String getPatientId() {
    //     // TODO Auto-generated method stub
    //     throw new UnsupportedOperationException("Unimplemented method 'getPatientId'");
    // }
    



}


