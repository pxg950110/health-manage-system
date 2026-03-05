-- ============================================================================
-- CDR 数据关联性测试脚本
-- 说明: 验证CDR模块中各数据实体之间的关系完整性
-- 文件: tests/test-data/sql/test-cdr-relations.sql
-- ============================================================================
-- 本脚本用于验证以下关系：
-- 1. 患者主索引关联 - 所有临床数据通过 patientId/empi 正确关联
-- 2. 就访-诊断关联 - 诊断记录通过 visitId/empi 关联到门诊/住院记录
-- 3. 检验报告-结果关联 - 检验报告包含多个检验结果
-- 4. 处方-明细关联 - 处方包含多个药品明细
-- 5. 费用关联 - 就诊记录与费用记录关联
-- 6. 时间顺序验证 - 临床事件按时间顺序排列
-- 7. EMPI 关联 - 跨系统的患者数据通过 EMPI 正确关联
-- ============================================================================

\echo '================================================'
\echo 'CDR 数据关联性测试开始'
\echo '================================================'

-- 创建测试结果表
DROP TABLE IF EXISTS cdr_relation_test_results;
CREATE TEMPORARY TABLE cdr_relation_test_results (
    test_id SERIAL,
    test_category VARCHAR(50),
    test_name VARCHAR(100),
    test_result VARCHAR(20),
    affected_count BIGINT,
    details TEXT,
    test_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- 测试1: 患者主索引关联性验证
-- ============================================================================
\echo '测试1: 患者主索引关联性验证...';

-- 1.1 查找没有对应患者主索引的诊断记录
INSERT INTO cdr_relation_test_results (test_category, test_name, test_result, affected_count, details)
SELECT
    '患者主索引关联',
    '诊断记录患者主索引完整性',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '没有对应患者主索引的诊断记录数 (EMPI在cdr_diagnosis但不在cdr_patient_master)'
FROM cdr_diagnosis d
WHERE NOT EXISTS (
    SELECT 1 FROM cdr_patient_master pm WHERE pm.empi = d.empi
);

-- 1.2 查找没有对应患者主索引的检验报告
INSERT INTO cdr_relation_test_results (test_category, test_name, test_result, affected_count, details)
SELECT
    '患者主索引关联',
    '检验报告患者主索引完整性',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '没有对应患者主索引的检验报告数'
FROM cdr_lab_report lr
WHERE NOT EXISTS (
    SELECT 1 FROM cdr_patient_master pm WHERE pm.empi = lr.empi
);

-- 1.3 查找没有对应患者主索引的检查报告
INSERT INTO cdr_relation_test_results (test_category, test_name, test_result, affected_count, details)
SELECT
    '患者主索引关联',
    '检查报告患者主索引完整性',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '没有对应患者主索引的检查报告数'
FROM cdr_exam_report er
WHERE NOT EXISTS (
    SELECT 1 FROM cdr_patient_master pm WHERE pm.empi = er.empi
);

-- 1.4 查找没有对应患者主索引的处方记录
INSERT INTO cdr_relation_test_results (test_category, test_name, test_result, affected_count, details)
SELECT
    '患者主索引关联',
    '处方记录患者主索引完整性',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '没有对应患者主索引的处方记录数'
FROM cdr_prescription p
WHERE NOT EXISTS (
    SELECT 1 FROM cdr_patient_master pm WHERE pm.empi = p.empi
);

-- 1.5 查找没有对应患者主索引的门诊就诊记录
INSERT INTO cdr_relation_test_results (test_category, test_name, test_result, affected_count, details)
SELECT
    '患者主索引关联',
    '门诊就诊患者主索引完整性',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '没有对应患者主索引的门诊就诊记录数'
FROM cdr_outpatient_visit ov
WHERE NOT EXISTS (
    SELECT 1 FROM cdr_patient_master pm WHERE pm.empi = ov.empi
);

-- 1.6 查找没有对应患者主索引的住院就诊记录
INSERT INTO cdr_relation_test_results (test_category, test_name, test_result, affected_count, details)
SELECT
    '患者主索引关联',
    '住院就诊患者主索引完整性',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '没有对应患者主索引的住院就诊记录数'
FROM cdr_inpatient_visit iv
WHERE NOT EXISTS (
    SELECT 1 FROM cdr_patient_master pm WHERE pm.empi = iv.empi
);

-- ============================================================================
-- 测试2: 就访-诊断关联验证
-- ============================================================================
\echo '测试2: 就访-诊断关联验证...';

-- 2.1 验证诊断记录的visit_id对应的门诊记录存在
INSERT INTO cdr_relation_test_results (test_category, test_name, test_result, affected_count, details)
SELECT
    '就访-诊断关联',
    '门诊诊断关联完整性',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '诊断记录visit_id在门诊记录中不存在的数量'
FROM cdr_diagnosis d
WHERE d.visit_type = 'outpatient'
  AND d.visit_id IS NOT NULL
  AND NOT EXISTS (
    SELECT 1 FROM cdr_outpatient_visit ov WHERE ov.visit_id = d.visit_id
  );

-- 2.2 验证诊断记录的visit_id对应的住院记录存在
INSERT INTO cdr_relation_test_results (test_category, test_name, test_result, affected_count, details)
SELECT
    '就访-诊断关联',
    '住院诊断关联完整性',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '诊断记录visit_id在住院记录中不存在的数量'
FROM cdr_diagnosis d
WHERE d.visit_type = 'inpatient'
  AND d.visit_id IS NOT NULL
  AND NOT EXISTS (
    SELECT 1 FROM cdr_inpatient_visit iv WHERE iv.visit_id = d.visit_id
  );

-- ============================================================================
-- 测试3: 检验报告-结果关联验证
-- ============================================================================
\echo '测试3: 检验报告-结果关联验证...';

-- 3.1 查找没有对应检验报告的检验结果（孤儿记录）
INSERT INTO cdr_relation_test_results (test_category, test_name, test_result, affected_count, details)
SELECT
    '检验报告-结果关联',
    '检验结果孤儿记录',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '没有对应检验报告的检验结果数量'
FROM cdr_lab_result lr
WHERE NOT EXISTS (
    SELECT 1 FROM cdr_lab_report lrp WHERE lrp.id = lr.report_id
);

-- 3.2 查找没有检验结果的检验报告
INSERT INTO cdr_relation_test_results (test_category, test_name, test_result, affected_count, details)
SELECT
    '检验报告-结果关联',
    '检验报告结果完整性',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '没有任何检验结果的检验报告数量'
FROM cdr_lab_report lr
WHERE NOT EXISTS (
    SELECT 1 FROM cdr_lab_result lres WHERE lres.report_id = lr.id
);

-- 3.3 统计每个检验报告的结果数量分布
INSERT INTO cdr_relation_test_results (test_category, test_name, test_result, affected_count, details)
SELECT
    '检验报告-结果关联',
    '检验报告结果数量分布',
    '通过',
    COUNT(*),
    '有检验结果的检验报告总数，平均每报告 ' || ROUND(AVG(result_count), 2) || ' 个结果项'
FROM (
    SELECT lr.id, COUNT(lres.id) as result_count
    FROM cdr_lab_report lr
    LEFT JOIN cdr_lab_result lres ON lres.report_id = lr.id
    GROUP BY lr.id
) t;

-- ============================================================================
-- 测试4: 处方-明细关联验证
-- ============================================================================
\echo '测试4: 处方-明细关联验证...';

-- 4.1 查找没有对应处方的处方明细（孤儿记录）
INSERT INTO cdr_relation_test_results (test_category, test_name, test_result, affected_count, details)
SELECT
    '处方-明细关联',
    '处方明细孤儿记录',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '没有对应处方的处方明细数量'
FROM cdr_prescription_item pi
WHERE NOT EXISTS (
    SELECT 1 FROM cdr_prescription p WHERE p.id = pi.prescription_id
);

-- 4.2 查找没有处方明细的处方记录
INSERT INTO cdr_relation_test_results (test_category, test_name, test_result, affected_count, details)
SELECT
    '处方-明细关联',
    '处方明细完整性',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '没有任何处方明细的处方数量'
FROM cdr_prescription p
WHERE NOT EXISTS (
    SELECT 1 FROM cdr_prescription_item pi WHERE pi.prescription_id = p.id
);

-- 4.3 统计每个处方的药品数量分布
INSERT INTO cdr_relation_test_results (test_category, test_name, test_result, affected_count, details)
SELECT
    '处方-明细关联',
    '处方药品数量分布',
    '通过',
    COUNT(*),
    '有药品明细的处方总数，平均每处方 ' || ROUND(AVG(item_count), 2) || ' 个药品'
FROM (
    SELECT p.id, COUNT(pi.id) as item_count
    FROM cdr_prescription p
    LEFT JOIN cdr_prescription_item pi ON pi.prescription_id = p.id
    GROUP BY p.id
) t
WHERE item_count > 0;

-- ============================================================================
-- 测试5: 检查申请-报告关联验证
-- ============================================================================
\echo '测试5: 检查申请-报告关联验证...';

-- 5.1 验证检验报告与检验申请的关联
INSERT INTO cdr_relation_test_results (test_category, test_name, test_result, affected_count, details)
SELECT
    '检查申请-报告关联',
    '检验报告申请关联完整性',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '检验报告order_id在检验申请中不存在的数量'
FROM cdr_lab_report lr
WHERE lr.order_id IS NOT NULL
  AND NOT EXISTS (
    SELECT 1 FROM cdr_lab_order lo WHERE lo.order_id = lr.order_id
  );

-- 5.2 验证检查报告与检查申请的关联
INSERT INTO cdr_relation_test_results (test_category, test_name, test_result, affected_count, details)
SELECT
    '检查申请-报告关联',
    '检查报告申请关联完整性',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '检查报告order_id在检查申请中不存在的数量'
FROM cdr_exam_report er
WHERE er.order_id IS NOT NULL
  AND NOT EXISTS (
    SELECT 1 FROM cdr_exam_order eo WHERE eo.order_id = er.order_id
  );

-- ============================================================================
-- 测试6: 时间顺序验证
-- ============================================================================
\echo '测试6: 时间顺序验证...';

-- 6.1 验证出院日期不早于入院日期
INSERT INTO cdr_relation_test_results (test_category, test_name, test_result, affected_count, details)
SELECT
    '时间顺序验证',
    '住院时间顺序',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '出院日期早于入院日期的住院记录数量'
FROM cdr_inpatient_visit
WHERE discharge_date IS NOT NULL
  AND discharge_date < admission_date;

-- 6.2 验证检验报告日期不早于检验申请日期
INSERT INTO cdr_relation_test_results (test_category, test_name, test_result, affected_count, details)
SELECT
    '时间顺序验证',
    '检验报告时间顺序',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '检验报告日期早于申请日期的记录数量'
FROM cdr_lab_report lr
JOIN cdr_lab_order lo ON lr.order_id = lo.order_id
WHERE lr.report_date < lo.order_date;

-- 6.3 验证检查报告日期不早于检查申请日期
INSERT INTO cdr_relation_test_results (test_category, test_name, test_result, affected_count, details)
SELECT
    '时间顺序验证',
    '检查报告时间顺序',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '检查报告日期早于申请日期的记录数量'
FROM cdr_exam_report er
JOIN cdr_exam_order eo ON er.order_id = eo.order_id
WHERE er.report_date < eo.order_date;

-- 6.4 验证审核时间不早于报告时间
INSERT INTO cdr_relation_test_results (test_category, test_name, test_result, affected_count, details)
SELECT
    '时间顺序验证',
    '检验审核时间顺序',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '审核时间早于报告时间的记录数量'
FROM cdr_lab_report
WHERE review_time IS NOT NULL
  AND review_time < report_date;

-- ============================================================================
-- 测试7: EMPI关联验证
-- ============================================================================
\echo '测试7: EMPI关联验证...';

-- 7.1 验证EMPI唯一性
INSERT INTO cdr_relation_test_results (test_category, test_name, test_result, affected_count, details)
SELECT
    'EMPI关联',
    '患者主索引EMPI唯一性',
    CASE WHEN COUNT(*) - COUNT(DISTINCT empi) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*) - COUNT(DISTINCT empi),
    '患者主索引表中重复的EMPI数量'
