-- ============================================================================
-- CDR 测试数据生成脚本 - 增强版
-- 说明: 生成更完整、更真实的CDR测试数据
-- 依赖: 需要先执行患者基础数据生成脚本
-- ============================================================================

\echo '================================================'
\echo 'CDR 测试数据生成开始'
\echo '================================================'

-- 设置随机种子以获得可重复的测试数据
SELECT setseed(0.5);

-- ============================================================================
-- 1. 扩展CDR患者主索引数据
-- ============================================================================

\echo '1. 生成CDR患者主索引数据...'

-- 清空现有测试数据（可选）
-- TRUNCATE TABLE cdr_patient_master CASCADE;

INSERT INTO cdr_patient_master (empi, name, gender, birth_date, id_card, phone, address, source_system, created_at)
SELECT
    p.empi_id,
    p.name,
    p.gender,
    p.birth_date,
    p.id_card,
    p.phone,
    COALESCE(p.address, '北京市海淀区') AS address,
    'HIS' AS source_system,
    p.created_at
FROM patients p
WHERE p.empi_id IS NOT NULL
ON CONFLICT (empi) DO NOTHING;

SELECT 'CDR患者主索引: ' || COUNT(*) || ' 条记录' AS result FROM cdr_patient_master;

-- ============================================================================
-- 2. 生成诊断数据（ICD-10编码）
-- ============================================================================

\echo '2. 生成诊断数据...'

-- 先插入一些常用的ICD-10诊断数据
INSERT INTO cdr_diagnosis (empi, visit_id, visit_type, visit_date, dept_code, dept_name, doctor_id, doctor_name, diagnosis_type, diagnosis_code, diagnosis_name, diagnosis_date, created_at)
SELECT
    p.empi_id,
    'DX' || LPAD(ROW_NUMBER() OVER (PARTITION BY p.empi_id ORDER BY (SELECT random()))::TEXT, 8, '0') AS visit_id,
    (ARRAY['outpatient', 'inpatient'])[FLOOR(RANDOM() * 2)] AS visit_type,
    (CURRENT_DATE - (FLOOR(RANDOM() * 730) + 1) * INTERVAL '1 day')::DATE AS visit_date,
    dd.dept_code,
    dd.dept_name,
    ds.staff_code,
    ds.staff_name,
    CASE
        WHEN FLOOR(RANDOM() * 10) = 0 THEN 'main'
        ELSE 'secondary'
    END AS diagnosis_type,
    icd.code AS diagnosis_code,
    icd.name AS diagnosis_name,
    (CURRENT_DATE - (FLOOR(RANDOM() * 730) + 1) * INTERVAL '1 day')::DATE AS diagnosis_date,
    CURRENT_TIMESTAMP - (FLOOR(RANDOM() * 365) * INTERVAL '1 day') AS created_at
FROM (
    SELECT empi_id FROM patients WHERE empi_id IS NOT NULL LIMIT 1000
) p
CROSS JOIN LATERAL (
    SELECT dept_code, dept_name FROM dict_department
    WHERE id IS NOT NULL
    ORDER BY RANDOM() LIMIT 1
) dd
CROSS JOIN LATERAL (
    SELECT staff_code, staff_name FROM dict_staff
    WHERE id IS NOT NULL
    ORDER BY RANDOM() LIMIT 1
) ds
CROSS JOIN LATERAL (
    SELECT code, name FROM (
        VALUES
        -- 高血压
        ('I10', '原发性高血压'),
        ('I11', '高血压性肾病'),
        ('I12', '高血压性心脏病'),
        ('I15', '继发性高血压'),
        -- 糖尿病
        ('E11', '2型糖尿病'),
        ('E12', '营养不良性糖尿病'),
        ('E14', '未特指的糖尿病'),
        ('E11.9', '2型糖尿病无并发症'),
        -- 冠心病
        ('I25', '慢性缺血性心脏病'),
        ('I25.1', '动脉粥样硬化性心脏病'),
        ('I25.10', '近期心肌梗死'),
        -- 脑血管病
        ('I63', '脑梗死'),
        ('I64', '中风'),
        ('I67', '脑动脉狭窄'),
        -- 慢阻肺
        ('J44', '慢性阻塞性肺病'),
        ('J44.1', '慢性阻塞性肺病伴有急性加重'),
        -- 慕性肾病
        ('N18', '慢性肾病'),
        ('N18.5', '慢性肾病5期'),
        -- 骨关节病
        ('M15', '骨关节病'),
        ('M16', '膝骨关节病'),
        -- 恶性肿瘤
        ('C78', '继发性恶性肿瘤'),
        ('C78.0', '肺继发性恶性肿瘤'),
        ('C78.5', '小肠继发性恶性肿瘤')
    ) AS t(code, name)
) icd
WHERE FLOOR(RANDOM() * 3) > 0; -- 每个患者有67%概率生成诊断记录

