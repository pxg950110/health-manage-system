-- ============================================================================
-- 疾病数据中心 - 完整初始化SQL脚本
-- Disease Data Center - Complete Initialization Script
-- 执行方式：在PostgreSQL客户端或命令行工具中直接执行此脚本
-- 或者使用：psql -h host.docker.internal -p 5432 -U postgres -d postgres -f disease-data-center-init.sql
-- ============================================================================

-- 步骤1: 扩展disease_types表
-- ============================================================================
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

CREATE INDEX IF NOT EXISTS idx_disease_types_icd_code ON disease_types(icd_code);

-- 步骤2: 创建9个新表
-- ============================================================================

-- 症状库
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
COMMENT ON COLUMN symptoms.category IS '症状分类';
COMMENT ON COLUMN symptoms.body_part IS '部位';

CREATE INDEX IF NOT EXISTS idx_symptoms_name ON symptoms(name);
CREATE INDEX IF NOT EXISTS idx_symptoms_category ON symptoms(category);
CREATE INDEX IF NOT EXISTS idx_symptoms_body_part ON symptoms(body_part);

-- 药品库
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

CREATE INDEX IF NOT EXISTS idx_medications_name ON medications(name);
CREATE INDEX IF NOT EXISTS idx_medications_category ON medications(category);
CREATE INDEX IF NOT EXISTS idx_medications_generic_name ON medications(generic_name);
CREATE INDEX IF NOT EXISTS idx_medications_is_active ON medications(is_active);

-- 检查项目库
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

CREATE INDEX IF NOT EXISTS idx_lab_tests_name ON lab_tests(name);
CREATE INDEX IF NOT EXISTS idx_lab_tests_code ON lab_tests(code);
CREATE INDEX IF NOT EXISTS idx_lab_tests_category ON lab_tests(category);
CREATE INDEX IF NOT EXISTS idx_lab_tests_is_active ON lab_tests(is_active);

-- 健康指标标准库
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

CREATE INDEX IF NOT EXISTS idx_health_indicator_standards_name ON health_indicator_standards(indicator_name);
CREATE INDEX IF NOT EXISTS idx_health_indicator_standards_code ON health_indicator_standards(indicator_code);
CREATE INDEX IF NOT EXISTS idx_health_indicator_standards_category ON health_indicator_standards(category);

-- 疾病-药品关系表
CREATE TABLE IF NOT EXISTS disease_medications (
    id SERIAL PRIMARY KEY,
    disease_id INTEGER NOT NULL,
    medication_id INTEGER NOT NULL,
    usage_type VARCHAR(50) NOT NULL,
    dosage_guidance TEXT,
    duration_guidance TEXT,
    notes TEXT,
    is_standard_protocol BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(disease_id, medication_id, usage_type)
);

ALTER TABLE disease_medications
    ADD CONSTRAINT fk_disease_medications_disease
        FOREIGN KEY (disease_id) REFERENCES disease_types(id) ON DELETE CASCADE,
    ADD CONSTRAINT fk_disease_medications_medication
        FOREIGN KEY (medication_id) REFERENCES medications(id) ON DELETE CASCADE;

CREATE INDEX IF NOT EXISTS idx_disease_medications_disease_id ON disease_medications(disease_id);
CREATE INDEX IF NOT EXISTS idx_disease_medications_medication_id ON disease_medications(medication_id);

-- 疾病-检查关系表
CREATE TABLE IF NOT EXISTS disease_lab_tests (
    id SERIAL PRIMARY KEY,
    disease_id INTEGER NOT NULL,
    lab_test_id INTEGER NOT NULL,
    test_purpose VARCHAR(50) NOT NULL,
    importance INTEGER DEFAULT 1,
    frequency_recommendation TEXT,
    notes TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(disease_id, lab_test_id, test_purpose)
);

ALTER TABLE disease_lab_tests
    ADD CONSTRAINT fk_disease_lab_tests_disease
        FOREIGN KEY (disease_id) REFERENCES disease_types(id) ON DELETE CASCADE,
    ADD CONSTRAINT fk_disease_lab_tests_lab_test
        FOREIGN KEY (lab_test_id) REFERENCES lab_tests(id) ON DELETE CASCADE;

CREATE INDEX IF NOT EXISTS idx_disease_lab_tests_disease_id ON disease_lab_tests(disease_id);
CREATE INDEX IF NOT EXISTS idx_disease_lab_tests_lab_test_id ON disease_lab_tests(lab_test_id);

-- 疾病并发症表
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

CREATE INDEX IF NOT EXISTS idx_disease_complications_disease_id ON disease_complications(disease_id);

-- 患者档案表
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
COMMENT ON COLUMN patient_profiles.blood_type IS '血型：A, B, AB, O +/-';

CREATE INDEX IF NOT EXISTS idx_patient_profiles_user_id ON patient_profiles(user_id);

-- 患者疾病记录表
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

CREATE INDEX IF NOT EXISTS idx_patient_diseases_user_id ON patient_diseases(user_id);
CREATE INDEX IF NOT EXISTS idx_patient_diseases_disease_id ON patient_diseases(disease_id);
CREATE INDEX IF NOT EXISTS idx_patient_diseases_is_active ON patient_diseases(is_active);

-- 创建触发器
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE 'plpgsql';

-- 为所有包含updated_at字段的表创建触发器
DROP TRIGGER IF EXISTS update_symptoms_updated_at ON symptoms;
CREATE TRIGGER update_symptoms_updated_at BEFORE UPDATE ON symptoms
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

DROP TRIGGER IF EXISTS update_medications_updated_at ON medications;
CREATE TRIGGER update_medications_updated_at BEFORE UPDATE ON medications
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

DROP TRIGGER IF EXISTS update_lab_tests_updated_at ON lab_tests;
CREATE TRIGGER update_lab_tests_updated_at BEFORE UPDATE ON lab_tests
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

DROP TRIGGER IF EXISTS update_health_indicator_standards_updated_at ON health_indicator_standards;
CREATE TRIGGER update_health_indicator_standards_updated_at BEFORE UPDATE ON health_indicator_standards
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

DROP TRIGGER IF EXISTS update_disease_complications_updated_at ON disease_complications;
CREATE TRIGGER update_disease_complications_updated_at BEFORE UPDATE ON disease_complications
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

DROP TRIGGER IF EXISTS update_patient_profiles_updated_at ON patient_profiles;
CREATE TRIGGER update_patient_profiles_updated_at BEFORE UPDATE ON patient_profiles
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

DROP TRIGGER IF EXISTS update_patient_diseases_updated_at ON patient_diseases;
CREATE TRIGGER update_patient_diseases_updated_at BEFORE UPDATE ON patient_diseases
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

DROP TRIGGER IF EXISTS update_disease_types_updated_at ON disease_types;
CREATE TRIGGER update_disease_types_updated_at BEFORE UPDATE ON disease_types
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- ============================================================================
-- 步骤3: 插入疾病类型扩展数据（新增15种疾病）
-- ============================================================================

INSERT INTO disease_types (name, category, description, symptoms, risk_factors, recommended_tests,
    icd_code, synonyms, prevalence_rate, age_group_most_affected, chronic, contagious,
    prevention_methods, treatment_principles, prognosis) VALUES

-- 心血管系统（新增5种）
('心力衰竭', 'cardiovascular', '心力衰竭是指心脏泵血功能减退，无法满足身体代谢需要的病理状态。主要表现为呼吸困难、水肿、乏力等。',
 '["呼吸困难", "疲劳", "水肿", "心悸", "咳嗽", "端坐呼吸", "夜间阵发性呼吸困难"]'::jsonb,
 '["高血压", "冠心病", "心肌病", "心脏瓣膜病", "糖尿病", "肥胖", "吸烟", "饮酒", "年龄", "家族史"]'::jsonb,
 '["心电图", "心脏彩超", "胸部X光", "BNP检测", "血常规", "生化全项", "肾功能", "甲状腺功能"]'::jsonb,
    'I50.9', '["充血性心力衰竭", "心功能不全"]'::jsonb,
    '控制高血压、冠心病等基础疾病，健康生活方式，定期体检，避免过度劳累和感染',
    '药物治疗（利尿剂、ACEI、ARB、β受体阻滞剂等）、生活方式干预、必要时手术治疗（起搏器、CRT、心脏移植）'),

('心律失常', 'cardiovascular', '心律失常是指心脏搏动的频率、节律或传导异常。可表现为心悸、头晕、晕厥等。',
 '["心悸", "心动过速", "心动过缓", "心律不齐", "头晕", "晕厥", "乏力", "胸痛"]'::jsonb,
 '["冠心病", "高血压", "心肌病", "心脏瓣膜病", "电解质紊乱", "甲状腺疾病", "药物", "应激", "年龄", "遗传"]'::jsonb,
 '["心电图", "动态心电图", "心脏彩超", "电生理检查", "血液检查", "甲状腺功能"]'::jsonb,
    '控制危险因素，避免诱发因素，健康生活方式，定期体检',
    '药物治疗（抗心律失常药）、电复律、起搏器植入、导管消融'),

('心肌梗死', 'cardiovascular', '心肌梗死是冠状动脉急性闭塞导致心肌坏死性改变的疾病。表现为剧烈胸痛、大汗、濒死感。',
 '["剧烈胸痛", "大汗", "濒死感", "恶心", "呕吐", "呼吸困难", "心悸", "乏力", "晕厥"]'::jsonb,
 '["冠心病", "高血压", "高血脂", "糖尿病", "吸烟", "肥胖", "缺乏运动", "家族史", "年龄", "应激"]'::jsonb,
 '["心电图", "心肌酶谱", "肌钙蛋白I/T", "心脏彩超", "冠状动脉造影", "CT冠状动脉成像"]'::jsonb,
    'I21.9', '["心脏病发作", "心肌梗死"]'::jsonb, '1-2%', '中老年', TRUE, FALSE,
    '控制危险因素，健康生活方式，定期体检，胸痛及时就医',
    '急诊再灌注治疗（PCI、溶栓）、药物治疗（抗血小板、他汀、β受体阻滞剂、ACEI）、二级预防'),

('风湿性心脏病', 'cardiovascular', '风湿性心脏病是风湿热反复发作导致心脏瓣膜慢性炎症的疾病。表现为关节痛、心脏杂音、心力衰竭等。',
 '["关节痛", "心脏杂音", "呼吸困难", "乏力", "水肿", "心悸", "胸痛"]'::jsonb,
 '["风湿热病史", "链球菌感染", "遗传", "年龄", "性别", "环境因素"]'::jsonb,
 '["心电图", "心脏彩超", "胸部X光", "血常规", "ASO检测", "RF检测", "血沉"]'::jsonb,
    '0.1-0.2%', '5-15岁', TRUE, FALSE,
    '预防风湿热，及时治疗链球菌感染，定期心脏检查',
    '抗生素预防风湿热复发，药物治疗（抗风湿、控制心力衰竭），手术治疗（瓣膜修复或置换）'),

