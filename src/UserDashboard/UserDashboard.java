package UserDashboard;

import DBConnection.DBConnection;
import AuthFrame.SessionManager;
import AuthFrame.AuthFrame;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.sql.*;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class UserDashboard extends JPanel {

    private int    currentUserId;
    private String currentUserName;
    private double userBalance = 0.0;
    private ArrayList<Product> cartItems = new ArrayList<>();

    private JPanel     productGrid;
    private JTextField searchField;
    private JLabel     balanceLabel;
    private JButton    cartBtn;

    // ── Palette ───────────────────────────────────────────────────────────────
    private static final Color BG       = new Color(251, 248, 244);
    private static final Color BG2      = new Color(244, 240, 233);
    private static final Color CARD     = new Color(255, 255, 255);
    private static final Color HDR_L    = new Color( 20,  14,   6);
    private static final Color HDR_R    = new Color( 32,  22,   8);
    private static final Color ORG      = new Color(234,  88,  12);
    private static final Color ORG_LT   = new Color(251, 146,  60);
    private static final Color ORG_DK   = new Color(180,  60,   5);
    private static final Color ORG_WASH = new Color(255, 237, 213);
    private static final Color TXT      = new Color( 20,  14,   6);
    private static final Color TXT_MED  = new Color( 80,  65,  45);
    private static final Color TXT_MUT  = new Color(140, 120,  95);
    private static final Color GREEN    = new Color( 22, 163,  74);
    private static final Color RED      = new Color(220,  38,  38);
    private static final Color BORDER   = new Color(226, 218, 204);
    private static final Color SHADOW   = new Color(  0,   0,   0, 14);

    // ── Fonts ─────────────────────────────────────────────────────────────────
    private static final Font FB = new Font("Georgia",  Font.BOLD,  22);
    private static final Font FH = new Font("Georgia",  Font.BOLD,  28);
    private static final Font FT = new Font("Segoe UI", Font.BOLD,  20);
    private static final Font FL = new Font("Segoe UI", Font.BOLD,  11);
    private static final Font FP = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FO = new Font("Segoe UI", Font.BOLD,  13);
    private static final Font FS = new Font("Segoe UI", Font.PLAIN, 11);
    private static final Font FC = new Font("Segoe UI", Font.BOLD,  14);
    private static final Font FN = new Font("Georgia",  Font.BOLD,  18);
    private static final Font FM = new Font("Segoe UI", Font.BOLD,   9);

    public static class Product {
        public int id; public String name, desc, img; public double price; public int stock;
        Product(int id,String name,double price,String desc,String img,int stock){
            this.id=id;this.name=name;this.price=price;
            this.desc=desc!=null?desc:"";this.img=img!=null?img:"";this.stock=stock;
        }
    }

    public UserDashboard() {
        currentUserId   = SessionManager.getCurrentUserId();
        currentUserName = SessionManager.getCurrentUserName();
        if (currentUserId <= 0) { currentUserId = 1; currentUserName = "Guest"; }

        setLayout(new BorderLayout());
        setBackground(BG);
        add(buildHeader(), BorderLayout.NORTH);
        add(buildBody(),   BorderLayout.CENTER);
        loadProducts("");
        refreshBalance();
    }

    // ════════════════ HEADER (3 rows) ═══════════════════════════════════════
    private JPanel buildHeader() {
        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setOpaque(false);
        hdr.add(buildTopbar(),   BorderLayout.NORTH);
        hdr.add(buildHeroBand(), BorderLayout.CENTER);
        hdr.add(buildNavStrip(), BorderLayout.SOUTH);
        return hdr;
    }

    // ── Topbar ────────────────────────────────────────────────────────────────
    private JPanel buildTopbar() {
        JPanel bar = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0,0,HDR_L,getWidth(),0,HDR_R));
                g2.fillRect(0,0,getWidth(),getHeight());
            }
        };
        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(0, 68));
        bar.setBorder(new EmptyBorder(0, 32, 0, 32));

        // Brand
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        brand.setOpaque(false);

        JPanel badge = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0,0,ORG_LT,getWidth(),getHeight(),ORG_DK));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10);
            }
        };
        badge.setOpaque(false);
        badge.setPreferredSize(new Dimension(40,40));
        JLabel badgeLbl = new JLabel("H", SwingConstants.CENTER);
        badgeLbl.setFont(new Font("Georgia",Font.BOLD,22)); badgeLbl.setForeground(Color.WHITE);
        badge.add(badgeLbl);

        JPanel bTxt = new JPanel(new GridLayout(2,1,0,0));
        bTxt.setOpaque(false); bTxt.setBorder(new EmptyBorder(0,12,0,0));
        JLabel bN = new JLabel("HULU MARKET"); bN.setFont(FB); bN.setForeground(Color.WHITE);
        JLabel bS = new JLabel("Premium Shopping"); bS.setFont(FM); bS.setForeground(ORG_LT);
        bTxt.add(bN); bTxt.add(bS);
        brand.add(badge); brand.add(bTxt);

        // Search
        JPanel sCtr = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        sCtr.setOpaque(false);
        JPanel sBox = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255,255,255,20)); g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10);
                g2.setColor(new Color(255,255,255,35)); g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,10,10);
            }
        };
        sBox.setOpaque(false); sBox.setPreferredSize(new Dimension(380,40));
        searchField = new JTextField();
        searchField.setFont(FP); searchField.setForeground(Color.WHITE);
        searchField.setCaretColor(ORG_LT); searchField.setOpaque(false);
        searchField.setBorder(new EmptyBorder(0,14,0,0));
        searchField.addActionListener(e -> loadProducts(searchField.getText().trim()));
        JButton sBtn = solidBtn("Search", ORG);
        sBtn.setPreferredSize(new Dimension(80,40));
        sBtn.addActionListener(e -> loadProducts(searchField.getText().trim()));
        sBox.add(searchField, BorderLayout.CENTER);
        sBox.add(sBtn, BorderLayout.EAST);
        sCtr.add(sBox);

        // Right
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        // Balance pill
        JPanel bPill = new JPanel(new GridLayout(2,1,0,1)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(234,88,12,30)); g2.fillRoundRect(0,0,getWidth(),getHeight(),8,8);
                g2.setColor(new Color(234,88,12,70)); g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,8,8);
            }
        };
        bPill.setOpaque(false); bPill.setBorder(new EmptyBorder(6,14,6,14));
        bPill.setPreferredSize(new Dimension(155,44));
        JLabel bT = new JLabel("BALANCE"); bT.setFont(FM); bT.setForeground(ORG_LT);
        balanceLabel = new JLabel("Br 0.00");
        balanceLabel.setFont(new Font("Georgia",Font.BOLD,16)); balanceLabel.setForeground(ORG_LT);
        bPill.add(bT); bPill.add(balanceLabel);

        cartBtn = outlineBtn("Cart (0)", ORG_LT);
        cartBtn.addActionListener(e -> openCartDetails());

        JPanel uPill = buildUserPill();

        JButton logout = outlineBtn("Sign Out", new Color(230,120,110));
        logout.addActionListener(e -> {
            AuthFrame f = (AuthFrame) SwingUtilities.getWindowAncestor(UserDashboard.this);
            if (f != null) f.logout();
        });

        right.add(bPill); right.add(cartBtn); right.add(uPill); right.add(logout);

        JPanel lW = new JPanel(new GridBagLayout()); lW.setOpaque(false); lW.add(brand);
        JPanel cW = new JPanel(new GridBagLayout()); cW.setOpaque(false); cW.add(sCtr);
        JPanel rW = new JPanel(new GridBagLayout()); rW.setOpaque(false); rW.add(right);
        bar.add(lW, BorderLayout.WEST); bar.add(cW, BorderLayout.CENTER); bar.add(rW, BorderLayout.EAST);
        return bar;
    }

    private JPanel buildUserPill() {
        JPanel pill = new JPanel(new FlowLayout(FlowLayout.LEFT,8,0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255,255,255,16));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),getHeight(),getHeight());
                g2.setColor(new Color(255,255,255,28)); g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,getHeight(),getHeight());
            }
        };
        pill.setOpaque(false); pill.setPreferredSize(new Dimension(145,36));
        pill.setBorder(new EmptyBorder(0,4,0,8));
        JLabel av = new JLabel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0,0,ORG_LT,getWidth(),getHeight(),ORG));
                g2.fill(new Ellipse2D.Float(0,0,getWidth(),getHeight()));
                String ini = currentUserName.length()>=2
                    ?(""+currentUserName.charAt(0)+currentUserName.charAt(1)).toUpperCase()
                    :currentUserName.substring(0,1).toUpperCase();
                g2.setFont(new Font("Segoe UI",Font.BOLD,10)); g2.setColor(Color.WHITE);
                FontMetrics fm=g2.getFontMetrics();
                g2.drawString(ini,(getWidth()-fm.stringWidth(ini))/2,(getHeight()+fm.getAscent()-fm.getDescent())/2);
            }
            @Override public Dimension getPreferredSize(){return new Dimension(24,24);}
        };
        av.setOpaque(false);
        String first=currentUserName.contains(" ")?currentUserName.substring(0,currentUserName.indexOf(" ")):currentUserName;
        JLabel nm=new JLabel(first); nm.setFont(FO); nm.setForeground(new Color(230,220,205));
        pill.add(av); pill.add(nm);
        return pill;
    }

    // ── Hero band ─────────────────────────────────────────────────────────────
    private JPanel buildHeroBand() {
        JPanel outer = new JPanel(new BorderLayout()); outer.setOpaque(false);

        JPanel hero = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(HDR_R); g2.fillRect(0,0,getWidth(),getHeight());
                g2.setColor(new Color(234,88,12,10));
                for(int x=-100;x<getWidth()+200;x+=55){
                    int[] xp={x,x+38,x+38+getHeight(),x+getHeight()};
                    int[] yp={0,0,getHeight(),getHeight()};
                    g2.fillPolygon(xp,yp,4);
                }
            }
        };
        hero.setOpaque(false); hero.setBorder(new EmptyBorder(20,32,18,32));

        // Greet
        JPanel greet = new JPanel();
        greet.setLayout(new BoxLayout(greet, BoxLayout.Y_AXIS)); greet.setOpaque(false);
        JLabel tag = new JLabel("STORE DASHBOARD"); tag.setFont(FM);
        tag.setForeground(new Color(234,88,12,170)); tag.setAlignmentX(LEFT_ALIGNMENT);
        JLabel hello = new JLabel("Welcome, " + currentUserName); hello.setFont(FH);
        hello.setForeground(Color.WHITE); hello.setAlignmentX(LEFT_ALIGNMENT);
        JLabel sub = new JLabel(new SimpleDateFormat("EEEE, MMMM d, yyyy").format(new Date()) + "  \u00B7  Hulu Market");
        sub.setFont(FS); sub.setForeground(new Color(120,100,75)); sub.setAlignmentX(LEFT_ALIGNMENT);
        greet.add(tag); greet.add(Box.createRigidArea(new Dimension(0,6)));
        greet.add(hello); greet.add(Box.createRigidArea(new Dimension(0,4))); greet.add(sub);

        // Tiles
        JPanel tiles = new JPanel(new GridLayout(1,3,0,0));
        tiles.setOpaque(false); tiles.setPreferredSize(new Dimension(390,0));
        tiles.add(heroTile("Products","SELECT COUNT(*) FROM products",ORG_LT,"In catalog"));
        tiles.add(heroTile("My Orders","SELECT COUNT(*) FROM orders WHERE user_id="+currentUserId,new Color(100,200,140),"Placed"));
        tiles.add(heroTile("Deposits","SELECT COUNT(*) FROM deposits WHERE user_id="+currentUserId,new Color(130,160,255),"Submitted"));

        hero.add(greet, BorderLayout.WEST); hero.add(tiles, BorderLayout.EAST);

        // Orange bottom rule
        JPanel rule = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0,0,ORG,(float)(getWidth()*0.55f),0,new Color(234,88,12,0)));
                g2.fillRect(0,0,getWidth(),getHeight());
            }
        };
        rule.setOpaque(false); rule.setPreferredSize(new Dimension(0,3));
        outer.add(hero, BorderLayout.CENTER); outer.add(rule, BorderLayout.SOUTH);
        return outer;
    }

    private JPanel heroTile(String label, String query, Color accent, String sub) {
        JPanel tile = new JPanel(new BorderLayout(0,4)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(new Color(255,255,255,7)); g2.fillRect(0,0,getWidth(),getHeight());
                g2.setColor(new Color(255,255,255,18)); g2.drawLine(0,0,0,getHeight());
            }
        };
        tile.setOpaque(false); tile.setBorder(new EmptyBorder(10,22,12,22));
        JLabel num = new JLabel("0"); num.setFont(new Font("Georgia",Font.BOLD,28)); num.setForeground(accent);
        try(Connection con=DBConnection.getConnection(); Statement st=con.createStatement();
            ResultSet rs=st.executeQuery(query)){
            if(rs.next()&&rs.getString(1)!=null) num.setText(rs.getString(1));
        } catch(Exception ignored){}
        JPanel bot = new JPanel(); bot.setLayout(new BoxLayout(bot,BoxLayout.Y_AXIS)); bot.setOpaque(false);
        JLabel lbl=new JLabel(label); lbl.setFont(FO); lbl.setForeground(new Color(190,175,150));
        JLabel slbl=new JLabel(sub); slbl.setFont(FM); slbl.setForeground(new Color(100,85,65));
        bot.add(lbl); bot.add(slbl);
        tile.add(num, BorderLayout.NORTH); tile.add(bot, BorderLayout.SOUTH);
        return tile;
    }

    // ── Nav strip ─────────────────────────────────────────────────────────────
    private JPanel buildNavStrip() {
        JPanel nav = new JPanel(new FlowLayout(FlowLayout.LEFT,0,0)) {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(CARD); g.fillRect(0,0,getWidth(),getHeight());
                g.setColor(BORDER); g.fillRect(0,getHeight()-1,getWidth(),1);
            }
        };
        nav.setOpaque(false); nav.setPreferredSize(new Dimension(0,46));
        nav.setBorder(new EmptyBorder(0,32,0,32));
        final JButton[] active={null};
        JButton bAll=navBtn("All Products"), bOrders=navBtn("My Orders"), bDep=navBtn("Deposit Funds");
        bAll.addActionListener(e->{setAct(active,bAll); loadProducts("");});
        bOrders.addActionListener(e->{setAct(active,bOrders); showHistoryDialog();});
        bDep.addActionListener(e->{setAct(active,bDep); handleDeposit();});
        nav.add(bAll); nav.add(bOrders); nav.add(bDep);
        SwingUtilities.invokeLater(()->{ active[0]=bAll; bAll.putClientProperty("on",true); bAll.repaint(); });
        return nav;
    }

    private JButton navBtn(String label) {
        JButton btn = new JButton(label) {
            boolean hov=false;
            {addMouseListener(new MouseAdapter(){
                public void mouseEntered(MouseEvent e){hov=true;repaint();}
                public void mouseExited(MouseEvent e){hov=false;repaint();}
            });}
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g;
                Boolean on=(Boolean)getClientProperty("on");
                if(Boolean.TRUE.equals(on)){
                    g2.setColor(ORG); g2.fillRect(0,getHeight()-3,getWidth(),3);
                    setForeground(ORG);
                } else if(hov){
                    g2.setColor(ORG_WASH); g2.fillRect(0,0,getWidth(),getHeight()-1);
                    setForeground(ORG);
                } else { setForeground(TXT_MUT); }
                super.paintComponent(g2);
            }
        };
        btn.setFont(FO); btn.setForeground(TXT_MUT);
        btn.setContentAreaFilled(false); btn.setBorderPainted(false); btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(12,22,12,22));
        return btn;
    }

    private void setAct(JButton[] arr, JButton t) {
        if(arr[0]!=null){arr[0].putClientProperty("on",false);arr[0].repaint();}
        arr[0]=t; t.putClientProperty("on",true); t.repaint();
    }

    // ════════════════ BODY ════════════════════════════════════════════════════
    private JScrollPane buildBody() {
        JPanel body = new JPanel(new BorderLayout()); body.setBackground(BG);

        // Toolbar
        JPanel tb = new JPanel(new BorderLayout());
        tb.setBackground(CARD);
        tb.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,1,0,BORDER),
            new EmptyBorder(14,32,14,32)));
        JLabel stitle = new JLabel("Discover Products"); stitle.setFont(FT); stitle.setForeground(TXT);

        JPanel ms = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG2); g2.fillRoundRect(0,0,getWidth(),getHeight(),8,8);
                g2.setColor(BORDER); g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,8,8);
            }
        };
        ms.setOpaque(false); ms.setPreferredSize(new Dimension(280,38));
        JTextField msF=new JTextField(); msF.setFont(FP); msF.setForeground(TXT);
        msF.setOpaque(false); msF.setBackground(new Color(0,0,0,0));
        msF.setBorder(new EmptyBorder(0,12,0,0)); msF.setCaretColor(ORG);
        msF.addActionListener(e->loadProducts(msF.getText().trim()));
        JButton msBtn=solidBtn("Go",ORG); msBtn.setPreferredSize(new Dimension(44,38));
        msBtn.addActionListener(e->loadProducts(msF.getText().trim()));
        ms.add(msF,BorderLayout.CENTER); ms.add(msBtn,BorderLayout.EAST);
        tb.add(stitle,BorderLayout.WEST); tb.add(ms,BorderLayout.EAST);

        productGrid = new JPanel(new GridLayout(0,4,20,20));
        productGrid.setBackground(BG);
        productGrid.setBorder(new EmptyBorder(26,32,40,32));
        body.add(tb,BorderLayout.NORTH); body.add(productGrid,BorderLayout.CENTER);

        JScrollPane scroll=new JScrollPane(body);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(20);
        scroll.getViewport().setBackground(BG);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        return scroll;
    }

    // ════════════════ PRODUCT CARD ════════════════════════════════════════════
    private JPanel createProductCard(Product p) {
        final boolean[] hov={false};
        JPanel card = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                if(hov[0]){g2.setColor(new Color(234,88,12,20));g2.fillRoundRect(3,5,getWidth()-3,getHeight()-5,16,16);}
                else{g2.setColor(SHADOW);g2.fillRoundRect(2,3,getWidth()-2,getHeight()-3,16,16);}
                g2.setColor(CARD); g2.fillRoundRect(0,0,getWidth()-2,getHeight()-3,16,16);
                if(hov[0]){g2.setColor(ORG);g2.setStroke(new BasicStroke(1.6f));g2.fillRoundRect(0,0,getWidth()-2,4,4,4);}
                else{g2.setColor(BORDER);g2.setStroke(new BasicStroke(1f));}
                g2.drawRoundRect(0,0,getWidth()-3,getHeight()-4,16,16);
            }
        };
        card.setOpaque(false); card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.addMouseListener(new MouseAdapter(){
            public void mouseEntered(MouseEvent e){hov[0]=true;card.repaint();}
            public void mouseExited(MouseEvent e){hov[0]=false;card.repaint();}
        });

        // Image zone
        JPanel imgZ = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0,0,new Color(255,248,240),0,getHeight(),ORG_WASH));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),14,14);
                g2.fillRect(0,getHeight()-14,getWidth(),14);
            }
        };
        imgZ.setOpaque(false); imgZ.setPreferredSize(new Dimension(0,155));
        imgZ.setBorder(new EmptyBorder(12,12,12,12));
        JLabel imgL=new JLabel(); imgL.setHorizontalAlignment(JLabel.CENTER); imgL.setVerticalAlignment(JLabel.CENTER);
        if(p.img!=null&&!p.img.isEmpty()&&new File(p.img).exists()){
            try{imgL.setIcon(new ImageIcon(new ImageIcon(p.img).getImage().getScaledInstance(155,130,Image.SCALE_SMOOTH)));}
            catch(Exception e){imgL.setText("No Image");imgL.setFont(FS);imgL.setForeground(TXT_MUT);}
        } else {imgL.setText("No Image");imgL.setFont(FS);imgL.setForeground(TXT_MUT);}
        imgZ.add(imgL);

        // Info
        JPanel info=new JPanel(); info.setLayout(new BoxLayout(info,BoxLayout.Y_AXIS));
        info.setOpaque(false); info.setBorder(new EmptyBorder(10,14,4,14));
        JLabel nmL=new JLabel("<html>"+esc(p.name)+"</html>"); nmL.setFont(FC); nmL.setForeground(TXT); nmL.setAlignmentX(LEFT_ALIGNMENT);
        String sd=p.desc.length()>55?p.desc.substring(0,53)+"...":p.desc;
        JLabel descL=new JLabel("<html><body style='width:150px;color:#8C7A5A;font-size:11px'>"+esc(sd)+"</body></html>");
        descL.setAlignmentX(LEFT_ALIGNMENT);

        JPanel prRow=new JPanel(new BorderLayout()); prRow.setOpaque(false);
        prRow.setAlignmentX(LEFT_ALIGNMENT); prRow.setMaximumSize(new Dimension(Integer.MAX_VALUE,30));
        JLabel prL=new JLabel("Br "+String.format("%,.2f",p.price)); prL.setFont(FN); prL.setForeground(ORG);
        boolean inS=p.stock>0;
        JLabel stBadge=new JLabel(inS?"In Stock":"Out");
        stBadge.setFont(FM); stBadge.setForeground(inS?GREEN:RED);
        stBadge.setBackground(inS?new Color(220,252,231):new Color(254,226,226)); stBadge.setOpaque(true);
        stBadge.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(inS?new Color(134,239,172):new Color(252,165,165),1,true),
            new EmptyBorder(2,7,2,7)));
        prRow.add(prL,BorderLayout.WEST); prRow.add(stBadge,BorderLayout.EAST);
        info.add(nmL); info.add(Box.createRigidArea(new Dimension(0,4)));
        info.add(descL); info.add(Box.createRigidArea(new Dimension(0,8))); info.add(prRow);

        // Add button
        JButton addBtn=new JButton(inS?"Add to Cart":"Out of Stock"){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                if(!isEnabled()){g2.setColor(BG2);g2.fillRect(0,0,getWidth(),getHeight());}
                else if(getModel().isRollover()){g2.setColor(ORG);g2.fillRect(0,0,getWidth(),getHeight());setForeground(Color.WHITE);}
                else{g2.setColor(ORG_WASH);g2.fillRect(0,0,getWidth(),getHeight());setForeground(ORG);}
                super.paintComponent(g2);
            }
        };
        addBtn.setEnabled(inS); addBtn.setFont(FO); addBtn.setForeground(inS?ORG:TXT_MUT);
        addBtn.setContentAreaFilled(false); addBtn.setBorderPainted(false); addBtn.setFocusPainted(false);
        addBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addBtn.setPreferredSize(new Dimension(0,42));
        addBtn.setBorder(BorderFactory.createMatteBorder(1,0,0,0,BORDER));
        addBtn.addActionListener(e->{cartItems.add(p);updateCart();
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(UserDashboard.this),
                p.name+" added to cart.","Added",JOptionPane.INFORMATION_MESSAGE);});

        card.add(imgZ,BorderLayout.NORTH); card.add(info,BorderLayout.CENTER); card.add(addBtn,BorderLayout.SOUTH);
        return card;
    }

    // ════════════════ CART DIALOG ═════════════════════════════════════════════
    private void openCartDetails() {
        if(cartItems.isEmpty()){JOptionPane.showMessageDialog(this,"Your cart is empty.","Cart",JOptionPane.INFORMATION_MESSAGE);return;}
        JDialog dlg=new JDialog((Frame)SwingUtilities.getWindowAncestor(this),"Shopping Cart",true);
        dlg.setSize(540,580); dlg.setLocationRelativeTo(this);
        JPanel root=new JPanel(new BorderLayout()); root.setBackground(BG);

        JPanel dHdr=new JPanel(new BorderLayout()){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g;
                g2.setPaint(new GradientPaint(0,0,HDR_L,getWidth(),0,HDR_R));g2.fillRect(0,0,getWidth(),getHeight());
                g2.setColor(ORG);g2.fillRect(0,getHeight()-3,getWidth(),3);
            }
        };
        dHdr.setOpaque(false); dHdr.setBorder(new EmptyBorder(14,22,14,22));
        JLabel dT=new JLabel("Shopping Cart  ("+cartItems.size()+" items)");
        dT.setFont(new Font("Georgia",Font.BOLD,17)); dT.setForeground(Color.WHITE); dHdr.add(dT);

        JPanel list=new JPanel(); list.setLayout(new BoxLayout(list,BoxLayout.Y_AXIS)); list.setBackground(BG);
        final double[] tot={0};
        for(Product p:new ArrayList<>(cartItems)){
            tot[0]+=p.price;
            JPanel row=new JPanel(new BorderLayout(12,0)){
                @Override protected void paintComponent(Graphics g){
                    Graphics2D g2=(Graphics2D)g;
                    g2.setColor(CARD);g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10);
                    g2.setColor(BORDER);g2.setStroke(new BasicStroke(1f));
                    g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,10,10);
                }
            };
            row.setOpaque(false); row.setBorder(new EmptyBorder(10,14,10,14));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE,72));
            JLabel thumb=new JLabel(); thumb.setPreferredSize(new Dimension(52,48));
            thumb.setHorizontalAlignment(JLabel.CENTER);
            thumb.setBackground(ORG_WASH); thumb.setOpaque(true); thumb.setBorder(BorderFactory.createLineBorder(BORDER));
            if(p.img!=null&&!p.img.isEmpty()&&new File(p.img).exists()){
                try{thumb.setIcon(new ImageIcon(new ImageIcon(p.img).getImage().getScaledInstance(48,44,Image.SCALE_SMOOTH)));}
                catch(Exception ignored){}
            } else {thumb.setText("IMG");thumb.setFont(FM);thumb.setForeground(TXT_MUT);}
            JPanel mid=new JPanel(new GridLayout(2,1,0,2)); mid.setOpaque(false);
            JLabel nl=new JLabel(p.name); nl.setFont(FO); nl.setForeground(TXT);
            JLabel pl=new JLabel("Br "+String.format("%,.2f",p.price)); pl.setFont(FP); pl.setForeground(ORG);
            mid.add(nl); mid.add(pl);
            JButton rm=new JButton("Remove"){
                @Override protected void paintComponent(Graphics g){
                    Graphics2D g2=(Graphics2D)g;
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                    if(getModel().isRollover()){g2.setColor(new Color(220,38,38,18));g2.fillRoundRect(0,0,getWidth(),getHeight(),6,6);}
                    super.paintComponent(g2);
                }
            };
            rm.setFont(FS);rm.setForeground(RED);rm.setContentAreaFilled(false);rm.setBorderPainted(false);
            rm.setFocusPainted(false);rm.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            rm.addActionListener(e->{cartItems.remove(p);updateCart();dlg.dispose();openCartDetails();});
            row.add(thumb,BorderLayout.WEST);row.add(mid,BorderLayout.CENTER);row.add(rm,BorderLayout.EAST);
            list.add(row);list.add(Box.createRigidArea(new Dimension(0,7)));
        }
        JScrollPane sc=new JScrollPane(list); sc.setBorder(null); sc.getViewport().setBackground(BG);

        JPanel foot=new JPanel(new BorderLayout(0,10)); foot.setBackground(BG);
        foot.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1,0,0,0,BORDER),new EmptyBorder(14,22,18,22)));
        JPanel tRow=new JPanel(new BorderLayout()); tRow.setBackground(BG);
        JLabel tL=new JLabel("Order Total"); tL.setFont(FL); tL.setForeground(TXT_MUT);
        JLabel tV=new JLabel("Br "+String.format("%,.2f",tot[0]));
        tV.setFont(new Font("Georgia",Font.BOLD,24)); tV.setForeground(ORG);
        tRow.add(tL,BorderLayout.WEST); tRow.add(tV,BorderLayout.EAST);
        JButton chk=solidGradBtn("Confirm Purchase");
        chk.setPreferredSize(new Dimension(0,46));
        double ft=tot[0]; chk.addActionListener(e->{dlg.dispose();placeOrder(ft);});
        foot.add(tRow,BorderLayout.NORTH); foot.add(chk,BorderLayout.SOUTH);

        root.add(dHdr,BorderLayout.NORTH); root.add(sc,BorderLayout.CENTER); root.add(foot,BorderLayout.SOUTH);
        dlg.add(root); dlg.setVisible(true);
    }

    // ════════════════ HISTORY ═════════════════════════════════════════════════
    private void showHistoryDialog() {
        JDialog dlg=new JDialog((Frame)SwingUtilities.getWindowAncestor(this),"Transaction History",true);
        dlg.setSize(700,480); dlg.setLocationRelativeTo(this);
        JPanel root=new JPanel(new BorderLayout()); root.setBackground(BG);
        JPanel hB=darkHdrBand("Transaction History");
        JTabbedPane tabs=new JTabbedPane(); tabs.setFont(FO); tabs.setBackground(BG);
        DefaultTableModel om=new DefaultTableModel(new String[]{"Order ID","Amount","Status","Date"},0){public boolean isCellEditable(int r,int c){return false;}};
        loadUT(om,"SELECT order_id,total_amount,status,created_at FROM orders WHERE user_id=? ORDER BY created_at DESC");
        tabs.addTab("My Purchases",styledSP(om));
        DefaultTableModel dm=new DefaultTableModel(new String[]{"Ref ID","Amount","Status","Date"},0){public boolean isCellEditable(int r,int c){return false;}};
        loadUT(dm,"SELECT deposit_id,amount,status,request_date FROM deposits WHERE user_id=? ORDER BY request_date DESC");
        tabs.addTab("Deposit History",styledSP(dm));
        JButton cl=solidBtn("Close",ORG); cl.setForeground(Color.WHITE);
        cl.setPreferredSize(new Dimension(100,34)); cl.addActionListener(e->dlg.dispose());
        JPanel ft=new JPanel(new FlowLayout(FlowLayout.RIGHT)); ft.setBackground(BG); ft.add(cl);
        root.add(hB,BorderLayout.NORTH); root.add(tabs,BorderLayout.CENTER); root.add(ft,BorderLayout.SOUTH);
        dlg.add(root); dlg.setVisible(true);
    }

    // ════════════════ DEPOSIT ═════════════════════════════════════════════════
    private void handleDeposit() {
        JDialog dlg=new JDialog((Frame)SwingUtilities.getWindowAncestor(this),"Deposit Funds",true);
        dlg.setSize(380,270); dlg.setLocationRelativeTo(this);
        JPanel root=new JPanel(new BorderLayout()); root.setBackground(BG);
        root.add(darkHdrBand("Deposit Funds"),BorderLayout.NORTH);
        JPanel body=new JPanel(); body.setLayout(new BoxLayout(body,BoxLayout.Y_AXIS));
        body.setBackground(BG); body.setBorder(new EmptyBorder(22,28,22,28));
        JLabel aL=new JLabel("Amount (Br)"); aL.setFont(FL); aL.setForeground(TXT_MED); aL.setAlignmentX(LEFT_ALIGNMENT);
        JTextField aF=new JTextField(); aF.setFont(new Font("Georgia",Font.PLAIN,16));
        aF.setForeground(TXT);aF.setBackground(CARD);aF.setCaretColor(ORG);
        aF.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER),BorderFactory.createEmptyBorder(7,11,7,11)));
        aF.setMaximumSize(new Dimension(Integer.MAX_VALUE,40)); aF.setAlignmentX(LEFT_ALIGNMENT);
        JLabel note=new JLabel("Minimum: Br 10.00"); note.setFont(FS); note.setForeground(TXT_MUT); note.setAlignmentX(LEFT_ALIGNMENT);
        JButton sub=solidBtn("Submit Request",ORG); sub.setForeground(Color.WHITE);
        sub.setMaximumSize(new Dimension(Integer.MAX_VALUE,42)); sub.setAlignmentX(LEFT_ALIGNMENT);
        sub.addActionListener(e->{
            try{
                double amt=Double.parseDouble(aF.getText().trim());
                if(amt<10){JOptionPane.showMessageDialog(dlg,"Minimum is Br 10.");return;}
                try(Connection con=DBConnection.getConnection();
                    PreparedStatement ps=con.prepareStatement("INSERT INTO deposits(user_id,amount,status) VALUES(?,?,'Pending')")){
                    ps.setInt(1,currentUserId);ps.setDouble(2,amt);ps.executeUpdate();
                    JOptionPane.showMessageDialog(dlg,"Deposit of Br "+String.format("%,.2f",amt)+" submitted.\nAwaiting admin approval.");
                    dlg.dispose();
                }
            } catch(NumberFormatException ex){JOptionPane.showMessageDialog(dlg,"Please enter a valid number.");}
            catch(Exception ex){JOptionPane.showMessageDialog(dlg,"Error: "+ex.getMessage());}
        });
        body.add(aL);body.add(Box.createRigidArea(new Dimension(0,7)));body.add(aF);
        body.add(Box.createRigidArea(new Dimension(0,5)));body.add(note);
        body.add(Box.createRigidArea(new Dimension(0,18)));body.add(sub);
        root.add(body,BorderLayout.CENTER); dlg.add(root); dlg.setVisible(true);
    }

    // ════════════════ PLACE ORDER ═════════════════════════════════════════════
    private void placeOrder(double total) {
        if(total>userBalance){
            JOptionPane.showMessageDialog(this,"Insufficient balance.\nTotal: Br "+String.format("%,.2f",total)+"\nBalance: Br "+String.format("%,.2f",userBalance),"Payment Failed",JOptionPane.ERROR_MESSAGE);
            return;
        }
        if(JOptionPane.showConfirmDialog(this,"Confirm payment of Br "+String.format("%,.2f",total)+"?","Confirm",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION) return;
        try(Connection con=DBConnection.getConnection()){
            con.setAutoCommit(false);
            PreparedStatement p1=con.prepareStatement("UPDATE users SET balance=balance-? WHERE user_id=?");
            p1.setDouble(1,total);p1.setInt(2,currentUserId);
            if(p1.executeUpdate()>0){
                PreparedStatement p2=con.prepareStatement("INSERT INTO orders(user_id,total_amount,status) VALUES(?,?,'Paid')");
                p2.setInt(1,currentUserId);p2.setDouble(2,total);p2.executeUpdate();con.commit();
                cartItems.clear();updateCart();refreshBalance();loadProducts("");
                JOptionPane.showMessageDialog(this,"Order placed. Thank you!","Success",JOptionPane.INFORMATION_MESSAGE);
            }
        } catch(Exception e){e.printStackTrace();}
    }

    // ════════════════ HELPERS ═════════════════════════════════════════════════
    private void loadProducts(String q) {
        productGrid.removeAll();
        try(Connection con=DBConnection.getConnection()){
            String sql=q.isEmpty()?"SELECT * FROM products ORDER BY product_name"
                :"SELECT * FROM products WHERE product_name LIKE ? OR description LIKE ? ORDER BY product_name";
            PreparedStatement ps=con.prepareStatement(sql);
            if(!q.isEmpty()){ps.setString(1,"%"+q+"%");ps.setString(2,"%"+q+"%");}
            ResultSet rs=ps.executeQuery(); int cnt=0;
            while(rs.next()){
                productGrid.add(createProductCard(new Product(
                    rs.getInt("product_id"),rs.getString("product_name"),
                    rs.getDouble("price"),rs.getString("description"),
                    rs.getString("image_path"),rs.getInt("stock_qty"))));
                cnt++;
            }
            if(cnt==0){
                JLabel nl=new JLabel("No products found."); nl.setFont(FT); nl.setForeground(TXT_MUT);
                nl.setHorizontalAlignment(JLabel.CENTER);
                productGrid.setLayout(new BorderLayout()); productGrid.add(nl,BorderLayout.CENTER);
            }
        } catch(Exception e){e.printStackTrace();}
        productGrid.revalidate(); productGrid.repaint();
    }

    public void refreshBalance() {
        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement("SELECT balance FROM users WHERE user_id=?")){
            ps.setInt(1,currentUserId); ResultSet rs=ps.executeQuery();
            if(rs.next()){userBalance=rs.getDouble("balance");
                if(balanceLabel!=null) balanceLabel.setText("Br "+String.format("%,.2f",userBalance));}
        } catch(Exception e){e.printStackTrace();}
    }

    private void updateCart() {
        int n=cartItems.size();
        if(cartBtn!=null) cartBtn.setText("Cart ("+n+")");
    }

    private void loadUT(DefaultTableModel m, String sql) {
        try(Connection con=DBConnection.getConnection(); PreparedStatement ps=con.prepareStatement(sql)){
            ps.setInt(1,currentUserId); ResultSet rs=ps.executeQuery();
            int n=rs.getMetaData().getColumnCount();
            while(rs.next()){Object[] row=new Object[n];for(int i=0;i<n;i++)row[i]=rs.getObject(i+1);m.addRow(row);}
        } catch(Exception e){e.printStackTrace();}
    }

    private JScrollPane styledSP(DefaultTableModel model) {
        JTable t=new JTable(model); t.setFont(FP); t.setForeground(TXT);
        t.setRowHeight(38); t.setShowGrid(false); t.setShowHorizontalLines(true);
        t.setGridColor(BORDER); t.setBackground(CARD);
        t.setSelectionBackground(ORG_WASH); t.setSelectionForeground(TXT); t.setFillsViewportHeight(true);
        JTableHeader th=t.getTableHeader(); th.setFont(FL); th.setBackground(BG2); th.setForeground(TXT_MUT);
        th.setPreferredSize(new Dimension(th.getWidth(),38));
        th.setBorder(BorderFactory.createMatteBorder(0,0,1,0,BORDER));
        t.setDefaultRenderer(Object.class,new DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable tbl,Object val,boolean sel,boolean foc,int row,int col){
                super.getTableCellRendererComponent(tbl,val,sel,foc,row,col);
                setFont(FP); setBorder(new EmptyBorder(0,12,0,12));
                setBackground(sel?ORG_WASH:(row%2==0?CARD:BG)); setForeground(TXT); return this;
            }
        });
        JScrollPane sp=new JScrollPane(t); sp.setBorder(BorderFactory.createLineBorder(BORDER));
        sp.getViewport().setBackground(CARD); return sp;
    }

    private JPanel darkHdrBand(String title) {
        JPanel p=new JPanel(new BorderLayout()){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g;
                g2.setPaint(new GradientPaint(0,0,HDR_L,getWidth(),0,HDR_R));g2.fillRect(0,0,getWidth(),getHeight());
                g2.setColor(ORG);g2.fillRect(0,getHeight()-3,getWidth(),3);
            }
        };
        p.setOpaque(false);p.setBorder(new EmptyBorder(14,22,14,22));
        JLabel l=new JLabel(title);l.setFont(new Font("Georgia",Font.BOLD,17));l.setForeground(Color.WHITE);
        p.add(l);return p;
    }

    private JButton solidBtn(String text, Color bg) {
        JButton btn=new JButton(text){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover()?bg.brighter():bg);
                g2.fillRoundRect(0,0,getWidth(),getHeight(),8,8);
                super.paintComponent(g2);
            }
        };
        btn.setFont(FO);btn.setContentAreaFilled(false);btn.setBorderPainted(false);
        btn.setFocusPainted(false);btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(9,18,9,18));return btn;
    }

    private JButton solidGradBtn(String text) {
        JButton btn=new JButton(text){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0,0,ORG_LT,getWidth(),0,ORG_DK));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10);
                super.paintComponent(g2);
            }
        };
        btn.setFont(new Font("Segoe UI",Font.BOLD,14));btn.setForeground(Color.WHITE);
        btn.setContentAreaFilled(false);btn.setBorderPainted(false);btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(12,20,12,20));return btn;
    }

    private JButton outlineBtn(String text, Color fg) {
        JButton btn=new JButton(text){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                if(getModel().isRollover()){g2.setColor(new Color(fg.getRed(),fg.getGreen(),fg.getBlue(),25));g2.fillRoundRect(0,0,getWidth(),getHeight(),8,8);}
                super.paintComponent(g2);
            }
        };
        btn.setFont(FO);btn.setForeground(fg);btn.setContentAreaFilled(false);btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(fg.getRed(),fg.getGreen(),fg.getBlue(),80),1),
            new EmptyBorder(6,14,6,14)));
        return btn;
    }

    private String esc(String s){
        if(s==null)return "";
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");
    }
}