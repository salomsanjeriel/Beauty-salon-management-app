package com.example.gui;

import javax.swing.*;

import java.awt.*;
import java.awt.event.*;

import com.example.gui.customer.CustomerScreen;
import com.example.gui.staff.StaffScreen;
// Auth service import
import com.example.service.AuthService;
import com.example.service.EmployeeService;


/**
 * LuxeBeautySwingApp - Full screen premium UI demo
 */
public class LoginUI extends JFrame {

    private CardLayout rightCardLayout;
    private JPanel rightCardPanel;

    // login form fields (accessible for demo autofill)
    private RoundedTextField loginEmail;
    private RoundedPasswordField loginPassword;

    // Register form fields
    private RoundedTextField regFirstName;
    private RoundedTextField regLastName;
    private RoundedTextField regEmail;
    private RoundedPasswordField regPass;

    // NEW: auth service
    private final AuthService authService = new AuthService();
    private final EmployeeService employeeService = new EmployeeService();
    

    // References for the tab toggles for direct access
    private JToggleButton tabLogin;
    private JToggleButton tabRegister;

    public LoginUI() {
        super("Luxe Beauty - Salon Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Start maximized (full screen-like)
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        // prevent the user from resizing the window below a usable size so it doesn't "minimize" when made very small
        Dimension minSize = new Dimension(900, 620); // adjust to taste
        setMinimumSize(minSize);

        // enforce minimum size when user tries to resize smaller
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                Dimension sz = getSize();
                int w = Math.max(sz.width, minSize.width);
                int h = Math.max(sz.height, minSize.height);
                if (w != sz.width || h != sz.height) {
                    setSize(w, h);
                }
            }
        });

        // Top-level layout
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(new MainGradientPanel(), BorderLayout.CENTER);

        // show
        setVisible(true);
    }

    // Main gradient container with two columns: left (branding) and right (auth)
    private class MainGradientPanel extends JPanel {
        MainGradientPanel() {
            setLayout(new BorderLayout());
            setOpaque(false);

            JPanel left = createLeftPanel();
            JPanel right = createRightPanel();

            // ensure left/right keep a usable minimum so controls don't disappear
            left.setMinimumSize(new Dimension(360, 520));
            right.setMinimumSize(new Dimension(480, 520));

            JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
            split.setResizeWeight(0.55); // left gets 55% of extra space
            split.setContinuousLayout(true);
            split.setDividerSize(6);
            split.setOneTouchExpandable(false);
            split.setBorder(null);

            add(split, BorderLayout.CENTER);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            // subtle full background gradient
            Graphics2D g2 = (Graphics2D) g.create();
            int w = getWidth(), h = getHeight();
            GradientPaint gp = new GradientPaint(0f, 0f, new Color(255, 246, 249),
                    (float) w, (float) h, new Color(242, 243, 255));
            g2.setPaint(gp);
            g2.fillRect(0, 0, w, h);
            g2.dispose();
        }
    }

    // --- Left branding panel ---
    private JPanel createLeftPanel() {
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // logo (rounded colored square) + title
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        top.setOpaque(false);

        // small gradient icon-like box
        JComponent logo = new JComponent() {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(72, 72);
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0f, 0f, new Color(255, 94, 177), 72f, 72f, new Color(133, 36, 255));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, 72, 72, 18, 18);
                // tiny star-like mark
                g2.setColor(new Color(255, 255, 255, 230));
                g2.setStroke(new BasicStroke(2f));
                g2.drawOval(20, 18, 14, 14);
                g2.fillOval(24, 22, 6, 6);
                g2.dispose();
            }
        };
        top.add(logo);

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Luxe Beauty");
        title.setFont(new Font("Segoe UI", Font.BOLD, 36));
        title.setForeground(new Color(155, 24, 146));
        JLabel subtitle = new JLabel("Salon Management System");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(110, 110, 110));
        titleBox.add(title);
        titleBox.add(Box.createRigidArea(new Dimension(0, 6)));
        titleBox.add(subtitle);

        top.add(titleBox);
        left.add(top);

        left.add(Box.createRigidArea(new Dimension(0, 28)));

        // descriptive paragraph
        JTextArea desc = new JTextArea("Experience luxury beauty services with our comprehensive salon management platform. Book appointments, manage schedules, and elevate your beauty journey.");
        desc.setWrapStyleWord(true);
        desc.setLineWrap(true);
        desc.setEditable(false);
        desc.setOpaque(false);
        desc.setFocusable(false);
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        desc.setForeground(new Color(70, 70, 70));
        desc.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        left.add(desc);

        left.add(Box.createVerticalStrut(30));

        ResponsiveImagePanel imagePanel =
    new ResponsiveImagePanel("/images/side_banner.jpg");

    imagePanel.setPreferredSize(new Dimension(400, 300));
    imagePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 400));
    imagePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
    


    left.add(Box.createVerticalStrut(20));
    left.add(imagePanel);
    left.add(Box.createVerticalStrut(30));

        
