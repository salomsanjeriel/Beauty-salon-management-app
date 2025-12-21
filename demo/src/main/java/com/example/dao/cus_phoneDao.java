package com.example.dao;

import com.example.db.DBconnection;
import com.example.model.cus_phone;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class cus_phoneDao {

    // -------------------- INSERT --------------------
    public void insert(int customerId, String phoneNo) {
        String sql = """
            INSERT INTO cus_phone (cus_id, phone_no)
            VALUES (?, ?)
        """;

        try (Connection conn = DBconnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, customerId);
            ps.setString(2, phoneNo);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error inserting customer phone", e);
        }
    }

    // -------------------- FIND BY CUSTOMER --------------------
    public List<cus_phone> findByCustomer(int customerId) {
        String sql = """
            SELECT id, cus_id, phone_no
            FROM cus_phone
            WHERE cus_id = ?
        """;

        List<cus_phone> list = new ArrayList<>();

        try (Connection conn = DBconnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, customerId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                cus_phone p = new cus_phone();
                p.setId(rs.getInt("id"));
                p.setCustomerId(rs.getInt("cus_id"));
                p.setPhoneNo(rs.getString("phone_no"));
                list.add(p);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error loading customer phones", e);
        }

        return list;
    }

    // -------------------- DELETE ALL FOR CUSTOMER --------------------
    public void deleteByCustomer(int customerId) {
        String sql = "DELETE FROM cus_phone WHERE cus_id = ?";

        try (Connection conn = DBconnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, customerId);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error deleting customer phones", e);
        }
    }
}
