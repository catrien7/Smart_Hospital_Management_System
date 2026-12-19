package com.mycompany.smarthospitalmanagmentsystem.gui.pharmacy;

import com.mycompany.smarthospitalmanagmentsystem.domain.pharmacy.Medication;
import com.mycompany.smarthospitalmanagmentsystem.facade.ClinicalPharmacyFacade;
import com.mycompany.smarthospitalmanagmentsystem.gui.components.*;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class InventoryPanel extends JPanel {
    private final ClinicalPharmacyFacade facade;
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Medication ID", "Medication", "Strength", "Form", "Stock", "Reorder Level", "Unit Price", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final javax.swing.table.TableRowSorter<DefaultTableModel> sorter = new javax.swing.table.TableRowSorter<>(model);
    private final SearchBar search = new SearchBar("Search medication name or ID...");

    public InventoryPanel(ClinicalPharmacyFacade facade) {
        this.facade = facade;
        setLayout(new BorderLayout(12,12)); setBackground(Theme.BACKGROUND);
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT,10,5)); top.setBackground(Theme.WHITE);
        top.add(search);
        PrimaryButton add = new PrimaryButton("Add Medication");
        PrimaryButton stock = new PrimaryButton("Add Stock");
        PrimaryButton refresh = new PrimaryButton("Refresh");
        top.add(add); top.add(stock); top.add(refresh); add(top,BorderLayout.NORTH);
        table.setRowSorter(sorter); table.setRowHeight(34); table.setFont(UIConstants.FONT_REGULAR); table.getTableHeader().setFont(UIConstants.FONT_MEDIUM);
        JScrollPane scroll = new JScrollPane(table); scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER)); add(scroll,BorderLayout.CENTER);
        search.getSearchField().getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
            public void insertUpdate(javax.swing.event.DocumentEvent e){filter();} public void removeUpdate(javax.swing.event.DocumentEvent e){filter();} public void changedUpdate(javax.swing.event.DocumentEvent e){filter();}
        });
        add.addActionListener(e -> new MedicationFormDialog(SwingUtilities.getWindowAncestor(this),facade,this::refreshData).setVisible(true));
        stock.addActionListener(e -> addStock()); refresh.addActionListener(e -> refreshData());
        refreshData();
    }

    public void refreshData() {
        model.setRowCount(0);
        var result=facade.getAllMedications();
        if(!result.isOk()){MessageDialog.showError(this,"Inventory",result.getError().message());return;}
        for(Medication m:result.getValue()) model.addRow(new Object[]{m.getMedicationId(),m.getName(),m.getStrength(),m.getDosageForm(),m.getQuantityInStock(),m.getReorderLevel(),String.format("EGP %.2f",m.getUnitPrice()),status(m)});
        filter();
    }
    private String status(Medication m){return !m.isActive()?"Inactive":m.getQuantityInStock()==0?"Out of Stock":m.isLowStock()?"Low Stock":"In Stock";}
    private void filter(){String q=search.getSearchText().toLowerCase(); sorter.setRowFilter(q.isEmpty()?null:javax.swing.RowFilter.regexFilter("(?i)"+java.util.regex.Pattern.quote(q),0,1));}
    private void addStock(){int row=table.getSelectedRow(); if(row<0){MessageDialog.showInfo(this,"Select medication","Select a medication row first.");return;} String id=String.valueOf(table.getValueAt(table.convertRowIndexToModel(row),0)); String input=JOptionPane.showInputDialog(this,"Quantity to add:"); if(input==null)return; try{int amount=Integer.parseInt(input.trim()); if(amount<=0)throw new NumberFormatException(); var result=facade.updateStock(id,amount); if(result.isOk()){MessageDialog.showSuccess(this,"Stock updated","New stock: "+result.getValue().getQuantityInStock());refreshData();}else MessageDialog.showError(this,"Could not update stock",result.getError().message());}catch(NumberFormatException ex){MessageDialog.showError(this,"Invalid quantity","Enter a positive whole number.");}}
}
