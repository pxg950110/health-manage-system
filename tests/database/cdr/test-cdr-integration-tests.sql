-- ============================================================================
-- CDR 集成测试脚本
-- 说明: 测试CDR各表之间的关联关系和数据流转
-- ============================================================================

\echo '================================================'
\echo 'CDR 集成测试开始'
\echo '================================================'

-- ============================================================================
-- 1. 患者主索引关联完整性测试
-- ============================================================================

\echo '测试1: 患者主索引关联完整性...'

-- 测试1.1: 检查所有CDR表的EMPI是否都存在于主索引表
WITH empi_coverage AS (
    SELECT 'cdr_diagnosis' AS table_name, COUNT(*) AS total, COUNT(DISTINCT d.empi) AS unique_empis,
           COUNT(DISTINCT CASE WHEN pm.empi IS NOT NULL THEN d.empi END) AS linked_empis
    FROM cdr_diagnosis d
    LEFT JOIN cdr_patient_master pm ON pm.empi = d.empi
    UNION ALL
    SELECT 'cdr_lab_order', COUNT(*), COUNT(DISTINCT empi), COUNT(DISTINCT empi)
    FROM cdr_lab_order
    UNION ALL
    SELECT 'cdr_lab_report', COUNT(*), COUNT(DISTINCT empi), COUNT(DISTINCT empi)
    FROM cdr_lab_report
    UNION ALL
    SELECT 'cdr_prescription', COUNT(*), COUNT(DISTINCT empi), COUNT(DISTINCT empi)
    FROM cdr_prescription
    UNION ALL
    SELECT 'cdr_exam_order', COUNT(*), COUNT(DISTINCT empi), COUNT(DISTINCT empi)
    FROM cdr_exam_order
    UNION ALL
    SELECT 'cdr_exam_report', COUNT(*), COUNT(DISTINCT empi), COUNT(DISTINCT empi)
    FROM cdr_exam_report
    UNION ALL
    SELECT 'cdr_inpatient_visit', COUNT(*), COUNT(DISTINCT empi), COUNT(DISTINCT empi)
    FROM cdr_inpatient_visit
    UNION ALL
    SELECT 'cdr_outpatient_visit', COUNT(*), COUNT(DISTINCT empi), COUNT(DISTINCT empi)
    FROM cdr_outpatient_visit
)
SELECT * FROM empi_coverage;

-- 测试1.2: 找出孤儿记录（EMPI不存在于主索引表）
\echo '孤儿记录统计...'
SELECT 'cdr_diagnosis' AS table_name, COUNT(*) AS orphan_count
FROM cdr_diagnosis d
WHERE NOT EXISTS (SELECT 1 FROM cdr_patient_master pm WHERE pm.empi = d.empi)
UNION ALL
SELECT 'cdr_lab_order', COUNT(*)
FROM cdr_lab_order lo
WHERE NOT EXISTS (SELECT 1 FROM cdr_patient_master pm WHERE pm.empi = lo.empi)
UNION ALL
SELECT 'cdr_lab_report', COUNT(*)
FROM cdr_lab_report lr
WHERE NOT EXISTS (SELECT 1 FROM cdr_patient_master pm WHERE pm.empi = lr.empi)
UNION ALL
SELECT 'cdr_prescription', COUNT(*)
FROM cdr_prescription p
WHERE NOT EXISTS (SELECT 1 FROM cdr_patient_master pm WHERE pm.empi = p.empi)
UNION ALL
SELECT 'cdr_exam_order', COUNT(*)
FROM cdr_exam_order eo
WHERE NOT EXISTS (SELECT 1 FROM cdr_patient_master pm WHERE pm.empi = eo.empi)
UNION ALL
SELECT 'cdr_exam_report', COUNT(*)
FROM cdr_exam_report er
WHERE NOT EXISTS (SELECT 1 FROM cdr_patient_master pm WHERE pm.empi = er.empi)
UNION ALL
SELECT 'cdr_inpatient_visit', COUNT(*)
FROM cdr_inpatient_visit iv
WHERE NOT EXISTS (SELECT 1 FROM cdr_patient_master pm WHERE pm.empi = iv.empi)
UNION ALL
SELECT 'cdr_outpatient_visit', COUNT(*)
FROM cdr_outpatient_visit ov
WHERE NOT EXISTS (SELECT 1 FROM cdr_patient_master pm WHERE pm.empi = ov.empi);

