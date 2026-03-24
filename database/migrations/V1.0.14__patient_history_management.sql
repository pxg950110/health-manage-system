-- ============================================================================
-- 患者病史管理数据库表
-- 版本: V1.0.14
-- 说明: 患者病史、过敏史、家族史管理功能
-- ============================================================================

-- ============================================================================
-- 1. 患者病史表 (既往病史、手术史、住院史、外伤史)
-- ============================================================================

CREATE TABLE IF NOT EXISTS patient_medical_history (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL REFERENCES patients(id),
    history_type VARCHAR(50) NOT NULL,           -- 'past_disease', 'surgery', 'hospitalization', 'trauma'
    disease_name VARCHAR(200) NOT NULL,
    icd_code VARCHAR(20),
    diagnosis_date DATE,
    treatment_hospital VARCHAR(200),
    treatment_summary TEXT,
    recovery_status VARCHAR(50),                  -- 'recovered', 'treating', 'chronic'
    complications TEXT,
    notes TEXT,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE patient_medical_history IS '患者病史表';
COMMENT ON COLUMN patient_medical_history.patient_id IS '患者ID';
COMMENT ON COLUMN patient_medical_history.history_type IS '病史类型(past_disease既往病史/surgery手术史/hospitalization住院史/trauma外伤史)';
COMMENT ON COLUMN patient_medical_history.disease_name IS '疾病/手术名称';
COMMENT ON COLUMN patient_medical_history.icd_code IS 'ICD编码';
COMMENT ON COLUMN patient_medical_history.diagnosis_date IS '诊断日期';
COMMENT ON COLUMN patient_medical_history.treatment_hospital IS '治疗医院';
COMMENT ON COLUMN patient_medical_history.treatment_summary IS '治疗摘要';
COMMENT ON COLUMN patient_medical_history.recovery_status IS '康复状态(recovered康复/treating治疗中/chronic慢性)';
COMMENT ON COLUMN patient_medical_history.complications IS '并发症';
COMMENT ON COLUMN patient_medical_history.notes IS '备注';

CREATE INDEX idx_medical_history_patient ON patient_medical_history(patient_id);
CREATE INDEX idx_medical_history_type ON patient_medical_history(history_type);
CREATE INDEX idx_medical_history_diagnosis_date ON patient_medical_history(diagnosis_date);

-- ============================================================================
-- 2. 患者过敏史表
-- ============================================================================

CREATE TABLE IF NOT EXISTS patient_allergy (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL REFERENCES patients(id),
    allergen_type VARCHAR(50) NOT NULL,           -- 'drug', 'food', 'environmental', 'other'
    allergen_name VARCHAR(200) NOT NULL,
    allergen_code VARCHAR(50),
    severity VARCHAR(20) NOT NULL,                -- 'mild', 'moderate', 'severe'
    reaction_symptoms TEXT,
    first_occurrence_date DATE,
    last_occurrence_date DATE,
    confirmed_method VARCHAR(100),                 -- 'skin_test', 'blood_test', 'clinical'
    notes TEXT,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE patient_allergy IS '患者过敏史表';
COMMENT ON COLUMN patient_allergy.patient_id IS '患者ID';
COMMENT ON COLUMN patient_allergy.allergen_type IS '过敏原类型(drug药物/food食物/environmental环境/other其他)';
COMMENT ON COLUMN patient_allergy.allergen_name IS '过敏原名称';
COMMENT ON COLUMN patient_allergy.allergen_code IS '过敏原编码';
COMMENT ON COLUMN patient_allergy.severity IS '严重程度(mild轻度/moderate中度/severe重度)';
COMMENT ON COLUMN patient_allergy.reaction_symptoms IS '过敏反应症状';
COMMENT ON COLUMN patient_allergy.first_occurrence_date IS '首次发生日期';
COMMENT ON COLUMN patient_allergy.last_occurrence_date IS '最近发生日期';
COMMENT ON COLUMN patient_allergy.confirmed_method IS '确认方式(skin_test皮试/blood_test血检/clinical临床)';
COMMENT ON COLUMN patient_allergy.notes IS '备注';
COMMENT ON COLUMN patient_allergy.is_active IS '是否有效';

CREATE INDEX idx_allergy_patient ON patient_allergy(patient_id);
CREATE INDEX idx_allergy_type ON patient_allergy(allergen_type);
CREATE INDEX idx_allergy_severity ON patient_allergy(severity);
CREATE INDEX idx_allergy_active ON patient_allergy(is_active);

-- ============================================================================
-- 3. 患者家族史表
-- ============================================================================

CREATE TABLE IF NOT EXISTS patient_family_history (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL REFERENCES patients(id),
    relationship VARCHAR(50) NOT NULL,             -- 'father', 'mother', 'sibling', 'grandparent', 'other'
    relative_name VARCHAR(100),
    disease_name VARCHAR(200) NOT NULL,
    icd_code VARCHAR(20),
    diagnosis_age INTEGER,
    is_deceased BOOLEAN DEFAULT false,
    death_age INTEGER,
    death_cause VARCHAR(200),
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE patient_family_history IS '患者家族史表';
COMMENT ON COLUMN patient_family_history.patient_id IS '患者ID';
COMMENT ON COLUMN patient_family_history.relationship IS '亲属关系(father父亲/mother母亲/sibling兄弟姐妹/grandparent祖父母/other其他)';
COMMENT ON COLUMN patient_family_history.relative_name IS '亲属姓名';
COMMENT ON COLUMN patient_family_history.disease_name IS '疾病名称';
COMMENT ON COLUMN patient_family_history.icd_code IS 'ICD编码';
COMMENT ON COLUMN patient_family_history.diagnosis_age IS '诊断年龄';
COMMENT ON COLUMN patient_family_history.is_deceased IS '是否已故';
COMMENT ON COLUMN patient_family_history.death_age IS '去世年龄';
COMMENT ON COLUMN patient_family_history.death_cause IS '死因';
COMMENT ON COLUMN patient_family_history.notes IS '备注';

CREATE INDEX idx_family_history_patient ON patient_family_history(patient_id);
CREATE INDEX idx_family_history_relationship ON patient_family_history(relationship);
CREATE INDEX idx_family_history_disease ON patient_family_history(disease_name);

-- ============================================================================
-- 4. 生命体征记录表
-- ============================================================================

CREATE TABLE IF NOT EXISTS vital_sign_records (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL REFERENCES patients(id),
    record_date TIMESTAMP NOT NULL,
    record_source VARCHAR(50),                     -- 'manual', 'device', 'import'

    -- 血压
    blood_pressure_systolic DECIMAL(6,2),
    blood_pressure_diastolic DECIMAL(6,2),
    blood_pressure_position VARCHAR(20),           -- 'sitting', 'standing', 'lying'

    -- 血糖
    blood_glucose DECIMAL(6,2),
    blood_glucose_type VARCHAR(30),                -- 'fasting', 'postprandial_2h', 'random', 'before_meal', 'bedtime'

    -- 心率
    heart_rate INTEGER,
    heart_rhythm VARCHAR(30),                      -- 'regular', 'irregular'

    -- 体重相关
    weight DECIMAL(6,2),
    height DECIMAL(6,2),
    bmi DECIMAL(5,2),
    waist_circumference DECIMAL(6,2),

    -- 血氧
    spo2 DECIMAL(5,2),

    -- 体温
    temperature DECIMAL(4,2),
    temperature_type VARCHAR(20),                  -- 'oral', 'axillary', 'ear'

    -- 呼吸
    respiratory_rate INTEGER,

    -- 其他
    notes TEXT,
    recorded_by BIGINT,
    device_id VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE vital_sign_records IS '生命体征记录表';
COMMENT ON COLUMN vital_sign_records.patient_id IS '患者ID';
COMMENT ON COLUMN vital_sign_records.record_date IS '记录时间';
COMMENT ON COLUMN vital_sign_records.record_source IS '记录来源(manual手动/device设备/import导入)';
COMMENT ON COLUMN vital_sign_records.blood_pressure_systolic IS '收缩压(mmHg)';
COMMENT ON COLUMN vital_sign_records.blood_pressure_diastolic IS '舒张压(mmHg)';
COMMENT ON COLUMN vital_sign_records.blood_pressure_position IS '测量体位(sitting坐位/standing立位/lying卧位)';
COMMENT ON COLUMN vital_sign_records.blood_glucose IS '血糖(mmol/L)';
COMMENT ON COLUMN vital_sign_records.blood_glucose_type IS '血糖类型(fasting空腹/postprandial_2h餐后2h/random随机)';
COMMENT ON COLUMN vital_sign_records.heart_rate IS '心率(次/分)';
COMMENT ON COLUMN vital_sign_records.heart_rhythm IS '心律(regular规则/irregular不规则)';
COMMENT ON COLUMN vital_sign_records.weight IS '体重(kg)';
COMMENT ON COLUMN vital_sign_records.height IS '身高(cm)';
COMMENT ON COLUMN vital_sign_records.bmi IS 'BMI指数';
COMMENT ON COLUMN vital_sign_records.waist_circumference IS '腰围(cm)';
COMMENT ON COLUMN vital_sign_records.spo2 IS '血氧饱和度(%)';
COMMENT ON COLUMN vital_sign_records.temperature IS '体温(℃)';
COMMENT ON COLUMN vital_sign_records.temperature_type IS '体温测量方式(oral口温/axillary腋温/ear耳温)';
COMMENT ON COLUMN vital_sign_records.respiratory_rate IS '呼吸频率(次/分)';
COMMENT ON COLUMN vital_sign_records.notes IS '备注';
COMMENT ON COLUMN vital_sign_records.recorded_by IS '记录人ID';
COMMENT ON COLUMN vital_sign_records.device_id IS '设备ID';

CREATE INDEX idx_vital_sign_patient ON vital_sign_records(patient_id);
CREATE INDEX idx_vital_sign_date ON vital_sign_records(record_date);
CREATE INDEX idx_vital_sign_patient_date ON vital_sign_records(patient_id, record_date);

-- ============================================================================
-- 5. 生命体征预警表
-- ============================================================================

CREATE TABLE IF NOT EXISTS vital_sign_alerts (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL REFERENCES patients(id),
    vital_sign_id BIGINT REFERENCES vital_sign_records(id),
    metric_type VARCHAR(50) NOT NULL,              -- 'blood_pressure', 'blood_glucose', 'heart_rate', etc.
    metric_value DECIMAL(10,2),
    threshold_min DECIMAL(10,2),
    threshold_max DECIMAL(10,2),
    alert_level VARCHAR(20) NOT NULL,              -- 'info', 'warning', 'critical'
    alert_message TEXT,
    is_read BOOLEAN DEFAULT false,
    is_resolved BOOLEAN DEFAULT false,
    resolved_by BIGINT,
    resolved_at TIMESTAMP,
    resolution_note TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE vital_sign_alerts IS '生命体征预警表';
COMMENT ON COLUMN vital_sign_alerts.patient_id IS '患者ID';
COMMENT ON COLUMN vital_sign_alerts.vital_sign_id IS '关联的生命体征记录ID';
COMMENT ON COLUMN vital_sign_alerts.metric_type IS '指标类型(blood_pressure/blood_glucose/heart_rate等)';
COMMENT ON COLUMN vital_sign_alerts.metric_value IS '实际值';
COMMENT ON COLUMN vital_sign_alerts.threshold_min IS '阈值下限';
COMMENT ON COLUMN vital_sign_alerts.threshold_max IS '阈值上限';
COMMENT ON COLUMN vital_sign_alerts.alert_level IS '预警级别(info提示/warning警告/critical危急)';
COMMENT ON COLUMN vital_sign_alerts.alert_message IS '预警消息';
COMMENT ON COLUMN vital_sign_alerts.is_read IS '是否已读';
COMMENT ON COLUMN vital_sign_alerts.is_resolved IS '是否已处理';
COMMENT ON COLUMN vital_sign_alerts.resolved_by IS '处理人ID';
COMMENT ON COLUMN vital_sign_alerts.resolved_at IS '处理时间';
COMMENT ON COLUMN vital_sign_alerts.resolution_note IS '处理备注';

CREATE INDEX idx_vital_alert_patient ON vital_sign_alerts(patient_id);
CREATE INDEX idx_vital_alert_level ON vital_sign_alerts(alert_level);
CREATE INDEX idx_vital_alert_unresolved ON vital_sign_alerts(is_resolved) WHERE is_resolved = false;
CREATE INDEX idx_vital_alert_created ON vital_sign_alerts(created_at);

-- ============================================================================
-- 6. 随访模板表
-- ============================================================================

CREATE TABLE IF NOT EXISTS follow_up_templates (
    id BIGSERIAL PRIMARY KEY,
    template_code VARCHAR(50) UNIQUE NOT NULL,
    template_name VARCHAR(200) NOT NULL,
    category VARCHAR(50),                          -- 'chronic_disease', 'post_surgery', 'health_check', etc.
    disease_type_id BIGINT REFERENCES disease_types(id),
    description TEXT,
    version VARCHAR(20) DEFAULT '1.0',
    is_active BOOLEAN DEFAULT true,
    is_system BOOLEAN DEFAULT false,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE follow_up_templates IS '随访模板表';
COMMENT ON COLUMN follow_up_templates.template_code IS '模板编码';
COMMENT ON COLUMN follow_up_templates.template_name IS '模板名称';
COMMENT ON COLUMN follow_up_templates.category IS '分类(chronic_disease慢病/post_surgery术后/health_check健康检查)';
COMMENT ON COLUMN follow_up_templates.disease_type_id IS '关联疾病类型ID';
COMMENT ON COLUMN follow_up_templates.description IS '模板描述';
COMMENT ON COLUMN follow_up_templates.version IS '版本号';
COMMENT ON COLUMN follow_up_templates.is_active IS '是否启用';
COMMENT ON COLUMN follow_up_templates.is_system IS '是否系统模板';

CREATE INDEX idx_followup_template_category ON follow_up_templates(category);
CREATE INDEX idx_followup_template_disease ON follow_up_templates(disease_type_id);
CREATE INDEX idx_followup_template_active ON follow_up_templates(is_active);

-- ============================================================================
-- 7. 随访模板项目表
-- ============================================================================

CREATE TABLE IF NOT EXISTS follow_up_template_items (
    id BIGSERIAL PRIMARY KEY,
    template_id BIGINT NOT NULL REFERENCES follow_up_templates(id) ON DELETE CASCADE,
    item_code VARCHAR(50) NOT NULL,
    item_name VARCHAR(200) NOT NULL,
    item_type VARCHAR(50) NOT NULL,                -- 'vital_sign', 'symptom', 'medication', 'lab_test', 'questionnaire'
    item_category VARCHAR(50),
    is_required BOOLEAN DEFAULT true,
    sort_order INTEGER DEFAULT 0,
    options JSONB,                                 -- 选项配置
    validation_rules JSONB,                        -- 验证规则
    normal_range JSONB,                            -- 正常范围
    unit VARCHAR(50),
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE follow_up_template_items IS '随访模板项目表';
COMMENT ON COLUMN follow_up_template_items.template_id IS '模板ID';
COMMENT ON COLUMN follow_up_template_items.item_code IS '项目编码';
COMMENT ON COLUMN follow_up_template_items.item_name IS '项目名称';
COMMENT ON COLUMN follow_up_template_items.item_type IS '项目类型(vital_sign体征/symptom症状/medication用药/lab_test检验/questionnaire问卷)';
COMMENT ON COLUMN follow_up_template_items.item_category IS '项目分类';
COMMENT ON COLUMN follow_up_template_items.is_required IS '是否必填';
COMMENT ON COLUMN follow_up_template_items.sort_order IS '排序';
COMMENT ON COLUMN follow_up_template_items.options IS '选项配置(JSON)';
COMMENT ON COLUMN follow_up_template_items.validation_rules IS '验证规则(JSON)';
COMMENT ON COLUMN follow_up_template_items.normal_range IS '正常范围(JSON)';
COMMENT ON COLUMN follow_up_template_items.unit IS '单位';
COMMENT ON COLUMN follow_up_template_items.description IS '描述';

CREATE INDEX idx_template_item_template ON follow_up_template_items(template_id);
CREATE INDEX idx_template_item_type ON follow_up_template_items(item_type);

-- ============================================================================
-- 8. 随访计划表
-- ============================================================================

CREATE TABLE IF NOT EXISTS follow_up_plans (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL REFERENCES patients(id),
    chronic_record_id BIGINT REFERENCES chronic_disease_records(id),
    template_id BIGINT REFERENCES follow_up_templates(id),
    plan_name VARCHAR(200),
    start_date DATE NOT NULL,
    end_date DATE,
    frequency_type VARCHAR(30),                    -- 'daily', 'weekly', 'monthly', 'quarterly', 'custom'
    frequency_interval INTEGER,                     -- 间隔
    custom_dates DATE[],                           -- 自定义日期
    assigned_to BIGINT,                            -- 分配给的医护人员
    status VARCHAR(20) DEFAULT 'active',           -- 'active', 'paused', 'completed', 'cancelled'
    notes TEXT,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE follow_up_plans IS '随访计划表';
COMMENT ON COLUMN follow_up_plans.patient_id IS '患者ID';
COMMENT ON COLUMN follow_up_plans.chronic_record_id IS '慢病记录ID';
COMMENT ON COLUMN follow_up_plans.template_id IS '随访模板ID';
COMMENT ON COLUMN follow_up_plans.plan_name IS '计划名称';
COMMENT ON COLUMN follow_up_plans.start_date IS '开始日期';
COMMENT ON COLUMN follow_up_plans.end_date IS '结束日期';
COMMENT ON COLUMN follow_up_plans.frequency_type IS '频率类型(daily每日/weekly每周/monthly每月/quarterly每季/custom自定义)';
COMMENT ON COLUMN follow_up_plans.frequency_interval IS '频率间隔';
COMMENT ON COLUMN follow_up_plans.custom_dates IS '自定义日期数组';
COMMENT ON COLUMN follow_up_plans.assigned_to IS '分配给人员ID';
COMMENT ON COLUMN follow_up_plans.status IS '状态(active有效/paused暂停/completed完成/cancelled取消)';
COMMENT ON COLUMN follow_up_plans.notes IS '备注';

CREATE INDEX idx_followup_plan_patient ON follow_up_plans(patient_id);
CREATE INDEX idx_followup_plan_status ON follow_up_plans(status);
CREATE INDEX idx_followup_plan_dates ON follow_up_plans(start_date, end_date);

-- ============================================================================
-- 9. 随访提醒表
-- ============================================================================

CREATE TABLE IF NOT EXISTS follow_up_reminders (
    id BIGSERIAL PRIMARY KEY,
    plan_id BIGINT NOT NULL REFERENCES follow_up_plans(id),
    follow_up_record_id BIGINT REFERENCES follow_up_records(id),
    reminder_date TIMESTAMP NOT NULL,
    reminder_type VARCHAR(30),                     -- 'sms', 'phone', 'wechat', 'system'
    reminder_status VARCHAR(20) DEFAULT 'pending', -- 'pending', 'sent', 'failed', 'confirmed'
    sent_at TIMESTAMP,
    confirmed_at TIMESTAMP,
    response_note TEXT,
    retry_count INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE follow_up_reminders IS '随访提醒表';
COMMENT ON COLUMN follow_up_reminders.plan_id IS '随访计划ID';
COMMENT ON COLUMN follow_up_reminders.follow_up_record_id IS '随访记录ID';
COMMENT ON COLUMN follow_up_reminders.reminder_date IS '提醒时间';
COMMENT ON COLUMN follow_up_reminders.reminder_type IS '提醒方式(sms短信/phone电话/wechat微信/system系统)';
COMMENT ON COLUMN follow_up_reminders.reminder_status IS '提醒状态(pending待发送/sent已发送/failed发送失败/confirmed已确认)';
COMMENT ON COLUMN follow_up_reminders.sent_at IS '发送时间';
COMMENT ON COLUMN follow_up_reminders.confirmed_at IS '确认时间';
COMMENT ON COLUMN follow_up_reminders.response_note IS '响应备注';
COMMENT ON COLUMN follow_up_reminders.retry_count IS '重试次数';

CREATE INDEX idx_reminder_plan ON follow_up_reminders(plan_id);
CREATE INDEX idx_reminder_date ON follow_up_reminders(reminder_date);
CREATE INDEX idx_reminder_status ON follow_up_reminders(reminder_status);

-- ============================================================================
-- 10. 健康风险评估记录表
-- ============================================================================

CREATE TABLE IF NOT EXISTS health_risk_assessments (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL REFERENCES patients(id),
    assessment_type VARCHAR(50) NOT NULL,          -- 'cardiovascular', 'diabetes', 'stroke', 'comprehensive'
    assessment_date TIMESTAMP NOT NULL,

    -- 风险评分
    total_score DECIMAL(5,2),
    risk_level VARCHAR(20),                        -- 'low', 'moderate', 'high', 'very_high'

    -- 风险因素
    risk_factors JSONB,
    protective_factors JSONB,

    -- AI分析输入
    input_data JSONB,

    -- AI分析结果
    ai_model VARCHAR(100),
    ai_analysis TEXT,
    recommendations JSONB,
    confidence_score DECIMAL(5,4),

    -- 预测
    predicted_risks JSONB,

    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE health_risk_assessments IS '健康风险评估记录表';
COMMENT ON COLUMN health_risk_assessments.patient_id IS '患者ID';
COMMENT ON COLUMN health_risk_assessments.assessment_type IS '评估类型(cardiovascular心血管/diabetes糖尿病/stroke卒中/comprehensive综合)';
COMMENT ON COLUMN health_risk_assessments.assessment_date IS '评估时间';
COMMENT ON COLUMN health_risk_assessments.total_score IS '总分(0-100)';
COMMENT ON COLUMN health_risk_assessments.risk_level IS '风险等级(low低/moderate中/high高/very_high极高)';
COMMENT ON COLUMN health_risk_assessments.risk_factors IS '风险因素(JSON数组)';
COMMENT ON COLUMN health_risk_assessments.protective_factors IS '保护因素(JSON数组)';
COMMENT ON COLUMN health_risk_assessments.input_data IS '输入数据(JSON)';
COMMENT ON COLUMN health_risk_assessments.ai_model IS 'AI模型名称';
COMMENT ON COLUMN health_risk_assessments.ai_analysis IS 'AI分析结果';
COMMENT ON COLUMN health_risk_assessments.recommendations IS '健康建议(JSON数组)';
COMMENT ON COLUMN health_risk_assessments.confidence_score IS '置信度(0-1)';
COMMENT ON COLUMN health_risk_assessments.predicted_risks IS '预测风险(JSON)';

CREATE INDEX idx_risk_assessment_patient ON health_risk_assessments(patient_id);
CREATE INDEX idx_risk_assessment_type ON health_risk_assessments(assessment_type);
CREATE INDEX idx_risk_assessment_date ON health_risk_assessments(assessment_date);

-- ============================================================================
-- 11. AI健康咨询会话表
-- ============================================================================

CREATE TABLE IF NOT EXISTS health_consultation_sessions (
    id BIGSERIAL PRIMARY KEY,
    session_id VARCHAR(100) UNIQUE NOT NULL,
    patient_id BIGINT NOT NULL REFERENCES patients(id),
    consultation_type VARCHAR(50),                 -- 'symptom', 'medication', 'lifestyle', 'general'
    status VARCHAR(20) DEFAULT 'active',           -- 'active', 'closed', 'archived'
    summary TEXT,
    ai_model VARCHAR(100),
    context JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    closed_at TIMESTAMP
);

COMMENT ON TABLE health_consultation_sessions IS 'AI健康咨询会话表';
COMMENT ON COLUMN health_consultation_sessions.session_id IS '会话ID';
COMMENT ON COLUMN health_consultation_sessions.patient_id IS '患者ID';
COMMENT ON COLUMN health_consultation_sessions.consultation_type IS '咨询类型(symptom症状/medication用药/lifestyle生活方式/general一般)';
COMMENT ON COLUMN health_consultation_sessions.status IS '状态(active活跃/closed关闭/archived归档)';
COMMENT ON COLUMN health_consultation_sessions.summary IS '会话摘要';
COMMENT ON COLUMN health_consultation_sessions.ai_model IS 'AI模型';
COMMENT ON COLUMN health_consultation_sessions.context IS '上下文(JSON)';

CREATE INDEX idx_consultation_patient ON health_consultation_sessions(patient_id);
CREATE INDEX idx_consultation_session ON health_consultation_sessions(session_id);
CREATE INDEX idx_consultation_status ON health_consultation_sessions(status);

-- ============================================================================
-- 12. AI健康咨询消息表
-- ============================================================================

CREATE TABLE IF NOT EXISTS health_consultation_messages (
    id BIGSERIAL PRIMARY KEY,
    session_id BIGINT NOT NULL REFERENCES health_consultation_sessions(id),
    role VARCHAR(20) NOT NULL,                     -- 'user', 'assistant', 'system'
    content TEXT NOT NULL,
    attachments JSONB,
    metadata JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE health_consultation_messages IS 'AI健康咨询消息表';
COMMENT ON COLUMN health_consultation_messages.session_id IS '会话ID';
COMMENT ON COLUMN health_consultation_messages.role IS '角色(user用户/assistant助手/system系统)';
COMMENT ON COLUMN health_consultation_messages.content IS '消息内容';
COMMENT ON COLUMN health_consultation_messages.attachments IS '附件(JSON数组)';
COMMENT ON COLUMN health_consultation_messages.metadata IS '元数据(JSON)';

CREATE INDEX idx_consultation_msg_session ON health_consultation_messages(session_id);
CREATE INDEX idx_consultation_msg_created ON health_consultation_messages(created_at);

-- ============================================================================
-- 13. 修改现有 patients 表，添加扩展字段
-- ============================================================================

ALTER TABLE patients ADD COLUMN IF NOT EXISTS blood_type VARCHAR(5);
ALTER TABLE patients ADD COLUMN IF NOT EXISTS rh_factor VARCHAR(10);
ALTER TABLE patients ADD COLUMN IF NOT EXISTS marital_status VARCHAR(20);
ALTER TABLE patients ADD COLUMN IF NOT EXISTS occupation VARCHAR(100);
ALTER TABLE patients ADD COLUMN IF NOT EXISTS education_level VARCHAR(50);
ALTER TABLE patients ADD COLUMN IF NOT EXISTS nationality VARCHAR(50);
ALTER TABLE patients ADD COLUMN IF NOT EXISTS emergency_contact VARCHAR(100);
ALTER TABLE patients ADD COLUMN IF NOT EXISTS emergency_phone VARCHAR(20);
ALTER TABLE patients ADD COLUMN IF NOT EXISTS emergency_relationship VARCHAR(50);
ALTER TABLE patients ADD COLUMN IF NOT EXISTS primary_doctor_id BIGINT;
ALTER TABLE patients ADD COLUMN IF NOT EXISTS primary_nurse_id BIGINT;
ALTER TABLE patients ADD COLUMN IF NOT EXISTS risk_level VARCHAR(20) DEFAULT 'low';
ALTER TABLE patients ADD COLUMN IF NOT EXISTS risk_updated_at TIMESTAMP;
ALTER TABLE patients ADD COLUMN IF NOT EXISTS last_health_check_date DATE;

COMMENT ON COLUMN patients.blood_type IS '血型(A/B/AB/O)';
COMMENT ON COLUMN patients.rh_factor IS 'Rh因子(positive/negative)';
COMMENT ON COLUMN patients.marital_status IS '婚姻状况(single/married/divorced/widowed)';
COMMENT ON COLUMN patients.occupation IS '职业';
COMMENT ON COLUMN patients.education_level IS '教育程度';
COMMENT ON COLUMN patients.nationality IS '国籍';
COMMENT ON COLUMN patients.emergency_contact IS '紧急联系人';
COMMENT ON COLUMN patients.emergency_phone IS '紧急联系电话';
COMMENT ON COLUMN patients.emergency_relationship IS '紧急联系人关系';
COMMENT ON COLUMN patients.primary_doctor_id IS '主治医生ID';
COMMENT ON COLUMN patients.primary_nurse_id IS '责任护士ID';
COMMENT ON COLUMN patients.risk_level IS '风险等级(low/medium/high/critical)';
COMMENT ON COLUMN patients.risk_updated_at IS '风险等级更新时间';
COMMENT ON COLUMN patients.last_health_check_date IS '最后健康检查日期';

-- ============================================================================
-- 14. 修改现有 chronic_disease_records 表
-- ============================================================================

ALTER TABLE chronic_disease_records ADD COLUMN IF NOT EXISTS comorbidities JSONB;
ALTER TABLE chronic_disease_records ADD COLUMN IF NOT EXISTS contraindications JSONB;
ALTER TABLE chronic_disease_records ADD COLUMN IF NOT EXISTS care_level VARCHAR(20);
ALTER TABLE chronic_disease_records ADD COLUMN IF NOT EXISTS management_goal TEXT;
ALTER TABLE chronic_disease_records ADD COLUMN IF NOT EXISTS last_assessment_date DATE;
ALTER TABLE chronic_disease_records ADD COLUMN IF NOT EXISTS next_assessment_date DATE;

COMMENT ON COLUMN chronic_disease_records.comorbidities IS '合并症(JSON数组)';
COMMENT ON COLUMN chronic_disease_records.contraindications IS '禁忌症(JSON数组)';
COMMENT ON COLUMN chronic_disease_records.care_level IS '护理等级';
COMMENT ON COLUMN chronic_disease_records.management_goal IS '管理目标';
COMMENT ON COLUMN chronic_disease_records.last_assessment_date IS '上次评估日期';
COMMENT ON COLUMN chronic_disease_records.next_assessment_date IS '下次评估日期';

-- ============================================================================
-- 15. 修改现有 follow_up_records 表
-- ============================================================================

ALTER TABLE follow_up_records ADD COLUMN IF NOT EXISTS template_id BIGINT REFERENCES follow_up_templates(id);
ALTER TABLE follow_up_records ADD COLUMN IF NOT EXISTS plan_id BIGINT REFERENCES follow_up_plans(id);
ALTER TABLE follow_up_records ADD COLUMN IF NOT EXISTS follow_up_no VARCHAR(50);
ALTER TABLE follow_up_records ADD COLUMN IF NOT EXISTS duration_minutes INTEGER;
ALTER TABLE follow_up_records ADD COLUMN IF NOT EXISTS satisfaction_score INTEGER;
ALTER TABLE follow_up_records ADD COLUMN IF NOT EXISTS ai_suggestions TEXT;
ALTER TABLE follow_up_records ADD COLUMN IF NOT EXISTS medication_changes JSONB;
ALTER TABLE follow_up_records ADD COLUMN IF NOT EXISTS referral_info JSONB;

COMMENT ON COLUMN follow_up_records.template_id IS '随访模板ID';
COMMENT ON COLUMN follow_up_records.plan_id IS '随访计划ID';
COMMENT ON COLUMN follow_up_records.follow_up_no IS '随访编号';
COMMENT ON COLUMN follow_up_records.duration_minutes IS '随访时长(分钟)';
COMMENT ON COLUMN follow_up_records.satisfaction_score IS '满意度评分(1-5)';
COMMENT ON COLUMN follow_up_records.ai_suggestions IS 'AI建议';
COMMENT ON COLUMN follow_up_records.medication_changes IS '用药变更(JSON)';
COMMENT ON COLUMN follow_up_records.referral_info IS '转诊信息(JSON)';
