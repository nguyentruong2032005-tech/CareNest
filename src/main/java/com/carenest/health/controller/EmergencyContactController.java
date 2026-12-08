package com.carenest.health.controller;

import com.carenest.auth.dto.UserSessionDTO;
import com.carenest.booking.dao.BookingDAO;
import com.carenest.common.entity.CareRecipient;
import com.carenest.common.entity.EmergencyContact;
import com.carenest.health.dao.EmergencyContactDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@WebServlet(name = "EmergencyContactController", urlPatterns = {"/customer/contacts"})
public class EmergencyContactController extends HttpServlet {

    private static final String LIST_VIEW = "/WEB-INF/views/customer/contacts.jsp";
    private static final String FORM_VIEW = "/WEB-INF/views/customer/contact-form.jsp";
    private static final Pattern PHONE_PATTERN = Pattern.compile("^0[0-9]{9,10}$");

    private final EmergencyContactDAO contactDAO = new EmergencyContactDAO();
    private final BookingDAO bookingDAO = new BookingDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        UserSessionDTO user = currentUser(request, response);
        if (user == null) {
            return;
        }

        try {
            String action = request.getParameter("action");
            if ("new".equals(action)) {
                EmergencyContact contact = new EmergencyContact();
                List<CareRecipient> recipients = getRecipients(user);
                if ("ELDERLY".equalsIgnoreCase(user.getRole()) && !recipients.isEmpty()) {
                    contact.setRecipientId(recipients.get(0).getRecipientId());
                }
                showForm(request, response, contact, "create", recipients);
                return;
            }
            if ("edit".equals(action)) {
                int contactId = parseId(request.getParameter("id"));
                EmergencyContact contact = contactDAO.findByIdForOwner(
                        contactId, user.getUserId(), user.getRole());
                if (contact == null) {
                    response.sendRedirect(request.getContextPath() + "/customer/contacts?error=notFound");
                    return;
                }
                showForm(request, response, contact, "update", getRecipients(user));
                return;
            }

            request.setAttribute("contacts", contactDAO.findAllForOwner(user.getUserId(), user.getRole()));
            request.getRequestDispatcher(LIST_VIEW).forward(request, response);
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/customer/contacts?error=notFound");
        } catch (SQLException | IllegalArgumentException e) {
            throw new ServletException("Unable to load SOS contacts", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        UserSessionDTO user = currentUser(request, response);
        if (user == null) {
            return;
        }

        String action = request.getParameter("action");
        try {
            if ("delete".equals(action)) {
                int contactId = parseId(request.getParameter("contactId"));
                boolean deleted = contactDAO.delete(contactId, user.getUserId(), user.getRole());
                redirect(response, request, deleted ? "deleted=1" : "error=notFound");
                return;
            }

            boolean editing = "update".equals(action);
            if (!editing && !"create".equals(action)) {
                redirect(response, request, "error=invalidAction");
                return;
            }

            EmergencyContact contact = readContact(request, editing);
            if (editing && contactDAO.findByIdForOwner(
                    contact.getContactId(), user.getUserId(), user.getRole()) == null) {
                redirect(response, request, "error=notFound");
                return;
            }

            String validationError = validate(contact, request.getParameter("recipientId"));
            List<CareRecipient> recipients = getRecipients(user);
            if (validationError != null) {
                showFormWithError(request, response, contact, action, recipients, validationError);
                return;
            }

            boolean saved = editing
                    ? contactDAO.update(contact, user.getUserId(), user.getRole())
                    : contactDAO.create(contact, user.getUserId(), user.getRole());
            if (!saved) {
                showFormWithError(request, response, contact, action, recipients,
                        "Bạn không có quyền thao tác trên hồ sơ người được chăm sóc đã chọn.");
                return;
            }
            redirect(response, request, editing ? "updated=1" : "saved=1");
        } catch (NumberFormatException e) {
            redirect(response, request, "error=invalidData");
        } catch (SQLException | IllegalArgumentException e) {
            throw new ServletException("Unable to save SOS contact", e);
        }
    }

    private UserSessionDTO currentUser(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        UserSessionDTO user = request.getSession(false) == null
                ? null : (UserSessionDTO) request.getSession(false).getAttribute("currentUser");
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return null;
        }
        if (!"FAMILY".equalsIgnoreCase(user.getRole()) && !"ELDERLY".equalsIgnoreCase(user.getRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return null;
        }
        return user;
    }

    private List<CareRecipient> getRecipients(UserSessionDTO user) throws SQLException {
        if ("FAMILY".equalsIgnoreCase(user.getRole())) {
            return bookingDAO.getRecipientsByGuardian(user.getUserId());
        }
        CareRecipient recipient = bookingDAO.getRecipientByElderlyUser(user.getUserId());
        List<CareRecipient> recipients = new ArrayList<>();
        if (recipient != null) {
            recipients.add(recipient);
        }
        return recipients;
    }

    private EmergencyContact readContact(HttpServletRequest request, boolean editing) {
        EmergencyContact contact = new EmergencyContact();
        if (editing) {
            contact.setContactId(parseId(request.getParameter("contactId")));
        }
        contact.setRecipientId(parseId(request.getParameter("recipientId")));
        contact.setContactName(trim(request.getParameter("contactName")));
        contact.setRelationship(trimToNull(request.getParameter("relationship")));
        contact.setPhone(trim(request.getParameter("phone")));
        contact.setEmail(trimToNull(request.getParameter("email")));
        contact.setPriorityOrder(parsePriority(request.getParameter("priorityOrder")));
        return contact;
    }

    private String validate(EmergencyContact contact, String rawRecipientId) {
        if (contact.getContactName().isEmpty() || contact.getContactName().length() > 100) {
            return "Nhập tên liên hệ, tối đa 100 ký tự.";
        }
        if (!PHONE_PATTERN.matcher(contact.getPhone()).matches()) {
            return "Số điện thoại phải bắt đầu bằng 0 và có 10 hoặc 11 chữ số.";
        }
        if (contact.getRelationship() != null && contact.getRelationship().length() > 50) {
            return "Quan hệ với người được chăm sóc tối đa 50 ký tự.";
        }
        if (contact.getEmail() != null && contact.getEmail().length() > 100) {
            return "Email tối đa 100 ký tự.";
        }
        if (contact.getEmail() != null && !contact.getEmail().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            return "Địa chỉ email chưa hợp lệ.";
        }
        if (contact.getRecipientId() < 1 || rawRecipientId == null
                || contact.getPriorityOrder() < 1 || contact.getPriorityOrder() > 99) {
            return "Chọn hồ sơ người được chăm sóc và thứ tự ưu tiên hợp lệ.";
        }
        return null;
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response, EmergencyContact contact,
                          String formAction, List<CareRecipient> recipients)
            throws ServletException, IOException {
        request.setAttribute("contact", contact);
        request.setAttribute("formAction", formAction);
        request.setAttribute("recipients", recipients);
        request.getRequestDispatcher(FORM_VIEW).forward(request, response);
    }

    private void showFormWithError(HttpServletRequest request, HttpServletResponse response,
                                   EmergencyContact contact, String formAction, List<CareRecipient> recipients,
                                   String error)
            throws ServletException, IOException {
        request.setAttribute("formError", error);
        showForm(request, response, contact, formAction, recipients);
    }

    private int parsePriority(String value) {
        if (value == null || value.isBlank()) {
            return 0;
        }
        return Integer.parseInt(value);
    }

    private int parseId(String value) {
        return Integer.parseInt(value);
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private String trimToNull(String value) {
        String trimmed = trim(value);
        return trimmed.isEmpty() ? null : trimmed;
    }

    private void redirect(HttpServletResponse response, HttpServletRequest request, String query)
            throws IOException {
        response.sendRedirect(request.getContextPath() + "/customer/contacts?" + query);
    }
}
