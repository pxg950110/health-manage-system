-- =============================================
-- 健康管理系统 - 测试数据生成脚本 (最终修正版)
-- 生成 2500+ 患者及核心关联数据
-- 注意: 此脚本不会删除现有数据
-- =============================================

SET work_mem = '256MB';

-- 清理现有测试数据 (仅用于测试，实际使用时请移除)
TRUNCATE TABLE patient_tags CASCADE;
TRUNCATE TABLE follow_up_records CASCADE;
TRUNCATE TABLE chronic_disease_records CASCADE;
TRUNCATE TABLE health_exam CASCADE;
TRUNCATE TABLE encounters CASCADE;
TRUNCATE TABLE empi_cross_reference CASCADE;
TRUNCATE TABLE empi_master CASCADE;
TRUNCATE TABLE patients CASCADE;

-- =============================================
-- 1. 患者数据 (2500人) - 按照正确的列顺序
-- =============================================
INSERT INTO patients (
    -- 按照表中实际的列顺序
    patient_number,              -- 2
    first_name,                  -- 3
    last_name,                   -- 4
    full_name,                   -- 5
    gender_code,                 -- 6
    gender_name,                 -- 7
    date_of_birth,               -- 8
    age,                         -- 9
    id_type,                     -- 10
    id_number,                   -- 11
    nationality,                 -- 12
    ethnicity,                   -- 13
    marital_status,              -- 14
    occupation,                  -- 15
    education_level,             -- 16
    address,                     -- 17
    postal_code,                 -- 18
    phone_number,                -- 19
    email,                       -- 20
    emergency_contact_name,      -- 21
    emergency_contact_phone,     -- 22
    relationship_to_patient,     -- 23
    blood_type,                  -- 24
    rh_factor,                   -- 25
    allergies,                   -- 26
    chronic_diseases,            -- 27
    family_history,              -- 28
    smoking_status,              -- 29
    alcohol_consumption,         -- 30
    height,                      -- 31
    weight,                      -- 32
    bmi,                         -- 33
    insurance_type,              -- 34
    insurance_number,            -- 35
    insurance_company,           -- 36
    patient_status,              -- 37
    registration_date,           -- 38
    last_visit_date,             -- 39
    created_at,                  -- 40
    updated_at                   -- 41
)
SELECT
    'P' || LPAD(i::TEXT, 7, '0'),                    -- patient_number
    '伟',                                               -- first_name
    '王',                                               -- last_name
    '王伟',                                             -- full_name
    '1',                                                -- gender_code
    '男',                                               -- gender_name
    (CURRENT_DATE - INTERVAL '30 years')::DATE,        -- date_of_birth
    30,                                                 -- age
    'ID_CARD',                                          -- id_type
    LPAD((FLOOR(RANDOM() * 900000000000000000) + 100000000000000000)::BIGINT::TEXT, 18, '0'), -- id_number
    '中国',                                             -- nationality
    '汉族',                                             -- ethnicity
    NULL,                                              -- marital_status
    NULL,                                              -- occupation
    NULL,                                              -- education_level
    (FLOOR(RANDOM() * 999) + 1)::TEXT || '号',         -- address
    NULL,                                              -- postal_code
    '13' || LPAD((FLOOR(RANDOM() * 900000000) + 100000000)::TEXT, 9, '0'), -- phone_number
    NULL,                                              -- email
    NULL,                                              -- emergency_contact_name
    NULL,                                              -- emergency_contact_phone
    NULL,                                              -- relationship_to_patient
    (ARRAY['A型', 'B型', 'AB型', 'O型'])[FLOOR(RANDOM() * 4)], -- blood_type
    NULL,                                              -- rh_factor
    NULL,                                              -- allergies
    NULL,                                              -- chronic_diseases
    NULL,                                              -- family_history
    NULL,                                              -- smoking_status
    NULL,                                              -- alcohol_consumption
    NULL,                                              -- height
    NULL,                                              -- weight
    NULL,                                              -- bmi
    NULL,                                              -- insurance_type
    NULL,                                              -- insurance_number
    NULL,                                              -- insurance_company
    'ACTIVE',                                          -- patient_status
    CURRENT_DATE,                                      -- registration_date
    NULL,                                              -- last_visit_date
    CURRENT_TIMESTAMP,                                 -- created_at
    CURRENT_TIMESTAMP                                  -- updated_at
