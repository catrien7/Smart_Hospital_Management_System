package com.mycompany.smarthospitalmanagmentsystem.services;

import java.util.ArrayList;
import java.util.List;

import com.mycompany.smarthospitalmanagmentsystem.domain.Patient.*;
import com.mycompany.smarthospitalmanagmentsystem.repository.DepartmentRepository;
import com.mycompany.smarthospitalmanagmentsystem.repository.UserRepository;
import com.mycompany.smarthospitalmanagmentsystem.repository.patientsRepositry;
import com.mycompany.smarthospitalmanagmentsystem.staff.DoctorDetails;
import com.mycompany.smarthospitalmanagmentsystem.staff.User;
import com.mycompany.smarthospitalmanagmentsystem.util.IdGenerator;

import com.mycompany.smarthospitalmanagmentsystem.util.Result;
import com.mycompany.smarthospitalmanagmentsystem.util.errors.PatientError;
import com.mycompany.smarthospitalmanagmentsystem.validation.Validator;

public class patientService {
  private final patientsRepositry patRepositry;
  private PatientBuilder builder=new PatientBuilder();
  public patientService(patientsRepositry patRepositry) {
    this.patRepositry = patRepositry;
  }
   
public Result<Patient> addSPatient(String name, int age, String phoneNumber, String address, String email){
        if (isBlank(name)|| !Validator.validateName(name)) {
            System.out.println("Invalid name");
            return Result.fail(PatientError.INVALID_PATIENT_NAME);
        }
        if (age<0||age>100) {
            System.out.println("Invalid age");
            return Result.fail(PatientError.INVALID_PATIENT_AGE);
        }
        if (String.valueOf(phoneNumber).length()!=9){
            System.out.println("Invalid phone");
            return Result.fail(PatientError.INVALID_PATIENT_PHONE);
        }
        if (isBlank(address)) {
            System.out.println("Invalid address");
            return Result.fail(PatientError.INVALID_PATIENT_ADDRESS);
        }
       if (isBlank(email)) {
        System.out.println("Invalid email");    
        return Result.fail(PatientError.INVALID_PATIENT_EMAIL);
        }
    Patient created;
    created=builder.setName(name).setAge(age)
    .setPhoneNum(phoneNumber).setAddress(address).setEmail(email).build();
    
     patRepositry.addPatient(created);
     return Result.ok(created);

    }


  public List<Patient> getAllPatients() {
    return new ArrayList<>(patRepositry.getAllPatients().values());
}

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}

