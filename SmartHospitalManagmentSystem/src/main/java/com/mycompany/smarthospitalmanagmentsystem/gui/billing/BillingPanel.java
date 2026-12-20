package com.mycompany.smarthospitalmanagmentsystem.gui.billing;

import com.mycompany.smarthospitalmanagmentsystem.billing.billingDomain.Invoice;
import com.mycompany.smarthospitalmanagmentsystem.billing.billingDomain.InvoiceItem;
import com.mycompany.smarthospitalmanagmentsystem.billing.billingDomain.Payment;
import com.mycompany.smarthospitalmanagmentsystem.billing.discount.DiscountStrategy;
import com.mycompany.smarthospitalmanagmentsystem.billing.invoiceState.InvoiceStatusEnum;
import com.mycompany.smarthospitalmanagmentsystem.facade.BillingFacade;
import com.mycompany.smarthospitalmanagmentsystem.gui.components.*;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.Theme;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.UIConstants;
import com.mycompany.smarthospitalmanagmentsystem.proxy.permission.*;
import com.mycompany.smarthospitalmanagmentsystem.proxy.Session;
import com.mycompany.smarthospitalmanagmentsystem.staff.User;
import com.mycompany.smarthospitalmanagmentsystem.util.Result;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Billing screen. It only knows the BillingFacade interface (the wiring passes the
 * role-checking proxy) and never touches a service or repository.
 */
public class BillingPanel extends BasePanel {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final String ALL = "All statuses";

    private final BillingFacade billing;
    private final Session session;

    private final StatCard outstandingCard = new StatCard("Outstanding balance", "-", Theme.ERROR);
    private final StatCard invoiceCountCard = new StatCard("Invoices", "-", Theme.PRIMARY);
    private final StatCard unpaidCountCard = new StatCard("Awaiting payment", "-", Theme.WARNING);

    private final SearchBar searchBar = new SearchBar("Search by invoice, patient or consultation ID");
    private final JComboBox<Object> statusFilter = new JComboBox<>();
    private final PrimaryButton newInvoiceButton = new PrimaryButton("+ New invoice");
    private final JButton refreshButton = new JButton("Refresh");

    private final DefaultTableModel invoiceModel = readOnly("Invoice", "Patient", "Date", "Total", "Paid", "Remaining", "Status");
    private final JTable invoiceTable = new JTable(invoiceModel);
    private final JLabel emptyLabel = new JLabel();

    private final JLabel detailTitle = new JLabel("Select an invoice to see its details");
    private final JLabel detailSummary = new JLabel(" ");
    private final DefaultTableModel itemModel = readOnly("Description", "Type", "Unit price", "Qty", "Total");
    private final DefaultTableModel paymentModel = readOnly("Payment", "Date", "Method", "Amount");
    private final PrimaryButton payButton = new PrimaryButton("Record payment");
    private final JButton addItemButton = new JButton("Add item");

    private List<Invoice> allInvoices = new ArrayList<>();
    private List<Invoice> visible = new ArrayList<>();

    public BillingPanel(BillingFacade billing, Session session) {
        super("Billing", "Create invoices, record payments and follow unpaid balances.");
        this.billing = Objects.requireNonNull(billing);
        this.session = Objects.requireNonNull(session);

        addSection(buildCards());
        addSection(buildToolbar());
        addSection(buildInvoiceList());
        addSection(buildDetails());
        wireActions();
        refreshData();
    }

    // layout

