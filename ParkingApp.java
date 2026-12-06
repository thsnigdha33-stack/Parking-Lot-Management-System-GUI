import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * Swing GUI for the Parking Lot Management System.
 * Re-uses the same backend classes (User, Ticket, ParkingLot, FileManager, Validator ...).
 * Run this class instead of Main.
 */
public class ParkingApp extends JFrame {

    // ---------- theme ----------
    static final Color NAVY  = new Color(0x1E293B);
    static final Color BLUE  = new Color(0x2563EB);
    static final Color GREEN = new Color(0x16A34A);
    static final Color RED   = new Color(0xDC2626);
    static final Color SLATE = new Color(0x64748B);
    static final Color BG    = new Color(0xF1F5F9);
    static final Font  BASE  = new Font("SansSerif", Font.PLAIN, 14);
    static final Font  BOLD  = new Font("SansSerif", Font.BOLD, 14);
    static final Font  TITLE = new Font("SansSerif", Font.BOLD, 24);
    static final Font  MONO  = new Font("Monospaced", Font.PLAIN, 14);

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy hh:mm a");
    private static final String[] QUESTIONS = {
        "What is your pet's name?",
        "What is your favorite color?",
        "What city were you born in?",
        "What is your mother's maiden name?",
        "What is your favorite food?"
    };

    // ---------- data ----------
    private final List<User> users = FileManager.loadUsers();
    private final ParkingLot lot = new ParkingLot(20);

    // ---------- screens ----------
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private LoginPanel loginPanel;
    private Dashboard dashboard;

    public ParkingApp() {
        super("Parking Lot Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1120, 700);
        setMinimumSize(new Dimension(980, 620));
        setLocationRelativeTo(null);

        loginPanel = new LoginPanel();
        root.add(loginPanel, "login");
        setContentPane(root);
        showLogin();
    }

    private void showLogin() {
        loginPanel.reset();
        cards.show(root, "login");
        getRootPane().setDefaultButton(loginPanel.loginBtn);
    }

    private void showDashboard(User u) {
        if (dashboard != null) root.remove(dashboard);
        dashboard = new Dashboard(u);
        root.add(dashboard, "dash");
        cards.show(root, "dash");
        getRootPane().setDefaultButton(null);
    }

    private User findUser(String id) {
        String key = Validator.normalize(id);
        for (User u : users) if (u.getIdentifier().equalsIgnoreCase(key)) return u;
        return null;
    }

    private static String format(long millis) {
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(millis), ZoneId.systemDefault()).format(FMT);
    }

