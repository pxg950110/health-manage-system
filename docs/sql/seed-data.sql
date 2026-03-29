-- ============================================================
-- 健康管理系统 - 种子数据
-- 生成日期: 2026-03-30
-- 包含: 科室、员工、字典、术语、CDR数据、专病指标、问卷模板
-- ============================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================
-- Part 1: 基础配置数据
-- ============================================================

-- 科室数据 (8个)
INSERT IGNORE INTO departments (id, dept_code, dept_name, parent_id, sort_order, is_active, created_at, updated_at) VALUES
(1, 'CARD-01', '心内科', NULL, 1, 1, NOW(), NOW()),
(2, 'ENDO-01', '内分泌科', NULL, 2, 1, NOW(), NOW()),
(3, 'NEUR-01', '神经内科', NULL, 3, 1, NOW(), NOW()),
(4, 'RESP-01', '呼吸内科', NULL, 4, 1, NOW(), NOW()),
(5, 'GP-01', '全科医学科', NULL, 5, 1, NOW(), NOW()),
(6, 'GER-01', '老年医学科', NULL, 6, 1, NOW(), NOW()),
(7, 'IT-01', '信息科', NULL, 1, 1, NOW(), NOW()),
(8, 'MED-01', '医务科', NULL, 2, 1, NOW(), NOW());

-- 员工数据 (14人)
INSERT IGNORE INTO sys_staff (id, employee_no, name, department_id, position, title, phone, email, status, created_at, updated_at) VALUES
(1, 'S20240001', '王明', 1, '科主任', '主任医师', '13800001001', 'wangming@health.local', 1, NOW(), NOW()),
(2, 'S20240002', '李芳', 1, '主治医师', '副主任医师', '13800001002', 'lifang@health.local', 1, NOW(), NOW()),
(3, 'S20240003', '赵静', 2, '科主任', '主任医师', '13800001003', 'zhaojing@health.local', 1, NOW(), NOW()),
(4, 'S20240004', '孙伟', 2, '主治医师', '主治医师', '13800001004', 'sunwei@health.local', 1, NOW(), NOW()),
(5, 'S20240005', '周婷', 3, '科主任', '主任医师', '13800001005', 'zhouting@health.local', 1, NOW(), NOW()),
(6, 'S20240006', '吴强', 3, '主治医师', '副主任医师', '13800001006', 'wuqiang@health.local', 1, NOW(), NOW()),
(7, 'S20240007', '郑华', 4, '科主任', '主任医师', '13800001007', 'zhenghua@health.local', 1, NOW(), NOW()),
(8, 'S20240008', '陈敏', 4, '主治医师', '主治医师', '13800001008', 'chenmin@health.local', 1, NOW(), NOW()),
(9, 'S20240009', '张丽', 5, '科主任', '主任医师', '13800001009', 'zhangli@health.local', 1, NOW(), NOW()),
(10, 'S20240010', '刘洋', 6, '科主任', '主任医师', '13800001010', 'liuyang@health.local', 1, NOW(), NOW()),
(11, 'S20240011', '马超', 7, '科长', '高级工程师', '13800001011', 'machao@health.local', 1, NOW(), NOW()),
(12, 'S20240012', '黄英', 8, '科长', '研究员', '13800001012', 'huangying@health.local', 1, NOW(), NOW()),
(13, 'S20240013', '林雪', 1, '护士长', '副主任护师', '13800001013', 'linxue@health.local', 1, NOW(), NOW()),
(14, 'S20240014', '何明', 2, '护士长', '主管护师', '13800001014', 'heming@health.local', 1, NOW(), NOW());

-- 数据字典 (4个)
INSERT IGNORE INTO sys_dictionary (id, code, name, parent_code, type, status, description, created_at, updated_at) VALUES
(1, 'ICD10', 'ICD-10疾病编码', NULL, 'standard', 'published', '国际疾病分类第十版编码标准', NOW(), NOW()),
(2, 'DRUG_CATEGORY', '药品分类字典', NULL, 'standard', 'published', '药品分类标准编码', NOW(), NOW()),
(3, 'LAB_ITEM', '检验项目字典', NULL, 'business', 'published', '临床检验项目编码', NOW(), NOW()),
(4, 'OPERATION', '手术操作字典', NULL, 'standard', 'published', '手术操作分类编码', NOW(), NOW());

-- 字典子项 - ICD-10常见编码
INSERT IGNORE INTO sys_dictionary (id, code, name, parent_code, type, status, description, created_at, updated_at) VALUES
(101, 'E11', '2型糖尿病', 'ICD10', 'standard', 'published', 'ICD-10: E11', NOW(), NOW()),
(102, 'I10', '原发性高血压', 'ICD10', 'standard', 'published', 'ICD-10: I10', NOW(), NOW()),
(103, 'I25.1', '冠状动脉粥样硬化性心脏病', 'ICD10', 'standard', 'published', 'ICD-10: I25.1', NOW(), NOW()),
(104, 'I63.9', '脑卒中', 'ICD10', 'standard', 'published', 'ICD-10: I63.9', NOW(), NOW()),
(105, 'J44.1', '慢性阻塞性肺疾病', 'ICD10', 'standard', 'published', 'ICD-10: J44.1', NOW(), NOW()),
(106, 'E78.5', '高脂血症', 'ICD10', 'standard', 'published', 'ICD-10: E78.5', NOW(), NOW()),
(107, 'I50.9', '心力衰竭', 'ICD10', 'standard', 'published', 'ICD-10: I50.9', NOW(), NOW()),
(108, 'N18.9', '慢性肾脏病', 'ICD10', 'standard', 'published', 'ICD-10: N18.9', NOW(), NOW());

