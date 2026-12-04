package com.shopmart;

import java.util.Locale;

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
}
