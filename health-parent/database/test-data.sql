-- =============================================
-- 疾病健康管理系统 - 测试数据脚本
-- 版本: v2.4.0
-- 日期: 2026-02-15
-- =============================================

-- =============================================
-- 1. 用户数据
-- =============================================

INSERT INTO users (id, username, email, hashed_password, full_name, role, is_active) VALUES
(1, 'admin', 'admin@health.com', '$2b$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/X4.qVh.N9NJ.KQXCK', '系统管理员', 'admin', true),
(2, 'doctor001', 'doctor001@health.com', '$2b$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/X4.qVh.N9NJ.KQXCK', '张医生', 'doctor', true),
(3, 'doctor002', 'doctor002@health.com', '$2b$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/X4.qVh.N9NJ.KQXCK', '李医生', 'doctor', true),
(4, 'nurse001', 'nurse001@health.com', '$2b$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/X4.qVh.N9NJ.KQXCK', '王护士', 'nurse', true),
(5, 'nurse002', 'nurse002@health.com', '$2b$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/X4.qVh.N9NJ.KQXCK', '赵护士', 'nurse', true);

SELECT setval('users_id_seq', 5);

-- =============================================
-- 2. 科室数据
-- =============================================

INSERT INTO departments (id, name, code, description) VALUES
(1, '内科', 'DEPT001', '内科门诊'),
(2, '心内科', 'DEPT002', '心血管内科'),
(3, '内分泌科', 'DEPT003', '内分泌代谢科'),
(4, '神经内科', 'DEPT004', '神经内科'),
(5, '体检中心', 'DEPT005', '健康体检中心');

SELECT setval('departments_id_seq', 5);

-- =============================================
-- 3. 患者数据
-- =============================================

INSERT INTO patients (id, patient_no, name, id_card, gender, birth_date, phone, emergency_contact, emergency_phone, province, city, district, address, blood_type, status, risk_level, department_id, primary_doctor_id) VALUES
(1, 'P20260001', '张三', '110101199001011234', '男', '1990-01-01', '13800138001', '张父', '13900139001', '北京市', '北京市', '东城区', '东城区某某街道1号', 'A', 'active', 'high', 2, 2),
(2, 'P20260002', '李四', '110101198505052345', '女', '1985-05-05', '13800138002', '李母', '13900139002', '北京市', '北京市', '西城区', '西城区某某街道2号', 'B', 'active', 'medium', 3, 2),
(3, 'P20260003', '王五', '110101197808083456', '男', '1978-08-08', '13800138003', '王妻', '13900139003', '北京市', '北京市', '朝阳区', '朝阳区某某街道3号', 'O', 'active', 'low', 2, 3),
(4, 'P20260004', '赵六', '110101199203034567', '女', '1992-03-03', '13800138004', '赵父', '13900139004', '北京市', '北京市', '海淀区', '海淀区某某街道4号', 'AB', 'active', 'medium', 3, 3),
(5, 'P20260005', '钱七', '110101197505055678', '男', '1975-05-05', '13800138005', '钱妻', '13900139005', '北京市', '北京市', '丰台区', '丰台区某某街道5号', 'A', 'active', 'high', 4, 2);

SELECT setval('patients_id_seq', 5);

-- =============================================
-- 4. EMPI数据
-- =============================================

INSERT INTO empi_master (id, empi_id, name, gender, birth_date, id_card, id_card_hash, phone, phone_hash, match_status, match_confidence, merge_status, source_count) VALUES
(1, 'EMPI20260001', '张三', '男', '1990-01-01', '110101199001011234', md5('110101199001011234'), '13800138001', md5('13800138001'), 'confirmed', 100.00, 'master', 2),
(2, 'EMPI20260002', '李四', '女', '1985-05-05', '110101198505052345', md5('110101198505052345'), '13800138002', md5('13800138002'), 'confirmed', 100.00, 'master', 1),
(3, 'EMPI20260003', '王五', '男', '1978-08-08', '110101197808083456', md5('110101197808083456'), '13800138003', md5('13800138003'), 'confirmed', 100.00, 'master', 1),
(4, 'EMPI20260004', '赵六', '女', '1992-03-03', '110101199203034567', md5('110101199203034567'), '13800138004', md5('13800138004'), 'confirmed', 100.00, 'master', 1),
(5, 'EMPI20260005', '钱七', '男', '1975-05-05', '110101197505055678', md5('110101197505055678'), '13800138005', md5('13800138005'), 'confirmed', 100.00, 'master', 1);

