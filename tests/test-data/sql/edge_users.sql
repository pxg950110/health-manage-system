-- ============================================================================
-- 健康管理系统 - 测试数据: 边界用户数据
-- ============================================================================
-- 文件: edge_users.sql
-- 说明: 创建边界测试用户数据
-- 数据量: 10条 (边界用户)
-- ============================================================================

-- 清理现有边界测试数据
DELETE FROM sys_user WHERE id BETWEEN 5900 AND 5999;
DELETE FROM sys_user_role WHERE user_id BETWEEN 5900 AND 5999;

-- 重置自增ID
ALTER TABLE sys_user AUTO_INCREMENT = 5900;

-- 密码: password123
SET @password_hash = '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy';

-- 插入边界用户数据
INSERT INTO sys_user (id, username, email, hashed_password, avatar_url, is_active, preferences, created_at, updated_at) VALUES

-- ==================== 禁用用户 (2人) ====================
-- 用于测试禁用用户登录
(5901, 'disabled_user1', 'disabled1@test.com', @password_hash, '/avatar/disabled1.png', 0, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5902, 'disabled_user2', 'disabled2@test.com', @password_hash, '/avatar/disabled2.png', 0, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),

-- ==================== 无权限用户 (2人) ====================
-- 用户已激活但未分配任何角色
(5903, 'noperm_user1', 'noperm1@test.com', @password_hash, '/avatar/noperm1.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
(5904, 'noperm_user2', 'noperm2@test.com', @password_hash, '/avatar/noperm2.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),

-- ==================== 只读权限用户 (1人) ====================
-- 分配只读角色 (如果有的话)
(5905, 'readonly_user', 'readonly@test.com', @password_hash, '/avatar/readonly.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),

-- ==================== 测试账号 (多环境) ====================
-- 开发环境测试账号
(5906, 'test_dev', 'test@dev.com', @password_hash, '/avatar/test_dev.png', 1, '{"theme":"dark","language":"zh-CN","env":"dev"}', NOW(), NOW()),

-- 测试环境测试账号
(5907, 'test_qa', 'test@qa.com', @password_hash, '/avatar/test_qa.png', 1, '{"theme":"light","language":"zh-CN","env":"qa"}', NOW(), NOW()),

-- 预发布环境测试账号
(5908, 'test_staging', 'test@staging.com', @password_hash, '/avatar/test_staging.png', 1, '{"theme":"light","language":"zh-CN","env":"staging"}', NOW(), NOW()),

-- ==================== 过期用户 (1人) ====================
-- 用于测试过期账号处理 (实际过期逻辑由应用层控制)
(5909, 'expired_user', 'expired@test.com', @password_hash, '/avatar/expired.png', 1, '{"theme":"light","language":"zh-CN","expired":true}', NOW(), NOW()),

-- ==================== 锁定用户 (1人) ====================
-- 用于测试账号锁定功能
(5910, 'locked_user', 'locked@test.com', @password_hash, '/avatar/locked.png', 1, '{"theme":"light","language":"zh-CN","locked":true}', NOW(), NOW());

-- 为只读用户分配角色 (假设角色ID为2001，可根据实际情况调整)
-- 注意：如果没有只读角色，可以不分配任何角色
INSERT INTO sys_user_role (user_id, role_id) VALUES
(5905, 2006);  -- 分配住院医师角色作为只读权限参考

-- 验证插入结果
SELECT
    '边界用户数据统计' as description,
    SUM(CASE WHEN is_active = 0 THEN 1 ELSE 0 END) as disabled_users,
    SUM(CASE WHEN is_active = 1 AND id NOT IN (SELECT user_id FROM sys_user_role WHERE user_id BETWEEN 5900 AND 5999) THEN 1 ELSE 0 END) as no_permission_users,
    SUM(CASE WHEN is_active = 1 AND id IN (SELECT user_id FROM sys_user_role WHERE user_id BETWEEN 5900 AND 5999) THEN 1 ELSE 0 END) as with_role_users,
    COUNT(*) as total_edge_users
FROM sys_user
WHERE id BETWEEN 5900 AND 5999;

-- 边界用户详情
SELECT
    id,
    username,
    email,
    CASE WHEN is_active = 0 THEN '禁用' ELSE '激活' END as status,
    CASE WHEN id IN (SELECT user_id FROM sys_user_role WHERE user_id BETWEEN 5900 AND 5999) THEN '有角色' ELSE '无角色' END as role_status,
    JSON_EXTRACT(preferences, '$.env') as environment,
    JSON_EXTRACT(preferences, '$.expired') as is_expired,
    JSON_EXTRACT(preferences, '$.locked') as is_locked
FROM sys_user
WHERE id BETWEEN 5900 AND 5999
ORDER BY id;
