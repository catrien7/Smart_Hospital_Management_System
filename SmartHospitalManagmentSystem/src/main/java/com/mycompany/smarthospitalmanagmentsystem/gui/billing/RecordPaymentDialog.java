/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.gui.billing;

/**
 *
 * @author youssra67
 */

import com.mycompany.smarthospitalmanagmentsystem.billing.billingDomain.Invoice;
import com.mycompany.smarthospitalmanagmentsystem.billing.billingDomain.PaymentMethod;
import com.mycompany.smarthospitalmanagmentsystem.gui.components.MessageDialog;
import com.mycompany.smarthospitalmanagmentsystem.gui.components.PrimaryButton;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.Theme;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.UIConstants;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;

/** Asks for the amount and method of a payment. The service decides whether the amount is acceptable. */
public class RecordPaymentDialog extends JDialog {

    public record PaymentRequest(BigDecimal amount, PaymentMethod method) {}

    private final JTextField amount = new JTextField(10);
    private final JComboBox<PaymentMethod> method = new JComboBox<>(PaymentMethod.values());
    private PaymentRequest result;

    private RecordPaymentDialog(Component parent, Invoice invoice) {
        super(SwingUtilities.getWindowAncestor(parent), "Record payment", ModalityType.APPLICATION_MODAL);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;

        JLabel info = new JLabel(String.format("Invoice %s  -  remaining balance %,.2f",
                invoice.getId(), invoice.getRemainingBalance()));
        info.setFont(UIConstants.FONT_MEDIUM);
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
        form.add(info, c);
        c.gridwidth = 1;

        amount.setText(invoice.getRemainingBalance().toPlainString());
        amount.getAccessibleContext().setAccessibleName("Payment amount");
        c.gridy = 1; c.gridx = 0; form.add(new JLabel("Amount"), c);
        c.gridx = 1; form.add(amount, c);
        c.gridy = 2; c.gridx = 0; form.add(new JLabel("Method"), c);
        c.gridx = 1; form.add(method, c);

        PrimaryButton ok = new PrimaryButton("Record payment");
        JButton cancel = new JButton("Cancel");
        ok.addActionListener(e -> submit());
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setBackground(Theme.WHITE);
        buttons.add(cancel);
        buttons.add(ok);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(form, BorderLayout.CENTER);
        getContentPane().add(buttons, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(ok);
        pack();
        setLocationRelativeTo(parent);
    }

    private void submit() {
        BigDecimal value;
        try {
            value = new BigDecimal(amount.getText().trim());
        } catch (NumberFormatException ex) {
            MessageDialog.showError(this, "Invalid payment", "Amount must be a number, for example 250.00.");
            return;
        }
        result = new PaymentRequest(value, (PaymentMethod) method.getSelectedItem());
        dispose();
    }

    /** Returns what the user entered, or null if they cancelled. */
    public static PaymentRequest ask(Component parent, Invoice invoice) {
        RecordPaymentDialog d = new RecordPaymentDialog(parent, invoice);
        d.setVisible(true);
        return d.result;
    }
}