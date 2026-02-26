-- =====================================================
-- 健康管理系统 - 全库测试数据
-- Health Management System - Complete Test Data
-- =====================================================

-- 清理现有测试数据 (可选，谨慎使用)
-- DELETE FROM follow_up_records;
-- DELETE FROM chronic_disease_records;
-- DELETE FROM patient_diseases;
-- DELETE FROM outpatient_visits;
-- DELETE FROM lab_tests;
-- DELETE FROM medications;
-- DELETE FROM health_exam_lab_results;
-- DELETE FROM health_exam_exam_results;
-- DELETE FROM health_exam;
-- DELETE FROM patient_tags;
-- DELETE FROM dict_tag_value WHERE tag_id IN (SELECT id FROM dict_tag);
-- DELETE FROM dict_tag WHERE id > 0;

-- =====================================================
-- 1. 部门数据 (Departments)
-- =====================================================
INSERT INTO departments (name, code, description, status, created_at, updated_at) VALUES
('心内科', 'CARDIO', '心血管疾病诊治', 'active', NOW(), NOW()),
('内分泌科', 'ENDO', '内分泌代谢疾病诊治', 'active', NOW(), NOW()),
('呼吸内科', 'RESP', '呼吸系统疾病诊治', 'active', NOW(), NOW()),
('消化内科', 'GASTRO', '消化系统疾病诊治', 'active', NOW(), NOW()),
('神经内科', 'NEURO', '神经系统疾病诊治', 'active', NOW(), NOW()),
('肾内科', 'NEPHRO', '肾脏疾病诊治', 'active', NOW(), NOW()),
('血液科', 'HEME', '血液疾病诊治', 'active', NOW(), NOW()),
('肿瘤科', 'ONCO', '肿瘤疾病诊治', 'active', NOW(), NOW()),
('骨科', 'ORTHO', '骨骼肌肉疾病诊治', 'active', NOW(), NOW()),
('普外科', 'SURG', '普通外科疾病诊治', 'active', NOW(), NOW()),
('妇产科', 'GYNE', '妇产疾病诊治', 'active', NOW(), NOW()),
('儿科', 'PEDIA', '儿童疾病诊治', 'active', NOW(), NOW()),
('眼科', 'OPHTH', '眼科疾病诊治', 'active', NOW(), NOW()),
('耳鼻喉科', 'ENT', '耳鼻喉疾病诊治', 'active', NOW(), NOW()),
('皮肤科', 'DERM', '皮肤疾病诊治', 'active', NOW(), NOW()),
('精神科', 'PSYCH', '精神心理疾病诊治', 'active', NOW(), NOW()),
('康复科', 'REHAB', '康复医学治疗', 'active', NOW(), NOW()),
('急诊科', 'EMERG', '急诊医疗', 'active', NOW(), NOW()),
('重症医学科', 'ICU', '重症监护治疗', 'active', NOW(), NOW()),
('全科医学科', 'GP', '全科医疗服务', 'active', NOW(), NOW()),
('健康管理中心', 'HEALTH', '健康体检与管理', 'active', NOW(), NOW())
ON CONFLICT (code) DO NOTHING;

-- =====================================================
-- 2. 员工数据 (Staff)
-- =====================================================
INSERT INTO sys_staff (name, employee_no, department_id, position, phone, email, status, created_at, updated_at) VALUES
('张医生', 'DOC001', 1, '主任医师', '13800001001', 'zhang.doctor@health.com', 'active', NOW(), NOW()),
('李医生', 'DOC002', 2, '副主任医师', '13800001002', 'li.doctor@health.com', 'active', NOW(), NOW()),
('王医生', 'DOC003', 3, '主治医师', '13800001003', 'wang.doctor@health.com', 'active', NOW(), NOW()),
('刘医生', 'DOC004', 4, '医师', '13800001004', 'liu.doctor@health.com', 'active', NOW(), NOW()),
('陈医生', 'DOC005', 1, '主治医师', '13800001005', 'chen.doctor@health.com', 'active', NOW(), NOW()),
('赵护士长', 'NUR001', 1, '护士长', '13800002001', 'zhao.nurse@health.com', 'active', NOW(), NOW()),
('孙护士', 'NUR002', 2, '主管护师', '13800002002', 'sun.nurse@health.com', 'active', NOW(), NOW()),
('周护士', 'NUR003', 3, '护师', '13800002003', 'zhou.nurse@health.com', 'active', NOW(), NOW())
ON CONFLICT (employee_no) DO NOTHING;

