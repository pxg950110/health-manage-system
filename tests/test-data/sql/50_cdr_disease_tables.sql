-- ============================================================================
-- CDR 数据中心扩展表和专病管理系统表结构
-- ============================================================================
-- 文件: 50_cdr_disease_tables.sql
-- 说明: 创建 CDR 扩展表（医保、护理、麻醉、植入物、并发症、EMPI关联）
--       和专病管理系统表（专病定义、专病患者、指标定义）
-- ============================================================================

\echo '================================================'
\echo '创建 CDR 扩展表和专病管理系统表'
\echo '================================================'

-- ============================================================================
-- 1. CDR 扩展表
-- ============================================================================

-- 1.1 医保信息表
CREATE TABLE IF NOT EXISTS cdr_medical_insurance (
    id BIGSERIAL PRIMARY KEY,
    empi VARCHAR(50),
    patient_id VARCHAR(50),
    visit_id VARCHAR(50),
    insurance_type VARCHAR(20),
    insurance_policy_no VARCHAR(50),
    insurance_company VARCHAR(100),
    payment_method VARCHAR(20),
    self_pay_ratio DECIMAL(5,2),
    source_system VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 1.2 护理记录表
CREATE TABLE IF NOT EXISTS cdr_nursing_record (
    id BIGSERIAL PRIMARY KEY,
    empi VARCHAR(50),
    patient_id VARCHAR(50),
    visit_id VARCHAR(50),
    record_date DATE,
    nursing_level VARCHAR(20),
    nursing_measures TEXT,
    nursing_assessment TEXT,
    nurse_name VARCHAR(50),
    nurse_code VARCHAR(20),
    record_content TEXT,
    vital_sign_time TIMESTAMP,
    temperature DECIMAL(4,1),
    pulse INTEGER,
    respiration INTEGER,
    systolic_bp INTEGER,
    diastolic_bp INTEGER,
    source_system VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 1.3 麻醉记录表
CREATE TABLE IF NOT EXISTS cdr_anesthesia_record (
    id BIGSERIAL PRIMARY KEY,
    surgery_id VARCHAR(50) NOT NULL,
    empi VARCHAR(50),
    patient_id VARCHAR(50),
    anesthesia_start_time TIMESTAMP,
    anesthesia_end_time TIMESTAMP,
    anesthesia_method VARCHAR(50),
    anesthesia_doctor VARCHAR(50),
    anesthesia_doctor_code VARCHAR(20),
    asa_grade VARCHAR(10),
    anesthesia_risk VARCHAR(20),
    anesthesia_drugs TEXT,
    anesthesia_dosage TEXT,
    intraoperative_monitoring TEXT,
    anesthesia_complications TEXT,
    postoperative_analgesia TEXT,
    source_system VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 1.4 植入物记录表
CREATE TABLE IF NOT EXISTS cdr_implant_record (
    id BIGSERIAL PRIMARY KEY,
    surgery_id VARCHAR(50) NOT NULL,
    implant_type VARCHAR(100),
    implant_name VARCHAR(200),
    manufacturer VARCHAR(100),
    model VARCHAR(100),
    batch_no VARCHAR(50),
    expiry_date DATE,
    registration_no VARCHAR(100),
    implant_site VARCHAR(200),
    quantity INTEGER,
    unit_price DECIMAL(12,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 1.5 并发症记录表
CREATE TABLE IF NOT EXISTS cdr_complication_record (
    id BIGSERIAL PRIMARY KEY,
    surgery_id VARCHAR(50) NOT NULL,
    empi VARCHAR(50),
    patient_id VARCHAR(50),
    complication_type VARCHAR(100),
    complication_code VARCHAR(50),
    complication_name VARCHAR(200),
    occurrence_date TIMESTAMP,
    severity VARCHAR(20),
    treatment_given TEXT,
    outcome VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 1.6 EMPI关联表
CREATE TABLE IF NOT EXISTS cdr_empi_link (
    id BIGSERIAL PRIMARY KEY,
    empi VARCHAR(50) NOT NULL,
    source_system VARCHAR(50) NOT NULL,
    source_patient_id VARCHAR(50) NOT NULL,
    source_patient_name VARCHAR(100),
    source_id_card VARCHAR(18),
    link_status VARCHAR(20) DEFAULT 'active',
    confidence_score INTEGER,
    link_type VARCHAR(20),
    linked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    linked_by VARCHAR(50),
    last_verified_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_cdr_empi_link UNIQUE (empi, source_system, source_patient_id)
);

-- ============================================================================
-- 2. 专病管理系统表
-- ============================================================================

-- 2.1 专病定义表
CREATE TABLE IF NOT EXISTS disease_definition (
    id BIGSERIAL PRIMARY KEY,
    disease_code VARCHAR(50) UNIQUE NOT NULL,
    disease_name VARCHAR(100) NOT NULL,
    icd10_codes TEXT,
    category VARCHAR(50),
    description TEXT,
    inclusion_criteria TEXT,
    exclusion_criteria TEXT,
    data_collection_template TEXT,
    follow_up_template TEXT,
    status VARCHAR(20) DEFAULT 'active',
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2.2 专病患者表
CREATE TABLE IF NOT EXISTS disease_patient (
    id BIGSERIAL PRIMARY KEY,
    disease_id BIGINT NOT NULL REFERENCES disease_definition(id),
    patient_id VARCHAR(50),
    empi VARCHAR(50),
    enrollment_date DATE,
    stage VARCHAR(50),
    severity VARCHAR(20),
    risk_level VARCHAR(20),
    comorbidities TEXT,
    status VARCHAR(20) DEFAULT 'active',
    last_visit_date DATE,
    follow_up_status VARCHAR(20),
    next_follow_up_date DATE,
    enrollment_source VARCHAR(20),
    responsible_doctor_id BIGINT,
    responsible_doctor_name VARCHAR(50),
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_disease_patient UNIQUE (disease_id, empi)
);

-- 2.3 指标定义表
CREATE TABLE IF NOT EXISTS indicator_definition (
    id BIGSERIAL PRIMARY KEY,
    indicator_code VARCHAR(50) UNIQUE NOT NULL,
    indicator_name VARCHAR(100) NOT NULL,
    indicator_type VARCHAR(30),
    disease_id BIGINT REFERENCES disease_definition(id),
    data_source TEXT,
    calculation_formula TEXT,
    unit VARCHAR(20),
    reference_range TEXT,
    description TEXT,
    category VARCHAR(50),
    data_type VARCHAR(20),
    collection_frequency VARCHAR(20),
    alert_threshold TEXT,
    status VARCHAR(20) DEFAULT 'active',
    sort_order INTEGER,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2.4 分析任务表
CREATE TABLE IF NOT EXISTS analysis_task (
    id BIGSERIAL PRIMARY KEY,
    task_name VARCHAR(100) NOT NULL,
    disease_id BIGINT REFERENCES disease_definition(id),
    analysis_type VARCHAR(50),
    indicator_ids TEXT,
    patient_criteria TEXT,
    time_range VARCHAR(50),
    config_json TEXT,
    status VARCHAR(20) DEFAULT 'pending',
    result_json TEXT,
    error_message TEXT,
    started_at TIMESTAMP,
    completed_at TIMESTAMP,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2.5 分析报告表
CREATE TABLE IF NOT EXISTS analysis_report (
    id BIGSERIAL PRIMARY KEY,
    task_id BIGINT REFERENCES analysis_task(id),
    report_name VARCHAR(100) NOT NULL,
    report_type VARCHAR(30),
    content_json TEXT,
    charts TEXT,
    summary TEXT,
    conclusions TEXT,
    generated_at TIMESTAMP,
    generated_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2.6 论文项目表
CREATE TABLE IF NOT EXISTS research_paper (
    id BIGSERIAL PRIMARY KEY,
    paper_title VARCHAR(200) NOT NULL,
    disease_id BIGINT REFERENCES disease_definition(id),
    paper_type VARCHAR(30),
    abstract TEXT,
    keywords TEXT,
    introduction TEXT,
    methods TEXT,
    results TEXT,
    discussion TEXT,
    conclusion TEXT,
    references TEXT,
    tables TEXT,
    figures TEXT,
    status VARCHAR(20) DEFAULT 'draft',
    ai_generated BOOLEAN DEFAULT false,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- 3. 创建索引
-- ============================================================================

-- CDR 扩展表索引
CREATE INDEX IF NOT EXISTS idx_cdr_insurance_empi ON cdr_medical_insurance(empi);
CREATE INDEX IF NOT EXISTS idx_cdr_insurance_patient ON cdr_medical_insurance(patient_id);
CREATE INDEX IF NOT EXISTS idx_cdr_insurance_type ON cdr_medical_insurance(insurance_type);

CREATE INDEX IF NOT EXISTS idx_cdr_nursing_empi ON cdr_nursing_record(empi);
CREATE INDEX IF NOT EXISTS idx_cdr_nursing_patient ON cdr_nursing_record(patient_id);
CREATE INDEX IF NOT EXISTS idx_cdr_nursing_date ON cdr_nursing_record(record_date);
CREATE INDEX IF NOT EXISTS idx_cdr_nursing_level ON cdr_nursing_record(nursing_level);

CREATE INDEX IF NOT EXISTS idx_cdr_anesthesia_surgery ON cdr_anesthesia_record(surgery_id);
CREATE INDEX IF NOT EXISTS idx_cdr_anesthesia_empi ON cdr_anesthesia_record(empi);
CREATE INDEX IF NOT EXISTS idx_cdr_anesthesia_method ON cdr_anesthesia_record(anesthesia_method);
CREATE INDEX IF NOT EXISTS idx_cdr_anesthesia_start ON cdr_anesthesia_record(anesthesia_start_time);

CREATE INDEX IF NOT EXISTS idx_cdr_implant_surgery ON cdr_implant_record(surgery_id);
CREATE INDEX IF NOT EXISTS idx_cdr_implant_type ON cdr_implant_record(implant_type);
CREATE INDEX IF NOT EXISTS idx_cdr_implant_batch ON cdr_implant_record(batch_no);
CREATE INDEX IF NOT EXISTS idx_cdr_implant_expiry ON cdr_implant_record(expiry_date);

CREATE INDEX IF NOT EXISTS idx_cdr_complication_surgery ON cdr_complication_record(surgery_id);
CREATE INDEX IF NOT EXISTS idx_cdr_complication_type ON cdr_complication_record(complication_type);
CREATE INDEX IF NOT EXISTS idx_cdr_complication_date ON cdr_complication_record(occurrence_date);

CREATE INDEX IF NOT EXISTS idx_cdr_empi_link_empi ON cdr_empi_link(empi);
CREATE INDEX IF NOT EXISTS idx_cdr_empi_link_system ON cdr_empi_link(source_system);
CREATE INDEX IF NOT EXISTS idx_cdr_empi_link_status ON cdr_empi_link(link_status);

-- 专病管理系统索引
CREATE INDEX IF NOT EXISTS idx_disease_code ON disease_definition(disease_code);
CREATE INDEX IF NOT EXISTS idx_disease_category ON disease_definition(category);
CREATE INDEX IF NOT EXISTS idx_disease_status ON disease_definition(status);

CREATE INDEX IF NOT EXISTS idx_dp_disease ON disease_patient(disease_id);
CREATE INDEX IF NOT EXISTS idx_dp_empi ON disease_patient(empi);
CREATE INDEX IF NOT EXISTS idx_dp_status ON disease_patient(status);
CREATE INDEX IF NOT EXISTS idx_dp_enrollment ON disease_patient(enrollment_date);

CREATE INDEX IF NOT EXISTS idx_indicator_code ON indicator_definition(indicator_code);
CREATE INDEX IF NOT EXISTS idx_indicator_disease ON indicator_definition(disease_id);
CREATE INDEX IF NOT EXISTS idx_indicator_type ON indicator_definition(indicator_type);
CREATE INDEX IF NOT EXISTS idx_indicator_category ON indicator_definition(category);

CREATE INDEX IF NOT EXISTS idx_task_disease ON analysis_task(disease_id);
CREATE INDEX IF NOT EXISTS idx_task_status ON analysis_task(status);
CREATE INDEX IF NOT EXISTS idx_task_type ON analysis_task(analysis_type);

CREATE INDEX IF NOT EXISTS idx_report_task ON analysis_report(task_id);
CREATE INDEX IF NOT EXISTS idx_report_type ON analysis_report(report_type);

CREATE INDEX IF NOT EXISTS idx_paper_disease ON research_paper(disease_id);
CREATE INDEX IF NOT EXISTS idx_paper_status ON research_paper(status);
CREATE INDEX IF NOT EXISTS idx_paper_type ON research_paper(paper_type);

-- ============================================================================
-- 4. 插入初始数据
-- ============================================================================

-- 4.1 插入专病定义数据
INSERT INTO disease_definition (disease_code, disease_name, icd10_codes, category, description, inclusion_criteria, exclusion_criteria, status, created_at, updated_at) VALUES
('HYPERTENSION', '高血压专病库', '["I10", "I11", "I12", "I13", "I15"]', '慢性病', '高血压患者专病管理，包括原发性高血压和继发性高血压', '{"diagnosis": ["I10", "I11", "I12", "I13", "I15"], "age": ">=18"}', '{"pregnancy": true}', 'active', NOW(), NOW()),
('DIABETES', '糖尿病专病库', '["E10", "E11", "E12", "E13", "E14"]', '慢性病', '糖尿病患者专病管理，包括1型糖尿病、2型糖尿病等', '{"diagnosis": ["E10", "E11", "E12", "E13", "E14"], "age": ">=18"}', '{"pregnancy": true}', 'active', NOW(), NOW()),
('CHD', '冠心病专病库', '["I20", "I21", "I22", "I23", "I24", "I25"]', '慢性病', '冠心病患者专病管理，包括心绞痛、心肌梗死等', '{"diagnosis": ["I20", "I21", "I22", "I23", "I24", "I25"]}', '{}', 'active', NOW(), NOW()),
('STROKE', '脑卒中专病库', '["I60", "I61", "I62", "I63", "I64", "I65", "I66", "I67", "I68", "I69"]', '急性病', '脑卒中患者专病管理，包括缺血性卒中和出血性卒中', '{"diagnosis": ["I60", "I61", "I62", "I63", "I64", "I65", "I66", "I67", "I68", "I69"]}', '{}', 'active', NOW(), NOW()),
('COPD', 'COPD专病库', '["J40", "J41", "J42", "J43", "J44"]', '慢性病', '慢性阻塞性肺疾病专病管理', '{"diagnosis": ["J40", "J41", "J42", "J43", "J44"]}', '{}', 'active', NOW(), NOW())
ON CONFLICT (disease_code) DO NOTHING;

-- 4.2 插入高血压专病指标
INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_type, unit, category, description, status, sort_order, created_at, updated_at)
SELECT 'SBP', '收缩压', 'basic', d.id, 'numeric', 'mmHg', '生命体征', '收缩压测量值', 'active', 1, NOW(), NOW() FROM disease_definition d WHERE d.disease_code = 'HYPERTENSION'
ON CONFLICT (indicator_code) DO NOTHING;

INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_type, unit, category, description, status, sort_order, created_at, updated_at)
SELECT 'DBP', '舒张压', 'basic', d.id, 'numeric', 'mmHg', '生命体征', '舒张压测量值', 'active', 2, NOW(), NOW() FROM disease_definition d WHERE d.disease_code = 'HYPERTENSION'
ON CONFLICT (indicator_code) DO NOTHING;

INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_type, unit, category, description, calculation_formula, status, sort_order, created_at, updated_at)
SELECT 'PP', '脉压差', 'derived', d.id, 'numeric', 'mmHg', '生命体征', '脉压差 = 收缩压 - 舒张压', 'SBP - DBP', 'active', 3, NOW(), NOW() FROM disease_definition d WHERE d.disease_code = 'HYPERTENSION'
ON CONFLICT (indicator_code) DO NOTHING;

INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_type, unit, category, description, status, sort_order, created_at, updated_at)
SELECT 'HR', '心率', 'basic', d.id, 'numeric', 'bpm', '生命体征', '心率测量值', 'active', 4, NOW(), NOW() FROM disease_definition d WHERE d.disease_code = 'HYPERTENSION'
ON CONFLICT (indicator_code) DO NOTHING;

INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_type, unit, category, description, reference_range, status, sort_order, created_at, updated_at)
SELECT 'BP_CONTROL_RATE', '血压达标率', 'quality', d.id, 'numeric', '%', '质控指标', '血压达标患者比例', '{"target": 70}', 'active', 10, NOW(), NOW() FROM disease_definition d WHERE d.disease_code = 'HYPERTENSION'
ON CONFLICT (indicator_code) DO NOTHING;

-- 4.3 插入糖尿病专病指标
INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_type, unit, category, description, status, sort_order, created_at, updated_at)
SELECT 'FPG', '空腹血糖', 'basic', d.id, 'numeric', 'mmol/L', '血糖', '空腹血糖测量值', 'active', 1, NOW(), NOW() FROM disease_definition d WHERE d.disease_code = 'DIABETES'
ON CONFLICT (indicator_code) DO NOTHING;

INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_type, unit, category, description, status, sort_order, created_at, updated_at)
SELECT '2hPG', '餐后2小时血糖', 'basic', d.id, 'numeric', 'mmol/L', '血糖', '餐后2小时血糖测量值', 'active', 2, NOW(), NOW() FROM disease_definition d WHERE d.disease_code = 'DIABETES'
ON CONFLICT (indicator_code) DO NOTHING;

INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_type, unit, category, description, reference_range, status, sort_order, created_at, updated_at)
SELECT 'HbA1c', '糖化血红蛋白', 'basic', d.id, 'numeric', '%', '血糖', '糖化血红蛋白(HbA1c)测量值', '{"normal": "< 6.0", "prediabetes": "6.0-6.4", "diabetes": ">= 6.5"}', 'active', 3, NOW(), NOW() FROM disease_definition d WHERE d.disease_code = 'DIABETES'
ON CONFLICT (indicator_code) DO NOTHING;

INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_type, unit, category, description, status, sort_order, created_at, updated_at)
SELECT 'BMI', '体重指数', 'basic', d.id, 'numeric', 'kg/m²', '体格检查', '体重指数', 'active', 5, NOW(), NOW() FROM disease_definition d WHERE d.disease_code = 'DIABETES'
ON CONFLICT (indicator_code) DO NOTHING;

INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_type, unit, category, description, reference_range, status, sort_order, created_at, updated_at)
SELECT 'GLYCEMIC_CONTROL_RATE', '血糖达标率', 'quality', d.id, 'numeric', '%', '质控指标', '血糖达标患者比例', '{"target": 65}', 'active', 10, NOW(), NOW() FROM disease_definition d WHERE d.disease_code = 'DIABETES'
ON CONFLICT (indicator_code) DO NOTHING;

-- ============================================================================
-- 5. 输出结果摘要
-- ============================================================================

\echo '================================================'
\echo 'CDR 扩展表和专病管理系统表创建完成'
\echo '================================================'

-- 显示创建的表
SELECT table_name AS "表名",
       (SELECT COUNT(*) FROM information_schema.columns c WHERE c.table_name = t.table_name AND c.table_schema = 'public') AS "字段数"
FROM information_schema.tables t
WHERE table_schema = 'public'
  AND (table_name LIKE 'cdr_%' OR table_name LIKE 'disease_%' OR table_name LIKE 'indicator_%' OR table_name LIKE 'analysis_%' OR table_name LIKE 'research_%')
ORDER BY table_name;

-- 显示专病定义
SELECT disease_code AS "专病编码", disease_name AS "专病名称", category AS "分类", status AS "状态"
FROM disease_definition
ORDER BY id;

-- 显示指标定义统计
SELECT d.disease_name AS "专病", COUNT(i.id) AS "指标数量"
FROM disease_definition d
LEFT JOIN indicator_definition i ON i.disease_id = d.id
GROUP BY d.disease_name
ORDER BY d.disease_name;

\echo '================================================'
\echo '创建完成！'
\echo '================================================'
