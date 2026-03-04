-- ============================================================================
-- CDR 单元测试脚本
-- 说明: 对CDR各个表进行数据完整性、约束验证测试
-- ============================================================================

\echo '================================================'
\echo 'CDR 单元测试开始'
\echo '================================================'

-- ============================================================================
-- 1. CDR患者主索引表测试
-- ============================================================================

-- 测试1.1: 验证患者主索引表结构
\echo '测试1.1: 验证cdr_patient_master表结构...'
SELECT
    column_name,
    data_type,
    is_nullable,
    column_default
FROM information_schema.columns
WHERE table_name = 'cdr_patient_master'
ORDER BY ordinal_position;

-- 测试1.2: 验证EMPI唯一性
\echo '测试1.2: 验证EMPI唯一性...'
SELECT COUNT(*) AS total_records,
       COUNT(DISTINCT empi) AS unique_empis,
       COUNT(*) - COUNT(DISTINCT empi) AS duplicate_count
FROM cdr_patient_master;

-- 测试1.3: 验证EMPI格式
\echo '测试1.3: 验证EMPI格式...'
SELECT
    CASE
        WHEN empi ~ '^[A-Z0-9]{20,50}$' THEN 'Valid'
        ELSE 'Invalid'
    END AS validation_result,
    COUNT(*) AS count
FROM cdr_patient_master
GROUP BY validation_result;

-- 测试1.4: 验证性别枚举值
\echo '测试1.4: 验证gender枚举值...'
SELECT
    COALESCE(gender, 'NULL') AS gender,
    COUNT(*) AS count
FROM cdr_patient_master
GROUP BY gender
HAVING gender IS NULL OR gender NOT IN ('男', '女', 'M', 'F', 'male', 'female', 'other');

-- 测试1.5: 验证出生日期合理性
\echo '测试1.5: 验证出生日期合理性...'
SELECT
    CASE
        WHEN birth_date > CURRENT_DATE THEN 'Future Date'
        WHEN birth_date < CURRENT_DATE - INTERVAL '150 years' THEN 'Too Old'
        ELSE 'Valid'
    END AS validation_result,
    COUNT(*) AS count
FROM cdr_patient_master
GROUP BY validation_result;

-- 测试1.6: 验证身份证号格式
\echo '测试1.6: 验证id_card格式...'
SELECT
    CASE
        WHEN id_card IS NULL THEN 'NULL'
        WHEN id_card ~ '^[1-9][0-9]{16}[0-9Xx]$' THEN 'Valid'
        ELSE 'Invalid'
    END AS validation_result,
    COUNT(*) AS count
FROM cdr_patient_master
GROUP BY validation_result;

-- 测试1.7: 验证手机号格式
\echo '测试1.7: 验证phone格式...'
SELECT
    CASE
        WHEN phone IS NULL THEN 'NULL'
        WHEN phone ~ '^1[3-9][0-9]{9}$' THEN 'Valid'
        ELSE 'Invalid'
    END AS validation_result,
    COUNT(*) AS count
FROM cdr_patient_master
GROUP BY validation_result;

-- ============================================================================
-- 2. CDR诊断记录表测试
-- ============================================================================

-- 测试2.1: 验证诊断记录完整性
\echo '测试2.1: 验证cdr_diagnosis记录完整性...'
SELECT
    COUNT(*) AS total_records,
    COUNT(empi) AS non_null_empis,
    COUNT(diagnosis_code) AS non_null_codes,
    COUNT(diagnosis_name) AS non_null_names
FROM cdr_diagnosis;

-- 测试2.2: 验证诊断代码格式
\echo '测试2.2: 验证diagnosis_code格式...'
SELECT
    CASE
        WHEN diagnosis_code ~ '^[A-Z][0-9](?:\.[0-9])?$' THEN 'Valid ICD-10'
        WHEN diagnosis_code ~ '^[0-9]{3}\.[0-9]$' THEN 'Valid ICD-9'
        WHEN diagnosis_code IS NULL THEN 'NULL'
        ELSE 'Other'
    END AS code_type,
    COUNT(*) AS count
