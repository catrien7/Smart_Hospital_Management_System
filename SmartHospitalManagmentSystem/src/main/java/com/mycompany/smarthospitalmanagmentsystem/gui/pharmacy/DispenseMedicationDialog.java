package com.mycompany.smarthospitalmanagmentsystem.gui.pharmacy;

import com.mycompany.smarthospitalmanagmentsystem.domain.pharmacy.*;
import com.mycompany.smarthospitalmanagmentsystem.facade.ClinicalPharmacyFacade;
import com.mycompany.smarthospitalmanagmentsystem.gui.components.MessageDialog;
import com.mycompany.smarthospitalmanagmentsystem.gui.components.PrimaryButton;
import javax.swing.*;
import java.awt.*;

public class DispenseMedicationDialog extends JDialog {
    private final ClinicalPharmacyFacade facade;private final Prescription prescription;private final Runnable onChanged;private final JComboBox<PrescriptionItem> items=new JComboBox<>();private final JTextField quantity=new JTextField("1");
    public DispenseMedicationDialog(Window owner,ClinicalPharmacyFacade facade,Prescription prescription,Runnable onChanged){super(owner,"Dispense Medication",ModalityType.APPLICATION_MODAL);this.facade=facade;this.prescription=prescription;this.onChanged=onChanged;setSize(460,220);setLocationRelativeTo(owner);JPanel form=new JPanel(new GridLayout(2,2,10,10));form.setBorder(BorderFactory.createEmptyBorder(18,18,18,18));form.add(new JLabel("Prescription item"));for(PrescriptionItem item:prescription.getItems())if(item.getRemainingQuantity()>0)items.addItem(item);form.add(items);form.add(new JLabel("Quantity to dispense"));form.add(quantity);PrimaryButton submit=new PrimaryButton("Confirm Dispensing");submit.addActionListener(e->dispense());add(form,BorderLayout.CENTER);add(submit,BorderLayout.SOUTH);if(items.getItemCount()==0)submit.setEnabled(false);}
    private void dispense(){PrescriptionItem item=(PrescriptionItem)items.getSelectedItem();if(item==null)return;try{int amount=Integer.parseInt(quantity.getText().trim());var result=facade.dispenseMedication(prescription.getPrescriptionId(),item.getMedicationId(),amount);if(result.isOk()){MessageDialog.showSuccess(this,"Dispensed","Medication dispensed. New status: "+result.getValue().getStatus());onChanged.run();dispose();}else MessageDialog.showError(this,"Dispensing failed",result.getError().message());}catch(NumberFormatException ex){MessageDialog.showError(this,"Invalid quantity","Enter a positive whole number.");}}
}