-- 检验项目字典子项
INSERT IGNORE INTO sys_dictionary (id, code, name, parent_code, type, status, description, created_at, updated_at) VALUES
(201, 'FBG', '空腹血糖', 'LAB_ITEM', 'business', 'published', '参考值: 3.9-6.1 mmol/L', NOW(), NOW()),
(202, 'HBA1C', '糖化血红蛋白', 'LAB_ITEM', 'business', 'published', '参考值: 4.0-6.0%', NOW(), NOW()),
(203, 'SBP', '收缩压', 'LAB_ITEM', 'business', 'published', '参考值: 90-140 mmHg', NOW(), NOW()),
(204, 'DBP', '舒张压', 'LAB_ITEM', 'business', 'published', '参考值: 60-90 mmHg', NOW(), NOW()),
(205, 'LDL', '低密度脂蛋白', 'LAB_ITEM', 'business', 'published', '参考值: <3.4 mmol/L', NOW(), NOW()),
(206, 'TC', '总胆固醇', 'LAB_ITEM', 'business', 'published', '参考值: <5.2 mmol/L', NOW(), NOW()),
(207, 'TG', '甘油三酯', 'LAB_ITEM', 'business', 'published', '参考值: <1.7 mmol/L', NOW(), NOW()),
(208, 'FEV1', '第一秒用力呼气量', 'LAB_ITEM', 'business', 'published', '参考值: >2.0 L', NOW(), NOW());

-- 术语数据 (15条, 3分类)
-- 先创建术语分类
INSERT IGNORE INTO terminologies (id, category_id, code, name, english_name, icd_code, snomed_ct_id, loinc_code, status, created_at, updated_at) VALUES
-- 诊断术语 (category_id=1)
(1, 1, 'DIABETES_T2', '2型糖尿病', 'Type 2 Diabetes Mellitus', 'E11', '44054006', NULL, 'active', NOW(), NOW()),
(2, 1, 'HYPERTENSION', '原发性高血压', 'Essential Hypertension', 'I10', '59621000', NULL, 'active', NOW(), NOW()),
(3, 1, 'CHD', '冠状动脉粥样硬化性心脏病', 'Coronary Heart Disease', 'I25.1', '53741008', NULL, 'active', NOW(), NOW()),
(4, 1, 'STROKE', '脑卒中', 'Stroke', 'I63.9', '230690007', NULL, 'active', NOW(), NOW()),
(5, 1, 'COPD', '慢性阻塞性肺疾病', 'Chronic Obstructive Pulmonary Disease', 'J44.1', '13645005', NULL, 'active', NOW(), NOW()),
-- 检验术语 (category_id=2)
(6, 2, 'LAB_FBG', '空腹血糖', 'Fasting Blood Glucose', NULL, NULL, '2345-7', 'active', NOW(), NOW()),
(7, 2, 'LAB_HBA1C', '糖化血红蛋白', 'Glycated Hemoglobin', NULL, NULL, '4548-4', 'active', NOW(), NOW()),
(8, 2, 'LAB_LDL', '低密度脂蛋白胆固醇', 'LDL Cholesterol', NULL, NULL, '18262-6', 'active', NOW(), NOW()),
(9, 2, 'LAB_FEV1', '第一秒用力呼气量', 'FEV1', NULL, NULL, '20115-3', 'active', NOW(), NOW()),
(10, 2, 'LAB_CREATININE', '肌酐', 'Creatinine', NULL, NULL, '2160-0', 'active', NOW(), NOW()),
-- 药物术语 (category_id=3)
(11, 3, 'DRUG_METFORMIN', '二甲双胍', 'Metformin', NULL, NULL, NULL, 'active', NOW(), NOW()),
(12, 3, 'DRUG_AMLODIPINE', '氨氯地平', 'Amlodipine', NULL, NULL, NULL, 'active', NOW(), NOW()),
(13, 3, 'DRUG_ATORVASTATIN', '阿托伐他汀', 'Atorvastatin', NULL, NULL, NULL, 'active', NOW(), NOW()),
(14, 3, 'DRUG_ASPIRIN', '阿司匹林', 'Aspirin', NULL, NULL, NULL, 'active', NOW(), NOW()),
(15, 3, 'DRUG_TIOTROPIUM', '噻托溴铵', 'Tiotropium', NULL, NULL, NULL, 'active', NOW(), NOW());

-- ============================================================
-- Part 2: CDR 数据中心数据
-- ============================================================

