package com.example.gui.admin;

import com.example.model.Service;

import javax.swing.*;
import java.awt.*;

public class ServiceFormDialog extends JDialog {

    private JTextField txtName;
    private JTextArea txtDescription;
    private JTextField txtPrice;
    private JTextField txtDuration;
    private JTextField txtImagePath;

    private boolean saved = false;
    private Service service;

    public ServiceFormDialog(Window owner, Service s) {
        super(owner, "Service Details", ModalityType.APPLICATION_MODAL);
        this.service = s != null ? s : new Service();

        initUI();
        loadServiceValues();
        pack();
        setLocationRelativeTo(owner);
    }

    private void initUI() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0;
        c.gridy = 0;

        txtName = new JTextField(25);
        addField(panel, c, "Name", txtName);

        txtDescription = new JTextArea(4, 25);
        txtDescription.setLineWrap(true);
        txtDescription.setWrapStyleWord(true);
        addField(panel, c, "Description", new JScrollPane(txtDescription));

        txtPrice = new JTextField(25);
        addField(panel, c, "Price", txtPrice);

        txtDuration = new JTextField(25);
        addField(panel, c, "Duration (mins)", txtDuration);

        txtImagePath = new JTextField(25);
        addField(panel, c, "Image Path", txtImagePath);

        JButton btnSave = new JButton("Save");
        btnSave.addActionListener(e -> save());

        JButton btnCancel = new JButton("Cancel");
        btnCancel.addActionListener(e -> dispose());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.add(btnSave);
        btnPanel.add(btnCancel);

        c.gridx = 0;
        c.gridy++;
        c.gridwidth = 2;
        panel.add(btnPanel, c);

        setContentPane(panel);
    }

    private void addField(JPanel panel, GridBagConstraints c, String label, Component comp) {
        JLabel lbl = new JLabel(label);
        c.gridx = 0;
        panel.add(lbl, c);

        c.gridx = 1;
        panel.add(comp, c);

        c.gridy++;
    }

    private void loadServiceValues() {
        if (service.getId() != 0) {
            txtName.setText(service.getName());
            txtDescription.setText(service.getDescription());
            txtPrice.setText(String.valueOf(service.getPrice()));
            txtDuration.setText(String.valueOf(service.getDuration()));
            txtImagePath.setText(service.getImagePath());
        }
    }

    private void save() {
        try {
            service.setName(txtName.getText().trim());
            service.setDescription(txtDescription.getText().trim());
            service.setPrice(Double.parseDouble(txtPrice.getText().trim()));
            service.setDuration(Integer.parseInt(txtDuration.getText().trim()));
            service.setImagePath(txtImagePath.getText().trim());

            saved = true;
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Invalid input: " + ex.getMessage(),
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    public boolean isSaved() { return saved; }
    public Service getService() { return service; }
}
