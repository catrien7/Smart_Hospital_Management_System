/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.repository;

/**
 *
 * @author youssra67
 */
import com.mycompany.smarthospitalmanagmentsystem.DataPreservation.Storage;
import com.mycompany.smarthospitalmanagmentsystem.staff.Department;
import com.mycompany.smarthospitalmanagmentsystem.util.errors.StorageException;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class FileDepartmentRepository implements DepartmentRepository {
    private final Storage<HashMap<String, Department>> storage;
    private final String fileName;
    private final Map<String, Department> departments = new LinkedHashMap<>();

    public FileDepartmentRepository(Storage<HashMap<String, Department>> storage, String fileName) {
        this.storage = storage;
        this.fileName = fileName;
        HashMap<String, Department> loaded = storage.load(fileName);
        if (loaded != null) departments.putAll(loaded);
    }

    @Override
    public synchronized void save(Department department) {
        Department previous = departments.put(department.getId(), department);
        try {
            storage.save(new LinkedHashMap<>(departments), fileName);
        } catch (StorageException e) {
            if (previous == null) departments.remove(department.getId());
            else departments.put(department.getId(), previous);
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
        if (name == null) return false;
        String wanted = name.trim();
        return departments.values().stream()
                .anyMatch(d -> d.getName().equalsIgnoreCase(wanted));
    }
}