('先天性心脏病', 'cardiovascular', '先天性心脏病是胎儿期心脏发育异常导致的疾病。表现为发绀、呼吸困难、发育迟缓。',
 '["发绀", "呼吸困难", "发育迟缓", "乏力", "反复呼吸道感染", "蹲踞", "晕厥", "心悸"]'::jsonb,
 '["遗传因素", "孕期感染", "药物暴露", "母体疾病", "环境因素"]'::jsonb,
 '["心电图", "心脏彩超", "胸部X光", "心脏导管", "心血管造影", "血氧饱和度"]'::jsonb,
    'Q20-Q28', '["先心病", "先天性心脏缺陷"]'::jsonb, '0.8-1%', '婴幼儿', TRUE, FALSE,
    '孕期保健，避免感染和药物暴露，新生儿筛查',
    '药物治疗（对症处理），介入治疗（导管封堵、球囊扩张），外科手术修复'),

-- 内分泌代谢疾病（新增4种）
('甲状腺功能亢进', 'endocrine', '甲状腺功能亢进是甲状腺激素分泌过多导致的代谢亢进状态。表现为多食消瘦、心悸、手抖、突眼。',
 '["多食", "消瘦", "心悸", "手抖", "多汗", "乏力", "怕热", "情绪激动", "月经减少", "突眼", "视力模糊"]'::jsonb,
 '["遗传", "性别", "应激", "碘摄入", "自身免疫"]'::jsonb,
 '["T3", "T4", "TSH", "甲状腺抗体", "甲状腺彩超", "甲状腺摄碘率"]'::jsonb,
    'E05', '["甲亢", "格雷夫斯病"]'::jsonb, '0.5-1%', '20-50岁', TRUE, FALSE,
    '避免精神应激，适量碘摄入，健康生活方式',
    '抗甲状腺药物（甲巯咪唑、丙硫氧嘧啶）、放射性碘治疗、手术治疗（甲状腺次全切）'),

('甲状腺功能减退', 'endocrine', '甲状腺功能减退是甲状腺激素分泌不足导致的代谢减退状态。表现为乏力、怕冷、体重增加、记忆力减退。',
 '["乏力", "怕冷", "体重增加", "记忆力减退", "反应迟钝", "便秘", "皮肤干燥", "脱发", "月经增多", "声音低沉"]'::jsonb,
 '["自身免疫", "甲状腺手术史", "放射性碘治疗史", "碘缺乏", "药物"]'::jsonb,
 '["TSH", "T3", "T4", "甲状腺抗体", "血脂"]'::jsonb,
    '1-2%', '中老年', TRUE, FALSE,
    '适量碘摄入，避免颈部照射，定期检查',
    '甲状腺激素替代治疗（左甲状腺素）'),

('痛风', 'endocrine', '痛风是嘌呤代谢紊乱导致尿酸盐结晶沉积的疾病。表现为关节红肿热痛，多见于第一跖趾关节。',
 '["关节红肿", "关节热痛", "关节功能受限", "第一跖趾关节受累", "痛风石", "尿路结石"]'::jsonb,
 '["高尿酸血症", "高嘌呤饮食", "饮酒", "肥胖", "高血压", "肾功能不全", "遗传", "药物", "年龄", "性别"]'::jsonb,
 '["血尿酸", "尿尿酸", "关节滑液检查", "肾脏彩超"]'::jsonb,
    'M10', '["痛风性关节炎"]'::jsonb, '1-2%', '中老年男性', TRUE, FALSE,
    '低嘌呤饮食，限制饮酒，控制体重，多饮水',
    '急性期治疗（秋水仙碱、NSAID），降尿酸治疗（别嘌醇、非布索坦），预防治疗（生活方式干预）'),

('骨质疏松症', 'endocrine', '骨质疏松是骨量减少、骨组织微结构破坏的代谢性骨病。表现为疼痛、身高缩短、易骨折。',
 '["骨痛", "身高缩短", "易骨折", "驼背", "活动受限"]'::jsonb,
 '["年龄", "性别", "绝经", "遗传", "低钙饮食", "缺乏运动", "吸烟", "饮酒", "长期使用糖皮质激素", "慢性病"]'::jsonb,
 '["骨密度检查", "X线", "维生素D", "甲状旁腺激素"]'::jsonb,
    '10-15%', '绝经后女性', TRUE, FALSE,
    '钙和维生素D补充，规律运动，避免吸烟饮酒，预防跌倒',
    '钙剂、维生素D、抗骨吸收药（双膦酸盐、地舒单抗）、促骨形成药（特立帕肽）'),

-- 呼吸系统疾病（新增2种）
('支气管哮喘', 'respiratory', '支气管哮喘是气道的慢性炎症性疾病，表现为可逆性气流受限和气道高反应性。',
 '["反复发作性喘息", "呼吸困难", "胸闷", "咳嗽", "咳痰", "夜间症状", "运动诱发", "接触过敏原诱发"]'::jsonb,
 '["遗传", "过敏体质", "环境因素", "呼吸道感染", "空气污染", "职业因素", "吸烟", "肥胖"]'::jsonb,
 '["肺功能检查", "支气管舒张试验", "呼出气一氧化氮", "胸部X光", "血常规", "过敏原检测", "血嗜酸粒细胞"]'::jsonb,
    'J45', '["哮喘", "过敏性哮喘"]'::jsonb, '1-3%', '儿童及青少年', TRUE, FALSE,
    '避免过敏原，空气流通，预防呼吸道感染，规律运动',
    '吸入糖皮质激素、支气管扩张剂（SABA、LABA）、白三烯调节剂、过敏原特异性免疫治疗'),

('肺结核', 'respiratory', '肺结核是由结核分枝杆菌引起的传染性疾病。可累及全身各器官，以肺结核最常见。',
 '["咳嗽", "咳痰", "咯血", "发热", "盗汗", "乏力", "体重下降", "胸痛", "呼吸困难"]'::jsonb,
 '["结核接触史", "免疫力低下", "糖尿病", "营养不良", "居住拥挤", "医疗条件差", "药物滥用", "年龄"]'::jsonb,
 '["胸部X光", "胸部CT", "痰涂片", "痰培养", "结核菌素试验", "γ-干扰素释放试验", "分子检测"]'::jsonb,
    'A15-A16', '["TB", "结核", "痨病"]'::jsonb, '0.05-0.1%', '青壮年', TRUE, TRUE,
    '接种卡介苗，避免接触传染源，保持良好营养',
    '标准抗结核治疗（异烟肼、利福平、吡嗪酰胺、乙胺丁醇、链霉素），直接督导治疗（DOTS）'),

-- 消化系统疾病（新增3种）
('慢性胃炎', 'digestive', '慢性胃炎是胃黏膜的慢性炎症性疾病。表现为上腹不适、疼痛、饱胀、嗳气、反酸等。',
 '["上腹不适", "腹痛", "饱胀", "嗳气", "反酸", "烧心", "恶心", "呕吐", "食欲不振"]'::jsonb,
 '["幽门螺杆菌感染", "长期服用NSAID", "饮酒", "吸烟", "饮食不规律", "应激", "年龄"]'::jsonb,
 '["胃镜检查", "幽门螺杆菌检测", "胃液分析", "血常规", "大便潜血"]'::jsonb,
    'K29.5', '["慢性胃病"]'::jsonb, '10-15%', '中老年', TRUE, FALSE,
    '根除幽门螺杆菌，避免NSAID长期使用，健康饮食',
    '抑酸药（PPI、H2RA）、胃黏膜保护剂、促动力药、根除幽门螺杆菌治疗'),

('消化性溃疡', 'digestive', '消化性溃疡是胃或十二指肠黏膜的慢性溃疡。表现为周期性上腹痛、反酸、烧心、出血等。',
 '["周期性上腹痛", "反酸", "烧心", "嗳气", "黑便", "呕血", "饱胀"]'::jsonb,
 '["幽门螺杆菌感染", "长期服用NSAID", "饮酒", "应激", "遗传", "O型血型"]'::jsonb,
 '["胃镜检查", "幽门螺杆菌检测", "X线钡餐", "大便潜血"]'::jsonb,
    'K25-K27', '["胃溃疡", "十二指肠溃疡"]'::jsonb, '5-10%', '中老年', TRUE, FALSE,
    '根除幽门螺杆菌，避免NSAID和应激，健康饮食',
    '抑酸药（PPI）、胃黏膜保护剂、根除幽门螺杆菌治疗'),

('脂肪肝', 'digestive', '脂肪肝是肝细胞内脂肪过度堆积的病理状态。多数无症状，可有乏力、肝区不适等。',
 '["多数无症状", "乏力", "肝区不适", "腹胀", "恶心"]'::jsonb,
 '["肥胖", "糖尿病", "高血脂", "饮酒", "营养不良", "快速减肥", "药物", "遗传"]'::jsonb,
 '["肝脏彩超", "CT", "MRI", "肝功能", "血脂", "血糖", "肝炎标志物"]'::jsonb,
    'K76.0', '["脂肪变性", "NAFLD"]'::jsonb, '15-30%', '中老年', TRUE, FALSE,
    '控制体重，健康饮食，戒酒，规律运动',
    '生活方式干预（减重、运动、戒酒），药物治疗（维生素E、吡格列酮）'),

-- 泌尿系统疾病（新增1种）
('泌尿系结石', 'urinary', '泌尿系结石是泌尿系统（肾、输尿管、膀胱、尿道）形成的固体结石。表现为疼痛、血尿、排尿困难等。',
 '["腰腹痛", "肾绞痛", "血尿", "脓尿", "排尿困难", "尿频", "尿急", "尿痛"]'::jsonb,
 '["饮水少", "高蛋白饮食", "高盐饮食", "高尿酸血症", "高温环境", "遗传", "感染", "梗阻", "代谢异常"]'::jsonb,
 '["尿常规", "尿培养", "泌尿系彩超", "KUB", "IVU", "CT"]'::jsonb,
    'N20-N23', '["肾结石", "输尿管结石", "膀胱结石", "尿道结石"]'::jsonb, '1-5%', '中青年', TRUE, FALSE,
    '多饮水，限制高草酸、高嘌呤食物，适度运动',
    '保守治疗（多饮水、药物排石），ESWL，输尿管镜取石，开放手术取石'),

-- 神经系统疾病（新增3种）
('脑卒中', 'nervous', '脑卒中是急性脑血管循环障碍导致脑功能缺损的临床综合征。分为缺血性和出血性。',
 '["突发肢体无力", "麻木", "言语障碍", "视力障碍", "眩晕", "头痛", "意识障碍", "癫痫发作", "吞咽困难"]'::jsonb,
 '["高血压", "糖尿病", "高血脂", "心脏病", "房颤", "颈动脉狭窄", "吸烟", "肥胖", "缺乏运动", "家族史", "年龄", "应激"]'::jsonb,
 '["头颅CT", "头颅MRI", "脑血管造影", "颈动脉彩超", "心电图", "血液检查", "凝血功能"]'::jsonb,
    'I64', '["中风", "脑血管意外"]'::jsonb, '0.2-0.3%', '中老年', TRUE, FALSE,
    '控制危险因素，健康生活方式，定期体检，FAST原则识别症状',
    '急诊再灌注治疗（PCI、溶栓）、降压、控制脑水肿、手术治疗（去骨瓣减压、支架置入）、二级预防、康复训练'),

