-- 专病管理模块数据库表
-- 创建时间: 2024-01-01

-- 1. 专病类型配置表
CREATE TABLE IF NOT EXISTS special_disease_types (
    id BIGSERIAL PRIMARY KEY,
    disease_code VARCHAR(50) UNIQUE NOT NULL,
    disease_name VARCHAR(100) NOT NULL,
    icd10_codes TEXT,
    category VARCHAR(50),
    description TEXT,
    inclusion_criteria TEXT,
    exclusion_criteria TEXT,
    assessment_template JSONB,
    core_indicators JSONB,
    follow_up_template_id BIGINT,
    risk_assessment_rules JSONB,
    management_guidelines TEXT,
    icon VARCHAR(100),
    color VARCHAR(20),
    sort_order INTEGER DEFAULT 0,
    status VARCHAR(20) DEFAULT 'active',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE special_disease_types IS '专病类型配置表';
COMMENT ON COLUMN special_disease_types.disease_code IS '专病编码';
COMMENT ON COLUMN special_disease_types.disease_name IS '专病名称';
COMMENT ON COLUMN special_disease_types.icd10_codes IS '关联ICD-10编码(JSON数组)';
COMMENT ON COLUMN special_disease_types.category IS '疾病分类';
COMMENT ON COLUMN special_disease_types.description IS '疾病描述';
COMMENT ON COLUMN special_disease_types.inclusion_criteria IS '纳入标准';
COMMENT ON COLUMN special_disease_types.exclusion_criteria IS '排除标准';
COMMENT ON COLUMN special_disease_types.assessment_template IS '评估量表模板(JSON)';
COMMENT ON COLUMN special_disease_types.core_indicators IS '核心监测指标配置(JSON)';
COMMENT ON COLUMN special_disease_types.follow_up_template_id IS '默认随访模板ID';
COMMENT ON COLUMN special_disease_types.risk_assessment_rules IS '风险评估规则(JSON)';
COMMENT ON COLUMN special_disease_types.management_guidelines IS '管理指南';

-- 2. 专病档案表
CREATE TABLE IF NOT EXISTS special_disease_records (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    patient_name VARCHAR(100),
    patient_no VARCHAR(50),
    disease_type_id BIGINT NOT NULL,
    disease_code VARCHAR(50),
    disease_name VARCHAR(100),
    diagnosis_date DATE,
    diagnosis_hospital VARCHAR(200),
    diagnosis_doctor VARCHAR(100),
    icd_code VARCHAR(20),
    severity VARCHAR(20),
    risk_level VARCHAR(20),
    stage VARCHAR(50),
    complications TEXT,
    management_plan TEXT,
    target_values JSONB,
    follow_up_frequency INT DEFAULT 30,
    next_follow_up DATE,
    last_assessment_date DATE,
    assessment_score INT,
    status VARCHAR(20) DEFAULT 'active',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_special_disease_type FOREIGN KEY (disease_type_id) REFERENCES special_disease_types(id)
);

COMMENT ON TABLE special_disease_records IS '专病档案表';
COMMENT ON COLUMN special_disease_records.severity IS '严重程度: mild/moderate/severe';
COMMENT ON COLUMN special_disease_records.risk_level IS '风险等级: low/medium/high/very_high';
COMMENT ON COLUMN special_disease_records.stage IS '疾病分期';
COMMENT ON COLUMN special_disease_records.complications IS '并发症(JSON数组)';
COMMENT ON COLUMN special_disease_records.target_values IS '目标值配置(JSON)';

-- 创建索引
CREATE INDEX idx_special_disease_records_patient_id ON special_disease_records(patient_id);
CREATE INDEX idx_special_disease_records_disease_type_id ON special_disease_records(disease_type_id);
CREATE INDEX idx_special_disease_records_status ON special_disease_records(status);
CREATE INDEX idx_special_disease_records_next_follow_up ON special_disease_records(next_follow_up);

-- 3. 专病评估记录表
CREATE TABLE IF NOT EXISTS special_disease_assessments (
    id BIGSERIAL PRIMARY KEY,
    record_id BIGINT NOT NULL,
    patient_id BIGINT NOT NULL,
    disease_type_id BIGINT NOT NULL,
    assessment_type VARCHAR(50),
    assessment_date DATE NOT NULL,
    assessor_id BIGINT,
    assessor_name VARCHAR(100),
    items JSONB,
    total_score INT,
    risk_level VARCHAR(20),
    recommendations TEXT,
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_assessment_record FOREIGN KEY (record_id) REFERENCES special_disease_records(id),
    CONSTRAINT fk_assessment_disease_type FOREIGN KEY (disease_type_id) REFERENCES special_disease_types(id)
);

COMMENT ON TABLE special_disease_assessments IS '专病评估记录表';
COMMENT ON COLUMN special_disease_assessments.assessment_type IS '评估类型';
COMMENT ON COLUMN special_disease_assessments.items IS '评估项目详情(JSON)';
COMMENT ON COLUMN special_disease_assessments.total_score IS '总分';
COMMENT ON COLUMN special_disease_assessments.risk_level IS '风险等级';

-- 创建索引
CREATE INDEX idx_special_disease_assessments_record_id ON special_disease_assessments(record_id);
CREATE INDEX idx_special_disease_assessments_patient_id ON special_disease_assessments(patient_id);
CREATE INDEX idx_special_disease_assessments_date ON special_disease_assessments(assessment_date);

-- 4. 专病指标监测表
CREATE TABLE IF NOT EXISTS special_disease_indicators (
    id BIGSERIAL PRIMARY KEY,
    record_id BIGINT NOT NULL,
    patient_id BIGINT NOT NULL,
    disease_type_id BIGINT NOT NULL,
    indicator_code VARCHAR(50) NOT NULL,
    indicator_name VARCHAR(100),
    indicator_value DECIMAL(10,2),
    unit VARCHAR(20),
    measure_date TIMESTAMP,
    measure_method VARCHAR(50),
    is_abnormal BOOLEAN,
    reference_range VARCHAR(100),
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_indicator_record FOREIGN KEY (record_id) REFERENCES special_disease_records(id),
    CONSTRAINT fk_indicator_disease_type FOREIGN KEY (disease_type_id) REFERENCES special_disease_types(id)
);

COMMENT ON TABLE special_disease_indicators IS '专病指标监测表';
COMMENT ON COLUMN special_disease_indicators.indicator_code IS '指标编码';
COMMENT ON COLUMN special_disease_indicators.indicator_name IS '指标名称';
COMMENT ON COLUMN special_disease_indicators.indicator_value IS '指标值';
COMMENT ON COLUMN special_disease_indicators.is_abnormal IS '是否异常';

-- 创建索引
CREATE INDEX idx_special_disease_indicators_record_id ON special_disease_indicators(record_id);
CREATE INDEX idx_special_disease_indicators_patient_id ON special_disease_indicators(patient_id);
CREATE INDEX idx_special_disease_indicators_code ON special_disease_indicators(indicator_code);
CREATE INDEX idx_special_disease_indicators_date ON special_disease_indicators(measure_date);

-- 5. 专病随访模板表
CREATE TABLE IF NOT EXISTS special_disease_follow_templates (
    id BIGSERIAL PRIMARY KEY,
    disease_type_id BIGINT,
    template_name VARCHAR(100) NOT NULL,
    template_code VARCHAR(50),
    description TEXT,
    follow_up_items JSONB,
    frequency_days INT DEFAULT 30,
    applicable_stages TEXT,
    applicable_risk_levels TEXT,
    status VARCHAR(20) DEFAULT 'active',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_template_disease_type FOREIGN KEY (disease_type_id) REFERENCES special_disease_types(id)
);

COMMENT ON TABLE special_disease_follow_templates IS '专病随访模板表';
COMMENT ON COLUMN special_disease_follow_templates.follow_up_items IS '随访项目配置(JSON)';
COMMENT ON COLUMN special_disease_follow_templates.applicable_stages IS '适用分期';
COMMENT ON COLUMN special_disease_follow_templates.applicable_risk_levels IS '适用风险等级';

-- ============================================
-- 预置专病类型数据
-- ============================================

-- 1. 糖尿病
INSERT INTO special_disease_types (
    disease_code, disease_name, icd10_codes, category, description,
    inclusion_criteria, exclusion_criteria, assessment_template, core_indicators,
    management_guidelines, icon, color, sort_order, status
) VALUES (
    'DIABETES',
    '2型糖尿病',
    '["E11", "E11.0", "E11.1", "E11.2", "E11.3", "E11.4", "E11.5", "E11.6", "E11.7", "E11.8", "E11.9"]',
    'metabolic',
    '2型糖尿病是一种慢性代谢性疾病，以高血糖为主要特征，由胰岛素抵抗和胰岛素分泌不足引起。',
    '1. 空腹血糖≥7.0mmol/L\n2. OGTT 2小时血糖≥11.1mmol/L\n3. HbA1c≥6.5%\n4. 典型症状+随机血糖≥11.1mmol/L',
    '1. 妊娠期糖尿病\n2. 继发性糖尿病\n3. 1型糖尿病',
    '[
        {
            "code": "COMPLICATION_SCREENING",
            "name": "糖尿病并发症筛查",
            "items": [
                {"code": "RETINOPATHY", "name": "视网膜病变筛查", "type": "select", "options": ["正常", "轻度非增殖期", "中度非增殖期", "重度非增殖期", "增殖期"], "score": [0, 1, 2, 3, 4]},
                {"code": "NEPHROPATHY", "name": "肾病筛查(尿微量白蛋白)", "type": "select", "options": ["正常(<30)", "微量白蛋白尿(30-300)", "大量白蛋白尿(>300)"], "score": [0, 1, 2]},
                {"code": "NEUROPATHY", "name": "周围神经病变", "type": "select", "options": ["无", "轻度", "中度", "重度"], "score": [0, 1, 2, 3]},
                {"code": "FOOT_EXAM", "name": "足部检查", "type": "select", "options": ["正常", "低危", "中危", "高危"], "score": [0, 1, 2, 3]},
                {"code": "CARDIOVASCULAR", "name": "心血管评估", "type": "select", "options": ["正常", "低危", "中危", "高危"], "score": [0, 1, 2, 3]}
            ]
        }
    ]',
    '[
        {"code": "FPG", "name": "空腹血糖", "unit": "mmol/L", "normalRange": "4.4-7.0", "targetRange": "4.4-7.0"},
        {"code": "2HPG", "name": "餐后2小时血糖", "unit": "mmol/L", "normalRange": "<10.0", "targetRange": "<10.0"},
        {"code": "HBA1C", "name": "糖化血红蛋白", "unit": "%", "normalRange": "<7.0", "targetRange": "<7.0"},
        {"code": "BMI", "name": "体质指数", "unit": "kg/m²", "normalRange": "18.5-24", "targetRange": "<24"},
        {"code": "BP_SYSTOLIC", "name": "收缩压", "unit": "mmHg", "normalRange": "<130", "targetRange": "<130"},
        {"code": "BP_DIASTOLIC", "name": "舒张压", "unit": "mmHg", "normalRange": "<80", "targetRange": "<80"},
        {"code": "LDL_C", "name": "低密度脂蛋白", "unit": "mmol/L", "normalRange": "<2.6", "targetRange": "<2.6"},
        {"code": "EGFR", "name": "肾小球滤过率", "unit": "ml/min", "normalRange": "≥90", "targetRange": "≥60"}
    ]',
    '1. 生活方式干预：饮食控制、规律运动\n2. 血糖监测：定期监测血糖\n3. 药物治疗：口服降糖药或胰岛素\n4. 并发症筛查：每年进行眼底、肾脏、神经检查\n5. 健康教育：糖尿病自我管理培训',
    'diabetes',
    '#E74C3C',
    1,
    'active'
);