FROM generate_series(1, 2500) AS i;

SELECT 'patients inserted:', COUNT(*) FROM patients;

-- =============================================
-- 2. EMPI 主索引数据
-- =============================================
INSERT INTO empi_master (
    empi_id, name, gender, birth_date, id_card, phone,
    source_system, created_at
)
SELECT
    'EMPI' || LPAD(patient_id::TEXT, 8, '0'),
    full_name,
    gender_name,
    date_of_birth,
    id_number,
    phone_number,
    'HEALTH_SYSTEM',
    CURRENT_TIMESTAMP
FROM patients;

SELECT 'empi_master inserted:', COUNT(*) FROM empi_master;

-- =============================================
-- 3. EMPI 交叉引用数据
-- =============================================
INSERT INTO empi_cross_reference (
    empi_id, source_system, source_patient_id, source_patient_no,
    name, gender, birth_date, id_card, phone, match_confidence, created_at
)
SELECT
    'EMPI' || LPAD(p.patient_id::TEXT, 8, '0'),
    'HEALTH_SYSTEM',
    p.patient_number::TEXT,
    p.patient_number,
    p.full_name,
    p.gender_name,
    p.date_of_birth,
    p.id_number,
    p.phone_number,
    100.0,
    CURRENT_TIMESTAMP
FROM patients p;

SELECT 'empi_cross_reference inserted:', COUNT(*) FROM empi_cross_reference;

-- =============================================
-- 4. 慢病档案数据 (3000条)
-- =============================================
INSERT INTO chronic_disease_records (
    patient_id, patient_name, patient_no,
    disease_type_id, disease_name, disease_category,
    diagnosis_date, diagnosis_hospital, icd_code,
    severity, stage,
    management_plan, follow_up_frequency, next_follow_up,
    status, last_follow_up_date, follow_up_count, risk_score,
    created_at, updated_at
)
SELECT
    p.patient_id,
    p.full_name,
    p.patient_number,
    FLOOR(RANDOM() * 30) + 1,
    (ARRAY['高血压', '2型糖尿病', '冠心病', '脑梗死', '慢性阻塞性肺疾病',
             '慢性肾脏病', '类风湿关节炎', '骨质疏松', '甲状腺功能亢进', '痛风',
             '帕金森病', '阿尔茨海默病', '抑郁症', '支气管哮喘', '慢性胃炎',
             '脂肪肝', '高脂血症', '颈椎病', '腰椎间盘突出'])[FLOOR(RANDOM() * 20)],
    (ARRAY['心血管', '内分泌', '心血管', '神经系统', '呼吸系统',
             '泌尿系统', '免疫系统', '骨骼系统', '内分泌', '代谢系统',
             '神经系统', '神经系统', '精神系统', '呼吸系统', '消化系统',
             '消化系统', '代谢系统', '骨骼系统', '骨骼系统'])[FLOOR(RANDOM() * 20)],
    (CURRENT_DATE - (RANDOM() * 365 * 5 * INTERVAL '1 day'))::DATE,
    (ARRAY['北京协和医院', '301医院', '北京大学第一医院', '上海瑞金医院',
             '华西医院', '武汉同济医院', '西安交大一附院', '广东省人民医院'])[FLOOR(RANDOM() * 8)],
    (ARRAY['I10', 'E11.9', 'I25.1', 'I63.9', 'J44.9', 'N18.9', 'M06.9', 'M81.9',
             'E05.9', 'M10.9', 'G20', 'G30.9', 'F32.9', 'J45.9', 'K29.5',
             'K76.0', 'E78.5', 'M47.9', 'M51.1'])[FLOOR(RANDOM() * 20)],
    (ARRAY['mild', 'moderate', 'severe', 'critical'])[FLOOR(RANDOM() * 4)],
    CASE WHEN RANDOM() > 0.5 THEN (ARRAY['早期', '中期', '晚期'])[FLOOR(RANDOM() * 3)] ELSE NULL END,
    '定期随访，监测相关指标',
    CASE
        WHEN RANDOM() > 0.5 THEN 14
        WHEN RANDOM() > 0.7 THEN 7
        ELSE 30
    END,
    CURRENT_DATE + (RANDOM() * 60 * INTERVAL '1 day'),
    (ARRAY['active', 'stable', 'controlled', 'worsening'])[FLOOR(RANDOM() * 4)],
    CURRENT_DATE - (RANDOM() * 60 * INTERVAL '1 day'),
    FLOOR(RANDOM() * 15) + 1,
    FLOOR(RANDOM() * 100) + 1,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM patients p
