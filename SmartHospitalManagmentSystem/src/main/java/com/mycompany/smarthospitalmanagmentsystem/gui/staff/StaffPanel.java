/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.gui.staff;

/**
 *
 * @author youssra67
 */
import com.mycompany.smarthospitalmanagmentsystem.gui.components.MessageDialog;
import com.mycompany.smarthospitalmanagmentsystem.gui.components.PrimaryButton;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.Theme;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.UIConstants;
import com.mycompany.smarthospitalmanagmentsystem.proxy.Session;
import com.mycompany.smarthospitalmanagmentsystem.proxy.StaffProxy;
import com.mycompany.smarthospitalmanagmentsystem.staff.User;
import com.mycompany.smarthospitalmanagmentsystem.util.Result;
import com.mycompany.smarthospitalmanagmentsystem.util.Role;
import com.mycompany.smarthospitalmanagmentsystem.staff.*;
import com.mycompany.smarthospitalmanagmentsystem.repository.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Objects;

public class StaffPanel extends JPanel {

    private final StaffProxy staffProxy;
    private final Session session;
    private final DepartmentRepository departmentRepository;

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "Full Name", "Username", "Role", "Phone", "Email", "Status"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(tableModel);
    private final PrimaryButton btnAdd = new PrimaryButton("Add User");
    private final JButton btnEdit = new JButton("Edit User");
    private final JButton btnToggleActive = new JButton("Deactivate / Activate");
    private final JButton btnRefresh = new JButton("Refresh");
    private final JLabel lblAccessNote = new JLabel(" ");

    public StaffPanel(StaffProxy staffProxy, Session session, DepartmentRepository departmentRepository) {
        this.staffProxy = Objects.requireNonNull(staffProxy);
        this.session = Objects.requireNonNull(session);
        this.departmentRepository = departmentRepository;
        initUI();
        wireActions();
        refreshUsers();
    }

    private void initUI() {
        setLayout(new BorderLayout(12, 12));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel title = new JLabel("Staff Management");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);

        lblAccessNote.setFont(UIConstants.FONT_REGULAR);
        lblAccessNote.setForeground(Theme.ERROR);

        topBar.add(title, BorderLayout.WEST);
        topBar.add(lblAccessNote, BorderLayout.EAST);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(26);
        JScrollPane scrollPane = new JScrollPane(table);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(btnRefresh);
        actions.add(btnToggleActive);
        actions.add(btnEdit);
        actions.add(btnAdd);

        add(topBar, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
    }

    private void wireActions() {
        btnRefresh.addActionListener(e -> refreshUsers());
        btnAdd.addActionListener(e -> openAddDialog());
        btnEdit.addActionListener(e -> openEditDialog());
        btnToggleActive.addActionListener(e -> toggleActiveStatus());
    }

    public final void refreshUsers() {
        boolean isAdmin = staffProxy.isAuthorizedAdmin();
        btnAdd.setEnabled(isAdmin);
        btnEdit.setEnabled(isAdmin);
        btnToggleActive.setEnabled(isAdmin);
        lblAccessNote.setText(isAdmin ? " " : "Administrator access required to view or manage staff.");

        tableModel.setRowCount(0);
        if (!isAdmin) {
            return;
        }

        List<User> users = staffProxy.getAllStaff();
        for (User u : users) {
            tableModel.addRow(new Object[]{
                u.getId(),
                u.getFullName(),
                u.getUsername(),
                u.getRole(),
                u.getPhone(),
                u.getEmail(),
                u.isActive() ? "Active" : "Inactive"
            });
        }
    }

