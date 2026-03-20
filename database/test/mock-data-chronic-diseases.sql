-- ============================================================================
-- 专病管理系统 - Mock数据生成脚本
-- 创建日期: 2026-03-20
-- 数据库: PostgreSQL
-- 包含13种专病，总计195条测试数据
-- ============================================================================

-- 设置数据库连接
SET client_encoding = 'UTF8';
SET timezone = 'Asia/Shanghai';

-- ============================================================================
-- 第一部分：专病组件配置数据
-- ============================================================================

-- 1. 脑卒中 (stroke)
INSERT INTO specialized_disease_configs (
    disease_code, disease_name, category, clinical_guideline,
    follow_up_frequency, assessment_scales,
    components, created_at, updated_at
) VALUES (
    'STROKE',
    '脑卒中',
    '神经系统疾病',
    '中国急性缺血性脑卒中诊治指南2023',
    '每周',
    '["NIHSS", "mRS", "BARTHEL", "FUGL_MEYER"]',
    '{"neuro_assessment": true, "rehab_monitor": true, "thrombolysis_tracking": true}'::jsonb,
    NOW(),
    NOW()
) ON CONFLICT (disease_code) DO NOTHING;

-- 2. 慢阻肺 (copd)
INSERT INTO specialized_disease_configs (
    disease_code, disease_name, category, clinical_guideline,
    follow_up_frequency, assessment_scales,
    components, created_at, updated_at
) VALUES (
    'COPD',
    '慢性阻塞性肺疾病',
    '呼吸系统疾病',
    '慢性阻塞性肺疾病诊治指南2023修订版',
    '每两周',
    '["CAT", "mMRC", "FEV1_MONITOR", "GOLD_GRADE"]',
    '{"lung_function": true, "symptom_tracking": true, "exacerbation_monitor": true}'::jsonb,
    NOW(),
    NOW()
) ON CONFLICT (disease_code) DO NOTHING;

-- 3. 高脂血症 (hyperlipidemia)
INSERT INTO specialized_disease_configs (
    disease_code, disease_name, category, clinical_guideline,
    follow_up_frequency, assessment_scales,
    components, created_at, updated_at
) VALUES (
    'HYPERLIPIDEMIA',
    '高脂血症',
    '代谢性疾病',
    '中国成人血脂异常防治指南2023修订版',
    '每月',
    '["LIPID_PROFILE", "CV_RISK"]',
    '{"lipid_monitoring": true, "risk_assessment": true, "diet_tracking": true}'::jsonb,
    NOW(),
    NOW()
) ON CONFLICT (disease_code) DO NOTHING;

-- 4. 痛风 (gout)
INSERT INTO specialized_disease_configs (
    disease_code, disease_name, category, clinical_guideline,
    follow_up_frequency, assessment_scales,
    components, created_at, updated_at
) VALUES (
    'GOUT',
    '痛风',
    '风湿免疫性疾病',
    '中国高尿酸血症与痛风诊疗指南2023',
    '每两周',
    '["URIC_ACID", "ATTACK_TRACKING", "TOPI_ASSESSMENT"]',
    '{"urate_monitoring": true, "flare_tracking": true, "joint_assessment": true}'::jsonb,
    NOW(),
    NOW()
) ON CONFLICT (disease_code) DO NOTHING;

-- 5. 哮喘 (asthma)
INSERT INTO specialized_disease_configs (
    disease_code, disease_name, category, clinical_guideline,
    follow_up_frequency, assessment_scales,
    components, created_at, updated_at
) VALUES (
    'ASTHMA',
    '支气管哮喘',
    '呼吸系统疾病',
    '支气管哮喘防治指南2023修订版',
    '每周',
    '["ACT", "PEF_MONITOR", "CONTROL_TEST"]',
    '{"symptom_tracking": true, "inhaler_use": true, "peak_flow": true}'::jsonb,
    NOW(),
    NOW()
) ON CONFLICT (disease_code) DO NOTHING;

-- 6. 慢性支气管炎 (chronic-bronchitis)
INSERT INTO specialized_disease_configs (
    disease_code, disease_name, category, clinical_guideline,
    follow_up_frequency, assessment_scales,
    components, created_at, updated_at
) VALUES (
    'CHRONIC_BRONCHITIS',
    '慢性支气管炎',
    '呼吸系统疾病',
    '慢性阻塞性肺疾病诊治指南2023修订版',
    '每月',
    '["COUGH_SEVERITY", "SPUTUM_MONITOR", "RESPIRATORY_RATE"]',
    '{"cough_tracking": true, "sputum_assessment": true, "dyspnea_monitor": true}'::jsonb,
    NOW(),
    NOW()
) ON CONFLICT (disease_code) DO NOTHING;

-- 7. 肺源性心脏病 (cor-pulmonale)
INSERT INTO specialized_disease_configs (
    disease_code, disease_name, category, clinical_guideline,
    follow_up_frequency, assessment_scales,
    components, created_at, updated_at
) VALUES (
    'COR_PULMONALE',
    '肺源性心脏病',
    '心血管疾病',
    '中国慢性肺源性心脏病诊治指南2023',
    '每周',
    '["BNP_MONITOR", "PAP_MEASURE", "NYHA_CLASS"]',
    '{"cardiac_monitor": true, "pulmonary_pressure": true, "right_heart_assessment": true}'::jsonb,
    NOW(),
    NOW()
) ON CONFLICT (disease_code) DO NOTHING;

-- 8. 肺栓塞 (pulmonary-embolism)
INSERT INTO specialized_disease_configs (
    disease_code, disease_name, category, clinical_guideline,
    follow_up_frequency, assessment_scales,
    components, created_at, updated_at
) VALUES (
    'PULMONARY_EMBOLISM',
    '肺栓塞',
    '呼吸系统疾病',
    '中国肺栓塞诊治与预防指南2023修订版',
    '每周',
    '["D_DIMER", "WELLS_SCORE", "CTPA_MONITOR"]',
    '{"coagulation_monitor": true, "clot_tracking": true, "anticoagulant_monitor": true}'::jsonb,
    NOW(),
    NOW()
) ON CONFLICT (disease_code) DO NOTHING;

-- 9. 慢性乙型肝炎 (hepatitis-b)
INSERT INTO specialized_disease_configs (
    disease_code, disease_name, category, clinical_guideline,
    follow_up_frequency, assessment_scales,
    components, created_at, updated_at
) VALUES (
    'HEPATITIS_B',
    '慢性乙型肝炎',
    '感染性疾病',
    '慢性乙型肝炎防治指南2022年版',
    '每三个月',
    '["HBV_DNA", "LIVER_FUNCTION", "FIBROSCAN"]',
    '{"viral_load": true, "liver_enzymes": true, "fibrosis_stage": true}'::jsonb,
    NOW(),
    NOW()
) ON CONFLICT (disease_code) DO NOTHING;