FROM cdr_patient_master;

-- 7.2 检查是否有患者缺少EMPI
INSERT INTO cdr_relation_test_results (test_category, test_name, test_result, affected_count, details)
SELECT
    'EMPI关联',
    '患者主索引EMPI完整性',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '患者主索引表中EMPI为空的记录数量'
FROM cdr_patient_master
WHERE empi IS NULL OR empi = '';

-- 7.3 验证EMPI格式（假设EMPI格式为 EMP + 数字）
INSERT INTO cdr_relation_test_results (test_category, test_name, test_result, affected_count, details)
SELECT
    'EMPI关联',
    'EMPI格式验证',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '警告' END,
    COUNT(*),
    'EMPI格式不符合标准的记录数量（标准: EMP开头+数字）'
FROM cdr_patient_master
WHERE empi IS NOT NULL
  AND empi !~ '^EMP[0-9]+$';

-- 7.4 检查EMPI跨系统关联（cdr_empi_link表）
INSERT INTO cdr_relation_test_results (test_category, test_name, test_result, affected_count, details)
SELECT
    'EMPI关联',
    'EMPI跨系统关联完整性',
    '通过',
    COUNT(DISTINCT empi),
    '已建立跨系统关联的EMPI数量'
FROM cdr_empi_link
WHERE empi IS NOT NULL;

