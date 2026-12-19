package com.mycompany.smarthospitalmanagmentsystem.repository.appointment;

import com.mycompany.smarthospitalmanagmentsystem.domain.appointment.Appointment;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AppointmentRepository {

    void save(Appointment appointment);

    void update(Appointment appointment);

    Optional<Appointment> findById(String id);

    List<Appointment> findAll();

    List<Appointment> findByPatientId(String patientId);

    List<Appointment> findByDoctorId(String doctorId);

    List<Appointment> findByDoctorIdAndDate(String doctorId, LocalDate date);

    boolean existsById(String id);
}