package com.example.gui.admin;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

import com.example.model.Feedback;
import com.example.service.CustomerService;

public class FeedbackPanel extends JPanel {

    private final CustomerService customerService;
    private JTable table;
    private DefaultTableModel tableModel;

    public FeedbackPanel(CustomerService customerService) {
        this.customerService = customerService;
        setLayout(new BorderLayout());

        // Header
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadData());
        header.add(refreshBtn);
        add(header, BorderLayout.NORTH);

        // Table
        String[] columns = {"ID", "Customer ID", "Comments"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(24);
        
        // Column sizing
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(100);
        table.getColumnModel().getColumn(2).setPreferredWidth(600);

        add(new JScrollPane(table), BorderLayout.CENTER);

        // Load data initially
        loadData();
    }

    private void loadData() {
        tableModel.setRowCount(0);
        try {
            List<Feedback> list = customerService.getAllFeedback();
            for (Feedback f : list) {
                tableModel.addRow(new Object[]{
                    f.getId(),
                    f.getCustomerId(),
                    f.getComments()
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading feedback: " + e.getMessage());
        }
    }
}