SELECT '诊断记录: ' || COUNT(*) || ' 条' AS result FROM cdr_diagnosis;

-- ============================================================================
-- 3. 生成检验申请单和报告
-- ============================================================================

\echo '3. 生成检验申请单和报告...';

-- 3.1 生成检验申请单
INSERT INTO cdr_lab_order (empi, order_id, order_no, order_date, exam_type, specimen_type, dept_code, doctor_name, status, created_at)
SELECT
    p.empi_id,
    'LO' || LPAD(ROW_NUMBER() OVER ()::TEXT, 10, '0') AS order_id,
    'LAB' || LPAD(ROW_NUMBER() OVER ()::TEXT, 12, '0') AS order_no,
    CURRENT_TIMESTAMP - (FLOOR(RANDOM() * 365) * INTERVAL '1 day') AS order_date,
    (ARRAY['血常规', '生化全项', '肝功能', '肾功能', '血脂四项', '血糖测定', '糖化血红蛋白', '甲状腺功能', '凝血功能', '尿常规'])[FLOOR(RANDOM() * 10)] AS exam_type,
    (ARRAY['静脉血', '动脉血', '尿液', '粪便', '全血'])[FLOOR(RANDOM() * 5)] AS specimen_type,
    dd.dept_code,
    ds.staff_name,
    (ARRAY['pending', 'completed', 'cancelled'])[CASE WHEN RANDOM() > 0.1 THEN 1 ELSE 0 END] AS status,
    CURRENT_TIMESTAMP - (FLOOR(RANDOM() * 365) * INTERVAL '1 day') AS created_at
FROM (
    SELECT empi_id FROM patients WHERE empi_id IS NOT NULL LIMIT 800
) p
CROSS JOIN LATERAL (
    SELECT dept_code, dept_name FROM dict_department
    WHERE id IS NOT NULL
    ORDER BY RANDOM() LIMIT 1
) dd
CROSS JOIN LATERAL (
    SELECT staff_name FROM dict_staff
    WHERE id IS NOT NULL
    ORDER BY RANDOM() LIMIT 1
) ds
CROSS JOIN generate_series(1, CASE WHEN RANDOM() > 0.3 THEN 2 ELSE 1 END) AS repeat_factor
ON CONFLICT (order_id) DO NOTHING;

SELECT '检验申请单: ' || COUNT(*) || ' 条' AS result FROM cdr_lab_order;

-- 3.2 生成检验报告
INSERT INTO cdr_lab_report (empi, order_id, order_no, order_date, exam_type, specimen_type, report_id, report_no, report_date, report_status, reporter_id, reporter_name, reviewer_id, reviewer_name, review_time, created_at)
SELECT
    lo.empi,
    lo.order_id,
    lo.order_no,
    lo.order_date,
    lo.exam_type,
    lo.specimen_type,
    'LR' || LPAD(ROW_NUMBER() OVER ()::TEXT, 10, '0') AS report_id,
    'RPT' || LPAD(ROW_NUMBER() OVER ()::TEXT, 12, '0') AS report_no,
    lo.order_date + (FLOOR(RANDOM() * 48) + 1) * INTERVAL '1 hour' AS report_date,
    (ARRAY['preliminary', 'final'])[CASE WHEN RANDOM() > 0.2 THEN 1 ELSE 0 END] AS report_status,
    ds1.staff_code AS reporter_id,
    ds1.staff_name AS reporter_name,
    ds2.staff_code AS reviewer_id,
    ds2.staff_name AS reviewer_name,
    lo.order_date + (FLOOR(RANDOM() * 48) + 1) * INTERVAL '1 hour' + INTERVAL '30 minutes' AS review_time,
    lo.created_at
