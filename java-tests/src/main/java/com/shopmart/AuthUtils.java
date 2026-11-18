package com.shopmart;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Authentication and input validation utilities mirroring src/app/api/register/route.ts and src/lib/auth.ts.
 */
public final class AuthUtils {

    public static final int MIN_PASSWORD_LENGTH = 6;

    private AuthUtils() {}

    /**
     * Trims whitespace and converts email to lowercase.
     */
    public static String normalizeEmail(String email) {
        if (email == null) {
            throw new IllegalArgumentException("Email cannot be null.");
        }
        return email.trim().toLowerCase();
    }

    /**
     * Validates that password is non-null and meets minimum length requirement.
     */
    public static boolean validatePasswordLength(String password) {
        return password != null && password.length() >= MIN_PASSWORD_LENGTH;
    }

    /**
     * Hashes a plaintext password using BCrypt (10 rounds).
     */
    public static String hashPassword(String plaintext) {
        if (plaintext == null || plaintext.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        return BCrypt.hashpw(plaintext, BCrypt.gensalt(10));
    }

    /**
     * Verifies a plaintext password against a BCrypt hash.
     */
    public static boolean verifyPassword(String plaintext, String hashed) {
        if (plaintext == null || hashed == null || hashed.isEmpty()) {
            return false;
        }
        return BCrypt.checkpw(plaintext, hashed);
    }

    /**
     * Validates registration fields and returns a validation status message ("OK" if valid).
     */
    public static String validateRegistration(String name, String email, String password) {
        if (name == null || name.trim().isEmpty()
                || email == null || email.trim().isEmpty()
                || password == null || password.isEmpty()) {
            return "All fields are required.";
        }
        if (!email.contains("@") || !email.contains(".")) {
            return "Invalid email format.";
        }
        if (!validatePasswordLength(password)) {
            return "Password must be at least 6 characters.";
        }
        return "OK";
    }
}
