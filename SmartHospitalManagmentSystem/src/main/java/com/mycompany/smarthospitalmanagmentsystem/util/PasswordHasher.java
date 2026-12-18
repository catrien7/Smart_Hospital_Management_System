/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.util;

/**
 *
 * @author youssra67
 */

public interface PasswordHasher {
    String hash(String plain);
    boolean matches(String plain, String hash);
}