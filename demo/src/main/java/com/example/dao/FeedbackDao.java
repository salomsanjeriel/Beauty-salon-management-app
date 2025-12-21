package com.example.dao;

import com.example.db.DBconnection;
import com.example.model.Feedback;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FeedbackDao {

    // ----------------------------------------------------
    // INSERT FEEDBACK
    // ----------------------------------------------------
    public void addFeedback(int customerId, String comments) throws SQLException {

        String sql = """
            INSERT INTO feedback (cus_id, comments)
            VALUES (?, ?)
            """;

        try (Connection con = DBconnection.get();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, customerId);
            ps.setString(2, comments);
            ps.executeUpdate();
        }
    }

    // ----------------------------------------------------
    // GET FEEDBACK BY CUSTOMER
    // ----------------------------------------------------
    public List<Feedback> findByCustomer(int customerId) throws SQLException {

        String sql = """
            SELECT id, cus_id, comments
            FROM feedback
            WHERE cus_id = ?
            ORDER BY id DESC
            """;

        List<Feedback> list = new ArrayList<>();

        try (Connection con = DBconnection.get();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, customerId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new Feedback(
                    rs.getInt("id"),
                    rs.getInt("cus_id"),
                    rs.getString("comments")
                ));
            }
        }
        return list;
    }

    // ----------------------------------------------------
    // GET ALL FEEDBACK (ADMIN)
    // ----------------------------------------------------
    public List<Feedback> findAll() throws SQLException {
        String sql = "SELECT id, cus_id, comments FROM feedback ORDER BY id DESC";
        List<Feedback> list = new ArrayList<>();

        try (Connection con = DBconnection.get();
             PreparedStatement ps = con.prepareStatement(sql)) {
            
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Feedback(
                    rs.getInt("id"),
                    rs.getInt("cus_id"),
                    rs.getString("comments")
                ));
            }
        }
        return list;
    }
}
