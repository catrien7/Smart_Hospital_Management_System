/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.util;

import java.util.HashMap;
import com.mycompany.smarthospitalmanagmentsystem.DataPreservation.Storage;
import com.mycompany.smarthospitalmanagmentsystem.util.errors.StorageException;
/**
 *
 * @author youssra67
 */



public class IdGenerator {
    private final Storage<HashMap<String, Integer>> storage;
    private final String fileName;
    private final HashMap<String, Integer> counters = new HashMap<>();

    public IdGenerator(Storage<HashMap<String, Integer>> storage, String fileName) {
        this.storage = storage;
        this.fileName = fileName;
        HashMap<String, Integer> loaded = storage.load(fileName);   // null on first run
        if (loaded != null) counters.putAll(loaded);
    }

    public synchronized String next(String prefix) {
        int previous = counters.getOrDefault(prefix, 0);
        counters.put(prefix, previous + 1);
        try {
            storage.save(new HashMap<>(counters), fileName);
        } catch (StorageException e) {
            counters.put(prefix, previous);      // undo, so the counter matches the disk
            throw e;
        }
        return String.format("%s-%03d", prefix, previous + 1);   // D-001, U-012, INV-004
    }
}