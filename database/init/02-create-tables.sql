-- ============================================================================
-- 表结构创建脚本
-- 02-create-tables.sql
-- ============================================================================
-- 注意：Spring Boot JPA 配置了 ddl-auto: update，表会自动创建
-- 此脚本作为备份，用于手动创建表或数据迁移
-- ============================================================================

-- 设置客户端编码
SET client_encoding = 'UTF8';

-- ============================================================================
-- 1. 患者管理相关表
-- ============================================================================

-- 患者主表
CREATE TABLE IF NOT EXISTS patients (
    id BIGSERIAL PRIMARY KEY,
    patient_no VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    gender VARCHAR(10),
    birth_date DATE,
    id_card VARCHAR(18) UNIQUE,
    phone VARCHAR(20),
    address TEXT,
    empi_id VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- EMPI 主索引
CREATE TABLE IF NOT EXISTS empi_master (
    id BIGSERIAL PRIMARY KEY,
    empi_id VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    gender VARCHAR(10),
    birth_date DATE,
    id_card VARCHAR(18),
    phone VARCHAR(20),
    source_system VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- EMPI 交叉引用
CREATE TABLE IF NOT EXISTS empi_cross_reference (
    id BIGSERIAL PRIMARY KEY,
    empi_id VARCHAR(50) NOT NULL,
    source_system VARCHAR(50) NOT NULL,
    source_patient_id VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(empi_id, source_system, source_patient_id)
);

-- ============================================================================
-- 2. 慢病管理相关表
-- ============================================================================

-- 疾病类型
CREATE TABLE IF NOT EXISTS disease_types (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(50),
    icd_code VARCHAR(20),
    description TEXT,
    follow_up_template TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 慢病档案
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
    icd_code VARCHAR(20),
    severity VARCHAR(20),
    stage VARCHAR(50),
    management_plan TEXT,
    follow_up_frequency INTEGER DEFAULT 30,
    next_follow_up DATE,
    status VARCHAR(20) DEFAULT 'active',
    last_follow_up_date DATE,
    follow_up_count INTEGER DEFAULT 0,
    risk_score INTEGER,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id) REFERENCES patients(id)
);

-- ============================================================================
-- 3. 随访管理相关表
-- ============================================================================

-- 随访记录
CREATE TABLE IF NOT EXISTS follow_up_records (
    id BIGSERIAL PRIMARY KEY,
    chronic_record_id BIGINT,
    patient_id BIGINT NOT NULL,
    follow_up_type VARCHAR(20),
    follow_up_date DATE NOT NULL,
    symptoms TEXT,
    vital_signs JSONB,
    medication_compliance VARCHAR(20),
    lifestyle JSONB,
    condition_assessment VARCHAR(20),
    intervention TEXT,
    next_plan TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id) REFERENCES patients(id)
);

-- ============================================================================
-- 4. 问卷管理相关表
-- ============================================================================

-- 问卷模板
CREATE TABLE IF NOT EXISTS questionnaire_templates (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    category VARCHAR(50),
    questions JSONB NOT NULL,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 用户问卷答案
CREATE TABLE IF NOT EXISTS user_questionnaires (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    template_id BIGINT,
    answers JSONB NOT NULL,
    score INTEGER,
    status VARCHAR(20) DEFAULT 'completed',
    submitted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id) REFERENCES patients(id)
);

-- ============================================================================
-- 5. 体检数据相关表
-- ============================================================================

-- 体检记录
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
    FOREIGN KEY (patient_id) REFERENCES patients(id)
);

-- ============================================================================
-- 6. 字典管理相关表
-- ============================================================================

-- 科室字典
CREATE TABLE IF NOT EXISTS dict_department (
    id BIGSERIAL PRIMARY KEY,
    dept_code VARCHAR(20) UNIQUE NOT NULL,
    dept_name VARCHAR(100) NOT NULL,
    dept_alias VARCHAR(50),
    dept_type VARCHAR(20),
    sort_order INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 员工字典
CREATE TABLE IF NOT EXISTS dict_staff (
    id BIGSERIAL PRIMARY KEY,
    staff_code VARCHAR(20) UNIQUE NOT NULL,
    staff_name VARCHAR(50) NOT NULL,
    gender VARCHAR(10),
    dept_code VARCHAR(20),
    title VARCHAR(50),
    phone VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 标签分类
CREATE TABLE IF NOT EXISTS dict_tag_category (
    id BIGSERIAL PRIMARY KEY,
    category_code VARCHAR(20) UNIQUE NOT NULL,
    category_name VARCHAR(50) NOT NULL,
    description TEXT,
    sort_order INTEGER DEFAULT 0
);

-- 标签
CREATE TABLE IF NOT EXISTS dict_tag (
    id BIGSERIAL PRIMARY KEY,
    tag_code VARCHAR(20) UNIQUE NOT NULL,
    tag_name VARCHAR(50) NOT NULL,
    category_id BIGINT,
    color VARCHAR(20),
    icon VARCHAR(50),
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES dict_tag_category(id)
);

-- 患者标签关联
CREATE TABLE IF NOT EXISTS patient_tags (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    tag_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (patient_id) REFERENCES patients(id),
    FOREIGN KEY (tag_id) REFERENCES dict_tag(id),
    UNIQUE(patient_id, tag_id)
);

-- ============================================================================
-- 7. 用户权限相关表
-- ============================================================================

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100),
    hashed_password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100),
    role VARCHAR(20) DEFAULT 'user',
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- 8. AI 分析相关表
-- ============================================================================

