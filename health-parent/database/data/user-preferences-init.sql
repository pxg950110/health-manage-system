-- ==========================================
-- 疾病健康管理系统 - 用户偏好设置数据库初始化脚本
-- ==========================================
-- 创建日期: 2024-02-11

-- 用户偏好设置表 (user_preferences)
CREATE TABLE IF NOT EXISTS user_preferences (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    preference_type VARCHAR(50) COMMENT '偏好类型（theme, notification, privacy, system）',
    preference_data TEXT COMMENT '偏好数据（JSON格式）',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT = '用户偏好设置表';

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_user_preferences_user_id ON user_preferences(user_id);
CREATE INDEX IF NOT EXISTS idx_user_preferences_type ON user_preferences(preference_type);
CREATE INDEX IF NOT EXISTS idx_user_preferences_created_at ON user_preferences(created_at);

-- 插入默认偏好设置
INSERT INTO user_preferences (user_id, preference_type, preference_data) VALUES
    (NULL, 'theme', '{"mode":"light","primaryColor":"#007bff","fontSize":"16","language":"zh-CN"}'),
    (NULL, 'notification', '{"emailEnabled":true,"smsEnabled":false,"pushEnabled":true,"frequency":"all","quietHoursStart":"22:00:00","quietHoursEnd":"08:00:00"}'),
    (NULL, 'privacy', '{"dataSharing":"none","analyticsEnabled":false,"recommendationsEnabled":true,"twoFactorAuth":false,"biometricEnabled":false}'),
    (NULL, 'system', '{"unitSystem":"metric","dateFormat":"yyyy-MM-dd","timeFormat":"24h","weekStartDay":1,"temperatureUnit":"celsius"}');

-- 验证数据
SELECT '用户偏好设置表初始化完成' AS status;
SELECT COUNT(*) AS preference_count FROM user_preferences;
