-- ============================================================================
-- 补充测试数据 (PostgreSQL)
-- ============================================================================

-- 1. 健康记录
INSERT INTO health_records (patient_id, record_date, record_type, title, content) VALUES
(1001, '2024-03-04', 'blood_pressure', '血压测量', '{"systolic": 145, "diastolic": 95, "heart_rate": 78}'),
(1001, '2024-03-03', 'blood_pressure', '血压测量', '{"systolic": 142, "diastolic": 92, "heart_rate": 76}'),
(1001, '2024-03-02', 'blood_pressure', '血压测量', '{"systolic": 148, "diastolic": 98, "heart_rate": 80}'),
(1001, '2024-03-04', 'blood_glucose', '空腹血糖', '{"value": 6.8, "type": "fasting", "unit": "mmol/L"}'),
(1002, '2024-03-04', 'blood_pressure', '血压测量', '{"systolic": 165, "diastolic": 105, "heart_rate": 88}'),
(1002, '2024-03-04', 'blood_glucose', '空腹血糖', '{"value": 8.9, "type": "fasting", "unit": "mmol/L"}'),
(1003, '2024-03-04', 'blood_pressure', '血压测量', '{"systolic": 135, "diastolic": 85, "heart_rate": 72}'),
(1003, '2024-03-04', 'blood_glucose', '空腹血糖', '{"value": 5.6, "type": "fasting", "unit": "mmol/L"}'),
(1004, '2024-03-04', 'blood_pressure', '血压测量', '{"systolic": 175, "diastolic": 110, "heart_rate": 92}'),
(1004, '2024-03-04', 'blood_glucose', '空腹血糖', '{"value": 11.2, "type": "fasting", "unit": "mmol/L"}'),
(1011, '2024-03-04', 'blood_pressure', '血压测量', '{"systolic": 155, "diastolic": 95, "heart_rate": 82}'),
(1011, '2024-03-04', 'blood_glucose', '空腹血糖', '{"value": 9.5, "type": "fasting", "unit": "mmol/L"}'),
(1012, '2024-03-04', 'blood_pressure', '血压测量', '{"systolic": 160, "diastolic": 100, "heart_rate": 86}'),
(1012, '2024-03-04', 'blood_glucose', '空腹血糖', '{"value": 12.8, "type": "fasting", "unit": "mmol/L"}'),
(1021, '2024-03-04', 'blood_pressure', '血压测量', '{"systolic": 140, "diastolic": 90, "heart_rate": 75}'),
(1021, '2024-03-04', 'spirometry', '肺功能检查', '{"fev1": 2.1, "fvc": 3.2, "ratio": 65.6, "unit": "L"}'),
(1026, '2024-03-04', 'blood_pressure', '血压测量', '{"systolic": 150, "diastolic": 95, "heart_rate": 78}'),
(1001, '2024-03-03', 'blood_pressure', '血压测量', '{"systolic": 142, "diastolic": 92, "heart_rate": 76}'),
(1001, '2024-03-03', 'blood_pressure', '血压测量', '{"systolic": 145, "diastolic": 95, "heart_rate": 78}'),
(1002, '2024-03-03', 'blood_pressure', '血压测量', '{"systolic": 162, "diastolic": 102, "heart_rate": 85}'),
(1003, '2024-03-03', 'blood_pressure', '血压测量', '{"systolic": 132, "diastolic": 82, "heart_rate": 70}'),
(1004, '2024-03-03', 'blood_pressure', '血压测量', '{"systolic": 172, "diastolic": 108, "heart_rate": 90}'),
(1011, '2024-03-03', 'blood_glucose', '餐后血糖', '{"value": 11.2, "type": "postprandial", "unit": "mmol/L"}'),
(1012, '2024-03-03', 'blood_glucose', '空腹血糖', '{"value": 13.5, "type": "fasting", "unit": "mmol/L"}'),
(1021, '2024-03-03', 'blood_pressure', '血压测量', '{"systolic": 138, "diastolic": 88, "heart_rate": 74}');