-- ============================================================================
-- 2. 检验流程完整性测试（申请单->报告->结果）
-- ============================================================================

\echo '测试2: 检验流程完整性...'

-- 测试2.1: 申请单到报告的完整性
\echo '申请单到报告关联...'
SELECT
    COUNT(DISTINCT lo.order_id) AS total_orders,
    COUNT(DISTINCT lr.order_id) AS orders_with_report,
    COUNT(DISTINCT lo.order_id) - COUNT(DISTINCT lr.order_id) AS orders_without_report
FROM cdr_lab_order lo
LEFT JOIN cdr_lab_report lr ON lr.order_id = lo.order_id;

-- 测试2.2: 报告到结果的完整性
\echo '报告到结果关联...'
SELECT
    COUNT(DISTINCT lr.id) AS total_reports,
    COUNT(DISTINCT lres.report_id) AS reports_with_results,
    COUNT(DISTINCT lr.id) - COUNT(DISTINCT lres.report_id) AS reports_without_results
FROM cdr_lab_report lr
LEFT JOIN cdr_lab_result lres ON lres.report_id = lr.id;

-- 测试2.3: 完整检验流程统计
\echo '完整检验流程统计...'
SELECT
    COUNT(DISTINCT lo.order_id) AS total_orders,
    COUNT(DISTINCT CASE WHEN lr.id IS NOT NULL AND lres.id IS NOT NULL THEN lo.order_id END) AS complete_chains
FROM cdr_lab_order lo
LEFT JOIN cdr_lab_report lr ON lr.order_id = lo.order_id
LEFT JOIN cdr_lab_result lres ON lres.report_id = lr.id;

-- 测试2.4: 找出中断的检验流程
\echo '中断的检验流程（有申请单无报告）...'
SELECT
    lo.order_id,
    lo.empi,
    lo.order_date,
    lo.exam_type
FROM cdr_lab_order lo
LEFT JOIN cdr_lab_report lr ON lr.order_id = lo.order_id
WHERE lr.id IS NULL
LIMIT 20;

\echo '中断的检验流程（有报告无结果）...'
SELECT
    lr.report_id,
    lr.order_no,
    lr.empi,
    lr.report_date,
    lr.exam_type
FROM cdr_lab_report lr
LEFT JOIN cdr_lab_result lres ON lres.report_id = lr.id
WHERE lres.id IS NULL
LIMIT 20;

-- ============================================================================
-- 3. 检查流程完整性测试（申请单->报告）
-- ============================================================================

\echo '测试3: 检查流程完整性...'

-- 测试3.1: 申请单到报告的完整性
\echo '检查申请单到报告关联...'
SELECT
    COUNT(DISTINCT eo.order_id) AS total_exam_orders,
    COUNT(DISTINCT er.order_id) AS orders_with_report,
    COUNT(DISTINCT eo.order_id) - COUNT(DISTINCT er.order_id) AS orders_without_report
FROM cdr_exam_order eo
LEFT JOIN cdr_exam_report er ON er.order_id = eo.order_id;

-- 测试3.2: 找出中断的检查流程
\echo '中断的检查流程...'
SELECT
    eo.order_id,
    eo.empi,
    eo.order_date,
    eo.exam_type,
    eo.exam_part
FROM cdr_exam_order eo
LEFT JOIN cdr_exam_report er ON er.order_id = eo.order_id
WHERE er.id IS NULL
LIMIT 20;

-- ============================================================================
-- 4. 处方流程完整性测试（处方->明细）
-- ============================================================================

\echo '测试4: 处方流程完整性...'

-- 测试4.1: 处方到明细的完整性
\echo '处方到明细关联...'
SELECT
    COUNT(DISTINCT p.id) AS total_prescriptions,
    COUNT(DISTINCT pi.prescription_id) AS prescriptions_with_items,
    COUNT(DISTINCT p.id) - COUNT(DISTINCT pi.prescription_id) AS prescriptions_without_items,
    COUNT(DISTINCT pi.prescription_id) AS prescriptions_with_multiple_items
FROM cdr_prescription p
LEFT JOIN cdr_prescription_item pi ON pi.prescription_id = p.id;

