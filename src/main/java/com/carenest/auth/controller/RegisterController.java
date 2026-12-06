package com.carenest.auth.controller;

import com.carenest.auth.dao.AuthDAO;
import com.carenest.auth.dto.UserSessionDTO;
import com.carenest.common.entity.User;
import com.carenest.common.util.PasswordUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.regex.Pattern;

/**
 * Handles customer self-registration (UC-01: ELDERLY or FAMILY only).
 */
@WebServlet(name = "RegisterController", urlPatterns = {"/register"})
public class RegisterController extends HttpServlet {

    private static final Pattern VN_PHONE_PATTERN = Pattern.compile("^0[0-9]{9,10}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final AuthDAO authDAO = new AuthDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        UserSessionDTO currentUser = AuthSessionHelper.getCurrentUser(request);
        if (currentUser != null) {
            response.sendRedirect(request.getContextPath() + currentUser.getDashboardPath());
            return;
        }
        AuthSessionHelper.forwardAuth(request, response, "register");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String role = request.getParameter("role");
        String fullName = request.getParameter("fullName");
        String rawPhone = request.getParameter("phone");
        String rawEmail = request.getParameter("email");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        String phone = AuthDAO.normalizePhone(rawPhone);
        String email = rawEmail != null ? rawEmail.trim() : "";

        request.setAttribute("prefillRole", role);
        request.setAttribute("prefillFullName", fullName != null ? fullName.trim() : "");
        request.setAttribute("prefillPhone", phone);
        request.setAttribute("prefillEmail", email);

        // Strictly allow only customer self-registration roles
        if (!"ELDERLY".equals(role) && !"FAMILY".equals(role)) {
            request.setAttribute("errorMessage", "Loại tài khoản đăng ký không hợp lệ.");
            AuthSessionHelper.forwardAuth(request, response, "register");
            return;
        }
        if (fullName == null || fullName.trim().length() < 2) {
            request.setAttribute("errorMessage", "Vui lòng nhập họ và tên hợp lệ.");
            AuthSessionHelper.forwardAuth(request, response, "register");
            return;
        }
        if (!VN_PHONE_PATTERN.matcher(phone).matches()) {
            request.setAttribute("errorMessage", "Số điện thoại phải bắt đầu bằng số 0 và gồm 10–11 chữ số.");
            AuthSessionHelper.forwardAuth(request, response, "register");
            return;
        }
        if (!email.isEmpty() && !EMAIL_PATTERN.matcher(email).matches()) {
            request.setAttribute("errorMessage", "Định dạng email không hợp lệ.");
            AuthSessionHelper.forwardAuth(request, response, "register");
            return;
        }

        String pwdError = PasswordUtil.validatePasswordForRole(password, role, phone);
        if (pwdError != null) {
            request.setAttribute("errorMessage", pwdError);
            AuthSessionHelper.forwardAuth(request, response, "register");
            return;
        }
        if (!password.equals(confirmPassword)) {
            request.setAttribute("errorMessage", "Mật khẩu xác nhận không khớp.");
            AuthSessionHelper.forwardAuth(request, response, "register");
            return;
        }

        try {
            if (authDAO.isPhoneBlocked(phone)) {
                request.setAttribute("errorMessage", "Số điện thoại này đang nằm trong danh sách hạn chế sử dụng dịch vụ.");
                AuthSessionHelper.forwardAuth(request, response, "register");
                return;
            }
            if (authDAO.existsByPhone(phone)) {
                request.setAttribute("errorMessage", "Số điện thoại này đã được đăng ký. Vui lòng chuyển sang Đăng nhập.");
                AuthSessionHelper.forwardAuth(request, response, "register");
                return;
            }
            if (!email.isEmpty() && authDAO.existsByEmail(email)) {
                request.setAttribute("errorMessage", "Email này đã được sử dụng cho tài khoản khác.");
                AuthSessionHelper.forwardAuth(request, response, "register");
                return;
            }

            User newUser = new User();
            newUser.setFullName(fullName.trim());
            newUser.setPhone(phone);
            newUser.setEmail(email.isEmpty() ? null : email);
            newUser.setPasswordHash(PasswordUtil.hashPassword(password));
            newUser.setRole(role);
            newUser.setStatus("ACTIVE");
            newUser.setEasyMode("ELDERLY".equals(role));

            authDAO.registerCustomer(newUser);
            User createdUser = authDAO.findById(newUser.getUserId());
            AuthSessionHelper.completeLogin(request, response, createdUser,
                    "Đăng ký tài khoản thành công! Chào mừng " + createdUser.getFullName() + " đến với AnTâmCare.");
        } catch (SQLException e) {
            throw new ServletException("Database error during registration", e);
        }
    }
}
