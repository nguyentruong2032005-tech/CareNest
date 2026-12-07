package com.carenest.management.dao;

import com.carenest.common.DbContext;
import com.carenest.common.entity.Caregiver;
import com.carenest.common.entity.User;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO for Manager operations on Caregiver accounts and their assigned services.
 */
public class CaregiverManagementDAO {

    /**
     * Creates a new Caregiver account (Users + Caregivers + CaregiverServices) in a single transaction.
     */
    public int createCaregiverAccount(User user, Caregiver caregiver, List<Integer> serviceIds) throws SQLException {
        String insertUserSql = "INSERT INTO Users (phone, email, password_hash, full_name, role, status) "
                + "VALUES (?, ?, ?, ?, 'CAREGIVER', 'ACTIVE')";
        String insertCaregiverSql = "INSERT INTO Caregivers (caregiver_id, gender, age, bio, experience_years, license_number, "
                + "license_expiry_date, base_address, base_lat, base_lng, is_available) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1)";
        String insertCsSql = "INSERT INTO CaregiverServices (caregiver_id, service_id) VALUES (?, ?)";

        try (Connection conn = DbContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int userId;
                try (PreparedStatement psUser = conn.prepareStatement(insertUserSql, Statement.RETURN_GENERATED_KEYS)) {
                    psUser.setString(1, user.getPhone());
                    psUser.setString(2, user.getEmail());
                    psUser.setString(3, user.getPasswordHash());
                    psUser.setString(4, user.getFullName());
                    psUser.executeUpdate();
                    try (ResultSet keys = psUser.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Failed to obtain generated user_id");
                        }
                        userId = keys.getInt(1);
                    }
                }

                try (PreparedStatement psCg = conn.prepareStatement(insertCaregiverSql)) {
                    psCg.setInt(1, userId);
                    psCg.setString(2, caregiver.getGender());
                    if (caregiver.getAge() != null) {
                        psCg.setInt(3, caregiver.getAge());
                    } else {
                        psCg.setNull(3, Types.INTEGER);
                    }
                    psCg.setString(4, caregiver.getBio());
                    psCg.setInt(5, caregiver.getExperienceYears());
                    psCg.setString(6, caregiver.getLicenseNumber());
                    psCg.setDate(7, Date.valueOf(caregiver.getLicenseExpiryDate()));
                    psCg.setString(8, caregiver.getBaseAddress());
                    psCg.setDouble(9, caregiver.getBaseLat());
                    psCg.setDouble(10, caregiver.getBaseLng());
                    psCg.executeUpdate();
                }

                if (serviceIds != null && !serviceIds.isEmpty()) {
                    try (PreparedStatement psCs = conn.prepareStatement(insertCsSql)) {
                        for (Integer sid : serviceIds) {
                            psCs.setInt(1, userId);
                            psCs.setInt(2, sid);
                            psCs.addBatch();
                        }
                        psCs.executeBatch();
                    }
                }

                conn.commit();
                return userId;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void updateCaregiverServices(int caregiverId, List<Integer> serviceIds) throws SQLException {
        String deleteSql = "DELETE FROM CaregiverServices WHERE caregiver_id = ?";
        String insertSql = "INSERT INTO CaregiverServices (caregiver_id, service_id) VALUES (?, ?)";
        try (Connection conn = DbContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psDel = conn.prepareStatement(deleteSql)) {
                    psDel.setInt(1, caregiverId);
                    psDel.executeUpdate();
                }
                if (serviceIds != null && !serviceIds.isEmpty()) {
                    try (PreparedStatement psIns = conn.prepareStatement(insertSql)) {
                        for (Integer sid : serviceIds) {
                            psIns.setInt(1, caregiverId);
                            psIns.setInt(2, sid);
                            psIns.addBatch();
                        }
                        psIns.executeBatch();
                    }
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

    public List<Map<String, Object>> getAllCaregiversSummary() throws SQLException {
        String sql = "SELECT u.user_id, u.full_name, u.phone, u.email, c.experience_years, c.license_number, "
                + "c.is_available, c.rating_avg, c.total_reviews, "
                + "GROUP_CONCAT(s.service_name SEPARATOR ', ') AS services "
                + "FROM Users u "
                + "JOIN Caregivers c ON u.user_id = c.caregiver_id "
                + "LEFT JOIN CaregiverServices cs ON c.caregiver_id = cs.caregiver_id "
                + "LEFT JOIN Services s ON cs.service_id = s.service_id "
                + "WHERE u.role = 'CAREGIVER' "
                + "GROUP BY u.user_id, u.full_name, u.phone, u.email, c.experience_years, c.license_number, "
                + "c.is_available, c.rating_avg, c.total_reviews "
                + "ORDER BY u.user_id DESC";
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                row.put("caregiverId", rs.getInt("user_id"));
                row.put("fullName", rs.getString("full_name"));
                row.put("phone", rs.getString("phone"));
                row.put("email", rs.getString("email"));
                row.put("experienceYears", rs.getInt("experience_years"));
                row.put("licenseNumber", rs.getString("license_number"));
                row.put("available", rs.getBoolean("is_available"));
                row.put("ratingAvg", rs.getBigDecimal("rating_avg"));
                row.put("totalReviews", rs.getInt("total_reviews"));
                row.put("services", rs.getString("services"));
                list.add(row);
            }
        }
        return list;
    }
}
