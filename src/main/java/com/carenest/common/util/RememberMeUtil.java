package com.carenest.common.util;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Signed Remember-Me cookie helper so login persists across server restarts/redeploys.
 */
public final class RememberMeUtil {

    private static final String COOKIE_NAME = "CARENEST_REMEMBER";
    private static final int MAX_AGE_SECONDS = 7 * 24 * 60 * 60; // 7 days
    private static final String SECRET = System.getenv("CARENEST_REMEMBER_SECRET") != null
            ? System.getenv("CARENEST_REMEMBER_SECRET")
            : "CareNest_Dev_RememberMe_Secret_2026";

    private RememberMeUtil() {
    }

    public static void setCookie(HttpServletRequest req, HttpServletResponse res, int userId) {
        String payload = String.valueOf(userId);
        String sig = sign(payload);
        Cookie cookie = new Cookie(COOKIE_NAME, payload + "." + sig);
        cookie.setHttpOnly(true);
        cookie.setMaxAge(MAX_AGE_SECONDS);
        String ctx = req.getContextPath();
        cookie.setPath((ctx == null || ctx.isEmpty()) ? "/" : ctx);
        res.addCookie(cookie);
    }

    public static void clearCookie(HttpServletRequest req, HttpServletResponse res) {
        Cookie cookie = new Cookie(COOKIE_NAME, "");
        cookie.setHttpOnly(true);
        cookie.setMaxAge(0);
        String ctx = req.getContextPath();
        cookie.setPath((ctx == null || ctx.isEmpty()) ? "/" : ctx);
        res.addCookie(cookie);
    }

    public static Integer getUserIdFromCookie(HttpServletRequest req) {
        Cookie[] cookies = req.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie c : cookies) {
            if (COOKIE_NAME.equals(c.getName()) && c.getValue() != null) {
                String[] parts = c.getValue().split("\\.", 2);
                if (parts.length == 2 && sign(parts[0]).equals(parts[1])) {
                    try {
                        return Integer.parseInt(parts[0]);
                    } catch (NumberFormatException ignored) {
                        return null;
                    }
                }
            }
        }
        return null;
    }

    private static String sign(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] raw = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(raw);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to sign remember-me token", e);
        }
    }
}
