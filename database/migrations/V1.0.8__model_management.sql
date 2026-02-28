-- =============================================
-- 配置管理 - 表模型管理和AI模型管理
-- 创建日期：2026-02-27
-- 版本：V1.0.8
-- =============================================

-- =============================================
-- 1. 表模型管理相关表
-- =============================================

-- 1.1 表模型元数据表
DROP TABLE IF EXISTS sys_table_model;
CREATE TABLE sys_table_model (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    model_name VARCHAR(100) NOT NULL COMMENT '模型名称',
    model_code VARCHAR(100) NOT NULL COMMENT '模型标识',
    module_code VARCHAR(50) COMMENT '所属模块',
    table_name VARCHAR(100) NOT NULL COMMENT '数据库表名',
    description TEXT COMMENT '模型描述',
    status VARCHAR(20) DEFAULT 'draft' COMMENT '状态：draft-草稿,published-已发布,archived-已归档',
    version VARCHAR(20) DEFAULT '1.0.0' COMMENT '版本号',
    created_by VARCHAR(50) COMMENT '创建人',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_by VARCHAR(50) COMMENT '更新人',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    published_by VARCHAR(50) COMMENT '发布人',
    published_time DATETIME COMMENT '发布时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '是否删除：0-否,1-是',
    
    UNIQUE KEY uk_model_code (model_code),
    INDEX idx_module_code (module_code),
    INDEX idx_status (status),
    INDEX idx_created_time (created_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='表模型元数据';

-- 1.2 字段模型配置表
DROP TABLE IF EXISTS sys_field_model;
CREATE TABLE sys_field_model (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    model_id BIGINT NOT NULL COMMENT '所属模型ID',
    field_name VARCHAR(100) NOT NULL COMMENT '字段名称',
    field_code VARCHAR(100) NOT NULL COMMENT '字段标识',
    field_type VARCHAR(50) NOT NULL COMMENT '字段类型：String,Integer,Decimal,DateTime等',
    field_length INT COMMENT '字段长度',
    decimal_places INT COMMENT '小数位数',
    is_required TINYINT DEFAULT 0 COMMENT '是否必填：0-否,1-是',
    default_value VARCHAR(500) COMMENT '默认值',
    validation_rule TEXT COMMENT '校验规则（JSON格式）',
    display_config TEXT COMMENT '显示配置（JSON格式）',
    sort_order INT DEFAULT 0 COMMENT '排序',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    INDEX idx_model_id (model_id),
    UNIQUE KEY uk_model_field (model_id, field_code),
    FOREIGN KEY (fk_model_id) REFERENCES sys_table_model(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='字段模型配置';

-- 1.3 模型版本历史表
DROP TABLE IF EXISTS sys_model_version;
CREATE TABLE sys_model_version (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    model_id BIGINT NOT NULL COMMENT '模型ID',
    version VARCHAR(20) NOT NULL COMMENT '版本号',
    model_config TEXT NOT NULL COMMENT '模型配置（JSON格式）',
    change_log TEXT COMMENT '变更日志',
    created_by VARCHAR(50) COMMENT '创建人',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    
    INDEX idx_model_version (model_id, version),
    FOREIGN KEY (fk_model_ver) REFERENCES sys_table_model(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='模型版本历史';

-- =============================================
-- 2. AI模型管理相关表
-- =============================================

-- 2.1 AI模型配置表
DROP TABLE IF EXISTS sys_ai_model;
CREATE TABLE sys_ai_model (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    model_name VARCHAR(100) NOT NULL COMMENT '模型名称',
    model_code VARCHAR(100) NOT NULL COMMENT '模型标识',
    model_type VARCHAR(50) NOT NULL COMMENT '模型类型：risk_assessment-风险评估,consultation-智能问答,analysis-文本分析,diagnosis-辅助诊断',
    provider VARCHAR(50) NOT NULL COMMENT '提供商：anthropic,openai,azure等',
    model_version VARCHAR(100) NOT NULL COMMENT '模型版本号',
    description TEXT COMMENT '模型描述',
    status VARCHAR(20) DEFAULT 'disabled' COMMENT '状态：enabled-启用,disabled-禁用,testing-测试中',
    config_version VARCHAR(20) DEFAULT '1.0.0' COMMENT '配置版本',
    created_by VARCHAR(50) COMMENT '创建人',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_by VARCHAR(50) COMMENT '更新人',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    UNIQUE KEY uk_model_code (model_code),
    INDEX idx_model_type (model_type),
    INDEX idx_status (status),
    INDEX idx_created_time (created_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI模型配置';

-- 2.2 AI模型参数配置表
DROP TABLE IF EXISTS sys_ai_model_params;
CREATE TABLE sys_ai_model_params (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    model_id BIGINT NOT NULL COMMENT '模型ID',
    api_endpoint VARCHAR(500) COMMENT 'API端点',
    api_key_encrypted TEXT COMMENT 'API Key（加密存储）',
    parameters TEXT COMMENT '模型参数（JSON格式）',
    timeout INT DEFAULT 30000 COMMENT '超时时间（毫秒）',
    retry_count INT DEFAULT 3 COMMENT '重试次数',
    retry_delay INT DEFAULT 1000 COMMENT '重试延迟（毫秒）',
    rate_limit INT COMMENT '限流（次/分钟）',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    UNIQUE KEY uk_model_id (model_id),
    FOREIGN KEY (fk_ai_model) REFERENCES sys_ai_model(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI模型参数配置';

-- 2.3 AI Prompt配置表
DROP TABLE IF EXISTS sys_ai_prompt;
CREATE TABLE sys_ai_prompt (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    model_id BIGINT NOT NULL COMMENT '模型ID',
    prompt_type VARCHAR(50) NOT NULL COMMENT 'Prompt类型：system-系统提示,user-用户提示',
    prompt_content TEXT NOT NULL COMMENT 'Prompt内容',
    variables TEXT COMMENT '变量配置（JSON格式）',
    examples TEXT COMMENT 'Few-shot示例（JSON格式）',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    INDEX idx_model_id (model_id),
    FOREIGN KEY (fk_ai_prompt_model) REFERENCES sys_ai_model(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI Prompt配置';

-- 2.4 AI调用日志表
DROP TABLE IF EXISTS sys_ai_call_log;
CREATE TABLE sys_ai_call_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    model_id BIGINT COMMENT '模型ID',
    model_code VARCHAR(100) COMMENT '模型标识',
    user_id VARCHAR(50) COMMENT '调用用户ID',
    session_id VARCHAR(100) COMMENT '会话ID',
    input_text TEXT COMMENT '输入内容',
    output_text TEXT COMMENT '输出内容',
    input_tokens INT COMMENT '输入Token数',
    output_tokens INT COMMENT '输出Token数',
    total_tokens INT COMMENT '总Token数',
    cost DECIMAL(10, 6) COMMENT '费用（美元）',
    response_time INT COMMENT '响应时间（毫秒）',
    status VARCHAR(20) COMMENT '状态：success-成功,failed-失败',
    error_message TEXT COMMENT '错误信息',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    
    INDEX idx_model_time (model_id, created_time),
    INDEX idx_user_time (user_id, created_time),
    INDEX idx_session (session_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI调用日志';

-- =============================================
-- 3. 初始化数据
-- =============================================

-- 3.1 插入默认表模型
INSERT INTO sys_table_model (model_name, model_code, module_code, table_name, description, status, version, created_by) VALUES
('健康记录表', 'health_record', 'health', 't_health_record', '用于记录患者的健康数据，包括血压、血糖、心率等指标', 'published', '1.0.0', 'system'),
('患者信息表', 'patient_info', 'patient', 't_patient_info', '存储患者的基本信息', 'published', '1.0.0', 'system'),
('随访记录表', 'followup_record', 'followup', 't_followup_record', '记录随访执行情况', 'published', '1.0.0', 'system');

-- 3.2 插入默认AI模型
INSERT INTO sys_ai_model (model_name, model_code, model_type, provider, model_version, description, status, created_by) VALUES
('健康风险评估模型', 'health_risk_assessment', 'risk_assessment', 'anthropic', 'claude-3-opus-20240229', '根据患者的健康数据评估健康风险等级', 'enabled', 'system'),
('健康咨询助手', 'health_consultation', 'consultation', 'anthropic', 'claude-3-opus-20240229', '智能健康咨询问答助手', 'enabled', 'system'),
('问卷答案分析', 'questionnaire_analysis', 'analysis', 'anthropic', 'claude-3-sonnet-20240229', '分析问卷答案，提取关键信息', 'testing', 'system');

-- 3.3 插入AI模型参数
INSERT INTO sys_ai_model_params (model_id, api_endpoint, parameters, timeout, retry_count, rate_limit)
SELECT 
    id,
    'https://api.anthropic.com/v1/messages',
    '{"temperature": 0.7, "max_tokens": 2000, "top_p": 0.9}',
    30000,
    3,
    60
FROM sys_ai_model;

-- 3.4 插入默认Prompt
INSERT INTO sys_ai_prompt (model_id, prompt_type, prompt_content, variables)
SELECT 
    id,
    'system',
    '你是一位专业的健康管理师，具有丰富的慢性病管理经验。你的职责是根据患者的健康数据，提供专业的健康风险评估和建议。

## 专业要求
1. 基于循证医学原则
2. 使用专业医学术语
3. 给出具体可执行的建议
4. 必要时建议就医

## 限制条件
- 不做确诊诊断
- 不推荐具体药物
- 不替代医生建议',
    '["patientName", "age", "gender", "diseases", "healthData"]'
FROM sys_ai_model WHERE model_code = 'health_risk_assessment';

-- =============================================
-- 4. 创建视图
-- =============================================

-- 4.1 表模型详情视图
DROP VIEW IF EXISTS v_table_model_detail;
CREATE VIEW v_table_model_detail AS
SELECT 
    tm.*,
    COUNT(fm.id) AS field_count,
    GROUP_CONCAT(fm.field_name ORDER BY fm.sort_order SEPARATOR ', ') AS field_names
FROM sys_table_model tm
LEFT JOIN sys_field_model fm ON tm.id = fm.model_id
WHERE tm.is_deleted = 0
GROUP BY tm.id;

-- 4.2 AI模型统计视图
DROP VIEW IF EXISTS v_ai_model_stats;
CREATE VIEW v_ai_model_stats AS
SELECT 
    am.id,
    am.model_name,
    am.model_code,
    am.model_type,
    am.status,
    COUNT(log.id) AS total_calls,
    SUM(CASE WHEN log.status = 'success' THEN 1 ELSE 0 END) AS success_calls,
    SUM(CASE WHEN log.status = 'failed' THEN 1 ELSE 0 END) AS failed_calls,
    SUM(log.total_tokens) AS total_tokens,
    SUM(log.cost) AS total_cost,
    AVG(log.response_time) AS avg_response_time
FROM sys_ai_model am
LEFT JOIN sys_ai_call_log log ON am.id = log.model_id
GROUP BY am.id;

-- =============================================
-- 5. 创建存储过程
-- =============================================

-- 5.1 发布表模型
DROP PROCEDURE IF EXISTS sp_publish_table_model;
DELIMITER //
CREATE PROCEDURE sp_publish_table_model(
    IN p_model_id BIGINT,
    IN p_published_by VARCHAR(50)
)
BEGIN
    DECLARE v_model_config TEXT;
    DECLARE v_version VARCHAR(20);
    
    -- 获取当前配置
    SELECT 
        JSON_OBJECT(
            'modelName', model_name,
            'modelCode', model_code,
            'tableName', table_name,
            'description', description,
            'fields', (
                SELECT JSON_ARRAYAGG(
                    JSON_OBJECT(
                        'fieldName', field_name,
                        'fieldCode', field_code,
                        'fieldType', field_type,
                        'isRequired', is_required
                    )
                )
                FROM sys_field_model
                WHERE model_id = p_model_id
            )
        ),
        version
    INTO v_model_config, v_version
    FROM sys_table_model
    WHERE id = p_model_id;
    
    -- 保存版本历史
    INSERT INTO sys_model_version (model_id, version, model_config, created_by)
    VALUES (p_model_id, v_version, v_model_config, p_published_by);
    
    -- 更新状态
    UPDATE sys_table_model
    SET status = 'published',
        published_by = p_published_by,
        published_time = NOW(),
        updated_by = p_published_by,
        updated_time = NOW()
    WHERE id = p_model_id;
    
    SELECT '发布成功' AS message;
END //
DELIMITER ;

-- 5.2 清理过期AI日志
DROP PROCEDURE IF EXISTS sp_clean_ai_logs;
DELIMITER //
CREATE PROCEDURE sp_clean_ai_logs(
    IN p_days INT
)
BEGIN
    DELETE FROM sys_ai_call_log
    WHERE created_time < DATE_SUB(NOW(), INTERVAL p_days DAY);
    
    SELECT ROW_COUNT() AS deleted_rows;
END //
DELIMITER ;

-- =============================================
-- 完成
-- =============================================
