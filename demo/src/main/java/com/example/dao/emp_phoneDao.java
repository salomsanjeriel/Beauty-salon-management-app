package com.example.dao;

import com.example.db.DBconnection;
import com.example.model.emp_phone;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class emp_phoneDao {

    // -------------------- INSERT --------------------
    public void insert(int empId, String phoneNo) {
        String sql = """
            INSERT INTO emp_phone (emp_id, phone_no)
            VALUES (?, ?)
        """;

        try (Connection conn = DBconnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, empId);
            ps.setString(2, phoneNo);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error inserting employee phone", e);
        }
    }

    // -------------------- FIND BY EMPLOYEE --------------------
    public List<emp_phone> findByEmployee(int empId) {
        String sql = """
            SELECT id, emp_id, phone_no
            FROM emp_phone
            WHERE emp_id = ?
        """;

        List<emp_phone> list = new ArrayList<>();

        try (Connection conn = DBconnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, empId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                emp_phone p = new emp_phone();
                p.setId(rs.getInt("id"));
                p.setEmployeeId(rs.getInt("emp_id"));
                p.setPhoneNo(rs.getString("phone_no"));
                list.add(p);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error loading employee phones", e);
        }

        return list;
    }

    // -------------------- DELETE ALL FOR EMPLOYEE --------------------
    public void deleteByEmployee(int empId) {
        String sql = "DELETE FROM emp_phone WHERE emp_id = ?";

        try (Connection conn = DBconnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, empId);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error deleting employee phones", e);
        }
    }
}

