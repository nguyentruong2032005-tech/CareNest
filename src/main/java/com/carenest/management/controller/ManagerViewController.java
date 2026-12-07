package com.carenest.management.controller;

import com.carenest.management.dao.CaregiverManagementDAO;
import com.carenest.management.dao.ServiceDAO;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashSet;
import java.util.Set;

@WebServlet(name = "ManagerViewController", urlPatterns = {
    "/manager/reports", "/manager/catalog", "/manager/rules", "/manager/accounts"
})
public class ManagerViewController extends HttpServlet {

    private final ServiceDAO serviceDAO = new ServiceDAO();
    private final CaregiverManagementDAO caregiverDAO = new CaregiverManagementDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        try {
            if ("/manager/catalog".equals(path)) {
                Set<String> categories = new LinkedHashSet<>(serviceDAO.getDistinctCategories());
                @SuppressWarnings("unchecked")
                Set<String> custom = (Set<String>) request.getServletContext().getAttribute("customServiceCategories");
                if (custom != null) {
                    categories.addAll(custom);
                }
                request.setAttribute("services", serviceDAO.getAllServices());
                request.setAttribute("categories", categories);
            } else if ("/manager/accounts".equals(path)) {
                request.setAttribute("caregivers", caregiverDAO.getAllCaregiversSummary());
                request.setAttribute("services", serviceDAO.getAllActiveServices());
            }
        } catch (SQLException e) {
            throw new ServletException("Failed to load manager view data", e);
        }

        String view = switch (path) {
            case "/manager/reports" -> "/WEB-INF/views/manager/reports.jsp";
            case "/manager/catalog" -> "/WEB-INF/views/manager/catalog.jsp";
            case "/manager/rules" -> "/WEB-INF/views/manager/rules.jsp";
            case "/manager/accounts" -> "/WEB-INF/views/manager/accounts.jsp";
            default -> "/WEB-INF/views/common/dashboard.jsp";
        };
        request.getRequestDispatcher(view).forward(request, response);
    }
}
