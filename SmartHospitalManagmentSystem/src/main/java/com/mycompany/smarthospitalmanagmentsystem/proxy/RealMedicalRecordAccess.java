package com.mycompany.smarthospitalmanagmentsystem.proxy;

import com.mycompany.smarthospitalmanagmentsystem.domain.clinical.MedicalRecord;
import com.mycompany.smarthospitalmanagmentsystem.services.ConsultationService;
import com.mycompany.smarthospitalmanagmentsystem.staff.User;
import com.mycompany.smarthospitalmanagmentsystem.util.Result;

import java.util.List;
import java.util.Objects;

public class RealMedicalRecordAccess implements MedicalRecordAccess {

    private final ConsultationService consultationService;

    public RealMedicalRecordAccess(ConsultationService consultationService) {
        this.consultationService = Objects.requireNonNull(consultationService);
    }

    @Override
    public Result<MedicalRecord> getMedicalRecord(
            String patientId,
            User currentUser) {

        return consultationService.getMedicalRecord(patientId);
    }

    @Override
    public Result<MedicalRecord> updateMedicalRecord(
            String patientId,
            List<String> allergies,
            List<String> chronicConditions,
            String medicalNotes,
            User currentUser) {

        return consultationService.updateMedicalRecord(
                patientId,
                allergies,
                chronicConditions,
                medicalNotes
        );
    }
}