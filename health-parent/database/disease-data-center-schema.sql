-- Disease Data Center Schema Script
-- 疾病数据中心表结构脚本
-- PostgreSQL 16

-- ============================================================================
-- 1. 扩展现有disease_types表
-- ============================================================================

-- 添加ICD编码等新字段
ALTER TABLE disease_types
    ADD COLUMN IF NOT EXISTS icd_code VARCHAR(20);

ALTER TABLE disease_types
    ADD COLUMN IF NOT EXISTS synonyms JSONB DEFAULT '[]'::jsonb;

ALTER TABLE disease_types
    ADD COLUMN IF NOT EXISTS prevalence_rate VARCHAR(50);

ALTER TABLE disease_types
    ADD COLUMN IF NOT EXISTS age_group_most_affected VARCHAR(50);

ALTER TABLE disease_types
    ADD COLUMN IF NOT EXISTS gender_preference VARCHAR(20);

ALTER TABLE disease_types
    ADD COLUMN IF NOT EXISTS chronic BOOLEAN DEFAULT TRUE;

ALTER TABLE disease_types
    ADD COLUMN IF NOT EXISTS contagious BOOLEAN DEFAULT FALSE;

ALTER TABLE disease_types
    ADD COLUMN IF NOT EXISTS hereditary_factors TEXT;

ALTER TABLE disease_types
    ADD COLUMN IF NOT EXISTS prevention_methods TEXT;

ALTER TABLE disease_types
    ADD COLUMN IF NOT EXISTS treatment_principles TEXT;

ALTER TABLE disease_types
    ADD COLUMN IF NOT EXISTS prognosis TEXT;

ALTER TABLE disease_types
    ADD COLUMN IF NOT EXISTS reference_url VARCHAR(500);

-- 创建新字段的索引
CREATE INDEX IF NOT EXISTS idx_disease_types_icd_code ON disease_types(icd_code);

-- ============================================================================
-- 2. 症状库表 (symptoms)
-- ============================================================================
CREATE TABLE IF NOT EXISTS symptoms (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) UNIQUE NOT NULL,
    name_en VARCHAR(100),
    category VARCHAR(50) NOT NULL,
    body_part VARCHAR(50),
    description TEXT,
    severity_levels JSONB DEFAULT '["轻微", "中度", "严重"]'::jsonb,
    related_diseases JSONB DEFAULT '[]'::jsonb,
    common_causes TEXT,
    when_to_see_doctor TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE
);

COMMENT ON TABLE symptoms IS '症状库表';
COMMENT ON COLUMN symptoms.name IS '症状名称';
COMMENT ON COLUMN symptoms.name_en IS '症状英文名称';
COMMENT ON COLUMN symptoms.category IS '症状分类: general(全身), respiratory(呼吸), cardiovascular(心血管), digestive(消化), nervous(神经), urinary(泌尿), musculoskeletal(骨骼肌肉)';
COMMENT ON COLUMN symptoms.body_part IS '部位: head(头), chest(胸), abdomen(腹), back(背), limb(四肢)';
COMMENT ON COLUMN symptoms.severity_levels IS '严重程度分级';
COMMENT ON COLUMN symptoms.related_diseases IS '相关疾病ID列表';
COMMENT ON COLUMN symptoms.when_to_see_doctor IS '何时看医生建议';

CREATE INDEX IF NOT EXISTS idx_symptoms_name ON symptoms(name);
CREATE INDEX IF NOT EXISTS idx_symptoms_category ON symptoms(category);
CREATE INDEX IF NOT EXISTS idx_symptoms_body_part ON symptoms(body_part);

-- ============================================================================
-- 3. 药品库表 (medications)
-- ============================================================================
CREATE TABLE IF NOT EXISTS medications (
    id SERIAL PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    generic_name VARCHAR(200),
    brand_names JSONB DEFAULT '[]'::jsonb,
    category VARCHAR(50) NOT NULL,
    dosage_form VARCHAR(50),
    strength VARCHAR(50),
    description TEXT,
    indications TEXT,
    contraindications TEXT,
    side_effects TEXT,
    drug_interactions TEXT,
    precautions TEXT,
    storage_requirements TEXT,
    related_diseases JSONB DEFAULT '[]'::jsonb,
    is_prescription BOOLEAN DEFAULT TRUE,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE
);

