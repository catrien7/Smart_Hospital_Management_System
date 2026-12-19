/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.repository;

import com.mycompany.smarthospitalmanagmentsystem.DataPreservation.Storage;
import com.mycompany.smarthospitalmanagmentsystem.billing.billingDomain.Invoice;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

/**
 *
 * @author youssra67
 */
public class FileInvoiceRepository extends FileRepository<Invoice> implements InvoiceRepository {

    public FileInvoiceRepository(Storage<HashMap<String, Invoice>> storage, String fileName) {
        super(storage, fileName);
    }

    @Override
    public void save(Invoice i) {
        put(i.getId(), i);
    }

    @Override
    public Optional<Invoice> findById(String id) {
        return get(id);
    }

    @Override
    public List<Invoice> findAll() {
        return all();
    }

    @Override
    public List<Invoice> findByPatientId(String patientId) {
        if (patientId == null) {
            return List.of();
        }
        return all().stream().filter(i -> patientId.equals(i.getPatientId())).toList();
    }
}
