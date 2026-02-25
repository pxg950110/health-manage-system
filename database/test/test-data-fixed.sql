-- =============================================
-- 修复版测试数据生成脚本
-- 基于现有表结构调整
-- =============================================

-- =============================================
-- 1. 科室数据 (已存在20个，补充员工)
-- =============================================

-- =============================================
-- 2. 员工数据 (100人)
-- =============================================
INSERT INTO dict_staff (staff_code, staff_name, gender, dept_code, title, phone)
SELECT 
    'S' || LPAD(i::TEXT, 4, '0'),
    (ARRAY['张', '李', '王', '刘', '陈', '杨', '黄', '赵', '周', '吴'])[FLOOR(RANDOM() * 10)] ||
    (ARRAY['伟', '芳', '娜', '敏', '静', '丽', '强', '磊', '洋', '勇'])[FLOOR(RANDOM() * 10)] ||
    (ARRAY['华', '明', '红', '军', '平', '建', '文', '飞', '云', '鹏'])[FLOOR(RANDOM() * 10)],
    CASE WHEN RANDOM() > 0.5 THEN '男' ELSE '女' END,
    'D' || LPAD((i % 20 + 1)::TEXT, 3, '0'),
    (ARRAY['主任医师', '副主任医师', '主治医师', '医师', '护士长', '主管护师', '护师', '护士'])[FLOOR(RANDOM() * 8)],
    '138' || LPAD((10000000 + FLOOR(RANDOM() * 10000000))::TEXT, 8, '0')
FROM generate_series(1, 100) AS i
ON CONFLICT (staff_code) DO NOTHING;

-- =============================================
-- 3. 用户数据 (如果不存在)
-- =============================================
INSERT INTO users (username, email, hashed_password, full_name, role, is_active)
SELECT 
    'user' || i,
    'user' || i || '@health.com',
    '$2a$10$dummyHashForTestingPurposesOnly12345678',
    '测试用户' || i,
    (ARRAY['doctor', 'nurse', 'admin', 'operator'])[FLOOR(RANDOM() * 4)],
    true
FROM generate_series(1, 10) AS i
ON CONFLICT (username) DO NOTHING;

-- =============================================
-- 4. 疾病类型数据 (如果不存在)
-- =============================================
INSERT INTO disease_types (name, category, icd_code, description, follow_up_template)
VALUES
('高血压', '心血管', 'I10', '原发性高血压', '每2周随访一次，监测血压'),
('2型糖尿病', '内分泌', 'E11.9', '非胰岛素依赖型糖尿病', '每周监测血糖，每月随访'),
('冠心病', '心血管', 'I25.1', '冠状动脉粥样硬化性心脏病', '每月随访，定期复查心电图'),
('脑梗死', '神经系统', 'I63.9', '脑动脉血栓形成', '每2周随访，监测神经功能'),
('慢性肾脏病', '泌尿系统', 'N18.9', '慢性肾功能不全', '每月随访，监测肾功能'),
('慢性阻塞性肺疾病', '呼吸系统', 'J44.9', '慢阻肺', '每月随访，监测肺功能'),
('高脂血症', '代谢系统', 'E78.5', '高血脂', '每月随访，监测血脂'),
('痛风', '代谢系统', 'M10.9', '痛风性关节炎', '每月随访，监测尿酸')
ON CONFLICT DO NOTHING;

-- =============================================
-- 5. 慢病档案数据 (约800人有慢病)
-- =============================================
INSERT INTO chronic_disease_records (
    patient_id, patient_name, patient_no, 
    disease_type_id, disease_name, disease_category, 
    diagnosis_date, diagnosis_hospital, icd_code,
    severity, stage, 
    management_plan, follow_up_frequency, next_follow_up,
    status, last_follow_up_date, follow_up_count, risk_score
)
SELECT 
    p.id,
    p.name,
    p.patient_no,
    dt.id,
    dt.name,
    dt.category,
    (CURRENT_DATE - (RANDOM() * 365 * 5 * INTERVAL '1 day'))::DATE,
    (ARRAY['北京协和医院', '北京大学第一医院', '北京301医院', '北京朝阳医院', '北京友谊医院',
           '上海瑞金医院', '上海华山医院', '广州中山医院', '华西医院', '武汉同济医院'])[FLOOR(RANDOM() * 10)],
    dt.icd_code,
    (ARRAY['mild', 'moderate', 'severe'])[FLOOR(RANDOM() * 3)],
    (ARRAY['早期', '中期', '晚期', NULL])[FLOOR(RANDOM() * 4)],
    dt.follow_up_template,
    CASE WHEN dt.category = '心血管' THEN 14 
         WHEN dt.category = '内分泌' THEN 7 
         ELSE 30 END,
    CURRENT_DATE + (RANDOM() * 30 * INTERVAL '1 day'),
    (ARRAY['active', 'stable', 'controlled', 'worsening'])[FLOOR(RANDOM() * 4)],
    CURRENT_DATE - (RANDOM() * 60 * INTERVAL '1 day'),
    FLOOR(RANDOM() * 10) + 1,
    FLOOR(RANDOM() * 100)