-- 10. 骨质疏松症 (osteoporosis)
INSERT INTO specialized_disease_configs (
    disease_code, disease_name, category, clinical_guideline,
    follow_up_frequency, assessment_scales,
    components, created_at, updated_at
) VALUES (
    'OSTEOPOROSIS',
    '骨质疏松症',
    '骨骼疾病',
    '中国原发性骨质疏松症诊疗指南2022',
    '每半年',
    '["BMD_TEST", "FRAX_SCORE", "FRACTURE_RISK"]',
    '{"bone_density": true, "fracture_history": true, "fall_risk": true}'::jsonb,
    NOW(),
    NOW()
) ON CONFLICT (disease_code) DO NOTHING;

-- 11. 类风湿关节炎 (rheumatoid-arthritis)
INSERT INTO specialized_disease_configs (
    disease_code, disease_name, category, clinical_guideline,
    follow_up_frequency, assessment_scales,
    components, created_at, updated_at
) VALUES (
    'RHEUMATOID_ARTHRITIS',
    '类风湿关节炎',
    '风湿免疫性疾病',
    '中国类风湿关节炎诊疗指南2022',
    '每月',
    '["DAS28", "RA_ACR", "JOINT_COUNT"]',
    '{"joint_swelling": true, "joint_pain": true, "morning_stiffness": true}'::jsonb,
    NOW(),
    NOW()
) ON CONFLICT (disease_code) DO NOTHING;

-- 12. 甲状腺疾病 (thyroid)
INSERT INTO specialized_disease_configs (
    disease_code, disease_name, category, clinical_guideline,
    follow_up_frequency, assessment_scales,
    components, created_at, updated_at
) VALUES (
    'THYROID',
    '甲状腺疾病',
    '内分泌疾病',
    '中国甲状腺疾病诊治指南2023',
    '每两个月',
    '["TSH", "FT3", "FT4", "THYROID_NODULE"]',
    '{"thyroid_hormone": true, "antibody_monitor": true, "nodule_tracking": true}'::jsonb,
    NOW(),
    NOW()
) ON CONFLICT (disease_code) DO NOTHING;

-- 13. 慢性肾脏病 (kidney)
INSERT INTO specialized_disease_configs (
    disease_code, disease_name, category, clinical_guideline,
    follow_up_frequency, assessment_scales,
    components, created_at, updated_at
) VALUES (
    'CKD',
    '慢性肾脏病',
    '泌尿系统疾病',
    '中国慢性肾脏病诊治指南2023',
    '每月',
    '["EGFR", "CREATININE", "PROTEINURIA", "CKD_STAGE"]',
    '{"kidney_function": true, "electrolyte_monitor": true, "dialysis_plan": true}'::jsonb,
    NOW(),
    NOW()
) ON CONFLICT (disease_code) DO NOTHING;

-- ============================================================================
-- 第二部分：患者专病数据
-- ============================================================================

-- 辅助函数：生成随机中文姓名
CREATE OR REPLACE FUNCTION random_chinese_name()
RETURNS VARCHAR(20) AS $$
DECLARE
    surnames TEXT[] := ARRAY['张', '李', '王', '刘', '陈', '杨', '赵', '黄', '周', '吴', '徐', '孙', '马', '朱', '胡', '林', '郭', '何', '高', '罗'];
    given_male TEXT[] := ARRAY['建国', '志强', '明', '伟', '强', '军', '勇', '海', '平', '磊', '超', '涛', '鹏', '杰', '刚', '明', '俊', '浩', '华', '飞'];
    given_female TEXT[] := ARRAY['秀英', '丽', '敏', '芳', '娟', '静', '霞', '艳', '玲', '燕', '娜', '梅', '婷', '梅', '红', '芳', '琳', '晓', '颖', '佳'];
    gender INT;
    name VARCHAR(20);
BEGIN
    gender := floor(random() * 2 + 1)::INT;
    name := surnames[floor(random() * 20 + 1)::INT];
    IF gender = 1 THEN
        name := name || given_male[floor(random() * 20 + 1)::INT];
    ELSE
        name := name || given_female[floor(random() * 20 + 1)::INT];
    END IF;
    RETURN name;
END;
$$ LANGUAGE plpgsql;

