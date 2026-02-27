-- =============================================
-- CDR模型管理 - 数据库表
-- 创建日期：2026-02-27
-- 版本：V1.0.10
-- =============================================

-- =============================================
-- 1. CDR模型表
-- =============================================
DROP TABLE IF EXISTS sys_cdr_model;
CREATE TABLE sys_cdr_model (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    model_name VARCHAR(100) NOT NULL COMMENT '模型名称',
    model_code VARCHAR(100) NOT NULL COMMENT '模型标识',
    cdr_type VARCHAR(50) NOT NULL COMMENT 'CDR数据类型',
    data_source VARCHAR(50) COMMENT '数据来源',
    source_table VARCHAR(100) NOT NULL COMMENT '源表名',
    target_table VARCHAR(100) NOT NULL COMMENT '目标表名',
    fhir_resource_type VARCHAR(100) COMMENT 'FHIR资源类型',
    description TEXT COMMENT '模型描述',
    etl_config TEXT COMMENT 'ETL配置（JSON）',
    field_mapping TEXT COMMENT '字段映射（JSON）',
    validation_rules TEXT COMMENT '校验规则（JSON）',
    status VARCHAR(20) DEFAULT 'draft' COMMENT '状态：draft-草稿,published-已发布,archived-已归档',
    version VARCHAR(20) DEFAULT '1.0.0' COMMENT '版本号',
    sync_frequency INT COMMENT '同步频率（分钟）',
    last_sync_time DATETIME COMMENT '最后同步时间',
    created_by VARCHAR(50) COMMENT '创建人',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_by VARCHAR(50) COMMENT '更新人',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '是否删除',
    
    UNIQUE KEY uk_model_code (model_code),
    INDEX idx_cdr_type (cdr_type),
    INDEX idx_data_source (data_source),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='CDR模型配置';

-- =============================================
-- 2. CDR字段映射表
-- =============================================
DROP TABLE IF EXISTS sys_cdr_field_mapping;
CREATE TABLE sys_cdr_field_mapping (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    model_id BIGINT NOT NULL COMMENT '所属模型ID',
    source_field VARCHAR(100) NOT NULL COMMENT '源字段名',
    source_type VARCHAR(50) COMMENT '源字段类型',
    target_field VARCHAR(100) NOT NULL COMMENT '目标字段名',
    target_type VARCHAR(50) COMMENT '目标字段类型',
    fhir_path VARCHAR(200) COMMENT 'FHIR路径',
    transform_rule VARCHAR(500) COMMENT '转换规则',
    is_primary_key TINYINT DEFAULT 0 COMMENT '是否主键',
    is_required TINYINT DEFAULT 0 COMMENT '是否必填',
    default_value VARCHAR(500) COMMENT '默认值',
    validation_rule VARCHAR(500) COMMENT '校验规则',
    description VARCHAR(500) COMMENT '字段描述',
    sort_order INT DEFAULT 0 COMMENT '排序',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    INDEX idx_model_id (model_id),
    FOREIGN KEY (fk_model_id) REFERENCES sys_cdr_model(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='CDR字段映射配置';

-- =============================================
-- 3. CDR同步日志表
-- =============================================
DROP TABLE IF EXISTS sys_cdr_sync_log;
CREATE TABLE sys_cdr_sync_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    model_id BIGINT NOT NULL COMMENT '模型ID',
    model_code VARCHAR(100) COMMENT '模型标识',
    sync_type VARCHAR(20) COMMENT '同步类型：full-全量,incremental-增量',
    start_time DATETIME COMMENT '开始时间',
    end_time DATETIME COMMENT '结束时间',
    status VARCHAR(20) COMMENT '状态：running-运行中,success-成功,failed-失败',
    total_count INT COMMENT '总记录数',
    success_count INT COMMENT '成功记录数',
    failed_count INT COMMENT '失败记录数',
    error_message TEXT COMMENT '错误信息',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    
    INDEX idx_model_time (model_id, created_time),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='CDR同步日志';

-- =============================================
-- 4. 初始化数据 - 示例CDR模型
-- =============================================

-- 4.1 患者基本信息模型
INSERT INTO sys_cdr_model (model_name, model_code, cdr_type, data_source, source_table, target_table, fhir_resource_type, description, status, version, sync_frequency) VALUES
('患者基本信息', 'patient_info', 'PATIENT', 'HIS', 'his_patient_info', 'cdr_patient', 'Patient', '患者基本信息数据模型', 'published', '1.0.0', 60);

-- 4.2 检验结果模型
INSERT INTO sys_cdr_model (model_name, model_code, cdr_type, data_source, source_table, target_table, fhir_resource_type, description, status, version, sync_frequency) VALUES
('检验结果', 'lab_result', 'LAB_RESULT', 'LIS', 'lis_result', 'cdr_lab_result', 'Observation', '检验结果数据模型', 'published', '1.0.0', 30);

-- 4.3 检查报告模型
INSERT INTO sys_cdr_model (model_name, model_code, cdr_type, data_source, source_table, target_table, fhir_resource_type, description, status, version, sync_frequency) VALUES
('检查报告', 'exam_report', 'EXAM_REPORT', 'PACS', 'pacs_report', 'cdr_exam_report', 'DiagnosticReport', '检查报告数据模型', 'published', '1.0.0', 60);

-- 4.4 处方信息模型
INSERT INTO sys_cdr_model (model_name, model_code, cdr_type, data_source, source_table, target_table, fhir_resource_type, description, status, version, sync_frequency) VALUES
('处方信息', 'prescription', 'PRESCRIPTION', 'HIS', 'his_prescription', 'cdr_prescription', 'MedicationRequest', '处方信息数据模型', 'draft', '1.0.0', 30);

-- =============================================
-- 5. 初始化字段映射数据
-- =============================================

-- 患者基本信息字段映射
INSERT INTO sys_cdr_field_mapping (model_id, source_field, source_type, target_field, target_type, fhir_path, is_primary_key, is_required, description, sort_order) VALUES
(1, 'patient_id', 'VARCHAR(50)', 'patient_id', 'VARCHAR(50)', 'Patient.identifier', 1, 1, '患者ID', 1),
(1, 'name', 'VARCHAR(100)', 'name', 'VARCHAR(100)', 'Patient.name', 0, 1, '姓名', 2),
(1, 'gender', 'CHAR(1)', 'gender', 'CHAR(1)', 'Patient.gender', 0, 1, '性别', 3),
(1, 'birth_date', 'DATE', 'birth_date', 'DATE', 'Patient.birthDate', 0, 0, '出生日期', 4),
(1, 'id_card', 'VARCHAR(18)', 'id_card', 'VARCHAR(18)', 'Patient.identifier', 0, 0, '身份证号', 5),
(1, 'phone', 'VARCHAR(20)', 'phone', 'VARCHAR(20)', 'Patient.telecom', 0, 0, '联系电话', 6),
(1, 'address', 'VARCHAR(500)', 'address', 'VARCHAR(500)', 'Patient.address', 0, 0, '地址', 7);

-- 检验结果字段映射
INSERT INTO sys_cdr_field_mapping (model_id, source_field, source_type, target_field, target_type, fhir_path, is_primary_key, is_required, description, sort_order) VALUES
(2, 'result_id', 'VARCHAR(50)', 'result_id', 'VARCHAR(50)', 'Observation.identifier', 1, 1, '结果ID', 1),
(2, 'patient_id', 'VARCHAR(50)', 'patient_id', 'VARCHAR(50)', 'Observation.subject', 0, 1, '患者ID', 2),
(2, 'test_date', 'DATETIME', 'test_date', 'DATETIME', 'Observation.effectiveDateTime', 0, 1, '检验日期', 3),
(2, 'test_item', 'VARCHAR(100)', 'test_item', 'VARCHAR(100)', 'Observation.code', 0, 1, '检验项目', 4),
(2, 'test_value', 'DECIMAL(10,2)', 'test_value', 'DECIMAL(10,2)', 'Observation.valueQuantity', 0, 1, '检验值', 5),
(2, 'unit', 'VARCHAR(20)', 'unit', 'VARCHAR(20)', 'Observation.valueQuantity.unit', 0, 0, '单位', 6),
(2, 'reference_range', 'VARCHAR(50)', 'reference_range', 'VARCHAR(50)', 'Observation.referenceRange', 0, 0, '参考范围', 7),
(2, 'result_flag', 'VARCHAR(10)', 'result_flag', 'VARCHAR(10)', 'Observation.interpretation', 0, 0, '结果标识', 8);

-- =============================================
-- 完成
-- =============================================
