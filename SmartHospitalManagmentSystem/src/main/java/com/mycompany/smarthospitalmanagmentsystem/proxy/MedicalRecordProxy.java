package com.mycompany.smarthospitalmanagmentsystem.proxy;

import com.mycompany.smarthospitalmanagmentsystem.domain.clinical.MedicalRecord;
import com.mycompany.smarthospitalmanagmentsystem.staff.User;
import com.mycompany.smarthospitalmanagmentsystem.util.Result;
import com.mycompany.smarthospitalmanagmentsystem.util.Role;
import com.mycompany.smarthospitalmanagmentsystem.util.errors.ClinicalServiceError;

import java.util.List;
import java.util.Objects;

public class MedicalRecordProxy implements MedicalRecordAccess {

    private final MedicalRecordAccess realAccess;

    public MedicalRecordProxy(MedicalRecordAccess realAccess) {
        this.realAccess = Objects.requireNonNull(realAccess);
    }

    private boolean canView(User user) {

        if (user == null || !user.isActive()) {
            return false;
        }

        Role role = user.getRole();

        return role == Role.DOCTOR
                || role == Role.ADMINISTRATOR
                || role == Role.PHARMACIST;
    }

    private boolean canUpdate(User user) {

        if (user == null || !user.isActive()) {
            return false;
        }

        Role role = user.getRole();

        return role == Role.DOCTOR
                || role == Role.ADMINISTRATOR;
    }

    @Override
    public Result<MedicalRecord> getMedicalRecord(
            String patientId,
            User currentUser) {

        if (!canView(currentUser)) {
            return Result.fail(ClinicalServiceError.ACCESS_DENIED);
        }

        return realAccess.getMedicalRecord(patientId, currentUser);
    }

    @Override
    public Result<MedicalRecord> updateMedicalRecord(
            String patientId,
            List<String> allergies,
            List<String> chronicConditions,
            String medicalNotes,
            User currentUser) {

        if (!canUpdate(currentUser)) {
            return Result.fail(ClinicalServiceError.ACCESS_DENIED);
        }

        return realAccess.updateMedicalRecord(
                patientId,
                allergies,
                chronicConditions,
                medicalNotes,
                currentUser
        );
    }
}