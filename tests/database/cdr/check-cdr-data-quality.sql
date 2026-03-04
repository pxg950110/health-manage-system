-- ============================================================================
-- CDR 数据质量检查脚本
-- 说明: 检查CDR数据的完整性、一致性、准确性
-- ============================================================================

\echo '================================================'
\echo 'CDR 数据质量检查开始'
\echo '================================================'

-- 创建检查结果汇总表
CREATE TEMPORARY TABLE cdr_quality_check_results (
    check_category TEXT,
    check_item TEXT,
    check_result TEXT,
    affected_count BIGINT,
    details TEXT,
    check_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- 1. 完整性检查
-- ============================================================================

\echo '1. 完整性检查...';

-- 1.1 必填字段非空检查
INSERT INTO cdr_quality_check_results (check_category, check_item, check_result, affected_count, details)
SELECT
    '完整性',
    'cdr_patient_master.name非空',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '患者姓名为空的记录数'
FROM cdr_patient_master WHERE name IS NULL OR name = '';

INSERT INTO cdr_quality_check_results (check_category, check_item, check_result, affected_count, details)
SELECT
    '完整性',
    'cdr_diagnosis.diagnosis_code非空',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '诊断代码为空的记录数'
FROM cdr_diagnosis WHERE diagnosis_code IS NULL OR diagnosis_code = '';

INSERT INTO cdr_quality_check_results (check_category, check_item, check_result, affected_count, details)
SELECT
    '完整性',
    'cdr_lab_report.report_id非空',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '报告ID为空的记录数'
FROM cdr_lab_report WHERE report_id IS NULL OR report_id = '';

-- 1.2 关联数据完整性
INSERT INTO cdr_quality_check_results (check_category, check_item, check_result, affected_count, details)
SELECT
    '完整性',
    '诊断记录EMPI引用完整性',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '诊断记录中EMPI不存在于主索引表的记录数'
FROM cdr_diagnosis d
WHERE NOT EXISTS (SELECT 1 FROM cdr_patient_master pm WHERE pm.empi = d.empi);

INSERT INTO cdr_quality_check_results (check_category, check_item, check_result, affected_count, details)
SELECT
    '完整性',
    '检验报告与申请单关联完整性',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '检验报告没有对应申请单的记录数'
FROM cdr_lab_report lr
WHERE NOT EXISTS (SELECT 1 FROM cdr_lab_order lo WHERE lo.order_id = lr.order_id);

INSERT INTO cdr_quality_check_results (check_category, check_item, check_result, affected_count, details)
SELECT
    '完整性',
    '检验结果与报告关联完整性',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '检验结果没有对应报告的记录数'
FROM cdr_lab_result lres
WHERE NOT EXISTS (SELECT 1 FROM cdr_lab_report lr WHERE lr.id = lres.report_id);

-- ============================================================================
-- 2. 一致性检查
-- ============================================================================

\echo '2. 一致性检查...';

-- 2.1 患者基本信息一致性
INSERT INTO cdr_quality_check_results (check_category, check_item, check_result, affected_count, details)
SELECT
    '一致性',
    '患者姓名不一致',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    'CDR主索引与诊断记录中姓名不一致的患者数'
FROM cdr_patient_master pm
JOIN cdr_diagnosis d ON d.empi = pm.empi
WHERE pm.name != (SELECT pm2.name FROM cdr_patient_master pm2 WHERE pm2.empi = d.empi LIMIT 1);

-- 2.2 时间顺序一致性
INSERT INTO cdr_quality_check_results (check_category, check_item, check_result, affected_count, details)
SELECT
    '一致性',
    '检验报告早于申请单',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '检验报告日期早于申请单日期的记录数'
FROM cdr_lab_order lo
JOIN cdr_lab_report lr ON lr.order_id = lo.order_id
WHERE lr.report_date < lo.order_date;

INSERT INTO cdr_quality_check_results (check_category, check_item, check_result, affected_count, details)
SELECT
    '一致性',
    '出院早于入院',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '出院日期早于入院日期的住院记录数'
FROM cdr_inpatient_visit
WHERE discharge_date IS NOT NULL AND discharge_date < admission_date;

-- 2.3 数值一致性
INSERT INTO cdr_quality_check_results (check_category, check_item, check_result, affected_count, details)
SELECT
    '一致性',
    '处方明细金额汇总一致性',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '处方明细金额汇总与处方总金额不一致的处方数'
FROM cdr_prescription p
JOIN (
    SELECT prescription_id, SUM(amount) AS items_total
    FROM cdr_prescription_item
    GROUP BY prescription_id
) pi ON pi.prescription_id = p.id
WHERE ABS(p.total_amount - pi.items_total) > 0.01;

-- 2.4 状态一致性
INSERT INTO cdr_quality_check_results (check_category, check_item, check_result, affected_count, details)
SELECT
    '一致性',
    '已审核报告无审核人',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '状态为final但无审核人的报告数'
FROM cdr_lab_report
WHERE report_status = 'final' AND (reviewer_id IS NULL OR reviewer_name IS NULL);

-- ============================================================================
-- 3. 准确性检查
-- ============================================================================

\echo '3. 准确性检查...';

-- 3.1 ICD-10代码格式
INSERT INTO cdr_quality_check_results (check_category, check_item, check_result, affected_count, details)
SELECT
    '准确性',
    'ICD-10代码格式',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '不符合ICD-10格式的诊断代码数'
FROM cdr_diagnosis
WHERE diagnosis_code IS NOT NULL
  AND diagnosis_code !~ '^[A-Z][0-9](\.[0-9X])?$'
  AND diagnosis_code !~ '^[0-9]{3}\.[0-9]$';

-- 3.2 身份证号格式
INSERT INTO cdr_quality_check_results (check_category, check_item, check_result, affected_count, details)
SELECT
    '准确性',
    '身份证号格式',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '不符合18位身份证格式的记录数'
FROM cdr_patient_master
WHERE id_card IS NOT NULL
  AND id_card !~ '^[1-9][0-9]{16}[0-9Xx]$';

-- 3.3 手机号格式
INSERT INTO cdr_quality_check_results (check_category, check_item, check_result, affected_count, details)
SELECT
    '准确性',
    '手机号格式',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '不符合中国大陆手机号格式的记录数'
FROM cdr_patient_master
WHERE phone IS NOT NULL
  AND phone !~ '^1[3-9][0-9]{9}$';

-- 3.4 日期合理性
INSERT INTO cdr_quality_check_results (check_category, check_item, check_result, affected_count, details)
SELECT
    '准确性',
    '出生日期合理性',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '出生日期不合理（未来或超过150岁）的记录数'
FROM cdr_patient_master
WHERE birth_date > CURRENT_DATE
   OR birth_date < CURRENT_DATE - INTERVAL '150 years';

INSERT INTO cdr_quality_check_results (check_category, check_item, check_result, affected_count, details)
SELECT
    '准确性',
    '就诊日期合理性',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '就诊日期不合理的记录数'
FROM cdr_outpatient_visit
WHERE visit_date > CURRENT_DATE
   OR visit_date < CURRENT_DATE - INTERVAL '20 years';

-- 3.5 数值范围合理性
INSERT INTO cdr_quality_check_results (check_category, check_item, check_result, affected_count, details)
SELECT
    '准确性',
    '检验结果数值范围',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '明显异常的检验结果数'
FROM cdr_lab_result
WHERE result_value ~ '^[0-9]+\.?[0-9]*$'
  AND CAST(result_value AS NUMERIC) < 0
  AND item_code NOT IN ('ALB', 'GLOB', 'A/G');

INSERT INTO cdr_quality_check_results (check_category, check_item, check_result, affected_count, details)
SELECT
    '准确性',
    '处方金额合理性',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '处方总金额异常（负数或超过10万）的记录数'
FROM cdr_prescription
WHERE total_amount < 0 OR total_amount > 100000;

-- ============================================================================
-- 4. 唯一性检查
-- ============================================================================

\echo '4. 唯一性检查...';

-- 4.1 EMPI唯一性
INSERT INTO cdr_quality_check_results (check_category, check_item, check_result, affected_count, details)
SELECT
    '唯一性',
    'EMPI唯一性',
    CASE WHEN COUNT(*) - COUNT(DISTINCT empi) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*) - COUNT(DISTINCT empi),
    '重复的EMPI数量'
