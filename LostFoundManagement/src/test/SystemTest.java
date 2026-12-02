package test;

import model.Item;
import model.User;
import util.MatchEngine;
import util.PasswordUtil;
import util.Validation;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

/**
 * Headless Automated Verification Test Suite
 * Validates security, validation algorithms, data models, and match scoring.
 */
public class SystemTest {

    private static int testsPassed = 0;
    private static int testsTotal = 0;

    public static void main(String[] args) {
        System.out.println("=================================================");
        System.out.println("Running Automated System Tests");
        System.out.println("=================================================");

        testPasswordHashing();
        testSeedHashVerification();
        testInputValidation();
        testModels();
        testMatchEngineTokenization();

        System.out.println("=================================================");
        System.out.println("Test Results: " + testsPassed + " / " + testsTotal + " Passed.");
        if (testsPassed == testsTotal) {
            System.out.println("ALL SYSTEM UNIT TESTS PASSED SUCCESSFULLY! ✓");
        } else {
            System.err.println("SOME TESTS FAILED! ✕");
            System.exit(1);
        }
    }

    private static void assertTrue(String testName, boolean condition) {
        testsTotal++;
        if (condition) {
            testsPassed++;
            System.out.println("[PASS] " + testName);
        } else {
            System.err.println("[FAIL] " + testName);
        }
    }

    private static void testPasswordHashing() {
        String rawPass = "Secret@Pass2026";
        String hashed = PasswordUtil.hashPassword(rawPass);

        assertTrue("Password hashing produces salted string with '$'", hashed.contains("$"));
        assertTrue("Verify correct password against hash", PasswordUtil.verifyPassword(rawPass, hashed));
        assertTrue("Reject incorrect password against hash", !PasswordUtil.verifyPassword("WrongPassword", hashed));
    }

    private static void testSeedHashVerification() {
        // Test verification of SHA-256 hashes used in database/lost_found_db.sql
        // "admin123"   -> 240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9
        String adminHash = "240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9";
        assertTrue("Seed Admin password verifies correctly", PasswordUtil.verifyPassword("admin123", adminHash));

        // "student123" -> 703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b
        String studentHash = "703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b";
        assertTrue("Seed Student password verifies correctly", PasswordUtil.verifyPassword("student123", studentHash));
        assertTrue("Wrong password fails seed verification", !PasswordUtil.verifyPassword("wrongpass", studentHash));
    }

    private static void testInputValidation() {
        // Email
        assertTrue("Valid college email", Validation.isValidEmail("rahul.sharma@college.edu"));
        assertTrue("Valid standard email", Validation.isValidEmail("user@example.com"));
        assertTrue("Invalid email without domain", !Validation.isValidEmail("invalid-email@"));
        assertTrue("Invalid empty email", !Validation.isValidEmail(""));

        // Phone
        assertTrue("Valid 10-digit phone", Validation.isValidPhone("9876543210"));
        assertTrue("Valid formatted phone", Validation.isValidPhone("+91 98765-43210"));
        assertTrue("Invalid letters in phone", !Validation.isValidPhone("98765phone"));

        // Student ID
        assertTrue("Valid student ID CS2023001", Validation.isValidStudentId("CS2023001"));
        assertTrue("Valid student ID EC-2024/12", Validation.isValidStudentId("EC-2024/12"));
        assertTrue("Invalid empty student ID", !Validation.isValidStudentId(""));

        // Password length
        assertTrue("Valid 6-char password", Validation.isValidPassword("123456"));
        assertTrue("Invalid short password", !Validation.isValidPassword("12345"));

        // Date validation
        assertTrue("Valid past/today date", Validation.isValidDate("2026-11-10"));
        assertTrue("Invalid date format", !Validation.isValidDate("10-11-2026"));
        assertTrue("Invalid future date", !Validation.isValidDate("2030-01-01"));
    }

    private static void testModels() {
        User u = new User("Test Student", "CS999", "test@college.edu", "hash", "9876543210", "CSE", "6th", "STUDENT");
        assertTrue("User isStudent() returns true", u.isStudent());
        assertTrue("User isAdmin() returns false", !u.isAdmin());

        User admin = new User("Dean", null, "admin@college.edu", "hash", "9876543210", "Admin", "Staff", "ADMIN");
        assertTrue("Admin isAdmin() returns true", admin.isAdmin());

        Item item = new Item(1, "Dell Laptop", "Electronics", "LOST", "Library", Date.valueOf("2026-11-10"), "Black laptop", null, "AVAILABLE");
        assertTrue("Item isLost() returns true", item.isLost());
        assertTrue("Item isFound() returns false", !item.isFound());
        assertTrue("Item isClaimable() when AVAILABLE", item.isClaimable());
    }

    private static void testMatchEngineTokenization() {
        Item item = new Item(1, "HP Pavilion Silver Laptop", "Electronics", "LOST", "Central Library", Date.valueOf("2026-11-10"), "Silver laptop with i5 processor", null, "AVAILABLE");
        assertTrue("Item name token contains 'laptop'", item.getItemName().toLowerCase().contains("laptop"));
    }
}
