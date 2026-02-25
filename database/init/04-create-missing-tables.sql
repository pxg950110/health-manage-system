-- ============================================================================
-- 缺失表创建脚本
-- 04-create-missing-tables.sql
-- ============================================================================
-- 根据实体类分析，创建所有缺失的数据库表
-- 使用PostgreSQL语法
-- ============================================================================

SET client_encoding = 'UTF8';

-- ============================================================================
-- 1. 认证相关表 (health-auth-service)
-- ============================================================================

-- 邮箱验证码表
CREATE TABLE IF NOT EXISTS sys_email_verification_code (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT,
    email VARCHAR(100),
    code VARCHAR(10),
    expires_at TIMESTAMP,
    is_used BOOLEAN DEFAULT FALSE,
    verification_type VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 刷新令牌表
CREATE TABLE IF NOT EXISTS refresh_tokens (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    token VARCHAR(500) NOT NULL,
    expires_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    is_revoked BOOLEAN
);

-- 系统用户表 (health-user-service)
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE,
    hashed_password VARCHAR(255) NOT NULL,
    avatar_url VARCHAR(500),
    is_active INTEGER DEFAULT 1,
    preferences TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- 2. 用户权限相关表 (health-user-service)
-- ============================================================================

-- 系统部门表
CREATE TABLE IF NOT EXISTS sys_department (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    code VARCHAR(50) UNIQUE NOT NULL,
    parent_id BIGINT,
    type VARCHAR(30),
    description VARCHAR(500),
    sort_order INTEGER DEFAULT 0,
    is_enabled INTEGER DEFAULT 1,
    is_system INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 系统角色表
CREATE TABLE IF NOT EXISTS sys_role (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    code VARCHAR(50) UNIQUE NOT NULL,
    description VARCHAR(200),
    is_enabled INTEGER DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 系统权限表
CREATE TABLE IF NOT EXISTS sys_permission (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    code VARCHAR(100) UNIQUE NOT NULL,
    resource_type VARCHAR(20) NOT NULL,
    resource_path VARCHAR(200),
    description TEXT,
    parent_id BIGINT,
    sort_order INTEGER,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 角色权限关联表
CREATE TABLE IF NOT EXISTS sys_role_permission (
    id BIGSERIAL PRIMARY KEY,
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- 系统员工表
CREATE TABLE IF NOT EXISTS sys_staff (
    id BIGSERIAL PRIMARY KEY,
    employee_no VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(50) NOT NULL,
    department_id BIGINT,
    position VARCHAR(50),
    title VARCHAR(50),
    phone VARCHAR(20),
    email VARCHAR(100),
    gender VARCHAR(1),
    is_active INTEGER DEFAULT 1,
    is_system INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 用户偏好设置表
CREATE TABLE IF NOT EXISTS user_preferences (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    preference_type VARCHAR(50) NOT NULL,
    preference_data TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 用户角色关联表
CREATE TABLE IF NOT EXISTS sys_user_role (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- ============================================================================
-- 3. 慢病管理相关表 (health-management-service)
-- ============================================================================

-- 部门表
CREATE TABLE IF NOT EXISTS departments (
    id BIGSERIAL PRIMARY KEY,
    dept_code VARCHAR(50) UNIQUE NOT NULL,
    dept_name VARCHAR(100) NOT NULL,
    parent_id BIGINT,
    sort_order INTEGER DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- EMPI匹配规则表
CREATE TABLE IF NOT EXISTS empi_match_rules (
    id BIGSERIAL PRIMARY KEY,
    rule_name VARCHAR(100) NOT NULL,
    rule_config TEXT,
    priority INTEGER DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- EMPI合并日志表
CREATE TABLE IF NOT EXISTS empi_merge_log (
    id BIGSERIAL PRIMARY KEY,
    master_empi_id BIGINT NOT NULL,
    merged_empi_id BIGINT NOT NULL,
    merge_type VARCHAR(20),
    merge_reason TEXT,
    merged_at TIMESTAMP,
    merged_by BIGINT,
    rollback_time TIMESTAMP,
    is_rolled_back BOOLEAN DEFAULT FALSE
);

-- 自动建档日志表
CREATE TABLE IF NOT EXISTS auto_create_logs (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    patient_name VARCHAR(100),
    patient_no VARCHAR(50),
    diagnosis_id BIGINT,
    diagnosis_code VARCHAR(20),
    diagnosis_name VARCHAR(500),
    chronic_record_id BIGINT,
    source VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    error_message TEXT,
    details TEXT,
    duration_ms BIGINT,
    operator_id BIGINT,
    operator_name VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 门诊就诊记录表
CREATE TABLE IF NOT EXISTS outpatient_visits (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    visit_no VARCHAR(50),
    visit_date DATE,
    dept_code VARCHAR(50),
    dept_name VARCHAR(100),
    doctor_id BIGINT,
    doctor_name VARCHAR(100),
    visit_type VARCHAR(20),
    chief_complaint TEXT,
    present_illness TEXT,
    past_history TEXT,
    physical_exam TEXT,
    diagnosis_text TEXT,
    treatment_plan TEXT,
    status VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 门诊诊断表
CREATE TABLE IF NOT EXISTS outpatient_diagnoses (
    id BIGSERIAL PRIMARY KEY,
    visit_id BIGINT NOT NULL,
    patient_id BIGINT NOT NULL,
    diagnosis_type VARCHAR(20),
    diagnosis_code VARCHAR(20),
    diagnosis_name VARCHAR(500),
    diagnosis_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 住院登记表
CREATE TABLE IF NOT EXISTS inpatient_admissions (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    admission_no VARCHAR(50),
    admission_date TIMESTAMP,
    discharge_date TIMESTAMP,
    dept_code VARCHAR(50),
    dept_name VARCHAR(100),
    ward_code VARCHAR(50),
    bed_no VARCHAR(20),
    attending_doctor_id BIGINT,
    attending_doctor_name VARCHAR(100),
    admission_diagnosis TEXT,
    discharge_diagnosis TEXT,
    status VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- 4. 字典数据相关表 (health-management-service)
-- ============================================================================

-- ICD-10诊断字典
CREATE TABLE IF NOT EXISTS dict_diagnosis_icd10 (
    id BIGSERIAL PRIMARY KEY,
    icd_code VARCHAR(20) NOT NULL,
    icd_name VARCHAR(500) NOT NULL,
    icd_name_en VARCHAR(500),
    chapter VARCHAR(10),
    category VARCHAR(50),
    subcategory VARCHAR(50),
    parent_code VARCHAR(20),
    sort_order INTEGER DEFAULT 0,
    status INTEGER NOT NULL DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 药品字典
CREATE TABLE IF NOT EXISTS dict_drug (
    id BIGSERIAL PRIMARY KEY,
    drug_code VARCHAR(50) UNIQUE NOT NULL,
    drug_name VARCHAR(200) NOT NULL,
    drug_spec VARCHAR(100),
    drug_form VARCHAR(50),
    drug_class VARCHAR(50),
    unit VARCHAR(20),
    manufacturer VARCHAR(200),
    trade_name VARCHAR(200),
    specification VARCHAR(100),
    drug_category VARCHAR(50),
    drug_type VARCHAR(50),
    drug_name_en VARCHAR(200),
    generic_name VARCHAR(200),
    atc_code VARCHAR(20),
    pharmacology TEXT,
    indication TEXT,
    contraindication TEXT,
    storage_condition TEXT,
    approval_no VARCHAR(50),
    is_otc BOOLEAN DEFAULT FALSE,
    is_prescription BOOLEAN DEFAULT TRUE,
    adverse_reaction TEXT,
    dosage_form VARCHAR(50),
    is_narcotic BOOLEAN DEFAULT FALSE,
    is_psychotropic BOOLEAN DEFAULT FALSE,
    is_antibiotic BOOLEAN DEFAULT FALSE,
    price DECIMAL(10,2),
    is_active BOOLEAN DEFAULT TRUE,
    sort_order INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 检查项目字典
CREATE TABLE IF NOT EXISTS dict_exam_items (
    id BIGSERIAL PRIMARY KEY,
    exam_code VARCHAR(50) UNIQUE NOT NULL,
    exam_name VARCHAR(200) NOT NULL,
    exam_name_en VARCHAR(200),
    exam_category VARCHAR(50),
    exam_subcategory VARCHAR(50),
    exam_part VARCHAR(100),
    exam_class VARCHAR(50),
    exam_type VARCHAR(50),
    exam_item_type VARCHAR(50),
    exam_method VARCHAR(50),
    body_part VARCHAR(100),
    specimen_type VARCHAR(50),
    price DECIMAL(10,2),
    report_template TEXT,
    required_preparation TEXT,
    contraindication TEXT,
    clinical_significance TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    sort_order INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 检验项目字典
CREATE TABLE IF NOT EXISTS dict_lab_items (
    id BIGSERIAL PRIMARY KEY,
    lab_code VARCHAR(50) UNIQUE NOT NULL,
    loinc_code VARCHAR(50),
    lab_name VARCHAR(200) NOT NULL,
    lab_name_en VARCHAR(200),
    lab_category VARCHAR(50),
    lab_subcategory VARCHAR(50),
    specimen_type VARCHAR(50),
    specimen_volume VARCHAR(50),
    container_type VARCHAR(50),
    storage_condition VARCHAR(100),
    test_method VARCHAR(100),
    unit VARCHAR(50),
    ref_range_male VARCHAR(100),
    ref_range_female VARCHAR(100),
    ref_range_child VARCHAR(100),
    panic_low VARCHAR(50),
    panic_high VARCHAR(50),
    price DECIMAL(10,2),
    tat INTEGER,
    clinical_significance TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    sort_order INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ICD-9手术字典
CREATE TABLE IF NOT EXISTS dict_operation_icd9 (
    id BIGSERIAL PRIMARY KEY,
    op_code VARCHAR(20) NOT NULL,
    op_name VARCHAR(500) NOT NULL,
    op_name_en VARCHAR(500),
    chapter VARCHAR(10),
    category VARCHAR(50),
    parent_code VARCHAR(20),
    sort_order INTEGER DEFAULT 0,
    status INTEGER NOT NULL DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 标签值字典
CREATE TABLE IF NOT EXISTS dict_tag_value (
    id BIGSERIAL PRIMARY KEY,
    tag_id BIGINT NOT NULL,
    value VARCHAR(200) NOT NULL,
    display_value VARCHAR(200),
    sort_order INTEGER DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 术语分类表
CREATE TABLE IF NOT EXISTS terminology_categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    english_name VARCHAR(100),
    code VARCHAR(100),
    parent_id BIGINT,
    description TEXT,
    sort_order INTEGER DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 术语表
CREATE TABLE IF NOT EXISTS terminologies (
    id BIGSERIAL PRIMARY KEY,
    category_id BIGINT,
    code VARCHAR(50),
    name VARCHAR(200) NOT NULL,
    english_name VARCHAR(200),
    abbreviation VARCHAR(50),
    definition TEXT,
    description TEXT,
    icd_code VARCHAR(20),
    snomed_ct_id VARCHAR(50),
    loinc_code VARCHAR(50),
    synonyms JSONB,
    related_terms JSONB,
    attributes JSONB,
    is_standard BOOLEAN DEFAULT FALSE,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- 5. 标签规则相关表 (health-management-service)
-- ============================================================================

-- 标签规则表
CREATE TABLE IF NOT EXISTS tag_rules (
    id BIGSERIAL PRIMARY KEY,
    rule_code VARCHAR(50),
    rule_name VARCHAR(100) NOT NULL,
    tag_id BIGINT NOT NULL,
    description TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 标签规则条件表
CREATE TABLE IF NOT EXISTS tag_rule_conditions (
    id BIGSERIAL PRIMARY KEY,
    rule_id BIGINT NOT NULL,
    field_name VARCHAR(100) NOT NULL,
    operator VARCHAR(20),
    value VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- 6. 体检数据相关表 (health-management-service)
-- ============================================================================

-- 体检检查结果表
CREATE TABLE IF NOT EXISTS health_exam_exam_results (
    id BIGSERIAL PRIMARY KEY,
    exam_id BIGINT NOT NULL,
    exam_item_code VARCHAR(50),
    exam_item_name VARCHAR(200),
    result TEXT,
    is_abnormal BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 体检检验结果表
CREATE TABLE IF NOT EXISTS health_exam_lab_results (
    id BIGSERIAL PRIMARY KEY,
    exam_id BIGINT NOT NULL,
    lab_item_code VARCHAR(50),
    lab_item_name VARCHAR(200),
    value VARCHAR(50),
    unit VARCHAR(50),
    reference_range VARCHAR(100),
    is_abnormal BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 健康结果表
CREATE TABLE IF NOT EXISTS health_results (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    exam_id BIGINT,
    result_type VARCHAR(50),
    result_date DATE,
    result TEXT,
    is_abnormal BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- 7. 健康数据相关表 (health-data-service)
-- ============================================================================

-- 健康预警规则表
CREATE TABLE IF NOT EXISTS health_alert_rules (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT,
    data_type VARCHAR(50),
    metric_name VARCHAR(50),
    rule_type VARCHAR(50),
    min_value VARCHAR(50),
    max_value VARCHAR(50),
    change_rate_threshold VARCHAR(50),
    is_enabled BOOLEAN,
    severity VARCHAR(50),
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 健康预警偏好表
CREATE TABLE IF NOT EXISTS health_alert_preferences (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT,
    email_enabled BOOLEAN,
    sms_enabled BOOLEAN,
    push_enabled BOOLEAN,
    frequency VARCHAR(50),
    quiet_hours_start VARCHAR(10),
    quiet_hours_end VARCHAR(10),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 健康异常预警表
CREATE TABLE IF NOT EXISTS health_anomaly_alerts (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT,
    data_type VARCHAR(50),
    metric_name VARCHAR(50),
    detected_value VARCHAR(50),
    normal_min VARCHAR(50),
    normal_max VARCHAR(50),
    alert_type VARCHAR(50),
    severity VARCHAR(50),
    message TEXT,
    is_read BOOLEAN,
    is_resolved BOOLEAN,
    resolved_at TIMESTAMP,
    health_record_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 检验预警规则表
CREATE TABLE IF NOT EXISTS lab_alert_rule (
    id BIGSERIAL PRIMARY KEY,
    rule_name VARCHAR(100) NOT NULL,
    item_code VARCHAR(50) NOT NULL,
    item_name VARCHAR(200),
    rule_type VARCHAR(20) NOT NULL,
    severity VARCHAR(20) NOT NULL,
    max_threshold DECIMAL(19,4),
    min_threshold DECIMAL(19,4),
    delta_threshold DECIMAL(19,4),
    consecutive_count INTEGER,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    gender_limit VARCHAR(10) DEFAULT 'ALL',
    age_min INTEGER,
    age_max INTEGER,
    message_template TEXT,
    recommendation TEXT,
    enable_notification BOOLEAN DEFAULT FALSE,
    notification_type VARCHAR(20) DEFAULT 'ALL',
    priority INTEGER DEFAULT 0,
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 患者档案表
CREATE TABLE IF NOT EXISTS patient_profiles (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT,
    blood_type VARCHAR(10),
    allergies TEXT,
    chronic_diseases TEXT,
    current_medications TEXT,
    past_surgeries TEXT,
    family_medical_history TEXT,
    emergency_contact VARCHAR(100),
    primary_physician VARCHAR(100),
    insurance_info TEXT,
    lifestyle_factors TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 健康记录表
CREATE TABLE IF NOT EXISTS health_records (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT,
    data_type VARCHAR(50),
    data TEXT,
    source VARCHAR(50),
    ai_analyzed INTEGER,
    recorded_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 检验项目表
CREATE TABLE IF NOT EXISTS lab_tests (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(200),
    name_en VARCHAR(200),
    code VARCHAR(50),
    category VARCHAR(50),
    subcategory VARCHAR(50),
    description TEXT,
    sample_type VARCHAR(50),
    preparation_instructions TEXT,
    normal_ranges TEXT,
    unit VARCHAR(50),
    turnaround_time VARCHAR(50),
    cost_range VARCHAR(50),
    related_diseases TEXT,
    related_symptoms TEXT,
    is_active BOOLEAN,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 药品表
CREATE TABLE IF NOT EXISTS medications (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(200),
    generic_name VARCHAR(200),
    brand_names TEXT,
    category VARCHAR(50),
    dosage_form VARCHAR(50),
    strength VARCHAR(50),
    description TEXT,
    indications TEXT,
    contraindications TEXT,
    side_effects TEXT,
    drug_interactions TEXT,
    precautions TEXT,
    storage_requirements TEXT,
    related_diseases TEXT,
    is_prescription BOOLEAN,
    is_active BOOLEAN,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 症状表
CREATE TABLE IF NOT EXISTS symptoms (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(200),
    name_en VARCHAR(200),
    category VARCHAR(50),
    body_part VARCHAR(100),
    description TEXT,
    severity_levels TEXT,
    related_diseases TEXT,
    common_causes TEXT,
    when_to_see_doctor TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 门诊就诊表 (health-data-service)
CREATE TABLE IF NOT EXISTS outpatient_visit (
    id BIGSERIAL PRIMARY KEY,
    empi_id BIGINT NOT NULL,
    visit_no VARCHAR(50) UNIQUE,
    visit_date DATE NOT NULL,
    visit_type VARCHAR(20),
    dept_id BIGINT,
    dept_name VARCHAR(100),
    doctor_id BIGINT,
    doctor_name VARCHAR(100),
    chief_complaint TEXT,
    present_illness TEXT,
    past_history TEXT,
    physical_exam TEXT,
    diagnosis_text TEXT,
    treatment_plan TEXT,
    status VARCHAR(20),
    total_fee DECIMAL(10,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 门诊处方表
CREATE TABLE IF NOT EXISTS outpatient_prescription (
    id BIGSERIAL PRIMARY KEY,
    visit_id BIGINT NOT NULL,
    prescription_no VARCHAR(50) UNIQUE,
    prescription_type VARCHAR(20),
    status VARCHAR(20),
    total_amount DECIMAL(10,2),
    doctor_id BIGINT,
    doctor_name VARCHAR(100),
    pharmacist_id BIGINT,
    pharmacist_name VARCHAR(100),
    dispense_time TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 门诊诊断表 (health-data-service)
CREATE TABLE IF NOT EXISTS outpatient_diagnosis (
    id BIGSERIAL PRIMARY KEY,
    visit_id BIGINT NOT NULL,
    diagnosis_type VARCHAR(20),
    diagnosis_order INTEGER,
    icd_code VARCHAR(10),
    diagnosis_name VARCHAR(500),
    is_main BOOLEAN DEFAULT FALSE,
    is_suspected BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- 8. 疾病数据相关表 (health-data-service)
-- ============================================================================

-- 患者疾病表
CREATE TABLE IF NOT EXISTS patient_diseases (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT,
    disease_id BIGINT,
    diagnosis_date DATE,
    diagnosis_status VARCHAR(50),
    severity VARCHAR(50),
    stage VARCHAR(50),
    is_active BOOLEAN,
    notes TEXT,
    diagnosed_by VARCHAR(100),
    first_diagnosed_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 疾病用药表
CREATE TABLE IF NOT EXISTS disease_medications (
    id BIGSERIAL PRIMARY KEY,
    disease_id BIGINT,
    medication_id BIGINT,
    usage_type VARCHAR(50),
    dosage_guidance TEXT,
    duration_guidance TEXT,
    notes TEXT,
    is_standard_protocol BOOLEAN,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 疾病检验表
CREATE TABLE IF NOT EXISTS disease_lab_tests (
    id BIGSERIAL PRIMARY KEY,
    disease_id BIGINT,
    lab_test_id BIGINT,
    test_purpose VARCHAR(200),
    importance INTEGER,
    frequency_recommendation VARCHAR(100),
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 疾病并发症表
CREATE TABLE IF NOT EXISTS disease_complications (
    id BIGSERIAL PRIMARY KEY,
    disease_id BIGINT,
    complication_name VARCHAR(200),
    description TEXT,
    probability VARCHAR(50),
    risk_factors TEXT,
    prevention_methods TEXT,
    early_symptoms TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- 9. 健康指标相关表
-- ============================================================================

-- 健康指标标准表
CREATE TABLE IF NOT EXISTS health_indicator_standards (
    id BIGSERIAL PRIMARY KEY,
    indicator_name VARCHAR(100),
    indicator_code VARCHAR(50),
    category VARCHAR(50),
    unit VARCHAR(50),
    description TEXT,
    normal_ranges TEXT,
    warning_thresholds TEXT,
    danger_thresholds TEXT,
    influencing_factors TEXT,
    measurement_method TEXT,
    frequency_recommendation TEXT,
    related_diseases TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- 10. 咨询相关表
-- ============================================================================

-- 健康咨询对话表
CREATE TABLE IF NOT EXISTS health_consultation_conversations (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT,
    session_id VARCHAR(100),
    title VARCHAR(200),
    status VARCHAR(50),
    main_topic VARCHAR(200),
    health_record_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    closed_at TIMESTAMP
);

-- 健康咨询消息表
CREATE TABLE IF NOT EXISTS health_consultation_messages (
    id BIGSERIAL PRIMARY KEY,
    conversation_id BIGINT,
    sender VARCHAR(50),
    content TEXT,
    message_type VARCHAR(50),
    context_data TEXT,
    ai_model VARCHAR(100),
    tokens_used INTEGER,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    has_feedback BOOLEAN,
    feedback_rating INTEGER,
    feedback_comment TEXT
);

-- ============================================================================
-- 11. CDR相关表 (health-data-service)
-- ============================================================================

-- CDR手术记录表
CREATE TABLE IF NOT EXISTS cdr_surgery_record (
    id BIGSERIAL PRIMARY KEY,
    surgery_id VARCHAR(50) UNIQUE NOT NULL,
    patient_id VARCHAR(50) NOT NULL,
    admission_id VARCHAR(50),
    surgery_no VARCHAR(50),
    surgery_date DATE,
    surgery_code VARCHAR(20),
    surgery_name VARCHAR(500),
    surgeon_code VARCHAR(20),
    surgeon_name VARCHAR(100),
    anesthesia_type VARCHAR(50),
    surgery_level VARCHAR(10),
    status VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- CDR生命体征表
CREATE TABLE IF NOT EXISTS cdr_vital_sign (
    id BIGSERIAL PRIMARY KEY,
    vital_id VARCHAR(50) UNIQUE NOT NULL,
    patient_id VARCHAR(50) NOT NULL,
    visit_id VARCHAR(50),
    measure_date DATE,
    measure_type VARCHAR(20),
    systolic_bp DECIMAL(5,1),
    diastolic_bp DECIMAL(5,1),
    heart_rate INTEGER,
    temperature DECIMAL(4,1),
    weight DECIMAL(5,1),
    height DECIMAL(5,1),
    bmi DECIMAL(5,1),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- 12. 问卷相关表 (health-questionnaire-service)
-- ============================================================================

-- 问卷问题表
CREATE TABLE IF NOT EXISTS questionnaire_questions (
    id BIGSERIAL PRIMARY KEY,
    template_id BIGINT NOT NULL,
    question_text TEXT NOT NULL,
    question_type VARCHAR(50) NOT NULL,
    options JSONB,
    required BOOLEAN NOT NULL DEFAULT TRUE,
    order_num INTEGER,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- 创建索引
-- ============================================================================

-- 认证相关索引
CREATE INDEX IF NOT EXISTS idx_email_code_user ON sys_email_verification_code(user_id);
CREATE INDEX IF NOT EXISTS idx_email_code_expires ON sys_email_verification_code(expires_at);
CREATE INDEX IF NOT EXISTS idx_refresh_token_user ON refresh_tokens(user_id);
CREATE INDEX IF NOT EXISTS idx_refresh_token_token ON refresh_tokens(token);

-- 用户权限相关索引
CREATE INDEX IF NOT EXISTS idx_user_dept ON sys_user(department_id);
CREATE INDEX IF NOT EXISTS idx_dept_parent ON sys_department(parent_id);
CREATE INDEX IF NOT EXISTS idx_role_perm_role ON sys_role_permission(role_id);
CREATE INDEX IF NOT EXISTS idx_role_perm_perm ON sys_role_permission(permission_id);
CREATE INDEX IF NOT EXISTS idx_user_role_user ON sys_user_role(user_id);
CREATE INDEX IF NOT EXISTS idx_user_role_role ON sys_user_role(role_id);
CREATE INDEX IF NOT EXISTS idx_user_pref_user ON user_preferences(user_id);

-- 慢病管理相关索引
CREATE INDEX IF NOT EXISTS idx_auto_log_patient ON auto_create_logs(patient_id);
CREATE INDEX IF NOT EXISTS idx_auto_log_diagnosis ON auto_create_logs(diagnosis_id);
CREATE INDEX IF NOT EXISTS idx_auto_log_status ON auto_create_logs(status);
CREATE INDEX IF NOT EXISTS idx_outpatient_visit_patient ON outpatient_visits(patient_id);
CREATE INDEX IF NOT EXISTS idx_outpatient_diagnosis_visit ON outpatient_diagnoses(visit_id);
CREATE INDEX IF NOT EXISTS idx_inpatient_patient ON inpatient_admissions(patient_id);

-- 字典相关索引
CREATE INDEX IF NOT EXISTS idx_diagnosis_icd ON dict_diagnosis_icd10(icd_code);
CREATE INDEX IF NOT EXISTS idx_drug_code ON dict_drug(drug_code);
CREATE INDEX IF NOT EXISTS idx_exam_code ON dict_exam_items(exam_code);
CREATE INDEX IF NOT EXISTS idx_lab_code ON dict_lab_items(lab_code);
CREATE INDEX IF NOT EXISTS idx_operation_code ON dict_operation_icd9(op_code);
CREATE INDEX IF NOT EXISTS idx_tag_value_tag ON dict_tag_value(tag_id);
CREATE INDEX IF NOT EXISTS idx_terminology_cat ON terminologies(category_id);

-- 标签规则索引
CREATE INDEX IF NOT EXISTS idx_tag_rule_tag ON tag_rules(tag_id);
CREATE INDEX IF NOT EXISTS idx_tag_rule_cond_rule ON tag_rule_conditions(rule_id);

-- 健康数据索引
CREATE INDEX IF NOT EXISTS idx_alert_rule_user ON health_alert_rules(user_id);
CREATE INDEX IF NOT EXISTS idx_alert_pref_user ON health_alert_preferences(user_id);
CREATE INDEX IF NOT EXISTS idx_anomaly_alert_user ON health_anomaly_alerts(user_id);
CREATE INDEX IF NOT EXISTS idx_lab_alert_item ON lab_alert_rule(item_code);
CREATE INDEX IF NOT EXISTS idx_health_profile_user ON patient_profiles(user_id);
CREATE INDEX IF NOT EXISTS idx_health_record_user ON health_records(user_id);
CREATE INDEX IF NOT EXISTS idx_consult_conv_user ON health_consultation_conversations(user_id);
CREATE INDEX IF NOT EXISTS idx_consult_msg_conv ON health_consultation_messages(conversation_id);

-- 疾病数据索引
CREATE INDEX IF NOT EXISTS idx_patient_disease_user ON patient_diseases(user_id);
CREATE INDEX IF NOT EXISTS idx_disease_med_disease ON disease_medications(disease_id);
CREATE INDEX IF NOT EXISTS idx_disease_lab_disease ON disease_lab_tests(disease_id);
CREATE INDEX IF NOT EXISTS idx_disease_comp_disease ON disease_complications(disease_id);

-- CDR相关索引
CREATE INDEX IF NOT EXISTS idx_cdr_surgery_patient ON cdr_surgery_record(patient_id);
CREATE INDEX IF NOT EXISTS idx_cdr_vital_patient ON cdr_vital_sign(patient_id);
CREATE INDEX IF NOT EXISTS idx_cdr_vital_visit ON cdr_vital_sign(visit_id);

-- 问卷索引
CREATE INDEX IF NOT EXISTS idx_question_temp ON questionnaire_questions(template_id);

-- ============================================================================
-- 输出结果
-- ============================================================================

\echo '================================================'
\echo '缺失表创建完成'
\echo '================================================'