-- 检验报告 (30个患者的检验数据)
INSERT IGNORE INTO cdr_lab_report (id, report_id, patient_id, report_no, report_date, exam_type, report_status, created_at, updated_at) VALUES
-- 张建国 (1307) - 糖尿病患者
(1, 'RPT-2024-001', 1307, 'LAB-2024-0601', '2024-06-15', 'blood_glucose', 'final', '2024-06-15 10:30:00', '2024-06-15 10:30:00'),
(2, 'RPT-2024-002', 1307, 'LAB-2024-0901', '2024-09-20', 'blood_glucose', 'final', '2024-09-20 14:20:00', '2024-09-20 14:20:00'),
(3, 'RPT-2025-001', 1307, 'LAB-2025-0101', '2025-01-10', 'blood_glucose', 'final', '2025-01-10 09:15:00', '2025-01-10 09:15:00'),
(4, 'RPT-2025-002', 1307, 'LAB-2025-0301', '2025-03-15', 'lipid_panel', 'final', '2025-03-15 11:00:00', '2025-03-15 11:00:00'),
(5, 'RPT-2025-003', 1307, 'LAB-2025-0601', '2025-06-20', 'blood_glucose', 'final', '2025-06-20 10:00:00', '2025-06-20 10:00:00'),
-- 李秀英 (1308) - 高血压患者
(6, 'RPT-2024-010', 1308, 'LAB-2024-0320', '2024-03-20', 'blood_routine', 'final', '2024-03-20 08:45:00', '2024-03-20 08:45:00'),
(7, 'RPT-2024-011', 1308, 'LAB-2024-0620', '2024-06-20', 'lipid_panel', 'final', '2024-06-20 09:30:00', '2024-06-20 09:30:00'),
(8, 'RPT-2025-010', 1308, 'LAB-2025-0120', '2025-01-20', 'kidney_function', 'final', '2025-01-20 10:00:00', '2025-01-20 10:00:00'),
-- 王德福 (1309) - 冠心病患者
(9, 'RPT-2024-020', 1309, 'LAB-2024-1105', '2024-11-05', 'lipid_panel', 'final', '2024-11-05 14:30:00', '2024-11-05 14:30:00'),
(10, 'RPT-2025-020', 1309, 'LAB-2025-0205', '2025-02-05', 'cardiac_enzyme', 'final', '2025-02-05 09:00:00', '2025-02-05 09:00:00'),
-- 刘桂兰 (1310) - 脑卒中患者
(11, 'RPT-2025-030', 1310, 'LAB-2025-0110', '2025-01-10', 'blood_routine', 'final', '2025-01-10 08:30:00', '2025-01-10 08:30:00'),
(12, 'RPT-2025-031', 1310, 'LAB-2025-0410', '2025-04-10', 'coagulation', 'final', '2025-04-10 10:15:00', '2025-04-10 10:15:00'),
-- 陈志强 (1311) - COPD患者
(13, 'RPT-2025-040', 1311, 'LAB-2025-0201', '2025-02-01', 'blood_gas', 'final', '2025-02-01 11:00:00', '2025-02-01 11:00:00'),
(14, 'RPT-2025-041', 1311, 'LAB-2025-0601', '2025-06-01', 'lung_function', 'final', '2025-06-01 09:30:00', '2025-06-01 09:30:00'),
-- 其他患者
(15, 'RPT-2024-050', 1300, 'LAB-2024-0301', '2024-03-01', 'blood_routine', 'final', '2024-03-01 10:00:00', '2024-03-01 10:00:00'),
(16, 'RPT-2024-051', 1301, 'LAB-2024-0401', '2024-04-01', 'blood_glucose', 'final', '2024-04-01 09:30:00', '2024-04-01 09:30:00'),
(17, 'RPT-2024-052', 1302, 'LAB-2024-0501', '2024-05-01', 'lipid_panel', 'final', '2024-05-01 14:00:00', '2024-05-01 14:00:00'),
(18, 'RPT-2024-053', 1303, 'LAB-2024-0601', '2024-06-01', 'kidney_function', 'final', '2024-06-01 11:00:00', '2024-06-01 11:00:00'),
(19, 'RPT-2024-054', 1304, 'LAB-2024-0701', '2024-07-01', 'blood_glucose', 'final', '2024-07-01 10:30:00', '2024-07-01 10:30:00'),
(20, 'RPT-2024-055', 1305, 'LAB-2024-0801', '2024-08-01', 'blood_routine', 'final', '2024-08-01 09:00:00', '2024-08-01 09:00:00'),
(21, 'RPT-2024-056', 1306, 'LAB-2024-0901', '2024-09-01', 'lipid_panel', 'final', '2024-09-01 14:30:00', '2024-09-01 14:30:00'),
(22, 'RPT-2025-050', 1312, 'LAB-2025-0101', '2025-01-01', 'blood_glucose', 'final', '2025-01-01 10:00:00', '2025-01-01 10:00:00'),
(23, 'RPT-2025-051', 1313, 'LAB-2025-0201', '2025-02-01', 'kidney_function', 'final', '2025-02-01 09:30:00', '2025-02-01 09:30:00'),
(24, 'RPT-2025-052', 1314, 'LAB-2025-0301', '2025-03-01', 'blood_routine', 'final', '2025-03-01 11:00:00', '2025-03-01 11:00:00'),
(25, 'RPT-2025-053', 1315, 'LAB-2025-0401', '2025-04-01', 'lipid_panel', 'final', '2025-04-01 14:00:00', '2025-04-01 14:00:00'),
(26, 'RPT-2025-054', 1316, 'LAB-2025-0501', '2025-05-01', 'blood_glucose', 'final', '2025-05-01 10:30:00', '2025-05-01 10:30:00'),
(27, 'RPT-2025-055', 1317, 'LAB-2025-0601', '2025-06-01', 'coagulation', 'final', '2025-06-01 09:00:00', '2025-06-01 09:00:00'),
(28, 'RPT-2025-056', 1318, 'LAB-2025-0701', '2025-07-01', 'blood_gas', 'final', '2025-07-01 14:30:00', '2025-07-01 14:30:00'),
(29, 'RPT-2025-057', 1319, 'LAB-2025-0801', '2025-08-01', 'cardiac_enzyme', 'final', '2025-08-01 11:00:00', '2025-08-01 11:00:00'),
(30, 'RPT-2025-058', 1320, 'LAB-2025-0901', '2025-09-01', 'blood_glucose', 'final', '2025-09-01 10:00:00', '2025-09-01 10:00:00');

