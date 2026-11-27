package AuthFrame;

import DBConnection.DBConnection;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.sql.*;

public class SignupPage extends JPanel {
    private CardLayout parentLayout;
    private JPanel parentPanel;

    // ── Palette (matches LoginPage) ───────────────────────
    private final Color BG_DARK_L    = new Color(8,  14, 30);
    private final Color BG_DARK_R    = new Color(20, 30, 58);
    private final Color ORANGE       = new Color(255, 118, 28);
    private final Color ORANGE_DARK  = new Color(200, 68, 10);
    private final Color ORANGE_GLOW  = new Color(255, 155, 60);
    private final Color TEAL         = new Color(34, 211, 238);
    private final Color WHITE        = Color.WHITE;
    private final Color SLATE_900    = new Color(15, 23, 42);
    private final Color TEXT_MUTED   = new Color(140, 155, 180);
    private final Color FIELD_BG     = new Color(245, 247, 252);
    private final Color FIELD_BORDER = new Color(218, 224, 236);
    private final Color FIELD_FOCUS  = new Color(255, 118, 28);

    // Shimmer state
    private float shimmer = 0f;
    private Timer shimmerTimer;

    public SignupPage(CardLayout parentLayout, JPanel parentPanel) {
        this.parentLayout = parentLayout;
        this.parentPanel  = parentPanel;

        setLayout(new BorderLayout());
        setBackground(SLATE_900);
        add(buildContent(), BorderLayout.CENTER);
    }

    // ── Root split layout ─────────────────────────────────
    private JPanel buildContent() {
        JPanel root = new JPanel(new GridLayout(1, 2)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Left half — clean white
                g2.setColor(new Color(250, 251, 255));
                g2.fillRect(0, 0, getWidth() / 2, getHeight());

                // Right half — deep navy
                GradientPaint right = new GradientPaint(getWidth() / 2f, 0, BG_DARK_L, getWidth(), getHeight(), BG_DARK_R);
                g2.setPaint(right);
                g2.fillRect(getWidth() / 2, 0, getWidth() / 2, getHeight());

                // Faint decorative circles
                g2.setColor(new Color(255, 118, 28, 14));
                g2.fillOval(getWidth() / 2 - 60, -80, 340, 340);
                g2.fillOval(getWidth() - 200, getHeight() - 220, 300, 300);
                g2.setColor(new Color(34, 211, 238, 10));
                g2.fillOval(getWidth() / 2 + 20, getHeight() - 160, 260, 260);
            }
        };

