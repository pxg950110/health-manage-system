-- =============================================
-- 修复版测试数据生成脚本 v2
-- 完全匹配现有表结构
-- =============================================

-- =============================================
-- 1. 员工数据 (100人) - 修复空值问题
-- =============================================
INSERT INTO dict_staff (staff_code, staff_name, gender, dept_code, title, phone)
SELECT 
    'S' || LPAD(i::TEXT, 4, '0'),
    (ARRAY['张伟', '李芳', '王娜', '刘敏', '陈静', '杨丽', '黄强', '赵磊', '周洋', '吴勇',
           '郑华', '孙明', '马红', '朱军', '胡平', '林建', '郭文', '何飞', '高云', '罗鹏'])[i],
    CASE WHEN i % 2 = 0 THEN '男' ELSE '女' END,
    'D' || LPAD(((i % 20) + 1)::TEXT, 3, '0'),
    (ARRAY['主任医师', '副主任医师', '主治医师', '医师', '护士长', '主管护师', '护师', '护士'])[i % 8 + 1],
    '138' || LPAD((10000000 + i)::TEXT, 8, '0')
FROM generate_series(1, 100) AS i
ON CONFLICT (staff_code) DO NOTHING;

-- =============================================
-- 2. 用户数据 - 匹配现有表结构
-- =============================================
INSERT INTO users (username, email, hashed_password, is_active, preferences)
SELECT 
    'user' || i,
    'user' || i || '@health.com',
    '$2a$10$dummyHashForTestingPurposesOnly12345678',
    true,
    '{}'::text
FROM generate_series(1, 10) AS i
ON CONFLICT (username) DO NOTHING;

-- =============================================
-- 3. 疾病类型数据 - 匹配现有表结构
-- =============================================
INSERT INTO disease_types (name, category, icd_code, description, symptoms, chronic)
VALUES
('高血压', '心血管', 'I10', '原发性高血压', '["头晕", "头痛", "心悸"]'::jsonb, true),
('2型糖尿病', '内分泌', 'E11.9', '非胰岛素依赖型糖尿病', '["多饮", "多尿", "多食"]'::jsonb, true),
('冠心病', '心血管', 'I25.1', '冠状动脉粥样硬化性心脏病', '["胸闷", "胸痛", "气短"]'::jsonb, true),
('脑梗死', '神经系统', 'I63.9', '脑动脉血栓形成', '["肢体无力", "言语不清", "口角歪斜"]'::jsonb, true),
('慢性肾脏病', '泌尿系统', 'N18.9', '慢性肾功能不全', '["乏力", "水肿", "尿量减少"]'::jsonb, true),
('慢性阻塞性肺疾病', '呼吸系统', 'J44.9', '慢阻肺', '["咳嗽", "咳痰", "气喘"]'::jsonb, true),
('高脂血症', '代谢系统', 'E78.5', '高血脂', '["乏力", "头晕"]'::jsonb, true),
('痛风', '代谢系统', 'M10.9', '痛风性关节炎', '["关节疼痛", "红肿", "发热"]'::jsonb, true)
ON CONFLICT (name) DO NOTHING;

-- =============================================
-- 4. 慢病档案数据 - 简化版本
-- =============================================
INSERT INTO chronic_disease_records (
    patient_id, patient_name, patient_no, 
    disease_name, disease_category, 
    diagnosis_date, diagnosis_hospital, icd_code,
    severity, management_plan, follow_up_frequency, next_follow_up,
    status, last_follow_up_date, follow_up_count, risk_score
)
SELECT 
    p.id,
    p.name,
    p.patient_no,
    dt.name,
    dt.category,
    (CURRENT_DATE - (RANDOM() * 365 * 5 * INTERVAL '1 day'))::DATE,
    (ARRAY['北京协和医院', '北京大学第一医院', '北京301医院', '上海瑞金医院', '华西医院'])[FLOOR(RANDOM() * 5) + 1],
    dt.icd_code,
    (ARRAY['mild', 'moderate', 'severe'])[FLOOR(RANDOM() * 3)],
    '定期随访，注意饮食运动',
    30,
    CURRENT_DATE + (RANDOM() * 30 * INTERVAL '1 day'),
    (ARRAY['active', 'stable', 'controlled'])[FLOOR(RANDOM() * 3)],
    CURRENT_DATE - (RANDOM() * 60 * INTERVAL '1 day'),
    FLOOR(RANDOM() * 10) + 1,
    FLOOR(RANDOM() * 100)
