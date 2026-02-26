-- Test single patient insert
INSERT INTO patients (
    patient_number, first_name, last_name, full_name,
    id_number, gender_code, gender_name,
    date_of_birth, age,
    address, postal_code, phone_number,
    email, emergency_contact_name, emergency_contact_phone, relationship_to_patient,
    blood_type, rh_factor,
    allergies, chronic_diseases, family_history,
    smoking_status, alcohol_consumption,
    height, weight, bmi,
    insurance_type, insurance_number, insurance_company,
    patient_status, registration_date, last_visit_date,
    created_at, updated_at
) VALUES (
    'PTEST001', '测试', '张', '张测试',
    '123456789012345678', '1', '男',
    CURRENT_DATE - INTERVAL '30 years', 30,
    '测试地址', NULL, '13800138000',
    NULL, NULL, NULL, NULL,
    'A型', NULL,
    NULL, NULL, NULL,
    NULL, NULL,
    NULL, NULL, NULL,
    NULL, NULL, NULL,
    'ACTIVE', CURRENT_DATE, NULL,
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
);

SELECT COUNT(*) FROM patients;