-- ============================================================
-- Part 3: 专病指标历史数据
-- ============================================================

-- 张建国 (1307) - 2型糖尿病 指标 (record_id=1, disease_type_id=2)
-- 空腹血糖 (FBG) - 30天数据
INSERT IGNORE INTO special_disease_indicators (id, record_id, patient_id, disease_type_id, indicator_code, indicator_name, measure_date, value, unit, status, created_at, updated_at) VALUES
(1, 1, 1307, 2, 'FBG', '空腹血糖', '2026-03-01', 7.2, 'mmol/L', 'normal', NOW(), NOW()),
(2, 1, 1307, 2, 'FBG', '空腹血糖', '2026-03-02', 6.8, 'mmol/L', 'normal', NOW(), NOW()),
(3, 1, 1307, 2, 'FBG', '空腹血糖', '2026-03-03', 7.5, 'mmol/L', 'abnormal', NOW(), NOW()),
(4, 1, 1307, 2, 'FBG', '空腹血糖', '2026-03-04', 6.5, 'mmol/L', 'normal', NOW(), NOW()),
(5, 1, 1307, 2, 'FBG', '空腹血糖', '2026-03-05', 7.1, 'mmol/L', 'normal', NOW(), NOW()),
(6, 1, 1307, 2, 'FBG', '空腹血糖', '2026-03-06', 8.3, 'mmol/L', 'abnormal', NOW(), NOW()),
(7, 1, 1307, 2, 'FBG', '空腹血糖', '2026-03-07', 6.9, 'mmol/L', 'normal', NOW(), NOW()),
(8, 1, 1307, 2, 'FBG', '空腹血糖', '2026-03-08', 7.4, 'mmol/L', 'abnormal', NOW(), NOW()),
(9, 1, 1307, 2, 'FBG', '空腹血糖', '2026-03-09', 6.7, 'mmol/L', 'normal', NOW(), NOW()),
(10, 1, 1307, 2, 'FBG', '空腹血糖', '2026-03-10', 7.0, 'mmol/L', 'normal', NOW(), NOW()),
(11, 1, 1307, 2, 'FBG', '空腹血糖', '2026-03-11', 7.8, 'mmol/L', 'abnormal', NOW(), NOW()),
(12, 1, 1307, 2, 'FBG', '空腹血糖', '2026-03-12', 6.6, 'mmol/L', 'normal', NOW(), NOW()),
(13, 1, 1307, 2, 'FBG', '空腹血糖', '2026-03-13', 7.3, 'mmol/L', 'normal', NOW(), NOW()),
(14, 1, 1307, 2, 'FBG', '空腹血糖', '2026-03-14', 8.1, 'mmol/L', 'abnormal', NOW(), NOW()),
(15, 1, 1307, 2, 'FBG', '空腹血糖', '2026-03-15', 6.8, 'mmol/L', 'normal', NOW(), NOW()),
(16, 1, 1307, 2, 'FBG', '空腹血糖', '2026-03-16', 7.2, 'mmol/L', 'normal', NOW(), NOW()),
(17, 1, 1307, 2, 'FBG', '空腹血糖', '2026-03-17', 6.5, 'mmol/L', 'normal', NOW(), NOW()),
(18, 1, 1307, 2, 'FBG', '空腹血糖', '2026-03-18', 7.6, 'mmol/L', 'abnormal', NOW(), NOW()),
(19, 1, 1307, 2, 'FBG', '空腹血糖', '2026-03-19', 6.9, 'mmol/L', 'normal', NOW(), NOW()),
(20, 1, 1307, 2, 'FBG', '空腹血糖', '2026-03-20', 7.1, 'mmol/L', 'normal', NOW(), NOW()),
(21, 1, 1307, 2, 'FBG', '空腹血糖', '2026-03-21', 8.0, 'mmol/L', 'abnormal', NOW(), NOW()),
(22, 1, 1307, 2, 'FBG', '空腹血糖', '2026-03-22', 6.7, 'mmol/L', 'normal', NOW(), NOW()),
(23, 1, 1307, 2, 'FBG', '空腹血糖', '2026-03-23', 7.4, 'mmol/L', 'abnormal', NOW(), NOW()),
(24, 1, 1307, 2, 'FBG', '空腹血糖', '2026-03-24', 6.8, 'mmol/L', 'normal', NOW(), NOW()),
(25, 1, 1307, 2, 'FBG', '空腹血糖', '2026-03-25', 7.0, 'mmol/L', 'normal', NOW(), NOW()),
(26, 1, 1307, 2, 'FBG', '空腹血糖', '2026-03-26', 7.5, 'mmol/L', 'abnormal', NOW(), NOW()),
(27, 1, 1307, 2, 'FBG', '空腹血糖', '2026-03-27', 6.6, 'mmol/L', 'normal', NOW(), NOW()),
(28, 1, 1307, 2, 'FBG', '空腹血糖', '2026-03-28', 7.2, 'mmol/L', 'normal', NOW(), NOW()),
(29, 1, 1307, 2, 'FBG', '空腹血糖', '2026-03-29', 6.9, 'mmol/L', 'normal', NOW(), NOW()),
(30, 1, 1307, 2, 'FBG', '空腹血糖', '2026-03-30', 7.3, 'mmol/L', 'normal', NOW(), NOW()),
-- 糖化血红蛋白 (HBA1C) - 3个月数据
(31, 1, 1307, 2, 'HBA1C', '糖化血红蛋白', '2026-01-15', 7.5, '%', 'abnormal', NOW(), NOW()),
(32, 1, 1307, 2, 'HBA1C', '糖化血红蛋白', '2026-02-15', 7.2, '%', 'abnormal', NOW(), NOW()),
(33, 1, 1307, 2, 'HBA1C', '糖化血红蛋白', '2026-03-15', 6.9, '%', 'abnormal', NOW(), NOW()),
-- 餐后血糖 (PBG) - 20天数据
(34, 1, 1307, 2, 'PBG', '餐后血糖', '2026-03-01', 9.5, 'mmol/L', 'normal', NOW(), NOW()),
(35, 1, 1307, 2, 'PBG', '餐后血糖', '2026-03-03', 10.8, 'mmol/L', 'abnormal', NOW(), NOW()),
(36, 1, 1307, 2, 'PBG', '餐后血糖', '2026-03-05', 9.2, 'mmol/L', 'normal', NOW(), NOW()),
(37, 1, 1307, 2, 'PBG', '餐后血糖', '2026-03-07', 11.3, 'mmol/L', 'abnormal', NOW(), NOW()),
(38, 1, 1307, 2, 'PBG', '餐后血糖', '2026-03-09', 9.8, 'mmol/L', 'normal', NOW(), NOW()),
(39, 1, 1307, 2, 'PBG', '餐后血糖', '2026-03-11', 10.1, 'mmol/L', 'abnormal', NOW(), NOW()),
(40, 1, 1307, 2, 'PBG', '餐后血糖', '2026-03-13', 9.4, 'mmol/L', 'normal', NOW(), NOW()),
(41, 1, 1307, 2, 'PBG', '餐后血糖', '2026-03-15', 10.5, 'mmol/L', 'abnormal', NOW(), NOW()),
(42, 1, 1307, 2, 'PBG', '餐后血糖', '2026-03-17', 9.1, 'mmol/L', 'normal', NOW(), NOW()),
(43, 1, 1307, 2, 'PBG', '餐后血糖', '2026-03-19', 9.7, 'mmol/L', 'normal', NOW(), NOW()),
(44, 1, 1307, 2, 'PBG', '餐后血糖', '2026-03-21', 10.9, 'mmol/L', 'abnormal', NOW(), NOW()),
(45, 1, 1307, 2, 'PBG', '餐后血糖', '2026-03-23', 9.3, 'mmol/L', 'normal', NOW(), NOW()),
(46, 1, 1307, 2, 'PBG', '餐后血糖', '2026-03-25', 10.2, 'mmol/L', 'abnormal', NOW(), NOW()),
(47, 1, 1307, 2, 'PBG', '餐后血糖', '2026-03-27', 9.6, 'mmol/L', 'normal', NOW(), NOW()),
(48, 1, 1307, 2, 'PBG', '餐后血糖', '2026-03-29', 9.8, 'mmol/L', 'normal', NOW(), NOW()),
-- BMI - 6个月数据
(49, 1, 1307, 2, 'BMI', '体质指数', '2025-10-01', 25.3, 'kg/m²', 'abnormal', NOW(), NOW()),
(50, 1, 1307, 2, 'BMI', '体质指数', '2025-11-01', 25.1, 'kg/m²', 'abnormal', NOW(), NOW()),
(51, 1, 1307, 2, 'BMI', '体质指数', '2025-12-01', 24.8, 'kg/m²', 'abnormal', NOW(), NOW()),
(52, 1, 1307, 2, 'BMI', '体质指数', '2026-01-01', 24.5, 'kg/m²', 'normal', NOW(), NOW()),
(53, 1, 1307, 2, 'BMI', '体质指数', '2026-02-01', 24.2, 'kg/m²', 'normal', NOW(), NOW()),
(54, 1, 1307, 2, 'BMI', '体质指数', '2026-03-01', 24.0, 'kg/m²', 'normal', NOW(), NOW());

