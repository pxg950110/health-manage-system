-- =============================================
-- 测试数据生成脚本 - 1000个患者完整数据
-- 生成时间: 2026-02-25
-- 数据库: PostgreSQL 16
-- =============================================

-- 清理现有测试数据
TRUNCATE TABLE ai_tag_task CASCADE;
TRUNCATE TABLE ai_tag_model CASCADE;
TRUNCATE TABLE ai_analyses CASCADE;
TRUNCATE TABLE user_questionnaires CASCADE;
TRUNCATE TABLE questionnaire_templates CASCADE;
TRUNCATE TABLE patient_tags CASCADE;
TRUNCATE TABLE follow_up_records CASCADE;
TRUNCATE TABLE chronic_disease_records CASCADE;
TRUNCATE TABLE health_exam CASCADE;
TRUNCATE TABLE patients CASCADE;
TRUNCATE TABLE empi_cross_reference CASCADE;
TRUNCATE TABLE empi_master CASCADE;
TRUNCATE TABLE dict_tag CASCADE;
TRUNCATE TABLE dict_tag_category CASCADE;
TRUNCATE TABLE dict_staff CASCADE;
TRUNCATE TABLE dict_department CASCADE;
TRUNCATE TABLE disease_types CASCADE;
TRUNCATE TABLE users CASCADE;

-- =============================================
-- 1. 科室数据 (20个)
-- =============================================
INSERT INTO dict_department (dept_code, dept_name, dept_alias, dept_type, sort_order) VALUES
('D001', '内科', '内一科', 'clinical', 1),
('D002', '外科', '普外科', 'clinical', 2),
('D003', '心血管内科', '心内科', 'clinical', 3),
('D004', '内分泌科', '内分泌', 'clinical', 4),
('D005', '神经内科', '神内', 'clinical', 5),
('D006', '呼吸内科', '呼吸科', 'clinical', 6),
('D007', '消化内科', '消化科', 'clinical', 7),
('D008', '肾内科', '肾内', 'clinical', 8),
('D009', '骨科', '骨科', 'clinical', 9),
('D010', '妇产科', '妇产', 'clinical', 10),
('D011', '儿科', '儿科', 'clinical', 11),
('D012', '眼科', '眼科', 'clinical', 12),
('D013', '耳鼻喉科', '五官科', 'clinical', 13),
('D014', '皮肤科', '皮科', 'clinical', 14),
('D015', '中医科', '中医', 'clinical', 15),
('D016', '急诊科', '急诊', 'clinical', 16),
('D017', 'ICU', '重症监护', 'clinical', 17),
('D018', '检验科', '检验', 'medical_tech', 18),
('D019', '影像科', '放射', 'medical_tech', 19),
('D020', '药剂科', '药房', 'medical_tech', 20);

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
FROM generate_series(1, 100) AS i;

-- =============================================
-- 3. 用户数据 (50人)
-- =============================================
INSERT INTO users (username, email, hashed_password, full_name, role)
SELECT 
    'user' || i,
    'user' || i || '@health.com',
    '$2a$10$dummyHashForTestingPurposesOnly12345678',
    (SELECT staff_name FROM dict_staff WHERE staff_code = 'S' || LPAD(i::TEXT, 4, '0')),
    (ARRAY['doctor', 'nurse', 'admin', 'operator'])[FLOOR(RANDOM() * 4)]
FROM generate_series(1, 50) AS i;