-- =====================================================
-- 3. 疾病类型数据 (Disease Types)
-- =====================================================
INSERT INTO disease_types (name, code, category, description, severity_levels, is_chronic, status, created_at, updated_at) VALUES
('高血压', 'HTN', '循环系统', '动脉血压持续升高', '["mild", "moderate", "severe"]', true, 'active', NOW(), NOW()),
('糖尿病', 'DM', '内分泌系统', '胰岛素分泌缺陷或抵抗', '["type1", "type2", "gestational"]', true, 'active', NOW(), NOW()),
('冠心病', 'CAD', '循环系统', '冠状动脉粥样硬化性心脏病', '["stable", "unstable"]', true, 'active', NOW(), NOW()),
('脑卒中', 'STROKE', '神经系统', '急性脑血管意外', '["ischemic", "hemorrhagic"]', true, 'active', NOW(), NOW()),
('慢性阻塞性肺病', 'COPD', '呼吸系统', '慢性气流受限疾病', '["mild", "moderate", "severe", "very_severe"]', true, 'active', NOW(), NOW()),
('哮喘', 'ASTHMA', '呼吸系统', '气道慢性炎症性疾病', '["mild", "moderate", "severe"]', true, 'active', NOW(), NOW()),
('慢性肾病', 'CKD', '泌尿系统', '肾功能进行性减退', '["stage1", "stage2", "stage3", "stage4", "stage5"]', true, 'active', NOW(), NOW()),
('骨质疏松', 'OSTEO', '骨骼系统', '骨量减少、骨微结构破坏', '["mild", "moderate", "severe"]', true, 'active', NOW(), NOW()),
('类风湿关节炎', 'RA', '免疫系统', '慢性系统性自身免疫疾病', '["mild", "moderate", "severe"]', true, 'active', NOW(), NOW()),
('抑郁症', 'DEPRESSION', '精神系统', '常见精神障碍', '["mild", "moderate", "severe"]', true, 'active', NOW(), NOW()),
('阿尔茨海默病', 'ALZHEIMER', '神经系统', '神经退行性疾病', '["mild", "moderate", "severe"]', true, 'active', NOW(), NOW()),
('肝硬化', 'CIRRHOSIS', '消化系统', '肝脏慢性纤维化', '["compensated", "decompensated"]', true, 'active', NOW(), NOW()),
('慢性胃炎', 'GASTRITIS', '消化系统', '胃黏膜慢性炎症', '["superficial", "atrophic"]', true, 'active', NOW(), NOW()),
('甲亢', 'HYPERTHYROID', '内分泌系统', '甲状腺功能亢进', '["mild", "moderate", "severe"]', true, 'active', NOW(), NOW()),
('甲减', 'HYPOTHYROID', '内分泌系统', '甲状腺功能减退', '["mild", "moderate", "severe"]', true, 'active', NOW(), NOW()),
('心衰', 'HF', '循环系统', '心力衰竭', '["nyha1", "nyha2", "nyha3", "nyha4"]', true, 'active', NOW(), NOW()),
('房颤', 'AF', '循环系统', '心房颤动', '["paroxysmal", "persistent", "permanent"]', true, 'active', NOW(), NOW()),
('痛风', 'GOUT', '代谢系统', '尿酸代谢异常', '["asymptomatic", "acute", "chronic"]', true, 'active', NOW(), NOW())
ON CONFLICT (code) DO NOTHING;

-- =====================================================
-- 4. 慢性病记录 (Chronic Disease Records)
-- 为部分患者添加慢性病记录
-- =====================================================
INSERT INTO chronic_disease_records (patient_id, disease_name, diagnosis_date, diagnosis_hospital, severity, stage, management_plan, follow_up_frequency, next_follow_up, follow_up_count, status, created_at, updated_at)
SELECT
    p.id,
    '高血压',
    '2023-01-15',
    '市第一医院',
    'moderate',
    NULL,
    '["低盐饮食", "规律服药", "定期监测血压"]',
    30,
    CURRENT_DATE + INTERVAL '7 days',
    5,
    'active',
    NOW(),
    NOW()
