/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.services;

/**
 *
 * @author youssra67
 */


import com.mycompany.smarthospitalmanagmentsystem.proxy.Session;
import com.mycompany.smarthospitalmanagmentsystem.repository.UserRepository;
import com.mycompany.smarthospitalmanagmentsystem.staff.User;
import com.mycompany.smarthospitalmanagmentsystem.util.errors.ErrorCode;
import com.mycompany.smarthospitalmanagmentsystem.util.Result;

import java.util.Objects;
import java.util.Optional;

public class AuthService {

    public enum AuthError implements ErrorCode {
        INVALID_CREDENTIALS("Invalid username or password."),
        INACTIVE_ACCOUNT("This account is inactive. Please contact an administrator.");

        private final String message;

        AuthError(String message) {
            this.message = message;
        }

        @Override
        public String message() {
            return message;
        }
    }

    private final UserRepository userRepository;
    private final Session session;

    public AuthService(UserRepository userRepository, Session session) {
        this.userRepository = Objects.requireNonNull(userRepository);
        this.session = Objects.requireNonNull(session);
    }

    public Result<User> login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            return Result.fail(AuthError.INVALID_CREDENTIALS);
        }

        String target = username.trim();
        Optional<User> match = userRepository.findAll().stream()
                .filter(u -> u.getUsername() != null && u.getUsername().equalsIgnoreCase(target))
                .findFirst();

        if (match.isEmpty()) {
            return Result.fail(AuthError.INVALID_CREDENTIALS);
        }

        User user = match.get();
        if (user.getPasswordHash() == null || !user.getPasswordHash().equals(password)) {
            return Result.fail(AuthError.INVALID_CREDENTIALS);
        }

        if (!user.isActive()) {
            return Result.fail(AuthError.INACTIVE_ACCOUNT);
        }

        session.login(user);
        return Result.ok(user);
    }

    public void logout() {
        session.logout();
    }
}