FROM patients p
CROSS JOIN disease_types dt
WHERE p.id <= 800 AND RANDOM() > 0.6
LIMIT 1200;

-- =============================================
-- 5. 随访记录数据 - 简化版本
-- =============================================
INSERT INTO follow_up_records (
    chronic_record_id, patient_id,
    follow_up_type, follow_up_date,
    symptoms, vital_signs,
    medication_compliance, lifestyle,
    condition_assessment, intervention, next_plan
)
SELECT 
    cdr.id,
    cdr.patient_id,
    (ARRAY['outpatient', 'phone', 'home'])[FLOOR(RANDOM() * 3)],
    cdr.last_follow_up_date - (RANDOM() * 90 * INTERVAL '1 day'),
    (ARRAY['无明显不适', '轻微头晕', '乏力', '睡眠欠佳', '无明显症状'])[FLOOR(RANDOM() * 5)],
    jsonb_build_object(
        'bloodPressure', jsonb_build_array(FLOOR(90 + RANDOM() * 50), FLOOR(60 + RANDOM() * 40)),
        'heartRate', FLOOR(60 + RANDOM() * 40),
        'bloodSugar', ROUND((4 + RANDOM() * 10)::NUMERIC, 1)
    ),
    (ARRAY['good', 'fair', 'poor'])[FLOOR(RANDOM() * 3)],
    jsonb_build_object(
        'diet', (ARRAY['正常', '清淡', '低盐低脂'])[FLOOR(RANDOM() * 3)],
        'exercise', (ARRAY['规律运动', '偶尔运动', '很少运动'])[FLOOR(RANDOM() * 3)]
    ),
    (ARRAY['improved', 'stable', 'worsened'])[FLOOR(RANDOM() * 3)],
    '继续当前方案',
    '1月后随访'
FROM chronic_disease_records cdr
WHERE cdr.id <= 500
LIMIT 1000;

-- =============================================
-- 6. 问卷模板数据
-- =============================================
INSERT INTO questionnaire_templates (title, description, disease_type, questions, is_active, created_by)
SELECT 
    t.title,
    t.description,
    t.disease_type,
    t.questions::jsonb,
    1,
    (SELECT id FROM users LIMIT 1)
FROM (VALUES
    ('高血压患者随访问卷', '用于高血压患者定期随访评估', '高血压',
     '[{"id":"q1","type":"single","title":"最近血压控制情况","options":["控制良好","偶尔偏高","经常偏高"]}]'),
    ('糖尿病患者随访问卷', '用于糖尿病患者定期随访评估', '2型糖尿病',
     '[{"id":"q1","type":"single","title":"最近血糖控制情况","options":["控制良好","偶尔偏高","经常偏高"]}]'),
    ('生活质量评估问卷', '用于评估患者整体生活质量', NULL,
     '[{"id":"q1","type":"single","title":"整体健康状况","options":["很好","较好","一般","较差"]}]')
) AS t(title, description, disease_type, questions)
ON CONFLICT DO NOTHING;

-- =============================================
-- 7. 用户问卷答案数据 - 修复user_id问题
-- =============================================
INSERT INTO user_questionnaires (user_id, template_id, answers, status, completed_at)
SELECT 
    u.id,
    qt.id,
    '[{"id":"q1","answer":"控制良好"}]'::jsonb,
    'completed',
    CURRENT_TIMESTAMP - (RANDOM() * 90 * INTERVAL '1 day')
FROM users u
CROSS JOIN questionnaire_templates qt
WHERE RANDOM() > 0.7
LIMIT 100;

-- =============================================
-- 8. AI分析记录数据 - 修复user_id问题
-- =============================================
INSERT INTO ai_analyses (user_id, analysis_type, input_data, result, confidence_score, model_used, recommendations)
SELECT 
    u.id,
    (ARRAY['风险评估', '用药建议', '生活方式', '随访提醒'])[FLOOR(RANDOM() * 4)],
    jsonb_build_object('patientInfo', jsonb_build_object('age', FLOOR(30 + RANDOM() * 50))),
    jsonb_build_object('riskLevel', (ARRAY['low', 'medium', 'high'])[FLOOR(RANDOM() * 3)], 'score', FLOOR(RANDOM() * 100)),
    ROUND((0.5 + RANDOM() * 0.5)::NUMERIC, 4),
    'glm-4',
    '["建议定期复查", "建议加强运动"]'::jsonb
