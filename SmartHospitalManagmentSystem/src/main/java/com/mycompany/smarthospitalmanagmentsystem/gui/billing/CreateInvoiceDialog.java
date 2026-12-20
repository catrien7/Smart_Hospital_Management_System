/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.gui.billing;

/**
 *
 * @author youssra67
 */

import com.mycompany.smarthospitalmanagmentsystem.billing.billingDomain.InvoiceItem;
import com.mycompany.smarthospitalmanagmentsystem.domain.people.patient.Patient;
import com.mycompany.smarthospitalmanagmentsystem.facade.BillingFacade;
import com.mycompany.smarthospitalmanagmentsystem.gui.components.MessageDialog;
import com.mycompany.smarthospitalmanagmentsystem.gui.components.PrimaryButton;
import com.mycompany.smarthospitalmanagmentsystem.gui.components.SearchBar;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.Theme;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.UIConstants;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Collects everything needed for a new invoice. The patient is picked from a search, never typed. */
public class CreateInvoiceDialog extends JDialog {

    public enum DiscountKind { NONE, PERCENTAGE, FIXED }

    public record NewInvoice(String patientId, String consultationId, List<InvoiceItem> items,
                             DiscountKind discountKind, BigDecimal discountValue) {}

    private final BillingFacade billing;
    private final SearchBar patientSearch = new SearchBar("Search by name, phone or ID");
    private final DefaultTableModel patientModel = readOnlyModel("ID", "Name", "Phone");
    private final JTable patientTable = new JTable(patientModel);
    private final JLabel selectedPatient = new JLabel("No patient selected");
    private final JTextField consultationId = new JTextField(12);

    private final DefaultTableModel itemModel = readOnlyModel("Description", "Type", "Unit price", "Qty", "Total");
    private final JTable itemTable = new JTable(itemModel);
    private final List<InvoiceItem> items = new ArrayList<>();
    private final JLabel subtotal = new JLabel();

    private final JComboBox<String> discountKind = new JComboBox<>(new String[]{"No discount", "Percentage (%)", "Fixed amount"});
    private final JTextField discountValue = new JTextField(8);

    private List<Patient> shown = new ArrayList<>();
    private Patient chosen;
    private NewInvoice result;

