/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author youssra67
 */



import com.mycompany.smarthospitalmanagmentsystem.billing.billingDomain.*;
import com.mycompany.smarthospitalmanagmentsystem.DataPreservation.FileHandler;
import com.mycompany.smarthospitalmanagmentsystem.DataPreservation.Storage;
import com.mycompany.smarthospitalmanagmentsystem.billing.discount.DiscountStrategy;
import com.mycompany.smarthospitalmanagmentsystem.billing.invoiceState.InvoiceStatusEnum;
import com.mycompany.smarthospitalmanagmentsystem.domain.pharmacy.Medication;
import com.mycompany.smarthospitalmanagmentsystem.report.reportGUI.AppointmentInfo;
import com.mycompany.smarthospitalmanagmentsystem.report.reportGUI.DashboardSnapshot;
import com.mycompany.smarthospitalmanagmentsystem.report.reportGUI.DateRange;
import com.mycompany.smarthospitalmanagmentsystem.report.reportGUI.ReportResult;
import com.mycompany.smarthospitalmanagmentsystem.report.reportGUI.ReportType;
import com.mycompany.smarthospitalmanagmentsystem.repository.*;
import com.mycompany.smarthospitalmanagmentsystem.domain.people.Patient.Patient;
import com.mycompany.smarthospitalmanagmentsystem.services.BillingService;
import com.mycompany.smarthospitalmanagmentsystem.services.DepartmentService;
import com.mycompany.smarthospitalmanagmentsystem.services.ReportService;
import com.mycompany.smarthospitalmanagmentsystem.services.StaffService;
import com.mycompany.smarthospitalmanagmentsystem.staff.Department;
import com.mycompany.smarthospitalmanagmentsystem.staff.Doctor;
import com.mycompany.smarthospitalmanagmentsystem.staff.DoctorDetails;
import com.mycompany.smarthospitalmanagmentsystem.staff.User;
import com.mycompany.smarthospitalmanagmentsystem.util.IdGenerator;
import com.mycompany.smarthospitalmanagmentsystem.util.PlainTextPasswordHasher;
import com.mycompany.smarthospitalmanagmentsystem.util.Result;
import com.mycompany.smarthospitalmanagmentsystem.util.Role;
import com.mycompany.smarthospitalmanagmentsystem.util.errors.*;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.function.Function;
import java.util.function.IntSupplier;

/**
 * Composition root: the only place that knows the concrete classes.
 * After wiring, it runs a console smoke test of everything written so far.
 *
 * Run normally to test. Run twice to prove persistence (the "Loaded from disk" line
 * should show data on the second run). Run with the argument --reset to wipe data/ first.
 */
public class BackEndTest {

