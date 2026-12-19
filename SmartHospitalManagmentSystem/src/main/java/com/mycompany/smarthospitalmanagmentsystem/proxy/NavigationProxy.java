/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.proxy;

/**
 *
 * @author youssra67
 */

import com.mycompany.smarthospitalmanagmentsystem.util.Role;
import com.mycompany.smarthospitalmanagmentsystem.staff.User;

public class NavigationProxy {

    private final Session session;

    public NavigationProxy(Session session) {
        this.session = session;
    }

    public boolean canOpenPage(String pageName) {
        if (session == null || session.getCurrentUser() == null) {
            return false;
        }
        User user = session.getCurrentUser();
        Role role = user.getRole();
        if (role == null) {
            return false;
        }
        if (role == Role.ADMINISTRATOR) {
            return true;
        }

        return switch (pageName) {
            case "Dashboard" -> true;
            case "Clinical", "Consultation Workspace", "Patients", "Appointments", "Queue" ->
                    role == Role.DOCTOR ||  role == Role.RECEPTIONIST;
            case "Pharmacy" -> role == Role.PHARMACIST;
            case "Billing" -> role == Role.ACCOUNTANT || role == Role.RECEPTIONIST;
            case "Reports" -> false;
            case "Staff" -> false;
            default -> false;
        };
    }
}

