-- 创建管理员用户
-- 密码: admin123 (BCrypt加密后)
INSERT INTO users (username, hashed_password, full_name, role, is_active)
VALUES ('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.iW8jTpXl4Qh8VQlB2C', '系统管理员', 'admin', true)
ON CONFLICT (username) DO UPDATE SET
  hashed_password = '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.iW8jTpXl4Qh8VQlB2C',
  role = 'admin',
  is_active = true;