SELECT setval('empi_master_id_seq', 5);

INSERT INTO empi_cross_reference (empi_id, source_system, source_org, source_patient_id, source_patient_no, match_type, match_confidence) VALUES
(1, 'HEALTH_EXAM', '健康体检中心', 'E20260001', 'E20260001', 'exact', 100.00),
(1, 'HIS_OUTPATIENT', '门诊系统', 'O20260001', 'O20260001', 'exact', 100.00),
(2, 'HEALTH_EXAM', '健康体检中心', 'E20260002', 'E20260002', 'exact', 100.00),
(3, 'HIS_OUTPATIENT', '门诊系统', 'O20260002', 'O20260002', 'exact', 100.00),
(4, 'HEALTH_EXAM', '健康体检中心', 'E20260003', 'E20260003', 'exact', 100.00),
(5, 'HIS_OUTPATIENT', '门诊系统', 'O20260003', 'O20260003', 'exact', 100.00);

-- =============================================
-- 5. 疾病类型数据
-- =============================================

INSERT INTO disease_types (id, code, name, category, description, symptoms, risk_factors, prevention) VALUES
(1, 'D001', '高血压', '心血管疾病', '以体循环动脉血压持续升高为主要特征', '头痛、头晕、心悸、耳鸣', '肥胖、高盐饮食、饮酒、精神紧张', '低盐饮食、适量运动、控制体重'),
(2, 'D002', '糖尿病', '代谢性疾病', '以血糖水平持续升高为特征的代谢性疾病', '多饮、多食、多尿、体重下降', '肥胖、遗传、不良饮食习惯', '控制饮食、适量运动、定期体检'),
(3, 'D003', '冠心病', '心血管疾病', '冠状动脉粥样硬化性心脏病', '胸痛、胸闷、心悸、气短', '高血压、高血脂、吸烟、糖尿病', '戒烟、控制血压血脂、适量运动'),
(4, 'D004', '脑卒中', '脑血管疾病', '急性脑血管疾病', '偏瘫、失语、意识障碍', '高血压、心脏病、糖尿病、吸烟', '控制血压、戒烟、健康饮食'),
(5, 'D005', '慢性肾病', '泌尿系统疾病', '慢性肾脏功能损害', '乏力、食欲下降、水肿、贫血', '高血压、糖尿病、肾毒性药物', '控制血压血糖、避免肾毒性药物');

SELECT setval('disease_types_id_seq', 5);

-- =============================================
-- 6. 慢病档案数据
-- =============================================

INSERT INTO chronic_disease_records (id, patient_id, disease_type_id, disease_name, diagnosis_date, diagnosis_hospital, status, severity, treatment_plan, primary_doctor_id, primary_nurse_id, next_follow_up_date, follow_up_frequency) VALUES
(1, 1, 1, '高血压', '2020-03-15', '北京协和医院', 'active', 'moderate', '降压药物治疗，低盐饮食，定期监测血压', 2, 4, '2026-03-01', 'monthly'),
(2, 1, 2, '2型糖尿病', '2019-06-20', '北京协和医院', 'active', 'moderate', '口服降糖药，控制饮食，适量运动', 2, 4, '2026-03-01', 'monthly'),
(3, 2, 1, '高血压', '2021-01-10', '北京同仁医院', 'active', 'mild', '降压药物治疗，生活方式干预', 3, 5, '2026-03-15', 'quarterly'),
(4, 3, 3, '冠心病', '2018-09-05', '北京阜外医院', 'active', 'severe', '抗血小板治疗，调脂治疗，定期复查', 2, 4, '2026-02-20', 'monthly'),
(5, 5, 2, '2型糖尿病', '2017-04-12', '北京协和医院', 'active', 'moderate', '胰岛素治疗，饮食控制，血糖监测', 3, 5, '2026-02-25', 'biweekly');

