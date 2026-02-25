-- =============================================
-- 测试数据生成脚本 - 兼容当前表结构
-- 生成时间: 2026-02-25
-- =============================================

-- 清理现有测试数据
TRUNCATE TABLE ai_tag_task CASCADE;
TRUNCATE TABLE ai_analyses CASCADE;
TRUNCATE TABLE user_questionnaires CASCADE;
TRUNCATE TABLE patient_tags CASCADE;
TRUNCATE TABLE follow_up_records CASCADE;
TRUNCATE TABLE chronic_disease_records CASCADE;
TRUNCATE TABLE health_exam CASCADE;
TRUNCATE TABLE patients CASCADE;
TRUNCATE TABLE empi_cross_reference CASCADE;
TRUNCATE TABLE empi_master CASCADE;
TRUNCATE TABLE dict_tag CASCADE;
TRUNCATE TABLE dict_tag_category CASCADE;
TRUNCATE TABLE disease_types CASCADE;
TRUNCATE TABLE users CASCADE;

-- =============================================
-- 1. 性别代码数据
-- =============================================
INSERT INTO gender_codes (gender_code, gender_name) VALUES
('M', '男'), ('F', '女'), ('O', '其他')
ON CONFLICT (gender_code) DO NOTHING;

-- =============================================
-- 2. 用户数据 (10人)
-- =============================================
INSERT INTO users (username, email, hashed_password, full_name, role, is_active)
SELECT
    'user' || i,
    'user' || i || '@health.com',
    '$2a$10$dummyHashForTestingPurposesOnly12345678',
    '测试用户' || i,
    (ARRAY['doctor', 'nurse', 'admin'])[FLOOR(RANDOM() * 3) + 1],
    true
FROM generate_series(1, 10) AS i;

-- =============================================
-- 3. 疾病类型数据 (15种常见慢病)
-- =============================================
INSERT INTO disease_types (name, category, icd_code, description, follow_up_template, sort_order, status, created_at) VALUES
('高血压', '心血管', 'I10', '原发性高血压', '每2周随访一次，监测血压', 1, 1, CURRENT_TIMESTAMP),
('2型糖尿病', '内分泌', 'E11.9', '非胰岛素依赖型糖尿病', '每周监测血糖，每月随访', 2, 1, CURRENT_TIMESTAMP),
('冠心病', '心血管', 'I25.1', '冠状动脉粥样硬化性心脏病', '每月随访，定期复查心电图', 3, 1, CURRENT_TIMESTAMP),
('脑梗死', '神经系统', 'I63.9', '脑动脉血栓形成', '每2周随访，监测神经功能', 4, 1, CURRENT_TIMESTAMP),
('慢性肾脏病', '泌尿系统', 'N18.9', '慢性肾功能不全', '每月随访，监测肾功能', 5, 1, CURRENT_TIMESTAMP),
('慢性阻塞性肺疾病', '呼吸系统', 'J44.9', '慢阻肺', '每月随访，监测肺功能', 6, 1, CURRENT_TIMESTAMP),
('支气管哮喘', '呼吸系统', 'J45.9', '哮喘', '每月随访，监测呼吸功能', 7, 1, CURRENT_TIMESTAMP),
('类风湿关节炎', '免疫系统', 'M06.9', '类风关', '每月随访，监测关节功能', 8, 1, CURRENT_TIMESTAMP),
('骨质疏松', '骨骼系统', 'M81.9', '骨质疏松症', '每3月随访，监测骨密度', 9, 1, CURRENT_TIMESTAMP),
('甲状腺功能减退', '内分泌', 'E03.9', '甲减', '每月随访，监测甲功', 10, 1, CURRENT_TIMESTAMP),
('甲状腺功能亢进', '内分泌', 'E05.9', '甲亢', '每月随访，监测甲功', 11, 1, CURRENT_TIMESTAMP),
('高脂血症', '代谢系统', 'E78.5', '高血脂', '每月随访，监测血脂', 12, 1, CURRENT_TIMESTAMP),
('痛风', '代谢系统', 'M10.9', '痛风性关节炎', '每月随访，监测尿酸', 13, 1, CURRENT_TIMESTAMP),
('慢性胃炎', '消化系统', 'K29.7', '慢性胃炎', '每2月随访，注意饮食', 14, 1, CURRENT_TIMESTAMP),
('消化性溃疡', '消化系统', 'K27.9', '胃溃疡', '每2月随访，定期复查胃镜', 15, 1, CURRENT_TIMESTAMP);

-- =============================================
-- 4. 标签分类
-- =============================================
INSERT INTO dict_tag_category (category_code, category_name, description, sort_order) VALUES
('RISK', '风险等级', '患者风险等级分类', 1),
('CHRONIC', '慢性病', '慢性病标签', 2),
('CARE', '护理级别', '护理需求级别', 3);

