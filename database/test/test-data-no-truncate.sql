-- =============================================
-- 健康管理系统 - 测试数据生成脚本 (不删除现有数据版)
-- 生成 2500+ 患者及核心关联数据
-- 注意: 此脚本不会删除现有数据
-- =============================================

SET work_mem = '256MB';

-- =============================================
-- 1. 患者数据 (2500人)
-- =============================================
WITH
surnames AS (
    SELECT unnest(ARRAY['王', '李', '张', '刘', '陈', '杨', '赵', '黄', '周', '吴',
                         '徐', '孙', '马', '朱', '高', '林', '何', '郭', '罗', '梁',
                         '宋', '郑', '谢', '韩', '唐', '冯', '于', '董', '萧', '程']) AS name
),
given_names AS (
    SELECT unnest(ARRAY['伟', '芳', '娜', '敏', '静', '丽', '强', '磊', '洋', '勇',
                         '华', '明', '红', '军', '平', '建', '文', '飞', '云', '鹏',
                         '婷', '雪', '燕', '娟', '琴', '兰', '萍', '慧', '斌']) AS name
)
INSERT INTO patients (
    user_id, patient_number, first_name, last_name, full_name,
    id_number, gender_code, gender_name,
    date_of_birth, age,
    phone_number,
    emergency_contact_name, emergency_contact_phone,
    province, city, district, address,
    blood_type,
    allergies, chronic_diseases, family_history, medical_history,
    patient_status, risk_level, tags,
    created_at, updated_at
)
SELECT
    CASE WHEN RANDOM() > 0.7 THEN (FLOOR(RANDOM() * 100) + 1)::INTEGER ELSE NULL END,
    'P' || LPAD(((SELECT COALESCE(COUNT(*), 0)::INTEGER FROM patients) + i)::TEXT, 7, '0'),
    (SELECT name FROM given_names ORDER BY RANDOM() LIMIT 1),
    (SELECT name FROM surnames ORDER BY RANDOM() LIMIT 1),
    (SELECT name FROM surnames ORDER BY RANDOM() LIMIT 1) || (SELECT name FROM given_names ORDER BY RANDOM() LIMIT 1),
    LPAD((FLOOR(RANDOM() * 900000000000000000) + 100000000000000000)::BIGINT::TEXT, 18, '0'),
    CASE WHEN RANDOM() > 0.5 THEN '1' ELSE '2' END,
    CASE WHEN RANDOM() > 0.5 THEN '男' ELSE '女' END,
    (CURRENT_DATE - INTERVAL '18 years' - (RANDOM() * 67 * INTERVAL '1 year'))::DATE,
    FLOOR(18 + RANDOM() * 67)::INTEGER,
    '1' || (ARRAY['3', '5', '7', '8', '9'])[FLOOR(RANDOM() * 5)] || LPAD((FLOOR(RANDOM() * 1000000000) + 100000000)::TEXT, 9, '0'),
    (SELECT name FROM surnames ORDER BY RANDOM() LIMIT 1) || (SELECT name FROM given_names ORDER BY RANDOM() LIMIT 1),
    '1' || (ARRAY['3', '5', '7', '8', '9'])[FLOOR(RANDOM() * 5)] || LPAD((FLOOR(RANDOM() * 1000000000) + 100000000)::TEXT, 9, '0'),
    (ARRAY['北京市', '上海市', '广东省广州市', '浙江省杭州市', '江苏省南京市',
             '四川省成都市', '湖北省武汉市', '陕西省西安市', '重庆市', '天津市'])[FLOOR(RANDOM() * 11)],
    (ARRAY['朝阳区', '海淀区', '浦东新区', '徐汇区', '西湖区', '鼓楼区',
             '武侯区', '洪山区', '雁塔区', '和平区'])[FLOOR(RANDOM() * 10)],
    (ARRAY['朝阳', '海淀', '浦东', '徐汇', '西湖', '鼓楼',
             '武侯', '洪山', '雁塔', '和平'])[FLOOR(RANDOM() * 10)],
    (FLOOR(RANDOM() * 999) + 1)::TEXT || '号',
    (ARRAY['A型', 'B型', 'AB型', 'O型'])[FLOOR(RANDOM() * 4)],
    CASE WHEN RANDOM() > 0.9 THEN '["青霉素"]'::jsonb ELSE NULL END,
    CASE WHEN RANDOM() > 0.7 THEN '["高血压"]'::jsonb ELSE NULL END,
    CASE WHEN RANDOM() > 0.6 THEN '["高血压"]'::jsonb ELSE NULL END,
    CASE WHEN RANDOM() > 0.7 THEN '["阑尾切除术"]'::jsonb ELSE NULL END,
    'ACTIVE',
    CASE
        WHEN RANDOM() > 0.92 THEN 'critical'
        WHEN RANDOM() > 0.78 THEN 'high'
        WHEN RANDOM() > 0.5 THEN 'medium'
        ELSE 'low'
    END,
    CASE WHEN RANDOM() > 0.8 THEN '["VIP"]'::jsonb ELSE NULL END,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM generate_series(1, 2500) AS i;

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
FROM patients
WHERE patient_id > (SELECT COALESCE(MAX(patient_id), 0) FROM empi_master e JOIN patients p ON e.name = p.full_name LIMIT 1)
   OR NOT EXISTS (SELECT 1 FROM empi_master);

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
FROM patients p
WHERE NOT EXISTS (
    SELECT 1 FROM empi_cross_reference e
    WHERE e.source_patient_no = p.patient_number
);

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

