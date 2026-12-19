package com.mycompany.smarthospitalmanagmentsystem.gui.pharmacy;

import com.mycompany.smarthospitalmanagmentsystem.facade.ClinicalPharmacyFacade;
import com.mycompany.smarthospitalmanagmentsystem.gui.components.*;
import javax.swing.*;
import java.awt.*;

public class MedicationFormDialog extends JDialog {
    private final ClinicalPharmacyFacade facade; private final Runnable onSaved;
    private final JTextField id=new JTextField(),name=new JTextField(),strength=new JTextField(),form=new JTextField(),frequency=new JTextField(),price=new JTextField(),stock=new JTextField(),reorder=new JTextField(),instructions=new JTextField();
    private final JCheckBox active=new JCheckBox("Active",true);
    public MedicationFormDialog(Window owner,ClinicalPharmacyFacade facade,Runnable onSaved){super(owner,"Add Medication",ModalityType.APPLICATION_MODAL);this.facade=facade;this.onSaved=onSaved;setSize(480,570);setLocationRelativeTo(owner);JPanel fields=new JPanel(new GridLayout(0,2,10,10));fields.setBorder(BorderFactory.createEmptyBorder(18,18,18,18));addField(fields,"Medication ID",id);addField(fields,"Name",name);addField(fields,"Strength",strength);addField(fields,"Dosage form",form);addField(fields,"Frequency",frequency);addField(fields,"Unit price (EGP)",price);addField(fields,"Initial stock",stock);addField(fields,"Reorder level",reorder);addField(fields,"Instructions",instructions);fields.add(new JLabel("Availability"));fields.add(active);PrimaryButton save=new PrimaryButton("Save Medication");save.addActionListener(e->save());add(new JScrollPane(fields),BorderLayout.CENTER);add(save,BorderLayout.SOUTH);}
    private void addField(JPanel p,String label,JTextField field){p.add(new JLabel(label));p.add(field);}
    private void save(){try{double p=Double.parseDouble(price.getText().trim());int q=Integer.parseInt(stock.getText().trim()),r=Integer.parseInt(reorder.getText().trim());var result=facade.addMedication(id.getText(),name.getText(),strength.getText(),form.getText(),frequency.getText(),p,q,r,active.isSelected(),instructions.getText());if(result.isOk()){MessageDialog.showSuccess(this,"Saved","Medication added successfully.");onSaved.run();dispose();}else MessageDialog.showError(this,"Could not save",result.getError().message());}catch(NumberFormatException ex){MessageDialog.showError(this,"Invalid values","Price must be numeric; stock and reorder level must be whole numbers.");}catch(IllegalArgumentException ex){MessageDialog.showError(this,"Invalid medication",ex.getMessage());}}
}
