-- Health Management System Database Initialization Script
-- PostgreSQL 16

-- Drop existing tables if they exist (for clean initialization)
DROP TABLE IF EXISTS refresh_tokens CASCADE;
DROP TABLE IF EXISTS ai_analyses CASCADE;
DROP TABLE IF EXISTS user_questionnaires CASCADE;
DROP TABLE IF EXISTS questionnaire_templates CASCADE;
DROP TABLE IF EXISTS health_records CASCADE;
DROP TABLE IF EXISTS disease_types CASCADE;
DROP TABLE IF EXISTS users CASCADE;

-- Users table
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    hashed_password VARCHAR(255) NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    preferences JSONB DEFAULT '{}'::jsonb,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE
);

-- Create index on users
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);

-- Refresh tokens table for JWT
CREATE TABLE refresh_tokens (
    id SERIAL PRIMARY KEY,
    user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token VARCHAR(500) UNIQUE NOT NULL,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_revoked BOOLEAN DEFAULT FALSE
);

CREATE INDEX idx_refresh_tokens_user_id ON refresh_tokens(user_id);
CREATE INDEX idx_refresh_tokens_token ON refresh_tokens(token);
CREATE INDEX idx_refresh_tokens_expires_at ON refresh_tokens(expires_at);

-- Disease types table
CREATE TABLE disease_types (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) UNIQUE NOT NULL,
    category VARCHAR(50),
    description TEXT,
    symptoms JSONB DEFAULT '[]'::jsonb,
    risk_factors JSONB DEFAULT '[]'::jsonb,
    recommended_tests JSONB DEFAULT '[]'::jsonb,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_disease_types_name ON disease_types(name);
CREATE INDEX idx_disease_types_category ON disease_types(category);

