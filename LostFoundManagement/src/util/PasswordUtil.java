package util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Utility class for secure password hashing and verification.
 * Supports SHA-256 with cryptographic salt, as well as verification
 * against standard SHA-256 hex hashes (e.g. for seed test data).
 */
public class PasswordUtil {

    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * Hashes a password using SHA-256 with a random salt.
     * Returns a format of: saltBase64$hashHex
     *
     * @param plainPassword the raw password
     * @return saltBase64$hashHex
     */
    public static String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        String saltBase64 = Base64.getEncoder().encodeToString(salt);
        String hashHex = sha256(saltBase64 + plainPassword);
        return saltBase64 + "$" + hashHex;
    }

    /**
     * Verifies a plain password against a stored hash.
     * Handles both 'salt$hash' format and raw 64-character SHA-256 hex format.
     *
     * @param plainPassword the candidate password
     * @param storedHash the stored hash string
     * @return true if password matches, false otherwise
     */
    public static boolean verifyPassword(String plainPassword, String storedHash) {
        if (plainPassword == null || storedHash == null || storedHash.isEmpty()) {
            return false;
        }

        // Salted hash format: salt$hash
        if (storedHash.contains("$")) {
            String[] parts = storedHash.split("\\$", 2);
            if (parts.length != 2) {
                return false;
            }
            String salt = parts[0];
            String expectedHash = parts[1];
            String computedHash = sha256(salt + plainPassword);
            return slowEquals(expectedHash, computedHash);
        }

        // Raw SHA-256 hex format (64 chars, used by sample database seed data)
        if (storedHash.length() == 64) {
            String computedHex = sha256(plainPassword);
            return slowEquals(storedHash.toLowerCase(), computedHex.toLowerCase());
        }

        return false;
    }

    /**
     * Computes the SHA-256 hash of an input string and returns hex representation.
     */
    public static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }

    /**
     * Constant-time string comparison to prevent timing attacks.
     */
    private static boolean slowEquals(String a, String b) {
        if (a == null || b == null) {
            return false;
        }
        int diff = a.length() ^ b.length();
        for (int i = 0; i < a.length() && i < b.length(); i++) {
            diff |= a.charAt(i) ^ b.charAt(i);
        }
        return diff == 0;
    }
}