FROM patients p
WHERE p.id % 10 = 1 AND p.id <= 100
UNION ALL
SELECT
    p.id,
    '糖尿病',
    '2022-06-20',
    '市第二医院',
    'moderate',
    'type2',
    '["控制饮食", "规律运动", "口服降糖药"]',
    30,
    CURRENT_DATE + INTERVAL '10 days',
    8,
    'active',
    NOW(),
    NOW()
FROM patients p
WHERE p.id % 10 = 2 AND p.id <= 100
UNION ALL
SELECT
    p.id,
    '冠心病',
    '2021-09-10',
    '心血管医院',
    'stable',
    NULL,
    '["规律服药", "避免劳累", "定期复查"]',
    60,
    CURRENT_DATE + INTERVAL '30 days',
    12,
    'stable',
    NOW(),
    NOW()
FROM patients p
WHERE p.id % 10 = 3 AND p.id <= 100
UNION ALL
SELECT
    p.id,
    '慢性阻塞性肺病',
    '2020-03-25',
    '呼吸病医院',
    'moderate',
    'moderate',
    '["戒烟", "呼吸功能锻炼", "接种流感疫苗"]',
    90,
    CURRENT_DATE + INTERVAL '45 days',
    15,
    'active',
    NOW(),
    NOW()
FROM patients p
WHERE p.id % 10 = 4 AND p.id <= 100
UNION ALL
SELECT
    p.id,
    '糖尿病',
    '2023-05-12',
    '内分泌医院',
    'mild',
    'type2',
    '["饮食控制", "运动治疗", "血糖监测"]',
    30,
    CURRENT_DATE + INTERVAL '14 days',
    3,
    'controlled',
    NOW(),
    NOW()
FROM patients p
WHERE p.id % 10 = 5 AND p.id <= 100;

-- =====================================================
-- 5. 随访记录 (Follow-up Records)
-- 为慢性病患者添加随访记录
-- =====================================================
INSERT INTO follow_up_records (patient_id, chronic_record_id, follow_up_date, follow_up_type, symptoms, vital_signs, medication_compliance, lifestyle, lab_results, condition_assessment, intervention, next_plan, created_at, updated_at)
SELECT
    c.patient_id,
    c.id,
    CURRENT_DATE - INTERVAL '30 days',
    '门诊随访',
    '["偶有头晕"]',
    '["血压:135/85mmHg", "心率:78次/分"]',
    'good',
    '["规律运动", "低盐饮食"]',
    '["血压控制良好"]',
    'stable',
    '["继续当前治疗方案"]',
    '["一月后复查"]',
    NOW(),
    NOW()
FROM chronic_disease_records c
WHERE c.disease_name = '高血压' AND c.patient_id <= 50
UNION ALL
SELECT
    c.patient_id,
    c.id,
    CURRENT_DATE - INTERVAL '20 days',
    '电话随访',
    '["无特殊不适"]',
    '["空腹血糖:6.8mmol/L"]',
    'good',
    '["控制饮食", "适量运动"]',
    '["血糖稳定"]',
    'controlled',
    '["继续当前治疗"]',
    '["两周后复查血糖"]',
    NOW(),
    NOW()
FROM chronic_disease_records c
WHERE c.disease_name = '糖尿病' AND c.patient_id <= 50
UNION ALL
SELECT
    c.patient_id,
    c.id,
    CURRENT_DATE - INTERVAL '15 days',
    '门诊随访',
    '["活动后胸闷"]',
    '["血压:120/70mmHg", "心率:72次/分"]',
    'fair',
    '["注意休息", "避免剧烈运动"]',
    '["心电图正常"]',
    'stable',
    '["调整用药剂量"]',
    '["两周后复查"]',
    NOW(),
    NOW()
FROM chronic_disease_records c
WHERE c.disease_name = '冠心病' AND c.patient_id <= 50;

-- =====================================================
-- 6. 门诊记录 (Outpatient Visits)
-- =====================================================
INSERT INTO outpatient_visits (patient_id, visit_date, department, chief_complaint, diagnosis, treatment, doctor_id, status, created_at, updated_at)
SELECT
    p.id,
    CURRENT_DATE - INTERVAL '60 days',
    '心内科',
    '头晕、头痛1周',
    '["高血压病"]',
    '["降压药物治疗", "生活方式指导"]',
    1,
    'completed',
    NOW(),
    NOW()
