-- ============================================================================
-- CareNest (AnTâmCare) - Comprehensive Sample Seed Data (seed1.sql)
-- Password for all sample accounts: AnTam2026
-- ============================================================================

USE carenest;

-- 1. SystemRules
INSERT IGNORE INTO SystemRules (rule_key, rule_value, description) VALUES
('LATE_CANCEL_HOURS', '12', 'Số giờ tối thiểu trước ca để hủy không bị phạt'),
('DEFAULT_LATE_CANCEL_FEE_PCT', '20', 'Phí hủy muộn mặc định (%)'),
('MAX_LATE_CANCEL_LOCK', '3', 'Số lần hủy muộn tối đa trước khi khóa thanh toán sau'),
('CAREGIVER_SEARCH_RADIUS_KM', '15', 'Bán kính tìm kiếm Caregiver phù hợp (km)'),
('PAY_LATER_DEADLINE_HOURS', '2', 'Hạn thanh toán sau khi hoàn thành ca (giờ)');

-- 2. Users (MANAGER, STAFF, FAMILY, ELDERLY, CAREGIVERs)
INSERT IGNORE INTO Users (phone, email, password_hash, full_name, role, status, easy_mode) VALUES
('0901000001', 'manager@antamcare.vn',    'pbkdf2$65536$CBnvDfnY2E9bolW+VtynPQ==$kWWK1miZgxsu4Aymyt/SKxL7+cpsNumJwuOb4c3ssMw=', 'Quản Lý Điều Hành',      'MANAGER',   'ACTIVE', FALSE),
('0901000002', 'staff@antamcare.vn',      'pbkdf2$65536$CBnvDfnY2E9bolW+VtynPQ==$kWWK1miZgxsu4Aymyt/SKxL7+cpsNumJwuOb4c3ssMw=', 'Nhân Viên Điều Phối',    'STAFF',     'ACTIVE', FALSE),
('0901000004', 'family@antamcare.vn',     'pbkdf2$65536$E52xvQrQlg2HZXyNX+qJhA==$EHpesdVGpLZu9Ty0RnxU+iP1Ix39Q/Bh8wFdvrLbk78=', 'Trần Minh Gia Đình',     'FAMILY',    'ACTIVE', FALSE),
('0901000005', 'elderly@antamcare.vn',    'pbkdf2$65536$CBnvDfnY2E9bolW+VtynPQ==$kWWK1miZgxsu4Aymyt/SKxL7+cpsNumJwuOb4c3ssMw=', 'Ông Nguyễn Văn An',      'ELDERLY',   'ACTIVE', TRUE),
('0901000003', 'caregiver1@antamcare.vn', 'pbkdf2$65536$CBnvDfnY2E9bolW+VtynPQ==$kWWK1miZgxsu4Aymyt/SKxL7+cpsNumJwuOb4c3ssMw=', 'Nguyễn Thị Mai',         'CAREGIVER', 'ACTIVE', FALSE),
('0901000006', 'caregiver2@antamcare.vn', 'pbkdf2$65536$CBnvDfnY2E9bolW+VtynPQ==$kWWK1miZgxsu4Aymyt/SKxL7+cpsNumJwuOb4c3ssMw=', 'Trần Văn Hùng',          'CAREGIVER', 'ACTIVE', FALSE),
('0901000007', 'caregiver3@antamcare.vn', 'pbkdf2$65536$CBnvDfnY2E9bolW+VtynPQ==$kWWK1miZgxsu4Aymyt/SKxL7+cpsNumJwuOb4c3ssMw=', 'Lê Thị Hương',           'CAREGIVER', 'ACTIVE', FALSE),
('0901000008', 'caregiver4@antamcare.vn', 'pbkdf2$65536$CBnvDfnY2E9bolW+VtynPQ==$kWWK1miZgxsu4Aymyt/SKxL7+cpsNumJwuOb4c3ssMw=', 'Phạm Quốc Bảo',          'CAREGIVER', 'ACTIVE', FALSE),
('0901000009', 'caregiver5@antamcare.vn', 'pbkdf2$65536$CBnvDfnY2E9bolW+VtynPQ==$kWWK1miZgxsu4Aymyt/SKxL7+cpsNumJwuOb4c3ssMw=', 'Võ Thị Lan Anh',         'CAREGIVER', 'ACTIVE', FALSE),
('0901000010', 'caregiver6@antamcare.vn', 'pbkdf2$65536$CBnvDfnY2E9bolW+VtynPQ==$kWWK1miZgxsu4Aymyt/SKxL7+cpsNumJwuOb4c3ssMw=', 'Đặng Minh Tuấn',         'CAREGIVER', 'ACTIVE', FALSE);

