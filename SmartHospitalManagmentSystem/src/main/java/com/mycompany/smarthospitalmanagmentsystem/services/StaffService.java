/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.services;

import com.mycompany.smarthospitalmanagmentsystem.util.errors.ErrorCode;
import com.mycompany.smarthospitalmanagmentsystem.util.errors.StaffError;
import com.mycompany.smarthospitalmanagmentsystem.validation.passwordHasher;
import com.mycompany.smarthospitalmanagmentsystem.util.IdGenerator;
import com.mycompany.smarthospitalmanagmentsystem.util.WorkingHours;
import com.mycompany.smarthospitalmanagmentsystem.util.PasswordHasher;
import com.mycompany.smarthospitalmanagmentsystem.util.Result;
import com.mycompany.smarthospitalmanagmentsystem.util.Role;
import com.mycompany.smarthospitalmanagmentsystem.staff.Doctor;
import com.mycompany.smarthospitalmanagmentsystem.staff.DoctorDetails;
import com.mycompany.smarthospitalmanagmentsystem.staff.User;
import com.mycompany.smarthospitalmanagmentsystem.repository.*;
import java.util.Optional;
import java.util.List;
import java.util.Comparator;
import java.time.DayOfWeek;
import java.time.LocalTime;

/**
 *
 * @author youssra67
 */
  

    public class StaffService {

        private final UserRepository users;
        private final DepartmentRepository departments;
        //private final PasswordHasher hasher;
        private final passwordHasher hasher;
        private final IdGenerator ids;

        public StaffService(UserRepository users, DepartmentRepository departments,
                passwordHasher hasher, IdGenerator ids) {
            this.users = users;
            this.departments = departments;
            this.hasher = hasher;
            this.ids = ids;
        }
        // ---------- any role ----------

        public Result<User> addStaff(String fullName, String username, String password,
                String phone, String email, Role role,
                DoctorDetails details) {
            if (isBlank(fullName)) {
                return Result.fail(StaffError.NAME_REQUIRED);
            }
            if (isBlank(username)) {
                return Result.fail(StaffError.USERNAME_REQUIRED);
            }
            if (users.existsByUsername(username.trim())) {
                return Result.fail(StaffError.USERNAME_TAKEN);
            }
            if (isBlank(password)) {
                return Result.fail(StaffError.PASSWORD_REQUIRED);
            }
            if (role == null) {
                return Result.fail(StaffError.ROLE_REQUIRED);
            }

            User created;
            if (role == Role.DOCTOR) {
                if (details == null) {
                    return Result.fail(StaffError.DOCTOR_DETAILS_REQUIRED);
                }
                ErrorCode bad = validateDetails(details);
                if (bad != null) {
                    return Result.fail(bad);
                }
                created = new Doctor(ids.next("U"), fullName.trim(), username.trim(),
                        hasher.hashPassword(password), phone, email, details.departmentId(),
                        details.specialty().trim(), details.fee(), details.slotMinutes());
            } else {
                if (details != null) {
                    return Result.fail(StaffError.DETAILS_NOT_ALLOWED);
                }
                created = new User(ids.next("U"), fullName.trim(), username.trim(),
                        hasher.hashPassword(password), phone, email, role);
            }
            users.save(created);
            return Result.ok(created);
        }

        public Result<User> editStaff(String id, String fullName, String phone, String email) {
            Optional<User> found = users.findById(id);
            if (found.isEmpty()) {
                return Result.fail(StaffError.NOT_FOUND);
            }
            if (isBlank(fullName)) {
                return Result.fail(StaffError.NAME_REQUIRED);
            }

            User copy = found.get().copy();
            copy.setFullName(fullName.trim());
            copy.setPhone(phone);
            copy.setEmail(email);
            users.save(copy);
            return Result.ok(copy);
        }

        public Result<User> deactivateStaff(String id) {
            return changeActive(id, false);
        }

        public Result<User> activateStaff(String id) {
            return changeActive(id, true);
        }

        public Optional<User> findById(String id) {
            return users.findById(id);
        }

        public List<User> getAllStaff() {
            return sorted(users.findAll());
        }

        // only doctors
        public Result<Doctor> editDoctorDetails(String id, DoctorDetails details) {
            Optional<Doctor> found = findDoctor(id);
            if (found.isEmpty()) {
                return Result.fail(StaffError.NOT_A_DOCTOR);
            }
            ErrorCode bad = validateDetails(details);
            if (bad != null) {
                return Result.fail(bad);
            }

            Doctor copy = found.get().copy();
            copy.setDepartmentId(details.departmentId());
            copy.setSpecialty(details.specialty().trim());
            copy.setConsultationFee(details.fee());
            copy.setSlotMinutes(details.slotMinutes());
            users.save(copy);
            return Result.ok(copy);
        }

        public Result<Doctor> setWorkingHours(String id, DayOfWeek day,
                LocalTime start, LocalTime end) {
            Optional<Doctor> found = findDoctor(id);
            if (found.isEmpty()) {
                return Result.fail(StaffError.NOT_A_DOCTOR);
            }
            if (!start.isBefore(end)) {
                return Result.fail(StaffError.INVALID_HOURS);
            }

            Doctor copy = found.get().copy();
            copy.setWorkingHours(day, new WorkingHours(start, end));
            users.save(copy);
            return Result.ok(copy);
        }

        public List<Doctor> getAllDoctors() {
            return users.findAll().stream()
                    .filter(u -> u instanceof Doctor)
                    .map(u -> (Doctor) u)
                    .sorted(Comparator.comparing(Doctor::getFullName, String.CASE_INSENSITIVE_ORDER))
                    .toList();
        }

        public List<Doctor> getActiveDoctors() {
            return getAllDoctors().stream().filter(Doctor::isActive).toList();
        }

        public List<Doctor> getDoctorsByDepartment(String departmentId) {
            return getActiveDoctors().stream()
                    .filter(d -> d.getDepartmentId().equals(departmentId))
                    .toList();
        }
    

    // ---------- helpers ----------
    private Result<User> changeActive(String id, boolean active) {
        Optional<User> found = users.findById(id);
        if (found.isEmpty()) {
            return Result.fail(StaffError.NOT_FOUND);
        }
        User copy = found.get().copy();
        if (active) {
            copy.activate();
        } else {
            copy.deactivate();
        }
        users.save(copy);
        return Result.ok(copy);
    }

    private Optional<Doctor> findDoctor(String id) {
        return users.findById(id).filter(u -> u instanceof Doctor).map(u -> (Doctor) u);
    }

    /**
     * Returns null when everything is valid, otherwise the error code.
     */
    private ErrorCode validateDetails(DoctorDetails d) {
        if (d.departmentId() == null || departments.findById(d.departmentId()).isEmpty()) {
            return StaffError.DEPARTMENT_NOT_FOUND;
        }
        if (isBlank(d.specialty())) {
            return StaffError.SPECIALTY_REQUIRED;
        }
        if (d.fee() == null || d.fee().signum() <= 0) {
            return StaffError.INVALID_FEE;
        }
        if (d.slotMinutes() < 5 || d.slotMinutes() > 120) {
            return StaffError.INVALID_SLOT;
        }
        return null;
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private List<User> sorted(List<User> list) {
        return list.stream()
                .sorted(Comparator.comparing(User::getFullName, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }
}
