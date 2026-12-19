package com.mycompany.smarthospitalmanagmentsystem.gui.pharmacy;

import com.mycompany.smarthospitalmanagmentsystem.facade.ClinicalPharmacyFacade;
import com.mycompany.smarthospitalmanagmentsystem.gui.components.BasePanel;
import javax.swing.*;
import java.awt.*;

/** Pharmacy workspace: inventory, low-stock items and prescriptions. */
public class PharmacyPanel extends BasePanel {
    private final InventoryPanel inventoryPanel;
    private final LowStockPanel lowStockPanel;
    private final PrescriptionListPanel prescriptionPanel;

    public PharmacyPanel(ClinicalPharmacyFacade facade) {
        super("Pharmacy", "Manage medication inventory and fulfill prescriptions.");
        inventoryPanel = new InventoryPanel(facade);
        lowStockPanel = new LowStockPanel(facade);
        prescriptionPanel = new PrescriptionListPanel(facade);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Inventory", inventoryPanel);
        tabs.addTab("Low Stock", lowStockPanel);
        tabs.addTab("Prescriptions", prescriptionPanel);
        addSection(tabs);
    }

    public void refreshData() {
        inventoryPanel.refreshData();
        lowStockPanel.refreshData();
        prescriptionPanel.refreshData();
    }
}