-- 2. 高血压
INSERT INTO special_disease_types (
    disease_code, disease_name, icd10_codes, category, description,
    inclusion_criteria, exclusion_criteria, assessment_template, core_indicators,
    management_guidelines, icon, color, sort_order, status
) VALUES (
    'HYPERTENSION',
    '原发性高血压',
    '["I10", "I11", "I12", "I13", "I15"]',
    'cardiovascular',
    '原发性高血压是以血压升高为主要临床表现的综合征，是多种心脑血管疾病的重要危险因素。',
    '1. 收缩压≥140mmHg和/或舒张压≥90mmHg\n2. 非同日3次测量血压升高\n3. 排除继发性高血压',
    '1. 继发性高血压\n2. 白大衣高血压\n3. 妊娠期高血压',
    '[
        {
            "code": "CARDIOVASCULAR_RISK",
            "name": "心血管风险评估",
            "items": [
                {"code": "BP_LEVEL", "name": "血压分级", "type": "select", "options": ["正常高值", "1级高血压", "2级高血压", "3级高血压"], "score": [0, 1, 2, 3]},
                {"code": "RISK_FACTORS", "name": "危险因素", "type": "multi", "options": ["年龄>55岁", "吸烟", "血脂异常", "早发心血管病家族史", "肥胖", "缺乏体力活动"], "score": [1, 1, 1, 1, 1, 1]},
                {"code": "TARGET_DAMAGE", "name": "靶器官损害", "type": "multi", "options": ["左心室肥厚", "颈动脉斑块", "肾功能受损", "视网膜病变"], "score": [2, 2, 2, 2]},
                {"code": "CLINICAL_DISEASE", "name": "临床疾病", "type": "multi", "options": ["脑血管病", "心脏病", "肾脏病", "外周血管病"], "score": [3, 3, 3, 3]}
            ]
        }
    ]',
    '[
        {"code": "BP_SYSTOLIC", "name": "收缩压", "unit": "mmHg", "normalRange": "<140", "targetRange": "<130"},
        {"code": "BP_DIASTOLIC", "name": "舒张压", "unit": "mmHg", "normalRange": "<90", "targetRange": "<80"},
        {"code": "HEART_RATE", "name": "心率", "unit": "次/分", "normalRange": "60-100", "targetRange": "60-80"},
        {"code": "BMI", "name": "体质指数", "unit": "kg/m²", "normalRange": "18.5-24", "targetRange": "<24"},
        {"code": "TC", "name": "总胆固醇", "unit": "mmol/L", "normalRange": "<5.2", "targetRange": "<5.2"},
        {"code": "LDL_C", "name": "低密度脂蛋白", "unit": "mmol/L", "normalRange": "<3.4", "targetRange": "<2.6"},
        {"code": "CREATININE", "name": "血肌酐", "unit": "μmol/L", "normalRange": "44-133", "targetRange": "44-133"},
        {"code": "URIC_ACID", "name": "尿酸", "unit": "μmol/L", "normalRange": "150-420", "targetRange": "<420"}
    ]',
    '1. 生活方式干预：限盐、控制体重、戒烟限酒、适量运动\n2. 规律服药：按时服用降压药物\n3. 血压监测：家庭血压监测\n4. 定期随访：定期复查血压、心电图、肾功能等\n5. 并发症预防：控制血压达标，预防心脑血管并发症',
    'hypertension',
    '#3498DB',
    2,
    'active'
);