FROM patients p
CROSS JOIN disease_types dt
WHERE p.id <= 800
AND RANDOM() > 0.6
ORDER BY p.id, RANDOM()
LIMIT 1200;

-- =============================================
-- 6. 随访记录数据 (约3000条)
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
    (ARRAY['outpatient', 'phone', 'home', 'wechat', 'video'])[FLOOR(RANDOM() * 5)],
    cdr.last_follow_up_date - (RANDOM() * 90 * INTERVAL '1 day'),
    (ARRAY['无明显不适', '轻微头晕', '乏力', '食欲下降', '睡眠欠佳', '腰酸背痛', '咳嗽咳痰', '胸闷气短', '无明显症状', '偶有心悸'])[FLOOR(RANDOM() * 10)],
    jsonb_build_object(
        'bloodPressure', jsonb_build_array(FLOOR(90 + RANDOM() * 50), FLOOR(60 + RANDOM() * 40)),
        'heartRate', FLOOR(60 + RANDOM() * 40),
        'bloodSugar', ROUND((4 + RANDOM() * 10)::NUMERIC, 1),
        'weight', ROUND((50 + RANDOM() * 40)::NUMERIC, 1)
    ),
    (ARRAY['good', 'fair', 'poor', 'none'])[FLOOR(RANDOM() * 4)],
    jsonb_build_object(
        'diet', (ARRAY['正常', '清淡', '低盐低脂', '控制饮食', '无特殊'])[FLOOR(RANDOM() * 5)],
        'exercise', (ARRAY['规律运动', '偶尔运动', '很少运动', '卧床'])[FLOOR(RANDOM() * 4)],
        'smoking', RANDOM() > 0.7,
        'drinking', RANDOM() > 0.8
    ),
    (ARRAY['improved', 'stable', 'worsened'])[FLOOR(RANDOM() * 3)],
    (ARRAY['继续当前方案', '调整用药剂量', '增加复查频次', '建议专科就诊', '加强健康教育', '定期监测指标'])[FLOOR(RANDOM() * 6)],
    (ARRAY['2周后复查', '1月后随访', '3月后复查', '病情变化随时就诊'])[FLOOR(RANDOM() * 4)]
FROM chronic_disease_records cdr
CROSS JOIN generate_series(1, FLOOR(RANDOM() * 3 + 1)) AS g
WHERE cdr.id <= 1200
LIMIT 3000;

-- =============================================
-- 7. 问卷模板数据 (匹配现有表结构)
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
     '[{"id":"q1","type":"single","title":"最近血压控制情况","options":["控制良好","偶尔偏高","经常偏高","不清楚"]},{"id":"q2","type":"single","title":"服药依从性","options":["规律服药","偶尔漏服","经常漏服","未服药"]},{"id":"q3","type":"multiple","title":"近期症状(可多选)","options":["头痛","头晕","心悸","胸闷","乏力","无症状"]}]'),
    ('糖尿病患者随访问卷', '用于糖尿病患者定期随访评估', '2型糖尿病',
     '[{"id":"q1","type":"single","title":"最近血糖控制情况","options":["控制良好","偶尔偏高","经常偏高","不清楚"]},{"id":"q2","type":"single","title":"胰岛素使用情况","options":["规律使用","偶尔使用","未使用"]},{"id":"q3","type":"multiple","title":"近期症状(可多选)","options":["多饮","多尿","多食","体重下降","乏力","视力模糊","无症状"]}]'),
    ('生活质量评估问卷', '用于评估患者整体生活质量', NULL,
     '[{"id":"q1","type":"single","title":"整体健康状况","options":["很好","较好","一般","较差","很差"]},{"id":"q2","type":"single","title":"日常活动能力","options":["完全自理","基本自理","部分依赖","完全依赖"]}]')
) AS t(title, description, disease_type, questions)
ON CONFLICT DO NOTHING;

-- =============================================
-- 8. 用户问卷答案数据 (匹配现有表结构)
-- =============================================
INSERT INTO user_questionnaires (user_id, template_id, answers, status, completed_at)
SELECT 
    (SELECT id FROM users ORDER BY RANDOM() LIMIT 1),
    (SELECT id FROM questionnaire_templates ORDER BY RANDOM() LIMIT 1),
    '[{"id":"q1","answer":"控制良好"},{"id":"q2","answer":"规律服药"},{"id":"q3","answer":["无症状"]}]'::jsonb,
    'completed',
    CURRENT_TIMESTAMP - (RANDOM() * 90 * INTERVAL '1 day')
FROM generate_series(1, 200) AS i;

