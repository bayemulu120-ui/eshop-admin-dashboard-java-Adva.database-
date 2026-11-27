package AuthFrame;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

/**
 * HeaderPanel — shown only on LANDING, LOGIN, SIGNUP pages.
 * When the user is logged in and viewing the UserDashboard, this header
 * is hidden; the dashboard manages its own sidebar navigation instead.
 *
 * Call updateAuthState() whenever session changes.
 */
public class HeaderPanel extends JPanel {

    private CardLayout parentLayout;
    private JPanel parentPanel;
    private AuthFrame authFrame;

    private JButton loginBtn, signupBtn, logoutBtn, cartBtn;
    private JLabel userBalanceLabel, userNameLabel;

    // ── Palette ───────────────────────────────────────────────────
    private final Color BG_LEFT      = new Color(8,  14,  30);
    private final Color BG_RIGHT     = new Color(18, 28,  52);
    private final Color ORANGE       = new Color(255, 120, 30);
    private final Color ORANGE_GLOW  = new Color(255, 160, 60);
    private final Color ORANGE_DARK  = new Color(200,  70, 10);
    private final Color ACCENT_TEAL  = new Color(34,  211, 238);
    private final Color WHITE        = Color.WHITE;
    private final Color WHITE_DIM    = new Color(200, 210, 230);
    private final Color GLASS_BORDER = new Color(255, 255, 255, 28);

    // Shimmer state
    private float shimmerOffset = 0f;
    private Timer shimmerTimer;

    public HeaderPanel(CardLayout parentLayout, JPanel parentPanel, AuthFrame authFrame) {
        this.parentLayout = parentLayout;
        this.parentPanel  = parentPanel;
        this.authFrame    = authFrame;

        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(0, 78));
        setOpaque(false);

        JPanel glassHeader = buildGlassHeader();
        add(glassHeader, BorderLayout.CENTER);
        add(buildBottomGlow(), BorderLayout.SOUTH);

