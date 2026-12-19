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
import com.mycompany.smarthospitalmanagmentsystem.util.errors.StorageException;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public abstract class FileRepository<T> {

    private final Storage<HashMap<String, T>> storage;
    private final String fileName;
    private final Map<String, T> items = new LinkedHashMap<>();

    protected FileRepository(Storage<HashMap<String, T>> storage, String fileName) {
        this.storage = storage;
        this.fileName = fileName;
        HashMap<String, T> loaded = storage.load(fileName);   // null on first run
        if (loaded != null) {
            items.putAll(loaded);
        }
    }

    /**
     * Add or replace. If the disk write fails, memory is rolled back and the
     * error is rethrown.
     */
    protected synchronized void put(String id, T item) {
        T previous = items.put(id, item);
        try {
            storage.save(new LinkedHashMap<>(items), fileName);
        } catch (StorageException e) {
            if (previous == null) {
                items.remove(id);
            } else {
                items.put(id, previous);
            }
            throw e;
        }
    }

    protected synchronized Optional<T> get(String id) {
        return Optional.ofNullable(items.get(id));
    }

    protected synchronized List<T> all() {
        return List.copyOf(items.values());
    }

    protected synchronized boolean drop(String id) {
        T previous = items.remove(id);
        if (previous == null) {
            return false;
        }
        try {
            storage.save(new LinkedHashMap<>(items), fileName);
        } catch (StorageException e) {
            items.put(id, previous);       // undo
            throw e;
        }
        return true;
    }
}
