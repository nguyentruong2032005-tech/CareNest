package com.carenest.auth.controller;

import com.carenest.auth.dto.UserSessionDTO;
import com.carenest.common.util.RememberMeUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Handles user logout via POST to prevent CSRF-forced sign-outs (UC-02).
 */
@WebServlet(name = "LogoutController", urlPatterns = {"/logout"})
public class LogoutController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        UserSessionDTO user = AuthSessionHelper.getCurrentUser(request);
        if (user != null) {
            response.sendRedirect(request.getContextPath() + user.getDashboardPath());
            return;
        }
        response.sendRedirect(request.getContextPath() + "/login");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        RememberMeUtil.clearCookie(request, response);
        response.sendRedirect(request.getContextPath() + "/login?msg=logged_out");
    }
}
