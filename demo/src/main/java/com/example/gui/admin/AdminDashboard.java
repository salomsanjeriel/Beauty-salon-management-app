package com.example.gui.admin;


import javax.swing.*;
import java.awt.*;

import com.example.service.CustomerService;
import com.example.service.EmployeeService;

public class AdminDashboard extends JFrame {

    public AdminDashboard() {
        super("Admin Dashboard - Luxe Beauty Salon");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();

        // --- Customers ---
        tabs.addTab("Customers", new CustomersPanel(new CustomerService()));

        // --- Feedback ---
        tabs.addTab("Feedback", new FeedbackPanel(new CustomerService()));

        // --- Employees (placeholder until you bring EmployeeService) ---
        tabs.addTab("Employees", new EmployeesPanel(new EmployeeService()));



        // --- Services (placeholder) ---
        tabs.addTab("Services",new ServicesPanel());

        // --- Appointments (placeholder) ---
        tabs.addTab("Appointments", new AppointmentsPanel());

        add(tabs, BorderLayout.CENTER);
    }

    // private JPanel placeholder(String msg) {
    //     JPanel p = new JPanel(new BorderLayout());
    //     p.add(new JLabel(msg, SwingConstants.CENTER), BorderLayout.CENTER);
    //     return p;
    // }
}