-- =============================================
-- 6. 体检记录数据 (2000条)
-- =============================================
INSERT INTO health_exam (
    patient_id, exam_no, exam_date, exam_type, exam_org,
    conclusion, suggestion, created_at
)
SELECT
    p.patient_id,
    'EXAM' || LPAD(((SELECT COALESCE(COUNT(*), 0)::INTEGER FROM health_exam) + ROW_NUMBER() OVER (ORDER BY p.patient_id))::TEXT, 8, '0'),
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

-- =============================================
-- 7. 健康档案数据
-- =============================================
INSERT INTO health_records (
    user_id, data_type, data, source, recorded_at, created_at
)
SELECT
    p.user_id,
    (ARRAY['health_check', 'vital_signs', 'lab_result', 'diagnosis'])[FLOOR(RANDOM() * 4)],
    '健康记录 - ' || (ARRAY['体检正常', '血压偏高', '血糖偏高', '血脂异常'])[FLOOR(RANDOM() * 4)],
    'SYSTEM',
    CURRENT_DATE - (RANDOM() * 365 * INTERVAL '1 day'),
    CURRENT_TIMESTAMP
FROM patients p
WHERE p.user_id IS NOT NULL AND RANDOM() > 0.3
LIMIT 2500;

-- =============================================
-- 8. 就诊记录数据 (3000条)
-- =============================================
INSERT INTO encounters (
    patient_id, encounter_number, encounter_date, encounter_type,
    department_id, chief_complaint, encounter_status, discharge_disposition,
    created_at, updated_at
)
SELECT
    p.patient_id,
    'ENC' || LPAD(((SELECT COALESCE(COUNT(*), 0)::INTEGER FROM encounters) + ROW_NUMBER() OVER (ORDER BY p.patient_id))::TEXT, 10, '0'),
    CURRENT_DATE - (RANDOM() * 365 * 2 * INTERVAL '1 day'),
    (ARRAY['outpatient', 'emergency', 'inpatient', 'consultation'])[FLOOR(RANDOM() * 4)],
    FLOOR(RANDOM() * 30) + 1,
    (ARRAY['常规复查', '急性发病', '体检', '慢性病管理', '头痛', '发热',
             '咳嗽', '腹痛', '胸痛', '头晕'])[FLOOR(RANDOM() * 10)],
    (ARRAY['COMPLETED', 'ACTIVE', 'CANCELLED'])[FLOOR(RANDOM() * 3)],
    (ARRAY['discharged', 'admitted', 'transferred', 'referred', 'left-against-advice'])[FLOOR(RANDOM() * 5)],
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM patients p
WHERE RANDOM() > 0.3
LIMIT 3000;

-- =============================================
-- 9. 患者标签数据
-- =============================================
-- 首先创建标签分类
INSERT INTO dict_tag_category (category_code, category_name, description, sort_order)
VALUES
('RISK', '风险等级', '患者风险评估标签', 1),
('CHRONIC', '慢病类型', '慢性疾病分类标签', 2),
('SPECIAL', '特殊管理', '特殊管理人群标签', 3)
ON CONFLICT (category_code) DO NOTHING;

-- 创建标签
DO $$
DECLARE
    risk_cat_id INTEGER;
    chronic_cat_id INTEGER;
    special_cat_id INTEGER;