FROM cdr_patient_master;

-- 4.2 报告ID唯一性
INSERT INTO cdr_quality_check_results (check_category, check_item, check_result, affected_count, details)
SELECT
    '唯一性',
    '检验报告ID唯一性',
    CASE WHEN COUNT(*) - COUNT(DISTINCT report_id) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*) - COUNT(DISTINCT report_id),
    '重复的报告ID数量'
FROM cdr_lab_report;

-- 4.3 就诊ID唯一性
INSERT INTO cdr_quality_check_results (check_category, check_item, check_result, affected_count, details)
SELECT
    '唯一性',
    '门诊就诊ID唯一性',
    CASE WHEN COUNT(*) - COUNT(DISTINCT visit_id) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*) - COUNT(DISTINCT visit_id),
    '重复的就诊ID数量'
FROM cdr_outpatient_visit;

-- 4.4 处方ID唯一性
INSERT INTO cdr_quality_check_results (check_category, check_item, check_result, affected_count, details)
SELECT
    '唯一性',
    '处方ID唯一性',
    CASE WHEN COUNT(*) - COUNT(DISTINCT prescription_id) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*) - COUNT(DISTINCT prescription_id),
    '重复的处方ID数量'
FROM cdr_prescription;

-- ============================================================================
-- 5. 业务规则验证
-- ============================================================================

\echo '5. 业务规则验证...';

-- 5.1 检验申请单数量合理性
INSERT INTO cdr_quality_check_results (check_category, check_item, check_result, affected_count, details)
SELECT
    '业务规则',
    '单患者每日检验申请单数量',
    CASE WHEN MAX(order_count) <= 10 THEN '通过' ELSE '警告' END,
    COUNT(*),
    '单日检验申请单超过10单的患者数'