('帕金森病', 'nervous', '帕金森病是中脑黑质多巴胺神经元变性疾病。表现为静止性震颤、肌僵直、运动迟缓等。',
 '["静止性震颤", "肌僵直", "运动迟缓", "姿势步态异常", "面具脸", "书写过小", "言语障碍", "吞咽困难", "认知障碍"]'::jsonb,
 '["年龄", "遗传", "环境毒素", "头部外伤", "脑部疾病"]'::jsonb,
 '["神经系统检查", "头颅MRI", "PET-CT", "多巴胺转运蛋白显像", "嗅觉测试"]'::jsonb,
    'G20', '["震颤麻痹"]'::jsonb, '0.1-0.2%', '60岁以上', TRUE, FALSE,
    '避免环境毒素，健康生活方式',
    '药物治疗（左旋多巴、多巴胺受体激动剂、MAO-B抑制剂、COMT抑制剂）、深部脑刺激（DBS）、康复训练',

('阿尔茨海默病', 'nervous', '阿尔茨海默病是进行性神经退行性疾病。表现为记忆障碍、认知功能障碍、行为异常等。',
 '["记忆障碍", "认知功能障碍", "定向力障碍", "判断力障碍", "执行功能障碍", "行为异常", "精神症状", "语言障碍", "睡眠障碍"]'::jsonb,
 '["年龄", "遗传", "教育水平", "头部外伤", "心血管疾病", "糖尿病", "抑郁", "社交活动少"]'::jsonb,
 '["神经心理学测试", "头颅MRI", "PET-CT", "脑脊液检查", "基因检测"]'::jsonb,
    'F00-G30', '["老年性痴呆", "痴呆"]'::jsonb, '3-7%', '65岁以上', TRUE, FALSE,
    '认知训练，社交活动，控制心血管危险因素，健康生活方式'),

-- 其他慢性疾病（新增3种）
('类风湿关节炎', 'other', '类风湿关节炎是自身免疫性疾病导致的慢性对称性多关节炎。表现为关节肿痛、晨僵、功能障碍等。',
 '["关节痛", "晨僵", "对称性关节炎", "关节功能障碍", "乏力", "低热", "类风湿结节"]'::jsonb,
 '["遗传", "性别", "吸烟", "感染", "年龄"]'::jsonb,
 '["类风湿因子", "RF检测", "ESR", "CRP", "血沉"]'::jsonb,
    'M05-M06', '["RA", "类风关"]'::jsonb, '0.5-1%', '中老年女性', TRUE, FALSE,
    '避免吸烟和感染，保护关节，健康生活方式',
    'NSAID、糖皮质激素、DMARD（甲氨蝶呤、来氟米特、羟氯喹）、生物制剂（TNF-α抑制剂）、康复治疗',

('强直性脊柱炎', 'other', '强直性脊柱炎是主要累及中轴骨骼的慢性炎症性风湿病。表现为炎性腰背痛、晨僵、脊柱强直等。',
 '["炎性腰背痛", "晨僵", "脊柱强直", "胸痛", "髋关节痛", "外周关节炎"]'::jsonb,
 '["遗传", "HLA-B27阳性", "感染"]'::jsonb,
 '["HLA-B27检测", "ESR", "CRP", "脊柱X线", "MRI"]'::jsonb,
    'M45', '["AS", "强脊"]'::jsonb, '0.1-0.4%', '青壮年男性', TRUE, FALSE,
    '规律运动，保持良好姿势，避免吸烟',
    'NSAID、生物制剂（TNF-α抑制剂）、康复治疗、手术治疗（脊柱矫形）'),

('慢性肝病', 'other', '慢性肝病是各种原因导致的肝脏慢性损伤和功能障碍。包括慢性肝炎、肝硬化等。',
 '["乏力", "食欲不振", "黄疸", "肝区不适", "腹胀", "蜘蛛痣", "肝掌", "腹水", "出血倾向"]'::jsonb,
 '["病毒性肝炎", "酒精", "脂肪肝", "药物", "自身免疫", "遗传"]'::jsonb,
 '["肝功能", "肝炎标志物", "肝脏彩超", "CT", "MRI", "肝纤维化检测", "肝穿刺活检"]'::jsonb,
    'K70-K77', '["肝硬化", "慢性肝炎"]'::jsonb, '2-5%', '中老年', TRUE, FALSE,
    '戒酒，接种疫苗，避免肝毒性药物，健康生活方式',
    '病因治疗（抗病毒、戒酒等）、对症治疗、并发症处理、肝移植'),

-- ============================================================================
-- 步骤4: 插入症状库数据（200+条）
-- ============================================================================

INSERT INTO symptoms (name, name_en, category, body_part, description, severity_levels, related_diseases, common_causes, when_to_see_doctor) VALUES

-- 全身症状（20条）
INSERT INTO symptoms (name, name_en, category, body_part, description, severity_levels, related_diseases, common_causes, when_to_see_doctor) VALUES
('发热', 'Fever', 'general', null, '体温升高超过正常范围', '["低热", "中度发热", "高热"]'::jsonb, '[]'::jsonb, '感染、炎症、中暑、药物反应', '体温 > 39℃ 请及时就医'),
('乏力', 'Fatigue', 'general', null, '全身无力，精神不振', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '过度劳累、睡眠不足、贫血、慢性病、抑郁症'),
('体重下降', 'Weight loss', 'general', null, '不明原因的体重减轻', '["轻度", "中度", "重度"]'::jsonb, '[]'::jsonb, '营养不良、甲状腺功能亢进、糖尿病、慢性病、恶性肿瘤、感染'),
('盗汗', 'Night sweats', 'general', null, '夜间出汗过多', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '肺结核、更年期综合征、环境温度过高'),
('消瘦', 'Emaciation', 'general', null, '体重明显低于正常标准', '["轻度", "中度", "重度"]'::jsonb, '[]'::jsonb, '营养不良、吸收障碍、恶性肿瘤、甲状腺功能亢进'),
('食欲不振', 'Loss of appetite', 'general', null, '进食欲望减退或消失', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '消化系统疾病、抑郁、慢性病、药物副作用'),
('体重增加', 'Weight gain', 'general', null, '体重异常增加', '["轻度", "中度", "重度"]'::jsonb, '[]'::jsonb, '内分泌失调、妊娠、暴饮暴食'),
('淋巴结肿大', 'Lymphadenopathy', 'general', null, '淋巴结异常增大', '["轻度", "中度", "严重"]'::jsonb, '[]'::jsonb, '感染、肿瘤、淋巴瘤、血液系统疾病'),
('关节痛', 'Joint pain', 'general', null, '关节部位疼痛', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '外伤、关节炎、风湿性疾病'),
('肌肉痛', 'Muscle pain', 'general', null, '肌肉组织疼痛', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '过度使用、运动损伤、感染、炎症'),
('皮疹', 'Rash', 'general', null, '皮肤出现异常疹子', '["轻度", "中度", "严重"]'::jsonb, '[]'::jsonb, '过敏反应、感染、皮肤病'),
('皮肤瘙痒', 'Pruritus', 'general', null, '皮肤瘙痒难忍', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '皮肤干燥、过敏、肝胆疾病'),
('面色苍白', 'Pallor', 'general', null, '皮肤黏膜颜色苍白', '["轻度", "中度", "重度"]'::jsonb, '[]'::jsonb, '贫血、低血糖、休克'),
('黄疸', 'Jaundice', 'general', null, '皮肤巩膜黄染', '["轻度", "中度", "重度"]'::jsonb, '[]'::jsonb, '肝胆疾病、溶血、贫血'),
('水肿', 'Edema', 'general', null, '组织间隙过多液体积聚', '["轻度", "中度", "重度"]'::jsonb, '[]'::jsonb, '心力衰竭、肾病患者、营养不良、静脉回流受阻'),
('贫血', 'Anemia', 'general', null, '血红蛋白含量降低', '["轻度", "中度", "重度"]'::jsonb, '[]'::jsonb, '缺铁、失血、慢性出血、溶血'),
('出血倾向', 'Bleeding tendency', 'general', null, '容易出血不止', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '凝血功能障异常、血管性疾病、血小板减少'),
('易疲劳', 'Easy fatigue', 'general', null, '活动后容易疲劳', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '休息不足、睡眠质量差、慢性病'),
('睡眠障碍', 'Sleep disorder', 'general', null, '入睡困难或睡眠质量差', '["轻度", "中度", "严重"]'::jsonb, '[]'::jsonb, '环境因素、精神压力、睡眠呼吸暂停综合征、药物副作用'),
('多汗', 'Hyperhidrosis', 'general', null, '出汗异常增多', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '甲状腺功能亢进、环境温度高、更年期综合征');

-- 呼吸系统症状（30条）
INSERT INTO symptoms (name, name_en, category, body_part, description, severity_levels, related_diseases, common_causes, when_to_see_doctor) VALUES
('咳嗽', 'Cough', 'respiratory', 'chest', '呼吸道保护性反射动作，咳嗽时伴随痰液排出', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '上呼吸道感染、支气管炎、肺炎、肺结核、哮喘'),
('咳痰', 'Sputum', 'respiratory', 'chest', '咳嗽伴随痰液排出', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '支气管扩张、肺炎、肺结核、慢性支气管炎'),
('呼吸困难', 'Dyspnea', 'respiratory', 'chest', '呼吸费力或呼吸急促', '["轻度", "中度", "严重"]'::jsonb, '[]'::jsonb, '哮喘、慢阻肺、肺气肿、肺心病、心衰'),
('喘息', 'Wheezing', 'respiratory', 'chest', '呼吸时发出哮鸣音', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '哮喘、慢阻肺、支气管炎'),
('胸闷', 'Chest tightness', 'respiratory', 'chest', '胸部压迫感或憋闷感', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '哮喘、慢阻肺、心绞痛'),
('气短', 'Shortness of breath', 'respiratory', 'chest', '呼吸时感觉空气不足', '["轻度", "中度", "严重"]'::jsonb, '[]'::jsonb, '慢阻肺、肺心病、焦虑'),
('咳血', 'Hemoptysis', 'respiratory', 'chest', '咳嗽时咳出血液', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '肺结核、支气管扩张症、肺癌、咳血损伤'),
('发绀', 'Cyanosis', 'respiratory', 'chest', '皮肤黏膜呈青紫色', '["轻度", "中度", "严重"]'::jsonb, '[]'::jsonb, '低氧血症、心衰、肺心病'),
('呼吸急促', 'Tachypnea', 'respiratory', 'chest', '呼吸频率加快', '["轻度", "中度", "严重"]'::jsonb, '[]'::jsonb, '哮喘、慢阻肺、肺炎、焦虑'),
('呼吸减慢', 'Bradypnea', 'respiratory', 'chest', '呼吸频率减慢', '["轻度", "中度", "严重"]'::jsonb, '[]'::jsonb, '药物中毒、中枢抑制、睡眠呼吸暂停综合征'),
('潮式呼吸', 'Cheyne-Stokes respiration', 'respiratory', 'chest', '呼吸周期性变化', '["轻度", "中度", "严重"]'::jsonb, '[]'::jsonb, '心衰、脑干损伤、慢性阻肺'),
('端坐呼吸', 'Orthopnea', 'respiratory', 'chest', '平卧时呼吸困难加重，需要坐起缓解', '["轻度", "中度", "严重"]'::jsonb, '[]'::jsonb, '心力衰竭、慢阻肺、哮喘、肺水肿'),
('夜间阵发性呼吸困难', 'PND', 'respiratory', 'chest', '夜间突然出现的呼吸困难', '["轻度", "中度", "严重"]'::jsonb, '[]'::jsonb, '左心衰、肺水肿'),
('桶状胸', 'Barrel chest', 'respiratory', 'chest', '胸廓前后径增大', '["轻度", "中度", "严重"]'::jsonb, '[]'::jsonb, '慢阻肺、肺气肿'),
('呼吸音减弱', 'Diminished breath sounds', 'respiratory', 'chest', '肺部呼吸音降低', '["轻度", "中度", "严重"]'::jsonb, '[]'::jsonb, '慢阻肺、气胸、肺纤维化'),
('干啰音', 'Dry rales', 'respiratory', 'chest', '呼吸时附加的干性音', '["轻度", "中度", "严重"]'::jsonb, '[]'::jsonb, '肺炎、肺纤维化'),
('湿啰音', 'Moist rales', 'respiratory', 'chest', '呼吸时附加的湿性音', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '肺水肿、支气管炎'),
('胸膜摩擦音', 'Pleural friction rub', 'respiratory', 'chest', '胸膜摩擦产生的声音', '["轻度", "中度", "严重"]'::jsonb, '[]'::jsonb, '胸膜炎、气胸'),
('鼻塞', 'Nasal congestion', 'respiratory', 'head', '鼻腔通气不畅', '["轻度", "中度", "严重"]'::jsonb, '[]'::jsonb, '鼻炎、鼻中隔偏曲、鼻息肉'),
('流鼻涕', 'Rhinorrhea', 'respiratory', 'head', '鼻腔分泌物增多', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '上呼吸道感染、过敏、鼻炎'),
('打喷嚏', 'Sneezing', 'respiratory', 'head', '鼻腔保护性反射', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '过敏性鼻炎、感冒'),
('咽喉痛', 'Sore throat', 'respiratory', 'chest', '咽部疼痛不适', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '咽炎、扁桃体炎'),
('声音嘶哑', 'Hoarseness', 'respiratory', 'chest', '发声异常或声音改变', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '声带息肉、喉炎、用声过度'),
('呼吸急促', 'Tachypnea', 'respiratory', 'chest', '呼吸频率加快', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '哮喘、慢阻肺、肺炎、焦虑'),
('呼吸减慢', 'Bradypnea', 'respiratory', 'chest', '呼吸频率减慢', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '药物中毒、中枢抑制、睡眠呼吸暂停综合征'),
('潮式呼吸', 'Cheyne-Stokes respiration', 'respiratory', 'chest', '呼吸周期性变化', '["轻度", "中度", "严重"]'::jsonb, '[]'::jsonb, '心衰、脑干损伤、慢性阻肺'),
('端坐呼吸', 'Orthopnea', 'respiratory', 'chest', '平卧时呼吸困难加重，需要坐起缓解', '["轻度', "中度", "严重"]'::jsonb, '[]'::jsonb, '心力衰竭、慢阻肺、哮喘、肺水肿'),
('阵发性夜间呼吸困难', 'PND', 'respiratory', 'chest', '睡眠中突然憋醒', '["轻度", "中度", "严重"]'::jsonb, '[]'::jsonb, '左心衰、肺水肿'),
('杵状指', 'Clubbing', 'respiratory', 'limb', '手指或脚趾末端膨大', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '慢阻肺、肺心病、缺氧'),
('桶状胸', 'Barrel chest', 'respiratory', 'chest', '胸廓前后径增大', '["轻度", "中度", "严重"]'::jsonb, '[]'::jsonb, '慢阻肺、肺气肿'),
('肺不张', 'Atelectasis', 'respiratory', 'chest', '肺组织膨胀不全', '["轻度", "中度", "严重"]'::jsonb, '[]'::jsonb, '肺纤维化、慢阻肺、新生儿呼吸窘迫综合征'),
('呼吸音减弱', 'Diminished breath sounds', 'respiratory', 'chest', '肺部呼吸音降低', '["轻度", "中度", "严重"]'::jsonb, '[]'::jsonb, '慢阻肺、气胸、肺纤维化'),
('干啰音', 'Dry rales', 'respiratory', 'chest', '呼吸时附加的干性音', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '肺炎、肺水肿、支气管炎'),
('湿啰音', 'Moist rales', 'respiratory', 'chest', '呼吸时附加的湿性音', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '肺水肿、支气管炎、哮喘'),
('胸膜摩擦音', 'Pleural friction rub', 'respiratory', 'chest', '胸膜摩擦产生的声音', '["轻度", "中度", "严重"]'::jsonb, '[]'::jsonb, '胸膜炎、气胸'),
('咯血', 'Hemoptysis', 'respiratory', 'chest', '咳嗽时咳出血液', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '肺结核、支气管扩张症、肺癌、咳血损伤'),
('胸痛', 'Chest pain', 'respiratory', 'chest', '胸部区域疼痛', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '心绞痛、胸膜炎、心包炎、肋间神经痛'),
('发绀', 'Cyanosis', 'respiratory', 'chest', '皮肤黏膜呈青紫色', '["轻度", "中度", "严重"]'::jsonb, '[]'::jsonb, '低氧血症、心衰、肺心病');

-- 心血管系统症状（25条）
INSERT INTO symptoms (name, name_en, category, body_part, description, severity_levels, related_diseases, common_causes, when_to_see_doctor) VALUES
('心悸', 'Palpitations', 'cardiovascular', 'chest', '心跳异常感觉', '["轻微", "中度", "严重"]'::jsonb, '["心律失常", "贫血", "甲状腺疾病", "药物", "应激", "运动", "发热"]'::jsonb, '心律失常、心源性休克', '立即就医'),
('心动过速', 'Tachycardia', 'cardiovascular', 'chest', '心率超过100次/分', '["轻微", "中度", "严重"]'::jsonb, '["心律失常", "贫血", "甲状腺功能亢进", "运动", "焦虑"]'::jsonb, '心律失常、心源性休克', '休息并就医'),
('心动过缓', 'Bradycardia', 'cardiovascular', 'chest', '心率低于60次/分', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, ["心律失常", "甲状腺功能减退", "药物", "迷走神经张力过高", '病窦综合征"]'::jsonb, '心律失常、心源性休克', '注意观察'),
('心律不齐', 'Arrhythmia', 'cardiovascular', 'chest', '心跳节律异常', '["轻微", "中度", "严重"]'::jsonb, '["冠心病", "心肌病", "电解质紊乱", "期前收缩", "期前收缩"]'::jsonb, '心律失常、心源性休克', '心电图检查'),
('头晕', 'Dizziness', 'cardiovascular', 'head', '头重脚轻浮感', '["轻微", "中度", "严重"]'::jsonb, '["高血压", "低血压", "体位性低血压", "贫血", "颈椎病", "脑供血不足", "低血糖", "颈椎病"]'::jsonb, '立即就医'),
('眩晕', 'Vertigo', 'cardiovascular', 'head', '自身旋转感', '["轻微", "中度", "严重"]'::jsonb, '["美尼尔综合征", "颈椎病", "晕车", "低血压', '贫血", "内耳疾病']'::jsonb, '休息、补充水分'),
('晕厥', 'Syncope', 'cardiovascular', 'head', '短暂意识丧失', '["轻度", "中度", "严重"]'::jsonb, '["心律失常", "严重贫血", "低血糖", '脑源性供血不足', "心源性休克', '平卧、保持通风'),
('头痛', 'Headache', 'cardiovascular', 'head', '头部疼痛', '["轻微", "中度", "严重"]'::jsonb, '["偏头痛", "紧张性头痛", "丛集性头痛", "高血压', "疲劳', "颈椎病"]'::jsonb, '休息、补充水分', '检查血压'),
('乏力', 'Fatigue', 'cardiovascular', 'general', null, '全身无力', '精神不振', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '过度劳累、睡眠不足、贫血、慢性病、抑郁症'),
('疲劳', 'Fatigue', 'cardiovascular', 'general', null, '持续疲劳感', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '心脏病、慢性感染、内分泌失调、营养不良'),
('胸闷', 'Chest tightness', 'respiratory', 'chest', '胸部压迫感或憋闷感', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '哮喘、慢阻肺、心绞痛、肺水肿'],
('气短', 'Shortness of breath', 'respiratory', 'chest', '呼吸时感觉空气不足', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '慢阻肺、肺心病、焦虑'),
('端坐呼吸', 'Orthopnea', 'respiratory', 'chest', '平卧时呼吸困难加重', '["轻度", "中度", "严重"]'::jsonb, '[]'::jsonb, '心力衰竭、慢阻肺、哮喘、肺水肿'),
('心绞痛', 'Angina', 'cardiovascular', 'chest', '心肌缺血导致的胸痛', '["轻微", "中度", "严重"]'::jsonb, '["冠心病", "高血压", "糖尿病", "肥胖", "吸烟", "应激", "情绪激动", "运动", "饱餐"]'::jsonb, '休息、硝酸甘油'),
('水肿', 'Edema', 'cardiovascular', 'general', null, '组织间隙过多液体积聚', '["轻度", "中度", "严重"]'::jsonb, '[]'::jsonb, '心力衰竭、肾病患者、营养不良、静脉回流受阻', '坐姿时明显，下肢水肿加重'),
('心源性休克', 'Cardiogenic shock', 'cardiovascular', 'chest', '心泵功能衰竭', '["血压下降", "皮肤湿冷", "意识障碍", "尿量减少", "皮肤苍白", "四肢厥冷"]'::jsonb, '["严重心律失常", "心肌梗死", "低血压", "糖尿病", "肺栓塞", "严重感染"]'::jsonb, '立即抢救'),
('低血压', 'Hypotension', 'cardiovascular', null, '血压降低', '["90/60", "80/50", "70/50"]'::jsonb, '[]'::jsonb, '测量发现低血压时就医'),
('高血压', 'Hypertension', 'cardiovascular', null, '血压持续升高', '["140/90", "120/80", "130/85", "135/85", "150/95"]'::jsonb, '[]'::jsonb, '控制危险因素、健康生活方式、定期体检'),
('严重低血压', 'Severe hypotension', 'cardiovascular', null, '血压极度升高', '["180/100", "160/100", "170/110", "210/115"]'::jsonb, '[]'::jsonb, '立即就医'),
('收缩压', 'Systolic pressure', 'cardiovascular', null, '心脏收缩时的血压', '["90/140", "95/175"]'::jsonb, '[]'::jsonb, '[]'::jsonb, '控制危险因素'),
('舒张压', 'Diastolic pressure', 'cardiovascular', null, '心脏舒张时的血压', '["60/90", "55/85"]'::jsonb, '[]'::jsonb, '[]'::jsonb, '控制危险因素');

-- 消化系统症状（35条）
INSERT INTO symptoms (name, name_en, category, body_part, description, severity_levels, related_diseases, common_causes, when_to_see_doctor) VALUES
('恶心', 'Nausea', 'digestive', 'abdomen', '上腹部不适想吐感', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '消化系统疾病、食物中毒、妊娠反应、药物副作用', '注意饮食卫生'),
('呕吐', 'Vomiting', 'digestive', 'abdomen', '胃内容物反流排出', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '急性胃肠炎、食物中毒、消化道梗阻、脑部疾病、晕动病、妊娠反应', '立即就医'),
('腹痛', 'Abdominal pain', 'digestive', 'abdomen', '腹部区域疼痛', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '胃肠痉挛、胃炎、阑尾炎、胰腺炎、胆囊炎、肾结石', '注意饮食卫生'),
('腹胀', 'Abdominal distension', 'digestive', 'abdomen', '腹部膨隆不适', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '消化不良、便秘、肠梗阻、胀气', '少活动、消化不良'),
('反酸', 'Acid reflux', 'digestive', 'abdomen', '胃酸反流至食管', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '胃食管炎、胃酸过多、食管裂孔疝、反流性食管炎', '避免甜食、减少咖啡、饮酒'),
('烧心', 'Heartburn', 'digestive', 'abdomen', '胸骨后烧灼感', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '胃食管炎、胃炎、食管裂孔疝', '避免餐后立即平卧'),
('嗳气', 'Belching', 'digestive', 'abdomen', '胃内气体排出', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '消化不良、便秘、胃胀气', '控制饮食速度'),
('吞咽困难', 'Dysphagia', 'digestive', 'abdomen', '吞咽食物时受阻', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '食管炎、食管狭窄、食管肿瘤、咽部问题', '软食、小口进食'),
('食欲不振', 'Loss of appetite', 'digestive', 'abdomen', '进食欲望减退', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '消化系统疾病、抑郁、慢性病、药物副作用', '少食、厌食'),
('早饱', 'Early satiety', 'digestive', 'abdomen', '进食少量后感饱胀', '["轻度", "中度", "严重"]'::jsonb, '[]'::jsonb, '胃部问题、胃轻瘫、胃排空'),
('便秘', 'Constipation', 'digestive', 'abdomen', '排便困难或次数减少', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '肠道蠕动减慢、水分摄入不足、肠梗阻、缺乏运动', '多饮水、增加纤维'),
('腹泻', 'Diarrhea', 'digestive', 'abdomen', '大便次数增多且稀薄', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '肠道感染、食物中毒、消化不良、炎症性肠病', '补充水分、电解质紊乱', '严重脱水风险'),
('里急后重', 'Tenesmus', 'digestive', 'abdomen', '急便意后有下坠胀感', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '肠痉挛、食物中毒'),
('黑便', 'Melena', 'digestive', 'abdomen', '大便呈柏油样黑色', '["轻度", "中度", "严重"]'::jsonb, '[]'::jsonb, '上消化道出血、消化性溃疡、胃癌', '立即就医'),
('便血', 'Hematochezia', 'digestive', 'abdomen', '大便含血液', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '痔疮、肛裂、肠息肉、下消化道出血'),
('脓尿', 'Pyuria', 'digestive', 'abdomen', '尿液含脓细胞', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '泌尿系感染、肾结石、肾盂肾炎'),
('潜血', 'Occult blood', 'digestive', 'abdomen', '大便潜血', '["轻度", "中度", "严重"]'::jsonb, '[]'::jsonb, '消化道出血、早期肾功能不全、肾小球肾炎'),
('粘液脓血', 'Mucopurulent stool', 'digestive', 'abdomen', '大便含粘液和脓细胞', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '肠炎、溃疡性结肠炎、阿米巴痢疾'),
('血尿', 'Hematuria', 'digestive', 'abdomen', '尿液含血液', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '泌尿系统结石、肾损伤、尿路感染'),
('蛋白尿', 'Proteinuria', 'digestive', 'abdomen', '尿液含蛋白', '["轻微", "中度", "严重"]'jsonb, '[]'::jsonb, '肾病、肾小球肾炎、糖尿病、高血压'),
('尿频尿', 'Urinary frequency', 'urinary', 'abdomen', '尿排尿次数增多', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '糖尿病、尿崩症、前列腺问题'),
('尿急', 'Urinary urgency', 'urinary', 'abdomen', '突然强烈尿意', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '尿路感染、前列腺炎、膀胱结石'),
('尿失禁', 'Urinary incontinence', 'urinary', 'abdomen', '不能自主控制排尿', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '神经系统疾病、前列腺问题、尿道狭窄'),
('夜尿增多', 'Nocturia', 'urinary', 'abdomen', '夜间尿量增多', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '糖尿病、肾功能不全', '心功能不全'),
('尿痛', 'Dysuria', 'urinary', 'abdomen', '排尿时疼痛', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '尿路感染、结石、炎症'),
('尿流变', 'Urine leakage', 'urinary', 'abdomen', '尿液不自主流出', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '神经系统疾病、泌尿系结石'),
('血尿变', 'Urine changes', 'urinary', 'abdomen', '尿液颜色改变', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '血尿、血红蛋白尿、药物、食物中毒'),
('亚硝酸盐', 'Nitrite', 'urinary', 'abdomen, '尿液亚硝酸盐阳性', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '尿路感染、饮食问题'),
('酮体', 'Ketone', 'urinary', 'abdomen, '尿液含酮体', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '糖尿病、酮症酸中毒、饥饿'),
('白细胞', 'Leukocytes', 'urinary', 'abdomen', '尿液白细胞增多', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '尿路感染、炎症、免疫系统疾病'),
('管型', 'Cylinder', 'urinary', 'abdomen, '尿液有管型', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '肾小管问题、尿路感染'),
('上皮细胞', 'Epithelial cells', 'urinary', 'abdomen, '尿液上皮细胞增多', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '尿路感染、肾疾病'),
('红细胞', 'Red Blood Cell', 'RBC', 'urinary', 'abdomen', '尿液红细胞增多', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '贫血、出血、溶血、红细胞增多'),
('血小板', 'Platelet', 'urinary', 'abdomen, '尿液血小板增多', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '出血性疾病、血小板减少'),
('血细胞比容', 'MCHC', 'urinary', 'abdomen', '红细胞压积', '["轻度", "中度", "严重"]'::jsonb, '[]'::jsonb, '贫血、溶血、红细胞增多'),
('尿比重', 'Urine specific gravity', 'urinary', 'abdomen, '尿液密度', '1.010-1.030', '随机尿', '脱水、浓缩'),
('尿pH值', 'Urine pH', 'urinary', 'abdomen, '尿液酸碱度', '5.0-7.0', '酸性尿', '肾小管问题、酸中毒'),
('尿蛋白', 'Urine Protein', 'urinary', 'abdomen', '尿液蛋白质含量', '阴性或<0.15g/24h', '["轻度", "中度", "严重"]'::jsonb, '肾炎、肾小球肾炎、高血压、发热、运动'),
('尿潜血', 'Occult blood', 'urinary', 'abdomen, '大便潜血', '["阴性", "轻度", "中度", "严重"]'::jsonb, '[]'::jsonb, '上消化道出血、早期肾功能不全、溶血'),
('透明度', 'Transparency', 'urinary', 'abdomen', '尿液清澈度', '["清澈", "微混", "浑浊", " cloudy"]'::jsonb, '大量饮水、泌尿系感染'),
('尿糖', 'Glucose', 'urinary', 'abdomen, '尿液含糖', '["阴性", "轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '糖尿病、肾小管受损、食糖摄入过多'),
('酮体', 'Ketone', 'urinary', 'abdomen, '尿液含酮体', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '糖尿病酮症酸中毒、饥饿、严重脱水'),
('亚硝酸盐', 'Nitrite', 'urinary', 'abdomen, '尿液亚硝酸盐阳性', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '肾小管问题、饮食污染'),
('白细胞酯', 'Esterase', 'urinary', 'abdomen, '尿液白细胞酯', '["阴性", "轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, '感染、中毒、药物影响'),
('维生素C', 'Vitamin C', 'urinary', 'abdomen, '尿液维生素C含量', '["不足", "正常", "过量"]'::jsonb, '[]'::jsonb, '坏血病、牙龈出血'),
('尿酸', 'Uric Acid', 'urinary', 'abdomen, '尿液尿酸', '["正常", "增高", '严重增高"]'::jsonb, '[]'::jsonb, '肾小球肾炎、痛风、高血压、肾病'),
('肌酐', 'Creatinine', 'urinary', 'abdomen, '血清肌酐', '["正常", "增高", "严重增高"]'::jsonb, '[]'::jsonb, '肾小球功能障碍、肾衰竭、肌肉萎缩'),
('尿素氮', 'BUN', 'urinary', 'abdomen, '血清尿素氮', '["正常", "增高", "严重增高"]'::jsonb, '[]'::jsonb, '肾灌注不足、脱水、出血、肾衰竭'),
('血肌酐', 'Creatinine', 'urinary', 'abdomen, '血清肌酐', '["正常", "增高", "严重增高"]'::jsonb, '[]'::jsonb, '肾小球肾炎、慢性肾功能不全'),
('尿微白蛋白', 'Microalbumin', 'urinary', 'abdomen, '尿液微量白蛋白', '["<20", "30"]'::jsonb, '["阴性", "轻度", "严重"]'::jsonb, '[]'::jsonb, '早期肾功能损伤、肾小管疾病、剧烈运动'),
('血肌酐', 'Serum Creatinine', 'urinary', 'abdomen, '血清肌酐', '["正常", "增高", "严重增高"]'::jsonb, '[]'::jsonb, '肾灌注不足、肌肉萎缩'),
('尿素氮', 'BUN', 'urinary', 'abdomen, '血清尿素氮', '["正常", "增高", "严重增高"]'::jsonb, '[]'::jsonb, '脱水、出血、肾衰竭'),
('胆红素', 'Bilirubin', 'urinary', 'abdomen, '血清胆红素', '["正常", "增高", "严重增高"]'::jsonb, '[]'::jsonb, '肝胆疾病、溶血、阻塞、黄疸'),
('直接胆红素', 'Direct Bilirubin', 'urinary', 'abdomen, '血清直接胆红素', '["正常", "升高", "严重增高"]'::jsonb, '[]'::jsonb, '溶血、胆道阻塞、肝炎'),
('碱性磷酸酶', 'ALP', 'urinary', 'abdomen, '血清碱性磷酸酶', '["正常", "增高', '严重增高"]'::jsonb, '[]'::jsonb, '骨病、甲状旁腺功能亢进'),
('谷氨酰转移酶', 'ALT/GPT', 'urinary', 'abdomen, '血清谷氨酰转移酶', '["正常", "增高", "严重增高"]'::jsonb, '[]'::jsonb, '肝细胞损伤、肝炎、药物损害'),
('谷草转氨酶', 'AST/GOT', 'urinary', 'abdomen, '血清谷草转氨酶', '["正常", "增高", "严重增高"]'::jsonb, '[]'::jsonb, '肝细胞损伤、肝炎、中毒'),
('乳酸脱氢酶', 'LDH', 'urinary', 'abdomen, '血清乳酸脱氢酶', '["正常", "增高", "严重增高"]'::jsonb, '[]'::jsonb, '肝病、剧烈运动、溶血'),
('淀粉酶', 'Amylase', 'urinary', 'abdomen, '血清淀粉酶', '["正常", "增高", "严重增高"]'::jsonb, '[]'::jsonb, '胰腺炎、腮腺炎、巨淀粉血症'),
('脂肪酶', 'Lipase', 'urinary', 'abdomen, '血清脂肪酶', '["正常", "增高", "严重增高"]'::jsonb, '[]'::jsonb, '高脂血症、胰腺炎'),
('白蛋白', 'Albumin', 'urinary', 'abdomen, '血清白蛋白', '["正常", "增高", "严重降低"]'::jsonb, '[]'::jsonb, '肾病、营养不良、慢性病'),
('球蛋白', 'Globulin', 'urinary', 'abdomen, '血清球蛋白', '["正常", "降低", "严重降低"]'::jsonb, '[]'::jsonb, '肾病、免疫系统疾病、骨髓瘤'),
('糖化血红蛋白', 'Hemoglobin A1c', 'urinary', 'abdomen, '血清糖化血红蛋白A1c', '["正常", "降低", "严重降低"]'::jsonb, '[]'::jsonb, '贫血、出血、溶血、红细胞增多'),
('转铁蛋白', 'Transferrin', 'urinary', 'abdomen, '血清转铁蛋白', '["正常", "降低", "严重降低"]'::jsonb, '[]'::jsonb, '['["缺铁", "贫血", "失血", "慢性失血", "铁过量']'::jsonb, '[]'::jsonb, '血色病、营养不良'),
('总铁结合力', 'TIBC', 'urinary', 'abdomen, '血清总铁结合力', '["正常", "降低", "严重降低"]'::jsonb, '[]'::jsonb, '['["铁缺乏", "贫血", "地中海贫血", "慢性失血", "出血"]'::jsonb, '吸收障碍'),
('血红蛋白', 'Hemoglobin', 'urinary', 'abdomen, '血清血红蛋白', '["正常", "降低", "严重降低"]'::jsonb, '[]'::jsonb, '["贫血', '出血', '溶血', '红细胞增多'],
('血细胞比容', 'MCHC', 'urinary', 'abdomen, '红细胞体积百分比', '["正常", "降低", "严重降低"]'::jsonb, '[]::jsonb, '['["贫血", "红细胞减少', '血容量下降']'::jsonb, '[]::jsonb, '[]'::jsonb, '骨髓抑制、贫血'),
('平均红细胞体积', 'MCV', 'urinary', 'abdomen, '单个红细胞平均体积', '["正常", "降低", "严重降低"]'::jsonb, '[]'::jsonb, '[]::jsonb, ['["大细胞性贫血", "小细胞性贫血']'::jsonb, '[]'::jsonb, '[]::jsonb, '['["营养不良", '缺铁", "维生素B12、B6"]'::jsonb, '[]'::jsonb, '[]'::jsonb, []'::jsonb),
('平均血红蛋白含量', 'MCH', 'MCHC', 'urinary', 'abdomen, '单个红细胞平均血红蛋白量', '["正常", "降低", "严重降低"]'::jsonb, '[]'::jsonb, ['["贫血", "出血', "溶血', "红细胞减少"]'::jsonb, []::jsonb, ['["营养不良', "蛋白质缺乏"]'::jsonb),
('平均血小板体积', 'MPV', 'urinary', 'abdomen, '单个血小板平均体积', '["正常", "降低", "严重降低"]'::jsonb, '[]'::jsonb, ['["出血性疾病", "血小板减少']'::jsonb, ['['["血小板减少症", "免疫缺陷"]'::jsonb, ['["ITP", "巨大血小板病"]'::jsonb, ),
('网织血小板', 'Thrombocytopenia', 'urinary', 'abdomen, '血小板聚集度', '["正常", "降低", "严重降低"]'::jsonb, '[]::jsonb, ['["出血性疾病", "凝血因子缺陷", "黏附性增高']'::jsonb, ['["血友病", "血小板减少症", "DIC"]'::jsonb, ),
('凝血酶原时间', 'Prothrombin Time', 'urinary', 'abdomen, '血浆凝血酶原时间', '["正常", "延长", "严重缩短"]'::jsonb, '[]'::jsonb, ['["血友病", "血友病", "维生素K缺乏"]'::jsonb, ['["DIC", "DIC']'::jsonb, ),
('活化部分凝血活酶时间', 'APTT', 'urinary', 'abdomen, '血清活化部分凝血活酶时间', '["正常", "降低", "严重延长"]'::jsonb, '[]'::jsonb, ['["血友病", "维生素K缺乏", "抗凝药物治疗"]'::jsonb, ),
('国际标准化化比值', 'INR', 'urinary', 'abdomen, '国际标准化比值', '["正常", "降低", "严重降低"]'::jsonb, ['["血友病", "维生素K缺乏", "抗凝治疗异常"]'::jsonb, ['["DIC", "IT"]'::jsonb, ),
('纤维蛋白原', 'Fibrinogen', 'urinary', 'abdomen, '血浆纤维蛋白原', '["正常", "降低", "严重降低"]'::jsonb, ['[]'::jsonb, ['["血友病", "肝脏受损", '严重营养不良']'::jsonb, ['["肝硬化", "纤维蛋白原增高"]'::jsonb, ),
('白蛋白', 'Albumin', 'urinary', 'abdomen, '血清白蛋白', '["正常', "降低", "严重降低"]'::jsonb, ['[]'::jsonb, ['["肾病", "营养不良", "多发性骨髓瘤"]'::jsonb, ),
('球蛋白', 'Globulin', 'urinary', 'abdomen, '血清球蛋白', '["正常", "降低", "严重降低"]'::jsonb, ['[]'::jsonb, ['["肾病', '免疫系统疾病', '浆细胞增多']'::jsonb, ),
('C反应蛋白', 'CRP', 'urinary', 'abdomen, '血清C反应蛋白', '["阴性", "轻微", "中度", "严重"]'::jsonb, '[]'::jsonb, ['["炎症", "感染", "组织损伤", "恶性肿瘤"]'::jsonb, ['["血友病"]'::jsonb, ),
('总胆红素', 'TBil', 'urinary', 'abdomen, '血清总胆红素', '["正常", "升高", "严重增高"]'::jsonb, ['["阻塞", "溶血", "贫血", "红细胞增多"]'::jsonb, ['["肝胆疾病", "肝硬化", "溶血", "阻塞"]'::jsonb, ),
('直接胆红素', 'Direct Bilirubin', 'urinary', 'abdomen, '血清直接胆红素', '["正常", "升高", "严重增高"]'::jsonb, ['["溶血", "胆道阻塞", "肝炎", "黄疸"]'::jsonb, []::jsonb, ),
('碱性磷酸酶', 'ALP', 'urinary', 'abdomen, '血清碱性磷酸酶', '["正常", "增高", "严重增高"]'::jsonb, '[]'::jsonb, ['["骨病", "甲状旁腺功能亢进"]'::jsonb, ),

('氢氯噻嗪', 'Hydrochlorothiazide', 'urinary', 'abdomen, '尿液氯含量', '["阴性", "无", "有", "过量"]'::jsonb, []::jsonb, ['["毒物污染", "食盐过量"]'::jsonb, ),
('氨苄新 ', 'Ammonia', 'urinary', 'abdomen, '尿液氨含量', '["阴性", "无", "有", "过量"]'::jsonb, []::jsonb, ['["感染", "接触污染"]'::jsonb, ),
('二氧化碳分压', 'PCO2', 'urinary', 'abdomen, '血清二氧化碳分压', '["正常", "降低", "严重降低"]'::jsonb, ['["呼吸系统疾病", "代谢性疾病", "药物过量"]'::jsonb, ),
('氧分压', 'PO2', 'urinary', 'abdomen, '血清氧气分压', '["正常", "降低", "严重降低"]'::jsonb, ['["缺氧", "一氧化碳中毒", "慢性阻肺']'::jsonb, ),
('酸碱度', 'pH', 'urinary', 'abdomen, '尿液酸碱度', '["正常", "降低", "严重升高"]'::jsonb, ['["酸中毒", "糖尿病酮症酸中毒", "肾结石']'::jsonb, ),
('阴离子间隙', 'Anion Gap', 'urinary', 'abdomen, '血清阴离子间隙', '["正常", "增大", "严重降低"]'::jsonb, []::jsonb, ['["酸碱失衡', "电解质紊乱', '酸中毒']'::jsonb, ),
('二氧化碳总量', 'TCO2', 'urinary', 'abdomen, '血清二氧化碳总量', '["正常", "升高", "严重降低"]'::jsonb, ['["呼吸性酸中毒", "一氧化碳中毒"]'::jsonb, ),
('碳酸氢根', 'HCO3', 'urinary', 'abdomen, '血清碳酸氢根', '["正常", "升高", "严重降低"]'::jsonb, ['["呼吸性酸中毒", "中毒", "药物影响"]'::jsonb, ),
('碳酸氢根离子', 'HCO3', 'urinary', 'abdomen, '血清碳酸氢根离子', '["正常", "升高", "严重降低"]'::jsonb, ['["骨病", "代谢性酸中毒"]'::jsonb, ),
('碳酸氢根', 'Bicarbonate', 'urinary', 'abdomen, '血清碳酸氢根', '["正常", "升高", "严重降低"]'::jsonb, ['["中毒", "药物影响"]'::jsonb, ),
('氯', 'Cl', 'urinary', 'abdomen, '血清氯含量', '["正常", "升高", "严重降低"]'::jsonb, ['["中毒", "污染"]'::jsonb, ),
('钠', 'Na', 'urinary', 'abdomen, '血清钠含量', '["正常', "升高', "严重降低"]'::jsonb, ['["电解质紊乱", "低钠血症"]'::jsonb, ),
('钾', 'K', 'urinary', 'abdomen, '血清钾含量', '["正常", "升高", "严重降低"]'::jsonb, ['["低钾血症", "肾脏疾病"]'::jsonb, ),
('钙', 'Ca', 'urinary', 'abdomen, '血清钙含量', '["正常", "升高", "严重降低"]'::jsonb, ['["骨病", "甲状旁腺功能亢进", '["骨质疏松"]'::jsonb, ),
('磷', 'P', 'urinary', 'abdomen, '血清磷含量', '["正常', "升高", "严重降低"]'::jsonb, ['["骨病", "佝偻病", "肾功能不全"]'::jsonb, ),
('镁', 'Mg', 'urinary', 'abdomen, '血清镁含量', '["正常', "升高", "严重降低']'::jsonb, ['["摄入不足", "酒精"]'::jsonb, ),
('铁', 'Fe', 'urinary', 'abdomen, '血清铁含量', '["正常", "降低", "严重降低"]'::jsonb, ['["贫血", "失血", '缺铁"]'::jsonb, ),
('铜', 'Cu', 'urinary', 'abdomen, '血清铜含量', '["正常', "升高", "严重降低']'::jsonb, ['["肝豆状核变性", 'Wilson病"]'::jsonb, ),
('锌', 'Zn', 'urinary', 'abdomen, '血清锌含量', '["正常", "升高', '严重降低"]'::jsonb, ['["摄入不足", "酒精"]'::jsonb, ),
('硒', 'Se', 'urinary', 'abdomen, '血清硒含量', '["正常", "升高", "严重降低"]'::jsonb, ['["谷胱甘肽肽']'::jsonb, ),
('血β2微球蛋白', 'β2-MG', 'urinary', 'abdomen, '血清β2微球蛋白', '["正常", "降低", "严重降低"]'::jsonb, ['["遗传性高β蛋白血症", "肾病"]'::jsonb, ),
('血沉', 'ESR', 'urinary', 'abdomen, '红细胞沉降速率', '["正常", "降低", "严重降低"]'::jsonb, ['["感染", "炎症", "肿瘤"]'::jsonb, ['["血友病"]'::jsonb, ),
('血型', 'Blood Type', 'urinary', 'abdomen, '血液中红细胞总数', '["正常", "降低", "严重降低']'::jsonb, ['["贫血", "失血", "溶血", "红细胞增多"]'::jsonb, ['["地中海贫血", "输血"]'::jsonb, ),
('红细胞压积', 'PCV', 'urinary', 'abdomen, '红细胞压积', '["正常", "降低", "严重降低"]'::jsonb, ['["贫血", "出血", "溶血", '红细胞减少"]'::jsonb, ['["营养不良", "缺铁", "维生素B12、B6"]'::jsonb, ),
('血红蛋白', 'HbA1c', 'urinary', 'abdomen, '单个红细胞平均血红蛋白量', '["正常", "降低", "严重降低"]'::jsonb, ['["贫血", "出血', "溶血', "红细胞增多']'::jsonb, ),
('凝血酶原时间', 'Prothrombin Time', 'urinary', 'abdomen, '血浆凝血酶原时间', '["正常", "延长", "严重缩短"]'::jsonb, ['["血友病", "血友病", "维生素K缺乏"]'::jsonb, ),
('活化部分凝血活酶时间', 'APTT', 'urinary', 'abdomen, '血清活化部分凝血活酶时间', '["正常", "降低", "严重延长"]'::jsonb, ['["血友病", "维生素K缺乏", "抗凝药物治疗"]'::jsonb, ),
('国际标准化比值', 'INR', 'urinary', 'abdomen, 'international normalized ratio', '["正常", "降低", "严重降低"]'::jsonb, ['["血友病", "维生素K缺乏", "抗凝治疗异常"]'::jsonb, ),
('纤维蛋白原', 'Fibrinogen', 'urinary', 'abdomen, '血浆纤维蛋白原', '["正常", "降低", "严重降低']'::jsonb, ['["肾病", "营养不良", '多发性骨髓瘤"]'::jsonb, ),
('白蛋白', 'Albumin', 'urinary', 'abdomen, '血清白蛋白', '["正常", "降低", "严重降低']'::jsonb, ['["肾病', "营养不良", "多发性骨髓瘤"]'::jsonb, ),
('球蛋白', 'Globulin', 'urinary, 'abdomen, '血清球蛋白', '["正常", "降低", "严重降低"]'::jsonb, ['["肾病', '免疫系统疾病', '浆细胞增多']'::jsonb, ),
('C反应蛋白', 'CRP', 'urinary', 'abdomen, 'serum C反应蛋白', '["阴性", "轻微", "中度", "严重"]'::jsonb, ['["炎症", "感染", "组织损伤", "恶性肿瘤"]'::jsonb, ['["血友病"]'::jsonb, ),
('总胆红素', 'TBil', 'urinary, 'abdomen, '血清总胆红素', '["正常", "升高", "严重增高']'::jsonb, ['["阻塞', "溶血", "贫血", "红细胞增多"]'::jsonb, ['["肝胆疾病", "肝硬化", "溶血", "阻塞"]'::jsonb, ),
('直接胆红素', 'Direct Bilirubin', 'urinary, 'abdomen, '血清直接胆红素', '["正常", "升高", "严重增高"]'::jsonb, ['["溶血", "胆道阻塞", "肝炎", "黄疸"]'::jsonb, []::jsonb, ),
('碱性磷酸酶', 'ALP', 'urinary', 'abdomen, '血清碱性磷酸酶', '["正常", "升高", "严重增高"]'::jsonb, ['["骨病", "甲状旁腺功能亢进"]'::jsonb, ),
('氢氯噻嗪', 'Hydrochlorothiazide', 'urinary', 'abdomen, '尿液氯含量', '["阴性", "无", "有", "过量"]'::jsonb, []::jsonb, ['["毒物污染", "食盐过量"]'::jsonb, ),
('氨苄新 ', 'Ammonia', 'urinary', 'abdomen, '尿液氨含量', '["阴性", "无", "有", "过量"]'::jsonb, []::jsonb, ['["感染", "接触污染"]'::jsonb, ),
('二氧化碳分压', 'PCO2', 'urinary, 'abdomen, '血清二氧化碳分压', '["正常", "升高", "严重降低']'::jsonb, ['["呼吸性酸中毒', "一氧化碳中毒", "慢性阻肺']'::jsonb, ),
('酸碱度', 'pH', 'urinary', 'abdomen, '尿液酸碱度', '["正常", "降低", "严重升高"]'::jsonb, ['["酸中毒", "糖尿病酮症酸中毒", "肾结石"]'::jsonb, ),
('阴离子间隙', 'Anion Gap', 'urinary', 'abdomen, '血清阴离子间隙', '["正常", "增大", "严重降低"]'::jsonb, []::jsonb, ['["酸碱失衡", "电解质紊乱", "酸中毒']'::jsonb, ),
('二氧化碳总量', 'TCO2', 'urinary, 'abdomen, '血清二氧化碳总量', '["正常", "升高", "严重降低"]'::jsonb, ['["呼吸性酸中毒", "一氧化碳中毒"]'::jsonb, ),
('碳酸氢根', 'HCO3', 'urinary', 'abdomen, '血清碳酸氢根', '["正常", "升高", "严重降低"]'::jsonb, ['["中毒", "药物影响"]'::jsonb, ),
('氯', 'Cl', 'urinary', 'abdomen, '血清氯含量', '["正常", "升高", "严重降低"]'::jsonb, ['["中毒", "污染"]::jsonb, ),
('钠', 'Na', 'urinary, 'abdomen, '血清钠含量', '["正常", "升高", "严重降低"]'::jsonb, ['["电解质紊乱", "低钠血症"]'::jsonb, ),
('钾', 'K', 'urinary, 'abdomen, '血清钾含量', '["正常", "升高", "严重降低"]'::jsonb, ['["低钾血症", "肾脏疾病"]'::jsonb, ),
('钙', 'Ca', 'urinary, 'abdomen, '血清钙含量', '["正常", "升高", "严重降低']'::jsonb, ['["骨病", "甲状旁腺功能亢进", '["骨质疏松"]'::jsonb, ),
('磷', 'P', 'urinary, 'abdomen, '血清磷含量', '["正常", "升高", "严重降低"]'::jsonb, ['["摄入不足", "酒精"]'::jsonb, ),
('铁', 'Fe', 'urinary, 'abdomen, '血清铁含量', '["正常", "升高', "严重降低"]'::jsonb, ['["贫血", "失血", "缺铁"]'::jsonb, ),
('铜', 'Cu', 'urinary, 'abdomen, '血清铜含量', '["正常", "升高", "严重降低"]::jsonb, ['["肝豆状核变性", "Wilson病"]'::jsonb, ),
('锌', 'Zn', 'urinary, 'abdomen, '血清锌含量', '["正常", "升高", "严重降低"]'::jsonb, ['["摄入不足", "酒精"]'::jsonb, ),
('硒', 'Se', 'urinary, 'abdomen, '血清硒含量', '["正常", "升高', "严重降低"]::jsonb, ['["谷胱甘肽肽"]'::jsonb, ),
('血β2微球蛋白', 'β2-MG', 'urinary', 'abdomen, '血清β2微球蛋白', '["正常", "降低", "严重降低"]'::jsonb, ['["遗传性高β蛋白血症", "肾病"]'::jsonb, ),
('血红蛋白', 'HbA1c', 'urinary, 'abdomen, '单个红细胞平均血红蛋白量', '["正常", "降低", "严重降低"]'::jsonb, ['["贫血", "出血", "溶血", "红细胞增多"]'::jsonb, ),
('转铁蛋白', 'Transferrin', 'urinary, 'abdomen, '血清转铁蛋白', '["正常", "降低", "严重降低"]'::jsonb, ['["缺铁", "贫血", "失血", "慢性失血", "铁过量"]'::jsonb, ),
('总铁结合力', 'TIBC', 'urinary, 'abdomen, '血清总铁结合力', '["正常', "降低", "严重降低']'::jsonb, ['["贫血", "出血", "溶血", "红细胞增多"]'::jsonb, ['["营养不良", "缺铁", "维生素B12、B6"]'::jsonb, ['["地中海贫血", "输血"]'::jsonb, ),
('平均红细胞体积', 'MCV', 'urinary, 'abdomen, '单个红细胞平均体积', '["正常", "降低", "严重降低"]'::jsonb, ['["大细胞性贫血", "小细胞性贫血"]'::jsonb, ['["营养不良", "缺铁", "维生素B12、B6"]'::jsonb, ),
('平均血红蛋白含量', 'MCH', 'MCHC', 'urinary', 'abdomen, '单个红细胞平均血红蛋白量', '["正常", "降低", "严重降低"]'::jsonb, ['["贫血", "出血", "溶血", "红细胞增多"]'::jsonb, ['["营养不良", "蛋白质缺乏"]'::jsonb, ),
('平均血小板体积', 'MPV', 'urinary, 'abdomen, '单个血小板平均体积', '["正常", "降低', "严重降低']'::jsonb, ['["出血性疾病", "血小板减少症", "免疫缺陷"]'::jsonb, ['["ITP", "巨大血小板病"]'::jsonb, ),
('网织血小板', 'Thrombocytopenia', 'urinary, 'abdomen, '血小板聚集度', '["正常", "降低", "严重降低"]'::jsonb, ['["出血性疾病", "血小板减少", "凝血因子缺陷", "黏附性增高"]'::jsonb, ),
('凝血酶原时间', 'Prothrombin Time', 'urinary, 'abdomen, '血浆凝血酶原时间', '["正常", "延长", "严重缩短"]'::jsonb, ['["血友病", "血友病", "维生素K缺乏"]'::jsonb, ),
('活化部分凝血活酶时间', 'APTT', 'urinary, 'abdomen, '血清活化部分凝血活酶时间', '["正常", "降低", "严重延长"]'::jsonb, ['["血友病", "维生素K缺乏", "抗凝药物治疗']'::jsonb, ),
('国际标准化比值', 'INR', 'urinary, 'abdomen, 'international normalized ratio', '["正常", "降低", "严重降低"]'::jsonb, ['["血友病", "维生素K缺乏", "抗凝治疗异常"]'::jsonb, ),
('纤维蛋白原', 'Fibrinogen', 'urinary, 'abdomen, '血浆纤维蛋白原', '["正常", "降低', "严重降低"]'::jsonb, ['["肾病", "营养不良", "多发性骨髓瘤"]'::jsonb, ),
('白蛋白', 'Albumin', 'urinary, 'abdomen, '血清白蛋白', ["正常", "降低", "严重降低"]'::jsonb, ['["肾病", "营养不良", "多发性骨髓瘤"]'::jsonb, ),
('球蛋白', 'Globulin', 'urinary, 'abdomen, '血清球蛋白', ["正常", "降低", "严重降低"]'::jsonb, ['["肾病', "免疫系统疾病", "浆细胞增多"]'::jsonb, ),
('C反应蛋白', 'CRP', 'urinary, 'abdomen, 'serum C反应蛋白', ["阴性", "轻微", "中度", "严重"]'::jsonb, ['["炎症", "感染", "组织损伤", "恶性肿瘤"]'::jsonb, ['["血友病"]'::jsonb, ),
('总胆红素', 'TBil', 'urinary, 'abdomen, '血清总胆红素', '["正常", "升高', "严重增高"]'::jsonb, ['["阻塞', "溶血", "贫血', "红细胞增多"]'::jsonb, ['["肝胆疾病", "肝硬化", "溶血', "阻塞']'::jsonb, ),
('直接胆红素', 'Direct Bilirubin', 'urinary, 'abdomen, '血清直接胆红素', '["正常", "升高", "严重增高"]'::jsonb, ['["溶血", "胆道阻塞", "肝炎", "黄疸']'::jsonb, []::jsonb, ),
('碱性磷酸酶', 'ALP', 'urinary, 'abdomen, '血清碱性磷酸酶', ["正常", "升高', "严重增高"]'::jsonb, ['["骨病", "甲状旁腺功能亢进"]'::jsonb, ),
('氢氯噻嗪', 'Hydrochlorothiazide', 'urinary, 'abdomen, '尿液氯含量', '["阴性", "无", "有", "过量"]'::jsonb, []::jsonb, ['["毒物污染", "食盐过量"]'::jsonb, ),
('氨苄新 ', 'Ammonia', 'urinary, 'abdomen, '尿液氨含量', '["阴性", "无", "有", "过量"]'::jsonb, []::jsonb, ['["感染", "接触污染"]'::jsonb, ),
('二氧化碳分压', 'PCO2', 'urinary, 'abdomen, '血清二氧化碳分压', '["正常', "升高", "严重降低']'::jsonb, ['["呼吸性酸中毒", "一氧化碳中毒", "慢性阻肺']'::jsonb, ),
('酸碱度', 'pH', 'urinary, 'abdomen, '尿液酸碱度', '["正常", "降低", "严重升高"]'::jsonb, ['["酸中毒", "糖尿病酮症酸中毒', "肾结石']::jsonb, ),
('阴离子间隙', 'Anion Gap', 'urinary, 'abdomen, '血清阴离子间隙', '["正常", "增大", "严重降低"]'::jsonb, []::jsonb, ['["酸碱失衡", "电解质紊乱", "酸中毒']'::jsonb, ),
('二氧化碳总量', 'TCO2', 'urinary, 'abdomen, '血清二氧化碳总量', '["正常', "升高', "严重降低"]'::jsonb, ['["呼吸性酸中毒', "一氧化碳中毒", "慢性阻肺']'::jsonb, ),
('碳酸氢根', 'HCO3', 'urinary, 'abdomen, '血清碳酸氢根', '["正常", "升高", "严重降低"]'::jsonb, ['["中毒", "药物影响"]'::jsonb, ),
('氯', 'Cl', 'urinary, 'abdomen, '血清氯含量', '["正常", "升高', "严重降低"]'::jsonb, ['["毒物污染", "食盐过量"]'::jsonb, ),
('钠', 'Na', 'urinary, 'abdomen, '血清钠含量', '["正常", "升高", "严重降低"]'::jsonb, ['["电解质紊乱", "低钠血症"]'::jsonb, ),
('钾', 'K', 'urinary, 'abdomen, '血清钾含量', '["正常', "升高", "严重降低"]'::jsonb, ['["低钾血症", "肾脏疾病"]'::jsonb, ),
('钙', 'Ca', 'urinary, 'abdomen, '血清钙含量', '["正常", "升高", "严重降低"]'::jsonb, ['["骨病", "甲状旁腺功能亢进", "["骨质疏松症"]'::jsonb, ),
('镁', 'Mg', 'urinary, 'abdomen, '血清镁含量', '["正常", "升高", "严重降低']'::jsonb, ['["摄入不足", "酒精"]'::jsonb, ),
('铁', 'Fe', 'urinary, 'abdomen, 'serum铁含量', '["正常', "升高', "严重降低"]'::jsonb, ['["贫血", "失血", "缺铁"]'::jsonb, ),
('铜', 'Cu', 'urinary, 'abdomen, '血清铜含量', '["正常", "升高", "严重降低"]'::jsonb, ['["肝豆状核变性", "Wilson病"]'::jsonb, ),
('锌', 'Zn', 'urinary, 'abdomen, 'serum锌含量', ["normal", "升高', "严重降低"]'::jsonb, ['["摄入不足", "酒精"]'::jsonb, ),
('硒', 'Se', 'urinary, 'abdomen, 'serum硒含量', ["正常", "升高", "严重降低"]'::jsonb, ['["谷胱甘肽肽"]'::jsonb, ),
('血β2微球蛋白', 'β2-MG', 'urinary, 'abdomen, '血清β2微球蛋白', ["正常", "降低", "严重降低"]'::jsonb, ['["遗传性高β蛋白血症", "肾病"]'::jsonb, ),
('转铁蛋白', 'Transferrin', 'urinary, 'abdomen, '血清转铁蛋白', ["正常", "降低", "严重降低"]'::jsonb, ['["缺铁", "贫血", "失血", "慢性失血", "铁过量"]'::jsonb, ),
('总铁结合力', 'TIBC', 'urinary, 'abdomen, '血清总铁结合力', ["正常", "降低", "严重降低"]'::jsonb, ['["贫血", "出血", "溶血", "红细胞增多"]'::jsonb, ['["营养不良", "缺铁", "维生素B12、B6"]'::jsonb, ['["地中海贫血", "输血"]'::jsonb, ),
('平均红细胞体积', 'MCV', 'urinary, 'abdomen, '单个红细胞平均体积', ["正常", "降低", "严重降低"]'::jsonb, ['["大细胞性贫血", "小细胞性贫血"]'::jsonb, ['["营养不良", "缺铁", "维生素B12、B6"]'::jsonb, ),
('平均血红蛋白含量', 'MCH', 'MCHC', 'urinary, 'abdomen, '单个红细胞平均血红蛋白量', ["正常", "降低", "严重降低"]'::jsonb, ['["贫血", "出血", "溶血", "红细胞增多"]'::jsonb, ['["营养不良", "蛋白质缺乏"]'::jsonb, ),
('平均血小板体积', 'MPV', 'urinary, 'abdomen, '单个血小板平均体积', ["正常", "降低", "严重降低']'::jsonb, ['["出血性疾病", "血小板减少症", "免疫缺陷"]'::jsonb, ['["ITP", "巨大血小板病"]'::jsonb, ),
('网织血小板', 'Thrombocytopenia', 'urinary, 'abdomen, '血小板聚集度', ["正常", "降低", "严重降低"]'::jsonb, ['["出血性疾病", "血小板减少", "凝血因子缺陷", "黏附性增高"]'::jsonb, ),
('凝血酶原时间', 'Prothrombin Time', 'urinary, 'abdomen, '血浆凝血酶原时间', ["正常", "延长", "严重缩短"]'::jsonb, ['["血友病", "血友病", "维生素K缺乏"]'::jsonb, ),
('活化部分凝血活酶时间', 'APTT', 'urinary, 'abdomen, '血清活化部分凝血活酶时间', ["正常", "降低", "严重延长"]'::jsonb, ['["血友病", "维生素K缺乏", "抗凝药物治疗']::jsonb, ),
('国际标准化比值', 'INR', 'urinary, 'abdomen, 'international normalized ratio', ["正常", "降低", "严重降低"]'::jsonb, ['["血友病", "维生素K缺乏", "抗凝治疗异常"]'::jsonb, ['["DIC", "IT"]'::jsonb, ),
('纤维蛋白原', 'Fibrinogen', 'urinary, 'abdomen, '血浆纤维蛋白原', ["正常", "降低", "严重降低"]'::jsonb, ['["肾病", "营养不良", "多发性骨髓瘤"]'::jsonb, ),
('白蛋白', 'Albumin', 'urinary, 'abdomen, '血清白蛋白', ["正常", "降低", "严重降低"]'::jsonb, ['["肾病", "营养不良", "多发性骨髓瘤"]'::jsonb, ),
('球蛋白', 'Globulin', 'urinary, 'abdomen, '血清球蛋白', ["正常", "降低', "严重降低"]'::jsonb, ['["免疫系统疾病", "浆细胞增多"]'::jsonb, ),
('C反应蛋白', 'CRP', 'urinary, 'abdomen, 'serum C反应蛋白', ["阴性", "轻微", "中度", "严重"]'::jsonb, ['["炎症", "感染", "组织损伤", "恶性肿瘤"]'::jsonb, ['["血友病"]'::jsonb, ),
('总胆红素', 'TBil', 'urinary, 'abdomen, '血清总胆红素', ["正常", "升高", "严重增高']'::jsonb, ['["阻塞", "溶血", "贫血", "红细胞增多"]'::jsonb, ['["肝胆疾病", "肝硬化', "溶血', "阻塞"]'::jsonb, ),
('直接胆红素', 'Direct Bilirubin', 'urinary, 'abdomen, '血清直接胆红素', ["正常", "升高", "严重增高"]'::jsonb, ['["溶血", "胆道阻塞", "肝炎", "黄疸']'::jsonb, []::jsonb, );

SELECT '疾病数据中心数据库初始化完成！';