COMMENT ON TABLE medications IS '药品库表';
COMMENT ON COLUMN medications.generic_name IS '通用名';
COMMENT ON COLUMN medications.brand_names IS '商品名列表';
COMMENT ON COLUMN medications.category IS '药品分类: cardiovascular(心血管), endocrine(内分泌), respiratory(呼吸), digestive(消化), nervous(神经), other(其他)';
COMMENT ON COLUMN medications.dosage_form IS '剂型: tablet(片剂), capsule(胶囊), injection(注射), syrup(糖浆)';
COMMENT ON COLUMN medications.is_prescription IS '是否处方药';

CREATE INDEX IF NOT EXISTS idx_medications_name ON medications(name);
CREATE INDEX IF NOT EXISTS idx_medications_category ON medications(category);
CREATE INDEX IF NOT EXISTS idx_medications_generic_name ON medications(generic_name);
CREATE INDEX IF NOT EXISTS idx_medications_is_active ON medications(is_active);

-- ============================================================================
-- 4. 检查项目库表 (lab_tests)
-- ============================================================================
CREATE TABLE IF NOT EXISTS lab_tests (
    id SERIAL PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    name_en VARCHAR(200),
    code VARCHAR(50) UNIQUE,
    category VARCHAR(50) NOT NULL,
    subcategory VARCHAR(50),
    description TEXT,
    sample_type VARCHAR(50),
    preparation_instructions TEXT,
    normal_ranges JSONB,
    unit VARCHAR(50),
    turnaround_time VARCHAR(50),
    cost_range VARCHAR(50),
    related_diseases JSONB DEFAULT '[]'::jsonb,
    related_symptoms JSONB DEFAULT '[]'::jsonb,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE
);

COMMENT ON TABLE lab_tests IS '检查项目库表';
COMMENT ON COLUMN lab_tests.code IS '检查编码';
COMMENT ON COLUMN lab_tests.category IS '检查分类: blood(血液), urine(尿液), imaging(影像), function(功能), specialist(专科)';
COMMENT ON COLUMN lab_tests.subcategory IS '子分类: hematology(血液学), biochemistry(生化), routine(常规)';
COMMENT ON COLUMN lab_tests.sample_type IS '样本类型: blood(血液), urine(尿液), stool(粪便), tissue(组织)';
COMMENT ON COLUMN lab_tests.normal_ranges IS '正常值范围JSON，按年龄性别分组';
COMMENT ON COLUMN lab_tests.preparation_instructions IS '检查前准备事项';

CREATE INDEX IF NOT EXISTS idx_lab_tests_name ON lab_tests(name);
CREATE INDEX IF NOT EXISTS idx_lab_tests_code ON lab_tests(code);
CREATE INDEX IF NOT EXISTS idx_lab_tests_category ON lab_tests(category);
CREATE INDEX IF NOT EXISTS idx_lab_tests_is_active ON lab_tests(is_active);

-- ============================================================================
-- 5. 健康指标标准库表 (health_indicator_standards)
-- ============================================================================
CREATE TABLE IF NOT EXISTS health_indicator_standards (
    id SERIAL PRIMARY KEY,
    indicator_name VARCHAR(100) NOT NULL,
    indicator_code VARCHAR(50) UNIQUE,
    category VARCHAR(50) NOT NULL,
    unit VARCHAR(50) NOT NULL,
    description TEXT,
    normal_ranges JSONB NOT NULL,
    warning_thresholds JSONB,
    danger_thresholds JSONB,
    influencing_factors TEXT,
    measurement_method TEXT,
    frequency_recommendation TEXT,
    related_diseases JSONB DEFAULT '[]'::jsonb,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE
);