FROM cdr_lab_order lo
CROSS JOIN LATERAL (
    SELECT staff_code, staff_name FROM dict_staff
    WHERE id IS NOT NULL
    ORDER BY RANDOM() LIMIT 1
) ds1
CROSS JOIN LATERAL (
    SELECT staff_code, staff_name FROM dict_staff
    WHERE id IS NOT NULL
    ORDER BY RANDOM() LIMIT 1
) ds2
WHERE lo.status = 'completed'
ON CONFLICT (report_id) DO NOTHING;

SELECT '检验报告: ' || COUNT(*) || ' 条' AS result FROM cdr_lab_report;

-- 3.3 生成检验结果明细
INSERT INTO cdr_lab_result (report_id, item_code, item_name, result_value, result_unit, reference_range, abnormal_flag, result_indicator, created_at)
SELECT
    lr.id AS report_id,
    item.item_code,
    item.item_name,
    ROUND((item.min_val + RANDOM() * (item.max_val - item.min_val))::NUMERIC, 2)::TEXT AS result_value,
    item.unit,
    item.reference_range,
    CASE
        WHEN RANDOM() > 0.75 THEN (ARRAY['H', 'L', 'HH', 'LL'])[FLOOR(RANDOM() * 4)]
        ELSE 'N'
    END AS abnormal_flag,
    CASE
        WHEN RANDOM() > 0.75 THEN (ARRAY['↑', '↓', '↑↑', '↓↓'])[FLOOR(RANDOM() * 4)]
        ELSE ''
    END AS result_indicator,
    lr.created_at
FROM cdr_lab_report lr
CROSS JOIN (
    SELECT * FROM (VALUES
        ('WBC', '白细胞计数', '10^9/L', '3.5-9.5', 2.0, 20.0),
        ('RBC', '红细胞计数', '10^12/L', '4.0-5.5', 2.5, 7.0),
        ('HGB', '血红蛋白', 'g/L', '120-160', 60, 200),
        ('HCT', '红细胞压积', '%', '35-50', 20, 60),
        ('PLT', '血小板计数', '10^9/L', '100-300', 50, 500),
        ('NEUT%', '中性粒细胞%', '%', '40-75', 20, 95),
        ('LYM%', '淋巴细胞%', '%', '20-50', 10, 70),
        ('GLU', '空腹血糖', 'mmol/L', '3.9-6.1', 2.0, 20.0),
        ('HBA1C', '糖化血红蛋白', '%', '4.0-6.0', 3.0, 12.0),
        ('TC', '总胆固醇', 'mmol/L', '3.0-5.7', 2.0, 10.0),
        ('TG', '甘油三酯', 'mmol/L', '0.5-1.7', 0.3, 5.0),
        ('HDL-C', '高密度脂蛋白胆固醇', 'mmol/L', '1.0-1.9', 0.5, 3.0),
        ('LDL-C', '低密度脂蛋白胆固醇', 'mmol/L', '0-3.4', 0.5, 6.0),
        ('ALT', '谷丙转氨酶', 'U/L', '0-40', 5, 200),
        ('AST', '谷草转氨酶', 'U/L', '0-40', 5, 200),
        ('TBIL', '总胆红素', 'μmol/L', '5-21', 5, 100),
        ('DBIL', '直接胆红素', 'μmol/L', '0-7', 0, 20),
        ('CREA', '肌酐', 'μmol/L', '44-133', 30, 500),
        ('BUN', '尿素氮', 'mmol/L', '2.9-8.2', 1.0, 20.0),
        ('UA', '尿酸', 'μmol/L', '150-420', 100, 800),
        ('K', '钾', 'mmol/L', '3.5-5.5', 2.5, 7.0),
        ('NA', '钠', 'mmol/L', '135-145', 120, 160),
        ('CL', '氯', 'mmol/L', '96-108', 85, 120),
        ('TSH', '促甲状腺激素', 'mIU/L', '0.3-5.0', 0.1, 20.0),
        ('FT3', '游离三碘甲状腺原氨酸', 'pmol/L', '3.5-6.5', 1.0, 15.0),
        ('FT4', '游离甲状腺素', 'pmol/L', '10.0-22.0', 5.0, 50.0),
        ('PT', '凝血酶原时间', 's', '9-13', 8, 20),
        ('APTT', '部分凝血活酶时间', 's', '25-35', 20, 60),
        ('FIB', '纤维蛋白原', 'g/L', '2.0-4.0', 1.0, 8.0)
    ) AS t(item_code, item_name, unit, reference_range, min_val, max_val)
    WHERE RANDOM() > 0.2
) AS item
WHERE lr.report_status = 'final'
ON CONFLICT DO NOTHING;

