package com.example.service;

import com.example.auth.Session;
import com.example.dao.CustomerDao;
import com.example.model.Customer;

public class AuthService {

    private final CustomerDao customerDao = new CustomerDao();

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
}
