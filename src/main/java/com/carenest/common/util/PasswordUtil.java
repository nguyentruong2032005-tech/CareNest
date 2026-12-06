package com.carenest.common.util;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Set;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Password hashing (PBKDF2WithHmacSHA256) and role-aware password policy validation.
 */
public final class PasswordUtil {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 65_536;
    private static final int SALT_BYTES = 16;
    private static final int HASH_BITS = 256;
    private static final String PREFIX = "pbkdf2";

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private static final Set<String> COMMON_WEAK_PASSWORDS = Set.of(
            "123456", "000000", "111111", "222222", "654321",
            "12345678", "87654321", "abcdef", "password", "qwerty"
    );

    private PasswordUtil() {
    }

    /**
     * Hashes a plain password using a random 16-byte salt and PBKDF2-HMAC-SHA256.
     */
    public static String hashPassword(String rawPassword) {
        if (rawPassword == null || rawPassword.isEmpty()) {
            throw new IllegalArgumentException("Password must not be empty");
        }
        byte[] salt = new byte[SALT_BYTES];
        SECURE_RANDOM.nextBytes(salt);
        byte[] hash = pbkdf2(rawPassword.toCharArray(), salt, ITERATIONS, HASH_BITS);
        return PREFIX + "$" + ITERATIONS + "$"
                + Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(hash);
    }

    /**
     * Verifies a plain password against a stored PBKDF2 hash in constant time.
     */
    public static boolean verifyPassword(String rawPassword, String storedHash) {
        if (rawPassword == null || storedHash == null || storedHash.isBlank()) {
            return false;
        }
        String[] parts = storedHash.split("\\$");
        if (parts.length != 4 || !PREFIX.equals(parts[0])) {
            return false;
        }
        try {
            int iterations = Integer.parseInt(parts[1]);
            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[3]);
            byte[] actualHash = pbkdf2(rawPassword.toCharArray(), salt, iterations, expectedHash.length * 8);
            return MessageDigest.isEqual(expectedHash, actualHash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /**
     * Validates password strength according to role UX &amp; security policy:
     * - ELDERLY / FAMILY: friendly min 6 chars (no special char required), blocks common weak passwords &amp; phone.
     * - CAREGIVER / STAFF / MANAGER: min 8 chars, must include both letters and digits.
     *
     * @return null if valid, or a Vietnamese validation message if invalid
     */
    public static String validatePasswordForRole(String password, String role, String phone) {
        if (password == null || password.isEmpty()) {
            return "Vui lòng nhập mật khẩu.";
        }
        if (!password.equals(password.trim())) {
            return "Mật khẩu không được chứa khoảng trắng ở đầu hoặc cuối.";
        }

        boolean isCustomerRole = "ELDERLY".equals(role) || "FAMILY".equals(role);
        if (isCustomerRole) {
            if (password.length() < 6) {
                return "Mật khẩu cần tối thiểu 6 ký tự để đảm bảo an toàn và vẫn dễ nhớ.";
            }
            if (COMMON_WEAK_PASSWORDS.contains(password.toLowerCase())) {
                return "Mật khẩu này quá đơn giản (ví dụ 123456, 000000). Vui lòng chọn mật khẩu dễ nhớ nhưng riêng tư hơn.";
            }
            if (phone != null && !phone.isBlank()) {
                String cleanPhone = phone.replaceAll("\\s+", "");
                if (password.equals(cleanPhone)) {
                    return "Mật khẩu không nên trùng với số điện thoại đăng nhập.";
                }
            }
            return null;
        }

        // Stricter policy for operational roles (CAREGIVER, STAFF, MANAGER)
        if (password.length() < 8) {
            return "Mật khẩu nhân sự vận hành cần tối thiểu 8 ký tự.";
        }
        boolean hasLetter = password.chars().anyMatch(Character::isLetter);
        boolean hasDigit = password.chars().anyMatch(Character::isDigit);
        if (!hasLetter || !hasDigit) {
            return "Mật khẩu nhân sự cần bao gồm cả chữ cái và chữ số.";
        }
        return null;
    }

    /**
     * Constant-time string equality check (used for OTP comparison).
     */
    public static boolean slowEquals(String a, String b) {
        if (a == null || b == null) {
            return false;
        }
        return MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
    }

    private static byte[] pbkdf2(char[] password, byte[] salt, int iterations, int keyBits) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, keyBits);
            SecretKeyFactory skf = SecretKeyFactory.getInstance(ALGORITHM);
            return skf.generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Password hashing failure", e);
        }
    }
}