-- =============================================
-- 5. 标签数据
-- =============================================
INSERT INTO dict_tag (tag_code, tag_name, category_id, color, icon, description, is_system, is_active, created_at)
SELECT
    'TAG' || LPAD(i::TEXT, 3, '0'),
    (ARRAY['高风险', '中风险', '低风险', '糖尿病', '高血压', '冠心病', '重点管理', '一般管理', '需要随访', '稳定'])[i],
    CASE WHEN i <= 3 THEN 1 WHEN i <= 7 THEN 2 ELSE 3 END,
    (ARRAY['#ff0000', '#ff9900', '#00ff00', '#0066ff', '#6600ff', '#ff00ff', '#ffff00', '#00ffff', '#ff6600', '#00cc00'])[i],
    NULL,
    '测试标签' || i,
    true,
    true,
    CURRENT_TIMESTAMP
FROM generate_series(1, 10) AS i;

-- =============================================
-- 6. 患者数据 (100人)
-- =============================================
INSERT INTO patients (
    patient_number, first_name, last_name, full_name,
    gender_code, gender_name, date_of_birth, age,
    id_number, phone_number, address,
    province, city, district,
    patient_status, registration_date,
    blood_type, allergies, chronic_diseases, family_history
)
SELECT
    'P' || LPAD(i::TEXT, 6, '0'),
    (ARRAY['伟', '芳', '娜', '敏', '静', '丽', '强', '磊', '洋', '勇'])[FLOOR(RANDOM() * 10) + 1],
    (ARRAY['张', '李', '王', '刘', '陈', '杨', '黄', '赵', '周', '吴'])[FLOOR(RANDOM() * 10) + 1],
    (ARRAY['张', '李', '王', '刘', '陈', '杨', '黄', '赵', '周', '吴'])[FLOOR(RANDOM() * 10) + 1] ||
     (ARRAY['伟', '芳', '娜', '敏', '静', '丽', '强', '磊', '洋', '勇'])[FLOOR(RANDOM() * 10) + 1],
    CASE WHEN RANDOM() > 0.5 THEN 'M' ELSE 'F' END,
    CASE WHEN RANDOM() > 0.5 THEN '男' ELSE '女' END,
    CURRENT_DATE - (FLOOR(RANDOM() * 60 + 20) || ' years')::INTERVAL,
    FLOOR(RANDOM() * 60 + 20),
    LPAD((FLOOR(RANDOM() * 900000000000000000 + 100000000000000000))::TEXT, 18, '0'),
    '1' || LPAD((FLOOR(RANDOM() * 90000000000 + 10000000000))::TEXT, 10, '0'),
    (ARRAY['北京市朝阳区', '上海市浦东新区', '广州市天河区', '深圳市福田区', '杭州市西湖区'])[FLOOR(RANDOM() * 5) + 1],
    (ARRAY['北京', '上海', '广州', '深圳', '杭州'])[FLOOR(RANDOM() * 5) + 1],
    (ARRAY['朝阳', '浦东', '天河', '福田', '西湖'])[FLOOR(RANDOM() * 5) + 1],
    'ACTIVE',
    CURRENT_TIMESTAMP - (FLOOR(RANDOM() * 365) || ' days')::INTERVAL,
    (ARRAY['A', 'B', 'AB', 'O'])[FLOOR(RANDOM() * 4) + 1],
    NULL,
    NULL,
    NULL
FROM generate_series(1, 100) AS i;

-- =============================================
-- 7. EMPI 主索引数据
-- =============================================
INSERT INTO empi_master (empi_id, name, gender, birth_date, id_card, phone, source_system, created_at)
SELECT
    'EMPI' || LPAD(patient_id::TEXT, 8, '0'),
    full_name,
    gender_name,
    date_of_birth,
    id_number,
    phone_number,
    'LOCAL',
    CURRENT_TIMESTAMP
FROM patients
WHERE patient_id <= 50;

-- =============================================
-- 8. 慢病档案数据
-- =============================================
INSERT INTO chronic_disease_records (
    patient_id, patient_name, patient_no,
    disease_type_id, disease_name, disease_category,
    diagnosis_date, severity, status,
    follow_up_frequency, risk_score, created_at, updated_at
)
SELECT
    p.patient_id,
    p.full_name,
    p.patient_number,
    dt.id,
    dt.name,
    dt.category,
    CURRENT_DATE - (FLOOR(RANDOM() * 365) || ' days')::INTERVAL,
    (ARRAY['轻度', '中度', '重度'])[FLOOR(RANDOM() * 3) + 1],
    'active',
    30,
    FLOOR(RANDOM() * 100),
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM patients p
CROSS JOIN disease_types dt
WHERE p.patient_id <= 30 AND dt.id <= 10
LIMIT 50;