-- 李秀英 (1308) - 原发性高血压 指标 (record_id=2, disease_type_id=3)
-- 收缩压 (SBP) - 30天数据
INSERT IGNORE INTO special_disease_indicators (id, record_id, patient_id, disease_type_id, indicator_code, indicator_name, measure_date, value, unit, status, created_at, updated_at) VALUES
(101, 2, 1308, 3, 'SBP', '收缩压', '2026-03-01', 138, 'mmHg', 'normal', NOW(), NOW()),
(102, 2, 1308, 3, 'SBP', '收缩压', '2026-03-02', 142, 'mmHg', 'abnormal', NOW(), NOW()),
(103, 2, 1308, 3, 'SBP', '收缩压', '2026-03-03', 135, 'mmHg', 'normal', NOW(), NOW()),
(104, 2, 1308, 3, 'SBP', '收缩压', '2026-03-04', 140, 'mmHg', 'normal', NOW(), NOW()),
(105, 2, 1308, 3, 'SBP', '收缩压', '2026-03-05', 145, 'mmHg', 'abnormal', NOW(), NOW()),
(106, 2, 1308, 3, 'SBP', '收缩压', '2026-03-06', 132, 'mmHg', 'normal', NOW(), NOW()),
(107, 2, 1308, 3, 'SBP', '收缩压', '2026-03-07', 138, 'mmHg', 'normal', NOW(), NOW()),
(108, 2, 1308, 3, 'SBP', '收缩压', '2026-03-08', 148, 'mmHg', 'abnormal', NOW(), NOW()),
(109, 2, 1308, 3, 'SBP', '收缩压', '2026-03-09', 136, 'mmHg', 'normal', NOW(), NOW()),
(110, 2, 1308, 3, 'SBP', '收缩压', '2026-03-10', 140, 'mmHg', 'normal', NOW(), NOW()),
(111, 2, 1308, 3, 'SBP', '收缩压', '2026-03-11', 144, 'mmHg', 'abnormal', NOW(), NOW()),
(112, 2, 1308, 3, 'SBP', '收缩压', '2026-03-12', 133, 'mmHg', 'normal', NOW(), NOW()),
(113, 2, 1308, 3, 'SBP', '收缩压', '2026-03-13', 139, 'mmHg', 'normal', NOW(), NOW()),
(114, 2, 1308, 3, 'SBP', '收缩压', '2026-03-14', 146, 'mmHg', 'abnormal', NOW(), NOW()),
(115, 2, 1308, 3, 'SBP', '收缩压', '2026-03-15', 134, 'mmHg', 'normal', NOW(), NOW()),
(116, 2, 1308, 3, 'SBP', '收缩压', '2026-03-16', 141, 'mmHg', 'abnormal', NOW(), NOW()),
(117, 2, 1308, 3, 'SBP', '收缩压', '2026-03-17', 137, 'mmHg', 'normal', NOW(), NOW()),
(118, 2, 1308, 3, 'SBP', '收缩压', '2026-03-18', 143, 'mmHg', 'abnormal', NOW(), NOW()),
(119, 2, 1308, 3, 'SBP', '收缩压', '2026-03-19', 135, 'mmHg', 'normal', NOW(), NOW()),
(120, 2, 1308, 3, 'SBP', '收缩压', '2026-03-20', 140, 'mmHg', 'normal', NOW(), NOW()),
(121, 2, 1308, 3, 'SBP', '收缩压', '2026-03-21', 147, 'mmHg', 'abnormal', NOW(), NOW()),
(122, 2, 1308, 3, 'SBP', '收缩压', '2026-03-22', 136, 'mmHg', 'normal', NOW(), NOW()),
(123, 2, 1308, 3, 'SBP', '收缩压', '2026-03-23', 139, 'mmHg', 'normal', NOW(), NOW()),
(124, 2, 1308, 3, 'SBP', '收缩压', '2026-03-24', 142, 'mmHg', 'abnormal', NOW(), NOW()),
(125, 2, 1308, 3, 'SBP', '收缩压', '2026-03-25', 134, 'mmHg', 'normal', NOW(), NOW()),
(126, 2, 1308, 3, 'SBP', '收缩压', '2026-03-26', 138, 'mmHg', 'normal', NOW(), NOW()),
(127, 2, 1308, 3, 'SBP', '收缩压', '2026-03-27', 144, 'mmHg', 'abnormal', NOW(), NOW()),
(128, 2, 1308, 3, 'SBP', '收缩压', '2026-03-28', 136, 'mmHg', 'normal', NOW(), NOW()),
(129, 2, 1308, 3, 'SBP', '收缩压', '2026-03-29', 140, 'mmHg', 'normal', NOW(), NOW()),
(130, 2, 1308, 3, 'SBP', '收缩压', '2026-03-30', 137, 'mmHg', 'normal', NOW(), NOW()),
-- 舒张压 (DBP) - 30天数据
(131, 2, 1308, 3, 'DBP', '舒张压', '2026-03-01', 88, 'mmHg', 'normal', NOW(), NOW()),
(132, 2, 1308, 3, 'DBP', '舒张压', '2026-03-02', 92, 'mmHg', 'abnormal', NOW(), NOW()),
(133, 2, 1308, 3, 'DBP', '舒张压', '2026-03-03', 86, 'mmHg', 'normal', NOW(), NOW()),
(134, 2, 1308, 3, 'DBP', '舒张压', '2026-03-04', 89, 'mmHg', 'normal', NOW(), NOW()),
(135, 2, 1308, 3, 'DBP', '舒张压', '2026-03-05', 94, 'mmHg', 'abnormal', NOW(), NOW()),
(136, 2, 1308, 3, 'DBP', '舒张压', '2026-03-06', 85, 'mmHg', 'normal', NOW(), NOW()),
(137, 2, 1308, 3, 'DBP', '舒张压', '2026-03-07', 88, 'mmHg', 'normal', NOW(), NOW()),
(138, 2, 1308, 3, 'DBP', '舒张压', '2026-03-08', 95, 'mmHg', 'abnormal', NOW(), NOW()),
(139, 2, 1308, 3, 'DBP', '舒张压', '2026-03-09', 84, 'mmHg', 'normal', NOW(), NOW()),
(140, 2, 1308, 3, 'DBP', '舒张压', '2026-03-10', 90, 'mmHg', 'normal', NOW(), NOW()),
(141, 2, 1308, 3, 'DBP', '舒张压', '2026-03-11', 93, 'mmHg', 'abnormal', NOW(), NOW()),
(142, 2, 1308, 3, 'DBP', '舒张压', '2026-03-12', 86, 'mmHg', 'normal', NOW(), NOW()),
(143, 2, 1308, 3, 'DBP', '舒张压', '2026-03-13', 87, 'mmHg', 'normal', NOW(), NOW()),
(144, 2, 1308, 3, 'DBP', '舒张压', '2026-03-14', 91, 'mmHg', 'abnormal', NOW(), NOW()),
(145, 2, 1308, 3, 'DBP', '舒张压', '2026-03-15', 85, 'mmHg', 'normal', NOW(), NOW()),
(146, 2, 1308, 3, 'DBP', '舒张压', '2026-03-16', 89, 'mmHg', 'normal', NOW(), NOW()),
(147, 2, 1308, 3, 'DBP', '舒张压', '2026-03-17', 88, 'mmHg', 'normal', NOW(), NOW()),
(148, 2, 1308, 3, 'DBP', '舒张压', '2026-03-18', 92, 'mmHg', 'abnormal', NOW(), NOW()),
(149, 2, 1308, 3, 'DBP', '舒张压', '2026-03-19', 85, 'mmHg', 'normal', NOW(), NOW()),
(150, 2, 1308, 3, 'DBP', '舒张压', '2026-03-20', 88, 'mmHg', 'normal', NOW(), NOW()),
(151, 2, 1308, 3, 'DBP', '舒张压', '2026-03-21', 94, 'mmHg', 'abnormal', NOW(), NOW()),
(152, 2, 1308, 3, 'DBP', '舒张压', '2026-03-22', 86, 'mmHg', 'normal', NOW(), NOW()),
(153, 2, 1308, 3, 'DBP', '舒张压', '2026-03-23', 87, 'mmHg', 'normal', NOW(), NOW()),
(154, 2, 1308, 3, 'DBP', '舒张压', '2026-03-24', 91, 'mmHg', 'abnormal', NOW(), NOW()),
(155, 2, 1308, 3, 'DBP', '舒张压', '2026-03-25', 84, 'mmHg', 'normal', NOW(), NOW()),
(156, 2, 1308, 3, 'DBP', '舒张压', '2026-03-26', 88, 'mmHg', 'normal', NOW(), NOW()),
(157, 2, 1308, 3, 'DBP', '舒张压', '2026-03-27', 90, 'mmHg', 'normal', NOW(), NOW()),
(158, 2, 1308, 3, 'DBP', '舒张压', '2026-03-28', 86, 'mmHg', 'normal', NOW(), NOW()),
(159, 2, 1308, 3, 'DBP', '舒张压', '2026-03-29', 87, 'mmHg', 'normal', NOW(), NOW()),
(160, 2, 1308, 3, 'DBP', '舒张压', '2026-03-30', 88, 'mmHg', 'normal', NOW(), NOW()),
-- 心率 (HEART_RATE)
(161, 2, 1308, 3, 'HEART_RATE', '心率', '2026-03-01', 76, 'bpm', 'normal', NOW(), NOW()),
(162, 2, 1308, 3, 'HEART_RATE', '心率', '2026-03-05', 78, 'bpm', 'normal', NOW(), NOW()),
(163, 2, 1308, 3, 'HEART_RATE', '心率', '2026-03-10', 74, 'bpm', 'normal', NOW(), NOW()),
(164, 2, 1308, 3, 'HEART_RATE', '心率', '2026-03-15', 80, 'bpm', 'normal', NOW(), NOW()),
(165, 2, 1308, 3, 'HEART_RATE', '心率', '2026-03-20', 77, 'bpm', 'normal', NOW(), NOW()),
(166, 2, 1308, 3, 'HEART_RATE', '心率', '2026-03-25', 75, 'bpm', 'normal', NOW(), NOW()),
(167, 2, 1308, 3, 'HEART_RATE', '心率', '2026-03-30', 78, 'bpm', 'normal', NOW(), NOW());