-- =============================================
-- 4. 疾病类型数据 (30种常见慢病)
-- =============================================
INSERT INTO disease_types (name, category, icd_code, description, follow_up_template) VALUES
('高血压', '心血管', 'I10', '原发性高血压', '每2周随访一次，监测血压'),
('2型糖尿病', '内分泌', 'E11.9', '非胰岛素依赖型糖尿病', '每周监测血糖，每月随访'),
('冠心病', '心血管', 'I25.1', '冠状动脉粥样硬化性心脏病', '每月随访，定期复查心电图'),
('脑梗死', '神经系统', 'I63.9', '脑动脉血栓形成', '每2周随访，监测神经功能'),
('慢性肾脏病', '泌尿系统', 'N18.9', '慢性肾功能不全', '每月随访，监测肾功能'),
('慢性阻塞性肺疾病', '呼吸系统', 'J44.9', '慢阻肺', '每月随访，监测肺功能'),
('支气管哮喘', '呼吸系统', 'J45.9', '哮喘', '每月随访，监测呼吸功能'),
('类风湿关节炎', '免疫系统', 'M06.9', '类风关', '每月随访，监测关节功能'),
('骨质疏松', '骨骼系统', 'M81.9', '骨质疏松症', '每3月随访，监测骨密度'),
('甲状腺功能减退', '内分泌', 'E03.9', '甲减', '每月随访，监测甲功'),
('甲状腺功能亢进', '内分泌', 'E05.9', '甲亢', '每月随访，监测甲功'),
('高脂血症', '代谢系统', 'E78.5', '高血脂', '每月随访，监测血脂'),
('痛风', '代谢系统', 'M10.9', '痛风性关节炎', '每月随访，监测尿酸'),
('慢性胃炎', '消化系统', 'K29.7', '慢性胃炎', '每2月随访，注意饮食'),
('消化性溃疡', '消化系统', 'K27.9', '胃溃疡', '每2月随访，定期复查胃镜'),
('慢性乙型肝炎', '消化系统', 'B18.1', '乙肝', '每3月随访，监测肝功能'),
('肝硬化', '消化系统', 'K74.6', '肝硬化', '每月随访，监测肝功能'),
('帕金森病', '神经系统', 'G20', '帕金森', '每月随访，调整用药'),
('阿尔茨海默病', '神经系统', 'G30.9', '老年痴呆', '每月随访，认知评估'),
('癫痫', '神经系统', 'G40.9', '癫痫', '每月随访，监测脑电图'),
('抑郁症', '精神系统', 'F32.9', '抑郁症', '每2周随访，心理评估'),
('焦虑症', '精神系统', 'F41.9', '焦虑症', '每2周随访，心理评估'),
('恶性肿瘤术后', '肿瘤', 'C80.1', '恶性肿瘤', '每月随访，定期复查'),
('前列腺增生', '泌尿系统', 'N40', '前列腺肥大', '每3月随访，监测PSA'),
('慢性前列腺炎', '泌尿系统', 'N41.1', '前列腺炎', '每月随访，注意生活习惯'),
('颈椎病', '骨骼系统', 'M47.9', '颈椎病', '每2月随访，物理治疗'),
('腰椎间盘突出', '骨骼系统', 'M51.1', '腰突症', '每2月随访，物理治疗'),
('青光眼', '眼科', 'H40.9', '青光眼', '每月随访，监测眼压'),
('白内障', '眼科', 'H25.9', '白内障', '每3月随访，评估手术时机'),
('糖尿病视网膜病变', '眼科', 'E11.3', '糖网', '每月随访，眼底检查');

-- =============================================
-- 5. 标签分类和标签数据
-- =============================================
INSERT INTO dict_tag_category (category_code, category_name, description, sort_order) VALUES
('risk', '风险等级', '患者风险评估标签', 1),
('chronic', '慢病类型', '慢性疾病分类标签', 2),
('care', '照护级别', '护理照护级别标签', 3),
('lifestyle', '生活方式', '生活习惯标签', 4);

