/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.services;

import com.mycompany.smarthospitalmanagmentsystem.util.repositories.InvoiceRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import com.mycompany.smarthospitalmanagmentsystem.report.reportGUI.*;
import com.mycompany.smarthospitalmanagmentsystem.util.*;
import com.mycompany.smarthospitalmanagmentsystem.util.errors.*;
import com.mycompany.smarthospitalmanagmentsystem.staff.*;
import billing.*;
 
/**
 *
 * @author youssra67
 */


public class ReportService {
    private final InvoiceRepository invoices;
    private final UserRepository users;
    private final AppointmentSource appointments;
    private final StockSource stock;
    private final QueueSource queue;
    private final PatientCounter patients;
    private final Clock clock;

    public ReportService(InvoiceRepository invoices, UserRepository users,
                         AppointmentSource appointments, StockSource stock,
                         QueueSource queue, PatientCounter patients, Clock clock) {
        this.invoices = invoices;
        this.users = users;
        this.appointments = appointments;
        this.stock = stock;
        this.queue = queue;
        this.patients = patients;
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
        List<AppointmentInfo> list = appointments.findBetween(range);

        Map<String, Integer> byStatus = new TreeMap<>();
        for (AppointmentInfo a : list) byStatus.merge(a.status(), 1, Integer::sum);

        List<List<Object>> rows = new ArrayList<>();
        byStatus.forEach((status, count) -> rows.add(List.of(status, count)));

        return new ReportResult("Appointments by status", List.of("Status", "Count"), rows,
                "Total appointments: " + list.size());
    }

    private ReportResult lowStock() {      // current state, so no date range
        List<List<Object>> rows = stock.findAll().stream()
                .filter(StockLine::isLow)
                .map(s -> List.<Object>of(s.medicationName(), s.quantity(), s.reorderThreshold()))
                .toList();
        return new ReportResult("Low-stock medication",
                List.of("Medication", "In stock", "Reorder at"), rows,
                rows.size() + " item(s) need reordering");
    }

    private ReportResult doctorSchedule(DateRange range) {
        Map<String, Long> countByDoctor = new HashMap<>();
        for (AppointmentInfo a : appointments.findBetween(range))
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

    public DashboardSnapshot dashboard() {
        DateRange today = DateRange.today(clock);
        List<AppointmentInfo> todays = appointments.findBetween(today);
        List<Invoice> all = invoices.findAll();

        BigDecimal outstanding = all.stream()
                .filter(i -> i.getStatus() != InvoiceStatus.PAID)
                .map(Invoice::getRemainingBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new DashboardSnapshot(
                patients.count(),
                todays.size(),
                queue.waitingCount(),
                countStatus(todays, "COMPLETED"),
                countStatus(todays, "CANCELLED"),
                total(paymentsIn(all, today)),
                outstanding,
                stock.findAll().stream().filter(StockLine::isLow).toList(),
                todays.stream().sorted(Comparator.comparing(AppointmentInfo::time)).toList(),
                LocalDateTime.now(clock));
    }

    // ---------- helpers ----------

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