-- 王德福 (1309) - 冠心病 指标 (record_id=3, disease_type_id=4)
INSERT IGNORE INTO special_disease_indicators (id, record_id, patient_id, disease_type_id, indicator_code, indicator_name, measure_date, value, unit, status, created_at, updated_at) VALUES
(201, 3, 1309, 4, 'LDL', '低密度脂蛋白', '2025-10-01', 3.8, 'mmol/L', 'abnormal', NOW(), NOW()),
(202, 3, 1309, 4, 'LDL', '低密度脂蛋白', '2025-11-01', 3.5, 'mmol/L', 'abnormal', NOW(), NOW()),
(203, 3, 1309, 4, 'LDL', '低密度脂蛋白', '2025-12-01', 3.2, 'mmol/L', 'normal', NOW(), NOW()),
(204, 3, 1309, 4, 'LDL', '低密度脂蛋白', '2026-01-01', 2.9, 'mmol/L', 'normal', NOW(), NOW()),
(205, 3, 1309, 4, 'LDL', '低密度脂蛋白', '2026-02-01', 2.7, 'mmol/L', 'normal', NOW(), NOW()),
(206, 3, 1309, 4, 'LDL', '低密度脂蛋白', '2026-03-01', 2.6, 'mmol/L', 'normal', NOW(), NOW()),
(211, 3, 1309, 4, 'TC', '总胆固醇', '2025-10-01', 5.8, 'mmol/L', 'abnormal', NOW(), NOW()),
(212, 3, 1309, 4, 'TC', '总胆固醇', '2025-11-01', 5.5, 'mmol/L', 'abnormal', NOW(), NOW()),
(213, 3, 1309, 4, 'TC', '总胆固醇', '2025-12-01', 5.1, 'mmol/L', 'normal', NOW(), NOW()),
(214, 3, 1309, 4, 'TC', '总胆固醇', '2026-01-01', 4.8, 'mmol/L', 'normal', NOW(), NOW()),
(215, 3, 1309, 4, 'TC', '总胆固醇', '2026-02-01', 4.5, 'mmol/L', 'normal', NOW(), NOW()),
(216, 3, 1309, 4, 'TC', '总胆固醇', '2026-03-01', 4.3, 'mmol/L', 'normal', NOW(), NOW()),
(221, 3, 1309, 4, 'TG', '甘油三酯', '2025-10-01', 2.1, 'mmol/L', 'abnormal', NOW(), NOW()),
(222, 3, 1309, 4, 'TG', '甘油三酯', '2025-12-01', 1.8, 'mmol/L', 'abnormal', NOW(), NOW()),
(223, 3, 1309, 4, 'TG', '甘油三酯', '2026-02-01', 1.6, 'mmol/L', 'normal', NOW(), NOW()),
(224, 3, 1309, 4, 'TG', '甘油三酯', '2026-03-01', 1.5, 'mmol/L', 'normal', NOW(), NOW());

