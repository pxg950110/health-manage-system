-- ============================================================================
-- CDR 表批量导入元数据管理系统 SQL 脚本
-- 说明: 将CDR相关表结构直接插入到元数据管理表中
-- 文件: tests/test-data/sql/import-cdr-tables-to-metadata.sql
-- ============================================================================

\echo '================================================'
\echo 'CDR 表批量导入到元数据管理系统'
\echo '================================================'

-- ============================================================================
-- Step 1: 导入 CDR 基础表
-- ============================================================================

-- 1.1 cdr_patient_master (患者主索引)
INSERT INTO sys_metadata_table (table_name, table_code, table_comment, module_code, db_table_name, status, version, is_logical, extends_config, display_config, permission_config, created_by, created_at, updated_at, is_deleted)
VALUES (
    '患者主索引',
    'cdrPatientMaster',
    'CDR患者主索引表',
    'cdr',
    'cdr_patient_master',
    'published',
    '1.0.0',
    false,
    '{"extends": "BaseEntity"}',
    '{"displayName": "患者主索引", "displayFields": ["empi", "name", "gender", "birthDate"], "pageSize": 20}',
    '{"viewable": true, "editable": true, "deletable": false}',
    'system',
    NOW(),
    NOW(),
    false
) ON CONFLICT (table_code) DO NOTHING;

-- 获取插入的表ID
DO $$
DECLARE
    v_table_id BIGINT;
BEGIN
    SELECT id INTO v_table_id FROM sys_metadata_table WHERE table_code = 'cdrPatientMaster';

    -- 插入字段
    INSERT INTO sys_metadata_field (table_id, field_name, field_code, field_type, db_type, db_length, is_nullable, is_primary_key, is_unique, default_value, validation_rule, display_config, sort_order, is_system, created_at, updated_at)
    VALUES
        (v_table_id, 'ID', 'id', 'Long', 'BIGINT', NULL, false, true, true, NULL, '{}', '{"showInList": true, "showInForm": false, "showInDetail": true}', 1, true, NOW(), NOW()),
        (v_table_id, 'EMPI', 'empi', 'String', 'VARCHAR', 50, false, false, true, NULL, '{"required": true, "pattern": "^EMP[0-9]+$"}', '{"showInList": true, "showInForm": true, "showInDetail": true, "width": 120}', 2, false, NOW(), NOW()),
        (v_table_id, '姓名', 'name', 'String', 'VARCHAR', 100, false, false, false, NULL, '{"required": true, "maxLength": 100}', '{"showInList": true, "showInForm": true, "showInDetail": true, "width": 100}', 3, false, NOW(), NOW()),
        (v_table_id, '性别', 'gender', 'String', 'VARCHAR', 10, true, false, false, NULL, '{"enum": ["男", "女", "未知"]}', '{"showInList": true, "showInForm": true, "showInDetail": true, "width": 60}', 4, false, NOW(), NOW()),
        (v_table_id, '出生日期', 'birthDate', 'Date', 'DATE', NULL, true, false, false, NULL, '{}', '{"showInList": false, "showInForm": true, "showInDetail": true}', 5, false, NOW(), NOW()),
        (v_table_id, '身份证号', 'idCard', 'String', 'VARCHAR', 18, true, false, true, NULL, '{"pattern": "^[1-9][0-9]{16}[0-9Xx]$"}', '{"showInList": false, "showInForm": true, "showInDetail": true}', 6, false, NOW(), NOW()),
        (v_table_id, '电话', 'phone', 'String', 'VARCHAR', 20, true, false, false, NULL, '{"pattern": "^1[3-9][0-9]{9}$"}', '{"showInList": true, "showInForm": true, "showInDetail": true}', 7, false, NOW(), NOW()),
        (v_table_id, '地址', 'address', 'String', 'TEXT', NULL, true, false, false, NULL, '{}', '{"showInList": false, "showInForm": true, "showInDetail": true}', 8, false, NOW(), NOW()),
        (v_table_id, '来源系统', 'sourceSystem', 'String', 'VARCHAR', 50, true, false, false, NULL, '{}', '{"showInList": false, "showInForm": false, "showInDetail": true}', 9, false, NOW(), NOW()),
        (v_table_id, '创建时间', 'createdAt', 'DateTime', 'TIMESTAMP', NULL, false, false, false, 'CURRENT_TIMESTAMP', '{}', '{"showInList": true, "showInForm": false, "showInDetail": true}', 10, true, NOW(), NOW())
    ON CONFLICT DO NOTHING;
END $$;

-- 1.2 cdr_outpatient_visit (门诊就诊记录)
INSERT INTO sys_metadata_table (table_name, table_code, table_comment, module_code, db_table_name, status, version, is_logical, extends_config, display_config, permission_config, created_by, created_at, updated_at, is_deleted)
VALUES (
    '门诊就诊记录',
    'cdrOutpatientVisit',
    'CDR门诊就诊记录表',
    'cdr',
    'cdr_outpatient_visit',
    'published',
    '1.0.0',
    false,
    '{}',
    '{"displayName": "门诊就诊", "displayFields": ["empi", "visitDate", "deptName", "doctorName"], "pageSize": 20}',
    '{"viewable": true, "editable": true, "deletable": false}',
    'system',
    NOW(),
    NOW(),
    false
) ON CONFLICT (table_code) DO NOTHING;

