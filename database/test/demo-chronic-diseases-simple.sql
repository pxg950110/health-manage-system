-- 简化版：直接为100位患者生成慢病记录
INSERT INTO chronic_disease_records
(patient_id, patient_no, patient_name, disease_name, disease_category, icd_code, diagnosis_date, diagnosis_hospital, severity, stage, status, risk_score, follow_up_frequency, management_plan, created_at, updated_at)
SELECT
    p.id,
    p.patient_no,
    p.name,
    CASE floor(random() * 10)
        WHEN 0 THEN '高血压'
        WHEN 1 THEN '2型糖尿病'
        WHEN 2 THEN '冠心病'
        WHEN 3 THEN '脑卒中后遗症'
        WHEN 4 THEN '慢性阻塞性肺疾病'
        WHEN 5 THEN '高脂血症'
        WHEN 6 THEN '支气管哮喘'
        WHEN 7 THEN '骨质疏松'
        WHEN 8 THEN '甲状腺功能减退'
        ELSE '慢性肾脏病'
    END,
    CASE floor(random() * 10)
        WHEN 0 THEN '心血管类'
        WHEN 1 THEN '内分泌类'
        WHEN 2 THEN '心血管类'
        WHEN 3 THEN '神经系统类'
        WHEN 4 THEN '呼吸系统类'
        WHEN 5 THEN '代谢类'
        WHEN 6 THEN '呼吸系统类'
        WHEN 7 THEN '骨骼系统类'
        WHEN 8 THEN '内分泌类'
        ELSE '泌尿系统类'
    END,
    CASE floor(random() * 10)
        WHEN 0 THEN 'I10-I15'
        WHEN 1 THEN 'E11-E14'
        WHEN 2 THEN 'I20-I25'
        WHEN 3 THEN 'I60-I69'
        WHEN 4 THEN 'J40-J44'
        WHEN 5 THEN 'E78'
        WHEN 6 THEN 'J45-J46'
        WHEN 7 THEN 'M80-M82'
        WHEN 8 THEN 'E00-E07'
        ELSE 'N18-N19'
    END,
    CURRENT_DATE - floor(random() * 365 * 5)::integer,
    CASE floor(random() * 8)
        WHEN 0 THEN '北京协和医院'
        WHEN 1 THEN '北京阜外心血管病医院'
        WHEN 2 THEN '北京大学人民医院'
        WHEN 3 THEN '中日友好医院'
        WHEN 4 THEN '北京朝阳医院'
        WHEN 5 THEN '北京天坛医院'
        WHEN 6 THEN '北京宣武医院'
        ELSE '北京安贞医院'
    END,
    CASE floor(random() * 3)
        WHEN 0 THEN 'mild'
        WHEN 1 THEN 'moderate'
        ELSE 'severe'
    END,
    CASE floor(random() * 3)
        WHEN 0 THEN 'I期'
        WHEN 1 THEN 'II期'
        ELSE 'III期'
    END,
    CASE floor(random() * 3)
        WHEN 0 THEN 'active'
        WHEN 1 THEN 'stable'
        ELSE 'controlled'
    END,
    floor(random() * 40 + 10)::integer,
    CASE floor(random() * 4)
        WHEN 0 THEN 30
        WHEN 1 THEN 45
        WHEN 2 THEN 60
        ELSE 90
    END,
    '规律服药，定期复查，健康生活',
    NOW(),
    NOW()
FROM patients p
WHERE p.patient_no LIKE 'P2026%'
-- 每个患者生成1-3条慢病记录
CROSS JOIN generate_series(1, floor(random() * 3 + 1)::integer)
WHERE random() < 0.7;  -- 70%的患者有慢病

-- 验证结果
SELECT COUNT(*) as total_records, COUNT(DISTINCT patient_id) as unique_patients FROM chronic_disease_records;