SELECT '检验结果明细: ' || COUNT(*) || ' 条' AS result FROM cdr_lab_result;

-- ============================================================================
-- 4. 生成处方和处方明细
-- ============================================================================

\echo '4. 生成处方和处方明细...';

-- 4.1 生成处方
INSERT INTO cdr_prescription (empi, prescription_id, prescription_no, prescription_date, dept_code, dept_name, doctor_id, doctor_name, total_amount, status, created_at)
SELECT
    p.empi_id,
    'RX' || LPAD(ROW_NUMBER() OVER (PARTITION BY p.empi_id ORDER BY p.created_at)::TEXT, 12, '0') AS prescription_id,
    'PRE' || LPAD(ROW_NUMBER() OVER (PARTITION BY p.empi_id ORDER BY p.created_at)::TEXT, 14, '0') AS prescription_no,
    CURRENT_TIMESTAMP - (FLOOR(RANDOM() * 365) * INTERVAL '1 day') AS prescription_date,
    dd.dept_code,
    dd.dept_name,
    ds.staff_code,
    ds.staff_name,
    0 AS total_amount, -- 稍后计算
    (ARRAY['pending', 'dispensed', 'cancelled'])[CASE WHEN RANDOM() > 0.1 THEN 1 ELSE 0 END] AS status,
    CURRENT_TIMESTAMP - (FLOOR(RANDOM() * 365) * INTERVAL '1 day') AS created_at
FROM (
    SELECT empi_id, created_at FROM patients WHERE empi_id IS NOT NULL LIMIT 600
) p
CROSS JOIN LATERAL (
    SELECT dept_code, dept_name FROM dict_department
    WHERE id IS NOT NULL
    ORDER BY RANDOM() LIMIT 1
) dd
CROSS JOIN LATERAL (
    SELECT staff_code, staff_name FROM dict_staff
    WHERE id IS NOT NULL
    ORDER BY RANDOM() LIMIT 1
) ds
CROSS JOIN generate_series(1, CASE WHEN RANDOM() > 0.5 THEN 1 ELSE 0 END) AS repeat_factor
ON CONFLICT (prescription_id) DO NOTHING;

SELECT '处方: ' || COUNT(*) || ' 条' AS result FROM cdr_prescription;

-- 4.2 生成处方明细
INSERT INTO cdr_prescription_item (prescription_id, drug_code, drug_name, specification, dosage, unit, frequency, usage_method, days, quantity, price, amount, created_at)
SELECT
    cp.id AS prescription_id,
    drug.drug_code,
    drug.drug_name,
    drug.spec,
    drug.dosage,
    drug.unit,
    drug.frequency,
    drug.usage_method,
    drug.days,
    drug.days * drug.dosage AS quantity,
    drug.price,
    drug.days * drug.dosage * drug.price AS amount,
    cp.created_at