-- 3. Services (Danh mục & Dịch vụ)
INSERT INTO Services (service_name, service_type, description, base_price, duration_hours, target_conditions, late_cancel_fee_pct, is_active)
SELECT * FROM (
    SELECT 'Chăm sóc sinh hoạt tại nhà (4 giờ)' AS service_name, 'HOME_CARE' AS service_type,
           'Hỗ trợ vệ sinh cá nhân, ăn uống, nhắc uống thuốc và theo dõi sinh hiệu cơ bản tại nhà.' AS description,
           320000.00 AS base_price, 4 AS duration_hours, 'Người cao tuổi đi lại khó khăn, cần hỗ trợ sinh hoạt' AS target_conditions, 20 AS late_cancel_fee_pct, 1 AS is_active
    UNION ALL
    SELECT 'Chăm sóc toàn diện tại nhà (8 giờ)', 'HOME_CARE',
           'Chăm sóc trọn ngày tại nhà: vệ sinh, nấu ăn nhẹ, tập vận động nhẹ nhàng và trò chuyện.',
           580000.00, 8, 'Người cao tuổi sống một mình hoặc cần người trông nom cả ngày', 20, 1
    UNION ALL
    SELECT 'Đồng hành đi khám bệnh (4 giờ)', 'MEDICAL_ESCORT',
           'Đưa đón tận nhà, làm thủ tục đăng ký khám, hỗ trợ di chuyển trong bệnh viện và ghi chú dặn dò bác sĩ.',
           380000.00, 4, 'Người cao tuổi cần đi tái khám định kỳ', 20, 1
    UNION ALL
    SELECT 'Đồng hành cấp cứu / Xét nghiệm (6 giờ)', 'MEDICAL_ESCORT',
           'Hỗ trợ xuyên suốt quá trình xét nghiệm, chờ kết quả và nhận thuốc tại bệnh viện.',
           520000.00, 6, 'Bệnh nhân cần làm nhiều xét nghiệm chuyên sâu', 20, 1
    UNION ALL
    SELECT 'Chăm sóc phục hồi sau phẫu thuật (6 giờ)', 'POST_SURGERY',
           'Theo dõi vết mổ, hỗ trợ thay băng cơ bản, tập vật lý trị liệu nhẹ theo chỉ định bác sĩ.',
           600000.00, 6, 'Bệnh nhân mới xuất viện sau phẫu thuật', 25, 1
    UNION ALL
    SELECT 'Chăm sóc người bệnh tai biến / đột quỵ (8 giờ)', 'POST_SURGERY',
           'Xoay trở chống loét, hỗ trợ ăn qua sonde hoặc đút ăn, tập phục hồi chức năng cơ bản.',
           750000.00, 8, 'Bệnh nhân sau tai biến mạch máu não', 25, 1
    UNION ALL
    SELECT 'Trông nom ca đêm tại nhà (10 giờ)', 'NIGHT_CARE',
           'Trực đêm theo dõi giấc ngủ, hỗ trợ đi vệ sinh ban đêm và xử lý kịp thời các tình huống khẩn cấp.',
           680000.00, 10, 'Người cao tuổi mất ngủ, hay đi lại ban đêm', 20, 1
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM Services LIMIT 1);

-- 4. Caregivers (Thông tin chuyên môn, giới tính, tuổi, địa chỉ)
INSERT IGNORE INTO Caregivers (caregiver_id, gender, age, bio, experience_years, license_number, license_expiry_date, base_address, base_lat, base_lng, is_available, rating_avg, total_reviews)
SELECT user_id, 'FEMALE', 29, 'Điều dưỡng đa khoa, tận tâm chăm sóc người cao tuổi tại nhà và đồng hành đi khám.', 5, 'CCHN-DD-2026-001', '2030-12-31', 'Quận 1, TP. Hồ Chí Minh', 10.7768890, 106.7008060, 1, 4.95, 24
FROM Users WHERE phone = '0901000003';

INSERT IGNORE INTO Caregivers (caregiver_id, gender, age, bio, experience_years, license_number, license_expiry_date, base_address, base_lat, base_lng, is_available, rating_avg, total_reviews)
SELECT user_id, 'MALE', 34, 'Kỹ thuật viên vật lý trị liệu, chuyên chăm sóc phục hồi sau phẫu thuật và tai biến.', 7, 'CCHN-VLTL-2026-002', '2029-06-30', 'Quận 3, TP. Hồ Chí Minh', 10.7843690, 106.6844090, 1, 4.90, 18
FROM Users WHERE phone = '0901000006';