INSERT INTO dict_tag (tag_code, tag_name, category_id, color, icon, description) VALUES
-- 风险等级
('RISK_HIGH', '高危', 1, '#F56C6C', 'warning', '高风险患者'),
('RISK_MEDIUM', '中危', 1, '#E6A23C', 'info', '中风险患者'),
('RISK_LOW', '低危', 1, '#67C23A', 'success', '低风险患者'),
-- 慢病类型
('CHRONIC_HTN', '高血压', 2, '#409EFF', 'heart', '高血压患者'),
('CHRONIC_DM', '糖尿病', 2, '#409EFF', 'sugar', '糖尿病患者'),
('CHRONIC_CHD', '冠心病', 2, '#409EFF', 'heart', '冠心病患者'),
-- 照护级别
('CARE_LEVEL1', '一级照护', 3, '#909399', 'star', '需要一级照护'),
('CARE_LEVEL2', '二级照护', 3, '#909399', 'star', '需要二级照护'),
('CARE_LEVEL3', '三级照护', 3, '#909399', 'star', '需要三级照护'),
-- 生活方式
('LIFE_SMOKING', '吸烟', 4, '#909399', 'smoking', '吸烟者'),
('LIFE_DRINKING', '饮酒', 4, '#909399', 'drink', '饮酒者'),
('LIFE_EXERCISE', '运动', 4, '#67C23A', 'run', '规律运动');

-- =============================================
-- 6. 患者数据 (1000人)
-- =============================================

-- 姓氏和名字库
WITH 
surnames AS (
    SELECT unnest(ARRAY['张', '李', '王', '刘', '陈', '杨', '黄', '赵', '周', '吴', 
                         '郑', '孙', '马', '朱', '胡', '林', '郭', '何', '高', '罗']) AS name
),
given_names AS (
    SELECT unnest(ARRAY['伟', '芳', '娜', '敏', '静', '丽', '强', '磊', '洋', '勇',
                         '华', '明', '红', '军', '平', '建', '文', '飞', '云', '鹏',
                         '婷', '雪', '燕', '涛', '杰', '辉', '鹏', '超', '波', '宇']) AS name
),
-- 生成1000个患者
patient_data AS (
    SELECT 
        i,
        'P' || LPAD(i::TEXT, 6, '0') AS patient_no,
        (SELECT name FROM surnames ORDER BY RANDOM() LIMIT 1) || 
        (SELECT name FROM given_names ORDER BY RANDOM() LIMIT 1) ||
        CASE WHEN RANDOM() > 0.7 THEN (SELECT name FROM given_names ORDER BY RANDOM() LIMIT 1) ELSE '' END AS name,
        CASE WHEN RANDOM() > 0.52 THEN '男' ELSE '女' END AS gender,
        (CURRENT_DATE - INTERVAL '18 years' - (RANDOM() * 60 * INTERVAL '1 year'))::DATE AS birth_date,
        LPAD((FLOOR(RANDOM() * 90000000000000) + 100000000000000)::TEXT, 18, '0') AS id_card,
        '1' || CASE WHEN RANDOM() > 0.5 THEN '38' ELSE '39' END || LPAD(FLOOR(RANDOM() * 100000000)::TEXT, 8, '0') AS phone,
        (ARRAY['北京市朝阳区', '北京市海淀区', '北京市西城区', '北京市东城区', '北京市丰台区',
               '上海市浦东新区', '上海市徐汇区', '上海市静安区', '广州市天河区', '深圳市南城区',
               '杭州市西湖区', '南京市鼓楼区', '成都市武侯区', '武汉市洪山区', '西安市雁塔区'])[FLOOR(RANDOM() * 15)] ||
        (FLOOR(RANDOM() * 1000) + 1)::TEXT || '号' AS address
    FROM generate_series(1, 1000) AS i
)
INSERT INTO patients (patient_no, name, gender, birth_date, id_card, phone, address)
SELECT patient_no, name, gender, birth_date, id_card, phone, address
FROM patient_data;

-- =============================================
-- 7. EMPI主索引数据 (基于患者)
-- =============================================
INSERT INTO empi_master (empi_id, name, gender, birth_date, id_card, phone, source_system)
SELECT 
    'EMPI' || LPAD(id::TEXT, 8, '0'),
    name,
    gender,
    birth_date,
    id_card,
    phone,
    'health_system'
FROM patients;

