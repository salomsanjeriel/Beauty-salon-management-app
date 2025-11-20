package com.example.auth;

public class Session {

    // who is currently logged in (customer)
    private static Integer customerId;
    private static String customerName;

    // called after successful login
    public static void setCustomer(int id, String name) {
        customerId = id;
        customerName = name;
    }

    // used anywhere in the app to get current customer
    public static Integer getCustomerId() {
        return customerId;
    }

    public static String getCustomerName() {
        return customerName;
    }

    // called on logout
    public static void clear() {
        customerId = null;
        customerName = null;
    }
}
