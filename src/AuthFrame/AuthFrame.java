package AuthFrame;

import DBConnection.DBConnection;
import AdminDashboard.AdminDashboard;
import UserDashboard.UserDashboard;
import AuthFrame.LandingPage;
import AuthFrame.LoginPage;
import AuthFrame.SignupPage;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class AuthFrame extends JFrame {
    private JPanel cardPanel;
    private CardLayout cardLayout;
    private HeaderPanel header;
    private AdminDashboard adminDashboard;
    private UserDashboard userDashboard;
    private LandingPage landingPage;

    public AuthFrame() {
        setTitle("HULU MARKET - Premium Shopping Experience");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // Main layout
        setLayout(new BorderLayout());
        
        // Card layout for pages
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        
        // Create shared header
        header = new HeaderPanel(cardLayout, cardPanel, this);
        
        // Create pages - make sure these classes exist in AuthFrame package
        landingPage = new LandingPage(cardLayout, cardPanel);
        LoginPage loginPage = new LoginPage(cardLayout, cardPanel, this);
        SignupPage signupPage = new SignupPage(cardLayout, cardPanel);
        
        // Add pages to card panel
        cardPanel.add(landingPage, "LANDING_PAGE");
        cardPanel.add(loginPage, "LOGIN_PAGE");
        cardPanel.add(signupPage, "SIGNUP_PAGE");
        
        // Initially create dashboards (but don't add to cardPanel yet)
        // They will be added when user logs in
        adminDashboard = new AdminDashboard();
        userDashboard = new UserDashboard();
        
        // Add components to frame
        add(header, BorderLayout.NORTH);
        add(cardPanel, BorderLayout.CENTER);
        
        // Show landing page
        cardLayout.show(cardPanel, "LANDING_PAGE");
        header.updateAuthState();
        
        setVisible(true);
    }

    public void handleLogin(String email, String password) {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT * FROM users WHERE email=? AND password=?";
            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, email);
            pst.setString(2, password);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                SessionManager.setCurrentUser(
                    rs.getInt("user_id"), 
                    rs.getString("full_name"), 
                    rs.getString("email"), 
                    rs.getString("role"), 
                    rs.getDouble("balance")
                );
                refreshDashboards();
                header.updateAuthState();
                
                if (rs.getString("role").equalsIgnoreCase("Admin")) {
                    // Add admin dashboard to cardPanel if not already there
                    if (cardPanel.getComponentZOrder(adminDashboard) == -1) {
                        cardPanel.add(adminDashboard, "ADMIN_DASH");
                    }
                    cardLayout.show(cardPanel, "ADMIN_DASH");
                    header.setHeaderVisible(false);
                } else {
                    // Add user dashboard to cardPanel if not already there
                    if (cardPanel.getComponentZOrder(userDashboard) == -1) {
                        cardPanel.add(userDashboard, "USER_DASH");
                    }
                    cardLayout.show(cardPanel, "USER_DASH");
                    header.setHeaderVisible(false);
                }
            } else {
                JOptionPane.showMessageDialog(this, 
                    "❌ Invalid email or password!", 
                    "Login Failed", 
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) { 
            ex.printStackTrace(); 
            JOptionPane.showMessageDialog(this, 
                "Database Error: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refreshDashboards() {
        // Remove old dashboards if they exist
        if (adminDashboard != null && cardPanel.getComponentZOrder(adminDashboard) != -1) {
            cardPanel.remove(adminDashboard);
        }
        if (userDashboard != null && cardPanel.getComponentZOrder(userDashboard) != -1) {
            cardPanel.remove(userDashboard);
        }

        // Create fresh dashboards
        adminDashboard = new AdminDashboard();
        userDashboard = new UserDashboard();
        
        // Note: Don't add them to cardPanel here - they will be added when user logs in
        // This prevents having them in cardPanel when not logged in
        cardPanel.revalidate();
        cardPanel.repaint();
    }

    public void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to logout?", 
            "Confirm Logout", 
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            SessionManager.logout();
            header.updateAuthState();
            header.setHeaderVisible(true);
            
            // Refresh landing page products
            if (landingPage != null) {
                landingPage.loadProducts("");
            }
            
            // Remove dashboards from cardPanel to free resources
            if (adminDashboard != null && cardPanel.getComponentZOrder(adminDashboard) != -1) {
                cardPanel.remove(adminDashboard);
            }
            if (userDashboard != null && cardPanel.getComponentZOrder(userDashboard) != -1) {
                cardPanel.remove(userDashboard);
            }
            
            // Create fresh dashboards for next login
            adminDashboard = new AdminDashboard();
            userDashboard = new UserDashboard();
            
            cardLayout.show(cardPanel, "LANDING_PAGE");
            cardPanel.revalidate();
            cardPanel.repaint();
        }
    }
    
    // Helper method to get the card panel for other components if needed
    public JPanel getCardPanel() {
        return cardPanel;
    }
    
    // Helper method to get the card layout for other components if needed
    public CardLayout getCardLayout() {
        return cardLayout;
    }
}