FROM cdr_diagnosis
GROUP BY code_type;

-- 测试2.3: 验证就诊类型枚举
\echo '测试2.3: 验证visit_type枚举...'
SELECT
    COALESCE(visit_type, 'NULL') AS visit_type,
    COUNT(*) AS count
FROM cdr_diagnosis
GROUP BY visit_type;

-- 测试2.4: 验证诊断类型枚举
\echo '测试2.4: 验证diagnosis_type枚举...'
SELECT
    COALESCE(diagnosis_type, 'NULL') AS diagnosis_type,
    COUNT(*) AS count
FROM cdr_diagnosis
GROUP BY diagnosis_type;

-- 测试2.5: 验证诊断日期合理性
\echo '测试2.5: 验证diagnosis_date合理性...'
SELECT
    CASE
        WHEN diagnosis_date IS NULL THEN 'NULL'
        WHEN diagnosis_date > CURRENT_DATE THEN 'Future Date'
        WHEN diagnosis_date < CURRENT_DATE - INTERVAL '50 years' THEN 'Too Old'
        ELSE 'Valid'
    END AS validation_result,
    COUNT(*) AS count
FROM cdr_diagnosis
GROUP BY validation_result;

-- 测试2.6: 验证EMPI引用完整性
\echo '测试2.6: 验证diagnosis的empi引用完整性...'
SELECT
    COUNT(*) AS orphan_diagnosis
FROM cdr_diagnosis d
WHERE NOT EXISTS (
    SELECT 1 FROM cdr_patient_master pm WHERE pm.empi = d.empi
);

-- ============================================================================
-- 3. CDR检验报告表测试
-- ============================================================================

-- 测试3.1: 验证检验报告完整性
\echo '测试3.1: 验证cdr_lab_report记录完整性...'
SELECT
    COUNT(*) AS total_reports,
    COUNT(empi) AS non_null_empis,
    COUNT(report_id) AS non_null_report_ids,
    COUNT(report_date) AS non_null_dates
FROM cdr_lab_report;

-- 测试3.2: 验证报告ID唯一性
\echo '测试3.2: 验证report_id唯一性...'
SELECT
    COUNT(*) AS total_reports,
    COUNT(DISTINCT report_id) AS unique_report_ids,
    COUNT(*) - COUNT(DISTINCT report_id) AS duplicate_count
FROM cdr_lab_report;

-- 测试3.3: 验证报告状态枚举
\echo '测试3.3: 验证report_status枚举...'
SELECT
    COALESCE(report_status, 'NULL') AS report_status,
    COUNT(*) AS count
FROM cdr_lab_report
GROUP BY report_status;

-- 测试3.4: 验证报告与申请单关联
\echo '测试3.4: 验证报告与申请单关联...'
SELECT
    COUNT(*) AS reports_without_order
FROM cdr_lab_report lr
WHERE NOT EXISTS (
    SELECT 1 FROM cdr_lab_order lo WHERE lo.order_id = lr.order_id
);

-- 测试3.5: 验证审核信息完整性
\echo '测试3.5: 验证审核信息完整性...'
SELECT
    COUNT(*) AS total_reports,
    COUNT(reviewer_id) AS has_reviewer_id,
    COUNT(reviewer_name) AS has_reviewer_name,
    COUNT(review_time) AS has_review_time
FROM cdr_lab_report
WHERE report_status = 'final';

-- 测试3.6: 验证报告日期顺序
\echo '测试3.6: 验证报告日期顺序...'
SELECT
    COUNT(*) AS invalid_date_order
FROM cdr_lab_report lr
JOIN cdr_lab_order lo ON lo.order_id = lr.order_id
WHERE lr.report_date < lo.order_date;

-- ============================================================================
-- 4. CDR检验结果表测试
-- ============================================================================