-- 测试4.2: 处方明细统计
\echo '每张处方的药品数量分布...'
SELECT
    CASE
        WHEN item_count = 0 THEN 'Empty'
        WHEN item_count <= 3 THEN '1-3'
        WHEN item_count <= 5 THEN '4-5'
        ELSE '6+'
    END AS items_range,
    COUNT(*) AS prescription_count
FROM (
    SELECT p.id, COUNT(pi.id) AS item_count
    FROM cdr_prescription p
    LEFT JOIN cdr_prescription_item pi ON pi.prescription_id = p.id
    GROUP BY p.id
) t
GROUP BY items_range;

-- 测试4.3: 找出空处方
\echo '空处方列表...'
SELECT
    p.id,
    p.prescription_id,
    p.empi,
    p.prescription_date,
    p.doctor_name
FROM cdr_prescription p
LEFT JOIN cdr_prescription_item pi ON pi.prescription_id = p.id
WHERE pi.id IS NULL
LIMIT 20;

-- ============================================================================
-- 5. 就诊记录关联完整性测试
-- ============================================================================

\echo '测试5: 就诊记录关联完整性...'

-- 测试5.1: 住院记录与诊断关联
\echo '住院记录与诊断关联情况...'
SELECT
    COUNT(DISTINCT iv.visit_id) AS total_inpatient_visits,
    COUNT(DISTINCT iv.empi) AS unique_empis,
    COUNT(DISTINCT CASE WHEN d.id IS NOT NULL THEN iv.visit_id END) AS visits_with_diagnosis
FROM cdr_inpatient_visit iv
LEFT JOIN cdr_diagnosis d ON d.empi = iv.empi
    AND d.visit_type = 'inpatient'
    AND d.visit_date >= iv.admission_date
    AND (d.visit_date <= iv.discharge_date OR iv.discharge_date IS NULL);

-- 测试5.2: 门诊记录与诊断关联
\echo '门诊记录与诊断关联情况...'
SELECT
    COUNT(DISTINCT ov.visit_id) AS total_outpatient_visits,
    COUNT(DISTINCT ov.empi) AS unique_empis,
    COUNT(DISTINCT CASE WHEN d.id IS NOT NULL THEN ov.visit_id END) AS visits_with_diagnosis
FROM cdr_outpatient_visit ov
LEFT JOIN cdr_diagnosis d ON d.empi = ov.empi
    AND d.visit_type = 'outpatient'
    AND d.visit_date::DATE = ov.visit_date::DATE;

-- 测试5.3: 检验记录与就诊记录关联
\echo '检验记录与门诊记录关联...'
SELECT
    COUNT(DISTINCT lr.id) AS total_lab_reports,
    COUNT(DISTINCT CASE WHEN ov.visit_id IS NOT NULL THEN lr.id END) AS linked_to_outpatient,
    COUNT(DISTINCT CASE WHEN iv.visit_id IS NOT NULL THEN lr.id END) AS linked_to_inpatient,
    COUNT(DISTINCT CASE WHEN ov.visit_id IS NULL AND iv.visit_id IS NULL THEN lr.id END) AS not_linked
FROM cdr_lab_report lr
LEFT JOIN cdr_outpatient_visit ov ON ov.empi = lr.empi
    AND ABS(EXTRACT(EPOCH FROM (lr.report_date - ov.visit_date))) <= 86400
LEFT JOIN cdr_inpatient_visit iv ON iv.empi = lr.empi
    AND lr.report_date >= iv.admission_date
    AND (lr.report_date <= iv.discharge_date OR iv.discharge_date IS NULL);

-- ============================================================================
-- 6. 数据时间顺序一致性测试
-- ============================================================================

\echo '测试6: 数据时间顺序一致性...'

-- 测试6.1: 检验申请单与报告时间顺序
\echo '检验时间顺序检查...'
SELECT
    COUNT(*) AS time_order_violations
FROM cdr_lab_order lo
JOIN cdr_lab_report lr ON lr.order_id = lo.order_id
WHERE lr.report_date < lo.order_date;

-- 测试6.2: 检验报告与审核时间顺序
\echo '审核时间顺序检查...'
SELECT
    COUNT(*) AS review_order_violations
FROM cdr_lab_report
WHERE review_time IS NOT NULL
  AND report_date > review_time;

