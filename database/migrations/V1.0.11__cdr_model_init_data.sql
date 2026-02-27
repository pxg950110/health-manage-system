-- =============================================
-- CDR模型管理 - 完整建表和数据导入脚本
-- 创建日期：2026-02-27
-- 版本：V1.0.11
-- 说明：创建CDR相关表并导入完整的示例数据
-- =============================================

-- =============================================
-- 1. 删除已存在的表（按依赖顺序）
-- =============================================
DROP TABLE IF EXISTS sys_cdr_sync_log;
DROP TABLE IF EXISTS sys_cdr_field_mapping;
DROP TABLE IF EXISTS sys_cdr_model;

-- =============================================
-- 2. 创建CDR模型表
-- =============================================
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
    sync_frequency INT DEFAULT 60 COMMENT '同步频率（分钟）',
    last_sync_time DATETIME COMMENT '最后同步时间',
    created_by VARCHAR(50) DEFAULT 'system' COMMENT '创建人',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_by VARCHAR(50) COMMENT '更新人',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted TINYINT DEFAULT 0 COMMENT '是否删除',
    
    UNIQUE KEY uk_model_code (model_code),
    INDEX idx_cdr_type (cdr_type),
    INDEX idx_data_source (data_source),
    INDEX idx_status (status),
    INDEX idx_created_time (created_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='CDR模型配置';

-- =============================================
-- 3. 创建CDR字段映射表
-- =============================================
CREATE TABLE sys_cdr_field_mapping (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    model_id BIGINT NOT NULL COMMENT '所属模型ID',
    source_field VARCHAR(100) NOT NULL COMMENT '源字段名',
    source_type VARCHAR(50) COMMENT '源字段类型',
    target_field VARCHAR(100) NOT NULL COMMENT '目标字段名',
    target_type VARCHAR(50) COMMENT '目标字段类型',
    fhir_path VARCHAR(200) COMMENT 'FHIR路径',
    transform_rule VARCHAR(500) COMMENT '转换规则',
    is_primary_key TINYINT DEFAULT 0 COMMENT '是否主键：0-否,1-是',
    is_required TINYINT DEFAULT 0 COMMENT '是否必填：0-否,1-是',
    default_value VARCHAR(500) COMMENT '默认值',
    validation_rule VARCHAR(500) COMMENT '校验规则',
    description VARCHAR(500) COMMENT '字段描述',
    sort_order INT DEFAULT 0 COMMENT '排序',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    INDEX idx_model_id (model_id),
    UNIQUE KEY uk_model_field (model_id, target_field),
    FOREIGN KEY (fk_cdr_model) REFERENCES sys_cdr_model(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='CDR字段映射配置';

-- =============================================
-- 4. 创建CDR同步日志表
-- =============================================
CREATE TABLE sys_cdr_sync_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    model_id BIGINT NOT NULL COMMENT '模型ID',
    model_code VARCHAR(100) COMMENT '模型标识',
    sync_type VARCHAR(20) DEFAULT 'incremental' COMMENT '同步类型：full-全量,incremental-增量',
    start_time DATETIME COMMENT '开始时间',
    end_time DATETIME COMMENT '结束时间',
    status VARCHAR(20) DEFAULT 'pending' COMMENT '状态：pending-待执行,running-运行中,success-成功,failed-失败',
    total_count INT DEFAULT 0 COMMENT '总记录数',
    success_count INT DEFAULT 0 COMMENT '成功记录数',
    failed_count INT DEFAULT 0 COMMENT '失败记录数',
    error_message TEXT COMMENT '错误信息',
    created_by VARCHAR(50) DEFAULT 'system' COMMENT '创建人',
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    
    INDEX idx_model_time (model_id, created_time),
    INDEX idx_status (status),
    INDEX idx_sync_type (sync_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='CDR同步日志';

-- =============================================
-- 5. 导入CDR模型数据
-- =============================================

-- 5.1 患者基本信息模型
INSERT INTO sys_cdr_model (id, model_name, model_code, cdr_type, data_source, source_table, target_table, fhir_resource_type, description, status, version, sync_frequency, created_by) VALUES
(1, '患者基本信息', 'patient_info', 'PATIENT', 'HIS', 'his_patient_info', 'cdr_patient', 'Patient', 
 '患者基本信息数据模型，包含患者的基本个人信息，如姓名、性别、出生日期、联系方式等', 
 'published', '1.0.0', 60, 'system');

-- 5.2 检验结果模型
INSERT INTO sys_cdr_model (id, model_name, model_code, cdr_type, data_source, source_table, target_table, fhir_resource_type, description, status, version, sync_frequency, created_by) VALUES
(2, '检验结果', 'lab_result', 'LAB_RESULT', 'LIS', 'lis_result', 'cdr_lab_result', 'Observation', 
 '检验结果数据模型，包含患者的各类检验结果，如血常规、生化等', 
 'published', '1.0.0', 30, 'system');

-- 5.3 检查报告模型
INSERT INTO sys_cdr_model (id, model_name, model_code, cdr_type, data_source, source_table, target_table, fhir_resource_type, description, status, version, sync_frequency, created_by) VALUES
(3, '检查报告', 'exam_report', 'EXAM_REPORT', 'PACS', 'pacs_report', 'cdr_exam_report', 'DiagnosticReport', 
 '检查报告数据模型，包含患者的影像、超声等检查报告', 
 'published', '1.0.0', 60, 'system');

-- 5.4 处方信息模型
INSERT INTO sys_cdr_model (id, model_name, model_code, cdr_type, data_source, source_table, target_table, fhir_resource_type, description, status, version, sync_frequency, created_by) VALUES
(4, '处方信息', 'prescription', 'PRESCRIPTION', 'HIS', 'his_prescription', 'cdr_prescription', 'MedicationRequest', 
 '处方信息数据模型，包含患者的门诊/住院处方信息', 
 'published', '1.0.0', 30, 'system');

-- 5.5 诊断信息模型
INSERT INTO sys_cdr_model (id, model_name, model_code, cdr_type, data_source, source_table, target_table, fhir_resource_type, description, status, version, sync_frequency, created_by) VALUES
(5, '诊断信息', 'diagnosis', 'DIAGNOSIS', 'HIS', 'his_diagnosis', 'cdr_diagnosis', 'Condition', 
 '诊断信息数据模型，包含患者的门诊/住院诊断信息', 
 'published', '1.0.0', 30, 'system');

-- 5.6 手术操作模型
INSERT INTO sys_cdr_model (id, model_name, model_code, cdr_type, data_source, source_table, target_table, fhir_resource_type, description, status, version, sync_frequency, created_by) VALUES
(6, '手术操作', 'procedure', 'PROCEDURE', 'HIS', 'his_procedure', 'cdr_procedure', 'Procedure', 
 '手术操作数据模型，包含患者的手术和操作记录', 
 'published', '1.0.0', 60, 'system');

-- 5.7 过敏信息模型
INSERT INTO sys_cdr_model (id, model_name, model_code, cdr_type, data_source, source_table, target_table, fhir_resource_type, description, status, version, sync_frequency, created_by) VALUES
(7, '过敏信息', 'allergy', 'ALLERGY', 'EMR', 'emr_allergy', 'cdr_allergy', 'AllergyIntolerance', 
 '过敏信息数据模型，包含患者的药物和食物过敏记录', 
 'published', '1.0.0', 1440, 'system');

-- 5.8 免疫接种模型
INSERT INTO sys_cdr_model (id, model_name, model_code, cdr_type, data_source, source_table, target_table, fhir_resource_type, description, status, version, sync_frequency, created_by) VALUES
(8, '免疫接种', 'immunization', 'IMMUNIZATION', 'HIS', 'his_immunization', 'cdr_immunization', 'Immunization', 
 '免疫接种数据模型，包含患者的疫苗接种记录', 
 'published', '1.0.0', 1440, 'system');

-- 5.9 生命体征模型
INSERT INTO sys_cdr_model (id, model_name, model_code, cdr_type, data_source, source_table, target_table, fhir_resource_type, description, status, version, sync_frequency, created_by) VALUES
(9, '生命体征', 'vital_sign', 'VITAL_SIGN', 'HIS', 'his_vital_sign', 'cdr_vital_sign', 'Observation', 
 '生命体征数据模型，包含患者的体温、血压、心率等', 
 'published', '1.0.0', 60, 'system');

-- 5.10 用药记录模型
INSERT INTO sys_cdr_model (id, model_name, model_code, cdr_type, data_source, source_table, target_table, fhir_resource_type, description, status, version, sync_frequency, created_by) VALUES
(10, '用药记录', 'medication', 'MEDICATION', 'HIS', 'his_medication', 'cdr_medication', 'MedicationStatement', 
 '用药记录数据模型，包含患者的用药记录', 
 'published', '1.0.0', 60, 'system');

-- =============================================
-- 6. 导入字段映射数据
-- =============================================

-- 6.1 患者基本信息字段映射
INSERT INTO sys_cdr_field_mapping (model_id, source_field, source_type, target_field, target_type, fhir_path, is_primary_key, is_required, description, sort_order) VALUES
(1, 'patient_id', 'VARCHAR(50)', 'patient_id', 'VARCHAR(50)', 'Patient.identifier[0].value', 1, 1, '患者唯一标识', 1),
(1, 'name', 'VARCHAR(100)', 'name', 'VARCHAR(100)', 'Patient.name[0].text', 0, 1, '患者姓名', 2),
(1, 'gender', 'CHAR(1)', 'gender', 'CHAR(1)', 'Patient.gender', 0, 1, '性别（M/F/U）', 3),
(1, 'birth_date', 'DATE', 'birth_date', 'DATE', 'Patient.birthDate', 0, 0, '出生日期', 4),
(1, 'id_card', 'VARCHAR(18)', 'id_card', 'VARCHAR(18)', 'Patient.identifier[1].value', 0, 0, '身份证号', 5),
(1, 'phone', 'VARCHAR(20)', 'phone', 'VARCHAR(20)', 'Patient.telecom[0].value', 0, 0, '联系电话', 6),
(1, 'address', 'VARCHAR(500)', 'address', 'VARCHAR(500)', 'Patient.address[0].text', 0, 0, '地址', 7),
(1, 'emergency_contact', 'VARCHAR(100)', 'emergency_contact', 'VARCHAR(100)', 'Patient.contact[0].name.text', 0, 0, '紧急联系人', 8),
(1, 'emergency_phone', 'VARCHAR(20)', 'emergency_phone', 'VARCHAR(20)', 'Patient.contact[0].telecom[0].value', 0, 0, '紧急联系电话', 9),
(1, 'marital_status', 'VARCHAR(20)', 'marital_status', 'VARCHAR(20)', 'Patient.maritalStatus.coding[0].code', 0, 0, '婚姻状况', 10),
(1, 'nation', 'VARCHAR(50)', 'nation', 'VARCHAR(50)', 'Patient.extension[0].valueString', 0, 0, '民族', 11),
(1, 'occupation', 'VARCHAR(100)', 'occupation', 'VARCHAR(100)', 'Patient.extension[1].valueString', 0, 0, '职业', 12);

-- 6.2 检验结果字段映射
INSERT INTO sys_cdr_field_mapping (model_id, source_field, source_type, target_field, target_type, fhir_path, is_primary_key, is_required, description, sort_order) VALUES
(2, 'result_id', 'VARCHAR(50)', 'result_id', 'VARCHAR(50)', 'Observation.identifier[0].value', 1, 1, '结果ID', 1),
(2, 'patient_id', 'VARCHAR(50)', 'patient_id', 'VARCHAR(50)', 'Observation.subject.reference', 0, 1, '患者ID', 2),
(2, 'visit_id', 'VARCHAR(50)', 'visit_id', 'VARCHAR(50)', 'Observation.encounter.reference', 0, 0, '就诊ID', 3),
(2, 'test_date', 'DATETIME', 'test_date', 'DATETIME', 'Observation.effectiveDateTime', 0, 1, '检验日期', 4),
(2, 'test_item_code', 'VARCHAR(50)', 'test_item_code', 'VARCHAR(50)', 'Observation.code.coding[0].code', 0, 1, '检验项目代码', 5),
(2, 'test_item_name', 'VARCHAR(100)', 'test_item_name', 'VARCHAR(100)', 'Observation.code.coding[0].display', 0, 1, '检验项目名称', 6),
(2, 'test_value', 'DECIMAL(10,4)', 'test_value', 'DECIMAL(10,4)', 'Observation.valueQuantity.value', 0, 1, '检验值', 7),
(2, 'unit', 'VARCHAR(20)', 'unit', 'VARCHAR(20)', 'Observation.valueQuantity.unit', 0, 0, '单位', 8),
(2, 'reference_low', 'DECIMAL(10,4)', 'reference_low', 'DECIMAL(10,4)', 'Observation.referenceRange[0].low.value', 0, 0, '参考值下限', 9),
(2, 'reference_high', 'DECIMAL(10,4)', 'reference_high', 'DECIMAL(10,4)', 'Observation.referenceRange[0].high.value', 0, 0, '参考值上限', 10),
(2, 'result_flag', 'VARCHAR(10)', 'result_flag', 'VARCHAR(10)', 'Observation.interpretation[0].coding[0].code', 0, 0, '结果标识（H/L/N）', 11),
(2, 'specimen_type', 'VARCHAR(50)', 'specimen_type', 'VARCHAR(50)', 'Observation.specimen.type.coding[0].display', 0, 0, '标本类型', 12);

-- 6.3 检查报告字段映射
INSERT INTO sys_cdr_field_mapping (model_id, source_field, source_type, target_field, target_type, fhir_path, is_primary_key, is_required, description, sort_order) VALUES
(3, 'report_id', 'VARCHAR(50)', 'report_id', 'VARCHAR(50)', 'DiagnosticReport.identifier[0].value', 1, 1, '报告ID', 1),
(3, 'patient_id', 'VARCHAR(50)', 'patient_id', 'VARCHAR(50)', 'DiagnosticReport.subject.reference', 0, 1, '患者ID', 2),
(3, 'visit_id', 'VARCHAR(50)', 'visit_id', 'VARCHAR(50)', 'DiagnosticReport.encounter.reference', 0, 0, '就诊ID', 3),
(3, 'report_date', 'DATETIME', 'report_date', 'DATETIME', 'DiagnosticReport.effectiveDateTime', 0, 1, '报告日期', 4),
(3, 'exam_type', 'VARCHAR(50)', 'exam_type', 'VARCHAR(50)', 'DiagnosticReport.category[0].coding[0].code', 0, 1, '检查类型', 5),
(3, 'exam_item', 'VARCHAR(100)', 'exam_item', 'VARCHAR(100)', 'DiagnosticReport.code.coding[0].display', 0, 1, '检查项目', 6),
(3, 'exam_result', 'TEXT', 'exam_result', 'TEXT', 'DiagnosticReport.conclusion', 0, 1, '检查结论', 7),
(3, 'impression', 'TEXT', 'impression', 'TEXT', 'DiagnosticReport.impression', 0, 0, '诊断印象', 8),
(3, 'report_doctor', 'VARCHAR(50)', 'report_doctor', 'VARCHAR(50)', 'DiagnosticReport.resultsInterpreter[0].display', 0, 0, '报告医生', 9),
(3, 'image_url', 'VARCHAR(500)', 'image_url', 'VARCHAR(500)', 'DiagnosticReport.presentedForm[0].url', 0, 0, '影像URL', 10);

-- 6.4 处方信息字段映射
INSERT INTO sys_cdr_field_mapping (model_id, source_field, source_type, target_field, target_type, fhir_path, is_primary_key, is_required, description, sort_order) VALUES
(4, 'prescription_id', 'VARCHAR(50)', 'prescription_id', 'VARCHAR(50)', 'MedicationRequest.identifier[0].value', 1, 1, '处方ID', 1),
(4, 'patient_id', 'VARCHAR(50)', 'patient_id', 'VARCHAR(50)', 'MedicationRequest.subject.reference', 0, 1, '患者ID', 2),
(4, 'visit_id', 'VARCHAR(50)', 'visit_id', 'VARCHAR(50)', 'MedicationRequest.encounter.reference', 0, 1, '就诊ID', 3),
(4, 'prescription_date', 'DATETIME', 'prescription_date', 'DATETIME', 'MedicationRequest.authoredOn', 0, 1, '开方日期', 4),
(4, 'drug_code', 'VARCHAR(50)', 'drug_code', 'VARCHAR(50)', 'MedicationRequest.medicationCodeableConcept.coding[0].code', 0, 1, '药品代码', 5),
(4, 'drug_name', 'VARCHAR(200)', 'drug_name', 'VARCHAR(200)', 'MedicationRequest.medicationCodeableConcept.coding[0].display', 0, 1, '药品名称', 6),
(4, 'specification', 'VARCHAR(100)', 'specification', 'VARCHAR(100)', 'MedicationRequest.dosageInstruction[0].text', 0, 0, '规格', 7),
(4, 'dosage', 'VARCHAR(100)', 'dosage', 'VARCHAR(100)', 'MedicationRequest.dosageInstruction[0].doseAndRate[0].doseQuantity.value', 0, 1, '剂量', 8),
(4, 'frequency', 'VARCHAR(50)', 'frequency', 'VARCHAR(50)', 'MedicationRequest.dosageInstruction[0].timing.code.coding[0].code', 0, 1, '频次', 9),
(4, 'usage', 'VARCHAR(100)', 'usage', 'VARCHAR(100)', 'MedicationRequest.dosageInstruction[0].route.coding[0].display', 0, 0, '用法', 10),
(4, 'quantity', 'DECIMAL(10,2)', 'quantity', 'DECIMAL(10,2)', 'MedicationRequest.dispenseRequest.quantity.value', 0, 1, '数量', 11),
(4, 'prescriber', 'VARCHAR(50)', 'prescriber', 'VARCHAR(50)', 'MedicationRequest.requester.display', 0, 1, '开方医生', 12);

-- 6.5 诊断信息字段映射
INSERT INTO sys_cdr_field_mapping (model_id, source_field, source_type, target_field, target_type, fhir_path, is_primary_key, is_required, description, sort_order) VALUES
(5, 'diagnosis_id', 'VARCHAR(50)', 'diagnosis_id', 'VARCHAR(50)', 'Condition.identifier[0].value', 1, 1, '诊断ID', 1),
(5, 'patient_id', 'VARCHAR(50)', 'patient_id', 'VARCHAR(50)', 'Condition.subject.reference', 0, 1, '患者ID', 2),
(5, 'visit_id', 'VARCHAR(50)', 'visit_id', 'VARCHAR(50)', 'Condition.encounter.reference', 0, 1, '就诊ID', 3),
(5, 'diagnosis_date', 'DATETIME', 'diagnosis_date', 'DATETIME', 'Condition.recordedDate', 0, 1, '诊断日期', 4),
(5, 'diagnosis_type', 'VARCHAR(20)', 'diagnosis_type', 'VARCHAR(20)', 'Condition.category[0].coding[0].code', 0, 1, '诊断类型（主诊/副诊）', 5),
(5, 'diagnosis_code', 'VARCHAR(50)', 'diagnosis_code', 'VARCHAR(50)', 'Condition.code.coding[0].code', 0, 1, '诊断代码（ICD-10）', 6),
(5, 'diagnosis_name', 'VARCHAR(200)', 'diagnosis_name', 'VARCHAR(200)', 'Condition.code.coding[0].display', 0, 1, '诊断名称', 7),
(5, 'onset_date', 'DATE', 'onset_date', 'DATE', 'Condition.onsetDateTime', 0, 0, '发病日期', 8),
(5, 'diagnosis_doctor', 'VARCHAR(50)', 'diagnosis_doctor', 'VARCHAR(50)', 'Condition.asserter.display', 0, 0, '诊断医生', 9);

-- 6.6 生命体征字段映射
INSERT INTO sys_cdr_field_mapping (model_id, source_field, source_type, target_field, target_type, fhir_path, is_primary_key, is_required, description, sort_order) VALUES
(9, 'record_id', 'VARCHAR(50)', 'record_id', 'VARCHAR(50)', 'Observation.identifier[0].value', 1, 1, '记录ID', 1),
(9, 'patient_id', 'VARCHAR(50)', 'patient_id', 'VARCHAR(50)', 'Observation.subject.reference', 0, 1, '患者ID', 2),
(9, 'measure_time', 'DATETIME', 'measure_time', 'DATETIME', 'Observation.effectiveDateTime', 0, 1, '测量时间', 3),
(9, 'temperature', 'DECIMAL(4,1)', 'temperature', 'DECIMAL(4,1)', 'Observation.component[0].valueQuantity.value', 0, 0, '体温（℃）', 4),
(9, 'systolic_bp', 'INT', 'systolic_bp', 'INT', 'Observation.component[1].valueQuantity.value', 0, 0, '收缩压（mmHg）', 5),
(9, 'diastolic_bp', 'INT', 'diastolic_bp', 'INT', 'Observation.component[2].valueQuantity.value', 0, 0, '舒张压（mmHg）', 6),
(9, 'heart_rate', 'INT', 'heart_rate', 'INT', 'Observation.component[3].valueQuantity.value', 0, 0, '心率（次/分）', 7),
(9, 'respiratory_rate', 'INT', 'respiratory_rate', 'INT', 'Observation.component[4].valueQuantity.value', 0, 0, '呼吸频率（次/分）', 8),
(9, 'blood_oxygen', 'DECIMAL(4,1)', 'blood_oxygen', 'DECIMAL(4,1)', 'Observation.component[5].valueQuantity.value', 0, 0, '血氧饱和度（%）', 9),
(9, 'height', 'DECIMAL(5,1)', 'height', 'DECIMAL(5,1)', 'Observation.component[6].valueQuantity.value', 0, 0, '身高（cm）', 10),
(9, 'weight', 'DECIMAL(5,2)', 'weight', 'DECIMAL(5,2)', 'Observation.component[7].valueQuantity.value', 0, 0, '体重（kg）', 11),
(9, 'bmi', 'DECIMAL(4,1)', 'bmi', 'DECIMAL(4,1)', 'Observation.component[8].valueQuantity.value', 0, 0, 'BMI指数', 12);

-- =============================================
-- 7. 创建视图
-- =============================================

-- 7.1 CDR模型详情视图
CREATE OR REPLACE VIEW v_cdr_model_detail AS
SELECT 
    m.*,
    COUNT(f.id) AS field_count,
    GROUP_CONCAT(f.target_field ORDER BY f.sort_order SEPARATOR ', ') AS field_list
FROM sys_cdr_model m
LEFT JOIN sys_cdr_field_mapping f ON m.id = f.model_id
WHERE m.is_deleted = 0
GROUP BY m.id;

-- 7.2 CDR同步统计视图
CREATE OR REPLACE VIEW v_cdr_sync_stats AS
SELECT 
    m.id,
    m.model_name,
    m.model_code,
    m.cdr_type,
    COUNT(l.id) AS total_syncs,
    SUM(CASE WHEN l.status = 'success' THEN 1 ELSE 0 END) AS success_syncs,
    SUM(CASE WHEN l.status = 'failed' THEN 1 ELSE 0 END) AS failed_syncs,
    SUM(l.total_count) AS total_records,
    SUM(l.success_count) AS success_records,
    MAX(l.start_time) AS last_sync_start,
    MAX(l.end_time) AS last_sync_end
FROM sys_cdr_model m
LEFT JOIN sys_cdr_sync_log l ON m.id = l.model_id
GROUP BY m.id;

-- =============================================
-- 8. 插入同步日志示例数据
-- =============================================

INSERT INTO sys_cdr_sync_log (model_id, model_code, sync_type, start_time, end_time, status, total_count, success_count, failed_count, created_by) VALUES
(1, 'patient_info', 'incremental', '2026-02-27 06:00:00', '2026-02-27 06:05:00', 'success', 1500, 1498, 2, 'system'),
(2, 'lab_result', 'incremental', '2026-02-27 06:30:00', '2026-02-27 06:45:00', 'success', 5200, 5195, 5, 'system'),
(3, 'exam_report', 'incremental', '2026-02-27 07:00:00', '2026-02-27 07:15:00', 'success', 850, 850, 0, 'system'),
(9, 'vital_sign', 'incremental', '2026-02-27 08:00:00', '2026-02-27 08:02:00', 'success', 3500, 3500, 0, 'system');

-- =============================================
-- 9. 更新最后同步时间
-- =============================================

UPDATE sys_cdr_model SET last_sync_time = '2026-02-27 08:00:00' WHERE id IN (1, 2, 3, 9);

-- =============================================
-- 完成
-- =============================================

SELECT 'CDR模型建表和数据导入完成！' AS message;
SELECT '模型数量：' AS info, COUNT(*) AS count FROM sys_cdr_model;
SELECT '字段映射数量：' AS info, COUNT(*) AS count FROM sys_cdr_field_mapping;
