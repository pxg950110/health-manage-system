-- ============================================================================
-- 现有表结构修改脚本
-- 05-alter-existing-tables.sql
-- ============================================================================
-- 修改现有表结构，使其与实体类保持一致
-- 使用PostgreSQL语法
-- ============================================================================

SET client_encoding = 'UTF8';

-- ============================================================================
-- 1. 修改 patients 表
-- ============================================================================

-- 添加新字段
ALTER TABLE patients ADD COLUMN IF NOT EXISTS user_id BIGINT;
ALTER TABLE patients ADD COLUMN IF NOT EXISTS emergency_contact VARCHAR(100);
ALTER TABLE patients ADD COLUMN IF NOT EXISTS emergency_phone VARCHAR(20);
ALTER TABLE patients ADD COLUMN IF NOT EXISTS province VARCHAR(50);
ALTER TABLE patients ADD COLUMN IF NOT EXISTS city VARCHAR(50);
ALTER TABLE patients ADD COLUMN IF NOT EXISTS district VARCHAR(50);
ALTER TABLE patients ADD COLUMN IF NOT EXISTS blood_type VARCHAR(10);
ALTER TABLE patients ADD COLUMN IF NOT EXISTS allergies JSONB;
ALTER TABLE patients ADD COLUMN IF NOT EXISTS medical_history JSONB;
ALTER TABLE patients ADD COLUMN IF NOT EXISTS family_history JSONB;
ALTER TABLE patients ADD COLUMN IF NOT EXISTS primary_doctor_id BIGINT;
ALTER TABLE patients ADD COLUMN IF NOT EXISTS primary_nurse_id BIGINT;
ALTER TABLE patients ADD COLUMN IF NOT EXISTS department_id BIGINT;
ALTER TABLE patients ADD COLUMN IF NOT EXISTS status VARCHAR(20) DEFAULT 'active';
ALTER TABLE patients ADD COLUMN IF NOT EXISTS risk_level VARCHAR(20) DEFAULT 'low';
ALTER TABLE patients ADD COLUMN IF NOT EXISTS tags JSONB;

-- 添加索引
CREATE INDEX IF NOT EXISTS idx_patients_user_id ON patients(user_id);
CREATE INDEX IF NOT EXISTS idx_patients_province ON patients(province);
CREATE INDEX IF NOT EXISTS idx_patients_city ON patients(city);
CREATE INDEX IF NOT EXISTS idx_patients_blood_type ON patients(blood_type);
CREATE INDEX IF NOT EXISTS idx_patients_status ON patients(status);
CREATE INDEX IF NOT EXISTS idx_patients_risk_level ON patients(risk_level);

-- ============================================================================
-- 2. 修改 chronic_disease_records 表
-- ============================================================================

-- 添加新字段
ALTER TABLE chronic_disease_records ADD COLUMN IF NOT EXISTS diagnosis_doctor VARCHAR(100);
ALTER TABLE chronic_disease_records ADD COLUMN IF NOT EXISTS complications JSONB;
ALTER TABLE chronic_disease_records ADD COLUMN IF NOT EXISTS target_values JSONB;
ALTER TABLE chronic_disease_records ADD COLUMN IF NOT EXISTS medications JSONB;
ALTER TABLE chronic_disease_records ADD COLUMN IF NOT EXISTS notes TEXT;

-- 添加索引
CREATE INDEX IF NOT EXISTS idx_chronic_diagnosis_doctor ON chronic_disease_records(diagnosis_doctor);

-- ============================================================================
-- 3. 修改 empi_master 表
-- ============================================================================

-- 添加新字段
ALTER TABLE empi_master ADD COLUMN IF NOT EXISTS id_card_hash VARCHAR(64);
ALTER TABLE empi_master ADD COLUMN IF NOT EXISTS phone_hash VARCHAR(64);
ALTER TABLE empi_master ADD COLUMN IF NOT EXISTS match_status VARCHAR(20);
ALTER TABLE empi_master ADD COLUMN IF NOT EXISTS match_confidence DECIMAL(5,2);
ALTER TABLE empi_master ADD COLUMN IF NOT EXISTS merge_status VARCHAR(20);
ALTER TABLE empi_master ADD COLUMN IF NOT EXISTS master_id BIGINT;
ALTER TABLE empi_master ADD COLUMN IF NOT EXISTS source_count INTEGER DEFAULT 0;
ALTER TABLE empi_master ADD COLUMN IF NOT EXISTS is_active BOOLEAN DEFAULT TRUE;

-- 添加索引
CREATE INDEX IF NOT EXISTS idx_empi_id_card_hash ON empi_master(id_card_hash);
CREATE INDEX IF NOT EXISTS idx_empi_phone_hash ON empi_master(phone_hash);
CREATE INDEX IF NOT EXISTS idx_empi_match_status ON empi_master(match_status);
CREATE INDEX IF NOT EXISTS idx_empi_merge_status ON empi_master(merge_status);
CREATE INDEX IF NOT EXISTS idx_empi_master_id ON empi_master(master_id);
CREATE INDEX IF NOT EXISTS idx_empi_is_active ON empi_master(is_active);