FROM patients p
WHERE p.id % 15 = 1 AND p.id <= 100
UNION ALL
SELECT
    p.id,
    CURRENT_DATE - INTERVAL '45 days',
    '内分泌科',
    '多饮、多尿、体重下降',
    '["2型糖尿病"]',
    '["降糖药物治疗", '糖尿病饮食教育']',
    2,
    'completed',
    NOW(),
    NOW()
FROM patients p
WHERE p.id % 15 = 2 AND p.id <= 100
UNION ALL
SELECT
    p.id,
    CURRENT_DATE - INTERVAL '30 days',
    '呼吸内科',
    '咳嗽、咳痰、气促',
    '["急性支气管炎"]',
    '["抗感染治疗", '祛痰治疗']',
    3,
    'completed',
    NOW(),
    NOW()
FROM patients p
WHERE p.id % 15 = 3 AND p.id <= 100
UNION ALL
SELECT
    p.id,
    CURRENT_DATE - INTERVAL '15 days',
    '全科医学科',
    '常规体检咨询',
    '["健康"]',
    '["健康指导"]',
    NULL,
    'completed',
    NOW(),
    NOW()
FROM patients p
WHERE p.id % 15 = 4 AND p.id <= 100;

-- =====================================================
-- 7. 检验记录 (Lab Tests)
-- =====================================================
INSERT INTO lab_tests (patient_id, test_date, test_type, test_name, results, reference_range, is_abnormal, doctor_id, status, created_at, updated_at)
SELECT
    p.id,
    CURRENT_DATE - INTERVAL '30 days',
    '血液常规',
    '血常规',
    '["WBC:6.5×10^9/L", "RBC:4.5×10^12/L", "HGB:135g/L", "PLT:220×10^9/L"]',
    '["WBC:4-10×10^9/L", "RBC:4-5.5×10^12/L", "HGB:120-160g/L", "PLT:100-300×10^9/L"]',
    false,
    1,
    'completed',
    NOW(),
    NOW()
FROM patients p
WHERE p.id % 20 = 1 AND p.id <= 100
UNION ALL
SELECT
    p.id,
    CURRENT_DATE - INTERVAL '25 days',
    '生化检查',
    '空腹血糖',
    '["血糖:7.2mmol/L"]',
    '["3.9-6.1mmol/L"]',
    true,
    2,
    'completed',
    NOW(),
    NOW()
FROM patients p
WHERE p.id % 20 = 2 AND p.id <= 100
UNION ALL
SELECT
    p.id,
    CURRENT_DATE - INTERVAL '20 days',
    '生化检查',
    '肝肾功能',
    '["ALT:25U/L", "AST:22U/L", "BUN:5.2mmol/L", "Cr:85μmol/L"]',
    '["ALT:0-40U/L", "AST:0-40U/L", "BUN:2.9-8.2mmol/L", "Cr:44-133μmol/L"]',
    false,
    1,
    'completed',
    NOW(),
    NOW()
FROM patients p
WHERE p.id % 20 = 3 AND p.id <= 100
UNION ALL
SELECT
    p.id,
    CURRENT_DATE - INTERVAL '15 days',
    '血脂检测',
    '血脂四项',
    '["TC:5.8mmol/L", "TG:1.8mmol/L", "LDL-C:3.6mmol/L", "HDL-C:1.1mmol/L"]',
    '["TC:<5.18mmol/L", "TG:<1.7mmol/L", "LDL-C:<3.37mmol/L", "HDL-C:>1.04mmol/L"]',
    true,
    2,
    'completed',
    NOW(),
    NOW()
FROM patients p
WHERE p.id % 20 = 4 AND p.id <= 100;

-- =====================================================
-- 8. 药物记录 (Medications)
-- =====================================================
INSERT INTO medications (patient_id, medication_name, dosage, frequency, start_date, end_date, prescribed_by, status, created_at, updated_at)
SELECT
    p.id,
    '氨氯地平片',
    '5mg',
    '每日一次',
    CURRENT_DATE - INTERVAL '90 days',
    CURRENT_DATE + INTERVAL '30 days',
    1,
    'active',
    NOW(),
    NOW()
FROM patients p
WHERE p.id % 25 = 1 AND p.id <= 100
UNION ALL
SELECT
    p.id,
    '二甲双胍缓释片',
    '500mg',
    '每日两次',
    CURRENT_DATE - INTERVAL '60 days',
    NULL,
    2,
    'active',
    NOW(),
    NOW()
