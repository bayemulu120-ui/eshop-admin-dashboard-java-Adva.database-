package AuthFrame;

import DBConnection.DBConnection;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.sql.*;
import java.io.File;

public class ProductDisplayPanel extends JPanel {
    private JPanel productGrid;
    private JTextField searchField;

    // ── Palette (unchanged as requested) ─────────────────────────────────────
    private static final Color ORANGE_MAIN = new Color(249, 115, 22);
    private static final Color ORANGE_DARK = new Color(194, 65, 12);
    private static final Color SLATE_900   = new Color(15, 23, 42);
    private static final Color BG_BODY     = new Color(241, 245, 249);
    private static final Color WHITE       = Color.WHITE;

    // ── Extra tones derived from the palette ──────────────────────────────────
    private static final Color SLATE_800   = new Color(30, 41, 59);
    private static final Color SLATE_700   = new Color(51, 65, 85);
    private static final Color SLATE_300   = new Color(203, 213, 225);
    private static final Color ORANGE_GLOW = new Color(249, 115, 22, 40);
    private static final Color ORANGE_SOFT = new Color(255, 237, 213);   // bg tint
    private static final Color CARD_SHADOW = new Color(0, 0, 0, 18);

    public ProductDisplayPanel() {
        setLayout(new BorderLayout());
        setBackground(BG_BODY);

        add(buildHeader(),    BorderLayout.NORTH);
        add(buildScrollArea(), BorderLayout.CENTER);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  HEADER
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel buildHeader() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(SLATE_900);

        // ── Hero bar ─────────────────────────────────────────────────────────
        JPanel hero = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Deep gradient
                GradientPaint gp = new GradientPaint(
                    0, 0, SLATE_900,
                    getWidth(), getHeight(), new Color(60, 20, 5));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Decorative diagonal stripe
                g2.setColor(new Color(249, 115, 22, 18));
                for (int x = -getHeight(); x < getWidth() + getHeight(); x += 55) {
                    int[] xPts = {x, x + 35, x + 35 + getHeight(), x + getHeight()};
                    int[] yPts = {0, 0, getHeight(), getHeight()};
                    g2.fillPolygon(xPts, yPts, 4);
                }

                // Bottom orange accent line
                g2.setColor(ORANGE_MAIN);
                g2.fillRect(0, getHeight() - 3, getWidth(), 3);
            }
        };
        hero.setPreferredSize(new Dimension(0, 90));
        hero.setBorder(new EmptyBorder(0, 36, 0, 36));
        hero.setOpaque(false);

        // Brand
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        brand.setOpaque(false);

        JLabel dot = new JLabel("◆ ");
        dot.setFont(new Font("Segoe UI", Font.BOLD, 18));
        dot.setForeground(ORANGE_MAIN);

        JLabel brandName = new JLabel("HULU MARKET");
        brandName.setFont(new Font("Segoe UI", Font.BOLD, 26));
        brandName.setForeground(WHITE);

        JLabel tagLine = new JLabel("   Browse & Discover");
        tagLine.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tagLine.setForeground(SLATE_300);

        brand.add(dot);
        brand.add(brandName);
        brand.add(tagLine);

        // Login badge
        JPanel badge = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ORANGE_GLOW);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.setColor(ORANGE_MAIN);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
            }
        };
        badge.setOpaque(false);
        badge.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 8));
        badge.setBorder(new EmptyBorder(4, 6, 4, 6));

        JLabel lockIco = new JLabel("🔒");
        lockIco.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JLabel loginLbl = new JLabel("Login to Purchase");
        loginLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        loginLbl.setForeground(ORANGE_MAIN);
        badge.add(lockIco);
        badge.add(loginLbl);

        hero.add(brand, BorderLayout.WEST);
        hero.add(badge, BorderLayout.EAST);

        // ── Search bar ────────────────────────────────────────────────────────
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 14)) {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(WHITE);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        searchBar.setOpaque(false);
        searchBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, SLATE_300));

        JLabel searchIco = new JLabel("⌕");
        searchIco.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        searchIco.setForeground(SLATE_700);

        searchField = new JTextField(28) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(248, 250, 252));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                super.paintComponent(g2);
            }
        };
        searchField.setOpaque(false);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setForeground(SLATE_900);
        searchField.setCaretColor(ORANGE_MAIN);
        searchField.setPreferredSize(new Dimension(300, 40));
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(SLATE_300, 1, true),
            BorderFactory.createEmptyBorder(4, 12, 4, 12)));

        JButton searchBtn = new JButton("Search") {
            boolean hov = false;
            { addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hov = true; repaint(); }
                public void mouseExited(MouseEvent e)  { hov = false; repaint(); }
            }); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0,
                    hov ? ORANGE_DARK : ORANGE_MAIN,
                    getWidth(), 0,
                    hov ? ORANGE_MAIN : ORANGE_DARK);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                super.paintComponent(g2);
            }
        };
        searchBtn.setForeground(WHITE);
        searchBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        searchBtn.setContentAreaFilled(false);
        searchBtn.setBorderPainted(false);
        searchBtn.setFocusPainted(false);
        searchBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        searchBtn.setPreferredSize(new Dimension(110, 40));

        // Refresh button
        JButton refreshBtn = new JButton("↻  All") {
            boolean hov = false;
            { addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hov = true; repaint(); }
                public void mouseExited(MouseEvent e)  { hov = false; repaint(); }
            }); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hov ? SLATE_300 : new Color(241, 245, 249));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(SLATE_300);
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                super.paintComponent(g2);
            }
        };
        refreshBtn.setForeground(SLATE_700);
        refreshBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        refreshBtn.setContentAreaFilled(false);
        refreshBtn.setBorderPainted(false);
        refreshBtn.setFocusPainted(false);
        refreshBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        refreshBtn.setPreferredSize(new Dimension(90, 40));

        searchBar.add(searchIco);
        searchBar.add(searchField);
        searchBar.add(searchBtn);
        searchBar.add(refreshBtn);

        // Wire actions
        searchBtn.addActionListener(e -> loadProducts(searchField.getText().trim()));
        refreshBtn.addActionListener(e -> { searchField.setText(""); loadProducts(""); });
        searchField.addActionListener(e -> loadProducts(searchField.getText().trim()));

        wrapper.add(hero,      BorderLayout.CENTER);
        wrapper.add(searchBar, BorderLayout.SOUTH);
        return wrapper;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  SCROLL / GRID AREA
    // ═══════════════════════════════════════════════════════════════════════════
    private JScrollPane buildScrollArea() {
        productGrid = new JPanel(new GridLayout(0, 3, 24, 24));
        productGrid.setBackground(BG_BODY);
        productGrid.setBorder(new EmptyBorder(32, 40, 40, 40));

        JScrollPane sp = new JScrollPane(productGrid);
        sp.setBorder(null);
        sp.getVerticalScrollBar().setUnitIncrement(20);
        sp.getViewport().setBackground(BG_BODY);
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        loadProducts("");
        return sp;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  LOAD PRODUCTS
    // ═══════════════════════════════════════════════════════════════════════════
    public void loadProducts(String query) {
        productGrid.removeAll();

        try (Connection con = DBConnection.getConnection()) {
            String sql = query.isEmpty()
                ? "SELECT * FROM products ORDER BY product_name"
                : "SELECT * FROM products WHERE product_name LIKE ? OR description LIKE ? ORDER BY product_name";

            PreparedStatement pst = con.prepareStatement(sql);
            if (!query.isEmpty()) {
                pst.setString(1, "%" + query + "%");
                pst.setString(2, "%" + query + "%");
            }

            ResultSet rs = pst.executeQuery();
            int count = 0;
            while (rs.next()) {
                productGrid.add(createProductCard(rs));
                count++;
            }

            if (count == 0) {
                JPanel empty = new JPanel(new GridBagLayout());
                empty.setOpaque(false);
                JLabel msg = new JLabel("No products found for "+ query );
                msg.setFont(new Font("Segoe UI", Font.BOLD, 16));
                msg.setForeground(SLATE_700);
                empty.add(msg);
                productGrid.setLayout(new BorderLayout());
                productGrid.add(empty, BorderLayout.CENTER);
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading products: " + e.getMessage());
        }

        productGrid.revalidate();
        productGrid.repaint();
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  PRODUCT CARD
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel createProductCard(ResultSet rs) throws SQLException {
        final String name  = rs.getString("product_name");
        final String desc  = rs.getString("description");
        final double price = rs.getDouble("price");
        final int    stock = rs.getInt("stock_qty");
        final String img   = rs.getString("image_path");

        // Outer card with drop shadow effect via layered panels
        JPanel shadow = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Soft shadow
                for (int i = 6; i >= 1; i--) {
                    g2.setColor(new Color(15, 23, 42, i * 5));
                    g2.fillRoundRect(i, i + 2, getWidth() - i * 2, getHeight() - i * 2, 18, 18);
                }
            }
        };
        shadow.setOpaque(false);
        shadow.setBorder(new EmptyBorder(0, 0, 8, 8));

        // Main card
        final boolean[] hovered = {false};
        JPanel card = new JPanel(new BorderLayout(0, 0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Card background
                g2.setColor(WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                // Hover: subtle orange top border glow
                if (hovered[0]) {
                    g2.setColor(ORANGE_MAIN);
                    g2.setStroke(new BasicStroke(2.5f));
                    g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 15, 15);
                    // Top accent bar
                    g2.setColor(ORANGE_MAIN);
                    g2.fillRoundRect(0, 0, getWidth(), 4, 4, 4);
                } else {
                    g2.setColor(SLATE_300);
                    g2.setStroke(new BasicStroke(1));
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                }
            }
        };
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(240, 330));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Hover effect
        card.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                hovered[0] = true;
                card.repaint();
                shadow.repaint();
            }
            public void mouseExited(MouseEvent e) {
                hovered[0] = false;
                card.repaint();
                shadow.repaint();
            }
        });

        // ── Image area ───────────────────────────────────────────────────────
        JPanel imgPanel = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Light warm bg for image zone
                g2.setColor(ORANGE_SOFT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                // Clip bottom corners square (only top-rounded)
                g2.setColor(ORANGE_SOFT);
                g2.fillRect(0, getHeight() - 16, getWidth(), 16);
            }
        };
        imgPanel.setOpaque(false);
        imgPanel.setPreferredSize(new Dimension(0, 155));
        imgPanel.setBorder(new EmptyBorder(14, 14, 14, 14));

        JLabel imgLabel = new JLabel();
        imgLabel.setHorizontalAlignment(JLabel.CENTER);
        imgLabel.setVerticalAlignment(JLabel.CENTER);

        if (img != null && !img.isEmpty() && new File(img).exists()) {
            try {
                ImageIcon ic = new ImageIcon(new ImageIcon(img)
                    .getImage().getScaledInstance(160, 120, Image.SCALE_SMOOTH));
                imgLabel.setIcon(ic);
            } catch (Exception ignored) {
                setPlaceholder(imgLabel);
            }
        } else {
            setPlaceholder(imgLabel);
        }
        imgPanel.add(imgLabel, BorderLayout.CENTER);

        // ── Info area ────────────────────────────────────────────────────────
        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);
        info.setBorder(new EmptyBorder(12, 16, 0, 16));

        JLabel nameLabel = new JLabel("<html><b>" + escHtml(name) + "</b></html>");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        nameLabel.setForeground(SLATE_900);
        nameLabel.setAlignmentX(LEFT_ALIGNMENT);

        // Price row
        JPanel priceRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
        priceRow.setOpaque(false);
        priceRow.setAlignmentX(LEFT_ALIGNMENT);

        JLabel currencyTag = new JLabel("Br");
        currencyTag.setFont(new Font("Segoe UI", Font.BOLD, 11));
        currencyTag.setForeground(ORANGE_DARK);
        currencyTag.setBorder(new EmptyBorder(3, 0, 0, 3));

        JLabel priceLabel = new JLabel(String.format("%,.2f", price));
        priceLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        priceLabel.setForeground(ORANGE_DARK);

        priceRow.add(currencyTag);
        priceRow.add(priceLabel);

        // Description
        String shortDesc = desc != null && desc.length() > 60
            ? desc.substring(0, 58) + "…" : (desc != null ? desc : "");
        JLabel descLabel = new JLabel("<html><body style='width:190px;color:#475569;font-size:11px'>"
            + escHtml(shortDesc) + "</body></html>");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        descLabel.setAlignmentX(LEFT_ALIGNMENT);

        info.add(nameLabel);
        info.add(priceRow);
        info.add(Box.createRigidArea(new Dimension(0, 4)));
        info.add(descLabel);

        // ── Footer ───────────────────────────────────────────────────────────
        JPanel footer = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(new Color(248, 250, 252));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.fillRect(0, 0, getWidth(), 8);  // square top edge
                g2.setColor(SLATE_300);
                g2.fillRect(0, 0, getWidth(), 1);  // top border line
            }
        };
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(10, 16, 12, 16));

        // Stock badge
        boolean inStock = stock > 0;
        JLabel stockBadge = new JLabel(inStock ? "✓ In Stock (" + stock + ")" : "✗ Out of Stock");
        stockBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        stockBadge.setForeground(inStock ? new Color(22, 163, 74) : new Color(185, 28, 28));
        stockBadge.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(inStock ? new Color(187, 247, 208) : new Color(254, 202, 202), 1, true),
            new EmptyBorder(3, 8, 3, 8)));
        stockBadge.setOpaque(true);
        stockBadge.setBackground(inStock ? new Color(240, 253, 244) : new Color(254, 242, 242));

        // Lock label
        JLabel lockLabel = new JLabel("🔒 Login");
        lockLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lockLabel.setForeground(ORANGE_DARK);

        footer.add(stockBadge, BorderLayout.WEST);
        footer.add(lockLabel,  BorderLayout.EAST);

        card.add(imgPanel, BorderLayout.NORTH);
        card.add(info,     BorderLayout.CENTER);
        card.add(footer,   BorderLayout.SOUTH);

        shadow.add(card, BorderLayout.CENTER);
        return shadow;
    }

    private void setPlaceholder(JLabel lbl) {
        lbl.setText("<html><center><span style='font-size:28px'>🛍</span><br>"
            + "<span style='color:#94a3b8;font-size:10px'>No Image</span></center></html>");
        lbl.setHorizontalAlignment(JLabel.CENTER);
    }

    private String escHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}