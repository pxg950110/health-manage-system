-- =============================================
-- 扩展测试数据生成脚本
-- 生成时间: 2026-02-26
-- 说明: 生成标签、问卷、健康记录、就诊记录等测试数据
-- =============================================

-- =============================================
-- 1. 标签分类数据
-- =============================================
INSERT INTO dict_tag_category (id, category_code, category_name, category_type, description, is_active, sort_order, created_at)
VALUES
(1, 'risk', '风险等级', 'risk', '患者风险等级标签', true, 1, NOW()),
(2, 'chronic', '慢性病', 'chronic', '慢性病分类标签', true, 2, NOW()),
(3, 'care', '护理等级', 'care', '护理等级标签', true, 3, NOW()),
(4, 'follow', '随访管理', 'follow', '随访管理标签', true, 4, NOW()),
(5, 'special', '特殊人群', 'special', '特殊人群标记标签', true, 5, NOW())
ON CONFLICT (id) DO NOTHING;

-- =============================================
-- 2. 标签数据
-- =============================================
INSERT INTO dict_tag (id, tag_code, tag_name, category_id, data_source, color, icon, description, applicable_to, usage_count, is_system, is_active, sort_order, created_at, updated_at)
VALUES
-- 风险等级标签
(1, 'HIGH_RISK', '高风险', 1, 'system', '#ff4d4f', 'warning', '高危患者，需重点关注', '["patient"]', 125, true, true, 1, NOW(), NOW()),
(2, 'MEDIUM_RISK', '中风险', 1, 'system', '#faad14', 'info', '中危患者，定期随访', '["patient"]', 230, true, true, 2, NOW(), NOW()),
(3, 'LOW_RISK', '低风险', 1, 'system', '#52c41a', 'check', '低危患者，常规管理', '["patient"]', 580, true, true, 3, NOW(), NOW()),

-- 慢性病标签
(4, 'HYPERTENSION', '高血压', 2, 'system', '#1890ff', 'heart', '高血压患者', '["patient"]', 280, true, true, 4, NOW(), NOW()),
(5, 'DIABETES', '糖尿病', 2, 'system', '#722ed1', 'blood', '糖尿病患者', '["patient"]', 195, true, true, 5, NOW(), NOW()),
(6, 'CORONARY', '冠心病', 2, 'system', '#eb2f96', 'pulse', '冠心病患者', '["patient"]', 85, true, true, 6, NOW(), NOW()),
(7, 'COPD', '慢阻肺', 2, 'system', '#13c2c2', 'lung', '慢性阻塞性肺疾病', '["patient"]', 45, true, true, 7, NOW(), NOW()),
(8, 'STROKE', '脑卒中', 2, 'system', '#fa8c16', 'brain', '脑卒中康复期', '["patient"]', 62, true, true, 8, NOW(), NOW()),
(9, 'CHRONIC_KIDNEY', '慢性肾病', 2, 'system', '#595959', 'kidney', '慢性肾脏病', '["patient"]', 38, true, true, 9, NOW(), NOW()),

-- 护理等级标签
(10, 'GRADE_1', '一级护理', 3, 'system', '#f5222d', 'star', '一级护理', '["patient"]', 95, true, true, 10, NOW(), NOW()),
(11, 'GRADE_2', '二级护理', 3, 'system', '#fa8c16', 'star-half', '二级护理', '["patient"]', 180, true, true, 11, NOW(), NOW()),
(12, 'GRADE_3', '三级护理', 3, 'system', '#52c41a', 'star-outline', '三级护理', '["patient"]', 420, true, true, 12, NOW(), NOW()),

-- 随访管理标签
(13, 'WEEKLY_FOLLOW', '每周随访', 4, 'system', '#722ed1', 'calendar', '需要每周随访', '["patient"]', 35, true, true, 13, NOW(), NOW()),
(14, 'MONTHLY_FOLLOW', '每月随访', 4, 'system', '#1890ff', 'calendar', '需要每月随访', '["patient"]', 165, true, true, 14, NOW(), NOW()),
(15, 'QUARTERLY_FOLLOW', '每季度随访', 4, 'system', '#13c2c2', 'calendar', '需要每季度随访', '["patient"]', 285, true, true, 15, NOW(), NOW()),

