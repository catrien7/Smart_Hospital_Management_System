package com.mycompany.smarthospitalmanagmentsystem.repository;

import java.util.List;
import java.util.Optional;

import com.mycompany.smarthospitalmanagmentsystem.staff.User;


public interface Repository {
    void save(User user);                  // add or update (doctors are users too)
    Optional<User> findById(String id);
    List<User> findAll();
    boolean existsByUsername(String username);
}
