-- 健康管理系统 - 医疗管理模块数据库设计
-- 面向医生、护士、运营人员的后台管理系统

-- ============================================
-- 1. 患者管理模块
-- ============================================

-- 患者信息表 (扩展用户表)
CREATE TABLE IF NOT EXISTS patients (
    id SERIAL PRIMARY KEY,
    user_id INTEGER REFERENCES users(id),  -- 关联用户账号(可选)
    
    -- 基本信息
    patient_no VARCHAR(50) UNIQUE NOT NULL,  -- 患者编号/病历号
    name VARCHAR(100) NOT NULL,
    id_card VARCHAR(18),                     -- 身份证号
    gender VARCHAR(10),                      -- male/female/other
    birth_date DATE,
    phone VARCHAR(20),
    emergency_contact VARCHAR(100),          -- 紧急联系人
    emergency_phone VARCHAR(20),             -- 紧急联系电话
    
    -- 地址信息
    province VARCHAR(50),
    city VARCHAR(50),
    district VARCHAR(50),
    address TEXT,
    
    -- 医疗信息
    blood_type VARCHAR(10),                  -- A/B/AB/O/RH-/RH+
    allergies JSONB DEFAULT '[]'::jsonb,     -- 过敏史
    medical_history JSONB DEFAULT '[]'::jsonb, -- 既往病史
    family_history JSONB DEFAULT '[]'::jsonb,  -- 家族病史
    
    -- 管理信息
    primary_doctor_id INTEGER,               -- 主治医生ID
    primary_nurse_id INTEGER,                -- 责任护士ID
    department_id INTEGER,                   -- 所属科室
    
    -- 状态
    status VARCHAR(20) DEFAULT 'active',     -- active/hospitalized/discharged/archived
    risk_level VARCHAR(20) DEFAULT 'low',    -- low/medium/high/critical
    
    -- 标签
    tags JSONB DEFAULT '[]'::jsonb,
    
    -- 时间戳
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT valid_gender CHECK (gender IN ('male', 'female', 'other'))
);

