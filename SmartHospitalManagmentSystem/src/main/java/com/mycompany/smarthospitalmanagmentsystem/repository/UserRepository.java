/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.repository;

/**
 *
 * @author youssra67
 */
import com.mycompany.smarthospitalmanagmentsystem.staff.User;
import java.util.List;
import java.util.Optional;

public interface UserRepository {
    void save(User user);                  // add or update (doctors are users too)
    Optional<User> findById(String id);
    List<User> findAll();
    boolean existsByUsername(String username);
    User FindByUserName(String userName);
}