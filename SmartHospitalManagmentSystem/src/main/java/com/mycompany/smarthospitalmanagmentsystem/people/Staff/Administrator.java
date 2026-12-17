package com.mycompany.smarthospitalmanagmentsystem.people.Staff;

public class Administrator extends Staff {

    public Administrator(String name, int age, int phoneNumber, String address, String email) {
        super(name, age, phoneNumber, address, email, Role.ADMINSTATOR);
        
    }
    
}