-- Health records table
CREATE TABLE health_records (
    id SERIAL PRIMARY KEY,
    user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    data_type VARCHAR(50) NOT NULL,
    data JSONB NOT NULL,
    source VARCHAR(50),
    ai_analyzed INTEGER DEFAULT 0,
    recorded_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_health_records_user_id ON health_records(user_id);
CREATE INDEX idx_health_records_data_type ON health_records(data_type);
CREATE INDEX idx_health_records_recorded_at ON health_records(recorded_at);

-- Questionnaire templates table
CREATE TABLE questionnaire_templates (
    id SERIAL PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    disease_type VARCHAR(100),
    questions JSONB NOT NULL,
    is_active INTEGER DEFAULT 1,
    created_by INTEGER REFERENCES users(id),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_questionnaire_templates_disease_type ON questionnaire_templates(disease_type);
CREATE INDEX idx_questionnaire_templates_is_active ON questionnaire_templates(is_active);

-- User questionnaires table
CREATE TABLE user_questionnaires (
    id SERIAL PRIMARY KEY,
    user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    template_id INTEGER NOT NULL REFERENCES questionnaire_templates(id),
    answers JSONB NOT NULL,
    status VARCHAR(20) DEFAULT 'pending',
    ai_analysis JSONB,
    completed_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_user_questionnaires_user_id ON user_questionnaires(user_id);
CREATE INDEX idx_user_questionnaires_template_id ON user_questionnaires(template_id);
CREATE INDEX idx_user_questionnaires_status ON user_questionnaires(status);

-- AI analyses table
CREATE TABLE ai_analyses (
    id SERIAL PRIMARY KEY,
    user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    analysis_type VARCHAR(50) NOT NULL,
    input_data JSONB,
    result JSONB NOT NULL,
    confidence_score NUMERIC(5,4),
    model_used VARCHAR(50),
    recommendations JSONB,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_ai_analyses_user_id ON ai_analyses(user_id);
CREATE INDEX idx_ai_analyses_analysis_type ON ai_analyses(analysis_type);
CREATE INDEX idx_ai_analyses_created_at ON ai_analyses(created_at);

-- Insert initial data for disease types
INSERT INTO disease_types (name, category, description, symptoms, risk_factors, recommended_tests) VALUES
('高血压', 'chronic', '高血压是一种常见的慢性疾病，指动脉血压持续升高。长期高血压可能导致心脏病、中风、肾脏疾病等并发症。',
 '["头痛", "头晕", "心悸", "耳鸣", "失眠"]'::jsonb,
 '["年龄", "家族史", "高盐饮食", "缺乏运动", "肥胖", "吸烟", "饮酒"]'::jsonb,
 '["血压测量", "心电图", "尿常规", "肾功能检查", "血脂检查"]'::jsonb),
('糖尿病', 'chronic', '糖尿病是一种代谢性疾病，特征是血糖水平异常升高。主要类型包括1型和2型糖尿病。',
 '["多饮", "多尿", "多食", "体重下降", "疲劳", "视力模糊"]'::jsonb,
 '["家族史", "肥胖", "缺乏运动", "年龄", "妊娠期糖尿病史"]'::jsonb,
 '["空腹血糖", "糖化血红蛋白", "口服葡萄糖耐量试验", "胰岛素检测"]'::jsonb),
('冠心病', 'chronic', '冠心病是由于冠状动脉狭窄或阻塞导致心肌缺血的疾病。是心血管疾病中最常见的类型。',
 '["胸痛", "胸闷", "气短", "心悸", "疲劳", "出汗"]'::jsonb,
 '["高血压", "高血脂", "糖尿病", "吸烟", "肥胖", "缺乏运动", "家族史", "年龄"]'::jsonb,
 '["心电图", "心脏彩超", "冠状动脉造影", "运动负荷试验", "CT冠状动脉成像"]'::jsonb),
('慢性阻塞性肺疾病', 'chronic', 'COPD是一种常见的慢性呼吸系统疾病，特征是气流受限，通常与接触有害颗粒或气体有关。',
 '["咳嗽", "咳痰", "呼吸困难", "喘息", "胸闷"]'::jsonb,
 '["吸烟", "空气污染", "职业性粉尘接触", "呼吸道感染", "家族史"]'::jsonb,
 '["肺功能检查", "胸部X光", "胸部CT", "血气分析"]'::jsonb),
('慢性肾病', 'chronic', '慢性肾病是指肾脏结构或功能异常超过3个月，影响肾脏健康。',
 '["水肿", "乏力", "食欲不振", "恶心", "尿量改变", "尿色异常"]'::jsonb,
 '["糖尿病", "高血压", "家族史", "年龄", "肥胖", "吸烟"]'::jsonb,
 '["尿常规", "血肌酐", "尿素氮", "肾小球滤过率", "肾脏超声"]'::jsonb);

-- Insert sample questionnaire templates
INSERT INTO questionnaire_templates (title, description, disease_type, questions, is_active) VALUES
('高血压风险评估问卷', '通过评估您的生活方式和健康指标，评估患高血压的风险程度。',
 '高血压',
 '[
   {
     "id": 1,
     "type": "single_choice",
     "question": "您的年龄是？",
     "options": ["18-30岁", "31-45岁", "46-60岁", "60岁以上"],
     "required": true
   },
   {
     "id": 2,
     "type": "single_choice",
     "question": "您的家族中是否有高血压病史？",
     "options": ["没有", "父母一方有", "父母双方都有", "祖父母也有"],
     "required": true
   },
   {
     "id": 3,
     "type": "single_choice",
     "question": "您每周的食盐量大约是多少？",
     "options": ["很少吃咸食", "适量", "较咸", "非常咸"],
     "required": true
   },
   {
     "id": 4,
     "type": "multiple_choice",
     "question": "您是否有以下症状？（多选）",
     "options": ["经常头痛", "容易头晕", "耳鸣", "心悸", "失眠", "以上都没有"],
     "required": true
   },
   {
     "id": 5,
     "type": "single_choice",
     "question": "您每周运动几次？",
     "options": ["几乎不运动", "1-2次", "3-4次", "5次以上"],
     "required": true
   }
 ]'::jsonb,
 1),
('糖尿病风险评估问卷', '通过评估您的生活方式和健康状况，评估患糖尿病的风险。',
 '糖尿病',
 '[
   {
     "id": 1,
     "type": "single_choice",
     "question": "您的BMI指数大约是多少？",
     "options": ["正常（18.5-24.9）", "超重（25-29.9）", "肥胖（30-34.9）", "重度肥胖（35以上）"],
     "required": true
   },
   {
     "id": 2,
     "type": "single_choice",
     "question": "您的家族中是否有糖尿病病史？",
     "options": ["没有", "父母一方有", "父母双方都有", "其他亲属有"],
     "required": true
   },
   {
     "id": 3,
     "type": "multiple_choice",
     "question": "您是否有以下症状？（多选）",
     "options": ["经常口渴", "多尿", "容易饥饿", "体重不明原因下降", "疲劳", "视力模糊", "以上都没有"],
     "required": true
   },
   {
     "id": 4,
     "type": "single_choice",
     "question": "您每周摄入含糖饮料和甜食的频率？",
     "options": ["很少或从不", "1-2次", "3-5次", "几乎每天"],
     "required": true
   }
 ]'::jsonb,
 1);

-- Create a function to update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Create triggers for updated_at
CREATE TRIGGER update_users_updated_at BEFORE UPDATE ON users
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_disease_types_updated_at BEFORE UPDATE ON disease_types
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_questionnaire_templates_updated_at BEFORE UPDATE ON questionnaire_templates
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_user_questionnaires_updated_at BEFORE UPDATE ON user_questionnaires
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Grant permissions (if needed)
-- GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO health_user;
-- GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO health_user;

-- Database initialization complete
SELECT 'Database initialization completed successfully!' as status;
