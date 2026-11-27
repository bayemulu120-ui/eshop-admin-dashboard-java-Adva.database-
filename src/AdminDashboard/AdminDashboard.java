package AdminDashboard;

import DBConnection.DBConnection;
import AuthFrame.AuthFrame;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.sql.*;
import java.io.File;
import javax.swing.filechooser.FileNameExtensionFilter;

public class AdminDashboard extends JPanel {
    private JPanel contentPanel;
    private CardLayout contentLayout;
    private JButton activeMenuBtn = null;

    // ── Palette ───────────────────────────────────────────────────────────────
    private static final Color BG          = new Color(252, 250, 247);
    private static final Color BG2         = new Color(245, 242, 237);
    private static final Color CARD        = new Color(255, 255, 255);
    private static final Color SIDEBAR_BG  = new Color(24, 18, 10);
    private static final Color SIDEBAR_HV  = new Color(38, 30, 16);
    private static final Color BORDER_CLR  = new Color(230, 224, 215);
    private static final Color ORANGE      = new Color(234, 88, 12);
    private static final Color ORANGE_LT   = new Color(251, 146, 60);
    private static final Color ORANGE_WASH = new Color(255, 237, 213);
    private static final Color TEXT_PRI    = new Color(28, 22, 14);
    private static final Color TEXT_SEC    = new Color(120, 107, 88);
    private static final Color TEXT_SIDE   = new Color(170, 155, 130);
    private static final Color GREEN       = new Color(22, 163, 74);
    private static final Color RED         = new Color(220, 38, 38);
    private static final Color BLUE        = new Color(37, 99, 235);
    private static final Color AMBER       = new Color(202, 138, 4);
    private static final Color SHADOW      = new Color(0, 0, 0, 16);

