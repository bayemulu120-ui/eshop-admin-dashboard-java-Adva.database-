package AuthFrame;

import DBConnection.DBConnection;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.sql.*;

public class LoginPage extends JPanel {
    private CardLayout parentLayout;
    private JPanel parentPanel;
    private AuthFrame authFrame;

    // ── Palette ──────────────────────────────────────────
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

    public LoginPage(CardLayout parentLayout, JPanel parentPanel, AuthFrame authFrame) {
        this.parentLayout = parentLayout;
        this.parentPanel  = parentPanel;
        this.authFrame    = authFrame;

        setLayout(new BorderLayout());
        setBackground(SLATE_900);
        add(buildContent(), BorderLayout.CENTER);
    }

    // ── Root container ────────────────────────────────────
    private JPanel buildContent() {
        JPanel root = new JPanel(new GridLayout(1, 2)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Left half — deep navy
                GradientPaint left = new GradientPaint(0, 0, BG_DARK_L, getWidth() / 2f, getHeight(), BG_DARK_R);
                g2.setPaint(left);
                g2.fillRect(0, 0, getWidth() / 2, getHeight());

                // Right half — clean off-white
                g2.setColor(new Color(250, 251, 255));
                g2.fillRect(getWidth() / 2, 0, getWidth() / 2, getHeight());

                // Large faint circle decorations on left
                g2.setColor(new Color(255, 118, 28, 14));
                g2.fillOval(-80, -80, 380, 380);
                g2.fillOval(getWidth() / 2 - 220, getHeight() - 260, 340, 340);

                // Teal arc top-right of left panel
                g2.setColor(new Color(34, 211, 238, 10));
                g2.fillOval(getWidth() / 2 - 160, -100, 300, 300);
            }
        };