FROM (
    SELECT empi, order_date::DATE, COUNT(*) AS order_count
    FROM cdr_lab_order
    GROUP BY empi, order_date::DATE
) t
WHERE order_count > 10;

-- 5.2 处方药品数量合理性
INSERT INTO cdr_quality_check_results (check_category, check_item, check_result, affected_count, details)
SELECT
    '业务规则',
    '单张处方药品数量',
    CASE WHEN MAX(item_count) <= 10 THEN '通过' ELSE '警告' END,
    COUNT(*),
    '单张处方药品数超过10种的处方数'
FROM (
    SELECT prescription_id, COUNT(*) AS item_count
    FROM cdr_prescription_item
    GROUP BY prescription_id
) t
WHERE item_count > 10;

-- 5.3 住院天数合理性
INSERT INTO cdr_quality_check_results (check_category, check_item, check_result, affected_count, details)
SELECT
    '业务规则',
    '住院天数合理性',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '警告' END,
    COUNT(*),
    '住院天数超过365天的记录数'
FROM cdr_inpatient_visit
WHERE discharge_date IS NOT NULL
  AND DATEDIFF(discharge_date, admission_date) > 365;

-- 5.4 慢病患者随访间隔
INSERT INTO cdr_quality_check_results (check_category, check_item, check_result, affected_count, details)
SELECT
    '业务规则',
    '糖尿病患者检验频率',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '警告' END,
    COUNT(*),
    '糖尿病患者超过180天未检测血糖的患者数'
FROM (
    SELECT DISTINCT lr.empi, MAX(lr.report_date) AS last_test
    FROM cdr_lab_report lr
    JOIN cdr_lab_result lres ON lres.report_id = lr.id
    WHERE lres.item_code IN ('GLU', 'HBA1C')
    GROUP BY lr.empi
) t
WHERE last_test < CURRENT_DATE - INTERVAL '180 days';

-- ============================================================================
-- 6. 数据覆盖度检查
-- ============================================================================

\echo '6. 数据覆盖度检查...';

-- 6.1 患者数据覆盖度
INSERT INTO cdr_quality_check_results (check_category, check_item, check_result, affected_count, details)
SELECT
    '覆盖度',
    '患者CDR数据覆盖度',
    CASE
        WHEN patient_count > 0 THEN (coverage_percentage::TEXT || '%')
        ELSE '无数据'
    END,
    patient_count,
    '有CDR记录的患者数及比例'
FROM (
    SELECT
        COUNT(DISTINCT empi) AS patient_count,
        ROUND(100.0 * COUNT(DISTINCT empi) / NULLIF((SELECT COUNT(*) FROM cdr_patient_master), 0), 2) AS coverage_percentage
    FROM cdr_diagnosis
) t;

-- 6.2 表间数据关联度
INSERT INTO cdr_quality_check_results (check_category, check_item, check_result, affected_count, details)
SELECT
    '覆盖度',
    '检验报告结果关联度',
    CASE
        WHEN report_count > 0 THEN (coverage_percentage::TEXT || '%')
        ELSE '无数据'
    END,
    report_count,
    '有检验结果的报告数及比例'
FROM (
    SELECT
        COUNT(*) AS report_count,
        ROUND(100.0 * COUNT(DISTINCT report_id) / NULLIF((SELECT COUNT(*) FROM cdr_lab_report), 0), 2) AS coverage_percentage
    FROM cdr_lab_result
) t;

-- ============================================================================
-- 7. 数据质量评分
-- ============================================================================

\echo '7. 计算数据质量评分...';

WITH quality_checks AS (
    SELECT
        check_category,
        COUNT(*) AS total_checks,
        SUM(CASE WHEN check_result = '通过' THEN 1 ELSE 0 END) AS passed_checks
    FROM cdr_quality_check_results
    GROUP BY check_category
),
category_scores AS (
    SELECT
        check_category,
        ROUND(100.0 * passed_checks / NULLIF(total_checks, 0), 2) AS category_score
    FROM quality_checks
)
SELECT
    '数据质量评分' AS summary,
    ROUND(AVG(category_score), 2) AS overall_score,
    STRING_AGG(check_category || '=' || category_score || '%', ', ') AS category_scores
FROM category_scores;

-- ============================================================================
-- 8. 输出检查结果
-- ============================================================================

\echo '================================================'
\echo 'CDR 数据质量检查结果'
\echo '================================================';

SELECT
    check_category AS "检查类别",
    check_item AS "检查项",
    check_result AS "结果",
    affected_count AS "影响数量",
    details AS "详情"
FROM cdr_quality_check_results
ORDER BY check_category, check_item;

-- 汇总统计
SELECT
    check_category AS "类别",
    COUNT(*) AS "检查项数",
    SUM(CASE WHEN check_result = '通过' THEN 1 ELSE 0 END) AS "通过",
    SUM(CASE WHEN check_result = '失败' THEN 1 ELSE 0 END) AS "失败",
    SUM(CASE WHEN check_result = '警告' THEN 1 ELSE 0 END) AS "警告"
FROM cdr_quality_check_results
GROUP BY check_category
ORDER BY check_category;

\echo '================================================'
\echo 'CDR 数据质量检查完成'
\echo '================================================'