-- 测试4.1: 验证检验结果完整性
\echo '测试4.1: 验证cdr_lab_result记录完整性...'
SELECT
    COUNT(*) AS total_results,
    COUNT(report_id) AS non_null_report_ids,
    COUNT(item_code) AS non_null_item_codes,
    COUNT(result_value) AS non_null_values
FROM cdr_lab_result;

-- 测试4.2: 验证结果与报告关联
\echo '测试4.2: 验证结果与报告关联...'
SELECT
    COUNT(*) AS orphan_results
FROM cdr_lab_result lr
WHERE NOT EXISTS (
    SELECT 1 FROM cdr_lab_report lrep WHERE lrep.id = lr.report_id
);

-- 测试4.3: 验证异常标识一致性
\echo '测试4.3: 验证abnormal_flag与result_indicator一致性...'
SELECT
    lr.abnormal_flag,
    lr.result_indicator,
    COUNT(*) AS count
FROM cdr_lab_result lr
WHERE lr.abnormal_flag = 'N' AND lr.result_indicator != ''
GROUP BY lr.abnormal_flag, lr.result_indicator;

-- 测试4.4: 验证数值范围合理性
\echo '测试4.4: 验证常用检验项数值范围...'
SELECT
    item_code,
    item_name,
    COUNT(*) AS total_count,
    COUNT(CASE WHEN result_value ~ '^[0-9]+\.?[0-9]*$' THEN 1 END) AS numeric_count,
    MIN(CASE WHEN result_value ~ '^[0-9]+\.?[0-9]*$' THEN CAST(result_value AS NUMERIC) END) AS min_value,
    MAX(CASE WHEN result_value ~ '^[0-9]+\.?[0-9]*$' THEN CAST(result_value AS NUMERIC) END) AS max_value
FROM cdr_lab_result
WHERE item_code IN ('GLU', 'HBA1C', 'TC', 'TG', 'ALT', 'AST', 'CREA', 'WBC', 'RBC', 'HGB', 'PLT')
GROUP BY item_code, item_name
ORDER BY item_code;

-- ============================================================================
-- 5. CDR处方表测试
-- ============================================================================

-- 测试5.1: 验证处方记录完整性
\echo '测试5.1: 验证cdr_prescription记录完整性...'
SELECT
    COUNT(*) AS total_prescriptions,
    COUNT(empi) AS non_null_empis,
    COUNT(prescription_id) AS non_null_prescription_ids,
    COUNT(doctor_name) AS non_null_doctors
FROM cdr_prescription;

-- 测试5.2: 验证处方ID唯一性
\echo '测试5.2: 验证prescription_id唯一性...'
SELECT
    COUNT(*) AS total_prescriptions,
    COUNT(DISTINCT prescription_id) AS unique_ids,
    COUNT(*) - COUNT(DISTINCT prescription_id) AS duplicate_count
FROM cdr_prescription;

-- 测试5.3: 验证处方状态枚举
\echo '测试5.3: 验证status枚举...'
SELECT
    COALESCE(status, 'NULL') AS status,
    COUNT(*) AS count
FROM cdr_prescription
GROUP BY status;

-- 测试5.4: 验证处方金额合理性
\echo '测试5.4: 验证total_amount合理性...'
SELECT
    CASE
        WHEN total_amount < 0 THEN 'Negative'
        WHEN total_amount > 100000 THEN 'Suspicious High'
        ELSE 'Valid'
    END AS validation_result,
    COUNT(*) AS count
FROM cdr_prescription
GROUP BY validation_result;

-- 测试5.5: 验证处方与明细关联
\echo '测试5.5: 验证处方与明细关联...'
SELECT
    COUNT(*) AS prescriptions_without_items
FROM cdr_prescription p
WHERE NOT EXISTS (
    SELECT 1 FROM cdr_prescription_item pi WHERE pi.prescription_id = p.id
);

-- ============================================================================
-- 6. CDR处方明细表测试
-- ============================================================================

