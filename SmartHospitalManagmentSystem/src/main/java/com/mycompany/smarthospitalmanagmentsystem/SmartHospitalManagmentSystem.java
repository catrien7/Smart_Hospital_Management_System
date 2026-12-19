package com.mycompany.smarthospitalmanagmentsystem;

import com.mycompany.smarthospitalmanagmentsystem.gui.common.MainFrame;

import javax.swing.SwingUtilities;


public class SmartHospitalManagmentSystem {

    private static final String DATA = "data/";
    private static final String USERS_FILE = DATA + "users.ser";
    private static final String INVOICES_FILE = DATA + "invoices.ser";

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {


        SwingUtilities.invokeLater(() -> {

            new MainFrame();

        });
    }
}