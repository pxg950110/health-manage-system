-- 批量创建缺失的数据库表
-- 执行时间: 2026-03-08

-- 1. AI使用日志表
CREATE TABLE IF NOT EXISTS ai_usage_log (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT,
    service_type VARCHAR(50),
    request_text TEXT,
    response_text TEXT,
    tokens_used INTEGER,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. 自动创建日志表
CREATE TABLE IF NOT EXISTS auto_create_logs (
    id BIGSERIAL PRIMARY KEY,
    entity_type VARCHAR(50),
    entity_id BIGINT,
    operation VARCHAR(20),
    status VARCHAR(20),
    error_message TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 3. CDR费用汇总表
CREATE TABLE IF NOT EXISTS cdr_cost_summary (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    visit_type VARCHAR(20),
    total_cost DECIMAL(10,2),
    paid_amount DECIMAL(10,2),
    summary_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 4. CDR住院费用表
CREATE TABLE IF NOT EXISTS cdr_inpatient_cost (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    admission_id BIGINT,
    cost_type VARCHAR(50),
    amount DECIMAL(10,2),
    cost_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 5. CDR门诊费用表
CREATE TABLE IF NOT EXISTS cdr_outpatient_cost (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    visit_id BIGINT,
    cost_type VARCHAR(50),
    amount DECIMAL(10,2),
    cost_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 6. CDR病历记录表
CREATE TABLE IF NOT EXISTS cdr_medical_record (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    visit_id BIGINT,
    record_type VARCHAR(50),
    content TEXT,
    doctor_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 7. CDR手术记录表
CREATE TABLE IF NOT EXISTS cdr_surgery_record (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    surgery_no VARCHAR(50),
    surgery_name VARCHAR(200),
    surgery_date DATE,
    doctor_id BIGINT,
    status VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 8. 科室表
CREATE TABLE IF NOT EXISTS departments (
    id BIGSERIAL PRIMARY KEY,
    dept_code VARCHAR(50) UNIQUE,
    dept_name VARCHAR(100),
    parent_id BIGINT,
    dept_type VARCHAR(20),
    status VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 9. ICD-10诊断字典表
CREATE TABLE IF NOT EXISTS dict_diagnosis_icd10 (
    id BIGSERIAL PRIMARY KEY,
    icd_code VARCHAR(20) UNIQUE,
    diagnosis_name VARCHAR(200),
    chapter_code VARCHAR(10),
    status VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 10. 药品字典表
CREATE TABLE IF NOT EXISTS dict_drug (
    id BIGSERIAL PRIMARY KEY,
    drug_code VARCHAR(50) UNIQUE,
    drug_name VARCHAR(200),
    specification VARCHAR(100),
    unit VARCHAR(20),
    manufacturer VARCHAR(200),
    status VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 11. 检查项目字典表
CREATE TABLE IF NOT EXISTS dict_exam_items (
    id BIGSERIAL PRIMARY KEY,
    item_code VARCHAR(50) UNIQUE,
    item_name VARCHAR(200),
    item_type VARCHAR(50),
    price DECIMAL(10,2),
    status VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 12. 检验项目字典表
CREATE TABLE IF NOT EXISTS dict_lab_items (
    id BIGSERIAL PRIMARY KEY,
    item_code VARCHAR(50) UNIQUE,
    item_name VARCHAR(200),
    sample_type VARCHAR(50),
    reference_range VARCHAR(200),
    unit VARCHAR(20),
    status VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 13. ICD-9手术字典表
CREATE TABLE IF NOT EXISTS dict_operation_icd9 (
    id BIGSERIAL PRIMARY KEY,
    operation_code VARCHAR(20) UNIQUE,
    operation_name VARCHAR(200),
    category_code VARCHAR(10),
    status VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 14. 标签值字典表
CREATE TABLE IF NOT EXISTS dict_tag_value (
    id BIGSERIAL PRIMARY KEY,
    tag_id BIGINT,
    value_code VARCHAR(50),
    value_name VARCHAR(100),
    sort_order INTEGER,
    status VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 15. EMPI匹配规则表
CREATE TABLE IF NOT EXISTS empi_match_rules (
    id BIGSERIAL PRIMARY KEY,
    rule_name VARCHAR(100),
    rule_type VARCHAR(50),
    field_name VARCHAR(50),
    match_algorithm VARCHAR(50),
    weight DECIMAL(5,2),
    status VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 16. EMPI合并日志表
CREATE TABLE IF NOT EXISTS empi_merge_log (
    id BIGSERIAL PRIMARY KEY,
    source_empi_id BIGINT,
    target_empi_id BIGINT,
    merge_reason TEXT,
    operator_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 17. 体检检验结果表
CREATE TABLE IF NOT EXISTS health_exam_lab_result (
    id BIGSERIAL PRIMARY KEY,
    exam_id BIGINT NOT NULL,
    item_code VARCHAR(50),
    item_name VARCHAR(200),
    result_value VARCHAR(200),
    unit VARCHAR(20),
    reference_range VARCHAR(200),
    is_abnormal BOOLEAN,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 18. 体检检查结果表
CREATE TABLE IF NOT EXISTS health_exam_exam_result (
    id BIGSERIAL PRIMARY KEY,
    exam_id BIGINT NOT NULL,
    item_code VARCHAR(50),
    item_name VARCHAR(200),
    result_text TEXT,
    is_abnormal BOOLEAN,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 19. 健康结果表
CREATE TABLE IF NOT EXISTS health_results (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    result_type VARCHAR(50),
    result_data TEXT,
    test_date DATE,
    status VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 20. 门诊诊断表
CREATE TABLE IF NOT EXISTS outpatient_diagnoses (
    id BIGSERIAL PRIMARY KEY,
    visit_id BIGINT NOT NULL,
    diagnosis_type VARCHAR(20),
    diagnosis_code VARCHAR(50),
    diagnosis_name VARCHAR(200),
    is_main_diagnosis BOOLEAN,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 21. 标签规则条件表
CREATE TABLE IF NOT EXISTS tag_rule_conditions (
    id BIGSERIAL PRIMARY KEY,
    rule_id BIGINT NOT NULL,
    field_name VARCHAR(50),
    operator VARCHAR(20),
    condition_value TEXT,
    logic_operator VARCHAR(10),
    sort_order INTEGER,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 22. 标签规则表
CREATE TABLE IF NOT EXISTS tag_rules (
    id BIGSERIAL PRIMARY KEY,
    rule_name VARCHAR(100),
    rule_type VARCHAR(50),
    tag_id BIGINT,
    description TEXT,
    status VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 23. 术语表
CREATE TABLE IF NOT EXISTS terminologies (
    id BIGSERIAL PRIMARY KEY,
    terminology_code VARCHAR(50) UNIQUE,
    terminology_name VARCHAR(200),
    category_id BIGINT,
    description TEXT,
    status VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 24. 术语分类表
CREATE TABLE IF NOT EXISTS terminology_categories (
    id BIGSERIAL PRIMARY KEY,
    category_code VARCHAR(50) UNIQUE,
    category_name VARCHAR(100),
    parent_id BIGINT,
    description TEXT,
    status VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_ai_usage_log_user ON ai_usage_log(user_id);
CREATE INDEX IF NOT EXISTS idx_auto_create_logs_entity ON auto_create_logs(entity_type, entity_id);
CREATE INDEX IF NOT EXISTS idx_cdr_cost_summary_patient ON cdr_cost_summary(patient_id);
CREATE INDEX IF NOT EXISTS idx_cdr_inpatient_cost_patient ON cdr_inpatient_cost(patient_id);
CREATE INDEX IF NOT EXISTS idx_cdr_outpatient_cost_patient ON cdr_outpatient_cost(patient_id);
CREATE INDEX IF NOT EXISTS idx_cdr_medical_record_patient ON cdr_medical_record(patient_id);
CREATE INDEX IF NOT EXISTS idx_cdr_surgery_record_patient ON cdr_surgery_record(patient_id);
CREATE INDEX IF NOT EXISTS idx_departments_code ON departments(dept_code);
CREATE INDEX IF NOT EXISTS idx_empi_match_rules_type ON empi_match_rules(rule_type);
CREATE INDEX IF NOT EXISTS idx_empi_merge_log_source ON empi_merge_log(source_empi_id);
CREATE INDEX IF NOT EXISTS idx_health_exam_lab_result_exam ON health_exam_lab_result(exam_id);
CREATE INDEX IF NOT EXISTS idx_health_exam_exam_result_exam ON health_exam_exam_result(exam_id);
CREATE INDEX IF NOT EXISTS idx_health_results_patient ON health_results(patient_id);
CREATE INDEX IF NOT EXISTS idx_outpatient_diagnoses_visit ON outpatient_diagnoses(visit_id);
CREATE INDEX IF NOT EXISTS idx_tag_rule_conditions_rule ON tag_rule_conditions(rule_id);
CREATE INDEX IF NOT EXISTS idx_tag_rules_tag ON tag_rules(tag_id);
CREATE INDEX IF NOT EXISTS idx_terminologies_code ON terminologies(terminology_code);
CREATE INDEX IF NOT EXISTS idx_terminology_categories_code ON terminology_categories(category_code);

-- 验证所有表创建成功
SELECT 'All missing tables created successfully!' AS result;