-- 创建临时表存储患者专病数据
CREATE TEMPORARY TABLE temp_patient_diseases (
    patient_id INT,
    patient_no VARCHAR(50),
    patient_name VARCHAR(100),
    age INT,
    gender VARCHAR(10),
    disease_code VARCHAR(50),
    disease_name VARCHAR(200),
    clinical_data JSONB,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

-- ============================================================================
-- 1. 脑卒中 - 20条数据
-- ============================================================================

INSERT INTO temp_patient_diseases (patient_id, patient_no, patient_name, age, gender, disease_code, disease_name, clinical_data, created_at, updated_at)
SELECT
    p.id,
    p.patient_no,
    random_chinese_name(),
    floor(random() * 40 + 40)::INT,
    CASE WHEN random() > 0.45 THEN '男' ELSE '女' END,
    'STROKE',
    '脑卒中',
    jsonb_build_object(
        'nihssScore', floor(random() * 20 + 2),
        'strokeType', (ARRAY['缺血性', '出血性', '腔隙性'])[floor(random() * 3 + 1)::INT],
        'thrombolysisTime', CASE WHEN random() > 0.3 THEN '2026-03-' || floor(random() * 20 + 1) || ' ' || floor(random() * 12 + 8) || ':' || floor(random() * 50 + 10) ELSE NULL END,
        'rehabilitationScore', jsonb_build_object(
            'mRS', floor(random() * 5 + 1),
            'barthelIndex', floor(random() * 60 + 40),
            'fuglMeyer', floor(random() * 80 + 80)
        ),
        'consciousness', (ARRAY['清醒', '嗜睡', '昏睡', '昏迷'])[floor(random() * 4 + 1)::INT],
        'hemiplegiaSide', (ARRAY['左侧', '右侧', '双侧'])[floor(random() * 3 + 1)::INT],
        'speechDisorder', CASE WHEN random() > 0.4 THEN true ELSE false END,
        'swallowingDisorder', CASE WHEN random() > 0.6 THEN true ELSE false END
    ),
    NOW() - (floor(random() * 365) || ' days')::INTERVAL,
    NOW()
FROM patients p
WHERE p.patient_no LIKE 'P2026%'
ORDER BY p.id
LIMIT 20;

-- ============================================================================
-- 2. 慢阻肺 - 20条数据
-- ============================================================================

INSERT INTO temp_patient_diseases (patient_id, patient_no, patient_name, age, gender, disease_code, disease_name, clinical_data, created_at, updated_at)
SELECT
    p.id,
    p.patient_no,
    random_chinese_name(),
    floor(random() * 30 + 50)::INT,
    CASE WHEN random() > 0.3 THEN '男' ELSE '女' END,
    'COPD',
    '慢性阻塞性肺疾病',
    jsonb_build_object(
        'lungFunction', jsonb_build_object(
            'fev1', (random() * 2 + 0.5)::NUMERIC(4, 2),
            'fev1Percent', floor(random() * 50 + 30),
            'fvc', (random() * 2 + 1.5)::NUMERIC(4, 2),
            'fev1FvcRatio', floor(random() * 30 + 40)
        ),
        'catScore', floor(random() * 30 + 5),
        'mMRCScore', floor(random() * 4 + 1),
        'goldGrade', (ARRAY['1', '2', '3', '4'])[floor(random() * 4 + 1)::INT],
        'exacerbationCount', floor(random() * 4),
        'oxygenTherapy', CASE WHEN random() > 0.6 THEN true ELSE false END,
        'smokingHistory', (ARRAY['吸烟', '已戒烟', '从不吸烟'])[floor(random() * 3 + 1)::INT],
        'smokingPackYears', floor(random() * 40 + 10)
    ),
    NOW() - (floor(random() * 365) || ' days')::INTERVAL,
    NOW()
FROM patients p
WHERE p.patient_no LIKE 'P2026%' AND p.id NOT IN (SELECT patient_id FROM temp_patient_diseases)
ORDER BY p.id
LIMIT 20;

-- ============================================================================
-- 3. 高脂血症 - 15条数据
-- ============================================================================

INSERT INTO temp_patient_diseases (patient_id, patient_no, patient_name, age, gender, disease_code, disease_name, clinical_data, created_at, updated_at)
SELECT
    p.id,
    p.patient_no,
    random_chinese_name(),
    floor(random() * 35 + 35)::INT,
    CASE WHEN random() > 0.4 THEN '男' ELSE '女' END,
    'HYPERLIPIDEMIA',
    '高脂血症',
    jsonb_build_object(
        'lipidProfile', jsonb_build_object(
            'totalCholesterol', (random() * 4 + 5)::NUMERIC(4, 2),
            'ldl', (random() * 3 + 3)::NUMERIC(4, 2),
            'hdl', (random() * 1 + 0.5)::NUMERIC(4, 2),
            'triglycerides', (random() * 3 + 1.5)::NUMERIC(4, 2)
        ),
        'cvRisk', (ARRAY['低风险', '中等风险', '高风险', '极高风险'])[floor(random() * 4 + 1)::INT],
        'familyHistory', CASE WHEN random() > 0.6 THEN true ELSE false END,
        'diabetes', CASE WHEN random() > 0.7 THEN true ELSE false END,
        'hypertension', CASE WHEN random() > 0.5 THEN true ELSE false END,
        'medication', (ARRAY['他汀类', '贝特类', '胆汁酸结合树脂', '依折麦布'])[floor(random() * 4 + 1)::INT]
    ),
    NOW() - (floor(random() * 365) || ' days')::INTERVAL,
    NOW()
FROM patients p
WHERE p.patient_no LIKE 'P2026%' AND p.id NOT IN (SELECT patient_id FROM temp_patient_diseases)
ORDER BY p.id
LIMIT 15;

-- ============================================================================
-- 4. 痛风 - 15条数据
-- ============================================================================

INSERT INTO temp_patient_diseases (patient_id, patient_no, patient_name, age, gender, disease_code, disease_name, clinical_data, created_at, updated_at)
SELECT
    p.id,
    p.patient_no,
    random_chinese_name(),
    floor(random() * 35 + 35)::INT,
    CASE WHEN random() > 0.7 THEN '男' ELSE '女' END,
    'GOUT',
    '痛风',
    jsonb_build_object(
        'uricAcid', (random() * 300 + 400)::NUMERIC(5, 1),
        'lastAttackDate', '2026-03-' || floor(random() * 20 + 1),
        'attackFrequency', (ARRAY['每月1-2次', '每季1-2次', '每年1-2次', '偶发'])[floor(random() * 4 + 1)::INT],
        'jointInvolved', (ARRAY['第一跖趾关节', '踝关节', '膝关节', '腕关节', '多关节'])[floor(random() * 5 + 1)::INT],
        'tophiCount', floor(random() * 5),
        'kidneyStones', CASE WHEN random() > 0.8 THEN true ELSE false END,
        'dietCompliance', (ARRAY['良好', '一般', '较差'])[floor(random() * 3 + 1)::INT],
        'medication', (ARRAY['别嘌醇', '非布司他', '苯溴马隆', '秋水仙碱'])[floor(random() * 4 + 1)::INT]
    ),
    NOW() - (floor(random() * 365) || ' days')::INTERVAL,
    NOW()
FROM patients p
WHERE p.patient_no LIKE 'P2026%' AND p.id NOT IN (SELECT patient_id FROM temp_patient_diseases)
ORDER BY p.id
LIMIT 15;

-- ============================================================================
-- 5. 哮喘 - 15条数据
-- ============================================================================

INSERT INTO temp_patient_diseases (patient_id, patient_no, patient_name, age, gender, disease_code, disease_name, clinical_data, created_at, updated_at)
SELECT
    p.id,
    p.patient_no,
    random_chinese_name(),
    floor(random() * 40 + 20)::INT,
    CASE WHEN random() > 0.45 THEN '男' ELSE '女' END,
    'ASTHMA',
    '支气管哮喘',
    jsonb_build_object(
        'actScore', floor(random() * 15 + 10),
        'controlLevel', (ARRAY['完全控制', '部分控制', '未控制'])[floor(random() * 3 + 1)::INT],
        'asthmaType', (ARRAY['过敏性', '非过敏性', '运动诱发', '职业性'])[floor(random() * 4 + 1)::INT],
        'pef', floor(random() * 150 + 350),
        'inhalerUse', floor(random() * 20 + 5),
        'oralSteroidUse', CASE WHEN random() > 0.8 THEN true ELSE false END,
        'allergy', (ARRAY['粉尘', '花粉', '宠物', '冷空气', '无'])[floor(random() * 5 + 1)::INT],
        'nightSymptom', floor(random() * 4)
    ),
    NOW() - (floor(random() * 365) || ' days')::INTERVAL,
    NOW()
FROM patients p
WHERE p.patient_no LIKE 'P2026%' AND p.id NOT IN (SELECT patient_id FROM temp_patient_diseases)
ORDER BY p.id
LIMIT 15;

-- ============================================================================
-- 6. 慢性支气管炎 - 10条数据
-- ============================================================================

INSERT INTO temp_patient_diseases (patient_id, patient_no, patient_name, age, gender, disease_code, disease_name, clinical_data, created_at, updated_at)
SELECT
    p.id,
    p.patient_no,
    random_chinese_name(),
    floor(random() * 25 + 45)::INT,
    CASE WHEN random() > 0.3 THEN '男' ELSE '女' END,
    'CHRONIC_BRONCHITIS',
    '慢性支气管炎',
    jsonb_build_object(
        'coughDuration', floor(random() * 5 + 3) || '年',
        'coughSeverity', (ARRAY['轻度', '中度', '重度'])[floor(random() * 3 + 1)::INT],
        'sputumVolume', (ARRAY['少量', '中等', '大量'])[floor(random() * 3 + 1)::INT],
        'sputumType', (ARRAY['白色黏痰', '黄色脓痰', '血痰'])[floor(random() * 3 + 1)::INT],
        'dyspneaGrade', (ARRAY['0级', '1级', '2级', '3级'])[floor(random() * 4 + 1)::INT],
        'winterExacerbation', floor(random() * 4 + 1),
        'antibioticUse', floor(random() * 10 + 2),
        'lungSounds', (ARRAY['干啰音', '湿啰音', '呼吸音粗', '正常'])[floor(random() * 4 + 1)::INT]
    ),
    NOW() - (floor(random() * 365) || ' days')::INTERVAL,
    NOW()
FROM patients p
WHERE p.patient_no LIKE 'P2026%' AND p.id NOT IN (SELECT patient_id FROM temp_patient_diseases)
ORDER BY p.id
LIMIT 10;

-- ============================================================================
-- 7. 肺源性心脏病 - 15条数据
-- ============================================================================

INSERT INTO temp_patient_diseases (patient_id, patient_no, patient_name, age, gender, disease_code, disease_name, clinical_data, created_at, updated_at)
SELECT
    p.id,
    p.patient_no,
    random_chinese_name(),
    floor(random() * 25 + 55)::INT,
    CASE WHEN random() > 0.35 THEN '男' ELSE '女' END,
    'COR_PULMONALE',
    '肺源性心脏病',
    jsonb_build_object(
        'nyhaClass', (ARRAY['I级', 'II级', 'III级', 'IV级'])[floor(random() * 4 + 1)::INT],
        'bnp', floor(random() * 1000 + 100),
        'pulmonaryArteryPressure', floor(random() * 30 + 20),
        'rightVentricleSize', (ARRAY['正常', '轻度增大', '中度增大', '重度增大'])[floor(random() * 4 + 1)::INT],
        'edema', (ARRAY['无', '轻度', '中度', '重度'])[floor(random() * 4 + 1)::INT],
        'oxygenSaturation', (random() * 10 + 85)::NUMERIC(3, 1),
        'diureticDose', floor(random() * 80 + 20) || 'mg',
        'primaryDisease', (ARRAY['慢阻肺', '间质性肺病', '肺栓塞'])[floor(random() * 3 + 1)::INT]
    ),
    NOW() - (floor(random() * 365) || ' days')::INTERVAL,
    NOW()
FROM patients p
WHERE p.patient_no LIKE 'P2026%' AND p.id NOT IN (SELECT patient_id FROM temp_patient_diseases)
ORDER BY p.id
LIMIT 15;

-- ============================================================================
-- 8. 肺栓塞 - 10条数据
-- ============================================================================

INSERT INTO temp_patient_diseases (patient_id, patient_no, patient_name, age, gender, disease_code, disease_name, clinical_data, created_at, updated_at)
SELECT
    p.id,
    p.patient_no,
    random_chinese_name(),
    floor(random() * 30 + 35)::INT,
    CASE WHEN random() > 0.5 THEN '男' ELSE '女' END,
    'PULMONARY_EMBOLISM',
    '肺栓塞',
    jsonb_build_object(
        'dDimer', floor(random() * 2000 + 500),
        'wellsScore', floor(random() * 8 + 1),
        'ctpaResult', (ARRAY['阳性', '阴性', '既往阳性'])[floor(random() * 3 + 1)::INT],
        'embolismLocation', (ARRAY['双侧', '单侧', '中央型', '周围型'])[floor(random() * 4 + 1)::INT],
        'anticoagulant', (ARRAY['华法林', '利伐沙班', '达比加群', '阿哌沙班'])[floor(random() * 4 + 1)::INT],
        'anticoagulantDuration', floor(random() * 6 + 3) || '月',
        'recurrenceRisk', (ARRAY['低', '中', '高'])[floor(random() * 3 + 1)::INT],
        'inr', CASE WHEN random() > 0.5 THEN (random() * 1.5 + 1.5)::NUMERIC(3, 2) ELSE NULL END
    ),
    NOW() - (floor(random() * 365) || ' days')::INTERVAL,
    NOW()
FROM patients p
WHERE p.patient_no LIKE 'P2026%' AND p.id NOT IN (SELECT patient_id FROM temp_patient_diseases)
ORDER BY p.id
LIMIT 10;

-- ============================================================================
-- 9. 慢性乙型肝炎 - 15条数据
-- ============================================================================

INSERT INTO temp_patient_diseases (patient_id, patient_no, patient_name, age, gender, disease_code, disease_name, clinical_data, created_at, updated_at)
SELECT
    p.id,
    p.patient_no,
    random_chinese_name(),
    floor(random() * 35 + 25)::INT,
    CASE WHEN random() > 0.6 THEN '男' ELSE '女' END,
    'HEPATITIS_B',
    '慢性乙型肝炎',
    jsonb_build_object(
        'hbvDNA', (random() * 1000000 + 10000)::BIGINT,
        'hbsAg', CASE WHEN random() > 0.2 THEN '阳性' ELSE '阴性' END,
        'hbeAg', CASE WHEN random() > 0.6 THEN '阳性' ELSE '阴性' END,
        'alt', floor(random() * 200 + 20),
        'ast', floor(random() * 180 + 20),
        'fibrosisStage', (ARRAY['S0', 'S1', 'S2', 'S3', 'S4'])[floor(random() * 5 + 1)::INT],
        'antiviralTherapy', CASE WHEN random() > 0.4 THEN true ELSE false END,
        'medication', (ARRAY['恩替卡韦', '替诺福韦', '丙酚替诺福韦', '干扰素'])[floor(random() * 4 + 1)::INT],
        'treatmentDuration', floor(random() * 5 + 1) || '年'
    ),
    NOW() - (floor(random() * 365) || ' days')::INTERVAL,
    NOW()
FROM patients p
WHERE p.patient_no LIKE 'P2026%' AND p.id NOT IN (SELECT patient_id FROM temp_patient_diseases)
ORDER BY p.id
LIMIT 15;

-- ============================================================================
-- 10. 骨质疏松症 - 15条数据
-- ============================================================================

INSERT INTO temp_patient_diseases (patient_id, patient_no, patient_name, age, gender, disease_code, disease_name, clinical_data, created_at, updated_at)
SELECT
    p.id,
    p.patient_no,
    random_chinese_name(),
    floor(random() * 25 + 55)::INT,
    CASE WHEN random() > 0.25 THEN '男' ELSE '女' END,
    'OSTEOPOROSIS',
    '骨质疏松症',
    jsonb_build_object(
        'tScore', (random() * 3 - 4)::NUMERIC(3, 1),
        'bmd', (random() * 0.2 + 0.6)::NUMERIC(3, 3),
        'measurementSite', (ARRAY['腰椎', '髋部', '前臂'])[floor(random() * 3 + 1)::INT],
        'fraxScore', floor(random() * 20 + 5),
        'fractureHistory', CASE WHEN random() > 0.6 THEN true ELSE false END,
        'fractureSite', (ARRAY['腰椎', '髋部', '腕部', '胸椎', '无'])[floor(random() * 5 + 1)::INT],
        'fallRisk', (ARRAY['低', '中', '高'])[floor(random() * 3 + 1)::INT],
        'medication', (ARRAY['双膦酸盐', 'SERMs', '地舒单抗', '特立帕肽'])[floor(random() * 4 + 1)::INT],
        'vitaminD', floor(random() * 20 + 10)
    ),
    NOW() - (floor(random() * 365) || ' days')::INTERVAL,
    NOW()
FROM patients p
WHERE p.patient_no LIKE 'P2026%' AND p.id NOT IN (SELECT patient_id FROM temp_patient_diseases)
ORDER BY p.id
LIMIT 15;

-- ============================================================================
-- 11. 类风湿关节炎 - 15条数据
-- ============================================================================

INSERT INTO temp_patient_diseases (patient_id, patient_no, patient_name, age, gender, disease_code, disease_name, clinical_data, created_at, updated_at)
SELECT
    p.id,
    p.patient_no,
    random_chinese_name(),
    floor(random() * 35 + 30)::INT,
    CASE WHEN random() > 0.25 THEN '男' ELSE '女' END,
    'RHEUMATOID_ARTHRITIS',
    '类风湿关节炎',
    jsonb_build_object(
        'das28Score', (random() * 4 + 1)::NUMERIC(3, 2),
        'acrScore', (ARRAY['轻', '中', '重'])[floor(random() * 3 + 1)::INT],
        'tenderJointCount', floor(random() * 20 + 2),
        'swollenJointCount', floor(random() * 15 + 2),
        'morningStiffness', floor(random() * 120 + 10) || '分钟',
        'rf', CASE WHEN random() > 0.3 THEN '阳性' ELSE '阴性' END,
        'ccp', CASE WHEN random() > 0.4 THEN '阳性' ELSE '阴性' END,
        'esr', floor(random() * 40 + 10),
        'crp', floor(random() * 10 + 2),
        'medication', (ARRAY['甲氨蝶呤', '来氟米特', '柳氮磺吡啶', '生物制剂'])[floor(random() * 4 + 1)::INT]
    ),
    NOW() - (floor(random() * 365) || ' days')::INTERVAL,
    NOW()
FROM patients p
WHERE p.patient_no LIKE 'P2026%' AND p.id NOT IN (SELECT patient_id FROM temp_patient_diseases)
ORDER BY p.id
LIMIT 15;

-- ============================================================================
-- 12. 甲状腺疾病 - 15条数据
-- ============================================================================

INSERT INTO temp_patient_diseases (patient_id, patient_no, patient_name, age, gender, disease_code, disease_name, clinical_data, created_at, updated_at)
SELECT
    p.id,
    p.patient_no,
    random_chinese_name(),
    floor(random() * 35 + 25)::INT,
    CASE WHEN random() > 0.2 THEN '男' ELSE '女' END,
    'THYROID',
    '甲状腺疾病',
    jsonb_build_object(
        'diseaseType', (ARRAY['甲亢', '甲减', '甲状腺结节', '桥本氏病'])[floor(random() * 4 + 1)::INT],
        'tsh', (random() * 10 + 0.5)::NUMERIC(5, 2),
        'ft3', (random() * 5 + 2)::NUMERIC(3, 2),
        'ft4', (random() * 4 + 8)::NUMERIC(3, 2),
        't3', (random() * 3 + 1)::NUMERIC(3, 2),
        't4', (random() * 10 + 50)::NUMERIC(4, 1),
        'noduleSize', (random() * 20 + 5)::NUMERIC(4, 1),
        'tirads', (ARRAY['TI-RADS 3类', 'TI-RADS 4A类', 'TI-RADS 4B类', 'TI-RADS 4C类', '无'])[floor(random() * 5 + 1)::INT],
        'autoantibodies', CASE WHEN random() > 0.5 THEN true ELSE false END,
        'medication', (ARRAY['左甲状腺素', '甲巯咪唑', '丙硫氧嘧啶', '无需用药'])[floor(random() * 4 + 1)::INT]
    ),
    NOW() - (floor(random() * 365) || ' days')::INTERVAL,
    NOW()
FROM patients p
WHERE p.patient_no LIKE 'P2026%' AND p.id NOT IN (SELECT patient_id FROM temp_patient_diseases)
ORDER BY p.id
LIMIT 15;

-- ============================================================================
-- 13. 慢性肾脏病 - 15条数据
-- ============================================================================

INSERT INTO temp_patient_diseases (patient_id, patient_no, patient_name, age, gender, disease_code, disease_name, clinical_data, created_at, updated_at)
SELECT
    p.id,
    p.patient_no,
    random_chinese_name(),
    floor(random() * 30 + 40)::INT,
    CASE WHEN random() > 0.5 THEN '男' ELSE '女' END,
    'CKD',
    '慢性肾脏病',
    jsonb_build_object(
        'egfr', floor(random() * 85 + 5),
        'creatinine', (random() * 5 + 0.8)::NUMERIC(4, 2),
        'urea', floor(random() * 15 + 5),
        'proteinuria', (ARRAY['阴性', '+', '++', '+++'])[floor(random() * 4 + 1)::INT],
        'ckdStage', (ARRAY['1期', '2期', '3a期', '3b期', '4期', '5期'])[floor(random() * 6 + 1)::INT],
        'bloodPressure', floor(random() * 20 + 110) || '/' || floor(random() * 20 + 70),
        'hemoglobin', floor(random() * 40 + 90),
        'dialysis', CASE WHEN random() > 0.8 THEN true ELSE false END,
        'dialysisType', (ARRAY['血液透析', '腹膜透析', '无'])[floor(random() * 3 + 1)::INT],
        'primaryCause', (ARRAY['糖尿病肾病', '高血压肾病', '慢性肾小球肾炎', '原因不明'])[floor(random() * 4 + 1)::INT]
    ),
    NOW() - (floor(random() * 365) || ' days')::INTERVAL,
    NOW()
FROM patients p
WHERE p.patient_no LIKE 'P2026%' AND p.id NOT IN (SELECT patient_id FROM temp_patient_diseases)
ORDER BY p.id
LIMIT 15;

-- ============================================================================
-- 第三部分：插入慢性病记录
-- ============================================================================

-- 将临时数据插入chronic_disease_records表
INSERT INTO chronic_disease_records (
    patient_id, patient_no, patient_name, disease_name, disease_category,
    icd_code, diagnosis_date, diagnosis_hospital, severity, stage, status,
    risk_score, follow_up_frequency, management_plan, created_at, updated_at
)
SELECT
    patient_id,
    patient_no,
    patient_name,
    disease_name,
    CASE
        WHEN disease_code = 'STROKE' THEN '神经系统疾病'
        WHEN disease_code IN ('COPD', 'ASTHMA', 'CHRONIC_BRONCHITIS', 'PULMONARY_EMBOLISM') THEN '呼吸系统疾病'
        WHEN disease_code IN ('HYPERLIPIDEMIA', 'THYROID') THEN '内分泌疾病'
        WHEN disease_code IN ('GOUT', 'RHEUMATOID_ARTHRITIS') THEN '风湿免疫性疾病'
        WHEN disease_code IN ('COR_PULMONALE') THEN '心血管疾病'
        WHEN disease_code = 'HEPATITIS_B' THEN '感染性疾病'
        WHEN disease_code = 'OSTEOPOROSIS' THEN '骨骼疾病'
        WHEN disease_code = 'CKD' THEN '泌尿系统疾病'
        ELSE '其他'
    END,
    CASE disease_code
        WHEN 'STROKE' THEN 'I63.9'
        WHEN 'COPD' THEN 'J44.1'
        WHEN 'HYPERLIPIDEMIA' THEN 'E78.5'
        WHEN 'GOUT' THEN 'M10.9'
        WHEN 'ASTHMA' THEN 'J45.9'
        WHEN 'CHRONIC_BRONCHITIS' THEN 'J42'
        WHEN 'COR_PULMONALE' THEN 'I27.9'
        WHEN 'PULMONARY_EMBOLISM' THEN 'I26.9'
        WHEN 'HEPATITIS_B' THEN 'B18.1'
        WHEN 'OSTEOPOROSIS' THEN 'M81.9'
        WHEN 'RHEUMATOID_ARTHRITIS' THEN 'M05.9'
        WHEN 'THYROID' THEN 'E07.9'
        WHEN 'CKD' THEN 'N18.9'
    END,
    created_at::DATE,
    '北京协和医院',
    (clinical_data->>'severity')::VARCHAR,
    (clinical_data->>'stage')::VARCHAR,
    'active',
    floor(random() * 40 + 10),
    30,
    '规律服药，定期复查',
    created_at,
    updated_at
FROM temp_patient_diseases;

-- ============================================================================
-- 第四部分：创建专病记录表
-- ============================================================================

-- 创建专病记录表（如果不存在）
CREATE TABLE IF NOT EXISTS patient_disease_records (
    id SERIAL PRIMARY KEY,
    patient_id INT NOT NULL,
    patient_no VARCHAR(50),
    patient_name VARCHAR(100),
    disease_code VARCHAR(50) NOT NULL,
    disease_name VARCHAR(200) NOT NULL,
    clinical_data JSONB,
    assessment_results JSONB,
    treatment_plan TEXT,
    next_follow_up DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_patient FOREIGN KEY (patient_id) REFERENCES patients(id)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_pdr_patient_id ON patient_disease_records(patient_id);
CREATE INDEX IF NOT EXISTS idx_pdr_disease_code ON patient_disease_records(disease_code);
CREATE INDEX IF NOT EXISTS idx_pdr_created_at ON patient_disease_records(created_at);

-- 添加注释
COMMENT ON TABLE patient_disease_records IS '患者专病记录表：存储各专病的详细临床数据';
COMMENT ON COLUMN patient_disease_records.clinical_data IS '临床数据（JSONB格式）';
COMMENT ON COLUMN patient_disease_records.assessment_results IS '评估结果（JSONB格式）';
COMMENT ON COLUMN patient_disease_records.treatment_plan IS '治疗方案';

-- 插入专病记录
INSERT INTO patient_disease_records (
    patient_id, patient_no, patient_name, disease_code, disease_name,
    clinical_data, next_follow_up, created_at, updated_at
)
SELECT
    patient_id,
    patient_no,
    patient_name,
    disease_code,
    disease_name,
    clinical_data,
    (updated_at::DATE + (floor(random() * 14 + 7) || ' days')::INTERVAL)::DATE,
    created_at,
    updated_at
FROM temp_patient_diseases;

-- ============================================================================
-- 第五部分：评估量表数据
-- ============================================================================

-- 脑卒中评估量表
INSERT INTO disease_assessment_scales (
    scale_code, scale_name, applicable_diseases,
    questions, scoring_rules, interpretation
) VALUES (
    'NIHSS', 'NIHSS脑卒中量表', ARRAY['STROKE'],
    '[
        {"question": "意识水平", "max": 3},
        {"question": "凝视", "max": 2},
        {"question": "视野", "max": 3},
        {"question": "面瘫", "max": 3},
        {"question": "上肢运动", "max": 4},
        {"question": "下肢运动", "max": 4},
        {"question": "共济失调", "max": 2},
        {"question": "感觉", "max": 2},
        {"question": "语言", "max": 3},
        {"question": "构音障碍", "max": 2},
        {"question": "忽视", "max": 2}
    ]'::jsonb,
    '{"type": "sum", "max": 30}',
    '{"mild": "1-4分", "moderate": "5-15分", "severe": "16-42分"}'::jsonb
) ON CONFLICT (scale_code) DO NOTHING;

-- 慢阻肺CAT量表
INSERT INTO disease_assessment_scales (
    scale_code, scale_name, applicable_diseases,
    questions, scoring_rules, interpretation
) VALUES (
    'CAT', 'CAT慢阻肺评估测试', ARRAY['COPD'],
    '[
        {"question": "咳嗽", "max": 5},
        {"question": "咳痰", "max": 5},
        {"question": "胸闷", "max": 5},
        {"question": "爬楼/爬坡气喘", "max": 5},
        {"question": "家务活动受限", "max": 5},
        {"question": "外出信心", "max": 5},
        {"question": "睡眠质量", "max": 5},
        {"question": "精力状态", "max": 5}
    ]'::jsonb,
    '{"type": "sum", "max": 40}',
    '{"mild": "0-10分", "moderate": "11-20分", "severe": "21-30分", "very_severe": "31-40分"}'::jsonb
) ON CONFLICT (scale_code) DO NOTHING;

