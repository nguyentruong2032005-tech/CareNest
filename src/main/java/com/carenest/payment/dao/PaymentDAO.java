package com.carenest.payment.dao;

import com.carenest.common.DbContext;
import com.carenest.common.entity.Payment;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Data access object for {@code Payments} and booking payment state updates.
 */
public class PaymentDAO {

    public int createPayment(Payment p) throws SQLException {
        String sql = "INSERT INTO Payments (booking_id, payer_user_id, gateway_txn_ref, amount, channel, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getBookingId());
            ps.setInt(2, p.getPayerUserId());
            ps.setString(3, p.getGatewayTxnRef());
            ps.setBigDecimal(4, p.getAmount());
            ps.setString(5, p.getChannel());
            ps.setString(6, p.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return -1;
    }

    public int getBookingIdByTxnRef(String txnRef) throws SQLException {
        String sql = "SELECT booking_id FROM Payments WHERE gateway_txn_ref = ? ORDER BY payment_id DESC LIMIT 1";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txnRef);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("booking_id");
                }
            }
        }
        return -1;
    }

    public void markPaymentSuccess(String txnRef, int bookingId, BigDecimal amount, String newBookingStatus)
            throws SQLException {
        String updatePayment = "UPDATE Payments SET status = 'SUCCESS', paid_at = NOW() WHERE gateway_txn_ref = ?";
        String updateBooking = "UPDATE Bookings SET payment_status = 'PAID', gateway_paid = gateway_paid + ?, "
                + "booking_status = ? WHERE booking_id = ?";
        try (Connection conn = DbContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps1 = conn.prepareStatement(updatePayment)) {
                    ps1.setString(1, txnRef);
                    ps1.executeUpdate();
                }
                try (PreparedStatement ps2 = conn.prepareStatement(updateBooking)) {
                    ps2.setBigDecimal(1, amount);
                    ps2.setString(2, newBookingStatus);
                    ps2.setInt(3, bookingId);
                    ps2.executeUpdate();
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void markPaymentFailed(String txnRef) throws SQLException {
        String sql = "UPDATE Payments SET status = 'FAILED' WHERE gateway_txn_ref = ?";
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, txnRef);
            ps.executeUpdate();
        }
    }
}