-- 更新患者EMPI关联
UPDATE patients p SET empi_id = 'EMPI' || LPAD(p.id::TEXT, 8, '0');

-- =============================================
-- 8. 慢病档案数据 (约800人有慢病)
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
-- 9. 随访记录数据 (约3000条)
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
-- 10. 体检记录数据 (约1500条)
-- =============================================
INSERT INTO health_exam (
    patient_id, exam_no, exam_date, exam_type, exam_org,
    conclusion, suggestion
)
SELECT 
    p.id,
    'EXAM' || LPAD(ROW_NUMBER() OVER ()::TEXT, 8, '0'),
    (CURRENT_DATE - (RANDOM() * 730 * INTERVAL '1 day'))::DATE,
    (ARRAY['年度体检', '入职体检', '专项体检', '复查', '体检'])[FLOOR(RANDOM() * 5)],
    (ARRAY['健康管理中心', '体检中心', '医院体检科'])[FLOOR(RANDOM() * 3)],
    (ARRAY['体检结果基本正常', '血压偏高，建议复查', '血糖偏高，建议内分泌科就诊', '血脂偏高，建议控制饮食',
           '肝功能轻度异常', '肾功能轻度异常', '心电图ST-T改变', '胸部CT未见明显异常', '腹部B超轻度脂肪肝'])[FLOOR(RANDOM() * 9)],
    (ARRAY['建议定期复查', '建议低盐低脂饮食', '建议适量运动', '建议戒烟限酒', '建议控制体重', '建议规律作息', '建议3个月后复查'])[FLOOR(RANDOM() * 7)]
FROM patients p
WHERE p.id <= 800 AND RANDOM() > 0.4
LIMIT 1500;

-- =============================================
-- 11. 患者标签关联
-- =============================================
-- 为患者添加风险标签
INSERT INTO patient_tags (patient_id, tag_id)
SELECT 
    p.id,
    CASE 
        WHEN RANDOM() > 0.8 THEN 1  -- 高危
        WHEN RANDOM() > 0.5 THEN 2  -- 中危
        ELSE 3  -- 低危
    END
FROM patients p
WHERE p.id <= 800;

-- 为慢病患者添加慢病标签
INSERT INTO patient_tags (patient_id, tag_id)
SELECT DISTINCT
    cdr.patient_id,
    CASE 
        WHEN cdr.disease_name LIKE '%高血压%' THEN 4
        WHEN cdr.disease_name LIKE '%糖尿病%' THEN 5
        ELSE 6
    END
FROM chronic_disease_records cdr
WHERE cdr.patient_id NOT IN (
    SELECT patient_id FROM patient_tags WHERE tag_id IN (4, 5, 6)
)
LIMIT 200;

-- =============================================
-- 12. 问卷模板数据
-- =============================================
INSERT INTO questionnaire_templates (title, description, category, questions, is_active) VALUES
('高血压患者随访问卷', '用于高血压患者定期随访评估', 'chronic', 
 '[{"id":"q1","type":"single","title":"最近血压控制情况","options":["控制良好","偶尔偏高","经常偏高","不清楚"]},{"id":"q2","type":"single","title":"服药依从性","options":["规律服药","偶尔漏服","经常漏服","未服药"]},{"id":"q3","type":"multiple","title":"近期症状(可多选)","options":["头痛","头晕","心悸","胸闷","乏力","无症状"]},{"id":"q4","type":"single","title":"生活方式改善","options":["已改善","部分改善","未改善"]}]'::jsonb, true),

('糖尿病患者随访问卷', '用于糖尿病患者定期随访评估', 'chronic',
 '[{"id":"q1","type":"single","title":"最近血糖控制情况","options":["控制良好","偶尔偏高","经常偏高","不清楚"]},{"id":"q2","type":"single","title":"胰岛素使用情况","options":["规律使用","偶尔使用","未使用"]},{"id":"q3","type":"multiple","title":"近期症状(可多选)","options":["多饮","多尿","多食","体重下降","乏力","视力模糊","无症状"]},{"id":"q4","type":"single","title":"饮食控制","options":["严格控制","基本控制","未控制"]}]'::jsonb, true),