-- 测试6.1: 验证明细记录完整性
\echo '测试6.1: 验证cdr_prescription_item记录完整性...'
SELECT
    COUNT(*) AS total_items,
    COUNT(prescription_id) AS non_null_prescription_ids,
    COUNT(drug_name) AS non_null_drug_names,
    COUNT(quantity) AS non_null_quantities
FROM cdr_prescription_item;

-- 测试6.2: 验证明细与处方关联
\echo '测试6.2: 验证明细与处方关联...'
SELECT
    COUNT(*) AS orphan_items
FROM cdr_prescription_item pi
WHERE NOT EXISTS (
    SELECT 1 FROM cdr_prescription p WHERE p.id = pi.prescription_id
);

-- 测试6.3: 验证金额计算一致性
\echo '测试6.3: 验证amount计算一致性...'
SELECT
    COUNT(*) AS inconsistent_amounts
FROM cdr_prescription_item
WHERE ABS(amount - (quantity * price)) > 0.01;

-- 测试6.4: 验证明细金额汇总与处方总额
\echo '测试6.4: 验证明细金额汇总...'
SELECT
    p.id AS prescription_id,
    p.total_amount AS prescription_total,
    SUM(pi.amount) AS items_total,
    ABS(p.total_amount - SUM(pi.amount)) AS difference
FROM cdr_prescription p
JOIN cdr_prescription_item pi ON pi.prescription_id = p.id
GROUP BY p.id, p.total_amount
HAVING ABS(p.total_amount - SUM(pi.amount)) > 0.01
LIMIT 10;

-- ============================================================================
-- 7. CDR检查报告表测试
-- ============================================================================

-- 测试7.1: 验证检查报告完整性
\echo '测试7.1: 验证cdr_exam_report记录完整性...'
SELECT
    COUNT(*) AS total_reports,
    COUNT(empi) AS non_null_empis,
    COUNT(report_id) AS non_null_report_ids,
    COUNT(exam_type) AS non_null_types
FROM cdr_exam_report;

-- 测试7.2: 验证检查类型枚举
\echo '测试7.2: 验证exam_type枚举...'
SELECT
    COALESCE(exam_type, 'NULL') AS exam_type,
    COUNT(*) AS count
FROM cdr_exam_report
GROUP BY exam_type;

-- 测试7.3: 验证检查部位枚举
\echo '测试7.3: 验证exam_part枚举...'
SELECT
    COALESCE(exam_part, 'NULL') AS exam_part,
    COUNT(*) AS count
FROM cdr_exam_report
GROUP BY exam_part
ORDER BY count DESC
LIMIT 20;

-- 测试7.4: 验证报告与申请单关联
\echo '测试7.4: 验证检查报告与申请单关联...'
SELECT
    COUNT(*) AS reports_without_order
FROM cdr_exam_report er
WHERE NOT EXISTS (
    SELECT 1 FROM cdr_exam_order eo WHERE eo.order_id = er.order_id
);

-- ============================================================================
-- 8. CDR住院记录表测试
-- ============================================================================

-- 测试8.1: 验证住院记录完整性
\echo '测试8.1: 验证cdr_inpatient_visit记录完整性...'
SELECT
    COUNT(*) AS total_visits,
    COUNT(empi) AS non_null_empis,
    COUNT(visit_id) AS non_null_visit_ids,
    COUNT(admission_date) AS non_null_admission_dates,
    COUNT(discharge_date) AS non_null_discharge_dates
FROM cdr_inpatient_visit;

-- 测试8.2: 验证住院日期逻辑
\echo '测试8.2: 验证住院日期逻辑...'
SELECT
    COUNT(*) AS invalid_date_range
FROM cdr_inpatient_visit
WHERE discharge_date < admission_date;

-- 测试8.3: 验证住院天数合理性
\echo '测试8.3: 验证住院天数合理性...'
SELECT
    CASE
        WHEN DATEDIFF(discharge_date, admission_date) <= 0 THEN 'Invalid'
        WHEN DATEDIFF(discharge_date, admission_date) > 365 THEN 'Suspicious Long'
        ELSE 'Valid'
    END AS validation_result,
    COUNT(*) AS count
