-- ============================================================================
-- 慢病管理演示数据
-- 生成时间：2026-03-16 09:48
-- 用途： 关联患者记录，生成真实慢病数据
-- ============================================================================

-- 插入慢病记录（关联前100位患者）
-- 为老年患者（65+）分配2-3种慢病
-- 为中年患者（40-65）分配1-2种慢病
-- 为青年患者（<40）分配0-1种慢病

-- 1. 高血压患者（40条）
INSERT INTO chronic_disease_records 
(patient_id, disease_name, disease_category, icd_code, diagnosis_date, diagnosis_hospital, severity, stage, status, risk_score, follow_up_frequency, management_plan, created_at, updated_at)
SELECT 
    p.id,
    '高血压',
    '心血管类',
    'I10-I15',
    (CURRENT_DATE - (random() * 365 * 10))::date,
    CASE (random() % 3)
        WHEN 0 THEN '北京协和医院'
        WHEN 1 THEN '北京阜外心血管病医院'
        ELSE '北京大学第一医院'
    END,
    CASE (random() % 3)
        WHEN 0 THEN 'mild'
        WHEN 1 THEN 'moderate'
        ELSE 'severe'
    END,
    CASE (random() % 3)
        WHEN 0 THEN 'I期'
        WHEN 1 THEN 'II期'
        ELSE 'III期'
    END,
    'active',
    (random() * 30 + 10)::integer,
    30,
    '规律服药，低盐低脂饮食，适量运动，定期监测血压',
    NOW(),
    NOW()
FROM patients p
WHERE p.birth_date <= '1960-01-01'
AND random() < 0.4
LIMIT 40;

-- 2. 2型糖尿病（30条）
INSERT INTO chronic_disease_records 
(patient_id, disease_name, disease_category, icd_code, diagnosis_date, diagnosis_hospital, severity, stage, status, risk_score, follow_up_frequency, management_plan, created_at, updated_at)
SELECT 
    p.id,
    '2型糖尿病',
    '内分泌类',
    'E11-E14',
    (CURRENT_DATE - (random() * 365 * 15))::date,
    CASE (random() % 3)
        WHEN 0 THEN '北京协和医院'
        WHEN 1 THEN '北京大学人民医院'
        ELSE '中日友好医院'
    END,
    CASE (random() % 3)
        WHEN 0 THEN 'mild'
        WHEN 1 THEN 'moderate'
        ELSE 'severe'
    END,
    CASE (random() % 3)
        WHEN 0 THEN '早期'
        WHEN 1 THEN '中期'
        ELSE '晚期'
    END,
    'active',
    (random() * 25 + 15)::integer,
    28,
    '控制饮食，规律运动，监测血糖，按时服药',
    NOW(),
    NOW()
FROM patients p
WHERE p.birth_date <= '1965-01-01'
AND random() < 0.35
LIMIT 30;

-- 3. 冠心病（25条）
INSERT INTO chronic_disease_records 
(patient_id, disease_name, disease_category, icd_code, diagnosis_date, diagnosis_hospital, severity, stage, status, risk_score, follow_up_frequency, management_plan, created_at, updated_at)
SELECT 
    p.id,
    '冠心病',
    '心血管类',
    'I20-I25',
    (CURRENT_DATE - (random() * 365 * 8))::date,
    CASE (random() % 3)
        WHEN 0 THEN '北京阜外心血管病医院'
        WHEN 1 THEN '北京安贞医院'
        ELSE '北京协和医院'
    END,
    CASE (random() % 3)
        WHEN 0 THEN 'mild'
        WHEN 1 THEN 'moderate'
        ELSE 'severe'
    END,
    CASE (random() % 3)
        WHEN 0 THEN '稳定型'
        WHEN 1 THEN '不稳定型'
        ELSE '心肌梗死后'
    END,
    'active',
    (random() * 35 + 20)::integer,
    60,
    '规律服药，避免剧烈运动，定期复查心电图，控制血脂',
    NOW(),
    NOW()
