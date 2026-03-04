-- ============================================================================
-- 健康管理系统 - 测试数据: 科室数据
-- ============================================================================
-- 文件: 01_departments.sql
-- 说明: 创建科室测试数据
-- 数据量: 20个科室
-- ============================================================================

-- 清理现有测试数据
DELETE FROM sys_department WHERE id BETWEEN 1000 AND 1999;

-- 重置自增ID
ALTER TABLE sys_department AUTO_INCREMENT = 1000;

-- 插入科室数据
INSERT INTO sys_department (id, name, code, parent_id, type, description, sort_order, is_enabled, is_system, created_at, updated_at) VALUES
-- 临床科室
(1001, '心血管内科', 'DEPT_CARDIO', NULL, 'clinical', '负责心血管疾病诊治', 1, 1, 1, NOW(), NOW()),
(1002, '内分泌科', 'DEPT_ENDOCRINE', NULL, 'clinical', '负责内分泌疾病诊治，特别是糖尿病', 2, 1, 1, NOW(), NOW()),
(1003, '呼吸内科', 'DEPT_RESP', NULL, 'clinical', '负责呼吸系统疾病诊治', 3, 1, 1, NOW(), NOW()),
(1004, '消化内科', 'DEPT_GASTRO', NULL, 'clinical', '负责消化系统疾病诊治', 4, 1, 1, NOW(), NOW()),
(1005, '神经内科', 'DEPT_NEURO', NULL, 'clinical', '负责神经系统疾病诊治', 5, 1, 1, NOW(), NOW()),
(1006, '肾内科', 'DEPT_NEPHRO', NULL, 'clinical', '负责肾脏疾病诊治', 6, 1, 1, NOW(), NOW()),
(1007, '血液科', 'DEPT_HEMATO', NULL, 'clinical', '负责血液系统疾病诊治', 7, 1, 1, NOW(), NOW()),
(1008, '老年病科', 'DEPT_GERIATRICS', NULL, 'clinical', '负责老年性疾病综合诊治', 8, 1, 1, NOW(), NOW()),

-- 外科科室
(1009, '普通外科', 'DEPT_GENERAL_SURG', NULL, 'clinical', '普通外科疾病诊治', 10, 1, 1, NOW(), NOW()),
(1010, '骨科', 'DEPT_ORTHOPEDICS', NULL, 'clinical', '骨伤疾病诊治', 11, 1, 1, NOW(), NOW()),
(1011, '神经外科', 'DEPT_NEURO_SURG', NULL, 'clinical', '神经系统外科疾病诊治', 12, 1, 1, NOW(), NOW()),
(1012, '泌尿外科', 'DEPT_UROLOGY', NULL, 'clinical', '泌尿系统外科疾病诊治', 13, 1, 1, NOW(), NOW()),

-- 专科科室
(1013, '妇产科', 'DEPT_OBGYN', NULL, 'clinical', '妇女儿童保健', 20, 1, 1, NOW(), NOW()),
(1014, '儿科', 'DEPT_PEDS', NULL, 'clinical', '儿童疾病诊治', 21, 1, 1, NOW(), NOW()),
(1015, '眼科', 'DEPT_OPTHAL', NULL, 'clinical', '眼科疾病诊治', 22, 1, 1, NOW(), NOW()),
(1016, '耳鼻喉科', 'DEPT_ENT', NULL, 'clinical', '耳鼻喉疾病诊治', 23, 1, 1, NOW(), NOW()),

-- 医技科室
(1017, '检验科', 'DEPT_LAB', NULL, 'medical_tech', '临床检验', 30, 1, 1, NOW(), NOW()),
(1018, '放射科', 'DEPT_RAD', NULL, 'medical_tech', '医学影像检查', 31, 1, 1, NOW(), NOW()),
(1019, '药剂科', 'DEPT_PHARMACY', NULL, 'medical_tech', '药品管理', 32, 1, 1, NOW(), NOW()),

-- 行政科室
(1020, '信息科', 'DEPT_IT', NULL, 'administrative', '信息化管理', 40, 1, 1, NOW(), NOW());

-- 验证插入结果
SELECT
    '科室数据' as data_type,
    COUNT(*) as count,
    '条记录已插入' as message
FROM sys_department
WHERE id BETWEEN 1000 AND 1999;
