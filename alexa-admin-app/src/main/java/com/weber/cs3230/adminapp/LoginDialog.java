package com.weber.cs3230.adminapp;

import javax.swing.*;
import java.awt.*;

public class LoginDialog extends JDialog {
    public LoginDialog() {
        setTitle("Login");
        setModal(true);
        setPreferredSize(new Dimension(300, 150));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel inputPanel = new JPanel(new GridLayout(3, 2));
        inputPanel.add(new JLabel("Username:"));
        JTextField usernameField = new JTextField();
        inputPanel.add(usernameField);
        inputPanel.add(new JLabel("Password:"));
        JPasswordField passwordField = new JPasswordField();
        inputPanel.add(passwordField);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton loginButton = AlexaAdminApp.createLoginButton(this, usernameField, passwordField);
        buttonPanel.add(loginButton);

        add(inputPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }
}

