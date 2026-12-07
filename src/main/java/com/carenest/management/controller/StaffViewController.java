package com.carenest.management.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "StaffViewController", urlPatterns = {"/staff/sos", "/staff/reviews"})
public class StaffViewController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        String view = "/staff/sos".equals(path)
                ? "/WEB-INF/views/staff/sos.jsp"
                : "/WEB-INF/views/staff/reviews.jsp";
        request.getRequestDispatcher(view).forward(request, response);
    }
}