-- 更多历史健康记录
INSERT INTO health_records (patient_id, record_date, record_type, title, content) VALUES
(1001, '2024-02-28', 'blood_pressure', '血压测量', '{"systolic": 140, "diastolic": 90, "heart_rate": 75}'),
(1001, '2024-02-28', 'blood_glucose', '空腹血糖', '{"value": 6.5, "type": "fasting", "unit": "mmol/L"}'),
(1002, '2024-02-28', 'blood_pressure', '血压测量', '{"systolic": 160, "diastolic": 100, "heart_rate": 85}'),
(1002, '2024-02-28', 'blood_glucose', '空腹血糖', '{"value": 8.5, "type": "fasting", "unit": "mmol/L"}'),
(1003, '2024-02-28', 'blood_pressure', '血压测量', '{"systolic": 130, "diastolic": 82, "heart_rate": 70}'),
(1003, '2024-02-28', 'blood_glucose', '空腹血糖', '{"value": 5.4, "type": "fasting", "unit": "mmol/L"}'),
(1004, '2024-02-28', 'blood_pressure', '血压测量', '{"systolic": 170, "diastolic": 105, "heart_rate": 90}'),
(1004, '2024-02-28', 'blood_glucose', '空腹血糖', '{"value": 10.8, "type": "fasting", "unit": "mmol/L"}'),
(1011, '2024-02-28', 'blood_pressure', '血压测量', '{"systolic": 150, "diastolic": 92, "heart_rate": 80}'),
(1011, '2024-02-28', 'blood_glucose', '空腹血糖', '{"value": 9.2, "type": "fasting", "unit": "mmol/L"}'),
(1012, '2024-02-28', 'blood_pressure', '血压测量', '{"systolic": 158, "diastolic": 98, "heart_rate": 84}'),
(1012, '2024-02-28', 'blood_glucose', '空腹血糖', '{"value": 12.5, "type": "fasting", "unit": "mmol/L"}'),
(1001, '2024-02-27', 'blood_pressure', '血压测量', '{"systolic": 138, "diastolic": 88, "heart_rate": 74}'),
(1002, '2024-02-27', 'blood_pressure', '血压测量', '{"systolic": 155, "diastolic": 98, "heart_rate": 82}'),
(1003, '2024-02-27', 'blood_pressure', '血压测量', '{"systolic": 128, "diastolic": 80, "heart_rate": 68}'),
(1004, '2024-02-27', 'blood_pressure', '血压测量', '{"systolic": 168, "diastolic": 102, "heart_rate": 88}'),
(1011, '2024-02-27', 'blood_pressure', '血压测量', '{"systolic": 148, "diastolic": 90, "heart_rate": 78}'),
(1012, '2024-02-27', 'blood_pressure', '血压测量', '{"systolic": 155, "diastolic": 95, "heart_rate": 82}'),
(1021, '2024-02-27', 'blood_pressure', '血压测量', '{"systolic": 135, "diastolic": 85, "heart_rate": 72}'),
(1026, '2024-02-27', 'blood_pressure', '血压测量', '{"systolic": 145, "diastolic": 92, "heart_rate": 76}');

