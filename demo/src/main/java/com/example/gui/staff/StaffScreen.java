package com.example.gui.staff;

import com.example.auth.Session;
import com.example.model.Appointment;
import com.example.model.Service;
import com.example.service.EmployeeService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class StaffScreen extends JFrame {

    private final EmployeeService employeeService = new EmployeeService();

    private JPanel rightPanel;
    private CardLayout cardLayout;

    private JTable apptTable;
    private JTable serviceTable;

    public StaffScreen() {
        super("Staff Dashboard");

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(createLeftMenu(), BorderLayout.WEST);
        add(createRightPanel(), BorderLayout.CENTER);

        loadAppointments();
        loadServices();
    }

    // LEFT MENU
    private JPanel createLeftMenu() {
        JPanel menu = new JPanel();
        menu.setLayout(new GridLayout(10, 1, 0, 10));
        menu.setPreferredSize(new Dimension(200, 600));
        menu.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        JLabel welcome = new JLabel("Hello, " + Session.getStaffName(), SwingConstants.CENTER);
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 16));
        menu.add(welcome);

        JButton btnHome = new JButton("Dashboard");
        JButton btnAppointments = new JButton("Appointments");
        JButton btnServices = new JButton("Assigned Services");
        JButton btnLogout = new JButton("Logout");

        btnHome.addActionListener(e -> cardLayout.show(rightPanel, "home"));
        btnAppointments.addActionListener(e -> cardLayout.show(rightPanel, "appointments"));
        btnServices.addActionListener(e -> cardLayout.show(rightPanel, "services"));

        btnLogout.addActionListener(e -> {
            Session.clear();
            dispose();
        });

        menu.add(btnHome);
        menu.add(btnAppointments);
        menu.add(btnServices);
        menu.add(btnLogout);

        return menu;
    }

    // RIGHT PANEL
    private JPanel createRightPanel() {
        rightPanel = new JPanel();
        cardLayout = new CardLayout();
        rightPanel.setLayout(cardLayout);

        rightPanel.add(createHomePanel(), "home");
        rightPanel.add(createAppointmentsPanel(), "appointments");
        rightPanel.add(createServicesPanel(), "services");

        return rightPanel;
    }

    private JPanel createHomePanel() {
        JPanel p = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Welcome, " + Session.getStaffName(), SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        p.add(title, BorderLayout.CENTER);
        return p;
    }

    // ============================
    // APPOINTMENTS PANEL
    // ============================
    private JPanel createAppointmentsPanel() {
        JPanel p = new JPanel(new BorderLayout());

        apptTable = new JTable(new DefaultTableModel(
                new Object[]{"ID", "Date", "Time", "Service ID", "Status"},
                0
        ));

        JButton markDone = new JButton("Mark as DONE");
        markDone.addActionListener(e -> markAppointmentDone());

        p.add(new JScrollPane(apptTable), BorderLayout.CENTER);
        p.add(markDone, BorderLayout.SOUTH);

        return p;
    }

    // ============================
    // SERVICES PANEL
    // ============================
    private JPanel createServicesPanel() {
        JPanel p = new JPanel(new BorderLayout());

        serviceTable = new JTable(new DefaultTableModel(
                new Object[]{"ID", "Name", "Price", "Duration"},
                0));

        p.add(new JScrollPane(serviceTable), BorderLayout.CENTER);
        return p;
    }

    // ============================
    // LOAD APPOINTMENTS
    // ============================
    private void loadAppointments() {
        int empId = Session.getStaffId();
        List<Appointment> list = employeeService.getAppointmentsForEmployee(empId);

        DefaultTableModel m = (DefaultTableModel) apptTable.getModel();
        m.setRowCount(0);

        DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm");

        for (Appointment a : list) {
            m.addRow(new Object[]{
                    a.getId(),
                    a.getDate(),
                    a.getTime().format(timeFmt),
                    a.getServiceId(),
                    a.getStatus()
            });
        }
    }

    // ============================
    // LOAD SERVICES
    // ============================
    private void loadServices() {
        int empId = Session.getStaffId();
        List<Service> list = employeeService.getAssignedServices(empId);

        DefaultTableModel m = (DefaultTableModel) serviceTable.getModel();
        m.setRowCount(0);

        for (Service s : list) {
            m.addRow(new Object[]{
                    s.getId(),
                    s.getName(),
                    s.getPrice(),
                    s.getDuration()
            });
        }
    }

    // ============================
    // MARK APPOINTMENT AS DONE
    // ============================
    private void markAppointmentDone() {
        int row = apptTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an appointment first.");
            return;
        }

        int appId = (int) apptTable.getValueAt(row, 0);

        employeeService.markDone(appId);
        loadAppointments();

        JOptionPane.showMessageDialog(this, "Appointment marked as DONE.");
    }
}