-- =============================================
-- 9. 随访记录数据
-- =============================================
INSERT INTO follow_up_records (
    chronic_record_id, patient_id, follow_up_type, follow_up_date,
    symptoms, condition_assessment, created_at
)
SELECT
    cdr.id,
    cdr.patient_id,
    (ARRAY['电话随访', '门诊随访', '上门随访'])[FLOOR(RANDOM() * 3) + 1],
    CURRENT_TIMESTAMP - (FLOOR(RANDOM() * 30) || ' days')::INTERVAL,
    '患者自述情况良好',
    (ARRAY['稳定', '好转', '恶化'])[FLOOR(RANDOM() * 3) + 1],
    CURRENT_TIMESTAMP
FROM chronic_disease_records cdr
WHERE cdr.id <= 30;

-- =============================================
-- 10. 患者标签数据
-- =============================================
INSERT INTO patient_tags (patient_id, empi_id, tag_id, is_manual, is_current, created_at)
SELECT
    p.patient_id,
    em.id,
    t.id,
    true,
    true,
    CURRENT_TIMESTAMP
FROM patients p
CROSS JOIN dict_tag t
CROSS JOIN empi_master em
WHERE p.patient_id <= 20 AND t.id <= 5 AND p.full_name = em.name
LIMIT 50;

-- =============================================
-- 11. 问卷模板数据
-- =============================================
INSERT INTO questionnaire_templates (title, description, category, questions, is_active, created_at) VALUES
('高血压随访问卷', '高血压患者随访评估', 'chronic', '{"questions": [{"id": 1, "text": "您今天的血压是多少？"}]}'::JSONB, true, CURRENT_TIMESTAMP),
('糖尿病生活质量评估', '糖尿病患者生活质量调查', 'chronic', '{"questions": [{"id": 1, "text": "您最近一周血糖控制情况如何？"}]}'::JSONB, true, CURRENT_TIMESTAMP),
('患者满意度调查', '医疗服务满意度评价', 'general', '{"questions": [{"id": 1, "text": "您对本次就诊满意吗？"}]}'::JSONB, true, CURRENT_TIMESTAMP);

-- =============================================
-- 12. 用户问卷数据
-- =============================================
INSERT INTO user_questionnaires (patient_id, template_id, answers, score, status, submitted_at)
SELECT
    p.patient_id,
    qt.id,
    '{"answers": [{"questionId": 1, "answer": "正常"}]}'::JSONB,
    FLOOR(RANDOM() * 100),
    'completed',
    CURRENT_TIMESTAMP - (FLOOR(RANDOM() * 7) || ' days')::INTERVAL
FROM patients p
CROSS JOIN questionnaire_templates qt
WHERE p.patient_id <= 10 AND qt.id <= 2
LIMIT 15;

-- =============================================
-- 13. AI 分析记录
-- =============================================
INSERT INTO ai_analyses (patient_id, analysis_type, input_data, result, suggestions, created_at)
SELECT
    p.patient_id,
    (ARRAY['health_risk', 'disease_prediction', 'treatment_recommendation'])[FLOOR(RANDOM() * 3) + 1],
    '{"age": 45, "gender": "M"}'::JSONB,
    '{"risk_level": "medium"}'::JSONB,
    ARRAY['建议定期随访', '注意饮食控制', '适量运动'],
    CURRENT_TIMESTAMP - (FLOOR(RANDOM() * 30) || ' days')::INTERVAL
FROM patients p
WHERE p.patient_id <= 20;

-- =============================================
-- 显示统计结果
-- =============================================
SELECT '===== 测试数据生成完成 =====' AS summary;

SELECT
    '基础数据' AS category,
    '' AS table_name,
    '' AS count
UNION ALL
SELECT '', '用户', COUNT(*)::TEXT FROM users
UNION ALL
SELECT '', '疾病类型', COUNT(*)::TEXT FROM disease_types
UNION ALL
SELECT '', '标签分类', COUNT(*)::TEXT FROM dict_tag_category
UNION ALL
SELECT '', '标签', COUNT(*)::TEXT FROM dict_tag
UNION ALL
SELECT '', '患者', COUNT(*)::TEXT FROM patients
UNION ALL
SELECT '', 'EMPI主索引', COUNT(*)::TEXT FROM empi_master
UNION ALL
SELECT '', '慢病档案', COUNT(*)::TEXT FROM chronic_disease_records
UNION ALL
SELECT '', '随访记录', COUNT(*)::TEXT FROM follow_up_records
UNION ALL
SELECT '', '患者标签', COUNT(*)::TEXT FROM patient_tags
UNION ALL
SELECT '', '问卷模板', COUNT(*)::TEXT FROM questionnaire_templates
UNION ALL
SELECT '', '用户问卷', COUNT(*)::TEXT FROM user_questionnaires
UNION ALL
SELECT '', 'AI分析', COUNT(*)::TEXT FROM ai_analyses;
