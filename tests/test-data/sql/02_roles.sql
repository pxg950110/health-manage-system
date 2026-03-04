-- ============================================================================
-- 健康管理系统 - 测试数据: 角色数据
-- ============================================================================
-- 文件: 02_roles.sql
-- 说明: 创建角色测试数据
-- 数据量: 10个角色
-- ============================================================================

-- 清理现有测试数据
DELETE FROM sys_role WHERE id BETWEEN 2000 AND 2999;

-- 重置自增ID
ALTER TABLE sys_role AUTO_INCREMENT = 2000;

-- 插入角色数据
INSERT INTO sys_role (id, name, code, description, is_enabled, created_at, updated_at) VALUES
-- 系统管理员角色
(2001, '超级管理员', 'ROLE_SUPER_ADMIN', '系统最高权限管理员，拥有所有操作权限', 1, NOW(), NOW()),
(2002, '医院管理员', 'ROLE_HOSPITAL_ADMIN', '医院级别的管理员，负责医院配置和管理', 1, NOW(), NOW()),

-- 医生角色 (按职称分级)
(2003, '主任医师', 'ROLE_CHIEF_PHYSICIAN', '具有丰富临床经验的高级医生，可指导下级医生', 1, NOW(), NOW()),
(2004, '副主任医师', 'ROLE_ASSOCIATE_CHIEF_PHYSICIAN', '高级医生，可独立处理复杂病例', 1, NOW(), NOW()),
(2005, '主治医师', 'ROLE_ATTENDING_PHYSICIAN', '中级医生，可独立诊治常见疾病', 1, NOW(), NOW()),
(2006, '住院医师', 'ROLE_RESIDENT_PHYSICIAN', '初级医生，在上级医生指导下工作', 1, NOW(), NOW()),

-- 护士角色
(2007, '护士长', 'ROLE_HEAD_NURSE', '负责护理管理和指导', 1, NOW(), NOW()),
(2008, '护士', 'ROLE_NURSE', '执行护理工作', 1, NOW(), NOW()),

-- 其他医护角色
(2009, '药师', 'ROLE_PHARMACIST', '负责药品调配和用药指导', 1, NOW(), NOW()),
(2010, '检验师', 'ROLE_LAB_TECHNICIAN', '负责医学检验工作', 1, NOW(), NOW());

-- 验证插入结果
SELECT
    '角色数据' as data_type,
    COUNT(*) as count,
    '条记录已插入' as message
FROM sys_role
WHERE id BETWEEN 2000 AND 2999;
