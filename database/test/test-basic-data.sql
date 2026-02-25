-- 基础测试数据
-- 用户数据
INSERT INTO users (username, email, hashed_password, full_name, role, is_active)
VALUES
('admin', 'admin@health.com', '$2a$10$dummyHashForTestingPurposesOnly12345678', '系统管理员', 'admin', true),
('doctor1', 'doctor1@health.com', '$2a$10$dummyHashForTestingPurposesOnly12345678', '张医生', 'doctor', true),
('nurse1', 'nurse1@health.com', '$2a$10$dummyHashForTestingPurposesOnly12345678', '李护士', 'nurse', true);

-- 疾病类型
INSERT INTO disease_types (name, category, icd_code, description, follow_up_template, sort_order, status, created_at)
VALUES
('高血压', '心血管', 'I10', '原发性高血压', '每2周随访一次', 1, 1, CURRENT_TIMESTAMP),
('2型糖尿病', '内分泌', 'E11.9', '非胰岛素依赖型糖尿病', '每周监测血糖', 2, 1, CURRENT_TIMESTAMP),
('冠心病', '心血管', 'I25.1', '冠状动脉粥样硬化性心脏病', '每月随访', 3, 1, CURRENT_TIMESTAMP),
('脑梗死', '神经系统', 'I63.9', '脑动脉血栓形成', '每2周随访', 4, 1, CURRENT_TIMESTAMP);

-- 标签分类
INSERT INTO dict_tag_category (category_code, category_name, description, sort_order)
VALUES
('RISK', '风险等级', '患者风险等级分类', 1),
('CHRONIC', '慢性病', '慢性病标签', 2);

-- 标签
INSERT INTO dict_tag (tag_code, tag_name, category_id, color, description, is_system, is_active, created_at)
SELECT
    'TAG' || i,
    (ARRAY['高风险', '中风险', '低风险', '糖尿病', '高血压', '冠心病'])[i],
    CASE WHEN i <= 3 THEN 1 ELSE 2 END,
    (ARRAY['#ff0000', '#ff9900', '#00ff00', '#0066ff', '#6600ff', '#ff00ff'])[i],
    '测试标签',
    true,
    true,
    CURRENT_TIMESTAMP
FROM generate_series(1, 6) AS i;

-- 问卷模板
INSERT INTO questionnaire_templates (title, description, category, questions, is_active, created_at)
VALUES
('高血压随访问卷', '高血压患者随访评估', 'chronic', '{"questions": [{"id": 1, "text": "您今天的血压是多少？"}]}'::JSONB, true, CURRENT_TIMESTAMP),
('糖尿病生活质量评估', '糖尿病患者生活质量调查', 'chronic', '{"questions": [{"id": 1, "text": "您最近一周血糖控制情况如何？"}]}'::JSONB, true, CURRENT_TIMESTAMP),
('患者满意度调查', '医疗服务满意度评价', 'general', '{"questions": [{"id": 1, "text": "您对本次就诊满意吗？"}]}'::JSONB, true, CURRENT_TIMESTAMP);