SELECT setval('chronic_disease_records_id_seq', 5);

-- =============================================
-- 7. 随访记录数据
-- =============================================

INSERT INTO follow_up_records (id, patient_id, chronic_disease_id, follow_up_date, follow_up_type, follow_up_method, status, content, health_status, medication_compliance, lifestyle_advice, next_follow_up_date, follow_up_by) VALUES
(1, 1, 1, '2026-01-15', '常规随访', '电话', 'completed', '血压控制良好，继续当前治疗方案', 'good', 'good', '继续保持低盐饮食，适量运动', '2026-02-15', 4),
(2, 1, 2, '2026-01-15', '常规随访', '电话', 'completed', '血糖控制一般，需加强饮食控制', 'fair', 'fair', '严格控制饮食，增加运动量', '2026-02-15', 4),
(3, 2, 3, '2026-01-10', '常规随访', '门诊', 'completed', '血压稳定，无不适症状', 'good', 'good', '继续低盐饮食，规律服药', '2026-04-10', 5),
(4, 3, 4, '2026-01-20', '重点随访', '门诊', 'completed', '偶有胸闷，建议进一步检查', 'fair', 'good', '避免剧烈运动，按时服药', '2026-02-20', 4),
(5, 5, 5, '2026-01-25', '常规随访', '电话', 'completed', '血糖偏高，调整胰岛素用量', 'fair', 'fair', '严格控制饮食，监测血糖', '2026-02-08', 5);

SELECT setval('follow_up_records_id_seq', 5);

-- =============================================
-- 8. 问卷模板数据
-- =============================================

INSERT INTO questionnaire_templates (id, name, description, category, version, is_active, created_by) VALUES
(1, '高血压风险评估问卷', '评估高血压风险及控制情况', '风险评估', '1.0', true, 2),
(2, '糖尿病风险评估问卷', '评估糖尿病风险及控制情况', '风险评估', '1.0', true, 2),
(3, '心血管疾病风险评估问卷', '评估心血管疾病风险', '风险评估', '1.0', true, 2),
(4, '慢病患者随访问卷', '慢病患者随访时填写', '随访', '1.0', true, 4),
(5, '健康生活方式问卷', '评估患者生活方式', '健康调查', '1.0', true, 4);

SELECT setval('questionnaire_templates_id_seq', 5);

INSERT INTO questionnaire_questions (id, template_id, question_text, question_type, options, required, order_num) VALUES
(1, 1, '您的年龄是多少？', 'number', NULL, true, 1),
(2, 1, '您是否有高血压家族史？', 'radio', '["是", "否"]', true, 2),
(3, 1, '您目前的血压控制情况如何？', 'radio', '["控制良好", "控制一般", "控制不佳", "未监测"]', true, 3),
(4, 1, '您是否按时服用降压药物？', 'radio', '["完全按时", "基本按时", "偶尔漏服", "经常漏服"]', true, 4),
(5, 1, '您平时的饮食习惯是？', 'checkbox', '["低盐饮食", "低脂饮食", "均衡饮食", "高盐饮食", "高脂饮食"]', true, 5),
(6, 2, '您的空腹血糖最近一次测量值是多少？', 'number', NULL, true, 1),
(7, 2, '您是否有糖尿病家族史？', 'radio', '["是", "否"]', true, 2),
(8, 2, '您目前的血糖控制情况如何？', 'radio', '["控制良好", "控制一般", "控制不佳", "未监测"]', true, 3),
(9, 3, '您是否吸烟？', 'radio', '["从不吸烟", "已戒烟", "偶尔吸烟", "经常吸烟"]', true, 1),
(10, 3, '您是否饮酒？', 'radio', '["从不饮酒", "已戒酒", "偶尔饮酒", "经常饮酒"]', true, 2);