    private JPanel buildCards() {
        // GridBagLayout skips hidden cards, so the visible ones share the width evenly
        JPanel row = new JPanel(new GridBagLayout());
        row.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 0, UIConstants.COMPONENT_GAP);
        row.add(outstandingCard, c);
        row.add(invoiceCountCard, c);
        row.add(unpaidCountCard, c);
        limitHeight(row, 100);
        return row;
    }

    private JPanel buildToolbar() {
        statusFilter.addItem(ALL);
        for (InvoiceStatusEnum s : InvoiceStatusEnum.values()) statusFilter.addItem(s);
        statusFilter.getAccessibleContext().setAccessibleName("Filter by status");

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bar.setOpaque(false);
        bar.add(searchBar);
        bar.add(statusFilter);
        bar.add(refreshButton);
        bar.add(newInvoiceButton);
        limitHeight(bar, 50);
        return bar;
    }

    private JComponent buildInvoiceList() {
        styleTable(invoiceTable);
        invoiceTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        invoiceTable.getColumnModel().getColumn(6).setCellRenderer(new StatusRenderer());

        emptyLabel.setFont(UIConstants.FONT_REGULAR);
        emptyLabel.setForeground(Theme.TEXT_SECONDARY);
        emptyLabel.setHorizontalAlignment(SwingConstants.CENTER);
        emptyLabel.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));

        JPanel card = card(new BorderLayout());
        card.add(new JScrollPane(invoiceTable), BorderLayout.CENTER);
        card.add(emptyLabel, BorderLayout.SOUTH);
        card.setPreferredSize(new Dimension(800, 260));
        limitHeight(card, 260);
        return card;
    }

    private JComponent buildDetails() {
        detailTitle.setFont(UIConstants.FONT_MEDIUM);
        detailSummary.setFont(UIConstants.FONT_REGULAR);
        detailSummary.setForeground(Theme.TEXT_SECONDARY);

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        JPanel titles = new JPanel(new GridLayout(2, 1));
        titles.setOpaque(false);
        titles.add(detailTitle);
        titles.add(detailSummary);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(addItemButton);
        actions.add(payButton);
        head.add(titles, BorderLayout.CENTER);
        head.add(actions, BorderLayout.EAST);

        JTable items = new JTable(itemModel);
        JTable payments = new JTable(paymentModel);
        styleTable(items);
        styleTable(payments);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Items", new JScrollPane(items));
        tabs.addTab("Payment history", new JScrollPane(payments));
        tabs.setPreferredSize(new Dimension(800, 190));

        JPanel card = card(new BorderLayout(0, 10));
        card.add(head, BorderLayout.NORTH);
        card.add(tabs, BorderLayout.CENTER);
        limitHeight(card, 300);
        return card;
    }

    private JPanel card(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBackground(Theme.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        return p;
    }

    private static void limitHeight(JComponent c, int h) {
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, h));
    }

    private static DefaultTableModel readOnly(String... cols) {
        return new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    private void styleTable(JTable t) {
        t.setRowHeight(30);
        t.setFont(UIConstants.FONT_REGULAR);
        t.getTableHeader().setFont(UIConstants.FONT_MEDIUM);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setBackground(Color.WHITE);
        t.setFillsViewportHeight(true);
        t.setSelectionBackground(new Color(226, 233, 252));
        t.setSelectionForeground(Theme.TEXT_PRIMARY);
        t.setAutoCreateRowSorter(true);
    }

    /** Draws the status column as a coloured badge. */
    private static class StatusRenderer implements javax.swing.table.TableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean sel,
                boolean focus, int row, int col) {
            JPanel cell = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 3));
            cell.setBackground(sel ? t.getSelectionBackground() : Color.WHITE);
            cell.add(new StatusBadge(String.valueOf(value)));
            return cell;
        }
    }

    // actions

    private void wireActions() {
        refreshButton.addActionListener(e -> refreshData());
        newInvoiceButton.addActionListener(e -> createInvoice());
        payButton.addActionListener(e -> recordPayment());
        addItemButton.addActionListener(e -> addItem());
        statusFilter.addActionListener(e -> applyFilter());
        searchBar.getSearchField().getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { applyFilter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { applyFilter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { applyFilter(); }
        });
        invoiceTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) showDetails(selectedInvoice());
        });
    }

    /** Reloads everything from the facade and re-applies what the current role may do. */
    public void refreshData() {
        applyPermissions();

        String keepId = selectedInvoice() == null ? null : selectedInvoice().getId();
        Result<List<Invoice>> res = billing.getAllInvoices();
        if (!res.isOk()) {
            allInvoices = new ArrayList<>();
            applyFilter();
            emptyLabel.setText(res.getError().message());
            return;
        }
        allInvoices = new ArrayList<>(res.getValue());
        applyFilter();
        updateCards();
        if (keepId != null) reselect(keepId);
    }

    private boolean can(PermissionEnum p) {
        User u = session.getCurrentUser();
        return u != null && Permissions.isAllowed(u.getRole(), p);
    }

    /** Hiding a button is only a courtesy; the proxy is what really enforces the rules. */
    private void applyPermissions() {
        newInvoiceButton.setVisible(can(PermissionEnum.INVOICE_CREATE));
        payButton.setVisible(can(PermissionEnum.PAYMENT_RECORD));
        addItemButton.setVisible(can(PermissionEnum.INVOICE_ADD_ITEM));
        invoiceCountCard.setVisible(can(PermissionEnum.INVOICE_VIEW));
        outstandingCard.setVisible(can(PermissionEnum.BILLING_SUMMARY));
        unpaidCountCard.setVisible(can(PermissionEnum.BILLING_SUMMARY));
    }

    private void updateCards() {
        invoiceCountCard.setValue(String.valueOf(allInvoices.size()));
        if (can(PermissionEnum.BILLING_SUMMARY)) {
            Result<BigDecimal> out = billing.getTotalOutstanding();
            outstandingCard.setValue(out.isOk() ? money(out.getValue()) : "-");
            Result<List<Invoice>> unpaid = billing.getUnpaidInvoices();
            unpaidCountCard.setValue(unpaid.isOk() ? String.valueOf(unpaid.getValue().size()) : "-");
        }
    }

    private void applyFilter() {
        String text = searchBar.getSearchText().toLowerCase();
        Object status = statusFilter.getSelectedItem();
        visible = new ArrayList<>();
        for (Invoice i : allInvoices) {
            if (status instanceof InvoiceStatusEnum s && i.getStatus() != s) continue;
            if (!text.isEmpty() && !matches(i, text)) continue;
            visible.add(i);
        }
        invoiceModel.setRowCount(0);
        for (Invoice i : visible) {
            invoiceModel.addRow(new Object[]{i.getId(), i.getPatientId(), i.getCreatedAt().format(DATE),
                money(i.getTotal()), money(i.getPaidAmount()), money(i.getRemainingBalance()), i.getStatus()});
        }
        if (visible.isEmpty()) {
            emptyLabel.setText(allInvoices.isEmpty() ? "No invoices yet." : "No invoices match your filters.");
        } else {
            emptyLabel.setText(" ");
        }
        showDetails(null);
    }

    private static boolean matches(Invoice i, String text) {
        return i.getId().toLowerCase().contains(text)
                || i.getPatientId().toLowerCase().contains(text)
                || (i.getConsultationId() != null && i.getConsultationId().toLowerCase().contains(text));
    }

    private Invoice selectedInvoice() {
        int row = invoiceTable.getSelectedRow();
        if (row < 0) return null;
        int model = invoiceTable.convertRowIndexToModel(row);
        return model < visible.size() ? visible.get(model) : null;
    }

    private void reselect(String invoiceId) {
        for (int m = 0; m < visible.size(); m++) {
            if (visible.get(m).getId().equals(invoiceId)) {
                int view = invoiceTable.convertRowIndexToView(m);
                invoiceTable.setRowSelectionInterval(view, view);
                return;
            }
        }
    }

    private void showDetails(Invoice inv) {
        itemModel.setRowCount(0);
        paymentModel.setRowCount(0);
        payButton.setEnabled(inv != null && inv.canAcceptPayment());
        addItemButton.setEnabled(inv != null && inv.canAcceptPayment());
        if (inv == null) {
            detailTitle.setText("Select an invoice to see its details");
            detailSummary.setText(" ");
            return;
        }
        detailTitle.setText("Invoice " + inv.getId() + "  -  patient " + inv.getPatientId());
        detailSummary.setText(String.format("Subtotal %s   Discount %s   Total %s   Paid %s   Remaining %s",
                money(inv.getSubtotal()), discountText(inv.getDiscountAmount()), money(inv.getTotal()),
                money(inv.getPaidAmount()), money(inv.getRemainingBalance())));
        for (InvoiceItem it : inv.getItems()) {
            itemModel.addRow(new Object[]{it.getDescription(), it.getType(), money(it.getUnitPrice()),
                it.getQuantity(), money(it.getTotal())});
        }
        Result<List<Payment>> pays = billing.getPaymentHistory(inv.getId());
        if (pays.isOk()) {
            for (Payment p : pays.getValue()) {
                paymentModel.addRow(new Object[]{p.getId(), p.getPaidAt().format(DATE), p.getMethod(), money(p.getAmount())});
            }
        }
    }

    private void createInvoice() {
        CreateInvoiceDialog.NewInvoice data = CreateInvoiceDialog.ask(this, billing);
        if (data == null) return;

        DiscountStrategy discount = null;
        if (data.discountKind() != CreateInvoiceDialog.DiscountKind.NONE) {
            Result<DiscountStrategy> d = data.discountKind() == CreateInvoiceDialog.DiscountKind.PERCENTAGE
                    ? billing.percentageDiscount(data.discountValue())
                    : billing.fixedDiscount(data.discountValue());
            if (!d.isOk()) {
                fail("New invoice", d);
                return;
            }
            discount = d.getValue();
        }

        Result<Invoice> res = billing.generateInvoice(data.patientId(), data.consultationId(), data.items(), discount);
        if (!res.isOk()) {
            fail("New invoice", res);
            return;
        }
        MessageDialog.showSuccess(this, "Invoice created", "Invoice " + res.getValue().getId() + " was created.");
        refreshData();
        reselect(res.getValue().getId());
    }

    private void recordPayment() {
        Invoice inv = selectedInvoice();
        if (inv == null) return;
        RecordPaymentDialog.PaymentRequest req = RecordPaymentDialog.ask(this, inv);
        if (req == null) return;

        boolean ok = ConfirmationDialog.confirm(this, "Confirm payment",
                String.format("Record a %s payment of %s on invoice %s?", req.method(), money(req.amount()), inv.getId()));
        if (!ok) return;

        Result<Invoice> res = billing.recordPayment(inv.getId(), req.amount(), req.method());
        if (!res.isOk()) {
            fail("Payment not recorded", res);
            return;
        }
        MessageDialog.showSuccess(this, "Payment recorded", String.format(
                "Payment recorded. Remaining balance: %s", money(res.getValue().getRemainingBalance())));
        refreshData();
    }

    private void addItem() {
        Invoice inv = selectedInvoice();
        if (inv == null) return;
        InvoiceItem item = InvoiceItemDialog.ask(this);
        if (item == null) return;
        Result<Invoice> res = billing.addItem(inv.getId(), item);
        if (!res.isOk()) {
            fail("Item not added", res);
            return;
        }
        refreshData();
    }

    private void fail(String title, Result<?> result) {
        MessageDialog.showError(this, title, result.getError().message());
    }

    private static String discountText(BigDecimal d) {
        return d.signum() == 0 ? money(d) : "-" + money(d);
    }

    private static String money(BigDecimal v) {
        return String.format("%,.2f", v);
    }
}