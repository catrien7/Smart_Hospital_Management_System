/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.repository;

/**
 *
 * @author youssra67
 */
import com.mycompany.smarthospitalmanagmentsystem.DataPreservation.FileHandler;
import com.mycompany.smarthospitalmanagmentsystem.DataPreservation.Storage;
import com.mycompany.smarthospitalmanagmentsystem.staff.Department;
import com.mycompany.smarthospitalmanagmentsystem.util.errors.StorageException;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class FileDepartmentRepository implements DepartmentRepository {

    private final Storage<HashMap<String, Department>> fileHandler;
    private final String fileName;
    private final Map<String, Department> departments = new LinkedHashMap<>();

    public FileDepartmentRepository(String fileName) {
        this(new FileHandler<>(), fileName);
    }

    public FileDepartmentRepository(Storage<HashMap<String, Department>> fileHandler, String fileName) {
        this.fileHandler = fileHandler;
        this.fileName = fileName;
        HashMap<String, Department> loaded = fileHandler.load(fileName);
        if (loaded != null) {
            departments.putAll(loaded);
        }
        if (departments.isEmpty()) {
            save(new Department("DEPT-01", "General Medicine"));
            save(new Department("DEPT-02", "Cardiology"));
            save(new Department("DEPT-03", "Pediatrics"));
            save(new Department("DEPT-04", "Orthopedics"));
            save(new Department("DEPT-05", "Dermatology"));
            save(new Department("DEPT-06", "Neurology"));
            save(new Department("DEPT-07", "Dentistry"));
        }
    }

    @Override
    public synchronized void save(Department department) {
        Department previous = departments.put(department.getId(), department);
        try {
            fileHandler.save(new LinkedHashMap<>(departments), fileName);
        } catch (StorageException e) {
            if (previous == null) {
                departments.remove(department.getId());
            } else {
                departments.put(department.getId(), previous);
            }
            throw e;
        }
    }

    @Override
    public synchronized Optional<Department> findById(String id) {
        return Optional.ofNullable(departments.get(id));
    }

    @Override
    public synchronized List<Department> findAll() {
        return List.copyOf(departments.values());
    }

    @Override
    public synchronized boolean existsByName(String name) {
        if (name == null) {
            return false;
        }
        String wanted = name.trim();
        return departments.values().stream()
                .anyMatch(d -> d.getName().equalsIgnoreCase(wanted));
    }
}
