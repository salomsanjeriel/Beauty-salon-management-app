package com.example.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Appointment {
    private int id;
    private int customerId;
    private int employeeId;
    private int serviceId;
    private LocalDate date;
    private LocalTime time;
    private String status;

    public Appointment() {
    }

    // ✅ Constructor used by the GUI (no status passed)
    public Appointment(int customerId,
                       int employeeId,
                       int serviceId,
                       LocalDate date,
                       LocalTime time) {

        // delegate to the full constructor and default status to BOOKED
        this(customerId, employeeId, serviceId, date, time, "BOOKED");
    }

    // ✅ Full constructor (if you ever want to set status manually)
    public Appointment(int customerId,
                       int employeeId,
                       int serviceId,
                       LocalDate date,
                       LocalTime time,
                       String status) {
        this.customerId = customerId;
        this.employeeId = employeeId;
        this.serviceId = serviceId;
        this.date = date;
        this.time = time;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }

    public int getServiceId() { return serviceId; }
    public void setServiceId(int serviceId) { this.serviceId = serviceId; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public LocalTime getTime() { return time; }
    public void setTime(LocalTime time) { this.time = time; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
