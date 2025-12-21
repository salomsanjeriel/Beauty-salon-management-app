package com.example.service;

import com.example.dao.AppointmentDao;
import com.example.model.Appointment;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;

public class AppointmentService {

    private final AppointmentDao dao = new AppointmentDao();

    // ----------------------------------------------------
    // CREATE BOOKING
    // ----------------------------------------------------
    public int create(Appointment a) {
        try {
            validate(a);

            // slot clash check
            boolean taken = dao.existsForEmployeeAt(
                    a.getEmployeeId(),
                    a.getDate(),
                    a.getTime()
            );

            if (taken) {
                throw new IllegalStateException(
                        "This staff member already has a booking at that time."
                );
            }

            // default status
            if (a.getStatus() == null || a.getStatus().isBlank()) {
                a.setStatus("BOOKED");
            }

            return dao.insert(a);

        } catch (SQLException e) {
            throw new RuntimeException("Error while creating appointment", e);
        }
    }


    // ----------------------------------------------------
    // CUSTOMER ACTION → Request cancellation
    
    public void requestCancellation(int appId) {
        try {
            Appointment existing = dao.findById(appId);
            if (existing == null) {
                throw new IllegalArgumentException("Appointment not found: " + appId);
            }

            if (!"BOOKED".equalsIgnoreCase(existing.getStatus())) {
                throw new IllegalStateException(
                        "Only BOOKED appointments can request cancellation. Current: " + existing.getStatus()
                );
            }

            dao.updateStatus(appId, "PENDING_CANCEL");

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error requesting cancellation for appointment " + appId, e
            );
        }
    }


    // ----------------------------------------------------
    // ADMIN ACTION → Approve cancellation (normal)
    // ----------------------------------------------------
    public void approveCancel(int appId) {
        try {
            ensurePending(appId);
            dao.updateStatus(appId, "CANCELLED");
        } catch (SQLException e) {
            throw new RuntimeException("Error approving cancellation for " + appId, e);
        }
    }


    // ----------------------------------------------------
    // ADMIN ACTION → Approve late cancellation (no refund)
    // ----------------------------------------------------
    public void approveCancelLate(int appId) {
        try {
            ensurePending(appId);
            dao.updateStatus(appId, "CANCELLED_LATE");
        } catch (SQLException e) {
            throw new RuntimeException("Error approving late cancellation for " + appId, e);
        }
    }


    // ----------------------------------------------------
    // ADMIN ACTION → Reject cancellation
    // ----------------------------------------------------
    public void rejectCancel(int appId) {
        try {
            ensurePending(appId);
            dao.updateStatus(appId, "BOOKED");
        } catch (SQLException e) {
            throw new RuntimeException("Error rejecting cancellation for " + appId, e);
        }
    }


    // ----------------------------------------------------
    // STAFF/ADMIN ACTION → Mark as done
    // ----------------------------------------------------
    public void markDone(int appId) {
        try {
            dao.updateStatus(appId, "DONE");
        } catch (SQLException e) {
            throw new RuntimeException("Error marking appointment as DONE: " + appId, e);
        }
    }


    // ----------------------------------------------------
    // INTERNAL VALIDATION HELPERS
    // ----------------------------------------------------
    private void ensurePending(int appId) throws SQLException {
    Appointment existing = dao.findById(appId);
    if (existing == null) {
        throw new IllegalArgumentException("Appointment not found: " + appId);
    }
}


    // ----------------------------------------------------
    // VALIDATION RULES
    // ----------------------------------------------------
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

        if (d.isBefore(LocalDate.now()) || (d.equals(LocalDate.now()) && t.isBefore(LocalTime.now()))) {
        throw new IllegalArgumentException("Cannot book in the past");
    }

        // working hours
        LocalTime open = LocalTime.of(8, 0);
        LocalTime close = LocalTime.of(20, 0);
        if (t.isBefore(open) || t.isAfter(close)) {
            throw new IllegalArgumentException("Booking time must be between 08:00 and 20:00");
        }
    }
}
