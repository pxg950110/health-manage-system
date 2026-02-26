-- 修复测试数据脚本 - 根据实际表结构调整
-- 用于补充缺失的数据

-- 1. 员工数据 (使用正确的列名)
INSERT INTO dict_staff (staff_code, name, gender, department_id, title, phone, staff_type, is_active, created_at) VALUES
('S001', '王明', '男', 3, '主任医师', '13800138001', 'doctor', true, CURRENT_TIMESTAMP),
('S002', '李华', '男', 4, '副主任医师', '13800138002', 'doctor', true, CURRENT_TIMESTAMP),
('S003', '张伟', '男', 8, '主治医师', '13800138003', 'doctor', true, CURRENT_TIMESTAMP),
('S004', '陈小红', '女', 3, '主管护师', '13800138004', 'nurse', true, CURRENT_TIMESTAMP),
('S005', '刘芳', '女', 4, '护师', '13800138005', 'nurse', true, CURRENT_TIMESTAMP),
('S006', '赵强', '男', 7, '主任医师', '13800138006', 'doctor', true, CURRENT_TIMESTAMP),
('S007', '孙丽', '女', 6, '副主任医师', '13800138007', 'doctor', true, CURRENT_TIMESTAMP),
('S008', '周杰', '男', 9, '主治医师', '13800138008', 'doctor', true, CURRENT_TIMESTAMP),
('S009', '吴敏', '女', 16, '主治医师', '13800138009', 'doctor', true, CURRENT_TIMESTAMP),
('S010', '郑伟', '男', 15, '副主任医师', '13800138010', 'doctor', true, CURRENT_TIMESTAMP)
ON CONFLICT (staff_code) DO NOTHING;

-- 2. 标签分类 (使用正确的列名)
INSERT INTO dict_tag_category (category_code, category_name, sort_order) VALUES
('RISK', '风险等级', 1),
('CHRONIC', '慢性病', 2),
('BEHAVIOR', '行为特征', 3),
('CARE', '护理需求', 4),
('SOCIAL', '社会因素', 5)
ON CONFLICT (category_code) DO NOTHING;

-- 3. 标签数据 (使用正确的列名)
INSERT INTO dict_tag (tag_code, tag_name, category_id, tag_type, is_system, is_visible, sort_order, is_active, created_at) VALUES
-- 风险等级标签
('RISK_HIGH', '高风险', 1, 'risk', true, true, 1, true, CURRENT_TIMESTAMP),
('RISK_MEDIUM', '中风险', 1, 'risk', true, true, 2, true, CURRENT_TIMESTAMP),
('RISK_LOW', '低风险', 1, 'risk', true, true, 3, true, CURRENT_TIMESTAMP),
('RISK_CRITICAL', '危急', 1, 'risk', true, true, 4, true, CURRENT_TIMESTAMP),
-- 慢性病标签
('CHRONIC_HTN', '高血压', 2, 'chronic', true, true, 5, true, CURRENT_TIMESTAMP),
('CHRONIC_DM', '糖尿病', 2, 'chronic', true, true, 6, true, CURRENT_TIMESTAMP),
('CHRONIC_CHD', '冠心病', 2, 'chronic', true, true, 7, true, CURRENT_TIMESTAMP),
('CHRONIC_COPD', '慢阻肺', 2, 'chronic', true, true, 8, true, CURRENT_TIMESTAMP),
('CHRONIC_STROKE', '脑卒中', 2, 'chronic', true, true, 9, true, CURRENT_TIMESTAMP),
('CHRONIC_CKD', '慢性肾病', 2, 'chronic', true, true, 10, true, CURRENT_TIMESTAMP),
-- 行为特征标签
('BEHAVIOR_SMOKING', '吸烟', 3, 'behavior', true, true, 11, true, CURRENT_TIMESTAMP),
('BEHAVIOR_DRINKING', '饮酒', 3, 'behavior', true, true, 12, true, CURRENT_TIMESTAMP),
('BEHAVIOR_EXERCISE', '规律运动', 3, 'behavior', true, true, 13, true, CURRENT_TIMESTAMP)
ON CONFLICT (tag_code) DO NOTHING;

-- 4. 问卷模板数据
INSERT INTO questionnaire_templates (title, description, disease_type, category, version, is_active, created_by, created_at, updated_at) VALUES
('高血压患者随访问卷', '用于高血压患者定期随访评估', '高血压', 'chronic', '1.0', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('糖尿病患者血糖监测问卷', '用于糖尿病患者血糖控制情况评估', '2型糖尿病', 'chronic', '1.0', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('冠心病患者生活质量问卷', '用于冠心病患者生活质量评估', '冠心病', 'chronic', '1.0', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('脑卒中康复评估问卷', '用于脑卒中患者康复情况评估', '脑卒中', 'rehabilitation', '1.0', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('患者满意度调查问卷', '用于评估患者对医疗服务的满意度', NULL, 'satisfaction', '1.0', 1, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT DO NOTHING;

-- 5. 问卷问题数据
INSERT INTO questionnaire_questions (template_id, question_text, question_type, options, required, order_num, created_at)
SELECT 
    qt.id,
    q->>'questionText',
    q->>'questionType',
    q->>'options',
    (q->>'required')::boolean,
    (q->>'orderNum')::integer,
    CURRENT_TIMESTAMP
FROM questionnaire_templates qt,
LATERAL jsonb_array_elements(
    CASE 
        WHEN qt.title = '高血压患者随访问卷' THEN '[{"questionText":"您最近的血压测量值是多少？","questionType":"text","required":true,"orderNum":1},{"questionText":"您是否按时服用降压药物？","questionType":"single","options":"[{\"label\":\"每天按时服用\",\"score\":10},{\"label\":\"偶尔漏服\",\"score\":5},{\"label\":\"经常漏服\",\"score\":2}]","required":true,"orderNum":2}]'::jsonb
        WHEN qt.title = '糖尿病患者血糖监测问卷' THEN '[{"questionText":"您最近一周的空腹血糖平均值是多少？","questionType":"number","options":"{\"min\":3,\"max\":20,\"unit\":\"mmol/L\"}","required":true,"orderNum":1},{"questionText":"您是否按时使用降糖药物或胰岛素？","questionType":"single","options":"[{\"label\":\"严格按医嘱\",\"score\":10},{\"label\":\"偶尔漏用\",\"score\":5}]","required":true,"orderNum":2}]'::jsonb
        ELSE '[]'::jsonb
    END
) AS q
WHERE qt.title IN ('高血压患者随访问卷', '糖尿病患者血糖监测问卷');

-- 输出统计
SELECT '员工' as type, COUNT(*) as count FROM dict_staff
UNION ALL
SELECT '标签分类', COUNT(*) FROM dict_tag_category
UNION ALL
SELECT '标签', COUNT(*) FROM dict_tag
UNION ALL
SELECT '问卷模板', COUNT(*) FROM questionnaire_templates
UNION ALL
SELECT '问卷问题', COUNT(*) FROM questionnaire_questions;

\echo '================================================'
\echo '修复数据完成！'
\echo '================================================'
