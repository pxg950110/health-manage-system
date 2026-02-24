-- EMPI患者主索引相关表
CREATE TABLE IF NOT EXISTS empi_master (
    id BIGSERIAL PRIMARY KEY,
    empi_id VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    gender VARCHAR(10),
    birth_date DATE,
    id_card VARCHAR(18),
    id_card_hash VARCHAR(64),
    phone VARCHAR(20),
    phone_hash VARCHAR(64),
    match_status VARCHAR(20) DEFAULT 'confirmed',
    match_confidence DECIMAL(5,2),
    merge_status VARCHAR(20) DEFAULT 'master',
    master_id BIGINT,
    source_count INTEGER DEFAULT 0,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_empi_master_empi_id ON empi_master(empi_id);
CREATE INDEX idx_empi_master_id_card_hash ON empi_master(id_card_hash);
CREATE INDEX idx_empi_master_phone_hash ON empi_master(phone_hash);
CREATE INDEX idx_empi_master_name ON empi_master(name);

COMMENT ON TABLE empi_master IS 'EMPI患者主索引表';
COMMENT ON COLUMN empi_master.empi_id IS 'EMPI全局唯一标识';
COMMENT ON COLUMN empi_master.id_card_hash IS '身份证哈希值(用于匹配)';
COMMENT ON COLUMN empi_master.phone_hash IS '手机号哈希值(用于匹配)';
COMMENT ON COLUMN empi_master.match_status IS '匹配状态: confirmed/pending/merged';
COMMENT ON COLUMN empi_master.merge_status IS '合并状态: master/merged/pending';

CREATE TABLE IF NOT EXISTS empi_cross_reference (
    id BIGSERIAL PRIMARY KEY,
    empi_id BIGINT NOT NULL,
    source_system VARCHAR(50) NOT NULL,
    source_org VARCHAR(100),
    source_patient_id VARCHAR(100) NOT NULL,
    source_patient_no VARCHAR(100),
    source_data JSONB,
    match_type VARCHAR(20),
    match_confidence DECIMAL(5,2),
    match_time TIMESTAMP,
    match_by BIGINT,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_empi_cross_ref_empi_id ON empi_cross_reference(empi_id);
CREATE INDEX idx_empi_cross_ref_source ON empi_cross_reference(source_system, source_patient_id);

COMMENT ON TABLE empi_cross_reference IS '患者交叉索引表';
COMMENT ON COLUMN empi_cross_reference.source_system IS '来源系统: HEALTH_EXAM/HIS_OUTPATIENT/HIS_INPATIENT等';

CREATE TABLE IF NOT EXISTS empi_merge_log (
    id BIGSERIAL PRIMARY KEY,
    master_empi_id BIGINT NOT NULL,
    merged_empi_id BIGINT NOT NULL,
    merge_type VARCHAR(20),
    merge_reason TEXT,
    merge_by BIGINT,
    merge_time TIMESTAMP,
    rollback_time TIMESTAMP,
    rollback_by BIGINT
);

CREATE INDEX idx_empi_merge_log_master ON empi_merge_log(master_empi_id);
CREATE INDEX idx_empi_merge_log_merged ON empi_merge_log(merged_empi_id);

COMMENT ON TABLE empi_merge_log IS '患者合并记录表';

CREATE TABLE IF NOT EXISTS empi_match_rules (
    id BIGSERIAL PRIMARY KEY,
    rule_name VARCHAR(100) NOT NULL,
    rule_type VARCHAR(50),
    match_fields JSONB,
    weight_config JSONB,
    threshold_exact DECIMAL(5,2),
    threshold_fuzzy DECIMAL(5,2),
    priority INTEGER,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE empi_match_rules IS 'EMPI匹配规则配置表';

-- 数据字典相关表
CREATE TABLE IF NOT EXISTS dict_department (
    id BIGSERIAL PRIMARY KEY,
    dept_code VARCHAR(50) UNIQUE NOT NULL,
    dept_name VARCHAR(100) NOT NULL,
    dept_alias VARCHAR(200),
    parent_id BIGINT,
    dept_type VARCHAR(20),
    dept_category VARCHAR(50),
    is_clinical BOOLEAN DEFAULT false,
    is_inpatient BOOLEAN DEFAULT false,
    is_outpatient BOOLEAN DEFAULT false,
    bed_count INTEGER,
    location VARCHAR(200),
    phone VARCHAR(50),
    introduction TEXT,
    sort_order INTEGER,
    is_system BOOLEAN DEFAULT false,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_dict_dept_parent ON dict_department(parent_id);
CREATE INDEX idx_dict_dept_type ON dict_department(dept_type);

COMMENT ON TABLE dict_department IS '科室字典表';

CREATE TABLE IF NOT EXISTS dict_staff (
    id BIGSERIAL PRIMARY KEY,
    staff_code VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    name_pinyin VARCHAR(200),
    gender VARCHAR(10),
    birth_date DATE,
    id_card VARCHAR(18),
    phone VARCHAR(20),
    email VARCHAR(100),
    department_id BIGINT,
    staff_type VARCHAR(20),
    position VARCHAR(100),
    title VARCHAR(100),
    education VARCHAR(50),
    specialty VARCHAR(200),
    qualification_no VARCHAR(100),
    qualification_type VARCHAR(50),
    practice_scope TEXT,
    photo_url VARCHAR(500),
    introduction TEXT,
    is_expert BOOLEAN DEFAULT false,
    is_active BOOLEAN DEFAULT true,
    entry_date DATE,
    leave_date DATE,
    user_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_dict_staff_dept ON dict_staff(department_id);
CREATE INDEX idx_dict_staff_type ON dict_staff(staff_type);
CREATE INDEX idx_dict_staff_name ON dict_staff(name);

COMMENT ON TABLE dict_staff IS '员工字典表';

CREATE TABLE IF NOT EXISTS dict_diagnosis_icd10 (
    id BIGSERIAL PRIMARY KEY,
    icd_code VARCHAR(10) UNIQUE NOT NULL,
    icd_name VARCHAR(500) NOT NULL,
    icd_name_en VARCHAR(500),
    parent_code VARCHAR(10),
    chapter VARCHAR(50),
    block VARCHAR(100),
    category VARCHAR(100),
    is_leaf BOOLEAN DEFAULT true,
    is_main BOOLEAN DEFAULT true,
    is_chronic BOOLEAN DEFAULT false,
    is_infectious BOOLEAN DEFAULT false,
    gender_specific VARCHAR(10),
    age_range VARCHAR(50),
    description TEXT,
    synonyms JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_dict_diagnosis_code ON dict_diagnosis_icd10(icd_code);
CREATE INDEX idx_dict_diagnosis_chapter ON dict_diagnosis_icd10(chapter);
CREATE INDEX idx_dict_diagnosis_chronic ON dict_diagnosis_icd10(is_chronic);

COMMENT ON TABLE dict_diagnosis_icd10 IS 'ICD-10诊断字典表';

CREATE TABLE IF NOT EXISTS dict_operation_icd9 (
    id BIGSERIAL PRIMARY KEY,
    op_code VARCHAR(10) UNIQUE NOT NULL,
    op_name VARCHAR(500) NOT NULL,
    op_name_en VARCHAR(500),
    parent_code VARCHAR(10),
    chapter VARCHAR(50),
    section VARCHAR(100),
    is_leaf BOOLEAN DEFAULT true,
    op_level VARCHAR(20),
    op_type VARCHAR(50),
    anesthesia_type VARCHAR(50),
    incision_type VARCHAR(20),
    risk_level VARCHAR(20),
    avg_duration INTEGER,
    required_staff INTEGER,
    required_equipment JSONB,
    indication TEXT,
    contraindication TEXT,
    pre_op_preparation TEXT,
    post_op_care TEXT,
    description TEXT,
    synonyms JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_dict_op_code ON dict_operation_icd9(op_code);
CREATE INDEX idx_dict_op_level ON dict_operation_icd9(op_level);

COMMENT ON TABLE dict_operation_icd9 IS 'ICD-9-CM-3手术字典表';

-- 标签管理相关表
CREATE TABLE IF NOT EXISTS dict_tag_category (
    id BIGSERIAL PRIMARY KEY,
    category_code VARCHAR(50) UNIQUE NOT NULL,
    category_name VARCHAR(100) NOT NULL,
    parent_id BIGINT,
    category_type VARCHAR(20),
    icon VARCHAR(100),
    color VARCHAR(20),
    sort_order INTEGER,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE dict_tag_category IS '标签分类表';

CREATE TABLE IF NOT EXISTS dict_tag (
    id BIGSERIAL PRIMARY KEY,
    tag_code VARCHAR(50) UNIQUE NOT NULL,
    tag_name VARCHAR(100) NOT NULL,
    tag_name_en VARCHAR(100),
    category_id BIGINT,
    tag_type VARCHAR(20),
    value_type VARCHAR(20),
    data_source VARCHAR(50),
    update_frequency VARCHAR(20),
    is_dynamic BOOLEAN DEFAULT false,
    is_system BOOLEAN DEFAULT false,
    is_visible BOOLEAN DEFAULT true,
    sort_order INTEGER,
    description TEXT,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_dict_tag_category ON dict_tag(category_id);
CREATE INDEX idx_dict_tag_code ON dict_tag(tag_code);

COMMENT ON TABLE dict_tag IS '标签定义表';

CREATE TABLE IF NOT EXISTS dict_tag_value (
    id BIGSERIAL PRIMARY KEY,
    tag_id BIGINT NOT NULL,
    value_code VARCHAR(50),
    value_name VARCHAR(100) NOT NULL,
    value_order INTEGER,
    color VARCHAR(20),
    is_default BOOLEAN DEFAULT false,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_dict_tag_value_tag ON dict_tag_value(tag_id);

COMMENT ON TABLE dict_tag_value IS '标签值域表';

CREATE TABLE IF NOT EXISTS tag_rule (
    id BIGSERIAL PRIMARY KEY,
    rule_code VARCHAR(50) UNIQUE NOT NULL,
    rule_name VARCHAR(100) NOT NULL,
    tag_id BIGINT,
    tag_value_id BIGINT,
    rule_type VARCHAR(20),
    rule_priority INTEGER,
    trigger_type VARCHAR(20),
    trigger_config JSONB,
    effective_start TIMESTAMP,
    effective_end TIMESTAMP,
    is_auto_execute BOOLEAN DEFAULT false,
    execute_schedule VARCHAR(100),
    description TEXT,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_tag_rule_tag ON tag_rule(tag_id);
CREATE INDEX idx_tag_rule_auto ON tag_rule(is_auto_execute);

COMMENT ON TABLE tag_rule IS '标签规则定义表';

CREATE TABLE IF NOT EXISTS tag_rule_condition (
    id BIGSERIAL PRIMARY KEY,
    rule_id BIGINT NOT NULL,
    condition_group INTEGER,
    condition_order INTEGER,
    field_type VARCHAR(50),
    field_code VARCHAR(100),
    field_name VARCHAR(200),
    operator VARCHAR(20),
    value_type VARCHAR(20),
    value TEXT,
    value_unit VARCHAR(20),
    logic_operator VARCHAR(10),
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_tag_rule_cond_rule ON tag_rule_condition(rule_id);

COMMENT ON TABLE tag_rule_condition IS '标签规则条件表';

CREATE TABLE IF NOT EXISTS tag_rule_action (
    id BIGSERIAL PRIMARY KEY,
    rule_id BIGINT NOT NULL,
    action_order INTEGER,
    action_type VARCHAR(20),
    tag_id BIGINT,
    tag_value_id BIGINT,
    value_expression VARCHAR(500),
    expire_days INTEGER,
    confidence DECIMAL(5,2),
    is_active BOOLEAN DEFAULT true
);

CREATE INDEX idx_tag_rule_action_rule ON tag_rule_action(rule_id);

COMMENT ON TABLE tag_rule_action IS '标签规则动作表';

CREATE TABLE IF NOT EXISTS patient_tag (
    id BIGSERIAL PRIMARY KEY,
    empi_id BIGINT NOT NULL,
    tag_id BIGINT NOT NULL,
    tag_value_id BIGINT,
    tag_value VARCHAR(500),
    tag_source VARCHAR(20),
    rule_id BIGINT,
    ai_task_id BIGINT,
    confidence DECIMAL(5,2),
    evidence JSONB,
    effective_start TIMESTAMP,
    effective_end TIMESTAMP,
    is_current BOOLEAN DEFAULT true,
    is_manual BOOLEAN DEFAULT false,
    verified_by BIGINT,
    verified_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_patient_tag_empi ON patient_tag(empi_id);
CREATE INDEX idx_patient_tag_tag ON patient_tag(tag_id);
CREATE INDEX idx_patient_tag_current ON patient_tag(empi_id, is_current);

COMMENT ON TABLE patient_tag IS '患者标签实例表';

CREATE TABLE IF NOT EXISTS tag_history (
    id BIGSERIAL PRIMARY KEY,
    empi_id BIGINT NOT NULL,
    tag_id BIGINT NOT NULL,
    old_value_id BIGINT,
    old_value VARCHAR(500),
    new_value_id BIGINT,
    new_value VARCHAR(500),
    change_type VARCHAR(20),
    change_source VARCHAR(20),
    rule_id BIGINT,
    change_reason TEXT,
    changed_by BIGINT,
    changed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_tag_history_empi ON tag_history(empi_id);

COMMENT ON TABLE tag_history IS '标签历史记录表';

-- 初始化标签分类数据
INSERT INTO dict_tag_category (category_code, category_name, category_type, sort_order) VALUES
('BASIC', '基础信息', 'basic', 1),
('DISEASE', '疾病相关', 'clinical', 2),
('RISK', '风险评估', 'clinical', 3),
('BEHAVIOR', '行为特征', 'clinical', 4),
('SERVICE', '服务标签', 'management', 5),
('AI', 'AI标签', 'ai', 6)
ON CONFLICT (category_code) DO NOTHING;

-- 初始化EMPI匹配规则
INSERT INTO empi_match_rules (rule_name, rule_type, match_fields, weight_config, threshold_exact, threshold_fuzzy, priority) VALUES
('身份证精确匹配', 'exact', '{"fields": ["id_card"]}', '{"id_card": 100}', 100, NULL, 1),
('身份证+姓名匹配', 'combination', '{"fields": ["id_card", "name"]}', '{"id_card": 80, "name": 20}', 100, 80, 2),
('姓名+性别+出生日期+手机', 'combination', '{"fields": ["name", "gender", "birth_date", "phone"]}', '{"name": 30, "gender": 10, "birth_date": 30, "phone": 30}', 95, 75, 3),
('姓名+性别+出生日期', 'combination', '{"fields": ["name", "gender", "birth_date"]}', '{"name": 40, "gender": 20, "birth_date": 40}', 90, 70, 4)
ON CONFLICT DO NOTHING;

-- 检查项目字典表
CREATE TABLE IF NOT EXISTS dict_exam_item (
    id BIGSERIAL PRIMARY KEY,
    exam_code VARCHAR(50) UNIQUE NOT NULL,
    exam_name VARCHAR(200) NOT NULL,
    exam_name_en VARCHAR(200),
    exam_category VARCHAR(50),
    exam_subcategory VARCHAR(50),
    exam_part VARCHAR(100),
    exam_method VARCHAR(200),
    price DECIMAL(10,2),
    report_template TEXT,
    required_preparation TEXT,
    contraindication TEXT,
    clinical_significance TEXT,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_dict_exam_category ON dict_exam_item(exam_category);
CREATE INDEX idx_dict_exam_code ON dict_exam_item(exam_code);

COMMENT ON TABLE dict_exam_item IS '检查项目字典表';

-- 检验项目字典表
CREATE TABLE IF NOT EXISTS dict_lab_item (
    id BIGSERIAL PRIMARY KEY,
    lab_code VARCHAR(50) UNIQUE NOT NULL,
    loinc_code VARCHAR(20),
    lab_name VARCHAR(200) NOT NULL,
    lab_name_en VARCHAR(200),
    lab_category VARCHAR(50),
    lab_subcategory VARCHAR(50),
    specimen_type VARCHAR(50),
    specimen_volume VARCHAR(50),
    container_type VARCHAR(50),
    storage_condition VARCHAR(100),
    test_method VARCHAR(100),
    unit VARCHAR(20),
    ref_range_male VARCHAR(100),
    ref_range_female VARCHAR(100),
    ref_range_child VARCHAR(100),
    panic_low VARCHAR(50),
    panic_high VARCHAR(50),
    price DECIMAL(10,2),
    tat INTEGER,
    clinical_significance TEXT,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_dict_lab_category ON dict_lab_item(lab_category);
CREATE INDEX idx_dict_lab_code ON dict_lab_item(lab_code);
CREATE INDEX idx_dict_lab_loinc ON dict_lab_item(loinc_code);

COMMENT ON TABLE dict_lab_item IS '检验项目字典表';

-- 药品字典表
CREATE TABLE IF NOT EXISTS dict_drug (
    id BIGSERIAL PRIMARY KEY,
    drug_code VARCHAR(50) UNIQUE NOT NULL,
    drug_name VARCHAR(200) NOT NULL,
    drug_name_en VARCHAR(200),
    generic_name VARCHAR(200),
    trade_name VARCHAR(200),
    drug_form VARCHAR(50),
    specification VARCHAR(100),
    unit VARCHAR(20),
    drug_category VARCHAR(50),
    drug_type VARCHAR(50),
    atc_code VARCHAR(20),
    pharmacology TEXT,
    indication TEXT,
    contraindication TEXT,
    adverse_reaction TEXT,
    dosage_form TEXT,
    storage_condition VARCHAR(100),
    manufacturer VARCHAR(200),
    approval_no VARCHAR(100),
    is_otc BOOLEAN DEFAULT false,
    is_prescription BOOLEAN DEFAULT true,
    is_narcotic BOOLEAN DEFAULT false,
    is_psychotropic BOOLEAN DEFAULT false,
    is_antibiotic BOOLEAN DEFAULT false,
    price DECIMAL(10,2),
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_dict_drug_category ON dict_drug(drug_category);
CREATE INDEX idx_dict_drug_code ON dict_drug(drug_code);
CREATE INDEX idx_dict_drug_name ON dict_drug(drug_name);

COMMENT ON TABLE dict_drug IS '药品字典表';

-- AI标签模型表
CREATE TABLE IF NOT EXISTS ai_tag_model (
    id BIGSERIAL PRIMARY KEY,
    model_code VARCHAR(50) UNIQUE NOT NULL,
    model_name VARCHAR(100) NOT NULL,
    model_type VARCHAR(50),
    tag_id BIGINT,
    algorithm VARCHAR(50),
    model_config JSONB,
    feature_config JSONB,
    training_config JSONB,
    model_version VARCHAR(20),
    accuracy DECIMAL(5,2),
    precision DECIMAL(5,2),
    recall DECIMAL(5,2),
    f1_score DECIMAL(5,2),
    last_trained_at TIMESTAMP,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_ai_tag_model_code ON ai_tag_model(model_code);
CREATE INDEX idx_ai_tag_model_type ON ai_tag_model(model_type);

COMMENT ON TABLE ai_tag_model IS 'AI标签模型表';

-- AI标签任务表
CREATE TABLE IF NOT EXISTS ai_tag_task (
    id BIGSERIAL PRIMARY KEY,
    task_code VARCHAR(50) UNIQUE NOT NULL,
    model_id BIGINT NOT NULL,
    task_type VARCHAR(20),
    target_scope VARCHAR(20),
    target_config JSONB,
    schedule_type VARCHAR(20),
    schedule_config JSONB,
    status VARCHAR(20) DEFAULT 'pending',
    total_count INTEGER,
    processed_count INTEGER,
    success_count INTEGER,
    fail_count INTEGER,
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    error_message TEXT,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_ai_tag_task_model ON ai_tag_task(model_id);
CREATE INDEX idx_ai_tag_task_status ON ai_tag_task(status);

COMMENT ON TABLE ai_tag_task IS 'AI标签任务表';
