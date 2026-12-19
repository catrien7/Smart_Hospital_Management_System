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
import com.mycompany.smarthospitalmanagmentsystem.DataPreservation.FileHandler;
import com.mycompany.smarthospitalmanagmentsystem.util.errors.*;
import com.mycompany.smarthospitalmanagmentsystem.util.Role;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class FileUserRepository implements UserRepository {

    private final Storage<HashMap<String, User>> fileHandler;
    private final String fileName;
    private final Map<String, User> users = new LinkedHashMap<>();

    public FileUserRepository(String fileName) {
        this(new FileHandler<>(), fileName);
    }

    public FileUserRepository(Storage<HashMap<String, User>> fileHandler, String fileName) {
        this.fileHandler = fileHandler;
        this.fileName = fileName;
        HashMap<String, User> loaded = fileHandler.load(fileName);   // null on first run
        if (loaded != null) {
            users.putAll(loaded);
        }
        if (users.isEmpty()) { // or !existsByUsername("admin")
            User defaultAdmin = new User(
                    "USR-001",
                    "System Admin",
                    "admin",
                    "admin123", // or precomputed password hash if your login hashes input
                    "01000000000",
                    "admin@hospital.com",
                    Role.ADMINISTRATOR
            );
            defaultAdmin.activate();
            save(defaultAdmin);
        }
    }

    /**
     * Adds a new user, or replaces an existing one with the same ID (this is
     * also the "update").
     */
    @Override
    public synchronized void save(User user) {
        User previous = users.put(user.getId(), user);
        try {
            fileHandler.save(new LinkedHashMap<>(users), fileName);
        } catch (StorageException e) {
            if (previous == null) {
                users.remove(user.getId());     // undo, so memory matches disk
            } else {
                users.put(user.getId(), previous);
            }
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
        if (username == null) {
            return false;
        }
        String wanted = username.trim();
        return users.values().stream()
                .anyMatch(u -> u.getUsername().equalsIgnoreCase(wanted));
    }
}
