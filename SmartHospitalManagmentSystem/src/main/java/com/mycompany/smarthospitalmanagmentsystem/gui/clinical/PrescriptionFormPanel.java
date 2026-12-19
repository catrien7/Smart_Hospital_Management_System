package com.mycompany.smarthospitalmanagmentsystem.gui.clinical;

import com.mycompany.smarthospitalmanagmentsystem.domain.pharmacy.Medication;
import com.mycompany.smarthospitalmanagmentsystem.domain.pharmacy.Prescription;
import com.mycompany.smarthospitalmanagmentsystem.domain.pharmacy.PrescriptionItem;
import com.mycompany.smarthospitalmanagmentsystem.facade.ClinicalPharmacyFacade;
import com.mycompany.smarthospitalmanagmentsystem.gui.components.BasePanel;
import com.mycompany.smarthospitalmanagmentsystem.gui.components.MessageDialog;
import com.mycompany.smarthospitalmanagmentsystem.gui.components.PrimaryButton;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.Theme;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.UIConstants;
import com.mycompany.smarthospitalmanagmentsystem.util.Result;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class PrescriptionFormPanel extends BasePanel {

    private final ClinicalPharmacyFacade facade;
    private final String consultationId;

    private JComboBox<Medication> medicationCombo;

    private JTextField dosageField;
    private JTextField durationField;
    private JTextField quantityField;

    private JTable itemsTable;
    private DefaultTableModel tableModel;

    private final List<PrescriptionItem> prescriptionItems =
            new ArrayList<>();

    public PrescriptionFormPanel(
            ClinicalPharmacyFacade facade,
            String consultationId) {

        super(
                "Create Prescription",
                "Prescribe medications for the selected consultation."
        );

        this.facade = Objects.requireNonNull(facade);
        this.consultationId = Objects.requireNonNull(consultationId);

        initializeComponents();
        loadMedications();
    }

    private void initializeComponents() {

        createPrescriptionForm();
        createItemsTable();
        createSaveButton();
    }

    private void createPrescriptionForm() {

        JPanel card = createCard();

        card.setLayout(new GridLayout(0, 1, 8, 8));

        JLabel consultationLabel =
                new JLabel("Consultation: " + consultationId);

        consultationLabel.setFont(UIConstants.FONT_MEDIUM);

        medicationCombo = new JComboBox<>();

        medicationCombo.setFont(UIConstants.FONT_REGULAR);

        medicationCombo.setRenderer(new DefaultListCellRenderer() {

            @Override
            public Component getListCellRendererComponent(
                    JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus) {

                super.getListCellRendererComponent(
                        list,
                        value,
                        index,
                        isSelected,
                        cellHasFocus
                );

                if (value instanceof Medication medication) {

                    setText(
                            medication.getName()
                            + " - "
                            + medication.getStrength()
                            + " (Stock: "
                            + medication.getQuantityInStock()
                            + ")"
                    );
                }

                return this;
            }
        });

        dosageField = new JTextField();

        durationField = new JTextField();

        quantityField = new JTextField();

        card.add(consultationLabel);

        card.add(new JLabel("Medication"));
        card.add(medicationCombo);

        card.add(new JLabel("Dosage"));
        card.add(dosageField);

        card.add(new JLabel("Duration (days)"));
        card.add(durationField);

        card.add(new JLabel("Quantity"));
        card.add(quantityField);

        PrimaryButton addButton =
                new PrimaryButton("Add Medication");

        addButton.addActionListener(e -> addMedicationItem());

        card.add(addButton);

        addSection(card);
    }

    private void createItemsTable() {

        JPanel card = createCard();

        card.setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("Prescription Items");

        title.setFont(UIConstants.FONT_MEDIUM);

        String[] columns = {
                "Medication ID",
                "Dosage",
                "Duration (Days)",
                "Quantity"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        itemsTable = new JTable(tableModel);

        itemsTable.setRowHeight(35);

        JScrollPane scrollPane = new JScrollPane(itemsTable);

        JButton removeButton = new JButton("Remove Selected Item");

        removeButton.addActionListener(e -> removeSelectedItem());

        card.add(title, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);
        card.add(removeButton, BorderLayout.SOUTH);

        addSection(card);
    }

    private void createSaveButton() {

        JPanel panel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        panel.setBackground(Theme.BACKGROUND);

        PrimaryButton saveButton =
                new PrimaryButton("Create Prescription");

        saveButton.addActionListener(e -> savePrescription());

        panel.add(saveButton);

        addSection(panel);
    }

    private void loadMedications() {

        Result<List<Medication>> result =
                facade.getAllMedications();

        if (!result.isOk()) {

            MessageDialog.showError(
                    this,
                    "Inventory Error",
                    "Unable to load medications: " + result.getError()
            );

            return;
        }

        medicationCombo.removeAllItems();

        for (Medication medication : result.getValue()) {

            if (medication.isActive()
                    && medication.getQuantityInStock() > 0) {

                medicationCombo.addItem(medication);
            }
        }

        if (medicationCombo.getItemCount() == 0) {

            MessageDialog.showInfo(
                    this,
                    "No Medications",
                    "There are currently no active medications in stock."
            );
        }
    }

    private void addMedicationItem() {

        Medication medication =
                (Medication) medicationCombo.getSelectedItem();

        if (medication == null) {
            return;
        }

        String dosage = dosageField.getText().trim();

        if (dosage.isBlank()) {

            MessageDialog.showError(
                    this,
                    "Invalid Data",
                    "Please enter the medication dosage."
            );

            return;
        }

        try {

            int duration = Integer.parseInt(
                    durationField.getText().trim()
            );

            int quantity = Integer.parseInt(
                    quantityField.getText().trim()
            );

            if (duration <= 0 || quantity <= 0) {

                throw new NumberFormatException();
            }

            if (quantity > medication.getQuantityInStock()) {

                MessageDialog.showError(
                        this,
                        "Insufficient Stock",
                        "Requested quantity exceeds the available stock."
                );

                return;
            }

            PrescriptionItem item = new PrescriptionItem(
                    medication.getMedicationId(),
                    dosage,
                    duration,
                    quantity,
                    0
            );

            prescriptionItems.add(item);

            tableModel.addRow(new Object[]{
                    medication.getMedicationId(),
                    dosage,
                    duration,
                    quantity
            });

            dosageField.setText("");
            durationField.setText("");
            quantityField.setText("");

        } catch (NumberFormatException ex) {

            MessageDialog.showError(
                    this,
                    "Invalid Data",
                    "Duration and quantity must be positive whole numbers."
            );

        } catch (IllegalArgumentException ex) {

            MessageDialog.showError(
                    this,
                    "Invalid Prescription",
                    ex.getMessage()
            );
        }
    }

    private void removeSelectedItem() {

        int selectedRow = itemsTable.getSelectedRow();

        if (selectedRow < 0) {

            MessageDialog.showInfo(
                    this,
                    "Select Item",
                    "Please select a prescription item first."
            );

            return;
        }

        prescriptionItems.remove(selectedRow);

        tableModel.removeRow(selectedRow);
    }

    private void savePrescription() {

        if (prescriptionItems.isEmpty()) {

            MessageDialog.showError(
                    this,
                    "Empty Prescription",
                    "Add at least one medication before saving."
            );

            return;
        }

        String prescriptionId =
                "RX-" + System.currentTimeMillis();

        Result<Prescription> result =
                facade.createPrescription(
                        prescriptionId,
                        consultationId,
                        LocalDateTime.now(),
                        new ArrayList<>(prescriptionItems)
                );

        if (!result.isOk()) {

            MessageDialog.showError(
                    this,
                    "Creation Failed",
                    "Unable to create prescription: " + result.getError()
            );

            return;
        }

        MessageDialog.showSuccess(
                this,
                "Success",
                "Prescription created successfully.\nPrescription ID: "
                        + result.getValue().getPrescriptionId()
        );

        prescriptionItems.clear();

        tableModel.setRowCount(0);

        dosageField.setText("");
        durationField.setText("");
        quantityField.setText("");
    }

    private JPanel createCard() {

        JPanel card = new JPanel();

        card.setBackground(Theme.WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(Theme.BORDER),
                        BorderFactory.createEmptyBorder(20, 20, 20, 20)
                )
        );

        return card;
    }
}