    private CreateInvoiceDialog(Component parent, BillingFacade billing) {
        super(SwingUtilities.getWindowAncestor(parent), "New invoice", ModalityType.APPLICATION_MODAL);
        this.billing = billing;

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(Theme.WHITE);
        body.setBorder(BorderFactory.createEmptyBorder(16, 20, 8, 20));

        body.add(heading("1. Patient"));
        body.add(patientSearch);
        patientSearch.setAlignmentX(Component.LEFT_ALIGNMENT);
        patientSearch.getSearchField().getAccessibleContext().setAccessibleName("Search patient");
        patientTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane patientScroll = new JScrollPane(patientTable);
        patientScroll.setPreferredSize(new Dimension(560, 110));
        patientScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(Box.createVerticalStrut(6));
        body.add(patientScroll);
        selectedPatient.setFont(UIConstants.FONT_MEDIUM);
        selectedPatient.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(Box.createVerticalStrut(4));
        body.add(selectedPatient);

        JPanel consult = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        consult.setBackground(Theme.WHITE);
        consult.setAlignmentX(Component.LEFT_ALIGNMENT);
        consult.add(new JLabel("Consultation ID (optional)  "));
        consult.add(consultationId);
        body.add(Box.createVerticalStrut(6));
        body.add(consult);

        body.add(Box.createVerticalStrut(14));
        body.add(heading("2. Items"));
        JScrollPane itemScroll = new JScrollPane(itemTable);
        itemScroll.setPreferredSize(new Dimension(560, 120));
        itemScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(itemScroll);
        JPanel itemButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        itemButtons.setBackground(Theme.WHITE);
        itemButtons.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton add = new JButton("Add item");
        JButton remove = new JButton("Remove selected");
        itemButtons.add(add);
        itemButtons.add(remove);
        itemButtons.add(subtotal);
        body.add(itemButtons);

        body.add(Box.createVerticalStrut(10));
        body.add(heading("3. Discount"));
        JPanel disc = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        disc.setBackground(Theme.WHITE);
        disc.setAlignmentX(Component.LEFT_ALIGNMENT);
        disc.add(discountKind);
        disc.add(discountValue);
        discountValue.setEnabled(false);
        discountValue.getAccessibleContext().setAccessibleName("Discount value");
        body.add(disc);

        PrimaryButton create = new PrimaryButton("Create invoice");
        JButton cancel = new JButton("Cancel");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setBackground(Theme.WHITE);
        buttons.add(cancel);
        buttons.add(create);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(body, BorderLayout.CENTER);
        getContentPane().add(buttons, BorderLayout.SOUTH);

        patientSearch.getSearchField().getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { reloadPatients(); }
            public void removeUpdate(DocumentEvent e)  { reloadPatients(); }
            public void changedUpdate(DocumentEvent e) { reloadPatients(); }
        });
        patientTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = patientTable.getSelectedRow();
            if (row >= 0 && row < shown.size()) {
                chosen = shown.get(row);
                selectedPatient.setText("Selected: " + chosen.getName() + " (" + chosen.getPatientId() + ")");
            }
        });
        discountKind.addActionListener(e -> discountValue.setEnabled(discountKind.getSelectedIndex() != 0));
        add.addActionListener(e -> addItem());
        remove.addActionListener(e -> removeItem());
        cancel.addActionListener(e -> dispose());
        create.addActionListener(e -> submit());

        reloadPatients();
        refreshItems();
        pack();
        setLocationRelativeTo(parent);
    }

    private static DefaultTableModel readOnlyModel(String... cols) {
        return new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    private JLabel heading(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UIConstants.FONT_MEDIUM);
        l.setForeground(Theme.TEXT_PRIMARY);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
        return l;
    }

    private void reloadPatients() {
        var found = billing.searchPatients(patientSearch.getSearchText());
        shown = found.isOk() ? found.getValue() : new ArrayList<>();
        patientModel.setRowCount(0);
        for (Patient p : shown) {
            patientModel.addRow(new Object[]{p.getPatientId(), p.getName(), p.getPhoneNumber()});
        }
        chosen = null;
        selectedPatient.setText(shown.isEmpty() ? "No patients match your search" : "No patient selected");
    }

    private void addItem() {
        InvoiceItem item = InvoiceItemDialog.ask(this);
        if (item != null) {
            items.add(item);
            refreshItems();
        }
    }

    private void removeItem() {
        int row = itemTable.getSelectedRow();
        if (row >= 0) {
            items.remove(row);
            refreshItems();
        }
    }

    private void refreshItems() {
        itemModel.setRowCount(0);
        BigDecimal sum = BigDecimal.ZERO;
        for (InvoiceItem i : items) {
            itemModel.addRow(new Object[]{i.getDescription(), i.getType(), money(i.getUnitPrice()),
                i.getQuantity(), money(i.getTotal())});
            sum = sum.add(i.getTotal());
        }
        subtotal.setText("   Subtotal: " + money(sum));
    }

    private static String money(BigDecimal v) {
        return String.format("%,.2f", v);
    }

    private void submit() {
        if (chosen == null) {
            MessageDialog.showError(this, "New invoice", "Please search for a patient and select one from the list.");
            return;
        }
        if (items.isEmpty()) {
            MessageDialog.showError(this, "New invoice", "Add at least one item to the invoice.");
            return;
        }
        DiscountKind kind = DiscountKind.values()[discountKind.getSelectedIndex()];
        BigDecimal value = null;
        if (kind != DiscountKind.NONE) {
            try {
                value = new BigDecimal(discountValue.getText().trim());
            } catch (NumberFormatException ex) {
                MessageDialog.showError(this, "New invoice", "The discount value must be a number.");
                return;
            }
        }
        String consult = consultationId.getText().isBlank() ? null : consultationId.getText().trim();
        result = new NewInvoice(chosen.getPatientId(), consult, List.copyOf(items), kind, value);
        dispose();
    }

    /** Returns the entered invoice data, or null if the user cancelled. */
    public static NewInvoice ask(Component parent, BillingFacade billing) {
        CreateInvoiceDialog d = new CreateInvoiceDialog(parent, billing);
        d.setVisible(true);
        return d.result;
    }
}