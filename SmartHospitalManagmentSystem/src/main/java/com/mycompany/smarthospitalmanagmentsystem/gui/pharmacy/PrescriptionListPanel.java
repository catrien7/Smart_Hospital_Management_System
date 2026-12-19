package com.mycompany.smarthospitalmanagmentsystem.gui.pharmacy;

import com.mycompany.smarthospitalmanagmentsystem.domain.pharmacy.Prescription;
import com.mycompany.smarthospitalmanagmentsystem.facade.ClinicalPharmacyFacade;
import com.mycompany.smarthospitalmanagmentsystem.gui.components.*;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.Theme;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;

public class PrescriptionListPanel extends JPanel {
    private final ClinicalPharmacyFacade facade;
    private final DefaultTableModel model=new DefaultTableModel(new Object[]{"Prescription ID","Consultation ID","Created","Status"},0){public boolean isCellEditable(int r,int c){return false;}};
    private final JTable table=new JTable(model);
    public PrescriptionListPanel(ClinicalPharmacyFacade facade){this.facade=facade;setLayout(new BorderLayout(10,10));setBackground(Theme.BACKGROUND);table.setRowHeight(34);JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT));actions.setBackground(Theme.WHITE);PrimaryButton details=new PrimaryButton("View Details");PrimaryButton dispense=new PrimaryButton("Dispense");PrimaryButton reject=new PrimaryButton("Reject");PrimaryButton refresh=new PrimaryButton("Refresh");actions.add(details);actions.add(dispense);actions.add(reject);actions.add(refresh);add(actions,BorderLayout.NORTH);add(new JScrollPane(table),BorderLayout.CENTER);details.addActionListener(e->showDetails());dispense.addActionListener(e->openDispense());reject.addActionListener(e->reject());refresh.addActionListener(e->refreshData());refreshData();}
    public void refreshData(){model.setRowCount(0);var result=facade.getAllPrescriptions();if(!result.isOk()){MessageDialog.showError(this,"Prescriptions",result.getError().message());return;}for(Prescription p:result.getValue())model.addRow(new Object[]{p.getPrescriptionId(),p.getConsultationId(),p.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),p.getStatus()});}
    private Prescription selected(){int row=table.getSelectedRow();if(row<0){MessageDialog.showInfo(this,"Select prescription","Select a prescription first.");return null;}String id=String.valueOf(table.getValueAt(table.convertRowIndexToModel(row),0));var r=facade.getPrescriptionById(id);return r.isOk()?r.getValue():null;}
    private void showDetails(){Prescription p=selected();if(p!=null)new PrescriptionDetailsDialog(SwingUtilities.getWindowAncestor(this),facade,p,this::refreshData).setVisible(true);}
    private void openDispense(){Prescription p=selected();if(p!=null)new DispenseMedicationDialog(SwingUtilities.getWindowAncestor(this),facade,p,this::refreshData).setVisible(true);}
    private void reject(){Prescription p=selected();if(p==null)return;String reason=JOptionPane.showInputDialog(this,"Reason for rejection:");if(reason==null)return;var r=facade.rejectPrescription(p.getPrescriptionId(),reason);if(r.isOk()){MessageDialog.showSuccess(this,"Rejected","Prescription rejected.");refreshData();}else MessageDialog.showError(this,"Could not reject",r.getError().message());}
}