FROM cdr_prescription cp
CROSS JOIN LATERAL (
    SELECT drug_code, drug_name, spec, dosage, unit, frequency, usage_method, days, price
    FROM (
        VALUES
        -- 降压药
        ('D001', '氨氯地平片', '5mg*28片/盒', 1, '片', 'qd', '口服', 28, 2.50),
        ('D002', '缬沙坦胶囊', '80mg*7粒/盒', 1, '粒', 'qd', '口服', 28, 3.80),
        ('D003', '硝苯地平控释片', '30mg*7片/盒', 1, '片', 'qd', '口服', 28, 3.00),
        ('D004', '美托洛尔缓释片', '47.5mg*7片/盒', 1, '片', 'qd', '口服', 28, 4.20),
        ('D005', '厄贝沙坦氢氯噻嗪片', '150mg*7片/盒', 1, '片', 'qd', '口服', 28, 4.50),
        ('D006', '非洛地平缓释片', '5mg*10片/盒', 1, '片', 'qd', '口服', 28, 3.50),
        -- 降糖药
        ('D101', '二甲双胍片', '0.5g*60片/盒', 1, '片', 'tid', '口服', 30, 0.30),
        ('D102', '格列美脲片', '2mg*30片/盒', 1, '片', 'qd', '口服', 30, 1.20),
        ('D103', '阿卡波糖片', '50mg*30片/盒', 1, '片', 'tid', '口服', 30, 2.80),
        ('D104', '西格列汀片', '100mg*7片/盒', 1, '片', 'qd', '口服', 28, 5.50),
        ('D105', '利拉鲁肽注射液', '18mg*1支/盒', 0.3, '支', 'qd', '皮下', 14, 280.00),
        -- 降脂药
        ('D201', '阿托伐他汀钙片', '20mg*7片/盒', 1, '片', 'qn', '口服', 28, 5.50),
        ('D202', '瑞舒伐他汀钙片', '10mg*7片/盒', 1, '片', 'qd', '口服', 28, 6.00),
        ('D203', '依折麦布片', '10mg*10片/盒', 1, '片', 'qd', '口服', 28, 4.80),
        -- 抗血小板药
        ('D301', '阿司匹林肠溶片', '100mg*30片/盒', 1, '片', 'qd', '口服', 30, 0.50),
        ('D302', '氯吡格雷片', '75mg*7片/盒', 1, '片', 'qd', '口服', 28, 8.00),
        ('D303', '替格瑞洛片', '90mg*14片/盒', 1, '片', 'bid', '口服', 14, 12.00),
        -- 中成药
        ('M001', '复方丹参滴丸', '270丸/瓶', 10, '丸', 'tid', '口服', 30, 25.00),
        ('M002', '通心络胶囊', '0.26g*30粒/盒', 3, '粒', 'tid', '口服', 30, 35.00),
        ('M003', '稳心颗粒', '9g*9袋/盒', 1, '袋', 'tid', '开水冲服', 27, 28.00)
    ) AS drugs(drug_code, drug_name, spec, dosage, unit, frequency, usage_method, days, price)
    WHERE RANDOM() > 0.4
    LIMIT FLOOR(RANDOM() * 5) + 1
) drug
WHERE cp.status = 'dispensed'
ON CONFLICT DO NOTHING;

-- 更新处方总额
UPDATE cdr_prescription p
SET total_amount = (
    SELECT COALESCE(SUM(pi.amount), 0)
    FROM cdr_prescription_item pi
    WHERE pi.prescription_id = p.id
)
WHERE p.status = 'dispensed';

SELECT '处方明细: ' || COUNT(*) || ' 条' AS result FROM cdr_prescription_item;

-- ============================================================================
-- 5. 生成检查申请单和报告
-- ============================================================================

\echo '5. 生成检查申请单和报告...';

-- 5.1 生成检查申请单
INSERT INTO cdr_exam_order (empi, order_id, order_no, order_date, exam_type, exam_part, dept_code, doctor_name, status, created_at)
SELECT
    p.empi_id,
    'EO' || LPAD(ROW_NUMBER() OVER ()::TEXT, 10, '0') AS order_id,
    'EXAM' || LPAD(ROW_NUMBER() OVER ()::TEXT, 12, '0') AS order_no,
    CURRENT_TIMESTAMP - (FLOOR(RANDOM() * 365) * INTERVAL '1 day') AS order_date,
    exam_types.type_name AS exam_type,
    exam_parts.part_name AS exam_part,
    dd.dept_code,
    ds.staff_name,
    (ARRAY['pending', 'completed', 'cancelled'])[CASE WHEN RANDOM() > 0.15 THEN 1 ELSE 0 END] AS status,
    CURRENT_TIMESTAMP - (FLOOR(RANDOM() * 365) * INTERVAL '1 day') AS created_at
