package com.example.gui;

import javax.swing.*;

import java.awt.*;
import java.awt.event.*;

import com.example.dao.CustomerDao;
// Auth service import
import com.example.service.AuthService;


/**
 * LuxeBeautySwingApp - Full screen premium UI demo
 */
public class LoginUI extends JFrame {

    private CardLayout rightCardLayout;
    private JPanel rightCardPanel;

    // login form fields (accessible for demo autofill)
    private RoundedTextField loginEmail;
    private RoundedPasswordField loginPassword;

    // NEW: auth service
    private final AuthService authService = new AuthService();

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

        JLabel quickLabel = new JLabel("Quick Demo Access:");
        quickLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        quickLabel.setForeground(new Color(120, 120, 120));
        left.add(quickLabel);

        left.add(Box.createRigidArea(new Dimension(0, 12)));

        // Quick demo gradient buttons (pink, purple, blue)
        GradientButton demoCustomer = new GradientButton("Login as Customer",
                new Color(255, 219, 230), new Color(255, 189, 210));
        GradientButton demoStaff = new GradientButton("Login as Staff",
                new Color(235, 225, 255), new Color(215, 195, 255));
        GradientButton demoAdmin = new GradientButton("Login as Admin",
                new Color(220, 235, 255), new Color(200, 225, 255));

        // style
        demoCustomer.setPreferredSize(new Dimension(260, 48));
        demoStaff.setPreferredSize(new Dimension(260, 48));
        demoAdmin.setPreferredSize(new Dimension(260, 48));
        demoCustomer.setFocusable(false);
        demoStaff.setFocusable(false);
        demoAdmin.setFocusable(false);
        demoCustomer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        demoStaff.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        demoAdmin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        demoCustomer.setAlignmentX(Component.LEFT_ALIGNMENT);
        demoStaff.setAlignmentX(Component.LEFT_ALIGNMENT);
        demoAdmin.setAlignmentX(Component.LEFT_ALIGNMENT);

        // actions: demo role
        demoCustomer.addActionListener(e -> doDemoLogin("customer"));
        demoStaff.addActionListener(e -> doDemoLogin("staff"));
        demoAdmin.addActionListener(e -> doDemoLogin("admin"));

        JPanel demos = new JPanel();
        demos.setOpaque(false);
        demos.setLayout(new BoxLayout(demos, BoxLayout.Y_AXIS));
        demos.add(Box.createRigidArea(new Dimension(0, 6)));
        demos.add(wrapComponent(demoCustomer));
        demos.add(Box.createRigidArea(new Dimension(0, 12)));
        demos.add(wrapComponent(demoStaff));
        demos.add(Box.createRigidArea(new Dimension(0, 12)));
        demos.add(wrapComponent(demoAdmin));
        left.add(demos);