('生活质量评估问卷', '用于评估患者整体生活质量', 'general',
 '[{"id":"q1","type":"single","title":"整体健康状况","options":["很好","较好","一般","较差","很差"]},{"id":"q2","type":"single","title":"日常活动能力","options":["完全自理","基本自理","部分依赖","完全依赖"]},{"id":"q3","type":"single","title":"睡眠质量","options":["很好","较好","一般","较差","很差"]},{"id":"q4","type":"single","title":"情绪状态","options":["很好","较好","一般","较差","很差"]}]'::jsonb, true);

-- =============================================
-- 13. 用户问卷答案数据
-- =============================================
INSERT INTO user_questionnaires (patient_id, template_id, answers, score, status, submitted_at)
SELECT 
    cdr.patient_id,
    (FLOOR(RANDOM() * 3) + 1)::BIGINT,
    '[{"id":"q1","answer":"控制良好"},{"id":"q2","answer":"规律服药"},{"id":"q3","answer":["无症状"]},{"id":"q4","answer":"已改善"}]'::jsonb,
    FLOOR(RANDOM() * 30) + 70,
    'completed',
    CURRENT_TIMESTAMP - (RANDOM() * 90 * INTERVAL '1 day')
FROM chronic_disease_records cdr
WHERE RANDOM() > 0.5
LIMIT 500;

-- =============================================
-- 14. AI分析记录数据
-- =============================================
INSERT INTO ai_analyses (patient_id, analysis_type, input_data, result, suggestions)
SELECT 
    p.id,
    (ARRAY['风险评估', '用药建议', '生活方式', '随访提醒'])[FLOOR(RANDOM() * 4)],
    jsonb_build_object(
        'patientInfo', jsonb_build_object('age', EXTRACT(YEAR FROM AGE(p.birth_date)), 'gender', p.gender),
        'chronicDiseases', (SELECT jsonb_agg(disease_name) FROM chronic_disease_records WHERE patient_id = p.id)
    ),
    jsonb_build_object(
        'riskLevel', (ARRAY['low', 'medium', 'high'])[FLOOR(RANDOM() * 3)],
        'score', FLOOR(RANDOM() * 100),
        'factors', jsonb_build_array('年龄', '慢病数量', '生活方式')
    ),
    (ARRAY['建议定期复查血压血糖', '建议加强运动锻炼', '建议控制饮食', '建议规律作息', '建议戒烟限酒', '建议按时服药', '建议定期随访'])[FLOOR(RANDOM() * 7)]
FROM patients p
WHERE p.id <= 500 AND RANDOM() > 0.5
LIMIT 300;

-- =============================================
-- 统计信息
-- =============================================
SELECT '数据生成完成！' AS status;
SELECT '科室' AS table_name, COUNT(*) AS count FROM dict_department
UNION ALL SELECT '员工', COUNT(*) FROM dict_staff
UNION ALL SELECT '用户', COUNT(*) FROM users
UNION ALL SELECT '疾病类型', COUNT(*) FROM disease_types
UNION ALL SELECT '患者', COUNT(*) FROM patients
UNION ALL SELECT 'EMPI主索引', COUNT(*) FROM empi_master
UNION ALL SELECT '慢病档案', COUNT(*) FROM chronic_disease_records
UNION ALL SELECT '随访记录', COUNT(*) FROM follow_up_records
UNION ALL SELECT '体检记录', COUNT(*) FROM health_exam
UNION ALL SELECT '患者标签', COUNT(*) FROM patient_tags
UNION ALL SELECT '问卷模板', COUNT(*) FROM questionnaire_templates
UNION ALL SELECT '用户问卷', COUNT(*) FROM user_questionnaires
UNION ALL SELECT 'AI分析', COUNT(*) FROM ai_analyses;