FROM patients p
WHERE p.id % 25 = 2 AND p.id <= 100
UNION ALL
SELECT
    p.id,
    '阿司匹林肠溶片',
    '100mg',
    '每日一次',
    CURRENT_DATE - INTERVAL '120 days',
    NULL,
    1,
    'active',
    NOW(),
    NOW()
FROM patients p
WHERE p.id % 25 = 3 AND p.id <= 100
UNION ALL
SELECT
    p.id,
    '阿托伐他汀钙片',
    '20mg',
    '每晚一次',
    CURRENT_DATE - INTERVAL '45 days',
    NULL,
    2,
    'active',
    NOW(),
    NOW()
FROM patients p
WHERE p.id % 25 = 4 AND p.id <= 100;

-- =====================================================
-- 9. 患者疾病关联 (Patient Diseases)
-- =====================================================
INSERT INTO patient_diseases (patient_id, disease_name, diagnosis_date, status, notes, created_at, updated_at)
SELECT
    p.id,
    '高血压',
    '2023-01-15',
    'active',
    '需要长期随访管理',
    NOW(),
    NOW()
FROM patients p
WHERE p.id % 20 = 1 AND p.id <= 100
UNION ALL
SELECT
    p.id,
    '糖尿病',
    '2022-06-20',
    'active',
    '规律服药，血糖控制良好',
    NOW(),
    NOW()
FROM patients p
WHERE p.id % 20 = 2 AND p.id <= 100
UNION ALL
SELECT
    p.id,
    '冠心病',
    '2021-09-10',
    'stable',
    '定期复查',
    NOW(),
    NOW()
FROM patients p
WHERE p.id % 20 = 3 AND p.id <= 100
UNION ALL
SELECT
    p.id,
    '慢性阻塞性肺病',
    '2020-03-25',
    'active',
    '避免感冒，坚持呼吸功能锻炼',
    NOW(),
    NOW()
FROM patients p
WHERE p.id % 20 = 4 AND p.id <= 100;

-- =====================================================
-- 10. 患者标签 (Patient Tags)
-- =====================================================
-- 首先创建标签分类
INSERT INTO dict_tag_category (category_name, category_code, description, status, created_at, updated_at) VALUES
('疾病状态', 'DISEASE_STATUS', '患者疾病状态标签', 1, NOW(), NOW()),
('风险等级', 'RISK_LEVEL', '患者风险等级标签', 1, NOW(), NOW()),
('健康管理', 'HEALTH_MGMT', '健康管理相关标签', 1, NOW(), NOW()),
('特殊人群', 'SPECIAL_GROUP', '特殊人群标签', 1, NOW(), NOW())
ON CONFLICT (category_code) DO NOTHING;

-- 创建标签
INSERT INTO dict_tag (tag_name, tag_code, category_id, description, color, status, created_at, updated_at) VALUES
('高血压患者', 'HTN_PATIENT', 1, '高血压疾病患者', '#FF6B6B', 1, NOW(), NOW()),
('糖尿病患者', 'DM_PATIENT', 1, '糖尿病疾病患者', '#4ECDC4', 1, NOW(), NOW()),
('冠心病患者', 'CAD_PATIENT', 1, '冠心病疾病患者', '#95E1D3', 1, NOW(), NOW()),
('高危人群', 'HIGH_RISK', 2, '高风险患者人群', '#FFD93D', 1, NOW(), NOW()),
('慢病患者', 'CHRONIC', 1, '慢性病患者', '#6BCB77', 1, NOW(), NOW()),
('VIP患者', 'VIP', 3, 'VIP贵宾患者', '#A8E6CF', 1, NOW(), NOW()),
('定期随访', 'FOLLOW_UP', 3, '需要定期随访', '#FFD3B6', 1, NOW(), NOW()),
('老年人', 'ELDERLY', 4, '老年患者', '#D4A5A5', 1, NOW(), NOW()),
('孕产妇', 'PREGNANT', 4, '孕产妇人群', '#FF8B94', 1, NOW(), NOW()),
('体检人群', 'HEALTH_CHECK', 3, '健康体检人群', '#C7CEEA', 1, NOW(), NOW())
ON CONFLICT (tag_code) DO NOTHING;

