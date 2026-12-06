package com.carenest.auth.controller;

import com.carenest.auth.dao.AuthDAO;
import com.carenest.auth.dto.UserSessionDTO;
import com.carenest.auth.service.OtpDeliveryService;
import com.carenest.auth.service.OtpDeliveryService.Channel;
import com.carenest.common.entity.User;
import com.carenest.common.util.OtpDeliveryException;
import com.carenest.common.util.OtpUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;

/**
 * Step 1 of UC-04: Accepts phone/email, routes OTP via real SMS (TextBee) or Gmail SMTP, and applies anti-enumeration.
 */
@WebServlet(name = "ForgotPasswordController", urlPatterns = {"/forgot-password"})
public class ForgotPasswordController extends HttpServlet {

    static final String RESET_TARGET_ID_ATTR = "resetTargetUserId";
    static final String RESET_TARGET_INPUT_ATTR = "resetTargetIdentifier";
    static final String RESET_TARGET_CHANNEL_ATTR = "resetTargetChannel";
    static final String RESET_LAST_SENT_ATTR = "resetOtpLastSent";
    static final String RESET_OTP_FAIL_ATTR = "resetOtpFailCount";
    static final String RESET_VERIFIED_ID_ATTR = "resetVerifiedUserId";

    private final AuthDAO authDAO = new AuthDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        UserSessionDTO currentUser = AuthSessionHelper.getCurrentUser(request);
        if (currentUser != null) {
            response.sendRedirect(request.getContextPath() + currentUser.getDashboardPath());
            return;
        }
        AuthSessionHelper.forwardAuth(request, response, "forgot");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(true);
        String identifier = request.getParameter("identifier");
        String fromStep = request.getParameter("fromStep");
        boolean isResendFromVerify = "verify-otp".equals(fromStep)
                && session.getAttribute(RESET_TARGET_INPUT_ATTR) != null;
        String errorMode = isResendFromVerify ? "verify-otp" : "forgot";

        String trimmed = identifier != null ? identifier.trim() : "";
        request.setAttribute("prefillIdentifier", trimmed);

        Channel channel = OtpDeliveryService.detectChannel(trimmed);
        String formatError = OtpDeliveryService.validateIdentifierFormat(trimmed, channel);
        if (formatError != null) {
            request.setAttribute("errorMessage", formatError);
            AuthSessionHelper.forwardAuth(request, response, "forgot");
            return;
        }

        if (AuthSessionHelper.isResendOnCooldown(session, RESET_LAST_SENT_ATTR)) {
            long sec = AuthSessionHelper.remainingCooldownSeconds(session, RESET_LAST_SENT_ATTR);
            request.setAttribute("errorMessage", "Vui lòng đợi " + sec + " giây trước khi yêu cầu gửi lại mã mới.");
            AuthSessionHelper.forwardAuth(request, response, errorMode);
            return;
        }

        if (!OtpDeliveryService.isChannelConfigured(channel)) {
            request.setAttribute("errorMessage", OtpDeliveryService.getUnconfiguredMessage(channel));
            AuthSessionHelper.forwardAuth(request, response, errorMode);
            return;
        }

        String displayTarget = channel == Channel.SMS ? AuthDAO.normalizePhone(trimmed) : trimmed;

        try {
            session.removeAttribute(RESET_VERIFIED_ID_ATTR);
            session.setAttribute(RESET_TARGET_INPUT_ATTR, displayTarget);
            session.setAttribute(RESET_TARGET_CHANNEL_ATTR, channel.name());
            session.setAttribute(RESET_LAST_SENT_ATTR, LocalDateTime.now());
            session.setAttribute(RESET_OTP_FAIL_ATTR, 0);

            User user = authDAO.findByPhoneOrEmail(trimmed);
            if (user != null && !user.isBlocked() && "ACTIVE".equals(user.getStatus())) {
                String otp = OtpUtil.generateSixDigitOtp();
                authDAO.saveOtp(user.getUserId(), otp,
                        LocalDateTime.now().plusMinutes(AuthSessionHelper.OTP_EXPIRY_MINUTES));
                try {
                    OtpDeliveryService.sendOtp(user, channel, otp, "RESET_PASSWORD");
                    session.setAttribute(RESET_TARGET_ID_ATTR, user.getUserId());
                } catch (OtpDeliveryException ex) {
                    authDAO.clearOtp(user.getUserId());
                    session.removeAttribute(RESET_TARGET_ID_ATTR);
                    session.removeAttribute(RESET_LAST_SENT_ATTR);
                    request.setAttribute("errorMessage", ex.getMessage());
                    AuthSessionHelper.forwardAuth(request, response, errorMode);
                    return;
                }
            } else {
                session.removeAttribute(RESET_TARGET_ID_ATTR);
            }

            String channelMsg = channel == Channel.EMAIL
                    ? "Nếu email tồn tại và đang hoạt động, mã OTP 6 số đã được gửi qua Gmail tới hộp thư của bạn (hiệu lực 5 phút)."
                    : "Nếu số điện thoại tồn tại và đang hoạt động, tin nhắn SMS chứa mã OTP 6 số đã được gửi tới máy của bạn (hiệu lực 5 phút).";
            session.setAttribute("flashInfo", channelMsg);
            response.sendRedirect(request.getContextPath() + "/verify-otp");
        } catch (SQLException e) {
            throw new ServletException("Database error generating reset OTP", e);
        }
    }
}