FROM (
    SELECT empi_id FROM patients WHERE empi_id IS NOT NULL LIMIT 500
) p
CROSS JOIN LATERAL (
    SELECT dept_code, dept_name FROM dict_department
    WHERE id IS NOT NULL
    ORDER BY RANDOM() LIMIT 1
) dd
CROSS JOIN LATERAL (
    SELECT staff_name FROM dict_staff
    WHERE id IS NOT NULL
    ORDER BY RANDOM() LIMIT 1
) ds
CROSS JOIN (
    SELECT type_name FROM (VALUES
        'CT', 'MRI', 'DR', '超声', '心电图', '超声心动图', '骨密度', '肺功能', '胃肠镜', '支气管镜'
    ) AS t(type_name)
    ORDER BY RANDOM() LIMIT 1
) exam_types
CROSS JOIN (
    SELECT part_name FROM (VALUES
        '头部', '颈部', '胸部', '腹部', '心脏', '脊柱', '四肢', '关节', '甲状腺', '乳腺'
    ) AS t(part_name)
    ORDER BY RANDOM() LIMIT 1
) exam_parts
WHERE FLOOR(RANDOM() * 2) > 0
ON CONFLICT (order_id) DO NOTHING;

SELECT '检查申请单: ' || COUNT(*) || ' 条' AS result FROM cdr_exam_order;

-- 5.2 生成检查报告
INSERT INTO cdr_exam_report (empi, order_id, order_no, exam_date, exam_type, exam_part, report_id, report_no, report_date, report_status, report_text, conclusion, reporter_id, reporter_name, reviewer_id, reviewer_name, image_urls, created_at)
SELECT
    eo.empi,
    eo.order_id,
    eo.order_no,
    eo.order_date AS exam_date,
    eo.exam_type,
    eo.exam_part,
    'ER' || LPAD(ROW_NUMBER() OVER ()::TEXT, 10, '0') AS report_id,
    'RPT' || LPAD(ROW_NUMBER() OVER ()::TEXT, 12, '0') AS report_no,
    eo.order_date + (FLOOR(RANDOM() * 72) + 1) * INTERVAL '1 hour' AS report_date,
    (ARRAY['preliminary', 'final'])[CASE WHEN RANDOM() > 0.3 THEN 1 ELSE 0 END] AS report_status,
    CASE eo.exam_type
        WHEN 'CT' THEN 'CT平扫显示' || eo.exam_part || '结构清晰，未见明显异常密度影。骨窗观察骨质结构完整。'
        WHEN 'MRI' THEN 'MRI显示' || eo.exam_part || '信号强度正常，未见明显异常信号。'
        WHEN '超声' THEN '超声检查' || eo.exam_part || '，形态大小正常，内部回声均匀。'
        WHEN '心电图' THEN '窦性心律，心率' || (60 + FLOOR(RANDOM() * 40)) || '次/分，各导联QRS波群形态正常。'
        WHEN 'DR' THEN 'DR显示' || eo.exam_part || '骨纹理清晰，骨质结构完整，未见骨折征象。'
        ELSE '图像质量良好，' || eo.exam_part || '显示清晰。'
    END AS report_text,
    (ARRAY['未见明显异常', '轻度异常，建议随访', '异常，建议进一步检查', '较前无明显变化', '较前有所改善'])[FLOOR(RANDOM() * 5)] AS conclusion,
    ds.staff_code AS reporter_id,
    ds.staff_name AS reporter_name,
    ds.staff_code AS reviewer_id,
    ds.staff_name AS reviewer_name,
    NULL AS image_urls,
    eo.created_at
FROM cdr_exam_order eo
CROSS JOIN LATERAL (
    SELECT staff_code, staff_name FROM dict_staff
    WHERE id IS NOT NULL
    ORDER BY RANDOM() LIMIT 1
) ds
WHERE eo.status = 'completed'
ON CONFLICT (report_id) DO NOTHING;

SELECT '检查报告: ' || COUNT(*) || ' 条' AS result FROM cdr_exam_report;

-- ============================================================================
-- 6. 生成住院记录
-- ============================================================================

\echo '6. 生成住院记录...';

