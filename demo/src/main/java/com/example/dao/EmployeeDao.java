package com.example.dao;

import com.example.db.DBconnection;
import com.example.model.Employee;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDao {

    // ----------------------------------------------------
    // FIND ALL EMPLOYEES
    // ----------------------------------------------------
    public List<Employee> findAll() throws SQLException {
        String sql = """
            SELECT emp_id, emp_fName, emp_LName, role_id, emp_email, emp_salary
            FROM employees
            ORDER BY emp_id ASC
            """;

        List<Employee> list = new ArrayList<>();

        try (Connection conn = DBconnection.get();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(map(rs));
            }
        }

        return list;
    }

    // ----------------------------------------------------
    // FIND BY ID
    // ----------------------------------------------------
    public Employee findById(int id) throws SQLException {
        String sql = """
            SELECT emp_id, emp_fName, emp_LName, role_id, emp_email, emp_salary
            FROM employees
            WHERE emp_id = ?
            """;

        try (Connection conn = DBconnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public Employee findByEmailAndPassword(String email, String password) throws SQLException {
        String sql = """
            SELECT * FROM employees
            WHERE emp_email = ? AND emp_password = ?
            LIMIT 1
        """;

        try (Connection conn = DBconnection.get();
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return map(rs);     
            }
            return null;
        }
}




    // ----------------------------------------------------
    // INSERT
    // ----------------------------------------------------
    public int insert(Employee e) throws SQLException {
        String sql = """
            INSERT INTO employees (emp_fName, emp_LName, role_id, emp_email, emp_salary)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection conn = DBconnection.get();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, e.getFirstName());
            ps.setString(2, e.getLastName());
            ps.setInt(3, e.getRoleId());
            ps.setString(4, e.getEmail());
            ps.setDouble(5, e.getSalary());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
            return -1;
        }
    }

    // ----------------------------------------------------
    // UPDATE
    // ----------------------------------------------------
    public boolean update(Employee e) throws SQLException {
        String sql = """
            UPDATE employees
            SET emp_fName = ?, emp_LName = ?, role_id = ?, emp_email = ?, emp_salary = ?
            WHERE emp_id = ?
            """;

        try (Connection conn = DBconnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, e.getFirstName());
            ps.setString(2, e.getLastName());
            ps.setInt(3, e.getRoleId());
            ps.setString(4, e.getEmail());
            ps.setDouble(5, e.getSalary());
            ps.setInt(6, e.getId());

            return ps.executeUpdate() == 1;
        }
    }

    // ----------------------------------------------------
    // DELETE
    // ----------------------------------------------------
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM employees WHERE emp_id = ?";

        try (Connection conn = DBconnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        }
    }

    // ----------------------------------------------------
    // EXISTING METHOD: FIND BY SERVICE
    // ----------------------------------------------------
    public List<Employee> findByService(int serviceId) {
        String sql = """
            SELECT e.emp_id, e.emp_fName, e.emp_LName, e.emp_email, e.role_id, e.emp_salary
            FROM employees e
            JOIN employee_service es ON es.emp_id = e.emp_id
            WHERE es.ser_id = ?
            ORDER BY e.emp_fName, e.emp_LName
            """;

        List<Employee> list = new ArrayList<>();

        try (Connection conn = DBconnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, serviceId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error loading employees for service " + serviceId, e);
        }

        return list;
    }

    // ----------------------------------------------------
    // SERVICE ASSIGNMENT HELPERS (employee_service table)
    // ----------------------------------------------------

    public List<Integer> findServiceIdsForEmployee(int empId) throws SQLException {
        String sql = "SELECT ser_id FROM employee_service WHERE emp_id = ?";

        List<Integer> list = new ArrayList<>();

        try (Connection conn = DBconnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, empId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(rs.getInt(1));
                }
            }
        }
        return list;
    }

    public void clearServicesForEmployee(int empId) throws SQLException {
        String sql = "DELETE FROM employee_service WHERE emp_id = ?";

        try (Connection conn = DBconnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId);
            ps.executeUpdate();
        }
    }

    public void addServiceToEmployee(int empId, int serviceId) throws SQLException {
        String sql = "INSERT INTO employee_service (emp_id, ser_id) VALUES (?, ?)";

        try (Connection conn = DBconnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId);
            ps.setInt(2, serviceId);
            ps.executeUpdate();
        }
    }

    

    // ----------------------------------------------------
    // MAPPER
    // ----------------------------------------------------
    private Employee map(ResultSet rs) throws SQLException {
        Employee e = new Employee();
        e.setId(rs.getInt("emp_id"));
        e.setFirstName(rs.getString("emp_fName"));
        e.setLastName(rs.getString("emp_LName"));
        e.setRoleId(rs.getInt("role_id"));
        e.setEmail(rs.getString("emp_email"));
        e.setSalary(rs.getDouble("emp_salary"));
        //e.setPassword(rs.getString("emp_password"));
        return e;
    }
}
