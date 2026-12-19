/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.proxy;

import com.mycompany.smarthospitalmanagmentsystem.staff.User;

/**
 *
 * @author youssra67
 */
public final class Session {
    private User currentUser;                       // changes on login/logout
    public void login(User u)  { currentUser = u; }
    public void logout()       { currentUser = null; }
    public User getCurrentUser() { return currentUser; }
}