BEGIN
    SELECT id INTO risk_cat_id FROM dict_tag_category WHERE category_code = 'RISK' LIMIT 1;
    SELECT id INTO chronic_cat_id FROM dict_tag_category WHERE category_code = 'CHRONIC' LIMIT 1;
    SELECT id INTO special_cat_id FROM dict_tag_category WHERE category_code = 'SPECIAL' LIMIT 1;

    IF risk_cat_id IS NOT NULL THEN
        INSERT INTO dict_tag (tag_code, tag_name, category_id, color, icon, description)
        VALUES
        ('RISK_HIGH', '高危', risk_cat_id, '#E6A23C', 'warning', '高风险患者'),
        ('RISK_MEDIUM', '中危', risk_cat_id, '#409EFF', 'info', '中风险患者'),
        ('RISK_LOW', '低危', risk_cat_id, '#67C23A', 'success', '低风险患者')
        ON CONFLICT DO NOTHING;
    END IF;

    IF chronic_cat_id IS NOT NULL THEN
        INSERT INTO dict_tag (tag_code, tag_name, category_id, color, icon, description)
        VALUES
        ('CHRONIC_HTN', '高血压', chronic_cat_id, '#409EFF', 'heart', '高血压患者'),
        ('CHRONIC_DM', '糖尿病', chronic_cat_id, '#409EFF', 'sugar', '糖尿病患者'),
        ('CHRONIC_CHD', '冠心病', chronic_cat_id, '#409EFF', 'heart', '冠心病患者')
        ON CONFLICT DO NOTHING;
    END IF;

    IF special_cat_id IS NOT NULL THEN
        INSERT INTO dict_tag (tag_code, tag_name, category_id, color, icon, description)
        VALUES
        ('SPECIAL_VIP', 'VIP', special_cat_id, '#E6A23C', 'crown', 'VIP患者')
        ON CONFLICT DO NOTHING;
    END IF;
END $$;

-- 为患者分配标签
INSERT INTO patient_tags (patient_id, tag_id)
SELECT
    p.patient_id,
    (SELECT id FROM dict_tag WHERE tag_code =
        CASE
            WHEN p.risk_level = 'critical' THEN 'RISK_HIGH'
            WHEN p.risk_level = 'high' THEN 'RISK_HIGH'
            WHEN p.risk_level = 'medium' THEN 'RISK_MEDIUM'
            ELSE 'RISK_LOW'
        END)
FROM patients p
WHERE NOT EXISTS (
    SELECT 1 FROM patient_tags pt
    WHERE pt.patient_id = p.patient_id
    AND pt.tag_id = (SELECT id FROM dict_tag WHERE tag_code =
        CASE
            WHEN p.risk_level = 'critical' THEN 'RISK_HIGH'
            WHEN p.risk_level = 'high' THEN 'RISK_HIGH'
            WHEN p.risk_level = 'medium' THEN 'RISK_MEDIUM'
            ELSE 'RISK_LOW'
        END)
)
UNION ALL
SELECT
    p.patient_id,
    (SELECT id FROM dict_tag WHERE tag_code = 'CHRONIC_HTN')
FROM patients p
WHERE p.chronic_diseases IS NOT NULL AND RANDOM() > 0.4
AND NOT EXISTS (
    SELECT 1 FROM patient_tags pt
    WHERE pt.patient_id = p.patient_id
    AND pt.tag_id = (SELECT id FROM dict_tag WHERE tag_code = 'CHRONIC_HTN')
)
UNION ALL
SELECT
    p.patient_id,
    (SELECT id FROM dict_tag WHERE tag_code = 'SPECIAL_VIP')
FROM patients p
WHERE RANDOM() > 0.9
AND NOT EXISTS (
    SELECT 1 FROM patient_tags pt
    WHERE pt.patient_id = p.patient_id
    AND pt.tag_id = (SELECT id FROM dict_tag WHERE tag_code = 'SPECIAL_VIP')
);

-- =============================================
-- 统计生成的数据量
-- =============================================
SELECT
    'patients' AS table_name, COUNT(*) AS record_count FROM patients
UNION ALL SELECT 'chronic_disease_records', COUNT(*) FROM chronic_disease_records
UNION ALL SELECT 'follow_up_records', COUNT(*) FROM follow_up_records
UNION ALL SELECT 'health_exam', COUNT(*) FROM health_exam
UNION ALL SELECT 'health_records', COUNT(*) FROM health_records
UNION ALL SELECT 'encounters', COUNT(*) FROM encounters
UNION ALL SELECT 'patient_tags', COUNT(*) FROM patient_tags
UNION ALL SELECT 'empi_master', COUNT(*) FROM empi_master
ORDER BY table_name;