SELECT setval('questionnaire_questions_id_seq', 10);

-- =============================================
-- 9. 问卷填写记录数据
-- =============================================

INSERT INTO user_questionnaires (id, template_id, patient_id, filled_by, answers, status, ai_analysis) VALUES
(1, 1, 1, 4, '{"q1": "36", "q2": "是", "q3": "控制良好", "q4": "完全按时", "q5": ["低盐饮食", "均衡饮食"]}', 'completed', '患者血压控制良好，建议继续保持当前治疗方案和生活方式。'),
(2, 2, 1, 4, '{"q1": "7.2", "q2": "是", "q3": "控制一般"}', 'completed', '患者血糖控制一般，建议加强饮食控制和运动。'),
(3, 1, 2, 5, '{"q1": "41", "q2": "否", "q3": "控制良好", "q4": "基本按时", "q5": ["低盐饮食"]}', 'completed', '患者血压控制良好，建议继续保持。'),
(4, 3, 3, 4, '{"q1": "已戒烟", "q2": "偶尔饮酒"}', 'completed', '患者已戒烟，建议减少饮酒频率。'),
(5, 2, 5, 5, '{"q1": "8.5", "q2": "是", "q3": "控制不佳"}', 'completed', '患者血糖控制不佳，建议调整治疗方案。');

SELECT setval('user_questionnaires_id_seq', 5);

-- =============================================
-- 10. AI分析记录数据
-- =============================================

INSERT INTO ai_analyses (id, patient_id, questionnaire_id, analysis_type, input_data, result, recommendations, confidence_score, model_used) VALUES
(1, 1, 1, 'risk_assessment', '{"age": 36, "family_history": true, "bp_control": "good"}', '{"risk_level": "medium", "risk_factors": ["家族史", "年龄"], "score": 65}', '建议继续保持低盐饮食，定期监测血压，每年进行心血管检查。', 85.50, 'glm-4'),
(2, 1, 2, 'risk_assessment', '{"fbs": 7.2, "family_history": true, "control": "fair"}', '{"risk_level": "medium", "risk_factors": ["家族史", "血糖偏高"], "score": 70}', '建议加强饮食控制，增加运动量，定期监测血糖。', 82.30, 'glm-4'),
(3, 2, 3, 'risk_assessment', '{"age": 41, "family_history": false, "bp_control": "good"}', '{"risk_level": "low", "risk_factors": [], "score": 35}', '继续保持良好的生活方式，定期体检。', 90.20, 'glm-4'),
(4, 3, 4, 'risk_assessment', '{"smoking": "已戒烟", "drinking": "偶尔饮酒"}', '{"risk_level": "low", "risk_factors": ["偶尔饮酒"], "score": 30}', '戒烟效果良好，建议减少饮酒频率。', 88.50, 'glm-4'),
(5, 5, 5, 'risk_assessment', '{"fbs": 8.5, "family_history": true, "control": "poor"}', '{"risk_level": "high", "risk_factors": ["家族史", "血糖控制不佳"], "score": 85}', '建议尽快就医调整治疗方案，严格控制饮食，加强血糖监测。', 80.10, 'glm-4');

SELECT setval('ai_analyses_id_seq', 5);

-- =============================================
-- 11. 数据字典数据
-- =============================================