-- 患者就诊记录表
CREATE TABLE IF NOT EXISTS patient_visits (
    id SERIAL PRIMARY KEY,
    patient_id INTEGER NOT NULL REFERENCES patients(id),
    
    -- 就诊信息
    visit_no VARCHAR(50) UNIQUE NOT NULL,    -- 就诊号
    visit_type VARCHAR(50),                   -- outpatient/inpatient/emergency/follow_up
    department_id INTEGER,
    doctor_id INTEGER,
    
    -- 就诊内容
    chief_complaint TEXT,                     -- 主诉
    present_illness TEXT,                     -- 现病史
    diagnosis TEXT,                           -- 诊断
    treatment_plan TEXT,                      -- 治疗方案
    
    -- 时间
    visit_date TIMESTAMP WITH TIME ZONE,
    next_visit_date DATE,
    
    -- 状态
    status VARCHAR(20) DEFAULT 'pending',     -- pending/in_progress/completed/cancelled
    
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- ============================================
-- 2. 慢病管理模块
-- ============================================

-- 慢病档案表
CREATE TABLE IF NOT EXISTS chronic_disease_records (
    id SERIAL PRIMARY KEY,
    patient_id INTEGER NOT NULL REFERENCES patients(id),
    disease_type_id INTEGER REFERENCES disease_types(id),
    
    -- 诊断信息
    diagnosis_date DATE,                      -- 确诊日期
    diagnosis_hospital VARCHAR(200),          -- 确诊医院
    diagnosis_doctor VARCHAR(100),            -- 确诊医生
    icd_code VARCHAR(20),                     -- ICD编码
    
    -- 病情评估
    severity VARCHAR(20),                     -- mild/moderate/severe/critical
    stage VARCHAR(50),                        -- 分期
    complications JSONB DEFAULT '[]'::jsonb,  -- 并发症
    
    -- 管理计划
    management_plan TEXT,                     -- 管理方案
    target_values JSONB DEFAULT '{}'::jsonb,  -- 控制目标值
    follow_up_frequency INTEGER DEFAULT 30,   -- 随访频率(天)
    next_follow_up DATE,                      -- 下次随访日期
    
    -- 用药方案
    medications JSONB DEFAULT '[]'::jsonb,    -- 当前用药
    
    -- 状态
    status VARCHAR(20) DEFAULT 'active',      -- active/controlled/uncontrolled/cured
    
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 慢病随访记录表
CREATE TABLE IF NOT EXISTS follow_up_records (
    id SERIAL PRIMARY KEY,
    chronic_record_id INTEGER NOT NULL REFERENCES chronic_disease_records(id),
    patient_id INTEGER NOT NULL REFERENCES patients(id),
    
    -- 随访信息
    follow_up_type VARCHAR(50),               -- phone/visit/video
    follow_up_date TIMESTAMP WITH TIME ZONE,
    follower_id INTEGER,                      -- 随访人ID
    
    -- 随访内容
    symptoms TEXT,                            -- 症状
    vital_signs JSONB DEFAULT '{}'::jsonb,    -- 生命体征
    medication_compliance VARCHAR(20),        -- 用药依从性 good/moderate/poor
    lifestyle JSONB DEFAULT '{}'::jsonb,      -- 生活方式评估
    lab_results JSONB DEFAULT '{}'::jsonb,    -- 检验结果
    
    -- 评估
    condition_assessment VARCHAR(20),         -- improved/stable/worsened
    intervention TEXT,                        -- 干预措施
    next_plan TEXT,                           -- 下次计划
    
    -- 附件
    attachments JSONB DEFAULT '[]'::jsonb,
    
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 慢病监测数据表
CREATE TABLE IF NOT EXISTS chronic_monitoring_data (
    id SERIAL PRIMARY KEY,
    patient_id INTEGER NOT NULL REFERENCES patients(id),
    chronic_record_id INTEGER REFERENCES chronic_disease_records(id),
    
    -- 监测类型
    monitoring_type VARCHAR(50) NOT NULL,     -- blood_pressure/blood_glucose/weight/etc
    device_id VARCHAR(100),                   -- 设备ID
    
    -- 监测数据
    value DECIMAL(10,2),
    unit VARCHAR(20),
    extra_data JSONB DEFAULT '{}'::jsonb,
    
    -- 状态
    is_abnormal BOOLEAN DEFAULT FALSE,
    alert_level VARCHAR(20),                  -- normal/warning/danger
    
    -- 来源
    source VARCHAR(50),                       -- manual/device/import
    recorded_at TIMESTAMP WITH TIME ZONE,
    
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- ============================================
-- 3. 术语管理模块
-- ============================================

-- 术语分类表
CREATE TABLE IF NOT EXISTS terminology_categories (
    id SERIAL PRIMARY KEY,
    code VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    parent_id INTEGER REFERENCES terminology_categories(id),
    sort_order INTEGER DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 术语表
CREATE TABLE IF NOT EXISTS terminologies (
    id SERIAL PRIMARY KEY,
    category_id INTEGER NOT NULL REFERENCES terminology_categories(id),
    
    -- 术语信息
    code VARCHAR(100) UNIQUE NOT NULL,        -- 术语编码
    name VARCHAR(200) NOT NULL,               -- 术语名称
    english_name VARCHAR(200),                -- 英文名称
    abbreviation VARCHAR(50),                 -- 缩写
    
    -- 定义
    definition TEXT,                          -- 定义
    description TEXT,                         -- 描述
    
    -- 标准编码
    icd_code VARCHAR(20),                     -- ICD编码
    snomed_ct_id VARCHAR(50),                 -- SNOMED CT ID
    loinc_code VARCHAR(50),                   -- LOINC编码
    
    -- 扩展信息
    synonyms JSONB DEFAULT '[]'::jsonb,       -- 同义词
    related_terms JSONB DEFAULT '[]'::jsonb,  -- 相关术语
    attributes JSONB DEFAULT '{}'::jsonb,     -- 扩展属性
    
    -- 状态
    is_active BOOLEAN DEFAULT TRUE,
    is_standard BOOLEAN DEFAULT FALSE,        -- 是否标准术语
    
    created_by INTEGER,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- ============================================
-- 4. 标签管理模块
-- ============================================

-- 标签分类表
CREATE TABLE IF NOT EXISTS tag_categories (
    id SERIAL PRIMARY KEY,
    code VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    color VARCHAR(20),                        -- 默认颜色
    icon VARCHAR(100),                        -- 图标
    sort_order INTEGER DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 标签表
CREATE TABLE IF NOT EXISTS tags (
    id SERIAL PRIMARY KEY,
    category_id INTEGER REFERENCES tag_categories(id),
    
    -- 标签信息
    code VARCHAR(100) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    color VARCHAR(20),
    icon VARCHAR(100),
    description TEXT,
    
    -- 适用范围
    applicable_to JSONB DEFAULT '[]'::jsonb,  -- ['patient', 'visit', 'chronic']
    
    -- 统计
    usage_count INTEGER DEFAULT 0,
    
    -- 状态
    is_active BOOLEAN DEFAULT TRUE,
    is_system BOOLEAN DEFAULT FALSE,          -- 系统标签不可删除
    
    created_by INTEGER,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 标签关联表 (通用)
CREATE TABLE IF NOT EXISTS entity_tags (
    id SERIAL PRIMARY KEY,
    tag_id INTEGER NOT NULL REFERENCES tags(id),
    entity_type VARCHAR(50) NOT NULL,         -- patient/visit/chronic_record/etc
    entity_id INTEGER NOT NULL,
    created_by INTEGER,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    UNIQUE(tag_id, entity_type, entity_id)
);

-- ============================================
-- 5. 科室与人员管理
-- ============================================

-- 科室表
CREATE TABLE IF NOT EXISTS departments (
    id SERIAL PRIMARY KEY,
    code VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    short_name VARCHAR(50),
    parent_id INTEGER REFERENCES departments(id),
    description TEXT,
    head_doctor_id INTEGER,
    contact_phone VARCHAR(20),
    location VARCHAR(200),
    sort_order INTEGER DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 医护人员表
CREATE TABLE IF NOT EXISTS medical_staff (
    id SERIAL PRIMARY KEY,
    user_id INTEGER REFERENCES users(id),
    
    -- 基本信息
    staff_no VARCHAR(50) UNIQUE NOT NULL,     -- 工号
    name VARCHAR(100) NOT NULL,
    gender VARCHAR(10),
    phone VARCHAR(20),
    email VARCHAR(100),
    
    -- 职业信息
    staff_type VARCHAR(50),                   -- doctor/nurse/pharmacist/technician/admin
    title VARCHAR(100),                       -- 职称
    department_id INTEGER REFERENCES departments(id),
    specialty VARCHAR(200),                   -- 专长
    
    -- 资质
    license_no VARCHAR(100),                  -- 执业证书编号
    qualifications JSONB DEFAULT '[]'::jsonb, -- 资质证书
    
    -- 状态
    status VARCHAR(20) DEFAULT 'active',      -- active/on_leave/resigned
    
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- ============================================
-- 6. 索引
-- ============================================

-- 患者表索引
CREATE INDEX IF NOT EXISTS idx_patients_patient_no ON patients(patient_no);
CREATE INDEX IF NOT EXISTS idx_patients_name ON patients(name);
CREATE INDEX IF NOT EXISTS idx_patients_phone ON patients(phone);
CREATE INDEX IF NOT EXISTS idx_patients_status ON patients(status);
CREATE INDEX IF NOT EXISTS idx_patients_risk_level ON patients(risk_level);

-- 就诊记录索引
CREATE INDEX IF NOT EXISTS idx_patient_visits_patient_id ON patient_visits(patient_id);
CREATE INDEX IF NOT EXISTS idx_patient_visits_visit_date ON patient_visits(visit_date);
CREATE INDEX IF NOT EXISTS idx_patient_visits_status ON patient_visits(status);

-- 慢病档案索引
CREATE INDEX IF NOT EXISTS idx_chronic_records_patient_id ON chronic_disease_records(patient_id);
CREATE INDEX IF NOT EXISTS idx_chronic_records_disease_type ON chronic_disease_records(disease_type_id);
CREATE INDEX IF NOT EXISTS idx_chronic_records_status ON chronic_disease_records(status);

-- 随访记录索引
CREATE INDEX IF NOT EXISTS idx_follow_up_records_patient_id ON follow_up_records(patient_id);
CREATE INDEX IF NOT EXISTS idx_follow_up_records_date ON follow_up_records(follow_up_date);

-- 监测数据索引
CREATE INDEX IF NOT EXISTS idx_monitoring_patient_id ON chronic_monitoring_data(patient_id);
CREATE INDEX IF NOT EXISTS idx_monitoring_type ON chronic_monitoring_data(monitoring_type);
CREATE INDEX IF NOT EXISTS idx_monitoring_date ON chronic_monitoring_data(recorded_at);

-- 术语索引
CREATE INDEX IF NOT EXISTS idx_terminologies_code ON terminologies(code);
CREATE INDEX IF NOT EXISTS idx_terminologies_name ON terminologies(name);
CREATE INDEX IF NOT EXISTS idx_terminologies_category ON terminologies(category_id);

-- 标签索引
CREATE INDEX IF NOT EXISTS idx_tags_code ON tags(code);
CREATE INDEX IF NOT EXISTS idx_tags_category ON tags(category_id);
CREATE INDEX IF NOT EXISTS idx_entity_tags_entity ON entity_tags(entity_type, entity_id);

-- ============================================
-- 7. 初始数据
-- ============================================

-- 术语分类初始数据
INSERT INTO terminology_categories (code, name, description, sort_order) VALUES
('diagnosis', '诊断术语', '疾病诊断相关术语', 1),
('symptom', '症状术语', '临床症状描述术语', 2),
('examination', '检查术语', '医学检查相关术语', 3),
('medication', '药物术语', '药物名称及分类术语', 4),
('operation', '手术术语', '手术操作相关术语', 5),
('nursing', '护理术语', '护理相关术语', 6)
ON CONFLICT (code) DO NOTHING;

-- 标签分类初始数据
INSERT INTO tag_categories (code, name, description, color, sort_order) VALUES
('patient_status', '患者状态', '患者状态标签', '#3b82f6', 1),
('chronic_disease', '慢病类型', '慢性疾病分类标签', '#10b981', 2),
('risk_level', '风险等级', '患者风险等级标签', '#f59e0b', 3),
('care_group', '护理分组', '护理分组标签', '#8b5cf6', 4),
('custom', '自定义标签', '用户自定义标签', '#6b7280', 99)
ON CONFLICT (code) DO NOTHING;

-- 系统标签初始数据
INSERT INTO tags (category_id, code, name, color, description, applicable_to, is_system) VALUES
((SELECT id FROM tag_categories WHERE code = 'patient_status'), 'status_new', '新患者', '#3b82f6', '新登记患者', '["patient"]', true),
((SELECT id FROM tag_categories WHERE code = 'patient_status'), 'status_following', '随访中', '#10b981', '正在随访管理的患者', '["patient"]', true),
((SELECT id FROM tag_categories WHERE code = 'patient_status'), 'status_hospitalized', '住院中', '#f59e0b', '当前住院患者', '["patient"]', true),
((SELECT id FROM tag_categories WHERE code = 'patient_status'), 'status_discharged', '已出院', '#6b7280', '已出院患者', '["patient"]', true),
((SELECT id FROM tag_categories WHERE code = 'risk_level'), 'risk_low', '低风险', '#10b981', '低风险患者', '["patient"]', true),
((SELECT id FROM tag_categories WHERE code = 'risk_level'), 'risk_medium', '中风险', '#f59e0b', '中等风险患者', '["patient"]', true),
((SELECT id FROM tag_categories WHERE code = 'risk_level'), 'risk_high', '高风险', '#ef4444', '高风险患者', '["patient"]', true),
((SELECT id FROM tag_categories WHERE code = 'risk_level'), 'risk_critical', '危重', '#dc2626', '危重患者', '["patient"]', true),
((SELECT id FROM tag_categories WHERE code = 'chronic_disease'), 'chronic_hypertension', '高血压', '#3b82f6', '高血压患者', '["patient", "chronic_record"]', true),
((SELECT id FROM tag_categories WHERE code = 'chronic_disease'), 'chronic_diabetes', '糖尿病', '#10b981', '糖尿病患者', '["patient", "chronic_record"]', true),
((SELECT id FROM tag_categories WHERE code = 'chronic_disease'), 'chronic_heart', '心脏病', '#ef4444', '心脏病患者', '["patient", "chronic_record"]', true)
ON CONFLICT (code) DO NOTHING;

-- 科室初始数据
INSERT INTO departments (code, name, short_name, description, sort_order) VALUES
('dept_internal', '内科', '内科', '内科科室', 1),
('dept_surgery', '外科', '外科', '外科科室', 2),
('dept_cardiology', '心内科', '心内科', '心血管内科', 3),
('dept_endocrine', '内分泌科', '内分泌', '内分泌代谢科', 4),
('dept_respiratory', '呼吸内科', '呼吸科', '呼吸内科', 5),
('dept_neurology', '神经内科', '神经科', '神经内科', 6),
('dept_general', '全科', '全科', '全科医学科', 7),
('dept_community', '社区健康', '社区', '社区健康服务中心', 8)
ON CONFLICT (code) DO NOTHING;

-- 创建更新时间触发器函数
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- 为需要的表添加更新时间触发器
DO $$
DECLARE
    t text;
BEGIN
    FOR t IN SELECT unnest(ARRAY['patients', 'patient_visits', 'chronic_disease_records', 
                                  'terminologies', 'tags', 'departments', 'medical_staff'])
    LOOP
        EXECUTE format('DROP TRIGGER IF EXISTS update_%s_updated_at ON %s', t, t);
        EXECUTE format('CREATE TRIGGER update_%s_updated_at BEFORE UPDATE ON %s 
                        FOR EACH ROW EXECUTE FUNCTION update_updated_at_column()', t, t);
    END LOOP;
END;
$$;
