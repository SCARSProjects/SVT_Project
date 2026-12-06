package com.shopmart;

import java.util.Locale;
import org.mindrot.jbcrypt.BCrypt;

public final class AuthUtils {
    private AuthUtils() {
    }

    public static String normalizeEmail(String email) {
        if (email == null) {
            throw new IllegalArgumentException("Email must not be null");
        }
        return email.trim().toLowerCase(Locale.ROOT);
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
        if (password.length() < 6) {
            return "Password must be at least 6 characters.";
        }
        return "OK";
    }

    public static boolean validatePasswordLength(String password) {
        return password != null && password.length() >= 6;
    }

    public static String hashPassword(String rawPassword) {
        if (rawPassword == null) {
            throw new IllegalArgumentException("Password must not be null");
        }
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt());
    }

    public static boolean verifyPassword(String rawPassword, String hashedPassword) {
        if (rawPassword == null || hashedPassword == null) {
            return false;
        }
        return BCrypt.checkpw(rawPassword, hashedPassword);
    }
}
