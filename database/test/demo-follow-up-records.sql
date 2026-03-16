-- ============================================================================
-- 随访记录演示数据
-- 生成时间：2026-03-16 09:50
-- 用途：关联慢病记录，生成真实随访数据
-- ============================================================================

-- 为每个慢病记录生成1-3条随访记录
INSERT INTO follow_up_records 
(patient_id, chronic_disease_id, follow_up_date, follow_up_type, follower_id, 
 blood_pressure_systolic, blood_pressure_diastolic, heart_rate, blood_glucose_fasting, 
 weight, symptoms, assessment, intervention, next_follow_up_date, status, created_at, updated_at)
SELECT 
    cdr.patient_id,
    cdr.id,
    CURRENT_DATE - (random() * 90)::integer,
    CASE (random() % 4)
        WHEN 0 THEN 'outpatient'
        WHEN 1 THEN 'phone'
        WHEN 2 THEN 'wechat'
        ELSE 'home'
    END,
    (random() * 10 + 1)::integer,
    CASE WHEN cdr.disease_name = '高血压' THEN (random() * 40 + 110)::integer ELSE NULL END,
    CASE WHEN cdr.disease_name = '高血压' THEN (random() * 20 + 70)::integer ELSE NULL END,
    (random() * 30 + 60)::integer,
    CASE WHEN cdr.disease_name = '2型糖尿病' THEN (random() * 4 + 5)::numeric(3,1) ELSE NULL END,
    (random() * 20 + 50)::numeric(4,1),
    CASE (random() % 4)
        WHEN 0 THEN '无明显症状'
        WHEN 1 THEN '偶有头晕'
        WHEN 2 THEN '轻度乏力'
        ELSE '食欲正常，睡眠良好'
    END,
    CASE (random() % 3)
        WHEN 0 THEN 'improved'
        WHEN 1 THEN 'stable'
        ELSE 'worsened'
    END,
    CASE (random() % 4)
        WHEN 0 THEN '继续当前用药方案'
        WHEN 1 THEN '调整用药剂量'
        WHEN 2 THEN '加强生活方式干预'
        ELSE '建议进一步检查'
    END,
    CURRENT_DATE + (random() * 60 + 15)::integer,
    'completed',
    NOW(),
    NOW()
FROM chronic_disease_records cdr
WHERE random() < 0.8  -- 80%的慢病记录有随访
ORDER BY random()
LIMIT 500;

-- 验证插入结果
SELECT 
    follow_up_type,
    COUNT(*) as count,
    AVG(blood_pressure_systolic) as avg_systolic,
    AVG(blood_pressure_diastolic) as avg_diastolic,
    AVG(blood_glucose_fasting) as avg_glucose
FROM follow_up_records
GROUP BY follow_up_type
ORDER BY count DESC;

-- 总体统计
SELECT 
    COUNT(*) as total_follow_ups,
    COUNT(DISTINCT patient_id) as unique_patients,
    AVG(blood_pressure_systolic) as avg_systolic_bp,
    AVG(blood_glucose_fasting) as avg_fasting_glucose
FROM follow_up_records;
