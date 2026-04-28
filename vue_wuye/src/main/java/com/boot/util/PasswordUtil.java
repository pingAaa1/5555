package com.boot.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * BCrypt password utility - replaces insecure MD5.java
 */
public class PasswordUtil {

    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public static String encode(String rawPassword) {
        return encoder.encode(rawPassword);
    }

    public static boolean matches(String rawPassword, String encodedPassword) {
        if (rawPassword == null || encodedPassword == null) return false;
        return encoder.matches(rawPassword, encodedPassword);
    }

    public static boolean isBcryptHash(String password) {
        if (password == null) return false;
        return password.startsWith("$2a$") || password.startsWith("$2b$") || password.startsWith("$2y$");
    }

    /**
     * Legacy MD5 (32 lowercase hex) format detector.
     */
    public static boolean isLegacyMd5Hash(String password) {
        if (password == null) return false;
        return password.matches("^[a-fA-F0-9]{32}$");
    }

    public static boolean matchesLegacyMd5(String rawPassword, String legacyMd5Hash) {
        if (rawPassword == null || legacyMd5Hash == null) return false;
        String md5 = MD5.getMD5(rawPassword);
        return md5 != null && md5.equalsIgnoreCase(legacyMd5Hash);
    }
}
