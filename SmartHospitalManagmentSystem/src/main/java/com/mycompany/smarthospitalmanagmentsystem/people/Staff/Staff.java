package com.mycompany.smarthospitalmanagmentsystem.people.Staff;
import com.mycompany.smarthospitalmanagmentsystem.validation.GenerateID;
import com.mycompany.smarthospitalmanagmentsystem.people.Person.Person;

public  abstract class Staff extends Person {
 private int staffId;
 private Role role;   
 
 public Staff(String name, int age, int phoneNumber, String address, String email,Role role) {
        super(name, age, phoneNumber, address, email);
        staffId=GenerateID.generateEmployeeId();
        role=this.role;
    }
 }