-- 3. 冠心病
INSERT INTO special_disease_types (
    disease_code, disease_name, icd10_codes, category, description,
    inclusion_criteria, exclusion_criteria, assessment_template, core_indicators,
    management_guidelines, icon, color, sort_order, status
) VALUES (
    'CHD',
    '冠状动脉粥样硬化性心脏病',
    '["I20", "I21", "I22", "I23", "I24", "I25"]',
    'cardiovascular',
    '冠心病是由于冠状动脉粥样硬化使血管腔狭窄或阻塞，导致心肌缺血、缺氧而引起的心脏病。',
    '1. 典型心绞痛症状\n2. 心肌缺血客观证据（心电图、运动试验等）\n3. 冠状动脉造影显示≥50%狭窄',
    '1. 非心脏性胸痛\n2. 其他原因所致胸痛',
    '[
        {
            "code": "GRACE_RISK",
            "name": "GRACE风险评分",
            "items": [
                {"code": "AGE", "name": "年龄", "type": "select", "options": ["<40岁", "40-49岁", "50-59岁", "60-69岁", "70-79岁", "≥80岁"], "score": [0, 18, 36, 55, 73, 91]},
                {"code": "HEART_RATE", "name": "入院心率", "type": "select", "options": ["<50", "50-69", "70-89", "90-109", "110-149", "≥150"], "score": [0, 3, 9, 15, 24, 39]},
                {"code": "SYSTOLIC_BP", "name": "入院收缩压", "type": "select", "options": ["<80", "80-99", "100-119", "120-139", "140-159", "160-199", "≥200"], "score": [63, 58, 53, 48, 43, 31, 24]},
                {"code": "CREATININE", "name": "血肌酐", "type": "select", "options": ["0-0.39", "0.4-0.79", "0.8-1.19", "1.2-1.59", "1.6-1.99", "2.0-3.99", "≥4.0"], "score": [1, 4, 7, 10, 13, 21, 28]},
                {"code": "KILLIP_CLASS", "name": "Killip分级", "type": "select", "options": ["I级", "II级", "III级", "IV级"], "score": [0, 21, 43, 64]},
                {"code": "CARDIAC_ARREST", "name": "入院时心脏骤停", "type": "select", "options": ["否", "是"], "score": [0, 43]},
                {"code": "ST_CHANGE", "name": "ST段改变", "type": "select", "options": ["否", "是"], "score": [0, 30]},
                {"code": "TROPONIN", "name": "心肌标志物升高", "type": "select", "options": ["否", "是"], "score": [0, 15]}
            ]
        }
    ]',
    '[
        {"code": "BP_SYSTOLIC", "name": "收缩压", "unit": "mmHg", "normalRange": "<140", "targetRange": "<130"},
        {"code": "BP_DIASTOLIC", "name": "舒张压", "unit": "mmHg", "normalRange": "<90", "targetRange": "<80"},
        {"code": "HEART_RATE", "name": "心率", "unit": "次/分", "normalRange": "60-100", "targetRange": "55-60"},
        {"code": "TC", "name": "总胆固醇", "unit": "mmol/L", "normalRange": "<5.2", "targetRange": "<4.5"},
        {"code": "LDL_C", "name": "低密度脂蛋白", "unit": "mmol/L", "normalRange": "<3.4", "targetRange": "<1.8"},
        {"code": "HDL_C", "name": "高密度脂蛋白", "unit": "mmol/L", "normalRange": ">1.0", "targetRange": ">1.0"},
        {"code": "TG", "name": "甘油三酯", "unit": "mmol/L", "normalRange": "<1.7", "targetRange": "<1.7"},
        {"code": "GLUCOSE", "name": "空腹血糖", "unit": "mmol/L", "normalRange": "3.9-6.1", "targetRange": "<6.1"}
    ]',
    '1. 药物治疗：抗血小板、他汀类、β受体阻滞剂、ACEI/ARB等\n2. 冠脉介入治疗：必要时行PCI术\n3. 生活方式干预：戒烟、控制体重、适量运动\n4. 定期随访：心电图、心脏超声、血脂等检查\n5. 心脏康复：运动训练、健康教育',
    'heart',
    '#9B59B6',
    3,
    'active'
);

