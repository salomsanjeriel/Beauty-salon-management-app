package com.example.gui.admin;

import com.example.model.Customer;
import com.example.service.CustomerService;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class CustomersPanel extends JPanel {

    private final CustomerService customerService;

    private JTable table;
    private CustomerTableModel tableModel;

    public CustomersPanel(CustomerService service) {
        this.customerService = service;
        setLayout(new BorderLayout());
        initComponents();
        loadCustomers();
    }

    private void initComponents() {
        // Table model + JTable
        tableModel = new CustomerTableModel();
        table = new JTable(tableModel);

        add(new JScrollPane(table), BorderLayout.CENTER);

        // Buttons panel
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton addBtn = new JButton("Add");
        JButton editBtn = new JButton("Edit");
        JButton deleteBtn = new JButton("Delete");
        JButton refreshBtn = new JButton("Refresh");

        addBtn.addActionListener(e -> addCustomer());
        editBtn.addActionListener(e -> editCustomer());
        deleteBtn.addActionListener(e -> deleteCustomer());
        refreshBtn.addActionListener(e -> loadCustomers());

        buttons.add(addBtn);
        buttons.add(editBtn);
        buttons.add(deleteBtn);
        buttons.add(refreshBtn);

        add(buttons, BorderLayout.SOUTH);
    }

    private void loadCustomers() {
        try {
            List<Customer> list = customerService.getAllCustomers();
            tableModel.setCustomers(list);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading customers: " + e.getMessage());
        }
    }

    private Customer getSelectedCustomer() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a customer first.");
            return null;
        }
        return tableModel.getCustomerAt(row);
    }

    // ------------------------------
    // ADD
    // ------------------------------
    private void addCustomer() {
        CustomerFormDialog dialog = new CustomerFormDialog(null);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            try {
                customerService.create(dialog.getCustomer());
                loadCustomers();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error adding customer: " + ex.getMessage());
            }
        }
    }

    // ------------------------------
    // EDIT
    // ------------------------------
    private void editCustomer() {
        Customer selected = getSelectedCustomer();
        if (selected == null) return;

        CustomerFormDialog dialog = new CustomerFormDialog(selected);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            try {
                Customer c = dialog.getCustomer();
                c.setId(selected.getId());
                customerService.update(c);
                loadCustomers();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error updating customer: " + ex.getMessage());
            }
        }
    }

    // ------------------------------
    // DELETE
    // ------------------------------
    private void deleteCustomer() {
        Customer selected = getSelectedCustomer();
        if (selected == null) return;

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete customer \"" + selected.getFullName() + "\"?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            customerService.delete(selected.getId());
            loadCustomers();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error deleting customer: " + ex.getMessage());
        }
    }

    // =====================================================================
    // TABLE MODEL
    // =====================================================================
    private static class CustomerTableModel extends AbstractTableModel {

        private final String[] columns = { "ID", "First Name", "Last Name", "Email" };
        private List<Customer> customers = new ArrayList<>();

        public void setCustomers(List<Customer> list) {
            this.customers = list != null ? list : new ArrayList<>();
            fireTableDataChanged();
        }

        public Customer getCustomerAt(int row) {
            return customers.get(row);
        }

        @Override
        public int getRowCount() {
            return customers.size();
        }

        @Override
        public int getColumnCount() {
            return columns.length;
        }

        @Override
        public String getColumnName(int col) {
            return columns[col];
        }

        @Override
        public Object getValueAt(int row, int col) {
            Customer c = customers.get(row);

            return switch (col) {
                case 0 -> c.getId();
                case 1 -> c.getFirstName();
                case 2 -> c.getLastName();
                case 3 -> c.getEmail();
                default -> "";
            };
        }
    }

    // =====================================================================
    // CUSTOMER FORM DIALOG (USED FOR ADD + EDIT)
    // =====================================================================
    private static class CustomerFormDialog extends JDialog {

        private JTextField firstNameField;
        private JTextField lastNameField;
        private JTextField emailField;
        private JPasswordField passwordField;

        private boolean saved = false;
        private Customer customer;

        public CustomerFormDialog(Customer existing) {
            setTitle(existing == null ? "Add Customer" : "Edit Customer");
            setModal(true);
            setSize(350, 250);
            setLocationRelativeTo(null);

            initForm();

            if (existing != null) {
                fillExisting(existing);
            }
        }

        private void initForm() {
            setLayout(new BorderLayout());

            JPanel form = new JPanel(new GridLayout(4, 2, 5, 5));

            form.add(new JLabel("First Name:"));
            firstNameField = new JTextField();
            form.add(firstNameField);

            form.add(new JLabel("Last Name:"));
            lastNameField = new JTextField();
            form.add(lastNameField);

            form.add(new JLabel("Email:"));
            emailField = new JTextField();
            form.add(emailField);

            form.add(new JLabel("Password:"));
            passwordField = new JPasswordField();
            form.add(passwordField);

            add(form, BorderLayout.CENTER);

            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            JButton saveBtn = new JButton("Save");
            JButton cancelBtn = new JButton("Cancel");

            saveBtn.addActionListener(e -> onSave());
            cancelBtn.addActionListener(e -> dispose());

            buttons.add(saveBtn);
            buttons.add(cancelBtn);
            add(buttons, BorderLayout.SOUTH);
        }

        private void fillExisting(Customer c) {
            this.customer = c;
            firstNameField.setText(c.getFirstName());
            lastNameField.setText(c.getLastName());
            emailField.setText(c.getEmail());
            // password optional for editing
        }

        private void onSave() {
            if (firstNameField.getText().isBlank() ||
                lastNameField.getText().isBlank() ||
                emailField.getText().isBlank()) {

                JOptionPane.showMessageDialog(this, "All fields except password are required.");
                return;
            }

            if (customer == null) {
                customer = new Customer();
            }

            customer.setFirstName(firstNameField.getText().trim());
            customer.setLastName(lastNameField.getText().trim());
            customer.setEmail(emailField.getText().trim());

            String pwd = new String(passwordField.getPassword());
            if (!pwd.isBlank()) {
                customer.setPassword(pwd.trim());
            }

            saved = true;
            dispose();
        }

        public boolean isSaved() {
            return saved;
        }

        public Customer getCustomer() {
            return customer;
        }
    }
}
