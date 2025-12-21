package com.example.dao;


import com.example.db.DBconnection;
import com.example.model.Role;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoleDao {

    // ----------------------------------------------------
    // GET ALL ROLES
    // ----------------------------------------------------
    public List<Role> findAll() {
        String sql = "SELECT rol_id, rol_name FROM roles ORDER BY rol_name";

        List<Role> list = new ArrayList<>();

        try (Connection conn = DBconnection.get();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Role r = new Role();
                r.setId(rs.getInt("rol_id"));
                r.setName(rs.getString("rol_name"));
                list.add(r);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error loading roles", e);
        }

        return list;
    }

    // ----------------------------------------------------
    // GET A ROLE BY ID
    // ----------------------------------------------------
    public Role findById(int id) {
        String sql = "SELECT rol_id, rol_name FROM roles WHERE rol_id = ?";

        try (Connection conn = DBconnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Role r = new Role();
                    r.setId(rs.getInt("rol_id"));
                    r.setName(rs.getString("rol_name"));
                    return r;
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error finding role " + id, e);
        }

        return null;
    }
}
