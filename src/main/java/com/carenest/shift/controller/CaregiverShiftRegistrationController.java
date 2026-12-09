package com.carenest.shift.controller;

import com.carenest.auth.dto.UserSessionDTO;
import com.carenest.common.entity.CaregiverShiftRegistration;
import com.carenest.shift.dao.ShiftRegistrationDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Caregiver controller for registering work shifts (same-day or up to 1 week in advance)
 * and managing their daily/weekly shift counts.
 */
@WebServlet(name = "CaregiverShiftRegistrationController", urlPatterns = {"/caregiver/register-shifts"})
public class CaregiverShiftRegistrationController extends HttpServlet {

    private final ShiftRegistrationDAO shiftRegDAO = new ShiftRegistrationDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        UserSessionDTO user = request.getSession(false) != null
                ? (UserSessionDTO) request.getSession(false).getAttribute("currentUser") : null;
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try {
            Map<String, Object> rules = shiftRegDAO.getShiftRules();
            boolean allowAdvance = (boolean) rules.get("allowAdvance");
            int maxAdvanceDays = (int) rules.get("maxAdvanceDays");
            int horizon = allowAdvance ? maxAdvanceDays : 0;

            LocalDate today = LocalDate.now();
            LocalDate toDate = today.plusDays(horizon);

            List<Map<String, Object>> dailyStats = shiftRegDAO.getDailyStatsForCaregiver(user.getUserId(), today, toDate);
            List<CaregiverShiftRegistration> registrations = shiftRegDAO.getRegistrationsForCaregiver(
                    user.getUserId(), today, today.plusDays(Math.max(horizon, 7)));

            int todayRegistered = 0;
            int totalWeekRegistered = 0;
            int totalWeekBookings = 0;
            for (Map<String, Object> day : dailyStats) {
                int regCnt = (int) day.get("registeredCount");
                int bkCnt = (int) day.get("bookingCount");
                if (Boolean.TRUE.equals(day.get("today"))) {
                    todayRegistered = regCnt;
                }
                totalWeekRegistered += regCnt;
                totalWeekBookings += bkCnt;
            }

            request.setAttribute("rules", rules);
            request.setAttribute("todayStr", today.toString());
            request.setAttribute("maxDateStr", toDate.toString());
            request.setAttribute("dailyStats", dailyStats);
            request.setAttribute("registrations", registrations);
            request.setAttribute("todayRegistered", todayRegistered);
            request.setAttribute("totalWeekRegistered", totalWeekRegistered);
            request.setAttribute("totalWeekBookings", totalWeekBookings);
        } catch (SQLException e) {
            throw new ServletException("Failed to load caregiver shift registration data", e);
        }

        request.getRequestDispatcher("/WEB-INF/views/caregiver/register-shifts.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        UserSessionDTO user = request.getSession(false) != null
                ? (UserSessionDTO) request.getSession(false).getAttribute("currentUser") : null;
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String action = request.getParameter("action");
        String redirectBase = request.getContextPath() + "/caregiver/register-shifts";

        try {
            if ("register".equals(action)) {
                String[] rawDates = request.getParameterValues("workDates");
                String[] rawSlots = request.getParameterValues("shiftSlots");
                String note = request.getParameter("note");

                List<LocalDate> dates = parseDates(rawDates, request.getParameter("workDate"));
                List<String> slots = parseSlots(rawSlots, request.getParameter("shiftSlot"));

                if (dates.isEmpty() || slots.isEmpty()) {
                    String err = URLEncoder.encode("Vui lòng chọn ít nhất 1 ngày và 1 khung ca làm việc.", StandardCharsets.UTF_8);
                    response.sendRedirect(redirectBase + "?error=" + err);
                    return;
                }

                int successCount = 0;
                String firstError = null;
                for (LocalDate d : dates) {
                    for (String slot : slots) {
                        String res = shiftRegDAO.registerShift(user.getUserId(), d, slot, note);
                        if ("OK".equals(res)) {
                            successCount++;
                        } else if (firstError == null) {
                            firstError = res;
                        }
                    }
                }

                StringBuilder qs = new StringBuilder("?registered=").append(successCount);
                if (firstError != null) {
                    qs.append("&error=").append(URLEncoder.encode(firstError, StandardCharsets.UTF_8));
                }
                response.sendRedirect(redirectBase + qs);
            } else if ("cancel".equals(action)) {
                int registrationId = Integer.parseInt(request.getParameter("registrationId"));
                boolean ok = shiftRegDAO.cancelRegistrationByCaregiver(registrationId, user.getUserId());
                response.sendRedirect(redirectBase + "?cancelled=" + (ok ? "1" : "0"));
            } else {
                response.sendRedirect(redirectBase);
            }
        } catch (SQLException | NumberFormatException e) {
            throw new ServletException("Failed to process caregiver shift registration action: " + action, e);
        }
    }

    private List<LocalDate> parseDates(String[] rawDates, String singleDate) {
        List<LocalDate> list = new ArrayList<>();
        if (rawDates != null) {
            for (String s : rawDates) {
                addDateIfValid(list, s);
            }
        }
        if (list.isEmpty() && singleDate != null) {
            addDateIfValid(list, singleDate);
        }
        return list;
    }

    private void addDateIfValid(List<LocalDate> list, String raw) {
        if (raw == null || raw.isBlank()) {
            return;
        }
        try {
            list.add(LocalDate.parse(raw.trim()));
        } catch (DateTimeParseException ignored) {
        }
    }

    private List<String> parseSlots(String[] rawSlots, String singleSlot) {
        List<String> list = new ArrayList<>();
        if (rawSlots != null) {
            for (String s : rawSlots) {
                if (s != null && !s.isBlank()) {
                    list.add(s.trim());
                }
            }
        }
        if (list.isEmpty() && singleSlot != null && !singleSlot.isBlank()) {
            list.add(singleSlot.trim());
        }
        return list;
    }
}
