package com.example.service;

import java.sql.SQLException;

import com.example.auth.Session;
import com.example.dao.CustomerDao;
import com.example.dao.EmployeeDao;
import com.example.model.Customer;
import com.example.model.Employee;

public class AuthService {

    private final CustomerDao customerDao = new CustomerDao();
    private final com.example.dao.AdminDao adminDao = new com.example.dao.AdminDao();

    // ADMIN LOGIN
    public void loginAdmin(String email, String password) {
        if (email == null || email.isBlank()) throw new IllegalArgumentException("Email is required.");
        if (password == null || password.isBlank()) throw new IllegalArgumentException("Password is required.");

        try {
            var admin = adminDao.login(email.trim(), password);
            if (admin == null) {
                throw new IllegalArgumentException("Invalid admin email or password.");
            }
            Session.setAdmin(admin.getAdminId(), admin.getEmail());
        } catch (SQLException e) {
            throw new RuntimeException("Error during admin login", e);
        }
    }

    // CUSTOMER LOGIN
    public void loginCustomer(String email, String password) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required.");
        }

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password is required.");
        }

        // Ask the DAO to verify email + password
        var result = customerDao.findByEmailAndPassword(email.trim(), password);

        if (result.isEmpty()) {
            // No match in DB
            throw new IllegalArgumentException("Invalid email or password.");
        }

        // Found a match → user is valid
        Customer c = result.get();

        // Save who is logged in
        Session.setCustomer(c.getId(), c.getFullName());
    }


    

    // LOGOUT
    public void logout() {
        Session.clear();
    }

    public void loginDemoCustomer() {
        // simplest version: pick any customer
        var opt = customerDao.findAnyCustomerId();
        if (opt.isEmpty()) {
            throw new RuntimeException("No customers in database for demo login.");
        }
        int id = opt.get();
        try {
            Customer c = customerDao.findById(id);
            if (c == null) throw new RuntimeException("Demo customer not found by ID.");
            Session.setCustomer(c.getId(), c.getFullName());
        } catch (SQLException e) {
            throw new RuntimeException("Error loading demo customer", e);
        }
    }

    // REGISTER CUSTOMER
    public void registerCustomer(String fName, String lName, String email, String password, java.util.List<String> phoneNumbers) {
        if (fName == null || fName.isBlank()) throw new IllegalArgumentException("First Name is required");
        if (lName == null || lName.isBlank()) throw new IllegalArgumentException("Last Name is required");
        if (email == null || email.isBlank()) throw new IllegalArgumentException("Email is required");
        if (password == null || password.isBlank()) throw new IllegalArgumentException("Password is required");

        Customer c = new Customer(fName.trim(), lName.trim(), email, password);

        try {
            // 1. Insert Customer
            int cusId = customerDao.insert(c);
            if (cusId == -1) {
                throw new RuntimeException("Failed to register customer (db error).");
            }

            // 2. Insert Phones
            com.example.dao.cus_phoneDao phoneDao = new com.example.dao.cus_phoneDao();
            for (String ph : phoneNumbers) {
                if (ph != null && !ph.isBlank()) {
                    phoneDao.insert(cusId, ph.trim());
                }
            }
        
        } catch (SQLException e) {
            // Duplicate email commonly throws IntegrityConstraintViolation
            if (e.getMessage().contains("Duplicate entry")) {
                throw new IllegalArgumentException("Email already exists.");
            }
            throw new RuntimeException("Database error during registration", e);
        }
    }

}
