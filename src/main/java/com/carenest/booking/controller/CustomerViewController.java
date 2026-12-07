package com.carenest.booking.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "CustomerViewController", urlPatterns = {
    "/customer/appointments", "/customer/health", "/customer/contacts"
})
public class CustomerViewController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        String view = switch (path) {
            case "/customer/appointments" -> "/WEB-INF/views/customer/appointments.jsp";
            case "/customer/health" -> "/WEB-INF/views/customer/health.jsp";
            case "/customer/contacts" -> "/WEB-INF/views/customer/contacts.jsp";
            default -> "/WEB-INF/views/common/dashboard.jsp";
        };
        request.getRequestDispatcher(view).forward(request, response);
    }
}
