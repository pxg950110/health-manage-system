-- CDR测试数据生成脚本 (简化版)
-- 基于现有patients表结构生成

-- 1. 生成CDR患者主索引数据
INSERT INTO cdr_patient_master (empi, name, gender, birth_date, id_card, phone, address, source_system, created_at)
SELECT
    'EMPI' || LPAD(patient_id::TEXT, 16, '0') AS empi,
    full_name AS name,
    CASE WHEN gender_code = 'M' THEN '男' ELSE '女' END AS gender,
    date_of_birth AS birth_date,
    id_number AS id_card,
    phone_number AS phone,
    COALESCE(address, '北京市') AS address,
    'HIS' AS source_system,
    created_at
FROM patients
ON CONFLICT (empi) DO NOTHING;

-- 2. 生成诊断数据
INSERT INTO cdr_diagnosis (empi, visit_id, visit_type, visit_date, dept_code, dept_name, doctor_id, doctor_name, diagnosis_type, diagnosis_code, diagnosis_name, diagnosis_date, created_at)
SELECT
    'EMPI' || LPAD(p.patient_id::TEXT, 16, '0') AS empi,
    'DX' || LPAD(ROW_NUMBER() OVER (PARTITION BY p.patient_id ORDER BY p.created_at)::TEXT, 8, '0') AS visit_id,
    'outpatient' AS visit_type,
    p.registration_date + (FLOOR(RANDOM() * 365) * INTERVAL '1 day') AS visit_date,
    'DEPT' || (FLOOR(RANDOM() * 20) + 1) AS dept_code,
    '内科' AS dept_name,
    'DOC' || (FLOOR(RANDOM() * 100) + 1) AS doctor_id,
    '张医生' AS doctor_name,
    CASE WHEN FLOOR(RANDOM() * 10) = 0 THEN 'main' ELSE 'secondary' END AS diagnosis_type,
    (ARRAY['I10', 'E11', 'I25', 'J44', 'N18'])[FLOOR(RANDOM() * 5)] AS diagnosis_code,
    (ARRAY['原发性高血压', '2型糖尿病', '冠心病', '慢阻肺', '慢性肾病'])[FLOOR(RANDOM() * 5)] AS diagnosis_name,
    p.registration_date AS diagnosis_date,
    p.created_at
FROM patients p
WHERE FLOOR(RANDOM() * 2) > 0
LIMIT 5000;

-- 3. 生成检验报告
INSERT INTO cdr_lab_report (empi, order_id, order_no, order_date, exam_type, specimen_type, report_id, report_no, report_date, report_status, reporter_id, reporter_name, created_at)
SELECT
    'EMPI' || LPAD(p.patient_id::TEXT, 16, '0') AS empi,
    'LO' || LPAD(ROW_NUMBER() OVER ()::TEXT, 10, '0') AS order_id,
    'LAB' || LPAD(ROW_NUMBER() OVER ()::TEXT, 12, '0') AS order_no,
    p.registration_date AS order_date,
    (ARRAY['血常规', '生化全项', '肝功能', '肾功能', '血脂四项'])[FLOOR(RANDOM() * 5)] AS exam_type,
    '静脉血' AS specimen_type,
    'LR' || LPAD(ROW_NUMBER() OVER ()::TEXT, 10, '0') AS report_id,
    'RPT' || LPAD(ROW_NUMBER() OVER ()::TEXT, 12, '0') AS report_no,
    p.registration_date + INTERVAL '4 hours' AS report_date,
    'final' AS report_status,
    'DOC' || (FLOOR(RANDOM() * 100) + 1) AS reporter_id,
    '检验师' AS reporter_name,
    p.created_at
FROM patients p
WHERE FLOOR(RANDOM() * 3) > 0
LIMIT 5000;

-- 4. 生成检验结果
INSERT INTO cdr_lab_result (report_id, item_code, item_name, result_value, result_unit, reference_range, abnormal_flag, result_indicator, created_at)
SELECT
    lr.id AS report_id,
    item.item_code,
    item.item_name,
    ROUND((item.min_val + RANDOM() * (item.max_val - item.min_val))::NUMERIC, 2)::TEXT AS result_value,
    item.unit,
    item.reference_range,
    CASE WHEN RANDOM() > 0.75 THEN (ARRAY['H', 'L', 'HH', 'LL'])[FLOOR(RANDOM() * 4)] ELSE 'N' END AS abnormal_flag,
    CASE WHEN RANDOM() > 0.75 THEN (ARRAY['↑', '↓', '↑↑', '↓↓'])[FLOOR(RANDOM() * 4)] ELSE '' END AS result_indicator,
    lr.created_at
