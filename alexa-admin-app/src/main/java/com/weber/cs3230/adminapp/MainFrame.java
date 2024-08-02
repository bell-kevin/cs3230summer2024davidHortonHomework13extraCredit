package com.weber.cs3230.adminapp;

import javax.swing.*;

public class MainFrame extends JFrame {
    public MainFrame() {
        setTitle("Alexa Admin Utility");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        setContentPane(AlexaAdminApp.createMainPanel());
        AlexaAdminApp.refreshTableData();
    }

}