-- 测试6.3: 处方日期与明细创建时间
\echo '处方时间检查...'
SELECT
    MIN(p.prescription_date) AS earliest_prescription,
    MAX(p.prescription_date) AS latest_prescription,
    MIN(pi.created_at) AS earliest_item,
    MAX(pi.created_at) AS latest_item
FROM cdr_prescription p
JOIN cdr_prescription_item pi ON pi.prescription_id = p.id;

-- 测试6.4: 住院入院出院时间
\echo '住院时间顺序检查...'
SELECT
    COUNT(*) AS invalid_stays
FROM cdr_inpatient_visit
WHERE discharge_date IS NOT NULL
  AND discharge_date < admission_date;

-- ============================================================================
-- 7. 跨表数据一致性测试
-- ============================================================================

\echo '测试7: 跨表数据一致性...'

-- 测试7.1: 同一EMPI的诊断记录一致性
\echo '同一患者的诊断一致性...'
SELECT
    d.empi,
    pm.name AS patient_name,
    COUNT(DISTINCT d.diagnosis_code) AS unique_diagnoses,
    COUNT(*) AS total_diagnoses
FROM cdr_diagnosis d
JOIN cdr_patient_master pm ON pm.empi = d.empi
GROUP BY d.empi, pm.name
HAVING COUNT(*) > 10
ORDER BY total_diagnoses DESC
LIMIT 10;

-- 测试7.2: 同一EMPI的检验记录统计
\echo '患者检验记录统计...'
SELECT
    lr.empi,
    pm.name AS patient_name,
    COUNT(DISTINCT lr.id) AS lab_report_count,
    COUNT(DISTINCT lres.id) AS result_count,
    MIN(lr.report_date) AS first_report,
    MAX(lr.report_date) AS last_report
FROM cdr_lab_report lr
JOIN cdr_patient_master pm ON pm.empi = lr.empi
LEFT JOIN cdr_lab_result lres ON lres.report_id = lr.id
GROUP BY lr.empi, pm.name
ORDER BY lab_report_count DESC
LIMIT 10;

-- 测试7.3: 同一EMPI的就诊记录统计
\echo '患者就诊记录统计...'
SELECT
    ov.empi,
    pm.name AS patient_name,
    COUNT(DISTINCT ov.visit_id) AS outpatient_count,
    COUNT(DISTINCT iv.visit_id) AS inpatient_count,
    COUNT(DISTINCT lr.id) AS lab_report_count,
    COUNT(DISTINCT p.id) AS prescription_count
FROM cdr_outpatient_visit ov
JOIN cdr_patient_master pm ON pm.empi = ov.empi
LEFT JOIN cdr_inpatient_visit iv ON iv.empi = ov.empi
LEFT JOIN cdr_lab_report lr ON lr.empi = lr.empi
LEFT JOIN cdr_prescription p ON p.empi = lr.empi
GROUP BY ov.empi, pm.name
ORDER BY outpatient_count + inpatient_count DESC
LIMIT 10;

-- ============================================================================
-- 8. 数据覆盖范围测试
-- ============================================================================

\echo '测试8: 数据覆盖范围...'

-- 测试8.1: 各表的数据时间范围
\echo 'CDR数据时间范围...'
SELECT 'cdr_diagnosis' AS table_name, MIN(diagnosis_date) AS min_date, MAX(diagnosis_date) AS max_date, COUNT(*) AS total
FROM cdr_diagnosis
UNION ALL
SELECT 'cdr_lab_report', MIN(report_date), MAX(report_date), COUNT(*)
FROM cdr_lab_report
UNION ALL
SELECT 'cdr_exam_report', MIN(report_date), MAX(report_date), COUNT(*)
FROM cdr_exam_report
UNION ALL
SELECT 'cdr_prescription', MIN(prescription_date), MAX(prescription_date), COUNT(*)
FROM cdr_prescription
UNION ALL
SELECT 'cdr_inpatient_visit', MIN(admission_date), MAX(discharge_date), COUNT(*)
FROM cdr_inpatient_visit
UNION ALL
SELECT 'cdr_outpatient_visit', MIN(visit_date), MAX(visit_date), COUNT(*)
FROM cdr_outpatient_visit;