-- =============================================
-- 9. AI分析记录数据 (匹配现有表结构)
-- =============================================
INSERT INTO ai_analyses (user_id, analysis_type, input_data, result, confidence_score, model_used, recommendations)
SELECT 
    (SELECT id FROM users ORDER BY RANDOM() LIMIT 1),
    (ARRAY['风险评估', '用药建议', '生活方式', '随访提醒'])[FLOOR(RANDOM() * 4)],
    jsonb_build_object(
        'patientInfo', jsonb_build_object('age', FLOOR(30 + RANDOM() * 50), 'gender', (ARRAY['男', '女'])[FLOOR(RANDOM() * 2)])
    ),
    jsonb_build_object(
        'riskLevel', (ARRAY['low', 'medium', 'high'])[FLOOR(RANDOM() * 3)],
        'score', FLOOR(RANDOM() * 100)
    ),
    ROUND((0.5 + RANDOM() * 0.5)::NUMERIC, 4),
    'glm-4',
    '["建议定期复查血压血糖", "建议加强运动锻炼", "建议控制饮食"]'::jsonb
FROM generate_series(1, 100) AS i;

-- =============================================
-- 10. CDR 诊断数据 (约2000条诊断记录)
-- =============================================
INSERT INTO cdr_diagnosis (empi, visit_id, visit_type, visit_date, dept_code, dept_name, doctor_id, doctor_name, diagnosis_type, diagnosis_code, diagnosis_name, diagnosis_date)
SELECT 
    p.empi_id,
    'V' || LPAD((100000 + FLOOR(RANDOM() * 900000))::TEXT, 6, '0'),
    (ARRAY['outpatient', 'inpatient'])[FLOOR(RANDOM() * 2)],
    (CURRENT_DATE - (RANDOM() * 730 * INTERVAL '1 day'))::DATE,
    'D' || LPAD((FLOOR(RANDOM() * 20) + 1)::TEXT, 3, '0'),
    (ARRAY['内科', '外科', '心血管内科', '内分泌科', '神经内科', '呼吸内科'])[FLOOR(RANDOM() * 6)],
    'S' || LPAD((FLOOR(RANDOM() * 100) + 1)::TEXT, 4, '0'),
    (ARRAY['张医生', '李医生', '王医生', '刘医生', '陈医生'])[FLOOR(RANDOM() * 5)],
    CASE WHEN g.i = 1 THEN 'main' ELSE 'secondary' END,
    dt.icd_code,
    dt.name,
    (CURRENT_DATE - (RANDOM() * 730 * INTERVAL '1 day'))::DATE
FROM patients p
CROSS JOIN (SELECT 1 AS i UNION SELECT 2) AS g
CROSS JOIN disease_types dt
WHERE p.id <= 800 AND RANDOM() > 0.3
ORDER BY p.id, g.i
LIMIT 2000;

-- =============================================
-- 11. CDR 处方数据 (约2000条)
-- =============================================
INSERT INTO cdr_prescription (empi, prescription_id, prescription_no, prescription_date, dept_code, dept_name, doctor_id, doctor_name, total_amount, status)
SELECT 
    p.empi_id,
    'RX' || LPAD(ROW_NUMBER() OVER ()::TEXT, 8, '0'),
    'PRE' || LPAD(ROW_NUMBER() OVER ()::TEXT, 10, '0'),
    CURRENT_TIMESTAMP - (RANDOM() * 365 * INTERVAL '1 day'),
    'D' || LPAD((FLOOR(RANDOM() * 20) + 1)::TEXT, 3, '0'),
    (ARRAY['内科', '外科', '心血管内科', '内分泌科', '神经内科'])[FLOOR(RANDOM() * 5)],
    'S' || LPAD((FLOOR(RANDOM() * 100) + 1)::TEXT, 4, '0'),
    (ARRAY['张医生', '李医生', '王医生', '刘医生', '陈医生'])[FLOOR(RANDOM() * 5)],
    ROUND((RANDOM() * 500 + 50)::NUMERIC, 2),
    'dispensed'
FROM patients p
WHERE p.id <= 600 AND RANDOM() > 0.3
LIMIT 2000;

-- =============================================
-- 统计信息
-- =============================================
SELECT '数据生成完成！' AS status;
SELECT 'dict_staff' AS table_name, COUNT(*) AS count FROM dict_staff
UNION ALL SELECT 'chronic_disease_records', COUNT(*) FROM chronic_disease_records
UNION ALL SELECT 'follow_up_records', COUNT(*) FROM follow_up_records
UNION ALL SELECT 'questionnaire_templates', COUNT(*) FROM questionnaire_templates
UNION ALL SELECT 'user_questionnaires', COUNT(*) FROM user_questionnaires
UNION ALL SELECT 'ai_analyses', COUNT(*) FROM ai_analyses
UNION ALL SELECT 'cdr_diagnosis', COUNT(*) FROM cdr_diagnosis
UNION ALL SELECT 'cdr_prescription', COUNT(*) FROM cdr_prescription;