INSERT INTO dict_department (id, dept_code, dept_name, dept_type, dept_category, is_clinical, is_inpatient, is_outpatient, sort_order, is_active) VALUES
(1, 'D001', '内科', 'clinical', '内科', true, true, true, 1, true),
(2, 'D002', '心内科', 'clinical', '内科', true, true, true, 2, true),
(3, 'D003', '内分泌科', 'clinical', '内科', true, true, true, 3, true),
(4, 'D004', '神经内科', 'clinical', '内科', true, true, true, 4, true),
(5, 'D005', '体检中心', 'clinical', '医技', true, false, true, 5, true),
(6, 'D006', '外科', 'clinical', '外科', true, true, true, 6, true),
(7, 'D007', '骨科', 'clinical', '外科', true, true, true, 7, true),
(8, 'D008', '妇产科', 'clinical', '妇产科', true, true, true, 8, true),
(9, 'D009', '儿科', 'clinical', '儿科', true, true, true, 9, true),
(10, 'D010', '急诊科', 'clinical', '急诊', true, true, true, 10, true);

SELECT setval('dict_department_id_seq', 10);

INSERT INTO dict_staff (id, staff_code, name, gender, phone, department_id, staff_type, position, title, education, specialty, is_expert, is_active) VALUES
(1, 'S001', '张明', '男', '13800138011', 2, 'doctor', '主任医师', '主任医师', '博士', '心血管内科', true, true),
(2, 'S002', '李华', '男', '13800138012', 3, 'doctor', '副主任医师', '副主任医师', '硕士', '内分泌科', true, true),
(3, 'S003', '王芳', '女', '13800138013', 2, 'nurse', '护士长', '副主任护师', '本科', '心血管内科护理', false, true),
(4, 'S004', '赵强', '男', '13800138014', 4, 'doctor', '主治医师', '主治医师', '硕士', '神经内科', false, true),
(5, 'S005', '刘丽', '女', '13800138015', 5, 'doctor', '主治医师', '主治医师', '硕士', '健康体检', false, true);

SELECT setval('dict_staff_id_seq', 5);

INSERT INTO dict_diagnosis_icd10 (id, icd_code, icd_name, chapter, block, is_leaf, is_chronic, is_infectious) VALUES
(1, 'I10', '原发性高血压', '循环系统疾病', '高血压', true, true, false),
(2, 'I11', '高血压性心脏病', '循环系统疾病', '高血压', true, true, false),
(3, 'E11', '2型糖尿病', '内分泌、营养和代谢疾病', '糖尿病', true, true, false),
(4, 'I25', '慢性缺血性心脏病', '循环系统疾病', '缺血性心脏病', true, true, false),
(5, 'I63', '脑梗死', '循环系统疾病', '脑血管病', true, true, false),
(6, 'N18', '慢性肾病', '泌尿系统疾病', '肾衰竭', true, true, false),
(7, 'J45', '哮喘', '呼吸系统疾病', '慢性下呼吸道疾病', true, true, false),
(8, 'G20', '帕金森病', '神经系统疾病', '锥体外系疾病', true, true, false);

SELECT setval('dict_diagnosis_icd10_id_seq', 8);

INSERT INTO dict_operation_icd9 (id, op_code, op_name, chapter, section, is_leaf, op_level, op_type) VALUES
(1, '00.1', '心血管操作', '操作和介入', '心血管', true, 'level1', 'therapeutic'),
(2, '35.0', '心脏瓣膜手术', '心血管系统手术', '心脏瓣膜手术', true, 'level3', 'therapeutic'),
(3, '36.0', '冠状动脉手术', '心血管系统手术', '冠状动脉手术', true, 'level3', 'therapeutic'),
(4, '39.0', '血管手术', '心血管系统手术', '血管手术', true, 'level2', 'therapeutic'),
(5, '40.0', '淋巴系统手术', '淋巴系统手术', '淋巴系统手术', true, 'level2', 'therapeutic');

SELECT setval('dict_operation_icd9_id_seq', 5);

