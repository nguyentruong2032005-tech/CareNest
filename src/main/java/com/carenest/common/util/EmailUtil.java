package com.carenest.common.util;

import jakarta.mail.Authenticator;
import jakarta.mail.AuthenticationFailedException;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Real Gmail SMTP delivery utility powered by Jakarta Mail (Eclipse Angus).
 * Reads credentials dynamically from {@code src/main/resources/mail.properties}.
 */
public final class EmailUtil {

    private static final Logger LOGGER = Logger.getLogger(EmailUtil.class.getName());
    private static final String PROPERTIES_FILE = "mail.properties";
    private static final String PLACEHOLDER_PREFIX = "nhap_";

    private EmailUtil() {
    }

    public static boolean isConfigured() {
        Properties props = loadProperties();
        if (props == null) {
            return false;
        }
        String username = trimOrEmpty(props.getProperty("mail.smtp.username"));
        String appPassword = stripSpaces(props.getProperty("mail.smtp.appPassword"));
        return !username.isEmpty()
                && !appPassword.isEmpty()
                && !username.startsWith(PLACEHOLDER_PREFIX)
                && !appPassword.startsWith(PLACEHOLDER_PREFIX);
    }

    /**
     * Sends a 6-digit OTP email through Gmail SMTP STARTTLS.
     */
    public static void sendOtpEmail(String recipientEmail, String fullName, String otpCode, String purpose)
            throws OtpDeliveryException {
        if (recipientEmail == null || recipientEmail.isBlank()) {
            throw new OtpDeliveryException("Tài khoản chưa có địa chỉ Email hợp lệ để nhận mã OTP.");
        }

        Properties cfg = loadProperties();
        if (cfg == null) {
            throw new OtpDeliveryException(
                    "Chưa tìm thấy file cấu hình Gmail (src/main/resources/mail.properties).");
        }

        String host = trimOrDefault(cfg.getProperty("mail.smtp.host"), "smtp.gmail.com");
        String port = trimOrDefault(cfg.getProperty("mail.smtp.port"), "587");
        String username = trimOrEmpty(cfg.getProperty("mail.smtp.username"));
        String appPassword = stripSpaces(cfg.getProperty("mail.smtp.appPassword"));
        String fromName = trimOrDefault(cfg.getProperty("mail.from.name"), "AnTâmCare Support");

        if (username.isEmpty() || appPassword.isEmpty()
                || username.startsWith(PLACEHOLDER_PREFIX) || appPassword.startsWith(PLACEHOLDER_PREFIX)) {
            throw new OtpDeliveryException(
                    "Hệ thống chưa cấu hình Gmail & App Password trong src/main/resources/mail.properties.");
        }

        Properties smtpProps = new Properties();
        smtpProps.put("mail.smtp.auth", "true");
        smtpProps.put("mail.smtp.starttls.enable", "true");
        smtpProps.put("mail.smtp.starttls.required", "true");
        smtpProps.put("mail.smtp.host", host);
        smtpProps.put("mail.smtp.port", port);
        smtpProps.put("mail.smtp.ssl.trust", host);
        smtpProps.put("mail.smtp.ssl.protocols", "TLSv1.2 TLSv1.3");
        smtpProps.put("mail.smtp.connectiontimeout", "10000");
        smtpProps.put("mail.smtp.timeout", "15000");
        smtpProps.put("mail.smtp.writetimeout", "15000");

        Session mailSession = Session.getInstance(smtpProps, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, appPassword);
            }
        });

        boolean isReset = "RESET_PASSWORD".equals(purpose);
        String subject = isReset
                ? "[AnTâmCare] Mã OTP khôi phục mật khẩu của bạn"
                : "[AnTâmCare] Mã OTP đăng nhập tài khoản của bạn";

        try {
            MimeMessage message = new MimeMessage(mailSession);
            message.setFrom(new InternetAddress(username, fromName, "UTF-8"));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail.trim(), false));
            message.setSubject(subject, "UTF-8");
            message.setContent(buildOtpHtml(fullName, otpCode, isReset), "text/html; charset=UTF-8");

            Transport.send(message);
            LOGGER.log(Level.INFO, "[AnTamCare MAIL] Sent OTP email ({0}) to {1}",
                    new Object[]{purpose, recipientEmail.trim()});
        } catch (AuthenticationFailedException e) {
            LOGGER.log(Level.SEVERE, "Gmail SMTP authentication failed for " + username, e);
            throw new OtpDeliveryException(
                    "Xác thực Gmail thất bại. Vui lòng kiểm tra lại Gmail và Google App Password 16 ký tự trong mail.properties.", e);
        } catch (MessagingException | UnsupportedEncodingException e) {
            LOGGER.log(Level.SEVERE, "Failed to send OTP email to " + recipientEmail, e);
            throw new OtpDeliveryException(
                    "Không thể gửi Email OTP qua Gmail lúc này. Vui lòng kiểm tra kết nối mạng và thử lại.", e);
        }
    }

    private static String buildOtpHtml(String fullName, String otpCode, boolean isReset) {
        String safeName = escapeHtml(fullName != null && !fullName.isBlank() ? fullName.trim() : "Quý khách");
        String safeOtp = escapeHtml(otpCode);
        String actionText = isReset
                ? "đặt lại mật khẩu tài khoản <strong>AnTâmCare</strong>"
                : "đăng nhập nhanh vào tài khoản <strong>AnTâmCare</strong>";

        return """
                <div style="font-family: Arial, Helvetica, sans-serif; max-width: 560px; margin: 0 auto; background: #f8fafc; padding: 24px; border-radius: 16px;">
                  <div style="background: #ffffff; border: 1px solid #e2e8f0; border-radius: 16px; overflow: hidden;">
                    <div style="background: #0d9488; color: #ffffff; padding: 20px 24px;">
                      <h2 style="margin: 0; font-size: 20px;">AnTâmCare — Chăm sóc tận tâm</h2>
                      <p style="margin: 6px 0 0; font-size: 13px; color: #ccfbf1;">Mã xác thực bảo mật 1 lần (OTP)</p>
                    </div>
                    <div style="padding: 24px; color: #1e293b; font-size: 15px; line-height: 1.6;">
                      <p style="margin-top: 0;">Xin chào <strong>%s</strong>,</p>
                      <p>Bạn vừa yêu cầu mã xác nhận để %s. Vui lòng nhập 6 chữ số dưới đây:</p>
                      <div style="margin: 20px 0; padding: 16px; background: #f0fdfa; border: 2px dashed #0d9488; border-radius: 12px; text-align: center;">
                        <span style="font-size: 32px; font-weight: bold; letter-spacing: 8px; color: #0f766e;">%s</span>
                      </div>
                      <p style="font-size: 14px; color: #475569;">
                        Mã có hiệu lực trong vòng <strong>5 phút</strong>. Vì lý do an toàn, tuyệt đối không đọc hoặc chia sẻ mã này cho bất kỳ ai.
                      </p>
                      <p style="font-size: 13px; color: #64748b; margin-bottom: 0;">
                        Nếu bạn không thực hiện yêu cầu này, vui lòng bỏ qua email này.
                      </p>
                    </div>
                  </div>
                </div>
                """.formatted(safeName, actionText, safeOtp);
    }

    private static Properties loadProperties() {
        try (InputStream is = EmailUtil.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
            if (is == null) {
                return null;
            }
            Properties props = new Properties();
            props.load(new InputStreamReader(is, StandardCharsets.UTF_8));
            return props;
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Unable to read " + PROPERTIES_FILE, e);
            return null;
        }
    }

    private static String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private static String trimOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    private static String trimOrDefault(String value, String fallback) {
        String trimmed = trimOrEmpty(value);
        return trimmed.isEmpty() ? fallback : trimmed;
    }

    private static String stripSpaces(String value) {
        return value == null ? "" : value.replaceAll("\\s+", "");
    }
}