    // ── Fonts ─────────────────────────────────────────────────────────────────
    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 24);
    private static final Font FONT_SEC   = new Font("Segoe UI", Font.BOLD, 16);
    private static final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD, 11);
    private static final Font FONT_BODY  = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BOLD  = new Font("Segoe UI", Font.BOLD, 13);

    public AdminDashboard() {
        setLayout(new BorderLayout());
        setBackground(BG);

        contentLayout = new CardLayout();
        contentPanel  = new JPanel(contentLayout);
        contentPanel.setBackground(BG);

        contentPanel.add(createOverviewPanel(),        "DASHBOARD");
        contentPanel.add(createManageProductsPanel(),  "PRODUCTS");
        contentPanel.add(createOrdersPanel(),          "ORDERS");
        contentPanel.add(createUsersPanel(),           "USERS");
        contentPanel.add(createDepositApprovalPanel(), "DEPOSITS");

        add(contentPanel, BorderLayout.CENTER);
        add(createSidebar(), BorderLayout.WEST);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  SIDEBAR
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel createSidebar() {
        JPanel sb = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(SIDEBAR_BG);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // Right accent stripe
                GradientPaint gp = new GradientPaint(0, 0, ORANGE, 0, getHeight(),
                    new Color(234, 88, 12, 0));
                g2.setPaint(gp);
                g2.fillRect(getWidth() - 3, 0, 3, getHeight());
            }
        };
        sb.setPreferredSize(new Dimension(238, 0));
        sb.setLayout(new BoxLayout(sb, BoxLayout.Y_AXIS));
        sb.setBorder(new EmptyBorder(28, 16, 28, 16));
        sb.setOpaque(false);

        // Brand
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        brand.setOpaque(false);
        brand.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        JPanel mark = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, ORANGE_LT, getWidth(), getHeight(), ORANGE);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 9, 9);
            }
        };
        mark.setPreferredSize(new Dimension(38, 38));
        mark.setOpaque(false);
        mark.setLayout(new BorderLayout());
        JLabel markLbl = new JLabel("E", SwingConstants.CENTER);
        markLbl.setFont(new Font("Segoe UI", Font.BOLD, 20));
        markLbl.setForeground(Color.WHITE);
        mark.add(markLbl);

        JPanel brandTxt = new JPanel(new GridLayout(2, 1));
        brandTxt.setOpaque(false);
        brandTxt.setBorder(new EmptyBorder(0, 11, 0, 0));
        JLabel bn = new JLabel("E-SHOP");
        bn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        bn.setForeground(Color.WHITE);
        JLabel br = new JLabel("Admin Console");
        br.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        br.setForeground(ORANGE_LT);
        brandTxt.add(bn); brandTxt.add(br);
        brand.add(mark); brand.add(brandTxt);

        sb.add(brand);
        sb.add(Box.createRigidArea(new Dimension(0, 26)));
        sb.add(sideDiv());
        sb.add(Box.createRigidArea(new Dimension(0, 16)));

        JLabel navLbl = new JLabel("NAVIGATION");
        navLbl.setFont(new Font("Segoe UI", Font.BOLD, 9));
        navLbl.setForeground(new Color(90, 75, 50));
        navLbl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 16));
        sb.add(navLbl);
        sb.add(Box.createRigidArea(new Dimension(0, 8)));

        Object[][] items = {
            {"Dashboard", "DASHBOARD", "D"},
            {"Products",  "PRODUCTS",  "P"},
            {"Orders",    "ORDERS",    "O"},
            {"Users",     "USERS",     "U"},
            {"Deposits",  "DEPOSITS",  "S"},
        };

        JButton firstBtn = null;
        for (Object[] item : items) {
            JButton btn = sideBtn((String)item[0], (String)item[1], (String)item[2]);
            if (firstBtn == null) firstBtn = btn;
            sb.add(btn);
            sb.add(Box.createRigidArea(new Dimension(0, 2)));
        }

        sb.add(Box.createVerticalGlue());
        sb.add(sideDiv());
        sb.add(Box.createRigidArea(new Dimension(0, 12)));

        JButton logout = sideBtn("Sign Out", "", "X");
        logout.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this,
                "Are you sure you want to sign out?", "Sign Out",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                SwingUtilities.getWindowAncestor(this).dispose();
                new AuthFrame().setVisible(true);
            }
        });
        sb.add(logout);

        if (firstBtn != null) firstBtn.doClick();
        return sb;
    }

    private JButton sideBtn(String label, String card, String abbr) {
        final Color[] accent = {card.isEmpty() ? RED : ORANGE};

        JButton btn = new JButton() {
            boolean hov = false;
            {
                setLayout(new BorderLayout(10, 0));
                setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
                setBorder(new EmptyBorder(9, 10, 9, 10));
                setContentAreaFilled(false); setBorderPainted(false); setFocusPainted(false);
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                setOpaque(false);

                // Icon badge
                JPanel badge = new JPanel() {
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        // Check if parent is JComponent before calling getClientProperty
        Boolean sel = false;
        if (getParent() instanceof JComponent) {
            sel = (Boolean) ((JComponent) getParent()).getClientProperty("sel");
        }
        g2.setColor(Boolean.TRUE.equals(sel) ? accent[0] : new Color(55, 44, 26));
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
    }
};
                badge.setPreferredSize(new Dimension(24, 24));
                badge.setOpaque(false);
                badge.setLayout(new BorderLayout());
                JLabel ic = new JLabel(abbr, SwingConstants.CENTER);
                ic.setFont(new Font("Segoe UI", Font.BOLD, 10));
                ic.setForeground(Color.WHITE);
                badge.add(ic);

                JLabel txt = new JLabel(label);
                txt.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                txt.setForeground(card.isEmpty() ? new Color(248, 113, 113) : TEXT_SIDE);

                add(badge, BorderLayout.WEST);
                add(txt,   BorderLayout.CENTER);

                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { hov = true; repaint(); }
                    public void mouseExited(MouseEvent e)  { hov = false; repaint(); }
                });

                if (!card.isEmpty()) {
                    addActionListener(e -> {
                        contentLayout.show(contentPanel, card);
                        if (activeMenuBtn != null) {
                            activeMenuBtn.putClientProperty("sel", false);
                            tintBtn(activeMenuBtn, false);
                        }
                        putClientProperty("sel", true);
                        tintBtn(this, true);
                        activeMenuBtn = this;
                        repaint();
                    });
                }
            }

            void tintBtn(JButton b, boolean on) {
                for (Component c : b.getComponents()) {
                    if (c instanceof JLabel) ((JLabel)c).setForeground(on ? Color.WHITE : TEXT_SIDE);
                }
                b.repaint();
            }

            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Boolean sel = (Boolean) getClientProperty("sel");
                if (Boolean.TRUE.equals(sel)) {
                    g2.setColor(new Color(234, 88, 12, 35));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 9, 9);
                    g2.setColor(ORANGE);
                    g2.fillRoundRect(0, 5, 3, getHeight() - 10, 3, 3);
                } else if (hov) {
                    g2.setColor(SIDEBAR_HV);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 9, 9);
                }
                super.paintComponent(g2);
            }
        };
        return btn;
    }

    private JSeparator sideDiv() {
        JSeparator s = new JSeparator();
        s.setForeground(new Color(50, 40, 22));
        s.setBackground(new Color(50, 40, 22));
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return s;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  OVERVIEW
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel createOverviewPanel() {
        JPanel main = new JPanel(new BorderLayout(0, 22));
        main.setBackground(BG);
        main.setBorder(new EmptyBorder(30, 30, 30, 30));

        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setOpaque(false);
        JLabel title = new JLabel("Dashboard Overview");
        title.setFont(FONT_TITLE); title.setForeground(TEXT_PRI);
        JLabel date = new JLabel(new java.text.SimpleDateFormat("EEEE, MMMM d, yyyy").format(new java.util.Date()));
        date.setFont(FONT_BODY); date.setForeground(TEXT_SEC);
        hdr.add(title, BorderLayout.WEST);
        hdr.add(date,  BorderLayout.EAST);

        JPanel cards = new JPanel(new GridLayout(1, 4, 16, 0));
        cards.setOpaque(false);
        cards.add(statCard("Total Revenue", "SELECT SUM(total_amount) FROM orders", "Br ", ORANGE));
        cards.add(statCard("Total Orders",  "SELECT COUNT(*) FROM orders",           "",    BLUE));
        cards.add(statCard("Customers",     "SELECT COUNT(*) FROM users",            "",    GREEN));
        cards.add(statCard("Products",      "SELECT COUNT(*) FROM products",         "",    AMBER));

        JPanel rec = new JPanel(new BorderLayout(0, 12));
        rec.setBackground(CARD);
        rec.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(BORDER_CLR, 1, 12), new EmptyBorder(20, 20, 20, 20)));
        rec.add(secTitle("Recent Orders"), BorderLayout.NORTH);

        String[] cols = {"Order ID", "User ID", "Amount (Br)", "Status", "Date"};
        DefaultTableModel dm = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable t = new JTable(dm);
        styleTable(t);
        t.getColumn("Status").setCellRenderer(statusRenderer());
        loadTableData(dm,
            "SELECT order_id,user_id,total_amount,status,created_at FROM orders ORDER BY created_at DESC LIMIT 8");
        rec.add(scroll(t), BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(0, 18));
        center.setOpaque(false);
        center.add(cards, BorderLayout.NORTH);
        center.add(rec,   BorderLayout.CENTER);

        main.add(hdr,    BorderLayout.NORTH);
        main.add(center, BorderLayout.CENTER);
        return main;
    }

    private JPanel statCard(String label, String query, String prefix, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 6)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(SHADOW);
                g2.fillRoundRect(2, 2, getWidth() - 2, getHeight() - 2, 14, 14);
                g2.setColor(CARD);
                g2.fillRoundRect(0, 0, getWidth() - 2, getHeight() - 2, 14, 14);
                // Top color bar
                GradientPaint gp = new GradientPaint(0, 0,
                    new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 210),
                    getWidth(), 0, new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 50));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth() - 2, 5, 4, 4);
                g2.setColor(BORDER_CLR);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 3, getHeight() - 3, 14, 14);
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel lbl = new JLabel(label);
        lbl.setFont(FONT_LABEL); lbl.setForeground(TEXT_SEC);

        JLabel val = new JLabel(prefix + "—");
        val.setFont(new Font("Segoe UI", Font.BOLD, 30));
        val.setForeground(accent);

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(query)) {
            if (rs.next() && rs.getString(1) != null)
                val.setText(prefix + rs.getString(1));
        } catch (Exception ignored) {}

        card.add(lbl, BorderLayout.NORTH);
        card.add(val, BorderLayout.CENTER);
        return card;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  PRODUCTS CRUD
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel createManageProductsPanel() {
        JPanel panel = new JPanel(new BorderLayout(18, 0));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(26, 26, 26, 26));

        // Form
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(296, 0));
        form.setBackground(CARD);
        form.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(BORDER_CLR, 1, 12),
            new EmptyBorder(22, 20, 22, 20)));

        JLabel ft = new JLabel("Add / Edit Product");
        ft.setFont(FONT_SEC); ft.setForeground(TEXT_PRI); ft.setAlignmentX(LEFT_ALIGNMENT);

        JTextField nameF  = lf();
        JTextField priceF = lf();
        JTextField stockF = lf();
        JTextField descF  = lf();

        JLabel imgFileLbl = new JLabel("No file selected");
        imgFileLbl.setFont(FONT_BODY); imgFileLbl.setForeground(TEXT_SEC);
        imgFileLbl.setAlignmentX(LEFT_ALIGNMENT);

        JLabel prevLbl = new JLabel("Preview", SwingConstants.CENTER);
        prevLbl.setFont(FONT_LABEL); prevLbl.setForeground(TEXT_SEC);
        prevLbl.setBackground(BG2); prevLbl.setOpaque(true);
        prevLbl.setBorder(BorderFactory.createLineBorder(BORDER_CLR));
        prevLbl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 108));
        prevLbl.setAlignmentX(LEFT_ALIGNMENT);

        final String[] imgP = {""};
        JButton pickImg = chip("Choose Image", TEXT_SEC);
        pickImg.setForeground(TEXT_PRI); pickImg.setAlignmentX(LEFT_ALIGNMENT);
        pickImg.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setFileFilter(new FileNameExtensionFilter("Images","jpg","jpeg","png","gif","bmp"));
            if (fc.showOpenDialog(panel) == JFileChooser.APPROVE_OPTION) {
                File f = fc.getSelectedFile();
                imgP[0] = f.getAbsolutePath();
                imgFileLbl.setText(f.getName());
                try {
                    prevLbl.setIcon(new ImageIcon(
                        new ImageIcon(f.getAbsolutePath()).getImage()
                            .getScaledInstance(220, 104, Image.SCALE_SMOOTH)));
                    prevLbl.setText("");
                } catch (Exception ex) { prevLbl.setText("Error"); }
            }
        });

        JButton btnSave  = fill("Save Product",  ORANGE);
        JButton btnClear = fill("Clear",          BG2);
        btnSave.setForeground(Color.WHITE);
        btnClear.setForeground(TEXT_PRI);
        btnSave.setAlignmentX(LEFT_ALIGNMENT);
        btnClear.setAlignmentX(LEFT_ALIGNMENT);
        btnSave.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnClear.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        fr(form, ft);
        form.add(Box.createRigidArea(new Dimension(0, 18)));
        fr(form, fl("Product Name")); fr(form, nameF);
        form.add(Box.createRigidArea(new Dimension(0, 9)));
        fr(form, fl("Price (Br)"));  fr(form, priceF);
        form.add(Box.createRigidArea(new Dimension(0, 9)));
        fr(form, fl("Stock Qty"));   fr(form, stockF);
        form.add(Box.createRigidArea(new Dimension(0, 9)));
        fr(form, fl("Description")); fr(form, descF);
        form.add(Box.createRigidArea(new Dimension(0, 14)));
        fr(form, fl("Image"));
        fr(form, pickImg);
        form.add(Box.createRigidArea(new Dimension(0, 5)));
        fr(form, imgFileLbl);
        form.add(Box.createRigidArea(new Dimension(0, 6)));
        fr(form, prevLbl);
        form.add(Box.createRigidArea(new Dimension(0, 18)));
        fr(form, btnSave);
        form.add(Box.createRigidArea(new Dimension(0, 6)));
        fr(form, btnClear);
        form.add(Box.createVerticalGlue());

        // Table
        String[] cols = {"ID", "Name", "Price (Br)", "Stock", "Description", "Image"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        styleTable(table);

        final int[] eId = {-1};

        btnSave.addActionListener(e -> {
            String nm = nameF.getText().trim(), pr = priceF.getText().trim(), st = stockF.getText().trim();
            if (nm.isEmpty() || pr.isEmpty()) { toast("Name and Price required!"); return; }
            try {
                if (eId[0] == -1) {
                    try (Connection con = DBConnection.getConnection();
                         PreparedStatement ps = con.prepareStatement(
                             "INSERT INTO products(product_name,price,stock_qty,description,image_path) VALUES(?,?,?,?,?)")) {
                        ps.setString(1,nm); ps.setDouble(2,Double.parseDouble(pr));
                        ps.setInt(3,st.isEmpty()?0:Integer.parseInt(st));
                        ps.setString(4,descF.getText().trim()); ps.setString(5,imgP[0]);
                        ps.executeUpdate(); toast("Product added.");
                    }
                } else {
                    try (Connection con = DBConnection.getConnection();
                         PreparedStatement ps = con.prepareStatement(
                             "UPDATE products SET product_name=?,price=?,stock_qty=?,description=?,image_path=? WHERE product_id=?")) {
                        ps.setString(1,nm); ps.setDouble(2,Double.parseDouble(pr));
                        ps.setInt(3,st.isEmpty()?0:Integer.parseInt(st));
                        ps.setString(4,descF.getText().trim()); ps.setString(5,imgP[0]);
                        ps.setInt(6,eId[0]); ps.executeUpdate(); toast("Updated.");
                    }
                    eId[0] = -1; btnSave.setText("Save Product");
                }
                rlProducts(model);
                clrForm(nameF, priceF, stockF, descF, imgFileLbl, prevLbl, imgP);
            } catch (Exception ex) { JOptionPane.showMessageDialog(panel,"Error: "+ex.getMessage()); }
        });

        btnClear.addActionListener(e -> {
            eId[0]=-1; btnSave.setText("Save Product");
            clrForm(nameF, priceF, stockF, descF, imgFileLbl, prevLbl, imgP);
        });

        JButton btnEdit   = chip("Edit",   ORANGE);
        JButton btnDel    = chip("Delete", RED);
        JButton btnRef    = chip("Refresh",TEXT_SEC);

        btnEdit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { toast("Select a product."); return; }
            eId[0] = (int) model.getValueAt(row, 0);
            nameF.setText(model.getValueAt(row,1).toString());
            priceF.setText(model.getValueAt(row,2).toString());
            stockF.setText(model.getValueAt(row,3).toString());
            Object d = model.getValueAt(row,4); descF.setText(d!=null?d.toString():"");
            Object ip = model.getValueAt(row,5); imgP[0]=ip!=null?ip.toString():"";
            imgFileLbl.setText(imgP[0].isEmpty()?"No file":new File(imgP[0]).getName());
            if (!imgP[0].isEmpty()&&new File(imgP[0]).exists()) {
                prevLbl.setIcon(new ImageIcon(new ImageIcon(imgP[0]).getImage().getScaledInstance(220,104,Image.SCALE_SMOOTH)));
                prevLbl.setText("");
            }
            btnSave.setText("Update Product");
        });

        btnDel.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { toast("Select a product."); return; }
            int id = (int) model.getValueAt(row, 0);
            if (JOptionPane.showConfirmDialog(panel,"Delete this product?","Confirm",
                JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION) {
                execSQL("DELETE FROM products WHERE product_id=?", id);
                rlProducts(model);
            }
        });
        btnRef.addActionListener(e -> rlProducts(model));

        JPanel toolbar = chips(btnEdit, btnDel, btnRef);
        JPanel tableCard = tc("Product Catalog", scroll(table), toolbar);
        panel.add(form,      BorderLayout.WEST);
        panel.add(tableCard, BorderLayout.CENTER);
        rlProducts(model);
        return panel;
    }

    private void rlProducts(DefaultTableModel m) {
        loadTableData(m,"SELECT product_id,product_name,price,stock_qty,description,image_path FROM products");
    }

    private void clrForm(JTextField n, JTextField p, JTextField s, JTextField d,
                          JLabel il, JLabel pl, String[] ip) {
        n.setText(""); p.setText(""); s.setText(""); d.setText("");
        il.setText("No file selected"); pl.setIcon(null); pl.setText("Preview"); ip[0]="";
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  ORDERS
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel createOrdersPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 18));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(26, 26, 26, 26));
        panel.add(pg("Order Management"), BorderLayout.NORTH);

        String[] cols = {"Order ID","User ID","Amount (Br)","Status","Date"};
        DefaultTableModel model = new DefaultTableModel(cols,0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        styleTable(table);
        table.getColumn("Status").setCellRenderer(statusRenderer());

        String[] statuses = {"Pending","Paid","Shipped","Delivered","Cancelled"};
        JComboBox<String> combo = lcb(statuses);
        JLabel comboLbl = new JLabel("Set Status:");
        comboLbl.setFont(FONT_BODY); comboLbl.setForeground(TEXT_SEC);

        JButton btnUpd = chip("Update Status", GREEN);
        JButton btnView = chip("View Items",   ORANGE);
        JButton btnRef  = chip("Refresh",      TEXT_SEC);

        btnUpd.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row<0) { toast("Select an order."); return; }
            execSQL("UPDATE orders SET status=? WHERE order_id=?",
                combo.getSelectedItem(), (int)model.getValueAt(row,0));
            loadTableData(model,"SELECT order_id,user_id,total_amount,status,created_at FROM orders ORDER BY created_at DESC");
        });
        btnRef.addActionListener(e ->
            loadTableData(model,"SELECT order_id,user_id,total_amount,status,created_at FROM orders ORDER BY created_at DESC"));
        btnView.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row<0) { toast("Select an order."); return; }
            showOrderItems((int)model.getValueAt(row,0));
        });

        JPanel tb = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        tb.setOpaque(false);
        tb.add(btnView); tb.add(comboLbl); tb.add(combo); tb.add(btnUpd); tb.add(btnRef);

        panel.add(tc("Customer Orders", scroll(table), tb), BorderLayout.CENTER);
        loadTableData(model,"SELECT order_id,user_id,total_amount,status,created_at FROM orders ORDER BY created_at DESC");
        return panel;
    }

    private void showOrderItems(int orderId) {
        JDialog dlg = new JDialog((Frame)null,"Order #"+orderId+" — Items",true);
        dlg.setSize(500,310); dlg.setLocationRelativeTo(this);
        String[] cols={"Product","Qty","Unit Price (Br)","Subtotal (Br)"};
        DefaultTableModel m=new DefaultTableModel(cols,0) { public boolean isCellEditable(int r, int c){return false;} };
        JTable t=new JTable(m); styleTable(t);
        loadTableData(m,"SELECT p.product_name,oi.quantity,oi.unit_price,(oi.quantity*oi.unit_price) "+
            "FROM order_items oi JOIN products p ON oi.product_id=p.product_id WHERE oi.order_id="+orderId);
        JPanel content=new JPanel(new BorderLayout(0,12));
        content.setBackground(BG); content.setBorder(new EmptyBorder(18,18,18,18));
        content.add(secTitle("Order Items"),BorderLayout.NORTH);
        content.add(scroll(t),BorderLayout.CENTER);
        JButton close=fill("Close",ORANGE); close.setForeground(Color.WHITE);
        close.addActionListener(e->dlg.dispose());
        content.add(close,BorderLayout.SOUTH);
        dlg.add(content); dlg.setVisible(true);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  USERS
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel createUsersPanel() {
        JPanel panel = new JPanel(new BorderLayout(0,18));
        panel.setBackground(BG); panel.setBorder(new EmptyBorder(26,26,26,26));
        panel.add(pg("System Users"),BorderLayout.NORTH);

        String[] cols={"User ID","Full Name","Email","Balance (Br)","Role"};
        DefaultTableModel model=new DefaultTableModel(cols,0) {
            public boolean isCellEditable(int r, int c){return false;}
        };
        JTable table=new JTable(model); styleTable(table);
        table.getColumn("Role").setCellRenderer((tbl,val,sel,foc,r,c) -> {
            JLabel lbl=new JLabel(val!=null?val.toString():"");
            lbl.setFont(FONT_BODY); lbl.setOpaque(true);
            lbl.setBorder(new EmptyBorder(0,12,0,0));
            lbl.setBackground(sel?ORANGE_WASH:(r%2==0?CARD:BG));
            lbl.setForeground("admin".equalsIgnoreCase(val!=null?val.toString():"")?ORANGE:TEXT_PRI);
            return lbl;
        });

        JButton btnBal  = chip("Edit Balance", ORANGE);
        JButton btnDel  = chip("Remove User",  RED);
        JButton btnRef  = chip("Refresh",      TEXT_SEC);

        btnRef.addActionListener(e->loadTableData(model,"SELECT user_id,full_name,email,balance,role FROM users"));
        btnDel.addActionListener(e -> {
            int row=table.getSelectedRow(); if(row<0){toast("Select a user.");return;}
            int id=(int)model.getValueAt(row,0);
            if(JOptionPane.showConfirmDialog(panel,"Remove this user?","Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION) {
                execSQL("DELETE FROM users WHERE user_id=?",id);
                loadTableData(model,"SELECT user_id,full_name,email,balance,role FROM users");
            }
        });
        btnBal.addActionListener(e -> {
            int row=table.getSelectedRow(); if(row<0){toast("Select a user.");return;}
            int id=(int)model.getValueAt(row,0);
            String cur=model.getValueAt(row,3).toString();
            String input=JOptionPane.showInputDialog(panel,"New balance for user #"+id+":",cur);
            if(input!=null&&!input.trim().isEmpty()) {
                try { execSQL("UPDATE users SET balance=? WHERE user_id=?",Double.parseDouble(input.trim()),id);
                    loadTableData(model,"SELECT user_id,full_name,email,balance,role FROM users");
                } catch(NumberFormatException ex){toast("Invalid number.");}
            }
        });

        panel.add(tc("Registered Users",scroll(table),chips(btnBal,btnDel,btnRef)),BorderLayout.CENTER);
        loadTableData(model,"SELECT user_id,full_name,email,balance,role FROM users");
        return panel;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  DEPOSITS
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel createDepositApprovalPanel() {
        JPanel panel = new JPanel(new BorderLayout(0,18));
        panel.setBackground(BG); panel.setBorder(new EmptyBorder(26,26,26,26));

        JPanel hdrRow = new JPanel(new BorderLayout()); hdrRow.setOpaque(false);
        hdrRow.add(pg("Deposit Requests"),BorderLayout.WEST);
        JLabel statLbl = new JLabel();
        statLbl.setFont(FONT_BOLD); statLbl.setForeground(AMBER);
        hdrRow.add(statLbl,BorderLayout.EAST);
        panel.add(hdrRow,BorderLayout.NORTH);

        String[] cols={"ID","User ID","Customer","Amount (Br)","Status","Date"};
        DefaultTableModel model=new DefaultTableModel(cols,0) {
            public boolean isCellEditable(int r, int c){return false;}
        };
        JTable table=new JTable(model); styleTable(table);
        table.getColumn("Status").setCellRenderer(depStatusRenderer());

        JButton btnApprove = chip("Approve", GREEN);
        JButton btnReject  = chip("Reject",  RED);
        JButton btnRef     = chip("Refresh", TEXT_SEC);

        Runnable refresh = () -> { loadDepReqs(model); dStats(statLbl); };

        btnApprove.addActionListener(e -> {
            int row=table.getSelectedRow(); if(row<0){toast("Select a request.");return;}
            if(!model.getValueAt(row,4).toString().equalsIgnoreCase("Pending")){toast("Already processed.");return;}
            int depId=(int)model.getValueAt(row,0), uId=(int)model.getValueAt(row,1);
            double amt=(double)model.getValueAt(row,3);
            if(JOptionPane.showConfirmDialog(panel,
                "Approve Br "+String.format("%,.2f",amt)+" for user #"+uId+"?",
                "Confirm",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION) {
                try(Connection con=DBConnection.getConnection()) {
                    con.setAutoCommit(false);
                    try(PreparedStatement ps1=con.prepareStatement("UPDATE users SET balance=balance+? WHERE user_id=?");
                        PreparedStatement ps2=con.prepareStatement("UPDATE deposits SET status='Approved' WHERE deposit_id=?")) {
                        ps1.setDouble(1,amt); ps1.setInt(2,uId); ps1.executeUpdate();
                        ps2.setInt(1,depId); ps2.executeUpdate();
                        con.commit(); toast("Deposit approved.");
                    } catch(Exception ex){con.rollback(); toast("Error: "+ex.getMessage());}
                } catch(Exception ex){toast("DB Error: "+ex.getMessage());}
                refresh.run();
            }
        });

        btnReject.addActionListener(e -> {
            int row=table.getSelectedRow(); if(row<0){toast("Select a request.");return;}
            if(!model.getValueAt(row,4).toString().equalsIgnoreCase("Pending")){toast("Already processed.");return;}
            int depId=(int)model.getValueAt(row,0);
            if(JOptionPane.showConfirmDialog(panel,"Reject this deposit?","Confirm",
                JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION) {
                execSQL("UPDATE deposits SET status='Rejected' WHERE deposit_id=?",depId);
                refresh.run();
            }
        });

        btnRef.addActionListener(e->refresh.run());
        panel.add(tc("Requests",scroll(table),chips(btnApprove,btnReject,btnRef)),BorderLayout.CENTER);
        refresh.run();
        return panel;
    }

    private void dStats(JLabel lbl) {
        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement("SELECT COUNT(*) FROM deposits WHERE status='Pending'");
            ResultSet rs=ps.executeQuery()) {
            if(rs.next()) lbl.setText(rs.getInt(1)+" pending request(s)");
        } catch(Exception ignored){}
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  DB
    // ═══════════════════════════════════════════════════════════════════════════
    private void loadDepReqs(DefaultTableModel m) {
        m.setRowCount(0);
        String sql="SELECT d.deposit_id,d.user_id,u.full_name,d.amount,d.status,d.request_date " +
                   "FROM deposits d JOIN users u ON d.user_id=u.user_id ORDER BY d.deposit_id DESC";
        try(Connection con=DBConnection.getConnection();
            Statement st=con.createStatement(); ResultSet rs=st.executeQuery(sql)) {
            while(rs.next())
                m.addRow(new Object[]{rs.getInt(1),rs.getInt(2),rs.getString(3),
                    rs.getDouble(4),rs.getString(5),rs.getTimestamp(6)});
        } catch(Exception e){e.printStackTrace();}
    }

    private void loadTableData(DefaultTableModel m, String query) {
        m.setRowCount(0);
        try(Connection con=DBConnection.getConnection();
            Statement st=con.createStatement(); ResultSet rs=st.executeQuery(query)) {
            int n=rs.getMetaData().getColumnCount();
            while(rs.next()) {
                Object[] row=new Object[n];
                for(int i=0;i<n;i++) row[i]=rs.getObject(i+1);
                m.addRow(row);
            }
        } catch(Exception e){e.printStackTrace();}
    }

    private void execSQL(String sql, Object... params) {
        try(Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement(sql)) {
            for(int i=0;i<params.length;i++) ps.setObject(i+1,params[i]);
            ps.executeUpdate();
        } catch(Exception ex){JOptionPane.showMessageDialog(this,"Error: "+ex.getMessage());}
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  UI HELPERS
    // ═══════════════════════════════════════════════════════════════════════════
    private void styleTable(JTable t) {
        t.setBackground(CARD); t.setForeground(TEXT_PRI); t.setFont(FONT_BODY);
        t.setRowHeight(40);
        t.setSelectionBackground(ORANGE_WASH); t.setSelectionForeground(TEXT_PRI);
        t.setShowGrid(false); t.setShowHorizontalLines(true);
        t.setGridColor(BORDER_CLR); t.setIntercellSpacing(new Dimension(0,0));
        t.setFillsViewportHeight(true);
        JTableHeader hdr=t.getTableHeader();
        hdr.setBackground(BG2); hdr.setForeground(TEXT_SEC); hdr.setFont(FONT_LABEL);
        hdr.setPreferredSize(new Dimension(hdr.getWidth(),40));
        hdr.setBorder(BorderFactory.createMatteBorder(0,0,1,0,BORDER_CLR));
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tbl, Object val,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(tbl,val,sel,foc,row,col);
                setFont(FONT_BODY); setBorder(new EmptyBorder(0,12,0,12));
                setBackground(sel?ORANGE_WASH:(row%2==0?CARD:BG));
                setForeground(TEXT_PRI); return this;
            }
        });
    }

    private TableCellRenderer statusRenderer() {
        return (tbl,val,sel,foc,row,col) -> {
            JLabel lbl=new JLabel(val!=null?val.toString():"");
            lbl.setFont(FONT_BOLD); lbl.setOpaque(true);
            lbl.setBorder(new EmptyBorder(0,12,0,0));
            lbl.setBackground(sel?ORANGE_WASH:(row%2==0?CARD:BG));
            String s=val!=null?val.toString():"";
            switch(s){
                case "Paid":      lbl.setForeground(GREEN);  break;
                case "Pending":   lbl.setForeground(AMBER);  break;
                case "Shipped":   lbl.setForeground(BLUE);   break;
                case "Delivered": lbl.setForeground(GREEN);  break;
                case "Cancelled": lbl.setForeground(RED);    break;
                default:          lbl.setForeground(TEXT_SEC);
            }
            return lbl;
        };
    }

    private TableCellRenderer depStatusRenderer() {
        return (tbl,val,sel,foc,row,col) -> {
            JLabel lbl=new JLabel(val!=null?val.toString():"");
            lbl.setFont(FONT_BOLD); lbl.setOpaque(true);
            lbl.setBorder(new EmptyBorder(0,12,0,0));
            lbl.setBackground(sel?ORANGE_WASH:(row%2==0?CARD:BG));
            String s=val!=null?val.toString():"";
            switch(s){
                case "Approved": lbl.setForeground(GREEN); break;
                case "Rejected": lbl.setForeground(RED);   break;
                default:         lbl.setForeground(AMBER);
            }
            return lbl;
        };
    }

    private JScrollPane scroll(JTable t) {
        JScrollPane sp=new JScrollPane(t);
        sp.setBorder(BorderFactory.createLineBorder(BORDER_CLR));
        sp.getViewport().setBackground(CARD);
        return sp;
    }

    private JPanel tc(String title, JComponent content, JPanel toolbar) {
        JPanel card=new JPanel(new BorderLayout(0,12));
        card.setBackground(CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(BORDER_CLR,1,12), new EmptyBorder(18,18,18,18)));
        JPanel hdrRow=new JPanel(new BorderLayout()); hdrRow.setOpaque(false);
        hdrRow.add(secTitle(title),BorderLayout.WEST);
        hdrRow.add(toolbar,        BorderLayout.EAST);
        card.add(hdrRow,  BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private JPanel chips(JButton... btns) {
        JPanel p=new JPanel(new FlowLayout(FlowLayout.LEFT,6,0));
        p.setOpaque(false);
        for(JButton b:btns) p.add(b);
        return p;
    }

    private JLabel pg(String t) {
        JLabel l=new JLabel(t); l.setFont(FONT_TITLE); l.setForeground(TEXT_PRI);
        l.setBorder(new EmptyBorder(0,0,6,0)); return l;
    }

    private JLabel secTitle(String t) {
        JLabel l=new JLabel(t); l.setFont(FONT_SEC); l.setForeground(TEXT_PRI); return l;
    }

    private JLabel fl(String t) {
        JLabel l=new JLabel(t); l.setFont(FONT_LABEL); l.setForeground(TEXT_SEC);
        l.setAlignmentX(LEFT_ALIGNMENT); l.setBorder(new EmptyBorder(0,0,4,0)); return l;
    }

    private void fr(JPanel form, JComponent c) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        if(!(c instanceof JLabel))
            c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height+4));
        form.add(c);
    }

    private JTextField lf() {
        JTextField tf=new JTextField();
        tf.setFont(FONT_BODY); tf.setForeground(TEXT_PRI);
        tf.setBackground(BG2); tf.setCaretColor(ORANGE);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR),
            BorderFactory.createEmptyBorder(7,10,7,10)));
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE,36));
        return tf;
    }

    private <T> JComboBox<T> lcb(T[] items) {
        JComboBox<T> cb=new JComboBox<>(items);
        cb.setFont(FONT_BODY); cb.setBackground(CARD); cb.setForeground(TEXT_PRI);
        return cb;
    }

    private JButton fill(String text, Color bg) {
        JButton btn=new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover()?bg.brighter():bg);
                g2.fillRoundRect(0,0,getWidth(),getHeight(),8,8);
                super.paintComponent(g2);
            }
        };
        btn.setFont(FONT_BOLD); btn.setContentAreaFilled(false);
        btn.setBorderPainted(false); btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(9,18,9,18));
        return btn;
    }

    private JButton chip(String text, Color color) {
        JButton btn=new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(color.getRed(),color.getGreen(),color.getBlue(),
                    getModel().isRollover()?28:10));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),7,7);
                super.paintComponent(g2);
            }
        };
        btn.setForeground(color); btn.setFont(new Font("Segoe UI",Font.BOLD,12));
        btn.setContentAreaFilled(false); btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(color.getRed(),color.getGreen(),color.getBlue(),70),1),
            new EmptyBorder(6,14,6,14)));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e){btn.repaint();}
            public void mouseExited(MouseEvent e) {btn.repaint();}
        });
        return btn;
    }

    private void toast(String msg) {
        JOptionPane.showMessageDialog(this,msg,"Notice",JOptionPane.INFORMATION_MESSAGE);
    }

    // ── RoundedBorder ─────────────────────────────────────────────────────────
    static class RoundedBorder extends AbstractBorder {
        private final Color color; private final int thickness, radius;
        RoundedBorder(Color c,int t,int r){color=c;thickness=t;radius=r;}
        @Override public void paintBorder(Component c,Graphics g,int x,int y,int w,int h){
            Graphics2D g2=(Graphics2D)g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color); g2.setStroke(new BasicStroke(thickness));
            g2.drawRoundRect(x,y,w-1,h-1,radius,radius);
        }
        @Override public Insets getBorderInsets(Component c){return new Insets(radius/2,radius/2,radius/2,radius/2);}
    }
}