COMMENT ON TABLE health_indicator_standards IS '健康指标标准库表';
COMMENT ON COLUMN health_indicator_standards.indicator_code IS '指标编码';
COMMENT ON COLUMN health_indicator_standards.category IS '指标分类: vital_signs(生命体征), blood_test(血液检查), urine_test(尿液检查)';
COMMENT ON COLUMN health_indicator_standards.normal_ranges IS '正常值范围JSON，按年龄性别分组';
COMMENT ON COLUMN health_indicator_standards.warning_thresholds IS '警告阈值';
COMMENT ON COLUMN health_indicator_standards.danger_thresholds IS '危险阈值';
COMMENT ON COLUMN health_indicator_standards.influencing_factors IS '影响因素';
COMMENT ON COLUMN health_indicator_standards.frequency_recommendation IS '测量频率建议';

CREATE INDEX IF NOT EXISTS idx_health_indicator_standards_name ON health_indicator_standards(indicator_name);
CREATE INDEX IF NOT EXISTS idx_health_indicator_standards_code ON health_indicator_standards(indicator_code);
CREATE INDEX IF NOT EXISTS idx_health_indicator_standards_category ON health_indicator_standards(category);

-- ============================================================================
-- 6. 疾病-药品关系表 (disease_medications)
-- ============================================================================
CREATE TABLE IF NOT EXISTS disease_medications (
    id SERIAL PRIMARY KEY,
    disease_id INTEGER NOT NULL REFERENCES disease_types(id) ON DELETE CASCADE,
    medication_id INTEGER NOT NULL REFERENCES medications(id) ON DELETE CASCADE,
    usage_type VARCHAR(50) NOT NULL,
    dosage_guidance TEXT,
    duration_guidance TEXT,
    notes TEXT,
    is_standard_protocol BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(disease_id, medication_id, usage_type)
);

COMMENT ON TABLE disease_medications IS '疾病-药品关系表';
COMMENT ON COLUMN disease_medications.usage_type IS '使用类型: first_line(一线用药), second_line(二线用药), adjunctive(辅助用药), contraindicated(禁忌)';
COMMENT ON COLUMN disease_medications.is_standard_protocol IS '是否标准治疗方案';

CREATE INDEX IF NOT EXISTS idx_disease_medications_disease_id ON disease_medications(disease_id);
CREATE INDEX IF NOT EXISTS idx_disease_medications_medication_id ON disease_medications(medication_id);

-- ============================================================================
-- 7. 疾病-检查关系表 (disease_lab_tests)
-- ============================================================================
CREATE TABLE IF NOT EXISTS disease_lab_tests (
    id SERIAL PRIMARY KEY,
    disease_id INTEGER NOT NULL REFERENCES disease_types(id) ON DELETE CASCADE,
    lab_test_id INTEGER NOT NULL REFERENCES lab_tests(id) ON DELETE CASCADE,
    test_purpose VARCHAR(50) NOT NULL,
    importance INTEGER DEFAULT 1,
    frequency_recommendation TEXT,
    notes TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(disease_id, lab_test_id, test_purpose)
);

COMMENT ON TABLE disease_lab_tests IS '疾病-检查关系表';
COMMENT ON COLUMN disease_lab_tests.test_purpose IS '检查目的: diagnosis(诊断), monitoring(监测), screening(筛查), follow_up(随访)';
COMMENT ON COLUMN disease_lab_tests.importance IS '重要性等级 1-5';
COMMENT ON COLUMN disease_lab_tests.frequency_recommendation IS '检查频率建议';

CREATE INDEX IF NOT EXISTS idx_disease_lab_tests_disease_id ON disease_lab_tests(disease_id);
CREATE INDEX IF NOT EXISTS idx_disease_lab_tests_lab_test_id ON disease_lab_tests(lab_test_id);