DO $$
DECLARE
    v_table_id BIGINT;
BEGIN
    SELECT id INTO v_table_id FROM sys_metadata_table WHERE table_code = 'cdrOutpatientVisit';

    INSERT INTO sys_metadata_field (table_id, field_name, field_code, field_type, db_type, db_length, is_nullable, is_primary_key, is_unique, default_value, validation_rule, display_config, sort_order, is_system, created_at, updated_at)
    VALUES
        (v_table_id, 'ID', 'id', 'Long', 'BIGINT', NULL, false, true, true, NULL, '{}', '{"showInList": false}', 1, true, NOW(), NOW()),
        (v_table_id, 'EMPI', 'empi', 'String', 'VARCHAR', 50, false, false, false, NULL, '{}', '{"showInList": true, "width": 100}', 2, false, NOW(), NOW()),
        (v_table_id, '就诊ID', 'visitId', 'String', 'VARCHAR', 50, false, false, true, NULL, '{}', '{"showInList": true, "width": 120}', 3, false, NOW(), NOW()),
        (v_table_id, '就诊日期', 'visitDate', 'DateTime', 'TIMESTAMP', NULL, true, false, false, NULL, '{}', '{"showInList": true, "width": 150}', 4, false, NOW(), NOW()),
        (v_table_id, '科室代码', 'deptCode', 'String', 'VARCHAR', 20, true, false, false, NULL, '{}', '{"showInList": false}', 5, false, NOW(), NOW()),
        (v_table_id, '科室名称', 'deptName', 'String', 'VARCHAR', 100, true, false, false, NULL, '{}', '{"showInList": true, "width": 120}', 6, false, NOW(), NOW()),
        (v_table_id, '医生姓名', 'doctorName', 'String', 'VARCHAR', 50, true, false, false, NULL, '{}', '{"showInList": true, "width": 100}', 7, false, NOW(), NOW()),
        (v_table_id, '主诉', 'chiefComplaint', 'String', 'TEXT', NULL, true, false, false, NULL, '{}', '{"showInList": false}', 8, false, NOW(), NOW()),
        (v_table_id, '诊断', 'diagnosis', 'String', 'TEXT', NULL, true, false, false, NULL, '{}', '{"showInList": false}', 9, false, NOW(), NOW()),
        (v_table_id, '治疗方案', 'treatmentPlan', 'String', 'TEXT', NULL, true, false, false, NULL, '{}', '{"showInList": false}', 10, false, NOW(), NOW()),
        (v_table_id, '总费用', 'totalCost', 'Decimal', 'DECIMAL', NULL, true, false, false, NULL, '{}', '{"showInList": true, "width": 100}', 11, false, NOW(), NOW()),
        (v_table_id, '创建时间', 'createdAt', 'DateTime', 'TIMESTAMP', NULL, false, false, false, 'CURRENT_TIMESTAMP', '{}', '{"showInList": false}', 12, true, NOW(), NOW())
    ON CONFLICT DO NOTHING;
END $$;

-- 1.3 cdr_inpatient_visit (住院就诊记录)
INSERT INTO sys_metadata_table (table_name, table_code, table_comment, module_code, db_table_name, status, version, is_logical, extends_config, display_config, permission_config, created_by, created_at, updated_at, is_deleted)
VALUES (
    '住院就诊记录',
    'cdrInpatientVisit',
    'CDR住院就诊记录表',
    'cdr',
    'cdr_inpatient_visit',
    'published',
    '1.0.0',
    false,
    '{}',
    '{"displayName": "住院就诊", "displayFields": ["empi", "admissionDate", "deptName", "wardName"], "pageSize": 20}',
    '{"viewable": true, "editable": true, "deletable": false}',
    'system',
    NOW(),
    NOW(),
    false
) ON CONFLICT (table_code) DO NOTHING;

DO $$
DECLARE
    v_table_id BIGINT;
