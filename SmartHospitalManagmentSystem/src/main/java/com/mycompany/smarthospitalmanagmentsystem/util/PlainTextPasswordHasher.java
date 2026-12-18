/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.util;

/**
 *
 * @author youssra67
 */
//this does nothing for now bas just in case we wanted to add it in the future
public class PlainTextPasswordHasher implements PasswordHasher {
    @Override public String hash(String plain) { return plain; }
    @Override public boolean matches(String plain, String stored) {
        return plain != null && plain.equals(stored);
    }
}
