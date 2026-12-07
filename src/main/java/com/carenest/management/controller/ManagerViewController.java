package com.carenest.management.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "ManagerViewController", urlPatterns = {
    "/manager/reports", "/manager/catalog", "/manager/rules", "/manager/accounts"
})
public class ManagerViewController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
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
