-- ============================================================================
-- CDR 医疗记录和手术数据增强表
-- 版本: V1.0.12
-- 说明: 添加病案首页增强字段和手术相关新表
-- ============================================================================
-- 新增表:
--   - cdr_medical_insurance: 医保信息表
--   - cdr_nursing_record: 护理记录表
--   - cdr_anesthesia_record: 麻醉记录表
--   - cdr_implant_record: 植入物记录表
--   - cdr_complication_record: 并发症记录表
-- 增强:
--   - cdr_medical_record: 病案首页表增加字段
--   - cdr_surgery_record: 手术记录表增加字段
-- ============================================================================

-- ============================================================================
-- 1. 医保信息表
-- ============================================================================

CREATE TABLE IF NOT EXISTS cdr_medical_insurance (
    id BIGSERIAL PRIMARY KEY,
    empi VARCHAR(50) NOT NULL,
    patient_id BIGINT,
    visit_id BIGINT,
    insurance_type VARCHAR(20),
    insurance_policy_no VARCHAR(50),
    insurance_company VARCHAR(100),
    payment_method VARCHAR(20),
    self_pay_ratio DECIMAL(5,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE cdr_medical_insurance IS 'CDR医保信息表';
COMMENT ON COLUMN cdr_medical_insurance.id IS '主键';
COMMENT ON COLUMN cdr_medical_insurance.empi IS 'EMPI号';
COMMENT ON COLUMN cdr_medical_insurance.patient_id IS '患者ID';
COMMENT ON COLUMN cdr_medical_insurance.visit_id IS '就诊ID';
COMMENT ON COLUMN cdr_medical_insurance.insurance_type IS '医保类型(城镇职工/城乡居民/新农合)';
COMMENT ON COLUMN cdr_medical_insurance.insurance_policy_no IS '医保卡号';
COMMENT ON COLUMN cdr_medical_insurance.insurance_company IS '医保单位';
COMMENT ON COLUMN cdr_medical_insurance.payment_method IS '付费方式';
COMMENT ON COLUMN cdr_medical_insurance.self_pay_ratio IS '自付比例';

-- 索引
CREATE INDEX idx_cdr_medical_insurance_empi ON cdr_medical_insurance(emp_i);
CREATE INDEX idx_cdr_medical_insurance_patient_id ON cdr_medical_insurance(patient_id);
CREATE INDEX idx_cdr_medical_insurance_visit_id ON cdr_medical_insurance(visit_id);

-- ============================================================================
-- 2. 护理记录表
-- ============================================================================

CREATE TABLE IF NOT EXISTS cdr_nursing_record (
    id BIGSERIAL PRIMARY KEY,
    empi VARCHAR(50) NOT NULL,
    patient_id BIGINT,
    visit_id BIGINT,
    record_date DATE,
    nursing_level VARCHAR(20),
    nursing_measures TEXT,
    nursing_assessment TEXT,
    nurse_name VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE cdr_nursing_record IS 'CDR护理记录表';
COMMENT ON COLUMN cdr_nursing_record.id IS '主键';
COMMENT ON COLUMN cdr_nursing_record.empi IS 'EMPI号';
COMMENT ON COLUMN cdr_nursing_record.patient_id IS '患者ID';
COMMENT ON COLUMN cdr_nursing_record.visit_id IS '就诊ID';
COMMENT ON COLUMN cdr_nursing_record.record_date IS '记录日期';
COMMENT ON COLUMN cdr_nursing_record.nursing_level IS '护理等级(特级/一级/二级/三级)';
COMMENT ON COLUMN cdr_nursing_record.nursing_measures IS '护理措施';
COMMENT ON COLUMN cdr_nursing_record.nursing_assessment IS '护理评估';
COMMENT ON COLUMN cdr_nursing_record.nurse_name IS '责任护士';

-- 索引
CREATE INDEX idx_cdr_nursing_record_empi ON cdr_nursing_record(emp_i);
CREATE INDEX idx_cdr_nursing_record_patient_id ON cdr_nursing_record(patient_id);
CREATE INDEX idx_cdr_nursing_record_visit_id ON cdr_nursing_record(visit_id);
CREATE INDEX idx_cdr_nursing_record_date ON cdr_nursing_record(record_date);

-- ============================================================================
-- 3. 麻醉记录表
-- ============================================================================

CREATE TABLE IF NOT EXISTS cdr_anesthesia_record (
    id BIGSERIAL PRIMARY KEY,
    surgery_id BIGINT,
    empi VARCHAR(50) NOT NULL,
    patient_id BIGINT,
    anesthesia_start_time TIMESTAMP,
    anesthesia_end_time TIMESTAMP,
    anesthesia_method VARCHAR(50),
    anesthesia_doctor VARCHAR(50),
    asa_grade VARCHAR(10),
    anesthesia_risk VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE cdr_anesthesia_record IS 'CDR麻醉记录表';
COMMENT ON COLUMN cdr_anesthesia_record.id IS '主键';
COMMENT ON COLUMN cdr_anesthesia_record.surgery_id IS '手术ID';
COMMENT ON COLUMN cdr_anesthesia_record.empi IS 'EMPI号';
COMMENT ON COLUMN cdr_anesthesia_record.patient_id IS '患者ID';
COMMENT ON COLUMN cdr_anesthesia_record.anesthesia_start_time IS '麻醉开始时间';
COMMENT ON COLUMN cdr_anesthesia_record.anesthesia_end_time IS '麻醉结束时间';
COMMENT ON COLUMN cdr_anesthesia_record.anesthesia_method IS '麻醉方式';
COMMENT ON COLUMN cdr_anesthesia_record.anesthesia_doctor IS '麻醉医师';
COMMENT ON COLUMN cdr_anesthesia_record.asa_grade IS 'ASA分级';
COMMENT ON COLUMN cdr_anesthesia_record.anesthesia_risk IS '麻醉风险等级';

-- 索引
CREATE INDEX idx_cdr_anesthesia_record_surgery_id ON cdr_anesthesia_record(surgery_id);
CREATE INDEX idx_cdr_anesthesia_record_empi ON cdr_anesthesia_record(emp_i);
CREATE INDEX idx_cdr_anesthesia_record_patient_id ON cdr_anesthesia_record(patient_id);

-- ============================================================================
-- 4. 植入物记录表
-- ============================================================================

CREATE TABLE IF NOT EXISTS cdr_implant_record (
    id BIGSERIAL PRIMARY KEY,
    surgery_id BIGINT,
    empi VARCHAR(50) NOT NULL,
    patient_id BIGINT,
    implant_type VARCHAR(100),
    implant_name VARCHAR(200),
    manufacturer VARCHAR(100),
    model VARCHAR(100),
    batch_no VARCHAR(50),
    expiry_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE cdr_implant_record IS 'CDR植入物记录表';
COMMENT ON COLUMN cdr_implant_record.id IS '主键';
COMMENT ON COLUMN cdr_implant_record.surgery_id IS '手术ID';
COMMENT ON COLUMN cdr_implant_record.empi IS 'EMPI号';
COMMENT ON COLUMN cdr_implant_record.patient_id IS '患者ID';
COMMENT ON COLUMN cdr_implant_record.implant_type IS '植入物类型';
COMMENT ON COLUMN cdr_implant_record.implant_name IS '植入物名称';
COMMENT ON COLUMN cdr_implant_record.manufacturer IS '生产厂家';
COMMENT ON COLUMN cdr_implant_record.model IS '型号规格';
COMMENT ON COLUMN cdr_implant_record.batch_no IS '批次号';
COMMENT ON COLUMN cdr_implant_record.expiry_date IS '有效期';

-- 索引
CREATE INDEX idx_cdr_implant_record_surgery_id ON cdr_implant_record(surgery_id);
CREATE INDEX idx_cdr_implant_record_empi ON cdr_implant_record(emp_i);
CREATE INDEX idx_cdr_implant_record_patient_id ON cdr_implant_record(patient_id);

-- ============================================================================
-- 5. 并发症记录表
-- ============================================================================

CREATE TABLE IF NOT EXISTS cdr_complication_record (
    id BIGSERIAL PRIMARY KEY,
    surgery_id BIGINT,
    empi VARCHAR(50) NOT NULL,
    patient_id BIGINT,
    complication_type VARCHAR(100),
    complication_code VARCHAR(50),
    occurrence_date TIMESTAMP,
    treatment_given TEXT,
    outcome VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE cdr_complication_record IS 'CDR并发症记录表';
COMMENT ON COLUMN cdr_complication_record.id IS '主键';
COMMENT ON COLUMN cdr_complication_record.surgery_id IS '手术ID';
COMMENT ON COLUMN cdr_complication_record.empi IS 'EMPI号';
COMMENT ON COLUMN cdr_complication_record.patient_id IS '患者ID';
COMMENT ON COLUMN cdr_complication_record.complication_type IS '并发症类型';
COMMENT ON COLUMN cdr_complication_record.complication_code IS '并发症编码';
COMMENT ON COLUMN cdr_complication_record.occurrence_date IS '发生时间';
COMMENT ON COLUMN cdr_complication_record.treatment_given IS '处理措施';
COMMENT ON COLUMN cdr_complication_record.outcome IS '结局';

-- 索引
CREATE INDEX idx_cdr_complication_record_surgery_id ON cdr_complication_record(surgery_id);
CREATE INDEX idx_cdr_complication_record_empi ON cdr_complication_record(emp_i);
CREATE INDEX idx_cdr_complication_record_patient_id ON cdr_complication_record(patient_id);

-- ============================================================================
-- 6. 增强病案首页表 (cdr_medical_record)
-- ============================================================================

-- 检查表是否存在，如果存在则添加新字段
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'cdr_medical_record') THEN
        -- 添加新字段（如果不存在）
        ALTER TABLE cdr_medical_record
            ADD COLUMN IF NOT EXISTS medical_record_no VARCHAR(50);

        ALTER TABLE cdr_medical_record
            ADD COLUMN IF NOT EXISTS age_type VARCHAR(20);

        ALTER TABLE cdr_medical_record
            ADD COLUMN IF NOT EXISTS province VARCHAR(50);

        ALTER TABLE cdr_medical_record
            ADD COLUMN IF NOT EXISTS city VARCHAR(50);

        ALTER TABLE cdr_medical_record
            ADD COLUMN IF NOT EXISTS district VARCHAR(50);

        ALTER TABLE cdr_medical_record
            ADD COLUMN IF NOT EXISTS address TEXT;

        ALTER TABLE cdr_medical_record
            ADD COLUMN IF NOT EXISTS occupation VARCHAR(100);

        ALTER TABLE cdr_medical_record
            ADD COLUMN IF NOT EXISTS marital_status VARCHAR(20);

        ALTER TABLE cdr_medical_record
            ADD COLUMN IF NOT EXISTS education_level VARCHAR(50);

        ALTER TABLE cdr_medical_record
            ADD COLUMN IF NOT EXISTS contact_phone VARCHAR(20);

        ALTER TABLE cdr_medical_record
            ADD COLUMN IF NOT EXISTS emergency_contact VARCHAR(50);

        ALTER TABLE cdr_medical_record
            ADD COLUMN IF NOT EXISTS emergency_phone VARCHAR(20);

        ALTER TABLE cdr_medical_record
            ADD COLUMN IF NOT EXISTS id_type VARCHAR(20);

        ALTER TABLE cdr_medical_record
            ADD COLUMN IF NOT EXISTS id_number VARCHAR(50);

        -- 添加字段注释
        COMMENT ON COLUMN cdr_medical_record.medical_record_no IS '病历号';
        COMMENT ON COLUMN cdr_medical_record.age_type IS '年龄类型(岁/月/天)';
        COMMENT ON COLUMN cdr_medical_record.province IS '省份';
        COMMENT ON COLUMN cdr_medical_record.city IS '城市';
        COMMENT ON COLUMN cdr_medical_record.district IS '区县';
        COMMENT ON COLUMN cdr_medical_record.address IS '详细地址';
        COMMENT ON COLUMN cdr_medical_record.occupation IS '职业';
        COMMENT ON COLUMN cdr_medical_record.marital_status IS '婚姻状况';
        COMMENT ON COLUMN cdr_medical_record.education_level IS '文化程度';
        COMMENT ON COLUMN cdr_medical_record.contact_phone IS '联系电话';
        COMMENT ON COLUMN cdr_medical_record.emergency_contact IS '紧急联系人';
        COMMENT ON COLUMN cdr_medical_record.emergency_phone IS '紧急联系电话';
        COMMENT ON COLUMN cdr_medical_record.id_type IS '证件类型';
        COMMENT ON COLUMN cdr_medical_record.id_number IS '证件号码';
    ELSE
        -- 如果表不存在，创建完整表
        CREATE TABLE cdr_medical_record (
            id BIGSERIAL PRIMARY KEY,
            empi VARCHAR(50) NOT NULL,
            patient_id BIGINT,
            visit_id BIGINT,
            medical_record_no VARCHAR(50),
            admission_date DATE,
            discharge_date DATE,
            age_type VARCHAR(20),
            province VARCHAR(50),
            city VARCHAR(50),
            district VARCHAR(50),
            address TEXT,
            occupation VARCHAR(100),
            marital_status VARCHAR(20),
            education_level VARCHAR(50),
            contact_phone VARCHAR(20),
            emergency_contact VARCHAR(50),
            emergency_phone VARCHAR(20),
            id_type VARCHAR(20),
            id_number VARCHAR(50),
            admission_diagnosis TEXT,
            discharge_diagnosis TEXT,
            treatment_result VARCHAR(20),
            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
            updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        );

        COMMENT ON TABLE cdr_medical_record IS 'CDR病案首页表';
    END IF;
END $$;

-- ============================================================================
-- 7. 增强手术记录表 (cdr_surgery_record)
-- ============================================================================

DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = 'cdr_surgery_record') THEN
        -- 添加新字段（如果不存在）
        ALTER TABLE cdr_surgery_record
            ADD COLUMN IF NOT EXISTS icd9_code VARCHAR(50);

        ALTER TABLE cdr_surgery_record
            ADD COLUMN IF NOT EXISTS surgery_risk VARCHAR(20);

        ALTER TABLE cdr_surgery_record
            ADD COLUMN IF NOT EXISTS time_out_completed BOOLEAN DEFAULT false;

        ALTER TABLE cdr_surgery_record
            ADD COLUMN IF NOT EXISTS site_marked BOOLEAN DEFAULT false;

        ALTER TABLE cdr_surgery_record
            ADD COLUMN IF NOT EXISTS postoperative_visit_date DATE;

        -- 添加字段注释
        COMMENT ON COLUMN cdr_surgery_record.icd9_code IS 'ICD-9-CM3手术编码';
        COMMENT ON COLUMN cdr_surgery_record.surgery_risk IS '手术风险等级';
        COMMENT ON COLUMN cdr_surgery_record.time_out_completed IS '手术安全核查完成标志';
        COMMENT ON COLUMN cdr_surgery_record.site_marked IS '手术部位标记标志';
        COMMENT ON COLUMN cdr_surgery_record.postoperative_visit_date IS '术后访视日期';
    ELSE
        -- 如果表不存在，创建完整表
        CREATE TABLE cdr_surgery_record (
            id BIGSERIAL PRIMARY KEY,
            empi VARCHAR(50) NOT NULL,
            patient_id BIGINT,
            visit_id BIGINT,
            surgery_name VARCHAR(200),
            surgery_date DATE,
            surgeon_name VARCHAR(50),
            icd9_code VARCHAR(50),
            surgery_risk VARCHAR(20),
            time_out_completed BOOLEAN DEFAULT false,
            site_marked BOOLEAN DEFAULT false,
            postoperative_visit_date DATE,
            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
            updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        );

        COMMENT ON TABLE cdr_surgery_record IS 'CDR手术记录表';
    END IF;
END $$;

-- ============================================================================
-- 输出结果
-- ============================================================================
\echo '================================================'
\echo 'CDR 医疗记录和手术数据增强表创建完成'
\echo '================================================'
\echo '新增表:'
\echo '  - cdr_medical_insurance (医保信息表)'
\echo '  - cdr_nursing_record (护理记录表)'
\echo '  - cdr_anesthesia_record (麻醉记录表)'
\echo '  - cdr_implant_record (植入物记录表)'
\echo '  - cdr_complication_record (并发症记录表)'
\echo '增强表:'
\echo '  - cdr_medical_record (病案首页表增加字段)'
\echo '  - cdr_surgery_record (手术记录表增加字段)'
\echo '================================================'