    private String selectedUserId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            MessageDialog.showError(this, "No Selection", "Please select a staff member first.");
            return null;
        }
        return String.valueOf(tableModel.getValueAt(row, 0));
    }

    private void openAddDialog() {
        JTextField txtName = new JTextField(18);
        JTextField txtUsername = new JTextField(18);
        JPasswordField txtPassword = new JPasswordField(18);
        JTextField txtPhone = new JTextField(18);
        JTextField txtEmail = new JTextField(18);
        JComboBox<Role> cmbRole = new JComboBox<>(Role.values());

        // Doctor-specific controls (details + working hours start/end only)
        java.util.List<Department> departments = departmentRepository.findAll();
        JComboBox<Department> cmbDepartment = new JComboBox<>(departments.toArray(new Department[0]));
        cmbDepartment.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Department d) {
                    setText(d.getId() + " - " + d.getName());
                }
                return this;
            }
        });

        JTextField txtSpecialty = new JTextField(18);
        JTextField txtFee = new JTextField("100.00", 18);
        JSpinner spnSlotMinutes = new JSpinner(new SpinnerNumberModel(30, 5, 120, 5));

        JTextField txtStartTime = new JTextField("09:00", 8);
        JTextField txtEndTime = new JTextField("17:00", 8);

        JPanel doctorPanel = new JPanel(new GridLayout(0, 2, 8, 8));
        doctorPanel.setBorder(BorderFactory.createTitledBorder("Doctor Details & Working Hours"));
        doctorPanel.add(new JLabel("Department:"));
        doctorPanel.add(cmbDepartment);
        doctorPanel.add(new JLabel("Specialty:"));
        doctorPanel.add(txtSpecialty);
        doctorPanel.add(new JLabel("Consultation Fee:"));
        doctorPanel.add(txtFee);
        doctorPanel.add(new JLabel("Slot Minutes (5-120):"));
        doctorPanel.add(spnSlotMinutes);
        doctorPanel.add(new JLabel("Start Time (HH:mm):"));
        doctorPanel.add(txtStartTime);
        doctorPanel.add(new JLabel("End Time (HH:mm):"));
        doctorPanel.add(txtEndTime);

        JPanel baseForm = new JPanel(new GridLayout(0, 2, 8, 8));
        baseForm.add(new JLabel("Full Name:"));
        baseForm.add(txtName);
        baseForm.add(new JLabel("Username:"));
        baseForm.add(txtUsername);
        baseForm.add(new JLabel("Password:"));
        baseForm.add(txtPassword);
        baseForm.add(new JLabel("Phone:"));
        baseForm.add(txtPhone);
        baseForm.add(new JLabel("Email:"));
        baseForm.add(txtEmail);
        baseForm.add(new JLabel("Role:"));
        baseForm.add(cmbRole);

        JPanel container = new JPanel(new BorderLayout(0, 10));
        container.add(baseForm, BorderLayout.NORTH);
        container.add(doctorPanel, BorderLayout.CENTER);

        Runnable updateDoctorVisibility = () -> {
            boolean isDoctor = cmbRole.getSelectedItem() == Role.DOCTOR;
            doctorPanel.setVisible(isDoctor);
            Window win = SwingUtilities.getWindowAncestor(container);
            if (win != null) {
                win.pack();
            }
        };
        cmbRole.addActionListener(e -> updateDoctorVisibility.run());
        doctorPanel.setVisible(cmbRole.getSelectedItem() == Role.DOCTOR);

        int choice = JOptionPane.showConfirmDialog(
                this,
                container,
                "Add Staff User",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        Role selectedRole = (Role) cmbRole.getSelectedItem();
        DoctorDetails details = null;
        java.time.LocalTime start = null;
        java.time.LocalTime end = null;

        if (selectedRole == Role.DOCTOR) {
            Department selectedDept = (Department) cmbDepartment.getSelectedItem();
            String deptId = selectedDept != null ? selectedDept.getId() : null;

            java.math.BigDecimal fee;
            try {
                fee = new java.math.BigDecimal(txtFee.getText().trim());
            } catch (NumberFormatException ex) {
                MessageDialog.showError(this, "Invalid Fee", "Please enter a valid numeric consultation fee.");
                return;
            }

            try {
                start = java.time.LocalTime.parse(txtStartTime.getText().trim());
                end = java.time.LocalTime.parse(txtEndTime.getText().trim());
            } catch (java.time.format.DateTimeParseException ex) {
                MessageDialog.showError(this, "Invalid Time", "Use HH:mm format (e.g., 09:00 and 17:00).");
                return;
            }

            if (!start.isBefore(end)) {
                MessageDialog.showError(this, "Invalid Working Hours", "Start time must be before end time.");
                return;
            }

            int slotMinutes = (Integer) spnSlotMinutes.getValue();
            details = new DoctorDetails(deptId, txtSpecialty.getText(), fee, slotMinutes);
        }

        Result<User> res = staffProxy.addStaff(
                txtName.getText(),
                txtUsername.getText(),
                new String(txtPassword.getPassword()),
                txtPhone.getText(),
                txtEmail.getText(),
                selectedRole,
                details
        );

        if (!res.isOk()) {
            MessageDialog.showError(this, "Add Failed", res.getError().message());
            return;
        }

        if (selectedRole == Role.DOCTOR && start != null && end != null) {
            for (java.time.DayOfWeek d : java.time.DayOfWeek.values()) {
                Result<Doctor> hoursRes = staffProxy.setWorkingHours(res.getValue().getId(), d, start, end);
                if (!hoursRes.isOk()) {
                    MessageDialog.showError(this, "Working Hours Failed", hoursRes.getError().message());
                    break;
                }
            }
        }

        refreshUsers();
        MessageDialog.showInfo(this, "Success", "User added: " + res.getValue().getUsername());
    }

    private void openEditDialog() {
        String id = selectedUserId();
        if (id == null) {
            return;
        }

        staffProxy.findById(id).ifPresent(user -> {
            JTextField txtName = new JTextField(user.getFullName(), 18);
            JTextField txtPhone = new JTextField(user.getPhone(), 18);
            JTextField txtEmail = new JTextField(user.getEmail(), 18);

            JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
            form.add(new JLabel("Full Name:"));
            form.add(txtName);
            form.add(new JLabel("Phone:"));
            form.add(txtPhone);
            form.add(new JLabel("Email:"));
            form.add(txtEmail);

            int choice = JOptionPane.showConfirmDialog(this, form, "Edit Staff User (" + id + ")",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (choice != JOptionPane.OK_OPTION) {
                return;
            }

            Result<User> res = staffProxy.editStaff(id, txtName.getText(), txtPhone.getText(), txtEmail.getText());
            if (!res.isOk()) {
                MessageDialog.showError(this, "Update Failed", res.getError().message());
                return;
            }

            refreshUsers();
            MessageDialog.showInfo(this, "Updated", "User details updated.");
        });
    }

    private void toggleActiveStatus() {
        String id = selectedUserId();
        if (id == null) {
            return;
        }

        staffProxy.findById(id).ifPresent(user -> {
            boolean currentlyActive = user.isActive();
            Result<User> res = currentlyActive
                    ? staffProxy.deactivateStaff(id)
                    : staffProxy.activateStaff(id);

            if (!res.isOk()) {
                MessageDialog.showError(this, "Status Change Failed", res.getError().message());
                return;
            }

            refreshUsers();
            MessageDialog.showInfo(this, "Status Updated",
                    user.getUsername() + " is now " + (currentlyActive ? "Inactive" : "Active") + ".");
        });
    }
}