    // =====================================================================
    //  UI helpers
    // =====================================================================
    static class FlatButton extends JButton {
        private final Color base;
        FlatButton(String text, Color base) {
            super(text);
            this.base = base;
            setFont(BOLD);
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 20, 10, 20));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color c = base;
            if (!isEnabled()) c = new Color(0xA0AEC0);
            else if (getModel().isPressed()) c = base.darker();
            else if (getModel().isRollover()) c = base.brighter();
            g2.setColor(c);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(BASE);
        return l;
    }

    static JLabel heading(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, 18));
        l.setForeground(NAVY);
        return l;
    }

    static JTextField field() {
        JTextField f = new JTextField(20);
        styleField(f);
        return f;
    }

    static JPasswordField passField() {
        JPasswordField f = new JPasswordField(20);
        styleField(f);
        return f;
    }

    static void styleField(JTextField f) {
        f.setFont(BASE);
        f.setBorder(new CompoundBorder(new LineBorder(new Color(0xCBD5E1), 1, true), new EmptyBorder(7, 10, 7, 10)));
    }

    static JLabel messageLabel() {
        JLabel l = new JLabel(" ");
        l.setFont(BASE);
        l.setForeground(RED);
        return l;
    }

    static void error(JLabel l, String msg)   { l.setForeground(RED);   l.setText("<html>" + msg + "</html>"); }
    static void success(JLabel l, String msg) { l.setForeground(GREEN); l.setText("<html>" + msg + "</html>"); }

    static void addRow(JPanel p, int row, String text, JComponent comp) {
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0; gc.gridy = row; gc.anchor = GridBagConstraints.WEST;
        gc.insets = new Insets(6, 0, 2, 12);
        p.add(label(text), gc);
        gc = new GridBagConstraints();
        gc.gridx = 1; gc.gridy = row; gc.fill = GridBagConstraints.HORIZONTAL; gc.weightx = 1;
        gc.insets = new Insets(6, 0, 2, 0);
        p.add(comp, gc);
    }

    static JPanel card(LayoutManager lm) {
        JPanel p = new JPanel(lm);
        p.setBackground(Color.WHITE);
        p.setBorder(new CompoundBorder(new LineBorder(new Color(0xE2E8F0), 1, true), new EmptyBorder(20, 24, 20, 24)));
        return p;
    }

    static JTable makeTable(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setFont(BASE);
        t.setRowHeight(30);
        t.setShowVerticalLines(false);
        t.setGridColor(new Color(0xE2E8F0));
        t.setSelectionBackground(new Color(0xDBEAFE));
        t.setSelectionForeground(Color.BLACK);
        t.setFillsViewportHeight(true);
        JTableHeader h = t.getTableHeader();
        h.setFont(BOLD);
        h.setBackground(NAVY);
        h.setForeground(Color.WHITE);
        h.setReorderingAllowed(false);
        ((DefaultTableCellRenderer) h.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.LEFT);
        return t;
    }

    static DefaultTableModel readOnlyModel(String... cols) {
        return new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    static void showText(Component parent, String title, String text) {
        JTextArea ta = new JTextArea(text);
        ta.setFont(MONO);
        ta.setEditable(false);
        ta.setBorder(new EmptyBorder(10, 14, 10, 14));
        JOptionPane.showMessageDialog(parent, ta, title, JOptionPane.PLAIN_MESSAGE);
    }

    // =====================================================================
    //  LOGIN SCREEN
    // =====================================================================
    class LoginPanel extends JPanel {
        final JTextField idField = field();
        final JPasswordField passField = passField();
        final JLabel msg = messageLabel();
        final FlatButton loginBtn = new FlatButton("Login", BLUE);
        int attempts = 0;

        LoginPanel() {
            setLayout(new GridBagLayout());
            setBackground(BG);

            JPanel box = card(new GridBagLayout());
            box.setPreferredSize(new Dimension(430, 460));

            GridBagConstraints gc = new GridBagConstraints();
            gc.gridx = 0; gc.fill = GridBagConstraints.HORIZONTAL; gc.weightx = 1;

            JLabel logo = new JLabel("P", SwingConstants.CENTER) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(BLUE);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            logo.setFont(new Font("SansSerif", Font.BOLD, 34));
            logo.setForeground(Color.WHITE);
            logo.setPreferredSize(new Dimension(60, 60));
            JPanel logoWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
            logoWrap.setOpaque(false);
            logoWrap.add(logo);
            gc.gridy = 0; gc.insets = new Insets(0, 0, 10, 0);
            box.add(logoWrap, gc);

            JLabel title = new JLabel("Parking Lot System", SwingConstants.CENTER);
            title.setFont(TITLE);
            title.setForeground(NAVY);
            gc.gridy = 1; gc.insets = new Insets(0, 0, 2, 0);
            box.add(title, gc);

            JLabel sub = new JLabel("Sign in to continue", SwingConstants.CENTER);
            sub.setForeground(SLATE);
            sub.setFont(BASE);
            gc.gridy = 2; gc.insets = new Insets(0, 0, 18, 0);
            box.add(sub, gc);

            gc.gridy = 3; gc.insets = new Insets(0, 0, 3, 0);
            box.add(label("Email / Phone / Username"), gc);
            gc.gridy = 4; gc.insets = new Insets(0, 0, 10, 0);
            box.add(idField, gc);
            gc.gridy = 5; gc.insets = new Insets(0, 0, 3, 0);
            box.add(label("Password"), gc);
            gc.gridy = 6; gc.insets = new Insets(0, 0, 8, 0);
            box.add(passField, gc);

            msg.setHorizontalAlignment(SwingConstants.CENTER);
            gc.gridy = 7; gc.insets = new Insets(0, 0, 8, 0);
            box.add(msg, gc);

            gc.gridy = 8; gc.insets = new Insets(0, 0, 10, 0);
            box.add(loginBtn, gc);

            JPanel links = new JPanel(new GridLayout(1, 2, 10, 0));
            links.setOpaque(false);
            FlatButton reg = new FlatButton("Register", SLATE);
            FlatButton forgot = new FlatButton("Forgot Password", SLATE);
            links.add(reg);
            links.add(forgot);
            gc.gridy = 9; gc.insets = new Insets(0, 0, 0, 0);
            box.add(links, gc);

            add(box);

            loginBtn.addActionListener(e -> doLogin());
            reg.addActionListener(e -> openRegister());
            forgot.addActionListener(e -> openForgot());
        }

        void reset() {
            idField.setText("");
            passField.setText("");
            msg.setText(" ");
            attempts = 0;
            loginBtn.setEnabled(true);
            idField.requestFocusInWindow();
        }

        void doLogin() {
            String id = idField.getText().trim();
            String pass = new String(passField.getPassword());
            User u = findUser(id);
            if (u != null && u.checkPassword(pass)) {
                showDashboard(u);
                return;
            }
            attempts++;
            passField.setText("");
            if (attempts >= 3) {
                error(msg, "Too many failed attempts. Please wait 10 seconds.");
                loginBtn.setEnabled(false);
                Timer t = new Timer(10_000, e -> {
                    attempts = 0;
                    loginBtn.setEnabled(true);
                    msg.setText(" ");
                });
                t.setRepeats(false);
                t.start();
            } else {
                error(msg, "Wrong credentials. Attempts left: " + (3 - attempts));
            }
        }
    }

    // =====================================================================
    //  REGISTER DIALOG
    // =====================================================================
    private void openRegister() {
        JDialog d = new JDialog(this, "Register", true);
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(new EmptyBorder(20, 24, 16, 24));

        JTextField name = field();
        JTextField id = field();
        JPasswordField pass = passField();
        JPasswordField confirm = passField();
        JComboBox<String> q = new JComboBox<>(QUESTIONS);
        q.setFont(BASE);
        JTextField ans = field();
        JLabel msg = messageLabel();

        addRow(p, 0, "Full name", name);
        addRow(p, 1, "Email / Phone / Username", id);
        addRow(p, 2, "Password", pass);
        addRow(p, 3, "Confirm password", confirm);
        addRow(p, 4, "Security question", q);
        addRow(p, 5, "Your answer", ans);

        JLabel hint = new JLabel("<html><span style='color:#64748B'>Password: upper, lower, number, symbol, min 8 chars.<br>"
                + "Username: 4-16 chars, starts with a letter.</span></html>");
        hint.setFont(new Font("SansSerif", Font.PLAIN, 12));
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0; gc.gridy = 6; gc.gridwidth = 2; gc.anchor = GridBagConstraints.WEST;
        gc.insets = new Insets(10, 0, 0, 0);
        p.add(hint, gc);
        gc = new GridBagConstraints();
        gc.gridx = 0; gc.gridy = 7; gc.gridwidth = 2; gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(8, 0, 8, 0);
        p.add(msg, gc);

        FlatButton ok = new FlatButton("Create Account", GREEN);
        FlatButton cancel = new FlatButton("Cancel", SLATE);
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btns.add(cancel);
        btns.add(ok);
        gc = new GridBagConstraints();
        gc.gridx = 0; gc.gridy = 8; gc.gridwidth = 2; gc.fill = GridBagConstraints.HORIZONTAL;
        p.add(btns, gc);

        cancel.addActionListener(e -> d.dispose());
        ok.addActionListener(e -> {
            String n = name.getText().trim();
            String ident = id.getText().trim();
            String pw = new String(pass.getPassword());
            String answer = ans.getText().trim().toLowerCase();

            if (!Validator.isValidName(n)) { error(msg, "Invalid name (letters/spaces only, 2-30 chars)."); return; }
            if (!Validator.isValidIdentifier(ident)) {
                error(msg, "Invalid! Use a valid email, BD phone number, or username (4-16 chars, starts with a letter).");
                return;
            }
            if (findUser(ident) != null) { error(msg, "This account already exists. Try another."); return; }
            String perr = Validator.checkPassword(pw);
            if (perr != null) { error(msg, perr); return; }
            if (!pw.equals(new String(confirm.getPassword()))) { error(msg, "Passwords do not match."); return; }
            if (answer.isEmpty()) { error(msg, "Security answer cannot be empty."); return; }

            users.add(new User(n, Validator.normalize(ident), Security.hash(pw),
                    QUESTIONS[q.getSelectedIndex()], Security.hash(answer)));
            FileManager.saveUsers(users);
            d.dispose();
            JOptionPane.showMessageDialog(this, "Registration successful! You can login now.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
        });

        d.setContentPane(p);
        d.getRootPane().setDefaultButton(ok);
        d.pack();
        d.setMinimumSize(new Dimension(480, d.getHeight()));
        d.setLocationRelativeTo(this);
        d.setVisible(true);
    }

    // =====================================================================
    //  FORGOT PASSWORD DIALOG
    // =====================================================================
    private void openForgot() {
        JDialog d = new JDialog(this, "Forgot Password", true);
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(new EmptyBorder(20, 24, 16, 24));

        JTextField id = field();
        FlatButton find = new FlatButton("Find", BLUE);
        JPanel idRow = new JPanel(new BorderLayout(8, 0));
        idRow.add(id, BorderLayout.CENTER);
        idRow.add(find, BorderLayout.EAST);

        JLabel question = new JLabel(" ");
        question.setFont(BOLD);
        JTextField ans = field();
        JPasswordField np = passField();
        JPasswordField cp = passField();
        JLabel msg = messageLabel();
        FlatButton reset = new FlatButton("Reset Password", GREEN);
        FlatButton cancel = new FlatButton("Cancel", SLATE);

        addRow(p, 0, "Email / Phone / Username", idRow);
        addRow(p, 1, "Security question", question);
        addRow(p, 2, "Your answer", ans);
        addRow(p, 3, "New password", np);
        addRow(p, 4, "Confirm password", cp);

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0; gc.gridy = 5; gc.gridwidth = 2; gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(10, 0, 8, 0);
        p.add(msg, gc);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btns.add(cancel);
        btns.add(reset);
        gc = new GridBagConstraints();
        gc.gridx = 0; gc.gridy = 6; gc.gridwidth = 2; gc.fill = GridBagConstraints.HORIZONTAL;
        p.add(btns, gc);

        ans.setEnabled(false); np.setEnabled(false); cp.setEnabled(false); reset.setEnabled(false);
        final User[] target = {null};

        find.addActionListener(e -> {
            User u = findUser(id.getText().trim());
            if (u == null) { error(msg, "No account found with this identifier."); return; }
            target[0] = u;
            question.setText(u.getSecurityQuestion());
            ans.setEnabled(true); np.setEnabled(true); cp.setEnabled(true); reset.setEnabled(true);
            msg.setText(" ");
            ans.requestFocusInWindow();
        });

        cancel.addActionListener(e -> d.dispose());
        reset.addActionListener(e -> {
            User u = target[0];
            if (u == null) return;
            if (!u.checkSecurityAnswer(ans.getText().trim())) { error(msg, "Wrong answer. Password reset failed."); return; }
            String pw = new String(np.getPassword());
            String perr = Validator.checkPassword(pw);
            if (perr != null) { error(msg, perr); return; }
            if (!pw.equals(new String(cp.getPassword()))) { error(msg, "Passwords do not match."); return; }
            u.setPassword(pw);
            FileManager.saveUsers(users);
            d.dispose();
            JOptionPane.showMessageDialog(this, "Password reset successful! You can login now.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
        });

        d.setContentPane(p);
        d.getRootPane().setDefaultButton(find);
        d.pack();
        d.setMinimumSize(new Dimension(500, d.getHeight()));
        d.setLocationRelativeTo(this);
        d.setVisible(true);
    }

    // =====================================================================
    //  DASHBOARD
    // =====================================================================
    class Dashboard extends JPanel {
        private final User user;
        private final JLabel freeLabel = new JLabel();
        private final JProgressBar bar = new JProgressBar();
        private final JPanel slotGrid = new JPanel(new GridLayout(0, 4, 8, 8));
        private final DefaultTableModel parkedModel = readOnlyModel("ID", "Plate", "Type", "Slot", "Entry");
        private final DefaultTableModel historyModel = readOnlyModel("ID", "Plate", "Type", "Entry", "Exit", "Fee (BDT)");
        private final JTable parkedTable = makeTable(parkedModel);
        private final JLabel totalLabel = new JLabel();

        // park form
        private final JRadioButton rBike = new JRadioButton("Bike  (10 BDT/hr)");
        private final JRadioButton rCar = new JRadioButton("Car  (30 BDT/hr)", true);
        private final JRadioButton rTruck = new JRadioButton("Truck  (60 BDT/hr + 50)");
        private final JTextField plateField = field();
        private final JLabel parkMsg = messageLabel();

        // exit form
        private final JTextField exitPlate = field();
        private final JLabel exitMsg = messageLabel();

        Dashboard(User user) {
            this.user = user;
            setLayout(new BorderLayout());
            setBackground(BG);

            add(buildHeader(), BorderLayout.NORTH);

            JTabbedPane tabs = new JTabbedPane();
            tabs.setFont(BOLD);
            tabs.addTab("Park Vehicle", buildParkTab());
            tabs.addTab("Exit & Pay", buildExitTab());
            tabs.addTab("Parked Vehicles", buildParkedTab());
            tabs.addTab("My History", buildHistoryTab());
            tabs.addTab("Rate Chart", buildRatesTab());
            tabs.addChangeListener(e -> refresh());

            JPanel mapCard = card(new BorderLayout(0, 12));
            mapCard.add(heading("Parking Map"), BorderLayout.NORTH);
            slotGrid.setOpaque(false);
            mapCard.add(slotGrid, BorderLayout.CENTER);
            mapCard.add(buildLegend(), BorderLayout.SOUTH);
            mapCard.setPreferredSize(new Dimension(400, 0));

            JPanel center = new JPanel(new BorderLayout(14, 0));
            center.setBackground(BG);
            center.setBorder(new EmptyBorder(14, 14, 14, 14));
            center.add(tabs, BorderLayout.CENTER);
            center.add(mapCard, BorderLayout.EAST);
            add(center, BorderLayout.CENTER);

            refresh();
        }

        private JPanel buildHeader() {
            JPanel h = new JPanel(new BorderLayout());
            h.setBackground(NAVY);
            h.setBorder(new EmptyBorder(12, 20, 12, 20));

            JLabel title = new JLabel("Parking Lot Management System");
            title.setFont(new Font("SansSerif", Font.BOLD, 20));
            title.setForeground(Color.WHITE);
            JLabel who = new JLabel("Logged in as " + user.getName());
            who.setFont(BASE);
            who.setForeground(new Color(0xCBD5E1));
            JPanel left = new JPanel(new GridLayout(2, 1));
            left.setOpaque(false);
            left.add(title);
            left.add(who);
            h.add(left, BorderLayout.WEST);

            freeLabel.setFont(BOLD);
            freeLabel.setForeground(Color.WHITE);
            bar.setStringPainted(false);
            bar.setPreferredSize(new Dimension(180, 10));
            bar.setMaximum(lot.getCapacity());
            bar.setForeground(GREEN);
            JPanel stat = new JPanel(new GridLayout(2, 1, 0, 4));
            stat.setOpaque(false);
            stat.add(freeLabel);
            JPanel barWrap = new JPanel(new BorderLayout());
            barWrap.setOpaque(false);
            barWrap.add(bar, BorderLayout.CENTER);
            stat.add(barWrap);

            FlatButton logout = new FlatButton("Logout", RED);
            logout.addActionListener(e -> {
                int c = JOptionPane.showConfirmDialog(ParkingApp.this, "Do you want to logout?", "Logout",
                        JOptionPane.YES_NO_OPTION);
                if (c == JOptionPane.YES_OPTION) showLogin();
            });

            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 0));
            right.setOpaque(false);
            right.add(stat);
            right.add(logout);
            h.add(right, BorderLayout.EAST);
            return h;
        }

        private JPanel buildLegend() {
            JPanel l = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
            l.setOpaque(false);
            l.add(legendItem(GREEN, "Free"));
            l.add(legendItem(RED, "Occupied"));
            return l;
        }

        private JPanel legendItem(Color c, String text) {
            JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
            p.setOpaque(false);
            JLabel sw = new JLabel();
            sw.setOpaque(true);
            sw.setBackground(c);
            sw.setPreferredSize(new Dimension(14, 14));
            p.add(sw);
            p.add(label(text));
            return p;
        }

        // ---------- Park tab ----------
        private JPanel buildParkTab() {
            JPanel outer = new JPanel(new BorderLayout());
            outer.setBackground(BG);
            outer.setBorder(new EmptyBorder(14, 0, 0, 0));
            JPanel p = card(new GridBagLayout());

            ButtonGroup g = new ButtonGroup();
            for (JRadioButton r : new JRadioButton[]{rBike, rCar, rTruck}) {
                r.setFont(BASE);
                r.setOpaque(false);
                g.add(r);
            }

            GridBagConstraints gc = new GridBagConstraints();
            gc.gridx = 0; gc.anchor = GridBagConstraints.NORTHWEST; gc.fill = GridBagConstraints.HORIZONTAL; gc.weightx = 1;

            gc.gridy = 0; gc.insets = new Insets(0, 0, 14, 0);
            p.add(heading("Park a vehicle"), gc);
            gc.gridy = 1; gc.insets = new Insets(0, 0, 4, 0);
            p.add(label("Vehicle type"), gc);
            gc.gridy = 2; gc.insets = new Insets(0, 0, 0, 0);
            p.add(rBike, gc);
            gc.gridy = 3; p.add(rCar, gc);
            gc.gridy = 4; p.add(rTruck, gc);
            gc.gridy = 5; gc.insets = new Insets(14, 0, 4, 0);
            p.add(label("Plate number"), gc);
            gc.gridy = 6; gc.insets = new Insets(0, 0, 10, 0);
            p.add(plateField, gc);
            gc.gridy = 7; gc.insets = new Insets(0, 0, 10, 0);
            p.add(parkMsg, gc);

            FlatButton park = new FlatButton("Park Vehicle", GREEN);
            gc.gridy = 8; gc.fill = GridBagConstraints.NONE;
            p.add(park, gc);

            gc.gridy = 9; gc.weighty = 1; gc.fill = GridBagConstraints.BOTH;
            p.add(Box.createVerticalGlue(), gc);

            park.addActionListener(e -> doPark());
            plateField.addActionListener(e -> doPark());
            outer.add(p, BorderLayout.CENTER);
            return outer;
        }

        private void doPark() {
            if (lot.freeCount() == 0) { error(parkMsg, "Parking lot is FULL!"); return; }
            String type = rBike.isSelected() ? "BIKE" : rCar.isSelected() ? "CAR" : "TRUCK";
            String plate = plateField.getText().trim().toUpperCase();
            if (!Validator.isValidPlate(plate)) { error(parkMsg, "Invalid plate number (4-15 letters, digits, - or space)."); return; }
            if (lot.findActiveByPlate(plate) != null) { error(parkMsg, "This vehicle is already parked."); return; }

            Ticket t = lot.park(VehicleFactory.create(type, plate), user.getIdentifier());
            if (t == null) { error(parkMsg, "Parking lot is FULL!"); return; }

            plateField.setText("");
            success(parkMsg, "Vehicle parked in slot " + t.getSlot() + ".");
            refresh();

            showText(this, "Parking Ticket",
                    "****** PARKING TICKET ******\n"
                  + "Ticket ID : " + t.getId() + "\n"
                  + "Vehicle   : " + type + " (" + plate + ")\n"
                  + "Slot No   : " + t.getSlot() + "\n"
                  + "Entry     : " + format(t.getEntryMillis()) + "\n"
                  + "****************************");
        }

        // ---------- Exit tab ----------
        private JPanel buildExitTab() {
            JPanel outer = new JPanel(new BorderLayout());
            outer.setBackground(BG);
            outer.setBorder(new EmptyBorder(14, 0, 0, 0));
            JPanel p = card(new GridBagLayout());

            GridBagConstraints gc = new GridBagConstraints();
            gc.gridx = 0; gc.anchor = GridBagConstraints.NORTHWEST; gc.fill = GridBagConstraints.HORIZONTAL; gc.weightx = 1;

            gc.gridy = 0; gc.insets = new Insets(0, 0, 14, 0);
            p.add(heading("Exit vehicle & pay"), gc);
            gc.gridy = 1; gc.insets = new Insets(0, 0, 4, 0);
            p.add(label("Plate number"), gc);
            gc.gridy = 2; gc.insets = new Insets(0, 0, 10, 0);
            p.add(exitPlate, gc);
            gc.gridy = 3;
            p.add(exitMsg, gc);

            FlatButton exit = new FlatButton("Exit & Pay", BLUE);
            gc.gridy = 4; gc.fill = GridBagConstraints.NONE;
            p.add(exit, gc);

            gc.gridy = 5; gc.weighty = 1; gc.fill = GridBagConstraints.BOTH;
            p.add(Box.createVerticalGlue(), gc);

            exit.addActionListener(e -> {
                doExit(exitPlate.getText().trim().toUpperCase(), exitMsg);
                exitPlate.setText("");
            });
            exitPlate.addActionListener(e -> exit.doClick());
            outer.add(p, BorderLayout.CENTER);
            return outer;
        }

        private void doExit(String plate, JLabel msgLabel) {
            Ticket t = lot.exit(plate);
            if (t == null) { error(msgLabel, "No parked vehicle found with this plate."); return; }
            msgLabel.setText(" ");
            long mins = Math.max(1, (t.getExitMillis() - t.getEntryMillis()) / 60000);
            refresh();
            showText(this, "Receipt",
                    "========== RECEIPT ==========\n"
                  + "Ticket ID : " + t.getId() + "\n"
                  + "Vehicle   : " + t.getVehicle().getType() + " (" + plate + ")\n"
                  + "Slot No   : " + t.getSlot() + "\n"
                  + "Entry     : " + format(t.getEntryMillis()) + "\n"
                  + "Exit      : " + format(t.getExitMillis()) + "\n"
                  + "Duration  : " + mins + " min\n"
                  + "TOTAL FEE : " + t.getFee() + " BDT\n"
                  + "=============================");
        }

        // ---------- Parked tab ----------
        private JPanel buildParkedTab() {
            JPanel outer = new JPanel(new BorderLayout(0, 10));
            outer.setBackground(BG);
            outer.setBorder(new EmptyBorder(14, 0, 0, 0));
            outer.add(new JScrollPane(parkedTable), BorderLayout.CENTER);

            FlatButton checkout = new FlatButton("Exit selected vehicle", BLUE);
            JLabel hint = new JLabel("Select a row, then click the button to check the vehicle out.");
            hint.setForeground(SLATE);
            hint.setFont(BASE);
            JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
            bottom.setOpaque(false);
            bottom.add(checkout);
            bottom.add(hint);
            outer.add(bottom, BorderLayout.SOUTH);

            checkout.addActionListener(e -> {
                int row = parkedTable.getSelectedRow();
                if (row < 0) {
                    JOptionPane.showMessageDialog(this, "Please select a vehicle first.", "Info", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
                String plate = String.valueOf(parkedModel.getValueAt(row, 1));
                doExit(plate, exitMsg);
            });
            return outer;
        }

        // ---------- History tab ----------
        private JPanel buildHistoryTab() {
            JPanel outer = new JPanel(new BorderLayout(0, 10));
            outer.setBackground(BG);
            outer.setBorder(new EmptyBorder(14, 0, 0, 0));
            outer.add(new JScrollPane(makeTable(historyModel)), BorderLayout.CENTER);
            totalLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
            totalLabel.setForeground(NAVY);
            outer.add(totalLabel, BorderLayout.SOUTH);
            return outer;
        }

        // ---------- Rates tab ----------
        private JPanel buildRatesTab() {
            JPanel outer = new JPanel(new BorderLayout());
            outer.setBackground(BG);
            outer.setBorder(new EmptyBorder(14, 0, 0, 0));
            JPanel p = card(new BorderLayout(0, 14));
            p.add(heading("Rate Chart"), BorderLayout.NORTH);

            DefaultTableModel m = readOnlyModel("Vehicle", "Rate", "Extra");
            m.addRow(new Object[]{"Bike", "10 BDT / hour", "-"});
            m.addRow(new Object[]{"Car", "30 BDT / hour", "-"});
            m.addRow(new Object[]{"Truck", "60 BDT / hour", "50 BDT surcharge"});
            JTable t = makeTable(m);
            JPanel tp = new JPanel(new BorderLayout());
            tp.setOpaque(false);
            tp.add(t.getTableHeader(), BorderLayout.NORTH);
            tp.add(t, BorderLayout.CENTER);
            p.add(tp, BorderLayout.CENTER);

            JLabel note = new JLabel("Minimum charge = 1 hour. A partial hour is counted as a full hour.");
            note.setForeground(SLATE);
            note.setFont(BASE);
            p.add(note, BorderLayout.SOUTH);

            outer.add(p, BorderLayout.NORTH);
            return outer;
        }

        // ---------- refresh ----------
        void refresh() {
            int cap = lot.getCapacity();
            int free = lot.freeCount();
            freeLabel.setText("Free slots: " + free + " / " + cap);
            bar.setValue(cap - free);
            bar.setForeground(free == 0 ? RED : GREEN);

            List<Ticket> active = lot.activeTickets();

            // map
            Map<Integer, Ticket> bySlot = new HashMap<>();
            for (Ticket t : active) bySlot.put(t.getSlot(), t);
            slotGrid.removeAll();
            for (int i = 1; i <= cap; i++) slotGrid.add(slotCell(i, bySlot.get(i)));
            slotGrid.revalidate();
            slotGrid.repaint();

            // parked table
            parkedModel.setRowCount(0);
            for (Ticket t : active)
                parkedModel.addRow(new Object[]{t.getId(), t.getVehicle().getPlate(), t.getVehicle().getType(),
                        t.getSlot(), format(t.getEntryMillis())});

            // history
            historyModel.setRowCount(0);
            double total = 0;
            for (Ticket t : lot.historyOf(user.getIdentifier())) {
                historyModel.addRow(new Object[]{t.getId(), t.getVehicle().getPlate(), t.getVehicle().getType(),
                        format(t.getEntryMillis()), format(t.getExitMillis()), String.format("%.1f", t.getFee())});
                total += t.getFee();
            }
            totalLabel.setText("Total paid: " + total + " BDT");
        }

        private JComponent slotCell(int n, Ticket t) {
            JPanel c = new JPanel(new GridLayout(3, 1)) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(getBackground());
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                    g2.dispose();
                }
            };
            c.setOpaque(false);
            c.setBackground(t == null ? GREEN : RED);
            c.setBorder(new EmptyBorder(6, 4, 6, 4));
            c.setPreferredSize(new Dimension(80, 70));

            JLabel num = new JLabel("#" + n, SwingConstants.CENTER);
            num.setFont(BOLD);
            num.setForeground(Color.WHITE);
            JLabel l2 = new JLabel(t == null ? "Free" : t.getVehicle().getType(), SwingConstants.CENTER);
            l2.setFont(new Font("SansSerif", Font.PLAIN, 12));
            l2.setForeground(Color.WHITE);
            JLabel l3 = new JLabel(t == null ? " " : t.getVehicle().getPlate(), SwingConstants.CENTER);
            l3.setFont(new Font("SansSerif", Font.PLAIN, 11));
            l3.setForeground(Color.WHITE);
            c.add(num); c.add(l2); c.add(l3);

            if (t != null)
                c.setToolTipText(t.getVehicle().getType() + " " + t.getVehicle().getPlate()
                        + " | Entry: " + format(t.getEntryMillis()));
            return c;
        }
    }

    // =====================================================================
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception ignored) { }
        UIManager.put("OptionPane.messageFont", BASE);
        UIManager.put("OptionPane.buttonFont", BASE);
        SwingUtilities.invokeLater(() -> new ParkingApp().setVisible(true));
    }
}
