package com.example.gui.admin;

import com.example.dao.ServiceDao;
import com.example.model.Service;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class ServicesPanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;
    private ServiceDao serviceDao = new ServiceDao();

    public ServicesPanel() {
        setLayout(new BorderLayout());
        initTable();
        initButtons();
        loadServices();
    }

    private void initTable() {
        model = new DefaultTableModel(
                new Object[]{"ID", "Name", "Price", "Duration"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(22);

        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void initButtons() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton addBtn = new JButton("Add");
        addBtn.addActionListener(e -> addService());
        panel.add(addBtn);

        JButton editBtn = new JButton("Edit");
        editBtn.addActionListener(e -> editService());
        panel.add(editBtn);

        JButton deleteBtn = new JButton("Delete");
        deleteBtn.addActionListener(e -> deleteService());
        panel.add(deleteBtn);

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadServices());
        panel.add(refreshBtn);

        add(panel, BorderLayout.SOUTH);
    }

    private void loadServices() {
        model.setRowCount(0);

        List<Service> list = serviceDao.findAll();
        for (Service s : list) {
            model.addRow(new Object[]{
                    s.getId(),
                    s.getName(),
                    s.getPrice(),
                    s.getDuration()
            });
        }
    }

    private Service getSelectedService() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a service first");
            return null;
        }

        int id = (int) model.getValueAt(row, 0);

        try {
            return serviceDao.findById(id);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading service");
            return null;
        }
    }

    private void addService() {
        ServiceFormDialog dialog = new ServiceFormDialog(SwingUtilities.getWindowAncestor(this), null);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            try {
                serviceDao.insert(dialog.getService());
                loadServices();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this,
                        "Error saving service: " + e.getMessage());
            }
        }
    }

    private void editService() {
        Service s = getSelectedService();
        if (s == null) return;

        ServiceFormDialog dialog = new ServiceFormDialog(SwingUtilities.getWindowAncestor(this), s);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            try {
                serviceDao.update(dialog.getService());
                loadServices();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error updating service");
            }
        }
    }

    private void deleteService() {
        Service s = getSelectedService();
        if (s == null) return;

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete service \"" + s.getName() + "\"?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            serviceDao.delete(s.getId());
            loadServices();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error deleting service");
        }
    }
}