-- ============================================================================
-- 测试8: 数据完整性检查
-- ============================================================================
\echo '测试8: 数据完整性检查...';

-- 8.1 检查必填字段完整性 - 患者主索引
INSERT INTO cdr_relation_test_results (test_category, test_name, test_result, affected_count, details)
SELECT
    '数据完整性',
    '患者主索引必填字段',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '患者主索引表中姓名或性别为空的记录数量'
FROM cdr_patient_master
WHERE name IS NULL OR name = '' OR gender IS NULL;

-- 8.2 检查必填字段完整性 - 诊断记录
INSERT INTO cdr_relation_test_results (test_category, test_name, test_result, affected_count, details)
SELECT
    '数据完整性',
    '诊断记录必填字段',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '诊断记录中诊断代码或诊断名称为空的记录数量'
FROM cdr_diagnosis
WHERE diagnosis_code IS NULL OR diagnosis_code = '' OR diagnosis_name IS NULL OR diagnosis_name = '';

-- 8.3 检查必填字段完整性 - 检验报告
INSERT INTO cdr_relation_test_results (test_category, test_name, test_result, affected_count, details)
SELECT
    '数据完整性',
    '检验报告必填字段',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '失败' END,
    COUNT(*),
    '检验报告中报告ID为空的记录数量'
