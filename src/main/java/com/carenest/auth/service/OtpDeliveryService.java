package com.carenest.auth.service;

import com.carenest.auth.dao.AuthDAO;
import com.carenest.common.entity.User;
import com.carenest.common.util.EmailUtil;
import com.carenest.common.util.OtpDeliveryException;
import com.carenest.common.util.SmsUtil;
import java.util.regex.Pattern;

/**
 * Coordinates real OTP channel routing:
 * - Email identifier -&gt; real Gmail SMTP ({@link EmailUtil})
 * - Phone identifier -&gt; real TextBee Android SMS Gateway ({@link SmsUtil})
 */
public final class OtpDeliveryService {

    public enum Channel {
        EMAIL,
        SMS
    }

    private static final Pattern VN_PHONE_PATTERN = Pattern.compile("^0[0-9]{9,10}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private OtpDeliveryService() {
    }

    public static Channel detectChannel(String identifier) {
        return identifier != null && identifier.contains("@") ? Channel.EMAIL : Channel.SMS;
    }

    public static String validateIdentifierFormat(String identifier, Channel channel) {
        if (identifier == null || identifier.isBlank()) {
            return "Vui lòng nhập số điện thoại hoặc email đã đăng ký.";
        }
        String trimmed = identifier.trim();
        if (channel == Channel.EMAIL) {
            if (!EMAIL_PATTERN.matcher(trimmed).matches()) {
                return "Địa chỉ email không đúng định dạng (ví dụ: ten@gmail.com).";
            }
            return null;
        }
        String normalizedPhone = AuthDAO.normalizePhone(trimmed);
        if (!VN_PHONE_PATTERN.matcher(normalizedPhone).matches()) {
            return "Số điện thoại phải bắt đầu bằng số 0 (hoặc +84) và gồm 10–11 chữ số.";
        }
        return null;
    }

    public static boolean isChannelConfigured(Channel channel) {
        return channel == Channel.EMAIL ? EmailUtil.isConfigured() : SmsUtil.isConfigured();
    }

    public static String getUnconfiguredMessage(Channel channel) {
        if (channel == Channel.EMAIL) {
            return "Hệ thống chưa cấu hình Gmail thật. Vui lòng điền Gmail và App Password 16 ký tự vào src/main/resources/mail.properties.";
        }
        return "Hệ thống chưa cấu hình cổng SMS TextBee thật. Vui lòng điền API Key vào src/main/resources/sms.properties.";
    }

    public static void sendOtp(User user, Channel channel, String otpCode, String purpose)
            throws OtpDeliveryException {
        if (channel == Channel.EMAIL) {
            EmailUtil.sendOtpEmail(user.getEmail(), user.getFullName(), otpCode, purpose);
        } else {
            SmsUtil.sendOtpSms(user.getPhone(), otpCode, purpose);
        }
    }
}
