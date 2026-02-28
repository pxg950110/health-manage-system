-- ============================================================================
-- 修复员工数据插入脚本
-- 根据实际表结构 dict_staff 调整
-- ============================================================================

-- 先清理可能存在的错误数据
DELETE FROM dict_staff WHERE staff_code_temp LIKE 'S%';

-- 插入员工数据（使用正确的列名）
INSERT INTO dict_staff (
    staff_code,          -- 员工工号
    staff_code_temp,     -- 员工工号（临时字段，同staff_code）
    staff_name,          -- 姓名
    name,                -- 名称（同staff_name）
    gender,              -- 性别
    dept_code,           -- 科室代码
    title,               -- 职称
    title_level,         -- 职称等级
    position,            -- 岗位
    phone,               -- 电话
    email,               -- 邮箱
    is_active,           -- 是否激活
    created_at,
    updated_at
) VALUES
('S001', 'S001', '王明', '王明', '男', 'XINNEI', '主任医师', '高级', '医生', '13800138001', 'wangming@health.com', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('S002', 'S002', '李华', '李华', '男', 'NEIFENMI', '副主任医师', '副高级', '医生', '13800138002', 'lihua@health.com', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('S003', 'S003', '张伟', '张伟', '男', 'SHENNEI', '主治医师', '中级', '医生', '13800138003', 'zhangwei@health.com', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('S004', 'S004', '陈小红', '陈小红', '女', 'XINNEI', '主管护师', '中级', '护士', '13800138004', 'chenxiaohong@health.com', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('S005', 'S005', '刘芳', '刘芳', '女', 'NEIFENMI', '护师', '初级', '护士', '13800138005', 'liufang@health.com', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('S006', 'S006', '赵强', '赵强', '男', 'HUXI', '主任医师', '高级', '医生', '13800138006', 'zhaoqiang@health.com', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('S007', 'S007', '孙丽', '孙丽', '女', 'XIAOHUA', '副主任医师', '副高级', '医生', '13800138007', 'sunli@health.com', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('S008', 'S008', '周杰', '周杰', '男', 'GUKE', '主治医师', '中级', '医生', '13800138008', 'zhoujie@health.com', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('S009', 'S009', '吴敏', '吴敏', '女', 'TIJIAN', '主治医师', '中级', '医生', '13800138009', 'wumin@health.com', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('S010', 'S010', '郑伟', '郑伟', '男', 'JIZHEN', '副主任医师', '副高级', '医生', '13800138010', 'zhengwei@health.com', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (staff_code) DO NOTHING;

-- 输出统计
SELECT '员工' as type, COUNT(*) as count FROM dict_staff;

\echo '================================================'
\echo '员工数据修复完成！'
\echo '================================================'
