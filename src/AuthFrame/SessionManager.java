package AuthFrame;

public class SessionManager {
    private static int currentUserId;
    private static String currentUserName;
    private static String currentUserEmail;
    private static String currentUserRole;
    private static double currentUserBalance;
    
    public static void setCurrentUser(int id, String name, String email, String role, double balance) {
        currentUserId = id;
        currentUserName = name;
        currentUserEmail = email;
        currentUserRole = role;
        currentUserBalance = balance;
    }
    
    public static int getCurrentUserId() {
        return currentUserId;
    }
    
    public static String getCurrentUserName() {
        return currentUserName;
    }
    
    public static String getCurrentUserEmail() {
        return currentUserEmail;
    }
    
    public static String getCurrentUserRole() {
        return currentUserRole;
    }
    
    public static double getCurrentUserBalance() {
        return currentUserBalance;
    }
    
    public static boolean isLoggedIn() {
        return currentUserId != 0;
    }
    
    public static boolean isAdmin() {
        return "Admin".equalsIgnoreCase(currentUserRole);
    }
    
    public static void logout() {
        currentUserId = 0;
        currentUserName = null;
        currentUserEmail = null;
        currentUserRole = null;
        currentUserBalance = 0;
    }
}