-- 2. 随访记录
INSERT INTO follow_up_records (patient_id, follow_up_date, follow_up_type, follow_up_method, status, content, follow_up_by) VALUES
(1001, '2024-03-10', 'regular', 'phone', 'scheduled', '常规血压随访，注意监测血压变化', 3),
(1001, '2024-03-04', 'regular', 'outpatient', 'completed', '门诊复查，血压控制良好，继续目前治疗方案', 3),
(1002, '2024-03-08', 'regular', 'phone', 'scheduled', '血压血糖联合随访', 4),
(1002, '2024-03-01', 'regular', 'outpatient', 'completed', '调整用药方案，增加降压药剂量', 4),
(1003, '2024-03-15', 'regular', 'outpatient', 'scheduled', '定期复查血压血糖', 5),
(1004, '2024-03-06', 'urgent', 'phone', 'scheduled', '血压异常随访，需密切观察', 6),
(1011, '2024-03-12', 'regular', 'phone', 'scheduled', '糖尿病随访', 7),
(1011, '2024-03-02', 'regular', 'outpatient', 'completed', '血糖检查，调整胰岛素用量', 7),
(1012, '2024-03-07', 'regular', 'home_visit', 'scheduled', '家访指导糖尿病自我管理', 8),
(1012, '2024-03-01', 'regular', 'outpatient', 'completed', '糖尿病并发症筛查，眼底正常', 8),
(1021, '2024-03-14', 'regular', 'outpatient', 'scheduled', '肺功能复查', 9),
(1021, '2024-03-03', 'regular', 'phone', 'completed', '用药指导，坚持使用吸入剂', 9),
(1026, '2024-03-16', 'regular', 'home_visit', 'scheduled', '脑卒中康复随访', 10),
(1026, '2024-03-02', 'regular', 'outpatient', 'completed', '神经功能评估，肢体功能有改善', 10),
(1001, '2024-02-28', 'regular', 'phone', 'completed', '电话随访，血压稳定', 3),
(1002, '2024-02-28', 'regular', 'phone', 'completed', '电话随访，血糖控制尚可', 4),
(1011, '2024-02-28', 'regular', 'phone', 'completed', '糖尿病教育', 7),
(1012, '2024-02-28', 'regular', 'outpatient', 'completed', '足部检查，无异常', 8);

-- 3. 问卷模板
INSERT INTO questionnaire_templates (template_code, title, description, category, is_active, created_at) VALUES
('HTN_ASSESS', '高血压患者健康评估问卷', '评估高血压患者的健康状况和自我管理能力', 'health_assessment', true, '2024-01-01 00:00:00'),
('DM_SELF_MGMT', '糖尿病患者自我管理问卷', '评估糖尿病患者的自我管理行为', 'health_assessment', true, '2024-01-01 00:00:00'),
('COPD_QOL', '慢阻肺生活质量评估问卷', '评估慢阻肺患者的生活质量', 'quality_of_life', true, '2024-01-01 00:00:00'),
('PAT_SATIS', '患者满意度调查问卷', '调查患者对医疗服务的满意度', 'satisfaction', true, '2024-01-01 00:00:00'),
('STROKE_REHAB', '脑卒中康复评估问卷', '评估脑卒中患者的康复情况', 'rehabilitation', true, '2024-01-01 00:00:00');

-- 4. 问卷问题
INSERT INTO questionnaire_questions (template_id, question_code, question_text, question_type, options, order_no, is_required) VALUES
(1, 'Q1', '您本周监测血压的频率是？', 'single_choice', '["每天", "每周3-5次", "每周1-2次", "偶尔"]', 1, true),
(1, 'Q2', '您目前血压控制情况如何？', 'single_choice', '["良好", "一般", "较差", "不清楚"]', 2, true),
(1, 'Q3', '您是否按时服用降压药物？', 'single_choice', '["总是", "经常", "偶尔", "从不"]', 3, true),
(1, 'Q4', '您每周运动几次？', 'single_choice', '["3次以上", "1-2次", "偶尔", "不运动"]', 4, true),
(2, 'Q1', '您每周监测血糖的频率是？', 'single_choice', '["每天", "每周3-5次", "每周1-2次", "偶尔"]', 1, true),
(2, 'Q2', '您目前血糖控制情况如何？', 'single_choice', '["良好", "一般", "较差", "不清楚"]', 2, true),
(2, 'Q3', '您是否控制饮食？', 'single_choice', '["严格控制", "基本控制", "偶尔控制", "不控制"]', 3, true),
(2, 'Q4', '您是否按时注射胰岛素/服用降糖药？', 'single_choice', '["总是", "经常", "偶尔", "从不"]', 4, true);
