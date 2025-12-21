package com.example.auth;

import com.example.model.Employee;

public class Session {

    // =========================
    // CUSTOMER SESSION
    // =========================
    private static Integer customerId;
    private static String customerName;

    public static void setCustomer(int id, String name) {
        customerId = id;
        customerName = name;
    }

    public static Integer getCustomerId() {
        return customerId;
    }

    public static String getCustomerName() {
        return customerName;
    }

    // =========================
    // STAFF SESSION
    // =========================
    private static Integer staffId;
    private static String staffName;

    public static void setStaff(Employee emp) {
        staffId = emp.getId();
        staffName = emp.getFullName();
    }

    public static Integer getStaffId() {
        return staffId;
    }

    public static String getStaffName() {
        return staffName;
    }

    // =========================
    // CLEAR SESSION (logout)
    // =========================
    public static void clear() {
        customerId = null;
        customerName = null;

        staffId = null;
        staffName = null;
        
        adminId = null;
        adminEmail = null;
    }

    // =========================
    // ADMIN SESSION
    // =========================
    private static Integer adminId;
    private static String adminEmail;

    public static void setAdmin(int id, String email) {
        adminId = id;
        adminEmail = email;
    }

    public static Integer getAdminId() {
        return adminId;
    }

    public static String getAdminEmail() {
        return adminEmail;
    }
}