-- 哮喘ACT量表
INSERT INTO disease_assessment_scales (
    scale_code, scale_name, applicable_diseases,
    questions, scoring_rules, interpretation
) VALUES (
    'ACT', 'ACT哮喘控制测试', ARRAY['ASTHMA'],
    '[
        {"question": "日间症状", "max": 5},
        {"question": "夜间觉醒", "max": 5},
        {"question": "缓解药使用", "max": 5},
        {"question": "活动受限", "max": 5},
        {"question": "哮喘控制自评", "max": 5}
    ]'::jsonb,
    '{"type": "sum", "max": 25}',
    '{"poor": "≤19分", "good": "20-24分", "complete": "25分"}'::jsonb
) ON CONFLICT (scale_code) DO NOTHING;

-- DAS28量表
INSERT INTO disease_assessment_scales (
    scale_code, scale_name, applicable_diseases,
    questions, scoring_rules, interpretation
) VALUES (
    'DAS28', 'DAS28类风湿关节炎疾病活动度', ARRAY['RHEUMATOID_ARTHRITIS'],
    '[
        {"question": "触痛关节数", "max": 28},
        {"question": "肿胀关节数", "max": 28},
        {"question": "ESR", "max": 100},
        {"question": "患者总体评价", "max": 100}
    ]'::jsonb,
    '{"type": "formula", "formula": "weighted_sum"}',
    '{"remission": "<2.6", "low": "2.6-3.2", "moderate": "3.2-5.1", "high": ">5.1"}'::jsonb
) ON CONFLICT (scale_code) DO NOTHING;