BEGIN
    SELECT id INTO v_table_id FROM sys_metadata_table WHERE table_code = 'cdrInpatientVisit';

    INSERT INTO sys_metadata_field (table_id, field_name, field_code, field_type, db_type, db_length, is_nullable, is_primary_key, is_unique, default_value, validation_rule, display_config, sort_order, is_system, created_at, updated_at)
    VALUES
        (v_table_id, 'ID', 'id', 'Long', 'BIGINT', NULL, false, true, true, NULL, '{}', '{"showInList": false}', 1, true, NOW(), NOW()),
        (v_table_id, 'EMPI', 'empi', 'String', 'VARCHAR', 50, false, false, false, NULL, '{}', '{"showInList": true, "width": 100}', 2, false, NOW(), NOW()),
        (v_table_id, '就诊ID', 'visitId', 'String', 'VARCHAR', 50, false, false, true, NULL, '{}', '{"showInList": true, "width": 120}', 3, false, NOW(), NOW()),
        (v_table_id, '入院日期', 'admissionDate', 'DateTime', 'TIMESTAMP', NULL, true, false, false, NULL, '{}', '{"showInList": true, "width": 150}', 4, false, NOW(), NOW()),
        (v_table_id, '出院日期', 'dischargeDate', 'DateTime', 'TIMESTAMP', NULL, true, false, false, NULL, '{}', '{"showInList": true, "width": 150}', 5, false, NOW(), NOW()),
        (v_table_id, '科室代码', 'deptCode', 'String', 'VARCHAR', 20, true, false, false, NULL, '{}', '{"showInList": false}', 6, false, NOW(), NOW()),
        (v_table_id, '科室名称', 'deptName', 'String', 'VARCHAR', 100, true, false, false, NULL, '{}', '{"showInList": true, "width": 120}', 7, false, NOW(), NOW()),
        (v_table_id, '病区', 'wardName', 'String', 'VARCHAR', 50, true, false, false, NULL, '{}', '{"showInList": true, "width": 100}', 8, false, NOW(), NOW()),
        (v_table_id, '床位号', 'bedNo', 'String', 'VARCHAR', 20, true, false, false, NULL, '{}', '{"showInList": true, "width": 80}', 9, false, NOW(), NOW()),
        (v_table_id, '入院诊断', 'admissionDiagnosis', 'String', 'TEXT', NULL, true, false, false, NULL, '{}', '{"showInList": false}', 10, false, NOW(), NOW()),
        (v_table_id, '出院诊断', 'dischargeDiagnosis', 'String', 'TEXT', NULL, true, false, false, NULL, '{}', '{"showInList": false}', 11, false, NOW(), NOW()),
        (v_table_id, '出院方式', 'dischargeType', 'String', 'VARCHAR', 20, true, false, false, NULL, '{}', '{"showInList": true, "width": 80}', 12, false, NOW(), NOW()),
        (v_table_id, '总费用', 'totalCost', 'Decimal', 'DECIMAL', NULL, true, false, false, NULL, '{}', '{"showInList": true, "width": 100}', 13, false, NOW(), NOW()),
        (v_table_id, '主治医生', 'attendingDoctor', 'String', 'VARCHAR', 50, true, false, false, NULL, '{}', '{"showInList": true, "width": 100}', 14, false, NOW(), NOW()),
        (v_table_id, '创建时间', 'createdAt', 'DateTime', 'TIMESTAMP', NULL, false, false, false, 'CURRENT_TIMESTAMP', '{}', '{"showInList": false}', 15, true, NOW(), NOW())
    ON CONFLICT DO NOTHING;
END $$;

-- 1.4 cdr_diagnosis (诊断记录)
INSERT INTO sys_metadata_table (table_name, table_code, table_comment, module_code, db_table_name, status, version, is_logical, extends_config, display_config, permission_config, created_by, created_at, updated_at, is_deleted)
VALUES (
    '诊断记录',
    'cdrDiagnosis',
    'CDR诊断记录表',
    'cdr',
    'cdr_diagnosis',
    'published',
    '1.0.0',
    false,
    '{}',
    '{"displayName": "诊断记录", "displayFields": ["empi", "diagnosisCode", "diagnosisName", "diagnosisDate"], "pageSize": 20}',
    '{"viewable": true, "editable": true, "deletable": false}',
    'system',
    NOW(),
    NOW(),
    false
) ON CONFLICT (table_code) DO NOTHING;

DO $$
DECLARE
    v_table_id BIGINT;
