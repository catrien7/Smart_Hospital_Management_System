package com.mycompany.smarthospitalmanagmentsystem.gui.common;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import com.mycompany.smarthospitalmanagmentsystem.services.authService;
import com.mycompany.smarthospitalmanagmentsystem.staff.User;
import com.mycompany.smarthospitalmanagmentsystem.util.Result;

public class LoginFrame extends JPanel implements ActionListener {

    private authService authSer;
    private JTextField userField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private Runnable onLoginSuccess;
    public LoginFrame(authService authSer) {
        this.authSer = authSer;

        setLayout(new GridLayout(7, 1, 10, 10));
        setBackground(new Color(240, 245, 250));
        setBorder(BorderFactory.createEmptyBorder(40, 100, 40, 100));

        JLabel title = new JLabel("Smart Hospital System", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(new Color(35, 65, 100));

        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(new Font("Arial", Font.BOLD, 14));

        userField = new JTextField();
        userField.setPreferredSize(new Dimension(250, 35));
        userField.setFont(new Font("Arial", Font.PLAIN, 14));

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(new Font("Arial", Font.BOLD, 14));

        passwordField = new JPasswordField();
        passwordField.setPreferredSize(new Dimension(250, 35));
        passwordField.setFont(new Font("Arial", Font.PLAIN, 14));

        loginButton = new JButton("Login");
        loginButton.setPreferredSize(new Dimension(250, 40));
        loginButton.setBackground(new Color(40, 90, 140));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("Arial", Font.BOLD, 15));
        loginButton.setFocusPainted(false);
        loginButton.setBorderPainted(false);
        loginButton.addActionListener(this);
        
        add(title);
        add(userLabel);
        add(userField);
        add(passwordLabel);
        add(passwordField);
        add(loginButton);
    }
    
    
    public void setOnLoginSuccess(Runnable callback) {
    this.onLoginSuccess = callback;}

    
    @Override
    public void actionPerformed(ActionEvent e) {
    
        if (e.getSource()==loginButton) {
        Result<User> r= authSer.login(
        userField.getText(),
        new String(passwordField.getPassword())
       );
        
        if(r.isOk()){
             JOptionPane.showMessageDialog(
                    this,
                    "Login Successful!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );
           if (onLoginSuccess != null) {
                    onLoginSuccess.run();}
        
        }
       else{
         JOptionPane.showMessageDialog(
                    this,
                    "Incorrect Username or Password!",
                    "Login Error",
                    JOptionPane.ERROR_MESSAGE
            );

            passwordField.setText("");
       }       
    }







    }
}