-- 特殊人群标签
(16, 'ELDERLY', '高龄患者', 5, 'system', '#faad14', 'user', '80岁以上高龄患者', '["patient"]', 120, true, true, 16, NOW(), NOW()),
(17, 'PREGNANT', '孕产妇', 5, 'system', '#eb2f96', 'woman', '孕产妇健康管理', '["patient"]', 45, true, true, 17, NOW(), NOW()),
(18, 'DISABLED', '残疾人', 5, 'system', '#8c8c8c', 'wheelchair', '残疾人健康管理', '["patient"]', 28, true, true, 18, NOW(), NOW()),
(19, 'LIVING_ALONE', '独居老人', 5, 'system', '#595959', 'home', '独居老人重点关爱', '["patient"]', 78, true, true, 19, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

-- =============================================
-- 3. 疾病类型扩展数据
-- =============================================
INSERT INTO disease_types (id, name, category, icd_code, description, follow_up_template, sort_order, status, created_at, updated_at)
VALUES
-- 心血管疾病
(101, '原发性高血压', '心血管', 'I10', '原发性高血压，需要长期药物治疗和定期随访', '{"frequency": 30, "items": ["血压测量", "心率检查", "用药评估"]}', 1, 1, NOW(), NOW()),
(102, '冠心病', '心血管', 'I25', '冠状动脉粥样硬化性心脏病', '{"frequency": 60, "items": ["心电图", "心脏超声", "血脂检查"]}', 2, 1, NOW(), NOW()),
(103, '心力衰竭', '心血管', 'I50', '慢性心力衰竭，需要定期心功能评估', '{"frequency": 30, "items": ["BNP检测", "心脏超声", "体重监测"]}', 3, 1, NOW(), NOW()),
(104, '心律失常', '心血管', 'I49', '各种心律失常，需要心电图监测', '{"frequency": 45, "items": ["心电图", "Holter", "心率监测"]}', 4, 1, NOW(), NOW()),
(105, '风湿性心脏病', '心血管', 'I05', '风湿性心脏病瓣膜病变', '{"frequency": 90, "items": ["心脏超声", "抗O检测", "血沉"]}', 5, 1, NOW(), NOW()),

-- 内分泌代谢疾病
(201, '2型糖尿病', '内分泌', 'E11', '2型糖尿病，需要血糖监测和用药管理', '{"frequency": 30, "items": ["空腹血糖", "餐后血糖", "糖化血红蛋白", "足部检查"]}', 11, 1, NOW(), NOW()),
(202, '1型糖尿病', '内分泌', 'E10', '1型糖尿病，胰岛素依赖型', '{"frequency": 15, "items": ["血糖监测", "胰岛素用量评估", "酮体检测"]}', 12, 1, NOW(), NOW()),
(203, '甲状腺功能亢进', '内分泌', 'E05', '甲亢，需要定期甲状腺功能检查', '{"frequency": 30, "items": ["TSH", "FT3", "FT4", "心率"]}', 13, 1, NOW(), NOW()),
(204, '甲状腺功能减退', '内分泌', 'E03', '甲减，需要甲状腺素替代治疗', '{"frequency": 60, "items": ["TSH", "FT3", "FT4", "血脂"]}', 14, 1, NOW(), NOW()),
(205, '高脂血症', '内分泌', 'E78', '血脂异常，需要定期监测和生活方式干预', '{"frequency": 90, "items": ["血脂四项", "肝功能", "饮食评估"]}', 15, 1, NOW(), NOW()),
(206, '痛风', '内分泌', 'M10', '痛风性关节炎，需要尿酸管理', '{"frequency": 60, "items": ["血尿酸", "肾功能", "关节检查"]}', 16, 1, NOW(), NOW()),
(207, '骨质疏松', '内分泌', 'M80', '骨质疏松症，需要骨密度监测', '{"frequency": 180, "items": ["骨密度", "钙磷代谢", "跌倒风险评估"]}', 17, 1, NOW(), NOW()),

-- 呼吸系统疾病
(301, '慢性阻塞性肺疾病', '呼吸', 'J44', 'COPD，需要肺功能监测', '{"frequency": 60, "items": ["肺功能", "血气分析", "CAT评分"]}', 21, 1, NOW(), NOW()),
(302, '支气管哮喘', '呼吸', 'J45', '支气管哮喘，需要规范吸入治疗', '{"frequency": 90, "items": ["肺功能", "呼出气NO", "哮喘控制测试"]}', 22, 1, NOW(), NOW()),
(303, '肺源性心脏病', '呼吸', 'I27', '肺心病，需要心肺功能监测', '{"frequency": 30, "items": ["心脏超声", "血气分析", "胸片"]}', 23, 1, NOW(), NOW()),

-- 神经系统疾病
(401, '脑梗死', '神经', 'I63', '脑梗死后遗症期，需要康复管理', '{"frequency": 45, "items": ["血压监测", "肢体功能评估", "认知功能评估"]}', 31, 1, NOW(), NOW()),
(402, '脑出血', '神经', 'I61', '脑出血后遗症期', '{"frequency": 45, "items": ["血压监测", "颅脑CT", "神经功能评估"]}', 32, 1, NOW(), NOW()),
(403, '帕金森病', '神经', 'G20', '帕金森病，需要药物调整和康复训练', '{"frequency": 60, "items": ["UPDRS评分", "运动功能评估", "用药调整"]}', 33, 1, NOW(), NOW()),
(404, '癫痫', '神经', 'G40', '癫痫，需要规律服药', '{"frequency": 90, "items": ["血药浓度", "脑电图", "发作记录"]}', 34, 1, NOW(), NOW()),

-- 消化系统疾病
(501, '慢性胃炎', '消化', 'K29', '慢性胃炎，需要饮食管理和定期胃镜', '{"frequency": 180, "items": ["胃镜", "幽门螺杆菌检测", "症状评估"]}', 41, 1, NOW(), NOW()),
(502, '消化性溃疡', '消化', 'K25', '胃/十二指肠溃疡', '{"frequency": 90, "items": ["胃镜", "大便潜血", "腹痛评估"]}', 42, 1, NOW(), NOW()),
(503, '肝硬化', '消化', 'K74', '肝硬化，需要定期监测并发症', '{"frequency": 60, "items": ["肝功能", "腹部超声", "凝血功能", "AFP"]}', 43, 1, NOW(), NOW()),
(504, '脂肪肝', '消化', 'K76', '脂肪肝，需要生活方式干预', '{"frequency": 120, "items": ["肝功能", "腹部超声", "血脂", "BMI"]}', 44, 1, NOW(), NOW()),

-- 泌尿系统疾病
(601, '慢性肾衰竭', '泌尿', 'N18', '慢性肾功能不全，需要定期肾功能监测', '{"frequency": 30, "items": ["肾功能", "电解质", "血红蛋白", "血压"]}', 51, 1, NOW(), NOW()),
(602, '慢性肾小球肾炎', '泌尿', 'N03', '慢性肾炎，需要尿蛋白监测', '{"frequency": 60, "items": ["尿常规", "24h尿蛋白", "肾功能"]}', 52, 1, NOW(), NOW()),
(603, '肾结石', '泌尿', 'N20', '肾结石，需要定期复查泌尿系超声', '{"frequency": 90, "items": ["泌尿系超声", "尿常规", "肾功能"]}', 53, 1, NOW(), NOW()),

-- 恶性肿瘤
(701, '肺癌', '肿瘤', 'C34', '支气管肺癌', '{"frequency": 60, "items": ["胸部CT", "肿瘤标志物", "疗效评估"]}', 61, 1, NOW(), NOW()),
(702, '胃癌', '肿瘤', 'C16', '胃恶性肿瘤', '{"frequency": 60, "items": ["胃镜", "腹部CT", "肿瘤标志物"]}', 62, 1, NOW(), NOW()),
(703, '结直肠癌', '肿瘤', 'C18', '结直肠癌', '{"frequency": 60, "items": ["结肠镜", "CEA", "腹部CT"]}', 63, 1, NOW(), NOW()),
(704, '肝癌', '肿瘤', 'C22', '原发性肝癌', '{"frequency": 45, "items": ["AFP", "腹部超声/CT", "肝功能"]}', 64, 1, NOW(), NOW()),
(705, '乳腺癌', '肿瘤', 'C50', '乳腺癌', '{"frequency": 90, "items": ["乳腺超声", "钼靶", "肿瘤标志物"]}', 65, 1, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

-- =============================================
-- 4. 问卷模板数据
-- =============================================
INSERT INTO questionnaire_templates (id, title, description, disease_type, category, version, questions, is_active, created_by, created_at, updated_at)
VALUES
-- 高血压管理问卷
(1, '高血压管理评估问卷', '用于评估高血压患者的疾病认知和自我管理能力', '高血压', '慢性病管理', '1.0',
 '[
   {"id": 1, "type": "single", "title": "您目前了解自己的血压目标值吗？", "required": true, "options": [{"value": "A", "label": "非常了解"}, {"value": "B", "label": "基本了解"}, {"value": "C", "label": "不太了解"}, {"value": "D", "label": "完全不了解"}]},
   {"id": 2, "type": "single", "title": "您每天测量血压的频率是？", "required": true, "options": [{"value": "A", "label": "每天至少2次"}, {"value": "B", "label": "每天1次"}, {"value": "C", "label": "每周2-3次"}, {"value": "D", "label": "很少测量"}]},
   {"id": 3, "type": "multiple", "title": "您目前服用的降压药物有哪些？", "required": true, "options": [{"value": "A", "label": "钙通道阻滞剂"}, {"value": "B", "label": "ACEI/ARB"}, {"value": "C", "label": "利尿剂"}, {"value": "D", "label": "β受体阻滞剂"}]},
   {"id": 4, "type": "single", "title": "您的降压药物服用依从性如何？", "required": true, "options": [{"value": "A", "label": "从不漏服"}, {"value": "B", "label": "偶尔漏服"}, {"value": "C", "label": "经常漏服"}, {"value": "D", "label": "经常停药"}]},
   {"id": 5, "type": "single", "title": "您平时的饮食习惯如何？", "required": true, "options": [{"value": "A", "label": "严格控制盐摄入"}, {"value": "B", "label": "基本控制"}, {"value": "C", "label": "偶尔不注意"}, {"value": "D", "label": "从不控制"}]}
 ]', 1, 1, NOW(), NOW()),

-- 糖尿病管理问卷
(2, '糖尿病自我管理评估问卷', '评估糖尿病患者的自我管理能力和血糖控制情况', '糖尿病', '慢性病管理', '1.0',
 '[
   {"id": 1, "type": "single", "title": "您最近一次糖化血红蛋白检测值是？", "required": true, "options": [{"value": "A", "label": "<6.5%"}, {"value": "B", "label": "6.5%-7.5%"}, {"value": "C", "label": "7.5%-9.0%"}, {"value": "D", "label": ">9.0%"}]},
   {"id": 2, "type": "single", "title": "您监测血糖的频率是？", "required": true, "options": [{"value": "A", "label": "每天监测"}, {"value": "B", "label": "每周监测2-3次"}, {"value": "C", "label": "每周监测1次"}, {"value": "D", "label": "很少监测"}]},
   {"id": 3, "type": "multiple", "title": "您目前使用哪些降糖方案？", "required": true, "options": [{"value": "A", "label": "口服二甲双胍"}, {"value": "B", "label": "胰岛素注射"}, {"value": "C", "label": "DPP-4抑制剂"}, {"value": "D", "label": "SGLT-2抑制剂"}]},
   {"id": 4, "type": "single", "title": "您是否有定期进行糖尿病并发症筛查？", "required": true, "options": [{"value": "A", "label": "每年定期筛查"}, {"value": "B", "label": "偶尔筛查"}, {"value": "C", "label": "从未筛查"}, {"value": "D", "label": "不清楚需要筛查"}]},
   {"id": 5, "type": "text", "title": "请描述您最近一次低血糖的经历", "required": false}
 ]', 1, 1, NOW(), NOW()),

-- 慢阻肺评估问卷
(3, 'CAT评分问卷', '慢性阻塞性肺疾病CAT评分问卷', '慢阻肺', '慢性病管理', '1.0',
 '[
   {"id": 1, "type": "scale", "title": "我从来不咳嗽", "required": true, "min": 0, "max": 5, "unit": "分"},
   {"id": 2, "type": "scale", "title": "我肺里没有痰", "required": true, "min": 0, "max": 5, "unit": "分"},
   {"id": 3, "type": "scale", "title": "我没有任何胸闷的感觉", "required": true, "min": 0, "max": 5, "unit": "分"},
   {"id": 4, "type": "scale", "title": "当我在爬坡或爬一层楼梯时，我不感到气喘", "required": true, "min": 0, "max": 5, "unit": "分"},
   {"id": 5, "type": "scale", "title": "我在家里的任何活动都不受影响", "required": true, "min": 0, "max": 5, "unit": "分"},
   {"id": 6, "type": "scale", "title": "尽管我有肺部疾病，但我对外出很有信心", "required": true, "min": 0, "max": 5, "unit": "分"},
   {"id": 7, "type": "scale", "title": "我睡眠很好", "required": true, "min": 0, "max": 5, "unit": "分"},
   {"id": 8, "type": "scale", "title": "我精力旺盛", "required": true, "min": 0, "max": 5, "unit": "分"}
 ]', 1, 1, NOW(), NOW()),

-- 生活质量问卷
(4, 'SF-36健康调查简表', '通用的生活质量评估问卷', '通用', '健康评估', '1.0',
 '[
   {"id": 1, "type": "single", "title": "总的来说，您认为您的健康状况是？", "required": true, "options": [{"value": "1", "label": "非常好"}, {"value": "2", "label": "很好"}, {"value": "3", "label": "好"}, {"value": "4", "label": "一般"}, {"value": "5", "label": "差"}]},
   {"id": 2, "type": "single", "title": "与一年前相比，您现在的健康状况是？", "required": true, "options": [{"value": "1", "label": "比一年前好多了"}, {"value": "2", "label": "比一年前好一点"}, {"value": "3", "label": "差不多"}, {"value": "4", "label": "比一年前差一点"}, {"value": "5", "label": "比一年前差多了"}]},
   {"id": 3, "type": "multiple", "title": "以下问题对您的影响程度如何：中等强度的活动（如搬桌子、扫地）", "required": true, "options": [{"value": "1", "label": "完全受限"}, {"value": "2", "label": "很大程度上受限"}, {"value": "3", "label": "稍微受限"}, {"value": "4", "label": "完全不受限"}]},
   {"id": 4, "type": "multiple", "title": "以下问题对您的影响程度如何：爬几层楼梯", "required": true, "options": [{"value": "1", "label": "完全受限"}, {"value": "2", "label": "很大程度上受限"}, {"value": "3", "label": "稍微受限"}, {"value": "4", "label": "完全不受限"}]}
 ]', 1, 1, NOW(), NOW()),

-- 抑郁自评问卷
(5, 'PHQ-9抑郁筛查问卷', '患者健康问卷抑郁症状筛查', '心理健康', '心理评估', '1.0',
 '[
   {"id": 1, "type": "single", "title": "做事时提不起劲或没有兴趣", "required": true, "options": [{"value": "0", "label": "完全不会"}, {"value": "1", "label": "好几天"}, {"value": "2", "label": "一半以上的天数"}, {"value": "3", "label": "几乎每天"}]},
   {"id": 2, "type": "single", "title": "感到心情低落、沮丧或绝望", "required": true, "options": [{"value": "0", "label": "完全不会"}, {"value": "1", "label": "好几天"}, {"value": "2", "label": "一半以上的天数"}, {"value": "3", "label": "几乎每天"}]},
   {"id": 3, "type": "single", "title": "入睡困难、睡不着或睡眠过多", "required": true, "options": [{"value": "0", "label": "完全不会"}, {"value": "1", "label": "好几天"}, {"value": "2", "label": "一半以上的天数"}, {"value": "3", "label": "几乎每天"}]},
   {"id": 4, "type": "single", "title": "感到疲倦或没有活力", "required": true, "options": [{"value": "0", "label": "完全不会"}, {"value": "1", "label": "好几天"}, {"value": "2", "label": "一半以上的天数"}, {"value": "3", "label": "几乎每天"}]},
   {"id": 5, "type": "single", "title": "食欲不振或吃得太多", "required": true, "options": [{"value": "0", "label": "完全不会"}, {"value": "1", "label": "好几天"}, {"value": "2", "label": "一半以上的天数"}, {"value": "3", "label": "几乎每天"}]}
 ]', 1, 1, NOW(), NOW())
ON CONFLICT (id) DO NOTHING;

-- =============================================
-- 5. 用户问卷记录数据 (基于现有患者)
-- =============================================
INSERT INTO user_questionnaires (user_id, template_id, answers, status, ai_analysis, completed_at, created_at, updated_at)
SELECT
    p.user_id,
    (ARRAY[1, 2, 3, 4, 5])[FLOOR(RANDOM() * 5 + 1)],
    jsonb_build_object(
        'q1', (ARRAY['A', 'B', 'C', 'D'])[FLOOR(RANDOM() * 4)],
        'q2', (ARRAY['A', 'B', 'C', 'D'])[FLOOR(RANDOM() * 4)],
        'q3', (ARRAY['A', 'B', 'C', 'D'])[FLOOR(RANDOM() * 4)],
        'q4', (ARRAY['A', 'B', 'C', 'D'])[FLOOR(RANDOM() * 4)],
        'q5', (ARRAY['A', 'B', 'C', 'D'])[FLOOR(RANDOM() * 4)]
    )::TEXT,
    (ARRAY['completed', 'in_progress', 'draft'])[FLOOR(RANDOM() * 3)],
    'AI分析结果：问卷填写完整，建议进行随访。',
    CASE WHEN RANDOM() > 0.5 THEN NOW() - (RANDOM() * 90 * INTERVAL '1 day') ELSE NULL END,
    NOW() - (RANDOM() * 90 * INTERVAL '1 day'),
    NOW() - (RANDOM() * 30 * INTERVAL '1 day')
FROM patients p
WHERE p.id <= 200 AND p.user_id IS NOT NULL
ON CONFLICT DO NOTHING;

-- =============================================
-- 6. 患者疾病记录数据
-- =============================================
INSERT INTO patient_diseases (user_id, disease_id, diagnosis_date, diagnosis_status, severity, stage, is_active, notes, diagnosed_by, first_diagnosed_at, created_at, updated_at)
SELECT
    p.user_id,
    (ARRAY[101, 102, 103, 201, 202, 301, 401, 501, 601, 701])[FLOOR(RANDOM() * 10 + 1)],
    CURRENT_DATE - (FLOOR(RANDOM() * 1825) + 30)::INTEGER * INTERVAL '1 day',
    (ARRAY['confirmed', 'suspected', 'rule_out'])[FLOOR(RANDOM() * 3)],
    (ARRAY['mild', 'moderate', 'severe'])[FLOOR(RANDOM() * 3)],
    (ARRAY['early', 'middle', 'late', NULL])[FLOOR(RANDOM() * 4)],
    CASE WHEN RANDOM() > 0.2 THEN true ELSE false END,
    '诊断备注信息',
    (SELECT staff_name FROM dict_staff LIMIT 1 OFFSET FLOOR(RANDOM() * 100)),
    CURRENT_DATE - (FLOOR(RANDOM() * 1825) + 30)::INTEGER * INTERVAL '1 day',
    NOW(),
    NOW()
FROM patients p
WHERE p.id <= 300 AND RANDOM() > 0.3
LIMIT 400
ON CONFLICT DO NOTHING;

-- =============================================
-- 7. 慢性病记录数据
-- =============================================
INSERT INTO chronic_disease_records (patient_id, patient_name, patient_no, disease_type_id, disease_name, disease_category, diagnosis_date, diagnosis_hospital, diagnosis_doctor, icd_code, severity, stage, complications, management_plan, target_values, follow_up_frequency, next_follow_up, medications, status, last_follow_up_date, follow_up_count, risk_score, notes, created_at, updated_at)
SELECT
    p.id,
    p.name,
    p.patient_no,
    dt.id,
    dt.name,
    dt.category,
    CURRENT_DATE - (FLOOR(RANDOM() * 1825) + 30)::INTEGER * INTERVAL '1 day',
    '市第一人民医院',
    (SELECT staff_name FROM dict_staff LIMIT 1 OFFSET FLOOR(RANDOM() * 100)),
    dt.icd_code,
    (ARRAY['mild', 'moderate', 'severe'])[FLOOR(RANDOM() * 3)],
    CASE WHEN RANDOM() > 0.5 THEN (ARRAY['I', 'II', 'III'])[FLOOR(RANDOM() * 3)] ELSE NULL END,
    jsonb_build_array(
        CASE WHEN RANDOM() > 0.7 THEN '高血压性心脏病' ELSE NULL END,
        CASE WHEN RANDOM() > 0.8 THEN '糖尿病肾病' ELSE NULL END,
        CASE WHEN RANDOM() > 0.85 THEN '视网膜病变' ELSE NULL END
    )::TEXT,
    '1. 规律服药，不可随意停药\n2. 定期监测相关指标\n3. 健康生活方式干预\n4. 预防并发症',
    jsonb_build_object(
        'blood_pressure', CASE WHEN dt.category = '心血管' THEN '130/80' ELSE NULL END,
        'blood_glucose', CASE WHEN dt.category = '内分泌' THEN '7.0' ELSE NULL END,
        'hba1c', CASE WHEN dt.name = '2型糖尿病' THEN '7.0' ELSE NULL END
    )::TEXT,
    CASE WHEN dt.category IN ('心血管', '内分泌') THEN 30 ELSE 60 END,
    CURRENT_DATE + (FLOOR(RANDOM() * 30) + 1)::INTEGER * INTERVAL '1 day',
    jsonb_build_array(
        jsonb_build_object('name', '氨氯地平片', 'dosage', '5mg', 'frequency', '每日一次'),
        jsonb_build_object('name', '二甲双胍片', 'dosage', '0.5g', 'frequency', '每日两次')
    )::TEXT,
    (ARRAY['active', 'stable', 'deteriorated'])[FLOOR(RANDOM() * 3)],
    CURRENT_DATE - (FLOOR(RANDOM() * 30) + 1)::INTEGER * INTERVAL '1 day',
    FLOOR(RANDOM() * 20 + 1)::INTEGER,
    FLOOR(RANDOM() * 10 + 1)::INTEGER,
    '慢性病管理记录',
    NOW(),
    NOW()
FROM patients p
CROSS JOIN disease_types dt
WHERE p.id <= 250
  AND dt.id IN (101, 102, 201, 202, 301, 401, 501, 601)
  AND RANDOM() > 0.6
LIMIT 300
ON CONFLICT DO NOTHING;

-- =============================================
-- 8. 健康记录数据
-- =============================================
INSERT INTO health_records (user_id, data_type, data, source, ai_analyzed, recorded_at, created_at)
SELECT
    p.user_id,
    (ARRAY['vital_signs', 'blood_pressure', 'blood_glucose', 'weight', 'sleep', 'exercise', 'medication', 'symptom'])[FLOOR(RANDOM() * 8)],
    jsonb_build_object(
        'value', ROUND((RANDOM() * 100 + 50)::NUMERIC, 2),
        'unit', CASE
            WHEN RANDOM() < 0.2 THEN 'mmHg'
            WHEN RANDOM() < 0.4 THEN 'mmol/L'
            WHEN RANDOM() < 0.6 THEN 'kg'
            WHEN RANDOM() < 0.8 THEN 'hours'
            ELSE 'steps'
        END,
        'timestamp', NOW() - (RANDOM() * 30 * INTERVAL '1 day')
    )::TEXT,
    (ARRAY['manual', 'device', 'system', 'integration'])[FLOOR(RANDOM() * 4)],
    CASE WHEN RANDOM() > 0.5 THEN 1 ELSE 0 END,
    NOW() - (RANDOM() * 30 * INTERVAL '1 day'),
    NOW()
FROM patients p
WHERE p.id <= 300 AND RANDOM() > 0.2
LIMIT 2000
ON CONFLICT DO NOTHING;

-- =============================================
-- 9. 门诊就诊记录数据
-- =============================================
INSERT INTO outpatient_visits (empi_id, visit_no, visit_date, visit_type, dept_id, dept_name, doctor_id, doctor_name, chief_complaint, present_illness, past_history, physical_exam, diagnosis_text, treatment_plan, status, total_fee, created_at, updated_at)
SELECT
    p.empi_id,
    'V' || LPAD((p.id + 100000)::TEXT, 10, '0'),
    CURRENT_DATE - (FLOOR(RANDOM() * 365) + 1)::INTEGER * INTERVAL '1 day',
    (ARRAY['routine', 'followup', 'emergency'])[FLOOR(RANDOM() * 3)],
    (SELECT id FROM dict_department LIMIT 1 OFFSET FLOOR(RANDOM() * 20)),
    (SELECT dept_name FROM dict_department LIMIT 1 OFFSET FLOOR(RANDOM() * 20)),
    (SELECT id FROM dict_staff LIMIT 1 OFFSET FLOOR(RANDOM() * 100)),
    (SELECT staff_name FROM dict_staff LIMIT 1 OFFSET FLOOR(RANDOM() * 100)),
    (ARRAY['头晕头痛3天', '胸闷气短1周', '血糖控制不佳', '血压波动明显', '咳嗽咳痰', '腹痛腹胀', '关节疼痛', '乏力纳差', '失眠多梦', '定期复查'])[FLOOR(RANDOM() * 10)],
    '患者近期出现上述症状，自行服药后无明显缓解，遂来就诊。',
    '既往有高血压病史10年，糖尿病病史5年，规律服药。',
    '神志清楚，精神可，体温36.5℃，脉搏80次/分，呼吸18次/分，血压140/90mmHg。',
    (SELECT name FROM disease_types ORDER BY RANDOM() LIMIT 1),
    '1. 完善相关检查\n2. 调整用药方案\n3. 注意休息\n4. 定期随访',
    (ARRAY['completed', 'pending', 'cancelled'])[FLOOR(RANDOM() * 3)],
    ROUND((RANDOM() * 500 + 50)::NUMERIC, 2),
    NOW() - (RANDOM() * 365 * INTERVAL '1 day'),
    NOW()
FROM patients p
WHERE p.id <= 500 AND RANDOM() > 0.4
LIMIT 1000
ON CONFLICT DO NOTHING;

-- =============================================
-- 10. 住院记录数据
-- =============================================
INSERT INTO inpatient_admission (empi_id, admission_no, admission_date, discharge_date, dept_id, dept_name, ward, bed_no, attending_doctor_id, attending_doctor_name, primary_nurse_id, primary_nurse_name, admission_diagnosis, discharge_diagnosis, status, total_days, total_fee, created_at, updated_at)
SELECT
    p.empi_id,
    'IN' || LPAD((ROW_NUMBER() OVER (ORDER BY p.id) + 10000)::TEXT, 10, '0'),
    CURRENT_TIMESTAMP - (FLOOR(RANDOM() * 180) + 15)::INTEGER * INTERVAL '1 day',
    CASE WHEN RANDOM() > 0.3 THEN CURRENT_TIMESTAMP - (FLOOR(RANDOM() * 14) + 3)::INTEGER * INTERVAL '1 day' ELSE NULL END,
    (SELECT id FROM dict_department LIMIT 1 OFFSET FLOOR(RANDOM() * 20)),
    (SELECT dept_name FROM dict_department LIMIT 1 OFFSET FLOOR(RANDOM() * 20)),
    (ARRAY['一病区', '二病区', '三病区', 'ICU', 'CCU', '呼吸科病区', '心内科病区'])[FLOOR(RANDOM() * 7)],
    (FLOOR(RANDOM() * 50) + 1)::TEXT || '床',
    (SELECT id FROM dict_staff LIMIT 1 OFFSET FLOOR(RANDOM() * 100)),
    (SELECT staff_name FROM dict_staff LIMIT 1 OFFSET FLOOR(RANDOM() * 100)),
    (SELECT id FROM dict_staff WHERE staff_name LIKE '%护士%' LIMIT 1 OFFSET FLOOR(RANDOM() * 20)),
    (SELECT staff_name FROM dict_staff WHERE staff_name LIKE '%护士%' LIMIT 1 OFFSET FLOOR(RANDOM() * 20)),
    (SELECT name FROM disease_types ORDER BY RANDOM() LIMIT 1),
    CASE WHEN RANDOM() > 0.5 THEN (SELECT name FROM disease_types ORDER BY RANDOM() LIMIT 1) ELSE NULL END,
    CASE WHEN RANDOM() > 0.3 THEN 'discharged' ELSE 'hospitalized' END,
    CASE WHEN RANDOM() > 0.3 THEN FLOOR(RANDOM() * 14 + 3) ELSE NULL END,
    CASE WHEN RANDOM() > 0.3 THEN ROUND((RANDOM() * 20000 + 3000)::NUMERIC, 2) ELSE NULL END,
    NOW() - (RANDOM() * 180 * INTERVAL '1 day'),
    NOW()
FROM patients p
WHERE p.id <= 200 AND RANDOM() > 0.6
LIMIT 150
ON CONFLICT DO NOTHING;

-- =============================================
-- 11. 更新患者标签关联
-- =============================================
-- 为部分患者添加标签
INSERT INTO patient_tags (patient_id, empi_id, tag_id, source_type, tag_source, is_manual, is_current, effective_start, created_at)
SELECT
    p.id,
    p.empi_id,
    t.id,
    'manual',
    'system',
    true,
    true,
    NOW() - (RANDOM() * 90 * INTERVAL '1 day'),
    NOW() - (RANDOM() * 90 * INTERVAL '1 day')
FROM patients p
CROSS JOIN dict_tag t
WHERE p.id <= 200
  AND t.id <= 19
  AND RANDOM() > 0.7
ON CONFLICT DO NOTHING;

-- =============================================
-- 统计信息
-- =============================================
SELECT '=====================================' AS line;
SELECT '扩展测试数据生成完成！' AS status;
SELECT '=====================================' AS line;
SELECT '标签分类' AS table_name, COUNT(*) AS count FROM dict_tag_category
UNION ALL SELECT '标签', COUNT(*) FROM dict_tag
UNION ALL SELECT '疾病类型', COUNT(*) FROM disease_types WHERE id >= 101
UNION ALL SELECT '问卷模板', COUNT(*) FROM questionnaire_templates
UNION ALL SELECT '用户问卷记录', COUNT(*) FROM user_questionnaires
UNION ALL SELECT '患者疾病记录', COUNT(*) FROM patient_diseases
UNION ALL SELECT '慢性病记录', COUNT(*) FROM chronic_disease_records
UNION ALL SELECT '健康记录', COUNT(*) FROM health_records
UNION ALL SELECT '门诊就诊记录', COUNT(*) FROM outpatient_visits
UNION ALL SELECT '住院记录', COUNT(*) FROM inpatient_admission
UNION ALL SELECT '患者标签关联', COUNT(*) FROM patient_tags;
