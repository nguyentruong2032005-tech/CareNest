package com.carenest.common;

import com.carenest.auth.dto.UserSessionDTO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Serves role-specific workspace landing views protected by {@link com.carenest.common.filter.AuthFilter}.
 */
@WebServlet(name = "DashboardController", urlPatterns = {
    "/elderly/dashboard",
    "/family/dashboard",
    "/caregiver/dashboard",
    "/staff/dashboard",
    "/manager/dashboard"
})
public class DashboardController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        UserSessionDTO currentUser = session != null
                ? (UserSessionDTO) session.getAttribute("currentUser")
                : null;
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        request.getRequestDispatcher("/WEB-INF/views/common/dashboard.jsp").forward(request, response);
    }
}
