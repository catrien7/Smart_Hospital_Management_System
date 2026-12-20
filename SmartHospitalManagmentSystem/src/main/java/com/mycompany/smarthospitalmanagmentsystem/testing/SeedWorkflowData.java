package com.mycompany.smarthospitalmanagmentsystem.testing;

import com.mycompany.smarthospitalmanagmentsystem.DataPreservation.FileHandler;
import com.mycompany.smarthospitalmanagmentsystem.billing.billingDomain.Invoice;
import com.mycompany.smarthospitalmanagmentsystem.billing.billingDomain.InvoiceItem;
import com.mycompany.smarthospitalmanagmentsystem.billing.billingDomain.ItemType;
import com.mycompany.smarthospitalmanagmentsystem.billing.billingDomain.PaymentMethod;
import com.mycompany.smarthospitalmanagmentsystem.domain.appointment.Appointment;
import com.mycompany.smarthospitalmanagmentsystem.repository.InvoiceRepository;
import com.mycompany.smarthospitalmanagmentsystem.repository.FileInvoiceRepository;
import com.mycompany.smarthospitalmanagmentsystem.repository.patientsRepositry;
import com.mycompany.smarthospitalmanagmentsystem.repository.appointment.AppointmentRepository;
import com.mycompany.smarthospitalmanagmentsystem.repository.appointment.FileAppointmentRepository;
import com.mycompany.smarthospitalmanagmentsystem.services.BillingService;
import com.mycompany.smarthospitalmanagmentsystem.util.IdGenerator;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Adds fictional appointment and billing records for local testing.
 *
 * Run this only with test/development data. It does not delete existing data.
 * It skips appointment IDs already present and skips patients who already
 * have an invoice, so rerunning it will not intentionally duplicate records.
 */
public final class SeedWorkflowData {
    private static final String DOCTOR_ID = "DOC-001";

    private SeedWorkflowData() { }

    public static void main(String[] args) {
        patientsRepositry patients = new patientsRepositry();
        AppointmentRepository appointments = new FileAppointmentRepository();
        InvoiceRepository invoices =
                new FileInvoiceRepository("data/invoices/invoices.ser");

        int appointmentsAdded = seedAppointments(appointments, patients);
        int invoicesAdded = seedInvoices(invoices, patients);

        System.out.println("\n===== TEST WORKFLOW DATA =====");
        System.out.println("Appointments added: " + appointmentsAdded);
        System.out.println("Total appointments: " + appointments.findAll().size());
        System.out.println("Invoices added: " + invoicesAdded);
        System.out.println("Total invoices: " + invoices.findAll().size());
        System.out.println("Use doctor ID " + DOCTOR_ID + " for the seeded appointments.");
        System.out.println("================================\n");
    }

    private static int seedAppointments(
            AppointmentRepository repository,
            patientsRepositry patients) {

        // Determine the next appointment number to avoid colliding with
        // appointments already saved in appointments.dat.
        int nextNumber = repository.findAll().stream()
                .map(Appointment::getId)
                .filter(id -> id != null && id.matches("APT-\\d+"))
                .mapToInt(id -> Integer.parseInt(id.substring(4)) + 1)
                .max()
                .orElse(0);

        Appointment.setNoOfApp(nextNumber);

        String[] patientIds = {
            "TST-P002", "TST-P003", "TST-P004",
            "TST-P005", "TST-P006", "TST-P007"
        };

        int added = 0;
        LocalDateTime base = LocalDateTime.now()
                .plusDays(1)
                .withHour(9).withMinute(0).withSecond(0).withNano(0);

        for (int i = 0; i < patientIds.length; i++) {
            String patientId = patientIds[i];

            if (patients.findById(patientId).isEmpty()) {
                System.out.println("Skipped appointment: missing patient " + patientId);
                continue;
            }

            // Keep the seed operation repeatable for the same patient/date.
            LocalDateTime dateTime = base.plusDays(i).plusMinutes((i % 3) * 60L);
            boolean alreadySeeded = repository.findByPatientId(patientId).stream()
                    .anyMatch(a -> a.getDoctorId().equals(DOCTOR_ID)
                            && a.getDateTime().equals(dateTime));

            if (alreadySeeded) {
                continue;
            }

            Appointment appointment =
                    new Appointment(patientId, DOCTOR_ID, dateTime, 30);
            repository.save(appointment);
            added++;

            System.out.println("Added appointment " + appointment.getId()
                    + " for " + patientId + " at " + dateTime);
        }
        return added;
    }

    private static int seedInvoices(
            InvoiceRepository invoices,
            patientsRepositry patients) {

        IdGenerator ids = new IdGenerator(
                new FileHandler<>(),
                "data/id-counters.ser"
        );

        BillingService billing = new BillingService(
                invoices,
                patients,
                ids,
                Clock.systemDefaultZone()
        );

        String[] patientIds = {
            "TST-P001", "TST-P002", "TST-P003",
            "TST-P004", "TST-P005", "TST-P006"
        };

        int added = 0;

        for (int i = 0; i < patientIds.length; i++) {
            String patientId = patientIds[i];

            if (patients.findById(patientId).isEmpty()) {
                System.out.println("Skipped invoice: missing patient " + patientId);
                continue;
            }

            if (!invoices.findByPatientId(patientId).isEmpty()) {
                System.out.println("Skipped invoice: patient already has an invoice "
                        + patientId);
                continue;
            }

            List<InvoiceItem> items = List.of(
                    new InvoiceItem(
                            "Consultation fee",
                            ItemType.CONSULTATION,
                            new BigDecimal("250.00"),
                            1
                    ),
                    new InvoiceItem(
                            "Laboratory service",
                            ItemType.SERVICE,
                            new BigDecimal("150.00"),
                            1
                    )
            );

            var result = billing.generateInvoice(
                    patientId,
                    null,       // No consultation is linked to these sample invoices.
                    items,
                    null        // No discount.
            );

            if (!result.isOk()) {
                System.out.println("Could not create invoice for " + patientId
                        + ": " + result.getError());
                continue;
            }

            Invoice invoice = result.getValue();
            added++;
            System.out.println("Added invoice " + invoice.getId()
                    + " for " + patientId + ", total = " + invoice.getTotal());

            // Give alternating invoices a partial payment so the billing
            // screen contains both unpaid and partially-paid examples.
            if (i % 2 == 1) {
                var paymentResult = billing.recordPayment(
                        invoice.getId(),
                        new BigDecimal("100.00"),
                        PaymentMethod.CASH
                );

                if (!paymentResult.isOk()) {
                    System.out.println("Invoice created, but sample payment failed: "
                            + paymentResult.getError());
                }
            }
        }
        return added;
    }
}