FROM cdr_inpatient_visit
WHERE discharge_date IS NOT NULL
GROUP BY validation_result;

-- 测试8.4: 验证出院类型枚举
\echo '测试8.4: 验证discharge_type枚举...'
SELECT
    COALESCE(discharge_type, 'NULL') AS discharge_type,
    COUNT(*) AS count
FROM cdr_inpatient_visit
GROUP BY discharge_type;

-- 测试8.5: 验证住院费用合理性
\echo '测试8.5: 验证total_cost合理性...'
SELECT
    COUNT(*) AS suspicious_cost
FROM cdr_inpatient_visit
WHERE total_cost > 200000 OR total_cost < 0;

-- ============================================================================
-- 9. CDR门诊记录表测试
-- ============================================================================

-- 测试9.1: 验证门诊记录完整性
\echo '测试9.1: 验证cdr_outpatient_visit记录完整性...'
SELECT
    COUNT(*) AS total_visits,
    COUNT(empi) AS non_null_empis,
    COUNT(visit_id) AS non_null_visit_ids,
    COUNT(visit_date) AS non_null_visit_dates
FROM cdr_outpatient_visit;

-- 测试9.2: 验证门诊日期范围
\echo '测试9.2: 验证门诊日期范围...'
SELECT
    COUNT(*) AS invalid_dates
FROM cdr_outpatient_visit
WHERE visit_date > CURRENT_DATE OR visit_date < CURRENT_DATE - INTERVAL '10 years';

-- 测试9.3: 验证就诊ID唯一性
\echo '测试9.3: 验证visit_id唯一性...'
SELECT
    COUNT(*) AS total_visits,
    COUNT(DISTINCT visit_id) AS unique_visit_ids,
    COUNT(*) - COUNT(DISTINCT visit_id) AS duplicate_count
FROM cdr_outpatient_visit;

-- ============================================================================
-- 10. CDR数据统计测试
-- ============================================================================

\echo '测试10: CDR数据统计...'
SELECT
    'cdr_patient_master' AS table_name,
    COUNT(*) AS record_count,
    COUNT(DISTINCT empi) AS unique_empis
FROM cdr_patient_master
UNION ALL
SELECT
    'cdr_diagnosis',
    COUNT(*),
    COUNT(DISTINCT empi)
FROM cdr_diagnosis
UNION ALL
SELECT
    'cdr_lab_order',
    COUNT(*),
    COUNT(DISTINCT empi)
FROM cdr_lab_order
UNION ALL
SELECT
    'cdr_lab_report',
    COUNT(*),
    COUNT(DISTINCT empi)
FROM cdr_lab_report
UNION ALL
SELECT
    'cdr_lab_result',
    COUNT(*),
    NULL
FROM cdr_lab_result
UNION ALL
SELECT
    'cdr_prescription',
    COUNT(*),
    COUNT(DISTINCT empi)
FROM cdr_prescription
UNION ALL
SELECT
    'cdr_prescription_item',
    COUNT(*),
    NULL
FROM cdr_prescription_item
UNION ALL
SELECT
    'cdr_exam_order',
    COUNT(*),
    COUNT(DISTINCT empi)
FROM cdr_exam_order
UNION ALL
SELECT
    'cdr_exam_report',
    COUNT(*),
    COUNT(DISTINCT empi)
FROM cdr_exam_report
UNION ALL
SELECT
    'cdr_inpatient_visit',
    COUNT(*),
    COUNT(DISTINCT empi)
FROM cdr_inpatient_visit
UNION ALL
SELECT
    'cdr_outpatient_visit',
    COUNT(*),
    COUNT(DISTINCT empi)
FROM cdr_outpatient_visit;

-- ============================================================================
-- 测试完成
-- ============================================================================

\echo '================================================'
\echo 'CDR 单元测试完成'
\echo '================================================'
