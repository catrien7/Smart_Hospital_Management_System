package com.mycompany.smarthospitalmanagmentsystem.gui.pharmacy;

import com.mycompany.smarthospitalmanagmentsystem.domain.pharmacy.*;
import com.mycompany.smarthospitalmanagmentsystem.facade.ClinicalPharmacyFacade;
import javax.swing.*;
import java.awt.*;

public class PrescriptionDetailsDialog extends JDialog {
    public PrescriptionDetailsDialog(Window owner,ClinicalPharmacyFacade facade,Prescription prescription,Runnable onChanged){super(owner,"Prescription Details - "+prescription.getPrescriptionId(),ModalityType.APPLICATION_MODAL);setSize(650,380);setLocationRelativeTo(owner);String[] cols={"Medication ID","Medication","Dosage","Duration","Prescribed","Dispensed","Remaining"};Object[][] rows=new Object[prescription.getItems().size()][cols.length];for(int i=0;i<prescription.getItems().size();i++){PrescriptionItem item=prescription.getItems().get(i);var med=facade.getMedicationById(item.getMedicationId());String name=med.isOk()?med.getValue().getName():"Unknown";rows[i]=new Object[]{item.getMedicationId(),name,item.getDosage(),item.getDurationDays(),item.getQuantityPrescribed(),item.getQuantityDispensed(),item.getRemainingQuantity()};}JTable table=new JTable(rows,cols);table.setRowHeight(30);add(new JScrollPane(table),BorderLayout.CENTER);JLabel status=new JLabel("Status: "+prescription.getStatus()+ (prescription.isRejected()?" | Reason: "+prescription.getRejectionReason():""));status.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));add(status,BorderLayout.SOUTH);}
}
