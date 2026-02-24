-- ==========================================
-- 疾病健康管理系统 - 健康异常告警数据库初始化脚本
-- ==========================================
-- 创建日期: 2024-02-11

-- 异常告警表 (health_anomaly_alerts)
CREATE TABLE IF NOT EXISTS health_anomaly_alerts (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT COMMENT '用户ID',
    data_type VARCHAR(50) COMMENT '数据类型',
    metric_name VARCHAR(100) COMMENT '指标名称',
    detected_value VARCHAR(50) COMMENT '检测到的值',
    normal_min VARCHAR(50) COMMENT '正常最小值',
    normal_max VARCHAR(50) COMMENT '正常最大值',
    alert_type VARCHAR(20) COMMENT '告警类型',
    severity VARCHAR(20) COMMENT '严重程度',
    message TEXT COMMENT '告警消息',
    is_read TINYINT(1) DEFAULT 0 COMMENT '是否已读',
    is_resolved TINYINT(1) DEFAULT 0 COMMENT '是否已解决',
    health_record_id BIGINT COMMENT '关联的健康记录ID',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT = '健康异常告警表';

-- 告警规则表 (health_alert_rules)
CREATE TABLE IF NOT EXISTS health_alert_rules (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT COMMENT '用户ID（null表示全局默认规则）',
    data_type VARCHAR(50) COMMENT '数据类型',
    metric_name VARCHAR(100) COMMENT '指标名称',
    rule_type VARCHAR(20) COMMENT '规则类型（range, change_rate, pattern）',
    min_value VARCHAR(50) COMMENT '最小值',
    max_value VARCHAR(50) COMMENT '最大值',
    change_rate_threshold VARCHAR(10) COMMENT '变化率阈值（百分比）',
    is_enabled TINYINT(1) DEFAULT 1 COMMENT '是否启用',
    severity VARCHAR(20) COMMENT '严重程度',
    description TEXT COMMENT '规则描述',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT = '告警规则表';

-- 告警偏好设置表 (health_alert_preferences)
CREATE TABLE IF NOT EXISTS health_alert_preferences (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    email_enabled TINYINT(1) DEFAULT 1 COMMENT '是否启用邮件通知',
    sms_enabled TINYINT(1) DEFAULT 0 COMMENT '是否启用短信通知',
    push_enabled TINYINT(1) DEFAULT 1 COMMENT '是否启用推送通知',
    frequency VARCHAR(20) DEFAULT 'daily' COMMENT '告警频率',
    quiet_hours_start VARCHAR(10) DEFAULT '22:00:00' COMMENT '免打扰时段开始',
    quiet_hours_end VARCHAR(10) DEFAULT '08:00:00' COMMENT '免打扰时段结束',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT = '告警偏好设置表';

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_anomaly_alerts_user_id ON health_anomaly_alerts(user_id);
CREATE INDEX IF NOT EXISTS idx_anomaly_alerts_created_at ON health_anomaly_alerts(created_at);
CREATE INDEX IF NOT EXISTS idx_anomaly_alerts_is_read ON health_anomaly_alerts(is_read);
CREATE INDEX IF NOT EXISTS idx_anomaly_alerts_data_type ON health_anomaly_alerts(data_type);

CREATE INDEX IF NOT EXISTS idx_alert_rules_user_id ON health_alert_rules(user_id);
CREATE INDEX IF NOT EXISTS idx_alert_rules_data_type_metric ON health_alert_rules(data_type, metric_name);
CREATE INDEX IF NOT EXISTS idx_alert_rules_is_enabled ON health_alert_rules(is_enabled);

CREATE INDEX IF NOT EXISTS idx_alert_preferences_user_id ON health_alert_preferences(user_id);

-- 插入默认告警规则（心率）
INSERT INTO health_alert_rules (user_id, data_type, metric_name, rule_type, min_value, max_value, change_rate_threshold, is_enabled, severity, description) VALUES
    (NULL, 'vital_signs', 'heartRate', 'range', '40', '120', NULL, 1, 'warning', '心率正常范围：40-120次/分'),
    (NULL, 'vital_signs', 'heartRate', 'range', '120', '180', NULL, 1, 'critical', '心率异常范围：>180次/分'),
    (NULL, 'vital_signs', 'bloodPressure.systolic', 'range', '90', '140', NULL, 1, 'warning', '收缩压正常范围：90-140 mmHg'),
    (NULL, 'vital_signs', 'bloodPressure.systolic', 'range', '140', '180', NULL, 1, 'critical', '收缩压异常范围：>180 mmHg'),
    (NULL, 'vital_signs', 'bloodPressure.diastolic', 'range', '60', '90', NULL, 1, 'info', '舒张压正常范围：60-90 mmHg'),
    (NULL, 'vital_signs', 'bloodPressure.diastolic', 'range', '90', '110', NULL, 1, 'warning', '舒张压异常范围：>90 mmHg'),
    (NULL, 'vital_signs', 'bloodSugar', 'range', '3.9', '6.1', NULL, 1, 'warning', '空腹血糖正常范围：3.9-6.1 mmol/L'),
    (NULL, 'vital_signs', 'bloodSugar', 'range', '6.1', '11.1', NULL, 1, 'critical', '空腹血糖异常范围：>11.1 mmol/L'),
    (NULL, 'vital_signs', 'temperature', 'pattern', '36.0', '37.5', NULL, 1, 'info', '体温正常范围：36.0-37.5°C'),
    (NULL, 'vital_signs', 'temperature', 'pattern', '37.5', '38.5', NULL, 1, 'warning', '体温稍高范围：37.5-38.5°C'),
    (NULL, 'vital_signs', 'temperature', 'pattern', '38.5', '40.0', NULL, 1, 'critical', '体温高温范围：>38.5°C');

-- 验证数据
SELECT '告警规则和表初始化完成' AS status;
SELECT COUNT(*) AS rule_count FROM health_alert_rules;
SELECT COUNT(*) AS preference_count FROM health_alert_preferences;
