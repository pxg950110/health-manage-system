-- 补充门诊记录数据
INSERT INTO cdr_outpatient_visit (patient_id, visit_number, visit_date, visit_type, dept_code, dept_name, provider_name, chief_complaint, diagnosis_summary, treatment_plan, total_charge, created_at)
SELECT
    p.patient_id,
    'OUT' || LPAD(ROW_NUMBER() OVER (PARTITION BY p.patient_id ORDER BY p.created_at)::TEXT, 12, '0') AS visit_number,
    p.registration_date AS visit_date,
    'outpatient' AS visit_type,
    'DEPT001' AS dept_code,
    '内科' AS dept_name,
    '李医生' AS provider_name,
    '头晕' AS chief_complaint,
    '高血压' AS diagnosis_summary,
    '完善检查，调整用药' AS treatment_plan,
    ROUND((50 + FLOOR(RANDOM() * 500))::NUMERIC, 2) AS total_charge,
    p.created_at
FROM patients p
WHERE FLOOR(RANDOM() * 2) > 0
LIMIT 3000;

SELECT 'cdr_outpatient_visit: ' || COUNT(*) || ' 条' AS result FROM cdr_outpatient_visit;