BEGIN
    SELECT id INTO v_table_id FROM sys_metadata_table WHERE table_code = 'cdrDiagnosis';

    INSERT INTO sys_metadata_field (table_id, field_name, field_code, field_type, db_type, db_length, is_nullable, is_primary_key, is_unique, default_value, validation_rule, display_config, sort_order, is_system, created_at, updated_at)
    VALUES
        (v_table_id, 'ID', 'id', 'Long', 'BIGINT', NULL, false, true, true, NULL, '{}', '{"showInList": false}', 1, true, NOW(), NOW()),
        (v_table_id, 'EMPI', 'empi', 'String', 'VARCHAR', 50, false, false, false, NULL, '{}', '{"showInList": true, "width": 100}', 2, false, NOW(), NOW()),
        (v_table_id, '就诊ID', 'visitId', 'String', 'VARCHAR', 50, true, false, false, NULL, '{}', '{"showInList": true, "width": 120}', 3, false, NOW(), NOW()),
        (v_table_id, '就诊类型', 'visitType', 'String', 'VARCHAR', 20, true, false, false, NULL, '{"enum": ["outpatient", "inpatient"]}', '{"showInList": true, "width": 80}', 4, false, NOW(), NOW()),
        (v_table_id, '就诊日期', 'visitDate', 'Date', 'DATE', NULL, true, false, false, NULL, '{}', '{"showInList": true, "width": 120}', 5, false, NOW(), NOW()),
        (v_table_id, '科室代码', 'deptCode', 'String', 'VARCHAR', 20, true, false, false, NULL, '{}', '{"showInList": false}', 6, false, NOW(), NOW()),
        (v_table_id, '科室名称', 'deptName', 'String', 'VARCHAR', 100, true, false, false, NULL, '{}', '{"showInList": true, "width": 120}', 7, false, NOW(), NOW()),
        (v_table_id, '医生ID', 'doctorId', 'String', 'VARCHAR', 50, true, false, false, NULL, '{}', '{"showInList": false}', 8, false, NOW(), NOW()),
        (v_table_id, '医生姓名', 'doctorName', 'String', 'VARCHAR', 50, true, false, false, NULL, '{}', '{"showInList": true, "width": 100}', 9, false, NOW(), NOW()),
        (v_table_id, '诊断类型', 'diagnosisType', 'String', 'VARCHAR', 20, true, false, false, NULL, '{"enum": ["primary", "secondary", "admission", "discharge"]}', '{"showInList": true, "width": 80}', 10, false, NOW(), NOW()),
        (v_table_id, '诊断代码', 'diagnosisCode', 'String', 'VARCHAR', 20, true, false, false, NULL, '{"pattern": "^[A-Z][0-9]{1,2}(\\.[0-9X])?$"}', '{"showInList": true, "width": 100}', 11, false, NOW(), NOW()),
        (v_table_id, '诊断名称', 'diagnosisName', 'String', 'VARCHAR', 200, true, false, false, NULL, '{}', '{"showInList": true, "width": 200}', 12, false, NOW(), NOW()),
        (v_table_id, '诊断日期', 'diagnosisDate', 'Date', 'DATE', NULL, true, false, false, NULL, '{}', '{"showInList": true, "width": 120}', 13, false, NOW(), NOW()),
        (v_table_id, '创建时间', 'createdAt', 'DateTime', 'TIMESTAMP', NULL, false, false, false, 'CURRENT_TIMESTAMP', '{}', '{"showInList": false}', 14, true, NOW(), NOW())
    ON CONFLICT DO NOTHING;
END $$;

-- ============================================================================
-- Step 2: 导入 CDR 检验相关表
-- ============================================================================

-- 2.1 cdr_lab_report (检验报告)
INSERT INTO sys_metadata_table (table_name, table_code, table_comment, module_code, db_table_name, status, version, is_logical, extends_config, display_config, permission_config, created_by, created_at, updated_at, is_deleted)
VALUES (
    '检验报告',
    'cdrLabReport',
    'CDR检验报告表',
    'cdr',
    'cdr_lab_report',
    'published',
    '1.0.0',
    false,
    '{}',
    '{"displayName": "检验报告", "displayFields": ["empi", "reportId", "reportDate", "examType"], "pageSize": 20}',
    '{"viewable": true, "editable": true, "deletable": false}',
    'system',
    NOW(),
    NOW(),
    false
) ON CONFLICT (table_code) DO NOTHING;

-- 2.2 cdr_lab_result (检验结果)
INSERT INTO sys_metadata_table (table_name, table_code, table_comment, module_code, db_table_name, status, version, is_logical, extends_config, display_config, permission_config, created_by, created_at, updated_at, is_deleted)
VALUES (
    '检验结果',
    'cdrLabResult',
    'CDR检验结果表',
    'cdr',
    'cdr_lab_result',
    'published',
    '1.0.0',
    false,
    '{}',
    '{"displayName": "检验结果", "displayFields": ["reportId", "itemCode", "itemName", "resultValue"], "pageSize": 20}',
    '{"viewable": true, "editable": true, "deletable": false}',
    'system',
    NOW(),
    NOW(),
    false
) ON CONFLICT (table_code) DO NOTHING;

-- ============================================================================
-- Step 3: 导入 CDR 检查相关表
-- ============================================================================

-- 3.1 cdr_exam_report (检查报告)
INSERT INTO sys_metadata_table (table_name, table_code, table_comment, module_code, db_table_name, status, version, is_logical, extends_config, display_config, permission_config, created_by, created_at, updated_at, is_deleted)
VALUES (
    '检查报告',
    'cdrExamReport',
    'CDR检查报告表',
    'cdr',
    'cdr_exam_report',
    'published',
    '1.0.0',
    false,
    '{}',
    '{"displayName": "检查报告", "displayFields": ["empi", "reportId", "reportDate", "examType"], "pageSize": 20}',
    '{"viewable": true, "editable": true, "deletable": false}',
    'system',
    NOW(),
    NOW(),
    false
) ON CONFLICT (table_code) DO NOTHING;

-- ============================================================================
-- Step 4: 导入 CDR 处方相关表
-- ============================================================================

