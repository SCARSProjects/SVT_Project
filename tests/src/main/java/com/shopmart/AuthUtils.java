package com.shopmart;

import org.mindrot.jbcrypt.BCrypt;
import java.util.Locale;

public final class AuthUtils {
    public static final int MIN_PASSWORD_LENGTH = 6;

    private AuthUtils() {
    }

    public static String normalizeEmail(String email) {
        if (email == null) {
            throw new IllegalArgumentException("Email must not be null");
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }

    public static boolean validatePasswordLength(String password) {
        return password != null && password.length() >= MIN_PASSWORD_LENGTH;
    }

    public static String hashPassword(String plaintext) {
        if (plaintext == null || plaintext.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        return BCrypt.hashpw(plaintext, BCrypt.gensalt(10));
    }

    public static boolean verifyPassword(String plaintext, String hashed) {
        if (plaintext == null || hashed == null || hashed.isEmpty()) {
            return false;
        }
        return BCrypt.checkpw(plaintext, hashed);
    }

    public static String validateRegistration(String name, String email, String password) {
        if (name == null || name.isBlank()
                || email == null || email.isBlank()
                || password == null || password.isBlank()) {
            return "All fields are required.";
        }
        if (!email.trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            return "Invalid email format.";
        }
        if (!validatePasswordLength(password)) {
            return "Password must be at least 6 characters.";
        }
        return "OK";
    }
}
