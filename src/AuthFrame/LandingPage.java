package AuthFrame;

import DBConnection.DBConnection;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.*;
import java.io.File;

public class LandingPage extends JPanel {

    private JPanel productGrid;
    private CardLayout parentLayout;
    private JPanel parentPanel;

    // ── Palette ───────────────────────────────────────────────────────────────
    private static final Color ORANGE_MAIN  = new Color(249, 115,  22);
    private static final Color ORANGE_DARK  = new Color(194,  65,  12);
    private static final Color SLATE_900    = new Color( 15,  23,  42);
    private static final Color SLATE_800    = new Color( 30,  41,  59);
    private static final Color SLATE_700    = new Color( 51,  65,  85);
    private static final Color SLATE_300    = new Color(203, 213, 225);
    private static final Color SLATE_100    = new Color(241, 245, 249);
    private static final Color BG_BODY      = new Color(248, 250, 252);
    private static final Color WHITE        = Color.WHITE;
    private static final Color ORANGE_SOFT  = new Color(255, 237, 213);
    private static final Color ORANGE_GLOW  = new Color(249, 115,  22,  40);
    private static final Color TEAL_ACCENT  = new Color( 34, 211, 238);
    private static final Color GREEN_BG     = new Color(240, 253, 244);
    private static final Color GREEN_BORDER = new Color(187, 247, 208);
    private static final Color GREEN_TEXT   = new Color( 22, 163,  74);
    private static final Color RED_BG       = new Color(254, 242, 242);
    private static final Color RED_BORDER   = new Color(254, 202, 202);
    private static final Color RED_TEXT     = new Color(185,  28,  28);