INSERT INTO cdr_inpatient_visit (empi, visit_id, admission_date, discharge_date, dept_code, dept_name, ward_name, bed_no, admission_diagnosis, discharge_diagnosis, discharge_type, total_cost, attending_doctor, created_at)
SELECT
    p.empi_id,
    'IN' || LPAD(ROW_NUMBER() OVER (PARTITION BY p.empi_id ORDER BY p.created_at)::TEXT, 12, '0') AS visit_id,
    CURRENT_TIMESTAMP - (FLOOR(RANDOM() * 365) + 1) * INTERVAL '1 day' AS admission_date,
    CASE
        WHEN RANDOM() > 0.8 THEN CURRENT_TIMESTAMP - (FLOOR(RANDOM() * 365) + 1) * INTERVAL '1 day' + (FLOOR(RANDOM() * 30) + 1) * INTERVAL '1 day'
        ELSE NULL
    END AS discharge_date,
    dd.dept_code,
    dd.dept_name,
    (ARRAY['心内科病区', '内分泌科病区', '神经内科病区', '呼吸科病区', '消化科病区', '综合病区', 'ICU', 'CCU'])[FLOOR(RANDOM() * 8)] AS ward_name,
    (FLOOR(RANDOM() * 50) + 1)::TEXT || '床' AS bed_no,
    dt.name AS admission_diagnosis,
    CASE WHEN RANDOM() > 0.5 THEN dt.name ELSE '好转出院' END AS discharge_diagnosis,
    CASE
        WHEN discharge_date IS NULL THEN NULL
        ELSE (ARRAY['cured', 'improved', 'unchanged', 'transfer', 'auto'])[FLOOR(RANDOM() * 5)]
    END AS discharge_type,
    ROUND((FLOOR(RANDOM() * 30) + 3) * 1000 * (1 + RANDOM() * 2)::NUMERIC, 2) AS total_cost,
    ds.staff_name AS attending_doctor,
    CURRENT_TIMESTAMP - (FLOOR(RANDOM() * 365) * INTERVAL '1 day') AS created_at
FROM (
    SELECT empi_id, created_at FROM patients WHERE empi_id IS NOT NULL LIMIT 300
) p
CROSS JOIN LATERAL (
    SELECT dept_code, dept_name FROM dict_department
    WHERE id IS NOT NULL
    ORDER BY RANDOM() LIMIT 1
) dd
CROSS JOIN LATERAL (
    SELECT staff_name FROM dict_staff
    WHERE id IS NOT NULL
    ORDER BY RANDOM() LIMIT 1
) ds
CROSS JOIN LATERAL (
    SELECT name FROM disease_types
    WHERE id IS NOT NULL
    ORDER BY RANDOM() LIMIT 1
) dt
WHERE FLOOR(RANDOM() * 3) > 0
ON CONFLICT (visit_id) DO NOTHING;

SELECT '住院记录: ' || COUNT(*) || ' 条' AS result FROM cdr_inpatient_visit;

-- ============================================================================
-- 7. 生成门诊记录
-- ============================================================================

\echo '7. 生成门诊记录...';

INSERT INTO cdr_outpatient_visit (empi, visit_id, visit_date, dept_code, dept_name, doctor_name, chief_complaint, diagnosis, treatment_plan, total_cost, created_at)
SELECT
    p.empi_id,
    'OUT' || LPAD(ROW_NUMBER() OVER (PARTITION BY p.empi_id ORDER BY p.created_at)::TEXT, 12, '0') AS visit_id,
    CURRENT_TIMESTAMP - (FLOOR(RANDOM() * 365) + 1) * INTERVAL '1 day' AS visit_date,
    dd.dept_code,
    dd.dept_name,
    ds.staff_name,
    (ARRAY['头晕3天', '胸闷1周', '血糖控制不佳', '血压偏高', '咳嗽咳痰1周', '腹痛2天', '腰痛半月', '乏力1月', '体检发现异常', '定期复查', '睡眠障碍', '食欲不振', '双下肢水肿1周', '心悸3天', '气短1周'])[FLOOR(RANDOM() * 15)] AS chief_complaint,
    dt.name AS diagnosis,
    (ARRAY['完善相关检查', '调整用药方案', '定期随访', '建议住院治疗', '专科就诊', '注意休息', '低盐低脂饮食', '规律服药', '适量运动', '戒烟限酒', '监测血糖血压', '控制饮食', '保持心情舒畅', '避免劳累', '定期复查'])[FLOOR(RANDOM() * 5) + 1] AS treatment_plan,
    ROUND((50 + FLOOR(RANDOM() * 500))::NUMERIC, 2) AS total_cost,
    CURRENT_TIMESTAMP - (FLOOR(RANDOM() * 365) * INTERVAL '1 day') AS created_at
