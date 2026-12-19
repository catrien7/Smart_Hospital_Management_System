/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.repository;


import com.mycompany.smarthospitalmanagmentsystem.billing.billingDomain.*;

import java.util.List;
import java.util.Optional;

/**
 *
 * @author youssra67
 */
public interface InvoiceRepository {

    void save(Invoice invoice);

    Optional<Invoice> findById(String id);

    List<Invoice> findAll();

    List<Invoice> findByPatientId(String patientId);
}
