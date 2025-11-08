package com.company.ias.service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Password utility service for hashing and verifying passwords
 *
 * Usage in services:
 *
 * @Autowired
 * private PasswordService passwordService;
 *
 * // Hash password before saving
 * admin.setPassword(passwordService.hashPassword(plainPassword));
 *
 * // Verify password during login
 * if (passwordService.matches(plainPassword, admin.getPassword())) {
 *     // Login successful
 * }
 */
@Component
public class PasswordService {

    private final PasswordEncoder passwordEncoder;

    public PasswordService() {
        this.passwordEncoder = new BCryptPasswordEncoder(12);
    }

    /**
     * Hash a plain text password
     *
     * @param plainPassword the plain text password
     * @return the hashed password
     */
    public String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }
        return passwordEncoder.encode(plainPassword);
    }

    /**
     * Verify a plain text password against a hashed password
     *
     * @param plainPassword the plain text password
     * @param hashedPassword the hashed password to compare against
     * @return true if the passwords match, false otherwise
     */
    public boolean matches(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null) {
            return false;
        }
        return passwordEncoder.matches(plainPassword, hashedPassword);
    }

    /**
     * Check if a password meets minimum security requirements
     *
     * @param password the password to validate
     * @return true if the password is strong enough
     */
    public boolean isPasswordStrong(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }

        boolean hasUpperCase = false;
        boolean hasLowerCase = false;
        boolean hasDigit = false;
        boolean hasSpecialChar = false;

        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) hasUpperCase = true;
            else if (Character.isLowerCase(c)) hasLowerCase = true;
            else if (Character.isDigit(c)) hasDigit = true;
            else hasSpecialChar = true;
        }

        // Require at least 3 of 4 criteria
        int criteriasMet = (hasUpperCase ? 1 : 0) + (hasLowerCase ? 1 : 0)
                         + (hasDigit ? 1 : 0) + (hasSpecialChar ? 1 : 0);

        return criteriasMet >= 3;
    }

    /**
     * Get password strength validation message
     *
     * @param password the password to validate
     * @return validation message or null if password is strong
     */
    public String getPasswordValidationMessage(String password) {
        if (password == null || password.isEmpty()) {
            return "Password is required";
        }

        if (password.length() < 8) {
            return "Password must be at least 8 characters long";
        }

        if (!isPasswordStrong(password)) {
            return "Password must contain at least 3 of: uppercase letters, lowercase letters, digits, special characters";
        }

        return null; // Password is valid
    }
}

