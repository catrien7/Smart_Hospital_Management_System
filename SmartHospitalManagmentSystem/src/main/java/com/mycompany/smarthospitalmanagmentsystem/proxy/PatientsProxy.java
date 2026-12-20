package com.mycompany.smarthospitalmanagmentsystem.proxy;

import com.mycompany.smarthospitalmanagmentsystem.domain.people.Patient.Patient;
import com.mycompany.smarthospitalmanagmentsystem.repository.patientsRepositry;
import com.mycompany.smarthospitalmanagmentsystem.util.Role;

import java.util.List;
import java.util.Optional;

public class PatientsProxy {

    private final patientsRepositry patientRepository;
    private final Session session;

    public PatientsProxy(patientsRepositry patientRepository, Session session) {
        this.patientRepository = patientRepository;
        this.session = session;
    }

    public boolean isAuthenticated() {
        return session != null && session.getCurrentUser() != null;
    }

    public boolean canManagePatients() {
        if (!isAuthenticated()) return false;
        Role role = session.getCurrentUser().getRole();
        return role == Role.ADMINISTRATOR || role == Role.RECEPTIONIST;
    }

    public List<Patient> getAllPatients() {
        if (!isAuthenticated()) {
            throw new SecurityException("Authentication required to view patients.");
        }
        return patientRepository.findAll();
    }

    public Optional<Patient> findById(String id) {
        if (!isAuthenticated()) {
            throw new SecurityException("Authentication required to view patient.");
        }
        return patientRepository.findById(id);
    }

    public boolean addPatient(Patient patient) {
        requireManagePermission();
        return patientRepository.addPatient(patient);
    }

    public boolean updatePatient(Patient patient) {
        requireManagePermission();
        return patientRepository.updatePatient(patient);
    }

    public void deletePatient(String id) {
        requireManagePermission();
        patientRepository.deletePatient(id);
    }

    private void requireManagePermission() {
        if (!canManagePatients()) {
            throw new SecurityException("Only Administrator or Receptionist can add, edit, or delete patients.");
        }
    }
}