FROM patients p
WHERE p.birth_date <= '1958-01-01'
AND random() < 0.3
LIMIT 25;

-- 4. 脑卒中后遗症（15条）
INSERT INTO chronic_disease_records 
(patient_id, disease_name, disease_category, icd_code, diagnosis_date, diagnosis_hospital, severity, stage, status, risk_score, follow_up_frequency, management_plan, created_at, updated_at)
SELECT 
    p.id,
    '脑卒中后遗症',
    '神经系统类',
    'I60-I69',
    (CURRENT_DATE - (random() * 365 * 3))::date,
    CASE (random() % 3)
        WHEN 0 THEN '北京天坛医院'
        WHEN 1 THEN '北京宣武医院'
        ELSE '北京协和医院'
    END,
    'severe',
    '恢复期',
    'stable',
    (random() * 40 + 30)::integer,
    90,
    '康复训练，规律服药，控制血压血糖，定期复查',
    NOW(),
    NOW()
FROM patients p
WHERE p.birth_date <= '1955-01-01'
AND random() < 0.2
LIMIT 15;

-- 5. 慢性阻塞性肺疾病（COPD）（20条）
INSERT INTO chronic_disease_records 
(patient_id, disease_name, disease_category, icd_code, diagnosis_date, diagnosis_hospital, severity, stage, status, risk_score, follow_up_frequency, management_plan, created_at, updated_at)
SELECT 
    p.id,
    '慢性阻塞性肺疾病',
    '呼吸系统类',
    'J40-J44',
    (CURRENT_DATE - (random() * 365 * 5))::date,
    CASE (random() % 3)
        WHEN 0 THEN '北京朝阳医院'
        WHEN 1 THEN '北京协和医院'
        ELSE '中日友好医院'
    END,
    CASE (random() % 3)
        WHEN 0 THEN 'mild'
        WHEN 1 THEN 'moderate'
        ELSE 'severe'
    END,
    CASE (random() % 3)
        WHEN 0 THEN 'I级'
        WHEN 1 THEN 'II级'
        ELSE 'III级'
    END,
    'active',
    (random() * 30 + 20)::integer,
    45,
    '戒烟，规律用药，呼吸训练，预防感染',
    NOW(),
    NOW()
FROM patients p
WHERE p.birth_date <= '1962-01-01'
AND random() < 0.25
LIMIT 20;

-- 6. 高脂血症（30条）
INSERT INTO chronic_disease_records 
(patient_id, disease_name, disease_category, icd_code, diagnosis_date, diagnosis_hospital, severity, stage, status, risk_score, follow_up_frequency, management_plan, created_at, updated_at)
SELECT 
    p.id,
    '高脂血症',
    '代谢类',
    'E78-E78',
    (CURRENT_DATE - (random() * 365 * 7))::date,
    CASE (random() % 3)
        WHEN 0 THEN '北京协和医院'
        WHEN 1 THEN '北京大学人民医院'
        ELSE '北京朝阳医院'
    END,
    CASE (random() % 3)
        WHEN 0 THEN 'mild'
        WHEN 1 THEN 'moderate'
        ELSE 'severe'
    END,
    '稳定期',
    'active',
    (random() * 20 + 10)::integer,
    60,
    '低脂饮食，规律运动，必要时药物治疗，定期监测血脂',
    NOW(),
    NOW()
FROM patients p
WHERE p.birth_date <= '1970-01-01'
AND random() < 0.3
LIMIT 30;

-- 验证插入结果
SELECT 
    disease_name,
    COUNT(*) as count,
    AVG(risk_score) as avg_risk_score
FROM chronic_disease_records
GROUP BY disease_name
ORDER BY count DESC;

-- 总体统计
SELECT 
    COUNT(*) as total_chronic_records,
    COUNT(DISTINCT patient_id) as unique_patients
FROM chronic_disease_records;