        shimmerTimer = new Timer(22, e -> {
            shimmerOffset = (shimmerOffset + 0.012f) % 1.0f;
            glassHeader.repaint();
        });
        shimmerTimer.start();
    }

    // ──────────────────────────────────────────────────────────────
    //  Glass header background
    // ──────────────────────────────────────────────────────────────
    private JPanel buildGlassHeader() {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w=getWidth(), h=getHeight();

                // Background gradient
                g2.setPaint(new GradientPaint(0,0,BG_LEFT,w,0,BG_RIGHT));
                g2.fillRect(0,0,w,h);

                // Radial glow
                g2.setPaint(new RadialGradientPaint(
                    new Point2D.Float(200,h/2f),200,
                    new float[]{0f,1f},
                    new Color[]{new Color(255,120,30,22),new Color(0,0,0,0)}
                ));
                g2.fillRect(0,0,w,h);

                // Bottom accent line
                g2.setStroke(new BasicStroke(1.5f));
                g2.setPaint(new GradientPaint(0,h-1,new Color(255,120,30,200),w*0.6f,h-1,new Color(34,211,238,60),false));
                g2.drawLine(0,h-1,w,h-1);
            }
        };
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0,28,0,28));

        header.add(buildBrand(),   BorderLayout.WEST);
        header.add(buildSearch(),  BorderLayout.CENTER);
        header.add(buildActions(), BorderLayout.EAST);
        return header;
    }

    // ──────────────────────────────────────────────────────────────
    //  Brand
    // ──────────────────────────────────────────────────────────────
    private JPanel buildBrand() {
        JPanel wrap = new JPanel(new FlowLayout(FlowLayout.LEFT,0,16));
        wrap.setOpaque(false);

        JPanel badge = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                int w=getWidth(),h=getHeight();
                g2.setPaint(new GradientPaint(0,0,ORANGE,w,h,ORANGE_DARK));
                g2.fill(new RoundRectangle2D.Float(0,0,w,h,10,10));
                float sx=shimmerOffset*(w+60)-30;
                g2.setPaint(new GradientPaint(sx-30,0,new Color(255,255,255,0),sx,0,new Color(255,255,255,80),false));
                g2.fill(new RoundRectangle2D.Float(0,0,w,h,10,10));
                g2.setFont(new Font("Segoe UI",Font.BOLD,18)); g2.setColor(WHITE);
                FontMetrics fm=g2.getFontMetrics();
                g2.drawString("HM",(w-fm.stringWidth("HM"))/2,(h+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
            @Override public Dimension getPreferredSize(){return new Dimension(42,42);}
        };
        badge.setOpaque(false);

        JLabel hulu = new JLabel("HULU");
        hulu.setFont(new Font("Segoe UI",Font.BOLD,26)); hulu.setForeground(WHITE);

        JLabel market = new JLabel("MARKET") {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                int y=getHeight()-3;
                g2.setPaint(new GradientPaint(0,y,ORANGE,getWidth(),y,ACCENT_TEAL));
                g2.setStroke(new BasicStroke(2.5f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
                g2.drawLine(0,y,getWidth(),y); g2.dispose();
            }
        };
        market.setFont(new Font("Segoe UI",Font.BOLD,26)); market.setForeground(ORANGE);
        market.setBorder(new EmptyBorder(0,0,4,0));

        JPanel row=new JPanel(new FlowLayout(FlowLayout.LEFT,8,0)); row.setOpaque(false);
        row.setCursor(new Cursor(Cursor.HAND_CURSOR));
        row.addMouseListener(new MouseAdapter(){
            public void mouseClicked(MouseEvent e){
                if(SessionManager.getCurrentUserId()<=0) parentLayout.show(parentPanel,"LANDING_PAGE");
            }
            public void mouseEntered(MouseEvent e){hulu.setForeground(ORANGE_GLOW);}
            public void mouseExited(MouseEvent e) {hulu.setForeground(WHITE);}
        });
        row.add(badge); row.add(hulu); row.add(market);
        wrap.add(row);
        return wrap;
    }

    // ──────────────────────────────────────────────────────────────
    //  Search — shown on non-dashboard pages
    // ──────────────────────────────────────────────────────────────
    private JPanel buildSearch() {
        JPanel wrap=new JPanel(new FlowLayout(FlowLayout.CENTER,0,16));
        wrap.setOpaque(false);

        boolean[] focused={false};
        JPanel searchBox=new JPanel(new BorderLayout()){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                int w=getWidth(),h=getHeight();
                RoundRectangle2D rr=new RoundRectangle2D.Float(0,0,w,h,30,30);
                g2.setColor(focused[0]?new Color(255,255,255,30):new Color(255,255,255,18)); g2.fill(rr);
                g2.setStroke(new BasicStroke(1.5f));
                g2.setColor(focused[0]?new Color(255,120,30,180):GLASS_BORDER); g2.draw(rr);
                if(focused[0]){ g2.setStroke(new BasicStroke(4f)); g2.setColor(new Color(255,120,30,35));
                    g2.draw(new RoundRectangle2D.Float(-2,-2,w+4,h+4,34,34)); }
                g2.dispose();
            }
        };
        searchBox.setOpaque(false); searchBox.setPreferredSize(new Dimension(360,44));
        searchBox.setBorder(BorderFactory.createEmptyBorder(4,18,4,8));

        JLabel icon=new JLabel("⌕"); icon.setFont(new Font("Segoe UI",Font.PLAIN,18));
        icon.setForeground(new Color(150,160,180)); icon.setBorder(new EmptyBorder(0,0,0,6));

        JTextField searchField=new JTextField();
        searchField.setFont(new Font("Segoe UI",Font.PLAIN,14)); searchField.setForeground(WHITE);
        searchField.setCaretColor(ORANGE); searchField.setOpaque(false); searchField.setBorder(null);
        searchField.putClientProperty("JTextField.placeholderText","Search products...");
        searchField.addFocusListener(new FocusAdapter(){
            public void focusGained(FocusEvent e){focused[0]=true; searchBox.repaint();}
            public void focusLost(FocusEvent e) {focused[0]=false;searchBox.repaint();}
        });

        JButton sBtn=buildPillBtn("Search",ORANGE,ORANGE_DARK);
        sBtn.setPreferredSize(new Dimension(72,32));

        JPanel li=new JPanel(new BorderLayout()); li.setOpaque(false); li.add(icon,BorderLayout.CENTER);
        searchBox.add(li,BorderLayout.WEST); searchBox.add(searchField,BorderLayout.CENTER); searchBox.add(sBtn,BorderLayout.EAST);
        wrap.add(searchBox);
        return wrap;
    }

    // ──────────────────────────────────────────────────────────────
    //  Action buttons  — LOGIN / SIGNUP  or  user info + logout
    // ──────────────────────────────────────────────────────────────
    private JPanel buildActions() {
        JPanel wrap=new JPanel(new FlowLayout(FlowLayout.RIGHT,10,16));
        wrap.setOpaque(false);

        loginBtn=buildPillBtn("Sign In",ORANGE,ORANGE_DARK);
        loginBtn.setPreferredSize(new Dimension(110,44));
        loginBtn.addActionListener(e->parentLayout.show(parentPanel,"LOGIN_PAGE"));

        signupBtn=buildGhostBtn("Get Started");
        signupBtn.setPreferredSize(new Dimension(130,44));
        signupBtn.addActionListener(e->parentLayout.show(parentPanel,"SIGNUP_PAGE"));

        // ── Logged-in cluster ─────────────────────────────────────
        userNameLabel=new JLabel(); userNameLabel.setFont(new Font("Segoe UI",Font.BOLD,13)); userNameLabel.setForeground(WHITE_DIM);
        userBalanceLabel=new JLabel(); userBalanceLabel.setFont(new Font("Segoe UI",Font.BOLD,13)); userBalanceLabel.setForeground(ORANGE_GLOW);

        JPanel userInfo=new JPanel(new GridLayout(2,1,0,1)); userInfo.setOpaque(false);
        userInfo.add(userNameLabel); userInfo.add(userBalanceLabel);

        JLabel dot=new JLabel("•"); dot.setForeground(new Color(80,90,120)); dot.setFont(new Font("Segoe UI",Font.PLAIN,20));

        cartBtn=buildTintBtn("🛒 Cart",ACCENT_TEAL); cartBtn.setPreferredSize(new Dimension(90,40));
        logoutBtn=buildTintBtn("Logout",new Color(248,80,80)); logoutBtn.setPreferredSize(new Dimension(80,40));
        logoutBtn.addActionListener(e->authFrame.logout());

        JPanel userMenu=new JPanel(new FlowLayout(FlowLayout.RIGHT,8,0)); userMenu.setOpaque(false);
        userMenu.add(userInfo); userMenu.add(dot); userMenu.add(cartBtn); userMenu.add(logoutBtn);

        wrap.add(loginBtn); wrap.add(signupBtn); wrap.add(userMenu);
        return wrap;
    }

    // ──────────────────────────────────────────────────────────────
    //  Bottom glow
    // ──────────────────────────────────────────────────────────────
    private JPanel buildBottomGlow(){
        JPanel glow=new JPanel(){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0,0,new Color(255,120,30,120),getWidth()*0.5f,0,new Color(34,211,238,50)));
                g2.fillRect(0,0,getWidth(),getHeight());
            }
        };
        glow.setPreferredSize(new Dimension(0,3)); glow.setOpaque(false); return glow;
    }

    // ──────────────────────────────────────────────────────────────
    //  Public: call after any session change
    // ──────────────────────────────────────────────────────────────
    public void updateAuthState() {
        boolean loggedIn = SessionManager.getCurrentUserId() > 0;

        loginBtn.setVisible(!loggedIn);
        signupBtn.setVisible(!loggedIn);

        if (loggedIn) {
            userNameLabel.setText("👤  " + SessionManager.getCurrentUserName());
            userBalanceLabel.setText("Br " + String.format("%,.2f", SessionManager.getCurrentUserBalance()));
        }
        userNameLabel.setVisible(loggedIn);
        userBalanceLabel.setVisible(loggedIn);
        cartBtn.setVisible(loggedIn);
        logoutBtn.setVisible(loggedIn);

        Container userMenu = logoutBtn.getParent();
        if (userMenu != null) userMenu.setVisible(loggedIn);

        revalidate(); repaint();
    }

    /**
     * Hide this header entirely when showing the UserDashboard
     * (which has its own sidebar). Call show() when returning to other pages.
     */
    public void setHeaderVisible(boolean visible) {
        setVisible(visible);
    }

    // ──────────────────────────────────────────────────────────────
    //  Button factories
    // ──────────────────────────────────────────────────────────────
    private JButton buildPillBtn(String text, Color c1, Color c2){
        JButton btn=new JButton(text){
            private boolean hov=false;
            {addMouseListener(new MouseAdapter(){
                public void mouseEntered(MouseEvent e){hov=true; repaint();}
                public void mouseExited(MouseEvent e) {hov=false;repaint();}
            });}
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                int w=getWidth(),h=getHeight();
                RoundRectangle2D rr=new RoundRectangle2D.Float(0,0,w,h,h,h);
                if(hov){g2.setColor(new Color(255,120,30,60)); g2.fill(new RoundRectangle2D.Float(2,4,w-2,h,h,h));}
                g2.setPaint(new GradientPaint(0,0,hov?ORANGE_GLOW:c1,w,h,c2)); g2.fill(rr);
                g2.setColor(new Color(255,255,255,35)); g2.fill(new RoundRectangle2D.Float(4,2,w-8,h/2f,h/2f,h/2f));
                g2.dispose(); super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI",Font.BOLD,13)); btn.setForeground(WHITE);
        btn.setFocusPainted(false); btn.setBorderPainted(false); btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR)); btn.setOpaque(false); return btn;
    }

    private JButton buildGhostBtn(String text){
        JButton btn=new JButton(text){
            private boolean hov=false;
            {addMouseListener(new MouseAdapter(){
                public void mouseEntered(MouseEvent e){hov=true; repaint();}
                public void mouseExited(MouseEvent e) {hov=false;repaint();}
            });}
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                int w=getWidth(),h=getHeight();
                RoundRectangle2D rr=new RoundRectangle2D.Float(1,1,w-2,h-2,h,h);
                if(hov){g2.setColor(new Color(255,120,30,25)); g2.fill(rr);}
                g2.setStroke(new BasicStroke(1.8f));
                g2.setPaint(new GradientPaint(0,0,new Color(255,120,30,200),w,0,new Color(255,255,255,100)));
                g2.draw(rr); g2.dispose(); super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI",Font.BOLD,13)); btn.setForeground(WHITE);
        btn.setFocusPainted(false); btn.setBorderPainted(false); btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR)); btn.setOpaque(false); return btn;
    }

    private JButton buildTintBtn(String text, Color tint){
        JButton btn=new JButton(text){
            private boolean hov=false;
            {addMouseListener(new MouseAdapter(){
                public void mouseEntered(MouseEvent e){hov=true; repaint();}
                public void mouseExited(MouseEvent e) {hov=false;repaint();}
            });}
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                if(hov){g2.setColor(new Color(tint.getRed(),tint.getGreen(),tint.getBlue(),30));
                    g2.fill(new RoundRectangle2D.Float(0,0,getWidth(),getHeight(),10,10));}
                g2.dispose(); super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI",Font.BOLD,13)); btn.setForeground(tint);
        btn.setFocusPainted(false); btn.setBorderPainted(false); btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR)); btn.setOpaque(false); return btn;
    }
}