-- ============================================================================
-- CDR 病案和手术相关表
-- ============================================================================

-- 1. 病案首页表（住院病案）
CREATE TABLE IF NOT EXISTS cdr_medical_record (
    id BIGSERIAL PRIMARY KEY,
    empi VARCHAR(50) NOT NULL,
    visit_id VARCHAR(50),
    visit_type VARCHAR(20),              -- 门诊/住院
    record_no VARCHAR(50),               -- 病案号
    admission_date TIMESTAMP,            -- 入院日期
    discharge_date TIMESTAMP,            -- 出院日期
    dept_code VARCHAR(20),               -- 科室代码
    dept_name VARCHAR(100),              -- 科室名称
    ward_name VARCHAR(50),               -- 病区名称
    bed_no VARCHAR(20),                  -- 床号
    attending_doctor VARCHAR(50),        -- 主治医师
    chief_doctor VARCHAR(50),            -- 主任医师
    resident_doctor VARCHAR(50),         -- 住院医师
    admission_diagnosis TEXT,            -- 入院诊断
    discharge_diagnosis TEXT,            -- 出院诊断
    discharge_diagnosis_icd TEXT,        -- 出院诊断ICD编码
    chief_complaint TEXT,                -- 主诉
    present_illness TEXT,                -- 现病史
    past_history TEXT,                   -- 既往史
    personal_history TEXT,               -- 个人史
    family_history TEXT,                 -- 家族史
    physical_exam TEXT,                  -- 体格检查
    auxiliary_exam TEXT,                 -- 辅助检查
    treatment_summary TEXT,              -- 治疗经过
    discharge_instruction TEXT,          -- 出院医嘱
    discharge_condition VARCHAR(50),     -- 出院情况
    total_cost DECIMAL(12,2),            -- 总费用
    record_status VARCHAR(20),           -- 病案状态
    quality_score INTEGER,               -- 质控评分
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE cdr_medical_record IS '病案首页表';

-- 2. 手术记录表
CREATE TABLE IF NOT EXISTS cdr_surgery_record (
    id BIGSERIAL PRIMARY KEY,
    empi VARCHAR(50) NOT NULL,
    visit_id VARCHAR(50),
    surgery_no VARCHAR(50),              -- 手术编号
    surgery_date TIMESTAMP,              -- 手术日期
    surgery_name VARCHAR(200),           -- 手术名称
    surgery_code VARCHAR(20),            -- 手术代码(ICD-9-CM)
    surgery_type VARCHAR(50),            -- 手术类型
    surgery_level VARCHAR(20),           -- 手术等级
    incision_type VARCHAR(20),           -- 切口类型
    wound_healing VARCHAR(20),           -- 伤口愈合等级
    anesthesia_method VARCHAR(50),       -- 麻醉方式
    anesthesia_doctor VARCHAR(50),       -- 麻醉医师
    surgeon VARCHAR(50),                 -- 术者
    first_assistant VARCHAR(50),         -- 一助
    second_assistant VARCHAR(50),        -- 二助
    surgery_duration INTEGER,            -- 手术时长(分钟)
    intraoperative_blood_loss INTEGER,   -- 术中出血量(ml)
    intraoperative_blood_transfusion INTEGER, -- 术中输血量(ml)
    preoperative_diagnosis TEXT,         -- 术前诊断
    postoperative_diagnosis TEXT,        -- 术后诊断
    surgery_findings TEXT,               -- 术中所见
    surgery_process TEXT,                -- 手术过程
    pathology_findings TEXT,             -- 病理所见
    implant_material TEXT,               -- 植入材料
    surgery_outcome VARCHAR(50),         -- 手术结局
    complication TEXT,                   -- 并发症
    dept_code VARCHAR(20),               -- 科室代码
    dept_name VARCHAR(100),              -- 科室名称
    operating_room VARCHAR(50),          -- 手术室
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE cdr_surgery_record IS '手术记录表';

-- 3. 手术明细表（手术步骤）
CREATE TABLE IF NOT EXISTS cdr_surgery_detail (
    id BIGSERIAL PRIMARY KEY,
    surgery_id BIGINT NOT NULL,          -- 关联手术记录
    step_order INTEGER,                  -- 步骤顺序
    step_name VARCHAR(200),              -- 步骤名称
    step_description TEXT,               -- 步骤描述
    start_time TIMESTAMP,                -- 开始时间
    end_time TIMESTAMP,                  -- 结束时间
    duration INTEGER,                    -- 持续时间(分钟)
    operator VARCHAR(50),                -- 操作者
    notes TEXT,                          -- 备注
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (surgery_id) REFERENCES cdr_surgery_record(id)
);

COMMENT ON TABLE cdr_surgery_detail IS '手术步骤明细表';

-- 4. 麻醉记录表
CREATE TABLE IF NOT EXISTS cdr_anesthesia_record (
    id BIGSERIAL PRIMARY KEY,
    empi VARCHAR(50) NOT NULL,
    surgery_id BIGINT,                   -- 关联手术记录
    anesthesia_no VARCHAR(50),           -- 麻醉编号
    anesthesia_date TIMESTAMP,           -- 麻醉日期
    anesthesia_method VARCHAR(50),       -- 麻醉方法
    anesthesia_doctor VARCHAR(50),       -- 麻醉医师
    anesthesia_nurse VARCHAR(50),        -- 麻醉护士
    asa_grade VARCHAR(10),               -- ASA分级
    preoperative_assessment TEXT,        -- 术前评估
    anesthesia_induction TEXT,           -- 麻醉诱导
    anesthesia_maintenance TEXT,         -- 麻醉维持
    anesthesia_emergence TEXT,           -- 麻醉苏醒
    vital_signs JSONB,                   -- 生命体征记录
    medication_record JSONB,             -- 用药记录
    fluid_record JSONB,                  -- 输液记录
    blood_transfusion_record JSONB,      -- 输血记录
    anesthesia_duration INTEGER,         -- 麻醉时长(分钟)
    anesthesia_outcome VARCHAR(50),      -- 麻醉结局
    adverse_event TEXT,                  -- 不良事件
    post_anesthesia_care TEXT,           -- 术后麻醉护理
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE cdr_anesthesia_record IS '麻醉记录表';

-- 5. 护理记录表
CREATE TABLE IF NOT EXISTS cdr_nursing_record (
    id BIGSERIAL PRIMARY KEY,
    empi VARCHAR(50) NOT NULL,
    visit_id VARCHAR(50),
    record_date TIMESTAMP,               -- 记录日期
    record_type VARCHAR(50),             -- 记录类型
    nurse_name VARCHAR(50),              -- 护士姓名
    nursing_grade VARCHAR(20),           -- 护理等级
    consciousness VARCHAR(20),           -- 意识状态
    diet_type VARCHAR(50),               -- 饮食类型
    activity_level VARCHAR(50),          -- 活动能力
    skin_condition TEXT,                 -- 皮肤情况
    pressure_ulcer_risk VARCHAR(20),     -- 压疮风险
    fall_risk VARCHAR(20),               -- 跌倒风险
    pain_score INTEGER,                  -- 疼痛评分
    vital_signs JSONB,                   -- 生命体征
    nursing_measures TEXT,               -- 护理措施
    special_care TEXT,                   -- 特殊护理
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE cdr_nursing_record IS '护理记录表';

-- 6. 输血记录表
CREATE TABLE IF NOT EXISTS cdr_blood_transfusion (
    id BIGSERIAL PRIMARY KEY,
    empi VARCHAR(50) NOT NULL,
    visit_id VARCHAR(50),
    surgery_id BIGINT,
    transfusion_date TIMESTAMP,          -- 输血日期
    blood_type VARCHAR(10),              -- 血型
    rh_factor VARCHAR(10),               -- Rh因子
    blood_product_type VARCHAR(50),      -- 血制品类型
    blood_volume INTEGER,                -- 输血量(ml)
    blood_bag_no VARCHAR(50),            -- 血袋号
    blood_source VARCHAR(50),            -- 血液来源
    cross_match_result VARCHAR(20),      -- 交叉配血结果
    transfusion_reason TEXT,             -- 输血原因
    pre_transfusion_test JSONB,          -- 输血前检测
    adverse_reaction TEXT,               -- 不良反应
    transfusion_outcome VARCHAR(50),     -- 输血结局
    doctor_name VARCHAR(50),             -- 医师
    nurse_name VARCHAR(50),              -- 护士
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE cdr_blood_transfusion IS '输血记录表';

-- 7. 病理检查记录表
CREATE TABLE IF NOT EXISTS cdr_pathology_report (
    id BIGSERIAL PRIMARY KEY,
    empi VARCHAR(50) NOT NULL,
    surgery_id BIGINT,
    pathology_no VARCHAR(50) UNIQUE,     -- 病理编号
    specimen_date TIMESTAMP,             -- 取材日期
    report_date TIMESTAMP,               -- 报告日期
    specimen_type VARCHAR(50),           -- 标本类型
    specimen_site VARCHAR(100),          -- 取材部位
    specimen_count INTEGER,              -- 标本数量
    clinical_diagnosis TEXT,             -- 临床诊断
    gross_description TEXT,              -- 大体描述
    microscopy_description TEXT,         -- 镜下描述
    pathology_diagnosis TEXT,            -- 病理诊断
    pathology_diagnosis_code VARCHAR(20), -- 病理诊断编码
    icd_o_code VARCHAR(20),              -- ICD-O编码
    tumor_grade VARCHAR(20),             -- 肿瘤分级
    tumor_stage VARCHAR(20),             -- 肿瘤分期
    immunohistochemistry JSONB,          -- 免疫组化结果
    molecular_pathology JSONB,           -- 分子病理
    special_stains JSONB,                -- 特殊染色
    pathologist VARCHAR(50),             -- 病理医师
    reviewer VARCHAR(50),                -- 审核医师
    report_status VARCHAR(20),           -- 报告状态
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE cdr_pathology_report IS '病理检查记录表';

-- 8. 创建索引
CREATE INDEX IF NOT EXISTS idx_cdr_medical_record_empi ON cdr_medical_record(empi);
CREATE INDEX IF NOT EXISTS idx_cdr_medical_record_visit ON cdr_medical_record(visit_id);
CREATE INDEX IF NOT EXISTS idx_cdr_medical_record_date ON cdr_medical_record(admission_date);
CREATE INDEX IF NOT EXISTS idx_cdr_surgery_record_empi ON cdr_surgery_record(empi);
CREATE INDEX IF NOT EXISTS idx_cdr_surgery_record_visit ON cdr_surgery_record(visit_id);
CREATE INDEX IF NOT EXISTS idx_cdr_surgery_record_date ON cdr_surgery_record(surgery_date);
CREATE INDEX IF NOT EXISTS idx_cdr_anesthesia_record_empi ON cdr_anesthesia_record(empi);
CREATE INDEX IF NOT EXISTS idx_cdr_nursing_record_empi ON cdr_nursing_record(empi);
CREATE INDEX IF NOT EXISTS idx_cdr_blood_transfusion_empi ON cdr_blood_transfusion(empi);
CREATE INDEX IF NOT EXISTS idx_cdr_pathology_report_empi ON cdr_pathology_report(empi);

-- 9. 插入测试数据

-- 病案首页测试数据
INSERT INTO cdr_medical_record (empi, visit_id, visit_type, record_no, admission_date, discharge_date, dept_code, dept_name, ward_name, bed_no, attending_doctor, admission_diagnosis, discharge_diagnosis, chief_complaint, present_illness, discharge_condition, total_cost, record_status)
SELECT 
    p.patient_no,
    'V' || to_char(CURRENT_DATE - (random() * 365)::integer, 'YYYYMMDD') || LPAD(p.id::text, 4, '0'),
    '住院',
    'MR' || to_char(CURRENT_DATE - (random() * 365)::integer, 'YYYY') || LPAD(p.id::text, 5, '0'),
    CURRENT_DATE - (random() * 30 + 10)::integer,
    CURRENT_DATE - (random() * 10)::integer,
    'XINNEI',
    '心内科',
    '心内科一病区',
    (random() * 20 + 1)::text || '床',
    '王明',
    '胸闷待查',
    p.medical_history::text,
    '胸闷、气短1周',
    '患者1周前无明显诱因出现胸闷、气短，活动后加重...',
    '治愈',
    (random() * 20000 + 5000)::decimal(12,2),
    '已归档'
FROM patients p
WHERE p.id <= 20
LIMIT 20;

-- 手术记录测试数据
INSERT INTO cdr_surgery_record (empi, visit_id, surgery_no, surgery_date, surgery_name, surgery_code, surgery_type, surgery_level, anesthesia_method, surgeon, surgery_duration, intraoperative_blood_loss, preoperative_diagnosis, postoperative_diagnosis, surgery_findings, surgery_process, surgery_outcome, dept_code, dept_name)
SELECT 
    p.patient_no,
    'V' || to_char(CURRENT_DATE - (random() * 180)::integer, 'YYYYMMDD') || LPAD(p.id::text, 4, '0'),
    'S' || to_char(CURRENT_DATE - (random() * 180)::integer, 'YYYYMMDD') || LPAD((random() * 1000)::int::text, 4, '0'),
    CURRENT_DATE - (random() * 180)::integer,
    (ARRAY['冠脉造影术', '冠脉支架植入术', '心脏起搏器植入术', '瓣膜置换术', '冠状动脉搭桥术'])[floor(random() * 5 + 1)],
    (ARRAY['00.66', '36.07', '37.80', '35.20', '36.10'])[floor(random() * 5 + 1)],
    '治疗性手术',
    (ARRAY['一级', '二级', '三级', '四级'])[floor(random() * 4 + 1)],
    (ARRAY['全身麻醉', '局部麻醉', '椎管内麻醉', '复合麻醉'])[floor(random() * 4 + 1)],
    '王明',
    (random() * 180 + 60)::int,
    (random() * 500 + 50)::int,
    '冠心病',
    '冠心病',
    '术中见冠状动脉狭窄...',
    '常规消毒铺巾，逐层切开...',
    '成功',
    'XINNEI',
    '心内科'
FROM patients p
WHERE p.id <= 15
LIMIT 15;

-- 病理检查测试数据
INSERT INTO cdr_pathology_report (empi, surgery_id, pathology_no, specimen_date, report_date, specimen_type, specimen_site, clinical_diagnosis, pathology_diagnosis, tumor_grade, tumor_stage, pathologist, report_status)
SELECT 
    p.patient_no,
    (random() * 15 + 1)::int,
    'P' || to_char(CURRENT_DATE - (random() * 180)::integer, 'YYYYMMDD') || LPAD((random() * 1000)::int::text, 4, '0'),
    CURRENT_DATE - (random() * 180)::integer,
    CURRENT_DATE - (random() * 180)::integer + 3,
    (ARRAY['组织活检', '切除标本', '穿刺标本'])[floor(random() * 3 + 1)],
    (ARRAY['心脏', '肺部', '肝脏', '胃', '结肠'])[floor(random() * 5 + 1)],
    '肿物待查',
    (ARRAY['炎症性改变', '良性肿瘤', '恶性肿瘤', '正常组织'])[floor(random() * 4 + 1)],
    (ARRAY['I级', 'II级', 'III级', NULL])[floor(random() * 4 + 1)],
    (ARRAY['T1N0M0', 'T2N0M0', 'T2N1M0', NULL])[floor(random() * 4 + 1)],
    '张伟',
    '已审核'
FROM patients p
WHERE p.id <= 10
LIMIT 10;

-- 输出统计
SELECT '病案记录' as type, COUNT(*) as count FROM cdr_medical_record
UNION ALL
SELECT '手术记录', COUNT(*) FROM cdr_surgery_record
UNION ALL
SELECT '病理报告', COUNT(*) FROM cdr_pathology_report;

\echo '================================================'
\echo 'CDR病案和手术相关表创建完成！'
\echo '================================================'
