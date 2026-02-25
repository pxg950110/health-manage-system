-- ============================================================================
-- 缺失核心表创建脚本
-- 06-create-missing-core-tables.sql
-- ============================================================================
-- 创建慢性病管理、随访和标签相关核心表
-- ============================================================================

SET client_encoding = 'UTF8';

-- ============================================================================
-- 1. 慢性病档案表 (chronic_disease_records)
-- ============================================================================

CREATE TABLE IF NOT EXISTS chronic_disease_records (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    patient_name VARCHAR(100),
    patient_no VARCHAR(50),
    disease_type_id BIGINT,
    disease_name VARCHAR(100),
    disease_category VARCHAR(50),
    diagnosis_date DATE,
    diagnosis_hospital VARCHAR(200),
    diagnosis_doctor VARCHAR(100),
    icd_code VARCHAR(20),
    severity VARCHAR(20),
    stage VARCHAR(50),
    complications JSONB,
    management_plan TEXT,
    target_values JSONB,
    follow_up_frequency INTEGER DEFAULT 30,
    next_follow_up DATE,
    medications JSONB,
    status VARCHAR(20) DEFAULT 'active',
    last_follow_up_date DATE,
    follow_up_count INTEGER DEFAULT 0,
    risk_score INTEGER,
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id) REFERENCES patients(patient_id)
);

-- 添加索引
CREATE INDEX IF NOT EXISTS idx_chronic_patient_id ON chronic_disease_records(patient_id);
CREATE INDEX IF NOT EXISTS idx_chronic_disease_name ON chronic_disease_records(disease_name);
CREATE INDEX IF NOT EXISTS idx_chronic_status ON chronic_disease_records(status);
CREATE INDEX IF NOT EXISTS idx_chronic_diagnosis_doctor ON chronic_disease_records(diagnosis_doctor);

-- ============================================================================
-- 2. 随访记录表 (follow_up_records)
-- ============================================================================

CREATE TABLE IF NOT EXISTS follow_up_records (
    id BIGSERIAL PRIMARY KEY,
    chronic_record_id BIGINT NOT NULL,
    patient_id BIGINT NOT NULL,
    follow_up_type VARCHAR(50),
    follow_up_date TIMESTAMP,
    follower_id BIGINT,
    symptoms TEXT,
    vital_signs JSONB,
    medication_compliance VARCHAR(20),
    lifestyle JSONB,
    lab_results JSONB,
    condition_assessment VARCHAR(20),
    intervention TEXT,
    next_plan TEXT,
    attachments JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id) REFERENCES patients(patient_id)
);

-- 添加索引
CREATE INDEX IF NOT EXISTS idx_followup_patient_id ON follow_up_records(patient_id);
CREATE INDEX IF NOT EXISTS idx_followup_chronic_record_id ON follow_up_records(chronic_record_id);
CREATE INDEX IF NOT EXISTS idx_followup_date ON follow_up_records(follow_up_date);
CREATE INDEX IF NOT EXISTS idx_followup_follower_id ON follow_up_records(follower_id);

-- ============================================================================
-- 3. 患者标签关联表 (patient_tags)
-- ============================================================================

CREATE TABLE IF NOT EXISTS patient_tags (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    empi_id BIGINT,
    tag_id BIGINT NOT NULL,
    tag_value_id BIGINT,
    source_type VARCHAR(20),
    tag_source VARCHAR(20),
    source_rule_id BIGINT,
    confidence DECIMAL(5,2),
    is_manual BOOLEAN DEFAULT true,
    is_current BOOLEAN DEFAULT true,
    effective_start TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    effective_end TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id) REFERENCES patients(patient_id),
    FOREIGN KEY (tag_id) REFERENCES dict_tag(id),
    UNIQUE(patient_id, tag_id, effective_start)
);

-- 添加索引
CREATE INDEX IF NOT EXISTS idx_patient_tags_patient_id ON patient_tags(patient_id);
CREATE INDEX IF NOT EXISTS idx_patient_tags_tag_id ON patient_tags(tag_id);
CREATE INDEX IF NOT EXISTS idx_patient_tags_is_current ON patient_tags(is_current);
CREATE INDEX IF NOT EXISTS idx_patient_tags_source_type ON patient_tags(source_type);

-- ============================================================================
-- 4. 问卷模板表 (questionnaire_templates)
-- ============================================================================

CREATE TABLE IF NOT EXISTS questionnaire_templates (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    category VARCHAR(50),
    questions JSONB NOT NULL,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- 5. 用户问卷答案表 (user_questionnaires)
-- ============================================================================

CREATE TABLE IF NOT EXISTS user_questionnaires (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    template_id BIGINT,
    answers JSONB NOT NULL,
    score INTEGER,
    status VARCHAR(20) DEFAULT 'completed',
    submitted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id) REFERENCES patients(patient_id)
);

-- 添加索引
CREATE INDEX IF NOT EXISTS idx_user_questionnaires_patient_id ON user_questionnaires(patient_id);

-- ============================================================================
-- 6. 体检记录表 (health_exam)
-- ============================================================================

CREATE TABLE IF NOT EXISTS health_exam (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    exam_no VARCHAR(50),
    exam_date DATE,
    exam_type VARCHAR(50),
    exam_org VARCHAR(100),
    conclusion TEXT,
    suggestion TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id) REFERENCES patients(patient_id)
);

-- 添加索引
CREATE INDEX IF NOT EXISTS idx_health_exam_patient_id ON health_exam(patient_id);
CREATE INDEX IF NOT EXISTS idx_health_exam_date ON health_exam(exam_date);

-- ============================================================================
-- 输出结果
-- ============================================================================

\echo '================================================'
\echo '核心表创建完成'
\echo '================================================'