-- 测试8.2: 各科室的数据分布
\echo '各科室CDR数据分布...'
SELECT
    dept_code,
    dept_name,
    COUNT(DISTINCT CASE WHEN d.id IS NOT NULL THEN d.empi END) AS diagnosis_patients,
    COUNT(DISTINCT CASE WHEN lr.id IS NOT NULL THEN lr.empi END) AS lab_patients,
    COUNT(DISTINCT CASE WHEN p.id IS NOT NULL THEN p.empi END) AS prescription_patients
FROM (SELECT DISTINCT dept_code, dept_name FROM cdr_diagnosis WHERE dept_code IS NOT NULL) dept
LEFT JOIN cdr_diagnosis d ON d.dept_code = dept.dept_code
LEFT JOIN cdr_lab_report lr ON lr.report_text LIKE '%' || dept.dept_name || '%'
LEFT JOIN cdr_prescription p ON p.dept_code = dept.dept_code
GROUP BY dept.dept_code, dept.dept_name
ORDER BY diagnosis_patients DESC
LIMIT 20;

-- ============================================================================
-- 9. 业务场景测试
-- ============================================================================

\echo '测试9: 业务场景测试...'

-- 测试9.1: 慢病患者完整诊疗记录
\echo '慢病患者（糖尿病）诊疗记录...'
WITH diabetic_patients AS (
    SELECT DISTINCT d.empi
    FROM cdr_diagnosis d
    WHERE d.diagnosis_code LIKE 'E1%'  -- ICD-10 糖尿病编码
),
patient_records AS (
    SELECT
        dp.empi,
        pm.name,
        COUNT(DISTINCT d.id) AS diagnosis_count,
        COUNT(DISTINCT lr.id) AS lab_report_count,
        COUNT(DISTINCT lres.id) AS lab_result_count,
        COUNT(DISTINCT p.id) AS prescription_count,
        COUNT(DISTINCT iv.visit_id) AS inpatient_count,
        COUNT(DISTINCT ov.visit_id) AS outpatient_count
    FROM diabetic_patients dp
    JOIN cdr_patient_master pm ON pm.empi = dp.empi
    LEFT JOIN cdr_diagnosis d ON d.empi = dp.empi
    LEFT JOIN cdr_lab_report lr ON lr.empi = lr.empi
    LEFT JOIN cdr_lab_result lres ON lres.report_id = lr.id
    LEFT JOIN cdr_prescription p ON p.empi = dp.empi
    LEFT JOIN cdr_inpatient_visit iv ON iv.empi = dp.empi
    LEFT JOIN cdr_outpatient_visit ov ON ov.empi = dp.empi
    GROUP BY dp.empi, pm.name
)
SELECT * FROM patient_records
WHERE diagnosis_count > 0 OR lab_report_count > 0
ORDER BY lab_result_count DESC
LIMIT 10;

-- 测试9.2: 检验异常结果追踪
\echo '检验异常结果追踪...'
SELECT
    pm.name AS patient_name,
    pm.empi,
    lr.report_no,
    lres.item_code,
    lres.item_name,
    lres.result_value,
    lres.reference_range,
    lres.abnormal_flag,
    d.diagnosis_name
FROM cdr_lab_result lres
JOIN cdr_lab_report lr ON lr.report_id = lres.id
JOIN cdr_patient_master pm ON pm.empi = lr.empi
LEFT JOIN cdr_diagnosis d ON d.empi = d.empi
    AND d.diagnosis_date >= lr.report_date - INTERVAL '30 days'
    AND d.diagnosis_date <= lr.report_date + INTERVAL '30 days'
WHERE lres.abnormal_flag IN ('H', 'HH', 'L', 'LL')
ORDER BY lres.abnormal_flag DESC, lr.report_date DESC
LIMIT 20;

-- 测试9.3: 处方用药分析
\echo '常用处方药品统计...'
SELECT
    pi.drug_name,
    COUNT(DISTINCT pi.prescription_id) AS prescription_count,
    COUNT(*) AS item_count,
    SUM(pi.quantity) AS total_quantity,
    ROUND(AVG(pi.dosage), 2) AS avg_dosage
FROM cdr_prescription_item pi
GROUP BY pi.drug_name
ORDER BY prescription_count DESC
LIMIT 20;

-- ============================================================================
-- 测试完成
-- ============================================================================

\echo '================================================'
\echo 'CDR 集成测试完成'
\echo '================================================'
