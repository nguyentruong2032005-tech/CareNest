package com.carenest.health.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "ElderlyViewController", urlPatterns = {
    "/elderly/smartwatch", "/elderly/links"
})
public class ElderlyViewController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        String view = switch (path) {
            case "/elderly/smartwatch" -> "/WEB-INF/views/elderly/smartwatch.jsp";
            case "/elderly/links" -> "/WEB-INF/views/elderly/links.jsp";
            default -> "/WEB-INF/views/common/dashboard.jsp";
        };
        request.getRequestDispatcher(view).forward(request, response);
    }
}