FROM cdr_lab_report lr
CROSS JOIN (VALUES
    ('WBC', '白细胞', '10^9/L', '3.5-9.5', 2.0, 20.0),
    ('RBC', '红细胞', '10^12/L', '4.0-5.5', 2.5, 7.0),
    ('HGB', '血红蛋白', 'g/L', '120-160', 60, 200),
    ('GLU', '空腹血糖', 'mmol/L', '3.9-6.1', 2.0, 15.0),
    ('ALT', '谷丙转氨酶', 'U/L', '0-40', 5, 200)
) AS item(item_code, item_name, unit, reference_range, min_val, max_val)
WHERE RANDOM() > 0.3
LIMIT 30000;

-- 5. 生成处方数据
INSERT INTO cdr_prescription (empi, prescription_id, prescription_no, prescription_date, dept_code, dept_name, doctor_id, doctor_name, total_amount, status, created_at)
SELECT
    'EMPI' || LPAD(p.patient_id::TEXT, 16, '0') AS empi,
    'RX' || LPAD(ROW_NUMBER() OVER (PARTITION BY p.patient_id ORDER BY p.created_at)::TEXT, 12, '0') AS prescription_id,
    'PRE' || LPAD(ROW_NUMBER() OVER (PARTITION BY p.patient_id ORDER BY p.created_at)::TEXT, 14, '0') AS prescription_no,
    p.registration_date AS prescription_date,
    'DEPT001' AS dept_code,
    '内科' AS dept_name,
    'DOC' || (FLOOR(RANDOM() * 100) + 1) AS doctor_id,
    '李医生' AS doctor_name,
    ROUND((100 + FLOOR(RANDOM() * 500))::NUMERIC, 2) AS total_amount,
    'dispensed' AS status,
    p.created_at
FROM patients p
WHERE FLOOR(RANDOM() * 2) > 0
LIMIT 3000;

-- 6. 生成处方明细
INSERT INTO cdr_prescription_item (prescription_id, drug_code, drug_name, specification, dosage, unit, frequency, usage_method, days, quantity, price, amount, created_at)
SELECT
    cp.id AS prescription_id,
    drug.drug_code,
    drug.drug_name,
    drug.spec AS specification,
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
CROSS JOIN (VALUES
    ('D001', '氨氯地平片', '5mg*28片', 1, '片', 'qd', '口服', 28, 2.50),
    ('D002', '缬沙坦胶囊', '80mg*7粒', 1, '粒', 'qd', '口服', 28, 3.80),
    ('D101', '二甲双胍片', '0.5g*60片', 1, '片', 'tid', '口服', 30, 0.30),
    ('D201', '阿托伐他汀钙片', '20mg*7片', 1, '片', 'qn', '口服', 28, 5.50)
) AS drug(drug_code, drug_name, spec, dosage, unit, frequency, usage_method, days, price)
WHERE RANDOM() > 0.3
LIMIT 10000;

-- 7. 生成门诊记录
INSERT INTO cdr_outpatient_visit (empi, visit_id, visit_date, dept_code, dept_name, doctor_name, chief_complaint, diagnosis, treatment_plan, total_cost, created_at)
SELECT
    'EMPI' || LPAD(p.patient_id::TEXT, 16, '0') AS empi,
    'OUT' || LPAD(ROW_NUMBER() OVER (PARTITION BY p.patient_id ORDER BY p.created_at)::TEXT, 12, '0') AS visit_id,
    p.registration_date AS visit_date,
    'DEPT001' AS dept_code,
    '内科' AS dept_name,
    '李医生' AS doctor_name,
    (ARRAY['头晕', '胸闷', '血糖控制不佳', '血压偏高'])[FLOOR(RANDOM() * 4)] AS chief_complaint,
    '高血压' AS diagnosis,
    '完善检查，调整用药' AS treatment_plan,
    ROUND((50 + FLOOR(RANDOM() * 500))::NUMERIC, 2) AS total_cost,
    p.created_at
FROM patients p
WHERE FLOOR(RANDOM() * 2) > 0
LIMIT 5000;
