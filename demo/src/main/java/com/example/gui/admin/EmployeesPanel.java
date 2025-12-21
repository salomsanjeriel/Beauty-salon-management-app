package com.example.gui.admin;

import com.example.model.Employee;
import com.example.model.Role;
import com.example.service.EmployeeService;
import com.example.service.ServiceService;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeesPanel extends JPanel {

    private final EmployeeService employeeService;

    private JTable table;
    private EmployeeTableModel tableModel;

    private List<Role> roles; // cached roles

    public EmployeesPanel(EmployeeService employeeService) {
        this.employeeService = employeeService;
        setLayout(new BorderLayout());
        initComponents();
        loadRoles();
        loadEmployees();
    }

    private void initComponents() {
        tableModel = new EmployeeTableModel();
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton addBtn = new JButton("Add");
        addBtn.addActionListener(e -> addEmployee());
        buttonPanel.add(addBtn);

        JButton editBtn = new JButton("Edit");
        editBtn.addActionListener(e -> editEmployee());
        buttonPanel.add(editBtn);

        JButton deleteBtn = new JButton("Delete");
        deleteBtn.addActionListener(e -> deleteEmployee());
        buttonPanel.add(deleteBtn);

        JButton assignServicesBtn = new JButton("Assign Services");
        assignServicesBtn.addActionListener(e -> {
            Employee emp = getSelectedEmployee();
            if (emp == null) return;

            AssignServicesDialog dialog =
                    new AssignServicesDialog(emp.getId(), new ServiceService());
            dialog.setVisible(true);
        });
        buttonPanel.add(assignServicesBtn);


        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadEmployees());
        buttonPanel.add(refreshBtn);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadRoles() {
        try {
            roles = employeeService.getAllRoles();
        } catch (Exception ex) {
            roles = new ArrayList<>();
            JOptionPane.showMessageDialog(this,
                    "Error loading roles: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadEmployees() {
        try {
            List<Employee> employees = employeeService.getAllEmployees();
            tableModel.setEmployees(employees, roles);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error loading employees: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Employee getSelectedEmployee() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an employee first.");
            return null;
        }
        return tableModel.getEmployeeAt(row);
    }

    // ============== ADD ==============
    private void addEmployee() {
        EmployeeFormDialog dialog = new EmployeeFormDialog(null, roles);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            Employee e = dialog.getEmployee();
            try {
                employeeService.create(e);
                loadEmployees();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Error adding employee: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ============== EDIT ==============
    private void editEmployee() {
        Employee selected = getSelectedEmployee();
        if (selected == null) return;

        EmployeeFormDialog dialog = new EmployeeFormDialog(selected, roles);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            Employee updated = dialog.getEmployee();
            updated.setId(selected.getId());
            try {
                employeeService.update(updated);
                loadEmployees();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Error updating employee: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ============== DELETE ==============
    private void deleteEmployee() {
        Employee selected = getSelectedEmployee();
        if (selected == null) return;

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete employee: " + selected.getFullName() + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            employeeService.delete(selected.getId());
            loadEmployees();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error deleting employee: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ============== TABLE MODEL ==============
    private static class EmployeeTableModel extends AbstractTableModel {

        private final String[] columns = {"ID", "First Name", "Last Name", "Role", "Email", "Salary"};
        private List<Employee> data = new ArrayList<>();
        private List<Role> roles = new ArrayList<>();

        public void setEmployees(List<Employee> employees, List<Role> roles) {
            this.data = employees != null ? employees : new ArrayList<>();
            this.roles = roles != null ? roles : new ArrayList<>();
            fireTableDataChanged();
        }

        public Employee getEmployeeAt(int row) {
            return data.get(row);
        }

        @Override public int getRowCount() { return data.size(); }
        @Override public int getColumnCount() { return columns.length; }
        @Override public String getColumnName(int col) { return columns[col]; }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            Employee e = data.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> e.getId();
                case 1 -> e.getFirstName();
                case 2 -> e.getLastName();
                case 3 -> getRoleName(e.getRoleId());
                case 4 -> e.getEmail();
                case 5 -> e.getSalary();
                default -> "";
            };
        }

        private String getRoleName(int roleId) {
            if (roles == null) return "";
            for (Role r : roles) {
                if (r.getId() == roleId) return r.getName();
            }
            return "";
        }
    }

    // ============== EMPLOYEE FORM DIALOG ==============
    private static class EmployeeFormDialog extends JDialog {

        private JTextField firstNameField;
        private JTextField lastNameField;
        private JTextField emailField;
        private JTextField salaryField;
        private JComboBox<Role> roleCombo;

        private boolean saved = false;
        private Employee employee;

        public EmployeeFormDialog(Employee existing, List<Role> roles) {
            setTitle(existing == null ? "Add Employee" : "Edit Employee");
            setModal(true);
            setSize(400, 300);
            setLocationRelativeTo(null);

            initForm(roles);

            if (existing != null) {
                this.employee = existing;
                firstNameField.setText(existing.getFirstName());
                lastNameField.setText(existing.getLastName());
                emailField.setText(existing.getEmail());
                salaryField.setText(String.valueOf(existing.getSalary()));

                // select role
                if (roles != null) {
                    for (int i = 0; i < roles.size(); i++) {
                        if (roles.get(i).getId() == existing.getRoleId()) {
                            roleCombo.setSelectedIndex(i);
                            break;
                        }
                    }
                }
            }
        }

        private void initForm(List<Role> rolesList) {
            setLayout(new BorderLayout());

            JPanel form = new JPanel(new GridLayout(5, 2, 6, 6));
            form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            form.add(new JLabel("First Name:"));
            firstNameField = new JTextField();
            form.add(firstNameField);

            form.add(new JLabel("Last Name:"));
            lastNameField = new JTextField();
            form.add(lastNameField);

            form.add(new JLabel("Email:"));
            emailField = new JTextField();
            form.add(emailField);

            form.add(new JLabel("Salary:"));
            salaryField = new JTextField();
            form.add(salaryField);

            form.add(new JLabel("Role:"));
            roleCombo = new JComboBox<>();
            if (rolesList != null) {
                for (Role r : rolesList) {
                    roleCombo.addItem(r);
                }
            }
            form.add(roleCombo);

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

        private void onSave() {
            try {
                String f = firstNameField.getText().trim();
                String l = lastNameField.getText().trim();
                String email = emailField.getText().trim();
                String salText = salaryField.getText().trim();

                if (f.isEmpty()) throw new IllegalArgumentException("First name is required");
                if (l.isEmpty()) throw new IllegalArgumentException("Last name is required");
                if (email.isEmpty()) throw new IllegalArgumentException("Email is required");
                if (!email.contains("@")) throw new IllegalArgumentException("Invalid email format");
                if (roleCombo.getSelectedItem() == null) throw new IllegalArgumentException("Role is required");

                double salary = 0.0;
                if (!salText.isEmpty()) {
                    salary = Double.parseDouble(salText);
                    if (salary < 0) throw new IllegalArgumentException("Salary cannot be negative");
                }

                if (employee == null) employee = new Employee();

                employee.setFirstName(f);
                employee.setLastName(l);
                employee.setEmail(email);
                employee.setSalary(salary);
                Role selectedRole = (Role) roleCombo.getSelectedItem();
                employee.setRoleId(selectedRole != null ? selectedRole.getId() : 0);

                saved = true;
                dispose();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                    ex instanceof NumberFormatException ?
                        "Invalid salary format" :
                    ex.getMessage(),
        "Validation Error",
            JOptionPane.WARNING_MESSAGE);
}

        }

        public boolean isSaved() { return saved; }
        public Employee getEmployee() { return employee; }
    }
}
