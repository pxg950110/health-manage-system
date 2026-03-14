-- Insert chronic disease test data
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
    1, '张三', 'P001',
    (SELECT id FROM dict_tag WHERE tag_code = 'CHRONIC_HTN' LIMIT 1),
    '高血压', '心血管疾病',
    '2024-01-15', '北京医院',
    'moderate', '2',
    '定期监测血压,低盐饮食,规律运动,按时服药', 'monthly', '2025-01-15',
    'active', '2024-12-15', 12,
    65, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
),
(
    2, '李四', 'P002',
    (SELECT id FROM dict_tag WHERE tag_code = 'CHRONIC_DM' LIMIT 1),
    '2型糖尿病', '内分泌疾病',
    '2024-03-20', '上海医院',
    'severe', '3',
    '控制饮食,监测血糖,注射胰岛素,定期复查', 'weekly', '2025-01-20',
    'controlled', '2025-01-13', 52,
    72, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
),
(
    3, '王五', 'P003',
    (SELECT id FROM dict_tag WHERE tag_code = 'CHRONIC_CHD' LIMIT 1),
    '冠心病', '心血管疾病',
    '2023-11-10', '广州医院',
    'mild', '1',
    '低脂饮食,适量运动,避免剧烈活动,按时服药', 'monthly', '2025-02-10',
    'active', '2024-12-10', 15,
    58, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
),
(
    4, '赵六', 'P004',
    (SELECT id FROM dict_tag WHERE tag_code = 'CHRONIC_HTN' LIMIT 1),
    '高血压', '心血管疾病',
    '2024-05-05', '深圳医院',
    'severe', '3',
    '严格控制血压,定期检查,调整用药方案', 'biweekly', '2025-01-18',
    'active', '2025-01-11', 19,
    78, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
),
(
    5, '孙七', 'P005',
    (SELECT id FROM dict_tag WHERE tag_code = 'CHRONIC_DM' LIMIT 1),
    '2型糖尿病', '内分泌疾病',
    '2024-02-28', '杭州医院',
    'mild', '1',
    '饮食控制,口服降糖药,适当运动,定期监测', 'monthly', '2025-02-28',
    'controlled', '2025-01-14', 23,
    45, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
);

-- Insert follow-up records for the chronic diseases
INSERT INTO follow_up_records (
    chronic_record_id, patient_id, patient_name,
    follow_up_type, follow_up_date,
    symptoms, vital_signs,
    medication_compliance, lifestyle,
    condition_assessment, intervention, next_plan,
    created_at, updated_at
) VALUES
(
    1, 1, '张三',
    '常规随访', '2024-12-15',
    '无不适症状', '血压:135/85 mmHg,心率:72次/分',
    '良好', '低盐饮食,每天散步30分钟',
    '控制良好', '继续当前治疗方案', '下月随访',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
),
(
    2, 2, '李四',
    '常规随访', '2025-01-13',
    '偶有口渴', '空腹血糖:6.8 mmol/L,餐后2小时:9.2 mmol/L',
    '良好', '控制碳水摄入',
    '控制良好', '继续胰岛素治疗', '下周随访',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
),
(
    3, 3, '王五',
    '常规随访', '2024-12-10',
    '无胸痛', '血压:128/82 mmHg,心率:68次/分',
    '良好', '避免剧烈运动',
    '稳定', '继续当前治疗', '下月随访',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
),
(
    4, 4, '赵六',
    '紧急随访', '2025-01-11',
    '轻度头晕', '血压:145/95 mmHg,心率:78次/分',
    '一般', '增加降压药剂量',
    '需要调整', '调整降压药方案', '一周后随访',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
),
(
    5, 5, '孙七',
    '常规随访', '2025-01-14',
    '无不适', '空腹血糖:5.9 mmol/L,餐后2小时:8.5 mmol/L',
    '良好', '继续饮食控制',
    '控制良好', '继续口服降糖药', '下月随访',
    CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
);