-- 4. 脑卒中
INSERT INTO special_disease_types (
    disease_code, disease_name, icd10_codes, category, description,
    inclusion_criteria, exclusion_criteria, assessment_template, core_indicators,
    management_guidelines, icon, color, sort_order, status
) VALUES (
    'STROKE',
    '脑卒中',
    '["I60", "I61", "I62", "I63", "I64", "I65", "I66", "I67", "I68", "I69"]',
    'cerebrovascular',
    '脑卒中是由于脑血管突然破裂或阻塞导致脑组织损伤的一组疾病，包括缺血性卒中和出血性卒中。',
    '1. 急性起病的神经功能缺损\n2. 影像学证实脑梗死或脑出血\n3. 排除其他原因所致神经功能缺损',
    '1. 短暂性脑缺血发作(TIA)\n2. 其他原因所致神经功能缺损',
    '[
        {
            "code": "NIHSS_SCORE",
            "name": "NIHSS卒中量表",
            "items": [
                {"code": "CONSCIOUSNESS", "name": "意识水平", "type": "select", "options": ["清醒(0)", "嗜睡(1)", "昏睡(2)", "昏迷(3)"], "score": [0, 1, 2, 3]},
                {"code": "GAZE", "name": "凝视", "type": "select", "options": ["正常(0)", "部分凝视麻痹(1)", "强迫偏斜(2)"], "score": [0, 1, 2]},
                {"code": "VISUAL", "name": "视野", "type": "select", "options": ["正常(0)", "部分偏盲(1)", "完全偏盲(2)", "双侧偏盲(3)"], "score": [0, 1, 2, 3]},
                {"code": "FACIAL_PALSY", "name": "面瘫", "type": "select", "options": ["正常(0)", "轻微(1)", "部分(2)", "完全(3)"], "score": [0, 1, 2, 3]},
                {"code": "MOTOR_ARM_L", "name": "左上肢运动", "type": "select", "options": ["正常(0)", "轻微(1)", "部分(2)", "严重(3)", "完全(4)"], "score": [0, 1, 2, 3, 4]},
                {"code": "MOTOR_ARM_R", "name": "右上肢运动", "type": "select", "options": ["正常(0)", "轻微(1)", "部分(2)", "严重(3)", "完全(4)"], "score": [0, 1, 2, 3, 4]},
                {"code": "MOTOR_LEG_L", "name": "左下肢运动", "type": "select", "options": ["正常(0)", "轻微(1)", "部分(2)", "严重(3)", "完全(4)"], "score": [0, 1, 2, 3, 4]},
                {"code": "MOTOR_LEG_R", "name": "右下肢运动", "type": "select", "options": ["正常(0)", "轻微(1)", "部分(2)", "严重(3)", "完全(4)"], "score": [0, 1, 2, 3, 4]},
                {"code": "LIMB_ATAXIA", "name": "肢体共济失调", "type": "select", "options": ["无(0)", "单侧(1)", "双侧(2)"], "score": [0, 1, 2]},
                {"code": "SENSORY", "name": "感觉", "type": "select", "options": ["正常(0)", "轻微(1)", "中度(2)", "重度(3)"], "score": [0, 1, 2, 3]},
                {"code": "LANGUAGE", "name": "语言", "type": "select", "options": ["正常(0)", "轻度(1)", "中度(2)", "重度(3)"], "score": [0, 1, 2, 3]},
                {"code": "DYSPHAGIA", "name": "构音障碍", "type": "select", "options": ["正常(0)", "轻度(1)", "中度(2)", "重度(3)"], "score": [0, 1, 2, 3]},
                {"code": "EXTINCTION", "name": "忽视", "type": "select", "options": ["无(0)", "轻度(1)", "重度(2)"], "score": [0, 1, 2]}
            ]
        }
    ]',
    '[
        {"code": "BP_SYSTOLIC", "name": "收缩压", "unit": "mmHg", "normalRange": "<140", "targetRange": "<130"},
        {"code": "BP_DIASTOLIC", "name": "舒张压", "unit": "mmHg", "normalRange": "<90", "targetRange": "<80"},
        {"code": "GLUCOSE", "name": "空腹血糖", "unit": "mmol/L", "normalRange": "3.9-6.1", "targetRange": "<6.1"},
        {"code": "HBA1C", "name": "糖化血红蛋白", "unit": "%", "normalRange": "<7.0", "targetRange": "<7.0"},
        {"code": "TC", "name": "总胆固醇", "unit": "mmol/L", "normalRange": "<5.2", "targetRange": "<4.5"},
        {"code": "LDL_C", "name": "低密度脂蛋白", "unit": "mmol/L", "normalRange": "<3.4", "targetRange": "<1.8"},
        {"code": "INR", "name": "INR(房颤患者)", "unit": "", "normalRange": "2.0-3.0", "targetRange": "2.0-3.0"}
    ]',
    '1. 二级预防：抗血小板或抗凝治疗\n2. 危险因素控制：血压、血糖、血脂达标\n3. 康复治疗：肢体康复、言语康复\n4. 定期随访：复查血管情况、调整用药\n5. 生活方式干预：戒烟、限酒、控制体重',
    'brain',
    '#1ABC9C',
    4,
    'active'
);

