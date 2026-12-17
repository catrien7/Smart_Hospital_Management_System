/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.repository;

/**
 *
 * @author youssra67
 */
import com.mycompany.smarthospitalmanagmentsystem.staff.Department;
import java.util.List;
import java.util.Optional;

public interface DepartmentRepository {
    void save(Department department);      // add or update
    Optional<Department> findById(String id);
    List<Department> findAll();
    boolean existsByName(String name);
}