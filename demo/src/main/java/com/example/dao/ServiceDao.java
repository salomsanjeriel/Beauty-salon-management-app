package com.example.dao;

import com.example.db.DBconnection;
import com.example.model.Service;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceDao {

    public List<Service> findAll() {
        String sql = "SELECT ser_id, ser_name, description, price, duration, image_path FROM services ORDER BY ser_name";

        List<Service> list = new ArrayList<>();

        try (Connection conn = DBconnection.get();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(map(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error fetching services", e);
        }

        return list;
    }

    public Service findById(int id) throws SQLException {
        String sql = "SELECT * FROM services WHERE ser_id = ?";

        try (Connection conn = DBconnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public int insert(Service s) throws SQLException {
        String sql = """
                INSERT INTO services
                    (ser_name, description, price, duration, image_path)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conn = DBconnection.get();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, s.getName());
            ps.setString(2, s.getDescription());
            ps.setDouble(3, s.getPrice());
            ps.setInt(4, s.getDuration());
            ps.setString(5, s.getImagePath());

            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
            return -1;
        }
    }

    public boolean update(Service s) throws SQLException {
        String sql = """
                UPDATE services
                SET ser_name = ?, description = ?, price = ?, duration = ?, image_path = ?
                WHERE ser_id = ?
                """;

        try (Connection conn = DBconnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, s.getName());
            ps.setString(2, s.getDescription());
            ps.setDouble(3, s.getPrice());
            ps.setInt(4, s.getDuration());
            ps.setString(5, s.getImagePath());
            ps.setInt(6, s.getId());

            return ps.executeUpdate() == 1;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM services WHERE ser_id = ?";

        try (Connection conn = DBconnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    private Service map(ResultSet rs) throws SQLException {
        Service s = new Service();
        s.setId(rs.getInt("ser_id"));
        s.setName(rs.getString("ser_name"));
        s.setDescription(rs.getString("description"));
        s.setPrice(rs.getDouble("price"));
        s.setDuration(rs.getInt("duration"));
        s.setImagePath(rs.getString("image_path"));
        return s;
    }

    public List<Integer> findServiceIdsForEmployee(int empId) {
        String sql = "SELECT ser_id FROM employee_service WHERE emp_id = ?";

        List<Integer> ids = new ArrayList<>();

        try (Connection conn = DBconnection.get();
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, empId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                ids.add(rs.getInt(1));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error loading employee services", e);
        }

        return ids;
    }

    // add service
    public void addServiceToEmployee(int empId, int serId) {
        String sql = "INSERT INTO employee_service (emp_id, ser_id) VALUES (?, ?)";

        try (Connection conn = DBconnection.get();
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, empId);
            ps.setInt(2, serId);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error assigning service", e);
        }
    }

    // ----------------------------------------------------
    // REMOVE SERVICE FROM EMPLOYEE
    // ----------------------------------------------------
    public void removeServiceFromEmployee(int empId, int serId) {
        String sql = "DELETE FROM employee_service WHERE emp_id = ? AND ser_id = ?";

        try (Connection conn = DBconnection.get();
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, empId);
            ps.setInt(2, serId);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error removing service", e);
        }
    }


}
