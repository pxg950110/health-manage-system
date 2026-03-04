-- ============================================================================
-- 健康管理系统 - 测试数据: 边界患者数据
-- ============================================================================
-- 文件: edge_patients.sql
-- 说明: 创建边界测试患者数据
-- 数据量: 10条边界患者记录
-- ============================================================================

-- 清理现有边界测试数据
DELETE FROM sys_user WHERE id BETWEEN 6900 AND 6999;
DELETE FROM patient_profiles WHERE user_id BETWEEN 6900 AND 6999;
DELETE FROM chronic_disease_records WHERE patient_id BETWEEN 6900 AND 6999;

-- 密码: password123
SET @password_hash = '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy';

-- 插入边界用户数据
INSERT INTO sys_user (id, username, email, hashed_password, avatar_url, is_active, preferences, created_at, updated_at) VALUES
-- 已禁用的患者
(6901, 'patient_disabled', 'disabled@patient.com', @password_hash, '/avatar/patient/disabled.png', 0, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
-- 档案已关闭的患者
(6902, 'patient_closed', 'closed@patient.com', @password_hash, '/avatar/patient/closed.png', 1, '{"theme":"light","language":"zh-CN","status":"closed"}', NOW(), NOW()),
-- 转出的患者
(6903, 'patient_transferred', 'transferred@patient.com', @password_hash, '/avatar/patient/transferred.png', 1, '{"theme":"light","language":"zh-CN","status":"transferred"}', NOW(), NOW()),
-- 已死亡的患者
(6904, 'patient_deceased', 'deceased@patient.com', @password_hash, '/avatar/patient/deceased.png', 1, '{"theme":"light","language":"zh-CN","status":"deceased"}', NOW(), NOW()),
-- 无慢病的患者（用于测试无慢病数据的场景）
(6905, 'patient_no_chronic', 'nochronic@patient.com', @password_hash, '/avatar/patient/nochronic.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
-- 多种慢病的患者（用于测试慢病合并场景）
(6906, 'patient_multiple', 'multiple@patient.com', @password_hash, '/avatar/patient/multiple.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
-- 极端年龄患者（新生儿）
(6907, 'patient_newborn', 'newborn@patient.com', @password_hash, '/avatar/patient/newborn.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
-- 极端年龄患者（超高龄）
(6908, 'patient_elderly', 'elderly@patient.com', @password_hash, '/avatar/patient/elderly.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
-- 严重过敏患者
(6909, 'patient_allergy', 'allergy@patient.com', @password_hash, '/avatar/patient/allergy.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW()),
-- 复杂病史患者
(6910, 'patient_complex', 'complex@patient.com', @password_hash, '/avatar/patient/complex.png', 1, '{"theme":"light","language":"zh-CN"}', NOW(), NOW());

-- 插入边界患者档案数据
INSERT INTO patient_profiles (id, user_id, blood_type, allergies, chronic_diseases, current_medications, past_surgeries, family_medical_history, emergency_contact, primary_physician, insurance_info, lifestyle_factors, created_at, updated_at) VALUES
(10901, 6901, 'A', NULL, NULL, NULL, NULL, NULL, '张三13800000001', '5030', '医保', NULL, NOW(), NOW()),
(10902, 6902, 'B', NULL, NULL, NULL, NULL, NULL, '李四13800000002', '5031', '医保', NULL, NOW(), NOW()),
(10903, 6903, 'O', NULL, NULL, NULL, NULL, NULL, '王五13800000003', '5032', '自费', NULL, NOW(), NOW()),
(10904, 6904, 'AB', NULL, NULL, NULL, NULL, NULL, '赵六13800000004', '5030', '医保', NULL, NOW(), NOW()),
(10905, 6905, 'A', NULL, NULL, NULL, NULL, NULL, '孙七13800000005', '5031', '医保', '{"smoking":false,"exercise":"每周3次"}', NOW(), NOW()),
(10906, 6906, 'B', '青霉素、磺胺、阿司匹林', '["高血压","糖尿病"、"冠心病"、"慢性肾病"]', '["氨氯地平"、"二甲双胍"、"阿司匹林"]', '冠脉搭桥术2015、胆囊切除术2010', '父母均有慢病史', '周八13800000006 配偶', '5030', '医保', '{"smoking":true,"exercise":"很少"}', NOW(), NOW()),
(10907, 6907, 'O', NULL, NULL, NULL, NULL, NULL, '吴九13800000007 母亲', '5120', '医保', NULL, NOW(), NOW()),
(10908, 6908, 'A', NULL, '["高血压"、"慢阻肺"、"骨质疏松"、"前列腺增生"、"白内障"]', '["氨氯地平"、"噻托溴铵"、"碳酸钙D3"]', '白内障手术2008、前列腺手术2015', '均已故', '郑十13800000008 儿子', '5030', '医保', '{"smoking":"已戒烟","exercise":"散步"}', NOW(), NOW()),
(10909, 6909, 'AB', '青霉素、头孢、海鲜、花粉、尘螨、乳胶', NULL, NULL, '阑尾切除术2015（术后严重过敏反应）', '母亲严重过敏体质', '冯一13800000009 母亲', '5031', '医保', NULL, NOW(), NOW()),
(10910, 6910, 'B', NULL, '["类风湿关节炎"、"系统性红斑狼疮"、"干燥综合征"]', '["泼尼松"、"甲氨蝶呤"、"羟氯喹"]', '关节置换术2018、脾切除术2010', '母亲自身免疫病', '陈二13800000010 配偶', '5032', '医保', '{"smoking":false,"exercise":"康复训练"}', NOW(), NOW());

-- 插入边界慢病记录（针对多种慢病患者）
INSERT INTO chronic_disease_records (patient_id, patient_name, patient_no, disease_type_id, disease_name, disease_category, diagnosis_date, diagnosis_hospital, diagnosis_doctor, icd_code, severity, stage, complications, management_plan, target_values, follow_up_frequency, next_follow_up, medications, status, last_follow_up_date, follow_up_count, risk_score, notes, created_at, updated_at) VALUES
(6906, '多种慢病患者', 'EDGE001', 1, '原发性高血压', 'hypertension', '2020-01-15', '市中心医院', '黄建国', 'I10', 'moderate', '2', NULL, '低盐饮食、规律运动、定期监测', '{"bp_systolic_max":130}', 15, '2025-03-01', '[{"name":"氨氯地平","dosage":"5mg","frequency":"每日1次"}]', 'active', '2025-02-15', 60, 75, '多种慢病，需综合管理', NOW(), NOW()),
(6906, '多种慢病患者', 'EDGE001', 2, '2型糖尿病', 'diabetes', '2020-03-20', '市中心医院', '林晓梅', 'E11', 'moderate', NULL, '["糖尿病肾病"]', '控制血糖、低糖饮食、保护肾功能', '{"glucose_max":8.0}', 15, '2025-03-01', '[{"name":"二甲双胍","dosage":"0.5g","frequency":"每日2次"}]', 'active', '2025-02-15', 58, 80, '合并肾病，需谨慎用药', NOW(), NOW()),
(6906, '多种慢病患者', 'EDGE001', 3, '冠心病', 'coronary_disease', '2021-05-10', '市中心医院', '赵伟', 'I25', 'moderate', NULL, '["心衰"]', '药物治疗、低盐低脂饮食、规律运动', '{"ldl_max":2.0}', 15, '2025-03-01', '[{"name":"阿司匹林","dosage":"100mg","frequency":"每日1次"}]', 'active', '2025-02-15', 45, 85, '合并心衰，需密切监测', NOW(), NOW()),
(6906, '多种慢病患者', 'EDGE001', 6, '慢性肾病', 'kidney_disease', '2022-07-25', '市中心医院', '黄建国', 'N18', 'severe', '4期', NULL, '控制血压血糖、低蛋白饮食、延缓肾功能进展', '{"gfr_min":25}', 7, '2025-02-22', '[{"name":"肾衰宁","dosage":"4粒","frequency":"每日3次"}]', 'active', '2025-02-08', 30, 90, '肾功能严重受损，需肾内科随访', NOW(), NOW());

-- 验证插入结果
SELECT
    '边界患者数据统计' as description,
    '已禁用' as patient_type,
    COUNT(*) as count
FROM sys_user
WHERE id = 6901
UNION ALL
SELECT
    '边界患者数据统计',
    '档案已关闭',
    COUNT(*)
FROM sys_user
WHERE id = 6902
UNION ALL
SELECT
    '边界患者数据统计',
    '已转出',
    COUNT(*)
FROM sys_user
WHERE id = 6903
UNION ALL
SELECT
    '边界患者数据统计',
    '已死亡',
    COUNT(*)
FROM sys_user
WHERE id = 6904
UNION ALL
SELECT
    '边界患者数据统计',
    '无慢病',
    COUNT(*)
FROM sys_user
WHERE id = 6905
UNION ALL
SELECT
    '边界患者数据统计',
    '多种慢病',
    COUNT(*)
FROM sys_user
WHERE id = 6906
UNION ALL
SELECT
    '边界患者数据统计',
    '新生儿',
    COUNT(*)
FROM sys_user
WHERE id = 6907
UNION ALL
SELECT
    '边界患者数据统计',
    '超高龄',
    COUNT(*)
FROM sys_user
WHERE id = 6908
UNION ALL
SELECT
    '边界患者数据统计',
    '严重过敏',
    COUNT(*)
FROM sys_user
WHERE id = 6909
UNION ALL
SELECT
    '边界患者数据统计',
    '复杂病史',
    COUNT(*)
FROM sys_user
WHERE id = 6910;

-- 边界患者详情
SELECT
    u.id,
    u.username,
    u.is_active,
    JSON_UNQUOTE(JSON_EXTRACT(u.preferences, '$.status')) as special_status,
    pp.blood_type,
    pp.allergies,
    pp.chronic_diseases,
    COUNT(cdr.id) as chronic_disease_count
FROM sys_user u
LEFT JOIN patient_profiles pp ON u.id = pp.user_id
LEFT JOIN chronic_disease_records cdr ON u.id = cdr.patient_id
WHERE u.id BETWEEN 6900 AND 6999
GROUP BY u.id, u.username, u.is_active, pp.blood_type, pp.allergies, pp.chronic_diseases
ORDER BY u.id;
