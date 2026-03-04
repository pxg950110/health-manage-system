-- CDR单元测试 - 简化版
\echo 'CDR 单元测试开始';

-- 测试1: CDR数据统计
SELECT '=== CDR数据统计 ===' AS summary;
SELECT 'cdr_patient_master' AS table_name, COUNT(*) AS count FROM cdr_patient_master
UNION ALL SELECT 'cdr_diagnosis', COUNT(*) FROM cdr_diagnosis
UNION ALL SELECT 'cdr_lab_report', COUNT(*) FROM cdr_lab_report
UNION ALL SELECT 'cdr_lab_result', COUNT(*) FROM cdr_lab_result
UNION ALL SELECT 'cdr_prescription', COUNT(*) FROM cdr_prescription
UNION ALL SELECT 'cdr_prescription_item', COUNT(*) FROM cdr_prescription_item
UNION ALL SELECT 'cdr_outpatient_visit', COUNT(*) FROM cdr_outpatient_visit;

-- 测试2: 检验结果完整性
SELECT '=== 检验结果完整性检查 ===' AS summary;
SELECT
    COUNT(DISTINCT lr.id) AS total_reports,
    COUNT(DISTINCT lres.report_id) AS reports_with_results,
    COUNT(DISTINCT lr.id) - COUNT(DISTINCT lres.report_id) AS reports_without_results
FROM cdr_lab_report lr
LEFT JOIN cdr_lab_result lres ON lres.report_id = lr.id;

-- 测试3: 处方金额一致性
SELECT '=== 处方金额一致性检查 ===' AS summary;
SELECT
    COUNT(*) AS prescriptions_with_items,
    COUNT(CASE WHEN ABS(p.total_amount - pi.total_amount) < 0.01 THEN 1 END) AS consistent_prescriptions,
    COUNT(*) - COUNT(CASE WHEN ABS(p.total_amount - pi.total_amount) < 0.01 THEN 1 END) AS inconsistent_prescriptions
FROM cdr_prescription p
JOIN (
    SELECT prescription_id, SUM(amount) AS total_amount
    FROM cdr_prescription_item
    GROUP BY prescription_id
) pi ON pi.prescription_id = p.id;

-- 测试4: EMPI关联完整性
SELECT '=== EMPI关联完整性检查 ===' AS summary;
SELECT
    'cdr_patient_master' AS table_name,
    COUNT(*) AS total_records,
    COUNT(DISTINCT empi) AS unique_empis
FROM cdr_patient_master;

-- 测试5: 患者基本信息一致性
SELECT '=== 患者基本信息格式验证 ===' AS summary;
SELECT
    COUNT(*) AS total_records,
    COUNT(*) FILTER (WHERE gender IN ('男', '女', 'M', 'F')) AS valid_gender,
    COUNT(*) FILTER (WHERE birth_date <= CURRENT_DATE AND birth_date > CURRENT_DATE - INTERVAL '150 years') AS valid_dob
FROM cdr_patient_master;

SELECT 'CDR 单元测试完成';