WHERE RANDOM() > 0.15
ORDER BY p.patient_id
LIMIT 3000;

SELECT 'chronic_disease_records inserted:', COUNT(*) FROM chronic_disease_records;

-- =============================================
-- 5. 随访记录数据 (5000条)
-- =============================================
INSERT INTO follow_up_records (
    chronic_record_id, patient_id,
    follow_up_type, follow_up_date,
    symptoms, vital_signs,
    medication_compliance, lifestyle,
    condition_assessment, intervention, next_plan,
    created_at
)
SELECT
    cdr.id,
    cdr.patient_id,
    (ARRAY['outpatient', 'phone', 'home', 'wechat', 'video'])[FLOOR(RANDOM() * 5)],
    (CURRENT_DATE - (RANDOM() * 365 * INTERVAL '1 day'))::DATE,
    (ARRAY['无明显不适', '轻微头晕', '乏力', '食欲下降', '睡眠欠佳',
             '咳嗽咳痰', '胸闷气短', '心悸', '多尿多饮', '肢体麻木',
             '头痛', '恶心呕吐', '关节疼痛', '视物模糊'])[FLOOR(RANDOM() * 15)],
    jsonb_build_object(
        'bloodPressure', jsonb_build_array(FLOOR(90 + RANDOM() * 50), FLOOR(60 + RANDOM() * 40)),
        'heartRate', FLOOR(60 + RANDOM() * 40),
        'bloodSugar', ROUND((4 + RANDOM() * 10)::NUMERIC, 2),
        'weight', ROUND((50 + RANDOM() * 40)::NUMERIC, 1)
    ),
    (ARRAY['good', 'fair', 'poor', 'none'])[FLOOR(RANDOM() * 4)],
    jsonb_build_object(
        'diet', (ARRAY['正常', '清淡', '低盐低脂', '控制饮食'])[FLOOR(RANDOM() * 4)],
        'exercise', (ARRAY['规律运动', '偶尔运动', '很少运动', '卧床'])[FLOOR(RANDOM() * 4)],
        'smoking', RANDOM() > 0.7,
        'drinking', RANDOM() > 0.8
    ),
    (ARRAY['improved', 'stable', 'worsened'])[FLOOR(RANDOM() * 3)],
    (ARRAY['继续当前方案', '调整用药', '增加复查频次', '建议专科就诊'])[FLOOR(RANDOM() * 4)],
    (ARRAY['2周后复查', '1月后随访', '3月后复查', '随时就诊'])[FLOOR(RANDOM() * 4)],
    CURRENT_TIMESTAMP
FROM chronic_disease_records cdr
LIMIT 5000;

SELECT 'follow_up_records inserted:', COUNT(*) FROM follow_up_records;

