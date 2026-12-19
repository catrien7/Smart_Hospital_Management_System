/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.services;

import com.mycompany.smarthospitalmanagmentsystem.billing.Payment;
import com.mycompany.smarthospitalmanagmentsystem.billing.Invoice;
import com.mycompany.smarthospitalmanagmentsystem.repository.InvoiceRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import com.mycompany.smarthospitalmanagmentsystem.report.reportGUI.*;
import com.mycompany.smarthospitalmanagmentsystem.util.*;
import com.mycompany.smarthospitalmanagmentsystem.util.errors.*;
import com.mycompany.smarthospitalmanagmentsystem.staff.*;
import com.mycompany.smarthospitalmanagmentsystem.repository.UserRepository;
import com.mycompany.smarthospitalmanagmentsystem.repository.*;
import com.mycompany.smarthospitalmanagmentsystem.domain.pharmacy.Medication;
import com.mycompany.smarthospitalmanagmentsystem.billing.invoiceState.InvoiceStatusEnum;

import java.util.function.*;
import java.util.List;

/**
 *
 * @author youssra67
 */


/**
 * Builds the four reports and the dashboard. Reads only, never writes.
 *
 * Appointments and the waiting queue come in as plain functions until that module
 * exists. When it does, replace them with its real repository.
 */
public class ReportService {
    private final InvoiceRepository invoices;
    private final UserRepository users;
    private final MedicationRepository medications;
    private final patientsRepositry patients;
    private final Function<DateRange, List<AppointmentInfo>> appointments;
    private final IntSupplier waitingCount;
    private final Clock clock;

    public ReportService(InvoiceRepository invoices, UserRepository users,
                         MedicationRepository medications, patientsRepositry patients,
                         Function<DateRange, List<AppointmentInfo>> appointments,
                         IntSupplier waitingCount, Clock clock) {
        this.invoices = invoices;
        this.users = users;
        this.medications = medications;
        this.patients = patients;
        this.appointments = appointments;
        this.waitingCount = waitingCount;
        this.clock = clock;
    }

    // ---------- reports ----------

    public Result<ReportResult> run(ReportType type, DateRange range) {
        if (type == null || range == null) return Result.fail(ReportError.INVALID_RANGE);
        return Result.ok(switch (type) {
            case REVENUE         -> revenue(range);
            case APPOINTMENTS    -> appointmentsByStatus(range);
            case LOW_STOCK       -> lowStock();
            case DOCTOR_SCHEDULE -> doctorSchedule(range);
        });
    }

    private ReportResult revenue(DateRange range) {
        List<Payment> payments = paymentsIn(invoices.findAll(), range);

        Map<LocalDate, List<Payment>> byDay = new TreeMap<>();
        for (Payment p : payments)
            byDay.computeIfAbsent(p.getPaidAt().toLocalDate(), d -> new ArrayList<>()).add(p);

        List<List<Object>> rows = new ArrayList<>();
        byDay.forEach((day, list) -> rows.add(List.of(day, list.size(), total(list))));

        return new ReportResult("Revenue", List.of("Date", "Payments", "Amount"), rows,
                "Total revenue: " + total(payments).setScale(2));
    }

    private ReportResult appointmentsByStatus(DateRange range) {
        List<AppointmentInfo> list = appointments.apply(range);

        Map<String, Integer> byStatus = new TreeMap<>();
        for (AppointmentInfo a : list) byStatus.merge(a.status(), 1, Integer::sum);

        List<List<Object>> rows = new ArrayList<>();
        byStatus.forEach((status, count) -> rows.add(List.of(status, count)));

        return new ReportResult("Appointments by status", List.of("Status", "Count"), rows,
                "Total appointments: " + list.size());
    }

    private ReportResult lowStock() {      // current state, so no date range
        List<List<Object>> rows = lowStockMedications().stream()
                .map(m -> List.<Object>of(m.getName(), m.getQuantityInStock(), m.getReorderLevel()))
                .toList();
        return new ReportResult("Low-stock medication",
                List.of("Medication", "In stock", "Reorder at"), rows,
                rows.size() + " item(s) need reordering");
    }

    private ReportResult doctorSchedule(DateRange range) {
        Map<String, Long> countByDoctor = new HashMap<>();
        for (AppointmentInfo a : appointments.apply(range))
            countByDoctor.merge(a.doctorId(), 1L, Long::sum);

        List<List<Object>> rows = users.findAll().stream()
                .filter(u -> u instanceof Doctor && u.isActive())
                .map(u -> (Doctor) u)
                .sorted(Comparator.comparing(Doctor::getFullName, String.CASE_INSENSITIVE_ORDER))
                .map(d -> List.<Object>of(d.getFullName(), d.getSpecialty(),
                        d.getSchedule().size() + " day(s)/week",
                        countByDoctor.getOrDefault(d.getId(), 0L)))
                .toList();

        return new ReportResult("Doctor schedule",
                List.of("Doctor", "Specialty", "Working days", "Appointments"), rows,
                rows.size() + " active doctor(s)");
    }

    // ---------- dashboard ----------

    /** Recalculated from real data every time it is called. */
    public DashboardSnapshot dashboard() {
        DateRange today = DateRange.today(clock);
        List<AppointmentInfo> todays = appointments.apply(today);
        List<Invoice> all = invoices.findAll();

        BigDecimal outstanding = all.stream()
                .filter(i -> i.getStatus() != InvoiceStatusEnum.PAID)
                .map(Invoice::getRemainingBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new DashboardSnapshot(
                patients.count(),
                todays.size(),
                waitingCount.getAsInt(),
                countStatus(todays, "COMPLETED"),
                countStatus(todays, "CANCELLED"),
                total(paymentsIn(all, today)),
                outstanding,
                lowStockMedications(),
                todays.stream().sorted(Comparator.comparing(AppointmentInfo::time)).toList(),
                LocalDateTime.now(clock));
    }

    // ---------- helpers ----------

    private List<Medication> lowStockMedications() {
        return medications.findAll().stream()
                .filter(m -> m.isActive() && m.isLowStock())
                .toList();
    }

    /** Payments actually received inside the range (cash basis). */
    private List<Payment> paymentsIn(List<Invoice> list, DateRange range) {
        return list.stream()
                .flatMap(i -> i.getPayments().stream())
                .filter(p -> range.contains(p.getPaidAt()))
                .toList();
    }

    private BigDecimal total(List<Payment> payments) {
        return payments.stream().map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private int countStatus(List<AppointmentInfo> list, String status) {
        return (int) list.stream().filter(a -> a.status().equals(status)).count();
    }
}