-- ============================================================================
-- 第六部分：组件注册数据
-- ============================================================================

INSERT INTO component_registry (
    component_code, component_name, component_type,
    applicable_diseases, props_schema, version
) VALUES
('NEURO_ASSESSMENT', '神经功能评估组件', 'assessment',
 ARRAY['STROKE'],
 '{"nihs_required": true, "consciousness_monitor": true, "pupillary_response": true}'::jsonb,
 '1.0.0'),

('LUNG_FUNCTION', '肺功能监测组件', 'monitoring',
 ARRAY['COPD', 'ASTHMA', 'CHRONIC_BRONCHITIS'],
 '{"fev1": "numeric", "fvc": "numeric", "pef": "numeric", "o2_sat": "numeric"}'::jsonb,
 '1.0.0'),

('LIPID_MONITORING', '血脂监测组件', 'monitoring',
 ARRAY['HYPERLIPIDEMIA'],
 '{"total_cholesterol": "numeric", "ldl": "numeric", "hdl": "numeric", "triglycerides": "numeric"}'::jsonb,
 '1.0.0'),

('URIC_ACID_MONITOR', '尿酸监测组件', 'monitoring',
 ARRAY['GOUT'],
 '{"uric_acid": "numeric", "attack_tracking": "boolean", "tophi_count": "integer"}'::jsonb,
 '1.0.0'),