-- AI 分析记录
CREATE TABLE IF NOT EXISTS ai_analyses (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT,
    analysis_type VARCHAR(50),
    input_data JSONB,
    result JSONB,
    suggestions TEXT[],
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- AI 标签模型
CREATE TABLE IF NOT EXISTS ai_tag_model (
    id BIGSERIAL PRIMARY KEY,
    model_name VARCHAR(100) NOT NULL,
    model_type VARCHAR(50),
    accuracy DECIMAL(5,4),
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- AI 标签任务
CREATE TABLE IF NOT EXISTS ai_tag_task (
    id BIGSERIAL PRIMARY KEY,
    model_id BIGINT,
    patient_id BIGINT,
    status VARCHAR(20) DEFAULT 'pending',
    result JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP,
    FOREIGN KEY (model_id) REFERENCES ai_tag_model(id)
);

-- ============================================================================
-- 9. CDR 数据仓库相关表
-- ============================================================================

-- CDR 患者主索引
CREATE TABLE IF NOT EXISTS cdr_patient_master (
    id BIGSERIAL PRIMARY KEY,
    empi VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(100),
    gender VARCHAR(10),
    birth_date DATE,
    id_card VARCHAR(18),
    phone VARCHAR(20),
    address TEXT,
    source_system VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- CDR 诊断记录
CREATE TABLE IF NOT EXISTS cdr_diagnosis (
    id BIGSERIAL PRIMARY KEY,
    empi VARCHAR(50) NOT NULL,
    visit_id VARCHAR(50),
    visit_type VARCHAR(20),
    visit_date DATE,
    dept_code VARCHAR(20),
    dept_name VARCHAR(100),
    doctor_id VARCHAR(50),
    doctor_name VARCHAR(50),
    diagnosis_type VARCHAR(20),
    diagnosis_code VARCHAR(20),
    diagnosis_name VARCHAR(200),
    diagnosis_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- CDR 检验申请
CREATE TABLE IF NOT EXISTS cdr_lab_order (
    id BIGSERIAL PRIMARY KEY,
    empi VARCHAR(50) NOT NULL,
    order_id VARCHAR(50) UNIQUE,
    order_no VARCHAR(50),
    order_date TIMESTAMP,
    exam_type VARCHAR(50),
    specimen_type VARCHAR(50),
    dept_code VARCHAR(20),
    doctor_name VARCHAR(50),
    status VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- CDR 检验报告
CREATE TABLE IF NOT EXISTS cdr_lab_report (
    id BIGSERIAL PRIMARY KEY,
    empi VARCHAR(50) NOT NULL,
    order_id VARCHAR(50),
    order_no VARCHAR(50),
    order_date TIMESTAMP,
    exam_type VARCHAR(50),
    specimen_type VARCHAR(50),
    report_id VARCHAR(50) UNIQUE,
    report_no VARCHAR(50),
    report_date TIMESTAMP,
    report_status VARCHAR(20),
    reporter_id VARCHAR(50),
    reporter_name VARCHAR(50),
    reviewer_id VARCHAR(50),
    reviewer_name VARCHAR(50),
    review_time TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- CDR 检验结果
CREATE TABLE IF NOT EXISTS cdr_lab_result (
    id BIGSERIAL PRIMARY KEY,
    report_id BIGINT NOT NULL,
    item_code VARCHAR(20),
    item_name VARCHAR(100),
    result_value VARCHAR(100),
    result_unit VARCHAR(20),
    reference_range VARCHAR(50),
    abnormal_flag VARCHAR(5),
    result_indicator VARCHAR(5),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (report_id) REFERENCES cdr_lab_report(id)
);

-- CDR 处方
CREATE TABLE IF NOT EXISTS cdr_prescription (
    id BIGSERIAL PRIMARY KEY,
    empi VARCHAR(50) NOT NULL,
    prescription_id VARCHAR(50) UNIQUE,
    prescription_no VARCHAR(50),
    prescription_date TIMESTAMP,
    dept_code VARCHAR(20),
    dept_name VARCHAR(100),
    doctor_id VARCHAR(50),
    doctor_name VARCHAR(50),
    total_amount DECIMAL(10,2),
    status VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- CDR 处方明细
CREATE TABLE IF NOT EXISTS cdr_prescription_item (
    id BIGSERIAL PRIMARY KEY,
    prescription_id BIGINT NOT NULL,
    drug_code VARCHAR(20),
    drug_name VARCHAR(100),
    specification VARCHAR(50),
    dosage DECIMAL(10,2),
    unit VARCHAR(10),
    frequency VARCHAR(20),
    usage_method VARCHAR(20),
    days INTEGER,
    quantity DECIMAL(10,2),
    price DECIMAL(10,2),
    amount DECIMAL(10,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (prescription_id) REFERENCES cdr_prescription(id)
);

-- CDR 检查申请
CREATE TABLE IF NOT EXISTS cdr_exam_order (
    id BIGSERIAL PRIMARY KEY,
    empi VARCHAR(50) NOT NULL,
    order_id VARCHAR(50) UNIQUE,
    order_no VARCHAR(50),
    order_date TIMESTAMP,
    exam_type VARCHAR(50),
    exam_part VARCHAR(50),
    dept_code VARCHAR(20),
    doctor_name VARCHAR(50),
    status VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- CDR 检查报告
CREATE TABLE IF NOT EXISTS cdr_exam_report (
    id BIGSERIAL PRIMARY KEY,
    empi VARCHAR(50) NOT NULL,
    order_id VARCHAR(50),
    order_no VARCHAR(50),
    exam_date TIMESTAMP,
    exam_type VARCHAR(50),
    exam_part VARCHAR(50),
    report_id VARCHAR(50) UNIQUE,
    report_no VARCHAR(50),
    report_date TIMESTAMP,
    report_status VARCHAR(20),
    report_text TEXT,
    conclusion TEXT,
    reporter_id VARCHAR(50),
    reporter_name VARCHAR(50),
    reviewer_id VARCHAR(50),
    reviewer_name VARCHAR(50),
    image_urls TEXT[],
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- CDR 住院记录
CREATE TABLE IF NOT EXISTS cdr_inpatient_visit (
    id BIGSERIAL PRIMARY KEY,
    empi VARCHAR(50) NOT NULL,
    visit_id VARCHAR(50) UNIQUE,
    admission_date TIMESTAMP,
    discharge_date TIMESTAMP,
    dept_code VARCHAR(20),
    dept_name VARCHAR(100),
    ward_name VARCHAR(50),
    bed_no VARCHAR(20),
    admission_diagnosis TEXT,
    discharge_diagnosis TEXT,
    discharge_type VARCHAR(20),
    total_cost DECIMAL(12,2),
    attending_doctor VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- CDR 门诊记录
CREATE TABLE IF NOT EXISTS cdr_outpatient_visit (
    id BIGSERIAL PRIMARY KEY,
    empi VARCHAR(50) NOT NULL,
    visit_id VARCHAR(50) UNIQUE,
    visit_date TIMESTAMP,
    dept_code VARCHAR(20),
    dept_name VARCHAR(100),
    doctor_name VARCHAR(50),
    chief_complaint TEXT,
    diagnosis TEXT,
    treatment_plan TEXT,
    total_cost DECIMAL(10,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- CDR 健康档案关联
CREATE TABLE IF NOT EXISTS cdr_health_profile_link (
    id BIGSERIAL PRIMARY KEY,
    empi VARCHAR(50) NOT NULL,
    health_profile_id BIGINT,
    link_type VARCHAR(20),
    link_status VARCHAR(20) DEFAULT 'active',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- 10. 创建索引
-- ============================================================================

-- 患者表索引
CREATE INDEX IF NOT EXISTS idx_patients_empi_id ON patients(empi_id);
CREATE INDEX IF NOT EXISTS idx_patients_name ON patients(name);
CREATE INDEX IF NOT EXISTS idx_patients_phone ON patients(phone);

-- 慢病记录索引
CREATE INDEX IF NOT EXISTS idx_chronic_patient_id ON chronic_disease_records(patient_id);
CREATE INDEX IF NOT EXISTS idx_chronic_disease_name ON chronic_disease_records(disease_name);
CREATE INDEX IF NOT EXISTS idx_chronic_status ON chronic_disease_records(status);

-- 随访记录索引
CREATE INDEX IF NOT EXISTS idx_followup_patient_id ON follow_up_records(patient_id);
CREATE INDEX IF NOT EXISTS idx_followup_date ON follow_up_records(follow_up_date);

-- CDR 索引
CREATE INDEX IF NOT EXISTS idx_cdr_diagnosis_empi ON cdr_diagnosis(empi);
CREATE INDEX IF NOT EXISTS idx_cdr_diagnosis_date ON cdr_diagnosis(diagnosis_date);
CREATE INDEX IF NOT EXISTS idx_cdr_lab_report_empi ON cdr_lab_report(empi);
CREATE INDEX IF NOT EXISTS idx_cdr_lab_result_report ON cdr_lab_result(report_id);

-- ============================================================================
-- 输出结果
-- ============================================================================

\echo '================================================'
\echo '表结构创建完成'
\echo '================================================'