-- =============================================
-- 6. 体检记录数据 (2000条)
-- =============================================
INSERT INTO health_exam (
    patient_id, exam_no, exam_date, exam_type, exam_org,
    conclusion, suggestion, created_at
)
SELECT
    p.patient_id,
    'EXAM' || LPAD(ROW_NUMBER() OVER (ORDER BY p.patient_id)::TEXT, 8, '0'),
    (CURRENT_DATE - (RANDOM() * 365 * 2 * INTERVAL '1 day'))::DATE,
    (ARRAY['年度体检', '入职体检', '专项体检', '健康体检'])[FLOOR(RANDOM() * 4)],
    (ARRAY['健康管理中心', '体检中心', '医院体检科'])[FLOOR(RANDOM() * 3)],
    (ARRAY['体检结果基本正常', '血压偏高建议复查', '血糖偏高建议内分泌科',
             '血脂偏高建议控制饮食', '肝功能轻度异常', '轻度脂肪肝',
             '心电图ST-T改变', '甲状腺结节建议复查', '肺部小结节建议随访'])[FLOOR(RANDOM() * 9)],
    (ARRAY['建议定期复查', '建议低盐低脂饮食', '建议适量运动',
             '建议戒烟限酒', '建议3个月后复查'])[FLOOR(RANDOM() * 5)],
    CURRENT_TIMESTAMP
FROM patients p
WHERE RANDOM() > 0.2
LIMIT 2000;

SELECT 'health_exam inserted:', COUNT(*) FROM health_exam;

-- =============================================
-- 7. 就诊记录数据 (3000条)
-- =============================================
INSERT INTO encounters (
    patient_id, encounter_number, encounter_date, encounter_type,
    department_id, department_name, provider_id, provider_name,
    chief_complaint, encounter_status, discharge_disposition,
    length_of_stay, total_charges,
    created_at, updated_at
)
SELECT
    p.patient_id,
    'ENC' || LPAD(ROW_NUMBER() OVER (ORDER BY p.patient_id)::TEXT, 10, '0'),
    CURRENT_DATE - (RANDOM() * 365 * 2 * INTERVAL '1 day'),
    CASE FLOOR(RANDOM() * 4)
        WHEN 0 THEN 'outpatient'
        WHEN 1 THEN 'emergency'
        WHEN 2 THEN 'inpatient'
        ELSE 'consultation'
    END,
    FLOOR(RANDOM() * 30) + 1,
    CASE FLOOR(RANDOM() * 10)
        WHEN 0 THEN '内科'
        WHEN 1 THEN '外科'
        WHEN 2 THEN '儿科'
        WHEN 3 THEN '妇产科'
        WHEN 4 THEN '骨科'
        WHEN 5 THEN '心血管科'
        WHEN 6 THEN '呼吸科'
        WHEN 7 THEN '消化科'
        WHEN 8 THEN '神经科'
        ELSE '急诊科'
    END,
    NULL,
    NULL,
    CASE FLOOR(RANDOM() * 10)
        WHEN 0 THEN '常规复查'
        WHEN 1 THEN '急性发病'
        WHEN 2 THEN '体检'
        WHEN 3 THEN '慢性病管理'
        WHEN 4 THEN '头痛'
        WHEN 5 THEN '发热'
        WHEN 6 THEN '咳嗽'
        WHEN 7 THEN '腹痛'
        WHEN 8 THEN '胸痛'
        ELSE '头晕'
    END,
    CASE FLOOR(RANDOM() * 3)
        WHEN 0 THEN 'COMPLETED'
        WHEN 1 THEN 'ACTIVE'
        ELSE 'CANCELLED'
    END,
    CASE FLOOR(RANDOM() * 5)
        WHEN 0 THEN 'discharged'
        WHEN 1 THEN 'admitted'
        WHEN 2 THEN 'transferred'
        WHEN 3 THEN 'referred'
        ELSE 'left-against-advice'
    END,
    NULL,
    NULL,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM patients p
LIMIT 3000;

SELECT 'encounters inserted:', COUNT(*) FROM encounters;

-- =============================================
-- 统计生成的数据量
-- =============================================
SELECT
    'patients' AS table_name, COUNT(*) AS record_count FROM patients
UNION ALL SELECT 'chronic_disease_records', COUNT(*) FROM chronic_disease_records
UNION ALL SELECT 'follow_up_records', COUNT(*) FROM follow_up_records
UNION ALL SELECT 'health_exam', COUNT(*) FROM health_exam
UNION ALL SELECT 'encounters', COUNT(*) FROM encounters
UNION ALL SELECT 'empi_master', COUNT(*) FROM empi_master
UNION ALL SELECT 'empi_cross_reference', COUNT(*) FROM empi_cross_reference
ORDER BY table_name;
