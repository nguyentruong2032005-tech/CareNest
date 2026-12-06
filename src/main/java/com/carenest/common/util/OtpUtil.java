package com.carenest.common.util;

import java.security.SecureRandom;

/**
 * Generates cryptographically strong numeric OTP codes.
 */
public final class OtpUtil {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private OtpUtil() {
    }

    /**
     * Generates a 6-digit OTP code using {@link SecureRandom}.
     */
    public static String generateSixDigitOtp() {
        int code = SECURE_RANDOM.nextInt(1_000_000);
        return String.format("%06d", code);
    }
}