    public LandingPage(CardLayout parentLayout, JPanel parentPanel) {
        this.parentLayout = parentLayout;
        this.parentPanel  = parentPanel;

        setLayout(new BorderLayout());
        setBackground(BG_BODY);

        add(createHeroBanner(), BorderLayout.NORTH);

        JPanel mainContent = new JPanel(new BorderLayout());
        mainContent.setBackground(BG_BODY);
        mainContent.add(createFilterBar(),    BorderLayout.NORTH);
        mainContent.add(createProductGrid(),  BorderLayout.CENTER);

        add(mainContent, BorderLayout.CENTER);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  HERO BANNER
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel createHeroBanner() {
        JPanel banner = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Deep gradient
                g2.setPaint(new GradientPaint(0, 0, SLATE_900, getWidth(), getHeight(), new Color(60, 20, 5)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                // Diagonal stripes
                g2.setColor(new Color(249, 115, 22, 16));
                for (int x = -getHeight(); x < getWidth() + getHeight(); x += 55) {
                    int[] xp = {x, x+35, x+35+getHeight(), x+getHeight()};
                    int[] yp = {0, 0, getHeight(), getHeight()};
                    g2.fillPolygon(xp, yp, 4);
                }
                // Decorative circles
                g2.setColor(new Color(255, 255, 255, 12));
                g2.fillOval(-60, -60, 220, 220);
                g2.fillOval(getWidth() - 160, getHeight() - 160, 220, 220);
                // Dot pattern
                for (int i = 0; i < getWidth(); i += 40)
                    for (int j = 0; j < getHeight(); j += 40) {
                        g2.setColor(new Color(255, 255, 255, 8));
                        g2.fillOval(i, j, 3, 3);
                    }
                // Bottom accent line
                g2.setPaint(new GradientPaint(0, getHeight()-3, ORANGE_MAIN,
                    getWidth() * 0.6f, getHeight()-3, TEAL_ACCENT));
                g2.fillRect(0, getHeight() - 3, getWidth(), 3);
            }
        };
        banner.setPreferredSize(new Dimension(0, 280));
        banner.setBorder(new EmptyBorder(30, 60, 30, 60));
        banner.setOpaque(false);

        JPanel content = new JPanel(new GridBagLayout());
        content.setOpaque(false);

        // ── Text side ────────────────────────────────────────────────────────
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        // Flash sale badge
        JLabel badge = new JLabel("⚡  FLASH SALE — UP TO 50% OFF");
        badge.setFont(new Font("Segoe UI", Font.BOLD, 12));
        badge.setForeground(WHITE);
        badge.setBackground(new Color(220, 38, 38));
        badge.setOpaque(true);
        badge.setBorder(BorderFactory.createEmptyBorder(5, 14, 5, 14));
        JPanel badgeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        badgeRow.setOpaque(false);
        badgeRow.add(badge);

        JLabel mainTitle = new JLabel("Shop the Best");
        mainTitle.setFont(new Font("Segoe UI", Font.BOLD, 50));
        mainTitle.setForeground(WHITE);

        JLabel subTitle = new JLabel("Products in Ethiopia");
        subTitle.setFont(new Font("Segoe UI", Font.BOLD, 50));
        subTitle.setForeground(ORANGE_MAIN);

        JLabel description = new JLabel(
            "<html><body style='width:440px'>Discover thousands of products with fast delivery, "
            + "secure payments, and the best prices. Join 50,000+ happy customers today!</body></html>");
        description.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        description.setForeground(new Color(200, 210, 230));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        btnRow.setOpaque(false);

        JButton shopBtn = createGradientButton("🛍  SHOP NOW", ORANGE_MAIN, ORANGE_DARK);
        shopBtn.setPreferredSize(new Dimension(180, 50));
        shopBtn.setFont(new Font("Segoe UI", Font.BOLD, 15));

        JButton dealsBtn = createOutlineButton("🔥  View Deals");
        dealsBtn.setPreferredSize(new Dimension(150, 50));
        dealsBtn.setFont(new Font("Segoe UI", Font.BOLD, 15));

        btnRow.add(shopBtn);
        btnRow.add(dealsBtn);

        textPanel.add(badgeRow);
        textPanel.add(Box.createRigidArea(new Dimension(0, 14)));
        textPanel.add(mainTitle);
        textPanel.add(subTitle);
        textPanel.add(Box.createRigidArea(new Dimension(0, 14)));
        textPanel.add(description);
        textPanel.add(Box.createRigidArea(new Dimension(0, 22)));
        textPanel.add(btnRow);

        // ── Feature cards ─────────────────────────────────────────────────────
        JPanel features = new JPanel(new GridLayout(2, 2, 14, 14));
        features.setOpaque(false);
        features.add(createFeatureCard("🚚", "Free Delivery",    "On orders over Br 500"));
        features.add(createFeatureCard("🔒", "Secure Payment",   "100% protected"));
        features.add(createFeatureCard("⭐", "Quality Products", "Best brands only"));
        features.add(createFeatureCard("💬", "24/7 Support",     "Always here to help"));

        content.add(textPanel);
        content.add(Box.createHorizontalStrut(40));
        content.add(features);

        banner.add(content, BorderLayout.CENTER);
        return banner;
    }

    private JPanel createFeatureCard(String icon, String title, String desc) {
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 18));
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 14, 14));
                g2.setColor(new Color(255, 255, 255, 35));
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Double(0, 0, getWidth()-1, getHeight()-1, 14, 14));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(150, 80));
        card.setLayout(new GridLayout(2, 1));
        card.setBorder(new EmptyBorder(10, 14, 10, 14));

        JLabel iconTitle = new JLabel(icon + "  " + title);
        iconTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        iconTitle.setForeground(WHITE);

        JLabel descLabel = new JLabel(desc);
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        descLabel.setForeground(new Color(200, 210, 230));

        card.add(iconTitle);
        card.add(descLabel);
        return card;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  FILTER BAR
    //  NOTE: products table has NO category column — filters search product_name
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel createFilterBar() {
        JPanel filterBar = new JPanel(new BorderLayout());
        filterBar.setBackground(WHITE);
        filterBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, SLATE_300),
            new EmptyBorder(14, 40, 14, 40)));

        JPanel categories = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        categories.setBackground(WHITE);

        // Keywords that match real product_name / description data
        String[][] cats = {
            {"📱", "Phone"},
            {"💻", "MacBook"},
            {"🎧", "Headphones"},
            {"📟", "iPad"},
            {"📷", "Samsung"},
            {"🌐", "Google"},
            {"🛍", "All"}
        };

        for (String[] cat : cats) {
            String label   = cat[0] + "  " + cat[1];
            String keyword = cat[1].equals("All") ? "" : cat[1];

            JButton btn = new JButton(label) {
                boolean hov = false;
                { addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { hov = true;  repaint(); }
                    public void mouseExited (MouseEvent e) { hov = false; repaint(); }
                }); }
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    if (hov) {
                        g2.setColor(ORANGE_MAIN);
                        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 999, 999);
                    } else {
                        g2.setColor(SLATE_100);
                        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 999, 999);
                        g2.setColor(SLATE_300);
                        g2.setStroke(new BasicStroke(1));
                        g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 999, 999);
                    }
                    super.paintComponent(g);
                }
            };
            btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            btn.setForeground(hov(btn));
            btn.setContentAreaFilled(false);
            btn.setBorderPainted(false);
            btn.setFocusPainted(false);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.setBorder(new EmptyBorder(8, 18, 8, 18));

            // keep foreground in sync with hover
            btn.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { btn.setForeground(WHITE); }
                public void mouseExited (MouseEvent e) { btn.setForeground(SLATE_700); }
            });
            btn.setForeground(SLATE_700);

            btn.addActionListener(e -> loadProducts(keyword));
            categories.add(btn);
        }

        // Sort dropdown
        JPanel sortPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        sortPanel.setBackground(WHITE);

        JLabel sortLbl = new JLabel("Sort by:");
        sortLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sortLbl.setForeground(SLATE_700);

        String[] sortOptions = {"Latest", "Price: Low → High", "Price: High → Low", "Name A–Z"};
        JComboBox<String> sortCombo = new JComboBox<>(sortOptions);
        sortCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sortCombo.setPreferredSize(new Dimension(200, 36));
        sortCombo.addActionListener(e -> {
            int sel = sortCombo.getSelectedIndex();
            loadProductsSorted(sel);
        });

        sortPanel.add(sortLbl);
        sortPanel.add(sortCombo);

        filterBar.add(categories, BorderLayout.WEST);
        filterBar.add(sortPanel,  BorderLayout.EAST);
        return filterBar;
    }

    // Dummy hover color helper (used in lambda capture)
    private Color hov(JButton btn) { return SLATE_700; }

    // ═══════════════════════════════════════════════════════════════════════════
    //  PRODUCT GRID
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel createProductGrid() {
        productGrid = new JPanel(new GridLayout(0, 4, 20, 20));
        productGrid.setBackground(BG_BODY);
        productGrid.setBorder(new EmptyBorder(28, 40, 40, 40));

        JScrollPane sp = new JScrollPane(productGrid);
        sp.setBorder(null);
        sp.setBackground(BG_BODY);
        sp.getViewport().setBackground(BG_BODY);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        // Section header
        JPanel sectionHeader = new JPanel(new BorderLayout());
        sectionHeader.setBackground(BG_BODY);
        sectionHeader.setBorder(new EmptyBorder(24, 40, 10, 40));

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titleRow.setOpaque(false);

        JPanel bar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, ORANGE_MAIN, 0, getHeight(), ORANGE_DARK));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 3, 3);
            }
        };
        bar.setPreferredSize(new Dimension(4, 24));
        bar.setOpaque(false);

        JLabel title = new JLabel("  All Products");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(SLATE_900);

        titleRow.add(bar);
        titleRow.add(title);
        sectionHeader.add(titleRow, BorderLayout.WEST);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG_BODY);
        wrapper.add(sectionHeader, BorderLayout.NORTH);
        wrapper.add(sp,            BorderLayout.CENTER);

        loadProducts("");
        return wrapper;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  PRODUCT CARD  (reads columns that actually exist in eshop_db.products)
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel createProductCard(int productId, String name, String desc,
                                     double price, int stock, String imgPath) {
        // Shadow wrapper
        JPanel shadow = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                for (int i = 5; i >= 1; i--) {
                    g2.setColor(new Color(15, 23, 42, i * 4));
                    g2.fillRoundRect(i, i+2, getWidth()-i*2, getHeight()-i*2, 18, 18);
                }
            }
        };
        shadow.setOpaque(false);
        shadow.setBorder(new EmptyBorder(0, 0, 8, 8));

        final boolean[] hov = {false};

        JPanel card = new JPanel(new BorderLayout(0, 0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                if (hov[0]) {
                    g2.setColor(ORANGE_MAIN);
                    g2.fillRoundRect(0, 0, getWidth(), 4, 4, 4);
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 15, 15);
                } else {
                    g2.setColor(SLATE_300);
                    g2.setStroke(new BasicStroke(1));
                    g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 16, 16);
                }
            }
        };
        card.setOpaque(false);
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        card.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { hov[0]=true;  card.repaint(); shadow.repaint(); }
            public void mouseExited (MouseEvent e) { hov[0]=false; card.repaint(); shadow.repaint(); }
        });

        // ── Image area ───────────────────────────────────────────────────────
        JPanel imgPanel = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ORANGE_SOFT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(ORANGE_SOFT);
                g2.fillRect(0, getHeight()-16, getWidth(), 16);
            }
        };
        imgPanel.setOpaque(false);
        imgPanel.setPreferredSize(new Dimension(0, 160));
        imgPanel.setBorder(new EmptyBorder(14, 14, 14, 14));

        JLabel imgLabel = new JLabel();
        imgLabel.setHorizontalAlignment(JLabel.CENTER);
        imgLabel.setVerticalAlignment(JLabel.CENTER);

        boolean loaded = false;
        if (imgPath != null && !imgPath.isEmpty()) {
            File f = new File(imgPath);
            if (f.exists() && f.isFile()) {
                try {
                    Image scaled = new ImageIcon(imgPath).getImage()
                        .getScaledInstance(150, 130, Image.SCALE_SMOOTH);
                    imgLabel.setIcon(new ImageIcon(scaled));
                    loaded = true;
                } catch (Exception ignored) {}
            }
        }
        if (!loaded) setPlaceholder(imgLabel, name);
        imgPanel.add(imgLabel, BorderLayout.CENTER);

        // Low stock ribbon
        if (stock > 0 && stock <= 5) {
            JLabel ribbon = new JLabel("Low Stock");
            ribbon.setFont(new Font("Segoe UI", Font.BOLD, 9));
            ribbon.setForeground(WHITE);
            ribbon.setBackground(ORANGE_DARK);
            ribbon.setOpaque(true);
            ribbon.setBorder(new EmptyBorder(3, 8, 3, 8));
            JPanel rib = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
            rib.setOpaque(false);
            rib.add(ribbon);
            imgPanel.add(rib, BorderLayout.NORTH);
        }

        // Discount badge (top-right)
        JPanel discBadgeWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 6));
        discBadgeWrap.setOpaque(false);
        JLabel discBadge = new JLabel("-15%");
        discBadge.setFont(new Font("Segoe UI", Font.BOLD, 10));
        discBadge.setForeground(WHITE);
        discBadge.setBackground(new Color(220, 38, 38));
        discBadge.setOpaque(true);
        discBadge.setBorder(new EmptyBorder(3, 8, 3, 8));
        discBadgeWrap.add(discBadge);

        // Overlay both ribbons using layered approach on NORTH
        JPanel imgNorth = new JPanel(new BorderLayout());
        imgNorth.setOpaque(false);
        imgNorth.add(discBadgeWrap, BorderLayout.EAST);
        if (stock > 0 && stock <= 5) {
            JLabel low = new JLabel("Low Stock");
            low.setFont(new Font("Segoe UI", Font.BOLD, 9));
            low.setForeground(WHITE); low.setBackground(ORANGE_DARK); low.setOpaque(true);
            low.setBorder(new EmptyBorder(3, 8, 3, 8));
            JPanel lp = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
            lp.setOpaque(false); lp.add(low);
            imgNorth.add(lp, BorderLayout.WEST);
        }
        imgPanel.add(imgNorth, BorderLayout.NORTH);

        // ── Info area ────────────────────────────────────────────────────────
        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);
        info.setBorder(new EmptyBorder(10, 14, 0, 14));

        JLabel nameLabel = new JLabel("<html><b>" + escHtml(name) + "</b></html>");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        nameLabel.setForeground(SLATE_900);
        nameLabel.setAlignmentX(LEFT_ALIGNMENT);

        // Static rating (no ratings table in DB)
        JLabel rating = new JLabel("⭐ 4.5  (128 reviews)");
        rating.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        rating.setForeground(new Color(150, 150, 150));
        rating.setAlignmentX(LEFT_ALIGNMENT);

        // Price row: current + crossed-out original
        JPanel priceRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        priceRow.setOpaque(false);
        priceRow.setAlignmentX(LEFT_ALIGNMENT);

        JLabel currPrice = new JLabel("Br " + String.format("%,.2f", price));
        currPrice.setFont(new Font("Segoe UI", Font.BOLD, 17));
        currPrice.setForeground(ORANGE_DARK);

        double origPrice = price / 0.85; // implies ~15% discount for display
        JLabel origPriceLbl = new JLabel(
            "<html><strike style='color:gray;font-size:11px'>Br "
            + String.format("%,.2f", origPrice) + "</strike></html>");
        origPriceLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        priceRow.add(currPrice);
        priceRow.add(origPriceLbl);

        // Description
        String safeDesc = (desc != null && !desc.isEmpty()) ? desc : "No description";
        String shortDesc = safeDesc.length() > 55 ? safeDesc.substring(0, 53) + "…" : safeDesc;
        JLabel descLbl = new JLabel(
            "<html><body style='width:160px;color:#475569;font-size:10px'>"
            + escHtml(shortDesc) + "</body></html>");
        descLbl.setAlignmentX(LEFT_ALIGNMENT);

        info.add(nameLabel);
        info.add(Box.createRigidArea(new Dimension(0, 4)));
        info.add(rating);
        info.add(Box.createRigidArea(new Dimension(0, 6)));
        info.add(priceRow);
        info.add(Box.createRigidArea(new Dimension(0, 4)));
        info.add(descLbl);

        // ── Footer ───────────────────────────────────────────────────────────
        JPanel footer = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(new Color(248, 250, 252));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.fillRect(0, 0, getWidth(), 8);
                g2.setColor(SLATE_300);
                g2.fillRect(0, 0, getWidth(), 1);
            }
        };
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(10, 14, 12, 14));

        boolean inStock = stock > 0;
        JLabel stockBadge = new JLabel(inStock ? "✓ In Stock (" + stock + ")" : "✗ Out of Stock");
        stockBadge.setFont(new Font("Segoe UI", Font.BOLD, 10));
        stockBadge.setForeground(inStock ? GREEN_TEXT : RED_TEXT);
        stockBadge.setBackground(inStock ? GREEN_BG : RED_BG);
        stockBadge.setOpaque(true);
        stockBadge.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(inStock ? GREEN_BORDER : RED_BORDER, 1, true),
            new EmptyBorder(3, 8, 3, 8)));

        // Add to cart → requires login
        JButton cartBtn = createGradientButton("🛒 Add to Cart", ORANGE_MAIN, ORANGE_DARK);
        cartBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        cartBtn.setPreferredSize(new Dimension(120, 32));
        cartBtn.addActionListener(e ->
            JOptionPane.showMessageDialog(this,
                "🔒 Please login to add items to cart!\nClick 'Sign In' in the header.",
                "Login Required", JOptionPane.INFORMATION_MESSAGE));

        footer.add(stockBadge, BorderLayout.WEST);
        footer.add(cartBtn,    BorderLayout.EAST);

        card.add(imgPanel, BorderLayout.NORTH);
        card.add(info,     BorderLayout.CENTER);
        card.add(footer,   BorderLayout.SOUTH);

        shadow.add(card, BorderLayout.CENTER);
        return shadow;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  LOAD PRODUCTS — uses ONLY columns that exist in eshop_db
    //  Columns: product_id, product_name, description, price, stock_qty, image_path
    //  NO category column — filter searches product_name + description instead
    // ═══════════════════════════════════════════════════════════════════════════
    public void loadProducts(String keyword) {
        productGrid.removeAll();
        productGrid.setLayout(new GridLayout(0, 4, 20, 20));

        String sql;
        if (keyword == null || keyword.isEmpty()) {
            sql = "SELECT product_id, product_name, description, price, stock_qty, image_path " +
                  "FROM products ORDER BY product_id DESC";
        } else {
            sql = "SELECT product_id, product_name, description, price, stock_qty, image_path " +
                  "FROM products " +
                  "WHERE product_name LIKE ? OR description LIKE ? " +
                  "ORDER BY product_id DESC";
        }

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            if (keyword != null && !keyword.isEmpty()) {
                String like = "%" + keyword + "%";
                pst.setString(1, like);
                pst.setString(2, like);
            }

            ResultSet rs = pst.executeQuery();
            int count = 0;

            while (rs.next()) {
                productGrid.add(createProductCard(
                    rs.getInt("product_id"),
                    rs.getString("product_name"),
                    rs.getString("description"),
                    rs.getDouble("price"),
                    rs.getInt("stock_qty"),
                    rs.getString("image_path")
                ));
                count++;
            }

            if (count == 0) {
                productGrid.setLayout(new BorderLayout());
                JPanel empty = new JPanel(new GridBagLayout());
                empty.setOpaque(false);
                JLabel msg = new JLabel("No products found");
                msg.setFont(new Font("Segoe UI", Font.BOLD, 15));
                msg.setForeground(new Color(100, 116, 139));
                empty.add(msg);
                productGrid.add(empty, BorderLayout.CENTER);
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Error loading products: " + e.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
        }

        productGrid.revalidate();
        productGrid.repaint();
    }

    // Sort by dropdown — uses ONLY real columns
    private void loadProductsSorted(int sortIndex) {
        productGrid.removeAll();
        productGrid.setLayout(new GridLayout(0, 4, 20, 20));

        String orderBy;
        switch (sortIndex) {
            case 1:  orderBy = "ORDER BY price ASC";  break;
            case 2:  orderBy = "ORDER BY price DESC"; break;
            case 3:  orderBy = "ORDER BY product_name ASC"; break;
            default: orderBy = "ORDER BY product_id DESC";  break;
        }

        String sql = "SELECT product_id, product_name, description, price, stock_qty, image_path " +
                     "FROM products " + orderBy;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                productGrid.add(createProductCard(
                    rs.getInt("product_id"),
                    rs.getString("product_name"),
                    rs.getString("description"),
                    rs.getDouble("price"),
                    rs.getInt("stock_qty"),
                    rs.getString("image_path")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        productGrid.revalidate();
        productGrid.repaint();
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  HELPERS
    // ═══════════════════════════════════════════════════════════════════════════
    private void setPlaceholder(JLabel lbl, String name) {
        String emoji = "🛍";
        if (name != null) {
            String n = name.toLowerCase();
            if (n.contains("iphone") || n.contains("phone") || n.contains("samsung") || n.contains("pixel"))
                emoji = "📱";
            else if (n.contains("mac") || n.contains("laptop") || n.contains("macbook"))
                emoji = "💻";
            else if (n.contains("head") || n.contains("sony"))
                emoji = "🎧";
            else if (n.contains("ipad") || n.contains("tablet"))
                emoji = "📟";
            else if (n.contains("watch"))
                emoji = "⌚";
        }
        lbl.setText("<html><center><span style='font-size:32px'>" + emoji + "</span><br>" +
            "<span style='color:#94a3b8;font-size:10px'>No Image</span></center></html>");
        lbl.setHorizontalAlignment(JLabel.CENTER);
    }

    private JButton createGradientButton(String text, Color c1, Color c2) {
        JButton btn = new JButton(text) {
            boolean hov = false;
            { addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hov=true;  repaint(); }
                public void mouseExited (MouseEvent e) { hov=false; repaint(); }
            }); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, hov ? c2 : c1, getWidth(), 0, hov ? c1 : c2));
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 10, 10));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(false);
        return btn;
    }

    private JButton createOutlineButton(String text) {
        JButton btn = new JButton(text) {
            boolean hov = false;
            { addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hov=true;  repaint(); }
                public void mouseExited (MouseEvent e) { hov=false; repaint(); }
            }); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (hov) {
                    g2.setColor(new Color(255,255,255,25));
                    g2.fill(new RoundRectangle2D.Double(0,0,getWidth(),getHeight(),10,10));
                }
                g2.setColor(new Color(255,255,255,200));
                g2.setStroke(new BasicStroke(2f));
                g2.draw(new RoundRectangle2D.Double(1,1,getWidth()-3,getHeight()-3,10,10));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(false);
        return btn;
    }

    private String escHtml(String s) {
        if (s == null) return "";
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");
    }
}