// NEW FILE 2: ValidationUtil.java - Input Validation
// Location: src/com/ecommerce/utils/ValidationUtil.java
// ============================================================
package com.ecommerce.utils;

import java.util.regex.Pattern;

/**
 * Utility class for input validation
 */
public class ValidationUtil {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{3,20}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    /**
     * Validate username format
     */
    public static boolean isValidUsername(String username) {
        return username != null && USERNAME_PATTERN.matcher(username).matches();
    }

    /**
     * Get username validation feedback
     */
    public static String getUsernameFeedback(String username) {
        if (username == null || username.isEmpty()) {
            return "Username cannot be empty";
        }
        if (username.length() < 3) {
            return "Username must be at least 3 characters";
        }
        if (username.length() > 20) {
            return "Username must be less than 20 characters";
        }
        if (!USERNAME_PATTERN.matcher(username).matches()) {
            return "Username can only contain letters, numbers, and underscores";
        }
        return "Valid username";
    }

    /**
     * Validate email format
     */
    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }

    /**
     * Validate full name
     */
    public static boolean isValidFullName(String fullName) {
        return fullName != null && fullName.trim().length() >= 2 && fullName.trim().length() <= 50;
    }

    /**
     * Sanitize input to prevent injection attacks
     */
    public static String sanitizeInput(String input) {
        if (input == null) return "";
        // Remove potentially dangerous characters
        return input.replaceAll("[<>\"';]", "").trim();
    }
}