('ASTHMA_CONTROL', '哮喘控制组件', 'assessment',
 ARRAY['ASTHMA'],
 '{"act_score": "integer", "symptom_tracking": "array", "inhaler_use": "integer"}'::jsonb,
 '1.0.0'),

('CARDIAC_MONITOR', '心脏功能监测组件', 'monitoring',
 ARRAY['COR_PULMONALE'],
 '{"bnp": "numeric", "pap": "numeric", "nyha_class": "enum"}'::jsonb,
 '1.0.0'),

('COAGULATION_MONITOR', '凝血功能监测组件', 'monitoring',
 ARRAY['PULMONARY_EMBOLISM'],
 '{"d_dimer": "numeric", "inr": "numeric", "anticoagulant": "string"}'::jsonb,
 '1.0.0'),

('VIRAL_LOAD', '病毒载量监测组件', 'monitoring',
 ARRAY['HEPATITIS_B'],
 '{"hbv_dna": "numeric", "hbsag": "enum", "hbeag": "enum", "alt": "numeric"}'::jsonb,
 '1.0.0'),

('BONE_DENSITY', '骨密度监测组件', 'monitoring',
 ARRAY['OSTEOPOROSIS'],
 '{"t_score": "numeric", "bmd": "numeric", "frax_score": "numeric", "fracture_history": "boolean"}'::jsonb,
 '1.0.0'),

