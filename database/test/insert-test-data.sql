-- =============================================
-- 测试数据补充脚本
-- 为已存在的1000个患者生成慢病档案和随访记录
-- 生成时间: 2026-03-16
-- =============================================

-- 确保疾病类型数据存在
INSERT INTO disease_types (name, category, icd_code, description, status)
SELECT * FROM (
    VALUES
    ('高血压', '心血管', 'I10', '原发性高血压', 1),
    ('2型糖尿病', '内分泌', 'E11.9', '非胰岛素依赖型糖尿病', 1),
    ('冠心病', '心血管', 'I25.1', '冠状动脉粥样硬化性心脏病', 1),
    ('脑梗死', '神经系统', 'I63.9', '脑动脉血栓形成', 1),
    ('慢性肾脏病', '泌尿系统', 'N18.9', '慢性肾功能不全', 1),
    ('慢性阻塞性肺疾病', '呼吸系统', 'J44.9', '慢阻肺', 1),
    ('支气管哮喘', '呼吸系统', 'J45.9', '哮喘', 1),
    ('骨质疏松', '骨骼系统', 'M81.9', '骨质疏松症', 1),
    ('甲状腺功能减退', '内分泌', 'E03.9', '甲减', 1),
    ('高脂血症', '代谢系统', 'E78.5', '高血脂', 1)
) AS v(name, category, icd_code, description, status)
WHERE NOT EXISTS (
    SELECT 1 FROM disease_types WHERE name = v.name
);

-- =============================================
-- 为患者生成慢病档案（约800条）
-- =============================================
INSERT INTO chronic_disease_records (
    patient_id, patient_name, patient_no,
    disease_type_id, disease_name, disease_category,
    diagnosis_date, diagnosis_hospital, icd_code,
    severity, stage, management_plan,
    follow_up_frequency, next_follow_up,
    status, last_follow_up_date, follow_up_count, risk_score,
    created_at, updated_at
)
SELECT 
    p.id,
    p.name,
    p.patient_no,
    dt.id,
    dt.name,
    dt.category,
    (CURRENT_DATE - (RANDOM() * 365 * 5 || ' days')::interval)::date,
    (ARRAY['北京协和医院', '北京大学第一医院', '北京301医院', '北京朝阳医院', '北京友谊医院',
           '上海瑞金医院', '上海华山医院', '广州中山医院', '华西医院', '武汉同济医院'])[FLOOR(RANDOM() * 10) + 1],
    dt.icd_code,
    (ARRAY['mild', 'moderate', 'severe'])[FLOOR(RANDOM() * 3) + 1],
    (ARRAY['早期', '中期', '晚期', NULL])[FLOOR(RANDOM() * 4) + 1],
    dt.description,
    CASE WHEN dt.category = '心血管' THEN 14 
         WHEN dt.category = '内分泌' THEN 7 
         ELSE 30 END,
    CURRENT_DATE + (RANDOM() * 30 || ' days')::interval,
    (ARRAY['active', 'stable', 'controlled', 'worsening'])[FLOOR(RANDOM() * 4) + 1],
    CURRENT_DATE - (RANDOM() * 60 || ' days')::interval,
    FLOOR(RANDOM() * 10) + 1,
    FLOOR(RANDOM() * 100),
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM patients p
CROSS JOIN disease_types dt
WHERE p.id <= 800
AND RANDOM() > 0.6
ORDER BY p.id, RANDOM()
LIMIT 800;

-- =============================================
-- 为慢病患者生成随访记录（约2000条）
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
    (ARRAY['outpatient', 'phone', 'home', 'wechat', 'video'])[FLOOR(RANDOM() * 5) + 1],
    cdr.last_follow_up_date - (RANDOM() * 90 || ' days')::interval,
    (ARRAY['无明显不适', '轻微头晕', '乏力', '食欲下降', '睡眠欠佳', '腰酸背痛', '咳嗽咳痰', '胸闷气短', '无明显症状', '偶有心悸'])[FLOOR(RANDOM() * 10) + 1],
    jsonb_build_object(
        'bloodPressure', jsonb_build_array(FLOOR(90 + RANDOM() * 50), FLOOR(60 + RANDOM() * 40)),
        'heartRate', FLOOR(60 + RANDOM() * 40),
        'bloodSugar', ROUND((4 + RANDOM() * 10)::numeric, 1),
        'weight', ROUND((50 + RANDOM() * 40)::numeric, 1)
    ),
    (ARRAY['good', 'fair', 'poor', 'none'])[FLOOR(RANDOM() * 4) + 1],
    jsonb_build_object(
        'diet', (ARRAY['正常', '清淡', '低盐低脂', '控制饮食', '无特殊'])[FLOOR(RANDOM() * 5) + 1],
        'exercise', (ARRAY['规律运动', '偶尔运动', '很少运动', '卧床'])[FLOOR(RANDOM() * 4) + 1],
        'smoking', RANDOM() > 0.7,
        'drinking', RANDOM() > 0.8
    ),
    (ARRAY['improved', 'stable', 'worsened'])[FLOOR(RANDOM() * 3) + 1],
    (ARRAY['继续当前方案', '调整用药剂量', '增加复查频次', '建议专科就诊', '加强健康教育', '定期监测指标'])[FLOOR(RANDOM() * 6) + 1],
    (ARRAY['2周后复查', '1月后随访', '3月后复查', '病情变化随时就诊'])[FLOOR(RANDOM() * 4) + 1],
    CURRENT_TIMESTAMP
FROM chronic_disease_records cdr
WHERE cdr.id IN (
    SELECT id FROM chronic_disease_records ORDER BY RANDOM() LIMIT 500
)
LIMIT 2000;

-- 更新患者的风险等级
UPDATE patients
SET 
    risk_level = CASE 
        WHEN RANDOM() > 0.8 THEN 'high'
        WHEN RANDOM() > 0.5 THEN 'medium'
        ELSE 'low'
    END,
    status = 'active'
WHERE id <= 800;

-- =============================================
-- 统计信息
-- =============================================
SELECT '数据生成完成！' AS status;
SELECT 
    '患者' AS table_name, COUNT(*) AS count FROM patients
UNION ALL SELECT '慢病档案', COUNT(*) FROM chronic_disease_records
UNION ALL SELECT '随访记录', COUNT(*) FROM follow_up_records
UNION ALL SELECT '疾病类型', COUNT(*) FROM disease_types;
