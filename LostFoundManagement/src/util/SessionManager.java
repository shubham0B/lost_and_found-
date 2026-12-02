package util;

import model.User;

/**
 * Manages the active user session in memory for the desktop application.
 */
public class SessionManager {

    private static User currentUser = null;

    public static synchronized void login(User user) {
        currentUser = user;
    }

    public static synchronized void logout() {
        currentUser = null;
    }

    public static synchronized User getCurrentUser() {
        return currentUser;
    }

    public static synchronized boolean isLoggedIn() {
        return currentUser != null;
    }

    public static synchronized boolean isStudent() {
        return currentUser != null && currentUser.isStudent();
    }

    public static synchronized boolean isAdmin() {
        return currentUser != null && currentUser.isAdmin();
    }
}
