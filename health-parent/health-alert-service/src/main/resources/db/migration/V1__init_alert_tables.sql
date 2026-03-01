-- 预警服务数据库初始化脚本

-- 预警表
CREATE TABLE IF NOT EXISTS alerts (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    alert_type VARCHAR(50) NOT NULL,
    severity VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    title VARCHAR(200) NOT NULL,
    description TEXT,
    health_data JSONB,
    current_value NUMERIC(10, 2),
    reference_range VARCHAR(100),
    rule_id BIGINT,
    risk_level INTEGER,
    handled_by BIGINT,
    handled_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 预警规则表
CREATE TABLE IF NOT EXISTS alert_rules (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    rule_code VARCHAR(100) UNIQUE NOT NULL,
    rule_type VARCHAR(50) NOT NULL,
    description TEXT,
    conditions JSONB,
    severity VARCHAR(20) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    priority INTEGER,
    cooldown_seconds INTEGER,
    notification_channels JSONB,
    created_by BIGINT NOT NULL,
    updated_by BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 预警处理记录表
CREATE TABLE IF NOT EXISTS alert_handlings (
    id BIGSERIAL PRIMARY KEY,
    alert_id BIGINT NOT NULL,
    handled_by BIGINT NOT NULL,
    handler_name VARCHAR(100),
    handling_type VARCHAR(50) NOT NULL,
    handling_content TEXT,
    result_notes TEXT,
    status_from VARCHAR(20),
    status_to VARCHAR(20),
    is_patient_contacted BOOLEAN,
    patient_response TEXT,
    next_follow_up TIMESTAMP,
    handling_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_alerts_patient_id ON alerts(patient_id);
CREATE INDEX IF NOT EXISTS idx_alerts_alert_type ON alerts(alert_type);
CREATE INDEX IF NOT EXISTS idx_alerts_severity ON alerts(severity);
CREATE INDEX IF NOT EXISTS idx_alerts_status ON alerts(status);
CREATE INDEX IF NOT EXISTS idx_alerts_created_at ON alerts(created_at);
CREATE INDEX IF NOT EXISTS idx_alerts_rule_id ON alerts(rule_id);

CREATE INDEX IF NOT EXISTS idx_rules_rule_type ON alert_rules(rule_type);
CREATE INDEX IF NOT EXISTS idx_rules_is_active ON alert_rules(is_active);

CREATE INDEX IF NOT EXISTS idx_handlings_alert_id ON alert_handlings(alert_id);
CREATE INDEX IF NOT EXISTS idx_handlings_handled_by ON alert_handlings(handled_by);
CREATE INDEX IF NOT EXISTS idx_handlings_handling_time ON alert_handlings(handling_time);

-- 插入默认预警规则
INSERT INTO alert_rules (name, rule_code, rule_type, description, conditions, severity, priority, cooldown_seconds, created_by) VALUES
('高血压预警', 'BLOOD_PRESSURE_HIGH', 'BLOOD_PRESSURE', '收缩压≥140mmHg或舒张压≥90mmHg', '{"systolic": {"min": 140}, "diastolic": {"min": 90}}', 'HIGH', 100, 3600, 0),
('低血压预警', 'BLOOD_PRESSURE_LOW', 'BLOOD_PRESSURE', '收缩压≤90mmHg或舒张压≤60mmHg', '{"systolic": {"max": 90}, "diastolic": {"max": 60}}', 'MEDIUM', 90, 3600, 0),
('高血糖预警', 'BLOOD_GLUCOSE_HIGH', 'BLOOD_GLUCOSE', '空腹血糖≥7.0mmol/L', '{"glucose": {"min": 7.0}}', 'HIGH', 100, 3600, 0),
('低血糖预警', 'BLOOD_GLUCOSE_LOW', 'BLOOD_GLUCOSE', '血糖≤3.9mmol/L', '{"glucose": {"max": 3.9}}', 'CRITICAL', 100, 1800, 0),
('心率过快预警', 'HEART_RATE_HIGH', 'HEART_RATE', '心率≥100次/分钟', '{"heartRate": {"min": 100}}', 'MEDIUM', 80, 3600, 0),
('心率过慢预警', 'HEART_RATE_LOW', 'HEART_RATE', '心率≤60次/分钟', '{"heartRate": {"max": 60}}', 'MEDIUM', 80, 3600, 0),
('用药依从性预警', 'MEDICATION_COMPLIANCE', 'COMPLIANCE', '用药依从性低于80%', '{"compliance": {"max": 0.8}}', 'LOW', 50, 7200, 0)
ON CONFLICT (rule_code) DO NOTHING;

-- 添加注释
COMMENT ON TABLE alerts IS '健康预警表';
COMMENT ON TABLE alert_rules IS '预警规则表';
COMMENT ON TABLE alert_handlings IS '预警处理记录表';

COMMENT ON COLUMN alerts.health_data IS '触发预警的健康数据（JSON格式）';
COMMENT ON COLUMN alert_rules.conditions IS '规则条件（JSON格式）';
COMMENT ON COLUMN alert_rules.cooldown_seconds IS '冷却时间（秒）- 同一患者相同规则触发间隔';