INSERT INTO dict_exam_item (id, exam_code, exam_name, exam_category, exam_part, price, is_active) VALUES
(1, 'E001', '心电图', '心电检查', '心脏', 30.00, true),
(2, 'E002', '胸部X光', '放射检查', '胸部', 80.00, true),
(3, 'E003', '腹部B超', '超声检查', '腹部', 120.00, true),
(4, 'E004', '心脏彩超', '超声检查', '心脏', 200.00, true),
(5, 'E005', '头颅CT', 'CT检查', '头部', 300.00, true),
(6, 'E006', '头颅MRI', 'MRI检查', '头部', 600.00, true),
(7, 'E007', '颈动脉彩超', '超声检查', '颈部', 150.00, true),
(8, 'E008', '眼底检查', '眼科检查', '眼部', 50.00, true);

SELECT setval('dict_exam_item_id_seq', 8);

INSERT INTO dict_lab_item (id, lab_code, loinc_code, lab_name, lab_category, specimen_type, unit, ref_range_male, ref_range_female, price, is_active) VALUES
(1, 'L001', '2345-7', '空腹血糖', '生化检验', '血清', 'mmol/L', '3.9-6.1', '3.9-6.1', 10.00, true),
(2, 'L002', '4548-4', '糖化血红蛋白', '生化检验', '全血', '%', '4.0-6.0', '4.0-6.0', 60.00, true),
(3, 'L003', '2093-3', '总胆固醇', '生化检验', '血清', 'mmol/L', '3.1-5.7', '3.1-5.7', 15.00, true),
(4, 'L004', '2085-9', '甘油三酯', '生化检验', '血清', 'mmol/L', '0.4-1.7', '0.4-1.7', 15.00, true),
(5, 'L005', '2571-8', '肌酐', '生化检验', '血清', 'μmol/L', '44-133', '44-133', 15.00, true),
(6, 'L006', '38483-4', '尿素氮', '生化检验', '血清', 'mmol/L', '2.9-8.2', '2.9-8.2', 10.00, true),
(7, 'L007', '2160-0', '肌酸激酶', '生化检验', '血清', 'U/L', '24-195', '24-170', 20.00, true),
(8, 'L008', '33959-8', '尿微量白蛋白', '尿液检验', '尿液', 'mg/L', '0-20', '0-20', 30.00, true);

SELECT setval('dict_lab_item_id_seq', 8);

INSERT INTO dict_drug (id, drug_code, drug_name, generic_name, drug_form, specification, unit, drug_category, price, is_otc, is_prescription, is_antibiotic, is_active) VALUES
(1, 'DR001', '氨氯地平片', '氨氯地平', '片剂', '5mg', '片', '降压药', 35.00, false, true, false, true),
(2, 'DR002', '缬沙坦胶囊', '缬沙坦', '胶囊', '80mg', '粒', '降压药', 45.00, false, true, false, true),
(3, 'DR003', '二甲双胍片', '二甲双胍', '片剂', '0.5g', '片', '降糖药', 25.00, false, true, false, true),
(4, 'DR004', '阿卡波糖片', '阿卡波糖', '片剂', '50mg', '片', '降糖药', 65.00, false, true, false, true),
(5, 'DR005', '阿司匹林肠溶片', '阿司匹林', '片剂', '100mg', '片', '抗血小板药', 15.00, false, true, false, true),
(6, 'DR006', '阿托伐他汀钙片', '阿托伐他汀', '片剂', '20mg', '片', '调脂药', 55.00, false, true, false, true),
(7, 'DR007', '阿莫西林胶囊', '阿莫西林', '胶囊', '0.5g', '粒', '抗生素', 20.00, false, true, true, true),
(8, 'DR008', '头孢克肟分散片', '头孢克肟', '片剂', '0.1g', '片', '抗生素', 40.00, false, true, true, true);

SELECT setval('dict_drug_id_seq', 8);

-- =============================================
-- 12. 标签管理数据
-- =============================================

INSERT INTO dict_tag_category (id, category_code, category_name, category_type, sort_order, is_active) VALUES
(1, 'BASIC', '基础信息', 'basic', 1, true),
(2, 'DISEASE', '疾病相关', 'clinical', 2, true),
(3, 'RISK', '风险评估', 'clinical', 3, true),
(4, 'BEHAVIOR', '行为特征', 'clinical', 4, true),
(5, 'SERVICE', '服务标签', 'management', 5, true),
(6, 'AI', 'AI标签', 'ai', 6, true);

