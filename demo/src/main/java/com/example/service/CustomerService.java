package com.example.service;

import com.example.dao.CustomerDao;
import com.example.model.Customer;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class CustomerService {

    private final CustomerDao dao = new CustomerDao();
    private final com.example.dao.FeedbackDao feedbackDao = new com.example.dao.FeedbackDao();

    // ----------------------------------------------------
    // FEEDBACK
    // ----------------------------------------------------
    public void submitFeedback(int customerId, String comments) {
        if (customerId <= 0) throw new IllegalArgumentException("Invalid customer ID");
        if (comments == null || comments.isBlank()) throw new IllegalArgumentException("Comments cannot be empty");

        try {
            feedbackDao.addFeedback(customerId, comments);
        } catch (SQLException e) {
            throw new RuntimeException("Error submitting feedback", e);
        }
    }

    public List<com.example.model.Feedback> getAllFeedback() {
        try {
            return feedbackDao.findAll();
        } catch (SQLException e) {
            throw new RuntimeException("Error loading feedback", e);
        }
    }

    // ----------------------------------------------------
    // LOGIN (USED BY CUSTOMER SIDE)
    // ----------------------------------------------------
    public Optional<Customer> login(String email, String password) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }

        return dao.findByEmailAndPassword(email, password);
    }

    // ----------------------------------------------------
    // ADMIN FEATURE → CREATE CUSTOMER
    // ----------------------------------------------------
    public int create(Customer c) {
        validate(c);

        try {
            return dao.insert(c);
        } catch (SQLException e) {
            throw new RuntimeException("Error creating customer", e);
        }
    }

    // ----------------------------------------------------
    // ADMIN FEATURE → UPDATE CUSTOMER
    // ----------------------------------------------------
    public void update(Customer c) {
        if (c.getId() <= 0) {
            throw new IllegalArgumentException("Invalid customer ID");
        }
        validate(c);

        try {
            // NOTE: You don't have update() in DAO yet.
            // I will generate it next.
            dao.update(c);
        } catch (SQLException e) {
            throw new RuntimeException("Error updating customer", e);
        }
    }

    // ----------------------------------------------------
    // ADMIN FEATURE → DELETE CUSTOMER
    // ----------------------------------------------------
    public void delete(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid customer ID");
        }

        try {
            dao.delete(id);
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting customer " + id, e);
        }
    }

    // ----------------------------------------------------
    // ADMIN FEATURE → GET ALL CUSTOMERS
    // ----------------------------------------------------
    public List<Customer> getAllCustomers() {
        try {
            return dao.findAll();
        } catch (SQLException e) {
            throw new RuntimeException("Error loading customers", e);
        }
    }

    // ----------------------------------------------------
    // ADMIN FEATURE → GET ONE
    // ----------------------------------------------------
    public Customer findById(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid customer ID");
        }

        try {
            return dao.findById(id);
        } catch (SQLException e) {
            throw new RuntimeException("Error loading customer " + id, e);
        }
    }

    // ----------------------------------------------------
    // VALIDATION RULES
    // ----------------------------------------------------
    private void validate(Customer c) {
        if (c.getFirstName() == null || c.getFirstName().isBlank()) {
            throw new IllegalArgumentException("First name is required");
        }
        if (c.getLastName() == null || c.getLastName().isBlank()) {
            throw new IllegalArgumentException("Last name is required");
        }
        if (c.getEmail() == null || c.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (!c.getEmail().contains("@")) {
            throw new IllegalArgumentException("Invalid email format");
        }

        // For admin UI, password can be optional when editing.
        if (c.getPassword() == null) {
            c.setPassword("");
        }
    }
}