-- 刘桂兰 (1310) - 脑卒中 指标 (record_id=4, disease_type_id=5)
INSERT IGNORE INTO special_disease_indicators (id, record_id, patient_id, disease_type_id, indicator_code, indicator_name, measure_date, value, unit, status, created_at, updated_at) VALUES
(301, 4, 1310, 5, 'SBP', '收缩压', '2026-03-01', 142, 'mmHg', 'abnormal', NOW(), NOW()),
(302, 4, 1310, 5, 'SBP', '收缩压', '2026-03-05', 138, 'mmHg', 'normal', NOW(), NOW()),
(303, 4, 1310, 5, 'SBP', '收缩压', '2026-03-10', 145, 'mmHg', 'abnormal', NOW(), NOW()),
(304, 4, 1310, 5, 'SBP', '收缩压', '2026-03-15', 140, 'mmHg', 'normal', NOW(), NOW()),
(305, 4, 1310, 5, 'SBP', '收缩压', '2026-03-20', 136, 'mmHg', 'normal', NOW(), NOW()),
(306, 4, 1310, 5, 'SBP', '收缩压', '2026-03-25', 143, 'mmHg', 'abnormal', NOW(), NOW()),
(307, 4, 1310, 5, 'SBP', '收缩压', '2026-03-30', 139, 'mmHg', 'normal', NOW(), NOW()),
(311, 4, 1310, 5, 'NIHSS', 'NIHSS评分', '2026-01-10', 8, '分', 'abnormal', NOW(), NOW()),
(312, 4, 1310, 5, 'NIHSS', 'NIHSS评分', '2026-02-10', 5, '分', 'abnormal', NOW(), NOW()),
(313, 4, 1310, 5, 'NIHSS', 'NIHSS评分', '2026-03-10', 3, '分', 'abnormal', NOW(), NOW());