FROM users u
CROSS JOIN generate_series(1, 5) AS g
WHERE RANDOM() > 0.5
LIMIT 50;

-- =============================================
-- 9. CDR 诊断数据
-- =============================================
INSERT INTO cdr_diagnosis (empi, visit_id, visit_type, visit_date, dept_code, dept_name, doctor_id, doctor_name, diagnosis_type, diagnosis_code, diagnosis_name, diagnosis_date)
SELECT 
    p.empi_id,
    'V' || LPAD((100000 + FLOOR(RANDOM() * 900000))::TEXT, 6, '0'),
    (ARRAY['outpatient', 'inpatient'])[FLOOR(RANDOM() * 2)],
    (CURRENT_DATE - (RANDOM() * 730 * INTERVAL '1 day'))::DATE,
    'D' || LPAD((FLOOR(RANDOM() * 20) + 1)::TEXT, 3, '0'),
    (ARRAY['内科', '心血管内科', '内分泌科', '神经内科', '呼吸内科'])[FLOOR(RANDOM() * 5)],
    'S' || LPAD((FLOOR(RANDOM() * 100) + 1)::TEXT, 4, '0'),
    (ARRAY['张医生', '李医生', '王医生', '刘医生', '陈医生'])[FLOOR(RANDOM() * 5)],
    CASE WHEN g.i = 1 THEN 'main' ELSE 'secondary' END,
    dt.icd_code,
    dt.name,
    (CURRENT_DATE - (RANDOM() * 730 * INTERVAL '1 day'))::DATE
FROM patients p
CROSS JOIN (SELECT 1 AS i UNION SELECT 2) AS g
CROSS JOIN disease_types dt
WHERE p.id <= 600 AND RANDOM() > 0.4
LIMIT 1500;

-- =============================================
-- 10. CDR 处方明细数据
-- =============================================
INSERT INTO cdr_prescription_item (prescription_id, drug_code, drug_name, specification, dosage, unit, frequency, usage_method, days, quantity, price, amount)
SELECT 
    cp.id,
    drug.drug_code,
    drug.drug_name,
    drug.spec,
    drug.dosage,
    drug.unit,
    drug.frequency,
    drug.usage_method,
    drug.days,
    drug.days * drug.dosage,
    drug.price,
    drug.days * drug.dosage * drug.price
FROM cdr_prescription cp
CROSS JOIN (
    SELECT * FROM (VALUES
        ('D001', '氨氯地平片', '5mg*28片', 1, '片', 'qd', '口服', 28, 2.5),
        ('D002', '缬沙坦胶囊', '80mg*7粒', 1, '粒', 'qd', '口服', 28, 3.8),
        ('D003', '二甲双胍片', '0.5g*60片', 1, '片', 'bid', '口服', 30, 0.3),
        ('D004', '阿托伐他汀钙片', '20mg*7片', 1, '片', 'qn', '口服', 28, 5.5),
        ('D005', '阿司匹林肠溶片', '100mg*30片', 1, '片', 'qd', '口服', 30, 0.5)
    ) AS t(drug_code, drug_name, spec, dosage, unit, frequency, usage_method, days, price)
    WHERE RANDOM() > 0.5
    LIMIT 2
) AS drug
WHERE cp.id <= 300
LIMIT 800;

-- =============================================
-- 统计信息
-- =============================================
SELECT '========================' AS separator;
SELECT '数据生成完成！' AS status;
SELECT '========================' AS separator;
SELECT 'dict_staff' AS table_name, COUNT(*) AS count FROM dict_staff
UNION ALL SELECT 'users', COUNT(*) FROM users
UNION ALL SELECT 'disease_types', COUNT(*) FROM disease_types
UNION ALL SELECT 'chronic_disease_records', COUNT(*) FROM chronic_disease_records
UNION ALL SELECT 'follow_up_records', COUNT(*) FROM follow_up_records
UNION ALL SELECT 'questionnaire_templates', COUNT(*) FROM questionnaire_templates
UNION ALL SELECT 'user_questionnaires', COUNT(*) FROM user_questionnaires
UNION ALL SELECT 'ai_analyses', COUNT(*) FROM ai_analyses
UNION ALL SELECT 'cdr_diagnosis', COUNT(*) FROM cdr_diagnosis
UNION ALL SELECT 'cdr_prescription', COUNT(*) FROM cdr_prescription
UNION ALL SELECT 'cdr_prescription_item', COUNT(*) FROM cdr_prescription_item;