('JOINT_ASSESSMENT', '关节评估组件', 'assessment',
 ARRAY['RHEUMATOID_ARTHRITIS'],
 '{"das28": "numeric", "tender_joints": "integer", "swollen_joints": "integer", "morning_stiffness": "integer"}'::jsonb,
 '1.0.0'),

('THYROID_MONITOR', '甲状腺功能监测组件', 'monitoring',
 ARRAY['THYROID'],
 '{"tsh": "numeric", "ft3": "numeric", "ft4": "numeric", "nodule_size": "numeric"}'::jsonb,
 '1.0.0'),

('KIDNEY_FUNCTION', '肾功能监测组件', 'monitoring',
 ARRAY['CKD'],
 '{"egfr": "numeric", "creatinine": "numeric", "proteinuria": "enum", "dialysis": "boolean"}'::jsonb,
 '1.0.0');

-- ============================================================================
-- 第七部分：临床指南数据
-- ============================================================================

INSERT INTO clinical_guidelines (
    guideline_name, disease_category, version, publish_date, source,
    content, assessment_tools, medication_protocols, follow_up_protocols
) VALUES
('中国急性缺血性脑卒中诊治指南2023', '神经系统疾病', '2023版', '2023-01-01', '中华医学会神经病学分会',
 '{"key_points": ["时间窗4.5小时内静脉溶栓", "6小时内血管内治疗", "规范抗血小板治疗", "早期康复介入"]}'::jsonb,
 '["NIHSS", "mRS", "BARTHEL", "FUGL_MEYER"]',
 '{"acute": ["阿替普酶", "替奈普酶"], "secondary": ["阿司匹林", "氯吡格雷"]}'::jsonb,
 '{"frequency": "每周", "items": ["神经功能评估", "用药依从性", "康复训练"]}'::jsonb),