-- 4.1 cdr_prescription (处方记录)
INSERT INTO sys_metadata_table (table_name, table_code, table_comment, module_code, db_table_name, status, version, is_logical, extends_config, display_config, permission_config, created_by, created_at, updated_at, is_deleted)
VALUES (
    '处方记录',
    'cdrPrescription',
    'CDR处方记录表',
    'cdr',
    'cdr_prescription',
    'published',
    '1.0.0',
    false,
    '{}',
    '{"displayName": "处方记录", "displayFields": ["empi", "prescriptionId", "prescriptionDate", "doctorName"], "pageSize": 20}',
    '{"viewable": true, "editable": true, "deletable": false}',
    'system',
    NOW(),
    NOW(),
    false
) ON CONFLICT (table_code) DO NOTHING;

-- 4.2 cdr_prescription_item (处方明细)
INSERT INTO sys_metadata_table (table_name, table_code, table_comment, module_code, db_table_name, status, version, is_logical, extends_config, display_config, permission_config, created_by, created_at, updated_at, is_deleted)
VALUES (
    '处方明细',
    'cdrPrescriptionItem',
    'CDR处方明细表',
    'cdr',
    'cdr_prescription_item',
    'published',
    '1.0.0',
    false,
    '{}',
    '{"displayName": "处方明细", "displayFields": ["prescriptionId", "drugName", "quantity", "amount"], "pageSize": 20}',
    '{"viewable": true, "editable": true, "deletable": false}',
    'system',
    NOW(),
    NOW(),
    false
) ON CONFLICT (table_code) DO NOTHING;

-- ============================================================================
-- Step 5: 导入表关系配置
-- ============================================================================

\echo '导入表关系配置...';