-- ============================================================================
-- 4. 修改 empi_cross_reference 表
-- ============================================================================

-- 修改字段类型（需要重建表，PostgreSQL不支持直接修改字段类型如果数据可能丢失）
-- 注意：empi_id 需要改为 BIGINT

-- 添加新字段
ALTER TABLE empi_cross_reference ADD COLUMN IF NOT EXISTS source_org VARCHAR(100);
ALTER TABLE empi_cross_reference ADD COLUMN IF NOT EXISTS source_patient_no VARCHAR(50);
ALTER TABLE empi_cross_reference ADD COLUMN IF NOT EXISTS source_data TEXT;
ALTER TABLE empi_cross_reference ADD COLUMN IF NOT EXISTS name VARCHAR(100);
ALTER TABLE empi_cross_reference ADD COLUMN IF NOT EXISTS gender VARCHAR(10);
ALTER TABLE empi_cross_reference ADD COLUMN IF NOT EXISTS birth_date DATE;
ALTER TABLE empi_cross_reference ADD COLUMN IF NOT EXISTS id_card VARCHAR(18);
ALTER TABLE empi_cross_reference ADD COLUMN IF NOT EXISTS phone VARCHAR(20);
ALTER TABLE empi_cross_reference ADD COLUMN IF NOT EXISTS match_type VARCHAR(20);
ALTER TABLE empi_cross_reference ADD COLUMN IF NOT EXISTS match_confidence DECIMAL(5,2);
ALTER TABLE empi_cross_reference ADD COLUMN IF NOT EXISTS match_time TIMESTAMP;
ALTER TABLE empi_cross_reference ADD COLUMN IF NOT EXISTS is_active BOOLEAN DEFAULT TRUE;

-- 添加索引
CREATE INDEX IF NOT EXISTS idx_empi_cross_source_org ON empi_cross_reference(source_org);
CREATE INDEX IF NOT EXISTS idx_empi_cross_match_type ON empi_cross_reference(match_type);
CREATE INDEX IF NOT EXISTS idx_empi_cross_is_active ON empi_cross_reference(is_active);

-- ============================================================================
-- 5. 重命名 ai_tag_model 为 ai_tag_models 并修改结构
-- ============================================================================

