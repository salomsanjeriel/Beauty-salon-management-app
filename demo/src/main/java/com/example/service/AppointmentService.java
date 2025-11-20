package com.example.service;

import com.example.dao.AppointmentDao;
import com.example.model.Appointment;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;

public class AppointmentService {

    private final AppointmentDao dao = new AppointmentDao();

    public int create(Appointment a) {
        try {
            validate(a);

            boolean taken = dao.existsForEmployeeAt(
                    a.getEmployeeId(),
                    a.getDate(),
                    a.getTime()
            );

            if (taken) {
                throw new IllegalStateException(
                        "This staff member already has a booking at that time.");
            }

            return dao.insert(a);

        } catch (SQLException e) {
            throw new RuntimeException("Error while creating appointment", e);
        }
    }

    public void cancel(int appId) {
        try {
            dao.updateStatus(appId, "CANCELLED");
        } catch (SQLException e) {
            throw new RuntimeException("Error cancelling appointment " + appId, e);
        }
    }

    public void markDone(int appId) {
        try {
            dao.updateStatus(appId, "DONE");
        } catch (SQLException e) {
            throw new RuntimeException("Error marking appointment as DONE: " + appId, e);
        }
    }

    // validation rules
    private void validate(Appointment a) {
        if (a.getCustomerId() <= 0) {
            throw new IllegalArgumentException("Invalid customer");
        }
        if (a.getEmployeeId() <= 0) {
            throw new IllegalArgumentException("Invalid employee");
        }
        if (a.getServiceId() <= 0) {
            throw new IllegalArgumentException("Invalid service");
        }

        LocalDate d = a.getDate();
        LocalTime t = a.getTime();

        if (d == null) {
            throw new IllegalArgumentException("Date is required");
        }
        if (t == null) {
            throw new IllegalArgumentException("Time is required");
        }

        if (d.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Cannot book in the past");
        }

        // time range rule (e.g. 8:00–20:00)
        LocalTime open = LocalTime.of(8, 0);
        LocalTime close = LocalTime.of(20, 0);
        if (t.isBefore(open) || t.isAfter(close)) {
            throw new IllegalArgumentException("Booking time must be between 08:00 and 20:00");
        }
    }
}
