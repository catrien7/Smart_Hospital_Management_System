/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author youssra67
 */
import com.mycompany.smarthospitalmanagmentsystem.billing.billingDomain.PaymentMethod;
import com.mycompany.smarthospitalmanagmentsystem.facade.BillingFacade;
import com.mycompany.smarthospitalmanagmentsystem.facade.ReportsFacade;
import com.mycompany.smarthospitalmanagmentsystem.proxy.*;
import com.mycompany.smarthospitalmanagmentsystem.report.reportGUI.ReportType;
import com.mycompany.smarthospitalmanagmentsystem.staff.User;
import com.mycompany.smarthospitalmanagmentsystem.util.Result;
import com.mycompany.smarthospitalmanagmentsystem.util.Role;
import com.mycompany.smarthospitalmanagmentsystem.util.errors.AccessError;
import com.mycompany.smarthospitalmanagmentsystem.util.errors.ErrorCode;

import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicInteger;

/** Console tests for the role checks. Run main(); every line should say PASS. */
public class ProxyTest {

    private static int passed = 0, failed = 0;

    /** A fake facade that just counts how many calls reached it. */
    @SuppressWarnings("unchecked")
    private static <T> T counting(Class<T> type, AtomicInteger calls) {
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type},
                (p, m, a) -> { calls.incrementAndGet(); return Result.ok(null); });
    }

    private static User user(Role role) {
        User u = new User("U-" + role, "Test " + role, role.name().toLowerCase(), "x", "0", "e@x", role);
        return u;
    }

    private static boolean denied(Result<?> r, ErrorCode code) {
        return !r.isOk() && r.getError() == code;
    }

    public static void main(String[] args) {
        AtomicInteger billingCalls = new AtomicInteger(), reportCalls = new AtomicInteger();
        Session session = new Session();
        BillingFacade billing = new BillingFacadeProxy(counting(BillingFacade.class, billingCalls), session);
        ReportsFacade reports = new ReportsFacadeProxy(counting(ReportsFacade.class, reportCalls), session);
        LocalDate today = LocalDate.now();

        section("nobody logged in");
        check("billing refused", denied(billing.getAllInvoices(), AccessError.NOT_LOGGED_IN));
        check("report refused", denied(reports.runReport(ReportType.REVENUE, today, today), AccessError.NOT_LOGGED_IN));
        check("dashboard refused", denied(reports.getDashboard(), AccessError.NOT_LOGGED_IN));
        check("nothing reached the real facade", billingCalls.get() == 0 && reportCalls.get() == 0);

        section("accountant");
        session.login(user(Role.ACCOUNTANT));
        check("may record payment", billing.recordPayment("INV-1", BigDecimal.TEN, PaymentMethod.values()[0]).isOk());
        check("may view invoices", billing.getAllInvoices().isOk());
        check("may see outstanding", billing.getTotalOutstanding().isOk());
        check("may run revenue report", reports.runReport(ReportType.REVENUE, today, today).isOk());
        check("may NOT run appointments report", denied(reports.runReport(ReportType.APPOINTMENTS, today, today), AccessError.ACCESS_DENIED));
        check("may NOT run low-stock report", denied(reports.runReport(ReportType.LOW_STOCK, today, today), AccessError.ACCESS_DENIED));
        check("sees dashboard", reports.getDashboard().isOk());

        section("receptionist");
        session.login(user(Role.RECEPTIONIST));
        check("may view invoices", billing.getInvoice("INV-1").isOk());
        check("may NOT record payment", denied(billing.recordPayment("INV-1", BigDecimal.TEN, PaymentMethod.values()[0]), AccessError.ACCESS_DENIED));
        check("may NOT create invoice", denied(billing.generateInvoice("P", null, null, null), AccessError.ACCESS_DENIED));
        check("may NOT see outstanding", denied(billing.getTotalOutstanding(), AccessError.ACCESS_DENIED));
        check("sees dashboard", reports.getDashboard().isOk());

        section("doctor");
        session.login(user(Role.DOCTOR));
        check("may NOT view invoices", denied(billing.getAllInvoices(), AccessError.ACCESS_DENIED));
        check("may NOT run any report", denied(reports.runReport(ReportType.DOCTOR_SCHEDULE, today, today), AccessError.ACCESS_DENIED));
        check("sees dashboard", reports.getDashboard().isOk());

        section("pharmacist");
        session.login(user(Role.PHARMACIST));
        check("may run low-stock report", reports.runReport(ReportType.LOW_STOCK, today, today).isOk());
        check("may NOT run revenue report", denied(reports.runReport(ReportType.REVENUE, today, today), AccessError.ACCESS_DENIED));
        check("may NOT view invoices", denied(billing.getAllInvoices(), AccessError.ACCESS_DENIED));

        section("administrator");
        session.login(user(Role.ADMINISTRATOR));
        check("may do billing", billing.recordPayment("INV-1", BigDecimal.TEN, PaymentMethod.values()[0]).isOk());
        for (ReportType t : ReportType.values())
            check("may run " + t, reports.runReport(t, today, today).isOk());

        section("logout");
        session.logout();
        check("refused again after logout", denied(billing.getAllInvoices(), AccessError.NOT_LOGGED_IN));

        System.out.println("\n" + passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }

    private static void check(String d, boolean ok) {
        if (ok) passed++; else failed++;
        System.out.println((ok ? "  PASS  " : "  FAIL  ") + d);
    }

    private static void section(String t) { System.out.println("\n--- " + t + " ---"); }
}