-- 由于表名需要修改，先创建新表
CREATE TABLE IF NOT EXISTS ai_tag_models_new (
    id BIGSERIAL PRIMARY KEY,
    model_code VARCHAR(50),
    model_name VARCHAR(100) NOT NULL,
    model_type VARCHAR(50),
    tag_id BIGINT,
    algorithm VARCHAR(100),
    model_config JSONB,
    feature_config JSONB,
    training_config JSONB,
    model_version VARCHAR(20),
    precision_rate DECIMAL(5,4),
    recall DECIMAL(5,4),
    f1_score DECIMAL(5,4),
    accuracy DECIMAL(5,4),
    precision DECIMAL(5,4),
    config JSONB,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 如果旧表存在，迁移数据
-- INSERT INTO ai_tag_models_new (id, model_name, model_type, accuracy, is_active, created_at)
-- SELECT id, model_name, model_type, accuracy, is_active, created_at FROM ai_tag_model;

-- 删除旧表（谨慎操作）
-- DROP TABLE IF EXISTS ai_tag_model;

-- 重命名新表
-- ALTER TABLE ai_tag_models_new RENAME TO ai_tag_models;

-- ============================================================================
-- 6. 修改 ai_tag_tasks 表
-- ============================================================================

-- 添加新字段
ALTER TABLE ai_tag_task ADD COLUMN IF NOT EXISTS task_code VARCHAR(50);
ALTER TABLE ai_tag_task ADD COLUMN IF NOT EXISTS start_time TIMESTAMP;
ALTER TABLE ai_tag_task ADD COLUMN IF NOT EXISTS end_time TIMESTAMP;
ALTER TABLE ai_tag_task ADD COLUMN IF NOT EXISTS created_by BIGINT;

-- 添加索引
CREATE INDEX IF NOT EXISTS idx_ai_tag_task_code ON ai_tag_task(task_code);
CREATE INDEX IF NOT EXISTS idx_ai_tag_created_by ON ai_tag_task(created_by);

-- ============================================================================
-- 7. 修改 dict_department 表
-- ============================================================================

-- 添加新字段
ALTER TABLE dict_department ADD COLUMN IF NOT EXISTS parent_id BIGINT;
ALTER TABLE dict_department ADD COLUMN IF NOT EXISTS dept_category VARCHAR(50);
ALTER TABLE dict_department ADD COLUMN IF NOT EXISTS is_clinical BOOLEAN;
ALTER TABLE dict_department ADD COLUMN IF NOT EXISTS is_inpatient BOOLEAN;
ALTER TABLE dict_department ADD COLUMN IF NOT EXISTS is_outpatient BOOLEAN;
ALTER TABLE dict_department ADD COLUMN IF NOT EXISTS bed_count INTEGER;
ALTER TABLE dict_department ADD COLUMN IF NOT EXISTS location VARCHAR(200);
ALTER TABLE dict_department ADD COLUMN IF NOT EXISTS phone VARCHAR(50);
ALTER TABLE dict_department ADD COLUMN IF NOT EXISTS introduction TEXT;
ALTER TABLE dict_department ADD COLUMN IF NOT EXISTS is_system BOOLEAN DEFAULT FALSE;
ALTER TABLE dict_department ADD COLUMN IF NOT EXISTS is_active BOOLEAN DEFAULT TRUE;
ALTER TABLE dict_department ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;

-- 修改字段类型
ALTER TABLE dict_department ALTER COLUMN dept_code TYPE VARCHAR(50);
ALTER TABLE dict_department ALTER COLUMN dept_name TYPE VARCHAR(100);

-- 添加索引
CREATE INDEX IF NOT EXISTS idx_dict_dept_parent ON dict_department(parent_id);
CREATE INDEX IF NOT EXISTS idx_dict_dept_category ON dict_department(dept_category);
CREATE INDEX IF NOT EXISTS idx_dict_dept_clinical ON dict_department(is_clinical);
CREATE INDEX IF NOT EXISTS idx_dict_dept_inpatient ON dict_department(is_inpatient);
CREATE INDEX IF NOT EXISTS idx_dict_dept_outpatient ON dict_department(is_outpatient);
CREATE INDEX IF NOT EXISTS idx_dict_dept_active ON dict_department(is_active);

-- ============================================================================
-- 8. 修改 dict_staff 表
-- ============================================================================

-- 添加新字段
ALTER TABLE dict_staff ADD COLUMN IF NOT EXISTS name VARCHAR(100);
ALTER TABLE dict_staff ADD COLUMN IF NOT EXISTS dept_name VARCHAR(100);
ALTER TABLE dict_staff ADD COLUMN IF NOT EXISTS department_id BIGINT;
ALTER TABLE dict_staff ADD COLUMN IF NOT EXISTS title_level VARCHAR(20);
ALTER TABLE dict_staff ADD COLUMN IF NOT EXISTS position VARCHAR(50);
ALTER TABLE dict_staff ADD COLUMN IF NOT EXISTS email VARCHAR(100);
ALTER TABLE dict_staff ADD COLUMN IF NOT EXISTS id_card VARCHAR(18);
ALTER TABLE dict_staff ADD COLUMN IF NOT EXISTS practice_no VARCHAR(50);
ALTER TABLE dict_staff ADD COLUMN IF NOT EXISTS employment_type VARCHAR(20);
ALTER TABLE dict_staff ADD COLUMN IF NOT EXISTS specialty VARCHAR(100);
ALTER TABLE dict_staff ADD COLUMN IF NOT EXISTS introduction TEXT;
ALTER TABLE dict_staff ADD COLUMN IF NOT EXISTS is_expert BOOLEAN DEFAULT FALSE;
ALTER TABLE dict_staff ADD COLUMN IF NOT EXISTS is_active BOOLEAN DEFAULT TRUE;
ALTER TABLE dict_staff ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;

-- 修改字段名
ALTER TABLE dict_staff RENAME COLUMN staff_code TO staff_code_temp; -- 临时重命名
ALTER TABLE dict_staff ADD COLUMN staff_code VARCHAR(50) UNIQUE NOT NULL;
-- UPDATE dict_staff SET staff_code = staff_code_temp;
-- ALTER TABLE dict_staff DROP COLUMN staff_code_temp;

-- 添加索引
CREATE INDEX IF NOT EXISTS idx_dict_staff_dept_id ON dict_staff(department_id);
CREATE INDEX IF NOT EXISTS idx_dict_staff_expert ON dict_staff(is_expert);
CREATE INDEX IF NOT EXISTS idx_dict_staff_active ON dict_staff(is_active);

-- ============================================================================
-- 9. 修改 dict_tag_category 表
-- ============================================================================

-- 添加新字段
ALTER TABLE dict_tag_category ADD COLUMN IF NOT EXISTS is_active BOOLEAN DEFAULT TRUE;

-- 添加索引
CREATE INDEX IF NOT EXISTS idx_dict_tag_cat_active ON dict_tag_category(is_active);

-- ============================================================================
-- 10. 修改 dict_tag 表
-- ============================================================================

-- 添加新字段
ALTER TABLE dict_tag ADD COLUMN IF NOT EXISTS is_system BOOLEAN DEFAULT FALSE;
ALTER TABLE dict_tag ADD COLUMN IF NOT EXISTS is_active BOOLEAN DEFAULT TRUE;

-- 添加索引
CREATE INDEX IF NOT EXISTS idx_dict_tag_system ON dict_tag(is_system);
CREATE INDEX IF NOT EXISTS idx_dict_tag_active ON dict_tag(is_active);

-- ============================================================================
-- 11. 修改 patient_tags 表
-- ============================================================================

-- 添加新字段
ALTER TABLE patient_tags ADD COLUMN IF NOT EXISTS empi_id BIGINT;
ALTER TABLE patient_tags ADD COLUMN IF NOT EXISTS tag_value_id BIGINT;
ALTER TABLE patient_tags ADD COLUMN IF NOT EXISTS source_type VARCHAR(20);
ALTER TABLE patient_tags ADD COLUMN IF NOT EXISTS tag_source VARCHAR(20);
ALTER TABLE patient_tags ADD COLUMN IF NOT EXISTS source_rule_id BIGINT;
ALTER TABLE patient_tags ADD COLUMN IF NOT EXISTS confidence DECIMAL(5,2);
ALTER TABLE patient_tags ADD COLUMN IF NOT EXISTS is_manual BOOLEAN DEFAULT TRUE;
ALTER TABLE patient_tags ADD COLUMN IF NOT EXISTS is_current BOOLEAN DEFAULT TRUE;
ALTER TABLE patient_tags ADD COLUMN IF NOT EXISTS effective_start TIMESTAMP DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE patient_tags ADD COLUMN IF NOT EXISTS effective_end TIMESTAMP;

-- 添加索引
CREATE INDEX IF NOT EXISTS idx_patient_tags_empi ON patient_tags(empi_id);
CREATE INDEX IF NOT EXISTS idx_patient_tags_value ON patient_tags(tag_value_id);
CREATE INDEX IF NOT EXISTS idx_patient_tags_source ON patient_tags(source_type);
CREATE INDEX IF NOT EXISTS idx_patient_tags_manual ON patient_tags(is_manual);
CREATE INDEX IF NOT EXISTS idx_patient_tags_current ON patient_tags(is_current);

-- ============================================================================
-- 12. 修改 health_exam 表
-- ============================================================================

-- 添加新字段
ALTER TABLE health_exam ADD COLUMN IF NOT EXISTS reviewer VARCHAR(100);
ALTER TABLE health_exam ADD COLUMN IF NOT EXISTS reviewer_id BIGINT;
ALTER TABLE health_exam ADD COLUMN IF NOT EXISTS review_time TIMESTAMP;

-- 添加索引
CREATE INDEX IF NOT EXISTS idx_health_exam_reviewer ON health_exam(reviewer_id);

-- ============================================================================
-- 13. 修改 disease_types 表
-- ============================================================================

-- 添加新字段
ALTER TABLE disease_types ADD COLUMN IF NOT EXISTS sort_order INTEGER DEFAULT 0;
ALTER TABLE disease_types ADD COLUMN IF NOT EXISTS status INTEGER DEFAULT 1;
ALTER TABLE disease_types ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;

-- 添加索引
CREATE INDEX IF NOT EXISTS idx_disease_types_sort ON disease_types(sort_order);
CREATE INDEX IF NOT EXISTS idx_disease_types_status ON disease_types(status);

-- ============================================================================
-- 14. 修改 follow_up_records 表
-- ============================================================================

-- 修改字段类型
ALTER TABLE follow_up_records ALTER COLUMN follow_up_date TYPE TIMESTAMP USING follow_up_date::TIMESTAMP;

-- 添加新字段
ALTER TABLE follow_up_records ADD COLUMN IF NOT EXISTS follower_id BIGINT;
ALTER TABLE follow_up_records ADD COLUMN IF NOT EXISTS lab_results JSONB;
ALTER TABLE follow_up_records ADD COLUMN IF NOT EXISTS attachments JSONB;
ALTER TABLE follow_up_records ADD COLUMN IF NOT EXISTS next_follow_up_date TIMESTAMP;
ALTER TABLE follow_up_records ADD COLUMN IF NOT EXISTS status VARCHAR(20) DEFAULT 'pending';

-- 修改 chronic_record_id 为非空
-- ALTER TABLE follow_up_records ALTER COLUMN chronic_record_id SET NOT NULL;

-- 添加索引
CREATE INDEX IF NOT EXISTS idx_followup_follower ON follow_up_records(follower_id);
CREATE INDEX IF NOT EXISTS idx_followup_next_date ON follow_up_records(next_follow_up_date);
CREATE INDEX IF NOT EXISTS idx_followup_status ON follow_up_records(status);

-- ============================================================================
-- 15. 修改 ai_analyses 表
-- ============================================================================

-- 添加新字段（如果表存在）
-- ALTER TABLE ai_analyses ADD COLUMN IF NOT EXISTS confidence_score DECIMAL(2,1);
-- ALTER TABLE ai_analyses ADD COLUMN IF NOT EXISTS model_used VARCHAR(100);
-- ALTER TABLE ai_analyses ADD COLUMN IF NOT EXISTS recommendations TEXT;

-- ============================================================================
-- 16. 修改 questionnaire_templates 表
-- ============================================================================

-- 添加新字段
ALTER TABLE questionnaire_templates ADD COLUMN IF NOT EXISTS disease_type VARCHAR(50);
ALTER TABLE questionnaire_templates ADD COLUMN IF NOT EXISTS version VARCHAR(20) DEFAULT '1.0';
ALTER TABLE questionnaire_templates ADD COLUMN IF NOT EXISTS created_by BIGINT;
ALTER TABLE questionnaire_templates ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;

-- 添加索引
CREATE INDEX IF NOT EXISTS idx_quest_temp_disease ON questionnaire_templates(disease_type);
CREATE INDEX IF NOT EXISTS idx_quest_temp_created_by ON questionnaire_templates(created_by);

-- ============================================================================
-- 17. 修改 user_questionnaires 表
-- ============================================================================

-- 添加新字段
ALTER TABLE user_questionnaires ADD COLUMN IF NOT EXISTS ai_analysis TEXT;

-- 添加索引
CREATE INDEX IF NOT EXISTS idx_user_quest_analysis ON user_questionnaires(ai_analysis);

-- ============================================================================
-- 18. 修改 CDR 表字段
-- ============================================================================

-- CDR 患者主索引表
ALTER TABLE cdr_patient_master ADD COLUMN IF NOT EXISTS patient_id VARCHAR(50) UNIQUE;
ALTER TABLE cdr_patient_master ADD COLUMN IF NOT EXISTS source_count INTEGER DEFAULT 0;
ALTER TABLE cdr_patient_master ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;

-- 添加索引
CREATE INDEX IF NOT EXISTS idx_cdr_patient_source_count ON cdr_patient_master(source_count);

-- CDR 诊断表
ALTER TABLE cdr_diagnosis ADD COLUMN IF NOT EXISTS diagnosis_id VARCHAR(50) UNIQUE;
ALTER TABLE cdr_diagnosis ADD COLUMN IF NOT EXISTS patient_id VARCHAR(50);
ALTER TABLE cdr_diagnosis ADD COLUMN IF NOT EXISTS diagnosis_code VARCHAR(20);
ALTER TABLE cdr_diagnosis ADD COLUMN IF NOT EXISTS doctor_code VARCHAR(20);
ALTER TABLE cdr_diagnosis ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;

-- 修改字段类型
ALTER TABLE cdr_diagnosis ALTER COLUMN empi DROP NOT NULL;

-- 添加索引
CREATE INDEX IF NOT EXISTS idx_cdr_diagnosis_code ON cdr_diagnosis(diagnosis_code);
CREATE INDEX IF NOT EXISTS idx_cdr_diagnosis_doctor ON cdr_diagnosis(doctor_code);

-- CDR 检验申请表
ALTER TABLE cdr_lab_order ADD COLUMN IF NOT EXISTS order_id VARCHAR(50) UNIQUE;
ALTER TABLE cdr_lab_order ADD COLUMN IF NOT EXISTS patient_id VARCHAR(50);
ALTER TABLE cdr_lab_order ADD COLUMN IF NOT EXISTS visit_id VARCHAR(50);
ALTER TABLE cdr_lab_order ADD COLUMN IF NOT EXISTS order_no VARCHAR(50);
ALTER TABLE cdr_lab_order ADD COLUMN IF NOT EXISTS order_date DATE;
ALTER TABLE cdr_lab_order ADD COLUMN IF NOT EXISTS dept_code VARCHAR(20);
ALTER TABLE cdr_lab_order ADD COLUMN IF NOT EXISTS doctor_code VARCHAR(20);
ALTER TABLE cdr_lab_order ADD COLUMN IF NOT EXISTS specimen_type VARCHAR(50);
ALTER TABLE cdr_lab_order ADD COLUMN IF NOT EXISTS test_items TEXT;
ALTER TABLE cdr_lab_order ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;

-- 修改字段类型
ALTER TABLE cdr_lab_order ALTER COLUMN empi DROP NOT NULL;

-- 添加索引
CREATE INDEX IF NOT EXISTS idx_cdr_lab_order_doctor ON cdr_lab_order(doctor_code);

-- CDR 检验报告表
ALTER TABLE cdr_lab_report ADD COLUMN IF NOT EXISTS report_id VARCHAR(50) UNIQUE;
ALTER TABLE cdr_lab_report ADD COLUMN IF NOT EXISTS patient_id VARCHAR(50);
ALTER TABLE cdr_lab_report ADD COLUMN IF NOT EXISTS order_id VARCHAR(50);
ALTER TABLE cdr_lab_report ADD COLUMN IF NOT EXISTS report_no VARCHAR(50);
ALTER TABLE cdr_lab_report ADD COLUMN IF NOT EXISTS report_date DATE;
ALTER TABLE cdr_lab_report ADD COLUMN IF NOT EXISTS specimen_type VARCHAR(50);
ALTER TABLE cdr_lab_report ADD COLUMN IF NOT EXISTS report_status VARCHAR(20);
ALTER TABLE cdr_lab_report ADD COLUMN IF NOT EXISTS review_doctor VARCHAR(100);
ALTER TABLE cdr_lab_report ADD COLUMN IF NOT EXISTS review_time TIMESTAMP;
ALTER TABLE cdr_lab_report ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;

-- 修改字段类型
ALTER TABLE cdr_lab_report ALTER COLUMN empi DROP NOT NULL;

-- 添加索引
CREATE INDEX IF NOT EXISTS idx_cdr_lab_report_review ON cdr_lab_report(review_doctor);

-- CDR 检验结果表
ALTER TABLE cdr_lab_result ADD COLUMN IF NOT EXISTS result_id VARCHAR(50) UNIQUE;
ALTER TABLE cdr_lab_result ADD COLUMN IF NOT EXISTS patient_id VARCHAR(50);
ALTER TABLE cdr_lab_result ADD COLUMN IF NOT EXISTS report_id VARCHAR(50);
ALTER TABLE cdr_lab_result ADD COLUMN IF NOT EXISTS item_code VARCHAR(50);
ALTER TABLE cdr_lab_result ADD COLUMN IF NOT EXISTS item_name VARCHAR(200);
ALTER TABLE cdr_lab_result ADD COLUMN IF NOT EXISTS result_unit VARCHAR(50);
ALTER TABLE cdr_lab_result ADD COLUMN IF NOT EXISTS abnormal_indicator VARCHAR(10);
ALTER TABLE cdr_lab_result ADD COLUMN IF NOT EXISTS test_date DATE;
ALTER TABLE cdr_lab_result ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;

-- 修改字段类型
ALTER TABLE cdr_lab_result ALTER COLUMN report_id DROP NOT NULL;
ALTER TABLE cdr_lab_result ALTER COLUMN result_value TYPE VARCHAR(500);

-- 添加索引
CREATE INDEX IF NOT EXISTS idx_cdr_lab_result_code ON cdr_lab_result(item_code);
CREATE INDEX IF NOT EXISTS idx_cdr_lab_result_test_date ON cdr_lab_result(test_date);

-- CDR 处方表
ALTER TABLE cdr_prescription ADD COLUMN IF NOT EXISTS prescription_id VARCHAR(50) UNIQUE;
ALTER TABLE cdr_prescription ADD COLUMN IF NOT EXISTS patient_id VARCHAR(50);
ALTER TABLE cdr_prescription ADD COLUMN IF NOT EXISTS visit_id VARCHAR(50);
ALTER TABLE cdr_prescription ADD COLUMN IF NOT EXISTS prescription_no VARCHAR(50);
ALTER TABLE cdr_prescription ADD COLUMN IF NOT EXISTS prescription_date DATE;
ALTER TABLE cdr_prescription ADD COLUMN IF NOT EXISTS dept_code VARCHAR(20);
ALTER TABLE cdr_prescription ADD COLUMN IF NOT EXISTS dept_name VARCHAR(100);
ALTER TABLE cdr_prescription ADD COLUMN IF NOT EXISTS doctor_code VARCHAR(20);
ALTER TABLE cdr_prescription ADD COLUMN IF NOT EXISTS prescription_type VARCHAR(20);
ALTER TABLE cdr_prescription ADD COLUMN IF NOT EXISTS drug_count INTEGER;
ALTER TABLE cdr_prescription ADD COLUMN IF NOT EXISTS total_fee DECIMAL(10,2);
ALTER TABLE cdr_prescription ADD COLUMN IF NOT EXISTS status VARCHAR(20);
ALTER TABLE cdr_prescription ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;

-- 修改字段类型
ALTER TABLE cdr_prescription ALTER COLUMN empi DROP NOT NULL;

-- 添加索引
CREATE INDEX IF NOT EXISTS idx_cdr_prescription_doctor ON cdr_prescription(doctor_code);
CREATE INDEX IF NOT EXISTS idx_cdr_prescription_status ON cdr_prescription(status);

-- CDR 处方明细表
ALTER TABLE cdr_prescription_item ADD COLUMN IF NOT EXISTS item_id VARCHAR(50) UNIQUE;
ALTER TABLE cdr_prescription_item ADD COLUMN IF NOT EXISTS prescription_id VARCHAR(50);
ALTER TABLE cdr_prescription_item ADD COLUMN IF NOT EXISTS patient_id VARCHAR(50);
ALTER TABLE cdr_prescription_item ADD COLUMN IF NOT EXISTS drug_code VARCHAR(50);
ALTER TABLE cdr_prescription_item ADD COLUMN IF NOT EXISTS generic_name VARCHAR(200);
ALTER TABLE cdr_prescription_item ADD COLUMN IF NOT EXISTS specification VARCHAR(100);
ALTER TABLE cdr_prescription_item ADD COLUMN IF NOT EXISTS dosage_form VARCHAR(50);
ALTER TABLE cdr_prescription_item ADD COLUMN IF NOT EXISTS single_dose VARCHAR(50);
ALTER TABLE cdr_prescription_item ADD COLUMN IF NOT EXISTS dose_unit VARCHAR(20);
ALTER TABLE cdr_prescription_item ADD COLUMN IF NOT EXISTS usage VARCHAR(50);
ALTER TABLE cdr_prescription_item ADD COLUMN IF NOT EXISTS usage_instruction VARCHAR(200);
ALTER TABLE cdr_prescription_item ADD COLUMN IF NOT EXISTS frequency VARCHAR(50);
ALTER TABLE cdr_prescription_item ADD COLUMN IF NOT EXISTS frequency_code VARCHAR(20);
ALTER TABLE cdr_prescription_item ADD COLUMN IF NOT EXISTS daily_times INTEGER;
ALTER TABLE cdr_prescription_item ADD COLUMN IF NOT EXISTS duration_days INTEGER;
ALTER TABLE cdr_prescription_item ADD COLUMN IF NOT EXISTS quantity INTEGER;
ALTER TABLE cdr_prescription_item ADD COLUMN IF NOT EXISTS quantity_unit VARCHAR(20);
ALTER TABLE cdr_prescription_item ADD COLUMN IF NOT EXISTS unit_price DECIMAL(10,4);
ALTER TABLE cdr_prescription_item ADD COLUMN IF NOT EXISTS amount DECIMAL(10,2);
ALTER TABLE cdr_prescription_item ADD COLUMN IF NOT EXISTS drug_category VARCHAR(50);
ALTER TABLE cdr_prescription_item ADD COLUMN IF NOT EXISTS is_expensive BOOLEAN;
ALTER TABLE cdr_prescription_item ADD COLUMN IF NOT EXISTS is_narcotic BOOLEAN;
ALTER TABLE cdr_prescription_item ADD COLUMN IF NOT EXISTS is_psychotropic BOOLEAN;
ALTER TABLE cdr_prescription_item ADD COLUMN IF NOT EXISTS is_antibiotic BOOLEAN;
ALTER TABLE cdr_prescription_item ADD COLUMN IF NOT EXISTS dispensed_quantity INTEGER;
ALTER TABLE cdr_prescription_item ADD COLUMN IF NOT EXISTS dispensed_time TIMESTAMP;
ALTER TABLE cdr_prescription_item ADD COLUMN IF NOT EXISTS remark VARCHAR(200);
ALTER TABLE cdr_prescription_item ADD COLUMN IF NOT EXISTS atc_code VARCHAR(20);
ALTER TABLE cdr_prescription_item ADD COLUMN IF NOT EXISTS prescription_date DATE;
ALTER TABLE cdr_prescription_item ADD COLUMN IF NOT EXISTS start_date DATE;
ALTER TABLE cdr_prescription_item ADD COLUMN IF NOT EXISTS end_date DATE;
ALTER TABLE cdr_prescription_item ADD COLUMN IF NOT EXISTS is_long_term BOOLEAN;
ALTER TABLE cdr_prescription_item ADD COLUMN IF NOT EXISTS deleted BOOLEAN DEFAULT FALSE;
ALTER TABLE cdr_prescription_item ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;

-- 修改字段类型
ALTER TABLE cdr_prescription_item ALTER COLUMN prescription_id DROP NOT NULL;

-- 添加索引
CREATE INDEX IF NOT EXISTS idx_cdr_presc_item_atc ON cdr_prescription_item(atc_code);
CREATE INDEX IF NOT EXISTS idx_cdr_presc_item_date ON cdr_prescription_item(prescription_date);
CREATE INDEX IF NOT EXISTS idx_cdr_presc_item_deleted ON cdr_prescription_item(deleted);

-- CDR 检查申请表
ALTER TABLE cdr_exam_order ADD COLUMN IF NOT EXISTS order_id VARCHAR(50) UNIQUE;
ALTER TABLE cdr_exam_order ADD COLUMN IF NOT EXISTS patient_id VARCHAR(50);
ALTER TABLE cdr_exam_order ADD COLUMN IF NOT EXISTS visit_id VARCHAR(50);
ALTER TABLE cdr_exam_order ADD COLUMN IF NOT EXISTS order_no VARCHAR(50);
ALTER TABLE cdr_exam_order ADD COLUMN IF NOT EXISTS order_date DATE;
ALTER TABLE cdr_exam_order ADD COLUMN IF NOT EXISTS dept_code VARCHAR(20);
ALTER TABLE cdr_exam_order ADD COLUMN IF NOT EXISTS doctor_code VARCHAR(20);
ALTER TABLE cdr_exam_order ADD COLUMN IF NOT EXISTS exam_items TEXT;
ALTER TABLE cdr_exam_order ADD COLUMN IF NOT EXISTS exam_part VARCHAR(200);
ALTER TABLE cdr_exam_order ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;

-- 修改字段类型
ALTER TABLE cdr_exam_order ALTER COLUMN empi DROP NOT NULL;

-- 添加索引
CREATE INDEX IF NOT EXISTS idx_cdr_exam_order_doctor ON cdr_exam_order(doctor_code);

-- CDR 检查报告表
ALTER TABLE cdr_exam_report ADD COLUMN IF NOT EXISTS report_id VARCHAR(50) UNIQUE;
ALTER TABLE cdr_exam_report ADD COLUMN IF NOT EXISTS patient_id VARCHAR(50);
ALTER TABLE cdr_exam_report ADD COLUMN IF NOT EXISTS order_id VARCHAR(50);
ALTER TABLE cdr_exam_report ADD COLUMN IF NOT EXISTS report_no VARCHAR(50);
ALTER TABLE cdr_exam_report ADD COLUMN IF NOT EXISTS report_date DATE;
ALTER TABLE cdr_exam_report ADD COLUMN IF NOT EXISTS clinical_info TEXT;
ALTER TABLE cdr_exam_report ADD COLUMN IF NOT EXISTS impression TEXT;
ALTER TABLE cdr_exam_report ADD COLUMN IF NOT EXISTS report_status VARCHAR(20);
ALTER TABLE cdr_exam_report ADD COLUMN IF NOT EXISTS review_doctor VARCHAR(100);
ALTER TABLE cdr_exam_report ADD COLUMN IF NOT EXISTS review_time TIMESTAMP;
ALTER TABLE cdr_exam_report ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;

-- 添加新字段
ALTER TABLE cdr_exam_report ADD COLUMN IF NOT EXISTS image_urls TEXT[];

-- 修改字段类型
ALTER TABLE cdr_exam_report ALTER COLUMN empi DROP NOT NULL;

-- 添加索引
CREATE INDEX IF NOT EXISTS idx_cdr_exam_report_review ON cdr_exam_report(review_doctor);

-- CDR 住院记录表
ALTER TABLE cdr_inpatient_visit ADD COLUMN IF NOT EXISTS admission_id VARCHAR(50) UNIQUE;
ALTER TABLE cdr_inpatient_visit ADD COLUMN IF NOT EXISTS patient_id VARCHAR(50);
ALTER TABLE cdr_inpatient_visit ADD COLUMN IF NOT EXISTS admission_no VARCHAR(50);
ALTER TABLE cdr_inpatient_visit ADD COLUMN IF NOT EXISTS admission_date DATE;
ALTER TABLE cdr_inpatient_visit ADD COLUMN IF NOT EXISTS discharge_date DATE;
ALTER TABLE cdr_inpatient_visit ADD COLUMN IF NOT EXISTS dept_code VARCHAR(20);
ALTER TABLE cdr_inpatient_visit ADD COLUMN IF NOT EXISTS dept_name VARCHAR(100);
ALTER TABLE cdr_inpatient_visit ADD COLUMN IF NOT EXISTS ward_no VARCHAR(20);
ALTER TABLE cdr_inpatient_visit ADD COLUMN IF NOT EXISTS admission_status VARCHAR(20);
ALTER TABLE cdr_inpatient_visit ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;

-- 添加索引
CREATE INDEX IF NOT EXISTS idx_cdr_ip_visit_status ON cdr_inpatient_visit(admission_status);

-- CDR 门诊记录表
ALTER TABLE cdr_outpatient_visit ADD COLUMN IF NOT EXISTS visit_id VARCHAR(50) UNIQUE;
ALTER TABLE cdr_outpatient_visit ADD COLUMN IF NOT EXISTS patient_id VARCHAR(50);
ALTER TABLE cdr_outpatient_visit ADD COLUMN IF NOT EXISTS visit_no VARCHAR(50);
ALTER TABLE cdr_outpatient_visit ADD COLUMN IF NOT EXISTS visit_date DATE;
ALTER TABLE cdr_outpatient_visit ADD COLUMN IF NOT EXISTS dept_code VARCHAR(20);
ALTER TABLE cdr_outpatient_visit ADD COLUMN IF NOT EXISTS dept_name VARCHAR(100);
ALTER TABLE cdr_outpatient_visit ADD COLUMN IF NOT EXISTS doctor_code VARCHAR(20);
ALTER TABLE cdr_outpatient_visit ADD COLUMN IF NOT EXISTS visit_type VARCHAR(20);
ALTER TABLE cdr_outpatient_visit ADD COLUMN IF NOT EXISTS status VARCHAR(20);
ALTER TABLE cdr_outpatient_visit ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;

-- 添加索引
CREATE INDEX IF NOT EXISTS idx_cdr_op_visit_status ON cdr_outpatient_visit(status);

-- CDR 健康档案关联表
ALTER TABLE cdr_health_profile_link ADD COLUMN IF NOT EXISTS link_id VARCHAR(50) UNIQUE;
ALTER TABLE cdr_health_profile_link ADD COLUMN IF NOT EXISTS patient_id VARCHAR(50);
ALTER TABLE cdr_health_profile_link ADD COLUMN IF NOT EXISTS verified BOOLEAN DEFAULT FALSE;
ALTER TABLE cdr_health_profile_link ADD COLUMN IF NOT EXISTS verified_at TIMESTAMP;
ALTER TABLE cdr_health_profile_link ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;

-- 修改字段类型
ALTER TABLE cdr_health_profile_link ALTER COLUMN empi DROP NOT NULL;
ALTER TABLE cdr_health_profile_link ALTER COLUMN health_profile_id SET NOT NULL;

-- 添加索引
CREATE INDEX IF NOT EXISTS idx_cdr_link_verified ON cdr_health_profile_link(verified);

-- ============================================================================
-- 输出结果
-- ============================================================================

\echo '================================================'
\echo '现有表结构修改完成'
\echo '================================================'
