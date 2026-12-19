/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.facade;

/**
 *
 * @author youssra67
 */

import com.mycompany.smarthospitalmanagmentsystem.staff.Doctor;
import com.mycompany.smarthospitalmanagmentsystem.staff.DoctorDetails;
import com.mycompany.smarthospitalmanagmentsystem.staff.User;
import com.mycompany.smarthospitalmanagmentsystem.util.Result;
import com.mycompany.smarthospitalmanagmentsystem.util.Role;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface StaffFacade {

    Result<User> addStaff(String fullName, String username, String password,
                          String phone, String email, Role role,
                          DoctorDetails details);

    Result<User> editStaff(String id, String fullName, String phone, String email);

    Result<User> deactivateStaff(String id);

    Result<User> activateStaff(String id);

    Optional<User> findById(String id);

    List<User> getAllStaff();

    Result<Doctor> editDoctorDetails(String id, DoctorDetails details);

    Result<Doctor> setWorkingHours(String id, DayOfWeek day, LocalTime start, LocalTime end);

    List<Doctor> getAllDoctors();

    List<Doctor> getActiveDoctors();

    List<Doctor> getDoctorsByDepartment(String departmentId);
}
