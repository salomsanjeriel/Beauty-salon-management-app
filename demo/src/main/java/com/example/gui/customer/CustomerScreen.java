package com.example.gui.customer;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import javax.imageio.ImageIO;

// DAO + model + service imports
import com.example.dao.ServiceDao;
import com.example.gui.LoginUI;
import com.example.dao.EmployeeDao;
import com.example.dao.AppointmentDao;
import com.example.model.Service;
import com.example.model.Employee;
import com.example.model.Appointment;
import com.example.auth.Session;
import com.example.service.AppointmentService;


public class CustomerScreen extends JFrame {
    // ---- Router (CardLayout) ----
    private CardLayout router;
    private JPanel routePanel;

    // page keys
    private static final String PAGE_BOOK = "book";
    private static final String PAGE_APPTS = "appts";
    private static final String PAGE_FEEDBACK = "feedback";


    // date state (used by booking page)
    private Date selectedDate = null;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

    // DAOs + service
    private final ServiceDao serviceDao = new ServiceDao();
    private final EmployeeDao employeeDao = new EmployeeDao();
    private final AppointmentDao appointmentDao = new AppointmentDao();

    // used for booking logic (validation + slot check + insert)
    private final AppointmentService appointmentService = new AppointmentService();
    // used for feedback
    private final com.example.service.CustomerService customerService = new com.example.service.CustomerService();

    // selection state for booking flow
    private Service selectedService = null;
    private Employee selectedEmployee = null;
    private String selectedTime = null;
    private JComboBox<String> staffBox; // keep for access
    private java.util.List<Employee> currentStaffList = java.util.Collections.emptyList();

