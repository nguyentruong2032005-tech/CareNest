package com.carenest.management.controller;

import com.carenest.shift.dao.ShiftRegistrationDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Manager controller for configuring daily shift limits and monitoring caregiver shift allocations per day.
 */
@WebServlet(name = "ManagerShiftController", urlPatterns = {"/manager/shifts"})
public class ManagerShiftController extends HttpServlet {

    private final ShiftRegistrationDAO shiftRegDAO = new ShiftRegistrationDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        LocalDate today = LocalDate.now();
        LocalDate selectedDate = parseDateOrDefault(request.getParameter("date"), today);

        try {
            Map<String, Object> rules = shiftRegDAO.getShiftRules();
            Map<String, Object> summary = shiftRegDAO.getDailyShiftSummary(selectedDate);
            List<Map<String, Object>> caregiverStatuses = shiftRegDAO.getCaregiverDailyStatuses(selectedDate);

            List<Map<String, Object>> quickDates = new ArrayList<>();
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM");
            for (int i = 0; i < 7; i++) {
                LocalDate d = today.plusDays(i);
                Map<String, Object> item = new HashMap<>();
                item.put("dateStr", d.toString());
                item.put("displayDate", d.format(fmt));
                item.put("dayLabel", i == 0 ? "Hôm nay" : (i == 1 ? "Ngày mai" : dayLabel(d)));
                item.put("selected", d.equals(selectedDate));
                quickDates.add(item);
            }

            request.setAttribute("selectedDate", selectedDate.toString());
            request.setAttribute("selectedDateDisplay", selectedDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            request.setAttribute("selectedDayLabel", dayLabel(selectedDate));
            request.setAttribute("quickDates", quickDates);
            request.setAttribute("rules", rules);
            request.setAttribute("summary", summary);
            request.setAttribute("caregiverStatuses", caregiverStatuses);
        } catch (SQLException e) {
            throw new ServletException("Failed to load manager shift management data", e);
        }

        request.getRequestDispatcher("/WEB-INF/views/manager/shifts.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        String dateParam = request.getParameter("date");
        String dateQuery = (dateParam != null && !dateParam.isBlank()) ? "date=" + dateParam + "&" : "";
        String baseRedirect = request.getContextPath() + "/manager/shifts?" + dateQuery;

        try {
            if ("save_rules".equals(action)) {
                int maxPerCaregiver = clamp(parseIntOrDefault(request.getParameter("maxPerCaregiver"), 2), 1, 10);
                int maxTotalPerDay = clamp(parseIntOrDefault(request.getParameter("maxTotalPerDay"), 20), 1, 500);
                boolean allowAdvance = "1".equals(request.getParameter("allowAdvance"))
                        || "true".equalsIgnoreCase(request.getParameter("allowAdvance"));
                int maxAdvanceDays = clamp(parseIntOrDefault(request.getParameter("maxAdvanceDays"), 7), 0, 14);
                shiftRegDAO.saveShiftRules(maxPerCaregiver, maxTotalPerDay, allowAdvance, maxAdvanceDays);
                response.sendRedirect(baseRedirect + "saved=1");
            } else if ("toggle_available".equals(action)) {
                int caregiverId = Integer.parseInt(request.getParameter("caregiverId"));
                shiftRegDAO.toggleCaregiverAvailability(caregiverId);
                response.sendRedirect(baseRedirect + "toggled=1");
            } else if ("cancel_registration".equals(action)) {
                int registrationId = Integer.parseInt(request.getParameter("registrationId"));
                shiftRegDAO.cancelRegistrationByManager(registrationId);
                response.sendRedirect(baseRedirect + "cancelled=1");
            } else {
                response.sendRedirect(request.getContextPath() + "/manager/shifts");
            }
        } catch (SQLException | NumberFormatException e) {
            throw new ServletException("Failed to process manager shift action: " + action, e);
        }
    }

    private LocalDate parseDateOrDefault(String raw, LocalDate fallback) {
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        try {
            return LocalDate.parse(raw.trim());
        } catch (DateTimeParseException e) {
            return fallback;
        }
    }

    private int parseIntOrDefault(String raw, int fallback) {
        try {
            return Integer.parseInt(raw.trim());
        } catch (Exception e) {
            return fallback;
        }
    }

    private int clamp(int val, int min, int max) {
        return Math.max(min, Math.min(max, val));
    }

    private String dayLabel(LocalDate date) {
        return switch (date.getDayOfWeek()) {
            case MONDAY -> "Thứ 2";
            case TUESDAY -> "Thứ 3";
            case WEDNESDAY -> "Thứ 4";
            case THURSDAY -> "Thứ 5";
            case FRIDAY -> "Thứ 6";
            case SATURDAY -> "Thứ 7";
            case SUNDAY -> "Chủ nhật";
        };
    }
}