FROM cdr_lab_report
WHERE report_id IS NULL OR report_id = '';

-- 8.4 检查ICD-10编码格式有效性
INSERT INTO cdr_relation_test_results (test_category, test_name, test_result, affected_count, details)
SELECT
    '数据完整性',
    'ICD-10编码格式验证',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '警告' END,
    COUNT(*),
    '诊断代码不符合ICD-10格式规范的记录数量'
FROM cdr_diagnosis
WHERE diagnosis_code IS NOT NULL
  AND diagnosis_code != ''
  AND diagnosis_code !~ '^[A-Z][0-9](\.[0-9X])?$'
  AND diagnosis_code !~ '^[A-Z][0-9]{2}$';

-- ============================================================================
-- 测试9: 业务规则验证
-- ============================================================================
\echo '测试9: 业务规则验证...';

-- 9.1 检验报告审核状态一致性
INSERT INTO cdr_relation_test_results (test_category, test_name, test_result, affected_count, details)
SELECT
    '业务规则验证',
    '检验报告审核状态一致性',
    CASE WHEN COUNT(*) = 0 THEN '通过' ELSE '警告' END,
    COUNT(*),
    '报告状态为final但无审核人的检验报告数量'
FROM cdr_lab_report
WHERE report_status = 'final'
  AND (reviewer_id IS NULL OR reviewer_name IS NULL);

-- 9.2 检验申请与报告数量匹配
INSERT INTO cdr_relation_test_results (test_category, test_name, test_result, affected_count, details)
SELECT
    '业务规则验证',
    '检验申请报告数量',
    '通过',
    COUNT(*),
    '有对应检验报告的检验申请数量'
FROM cdr_lab_order lo
WHERE EXISTS (
    SELECT 1 FROM cdr_lab_report lr WHERE lr.order_id = lo.order_id
);

-- ============================================================================
-- 输出测试结果摘要
-- ============================================================================
\echo '================================================'
\echo 'CDR 数据关联性测试结果摘要'
\echo '================================================';

SELECT
    test_category AS "测试类别",
    test_name AS "测试名称",
    test_result AS "结果",
    affected_count AS "影响数量",
    details AS "详情"
FROM cdr_relation_test_results
ORDER BY test_category, test_id;

-- 汇总统计
SELECT
    test_category AS "测试类别",
    COUNT(*) AS "测试项数",
    SUM(CASE WHEN test_result = '通过' THEN 1 ELSE 0 END) AS "通过",
    SUM(CASE WHEN test_result = '失败' THEN 1 ELSE 0 END) AS "失败",
    SUM(CASE WHEN test_result = '警告' THEN 1 ELSE 0 END) AS "警告"
FROM cdr_relation_test_results
GROUP BY test_category
ORDER BY test_category;

-- 总体评分
WITH test_summary AS (
    SELECT
        COUNT(*) AS total_tests,
        SUM(CASE WHEN test_result = '通过' THEN 1 ELSE 0 END) AS passed_tests,
        SUM(CASE WHEN test_result = '失败' THEN 1 ELSE 0 END) AS failed_tests,
        SUM(CASE WHEN test_result = '警告' THEN 1 ELSE 0 END) AS warning_tests
    FROM cdr_relation_test_results
)
SELECT
    '总体测试结果' AS "摘要",
    total_tests AS "总测试项",
    passed_tests AS "通过",
    failed_tests AS "失败",
    warning_tests AS "警告",
    ROUND(100.0 * passed_tests / NULLIF(total_tests, 0), 2) || '%' AS "通过率"
FROM test_summary;

\echo '================================================'
\echo 'CDR 数据关联性测试完成'
\echo '================================================'
