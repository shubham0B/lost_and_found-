package service;

import dao.UserDAO;
import model.User;
import util.PasswordUtil;
import util.SessionManager;
import util.Validation;

import java.sql.SQLException;

/**
 * Service handling authentication, registration, password hashing and profile management.
 */
public class AuthService {

    private final UserDAO userDAO;

    public AuthService() {
        this.userDAO = new UserDAO();
    }

    public AuthService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    /**
     * Authenticates a user against MySQL database.
     */
    public User login(String email, String password) throws Exception {
        if (!Validation.isNotEmpty(email) || !Validation.isNotEmpty(password)) {
            throw new IllegalArgumentException("Email and password cannot be empty.");
        }

        User user = userDAO.findByEmail(email.trim());
        if (user == null) {
            throw new IllegalArgumentException("Invalid email or password.");
        }

        boolean valid = PasswordUtil.verifyPassword(password, user.getPasswordHash());
        if (!valid) {
            throw new IllegalArgumentException("Invalid email or password.");
        }

        SessionManager.login(user);
        return user;
    }

    /**
     * Registers a new student account after validating all constraints.
     */
    public boolean registerStudent(String name, String studentId, String email, String phone,
                                   String department, String semester, String password, String confirmPassword) throws Exception {
        // 1. Field presence validation
        if (!Validation.isNotEmpty(name) || !Validation.isNotEmpty(studentId) ||
            !Validation.isNotEmpty(email) || !Validation.isNotEmpty(phone) ||
            !Validation.isNotEmpty(department) || !Validation.isNotEmpty(semester) ||
            !Validation.isNotEmpty(password)) {
            throw new IllegalArgumentException("All fields are required.");
        }

        // 2. Format validation
        if (!Validation.isValidEmail(email)) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }

        if (!Validation.isValidPhone(phone)) {
            throw new IllegalArgumentException("Please enter a valid phone number (7-15 digits).");
        }

        if (!Validation.isValidStudentId(studentId)) {
            throw new IllegalArgumentException("Please enter a valid Student ID (alphanumeric).");
        }

        if (!Validation.isValidPassword(password)) {
            throw new IllegalArgumentException("Password must be at least 6 characters long.");
        }

        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Passwords do not match.");
        }

        // 3. Duplicate checks
        if (userDAO.findByEmail(email) != null) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }

        if (userDAO.findByStudentId(studentId) != null) {
            throw new IllegalArgumentException("An account with this Student ID already exists.");
        }

        // 4. Hash password and save
        String passwordHash = PasswordUtil.hashPassword(password);
        User student = new User(name.trim(), studentId.trim(), email.trim().toLowerCase(),
                passwordHash, phone.trim(), department.trim(), semester.trim(), "STUDENT");

        return userDAO.createUser(student);
    }

    /**
     * Creates an initial or managed administrator account.
     */
    public boolean registerAdmin(String name, String email, String phone,
                                 String department, String password) throws Exception {
        if (!Validation.isNotEmpty(name) || !Validation.isNotEmpty(email) ||
            !Validation.isNotEmpty(password)) {
            throw new IllegalArgumentException("Name, email and password are required.");
        }

        if (!Validation.isValidEmail(email)) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }

        if (!Validation.isValidPassword(password)) {
            throw new IllegalArgumentException("Password must be at least 6 characters long.");
        }

        if (userDAO.findByEmail(email) != null) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }

        String passwordHash = PasswordUtil.hashPassword(password);
        User admin = new User(name.trim(), null, email.trim().toLowerCase(),
                passwordHash, phone != null ? phone.trim() : "N/A",
                department != null ? department.trim() : "Administration",
                "Staff", "ADMIN");

        return userDAO.createUser(admin);
    }

    /**
     * Updates student profile details.
     */
    public boolean updateProfile(User user) throws SQLException {
        if (user == null) return false;
        if (!Validation.isNotEmpty(user.getName()) || !Validation.isNotEmpty(user.getPhone())) {
            throw new IllegalArgumentException("Name and phone cannot be empty.");
        }
        return userDAO.updateProfile(user);
    }

    /**
     * Changes user password.
     */
    public boolean changePassword(int userId, String oldPassword, String newPassword, String confirmPassword) throws Exception {
        User user = userDAO.findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found.");
        }

        if (!PasswordUtil.verifyPassword(oldPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }

        if (!Validation.isValidPassword(newPassword)) {
            throw new IllegalArgumentException("New password must be at least 6 characters.");
        }

        if (!newPassword.equals(confirmPassword)) {
            throw new IllegalArgumentException("New passwords do not match.");
        }

        String newHash = PasswordUtil.hashPassword(newPassword);
        return userDAO.updatePassword(userId, newHash);
    }

    public boolean adminExists() throws SQLException {
        return userDAO.adminExists();
    }
}
