package com.carenest.health.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Route compatibility for the retired customer SOS-contact screen.
 * Customers now contact the care center directly from the home-page SOS button.
 */
@WebServlet(name = "EmergencyContactController", urlPatterns = "/customer/contacts")
public class EmergencyContactController extends HttpServlet {

    // Redirect old bookmarks so the retired SOS contact list cannot open as a screen.
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        redirectToHome(request, response);
    }

    // If an old contact form is submitted, return to home instead of processing it.
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        redirectToHome(request, response);
    }

    private void redirectToHome(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.sendRedirect(request.getContextPath() + "/home#emergency-call");
    }
}