        left.add(Box.createVerticalGlue());
        return left;
    }

    // helper to center component inside panel to keep consistent width
    private JPanel wrapComponent(JComponent comp) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(comp, BorderLayout.CENTER);
        Dimension pref = comp.getPreferredSize();
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, pref.height));
        return p;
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
        c.insets = new Insets(20, 20, 20, 20);

    GradientButton signIn = new GradientButton("Sign In", new Color(255, 90, 188), new Color(133, 36, 255));
    signIn.setPreferredSize(new Dimension(450, 48));
    signIn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
    signIn.addActionListener(e -> {
    // 1) Read email + password from fields
    String email = loginEmail.getText().trim();
    String password = new String(loginPassword.getPassword());

    try {
        // 2) Ask AuthService to log in the customer (this sets Session internally)
        authService.loginCustomer(email, password);

        // 3) On success, open CustomerScreen and close LoginUI
        SwingUtilities.invokeLater(() -> {
            CustomerScreen cs = new CustomerScreen();
            cs.setVisible(true);
        });
        SwingUtilities.invokeLater(this::dispose);

    } catch (IllegalArgumentException ex) {
        // validation / invalid credentials
        JOptionPane.showMessageDialog(this,
                ex.getMessage(),
                "Login failed",
                JOptionPane.ERROR_MESSAGE);
    } catch (RuntimeException ex) {
        // DB or unexpected issue
        JOptionPane.showMessageDialog(this,
                "Unexpected error: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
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

        // Full Name
        RoundedTextField name = new RoundedTextField();
        name.setPlaceholder("Enter your full name");
        addLabeled(p, "Full Name", name, c);

        // Email
        c.gridy++;
        RoundedTextField email = new RoundedTextField();
        email.setPlaceholder("Enter your email");
        addLabeled(p, "Email", email, c);

        // Phone
        c.gridy++;
        RoundedTextField phone = new RoundedTextField();
        phone.setPlaceholder("Enter your phone number");
        addLabeled(p, "Phone Number", phone, c);

        // Password
        c.gridy++;
        RoundedPasswordField pass = new RoundedPasswordField();
        pass.setPlaceholder("Create a password");
        addLabeled(p, "Password", pass, c);

        // Register As label
        c.gridy++;
        c.insets = new Insets(10, 20, 4, 20);
        JLabel roleLabel = new JLabel("Register As");
        roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        roleLabel.setForeground(new Color(50, 50, 60));
        JPanel labelWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        labelWrap.setOpaque(false);
        labelWrap.add(roleLabel);
        p.add(labelWrap, c);

        // Role buttons
        c.gridy++;
        c.insets = new Insets(6, 20, 4, 20);
        JPanel rolePanel = new JPanel(new GridLayout(1, 3, 12, 0));
        rolePanel.setOpaque(false);

        GradientToggleButton rbCustomer = new GradientToggleButton("Customer", new Color(255, 182, 193), new Color(255, 105, 180));
        GradientToggleButton rbStaff = new GradientToggleButton("Staff", new Color(186, 85, 211), new Color(138, 43, 226));
        GradientToggleButton rbAdmin = new GradientToggleButton("Admin", new Color(135, 206, 250), new Color(70, 130, 180));
        rbCustomer.setPreferredSize(new Dimension(140, 44));
        rbStaff.setPreferredSize(new Dimension(140, 44));
        rbAdmin.setPreferredSize(new Dimension(140, 44));

        ButtonGroup roleGroup = new ButtonGroup();
        roleGroup.add(rbCustomer);
        roleGroup.add(rbStaff);
        roleGroup.add(rbAdmin);
        rbCustomer.setSelected(true);

        rolePanel.add(rbCustomer);
        rolePanel.add(rbStaff);
        rolePanel.add(rbAdmin);

        JPanel roleWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        roleWrap.setOpaque(false);
        roleWrap.add(rolePanel);
        p.add(roleWrap, c);

        // Create Account button
        c.gridy++;
        c.insets = new Insets(16, 20, 20, 20);
        GradientButton create = new GradientButton("Create Account", new Color(255, 90, 188), new Color(133, 36, 255));
        create.setPreferredSize(new Dimension(450, 48));
        create.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        create.addActionListener(e -> JOptionPane.showMessageDialog(this, "Account created (demo)"));
        JPanel createWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        createWrap.setOpaque(false);
        createWrap.add(create);
        p.add(createWrap, c);

        return p;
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

    // Demo login: sets a valid customer session for "customer" role
    private void doDemoLogin(String role) {
        if (tabLogin != null) {
            tabLogin.setSelected(true);
        }

        // show login card only
        if (rightCardLayout != null && rightCardPanel != null) {
            rightCardLayout.show(rightCardPanel, "login");
        }
        
        if ("customer".equals(role)) {
            try {
                // Let AuthService handle demo customer (sets Session)
                authService.loginDemoCustomer();
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(this,
                        "Demo login failed: " + ex.getMessage(),
                        "Demo login failed",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            SwingUtilities.invokeLater(() -> {
                CustomerScreen cs = new CustomerScreen();
                cs.setVisible(true);
            });
            SwingUtilities.invokeLater(this::dispose);
            return;
        }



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

    private static class GradientToggleButton extends JToggleButton {
        private final Color start, end;

        GradientToggleButton(String text, Color start, Color end) {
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

            float factor = (getModel().isPressed() ? 0.92f : (getModel().isRollover() || isSelected() ? 0.98f : 1f));
            Color s = darken(start, factor);
            Color e = darken(end, factor);
            GradientPaint gp = new GradientPaint(0f, 0f, s, (float) w, (float) h, e);
            g2.setPaint(gp);
            g2.fillRoundRect(0, 0, w, h, 18, 18);

            if (isSelected()) {
                g2.setStroke(new BasicStroke(3f));
                g2.setColor(new Color(255, 255, 255, 150));
                g2.drawRoundRect(1, 1, w - 3, h - 3, 18, 18);
            }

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

}