FROM (
    SELECT empi_id, created_at FROM patients WHERE empi_id IS NOT NULL LIMIT 700
) p
CROSS JOIN LATERAL (
    SELECT dept_code, dept_name FROM dict_department
    WHERE id IS NOT NULL
    ORDER BY RANDOM() LIMIT 1
) dd
CROSS JOIN LATERAL (
    SELECT staff_name FROM dict_staff
    WHERE id IS NOT NULL
    ORDER BY RANDOM() LIMIT 1
) ds
CROSS JOIN LATERAL (
    SELECT name FROM disease_types
    WHERE id IS NOT NULL
    ORDER BY RANDOM() LIMIT 1
) dt
WHERE FLOOR(RANDOM() * 2) > 0
ON CONFLICT (visit_id) DO NOTHING;

SELECT '门诊记录: ' || COUNT(*) || ' 条' AS result FROM cdr_outpatient_visit;

-- ============================================================================
-- 8. 生成健康档案关联
-- ============================================================================

\echo '8. 生成健康档案关联...';

INSERT INTO cdr_health_profile_link (empi, health_profile_id, link_type, link_status, created_at)
SELECT
    p.empi_id,
    p.id AS health_profile_id,
    'primary' AS link_type,
    'active' AS link_status,
    p.created_at
FROM patients p
WHERE p.empi_id IS NOT NULL
ON CONFLICT (empi, health_profile_id) DO NOTHING;

SELECT '健康档案关联: ' || COUNT(*) || ' 条' AS result FROM cdr_health_profile_link;

-- ============================================================================
-- 9. 生成CDR病案记录
-- ============================================================================

\echo '9. 生成CDR病案记录...';

INSERT INTO cdr_medical_record (empi, record_id, record_type, admission_date, discharge_date, dept_code, dept_name, ward_name, bed_no, main_diagnosis, other_diagnoses, operations, attending_doctor, resident_doctor, created_at)
SELECT
    iv.empi,
    'MR' || LPAD(ROW_NUMBER() OVER ()::TEXT, 12, '0') AS record_id,
    'inpatient' AS record_type,
    iv.admission_date,
    iv.discharge_date,
    iv.dept_code,
    iv.dept_name,
    iv.ward_name,
    iv.bed_no,
    iv.admission_diagnosis AS main_diagnosis,
    ARRAY[dt.name]::TEXT[] AS other_diagnoses,
    ARRAY[]::TEXT[] AS operations,
    iv.attending_doctor,
    iv.attending_doctor AS resident_doctor,
    iv.created_at
FROM cdr_inpatient_visit iv
CROSS JOIN LATERAL (
    SELECT name FROM disease_types
    WHERE id IS NOT NULL
    ORDER BY RANDOM() LIMIT 1
) dt
WHERE iv.discharge_date IS NOT NULL
ON CONFLICT (record_id) DO NOTHING;

SELECT 'CDR病案: ' || COUNT(*) || ' 条' AS result FROM cdr_medical_record;

-- ============================================================================
-- 10. 数据统计
-- ============================================================================

\echo '================================================'
\echo 'CDR 测试数据生成完成！'
\echo '================================================'

SELECT 'CDR数据统计' AS summary;
SELECT 'cdr_patient_master' AS table_name, COUNT(*) AS count FROM cdr_patient_master
UNION ALL SELECT 'cdr_diagnosis', COUNT(*) FROM cdr_diagnosis
UNION ALL SELECT 'cdr_lab_order', COUNT(*) FROM cdr_lab_order
UNION ALL SELECT 'cdr_lab_report', COUNT(*) FROM cdr_lab_report
UNION ALL SELECT 'cdr_lab_result', COUNT(*) FROM cdr_lab_result
UNION ALL SELECT 'cdr_prescription', COUNT(*) FROM cdr_prescription
UNION ALL SELECT 'cdr_prescription_item', COUNT(*) FROM cdr_prescription_item
UNION ALL SELECT 'cdr_exam_order', COUNT(*) FROM cdr_exam_order
UNION ALL SELECT 'cdr_exam_report', COUNT(*) FROM cdr_exam_report
UNION ALL SELECT 'cdr_inpatient_visit', COUNT(*) FROM cdr_inpatient_visit
UNION ALL SELECT 'cdr_outpatient_visit', COUNT(*) FROM cdr_outpatient_visit
UNION ALL SELECT 'cdr_health_profile_link', COUNT(*) FROM cdr_health_profile_link
UNION ALL SELECT 'cdr_medical_record', COUNT(*) FROM cdr_medical_record;
