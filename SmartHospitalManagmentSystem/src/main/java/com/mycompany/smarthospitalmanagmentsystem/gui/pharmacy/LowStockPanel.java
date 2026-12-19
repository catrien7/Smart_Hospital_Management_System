package com.mycompany.smarthospitalmanagmentsystem.gui.pharmacy;

import com.mycompany.smarthospitalmanagmentsystem.domain.pharmacy.Medication;
import com.mycompany.smarthospitalmanagmentsystem.facade.ClinicalPharmacyFacade;
import com.mycompany.smarthospitalmanagmentsystem.gui.components.MessageDialog;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.Theme;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class LowStockPanel extends JPanel {
    private final ClinicalPharmacyFacade facade;
    private final DefaultTableModel model=new DefaultTableModel(new Object[]{"ID","Medication","Strength","Available","Reorder Level"},0){public boolean isCellEditable(int r,int c){return false;}};
    public LowStockPanel(ClinicalPharmacyFacade facade){this.facade=facade;setLayout(new BorderLayout(10,10));setBackground(Theme.BACKGROUND);JTable table=new JTable(model);table.setRowHeight(34);add(new JScrollPane(table),BorderLayout.CENTER);JButton refresh=new JButton("Refresh");refresh.addActionListener(e->refreshData());add(refresh,BorderLayout.NORTH);refreshData();}
    public void refreshData(){model.setRowCount(0);var result=facade.getLowStockMedications();if(!result.isOk()){MessageDialog.showError(this,"Low stock",result.getError().message());return;}for(Medication m:result.getValue())if(m.isActive())model.addRow(new Object[]{m.getMedicationId(),m.getName(),m.getStrength(),m.getQuantityInStock(),m.getReorderLevel()});}
}
