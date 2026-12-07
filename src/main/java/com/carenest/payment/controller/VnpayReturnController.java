package com.carenest.payment.controller;

import com.carenest.booking.dao.BookingDAO;
import com.carenest.management.dao.ServiceDAO;
import com.carenest.common.entity.Booking;
import com.carenest.payment.dao.PaymentDAO;
import com.carenest.payment.service.VnpayConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

/**
 * Handles VNPAY Sandbox callback return URL, verifies signature, and updates Booking/Payment status.
 */
@WebServlet(name = "VnpayReturnController", urlPatterns = {"/payment/vnpay/return"})
public class VnpayReturnController extends HttpServlet {

    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final BookingDAO bookingDAO = new BookingDAO();
    private final ServiceDAO serviceDAO = new ServiceDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Map<String, String> fields = new HashMap<>();
        for (Enumeration<String> params = request.getParameterNames(); params.hasMoreElements();) {
            String fieldName = params.nextElement();
            String fieldValue = request.getParameter(fieldName);
            if (fieldValue != null && !fieldValue.isEmpty()) {
                fields.put(fieldName, fieldValue);
            }
        }

        String vnpSecureHash = fields.remove("vnp_SecureHash");
        fields.remove("vnp_SecureHashType");
        String signValue = VnpayConfig.hashAllFields(fields);

        String txnRef = request.getParameter("vnp_TxnRef");
        String responseCode = request.getParameter("vnp_ResponseCode");

        try {
            int bookingId = paymentDAO.getBookingIdByTxnRef(txnRef);
            Booking booking = bookingDAO.getBookingById(bookingId);
            boolean validSignature = signValue.equalsIgnoreCase(vnpSecureHash);

            if (validSignature && "00".equals(responseCode) && booking != null) {
                BigDecimal paidAmount = new BigDecimal(request.getParameter("vnp_Amount")).divide(BigDecimal.valueOf(100));
                String nextStatus = "PENDING_FINAL_PAYMENT".equals(booking.getBookingStatus())
                        ? "WAIT_REPORT"
                        : "CONFIRMED";
                paymentDAO.markPaymentSuccess(txnRef, bookingId, paidAmount, nextStatus);
                Booking updatedBooking = bookingDAO.getBookingById(bookingId);
                request.setAttribute("booking", updatedBooking);
                request.setAttribute("service", serviceDAO.getServiceById(updatedBooking.getServiceId()));
                if (updatedBooking.getCaregiverId() != null) {
                    request.setAttribute("assignedCaregiver", bookingDAO.getCaregiverInfoById(updatedBooking.getCaregiverId()));
                }
                request.getRequestDispatcher("/WEB-INF/views/customer/booking-confirm.jsp").forward(request, response);
            } else {
                paymentDAO.markPaymentFailed(txnRef);
                response.sendRedirect(request.getContextPath() + "/customer/booking?payment=failed&bookingId=" + bookingId);
            }
        } catch (SQLException e) {
            throw new ServletException("Error processing VNPAY return", e);
        }
    }
}
