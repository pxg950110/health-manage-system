-- ============================================================================
-- 生命体征记录管理数据库表
-- 版本: V1.0.15
-- 说明: 实现生命体征记录管理，包括血压、血糖、心率、体重等健康数据的记录和预警
-- ============================================================================

-- ============================================================================
-- 1. 生命体征记录表
-- ============================================================================

CREATE TABLE IF NOT EXISTS vital_sign_records (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL REFERENCES patients(id),
    record_date TIMESTAMP NOT NULL,
    record_source VARCHAR(50) DEFAULT 'manual',             -- 'manual', 'device', 'import'

    -- 血压相关
    blood_pressure_systolic DECIMAL(6,2),                  -- 收缩压(mmHg)
    blood_pressure_diastolic DECIMAL(6,2),                 -- 舒张压(mmHg)
    blood_pressure_position VARCHAR(20),                   -- 'sitting', 'standing', 'lying'
    blood_pressure_arm VARCHAR(20),                        -- 'left', 'right'

    -- 血糖相关
    blood_glucose DECIMAL(6,2),                            -- 血糖值(mmol/L)
    blood_glucose_type VARCHAR(30),                        -- 'fasting', 'postprandial_2h', 'random', 'before_meal', 'bedtime'
    blood_glucose_unit VARCHAR(20) DEFAULT 'mmol/L',       -- 'mmol/L', 'mg/dL'

    -- 心率相关
    heart_rate INTEGER,                                    -- 心率(次/分)
    heart_rhythm VARCHAR(30),                              -- 'regular', 'irregular'
    heart_rate_variability DECIMAL(6,2),                   -- 心率变异性

    -- 血氧相关
    spo2 DECIMAL(5,2),                                     -- 血氧饱和度(%)
    spo2_status VARCHAR(20),                               -- 'normal', 'low', 'critical'

    -- 体温相关
    temperature DECIMAL(4,2),                              -- 体温(℃)
    temperature_type VARCHAR(20),                          -- 'oral', 'axillary', 'ear', 'forehead'

    -- 呼吸相关
    respiratory_rate INTEGER,                              -- 呼吸频率(次/分)

    -- 体重相关
    weight DECIMAL(6,2),                                   -- 体重(kg)
    height DECIMAL(6,2),                                   -- 身高(cm)
    bmi DECIMAL(5,2),                                      -- 体重指数
    waist_circumference DECIMAL(6,2),                      -- 腰围(cm)
    hip_circumference DECIMAL(6,2),                        -- 臀围(cm)
    waist_hip_ratio DECIMAL(5,4),                          -- 腰臀比

    -- 其他
    pain_score INTEGER,                                    -- 疼痛评分(0-10)
    consciousness_level VARCHAR(20),                       -- 意识水平 'alert', 'drowsy', 'stupor', 'coma'
    notes TEXT,                                            -- 备注

    -- 记录信息
    recorded_by BIGINT,                                    -- 记录人ID
    device_id VARCHAR(100),                                -- 设备ID（如果是设备录入）
    location VARCHAR(100),                                 -- 测量地点
    is_verified BOOLEAN DEFAULT false,                     -- 是否已验证
    verified_by BIGINT,                                    -- 验证人ID
    verified_at TIMESTAMP,                                 -- 验证时间

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE vital_sign_records IS '生命体征记录表';
COMMENT ON COLUMN vital_sign_records.patient_id IS '患者ID';
COMMENT ON COLUMN vital_sign_records.record_date IS '记录时间';
COMMENT ON COLUMN vital_sign_records.record_source IS '记录来源(manual手动/device设备/import导入)';
COMMENT ON COLUMN vital_sign_records.blood_pressure_systolic IS '收缩压(mmHg)';
COMMENT ON COLUMN vital_sign_records.blood_pressure_diastolic IS '舒张压(mmHg)';
COMMENT ON COLUMN vital_sign_records.blood_pressure_position IS '测量体位(sitting坐位/standing站位/lying卧位)';
COMMENT ON COLUMN vital_sign_records.blood_pressure_arm IS '测量手臂(left左臂/right右臂)';
COMMENT ON COLUMN vital_sign_records.blood_glucose IS '血糖值';
COMMENT ON COLUMN vital_sign_records.blood_glucose_type IS '血糖类型(fasting空腹/postprandial_2h餐后2h/random随机)';
COMMENT ON COLUMN vital_sign_records.heart_rate IS '心率(次/分)';
COMMENT ON COLUMN vital_sign_records.heart_rhythm IS '心律(regular规律/irregular不规律)';
COMMENT ON COLUMN vital_sign_records.spo2 IS '血氧饱和度(%)';
COMMENT ON COLUMN vital_sign_records.temperature IS '体温(℃)';
COMMENT ON COLUMN vital_sign_records.temperature_type IS '体温测量方式(oral口温/axillary腋温/ear耳温/forehead额温)';
COMMENT ON COLUMN vital_sign_records.respiratory_rate IS '呼吸频率(次/分)';
COMMENT ON COLUMN vital_sign_records.weight IS '体重(kg)';
COMMENT ON COLUMN vital_sign_records.height IS '身高(cm)';
COMMENT ON COLUMN vital_sign_records.bmi IS '体重指数';
COMMENT ON COLUMN vital_sign_records.waist_circumference IS '腰围(cm)';
COMMENT ON COLUMN vital_sign_records.pain_score IS '疼痛评分(0-10)';
COMMENT ON COLUMN vital_sign_records.consciousness_level IS '意识水平(alert清醒/drowsy嗜睡/stupor昏睡/coma昏迷)';

CREATE INDEX idx_vital_sign_patient ON vital_sign_records(patient_id);
CREATE INDEX idx_vital_sign_date ON vital_sign_records(record_date);
CREATE INDEX idx_vital_sign_patient_date ON vital_sign_records(patient_id, record_date);
CREATE INDEX idx_vital_sign_recorded_by ON vital_sign_records(recorded_by);

-- ============================================================================
-- 2. 生命体征预警表
-- ============================================================================

CREATE TABLE IF NOT EXISTS vital_sign_alerts (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL REFERENCES patients(id),
    vital_sign_id BIGINT REFERENCES vital_sign_records(id),

    -- 预警信息
    metric_type VARCHAR(50) NOT NULL,                      -- 指标类型
    metric_value DECIMAL(10,2),                            -- 实际值
    threshold_min DECIMAL(10,2),                           -- 阈值下限
    threshold_max DECIMAL(10,2),                           -- 阈值上限
    alert_level VARCHAR(20) NOT NULL,                      -- 'info', 'warning', 'critical'
    alert_message TEXT NOT NULL,                           -- 预警消息
    alert_rule_id BIGINT,                                  -- 触发的规则ID

    -- 处理状态
    status VARCHAR(20) DEFAULT 'active',                   -- 'active', 'acknowledged', 'resolved', 'dismissed'
    is_read BOOLEAN DEFAULT false,                         -- 是否已读

    -- 处理信息
    acknowledged_by BIGINT,                                -- 确认人ID
    acknowledged_at TIMESTAMP,                             -- 确认时间
    resolved_by BIGINT,                                    -- 解决人ID
    resolved_at TIMESTAMP,                                 -- 解决时间
    resolution_note TEXT,                                  -- 解决备注

    -- 通知状态
    notification_sent BOOLEAN DEFAULT false,               -- 是否已发送通知
    notification_sent_at TIMESTAMP,                        -- 通知发送时间
    notification_method VARCHAR(50),                       -- 通知方式

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE vital_sign_alerts IS '生命体征预警表';
COMMENT ON COLUMN vital_sign_alerts.metric_type IS '指标类型(blood_pressure/blood_glucose/heart_rate/spo2/temperature)';
COMMENT ON COLUMN vital_sign_alerts.metric_value IS '实际值';
COMMENT ON COLUMN vital_sign_alerts.threshold_min IS '阈值下限';
COMMENT ON COLUMN vital_sign_alerts.threshold_max IS '阈值上限';
COMMENT ON COLUMN vital_sign_alerts.alert_level IS '预警级别(info提示/warning警告/critical危急)';
COMMENT ON COLUMN vital_sign_alerts.alert_message IS '预警消息';
COMMENT ON COLUMN vital_sign_alerts.status IS '状态(active活跃/acknowledged已确认/resolved已解决/dismissed已忽略)';

CREATE INDEX idx_vital_alert_patient ON vital_sign_alerts(patient_id);
CREATE INDEX idx_vital_alert_status ON vital_sign_alerts(status);
CREATE INDEX idx_vital_alert_level ON vital_sign_alerts(alert_level);
CREATE INDEX idx_vital_alert_date ON vital_sign_alerts(created_at);
CREATE INDEX idx_vital_alert_unresolved ON vital_sign_alerts(status) WHERE status = 'active';

-- ============================================================================
-- 3. 生命体征阈值配置表
-- ============================================================================

CREATE TABLE IF NOT EXISTS vital_sign_thresholds (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT REFERENCES patients(id),             -- NULL表示系统默认阈值
    metric_type VARCHAR(50) NOT NULL,                      -- 指标类型

    -- 正常范围
    normal_min DECIMAL(10,2),                              -- 正常下限
    normal_max DECIMAL(10,2),                              -- 正常上限

    -- 预警阈值
    warning_low DECIMAL(10,2),                             -- 预警下限
    warning_high DECIMAL(10,2),                            -- 预警上限

    -- 危急阈值
    critical_low DECIMAL(10,2),                            -- 危急下限
    critical_high DECIMAL(10,2),                           -- 危急上限

    -- 配置信息
    unit VARCHAR(20),                                      -- 单位
    description TEXT,                                      -- 描述
    is_active BOOLEAN DEFAULT true,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    UNIQUE(patient_id, metric_type)
);

COMMENT ON TABLE vital_sign_thresholds IS '生命体征阈值配置表';
COMMENT ON COLUMN vital_sign_thresholds.patient_id IS '患者ID(NULL表示系统默认)';
COMMENT ON COLUMN vital_sign_thresholds.metric_type IS '指标类型';
COMMENT ON COLUMN vital_sign_thresholds.normal_min IS '正常范围下限';
COMMENT ON COLUMN vital_sign_thresholds.normal_max IS '正常范围上限';
COMMENT ON COLUMN vital_sign_thresholds.warning_low IS '预警阈值下限';
COMMENT ON COLUMN vital_sign_thresholds.warning_high IS '预警阈值上限';
COMMENT ON COLUMN vital_sign_thresholds.critical_low IS '危急阈值下限';
COMMENT ON COLUMN vital_sign_thresholds.critical_high IS '危急阈值上限';

CREATE INDEX idx_threshold_patient ON vital_sign_thresholds(patient_id);
CREATE INDEX idx_threshold_metric ON vital_sign_thresholds(metric_type);

-- ============================================================================
-- 4. 插入默认阈值配置
-- ============================================================================

INSERT INTO vital_sign_thresholds (patient_id, metric_type, normal_min, normal_max, warning_low, warning_high, critical_low, critical_high, unit, description, created_by) VALUES
-- 血压（收缩压）
(NULL, 'blood_pressure_systolic', 90, 140, 80, 160, 60, 180, 'mmHg', '收缩压正常范围90-140mmHg', 1),
-- 血压（舒张压）
(NULL, 'blood_pressure_diastolic', 60, 90, 50, 100, 40, 120, 'mmHg', '舒张压正常范围60-90mmHg', 1),
-- 空腹血糖
(NULL, 'blood_glucose_fasting', 3.9, 6.1, 3.0, 7.0, 2.8, 16.7, 'mmol/L', '空腹血糖正常范围3.9-6.1mmol/L', 1),
-- 餐后2小时血糖
(NULL, 'blood_glucose_postprandial', 3.9, 7.8, 3.0, 11.1, 2.8, 16.7, 'mmol/L', '餐后2小时血糖正常范围3.9-7.8mmol/L', 1),
-- 心率
(NULL, 'heart_rate', 60, 100, 50, 120, 40, 150, 'bpm', '心率正常范围60-100次/分', 1),
-- 血氧饱和度
(NULL, 'spo2', 95, 100, 90, 94, 0, 90, '%', '血氧饱和度正常范围95-100%', 1),
-- 体温
(NULL, 'temperature', 36.0, 37.3, 35.5, 38.0, 35.0, 40.0, '℃', '体温正常范围36.0-37.3℃', 1),
-- 呼吸频率
(NULL, 'respiratory_rate', 12, 20, 10, 24, 8, 30, 'bpm', '呼吸频率正常范围12-20次/分', 1),
-- BMI
(NULL, 'bmi', 18.5, 23.9, 17.0, 28.0, 16.0, 35.0, 'kg/m²', 'BMI正常范围18.5-23.9', 1);

-- ============================================================================
-- 5. 生命体征趋势视图
-- ============================================================================

CREATE OR REPLACE VIEW vw_vital_sign_trends AS
SELECT
    patient_id,
    DATE(record_date) as record_date,
    AVG(blood_pressure_systolic) as avg_systolic,
    MIN(blood_pressure_systolic) as min_systolic,
    MAX(blood_pressure_systolic) as max_systolic,
    AVG(blood_pressure_diastolic) as avg_diastolic,
    MIN(blood_pressure_diastolic) as min_diastolic,
    MAX(blood_pressure_diastolic) as max_diastolic,
    AVG(blood_glucose) as avg_glucose,
    MIN(blood_glucose) as min_glucose,
    MAX(blood_glucose) as max_glucose,
    AVG(heart_rate) as avg_heart_rate,
    MIN(heart_rate) as min_heart_rate,
    MAX(heart_rate) as max_heart_rate,
    AVG(spo2) as avg_spo2,
    AVG(temperature) as avg_temperature,
    AVG(weight) as avg_weight,
    MAX(bmi) as latest_bmi
FROM vital_sign_records
GROUP BY patient_id, DATE(record_date)
ORDER BY patient_id, record_date DESC;

COMMENT ON VIEW vw_vital_sign_trends IS '生命体征每日趋势汇总视图';

-- ============================================================================
-- 6. 患者最新生命体征视图
-- ============================================================================

CREATE OR REPLACE VIEW vw_patient_latest_vitals AS
SELECT DISTINCT ON (patient_id)
    patient_id,
    id as record_id,
    record_date,
    blood_pressure_systolic,
    blood_pressure_diastolic,
    blood_glucose,
    blood_glucose_type,
    heart_rate,
    heart_rhythm,
    spo2,
    temperature,
    respiratory_rate,
    weight,
    bmi,
    pain_score,
    consciousness_level,
    notes,
    recorded_by,
    created_at
FROM vital_sign_records
ORDER BY patient_id, record_date DESC;

COMMENT ON VIEW vw_patient_latest_vitals IS '患者最新生命体征视图';
