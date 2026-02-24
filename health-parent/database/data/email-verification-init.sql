-- ==========================================
-- 疾病健康管理系统 - 邮箱验证码数据库初始化脚本
-- ==========================================
-- 创建日期: 2024-02-11

-- 邮箱验证码表 (sys_email_verification_code)
CREATE TABLE IF NOT EXISTS sys_email_verification_code (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT COMMENT '用户ID',
    email VARCHAR(255) NOT NULL COMMENT '邮箱地址',
    code VARCHAR(10) NOT NULL COMMENT '验证码（6位数字或字母）',
    verification_type VARCHAR(20) NOT NULL COMMENT '验证类型（register, reset_password等）',
    expires_at TIMESTAMP NOT NULL COMMENT '验证码过期时间（默认10分钟）',
    is_used TINYINT(1) DEFAULT 0 COMMENT '是否已使用（0-未使用，1-已使用）',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT = '邮箱验证码表';

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_evc_email ON sys_email_verification_code(email);
CREATE INDEX IF NOT EXISTS idx_evc_user_id ON sys_email_verification_code(user_id);
CREATE INDEX IF NOT EXISTS idx_evc_type ON sys_email_verification_code(verification_type);
CREATE INDEX IF NOT EXISTS idx_evc_expires_at ON sys_email_verification_code(expires_at);
CREATE INDEX IF NOT EXISTS idx_evc_created_at ON sys_email_verification_code(created_at);

-- 创建复合索引（查询优化）
CREATE INDEX IF NOT EXISTS idx_evc_email_type_used ON sys_email_verification_code(email, verification_type, is_used);

-- 验证数据
SELECT '邮箱验证码功能初始化完成' AS status;
