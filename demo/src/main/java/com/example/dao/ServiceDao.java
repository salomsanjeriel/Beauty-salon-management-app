package com.example.dao;

import com.example.db.DB;
import com.example.model.Service;
import java.sql.*;
import java.util.*;

public class ServiceDao {

    public List<Service> findAll() {
        String sql = "SELECT ser_id, ser_name, description, price, duration, image_path FROM services ORDER BY ser_name";
        List<Service> list = new ArrayList<>();

        try (Connection conn = DB.get();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Service s = new Service();
                s.id = rs.getInt("ser_id");
                s.name = rs.getString("ser_name");
                s.description = rs.getString("description");
                s.price = rs.getDouble("price");
                s.duration = rs.getInt("duration");
                s.imagePath = rs.getString("image_path");
                list.add(s);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error fetching services", e);
        }

        return list;
    }
}