-- 为患者添加标签
INSERT INTO patient_tags (patient_id, tag_id, assigned_by, assigned_date, notes, created_at, updated_at)
SELECT
    p.id,
    1, -- 高血压患者
    1, -- 张医生
    CURRENT_DATE,
    '系统自动生成',
    NOW(),
    NOW()
FROM patients p
WHERE p.id % 20 = 1 AND p.id <= 100
UNION ALL
SELECT
    p.id,
    2, -- 糖尿病患者
    2,
    CURRENT_DATE,
    '系统自动生成',
    NOW(),
    NOW()
FROM patients p
WHERE p.id % 20 = 2 AND p.id <= 100
UNION ALL
SELECT
    p.id,
    5, -- 慢病患者
    1,
    CURRENT_DATE,
    '系统自动生成',
    NOW(),
    NOW()
FROM patients p
WHERE p.id % 15 = 1 AND p.id <= 100
UNION ALL
SELECT
    p.id,
    4, -- 高危人群
    2,
    CURRENT_DATE,
    '系统自动生成',
    NOW(),
    NOW()
FROM patients p
WHERE p.id % 30 = 1 AND p.id <= 100
UNION ALL
SELECT
    p.id,
    8, -- 老年人
    1,
    CURRENT_DATE,
    '系统自动生成',
    NOW(),
    NOW()
FROM patients p
WHERE p.age >= 60 AND p.id <= 100;

-- =====================================================
-- 11. 健康体检记录 (Health Exam)
-- =====================================================
INSERT INTO health_exam (patient_id, exam_date, exam_type, exam_hospital, overall_status, created_at, updated_at)
SELECT
    p.id,
    CURRENT_DATE - INTERVAL '180 days',
    '年度体检',
    '健康管理中心',
    'completed',
    NOW(),
    NOW()
FROM patients p
WHERE p.id % 10 = 1 AND p.id <= 100;

-- 添加体检结果
INSERT INTO health_exam_lab_results (health_exam_id, test_name, test_value, reference_range, is_abnormal, unit, created_at, updated_at)
SELECT
    he.id,
    '血红蛋白',
    '135',
    '120-160',
    false,
    'g/L',
    NOW(),
    NOW()
FROM health_exam he
WHERE he.id % 3 = 1
UNION ALL
SELECT
    he.id,
    '空腹血糖',
    '6.8',
    '3.9-6.1',
    true,
    'mmol/L',
    NOW(),
    NOW()
FROM health_exam he
WHERE he.id % 3 = 2
UNION ALL
SELECT
    he.id,
    '总胆固醇',
    '5.8',
    '<5.18',
    true,
    'mmol/L',
    NOW(),
    NOW()
FROM health_exam he
WHERE he.id % 3 = 0;

-- =====================================================
-- 统计信息查询
-- =====================================================
-- 查看各表记录数
DO $$
DECLARE
    table_count TEXT;
BEGIN
    RAISE NOTICE '========================================';
    RAISE NOTICE '测试数据统计 / Test Data Statistics';
    RAISE NOTICE '========================================';

    FOR table_count IN
        SELECT 'patients: ' || COUNT(*) FROM patients
        UNION ALL
        SELECT 'chronic_disease_records: ' || COUNT(*) FROM chronic_disease_records
        UNION ALL
        SELECT 'follow_up_records: ' || COUNT(*) FROM follow_up_records
        UNION ALL
        SELECT 'outpatient_visits: ' || COUNT(*) FROM outpatient_visits
        UNION ALL
        SELECT 'lab_tests: ' || COUNT(*) FROM lab_tests
        UNION ALL
        SELECT 'medications: ' || COUNT(*) FROM medications
        UNION ALL
        SELECT 'patient_diseases: ' || COUNT(*) FROM patient_diseases
        UNION ALL
        SELECT 'patient_tags: ' || COUNT(*) FROM patient_tags
        UNION ALL
        SELECT 'health_exam: ' || COUNT(*) FROM health_exam
        UNION ALL
        SELECT 'departments: ' || COUNT(*) FROM departments
        UNION ALL
        SELECT 'sys_staff: ' || COUNT(*) FROM sys_staff
        UNION ALL
        SELECT 'disease_types: ' || COUNT(*) FROM disease_types
    LOOP
        RAISE NOTICE '%', table_count;
    END LOOP;

    RAISE NOTICE '========================================';
END $$;