//        promoImage.setAlignmentX(Component.CENTER_ALIGNMENT);

  


        left.add(Box.createRigidArea(new Dimension(0, 12)));

        left.add(Box.createRigidArea(new Dimension(0, 12)));


        left.add(Box.createVerticalGlue());
        return left;
    }


    // --- Right authentication card with Login/Register tabs ---
    private JPanel createRightPanel() {
        JPanel container = new JPanel(new GridBagLayout());
        container.setOpaque(false);

        RoundedPanel card = new RoundedPanel(22);
        card.setPreferredSize(new Dimension(500, 620));
        card.setMinimumSize(new Dimension(480, 520));
        card.setBackground(Color.WHITE);
        card.setShadow(true);
        card.setLayout(new BorderLayout());

        // Header panel
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setOpaque(true);
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(18, 20, 8, 20));

        JLabel header = new JLabel("Welcome Back");
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setForeground(new Color(30, 30, 30));
        header.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Sign in to access your account or create a new one");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sub.setForeground(new Color(100, 110, 120));
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(header);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        headerPanel.add(sub);

        // Tabs: Login / Register
        JPanel tabs = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        tabs.setOpaque(false);
        tabLogin = new RoundedTabToggle("Login", new Color(155, 24, 146), new Color(50, 50, 60));
        tabRegister = new RoundedTabToggle("Register", new Color(155, 24, 146), new Color(50, 50, 60));
        ButtonGroup group = new ButtonGroup();
        group.add(tabLogin);
        group.add(tabRegister);
        tabLogin.setSelected(true);
        tabs.add(tabLogin);
        tabs.add(tabRegister);

        headerPanel.add(tabs);
        card.add(headerPanel, BorderLayout.NORTH);

        // Content area uses CardLayout - wrapped in scroll pane
        rightCardLayout = new CardLayout();
        rightCardPanel = new JPanel(rightCardLayout);
        rightCardPanel.setOpaque(true);
        rightCardPanel.setBackground(Color.WHITE);

        rightCardPanel.add(createLoginFormPanel(), "login");
        rightCardPanel.add(createRegisterFormPanel(), "register");
        rightCardLayout.show(rightCardPanel, "login");

        JScrollPane scrollPane = new JScrollPane(rightCardPanel);
        scrollPane.setOpaque(true);
        scrollPane.getViewport().setOpaque(true);
        scrollPane.setBorder(null);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        card.add(scrollPane, BorderLayout.CENTER);

        tabLogin.addActionListener(e -> rightCardLayout.show(rightCardPanel, "login"));
        tabRegister.addActionListener(e -> rightCardLayout.show(rightCardPanel, "register"));

        container.add(card);
        return container;
    }

    // --- Login form panel ---
    private JPanel createLoginFormPanel() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(14, 20, 8, 20);
        c.gridx = 0;
        c.gridy = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;

        // email
        loginEmail = new RoundedTextField();
        loginEmail.setPlaceholder("Enter your email");
        addLabeled(p, "Email", loginEmail, c);

        c.gridy++;
        loginPassword = new RoundedPasswordField();
        loginPassword.setPlaceholder("Enter your password");
        addLabeled(p, "Password", loginPassword, c);

        c.gridy++;
        // Role Selection
        String[] roles = {"Customer", "Admin", "Staff"};
        JComboBox<String> roleCombo = new JComboBox<>(roles);
        roleCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        roleCombo.setBackground(Color.WHITE);
        roleCombo.setFocusable(false);
        
        // Wrap combo in a rounded styling if possible, or just add it
        // A simple labeled row for now
        addLabeled(p, "Select Role", roleCombo, c);

        c.gridy++;
        c.insets = new Insets(20, 20, 20, 20);

        GradientButton signIn = new GradientButton("Sign In", new Color(255, 90, 188), new Color(133, 36, 255));
        signIn.setPreferredSize(new Dimension(450, 48));
        signIn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

        signIn.addActionListener(e -> {
            String email = loginEmail.getText().trim();
            String password = new String(loginPassword.getPassword());
            String selectedRole = (String) roleCombo.getSelectedItem();

            if (email.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter email and password.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                if ("Customer".equals(selectedRole)) {
                    authService.loginCustomer(email, password);
                    new CustomerScreen().setVisible(true);
                } else if ("Staff".equals(selectedRole)) {
                    employeeService.loginEmployee(email, password);
                    new StaffScreen().setVisible(true);
                } else if ("Admin".equals(selectedRole)) {
                    // Admin uses AdminDao via AuthService
                    authService.loginAdmin(email, password);
                    new com.example.gui.admin.AdminDashboard().setVisible(true);
                }
                dispose(); // Close login window on success
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                    this,
                    "Login Failed: " + ex.getMessage(),
                    "Login Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });



        JPanel bwrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        bwrap.setOpaque(false);
        bwrap.add(signIn);
        p.add(bwrap, c);

        return p;
    }

    // --- Register form panel (with gradient role buttons) ---
    private JPanel createRegisterFormPanel() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();

        // Reduced vertical spacing
        c.insets = new Insets(6, 20, 4, 20);

        c.gridx = 0;
        c.gridy = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1.0;
        c.weighty = 0.0;

        // First Name
        RoundedTextField fname = new RoundedTextField();
        fname.setPlaceholder("Enter First Name");
        addLabeled(p, "First Name", fname, c);
        this.regFirstName = fname;

        // Last Name
        c.gridy++;
        RoundedTextField lname = new RoundedTextField();
        lname.setPlaceholder("Enter Last Name");
        addLabeled(p, "Last Name", lname, c);
        this.regLastName = lname;

        // Email
        c.gridy++;
        RoundedTextField email = new RoundedTextField();
        email.setPlaceholder("Enter your email");
        addLabeled(p, "Email", email, c);
        this.regEmail = email;

        // Phone
        c.gridy++;
        // Phone Numbers Section
        JPanel phoneSection = new JPanel(new BorderLayout());
        phoneSection.setOpaque(false);

        JLabel phoneLabel = new JLabel("Phone Numbers");
        phoneLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        phoneLabel.setForeground(new Color(50, 50, 60));
        phoneSection.add(phoneLabel, BorderLayout.NORTH);

        JPanel phonesListPanel = new JPanel();
        phonesListPanel.setLayout(new BoxLayout(phonesListPanel, BoxLayout.Y_AXIS));
        phonesListPanel.setOpaque(false);
        phoneSection.add(phonesListPanel, BorderLayout.CENTER);

        // Add initial phone field
        addPhoneRow(phonesListPanel, true);

        // Add "Add another phone number" button
        JButton addPhoneBtn = new JButton("\u2295 Add another phone number");
        addPhoneBtn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        addPhoneBtn.setForeground(new Color(80, 80, 90));
        addPhoneBtn.setBackground(new Color(240, 240, 245));
        addPhoneBtn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 230), 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        addPhoneBtn.setFocusPainted(false);
        addPhoneBtn.setContentAreaFilled(true); // Let background show
        addPhoneBtn.setOpaque(true); 
        // Gradient button logic interferes if we reuse it, so standard button here
        
        // Custom painting for rounded look if desired, but standard is okay for now.
        // Let's use a simpler style that matches the image roughly (grey rounded).
        addPhoneBtn.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        addPhoneBtn.setBackground(new Color(235, 235, 240));
        addPhoneBtn.setOpaque(true);
        addPhoneBtn.setBorderPainted(false);
        
        addPhoneBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        addPhoneBtn.addActionListener(e -> {
            addPhoneRow(phonesListPanel, false);
            // Revalidate to expand the scroll pane
            phonesListPanel.revalidate();
            // Find the parent scroll pane or just the main panel to revalidate
            p.revalidate();
            p.repaint();
        });

        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 6));
        btnWrap.setOpaque(false);
        btnWrap.add(addPhoneBtn);
        phoneSection.add(btnWrap, BorderLayout.SOUTH);

        p.add(phoneSection, c);

        // Password
        c.gridy++;
        RoundedPasswordField pass = new RoundedPasswordField();
        pass.setPlaceholder("Create a password");
        addLabeled(p, "Password", pass, c);
        this.regPass = pass;

        // Create Account button
        c.gridy++;
        c.insets = new Insets(10, 20, 10, 20); // Reduced from 16, 20, 20, 20
        GradientButton create = new GradientButton("Create Account", new Color(255, 90, 188), new Color(133, 36, 255));
        create.setPreferredSize(new Dimension(450, 40)); // Reduced height from 48 to 40
        create.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        
        create.addActionListener(e -> {
            String f = regFirstName.getText().trim();
            String l = regLastName.getText().trim();
            String mail = regEmail.getText().trim();
            String pwd = new String(pass.getPassword());
            java.util.List<String> phones = getPhoneNumbers(phonesListPanel);

            if (f.isEmpty() || l.isEmpty() || mail.isEmpty() || pwd.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                authService.registerCustomer(f, l, mail, pwd, phones);
                JOptionPane.showMessageDialog(this, 
                    "Account created successfully!\nPlease login.", 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                
                // Switch to login tab
                if (tabLogin != null) tabLogin.doClick(); // simulate click
                else if (rightCardLayout != null) rightCardLayout.show(rightCardPanel, "login");
                
                // clear fields
                regFirstName.setText("");
                regLastName.setText("");
                regEmail.setText("");
                pass.setText("");
                
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, 
                    ex.getMessage(), 
                    "Registration Failed", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel createWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        createWrap.setOpaque(false);
        createWrap.add(create);
        p.add(createWrap, c);

        return p;
    }

    private void addPhoneRow(JPanel container, boolean isFirst) {
        JPanel row = new JPanel(new GridBagLayout());
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;
        gbc.gridy = 0;
        
        RoundedTextField field = new RoundedTextField();
        field.setPlaceholder("Enter your phone number");
        field.setPreferredSize(new Dimension(200, 40)); 
        
        row.add(field, gbc);

        if (!isFirst) {
            JButton removeBtn = new JButton("-"); 
            removeBtn.setFont(new Font("Segoe UI", Font.BOLD, 18));
            removeBtn.setForeground(new Color(100, 100, 110));
            removeBtn.setBorder(null);
            removeBtn.setFocusPainted(false);
            removeBtn.setContentAreaFilled(false);
            removeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            removeBtn.setPreferredSize(new Dimension(40, 40));
            
            removeBtn.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { removeBtn.setForeground(Color.RED); }
                public void mouseExited(MouseEvent e) { removeBtn.setForeground(new Color(100, 100, 110)); }
            });

            removeBtn.addActionListener(e -> {
                container.remove(row);
                // Also remove the strut/spacer if possible? The simplified approach is just revalidating.
                // Note: The simple addition adds a strut after. Removing just the row might leave double struts.
                // A better approach for the container is to just revalidate.
                
                // Correction: In addPhoneRow we add row AND strut.
                // To remove cleanly we might need to remove the strut too.
                // For simplicity in this quick implementation, let's just use empty border on the row instead of strut.
                container.revalidate();
                container.repaint();
            });

            gbc.gridx = 1;
            gbc.weightx = 0.0;
            gbc.insets = new Insets(0, 8, 0, 0);
            row.add(removeBtn, gbc);
        }

        // Use border for spacing instead of strut to make removal easier
        row.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
        container.add(row);
    }

    // helper: add label + field row
    private void addLabeled(JPanel parent, String labelText, JComponent field, GridBagConstraints c) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        label.setForeground(new Color(50, 50, 60));
        row.add(label, BorderLayout.NORTH);
        // prefer ~450px but allow shrinking/scrolling when window is small
        field.setPreferredSize(new Dimension(450, 40));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        JPanel fw = new JPanel(new BorderLayout());
        fw.setOpaque(false);
        fw.add(field, BorderLayout.CENTER);
        row.add(fw, BorderLayout.CENTER);
        parent.add(row, c);
    }

    // Admin demo login
    private void doAdminDemoLogin() {
        // Focus login tab for visual consistency
        if (tabLogin != null) tabLogin.setSelected(true);
        if (rightCardLayout != null && rightCardPanel != null)
            rightCardLayout.show(rightCardPanel, "login");

        // TODO: add real admin auth later
        SwingUtilities.invokeLater(() -> {
            new com.example.gui.admin.AdminDashboard().setVisible(true);
            dispose();
        });

        // For non-customer demos, we just reveal login tab
        if (loginEmail != null) {
            SwingUtilities.invokeLater(() -> loginEmail.requestFocusInWindow());
        }
    }

    // --- Custom UI components below ---

    private static class RoundedTabToggle extends JToggleButton {
        private final Color selectedColor;
        private final Color unselectedColor;

        RoundedTabToggle(String text, Color selectedColor, Color unselectedColor) {
            super(text);
            this.selectedColor = selectedColor;
            this.unselectedColor = unselectedColor;
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(100, 36));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (isSelected()) {
                int underlineH = 3;
                GradientPaint gp = new GradientPaint(0f, 0f, new Color(255, 90, 188), getWidth(), 0f, new Color(133, 36, 255));
                g2.setPaint(gp);
                g2.fillRoundRect(0, getHeight() - underlineH, getWidth(), underlineH, 3, 3);
                setForeground(selectedColor);
            } else {
                setForeground(unselectedColor);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class GradientButton extends JButton {
        private final Color start, end;

        GradientButton(String text, Color start, Color end) {
            super(text);
            this.start = start;
            this.end = end;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            int w = getWidth(), h = getHeight();
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            float factor = (getModel().isPressed() ? 0.92f : (getModel().isRollover() ? 0.98f : 1f));
            Color s = darken(start, factor);
            Color e = darken(end, factor);
            GradientPaint gp = new GradientPaint(0f, 0f, s, (float) w, (float) h, e);
            g2.setPaint(gp);
            g2.fillRoundRect(0, 0, w, h, 18, 18);

            g2.dispose();
            super.paintComponent(g);
        }

        private Color darken(Color c, float factor) {
            int r = (int) (c.getRed() * factor);
            int g = (int) (c.getGreen() * factor);
            int b = (int) (c.getBlue() * factor);
            return new Color(Math.min(255, r), Math.min(255, g), Math.min(255, b), c.getAlpha());
        }
    }



    private static class RoundedPanel extends JPanel {
        private final int arc;
        private boolean shadow = false;

        RoundedPanel(int arc) {
            this.arc = arc;
            setOpaque(false);
        }

        void setShadow(boolean s) {
            shadow = s;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (shadow) {
                g2.setColor(new Color(0, 0, 0, 25));
                g2.fillRoundRect(6, 8, getWidth() - 12, getHeight() - 12, arc, arc);
            }
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private java.util.List<String> getPhoneNumbers(JPanel container) {
        java.util.List<String> list = new java.util.ArrayList<>();
        for (Component c : container.getComponents()) {
            if (c instanceof JPanel) {
                JPanel row = (JPanel) c;
                for (Component rc : row.getComponents()) {
                    if (rc instanceof RoundedTextField) {
                        String txt = ((RoundedTextField) rc).getText().trim();
                        if (!txt.isEmpty()) {
                            list.add(txt);
                        }
                    }
                }
            }
        }
        return list;
    }

    private static class RoundedTextField extends JTextField {
        private String placeholder = "";

        RoundedTextField() {
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
            setFont(new Font("Segoe UI", Font.PLAIN, 15));
        }

        void setPlaceholder(String p) {
            this.placeholder = p;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(247, 249, 250));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            g2.setColor(new Color(220, 220, 225));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.dispose();
            super.paintComponent(g);
            if (getText().isEmpty() && !placeholder.isEmpty() && !isFocusOwner()) {
                Graphics2D g3 = (Graphics2D) g.create();
                g3.setColor(new Color(140, 140, 150));
                g3.setFont(getFont());
                Insets ins = getInsets();
                g3.drawString(placeholder, ins.left + 2, getHeight() / 2 + g3.getFontMetrics().getAscent() / 2 - 3);
                g3.dispose();
            }
        }
    }

    private static class RoundedPasswordField extends JPasswordField {
        private String placeholder = "";

        RoundedPasswordField() {
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
            setFont(new Font("Segoe UI", Font.PLAIN, 15));
        }

        void setPlaceholder(String p) {
            this.placeholder = p;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(247, 249, 250));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            g2.setColor(new Color(220, 220, 225));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.dispose();
            super.paintComponent(g);

            if (getPassword().length == 0 && !placeholder.isEmpty() && !isFocusOwner()) {
                Graphics2D g3 = (Graphics2D) g.create();
                g3.setColor(new Color(140, 140, 150));
                g3.setFont(getFont());
                Insets ins = getInsets();
                g3.drawString(placeholder, ins.left + 2,
                        getHeight() / 2 + g3.getFontMetrics().getAscent() / 2 - 3);
                g3.dispose();
            }
        }
    }

    // Entry point
    public static void main(String[] args) {
        // Start on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }

            LoginUI app = new LoginUI();
            // Ensure window is shown correctly
            app.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            app.setVisible(true);
        });
    }

    // Responsive image creater helper
    class ResponsiveImagePanel extends JPanel {

    private final Image original;

    ResponsiveImagePanel(String resourcePath) {
        this.original = new ImageIcon(
            getClass().getResource(resourcePath)
        ).getImage();

        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (original == null) return;

        int panelW = getWidth();
        int panelH = getHeight();

        int imgW = original.getWidth(null);
        int imgH = original.getHeight(null);

        if (imgW <= 0 || imgH <= 0) return;

        // Maintain aspect ratio
        double scale = Math.min(
            (double) panelW / imgW,
            (double) panelH / imgH
        );

        int drawW = (int) (imgW * scale);
        int drawH = (int) (imgH * scale);

        int x = (panelW - drawW) / 2;
        int y = (panelH - drawH) / 2;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(
            RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_BILINEAR
        );

        g2.drawImage(original, x, y, drawW, drawH, this);
        g2.dispose();
    }
}



}