    public CustomerScreen() {
        super("Luxe Beauty – Customer Portal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(getExtendedState() | JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(1100, 700));
        setLocationRelativeTo(null);

        JPanel shell = new JPanel(new BorderLayout());
        shell.setBackground(new Color(250, 247, 253));

        JComponent nav = makeNavBar();
        shell.add(nav, BorderLayout.NORTH);

        router = new CardLayout();
        routePanel = new JPanel(router);
        routePanel.setBackground(new Color(250, 247, 253));

        // initial cards
        routePanel.add(wrapScrollable(buildBookPage()), PAGE_BOOK);
        routePanel.add(wrapScrollable(buildAppointmentsPage()), PAGE_APPTS);
        routePanel.add(wrapScrollable(buildFeedbackPage()), PAGE_FEEDBACK);

        shell.add(routePanel, BorderLayout.CENTER);
        setContentPane(shell);
        debugResources();

        go(PAGE_BOOK);
    }

    
    private Integer getActiveCustomerIdOrNull() {
        return Session.getCustomerId();
    }

    // Centralized navigation that can rebuild pages just-in-time
    private void go(String page) {
        if (PAGE_APPTS.equals(page)) {
            // Rebuild appointments page so it reflects latest DB state
            routePanel.add(wrapScrollable(buildAppointmentsPage()), PAGE_APPTS);
        }
        router.show(routePanel, page);
    }

    // -------------------- UI WRAPPERS --------------------
    private JComponent wrapScrollable(JComponent pageContent) {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(new Color(250, 247, 253));
        content.add(centered(pageContent));

        JScrollPane scroller = new JScrollPane(content);
        scroller.getVerticalScrollBar().setUnitIncrement(20);
        scroller.setBorder(null);
        return scroller;
    }

    private JComponent centered(JComponent c) {
        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setBackground(new Color(250, 247, 253));
        JPanel inner = maxWidthPanel(1000);
        inner.add(c);
        wrap.add(inner);
        return wrap;
    }

    private JPanel maxWidthPanel(int maxWidth) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(maxWidth, Integer.MAX_VALUE));
        return p;
    }

    // -------------------- NAV BAR --------------------
    private JComponent makeNavBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBorder(new EmptyBorder(12, 18, 12, 18));
        bar.setBackground(Color.WHITE);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);
        JLabel logo = circleIcon(28, new Color(233, 30, 99));
        JLabel title = new JLabel("Luxe Beauty");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        left.add(logo); left.add(title);

        JPanel center = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        center.setOpaque(false);
        JButton bBook = navButton("Book", () -> go(PAGE_BOOK));
        JButton bAppt = navButton("My Appointments", () -> go(PAGE_APPTS));
        JButton bFeed = navButton("Feedback", () -> go(PAGE_FEEDBACK));
        center.add(bBook); center.add(bAppt); center.add(bFeed);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        right.add(chip("customer", new Color(248, 242, 255), new Color(126, 87, 194)));
        JButton logout = new JButton("Logout");
        styleButtonTonal(logout);
        logout.addActionListener(e -> {
            SwingUtilities.invokeLater(() -> new LoginUI().setVisible(true));
            SwingUtilities.invokeLater(this::dispose);
        });
        right.add(logout);

        bar.add(left, BorderLayout.WEST);
        bar.add(center, BorderLayout.CENTER);
        bar.add(right, BorderLayout.EAST);
        bar.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 1, 0, new Color(235, 235, 238)), bar.getBorder()));
        return bar;
    }

    private JButton navButton(String text, Runnable action) {
        JButton b = new JButton(text);
        styleButtonTonal(b);
        b.addActionListener(e -> action.run());
        return b;
    }

    // -------------------- BOOK PAGE --------------------
    private JComponent buildBookPage() {
        JPanel col = new JPanel();
        col.setOpaque(false);
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));

        RoundedPanel outer = new RoundedPanel(20);
        outer.setOpaque(false);
        outer.setBorder(new EmptyBorder(16, 24, 24, 24));
        outer.setLayout(new BoxLayout(outer, BoxLayout.Y_AXIS));
        outer.add(sectionTitle("Book Your Appointment"));
        outer.add(new JLabel("Select a service and choose your preferred time slot"));
        outer.add(Box.createVerticalStrut(12));

        JPanel grid = new JPanel(new GridLayout(0, 2, 16, 16));
        grid.setOpaque(false);
        for (Service s : serviceDao.findAll()) {
            grid.add(serviceCardDB(s));
        }
        outer.add(grid);
        outer.add(Box.createVerticalStrut(18));

        outer.add(labeledCombo("Select Staff Member *",
                new String[]{"Choose your preferred specialist"}));
        outer.add(Box.createVerticalStrut(8));
        outer.add(labeledDateField("Select Date *"));
        outer.add(Box.createVerticalStrut(8));
        outer.add(timeSlots());
        outer.add(Box.createVerticalStrut(12));

        // outer.add(new JLabel("Additional Notes (Optional)"));
        // JTextArea notes = new JTextArea(3, 30);
        // notes.setLineWrap(true);
        // notes.setWrapStyleWord(true);
        // notes.setBorder(new CompoundBorder(new LineBorder(new Color(230, 230, 235), 1, true),
        //         new EmptyBorder(10, 10, 10, 10)));
        // outer.add(notes);
        // outer.add(Box.createVerticalStrut(16));

        JButton confirm = gradientButton("Confirm Booking");
        confirm.addActionListener(e -> {
            // Basic GUI-level checks (null selections)
            if (selectedService == null) {
                JOptionPane.showMessageDialog(this, "Select a service.", "Missing info", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (selectedEmployee == null) {
                JOptionPane.showMessageDialog(this, "Select a staff member.", "Missing info", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (selectedDate == null) {
                JOptionPane.showMessageDialog(this, "Pick a date.", "Missing info", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (selectedTime == null) {
                JOptionPane.showMessageDialog(this, "Pick a time.", "Missing info", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Integer customerId = getActiveCustomerIdOrNull();
            if (customerId == null) {
                JOptionPane.showMessageDialog(this,
                        "No customer available. Insert a customer OR set Session.setCustomerId(...) at login.",
                        "Missing customer", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Convert time string "09:00 AM" → LocalTime
            String timeStr = selectedTime.trim();
            java.time.format.DateTimeFormatter tf =
                    java.time.format.DateTimeFormatter.ofPattern("hh:mm a", java.util.Locale.ENGLISH);
            java.time.LocalTime lt;
            try {
                lt = java.time.LocalTime.parse(timeStr, tf);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Unable to parse time: " + timeStr, "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Convert Date → LocalDate using your dateFormat ("yyyy-MM-dd")
            java.time.LocalDate ld = java.time.LocalDate.parse(dateFormat.format(selectedDate));

            try {
                // Build Appointment model (new style)
                Appointment ap = new Appointment(
                        customerId,
                        selectedEmployee.getId(),   
                        selectedService.getId(),   
                        ld,
                        lt
                );

                // Use service (handles validation + slot check + DAO insert)
                int appId = appointmentService.create(ap);

                JOptionPane.showMessageDialog(this,
                        "Booking Confirmed!\n#" + appId + "\n" +
                                selectedService.getName() + " with " + selectedEmployee.getFullName() + "\n" +
                                ld + " " + timeStr,
                        "Success", JOptionPane.INFORMATION_MESSAGE);

                // Immediately show refreshed appointments
                go(PAGE_APPTS);

            } catch (IllegalArgumentException badInput) {
                JOptionPane.showMessageDialog(this, badInput.getMessage(),
                        "Invalid data", JOptionPane.WARNING_MESSAGE);

            } catch (IllegalStateException slotTaken) {
                JOptionPane.showMessageDialog(this, slotTaken.getMessage(),
                        "Slot not available", JOptionPane.ERROR_MESSAGE);

            } catch (RuntimeException ex2) {
                JOptionPane.showMessageDialog(this,
                        "Error creating appointment:\n" + ex2.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        outer.add(confirm);

        col.add(outer);
        return col;
    }

    private JPanel serviceCardDB(Service svc) {
        RoundedPanel card = new RoundedPanel(16);
        card.setLayout(new BorderLayout(10, 10));
        card.setOpaque(false);
        card.setBorder(new CompoundBorder(new LineBorder(new Color(238, 233, 246), 1, true),
                new EmptyBorder(10, 10, 10, 10)));

        String file = (svc.getImagePath() != null && !svc.getImagePath().isBlank())
                ? svc.getImagePath()
                : "placeholder.png";

        JLabel img = new JLabel(loadResourceImage("images/" + file, 460, 220));
        card.add(img, BorderLayout.NORTH);
        
        JPanel info = new JPanel(new BorderLayout());
        info.setOpaque(false);

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(svc.getName());
        t.setFont(t.getFont().deriveFont(Font.BOLD, 16f));
        JLabel d = new JLabel(svc.getDescription());
        d.setForeground(new Color(90, 90, 95));
        JLabel dur = new JLabel("Duration: " + svc.getDuration() + " min");
        dur.setForeground(new Color(90, 90, 95));
        left.add(t); left.add(Box.createVerticalStrut(2)); left.add(d);
        left.add(Box.createVerticalStrut(4)); left.add(dur);

        JLabel pr = new JLabel(String.format("Rs%.2f", svc.getPrice()));
        pr.setFont(pr.getFont().deriveFont(Font.BOLD, 15f));
        pr.setForeground(new Color(197, 17, 98));

        info.add(left, BorderLayout.CENTER);
        info.add(pr, BorderLayout.EAST);
        card.add(info, BorderLayout.CENTER);

        card.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                highlight(card);
                selectedService = svc;
                //System.out.println("Selected service ID = " + selectedService.getId());

                reloadStaffForSelectedService();
            }
        });
        return card;
    }

    private void reloadStaffForSelectedService() {
        if (staffBox == null) return;
        staffBox.removeAllItems();
        staffBox.addItem("Choose your preferred specialist");
        currentStaffList = java.util.Collections.emptyList();
        if (selectedService == null) return;

        currentStaffList = employeeDao.findByService(selectedService.getId());
        for (Employee emp : currentStaffList) {
            staffBox.addItem(emp.getFullName());
        }
    }

    // -------------------- APPOINTMENTS --------------------
    private JComponent buildAppointmentsPage() {
        RoundedPanel card = new RoundedPanel(20);
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(16, 24, 24, 24));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.add(sectionTitle("My Appointments"));

        Integer cusId = getActiveCustomerIdOrNull();
        if (cusId == null) {
            card.add(new JLabel("No active customer found. Please log in."));
            return card;
        }

        java.util.List<AppointmentDao.ApptView> appts =
                appointmentDao.findByCustomer(cusId);

        if (appts.isEmpty()) {
            card.add(new JLabel("You have no upcoming appointments."));
            return card;
        }

        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));

        for (var a : appts) {
        list.add(appointmentRow(a));   // pass whole object now
        list.add(Box.createVerticalStrut(10));
}


        card.add(list);
        return card;
    }

    private JComponent appointmentRow(AppointmentDao.ApptView a) {
        RoundedPanel row = new RoundedPanel(14);
        row.setOpaque(false);
        row.setBorder(new CompoundBorder(
                new LineBorder(new Color(238, 233, 246), 1, true),
                new EmptyBorder(12, 12, 12, 12)
        ));
        row.setLayout(new BorderLayout(10, 0));

        // ---- LEFT: date, time, service, staff, status ----
        JLabel top = new JLabel(a.date + "  •  " + a.time);
        top.setFont(top.getFont().deriveFont(Font.BOLD, 14f));

        String staffText = (a.staff == null || a.staff.isBlank())
                ? "Unknown staff"
                : a.staff;

        String statusText = (a.status == null) ? "" : ("  [" + a.status + "]");
        JLabel bottom = new JLabel(a.service + "  —  " + staffText + statusText);
        bottom.setForeground(new Color(90, 90, 95));

        JPanel center = new JPanel(new GridLayout(2, 1));
        center.setOpaque(false);
        center.add(top);
        center.add(bottom);

        row.add(center, BorderLayout.CENTER);

        // ---- RIGHT: price + cancel / pending label ----
        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));

        JLabel priceLbl = new JLabel(a.price != null ? "Rs." + a.price : "");
        priceLbl.setForeground(new Color(197, 17, 98));
        priceLbl.setFont(priceLbl.getFont().deriveFont(Font.BOLD));

        right.add(priceLbl);
        right.add(Box.createVerticalStrut(6));

        // Button or label depending on status
        if ("BOOKED".equalsIgnoreCase(a.status)) {
            JButton cancelBtn = new JButton("Request Cancel");
            styleButtonTonal(cancelBtn);
            cancelBtn.addActionListener(e -> {
                int choice = JOptionPane.showConfirmDialog(
                        this,
                        "Request cancellation for this appointment?\n"
                                + a.service + " with " + staffText + "\n"
                                + a.date + " " + a.time,
                        "Confirm",
                        JOptionPane.YES_NO_OPTION
                );
                if (choice == JOptionPane.YES_OPTION) {
                    try {
                        appointmentService.requestCancellation(a.appId);
                        JOptionPane.showMessageDialog(this,
                                "Cancellation request sent.",
                                "Request sent",
                                JOptionPane.INFORMATION_MESSAGE);
                        go(PAGE_APPTS); // reload appointments page
                    } catch (RuntimeException ex) {
                        JOptionPane.showMessageDialog(this,
                                "Error requesting cancellation:\n" + ex.getMessage(),
                                "Error",
                                JOptionPane.ERROR_MESSAGE);
                    }
                }
            });
            right.add(cancelBtn);

        } else if ("PENDING_CANCEL".equalsIgnoreCase(a.status)) {
            JLabel pending = new JLabel("Cancellation pending");
            pending.setForeground(new Color(255, 140, 0)); // orange-ish
            pending.setFont(pending.getFont().deriveFont(Font.ITALIC, 12f));
            right.add(pending);
        }

        row.add(right, BorderLayout.EAST);
        return row;
    }


    // -------------------- FEEDBACK --------------------
    private JComponent buildFeedbackPage() {
        RoundedPanel card = new RoundedPanel(20);
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(16, 24, 24, 24));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.add(sectionTitle("Feedback"));

        JLabel l1 = new JLabel("Tell us about your experience:");
        JTextArea ta = new JTextArea(5, 40);
        ta.setLineWrap(true); ta.setWrapStyleWord(true);
        ta.setBorder(new CompoundBorder(new LineBorder(new Color(230, 230, 235), 1, true),
                new EmptyBorder(10, 10, 10, 10)));

        JButton submit = gradientButton("Submit Feedback");
        submit.addActionListener(e -> {
            Integer cid = getActiveCustomerIdOrNull();
            if (cid == null) {
                JOptionPane.showMessageDialog(this, "You must be logged in to submit feedback.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String txt = ta.getText().trim();
            if (txt.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter some feedback.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                customerService.submitFeedback(cid, txt);
                JOptionPane.showMessageDialog(this, "Thank you! Your feedback has been submitted.", "Success", JOptionPane.INFORMATION_MESSAGE);
                ta.setText(""); // clear
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        card.add(l1);
        card.add(Box.createVerticalStrut(6));
        card.add(ta);
        card.add(Box.createVerticalStrut(12));
        card.add(submit);
        return card;
    }

    // -------------------- SMALL HELPERS --------------------
    private JComponent timeSlots() {
        JPanel wrap = new JPanel();
        wrap.setOpaque(false);
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.Y_AXIS));
        JLabel lab = new JLabel("Select Time *");
        wrap.add(lab);

        JPanel grid = new JPanel(new GridLayout(2, 4, 12, 10));
        grid.setOpaque(false);
        String[] times = {"09:00 AM", "10:00 AM", "11:00 AM", "12:00 PM",
                          "02:00 PM", "03:00 PM", "04:00 PM", "05:00 PM"};
        ButtonGroup group = new ButtonGroup();
        for (String t : times) {
            JToggleButton b = new JToggleButton(t);
            styleTimeButton(b);
            b.addActionListener(ev -> { if (b.isSelected()) selectedTime = t; });
            group.add(b);
            grid.add(b);
        }
        wrap.add(grid);
        return wrap;
    }

    private JLabel circleIcon(int size, Color color) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(color);
        g.fillOval(0, 0, size, size);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(3f));
        g.drawOval(1, 1, size - 3, size - 3);
        g.dispose();
        return new JLabel(new ImageIcon(img));
    }

    private JLabel sectionTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 18f));
        l.setBorder(new EmptyBorder(0, 0, 6, 0));
        return l;
    }

    private void styleButtonTonal(AbstractButton b) {
        b.setFocusPainted(false);
        b.setBackground(new Color(246, 246, 250));
        b.setBorder(new CompoundBorder(new LineBorder(new Color(230, 230, 235), 1, true),
                new EmptyBorder(6, 14, 6, 14)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void styleTimeButton(JToggleButton b) {
        styleButtonTonal(b);
        b.addItemListener(e -> {
            if (b.isSelected()) {
                b.setBackground(new Color(6, 182, 134));
                b.setForeground(Color.WHITE);
            } else {
                b.setBackground(new Color(246, 246, 250));
                b.setForeground(Color.BLACK);
            }
        });
    }

    private JButton gradientButton(String text) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                int w = getWidth(), h = getHeight();
                GradientPaint gp = new GradientPaint(0, 0, new Color(244, 67, 54),
                        w, h, new Color(123, 31, 162));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, w, h, 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setForeground(Color.WHITE);
        b.setFont(b.getFont().deriveFont(Font.BOLD, 15f));
        b.setContentAreaFilled(false);
        b.setBorder(new EmptyBorder(14, 14, 14, 14));
        b.setFocusPainted(false);
        return b;
    }


    private JComponent chip(String text, Color bg, Color fg) {
        JLabel label = new JLabel(text);
        label.setOpaque(true);
        label.setBackground(bg);
        label.setForeground(fg);
        label.setFont(label.getFont().deriveFont(Font.PLAIN, 14f));
        label.setBorder(new CompoundBorder(new LineBorder(new Color(230, 230, 235), 1, true),
                new EmptyBorder(4, 10, 4, 10)));
        return label;
    }

    // rounded panel
    static class RoundedPanel extends JPanel {
        private final int radius;
        RoundedPanel(int r) { this.radius = r; setOpaque(false); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // staff dropdown with selection wiring
    private JComponent labeledCombo(String label, String[] items) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(new JLabel(label));
        JComboBox<String> box = new JComboBox<>(items);
        box.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        box.setBorder(new CompoundBorder(new LineBorder(new Color(230, 230, 235), 1, true),
                new EmptyBorder(4, 6, 4, 6)));
        p.add(Box.createVerticalStrut(6));
        p.add(box);

        if ("Select Staff Member *".equals(label)) {
            staffBox = box;
            box.addActionListener(e -> {
                int idx = box.getSelectedIndex();
                if (idx <= 0) { selectedEmployee = null; }
                else { selectedEmployee = currentStaffList.get(idx - 1); }
            });
        }
        return p;
    }

    // date picker field that opens a small dialog
    private JComponent labeledDateField(String label) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(new JLabel(label));

        JPanel field = new JPanel(new BorderLayout(8, 0));
        field.setBorder(new CompoundBorder(new LineBorder(new Color(230, 230, 235), 1, true),
                new EmptyBorder(6, 8, 6, 8)));
        field.setBackground(Color.WHITE);

        JButton dateBtn = new JButton("Pick a date");
        dateBtn.setFocusPainted(false);
        dateBtn.setContentAreaFilled(false);
        dateBtn.setBorder(null);
        dateBtn.setHorizontalAlignment(SwingConstants.LEFT);
        dateBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        if (selectedDate != null) {
            dateBtn.setText(dateFormat.format(selectedDate));
        }

        dateBtn.addActionListener(e -> {
            Date picked = openDatePickerDialog(selectedDate);
            if (picked != null) {
                selectedDate = picked;
                dateBtn.setText(dateFormat.format(selectedDate));
            }
        });

        field.add(dateBtn, BorderLayout.WEST);
        p.add(Box.createVerticalStrut(6));
        p.add(field);
        return p;
    }

    // simple date dialog
    private Date openDatePickerDialog(Date initial) {
        final JDialog dlg = new JDialog(this, "Select Date", true);
        dlg.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        Date init = initial != null ? initial : new Date();
        SpinnerDateModel model = new SpinnerDateModel(init, null, null, Calendar.DAY_OF_MONTH);
        JSpinner spinner = new JSpinner(model);
        JSpinner.DateEditor editor = new JSpinner.DateEditor(spinner, "yyyy-MM-dd");
        spinner.setEditor(editor);
        spinner.setPreferredSize(new Dimension(140, 28));

        JButton ok = new JButton("OK");
        JButton cancel = new JButton("Cancel");

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btns.add(cancel); btns.add(ok);

        JPanel body = new JPanel(new BorderLayout(10, 10));
        body.setBorder(new EmptyBorder(12, 12, 12, 12));
        body.add(new JLabel("Choose a date:"), BorderLayout.NORTH);
        body.add(spinner, BorderLayout.CENTER);
        body.add(btns, BorderLayout.SOUTH);

        ok.addActionListener(a -> dlg.dispose());
        cancel.addActionListener(a -> {
            dlg.getRootPane().putClientProperty("cancelled", Boolean.TRUE);
            dlg.dispose();
        });

        dlg.getContentPane().add(body);
        dlg.pack();
        dlg.setResizable(false);
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);

        Boolean cancelled = (Boolean) dlg.getRootPane().getClientProperty("cancelled");
        if (Boolean.TRUE.equals(cancelled)) return null;
        return model.getDate();
    }

    // Visually highlight the selected service card
    private void highlight(JPanel selectedCard) {
        Container parent = selectedCard.getParent();
        for (Component c : parent.getComponents()) {
            if (c instanceof JPanel panel) {
                panel.setBorder(new CompoundBorder(
                        new LineBorder(new Color(238, 233, 246), 1, true),
                        new EmptyBorder(10, 10, 10, 10)
                ));
            }
        }
        selectedCard.setBorder(new CompoundBorder(
                new LineBorder(new Color(197, 17, 98), 2, true),
                new EmptyBorder(10, 10, 10, 10)
        ));
    }

    private ImageIcon loadResourceImage(String resourcePath, int maxW, int maxH) {
        try {
            var stream = getClass().getClassLoader().getResourceAsStream(resourcePath);
            if (stream == null) throw new Exception("Not found: " + resourcePath);

            BufferedImage src = ImageIO.read(stream);

            double scale = Math.min(
                    maxW / (double) src.getWidth(),
                    maxH / (double) src.getHeight()
            );
            int w = (int) (src.getWidth() * scale);
            int h = (int) (src.getHeight() * scale);

            Image img = src.getScaledInstance(w, h, Image.SCALE_SMOOTH);
            return new ImageIcon(img);

        } catch (Exception ex) {
            return new ImageIcon(); // fallback empty icon
        }
    }


    private void debugResources() {
    try {
        var root = getClass().getClassLoader().getResource("");
        System.out.println("=== CLASSLOADER ROOT ===");
        System.out.println(root);

        System.out.println("\n=== LISTING /images/ ===");
        var imagesUrl = getClass().getClassLoader().getResource("images/");
        System.out.println("images URL = " + imagesUrl);

    } catch (Exception e) {
        e.printStackTrace();
    }
}




    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CustomerScreen().setVisible(true));
        
    }
}
