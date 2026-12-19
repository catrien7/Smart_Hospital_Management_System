/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.smarthospitalmanagmentsystem.gui.common;

/**
 *
 * @author youssra67
 */

import com.mycompany.smarthospitalmanagmentsystem.gui.components.MessageDialog;
import com.mycompany.smarthospitalmanagmentsystem.gui.components.PrimaryButton;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.Theme;
import com.mycompany.smarthospitalmanagmentsystem.gui.theme.UIConstants;
import com.mycompany.smarthospitalmanagmentsystem.services.AuthService;
import com.mycompany.smarthospitalmanagmentsystem.staff.User;
import com.mycompany.smarthospitalmanagmentsystem.util.Result;

import javax.swing.*;
import java.awt.*;
import java.util.Objects;
import java.util.function.Consumer;

public class LoginPanel extends JPanel {

    private final AuthService authService;
    private final Consumer<User> onLoginSuccess;

    private final JTextField txtUsername = new JTextField(20);
    private final JPasswordField txtPassword = new JPasswordField(20);
    private final PrimaryButton btnLogin = new PrimaryButton("Sign In");
    private final JLabel lblStatus = new JLabel(" ");

    public LoginPanel(AuthService authService, Consumer<User> onLoginSuccess) {
        this.authService = Objects.requireNonNull(authService);
        this.onLoginSuccess = Objects.requireNonNull(onLoginSuccess);
        initUI();
        wireActions();
    }

    private void initUI() {
        setLayout(new GridBagLayout());
        setBackground(Theme.BACKGROUND);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Theme.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(28, 32, 28, 32)
        ));

        JLabel title = new JLabel("Smart Hospital Management System");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Sign in with an active account to continue");
        subtitle.setFont(UIConstants.FONT_REGULAR);
        subtitle.setForeground(Theme.TEXT_SECONDARY);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(UIConstants.FONT_MEDIUM);
        lblUser.setForeground(Theme.TEXT_PRIMARY);
        lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtUsername.setFont(UIConstants.FONT_REGULAR);
        txtUsername.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtUsername.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(UIConstants.FONT_MEDIUM);
        lblPass.setForeground(Theme.TEXT_PRIMARY);
        lblPass.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtPassword.setFont(UIConstants.FONT_REGULAR);
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtPassword.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        lblStatus.setFont(UIConstants.FONT_REGULAR);
        lblStatus.setForeground(Theme.ERROR);
        lblStatus.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(20));

        card.add(lblUser);
        card.add(Box.createVerticalStrut(6));
        card.add(txtUsername);
        card.add(Box.createVerticalStrut(14));

        card.add(lblPass);
        card.add(Box.createVerticalStrut(6));
        card.add(txtPassword);
        card.add(Box.createVerticalStrut(20));

        card.add(btnLogin);
        card.add(Box.createVerticalStrut(10));
        card.add(lblStatus);

        add(card);
    }

    private void wireActions() {
        btnLogin.addActionListener(e -> attemptLogin());
        txtPassword.addActionListener(e -> attemptLogin());
    }

    private void attemptLogin() {
        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());

        Result<User> res = authService.login(username, password);
        if (!res.isOk() || res.getValue() == null) {
            String msg = res.getError() != null ? res.getError().message() : "Login failed.";
            lblStatus.setText(msg);
            MessageDialog.showError(this, "Login Failed", msg);
            return;
        }

        lblStatus.setText(" ");
        txtPassword.setText("");
        onLoginSuccess.accept(res.getValue());
    }
}
