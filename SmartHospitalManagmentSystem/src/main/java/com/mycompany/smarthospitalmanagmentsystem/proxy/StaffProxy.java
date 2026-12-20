/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.proxy;

/**
 *
 * @author youssra67
 */

import com.mycompany.smarthospitalmanagmentsystem.facade.StaffFacade;
import com.mycompany.smarthospitalmanagmentsystem.staff.Doctor;
import com.mycompany.smarthospitalmanagmentsystem.staff.DoctorDetails;
import com.mycompany.smarthospitalmanagmentsystem.staff.User;
import com.mycompany.smarthospitalmanagmentsystem.util.Result;
import com.mycompany.smarthospitalmanagmentsystem.util.Role;
import com.mycompany.smarthospitalmanagmentsystem.util.errors.ErrorCode;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class StaffProxy implements StaffFacade {

    public enum AccessError implements ErrorCode {
        UNAUTHORIZED("Only administrators can manage staff accounts.");

        private final String message;

        AccessError(String message) {
            this.message = message;
        }

        @Override
        public String message() {
            return message;
        }
    }

    private final StaffFacade target;
    private final Session session;

    public StaffProxy(StaffFacade target, Session session) {
        this.target = Objects.requireNonNull(target);
        this.session = Objects.requireNonNull(session);
    }

    public boolean isAuthorizedAdmin() {
        User current = session.getCurrentUser();
        return current != null && current.isActive() && current.getRole() == Role.ADMINISTRATOR;
    }

    private <T> Result<T> deny() {
        return Result.fail(AccessError.UNAUTHORIZED);
    }

    @Override
    public Result<User> addStaff(String fullName, String username, String password,
                                 String phone, String email, Role role,
                                 DoctorDetails details) {
        if (!isAuthorizedAdmin()) return deny();
        return target.addStaff(fullName, username, password, phone, email, role, details);
    }

    @Override
    public Result<User> editStaff(String id, String fullName, String phone, String email) {
        if (!isAuthorizedAdmin()) return deny();
        return target.editStaff(id, fullName, phone, email);
    }

    @Override
    public Result<User> deactivateStaff(String id) {
        if (!isAuthorizedAdmin()) return deny();
        return target.deactivateStaff(id);
    }

    @Override
    public Result<User> activateStaff(String id) {
        if (!isAuthorizedAdmin()) return deny();
        return target.activateStaff(id);
    }

    @Override
    public Optional<User> findById(String id) {
        if (!isAuthorizedAdmin()) return Optional.empty();
        return target.findById(id);
    }

    @Override
    public List<User> getAllStaff() {
        if (!isAuthorizedAdmin()) return Collections.emptyList();
        return target.getAllStaff();
    }

    @Override
    public Result<Doctor> editDoctorDetails(String id, DoctorDetails details) {
        if (!isAuthorizedAdmin()) return deny();
        return target.editDoctorDetails(id, details);
    }

    @Override
    public Result<Doctor> setWorkingHours(String id, DayOfWeek day, LocalTime start, LocalTime end) {
        if (!isAuthorizedAdmin()) return deny();
        return target.setWorkingHours(id, day, start, end);
    }

    @Override
    public List<Doctor> getAllDoctors() {
        if (!isAuthorizedAdmin()) return Collections.emptyList();
        return target.getAllDoctors();
    }

    @Override
    public List<Doctor> getActiveDoctors() {
        return target.getActiveDoctors();
    }

    @Override
    public List<Doctor> getDoctorsByDepartment(String departmentId) {
        return target.getDoctorsByDepartment(departmentId);
    }
}