-- ============================================================================
-- 8. 疾病并发症表 (disease_complications)
-- ============================================================================
CREATE TABLE IF NOT EXISTS disease_complications (
    id SERIAL PRIMARY KEY,
    disease_id INTEGER NOT NULL REFERENCES disease_types(id) ON DELETE CASCADE,
    complication_name VARCHAR(200) NOT NULL,
    description TEXT,
    probability VARCHAR(50),
    risk_factors TEXT,
    prevention_methods TEXT,
    early_symptoms TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE disease_complications IS '疾病并发症表';
COMMENT ON COLUMN disease_complications.probability IS '发生概率: low(低), medium(中), high(高)';
COMMENT ON COLUMN disease_complications.early_symptoms IS '早期症状';

CREATE INDEX IF NOT EXISTS idx_disease_complications_disease_id ON disease_complications(disease_id);

-- ============================================================================
-- 9. 患者档案表 (patient_profiles)
-- ============================================================================
CREATE TABLE IF NOT EXISTS patient_profiles (
    id SERIAL PRIMARY KEY,
    user_id INTEGER UNIQUE NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    blood_type VARCHAR(10),
    allergies JSONB DEFAULT '[]'::jsonb,
    chronic_diseases JSONB DEFAULT '[]'::jsonb,
    current_medications JSONB DEFAULT '[]'::jsonb,
    past_surgeries JSONB DEFAULT '[]'::jsonb,
    family_medical_history JSONB DEFAULT '{}'::jsonb,
    emergency_contact JSONB,
    primary_physician VARCHAR(100),
    insurance_info JSONB,
    lifestyle_factors JSONB DEFAULT '{}'::jsonb,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE
);

COMMENT ON TABLE patient_profiles IS '患者档案表';
COMMENT ON COLUMN patient_profiles.blood_type IS '血型: A, B, AB, O +/-';
COMMENT ON COLUMN patient_profiles.allergies IS '过敏史列表';
COMMENT ON COLUMN patient_profiles.chronic_diseases IS '慢性病列表';
COMMENT ON COLUMN patient_profiles.current_medications IS '当前用药列表';
COMMENT ON COLUMN patient_profiles.past_surgeries IS '手术史列表';
COMMENT ON COLUMN patient_profiles.family_medical_history IS '家族病史JSON';
COMMENT ON COLUMN patient_profiles.emergency_contact IS '紧急联系人JSON';
COMMENT ON COLUMN patient_profiles.lifestyle_factors IS '生活方式因素: smoking(吸烟), drinking(饮酒), exercise(运动)';

CREATE INDEX IF NOT EXISTS idx_patient_profiles_user_id ON patient_profiles(user_id);

-- ============================================================================
-- 10. 患者疾病记录表 (patient_diseases)
-- ============================================================================
CREATE TABLE IF NOT EXISTS patient_diseases (
    id SERIAL PRIMARY KEY,
    user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    disease_id INTEGER NOT NULL REFERENCES disease_types(id) ON DELETE CASCADE,
    diagnosis_date DATE NOT NULL,
    diagnosis_status VARCHAR(50) DEFAULT 'confirmed',
    severity VARCHAR(50),
    stage VARCHAR(50),
    is_active BOOLEAN DEFAULT TRUE,
    notes TEXT,
    diagnosed_by VARCHAR(100),
    first_diagnosed_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE
);

COMMENT ON TABLE patient_diseases IS '患者疾病记录表';
COMMENT ON COLUMN patient_diseases.diagnosis_status IS '诊断状态: suspected(疑似), confirmed(确诊), ruled_out(排除)';
COMMENT ON COLUMN patient_diseases.severity IS '严重程度: mild(轻度), moderate(中度), severe(重度)';
COMMENT ON COLUMN patient_diseases.stage IS '疾病分期';
COMMENT ON COLUMN patient_diseases.is_active IS '是否活动性疾病';

CREATE INDEX IF NOT EXISTS idx_patient_diseases_user_id ON patient_diseases(user_id);
CREATE INDEX IF NOT EXISTS idx_patient_diseases_disease_id ON patient_diseases(disease_id);
CREATE INDEX IF NOT EXISTS idx_patient_diseases_is_active ON patient_diseases(is_active);

-- ============================================================================
-- 创建触发器自动更新updated_at字段
-- ============================================================================

-- 为新表创建updated_at触发器
CREATE TRIGGER update_symptoms_updated_at BEFORE UPDATE ON symptoms
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_medications_updated_at BEFORE UPDATE ON medications
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_lab_tests_updated_at BEFORE UPDATE ON lab_tests
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_health_indicator_standards_updated_at BEFORE UPDATE ON health_indicator_standards
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_patient_profiles_updated_at BEFORE UPDATE ON patient_profiles
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_patient_diseases_updated_at BEFORE UPDATE ON patient_diseases
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- ============================================================================
-- Schema creation complete
-- ============================================================================
SELECT 'Disease Data Center schema created successfully!' as status;