        root.add(buildLeftPanel());
        root.add(buildRightPanel());
        return root;
    }

    // ── LEFT — brand showcase ─────────────────────────────
    private JPanel buildLeftPanel() {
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

                // Outer glow ring
                g2.setColor(new Color(255, 118, 28, 40));
                g2.fillOval(-8, -8, w + 16, h + 16);

                // Main circle with gradient
                GradientPaint gp = new GradientPaint(0, 0, ORANGE_GLOW, w, h, ORANGE_DARK);
                g2.setPaint(gp);
                g2.fillOval(0, 0, w, h);

                // Shimmer sweep
                float sx = shimmer * (w + 60) - 30;
                GradientPaint sh = new GradientPaint(sx - 30, 0, new Color(255,255,255,0),
                        sx, 0, new Color(255,255,255,70), false);
                g2.setPaint(sh);
                g2.fillOval(0, 0, w, h);

                // "HM" letters
                g2.setFont(new Font("Segoe UI", Font.BOLD, 32));
                g2.setColor(WHITE);
                FontMetrics fm = g2.getFontMetrics();
                String txt = "HM";
                g2.drawString(txt, (w - fm.stringWidth(txt)) / 2, (h + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        logoBadge.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Brand names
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
                GradientPaint ul = new GradientPaint(0, y, ORANGE, getWidth(), y, TEAL);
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

        JLabel tagline = new JLabel("Your Premium Shopping Destination");
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        tagline.setForeground(TEXT_MUTED);
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Thin divider
        JPanel divLine = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, new Color(255,118,28,0),
                        getWidth()/2f, 0, ORANGE, false);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
            @Override public Dimension getPreferredSize() { return new Dimension(260, 2); }
        };
        divLine.setOpaque(false);
        divLine.setAlignmentX(Component.CENTER_ALIGNMENT);
        divLine.setMaximumSize(new Dimension(260, 2));

        // Feature list
        String[][] features = {
            {"01", "Thousands of curated products"},
            {"02", "Fast & secure nationwide delivery"},
            {"03", "End-to-end encrypted payments"},
            {"04", "Premium quality guaranteed"},
            {"05", "Best prices in Ethiopia"}
        };

        JPanel featuresBox = new JPanel();
        featuresBox.setLayout(new BoxLayout(featuresBox, BoxLayout.Y_AXIS));
        featuresBox.setOpaque(false);
        featuresBox.setAlignmentX(Component.CENTER_ALIGNMENT);

        for (String[] f : features) {
            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
            row.setOpaque(false);

            JLabel num = new JLabel(f[0]);
            num.setFont(new Font("Segoe UI", Font.BOLD, 11));
            num.setForeground(ORANGE);
            num.setPreferredSize(new Dimension(22, 16));

            JLabel lbl = new JLabel(f[1]);
            lbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            lbl.setForeground(new Color(190, 200, 220));

            row.add(num);
            row.add(lbl);
            featuresBox.add(row);
        }

        content.add(logoBadge);
        content.add(Box.createRigidArea(new Dimension(0, 22)));
        content.add(huluLabel);
        content.add(marketLabel);
        content.add(Box.createRigidArea(new Dimension(0, 8)));
        content.add(tagline);
        content.add(Box.createRigidArea(new Dimension(0, 24)));
        content.add(divLine);
        content.add(Box.createRigidArea(new Dimension(0, 22)));
        content.add(featuresBox);

        panel.add(content);

        // Start shimmer
        shimmerTimer = new Timer(20, e -> { shimmer = (shimmer + 0.01f) % 1.0f; logoBadge.repaint(); });
        shimmerTimer.start();

        return panel;
    }

    // ── RIGHT — login form ────────────────────────────────
    private JPanel buildRightPanel() {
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
                // Top orange accent strip
                GradientPaint strip = new GradientPaint(0, 0, ORANGE, 180, 0, TEAL);
                g2.setPaint(strip);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 6, 5, 6, 6));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(400, 560));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(42, 40, 32, 40));

        // Back link
        JButton backBtn = makeLinkBtn("<- Back to Home", TEXT_MUTED);
        backBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        backBtn.addActionListener(e -> parentLayout.show(parentPanel, "LANDING_PAGE"));

        // Title block
        JLabel title = new JLabel("Welcome Back");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(SLATE_900);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Sign in to your HULU MARKET account");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sub.setForeground(TEXT_MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Email
        JLabel emailLabel = makeFieldLabel("Email Address");
        JTextField emailField = makeTextField("you@example.com");

        // Password
        JLabel passLabel = makeFieldLabel("Password");
        JPasswordField passField = makePasswordField("Enter your password");

        // Remember + Forgot row
        JPanel optRow = new JPanel(new BorderLayout());
        optRow.setOpaque(false);
        optRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        optRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JCheckBox remember = new JCheckBox("Remember me");
        remember.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        remember.setOpaque(false);
        remember.setForeground(TEXT_MUTED);

        JButton forgot = makeLinkBtn("Forgot Password?", ORANGE);
        optRow.add(remember, BorderLayout.WEST);
        optRow.add(forgot, BorderLayout.EAST);

        // Sign-in button
        JButton signInBtn = makeGradientPillBtn("SIGN IN");
        signInBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        signInBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        signInBtn.addActionListener(e -> {
            String email    = emailField.getText().trim();
            String password = new String(passField.getPassword());
            if (email.isEmpty() || password.isEmpty()) {
                showStyledError("Please fill in all fields.");
                return;
            }
            authFrame.handleLogin(email, password);
        });

        // Divider
        JPanel divRow = buildDivider("OR CONTINUE WITH");
        divRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        divRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Social buttons
        JPanel socialRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        socialRow.setOpaque(false);
        socialRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        socialRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        String[][] socials = {{"G", "#DB4437"}, {"f", "#4267B2"}, {"in", "#0077B5"}};
        for (String[] s : socials) {
            socialRow.add(makeSocialBtn(s[0], Color.decode(s[1])));
        }

        // Signup prompt
        JPanel signupRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        signupRow.setOpaque(false);
        signupRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        signupRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel noAcc = new JLabel("Don't have an account?");
        noAcc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        noAcc.setForeground(TEXT_MUTED);

        JButton signupLink = makeLinkBtn("Create Account", ORANGE);
        signupLink.setFont(new Font("Segoe UI", Font.BOLD, 13));
        signupLink.addActionListener(e -> parentLayout.show(parentPanel, "SIGNUP_PAGE"));

        signupRow.add(noAcc);
        signupRow.add(signupLink);

        // ── Assemble card ──
        card.add(backBtn);
        card.add(Box.createRigidArea(new Dimension(0, 18)));
        card.add(title);
        card.add(Box.createRigidArea(new Dimension(0, 4)));
        card.add(sub);
        card.add(Box.createRigidArea(new Dimension(0, 26)));
        card.add(emailLabel);
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(emailField);
        card.add(Box.createRigidArea(new Dimension(0, 16)));
        card.add(passLabel);
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(passField);
        card.add(Box.createRigidArea(new Dimension(0, 12)));
        card.add(optRow);
        card.add(Box.createRigidArea(new Dimension(0, 24)));
        card.add(signInBtn);
        card.add(Box.createRigidArea(new Dimension(0, 22)));
        card.add(divRow);
        card.add(Box.createRigidArea(new Dimension(0, 14)));
        card.add(socialRow);
        card.add(Box.createRigidArea(new Dimension(0, 18)));
        card.add(signupRow);

        outer.add(card);
        return outer;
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
                    g2.setColor(new Color(255, 118, 28, 25));
                    g2.fill(new RoundRectangle2D.Float(3, 3, w - 6, h - 6, 12, 12));
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        f.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        f.setOpaque(false);
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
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
                    g2.setColor(new Color(255, 118, 28, 25));
                    g2.fill(new RoundRectangle2D.Float(3, 3, w - 6, h - 6, 12, 12));
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        f.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        f.setOpaque(false);
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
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

                // Shadow on hover
                if (hover) {
                    g2.setColor(new Color(255, 118, 28, 55));
                    g2.fill(new RoundRectangle2D.Float(3, 5, w - 3, h, 14, 14));
                }
                // Gradient fill
                Color lo = hover ? ORANGE_GLOW : ORANGE;
                Color hi = hover ? ORANGE : ORANGE_DARK;
                GradientPaint gp = new GradientPaint(0, 0, lo, w, 0, hi);
                g2.setPaint(gp);
                g2.fill(new RoundRectangle2D.Float(0, 0, w - 3, h - 3, 14, 14));

                // Top sheen
                g2.setColor(new Color(255, 255, 255, 38));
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

    private JButton makeSocialBtn(String label, Color accent) {
        JButton btn = new JButton(label) {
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
                g2.setColor(hover ? new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 18) : FIELD_BG);
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 12, 12));
                g2.setStroke(new BasicStroke(hover ? 1.8f : 1.2f));
                g2.setColor(hover ? accent : FIELD_BORDER);
                g2.draw(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, 12, 12));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btn.setForeground(accent);
        btn.setPreferredSize(new Dimension(52, 46));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ── Divider ───────────────────────────────────────────

    private JPanel buildDivider(String text) {
        JPanel panel = new JPanel(new BorderLayout(8, 0));
        panel.setOpaque(false);

        JPanel lineL = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(FIELD_BORDER);
                g2.fillRect(0, getHeight() / 2, getWidth(), 1);
            }
        };
        lineL.setOpaque(false);

        JPanel lineR = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(FIELD_BORDER);
                g2.fillRect(0, getHeight() / 2, getWidth(), 1);
            }
        };
        lineR.setOpaque(false);

        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lbl.setForeground(TEXT_MUTED);

        panel.add(lineL, BorderLayout.WEST);
        panel.add(lbl,   BorderLayout.CENTER);
        panel.add(lineR, BorderLayout.EAST);
        return panel;
    }

    // ── Error dialog ──────────────────────────────────────

    private void showStyledError(String message) {
        JOptionPane.showMessageDialog(this, message, "Login Error", JOptionPane.ERROR_MESSAGE);
    }
}