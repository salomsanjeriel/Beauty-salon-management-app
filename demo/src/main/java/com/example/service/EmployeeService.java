package com.example.service;

import com.example.dao.EmployeeDao;
import com.example.dao.RoleDao;
import com.example.dao.ServiceDao;
import com.example.model.Appointment;
import com.example.model.Employee;
import com.example.model.Role;
import com.example.auth.Session;
import com.example.dao.AppointmentDao;
import com.example.model.Service;


import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EmployeeService {

    private final ServiceDao serviceDao = new ServiceDao();
    private final EmployeeDao employeeDao = new EmployeeDao();
    private final RoleDao roleDao = new RoleDao();
    private final AppointmentDao appointmentDao = new AppointmentDao();

    // ------------------------ LIST ALL ------------------------
    public List<Employee> getAllEmployees() {
        try {
            return employeeDao.findAll();
        } catch (SQLException e) {
            throw new RuntimeException("Error loading employees", e);
        }
    }

    // ------------------------ GET ONE ------------------------
    public Employee findById(int id) {
        if (id <= 0) throw new IllegalArgumentException("Invalid employee ID");
        try {
            return employeeDao.findById(id);
        } catch (SQLException e) {
            throw new RuntimeException("Error loading employee " + id, e);
        }
    }

    // ------------------------ CREATE ------------------------
    public int create(Employee e) {
        validate(e);
        try {
            return employeeDao.insert(e);
        } catch (SQLException ex) {
            throw new RuntimeException("Error creating employee", ex);
        }
    }

    // ------------------------ UPDATE ------------------------
    public void update(Employee e) {
        if (e.getId() <= 0) throw new IllegalArgumentException("Invalid employee ID");
        validate(e);
        try {
            employeeDao.update(e);
        } catch (SQLException ex) {
            throw new RuntimeException("Error updating employee", ex);
        }
    }

    // ------------------------ DELETE ------------------------
    public void delete(int id) {
        if (id <= 0) throw new IllegalArgumentException("Invalid employee ID");
        try {
            employeeDao.delete(id);
        } catch (SQLException ex) {
            throw new RuntimeException("Error deleting employee " + id, ex);
        }
    }

    // ------------------------ STAFF LOGIN ------------------------
    public void loginEmployee(String email, String password) {
        if (email == null || email.isBlank())
            throw new IllegalArgumentException("Email is required.");

        if (password == null || password.isBlank())
            throw new IllegalArgumentException("Password is required.");

        try {
            Employee emp = employeeDao.findByEmailAndPassword(email, password);

            if (emp == null)
                throw new IllegalArgumentException("Invalid staff email or password.");

            // Save logged-in employee to session
            Session.setStaff(emp);

        } catch (RuntimeException e) {
            throw e;
        } catch (SQLException e) {
            throw new RuntimeException("Error during staff login", e);
        }
    }

    public List<Appointment> getAppointmentsForEmployee(int empId) {
        try {
            return appointmentDao.findByEmployee(empId);
        } catch (SQLException e) {
            throw new RuntimeException("Error loading appointments for employee " + empId, e);
        }
    }


    // ------------------------ ROLES ------------------------
    public List<Role> getAllRoles() {
        return roleDao.findAll();
    }

    public Role getRoleById(int id) {
        return roleDao.findById(id);
    }


    // ------------------getAssignedServices--------------------    
public List<Service> getAssignedServices(int empId) {
    try {
        List<Integer> ids = serviceDao.findServiceIdsForEmployee(empId);
        List<Service> services = new ArrayList<>();

        for (int serId : ids) {
            Service s = serviceDao.findById(serId);
            if (s != null) services.add(s);
        }

        return services;

    } catch (Exception e) {
        throw new RuntimeException("Error loading assigned services for employee " + empId, e);
    }
}
    //--------------------------MarkDone---------------------------
    public void markDone(int appId) {
    try {
        Appointment a = appointmentDao.findById(appId);

        if (a == null) {
            throw new IllegalArgumentException("Appointment not found");
        }

        // Prevent marking cancelled / pending cancelled appointments
        if (!"BOOKED".equalsIgnoreCase(a.getStatus())) {
            throw new IllegalStateException("Only BOOKED appointments can be marked DONE.");
        }

        appointmentDao.updateStatus(appId, "DONE");

    } catch (Exception e) {
        throw new RuntimeException("Error marking appointment as DONE: " + appId, e);
    }
}


    // ------------------------ VALIDATION ------------------------
    private void validate(Employee e) {
        if (e.getFirstName() == null || e.getFirstName().isBlank())
            throw new IllegalArgumentException("First name is required");

        if (e.getLastName() == null || e.getLastName().isBlank())
            throw new IllegalArgumentException("Last name is required");

        if (e.getEmail() == null || e.getEmail().isBlank())
            throw new IllegalArgumentException("Email is required");

        if (!e.getEmail().contains("@"))
            throw new IllegalArgumentException("Invalid email format");

        if (e.getRoleId() <= 0)
            throw new IllegalArgumentException("Role is required");

        if (e.getSalary() < 0)
            throw new IllegalArgumentException("Salary cannot be negative");
    }
}
