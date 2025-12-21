package com.example.dao;

import com.example.db.DBconnection;
import com.example.model.Appointment;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AppointmentDao {

    // ----------- INSERT -----------
    public int insert(Appointment a) throws SQLException {
        String sql = """
            INSERT INTO appointment
                (cus_id, emp_id, ser_id, start_time, start_date, status)
            VALUES
                (?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = DBconnection.get();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, a.getCustomerId());
            ps.setInt(2, a.getEmployeeId());
            ps.setInt(3, a.getServiceId());
            ps.setTime(4, Time.valueOf(a.getTime()));
            ps.setDate(5, Date.valueOf(a.getDate()));
            ps.setString(6, a.getStatus());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
            return -1;
        }
    }

    // ----------- FIND BY ID -----------
    public Appointment findById(int id) throws SQLException {
        String sql = "SELECT * FROM appointment WHERE app_id = ?";

        try (Connection conn = DBconnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    // ----------- FIND BY DATE -----------
    public List<Appointment> findByDate(LocalDate date) throws SQLException {
        String sql = "SELECT * FROM appointment WHERE start_date = ? ORDER BY start_time";

        List<Appointment> list = new ArrayList<>();

        try (Connection conn = DBconnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(date));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    // ----------- CHECK SLOT CLASH -----------
    public boolean existsForEmployeeAt(int empId, LocalDate date, LocalTime time) throws SQLException {
        String sql = """
            SELECT 1
            FROM appointment
            WHERE emp_id = ?
            AND start_date = ?
            AND start_time = ?
            AND status = 'BOOKED'
            LIMIT 1
            """;

        try (Connection conn = DBconnection.get();
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, empId);
            ps.setDate(2, Date.valueOf(date));
            ps.setTime(3, Time.valueOf(time));

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // ----------- UPDATE STATUS -----------
    public boolean updateStatus(int appId, String newStatus) throws SQLException {
        String sql = "UPDATE appointment SET status = ? WHERE app_id = ?";

        try (Connection conn = DBconnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, newStatus);
            ps.setInt(2, appId);
            return ps.executeUpdate() == 1;
        }
    }

    // ----------- DELETE -----------
    public boolean delete(int appId) throws SQLException {
        String sql = "DELETE FROM appointment WHERE app_id = ?";

        try (Connection conn = DBconnection.get();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, appId);
            return ps.executeUpdate() == 1;
        }
    }

    // ----------- MAP RESULTSET → MODEL -----------
    private Appointment map(ResultSet rs) throws SQLException {
        Appointment a = new Appointment();

        a.setId(rs.getInt("app_id"));
        a.setCustomerId(rs.getInt("cus_id"));
        a.setEmployeeId(rs.getInt("emp_id"));
        a.setServiceId(rs.getInt("ser_id"));
        a.setTime(rs.getTime("start_time").toLocalTime());
        a.setDate(rs.getDate("start_date").toLocalDate());
        a.setStatus(rs.getString("status"));

        return a;
    } 

    // -------------------------------------------------------------
    // ----------- REQUIRED BY CUSTOMER SCREEN (VERY IMPORTANT) ----
    // -------------------------------------------------------------

    // DTO for appointment listing
    public static class ApptView {
        public int appId;
        public LocalDate date;
        public LocalTime time;
        public String service;
        public String staff;
        public String customer;
        public java.math.BigDecimal price;
        public String status;
    }

    // Get all appointments for a specific customer
    public List<ApptView> findByCustomer(int cusId) {

        String sql = """
            SELECT a.app_id,
                a.start_date,
                a.start_time,
                s.ser_name,
                e.emp_fName,
                e.emp_LName,
                s.price,
                a.status
            FROM appointment a
            LEFT JOIN services  s ON s.ser_id = a.ser_id
            LEFT JOIN employees e ON e.emp_id = a.emp_id
            WHERE a.cus_id = ?
            ORDER BY a.start_date DESC, a.start_time DESC
            """;

        List<ApptView> list = new ArrayList<>();

        try (Connection conn = DBconnection.get();
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, cusId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ApptView v = new ApptView();
                    v.appId = rs.getInt(1);
                    v.date = rs.getDate(2).toLocalDate();
                    v.time = rs.getTime(3).toLocalTime();
                    v.service = rs.getString(4);

                    String first = rs.getString(5);
                    String last = rs.getString(6);

                    v.staff = ((first == null ? "" : first) + " " + (last == null ? "" : last)).trim();
                    v.price = rs.getBigDecimal(7);
                    v.status = rs.getString(8);

                    list.add(v);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error loading appointments for customer " + cusId, e);
        }

        return list;
    }

    public List<ApptView> findAllAdmin() {
        String sql = """
            SELECT a.app_id,
                a.start_date,
                a.start_time,
                s.ser_name,
                CONCAT(c.cus_fName, ' ', c.cus_lName) AS customer_name,
                CONCAT(e.emp_fName, ' ', e.emp_LName) AS employee_name,
                s.price,
                a.status
            FROM appointment a
            LEFT JOIN customers c ON c.cus_id = a.cus_id
            LEFT JOIN employees e ON e.emp_id = a.emp_id
            LEFT JOIN services s ON s.ser_id = a.ser_id
            ORDER BY a.start_date DESC, a.start_time DESC
            """;

        List<ApptView> list = new ArrayList<>();

        try (Connection conn = DBconnection.get();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ApptView v = new ApptView();
                v.appId   = rs.getInt(1);
                v.date    = rs.getDate(2).toLocalDate();
                v.time    = rs.getTime(3).toLocalTime();
                v.service = rs.getString(4);
                v.customer = rs.getString(5);
                v.staff    = rs.getString(6);
                v.price    = rs.getBigDecimal(7);
                v.status   = rs.getString(8);
                list.add(v);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error loading admin appointments", e);
        }

        return list;
    }


    // find the Pending cancellations for 
    public List<ApptView> findPendingCancels() {
    String sql = """
        SELECT a.app_id,
               a.start_date,
               a.start_time,
               s.ser_name,
               e.emp_fName,
               e.emp_LName,
               s.price,
               a.status
        FROM appointment a
        LEFT JOIN services  s ON s.ser_id = a.ser_id
        LEFT JOIN employees e ON e.emp_id = a.emp_id
        WHERE a.status = 'PENDING_CANCEL'
        ORDER BY a.start_date, a.start_time
        """;

    List<ApptView> list = new ArrayList<>();

    try (Connection conn = DBconnection.get();
         PreparedStatement ps = conn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            ApptView v = new ApptView();
            v.appId = rs.getInt(1);
            v.date  = rs.getDate(2).toLocalDate();
            v.time  = rs.getTime(3).toLocalTime();
            v.service = rs.getString(4);

            String first = rs.getString(5);
            String last  = rs.getString(6);
            v.staff = ((first == null ? "" : first) + " " + (last == null ? "" : last)).trim();

            v.price  = rs.getBigDecimal(7);
            v.status = rs.getString(8);

            list.add(v);
        }

    } catch (SQLException e) {
        throw new RuntimeException("Error loading pending cancellation requests", e);
    }

    return list;
    }
    public List<Appointment> findByEmployee(int empId) throws SQLException {
        String sql = "SELECT * FROM appointment WHERE emp_id = ? ORDER BY start_date, start_time";

        List<Appointment> list = new ArrayList<>();

        try (Connection conn = DBconnection.get();
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, empId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }
        return list;
    }



}
