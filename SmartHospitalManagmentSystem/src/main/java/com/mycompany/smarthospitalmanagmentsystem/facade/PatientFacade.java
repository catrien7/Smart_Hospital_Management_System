package com.mycompany.smarthospitalmanagmentsystem.facade;

import java.util.List;

import com.mycompany.smarthospitalmanagmentsystem.domain.people.patient.Patient;
import com.mycompany.smarthospitalmanagmentsystem.services.patientService;
import com.mycompany.smarthospitalmanagmentsystem.util.Result;

public class PatientFacade {
    
private final patientService pService;

public PatientFacade(patientService pService) {
    this.pService = pService;
}

public Result<Patient> addPatient(
        String name,
        int age,
        String phoneNumber,
        String address,
        String email) {

    return pService.addSPatient(
        name, age, phoneNumber, address, email
    );
}

public List<Patient> getAllPatients() {
    return pService.getAllPatients();
}


}
