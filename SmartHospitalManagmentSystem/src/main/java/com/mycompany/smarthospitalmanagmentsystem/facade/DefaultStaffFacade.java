/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.facade;

/**
 *
 * @author youssra67
 */

import com.mycompany.smarthospitalmanagmentsystem.services.StaffService;
import com.mycompany.smarthospitalmanagmentsystem.staff.Doctor;
import com.mycompany.smarthospitalmanagmentsystem.staff.DoctorDetails;
import com.mycompany.smarthospitalmanagmentsystem.staff.User;
import com.mycompany.smarthospitalmanagmentsystem.util.Result;
import com.mycompany.smarthospitalmanagmentsystem.util.Role;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class DefaultStaffFacade implements StaffFacade {

    private final StaffService staffService;

    public DefaultStaffFacade(StaffService staffService) {
        this.staffService = Objects.requireNonNull(staffService);
    }

    @Override
    public Result<User> addStaff(String fullName, String username, String password,
                                 String phone, String email, Role role,
                                 DoctorDetails details) {
        return staffService.addStaff(fullName, username, password, phone, email, role, details);
    }

    @Override
    public Result<User> editStaff(String id, String fullName, String phone, String email) {
        return staffService.editStaff(id, fullName, phone, email);
    }

    @Override
    public Result<User> deactivateStaff(String id) {
        return staffService.deactivateStaff(id);
    }

    @Override
    public Result<User> activateStaff(String id) {
        return staffService.activateStaff(id);
    }

    @Override
    public Optional<User> findById(String id) {
        return staffService.findById(id);
    }

    @Override
    public List<User> getAllStaff() {
        return staffService.getAllStaff();
    }

    @Override
    public Result<Doctor> editDoctorDetails(String id, DoctorDetails details) {
        return staffService.editDoctorDetails(id, details);
    }

    @Override
    public Result<Doctor> setWorkingHours(String id, DayOfWeek day, LocalTime start, LocalTime end) {
        return staffService.setWorkingHours(id, day, start, end);
    }

    @Override
    public List<Doctor> getAllDoctors() {
        return staffService.getAllDoctors();
    }

    @Override
    public List<Doctor> getActiveDoctors() {
        return staffService.getActiveDoctors();
    }

    @Override
    public List<Doctor> getDoctorsByDepartment(String departmentId) {
        return staffService.getDoctorsByDepartment(departmentId);
    }
}