INSERT IGNORE INTO Caregivers (caregiver_id, gender, age, bio, experience_years, license_number, license_expiry_date, base_address, base_lat, base_lng, is_available, rating_avg, total_reviews)
SELECT user_id, 'FEMALE', 31, 'Điều dưỡng viên giàu kinh nghiệm đồng hành khám bệnh và chăm sóc sinh hoạt hàng ngày.', 4, 'CCHN-DD-2026-003', '2031-03-15', 'Quận Bình Thạnh, TP. Hồ Chí Minh', 10.8105830, 106.7091420, 1, 4.85, 15
FROM Users WHERE phone = '0901000007';

INSERT IGNORE INTO Caregivers (caregiver_id, gender, age, bio, experience_years, license_number, license_expiry_date, base_address, base_lat, base_lng, is_available, rating_avg, total_reviews)
SELECT user_id, 'MALE', 38, 'Chuyên viên chăm sóc ca đêm và hỗ trợ bệnh nhân sau tai biến, sức khỏe tốt, cẩn thận.', 8, 'CCHN-DD-2026-004', '2030-09-20', 'Quận 5, TP. Hồ Chí Minh', 10.7540270, 106.6633740, 1, 4.92, 31
FROM Users WHERE phone = '0901000008';

INSERT IGNORE INTO Caregivers (caregiver_id, gender, age, bio, experience_years, license_number, license_expiry_date, base_address, base_lat, base_lng, is_available, rating_avg, total_reviews)
SELECT user_id, 'FEMALE', 27, 'Nhân viên chăm sóc trẻ trung, nhiệt tình, giao tiếp tốt với người lớn tuổi.', 3, 'CCHN-CS-2026-005', '2029-11-30', 'Quận Phú Nhuận, TP. Hồ Chí Minh', 10.7991940, 106.6802640, 1, 4.80, 11
FROM Users WHERE phone = '0901000009';

INSERT IGNORE INTO Caregivers (caregiver_id, gender, age, bio, experience_years, license_number, license_expiry_date, base_address, base_lat, base_lng, is_available, rating_avg, total_reviews)
SELECT user_id, 'MALE', 32, 'Điều dưỡng hồi sức, chuyên trách ca đêm và chăm sóc sau phẫu thuật.', 6, 'CCHN-DD-2026-006', '2031-01-15', 'Quận 7, TP. Hồ Chí Minh', 10.7340340, 106.7215780, 1, 4.88, 19
FROM Users WHERE phone = '0901000010';

-- 5. CaregiverServices (Gán dịch vụ mỗi Caregiver có thể làm)
INSERT IGNORE INTO CaregiverServices (caregiver_id, service_id)
SELECT u.user_id, s.service_id
FROM Users u
JOIN Services s ON s.service_type IN ('HOME_CARE', 'MEDICAL_ESCORT')
WHERE u.phone IN ('0901000003', '0901000007', '0901000009');

INSERT IGNORE INTO CaregiverServices (caregiver_id, service_id)
SELECT u.user_id, s.service_id
FROM Users u
JOIN Services s ON s.service_type IN ('POST_SURGERY', 'HOME_CARE')
WHERE u.phone = '0901000006';

INSERT IGNORE INTO CaregiverServices (caregiver_id, service_id)
SELECT u.user_id, s.service_id
FROM Users u
JOIN Services s ON s.service_type IN ('NIGHT_CARE', 'POST_SURGERY')
WHERE u.phone IN ('0901000008', '0901000010');

-- 6. CareRecipients (Hồ sơ người nhận chăm sóc mẫu)
INSERT IGNORE INTO CareRecipients (elderly_user_id, guardian_user_id, is_dependent, link_status, full_name, dob, gender, chronic_conditions, allergies, address, lat, lng, home_phone)
SELECT u.user_id, NULL, 0, 'NONE', 'Ông Nguyễn Văn An', '1950-05-15', 'MALE', 'Cao huyết áp, Tiểu đường nhẹ', 'Không', '123 Nguyễn Huệ, Quận 1, TP. Hồ Chí Minh', 10.7743000, 106.7035000, '0901000005'
FROM Users u
WHERE u.phone = '0901000005'
  AND NOT EXISTS (SELECT 1 FROM CareRecipients cr WHERE cr.elderly_user_id = u.user_id);

INSERT IGNORE INTO CareRecipients (elderly_user_id, guardian_user_id, is_dependent, link_status, full_name, dob, gender, chronic_conditions, allergies, address, lat, lng, home_phone)
SELECT NULL, u.user_id, 1, 'APPROVED', 'Bà Trần Thị Bình', '1948-09-20', 'FEMALE', 'Thoái hóa khớp gối', 'Hải sản', '456 Lê Lợi, Quận 1, TP. Hồ Chí Minh', 10.7725000, 106.6980000, '0901000004'
FROM Users u
WHERE u.phone = '0901000004'
  AND NOT EXISTS (SELECT 1 FROM CareRecipients cr WHERE cr.guardian_user_id = u.user_id);