    private static final String DATA = "data/";
    private static final String USERS_FILE = DATA + "users.ser";
    private static final String INVOICES_FILE = DATA + "invoices.ser";

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("--reset")) resetData();

        // ---------- repositories ----------
        UserRepository userRepo =
                new FileUserRepository(new FileHandler<>(), USERS_FILE);
        DepartmentRepository departmentRepo =
                new FileDepartmentRepository(new FileHandler<>(), DATA + "departments.ser");
        InvoiceRepository invoiceRepo =
                new FileInvoiceRepository(new FileHandler<>(), INVOICES_FILE);
        MedicationRepository medicationRepo = new MedicationRepository();   // memory only for now
        patientsRepositry patientRepo = new patientsRepositry();
        patientRepo.loadPatients();

        // ---------- shared pieces ----------
        Clock clock = Clock.systemDefaultZone();
        IdGenerator ids = new IdGenerator(new FileHandler<>(), DATA + "ids.ser");

        // ---------- services ----------
        DepartmentService departments = new DepartmentService(departmentRepo, ids);
        StaffService staff = new StaffService(userRepo, departmentRepo, new PlainTextPasswordHasher(), ids);
        BillingService billing = new BillingService(invoiceRepo, patientRepo, ids, clock);

        Function<DateRange, List<AppointmentInfo>> appointments = range -> List.of();  // until appointments exist
        IntSupplier waiting = () -> 0;                                                  // until the queue exists
        ReportService reports = new ReportService(invoiceRepo, userRepo, medicationRepo,
                patientRepo, appointments, waiting, clock);

        // ---------- startup data ----------
        System.out.println("Loaded from disk: users=" + userRepo.findAll().size()
                + ", departments=" + departmentRepo.findAll().size()
                + ", invoices=" + invoiceRepo.findAll().size());
        seed(departments, staff, userRepo, medicationRepo);

        // ---------- smoke test ----------
        testDepartments(departments);
        String doctorId = testStaff(staff, departments);
        testBilling(billing, patientRepo);
        testReports(reports, clock);
        testSaveFailure(patientRepo, ids, clock);
        staff.deactivateStaff(doctorId);   // keep the doctor list tidy between runs

        System.out.println();
        System.out.println("==== " + passed + " passed, " + failed + " failed ====");
        if (failed > 0) System.exit(1);
    }

    // ------------------------------------------------------------------ seeding

    private static void seed(DepartmentService departments, StaffService staff,
                             UserRepository userRepo, MedicationRepository medicationRepo) {
        departments.seedDefaultsIfEmpty();

        boolean hasAdmin = userRepo.findAll().stream().anyMatch(u -> u.getRole() == Role.ADMINISTRATOR);
        if (!hasAdmin) {
            Result<User> admin = staff.addStaff("System Administrator", "admin", "admin123",
                    "0000000000", "admin@hospital.local", Role.ADMINISTRATOR, null);
            System.out.println("Default admin created (admin / admin123): " + admin.isOk());
        }

        if (medicationRepo.findAll().isEmpty()) {
            medicationRepo.save(new Medication("MED-001", "Paracetamol", "500mg", "Tablet",
                    "Every 8 hours", 5.0, 100, 20, true, "After food"));
            medicationRepo.save(new Medication("MED-002", "Amoxicillin", "250mg", "Capsule",
                    "Every 12 hours", 12.5, 8, 10, true, "Finish the course"));      // low
            medicationRepo.save(new Medication("MED-003", "Ibuprofen", "400mg", "Tablet",
                    "Every 8 hours", 7.0, 10, 10, true, "With food"));                // exactly at threshold: low
        }
    }

    // ------------------------------------------------------------------ departments

    private static void testDepartments(DepartmentService departments) {
        section("Departments");
        check("at least 7 departments exist", departments.getAllDepartments().size() >= 7);

        Result<Department> dup = departments.addDepartment("  cardiology ");
        check("duplicate name rejected, ignoring case and spaces",
                !dup.isOk() && dup.getError() == DepartmentServiceError.DUPLICATE_NAME);

        Result<Department> blank = departments.addDepartment("   ");
        check("blank name rejected",
                !blank.isOk() && blank.getError() == DepartmentServiceError.NAME_REQUIRED);

        Result<Department> rename = departments.renameDepartment("D-999", "Anything");
        check("renaming an unknown department fails",
                !rename.isOk() && rename.getError() == DepartmentServiceError.NOT_FOUND);
    }

    // ------------------------------------------------------------------ staff

    /** Returns the ID of the test doctor. */
    private static String testStaff(StaffService staff, DepartmentService departments) {
        section("Staff and doctors");
        String run = String.valueOf(System.currentTimeMillis());
        String deptId = departments.getAllDepartments().get(0).getId();

        Result<User> pharmacist = staff.addStaff("Test Pharmacist", "pharm" + run, "pw",
                "0100", "p@x.com", Role.PHARMACIST, null);
        check("pharmacist created", pharmacist.isOk());

        Result<User> dupUser = staff.addStaff("Other", ("PHARM" + run), "pw",
                "0100", "o@x.com", Role.ACCOUNTANT, null);
        check("duplicate username rejected, ignoring case",
                !dupUser.isOk() && dupUser.getError() == StaffError.USERNAME_TAKEN);

        Result<User> noDetails = staff.addStaff("Dr No Details", "nd" + run, "pw",
                "0100", "n@x.com", Role.DOCTOR, null);
        check("doctor without details rejected",
                !noDetails.isOk() && noDetails.getError() == StaffError.DOCTOR_DETAILS_REQUIRED);

        Result<User> extra = staff.addStaff("Pharm With Details", "pd" + run, "pw", "0100", "e@x.com",
                Role.PHARMACIST, new DoctorDetails(deptId, "X", new BigDecimal("100"), 30));
        check("details not allowed for a non-doctor",
                !extra.isOk() && extra.getError() == StaffError.DETAILS_NOT_ALLOWED);

        check("fee of zero rejected", staff.addStaff("Dr Fee", "fee" + run, "pw", "0100", "f@x.com",
                Role.DOCTOR, new DoctorDetails(deptId, "X", BigDecimal.ZERO, 30)).getError()
                == StaffError.INVALID_FEE);
        check("slot of 4 minutes rejected", staff.addStaff("Dr Slot", "slot" + run, "pw", "0100", "s@x.com",
                Role.DOCTOR, new DoctorDetails(deptId, "X", new BigDecimal("100"), 4)).getError()
                == StaffError.INVALID_SLOT);
        check("unknown department rejected", staff.addStaff("Dr Dept", "dept" + run, "pw", "0100", "d@x.com",
                Role.DOCTOR, new DoctorDetails("D-999", "X", new BigDecimal("100"), 30)).getError()
                == StaffError.DEPARTMENT_NOT_FOUND);

        Result<User> doctor = staff.addStaff("Dr. Test", "doc" + run, "pw", "0111", "d@x.com",
                Role.DOCTOR, new DoctorDetails(deptId, "Cardiologist", new BigDecimal("500"), 30));
        check("doctor created", doctor.isOk() && doctor.getValue() instanceof Doctor);
        if (!doctor.isOk()) return null;
        String doctorId = doctor.getValue().getId();

        check("start after end rejected",
                staff.setWorkingHours(doctorId, DayOfWeek.MONDAY, LocalTime.of(17, 0), LocalTime.of(9, 0))
                        .getError() == StaffError.INVALID_HOURS);
        check("working hours on a non-doctor rejected",
                staff.setWorkingHours(pharmacist.getValue().getId(), DayOfWeek.MONDAY,
                        LocalTime.of(9, 0), LocalTime.of(17, 0)).getError() == StaffError.NOT_A_DOCTOR);
        check("working hours saved",
                staff.setWorkingHours(doctorId, DayOfWeek.MONDAY, LocalTime.of(9, 0), LocalTime.of(17, 0)).isOk());

        // Persistence: a brand new repository over the same file must see the doctor and the schedule.
        UserRepository reloaded = new FileUserRepository(new FileHandler<>(), USERS_FILE);
        Doctor fromDisk = reloaded.findById(doctorId).filter(u -> u instanceof Doctor)
                .map(u -> (Doctor) u).orElse(null);
        check("doctor reloads from disk", fromDisk != null);
        check("working hours reload from disk (WorkingHours must be Serializable)",
                fromDisk != null && fromDisk.worksAt(DayOfWeek.MONDAY, LocalTime.of(10, 0))
                        && !fromDisk.worksAt(DayOfWeek.MONDAY, LocalTime.of(17, 0)));

        check("doctor appears in the department list",
                staff.getDoctorsByDepartment(deptId).stream().anyMatch(d -> d.getId().equals(doctorId)));

        return doctorId;
    }

    // ------------------------------------------------------------------ billing

    private static void testBilling(BillingService billing, patientsRepositry patientRepo) {
        section("Billing");
        if (!patientRepo.doesExist("P-TEST")) {
            patientRepo.addPatient(new Patient("P-TEST", "Test Patient", 30, "01000000000", "Cairo", "t@x.com"));
        }
        List<InvoiceItem> items = List.of(
                new InvoiceItem("Consultation", ItemType.CONSULTATION, new BigDecimal("500"), 1),
                new InvoiceItem("Paracetamol", ItemType.MEDICATION, new BigDecimal("40"), 5));

        check("discount of 150% rejected",
                billing.percentageDiscount(new BigDecimal("150")).getError() == InvoiceError.DISCOUNT_OUT_OF_RANGE);
        check("blank patient rejected",
                billing.generateInvoice(" ", null, items, null).getError() == InvoiceError.PATIENT_REQUIRED);
        check("unknown patient rejected",
                billing.generateInvoice("P-NOBODY", null, items, null).getError() == InvoiceError.PATIENT_NOT_FOUND);
        check("patient search finds the test patient", billing.searchPatients("test pat").size() >= 1);
        check("findPatient returns it by ID", billing.findPatient("P-TEST").isPresent());
        check("empty item list rejected",
                billing.generateInvoice("P-TEST", null, List.of(), null).getError() == InvoiceError.NO_ITEMS);

        DiscountStrategy tenPercent = billing.percentageDiscount(new BigDecimal("10")).getValue();
        Result<Invoice> created = billing.generateInvoice("P-TEST", null, items, tenPercent);
        check("invoice created", created.isOk());
        if (!created.isOk()) return;
        String id = created.getValue().getId();

        check("total is 630.00 (700 minus 10%)",
                created.getValue().getTotal().compareTo(new BigDecimal("630")) == 0);
        check("new invoice is UNPAID", created.getValue().getStatus() == InvoiceStatusEnum.UNPAID);

        check("zero payment rejected", billing.recordPayment(id, BigDecimal.ZERO, PaymentMethod.CASH)
                .getError() == PaymentError.AMOUNT_NOT_POSITIVE);
        check("negative payment rejected", billing.recordPayment(id, new BigDecimal("-5"), PaymentMethod.CASH)
                .getError() == PaymentError.AMOUNT_NOT_POSITIVE);
        check("missing amount rejected", billing.recordPayment(id, null, PaymentMethod.CASH)
                .getError() == PaymentError.AMOUNT_REQUIRED);
        check("overpayment rejected", billing.recordPayment(id, new BigDecimal("1000"), PaymentMethod.CASH)
                .getError() == PaymentError.EXCEEDS_BALANCE);
        check("unknown invoice rejected", billing.recordPayment("INV-999999", new BigDecimal("10"),
                PaymentMethod.CASH).getError() == InvoiceError.NOT_FOUND);

        Result<Invoice> part = billing.recordPayment(id, new BigDecimal("300"), PaymentMethod.CASH);
        check("partial payment accepted, status PARTIALLY_PAID, balance 330.00",
                part.isOk() && part.getValue().getStatus() == InvoiceStatusEnum.PARTIALLY_PAID
                        && part.getValue().getRemainingBalance().compareTo(new BigDecimal("330")) == 0);

        Result<Invoice> full = billing.recordPayment(id, new BigDecimal("330"), PaymentMethod.CARD);
        check("final payment accepted, status PAID",
                full.isOk() && full.getValue().getStatus() == InvoiceStatusEnum.PAID);
        check("payment on a paid invoice rejected", billing.recordPayment(id, new BigDecimal("1"),
                PaymentMethod.CASH).getError() == PaymentError.INVOICE_ALREADY_PAID);

        // Persistence: a new repository over the same file must see the finished invoice.
        InvoiceRepository reloaded = new FileInvoiceRepository(new FileHandler<>(), INVOICES_FILE);
        Invoice fromDisk = reloaded.findById(id).orElse(null);
        check("invoice reloads from disk (InvoiceState must be Serializable)", fromDisk != null);
        check("reloaded invoice is PAID with 2 payments",
                fromDisk != null && fromDisk.getStatus() == InvoiceStatusEnum.PAID
                        && fromDisk.getPayments().size() == 2);

        check("unpaid list excludes the paid invoice",
                billing.getUnpaidInvoices().stream().noneMatch(i -> i.getId().equals(id)));
    }

    // ------------------------------------------------------------------ reports and stock

    private static void testReports(ReportService reports, Clock clock) {
        section("Reports, dashboard and stock");
        DateRange today = DateRange.today(clock);

        Result<ReportResult> revenue = reports.run(ReportType.REVENUE, today);
        check("revenue report runs and has rows", revenue.isOk() && !revenue.getValue().isEmpty());
        if (revenue.isOk()) print(revenue.getValue());

        Result<ReportResult> stock = reports.run(ReportType.LOW_STOCK, today);
        check("low-stock report lists exactly the 2 low medications",
                stock.isOk() && stock.getValue().getRows().size() == 2);
        if (stock.isOk()) print(stock.getValue());

        check("appointments report runs with no data", reports.run(ReportType.APPOINTMENTS, today).isOk());
        check("doctor schedule report runs", reports.run(ReportType.DOCTOR_SCHEDULE, today).isOk());
        check("null report type rejected",
                reports.run(null, today).getError() == ReportError.INVALID_RANGE);

        DashboardSnapshot d = reports.dashboard();
        System.out.println("  Dashboard: patients=" + d.registeredPatients()
                + ", revenueToday=" + d.revenueToday()
                + ", outstanding=" + d.outstandingBalance()
                + ", lowStock=" + d.lowStock().size());
        check("dashboard revenue today includes this run's 630.00",
                d.revenueToday().compareTo(new BigDecimal("630")) >= 0);
        check("dashboard low-stock card shows 2 medications", d.lowStock().size() == 2);
    }

    // ------------------------------------------------------------------ failure scenario

    private static void testSaveFailure(patientsRepositry patientRepo, IdGenerator ids, Clock clock) {
        section("Unexpected failure: saving fails");
        InvoiceRepository failingRepo = new FileInvoiceRepository(new FailingStorage<>(), "unused.ser");
        BillingService failingBilling = new BillingService(failingRepo, patientRepo, ids, clock);

        boolean threw = false;
        try {
            failingBilling.generateInvoice("P-TEST", null,
                    List.of(new InvoiceItem("Consultation", ItemType.CONSULTATION, new BigDecimal("100"), 1)),
                    null);
        } catch (StorageException e) {
            threw = true;
        }
        check("a failed disk write throws StorageException", threw);
        check("nothing is left behind in memory after the failure", failingRepo.findAll().isEmpty());
    }

    /** A storage that always fails, to simulate a full disk. */
    private static class FailingStorage<T> implements Storage<T> {
        @Override public void save(T data, String fileName) {
            throw new StorageException("Simulated disk failure", new IOException("simulated"));
        }
        @Override public T load(String fileName) { return null; }
    }

    // ------------------------------------------------------------------ helpers

    private static void check(String description, boolean ok) {
        if (ok) passed++; else failed++;
        System.out.println((ok ? "  PASS  " : "  FAIL  ") + description);
    }

    private static void section(String title) {
        System.out.println();
        System.out.println("--- " + title + " ---");
    }

    private static void print(ReportResult r) {
        System.out.println("  [" + r.getTitle() + "] " + r.getColumns());
        r.getRows().forEach(row -> System.out.println("    " + row));
        System.out.println("  " + r.getSummary());
    }

    private static void resetData() {
        File[] files = new File(DATA).listFiles();
        if (files != null) for (File f : files) f.delete();
        new File("patients.ser").delete();
        System.out.println("Data folder cleared.");
    }
}