SELECT setval('dict_tag_category_id_seq', 6);

INSERT INTO dict_tag (id, tag_code, tag_name, category_id, tag_type, value_type, data_source, is_dynamic, is_system, sort_order, is_active) VALUES
(1, 'TAG001', '年龄段', 1, 'enum', 'single', 'manual', false, true, 1, true),
(2, 'TAG002', '疾病类型', 2, 'enum', 'multi', 'rule', true, true, 2, true),
(3, 'TAG003', '风险等级', 3, 'enum', 'single', 'rule', true, true, 3, true),
(4, 'TAG004', '依从性', 4, 'enum', 'single', 'rule', true, true, 4, true),
(5, 'TAG005', '服务类型', 5, 'enum', 'multi', 'manual', false, true, 5, true),
(6, 'TAG006', 'AI风险预测', 6, 'enum', 'single', 'ai', true, false, 6, true);

SELECT setval('dict_tag_id_seq', 6);

INSERT INTO dict_tag_value (id, tag_id, value_code, value_name, value_order, color, is_default, is_active) VALUES
(1, 1, 'YOUNG', '青年(18-35岁)', 1, '#4CAF50', false, true),
(2, 1, 'MIDDLE', '中年(36-55岁)', 2, '#2196F3', false, true),
(3, 1, 'ELDER', '老年(56岁以上)', 3, '#FF9800', false, true),
(4, 2, 'HYPERTENSION', '高血压', 1, '#F44336', false, true),
(5, 2, 'DIABETES', '糖尿病', 2, '#9C27B0', false, true),
(6, 2, 'CHD', '冠心病', 3, '#E91E63', false, true),
(7, 3, 'LOW', '低风险', 1, '#4CAF50', false, true),
(8, 3, 'MEDIUM', '中风险', 2, '#FF9800', false, true),
(9, 3, 'HIGH', '高风险', 3, '#F44336', false, true),
(10, 4, 'GOOD', '良好', 1, '#4CAF50', false, true),
(11, 4, 'FAIR', '一般', 2, '#FF9800', false, true),
(12, 4, 'POOR', '较差', 3, '#F44336', false, true);

SELECT setval('dict_tag_value_id_seq', 12);

-- =============================================
-- 13. EMPI匹配规则数据
-- =============================================

INSERT INTO empi_match_rules (id, rule_name, rule_type, match_fields, weight_config, threshold_exact, threshold_fuzzy, priority, is_active) VALUES
(1, '身份证精确匹配', 'exact', '{"fields": ["id_card"]}', '{"id_card": 100}', 100.00, NULL, 1, true),
(2, '身份证+姓名匹配', 'combination', '{"fields": ["id_card", "name"]}', '{"id_card": 80, "name": 20}', 100.00, 80.00, 2, true),
(3, '姓名+性别+出生日期+手机', 'combination', '{"fields": ["name", "gender", "birth_date", "phone"]}', '{"name": 30, "gender": 10, "birth_date": 30, "phone": 30}', 95.00, 75.00, 3, true),
(4, '姓名+性别+出生日期', 'combination', '{"fields": ["name", "gender", "birth_date"]}', '{"name": 40, "gender": 20, "birth_date": 40}', 90.00, 70.00, 4, true);

SELECT setval('empi_match_rules_id_seq', 4);

-- =============================================
-- 14. AI标签模型数据
-- =============================================

