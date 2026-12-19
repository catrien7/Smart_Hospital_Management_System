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

public class FileDepartmentRepository extends FileRepository<Department> implements DepartmentRepository {
    public FileDepartmentRepository(Storage<HashMap<String, Department>> storage, String fileName) {
        super(storage, fileName);
    }

    @Override public void save(Department d)                { put(d.getId(), d); }
    @Override public Optional<Department> findById(String id){ return get(id); }
    @Override public List<Department> findAll()             { return all(); }

    @Override public boolean existsByName(String name) {
        if (name == null) return false;
        String wanted = name.trim();
        return all().stream().anyMatch(d -> d.getName().equalsIgnoreCase(wanted));
    }
}