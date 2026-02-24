-- ==========================================
-- 疾病健康管理系统 - RBAC 权限管理数据库初始化脚本
-- ==========================================
-- 创建日期: 2024-02-11

-- 1. 角色表 (sys_role)
CREATE TABLE IF NOT EXISTS sys_role (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL COMMENT '角色名称',
    code VARCHAR(20) NOT NULL COMMENT '角色编码（唯一标识）',
    description VARCHAR(200) COMMENT '角色描述',
    is_enabled TINYINT(1) DEFAULT 1 COMMENT '是否启用（1-启用，0-禁用）',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT = '角色表';

-- 2. 权限表 (sys_permission)
CREATE TABLE IF NOT EXISTS sys_permission (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL COMMENT '权限名称',
    code VARCHAR(20) NOT NULL COMMENT '权限编码（唯一标识，如 user:read）',
    resource_type VARCHAR(20) COMMENT '资源类型（menu, button, api）',
    resource_path VARCHAR(500) COMMENT '资源路径（如 /api/user/**）',
    description VARCHAR(500) COMMENT '权限描述',
    parent_id BIGINT COMMENT '父权限ID',
    sort_order INT DEFAULT 0 COMMENT '排序号',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT = '权限表';

-- 3. 用户-角色关联表 (sys_user_role)
CREATE TABLE IF NOT EXISTS sys_user_role (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY unique_ur_user_role (user_id, role_id)
) COMMENT = '用户-角色关联表';

-- 4. 角色权限关联表 (sys_role_permission)
CREATE TABLE IF NOT EXISTS sys_role_permission (
    id BIGSERIAL PRIMARY KEY,
    role_id BIGINT NOT NULL COMMENT '角色ID',
    permission_id BIGINT NOT NULL COMMENT '权限ID',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY unique_role_permission (role_id, permission_id)
) COMMENT = '角色-权限关联表';

-- 5. 索引优化
CREATE INDEX IF NOT EXISTS idx_sys_role_code ON sys_role(code);
CREATE INDEX IF NOT EXISTS idx_sys_role_name ON sys_role(name);

-- 6. 初始化管理员角色
INSERT INTO sys_role (name, code, description, is_enabled) VALUES
    ('系统管理员', 'ADMIN', '系统管理员角色', 1),
    ('普通用户', 'USER', '普通用户角色，可访问健康记录和问卷', 1);

-- 7. 初始化权限数据
-- 基础权限（对应 user:read, user:write）
INSERT INTO sys_permission (name, code, resource_type, sort_order) VALUES
    ('用户信息查看', 'user:read', 'menu', 1),
    ('用户信息修改', 'user:write', 'button', 2),
    ('用户资料更新', 'user:write', 'api', 3),
    ('健康记录创建', 'health:record', 'button', 4),
    ('健康记录查看', 'health:record', 'menu', 5),
    ('健康记录修改', 'health:record', 'button', 6),
    ('健康记录删除', 'health:record', 'button', 7);

-- 8. 添加管理员角色权限
-- 给管理员角色分配所有基础权限
INSERT INTO sys_role_permission (role_id, permission_id)
SELECT 1, id FROM sys_permission WHERE name IN ('用户信息查看', '用户信息修改', '用户资料更新', '健康记录创建', '健康记录查看', '健康记录修改', '健康记录删除');

-- 9. 验证数据
SELECT 'RBAC权限管理功能初始化完成' AS status;
