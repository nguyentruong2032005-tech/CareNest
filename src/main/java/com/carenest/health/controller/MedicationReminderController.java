package com.carenest.health.controller;

import com.carenest.auth.dto.UserSessionDTO;
import com.carenest.health.dto.CareRecipientOptionDTO;
import com.carenest.health.dto.MedicationReminderDTO;
import com.carenest.health.service.MedicationReminderService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Màn hình lịch nhắc thuốc dùng chung cho người cao tuổi và người thân được chia sẻ. */
@WebServlet(name = "MedicationReminderController", urlPatterns = "/customer/medications")
public class MedicationReminderController extends HttpServlet {
    private static final String VIEW = "/WEB-INF/views/customer/medications.jsp";
    private final MedicationReminderService service = new MedicationReminderService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        UserSessionDTO user = currentUser(request, response);
        if (user == null) return;
        try {
            List<CareRecipientOptionDTO> recipients = service.findRecipients(user.getUserId(), user.getRole());
            request.setAttribute("recipients", recipients);
            request.setAttribute("isElderly", "ELDERLY".equalsIgnoreCase(user.getRole()));
            request.setAttribute("today", LocalDate.now());
            if (!recipients.isEmpty()) {
                int recipientId = selectedRecipientId(request, recipients);
                CareRecipientOptionDTO selected = recipients.stream()
                        .filter(r -> r.getRecipientId() == recipientId).findFirst().orElseThrow();
                request.setAttribute("selectedRecipientId", recipientId);
                request.setAttribute("selectedRecipient", selected);
                request.setAttribute("canManage", selected.isManageable());
                request.setAttribute("reminders", service.findReminders(recipientId, user.getUserId(), user.getRole()));
                if ("edit".equals(request.getParameter("action")) && selected.isManageable()) {
                    MedicationReminderDTO editing = service.findReminder(parseId(request.getParameter("id")),
                            user.getUserId(), user.getRole());
                    if (editing == null || editing.getRecipientId() != recipientId) {
                        response.sendRedirect(request.getContextPath() + "/customer/medications?recipientId="
                                + recipientId + "&result=notFound");
                        return;
                    }
                    request.setAttribute("editingReminder", editing);
                }
            }
            request.getRequestDispatcher(VIEW).forward(request, response);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        } catch (SQLException | IllegalArgumentException e) {
            throw new ServletException("Unable to load medication reminders", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        UserSessionDTO user = currentUser(request, response);
        if (user == null) return;
        try {
            String action = request.getParameter("action");
            int recipientId = parseId(request.getParameter("recipientId"));
            String result;
            if ("save".equals(action) || "update".equals(action)) {
                MedicationReminderDTO dto = readForm(request);
                boolean editing = "update".equals(action);
                result = service.save(dto, user.getUserId(), user.getRole(), editing) ? "saved" : "notAllowed";
            } else if ("deactivate".equals(action)) {
                result = service.deactivate(parseId(request.getParameter("reminderId")),
                        user.getUserId(), user.getRole()) ? "deactivated" : "notAllowed";
            } else if ("intake".equals(action)) {
                result = service.recordIntake(parseId(request.getParameter("reminderId")), user.getUserId(),
                        user.getRole(), request.getParameter("status")) ? "recorded" : "notAllowed";
            } else {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
            response.sendRedirect(request.getContextPath() + "/customer/medications?recipientId="
                    + recipientId + "&result=" + result);
        } catch (NumberFormatException | DateTimeParseException e) {
            response.sendRedirect(request.getContextPath() + "/customer/medications?error=invalid");
        } catch (IllegalArgumentException e) {
            response.sendRedirect(request.getContextPath() + "/customer/medications?recipientId="
                    + safeRecipientId(request) + "&error=invalid");
        } catch (SQLException e) {
            throw new ServletException("Unable to update medication reminders", e);
        }
    }

    private MedicationReminderDTO readForm(HttpServletRequest request) {
        MedicationReminderDTO dto = new MedicationReminderDTO();
        dto.setRecipientId(parseId(request.getParameter("recipientId")));
        if ("update".equals(request.getParameter("action"))) dto.setReminderId(parseId(request.getParameter("reminderId")));
        dto.setMedicationName(request.getParameter("medicationName"));
        dto.setDosageInstruction(request.getParameter("dosageInstruction"));
        String time = request.getParameter("reminderTime");
        dto.setReminderTime(time == null || time.isBlank() ? null : LocalTime.parse(time));
        String start = request.getParameter("startDate");
        dto.setStartDate(start == null || start.isBlank() ? null : LocalDate.parse(start));
        String end = request.getParameter("endDate");
        dto.setEndDate(end == null || end.isBlank() ? null : LocalDate.parse(end));
        dto.setNote(request.getParameter("note"));
        return dto;
    }

    private int selectedRecipientId(HttpServletRequest request, List<CareRecipientOptionDTO> recipients) {
        String raw = request.getParameter("recipientId");
        if (raw == null || raw.isBlank()) return recipients.get(0).getRecipientId();
        int id = parseId(raw);
        if (recipients.stream().noneMatch(r -> r.getRecipientId() == id)) {
            throw new NumberFormatException("Profile is not accessible");
        }
        return id;
    }

    private int parseId(String raw) {
        if (raw == null || !raw.matches("[0-9]{1,10}")) throw new NumberFormatException();
        return Integer.parseInt(raw);
    }

    private String safeRecipientId(HttpServletRequest request) {
        String value = request.getParameter("recipientId");
        return value != null && value.matches("[0-9]{1,10}") ? value : "";
    }

    private UserSessionDTO currentUser(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Object value = request.getSession(false) == null ? null
                : request.getSession(false).getAttribute("currentUser");
        if (value instanceof UserSessionDTO user) return user;
        response.sendRedirect(request.getContextPath() + "/login");
        return null;
    }
}
