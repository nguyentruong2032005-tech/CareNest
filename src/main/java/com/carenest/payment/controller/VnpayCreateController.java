package com.carenest.payment.controller;

import com.carenest.auth.dto.UserSessionDTO;
import com.carenest.booking.dao.BookingDAO;
import com.carenest.common.entity.Booking;
import com.carenest.common.entity.Payment;
import com.carenest.payment.dao.PaymentDAO;
import com.carenest.payment.service.VnpayConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

/**
 * Builds the VNPAY Sandbox payment URL, records a PENDING payment, and redirects the customer.
 */
@WebServlet(name = "VnpayCreateController", urlPatterns = {"/payment/vnpay/create"})
public class VnpayCreateController extends HttpServlet {

    private final BookingDAO bookingDAO = new BookingDAO();
    private final PaymentDAO paymentDAO = new PaymentDAO();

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
            int bookingId = Integer.parseInt(request.getParameter("bookingId"));
            Booking booking = bookingDAO.getBookingById(bookingId);
            if (booking == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Booking not found");
                return;
            }

            String txnRef = booking.getBookingCode() + "-" + System.currentTimeMillis();
            Payment payment = new Payment();
            payment.setBookingId(bookingId);
            payment.setPayerUserId(user.getUserId());
            payment.setGatewayTxnRef(txnRef);
            payment.setAmount(booking.getTotalAmount());
            payment.setChannel("VNPAY");
            payment.setStatus("PENDING");
            paymentDAO.createPayment(payment);

            long amountVnd = booking.getTotalAmount().longValue() * 100L;
            String returnUrl = request.getScheme() + "://" + request.getServerName()
                    + ":" + request.getServerPort() + request.getContextPath() + VnpayConfig.VNP_RETURN_PATH;

            Calendar cld = Calendar.getInstance(TimeZone.getTimeZone("Etc/GMT+7"));
            SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMddHHmmss");
            String createDate = formatter.format(cld.getTime());
            cld.add(Calendar.MINUTE, 15);
            String expireDate = formatter.format(cld.getTime());

            Map<String, String> vnpParams = new HashMap<>();
            vnpParams.put("vnp_Version", VnpayConfig.VNP_VERSION);
            vnpParams.put("vnp_Command", VnpayConfig.VNP_COMMAND);
            vnpParams.put("vnp_TmnCode", VnpayConfig.VNP_TMN_CODE);
            vnpParams.put("vnp_Amount", String.valueOf(amountVnd));
            vnpParams.put("vnp_CurrCode", "VND");
            vnpParams.put("vnp_TxnRef", txnRef);
            vnpParams.put("vnp_OrderInfo", "Thanh toan CareNest " + booking.getBookingCode());
            vnpParams.put("vnp_OrderType", VnpayConfig.VNP_ORDER_TYPE);
            vnpParams.put("vnp_Locale", "vn");
            vnpParams.put("vnp_ReturnUrl", returnUrl);
            vnpParams.put("vnp_IpAddr", request.getRemoteAddr());
            vnpParams.put("vnp_CreateDate", createDate);
            vnpParams.put("vnp_ExpireDate", expireDate);

            List<String> fieldNames = new ArrayList<>(vnpParams.keySet());
            Collections.sort(fieldNames);
            StringBuilder hashData = new StringBuilder();
            StringBuilder query = new StringBuilder();
            Iterator<String> itr = fieldNames.iterator();
            while (itr.hasNext()) {
                String fieldName = itr.next();
                String fieldValue = vnpParams.get(fieldName);
                if (fieldValue != null && !fieldValue.isEmpty()) {
                    String encodedValue = URLEncoder.encode(fieldValue, StandardCharsets.US_ASCII);
                    hashData.append(fieldName).append('=').append(encodedValue);
                    query.append(URLEncoder.encode(fieldName, StandardCharsets.US_ASCII))
                         .append('=').append(encodedValue);
                    if (itr.hasNext()) {
                        query.append('&');
                        hashData.append('&');
                    }
                }
            }
            String vnpSecureHash = VnpayConfig.hmacSHA512(VnpayConfig.VNP_HASH_SECRET, hashData.toString());
            String paymentUrl = VnpayConfig.VNP_PAY_URL + "?" + query + "&vnp_SecureHash=" + vnpSecureHash;
            response.sendRedirect(paymentUrl);
        } catch (SQLException | NumberFormatException e) {
            throw new ServletException("Failed to initiate VNPAY payment", e);
        }
    }
}
