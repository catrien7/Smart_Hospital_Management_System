package com.mycompany.smarthospitalmanagmentsystem.people.Staff;

public class Doctor extends Staff {
    
    public Doctor(String name, int age, int phoneNumber, String address, String email) {
        super(name, age, phoneNumber, address, email,Role.DOCTOR);
        
    }
    
}
