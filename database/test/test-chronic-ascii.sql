-- Insert chronic disease test data (ASCII only)
INSERT INTO chronic_disease_records (
    patient_id, patient_name, patient_no,
    disease_type_id, disease_name, disease_category,
    diagnosis_date, diagnosis_hospital,
    severity, stage,
    management_plan, follow_up_frequency, next_follow_up,
    status, last_follow_up_date, follow_up_count,
    risk_score, created_at, updated_at
) VALUES
(
    1, 'Patient 1', 'P001',
    (SELECT id FROM dict_tag WHERE tag_code = 'CHRONIC_HTN' LIMIT 1),
    'Hypertension', 'Cardiovascular',
    '2024-01-15', 'Beijing Hospital',
    'moderate', '2',
    'Regular BP monitoring, low salt diet, exercise', 'monthly', '2025-01-15',
    'active', '2024-12-15', 12,
    65, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
),
(
    2, 'Patient 2', 'P002',
    (SELECT id FROM dict_tag WHERE tag_code = 'CHRONIC_DM' LIMIT 1),
    'Type 2 Diabetes', 'Endocrine',
    '2024-03-20', 'Shanghai Hospital',
    'severe', '3',
    'Diet control, blood sugar monitoring, insulin', 'weekly', '2025-01-20',
    'controlled', '2025-01-13', 52,
    72, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
),
(
    3, 'Patient 3', 'P003',
    (SELECT id FROM dict_tag WHERE tag_code = 'CHRONIC_CHD' LIMIT 1),
    'Coronary Heart Disease', 'Cardiovascular',
    '2023-11-10', 'Guangzhou Hospital',
    'mild', '1',
    'Low fat diet, moderate exercise, medication', 'monthly', '2025-02-10',
    'active', '2024-12-10', 15,
    58, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
);

-- Verify insertion
SELECT COUNT(*) as total_records FROM chronic_disease_records;
SELECT * FROM chronic_disease_records;
