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
import com.mycompany.smarthospitalmanagmentsystem.util.errors.StorageException;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class FileUserRepository implements Repository {
    private final Storage<HashMap<String, User>> storage;
    private final String fileName;
    private final Map<String, User> users = new LinkedHashMap<>();

    public FileUserRepository(Storage<HashMap<String, User>> storage, String fileName) {
        this.storage = storage;
        this.fileName = fileName;
        HashMap<String, User> loaded = storage.load(fileName);   // null on first run
        if (loaded != null) users.putAll(loaded);
    }

    @Override
    public synchronized void save(User user) {
        User previous = users.put(user.getId(), user);
        try {
            storage.save(new LinkedHashMap<>(users), fileName);
        } catch (StorageException e) {
            if (previous == null) users.remove(user.getId());     // undo, so memory matches disk
            else users.put(user.getId(), previous);
            throw e;
        }
    }

    @Override
    public synchronized Optional<User> findById(String id) {
        return Optional.ofNullable(users.get(id));
    }

    @Override
    public synchronized List<User> findAll() {
        return List.copyOf(users.values());
    }

    @Override
    public synchronized boolean existsByUsername(String username) {
        if (username == null) return false;
        String wanted = username.trim();
        return users.values().stream()
                .anyMatch(u -> u.getUsername().equalsIgnoreCase(wanted));
    }

    
}