-- 5. 慢阻肺
INSERT INTO special_disease_types (
    disease_code, disease_name, icd10_codes, category, description,
    inclusion_criteria, exclusion_criteria, assessment_template, core_indicators,
    management_guidelines, icon, color, sort_order, status
) VALUES (
    'COPD',
    '慢性阻塞性肺疾病',
    '["J41", "J42", "J43", "J44"]',
    'respiratory',
    '慢阻肺是一种常见的、可预防和可治疗的疾病，以持续气流受限为特征，通常与暴露于有害颗粒或气体有关。',
    '1. 吸烟史或职业暴露史\n2. 慢性咳嗽、咳痰、呼吸困难\n3. 肺功能检查：使用支气管扩张剂后FEV1/FVC<70%',
    '1. 哮喘\n2. 支气管扩张症\n3. 肺结核后遗症',
    '[
        {
            "code": "CAT_SCORE",
            "name": "CAT评分",
            "items": [
                {"code": "COUGH", "name": "咳嗽", "type": "scale", "min": 0, "max": 5, "description": "0=从不，5=总是"},
                {"code": "PHLEGM", "name": "咳痰", "type": "scale", "min": 0, "max": 5, "description": "0=从不，5=总是"},
                {"code": "CHEST_TIGHT", "name": "胸闷", "type": "scale", "min": 0, "max": 5, "description": "0=从不，5=总是"},
                {"code": "BREATHLESS", "name": "爬坡或上楼时气喘", "type": "scale", "min": 0, "max": 5, "description": "0=从不，5=非常严重"},
                {"code": "HOME_ACTIVITY", "name": "在家活动受限", "type": "scale", "min": 0, "max": 5, "description": "0=不受限，5=非常受限"},
                {"code": "GO_OUT", "name": "外出活动信心", "type": "scale", "min": 0, "max": 5, "description": "0=有信心，5=无信心"},
                {"code": "SLEEP", "name": "睡眠质量", "type": "scale", "min": 0, "max": 5, "description": "0=睡眠好，5=睡眠差"},
                {"code": "ENERGY", "name": "精力", "type": "scale", "min": 0, "max": 5, "description": "0=精力充沛，5=无精力"}
            ]
        },
        {
            "code": "MMRC_SCORE",
            "name": "mMRC呼吸困难评分",
            "items": [
                {"code": "BREATHLESS_LEVEL", "name": "呼吸困难程度", "type": "select", "options": ["0级：仅在剧烈运动时呼吸困难", "1级：快走或爬小坡时呼吸困难", "2级：与同龄人相比走得慢，或需要停下喘气", "3级：走100米需要停下喘气", "4级：穿脱衣服都感到呼吸困难"], "score": [0, 1, 2, 3, 4]}
            ]
        }
    ]',
    '[
        {"code": "FEV1", "name": "FEV1", "unit": "L", "normalRange": ">80%预计值", "targetRange": ">50%预计值"},
        {"code": "FEV1_FVC", "name": "FEV1/FVC", "unit": "%", "normalRange": ">70", "targetRange": ">70"},
        {"code": "SPO2", "name": "血氧饱和度", "unit": "%", "normalRange": "≥95", "targetRange": "≥92"},
        {"code": "BMI", "name": "体质指数", "unit": "kg/m²", "normalRange": "18.5-24", "targetRange": "21-25"},
        {"code": "6MWT", "name": "6分钟步行距离", "unit": "m", "normalRange": ">400", "targetRange": ">350"},
        {"code": "EXACERBATION", "name": "年急性加重次数", "unit": "次/年", "normalRange": "<2", "targetRange": "<2"}
    ]',
    '1. 戒烟：最重要的干预措施\n2. 药物治疗：支气管扩张剂、吸入糖皮质激素\n3. 肺康复：运动训练、呼吸训练\n4. 氧疗：必要时长期家庭氧疗\n5. 疫苗接种：流感疫苗、肺炎疫苗\n6. 定期随访：肺功能监测、症状评估',
    'lungs',
    '#F39C12',
    5,
    'active'
);