INSERT INTO ai_tag_model (id, model_code, model_name, model_type, tag_id, algorithm, model_config, accuracy, precision, recall, f1_score, is_active) VALUES
(1, 'AIM001', '心血管风险预测模型', 'classification', 3, 'random_forest', '{"n_estimators": 100, "max_depth": 10}', 85.50, 83.20, 87.30, 85.20, true),
(2, 'AIM002', '糖尿病风险预测模型', 'classification', 3, 'gradient_boosting', '{"n_estimators": 150, "learning_rate": 0.1}', 82.30, 80.50, 84.10, 82.30, true),
(3, 'AIM003', '患者依从性预测模型', 'classification', 4, 'logistic_regression', '{"penalty": "l2", "C": 1.0}', 78.60, 76.80, 80.20, 78.50, true);

SELECT setval('ai_tag_model_id_seq', 3);

-- =============================================
-- 15. 体检数据
-- =============================================

INSERT INTO health_exam (id, empi_id, exam_no, exam_date, exam_type, exam_org, status, conclusion, suggestion, examiner) VALUES
(1, 1, 'E20260001', '2026-01-10', '年度体检', '健康体检中心', 'completed', '血压偏高，血糖偏高，建议定期复查', '低盐低脂饮食，适量运动，定期监测血压血糖', '刘医生'),
(2, 2, 'E20260002', '2026-01-12', '年度体检', '健康体检中心', 'completed', '血压偏高，建议定期监测', '低盐饮食，规律服药，定期复查', '刘医生'),
(3, 4, 'E20260003', '2026-01-15', '年度体检', '健康体检中心', 'completed', '血脂偏高，建议饮食控制', '低脂饮食，适量运动，定期复查', '刘医生');

SELECT setval('health_exam_id_seq', 3);

INSERT INTO health_exam_lab_result (id, exam_id, lab_item_name, lab_category, result, result_unit, is_abnormal, ref_range_low, ref_range_high) VALUES
(1, 1, '空腹血糖', '生化检验', '6.8', 'mmol/L', true, 3.9, 6.1),
(2, 1, '糖化血红蛋白', '生化检验', '6.5', '%', true, 4.0, 6.0),
(3, 1, '总胆固醇', '生化检验', '5.2', 'mmol/L', false, 3.1, 5.7),
(4, 1, '甘油三酯', '生化检验', '1.8', 'mmol/L', true, 0.4, 1.7),
(5, 2, '空腹血糖', '生化检验', '5.5', 'mmol/L', false, 3.9, 6.1),
(6, 2, '总胆固醇', '生化检验', '5.8', 'mmol/L', true, 3.1, 5.7),
(7, 3, '空腹血糖', '生化检验', '5.0', 'mmol/L', false, 3.9, 6.1),
(8, 3, '甘油三酯', '生化检验', '2.0', 'mmol/L', true, 0.4, 1.7);

SELECT setval('health_exam_lab_result_id_seq', 8);

-- =============================================
-- 16. 门诊数据
-- =============================================

INSERT INTO outpatient_visit (id, empi_id, visit_no, visit_date, visit_type, dept_name, doctor_name, chief_complaint, diagnosis_text, status) VALUES
(1, 1, 'O20260001', '2026-01-20', '复诊', '心内科', '张明', '头晕、乏力一周', '高血压、2型糖尿病', 'completed'),
(2, 2, 'O20260002', '2026-01-22', '复诊', '心内科', '张明', '血压控制不佳', '高血压', 'completed'),
(3, 3, 'O20260003', '2026-01-25', '复诊', '心内科', '张明', '胸闷、心悸', '冠心病', 'completed');

SELECT setval('outpatient_visit_id_seq', 3);

INSERT INTO outpatient_diagnosis (id, visit_id, diagnosis_type, diagnosis_order, icd_code, diagnosis_name, is_main) VALUES
(1, 1, 'main', 1, 'I10', '原发性高血压', true),
(2, 1, 'secondary', 2, 'E11', '2型糖尿病', false),
(3, 2, 'main', 1, 'I10', '原发性高血压', true),
(4, 3, 'main', 1, 'I25', '慢性缺血性心脏病', true);

SELECT setval('outpatient_diagnosis_id_seq', 4);

-- =============================================
-- 完成
-- =============================================
