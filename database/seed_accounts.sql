-- AnTâmCare (CareNest DB) - Initial Account Seed Data
-- Optional script for populating internal operational roles (MANAGER, STAFF, CAREGIVER)
-- which cannot self-register on /register, plus sample ELDERLY & FAMILY accounts.
--
-- Password policy hashes generated via com.carenest.common.util.PasswordUtil (PBKDF2WithHmacSHA256, 65536 iterations):
--   MANAGER   : 0901000001 / manager@antamcare.vn   | Password: AnTam2026
--   STAFF     : 0901000002 / staff@antamcare.vn     | Password: AnTam2026
--   CAREGIVER : 0901000003 / caregiver@antamcare.vn | Password: AnTam2026
--   FAMILY    : 0901000004 / family@antamcare.vn    | Password: AnTam2026
--   ELDERLY   : 0901000005 / elderly@antamcare.vn   | Password: AnTam2026

USE carenest;

INSERT IGNORE INTO Users (phone, email, password_hash, full_name, role, status, easy_mode)
VALUES
('0901000001', 'manager@antamcare.vn',   'pbkdf2$65536$CBnvDfnY2E9bolW+VtynPQ==$kWWK1miZgxsu4Aymyt/SKxL7+cpsNumJwuOb4c3ssMw=', 'Quản Lý Điều Hành',      'MANAGER',   'ACTIVE', FALSE),
('0901000002', 'staff@antamcare.vn',     'pbkdf2$65536$CBnvDfnY2E9bolW+VtynPQ==$kWWK1miZgxsu4Aymyt/SKxL7+cpsNumJwuOb4c3ssMw=', 'Nhân Viên Điều Phối',    'STAFF',     'ACTIVE', FALSE),
('0901000003', 'caregiver@antamcare.vn', 'pbkdf2$65536$CBnvDfnY2E9bolW+VtynPQ==$kWWK1miZgxsu4Aymyt/SKxL7+cpsNumJwuOb4c3ssMw=', 'Nguyễn Thị Điều Dưỡng',  'CAREGIVER', 'ACTIVE', FALSE),
('0901000004', 'family@antamcare.vn',    'pbkdf2$65536$E52xvQrQlg2HZXyNX+qJhA==$EHpesdVGpLZu9Ty0RnxU+iP1Ix39Q/Bh8wFdvrLbk78=', 'Trần Minh Gia Đình',     'FAMILY',    'ACTIVE', FALSE),
('0901000005', 'elderly@antamcare.vn',   'pbkdf2$65536$CBnvDfnY2E9bolW+VtynPQ==$kWWK1miZgxsu4Aymyt/SKxL7+cpsNumJwuOb4c3ssMw=', 'Ông Nguyễn Văn An',      'ELDERLY',   'ACTIVE', TRUE);

INSERT IGNORE INTO Caregivers (caregiver_id, bio, experience_years, license_number, license_expiry_date, base_address, base_lat, base_lng, is_available, rating_avg, total_reviews)
SELECT user_id,
       'Điều dưỡng chuyên chăm sóc người cao tuổi tại nhà và đồng hành đi khám.',
       5,
       'CCHN-DD-2026-001',
       '2030-12-31',
       'Quận 1, TP. Hồ Chí Minh',
       10.7768890,
       106.7008060,
       1,
       5.00,
       0
FROM Users
WHERE phone = '0901000003';
