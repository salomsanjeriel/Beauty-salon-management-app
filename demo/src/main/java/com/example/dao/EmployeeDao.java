package com.example.dao;

import com.example.db.DB;
import com.example.model.Employee;
import java.sql.*;
import java.util.*;

public class EmployeeDao {

    public List<Employee> findByService(int serviceId) {
        String sql = """
            SELECT e.emp_id, e.emp_fName, e.emp_LName, e.emp_email
            FROM employees e
            JOIN employee_service es ON es.emp_id = e.emp_id
            WHERE es.ser_id = ?
            ORDER BY e.emp_fName, e.emp_LName
        """;

        List<Employee> list = new ArrayList<>();

        try (Connection conn = DB.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, serviceId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Employee emp = new Employee();
                emp.id = rs.getInt("emp_id");
                emp.firstName = rs.getString("emp_fName");
                emp.lastName = rs.getString("emp_LName");
                emp.email = rs.getString("emp_email");
                list.add(emp);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error loading employees for service " + serviceId, e);
        }

        return list;
    }
}

