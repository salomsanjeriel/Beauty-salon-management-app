package com.example.gui.admin;

import com.example.dao.AppointmentDao;
import com.example.model.Appointment;
import com.example.service.AppointmentService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AppointmentsPanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;

    private final AppointmentDao apptDao = new AppointmentDao();
    private final AppointmentService apptService = new AppointmentService();

    public AppointmentsPanel() {
        setLayout(new BorderLayout());
        initTable();
        initButtons();
        loadAppointments();
    }

    private void initTable() {
        model = new DefaultTableModel(
                new Object[]{
                        "ID", "Customer", "Employee", "Service",
                        "Price", "Date", "Time", "Status"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(22);

        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void initButtons() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton approveBtn = new JButton("Approve Cancel");
        approveBtn.addActionListener(e -> approveCancel());
        p.add(approveBtn);

        JButton rejectBtn = new JButton("Reject Cancel");
        rejectBtn.addActionListener(e -> rejectCancel());
        p.add(rejectBtn);

        JButton cancelBtn = new JButton("Admin Cancel");
        cancelBtn.addActionListener(e -> adminCancel());
        p.add(cancelBtn);

        JButton doneBtn = new JButton("Mark Done");
        doneBtn.addActionListener(e -> markDone());
        p.add(doneBtn);

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadAppointments());
        p.add(refreshBtn);

        add(p, BorderLayout.SOUTH);
    }

    private void loadAppointments() {
        model.setRowCount(0);

        List<AppointmentDao.ApptView> list = apptDao.findAllAdmin();
        for (AppointmentDao.ApptView v : list) {
            model.addRow(new Object[]{
                    v.appId,
                    v.customer,
                    v.staff,
                    v.service,
                    v.price,
                    v.date.toString(),
                    v.time.toString(),
                    v.status
            });
        }
    }

    private Integer getSelectedId() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an appointment first.");
            return null;
        }
        return (Integer) model.getValueAt(row, 0);
    }

    private void approveCancel() {
        Integer id = getSelectedId();
        if (id == null) return;

        try {
            apptService.approveCancel(id);
            loadAppointments();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void rejectCancel() {
        Integer id = getSelectedId();
        if (id == null) return;

        try {
            apptService.rejectCancel(id);
            loadAppointments();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void adminCancel() {
        Integer id = getSelectedId();
        if (id == null) return;

        int confirm = JOptionPane.showConfirmDialog(this,
                "Cancel this appointment?",
                "Confirm", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            apptService.approveCancelLate(id); // reuse cancel method but mark late
            loadAppointments();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void markDone() {
        Integer id = getSelectedId();
        if (id == null) return;

        try {
            apptService.markDone(id);
            loadAppointments();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
}
