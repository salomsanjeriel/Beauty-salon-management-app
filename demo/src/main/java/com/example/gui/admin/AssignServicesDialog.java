package com.example.gui.admin;

import com.example.model.Service;
import com.example.service.ServiceService;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class AssignServicesDialog extends JDialog {

    private final int empId;
    private final ServiceService serviceService;

    private List<Service> allServices;
    private List<Integer> assignedServiceIds;

    private List<JCheckBox> checkboxes = new ArrayList<>();

    public AssignServicesDialog(int empId, ServiceService serviceService) {
        this.empId = empId;
        this.serviceService = serviceService;

        setTitle("Assign Services");
        setSize(400, 450);
        setModal(true);
        setLocationRelativeTo(null);

        loadData();
        buildUI();
    }

    private void loadData() {
        allServices = serviceService.findAll();                 // Uses your Service model with public fields
        assignedServiceIds = serviceService.getServiceIdsForEmployee(empId);
    }

    private void buildUI() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        for (Service s : allServices) {
            JCheckBox cb = new JCheckBox(s.getName());                // <-- using public field
            cb.setSelected(assignedServiceIds.contains(s.getId()));   // <-- using public field
            checkboxes.add(cb);
            panel.add(cb);
        }

        JScrollPane scroll = new JScrollPane(panel);

        JButton saveBtn = new JButton("Save");
        saveBtn.addActionListener(e -> saveChanges());

        JPanel bottom = new JPanel();
        bottom.add(saveBtn);

        add(scroll, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    private void saveChanges() {
        for (int i = 0; i < allServices.size(); i++) {
            Service s = allServices.get(i);
            JCheckBox cb = checkboxes.get(i);
            boolean shouldHave = cb.isSelected();
            boolean doesHave = assignedServiceIds.contains(s.getId());

            if (shouldHave && !doesHave) {
                serviceService.addService(empId, s.getId());
            }
            if (!shouldHave && doesHave) {
                serviceService.removeService(empId, s.getId());
            }
        }

        JOptionPane.showMessageDialog(this, "Services updated.");
        dispose();
    }
}
