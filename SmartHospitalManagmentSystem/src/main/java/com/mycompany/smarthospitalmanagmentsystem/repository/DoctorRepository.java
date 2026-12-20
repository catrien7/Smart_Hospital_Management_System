
package com.mycompany.smarthospitalmanagmentsystem.repository;

import com.mycompany.smarthospitalmanagmentsystem.staff.Doctor;
import java.util.List;
import java.util.Optional;

public interface DoctorRepository {

    void save(Doctor doctor);

    void update(Doctor doctor);

    Optional<Doctor> findById(String doctorId);

    List<Doctor> findAll();

    void delete(String doctorId);
}

