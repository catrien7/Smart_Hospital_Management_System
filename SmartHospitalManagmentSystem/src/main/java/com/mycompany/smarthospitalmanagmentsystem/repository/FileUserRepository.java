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
import com.mycompany.smarthospitalmanagmentsystem.staff.User;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

public class FileUserRepository extends FileRepository<User> implements UserRepository {
    public FileUserRepository(Storage<HashMap<String, User>> storage, String fileName) {
        super(storage, fileName);
    }

    @Override public void save(User user)              { put(user.getId(), user); }
    @Override public Optional<User> findById(String id){ return get(id); }
    @Override public List<User> findAll()              { return all(); }

    @Override public boolean existsByUsername(String username) {
        if (username == null) return false;
        String wanted = username.trim();
        return all().stream().anyMatch(u -> u.getUsername().equalsIgnoreCase(wanted));
    }
}