-- 陈志强 (1311) - COPD 指标 (record_id=5, disease_type_id=6)
INSERT IGNORE INTO special_disease_indicators (id, record_id, patient_id, disease_type_id, indicator_code, indicator_name, measure_date, value, unit, status, created_at, updated_at) VALUES
(401, 5, 1311, 6, 'FEV1', '第一秒用力呼气量', '2025-12-01', 1.8, 'L', 'abnormal', NOW(), NOW()),
(402, 5, 1311, 6, 'FEV1', '第一秒用力呼气量', '2026-01-01', 1.7, 'L', 'abnormal', NOW(), NOW()),
(403, 5, 1311, 6, 'FEV1', '第一秒用力呼气量', '2026-02-01', 1.6, 'L', 'abnormal', NOW(), NOW()),
(404, 5, 1311, 6, 'FEV1', '第一秒用力呼气量', '2026-03-01', 1.7, 'L', 'abnormal', NOW(), NOW()),
(411, 5, 1311, 6, 'FEV1_FVC', 'FEV1/FVC比值', '2025-12-01', 62, '%', 'abnormal', NOW(), NOW()),
(412, 5, 1311, 6, 'FEV1_FVC', 'FEV1/FVC比值', '2026-01-01', 60, '%', 'abnormal', NOW(), NOW()),
(413, 5, 1311, 6, 'FEV1_FVC', 'FEV1/FVC比值', '2026-02-01', 58, '%', 'abnormal', NOW(), NOW()),
(414, 5, 1311, 6, 'FEV1_FVC', 'FEV1/FVC比值', '2026-03-01', 59, '%', 'abnormal', NOW(), NOW()),
(421, 5, 1311, 6, 'CAT_SCORE', 'CAT评分', '2026-01-01', 18, '分', 'abnormal', NOW(), NOW()),
(422, 5, 1311, 6, 'CAT_SCORE', 'CAT评分', '2026-02-01', 16, '分', 'abnormal', NOW(), NOW()),
(423, 5, 1311, 6, 'CAT_SCORE', 'CAT评分', '2026-03-01', 14, '分', 'abnormal', NOW(), NOW());

-- ============================================================
-- Part 4: 问卷模板
-- ============================================================

INSERT IGNORE INTO questionnaire_templates (id, title, description, disease_type, category, version, is_active, created_at, updated_at) VALUES
(1, '糖尿病风险评估问卷', '评估2型糖尿病患者疾病控制情况和并发症风险', 'DIABETES', 'risk_assessment', '1.0', 1, NOW(), NOW()),
(2, '高血压风险评估问卷', '评估高血压患者血压控制情况和靶器官损害风险', 'HYPERTENSION', 'risk_assessment', '1.0', 1, NOW(), NOW()),
(3, '通用健康问卷', '评估患者整体健康状况和生活质量', 'GENERAL', 'health_survey', '1.0', 1, NOW(), NOW());

SET FOREIGN_KEY_CHECKS = 1;
