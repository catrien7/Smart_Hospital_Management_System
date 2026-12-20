/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.services;

import com.mycompany.smarthospitalmanagmentsystem.staff.Department;
import com.mycompany.smarthospitalmanagmentsystem.util.IdGenerator;
import com.mycompany.smarthospitalmanagmentsystem.util.Result;
import com.mycompany.smarthospitalmanagmentsystem.util.errors.DepartmentServiceError;
import com.mycompany.smarthospitalmanagmentsystem.repository.DepartmentRepository;
import java.util.Optional;
import java.util.Comparator;
import java.util.List;


/**
 *
 * @author youssra67
 */
public class DepartmentService {
    private static final List<String> DEFAULT_NAMES = List.of(
            "Cardiology", "Pediatrics", "Dermatology", "Neurology",
            "Orthopedics", "General Medicine", "Dentistry");

    private final DepartmentRepository repo;
    private final IdGenerator ids;

    public DepartmentService(DepartmentRepository repo, IdGenerator ids) {
        this.repo = repo;
        this.ids = ids;
    }

    public Result<Department> addDepartment(String name) {
        String clean = normalize(name);
        if (clean.isEmpty())            return Result.fail(DepartmentServiceError.NAME_REQUIRED);
        if (repo.existsByName(clean))   return Result.fail(DepartmentServiceError.DUPLICATE_NAME);

        Department d = new Department(ids.next("D"), clean);
        repo.save(d);
        return Result.ok(d);
    }

    public Result<Department> renameDepartment(String id, String newName) {
        if (repo.findById(id).isEmpty())
            return Result.fail(DepartmentServiceError.NOT_FOUND);

        String clean = normalize(newName);
        if (clean.isEmpty())
            return Result.fail(DepartmentServiceError.NAME_REQUIRED);

        boolean taken = repo.findAll().stream()
                .anyMatch(d -> !d.getId().equals(id) && d.getName().equalsIgnoreCase(clean));
        if (taken)
            return Result.fail(DepartmentServiceError.DUPLICATE_NAME);

        Department renamed = new Department(id, clean);
        repo.save(renamed);
        return Result.ok(renamed);
    }

    public Optional<Department> findById(String id) { return repo.findById(id); }

    public List<Department> getAllDepartments() {
        return repo.findAll().stream()
                .sorted(Comparator.comparing(Department::getName, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public void seedDefaultsIfEmpty() {
        if (!repo.findAll().isEmpty()) return;
        DEFAULT_NAMES.forEach(n -> repo.save(new Department(ids.next("D"), n)));
    }

    private String normalize(String s) { return s == null ? "" : s.trim(); }
}
