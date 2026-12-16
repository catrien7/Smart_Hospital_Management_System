/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package services;

import util.errors.DoctorServiceError;
import util.*;
import staff.*;
import java.util.Optional;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;

/**
 *
 * @author youssra67
 */
public class DoctorService {
    private final UserRepository users;
    private final DepartmentRepository departments;
    private final PasswordHasher hasher;
    private final IdGenerator ids;

    public DoctorService(UserRepository users, DepartmentRepository departments,
                         PasswordHasher hasher, IdGenerator ids) {
        this.users = users;
        this.departments = departments;
        this.hasher = hasher;
        this.ids = ids;
    }

    public Result<Doctor> addDoctor(String fullName, String username, String password,
                                    String phone, String email, String departmentId,
                                    String specialty, BigDecimal fee, int slotMinutes) {
        if (isBlank(fullName))   return Result.fail(DoctorServiceError.NAME_REQUIRED);
        if (isBlank(username))   return Result.fail(DoctorServiceError.USERNAME_REQUIRED);
        if (users.existsByUsername(username.trim()))
                                 return Result.fail(DoctorServiceError.USERNAME_TAKEN);
        if (isBlank(password))   return Result.fail(DoctorServiceError.PASSWORD_REQUIRED);
        Result<Void> rest = validateDoctorFields(departmentId, specialty, fee, slotMinutes);
        if (!rest.isOk())        return Result.fail(rest.getError());

        Doctor d = new Doctor(ids.next("U"), fullName.trim(), username.trim(),
                hasher.hash(password), phone, email,
                departmentId, specialty.trim(), fee, slotMinutes);
        users.save(d);
        return Result.ok(d);
    }

    public Result<Doctor> editDoctor(String id, String fullName, String phone, String email,
                                     String departmentId, String specialty,
                                     BigDecimal fee, int slotMinutes) {
        Optional<Doctor> found = findDoctor(id);
        if (found.isEmpty())     return Result.fail(DoctorServiceError.NOT_FOUND);
        if (isBlank(fullName))   return Result.fail(DoctorServiceError.NAME_REQUIRED);
        Result<Void> rest = validateDoctorFields(departmentId, specialty, fee, slotMinutes);
        if (!rest.isOk())        return Result.fail(rest.getError());

        Doctor copy = found.get().copy();
        copy.setFullName(fullName.trim());
        copy.setPhone(phone);
        copy.setEmail(email);
        copy.setDepartmentId(departmentId);
        copy.setSpecialty(specialty.trim());
        copy.setConsultationFee(fee);
        copy.setSlotMinutes(slotMinutes);
        users.save(copy);
        return Result.ok(copy);
    }

    public Result<Doctor> deactivateDoctor(String id) {
        return changeActive(id, false);
    }

    public Result<Doctor> activateDoctor(String id) {
        return changeActive(id, true);
    }

    public Result<Doctor> setWorkingHours(String id, DayOfWeek day,
                                          LocalTime start, LocalTime end) {
        Optional<Doctor> found = findDoctor(id);
        if (found.isEmpty())          return Result.fail(DoctorServiceError.NOT_FOUND);
        if (!start.isBefore(end))     return Result.fail(DoctorServiceError.INVALID_HOURS);

        Doctor copy = found.get().copy();
        copy.setWorkingHours(day, new WorkingHours(start, end));
        users.save(copy);
        return Result.ok(copy);
    }

    public Optional<Doctor> findById(String id) { return findDoctor(id); }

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

    // ---- helpers ----

    private Result<Doctor> changeActive(String id, boolean active) {
        Optional<Doctor> found = findDoctor(id);
        if (found.isEmpty()) return Result.fail(DoctorServiceError.NOT_FOUND);

        Doctor copy = found.get().copy();
        if (active) copy.activate(); else copy.deactivate();
        users.save(copy);
        return Result.ok(copy);
    }

    private Optional<Doctor> findDoctor(String id) {
        return users.findById(id)
                .filter(u -> u instanceof Doctor)
                .map(u -> (Doctor) u);
    }

    private Result<Void> validateDoctorFields(String departmentId, String specialty,
                                              BigDecimal fee, int slotMinutes) {
        if (departmentId == null || departments.findById(departmentId).isEmpty())
            return Result.fail(DoctorServiceError.DEPARTMENT_NOT_FOUND);
        if (isBlank(specialty))
            return Result.fail(DoctorServiceError.SPECIALTY_REQUIRED);
        if (fee == null || fee.signum() <= 0)
            return Result.fail(DoctorServiceError.INVALID_FEE);
        if (slotMinutes < 5 || slotMinutes > 120)
            return Result.fail(DoctorServiceError.INVALID_SLOT);
        return Result.ok(null);
    }

    private boolean isBlank(String s) { return s == null || s.isBlank(); }
}
