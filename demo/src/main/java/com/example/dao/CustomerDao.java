package com.example.dao;

import com.example.db.DBconnection;
import com.example.model.Customer;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CustomerDao {

    // ---------- LOGIN: email + password ----------
    public Optional<Customer> findByEmailAndPassword(String email, String password) {
        String sql = """
            SELECT cus_id, cus_fName, cus_lName, cus_email, cus_password
            FROM customers
            WHERE cus_email = ? AND cus_password = ?
            LIMIT 1
            """;

        try (Connection conn = DBconnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(map(rs));
                }
            }
            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Error checking customer login", e);
        }
    }

    // ---------- BASIC CRUD (optional but useful) ----------

    public int insert(Customer c) throws SQLException {
        String sql = """
            INSERT INTO customers (cus_fName, cus_lName, cus_email, cus_password)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection conn = DBconnection.get();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, c.getFirstName());
            ps.setString(2, c.getLastName());
            ps.setString(3, c.getEmail());
            ps.setString(4, c.getPassword());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
            return -1;
        }
    }

    public Customer findById(int id) throws SQLException {
        String sql = """
            SELECT cus_id, cus_fName, cus_lName, cus_email, cus_password
            FROM customers
            WHERE cus_id = ?
            """;

        try (Connection conn = DBconnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
            return null;
        }
    }

    // Only if you still need that old "any customer" hack
    public Optional<Integer> findAnyCustomerId() {
        String sql = "SELECT cus_id FROM customers LIMIT 1";

        try (Connection conn = DBconnection.get();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) return Optional.of(rs.getInt(1));
            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Error finding any customer", e);
        }
    }

    // ---------- helper ----------
    private Customer map(ResultSet rs) throws SQLException {
        Customer c = new Customer();
        c.setId(rs.getInt("cus_id"));
        c.setFirstName(rs.getString("cus_fName"));
        c.setLastName(rs.getString("cus_lName"));
        c.setEmail(rs.getString("cus_email"));
        c.setPassword(rs.getString("cus_password"));
        return c;
    }
}
