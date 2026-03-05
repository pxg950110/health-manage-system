-- ============================================================================
-- 专病管理系统数据库表
-- 版本: V1.0.13
-- 说明: 构建CDR->专病库->指标体系->统计分析->AI论文生成的完整数据流水线
-- ============================================================================

-- ============================================================================
-- 1. 专病定义表
-- ============================================================================

CREATE TABLE IF NOT EXISTS disease_definition (
    id BIGSERIAL PRIMARY KEY,
    disease_code VARCHAR(50) UNIQUE NOT NULL,
    disease_name VARCHAR(100) NOT NULL,
    icd10_codes TEXT,
    category VARCHAR(50),
    description TEXT,
    inclusion_criteria TEXT,
    exclusion_criteria TEXT,
    status VARCHAR(20) DEFAULT 'active',
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE disease_definition IS '专病定义表';
COMMENT ON COLUMN disease_definition.disease_code IS '专病编码(唯一标识)';
COMMENT ON COLUMN disease_definition.disease_name IS '专病名称';
COMMENT ON COLUMN disease_definition.icd10_codes IS '关联ICD-10编码(JSON数组)';
COMMENT ON COLUMN disease_definition.category IS '疾病分类(慢性病/急性病/遗传病)';
COMMENT ON COLUMN disease_definition.description IS '疾病描述';
COMMENT ON COLUMN disease_definition.inclusion_criteria IS '纳入标准';
COMMENT ON COLUMN disease_definition.exclusion_criteria IS '排除标准';
COMMENT ON COLUMN disease_definition.status IS '状态(active/inactive)';

-- ============================================================================
-- 2. 专病患者表
-- ============================================================================

CREATE TABLE IF NOT EXISTS disease_patient (
    id BIGSERIAL PRIMARY KEY,
    disease_id BIGINT NOT NULL,
    empi VARCHAR(50) NOT NULL,
    patient_id BIGINT,
    enrollment_date DATE,
    stage VARCHAR(50),
    severity VARCHAR(20),
    risk_level VARCHAR(20),
    comorbidities TEXT,
    status VARCHAR(20) DEFAULT 'active',
    last_visit_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (disease_id) REFERENCES disease_definition(id)
);

COMMENT ON TABLE disease_patient IS '专病患者表';
COMMENT ON COLUMN disease_patient.disease_id IS '专病ID';
COMMENT ON COLUMN disease_patient.empi IS 'EMPI号';
COMMENT ON COLUMN disease_patient.patient_id IS '患者ID(关联CDR)';
COMMENT ON COLUMN disease_patient.enrollment_date IS '入组日期';
COMMENT ON COLUMN disease_patient.stage IS '疾病分期';
COMMENT ON COLUMN disease_patient.severity IS '严重程度';
COMMENT ON COLUMN disease_patient.risk_level IS '风险等级';
COMMENT ON COLUMN disease_patient.comorbidities IS '合并症(JSON)';
COMMENT ON COLUMN disease_patient.status IS '状态(active/inactive/deceased)';
COMMENT ON COLUMN disease_patient.last_visit_date IS '最后就诊日期';

-- 索引
CREATE INDEX idx_disease_patient_disease_id ON disease_patient(disease_id);
CREATE INDEX idx_disease_patient_empi ON disease_patient(emp_i);
CREATE INDEX idx_disease_patient_patient_id ON disease_patient(patient_id);

-- ============================================================================
-- 3. 专病数据采集表
-- ============================================================================

CREATE TABLE IF NOT EXISTS disease_data_collection (
    id BIGSERIAL PRIMARY KEY,
    disease_id BIGINT NOT NULL,
    empi VARCHAR(50) NOT NULL,
    patient_id BIGINT,
    collection_date DATE,
    data_type VARCHAR(50),
    source_table VARCHAR(100),
    source_id BIGINT,
    data_json JSONB,
    collected_by VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (disease_id) REFERENCES disease_definition(id)
);

COMMENT ON TABLE disease_data_collection IS '专病数据采集表';
COMMENT ON COLUMN disease_data_collection.disease_id IS '专病ID';
COMMENT ON COLUMN disease_data_collection.empi IS 'EMPI号';
COMMENT ON COLUMN disease_data_collection.patient_id IS '患者ID';
COMMENT ON COLUMN disease_data_collection.collection_date IS '采集日期';
COMMENT ON COLUMN disease_data_collection.data_type IS '数据类型(lab/vital/symptom/medication)';
COMMENT ON COLUMN disease_data_collection.source_table IS '来源表(CDR表名)';
COMMENT ON COLUMN disease_data_collection.source_id IS '来源记录ID';
COMMENT ON COLUMN disease_data_collection.data_json IS '数据内容(JSON格式)';
COMMENT ON COLUMN disease_data_collection.collected_by IS '采集者';

-- 索引
CREATE INDEX idx_disease_data_collection_disease_id ON disease_data_collection(disease_id);
CREATE INDEX idx_disease_data_collection_empi ON disease_data_collection(emp_i);
CREATE INDEX idx_disease_data_collection_date ON disease_data_collection(collection_date);

-- ============================================================================
-- 4. 指标定义表
-- ============================================================================

CREATE TABLE IF NOT EXISTS indicator_definition (
    id BIGSERIAL PRIMARY KEY,
    indicator_code VARCHAR(50) UNIQUE NOT NULL,
    indicator_name VARCHAR(100) NOT NULL,
    indicator_type VARCHAR(30),
    disease_id BIGINT,
    data_source TEXT,
    calculation_formula TEXT,
    unit VARCHAR(20),
    reference_range TEXT,
    description TEXT,
    category VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE indicator_definition IS '指标定义表';
COMMENT ON COLUMN indicator_definition.indicator_code IS '指标编码';
COMMENT ON COLUMN indicator_definition.indicator_name IS '指标名称';
COMMENT ON COLUMN indicator_definition.indicator_type IS '指标类型(basic/compound/derived/quality)';
COMMENT ON COLUMN indicator_definition.disease_id IS '关联专病ID';
COMMENT ON COLUMN indicator_definition.data_source IS '数据来源配置(JSON)';
COMMENT ON COLUMN indicator_definition.calculation_formula IS '计算公式';
COMMENT ON COLUMN indicator_definition.unit IS '单位';
COMMENT ON COLUMN indicator_definition.reference_range IS '参考范围';
COMMENT ON COLUMN indicator_definition.description IS '指标说明';
COMMENT ON COLUMN indicator_definition.category IS '指标分类';

-- 索引
CREATE INDEX idx_indicator_definition_disease_id ON indicator_definition(disease_id);

-- ============================================================================
-- 5. 指标数据表
-- ============================================================================

CREATE TABLE IF NOT EXISTS indicator_data (
    id BIGSERIAL PRIMARY KEY,
    indicator_id BIGINT NOT NULL,
    empi VARCHAR(50) NOT NULL,
    patient_id BIGINT,
    collection_date DATE,
    value_value DECIMAL(20,4),
    value_text VARCHAR(500),
    value_json JSONB,
    abnormal_flag BOOLEAN,
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (indicator_id) REFERENCES indicator_definition(id)
);

COMMENT ON TABLE indicator_data IS '指标数据表';
COMMENT ON COLUMN indicator_data.indicator_id IS '指标ID';
COMMENT ON COLUMN indicator_data.empi IS 'EMPI号';
COMMENT ON COLUMN indicator_data.patient_id IS '患者ID';
COMMENT ON COLUMN indicator_data.collection_date IS '采集日期';
COMMENT ON COLUMN indicator_data.value_value IS '数值型结果';
COMMENT ON COLUMN indicator_data.value_text IS '文本型结果';
COMMENT ON COLUMN indicator_data.value_json IS 'JSON型结果';
COMMENT ON COLUMN indicator_data.abnormal_flag IS '异常标志';
COMMENT ON COLUMN indicator_data.notes IS '备注';

-- 索引
CREATE INDEX idx_indicator_data_indicator_id ON indicator_data(indicator_id);
CREATE INDEX idx_indicator_data_empi ON indicator_data(emp_i);
CREATE INDEX idx_indicator_data_date ON indicator_data(collection_date);

-- ============================================================================
-- 6. 分析任务表
-- ============================================================================

CREATE TABLE IF NOT EXISTS analysis_task (
    id BIGSERIAL PRIMARY KEY,
    task_name VARCHAR(100) NOT NULL,
    disease_id BIGINT,
    analysis_type VARCHAR(50),
    indicator_ids TEXT,
    patient_criteria TEXT,
    time_range VARCHAR(50),
    config_json TEXT,
    status VARCHAR(20) DEFAULT 'pending',
    progress INTEGER DEFAULT 0,
    error_message TEXT,
    result_json JSONB,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    started_at TIMESTAMP,
    completed_at TIMESTAMP
);

COMMENT ON TABLE analysis_task IS '分析任务表';
COMMENT ON COLUMN analysis_task.task_name IS '任务名称';
COMMENT ON COLUMN analysis_task.disease_id IS '专病ID';
COMMENT ON COLUMN analysis_task.analysis_type IS '分析类型(statistical/ml/dl)';
COMMENT ON COLUMN analysis_task.indicator_ids IS '涉及指标(JSON数组)';
COMMENT ON COLUMN analysis_task.patient_criteria IS '患者筛选条件(JSON)';
COMMENT ON COLUMN analysis_task.time_range IS '时间范围';
COMMENT ON COLUMN analysis_task.config_json IS '分析配置(JSON)';
COMMENT ON COLUMN analysis_task.status IS '状态(pending/running/completed/failed)';
COMMENT ON COLUMN analysis_task.progress IS '进度百分比';
COMMENT ON COLUMN analysis_task.error_message IS '错误信息';
COMMENT ON COLUMN analysis_task.result_json IS '分析结果(JSON)';
COMMENT ON COLUMN analysis_task.created_by IS '创建人';
COMMENT ON COLUMN analysis_task.started_at IS '开始时间';
COMMENT ON COLUMN analysis_task.completed_at IS '完成时间';

-- 索引
CREATE INDEX idx_analysis_task_disease_id ON analysis_task(disease_id);
CREATE INDEX idx_analysis_task_status ON analysis_task(status);
CREATE INDEX idx_analysis_task_created_by ON analysis_task(created_by);

-- ============================================================================
-- 7. 分析报告表
-- ============================================================================

CREATE TABLE IF NOT EXISTS analysis_report (
    id BIGSERIAL PRIMARY KEY,
    task_id BIGINT NOT NULL,
    report_name VARCHAR(100),
    report_type VARCHAR(30),
    content_json TEXT,
    charts TEXT,
    summary TEXT,
    conclusions TEXT,
    generated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    generated_by BIGINT,
    FOREIGN KEY (task_id) REFERENCES analysis_task(id)
);

COMMENT ON TABLE analysis_report IS '分析报告表';
COMMENT ON COLUMN analysis_report.task_id IS '分析任务ID';
COMMENT ON COLUMN analysis_report.report_name IS '报告名称';
COMMENT ON COLUMN analysis_report.report_type IS '报告类型(statistical/research/quality)';
COMMENT ON COLUMN analysis_report.content_json IS '报告内容(JSON)';
COMMENT ON COLUMN analysis_report.charts IS '图表数据(JSON数组)';
COMMENT ON COLUMN analysis_report.summary IS '报告摘要';
COMMENT ON COLUMN analysis_report.conclusions IS '研究结论';
COMMENT ON COLUMN analysis_report.generated_at IS '生成时间';
COMMENT ON COLUMN analysis_report.generated_by IS '生成人/系统';

-- 索引
CREATE INDEX idx_analysis_report_task_id ON analysis_report(task_id);

-- ============================================================================
-- 8. 科研论文表
-- ============================================================================

CREATE TABLE IF NOT EXISTS research_paper (
    id BIGSERIAL PRIMARY KEY,
    paper_title VARCHAR(200),
    disease_id BIGINT,
    paper_type VARCHAR(30),
    abstract TEXT,
    keywords TEXT,
    introduction TEXT,
    methods TEXT,
    results TEXT,
    discussion TEXT,
    conclusion TEXT,
    references TEXT,
    tables TEXT,
    figures TEXT,
    status VARCHAR(20) DEFAULT 'draft',
    ai_generated BOOLEAN DEFAULT false,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE research_paper IS '科研论文表';
COMMENT ON COLUMN research_paper.paper_title IS '论文标题';
COMMENT ON COLUMN research_paper.disease_id IS '专病ID';
COMMENT ON COLUMN research_paper.paper_type IS '论文类型(original/review/case)';
COMMENT ON COLUMN research_paper.abstract IS '摘要';
COMMENT ON COLUMN research_paper.keywords IS '关键词(JSON数组)';
COMMENT ON COLUMN research_paper.introduction IS '引言';
COMMENT ON COLUMN research_paper.methods IS '方法';
COMMENT ON COLUMN research_paper.results IS '结果';
COMMENT ON COLUMN research_paper.discussion IS '讨论';
COMMENT ON COLUMN research_paper.conclusion IS '结论';
COMMENT ON COLUMN research_paper.references IS '参考文献(JSON数组)';
COMMENT ON COLUMN research_paper.tables IS '表格数据(JSON数组)';
COMMENT ON COLUMN research_paper.figures IS '图片数据(JSON数组)';
COMMENT ON COLUMN research_paper.status IS '状态(draft/reviewing/completed)';
COMMENT ON COLUMN research_paper.ai_generated IS '是否AI生成';

-- 索引
CREATE INDEX idx_research_paper_disease_id ON research_paper(disease_id);
CREATE INDEX idx_research_paper_status ON research_paper(status);

-- ============================================================================
-- 9. 初始化常见专病定义
-- ============================================================================

-- 高血压
INSERT INTO disease_definition (disease_code, disease_name, icd10_codes, category, description, inclusion_criteria, exclusion_criteria, status) VALUES
('HYPERTENSION', '高血压', '["I10", "I11", "I12", "I13", "I15"]', '慢性病', '原发性高血压及高血压性心脏病、肾病等', '收缩压≥140mmHg和/或舒张压≥90mmHg，或正在服用降压药物', '继发性高血压、妊娠期高血压', 'active')
ON CONFLICT (disease_code) DO NOTHING;

-- 糖尿病
INSERT INTO disease_definition (disease_code, disease_name, icd10_codes, category, description, inclusion_criteria, exclusion_criteria, status) VALUES
('DIABETES', '糖尿病', '["E10", "E11", "E12", "E13", "E14"]', '慢性病', '1型糖尿病、2型糖尿病及其他类型糖尿病', '空腹血糖≥7.0mmol/L，或餐后2小时血糖≥11.1mmol/L，或HbA1c≥6.5%，或正在使用降糖药物', '妊娠期糖尿病、特殊类型糖尿病', 'active')
ON CONFLICT (disease_code) DO NOTHING;

-- 冠心病
INSERT INTO disease_definition (disease_code, disease_name, icd10_codes, category, description, inclusion_criteria, exclusion_criteria, status) VALUES
('CORONARY', '冠心病', '["I20", "I21", "I22", "I23", "I24", "I25"]', '慢性病', '心绞痛、心肌梗死、冠心病支架术后等', '有冠脉造影证实的冠脉狭窄，或有典型心绞痛症状，或有心肌梗死病史', '非冠心病性胸痛', 'active')
ON CONFLICT (disease_code) DO NOTHING;

-- 脑卒中
INSERT INTO disease_definition (disease_code, disease_name, icd10_codes, category, description, inclusion_criteria, exclusion_criteria, status) VALUES
('STROKE', '脑卒中', '["I60", "I61", "I62", "I63", "I64", "I65", "I66", "I67", "I68", "I69"]', '慢性病', '脑出血、脑梗死、蛛网膜下腔出血等脑血管疾病', '有CT或MRI证实的颅内出血或梗死，或有明确的脑血管病临床诊断', '短暂性脑缺血发作(TIA)单独管理', 'active')
ON CONFLICT (disease_code) DO NOTHING;

-- 慢阻肺
INSERT INTO disease_definition (disease_code, disease_name, icd10_codes, category, description, inclusion_criteria, exclusion_criteria, status) VALUES
('COPD', '慢性阻塞性肺疾病', '["J40", "J41", "J42", "J43", "J44"]', '慢性病', '慢性支气管炎、肺气肿、COPD等', '有呼吸困难、慢性咳嗽或咳痰症状，且FEV1/FVC<0.70', '哮喘、支气管扩张', 'active')
ON CONFLICT (disease_code) DO NOTHING;

-- ============================================================================
-- 10. 初始化常见指标定义
-- ============================================================================

-- 高血压指标
INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_source, calculation_formula, unit, reference_range, description, category) VALUES
('SBP', '收缩压', 'basic', (SELECT id FROM disease_definition WHERE disease_code = 'HYPERTENSION'), '{"source": "cdr_vital_sign", "field": "systolic_pressure"}', NULL, 'mmHg', '<140', '测量得到的收缩压', '基础指标'),
('DBP', '舒张压', 'basic', (SELECT id FROM disease_definition WHERE disease_code = 'HYPERTENSION'), '{"source": "cdr_vital_sign", "field": "diastolic_pressure"}', NULL, 'mmHg', '<90', '测量得到的舒张压', '基础指标'),
('MAP', '平均动脉压', 'derived', (SELECT id FROM disease_definition WHERE disease_code = 'HYPERTENSION'), '{"source": "calculated", "inputs": ["SBP", "DBP"]}', 'SBP + 2*DBP)/3', 'mmHg', '70-105', '计算得到的平均动脉压', '派生指标'),
('BP_CONTROL_RATE', '血压达标率', 'quality', (SELECT id FROM disease_definition WHERE disease_code = 'HYPERTENSION'), '{"source": "aggregate", "field": "blood_pressure"}', '(达标患者数/总患者数)*100', '%', '>80%', '血压控制达标的患者比例', '质控指标')
ON CONFLICT (indicator_code) DO NOTHING;

-- 糖尿病指标
INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_source, calculation_formula, unit, reference_range, description, category) VALUES
('FPG', '空腹血糖', 'basic', (SELECT id FROM disease_definition WHERE disease_code = 'DIABETES'), '{"source": "cdr_lab_result", "field": "GLU", "condition": "fasting"}', NULL, 'mmol/L', '3.9-6.1', '空腹血糖值', '基础指标'),
('HBA1C', '糖化血红蛋白', 'basic', (SELECT id FROM disease_definition WHERE disease_code = 'DIABETES'), '{"source": "cdr_lab_result", "field": "HBA1C"}', NULL, '%', '<6.5', '糖化血红蛋白值', '基础指标'),
('HOMA_IR', '胰岛素抵抗指数', 'derived', (SELECT id FROM disease_definition WHERE disease_code = 'DIABETES'), '{"source": "calculated", "inputs": ["FINS", "FPG"]}', '(FINS*FPG)/22.5', '', '1.0-2.5', '胰岛素抵抗指数', '派生指标'),
('GLUCOSE_VARIABILITY', '血糖变异系数', 'compound', (SELECT id FROM disease_definition WHERE disease_code = 'DIABETES'), '{"source": "cdr_lab_result", "field": "GLU", "multiple": true}', '血糖标准差/血糖均值*100', '%', '<30%', '血糖波动程度', '复合指标')
ON CONFLICT (indicator_code) DO NOTHING;

-- 冠心病指标
INSERT INTO indicator_definition (indicator_code, indicator_name, indicator_type, disease_id, data_source, calculation_formula, unit, reference_range, description, category) VALUES
('TC', '总胆固醇', 'basic', (SELECT id FROM disease_definition WHERE disease_code = 'CORONARY'), '{"source": "cdr_lab_result", "field": "TC"}', NULL, 'mmol/L', '<5.2', '血清总胆固醇', '基础指标'),
('LDL_C', '低密度脂蛋白胆固醇', 'basic', (SELECT id FROM disease_definition WHERE disease_code = 'CORONARY'), '{"source": "cdr_lab_result", "field": "LDL-C"}', NULL, 'mmol/L', '<3.4', '低密度脂蛋白胆固醇', '基础指标'),
('HDL_C', '高密度脂蛋白胆固醇', 'basic', (SELECT id FROM disease_definition WHERE disease_code = 'CORONARY'), '{"source": "cdr_lab_result", "field": "HDL-C"}', NULL, 'mmol/L', '>1.0', '高密度脂蛋白胆固醇', '基础指标'),
('TG', '甘油三酯', 'basic', (SELECT id FROM disease_definition WHERE disease_code = 'CORONARY'), '{"source": "cdr_lab_result", "field": "TG"}', NULL, 'mmol/L', '<1.7', '甘油三酯', '基础指标')
ON CONFLICT (indicator_code) DO NOTHING;

-- ============================================================================
-- 输出结果
-- ============================================================================
\echo '================================================'
\echo '专病管理系统表创建完成'
\echo '================================================'
\echo '新增表:'
\echo '  - disease_definition (专病定义表)'
\echo '  - disease_patient (专病患者表)'
\echo '  - disease_data_collection (专病数据采集表)'
\echo '  - indicator_definition (指标定义表)'
\echo '  - indicator_data (指标数据表)'
\echo '  - analysis_task (分析任务表)'
\echo '  - analysis_report (分析报告表)'
\echo '  - research_paper (科研论文表)'
\echo '================================================'
