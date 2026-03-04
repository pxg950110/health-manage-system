-- ============================================
-- 问卷模板测试数据
-- 文件: 70_questionnaires.sql
-- 描述: 问卷模板数据
-- 数据量: 20个问卷模板
-- ID范围: 1000-1019
-- ============================================

-- 问卷模板表
DROP TABLE IF EXISTS questionnaires;
CREATE TABLE questionnaires (
    id INT PRIMARY KEY,
    questionnaire_code VARCHAR(50) UNIQUE,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    category VARCHAR(50),
    question_type VARCHAR(50),
    target_audience VARCHAR(100),
    total_questions INT DEFAULT 0,
    total_score INT DEFAULT 0,
    pass_score INT,
    duration_minutes INT,
    is_active TINYINT(1) DEFAULT 1,
    is_public TINYINT(1) DEFAULT 1,
    version INT DEFAULT 1,
    created_by INT,
    created_at DATETIME,
    updated_at DATETIME
);

-- 问卷类型分类：
-- 健康评估问卷 (5个)
-- 慢病筛查问卷 (5个)
-- 满意度调查 (5个)
-- 其他问卷 (5个)

INSERT INTO questionnaires (id, questionnaire_code, title, description, category, question_type, target_audience, total_questions, total_score, pass_score, duration_minutes, is_active, is_public, version, created_by, created_at, updated_at) VALUES
-- 健康评估问卷 (5个)
(1000, 'HA_GENERAL', '一般健康评估问卷', '评估个人整体健康状况和生活习惯', 'health_assessment', 'scale', 'general', 20, 100, 60, 15, 1, 1, 1, 5030, NOW(), NOW()),
(1001, 'HA_LIFESTYLE', '生活方式评估问卷', '评估饮食、运动、睡眠等生活方式', 'health_assessment', 'scale', 'general', 15, 75, 45, 10, 1, 1, 1, 5030, NOW(), NOW()),
(1002, 'HA_STRESS', '压力评估问卷', '评估生活压力水平和应对方式', 'health_assessment', 'scale', 'general', 10, 50, 30, 8, 1, 1, 1, 5030, NOW(), NOW()),
(1003, 'HA_SLEEP', '睡眠质量评估问卷', '评估睡眠质量和睡眠问题', 'health_assessment', 'scale', 'general', 12, 60, 36, 10, 1, 1, 1, 5030, NOW(), NOW()),
(1004, 'HA_NUTRITION', '营养状况评估问卷', '评估饮食习惯和营养摄入', 'health_assessment', 'scale', 'general', 18, 90, 54, 12, 1, 1, 1, 5030, NOW(), NOW()),

-- 慢病筛查问卷 (5个)
(1005, 'CD_HYPERTENSION', '高血压风险评估问卷', '筛查高血压高危人群', 'chronic_disease_screening', 'scale', 'hypertension_risk', 15, 75, 45, 10, 1, 1, 1, 5030, NOW(), NOW()),
(1006, 'CD_DIABETES', '糖尿病风险评估问卷', '筛查糖尿病高危人群', 'chronic_disease_screening', 'scale', 'diabetes_risk', 16, 80, 48, 12, 1, 1, 1, 5030, NOW(), NOW()),
(1007, 'CD_CORONARY', '冠心病风险评估问卷', '筛查冠心病高危人群', 'chronic_disease_screening', 'scale', 'coronary_risk', 18, 90, 54, 15, 1, 1, 1, 5030, NOW(), NOW()),
(1008, 'CD_STROKE', '脑卒中风险评估问卷', '筛查脑卒中高危人群', 'chronic_disease_screening', 'scale', 'stroke_risk', 14, 70, 42, 10, 1, 1, 1, 5030, NOW(), NOW()),
(1009, 'CD_COPD', '慢阻肺筛查问卷', '筛查慢性阻塞性肺疾病高危人群', 'chronic_disease_screening', 'scale', 'copd_risk', 8, 40, 24, 8, 1, 1, 1, 5030, NOW(), NOW()),

-- 满意度调查 (5个)
(1010, 'SAT_SERVICE', '医疗服务满意度调查', '调查患者对医疗服务的满意度', 'satisfaction', 'survey', 'patient', 15, 75, NULL, 10, 1, 1, 1, 5040, NOW(), NOW()),
(1011, 'SAT_DOCTOR', '医生服务满意度调查', '调查患者对医生服务的满意度', 'satisfaction', 'survey', 'patient', 12, 60, NULL, 8, 1, 1, 1, 5040, NOW(), NOW()),
(1012, 'SAT_NURSE', '护理服务满意度调查', '调查患者对护理服务的满意度', 'satisfaction', 'survey', 'patient', 10, 50, NULL, 7, 1, 1, 1, 5040, NOW(), NOW()),
(1013, 'SAT_SYSTEM', '系统使用满意度调查', '调查患者对健康管理系统的满意度', 'satisfaction', 'survey', 'user', 20, 100, NULL, 15, 1, 1, 1, 5050, NOW(), NOW()),
(1014, 'SAT_APP', 'APP使用体验调查', '调查用户对APP的使用体验', 'satisfaction', 'survey', 'user', 18, 90, NULL, 12, 1, 1, 1, 5050, NOW(), NOW()),

-- 其他问卷 (5个)
(1015, 'EDU_MEDICATION', '用药知识测试', '测试患者用药知识掌握情况', 'education', 'quiz', 'patient', 15, 75, 60, 12, 1, 1, 1, 5030, NOW(), NOW()),
(1016, 'EDU_FIRST_AID', '急救知识测试', '测试基本急救知识掌握情况', 'education', 'quiz', 'general', 20, 100, 80, 15, 1, 1, 1, 5030, NOW(), NOW()),
(1017, 'FEEDBACK_DAILY', '日常健康反馈', '收集日常健康状态反馈', 'feedback', 'form', 'patient', 8, NULL, NULL, 5, 1, 1, 1, 5030, NOW(), NOW()),
(1018, 'FEEDBACK_FOLLOWUP', '随访反馈问卷', '收集随访反馈', 'feedback', 'form', 'patient', 10, NULL, NULL, 8, 1, 1, 1, 5030, NOW(), NOW()),
(1019, 'RESEARCH_QOL', '生活质量评估', '评估患者生活质量', 'research', 'scale', 'patient', 25, 125, NULL, 20, 1, 0, 1, 5030, NOW(), NOW());

-- 创建索引
CREATE INDEX idx_questionnaire_category ON questionnaires(category);
CREATE INDEX idx_questionnaire_type ON questionnaires(question_type);
CREATE INDEX idx_questionnaire_active ON questionnaires(is_active);
CREATE INDEX idx_questionnaire_public ON questionnaires(is_public);

-- 添加注释
ALTER TABLE questionnaires COMMENT = '问卷模板表';