-- 5.1 患者主索引 -> 门诊就诊 (一对多)
INSERT INTO sys_metadata_relation (relation_name, relation_code, relation_type, source_table_id, source_field_id, target_table_id, target_field_id, cascade_type, fetch_type, is_bidirectional, description, is_active, created_at, updated_at)
SELECT
    '患者门诊就诊',
    'patient_master_outpatient_visits',
    'one_to_many',
    (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrPatientMaster'),
    (SELECT id FROM sys_metadata_field WHERE field_code = 'empi' AND table_id = (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrPatientMaster')),
    (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrOutpatientVisit'),
    (SELECT id FROM sys_metadata_field WHERE field_code = 'empi' AND table_id = (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrOutpatientVisit')),
    'none',
    'lazy',
    false,
    '一个患者可以有多个门诊就诊记录',
    true,
    NOW(),
    NOW()
ON CONFLICT (relation_code) DO NOTHING;

-- 5.2 患者主索引 -> 住院就诊 (一对多)
INSERT INTO sys_metadata_relation (relation_name, relation_code, relation_type, source_table_id, source_field_id, target_table_id, target_field_id, cascade_type, fetch_type, is_bidirectional, description, is_active, created_at, updated_at)
SELECT
    '患者住院就诊',
    'patient_master_inpatient_visits',
    'one_to_many',
    (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrPatientMaster'),
    (SELECT id FROM sys_metadata_field WHERE field_code = 'empi' AND table_id = (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrPatientMaster')),
    (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrInpatientVisit'),
    (SELECT id FROM sys_metadata_field WHERE field_code = 'empi' AND table_id = (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrInpatientVisit')),
    'none',
    'lazy',
    false,
    '一个患者可以有多个住院就诊记录',
    true,
    NOW(),
    NOW()
ON CONFLICT (relation_code) DO NOTHING;

-- 5.3 患者主索引 -> 诊断记录 (一对多)
INSERT INTO sys_metadata_relation (relation_name, relation_code, relation_type, source_table_id, source_field_id, target_table_id, target_field_id, cascade_type, fetch_type, is_bidirectional, description, is_active, created_at, updated_at)
SELECT
    '患者诊断记录',
    'patient_master_diagnoses',
    'one_to_many',
    (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrPatientMaster'),
    (SELECT id FROM sys_metadata_field WHERE field_code = 'empi' AND table_id = (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrPatientMaster')),
    (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrDiagnosis'),
    (SELECT id FROM sys_metadata_field WHERE field_code = 'empi' AND table_id = (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrDiagnosis')),
    'none',
    'lazy',
    false,
    '一个患者可以有多个诊断记录',
    true,
    NOW(),
    NOW()
ON CONFLICT (relation_code) DO NOTHING;

-- 5.4 检验报告 -> 检验结果 (一对多)
INSERT INTO sys_metadata_relation (relation_name, relation_code, relation_type, source_table_id, source_field_id, target_table_id, target_field_id, cascade_type, fetch_type, is_bidirectional, description, is_active, created_at, updated_at)
SELECT
    '检验报告结果',
    'lab_report_results',
    'one_to_many',
    (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrLabReport'),
    (SELECT id FROM sys_metadata_field WHERE field_code = 'id' AND table_id = (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrLabReport')),
    (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrLabResult'),
    (SELECT id FROM sys_metadata_field WHERE field_code = 'reportId' AND table_id = (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrLabResult')),
    'remove',
    'lazy',
    false,
    '一个检验报告包含多个检验结果',
    true,
    NOW(),
    NOW()
ON CONFLICT (relation_code) DO NOTHING;

-- 5.5 处方 -> 处方明细 (一对多)
INSERT INTO sys_metadata_relation (relation_name, relation_code, relation_type, source_table_id, source_field_id, target_table_id, target_field_id, cascade_type, fetch_type, is_bidirectional, description, is_active, created_at, updated_at)
SELECT
    '处方明细',
    'prescription_items',
    'one_to_many',
    (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrPrescription'),
    (SELECT id FROM sys_metadata_field WHERE field_code = 'id' AND table_id = (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrPrescription')),
    (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrPrescriptionItem'),
    (SELECT id FROM sys_metadata_field WHERE field_code = 'prescriptionId' AND table_id = (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrPrescriptionItem')),
    'remove',
    'lazy',
    false,
    '一个处方包含多个药品明细',
    true,
    NOW(),
    NOW()
ON CONFLICT (relation_code) DO NOTHING;

-- 5.6 患者主索引 -> 检验报告 (一对多)
INSERT INTO sys_metadata_relation (relation_name, relation_code, relation_type, source_table_id, source_field_id, target_table_id, target_field_id, cascade_type, fetch_type, is_bidirectional, description, is_active, created_at, updated_at)
SELECT
    '患者检验报告',
    'patient_master_lab_reports',
    'one_to_many',
    (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrPatientMaster'),
    (SELECT id FROM sys_metadata_field WHERE field_code = 'empi' AND table_id = (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrPatientMaster')),
    (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrLabReport'),
    (SELECT id FROM sys_metadata_field WHERE field_code = 'empi' AND table_id = (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrLabReport')),
    'none',
    'lazy',
    false,
    '一个患者可以有多个检验报告',
    true,
    NOW(),
    NOW()
ON CONFLICT (relation_code) DO NOTHING;

-- 5.7 患者主索引 -> 检查报告 (一对多)
INSERT INTO sys_metadata_relation (relation_name, relation_code, relation_type, source_table_id, source_field_id, target_table_id, target_field_id, cascade_type, fetch_type, is_bidirectional, description, is_active, created_at, updated_at)
SELECT
    '患者检查报告',
    'patient_master_exam_reports',
    'one_to_many',
    (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrPatientMaster'),
    (SELECT id FROM sys_metadata_field WHERE field_code = 'empi' AND table_id = (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrPatientMaster')),
    (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrExamReport'),
    (SELECT id FROM sys_metadata_field WHERE field_code = 'empi' AND table_id = (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrExamReport')),
    'none',
    'lazy',
    false,
    '一个患者可以有多个检查报告',
    true,
    NOW(),
    NOW()
ON CONFLICT (relation_code) DO NOTHING;

-- 5.8 患者主索引 -> 处方记录 (一对多)
INSERT INTO sys_metadata_relation (relation_name, relation_code, relation_type, source_table_id, source_field_id, target_table_id, target_field_id, cascade_type, fetch_type, is_bidirectional, description, is_active, created_at, updated_at)
SELECT
    '患者处方记录',
    'patient_master_prescriptions',
    'one_to_many',
    (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrPatientMaster'),
    (SELECT id FROM sys_metadata_field WHERE field_code = 'empi' AND table_id = (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrPatientMaster')),
    (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrPrescription'),
    (SELECT id FROM sys_metadata_field WHERE field_code = 'empi' AND table_id = (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrPrescription')),
    'none',
    'lazy',
    false,
    '一个患者可以有多张处方',
    true,
    NOW(),
    NOW()
ON CONFLICT (relation_code) DO NOTHING;

-- ============================================================================
-- Step 6: 导入 CDR 新增表（医保、护理、麻醉、植入物、并发症、EMPI关联）
-- ============================================================================

\echo '导入 CDR 新增表...';

-- 6.1 cdr_medical_insurance (医保信息)
INSERT INTO sys_metadata_table (table_name, table_code, table_comment, module_code, db_table_name, status, version, is_logical, extends_config, display_config, permission_config, created_by, created_at, updated_at, is_deleted)
VALUES (
    '医保信息',
    'cdrMedicalInsurance',
    'CDR医保信息表',
    'cdr',
    'cdr_medical_insurance',
    'published',
    '1.0.0',
    false,
    '{}',
    '{"displayName": "医保信息", "displayFields": ["empi", "insuranceType", "insurancePolicyNo"], "pageSize": 20}',
    '{"viewable": true, "editable": true, "deletable": false}',
    'system',
    NOW(),
    NOW(),
    false
) ON CONFLICT (table_code) DO NOTHING;

-- 6.2 cdr_nursing_record (护理记录)
INSERT INTO sys_metadata_table (table_name, table_code, table_comment, module_code, db_table_name, status, version, is_logical, extends_config, display_config, permission_config, created_by, created_at, updated_at, is_deleted)
VALUES (
    '护理记录',
    'cdrNursingRecord',
    'CDR护理记录表',
    'cdr',
    'cdr_nursing_record',
    'published',
    '1.0.0',
    false,
    '{}',
    '{"displayName": "护理记录", "displayFields": ["empi", "recordDate", "nursingLevel", "nurseName"], "pageSize": 20}',
    '{"viewable": true, "editable": true, "deletable": false}',
    'system',
    NOW(),
    NOW(),
    false
) ON CONFLICT (table_code) DO NOTHING;

-- 6.3 cdr_anesthesia_record (麻醉记录)
INSERT INTO sys_metadata_table (table_name, table_code, table_comment, module_code, db_table_name, status, version, is_logical, extends_config, display_config, permission_config, created_by, created_at, updated_at, is_deleted)
VALUES (
    '麻醉记录',
    'cdrAnesthesiaRecord',
    'CDR麻醉记录表',
    'cdr',
    'cdr_anesthesia_record',
    'published',
    '1.0.0',
    false,
    '{}',
    '{"displayName": "麻醉记录", "displayFields": ["surgeryId", "anesthesiaMethod", "anesthesiaDoctor", "asaGrade"], "pageSize": 20}',
    '{"viewable": true, "editable": true, "deletable": false}',
    'system',
    NOW(),
    NOW(),
    false
) ON CONFLICT (table_code) DO NOTHING;

-- 6.4 cdr_implant_record (植入物记录)
INSERT INTO sys_metadata_table (table_name, table_code, table_comment, module_code, db_table_name, status, version, is_logical, extends_config, display_config, permission_config, created_by, created_at, updated_at, is_deleted)
VALUES (
    '植入物记录',
    'cdrImplantRecord',
    'CDR植入物记录表',
    'cdr',
    'cdr_implant_record',
    'published',
    '1.0.0',
    false,
    '{}',
    '{"displayName": "植入物记录", "displayFields": ["surgeryId", "implantType", "implantName", "manufacturer"], "pageSize": 20}',
    '{"viewable": true, "editable": true, "deletable": false}',
    'system',
    NOW(),
    NOW(),
    false
) ON CONFLICT (table_code) DO NOTHING;

-- 6.5 cdr_complication_record (并发症记录)
INSERT INTO sys_metadata_table (table_name, table_code, table_comment, module_code, db_table_name, status, version, is_logical, extends_config, display_config, permission_config, created_by, created_at, updated_at, is_deleted)
VALUES (
    '并发症记录',
    'cdrComplicationRecord',
    'CDR并发症记录表',
    'cdr',
    'cdr_complication_record',
    'published',
    '1.0.0',
    false,
    '{}',
    '{"displayName": "并发症记录", "displayFields": ["surgeryId", "complicationType", "complicationName", "outcome"], "pageSize": 20}',
    '{"viewable": true, "editable": true, "deletable": false}',
    'system',
    NOW(),
    NOW(),
    false
) ON CONFLICT (table_code) DO NOTHING;

-- 6.6 cdr_empi_link (EMPI关联)
INSERT INTO sys_metadata_table (table_name, table_code, table_comment, module_code, db_table_name, status, version, is_logical, extends_config, display_config, permission_config, created_by, created_at, updated_at, is_deleted)
VALUES (
    'EMPI关联',
    'cdrEmpiLink',
    'CDR EMPI关联表',
    'cdr',
    'cdr_empi_link',
    'published',
    '1.0.0',
    false,
    '{}',
    '{"displayName": "EMPI关联", "displayFields": ["empi", "sourceSystem", "sourcePatientId", "linkStatus"], "pageSize": 20}',
    '{"viewable": true, "editable": true, "deletable": false}',
    'system',
    NOW(),
    NOW(),
    false
) ON CONFLICT (table_code) DO NOTHING;

-- ============================================================================
-- Step 7: 导入新增表关系配置
-- ============================================================================

\echo '导入新增表关系配置...';

-- 7.1 手术记录 -> 麻醉记录 (一对一)
INSERT INTO sys_metadata_relation (relation_name, relation_code, relation_type, source_table_id, source_field_id, target_table_id, target_field_id, cascade_type, fetch_type, is_bidirectional, description, is_active, created_at, updated_at)
SELECT
    '手术麻醉记录',
    'surgery_anesthesia_record',
    'one_to_one',
    (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrSurgeryRecord'),
    (SELECT id FROM sys_metadata_field WHERE field_code = 'surgeryId' AND table_id = (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrSurgeryRecord')),
    (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrAnesthesiaRecord'),
    (SELECT id FROM sys_metadata_field WHERE field_code = 'surgeryId' AND table_id = (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrAnesthesiaRecord')),
    'none',
    'lazy',
    false,
    '一个手术对应一条麻醉记录',
    true,
    NOW(),
    NOW()
ON CONFLICT (relation_code) DO NOTHING;

-- 7.2 手术记录 -> 植入物记录 (一对多)
INSERT INTO sys_metadata_relation (relation_name, relation_code, relation_type, source_table_id, source_field_id, target_table_id, target_field_id, cascade_type, fetch_type, is_bidirectional, description, is_active, created_at, updated_at)
SELECT
    '手术植入物',
    'surgery_implant_records',
    'one_to_many',
    (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrSurgeryRecord'),
    (SELECT id FROM sys_metadata_field WHERE field_code = 'surgeryId' AND table_id = (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrSurgeryRecord')),
    (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrImplantRecord'),
    (SELECT id FROM sys_metadata_field WHERE field_code = 'surgeryId' AND table_id = (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrImplantRecord')),
    'remove',
    'lazy',
    false,
    '一个手术可以有多个植入物',
    true,
    NOW(),
    NOW()
ON CONFLICT (relation_code) DO NOTHING;

-- 7.3 手术记录 -> 并发症记录 (一对多)
INSERT INTO sys_metadata_relation (relation_name, relation_code, relation_type, source_table_id, source_field_id, target_table_id, target_field_id, cascade_type, fetch_type, is_bidirectional, description, is_active, created_at, updated_at)
SELECT
    '手术并发症',
    'surgery_complication_records',
    'one_to_many',
    (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrSurgeryRecord'),
    (SELECT id FROM sys_metadata_field WHERE field_code = 'surgeryId' AND table_id = (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrSurgeryRecord')),
    (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrComplicationRecord'),
    (SELECT id FROM sys_metadata_field WHERE field_code = 'surgeryId' AND table_id = (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrComplicationRecord')),
    'remove',
    'lazy',
    false,
    '一个手术可能有多个并发症',
    true,
    NOW(),
    NOW()
ON CONFLICT (relation_code) DO NOTHING;

-- 7.4 患者主索引 -> EMPI关联 (一对多)
INSERT INTO sys_metadata_relation (relation_name, relation_code, relation_type, source_table_id, source_field_id, target_table_id, target_field_id, cascade_type, fetch_type, is_bidirectional, description, is_active, created_at, updated_at)
SELECT
    '患者EMPI关联',
    'patient_master_empi_links',
    'one_to_many',
    (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrPatientMaster'),
    (SELECT id FROM sys_metadata_field WHERE field_code = 'empi' AND table_id = (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrPatientMaster')),
    (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrEmpiLink'),
    (SELECT id FROM sys_metadata_field WHERE field_code = 'empi' AND table_id = (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrEmpiLink')),
    'none',
    'lazy',
    false,
    '一个患者可以有多个EMPI关联记录',
    true,
    NOW(),
    NOW()
ON CONFLICT (relation_code) DO NOTHING;

-- 7.5 患者主索引 -> 医保信息 (一对多)
INSERT INTO sys_metadata_relation (relation_name, relation_code, relation_type, source_table_id, source_field_id, target_table_id, target_field_id, cascade_type, fetch_type, is_bidirectional, description, is_active, created_at, updated_at)
SELECT
    '患者医保信息',
    'patient_master_medical_insurance',
    'one_to_many',
    (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrPatientMaster'),
    (SELECT id FROM sys_metadata_field WHERE field_code = 'empi' AND table_id = (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrPatientMaster')),
    (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrMedicalInsurance'),
    (SELECT id FROM sys_metadata_field WHERE field_code = 'empi' AND table_id = (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrMedicalInsurance')),
    'none',
    'lazy',
    false,
    '一个患者可以有多条医保信息',
    true,
    NOW(),
    NOW()
ON CONFLICT (relation_code) DO NOTHING;

-- 7.6 患者主索引 -> 护理记录 (一对多)
INSERT INTO sys_metadata_relation (relation_name, relation_code, relation_type, source_table_id, source_field_id, target_table_id, target_field_id, cascade_type, fetch_type, is_bidirectional, description, is_active, created_at, updated_at)
SELECT
    '患者护理记录',
    'patient_master_nursing_records',
    'one_to_many',
    (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrPatientMaster'),
    (SELECT id FROM sys_metadata_field WHERE field_code = 'empi' AND table_id = (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrPatientMaster')),
    (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrNursingRecord'),
    (SELECT id FROM sys_metadata_field WHERE field_code = 'empi' AND table_id = (SELECT id FROM sys_metadata_table WHERE table_code = 'cdrNursingRecord')),
    'none',
    'lazy',
    false,
    '一个患者可以有多条护理记录',
    true,
    NOW(),
    NOW()
ON CONFLICT (relation_code) DO NOTHING;

-- ============================================================================
-- 输出导入结果摘要
-- ============================================================================
\echo '================================================'
\echo 'CDR 表导入完成'
\echo '================================================';

SELECT
    module_code AS "模块",
    COUNT(*) AS "表数量",
    STRING_AGG(table_name, ', ' ORDER BY table_name) AS "表列表"
FROM sys_metadata_table
WHERE module_code = 'cdr' AND is_deleted = false
GROUP BY module_code;

SELECT
    r.relation_name AS "关系名称",
    s.table_name AS "源表",
    t.table_name AS "目标表",
    r.relation_type AS "关系类型",
    r.description AS "说明"
FROM sys_metadata_relation r
JOIN sys_metadata_table s ON s.id = r.source_table_id
JOIN sys_metadata_table t ON t.id = r.target_table_id
WHERE s.module_code = 'cdr' OR t.module_code = 'cdr'
ORDER BY r.relation_name;

\echo '================================================'
\echo '导入完成！'
\echo '================================================'
