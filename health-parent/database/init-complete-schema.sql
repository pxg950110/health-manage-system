-- =============================================
-- 疾病健康管理系统 - 完整数据库初始化脚本
-- 版本: v2.4.0
-- 日期: 2026-02-15
-- =============================================

-- 清理已存在的表（开发环境使用）
DROP TABLE IF EXISTS ai_tag_task CASCADE;
DROP TABLE IF EXISTS ai_tag_model CASCADE;
DROP TABLE IF EXISTS tag_rule_exec_log CASCADE;
DROP TABLE IF EXISTS tag_snapshot CASCADE;
DROP TABLE IF EXISTS tag_history CASCADE;
DROP TABLE IF EXISTS patient_tag CASCADE;
DROP TABLE IF EXISTS tag_rule_action CASCADE;
DROP TABLE IF EXISTS tag_rule_condition CASCADE;
DROP TABLE IF EXISTS tag_rule CASCADE;
DROP TABLE IF EXISTS dict_tag_value CASCADE;
DROP TABLE IF EXISTS dict_tag CASCADE;
DROP TABLE IF EXISTS dict_tag_category CASCADE;
DROP TABLE IF EXISTS dict_drug CASCADE;
DROP TABLE IF EXISTS dict_lab_item CASCADE;
DROP TABLE IF EXISTS dict_exam_item CASCADE;
DROP TABLE IF EXISTS dict_operation_icd9 CASCADE;
DROP TABLE IF EXISTS dict_diagnosis_icd10 CASCADE;
DROP TABLE IF EXISTS dict_staff CASCADE;
DROP TABLE IF EXISTS dict_department CASCADE;
DROP TABLE IF EXISTS empi_merge_log CASCADE;
DROP TABLE IF EXISTS empi_cross_reference CASCADE;
DROP TABLE IF EXISTS empi_match_rules CASCADE;
DROP TABLE IF EXISTS empi_master CASCADE;
DROP TABLE IF EXISTS inpatient_lab_result_item CASCADE;
DROP TABLE IF EXISTS inpatient_lab_result CASCADE;
DROP TABLE IF EXISTS inpatient_exam_result CASCADE;
DROP TABLE IF EXISTS inpatient_surgery_record CASCADE;
DROP TABLE IF EXISTS inpatient_progress_note CASCADE;
DROP TABLE IF EXISTS inpatient_admission CASCADE;
DROP TABLE IF EXISTS outpatient_prescription_item CASCADE;
DROP TABLE IF EXISTS outpatient_prescription CASCADE;
DROP TABLE IF EXISTS outpatient_diagnosis CASCADE;
DROP TABLE IF EXISTS outpatient_visit CASCADE;
DROP TABLE IF EXISTS health_exam_lab_result CASCADE;
DROP TABLE IF EXISTS health_exam_exam_result CASCADE;
DROP TABLE IF EXISTS health_exam CASCADE;
DROP TABLE IF EXISTS follow_up_records CASCADE;
DROP TABLE IF EXISTS chronic_disease_records CASCADE;
DROP TABLE IF EXISTS ai_analyses CASCADE;
DROP TABLE IF EXISTS user_questionnaires CASCADE;
DROP TABLE IF EXISTS questionnaire_questions CASCADE;
DROP TABLE IF EXISTS questionnaire_templates CASCADE;
DROP TABLE IF EXISTS health_records CASCADE;
DROP TABLE IF EXISTS disease_types CASCADE;
DROP TABLE IF EXISTS terminology_categories CASCADE;
DROP TABLE IF EXISTS terminologies CASCADE;
DROP TABLE IF EXISTS tags CASCADE;
DROP TABLE IF EXISTS patients CASCADE;
DROP TABLE IF EXISTS departments CASCADE;
DROP TABLE IF EXISTS refresh_tokens CASCADE;
DROP TABLE IF EXISTS users CASCADE;

-- =============================================
-- 1. 用户与权限表
-- =============================================

CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    hashed_password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100),
    role VARCHAR(20) DEFAULT 'doctor',
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE refresh_tokens (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token VARCHAR(500) NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE departments (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    code VARCHAR(50) UNIQUE,
    description TEXT,
    parent_id BIGINT REFERENCES departments(id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =============================================
-- 2. 患者管理表
-- =============================================

CREATE TABLE patients (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id),
    patient_no VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    id_card VARCHAR(18),
    gender VARCHAR(10),
    birth_date DATE,
    phone VARCHAR(20),
    emergency_contact VARCHAR(100),
    emergency_phone VARCHAR(20),
    province VARCHAR(50),
    city VARCHAR(50),
    district VARCHAR(50),
    address TEXT,
    blood_type VARCHAR(10),
    allergies JSONB,
    medical_history JSONB,
    family_history JSONB,
    primary_doctor_id BIGINT,
    primary_nurse_id BIGINT,
    department_id BIGINT REFERENCES departments(id),
    status VARCHAR(20) DEFAULT 'active',
    risk_level VARCHAR(20) DEFAULT 'low',
    tags JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =============================================
-- 3. EMPI患者主索引表
-- =============================================

CREATE TABLE empi_master (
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

CREATE TABLE empi_cross_reference (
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

CREATE TABLE empi_merge_log (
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

CREATE TABLE empi_match_rules (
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

-- =============================================
-- 4. 慢病管理表
-- =============================================

CREATE TABLE chronic_disease_records (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL REFERENCES patients(id),
    disease_type_id BIGINT,
    disease_name VARCHAR(200) NOT NULL,
    diagnosis_date DATE,
    diagnosis_hospital VARCHAR(200),
    status VARCHAR(20) DEFAULT 'active',
    severity VARCHAR(20),
    treatment_plan TEXT,
    primary_doctor_id BIGINT REFERENCES users(id),
    primary_nurse_id BIGINT REFERENCES users(id),
    next_follow_up_date DATE,
    follow_up_frequency VARCHAR(50),
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =============================================
-- 5. 随访管理表
-- =============================================

CREATE TABLE follow_up_records (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL REFERENCES patients(id),
    chronic_disease_id BIGINT REFERENCES chronic_disease_records(id),
    follow_up_date DATE NOT NULL,
    follow_up_type VARCHAR(50),
    follow_up_method VARCHAR(50),
    status VARCHAR(20) DEFAULT 'pending',
    content TEXT,
    health_status VARCHAR(50),
    medication_compliance VARCHAR(50),
    lifestyle_advice TEXT,
    next_follow_up_date DATE,
    follow_up_by BIGINT REFERENCES users(id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =============================================
-- 6. 健康档案表
-- =============================================

CREATE TABLE disease_types (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(200) NOT NULL,
    category VARCHAR(100),
    description TEXT,
    symptoms TEXT,
    risk_factors TEXT,
    prevention TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE health_records (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL REFERENCES patients(id),
    record_type VARCHAR(50) NOT NULL,
    record_date DATE NOT NULL,
    title VARCHAR(200),
    content JSONB NOT NULL,
    source VARCHAR(50),
    verified BOOLEAN DEFAULT false,
    verified_by BIGINT REFERENCES users(id),
    verified_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =============================================
-- 7. 问卷管理表
-- =============================================

CREATE TABLE questionnaire_templates (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    category VARCHAR(100),
    version VARCHAR(20) DEFAULT '1.0',
    is_active BOOLEAN DEFAULT true,
    created_by BIGINT REFERENCES users(id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE questionnaire_questions (
    id BIGSERIAL PRIMARY KEY,
    template_id BIGINT NOT NULL REFERENCES questionnaire_templates(id) ON DELETE CASCADE,
    question_text TEXT NOT NULL,
    question_type VARCHAR(50) NOT NULL,
    options JSONB,
    required BOOLEAN DEFAULT true,
    order_num INTEGER,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE user_questionnaires (
    id BIGSERIAL PRIMARY KEY,
    template_id BIGINT NOT NULL REFERENCES questionnaire_templates(id),
    patient_id BIGINT NOT NULL REFERENCES patients(id),
    filled_by BIGINT REFERENCES users(id),
    answers JSONB NOT NULL,
    status VARCHAR(20) DEFAULT 'completed',
    ai_analysis TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =============================================
-- 8. AI分析表
-- =============================================

CREATE TABLE ai_analyses (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT REFERENCES patients(id),
    questionnaire_id BIGINT REFERENCES user_questionnaires(id),
    analysis_type VARCHAR(50) NOT NULL,
    input_data JSONB,
    result JSONB NOT NULL,
    recommendations TEXT,
    confidence_score DECIMAL(5,2),
    model_used VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =============================================
-- 9. 术语字典表
-- =============================================

CREATE TABLE terminology_categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    code VARCHAR(50) UNIQUE,
    description TEXT,
    parent_id BIGINT REFERENCES terminology_categories(id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE terminologies (
    id BIGSERIAL PRIMARY KEY,
    category_id BIGINT REFERENCES terminology_categories(id),
    term VARCHAR(200) NOT NULL,
    code VARCHAR(50),
    definition TEXT,
    synonyms JSONB,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE tags (
    id BIGSERIAL PRIMARY KEY,
    category_id BIGINT,
    code VARCHAR(100) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    color VARCHAR(20),
    icon VARCHAR(100),
    description TEXT,
    applicable_to JSONB,
    usage_count INTEGER DEFAULT 0,
    is_active BOOLEAN DEFAULT true,
    is_system BOOLEAN DEFAULT false,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =============================================
-- 10. 数据字典表
-- =============================================

CREATE TABLE dict_department (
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

CREATE TABLE dict_staff (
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

CREATE TABLE dict_diagnosis_icd10 (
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

CREATE TABLE dict_operation_icd9 (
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

CREATE TABLE dict_exam_item (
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

CREATE TABLE dict_lab_item (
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

CREATE TABLE dict_drug (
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

-- =============================================
-- 11. 标签管理表
-- =============================================

CREATE TABLE dict_tag_category (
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

CREATE TABLE dict_tag (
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

CREATE TABLE dict_tag_value (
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

CREATE TABLE tag_rule (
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

CREATE TABLE tag_rule_condition (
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

CREATE TABLE tag_rule_action (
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

CREATE TABLE patient_tag (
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

CREATE TABLE tag_history (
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

CREATE TABLE tag_snapshot (
    id BIGSERIAL PRIMARY KEY,
    snapshot_date DATE,
    empi_id BIGINT NOT NULL,
    tags_data JSONB,
    tag_count INTEGER,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE tag_rule_exec_log (
    id BIGSERIAL PRIMARY KEY,
    rule_id BIGINT NOT NULL,
    exec_type VARCHAR(20),
    target_count INTEGER,
    hit_count INTEGER,
    add_count INTEGER,
    update_count INTEGER,
    remove_count INTEGER,
    exec_time TIMESTAMP,
    duration_ms INTEGER,
    status VARCHAR(20),
    error_message TEXT
);

-- =============================================
-- 12. AI标签管理表
-- =============================================

CREATE TABLE ai_tag_model (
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

CREATE TABLE ai_tag_task (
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

-- =============================================
-- 13. 体检数据表
-- =============================================

CREATE TABLE health_exam (
    id BIGSERIAL PRIMARY KEY,
    empi_id BIGINT NOT NULL,
    exam_no VARCHAR(50) UNIQUE NOT NULL,
    exam_date DATE NOT NULL,
    exam_type VARCHAR(50),
    exam_org VARCHAR(200),
    exam_org_code VARCHAR(50),
    total_price DECIMAL(10,2),
    status VARCHAR(20) DEFAULT 'completed',
    conclusion TEXT,
    suggestion TEXT,
    examiner VARCHAR(100),
    examiner_id BIGINT,
    reviewer VARCHAR(100),
    reviewer_id BIGINT,
    review_time TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE health_exam_exam_result (
    id BIGSERIAL PRIMARY KEY,
    exam_id BIGINT NOT NULL REFERENCES health_exam(id) ON DELETE CASCADE,
    exam_item_code VARCHAR(50),
    exam_item_name VARCHAR(200) NOT NULL,
    exam_category VARCHAR(50),
    exam_part VARCHAR(100),
    result TEXT,
    result_unit VARCHAR(20),
    is_abnormal BOOLEAN DEFAULT false,
    abnormal_flag VARCHAR(20),
    ref_range VARCHAR(100),
    description TEXT,
    image_url VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE health_exam_lab_result (
    id BIGSERIAL PRIMARY KEY,
    exam_id BIGINT NOT NULL REFERENCES health_exam(id) ON DELETE CASCADE,
    lab_item_code VARCHAR(50),
    lab_item_name VARCHAR(200) NOT NULL,
    lab_category VARCHAR(50),
    result VARCHAR(100),
    result_unit VARCHAR(20),
    is_abnormal BOOLEAN DEFAULT false,
    abnormal_flag VARCHAR(20),
    ref_range_low DECIMAL(10,2),
    ref_range_high DECIMAL(10,2),
    panic_low DECIMAL(10,2),
    panic_high DECIMAL(10,2),
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =============================================
-- 14. 门诊数据表
-- =============================================

CREATE TABLE outpatient_visit (
    id BIGSERIAL PRIMARY KEY,
    empi_id BIGINT NOT NULL,
    visit_no VARCHAR(50) UNIQUE NOT NULL,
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
    status VARCHAR(20) DEFAULT 'completed',
    total_fee DECIMAL(10,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE outpatient_diagnosis (
    id BIGSERIAL PRIMARY KEY,
    visit_id BIGINT NOT NULL REFERENCES outpatient_visit(id) ON DELETE CASCADE,
    diagnosis_type VARCHAR(20),
    diagnosis_order INTEGER,
    icd_code VARCHAR(10),
    diagnosis_name VARCHAR(500),
    is_main BOOLEAN DEFAULT false,
    is_suspected BOOLEAN DEFAULT false,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE outpatient_prescription (
    id BIGSERIAL PRIMARY KEY,
    visit_id BIGINT NOT NULL REFERENCES outpatient_visit(id) ON DELETE CASCADE,
    prescription_no VARCHAR(50) UNIQUE,
    prescription_type VARCHAR(20),
    status VARCHAR(20) DEFAULT 'active',
    total_amount DECIMAL(10,2),
    doctor_id BIGINT,
    doctor_name VARCHAR(100),
    pharmacist_id BIGINT,
    pharmacist_name VARCHAR(100),
    dispense_time TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE outpatient_prescription_item (
    id BIGSERIAL PRIMARY KEY,
    prescription_id BIGINT NOT NULL REFERENCES outpatient_prescription(id) ON DELETE CASCADE,
    drug_code VARCHAR(50),
    drug_name VARCHAR(200) NOT NULL,
    specification VARCHAR(100),
    quantity DECIMAL(10,2),
    unit VARCHAR(20),
    dosage VARCHAR(100),
    frequency VARCHAR(50),
    route VARCHAR(50),
    days INTEGER,
    unit_price DECIMAL(10,2),
    total_price DECIMAL(10,2),
    instruction TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =============================================
-- 15. 住院数据表
-- =============================================

CREATE TABLE inpatient_admission (
    id BIGSERIAL PRIMARY KEY,
    empi_id BIGINT NOT NULL,
    admission_no VARCHAR(50) UNIQUE NOT NULL,
    admission_date TIMESTAMP NOT NULL,
    discharge_date TIMESTAMP,
    dept_id BIGINT,
    dept_name VARCHAR(100),
    ward VARCHAR(50),
    bed_no VARCHAR(20),
    attending_doctor_id BIGINT,
    attending_doctor_name VARCHAR(100),
    primary_nurse_id BIGINT,
    primary_nurse_name VARCHAR(100),
    admission_diagnosis TEXT,
    discharge_diagnosis TEXT,
    admission_type VARCHAR(20),
    discharge_type VARCHAR(20),
    status VARCHAR(20) DEFAULT 'admitted',
    total_days INTEGER,
    total_fee DECIMAL(12,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE inpatient_progress_note (
    id BIGSERIAL PRIMARY KEY,
    admission_id BIGINT NOT NULL REFERENCES inpatient_admission(id) ON DELETE CASCADE,
    note_date TIMESTAMP NOT NULL,
    note_type VARCHAR(50),
    title VARCHAR(200),
    content TEXT,
    author_id BIGINT,
    author_name VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE inpatient_surgery_record (
    id BIGSERIAL PRIMARY KEY,
    admission_id BIGINT NOT NULL REFERENCES inpatient_admission(id) ON DELETE CASCADE,
    surgery_date TIMESTAMP NOT NULL,
    surgery_name VARCHAR(500),
    op_code VARCHAR(10),
    surgery_type VARCHAR(50),
    anesthesia_type VARCHAR(50),
    surgeon_id BIGINT,
    surgeon_name VARCHAR(100),
    assistant_names VARCHAR(500),
    anesthesiologist_name VARCHAR(100),
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    duration_minutes INTEGER,
    pre_op_diagnosis TEXT,
    post_op_diagnosis TEXT,
    surgery_findings TEXT,
    surgery_procedure TEXT,
    complications TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE inpatient_exam_result (
    id BIGSERIAL PRIMARY KEY,
    admission_id BIGINT NOT NULL REFERENCES inpatient_admission(id) ON DELETE CASCADE,
    exam_date TIMESTAMP NOT NULL,
    exam_type VARCHAR(50),
    exam_item_code VARCHAR(50),
    exam_item_name VARCHAR(200),
    result TEXT,
    result_unit VARCHAR(20),
    is_abnormal BOOLEAN DEFAULT false,
    ref_range VARCHAR(100),
    description TEXT,
    report_url VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE inpatient_lab_result (
    id BIGSERIAL PRIMARY KEY,
    admission_id BIGINT NOT NULL REFERENCES inpatient_admission(id) ON DELETE CASCADE,
    lab_date TIMESTAMP NOT NULL,
    lab_type VARCHAR(50),
    specimen_type VARCHAR(50),
    specimen_no VARCHAR(50),
    status VARCHAR(20) DEFAULT 'completed',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE inpatient_lab_result_item (
    id BIGSERIAL PRIMARY KEY,
    lab_result_id BIGINT NOT NULL REFERENCES inpatient_lab_result(id) ON DELETE CASCADE,
    lab_item_code VARCHAR(50),
    lab_item_name VARCHAR(200) NOT NULL,
    result VARCHAR(100),
    result_unit VARCHAR(20),
    is_abnormal BOOLEAN DEFAULT false,
    abnormal_flag VARCHAR(20),
    ref_range_low DECIMAL(10,2),
    ref_range_high DECIMAL(10,2),
    panic_low DECIMAL(10,2),
    panic_high DECIMAL(10,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- =============================================
-- 创建索引
-- =============================================

CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_refresh_tokens_user ON refresh_tokens(user_id);
CREATE INDEX idx_patients_patient_no ON patients(patient_no);
CREATE INDEX idx_patients_name ON patients(name);
CREATE INDEX idx_patients_id_card ON patients(id_card);
CREATE INDEX idx_empi_master_empi_id ON empi_master(empi_id);
CREATE INDEX idx_empi_master_id_card_hash ON empi_master(id_card_hash);
CREATE INDEX idx_empi_master_phone_hash ON empi_master(phone_hash);
CREATE INDEX idx_empi_cross_ref_empi_id ON empi_cross_reference(empi_id);
CREATE INDEX idx_empi_cross_ref_source ON empi_cross_reference(source_system, source_patient_id);
CREATE INDEX idx_chronic_disease_patient ON chronic_disease_records(patient_id);
CREATE INDEX idx_follow_up_patient ON follow_up_records(patient_id);
CREATE INDEX idx_health_records_patient ON health_records(patient_id);
CREATE INDEX idx_questionnaire_templates_name ON questionnaire_templates(name);
CREATE INDEX idx_user_questionnaires_patient ON user_questionnaires(patient_id);
CREATE INDEX idx_ai_analyses_patient ON ai_analyses(patient_id);
CREATE INDEX idx_health_exam_empi ON health_exam(empi_id);
CREATE INDEX idx_health_exam_date ON health_exam(exam_date);
CREATE INDEX idx_outpatient_visit_empi ON outpatient_visit(empi_id);
CREATE INDEX idx_outpatient_visit_date ON outpatient_visit(visit_date);
CREATE INDEX idx_inpatient_admission_empi ON inpatient_admission(empi_id);
CREATE INDEX idx_inpatient_admission_date ON inpatient_admission(admission_date);
CREATE INDEX idx_dict_dept_parent ON dict_department(parent_id);
CREATE INDEX idx_dict_staff_dept ON dict_staff(department_id);
CREATE INDEX idx_dict_diagnosis_code ON dict_diagnosis_icd10(icd_code);
CREATE INDEX idx_dict_op_code ON dict_operation_icd9(op_code);
CREATE INDEX idx_dict_exam_category ON dict_exam_item(exam_category);
CREATE INDEX idx_dict_lab_category ON dict_lab_item(lab_category);
CREATE INDEX idx_dict_drug_category ON dict_drug(drug_category);
CREATE INDEX idx_patient_tag_empi ON patient_tag(empi_id);
CREATE INDEX idx_patient_tag_tag ON patient_tag(tag_id);

-- =============================================
-- 完成
-- =============================================
