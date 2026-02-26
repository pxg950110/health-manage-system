-- Test encounters insert
INSERT INTO encounters (
    patient_id, encounter_number, encounter_date, encounter_type,
    department_id, department_name, provider_id, provider_name,
    chief_complaint, encounter_status, discharge_disposition,
    length_of_stay, total_charges,
    created_at, updated_at
)
SELECT
    p.patient_id,
    'ENC' || LPAD(ROW_NUMBER() OVER (ORDER BY p.patient_id)::TEXT, 10, '0'),
    CURRENT_DATE - (RANDOM() * 365 * 2 * INTERVAL '1 day'),
    CASE FLOOR(RANDOM() * 4)
        WHEN 0 THEN 'outpatient'
        WHEN 1 THEN 'emergency'
        WHEN 2 THEN 'inpatient'
        ELSE 'consultation'
    END,
    FLOOR(RANDOM() * 30) + 1,
    CASE FLOOR(RANDOM() * 10)
        WHEN 0 THEN '内科'
        WHEN 1 THEN '外科'
        WHEN 2 THEN '儿科'
        WHEN 3 THEN '妇产科'
        WHEN 4 THEN '骨科'
        WHEN 5 THEN '心血管科'
        WHEN 6 THEN '呼吸科'
        WHEN 7 THEN '消化科'
        WHEN 8 THEN '神经科'
        ELSE '急诊科'
    END,
    NULL,
    NULL,
    CASE FLOOR(RANDOM() * 10)
        WHEN 0 THEN '常规复查'
        WHEN 1 THEN '急性发病'
        WHEN 2 THEN '体检'
        WHEN 3 THEN '慢性病管理'
        WHEN 4 THEN '头痛'
        WHEN 5 THEN '发热'
        WHEN 6 THEN '咳嗽'
        WHEN 7 THEN '腹痛'
        WHEN 8 THEN '胸痛'
        ELSE '头晕'
    END,
    CASE FLOOR(RANDOM() * 3)
        WHEN 0 THEN 'COMPLETED'
        WHEN 1 THEN 'ACTIVE'
        ELSE 'CANCELLED'
    END,
    CASE FLOOR(RANDOM() * 5)
        WHEN 0 THEN 'discharged'
        WHEN 1 THEN 'admitted'
        WHEN 2 THEN 'transferred'
        WHEN 3 THEN 'referred'
        ELSE 'left-against-advice'
    END,
    NULL,
    NULL,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM patients p
LIMIT 3000;

SELECT COUNT(*) AS encounters_count FROM encounters;
