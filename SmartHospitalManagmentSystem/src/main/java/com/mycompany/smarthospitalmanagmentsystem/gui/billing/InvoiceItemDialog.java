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
import com.mycompany.smarthospitalmanagmentsystem.billing.billingDomain.ItemType;
import com.mycompany.smarthospitalmanagmentsystem.gui.components.MessageDialog;
import com.mycompany.smarthospitalmanagmentsystem.gui.components.PrimaryButton;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.Theme;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.UIConstants;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;

/** Asks for one invoice line (consultation, medication or service). */
public class InvoiceItemDialog extends JDialog {

    private final JTextField description = new JTextField(22);
    private final JComboBox<ItemType> type = new JComboBox<>(ItemType.values());
    private final JTextField unitPrice = new JTextField(10);
    private final JSpinner quantity = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    private InvoiceItem result;

    private InvoiceItemDialog(Component parent) {
        super(SwingUtilities.getWindowAncestor(parent), "Add invoice item", ModalityType.APPLICATION_MODAL);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;
        addRow(form, c, 0, "Description", description);
        addRow(form, c, 1, "Type", type);
        addRow(form, c, 2, "Unit price", unitPrice);
        addRow(form, c, 3, "Quantity", quantity);

        description.getAccessibleContext().setAccessibleName("Item description");
        unitPrice.getAccessibleContext().setAccessibleName("Item unit price");

        PrimaryButton ok = new PrimaryButton("Add item");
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

    private void addRow(JPanel p, GridBagConstraints c, int row, String label, JComponent field) {
        c.gridy = row;
        c.gridx = 0;
        JLabel l = new JLabel(label);
        l.setFont(UIConstants.FONT_REGULAR);
        p.add(l, c);
        c.gridx = 1;
        p.add(field, c);
    }

    private void submit() {
        if (description.getText().isBlank()) {
            MessageDialog.showError(this, "Invalid item", "Please enter a description.");
            return;
        }
        BigDecimal price;
        try {
            price = new BigDecimal(unitPrice.getText().trim());
        } catch (NumberFormatException ex) {
            MessageDialog.showError(this, "Invalid item", "Unit price must be a number, for example 150.00.");
            return;
        }
        if (price.signum() < 0) {
            MessageDialog.showError(this, "Invalid item", "Unit price cannot be negative.");
            return;
        }
        result = new InvoiceItem(description.getText(), (ItemType) type.getSelectedItem(),
                price, (Integer) quantity.getValue());
        dispose();
    }

    /** Returns the new item, or null if the user cancelled. */
    public static InvoiceItem ask(Component parent) {
        InvoiceItemDialog d = new InvoiceItemDialog(parent);
        d.setVisible(true);
        return d.result;
    }
}