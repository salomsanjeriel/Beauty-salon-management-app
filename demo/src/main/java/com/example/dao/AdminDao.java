package com.example.dao;

import com.example.db.DBconnection;
import com.example.model.Admin;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AdminDao {

    // ----------------------------------------------------
    // LOGIN CHECK
    // ----------------------------------------------------
    public Admin login(String email, String password) throws SQLException {

        String sql = """
            SELECT admin_id, email, password
            FROM admin
            WHERE email = ? AND password = ?
            """;

        try (Connection con = DBconnection.get();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new Admin(
                    rs.getInt("admin_id"),
                    rs.getString("email"),
                    rs.getString("password")
                );
            }
        }
        return null; // login failed
    }
}