        root.add(buildFormPanel());
        root.add(buildBrandPanel());
        return root;
    }

    // ── LEFT — signup form card ───────────────────────────
    private JPanel buildFormPanel() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setOpaque(false);

        // Card
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Soft shadow
                g2.setColor(new Color(0, 0, 0, 18));
                g2.fill(new RoundRectangle2D.Float(5, 7, getWidth() - 5, getHeight() - 5, 24, 24));
                // Card body
                g2.setColor(WHITE);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 6, getHeight() - 6, 24, 24));
                // Top teal-to-orange accent strip
                GradientPaint strip = new GradientPaint(0, 0, TEAL, 180, 0, ORANGE);
                g2.setPaint(strip);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 6, 5, 6, 6));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(420, 620));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(38, 40, 30, 40));

        // Back link
        JButton backBtn = makeLinkBtn("<- Back to Home", TEXT_MUTED);
        backBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        backBtn.addActionListener(e -> parentLayout.show(parentPanel, "LANDING_PAGE"));

        // Title
        JLabel title = new JLabel("Create Account");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(SLATE_900);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Join HULU MARKET and start shopping today");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sub.setForeground(TEXT_MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Fields
        JLabel nameLabel  = makeFieldLabel("Full Name");
        JTextField nameField  = makeTextField("Enter your full name");

        JLabel phoneLabel = makeFieldLabel("Phone Number");
        JTextField phoneField = makeTextField("Enter your phone number");

        JLabel emailLabel = makeFieldLabel("Email Address");
        JTextField emailField = makeTextField("you@example.com");

        // Password row — two side-by-side
        JLabel passLabel    = makeFieldLabel("Password");
        JPasswordField passField = makePasswordField("Min. 6 characters");

        JLabel confirmLabel = makeFieldLabel("Confirm Password");
        JPasswordField confirmField = makePasswordField("Re-enter password");

        JPanel passRow = new JPanel(new GridLayout(1, 2, 12, 0));
        passRow.setOpaque(false);
        passRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        passRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        JPanel passCol = new JPanel();
        passCol.setLayout(new BoxLayout(passCol, BoxLayout.Y_AXIS));
        passCol.setOpaque(false);
        passCol.add(passLabel);
        passCol.add(Box.createRigidArea(new Dimension(0, 5)));
        passCol.add(passField);

        JPanel confirmCol = new JPanel();
        confirmCol.setLayout(new BoxLayout(confirmCol, BoxLayout.Y_AXIS));
        confirmCol.setOpaque(false);
        confirmCol.add(confirmLabel);
        confirmCol.add(Box.createRigidArea(new Dimension(0, 5)));
        confirmCol.add(confirmField);

        passRow.add(passCol);
        passRow.add(confirmCol);

        // Terms checkbox
        JCheckBox termsBox = new JCheckBox("I agree to the Terms & Conditions");
        termsBox.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        termsBox.setOpaque(false);
        termsBox.setForeground(TEXT_MUTED);
        termsBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Create account button
        JButton signupBtn = makeGradientPillBtn("CREATE ACCOUNT");
        signupBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        signupBtn.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Sign in link
        JPanel loginRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        loginRow.setOpaque(false);
        loginRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        loginRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel haveAcc = new JLabel("Already have an account?");
        haveAcc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        haveAcc.setForeground(TEXT_MUTED);

        JButton loginLink = makeLinkBtn("Sign In", ORANGE);
        loginLink.setFont(new Font("Segoe UI", Font.BOLD, 13));
        loginLink.addActionListener(e -> parentLayout.show(parentPanel, "LOGIN_PAGE"));

        loginRow.add(haveAcc);
        loginRow.add(loginLink);

        // ── Wire signup action ──
        signupBtn.addActionListener(e -> {
            String name    = nameField.getText().trim();
            String phone   = phoneField.getText().trim();
            String email   = emailField.getText().trim();
            String pass    = new String(passField.getPassword());
            String confirm = new String(confirmField.getPassword());

            if (name.isEmpty() || email.isEmpty() || pass.isEmpty()) {
                showStyledError("Please fill in all required fields.");
                return;
            }
            if (!isValidEmail(email)) {
                showStyledError("Please enter a valid email address.");
                return;
            }
            if (pass.length() < 6) {
                showStyledError("Password must be at least 6 characters.");
                return;
            }
            if (!pass.equals(confirm)) {
                showStyledError("Passwords do not match.");
                return;
            }
            if (!termsBox.isSelected()) {
                showStyledError("Please agree to the Terms & Conditions.");
                return;
            }
            handleSignup(name, phone, email, pass);
        });

        // ── Assemble card ──
        card.add(backBtn);
        card.add(Box.createRigidArea(new Dimension(0, 16)));
        card.add(title);
        card.add(Box.createRigidArea(new Dimension(0, 4)));
        card.add(sub);
        card.add(Box.createRigidArea(new Dimension(0, 22)));
        card.add(nameLabel);
        card.add(Box.createRigidArea(new Dimension(0, 5)));
        card.add(nameField);
        card.add(Box.createRigidArea(new Dimension(0, 14)));
        card.add(phoneLabel);
        card.add(Box.createRigidArea(new Dimension(0, 5)));
        card.add(phoneField);
        card.add(Box.createRigidArea(new Dimension(0, 14)));
        card.add(emailLabel);
        card.add(Box.createRigidArea(new Dimension(0, 5)));
        card.add(emailField);
        card.add(Box.createRigidArea(new Dimension(0, 14)));
        card.add(passRow);
        card.add(Box.createRigidArea(new Dimension(0, 14)));
        card.add(termsBox);
        card.add(Box.createRigidArea(new Dimension(0, 20)));
        card.add(signupBtn);
        card.add(Box.createRigidArea(new Dimension(0, 16)));
        card.add(loginRow);

        outer.add(card);
        return outer;
    }

    // ── RIGHT — brand showcase ────────────────────────────
    private JPanel buildBrandPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        // Animated logo badge
        JPanel logoBadge = new JPanel() {
            { setOpaque(false); setPreferredSize(new Dimension(96, 96)); }
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                // Outer glow
                g2.setColor(new Color(255, 118, 28, 40));
                g2.fillOval(-8, -8, w + 16, h + 16);
                // Gradient circle
                GradientPaint gp = new GradientPaint(0, 0, ORANGE_GLOW, w, h, ORANGE_DARK);
                g2.setPaint(gp);
                g2.fillOval(0, 0, w, h);
                // Shimmer sweep
                float sx = shimmer * (w + 60) - 30;
                GradientPaint sh = new GradientPaint(sx - 30, 0, new Color(255,255,255,0),
                        sx, 0, new Color(255,255,255,70), false);
                g2.setPaint(sh);
                g2.fillOval(0, 0, w, h);
                // "HM" text
                g2.setFont(new Font("Segoe UI", Font.BOLD, 32));
                g2.setColor(WHITE);
                FontMetrics fm = g2.getFontMetrics();
                String t = "HM";
                g2.drawString(t, (w - fm.stringWidth(t)) / 2, (h + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        logoBadge.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel huluLabel = new JLabel("HULU");
        huluLabel.setFont(new Font("Segoe UI", Font.BOLD, 44));
        huluLabel.setForeground(WHITE);
        huluLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel marketLabel = new JLabel("MARKET") {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int y = getHeight() - 2;
                GradientPaint ul = new GradientPaint(0, y, TEAL, getWidth(), y, ORANGE);
                g2.setPaint(ul);
                g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(0, y, getWidth(), y);
                g2.dispose();
            }
        };
        marketLabel.setFont(new Font("Segoe UI", Font.BOLD, 44));
        marketLabel.setForeground(ORANGE);
        marketLabel.setBorder(new EmptyBorder(0, 0, 6, 0));
        marketLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tagline = new JLabel("Start Your Shopping Journey");
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        tagline.setForeground(TEXT_MUTED);
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Thin divider
        JPanel divLine = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, new Color(34,211,238,0),
                        getWidth()/2f, 0, TEAL, false);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
            @Override public Dimension getPreferredSize() { return new Dimension(260, 2); }
        };
        divLine.setOpaque(false);
        divLine.setAlignmentX(Component.CENTER_ALIGNMENT);
        divLine.setMaximumSize(new Dimension(260, 2));

        // Benefits list
        String[][] benefits = {
            {"01", "Welcome Bonus",   "Special discount on your first purchase"},
            {"02", "Premium Access",  "Exclusive deals and early access to sales"},
            {"03", "Fast Checkout",   "One-click ordering system"},
            {"04", "Price Alerts",    "Never miss a deal again"},
            {"05", "Order Tracking",  "Real-time delivery updates"},
            {"06", "24/7 Support",    "We are always here to help"}
        };

        JPanel benefitsBox = new JPanel();
        benefitsBox.setLayout(new BoxLayout(benefitsBox, BoxLayout.Y_AXIS));
        benefitsBox.setOpaque(false);
        benefitsBox.setAlignmentX(Component.CENTER_ALIGNMENT);

        for (String[] b : benefits) {
            JPanel row = new JPanel(new BorderLayout(12, 0));
            row.setOpaque(false);
            row.setMaximumSize(new Dimension(340, 40));

            // Number badge
            JLabel num = new JLabel(b[0]) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(255, 118, 28, 35));
                    g2.fillOval(0, 0, getWidth(), getHeight());
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            num.setFont(new Font("Segoe UI", Font.BOLD, 10));
            num.setForeground(ORANGE);
            num.setHorizontalAlignment(JLabel.CENTER);
            num.setPreferredSize(new Dimension(28, 28));

            // Text block
            JPanel textBlock = new JPanel(new GridLayout(2, 1, 0, 1));
            textBlock.setOpaque(false);

            JLabel bTitle = new JLabel(b[1]);
            bTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
            bTitle.setForeground(WHITE);

            JLabel bDesc = new JLabel(b[2]);
            bDesc.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            bDesc.setForeground(new Color(170, 185, 210));

            textBlock.add(bTitle);
            textBlock.add(bDesc);

            row.add(num, BorderLayout.WEST);
            row.add(textBlock, BorderLayout.CENTER);
            benefitsBox.add(row);
            benefitsBox.add(Box.createRigidArea(new Dimension(0, 9)));
        }

        // Stats bar
        JPanel statsBar = new JPanel(new GridLayout(1, 3, 16, 0));
        statsBar.setOpaque(false);
        statsBar.setMaximumSize(new Dimension(340, 72));
        statsBar.setAlignmentX(Component.CENTER_ALIGNMENT);

        statsBar.add(makeStat("50K+", "Customers"));
        statsBar.add(makeStat("10K+", "Products"));
        statsBar.add(makeStat("99%",  "Satisfied"));

        content.add(logoBadge);
        content.add(Box.createRigidArea(new Dimension(0, 18)));
        content.add(huluLabel);
        content.add(marketLabel);
        content.add(Box.createRigidArea(new Dimension(0, 6)));
        content.add(tagline);
        content.add(Box.createRigidArea(new Dimension(0, 20)));
        content.add(divLine);
        content.add(Box.createRigidArea(new Dimension(0, 22)));
        content.add(benefitsBox);
        content.add(Box.createRigidArea(new Dimension(0, 28)));
        content.add(statsBar);

        panel.add(content);

        // Start shimmer
        shimmerTimer = new Timer(20, e -> { shimmer = (shimmer + 0.01f) % 1.0f; logoBadge.repaint(); });
        shimmerTimer.start();

        return panel;
    }

    // ── Stat tile ─────────────────────────────────────────
    private JPanel makeStat(String number, String label) {
        JPanel tile = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 14));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                g2.setStroke(new BasicStroke(1f));
                g2.setColor(new Color(255, 255, 255, 25));
                g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 12, 12));
                g2.dispose();
            }
        };
        tile.setOpaque(false);
        tile.setLayout(new GridLayout(2, 1));
        tile.setBorder(new EmptyBorder(10, 8, 10, 8));

        JLabel numLbl = new JLabel(number);
        numLbl.setFont(new Font("Segoe UI", Font.BOLD, 20));
        numLbl.setForeground(ORANGE);
        numLbl.setHorizontalAlignment(JLabel.CENTER);

        JLabel txtLbl = new JLabel(label);
        txtLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        txtLbl.setForeground(new Color(180, 195, 215));
        txtLbl.setHorizontalAlignment(JLabel.CENTER);

        tile.add(numLbl);
        tile.add(txtLbl);
        return tile;
    }

    // ── Field helpers ─────────────────────────────────────

    private JLabel makeFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(SLATE_900);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JTextField makeTextField(String placeholder) {
        boolean[] focused = {false};
        JTextField f = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                g2.setColor(focused[0] ? WHITE : FIELD_BG);
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 14, 14));
                g2.setStroke(new BasicStroke(focused[0] ? 2f : 1.2f));
                g2.setColor(focused[0] ? FIELD_FOCUS : FIELD_BORDER);
                g2.draw(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, 14, 14));
                if (focused[0]) {
                    g2.setColor(new Color(255, 118, 28, 22));
                    g2.fill(new RoundRectangle2D.Float(3, 3, w - 6, h - 6, 12, 12));
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        f.setOpaque(false);
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        f.putClientProperty("JTextField.placeholderText", placeholder);
        f.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) { focused[0] = true;  f.repaint(); }
            public void focusLost(FocusEvent e)   { focused[0] = false; f.repaint(); }
        });
        return f;
    }

    private JPasswordField makePasswordField(String placeholder) {
        boolean[] focused = {false};
        JPasswordField f = new JPasswordField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                g2.setColor(focused[0] ? WHITE : FIELD_BG);
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 14, 14));
                g2.setStroke(new BasicStroke(focused[0] ? 2f : 1.2f));
                g2.setColor(focused[0] ? FIELD_FOCUS : FIELD_BORDER);
                g2.draw(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, 14, 14));
                if (focused[0]) {
                    g2.setColor(new Color(255, 118, 28, 22));
                    g2.fill(new RoundRectangle2D.Float(3, 3, w - 6, h - 6, 12, 12));
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        f.setOpaque(false);
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        f.putClientProperty("JPasswordField.placeholderText", placeholder);
        f.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) { focused[0] = true;  f.repaint(); }
            public void focusLost(FocusEvent e)   { focused[0] = false; f.repaint(); }
        });
        return f;
    }

    // ── Button helpers ────────────────────────────────────

    private JButton makeGradientPillBtn(String text) {
        JButton btn = new JButton(text) {
            private boolean hover = false;
            {
                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { hover = true;  repaint(); }
                    public void mouseExited(MouseEvent e)  { hover = false; repaint(); }
                });
            }
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                if (hover) {
                    g2.setColor(new Color(255, 118, 28, 55));
                    g2.fill(new RoundRectangle2D.Float(3, 5, w - 3, h, 14, 14));
                }
                Color lo = hover ? ORANGE_GLOW : ORANGE;
                Color hi = hover ? ORANGE : ORANGE_DARK;
                GradientPaint gp = new GradientPaint(0, 0, lo, w, 0, hi);
                g2.setPaint(gp);
                g2.fill(new RoundRectangle2D.Float(0, 0, w - 3, h - 3, 14, 14));
                // Top sheen
                g2.setColor(new Color(255, 255, 255, 36));
                g2.fill(new RoundRectangle2D.Float(4, 2, w - 10, (h - 3) / 2f, 12, 12));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btn.setForeground(WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setOpaque(false);
        return btn;
    }

    private JButton makeLinkBtn(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btn.setForeground(color);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(0, 0, 0, 0));
        return btn;
    }

    // ── Validation & DB ───────────────────────────────────

    private boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }

    private void handleSignup(String name, String phone, String email, String password) {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement check = con.prepareStatement("SELECT user_id FROM users WHERE email = ?");
            check.setString(1, email);
            if (check.executeQuery().next()) {
                showStyledError("This email is already registered.");
                return;
            }
            PreparedStatement pst = con.prepareStatement(
                "INSERT INTO users (full_name, email, password, phone, balance, role) VALUES (?, ?, ?, ?, 0.00, 'User')");
            pst.setString(1, name);
            pst.setString(2, email);
            pst.setString(3, password);
            pst.setString(4, phone);
            if (pst.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(this,
                    "Account created successfully!\nWelcome to HULU MARKET.\nYou can now sign in and start shopping.",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                parentLayout.show(parentPanel, "LOGIN_PAGE");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            showStyledError("Database error: " + ex.getMessage());
        }
    }

    private void showStyledError(String message) {
        JOptionPane.showMessageDialog(this, message, "Signup Error", JOptionPane.ERROR_MESSAGE);
    }
}