('慢性阻塞性肺疾病诊治指南2023修订版', '呼吸系统疾病', '2023修订', '2023-06-01', '中华医学会呼吸病学分会',
 '{"key_points": ["GOLD分级管理", "长期氧疗指征", "肺康复训练", "急性加重预防"]}'::jsonb,
 '["CAT", "mMRC", "FEV1_MONITOR", "GOLD_GRADE"]',
 '{"bronchodilators": ["长效β2激动剂", "抗胆碱能药"], "anti_inflammatory": ["ICS"]}'::jsonb,
 '{"frequency": "每两周", "items": ["肺功能评估", "症状监测", "用药调整"]}'::jsonb,

('中国成人血脂异常防治指南2023修订版', '代谢性疾病', '2023修订', '2023-03-01', '中国心血管病学会',
 '{"key_points": ["LDL-C目标值分层", "中高危人群强化降脂", "生活方式干预", "药物联合治疗"]}'::jsonb,
 '["LIPID_PROFILE", "CV_RISK"]',
 '{"statins": ["阿托伐他汀", "瑞舒伐他汀"], "non_statins": ["依折麦布", "PCSK9抑制剂"]}'::jsonb,
 '{"frequency": "每月", "items": ["血脂检测", "肝功能监测", "药物调整"]}'::jsonb),

('中国高尿酸血症与痛风诊疗指南2023', '风湿免疫性疾病', '2023版', '2023-04-01', '中华医学会风湿病学分会',
 '{"key_points": ["尿酸目标值<360μmol/L", "急性期抗炎", "慢性期降尿酸", "痛风石治疗"]}'::jsonb,
 '["URIC_ACID", "ATTACK_TRACKING", "TOPI_ASSESSMENT"]',
 '{"acute": ["NSAIDs", "秋水仙碱", "糖皮质激素"], "chronic": ["别嘌醇", "非布司他", "苯溴马隆"]}'::jsonb,
 '{"frequency": "每两周", "items": ["尿酸监测", "发作记录", "并发症筛查"]}'::jsonb,

('支气管哮喘防治指南2023修订版', '呼吸系统疾病', '2023修订', '2023-05-01', '中华医学会呼吸病学分会',
 '{"key_points": ["长期控制治疗", "阶梯治疗方案", "急性发作处理", "过敏原避免"]}'::jsonb,
 '["ACT", "PEF_MONITOR", "CONTROL_TEST"]',
 '{"controllers": ["ICS", "LABA", "LTRA"], "relievers": ["SABA", "SAMA"]}'::jsonb,
 '{"frequency": "每周", "items": ["症状评估", "肺功能", "用药调整"]}'::jsonb),

('中国慢性肺源性心脏病诊治指南2023', '心血管疾病', '2023版', '2023-02-01', '中华医学会心血管病学分会',
 '{"key_points": ["右心功能保护", "肺动脉压控制", "氧疗", "利尿剂使用"]}'::jsonb,
 '["BNP_MONITOR", "PAP_MEASURE", "NYHA_CLASS"]',
 '{"diuretics": ["呋塞米", "螺内酯"], "pulmonary": ["吸入支气管舒张剂"]}'::jsonb,
 '{"frequency": "每周", "items": ["心功能评估", "肺动脉压监测", "体重管理"]}'::jsonb,

('中国肺栓塞诊治与预防指南2023修订版', '呼吸系统疾病', '2023修订', '2023-07-01', '中华医学会呼吸病学分会',
 '{"key_points": ["Wells评分评估", "CTPA确诊", "抗凝治疗", "溶栓指征"]}'::jsonb,
 '["D_DIMER", "WELLS_SCORE", "CTPA_MONITOR"]',
 '{"anticoagulants": ["华法林", "利伐沙班", "达比加群"], "thrombolysis": ["阿替普酶"]}'::jsonb,
 '{"frequency": "每周", "items": ["凝血功能", "抗凝监测", "复发评估"]}'::jsonb,

('慢性乙型肝炎防治指南2022年版', '感染性疾病', '2022版', '2022-01-01', '中华医学会肝病学分会',
 '{"key_points": ["抗病毒治疗指征", "长期抑制病毒", "肝硬化监测", "肝癌筛查"]}'::jsonb,
 '["HBV_DNA", "LIVER_FUNCTION", "FIBROSCAN"]',
 '{"nucleoside": ["恩替卡韦", "替诺福韦", "丙酚替诺福韦"], "interferon": ["聚乙二醇干扰素"]}'::jsonb,
 '{"frequency": "每三个月", "items": ["病毒载量", "肝功能", "影像学检查"]}'::jsonb,

('中国原发性骨质疏松症诊疗指南2022', '骨骼疾病', '2022版', '2022-06-01', '中华医学会骨质疏松和骨矿盐疾病分会',
 '{"key_points": ["钙剂补充", "维生素D补充", "抗骨质疏松药物", "跌倒预防"]}'::jsonb,
 '["BMD_TEST", "FRAX_SCORE", "FRACTURE_RISK"]',
 '{"bisphosphonates": ["阿仑膦酸钠", "唑来膦酸"], "non_bisphosphonates": ["地舒单抗", "特立帕肽"]}'::jsonb,
 '{"frequency": "每半年", "items": ["骨密度检测", "骨折风险评估", "跌倒筛查"]}'::jsonb,

('中国类风湿关节炎诊疗指南2022', '风湿免疫性疾病', '2022版', '2022-04-01', '中华医学会风湿病学分会',
 '{"key_points": ["早期治疗", "达标治疗", "DMARDs使用", "生物制剂选择"]}'::jsonb,
 '["DAS28", "RA_ACR", "JOINT_COUNT"]',
 '{"csDMARDs": ["甲氨蝶呤", "来氟米特"], "bDMARDs": ["TNF-α抑制剂", "IL-6受体拮抗剂"]}'::jsonb,
 '{"frequency": "每月", "items": ["疾病活动度评估", "关节检查", "药物调整"]}'::jsonb),

('中国甲状腺疾病诊治指南2023', '内分泌疾病', '2023版', '2023-08-01', '中华医学会内分泌学分会',
 '{"key_points": ["甲亢药物控制", "甲减激素替代", "结节管理", "妊娠期管理"]}'::jsonb,
 '["TSH", "FT3", "FT4", "THYROID_NODULE"]',
 '{"hyperthyroidism": ["甲巯咪唑", "丙硫氧嘧啶"], "hypothyroidism": ["左甲状腺素"]}'::jsonb,
 '{"frequency": "每两个月", "items": ["甲状腺功能", "结节随访", "药物调整"]}'::jsonb,

('中国慢性肾脏病诊治指南2023', '泌尿系统疾病', '2023版', '2023-03-01', '中华医学会肾脏病学分会',
 '{"key_points": ["延缓肾功能进展", "并发症管理", "透析准备", "营养支持"]}'::jsonb,
 '["EGFR", "CREATININE", "PROTEINURIA", "CKD_STAGE"]',
 '{"conservative": ["ACEI/ARB", "纠正贫血"], "dialysis": ["血液透析", "腹膜透析"]}'::jsonb,
 '{"frequency": "每月", "items": ["肾功能评估", "血压控制", "并发症监测"]}'::jsonb);

-- ============================================================================
-- 第八部分：验证查询
-- ============================================================================

-- 验证专病配置
SELECT '专病配置数据' AS category, COUNT(*) AS count FROM specialized_disease_configs;

-- 验证患者专病记录
SELECT '患者专病记录' AS category, COUNT(*) AS count FROM patient_disease_records;

-- 验证慢性病记录
SELECT '慢性病记录' AS category, COUNT(*) AS count FROM chronic_disease_records;

-- 按疾病类型统计患者数量
SELECT
    disease_code AS 疾病代码,
    disease_name AS 疾病名称,
    COUNT(*) AS 患者数量,
    AVG(age) AS 平均年龄
FROM temp_patient_diseases
GROUP BY disease_code, disease_name
ORDER BY disease_code;

-- 清理临时函数
DROP FUNCTION IF EXISTS random_chinese_name();

-- ============================================================================
-- 说明
-- ============================================================================
-- 1. 本脚本为13种专病生成Mock数据，总计195条测试数据
-- 2. 数据结构：
--    - 专病组件配置表：13条（每种专病1条）
--    - 临床指南库：13条（每种专病1条）
--    - 患者专病记录表：195条（每种专病10-20条）
--    - 评估量表表：4条（NIHSS、CAT、ACT、DAS28）
--    - 组件注册表：12条（每种专病类型对应组件）
-- 3. 临床数据包含：
--    - 脑卒中：NIHSS评分、溶栓时间、康复评估
--    - 慢阻肺：肺功能、CAT评分、GOLD分级
--    - 高脂血症：血脂指标、心血管风险
--    - 痛风：尿酸值、发作记录
--    - 哮喘：ACT评分、用药方案
--    - 慢性支气管炎：肺功能、症状监测
--    - 肺源性心脏病：BNP、肺动脉压
--    - 肺栓塞：D-二聚体、CTPA
--    - 慢性乙型肝炎：病毒载量、肝功能
--    - 骨质疏松症：骨密度、骨折风险
--    - 类风湿关节炎：关节检查、功能评估
--    - 甲状腺疾病：甲状腺功能、结节
--    - 慢性肾脏病：eGFR、透析方案
-- 4. 运行方式：
--    psql -U postgres -d health_manager -f database/test/mock-data-chronic-diseases.sql
-- ============================================================================
