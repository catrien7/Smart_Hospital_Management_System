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
import com.mycompany.smarthospitalmanagmentsystem.billing.billingDomain.Invoice;
import com.mycompany.smarthospitalmanagmentsystem.util.errors.StorageException;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class FileInvoiceRepository implements InvoiceRepository {
    private final Storage<HashMap<String, Invoice>> fileHandler;
    private final String fileName;
    private final Map<String, Invoice> invoices = new LinkedHashMap<>();

    public FileInvoiceRepository(String fileName) {
        this(new FileHandler<>(), fileName);
    }

    public FileInvoiceRepository(Storage<HashMap<String, Invoice>> fileHandler, String fileName) {
        this.fileHandler = fileHandler;
        this.fileName = fileName;
        HashMap<String, Invoice> loaded = fileHandler.load(fileName);
        if (loaded != null) invoices.putAll(loaded);
    }

    @Override
    public synchronized void save(Invoice invoice) {
        Invoice previous = invoices.put(invoice.getId(), invoice);
        try {
            fileHandler.save(new LinkedHashMap<>(invoices), fileName);
        } catch (StorageException e) {
            if (previous == null) invoices.remove(invoice.getId());
            else invoices.put(invoice.getId(), previous);
            throw e;
        }
    }

    @Override
    public synchronized Optional<Invoice> findById(String id) {
        return Optional.ofNullable(invoices.get(id));
    }

    @Override
    public synchronized List<Invoice> findAll() {
        return List.copyOf(invoices.values());
    }

    @Override
    public synchronized List<Invoice> findByPatientId(String patientId) {
        if (patientId == null) return List.of();
        return invoices.values().stream()
                .filter(i -> patientId.equals(i.getPatientId()))
                .toList();
    }
}