-- ============================================
-- 预置随访模板数据
-- ============================================

-- 糖尿病随访模板
INSERT INTO special_disease_follow_templates (
    disease_type_id, template_name, template_code, description,
    follow_up_items, frequency_days, applicable_stages, applicable_risk_levels, status
) VALUES (
    1,
    '糖尿病标准随访模板',
    'DIABETES_STANDARD',
    '2型糖尿病标准随访模板，适用于所有糖尿病患者',
    '[
        {"category": "症状询问", "items": ["多饮、多尿、多食症状", "低血糖症状", "视力变化", "手足麻木"]},
        {"category": "体格检查", "items": ["血压", "体重", "BMI", "足部检查"]},
        {"category": "辅助检查", "items": ["空腹血糖", "餐后血糖", "糖化血红蛋白", "血脂", "肾功能"]},
        {"category": "用药情况", "items": ["降糖药物依从性", "药物不良反应", "胰岛素注射情况"]},
        {"category": "生活方式", "items": ["饮食控制", "运动情况", "吸烟饮酒"]},
        {"category": "健康教育", "items": ["血糖监测方法", "低血糖预防", "并发症预防"]}
    ]',
    30,
    '所有分期',
    '所有风险等级',
    'active'
);

-- 高血压随访模板
INSERT INTO special_disease_follow_templates (
    disease_type_id, template_name, template_code, description,
    follow_up_items, frequency_days, applicable_stages, applicable_risk_levels, status
) VALUES (
    2,
    '高血压标准随访模板',
    'HYPERTENSION_STANDARD',
    '原发性高血压标准随访模板',
    '[
        {"category": "症状询问", "items": ["头晕、头痛", "心悸、胸闷", "视力变化", "肢体麻木"]},
        {"category": "体格检查", "items": ["血压测量(双侧)", "心率", "体重", "BMI"]},
        {"category": "辅助检查", "items": ["心电图", "血脂", "肾功能", "尿常规"]},
        {"category": "用药情况", "items": ["降压药物依从性", "药物不良反应", "血压控制情况"]},
        {"category": "生活方式", "items": ["钠盐摄入", "运动情况", "吸烟饮酒", "精神压力"]},
        {"category": "健康教育", "items": ["血压监测方法", "生活方式指导", "并发症预防"]}
    ]',
    30,
    '所有分期',
    '所有风险等级',
    'active'
);
