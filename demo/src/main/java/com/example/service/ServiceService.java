package com.example.service;

import com.example.dao.ServiceDao;
import com.example.model.Service;

import java.util.List;

public class ServiceService {

    private final ServiceDao dao = new ServiceDao();

    public List<Service> findAll() {
        return dao.findAll();
    }

    public List<Integer> getServiceIdsForEmployee(int empId) {
        return dao.findServiceIdsForEmployee(empId);
    }

    public void addService(int empId, int serId) {
        dao.addServiceToEmployee(empId, serId);
    }

    public void removeService(int empId, int serId) {
        dao.removeServiceFromEmployee(empId, serId);
    }
}
