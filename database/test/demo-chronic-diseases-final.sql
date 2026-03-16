-- 最简单版本：直接插入数据
-- 为前80个患者各插入2条慢病记录，后20个患者各插入1条慢病记录

-- 前80个患者（2条/人）
INSERT INTO chronic_disease_records
(patient_id, patient_no, patient_name, disease_name, disease_category, icd_code, diagnosis_date, diagnosis_hospital, severity, stage, status, risk_score, follow_up_frequency, management_plan, created_at, updated_at)
SELECT
    p.id,
    p.patient_no,
    p.name,
    (ARRAY['高血压', '2型糖尿病', '冠心病', '脑卒中后遗症', '慢性阻塞性肺疾病', '高脂血症', '支气管哮喘', '骨质疏松', '甲状腺功能减退', '慢性肾脏病'])[floor(random() * 10 + 1)],
    (ARRAY['心血管类', '内分泌类', '呼吸系统类', '代谢类', '骨骼系统类'])[floor(random() * 5 + 1)],
    (ARRAY['I10', 'E11', 'I20', 'I60', 'J40', 'E78', 'J45', 'M80', 'E00', 'N18'])[floor(random() * 10 + 1)],
    CURRENT_DATE - floor(random() * 1825)::integer,
    '北京协和医院',
    (ARRAY['mild', 'moderate', 'severe'])[floor(random() * 3 + 1)],
    (ARRAY['I期', 'II期', '稳定期'])[floor(random() * 3 + 1)],
    (ARRAY['active', 'stable', 'controlled'])[floor(random() * 3 + 1)],
    floor(random() * 40 + 10),
    30,
    '规律服药，定期复查',
    NOW(),
    NOW()
FROM patients p
WHERE p.patient_no LIKE 'P2026%'
ORDER BY p.id
LIMIT 80;

-- 后20个患者（1条/人）
INSERT INTO chronic_disease_records
(patient_id, patient_no, patient_name, disease_name, disease_category, icd_code, diagnosis_date, diagnosis_hospital, severity, stage, status, risk_score, follow_up_frequency, management_plan, created_at, updated_at)
SELECT
    p.id,
    p.patient_no,
    p.name,
    (ARRAY['高血压', '2型糖尿病', '高脂血症'])[floor(random() * 3 + 1)],
    (ARRAY['心血管类', '内分泌类', '代谢类'])[floor(random() * 3 + 1)],
    (ARRAY['I10', 'E11', 'E78'])[floor(random() * 3 + 1)],
    CURRENT_DATE - floor(random() * 1825)::integer,
    '北京大学人民医院',
    'mild',
    '稳定期',
    'stable',
    floor(random() * 20 + 10),
    60,
    '控制饮食，适量运动',
    NOW(),
    NOW()
FROM patients p
WHERE p.patient_no LIKE 'P2026%'
ORDER BY p.id DESC
LIMIT 20;

-- 验证结果
SELECT COUNT(*) as total_records, COUNT(DISTINCT patient_id) as unique_patients FROM chronic_disease_records;
SELECT patient_no, patient_name, disease_name FROM chronic_disease_records LIMIT 10;
