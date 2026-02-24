-- 疾病关系测试数据
-- Disease Relations Data
-- 疾病与药品、检查的关系数据、并发症数据

-- ============================================================================
-- 1. 疾病-药品关系数据 (disease_medications)
-- ============================================================================

-- 高血压相关药品
INSERT INTO disease_medications (disease_id, medication_id, usage_type, dosage_guidance, duration_guidance, notes, is_standard_protocol)
SELECT
    dt.id,
    (SELECT id FROM medications WHERE name = '氨氯地平' LIMIT 1),
    'first_line',
    '5mg 每日1次 口服',
    '长期使用',
    '一线降压药，适用于大多数高血压患者',
    TRUE
FROM disease_types dt WHERE dt.name = '高血压';

INSERT INTO disease_medications (disease_id, medication_id, usage_type, dosage_guidance, notes, is_standard_protocol)
SELECT dt.id, (SELECT id FROM medications WHERE name = '厄贝沙坦' LIMIT 1), 'first_line', '150mg 每日1次 口服', 'ARB类降压药，适用于咳嗽患者', TRUE FROM disease_types dt WHERE dt.name = '高血压';

INSERT INTO disease_medications (disease_id, medication_id, usage_type, dosage_guidance, notes, is_standard_protocol)
SELECT dt.id, (SELECT id FROM medications WHERE name = '氢氯噻嗪' LIMIT 1), 'adjunctive', '25mg 每日1次 口服', '利尿剂，常与其他降压药联合使用', TRUE FROM disease_types dt WHERE dt.name = '高血压';

-- 糖尿病相关药品
INSERT INTO disease_medications (disease_id, medication_id, usage_type, dosage_guidance, notes, is_standard_protocol)
SELECT dt.id, (SELECT id FROM medications WHERE name = '二甲双胍' LIMIT 1), 'first_line', '起始500mg 每日2次 餐时口服，根据血糖调整', '一线降糖药，适用于所有2型糖尿病', TRUE FROM disease_types dt WHERE dt.name = '糖尿病';

INSERT INTO disease_medications (disease_id, medication_id, usage_type, dosage_guidance, notes, is_standard_protocol)
SELECT dt.id, (SELECT id FROM medications WHERE name = '格列美脲' LIMIT 1), 'second_line', '起始1mg 每日1次 早餐前口服', '磺酰脲类降糖药，注意低血糖风险', TRUE FROM disease_types dt WHERE dt.name = '糖尿病';

INSERT INTO disease_medications (disease_id, medication_id, usage_type, dosage_guidance, notes, is_standard_protocol)
SELECT dt.id, (SELECT id FROM medications WHERE name = '西格列汀' LIMIT 1), 'adjunctive', '100mg 每日1次 口服', 'DPP-4抑制剂，可与其他降糖药联合使用', FALSE FROM disease_types dt WHERE dt.name = '糖尿病';

-- 冠心病相关药品
INSERT INTO disease_medications (disease_id, medication_id, usage_type, dosage_guidance, notes, is_standard_protocol)
SELECT dt.id, (SELECT id FROM medications WHERE name = '阿托伐他汀' LIMIT 1), 'first_line', '10-20mg 每日1次 晚间口服', '他汀类降脂药，冠心病二级预防', TRUE FROM disease_types dt WHERE dt.name = '冠心病';

INSERT INTO disease_medications (disease_id, medication_id, usage_type, dosage_guidance, notes, is_standard_protocol)
SELECT dt.id, (SELECT id FROM medications WHERE name = '阿司匹林' LIMIT 1), 'first_line', '100mg 每日1次 口服', '抗血小板药，冠心病长期二级预防', TRUE FROM disease_types dt WHERE dt.name = '冠心病';

INSERT INTO disease_medications (disease_id, medication_id, usage_type, dosage_guidance, notes, is_standard_protocol)
SELECT dt.id, (SELECT id FROM medications WHERE name = '美托洛尔' LIMIT 1), 'adjunctive', '12.5-50mg 每日2次 口服', 'β受体阻滞剂，控制心率、减少心肌耗氧', TRUE FROM disease_types dt WHERE dt.name = '冠心病';

INSERT INTO disease_medications (disease_id, medication_id, usage_type, dosage_guidance, notes, is_standard_protocol)
SELECT dt.id, (SELECT id FROM medications WHERE name = '单硝酸异山梨酯' LIMIT 1), 'second_line', '20mg 每日2次 口服', '长效硝酸酯类，缓解心绞痛症状', FALSE FROM disease_types dt WHERE dt.name = '冠心病';

-- COPD相关药品
INSERT INTO disease_medications (disease_id, medication_id, usage_type, dosage_guidance, notes, is_standard_protocol)
SELECT dt.id, (SELECT id FROM medications WHERE name = '沙丁胺醇' LIMIT 1), 'second_line', '必要时 1-2揿 吸入', '短效支气管扩张剂，缓解急性症状', FALSE FROM disease_types dt WHERE dt.name = '慢性阻塞性肺疾病';

INSERT INTO disease_medications (disease_id, medication_id, usage_type, dosage_guidance, notes, is_standard_protocol)
SELECT dt.id, (SELECT id FROM medications WHERE name = '福莫特罗' LIMIT 1), 'first_line', '1-2揿 每日2次 吸入', '长效支气管扩张剂，维持治疗', TRUE FROM disease_types dt WHERE dt.name = '慢性阻塞性肺疾病';

INSERT INTO disease_medications (disease_id, medication_id, usage_type, dosage_guidance, notes, is_standard_protocol)
SELECT dt.id, (SELECT id FROM medications WHERE name = '噻托溴铵' LIMIT 1), 'first_line', '18μg 每日1次 吸入', '长效抗胆碱能药', TRUE FROM disease_types dt WHERE dt.name = '慢性阻塞性肺疾病';

INSERT INTO disease_medications (disease_id, medication_id, usage_type, dosage_guidance, notes, is_standard_protocol)
SELECT dt.id, (SELECT id FROM medications WHERE name = '布地奈德' LIMIT 1), 'adjunctive', '1-2揿 每日2次 吸入', '吸入性糖皮质激素，抗炎治疗', FALSE FROM disease_types dt WHERE dt.name = '慢性阻塞性肺疾病';

-- 心力衰竭相关药品
INSERT INTO disease_medications (disease_id, medication_id, usage_type, dosage_guidance, notes, is_standard_protocol)
SELECT dt.id, (SELECT id FROM medications WHERE name = '呋塞米' LIMIT 1), 'first_line', '20-40mg 每日1-2次 口服', '袢利尿剂，减轻水钠潴留', TRUE FROM disease_types dt WHERE dt.name = '心力衰竭';

INSERT INTO disease_medications (disease_id, medication_id, usage_type, dosage_guidance, notes, is_standard_protocol)
SELECT dt.id, (SELECT id FROM medications WHERE name = '螺内酯' LIMIT 1), 'adjunctive', '20-40mg 每日1-2次 口服', '保钾利尿剂，常与呋塞米联用', FALSE FROM disease_types dt WHERE dt.name = '心力衰竭';

INSERT INTO disease_medications (disease_id, medication_id, usage_type, dosage_guidance, notes, is_standard_protocol)
SELECT dt.id, (SELECT id FROM medications WHERE name = '培哚普利' LIMIT 1), 'first_line', '2-4mg 每日1次 口服', 'ACEI类降压药，改善心室重构', TRUE FROM disease_types dt WHERE dt.name = '心力衰竭';

INSERT INTO disease_medications (disease_id, medication_id, usage_type, dosage_guidance, notes, is_standard_protocol)
SELECT dt.id, (SELECT id FROM medications WHERE name = '比索洛尔' LIMIT 1), 'adjunctive', '1.25-5mg 每日1次 口服', 'β1受体阻滞剂，降低心率、减少心肌耗氧', FALSE FROM disease_types dt WHERE dt.name = '心力衰竭';

-- ============================================================================
-- 2. 疾病-检查关系数据 (disease_lab_tests)
-- ============================================================================

-- 高血压相关检查
INSERT INTO disease_lab_tests (disease_id, lab_test_id, test_purpose, importance, frequency_recommendation, notes)
SELECT dt.id, (SELECT id FROM lab_tests WHERE code = 'SBP' LIMIT 1), 'monitoring', 5, '每次就诊时测量，家庭监测每日', '评估血压控制情况' FROM disease_types dt WHERE dt.name = '高血压';

INSERT INTO disease_lab_tests (disease_id, lab_test_id, test_purpose, importance, frequency_recommendation, notes)
SELECT dt.id, (SELECT id FROM lab_tests WHERE code = 'ECG' LIMIT 1), 'diagnosis', 4, '诊断时检查，随访时根据需要', '评估左心室肥厚、心律失常' FROM disease_types dt WHERE dt.name = '高血压';

INSERT INTO disease_lab_tests (disease_id, lab_test_id, test_purpose, importance, frequency_recommendation, notes)
SELECT dt.id, (SELECT id FROM lab_tests WHERE name = '尿常规' LIMIT 1), 'monitoring', 3, '每年至少1次', '评估高血压肾损害' FROM disease_types dt WHERE dt.name = '高血压';

-- 糖尿病相关检查
INSERT INTO disease_lab_tests (disease_id, lab_test_id, test_purpose, importance, frequency_recommendation, notes)
SELECT dt.id, (SELECT id FROM lab_tests WHERE code = 'FBG' LIMIT 1), 'monitoring', 5, '每3个月检测1次', '评估血糖控制情况' FROM disease_types dt WHERE dt.name = '糖尿病';

INSERT INTO disease_lab_tests (disease_id, lab_test_id, test_purpose, importance, frequency_recommendation, notes)
SELECT dt.id, (SELECT id FROM lab_tests WHERE code = 'HBA1C' LIMIT 1), 'monitoring', 5, '每3-6个月检测1次', '评估近3个月平均血糖控制' FROM disease_types dt WHERE dt.name = '糖尿病';

INSERT INTO disease_lab_tests (disease_id, lab_test_id, test_purpose, importance, frequency_recommendation, notes)
SELECT dt.id, (SELECT id FROM lab_tests WHERE code = 'UA' LIMIT 1), 'monitoring', 3, '每年检测1次', '评估糖尿病肾病并发症' FROM disease_types dt WHERE dt.name = '糖尿病';

INSERT INTO disease_lab_tests (disease_id, lab_test_id, test_purpose, importance, notes)
SELECT dt.id, (SELECT id FROM lab_tests WHERE name = '尿微量白蛋白' LIMIT 1), 'screening', 3, '早期发现糖尿病肾病' FROM disease_types dt WHERE dt.name = '糖尿病';

-- 冠心病相关检查
INSERT INTO disease_lab_tests (disease_id, lab_test_id, test_purpose, importance, notes)
SELECT dt.id, (SELECT id FROM lab_tests WHERE code = 'ECG' LIMIT 1), 'diagnosis', 5, '诊断及随访时检查', '评估心肌缺血、心律失常' FROM disease_types dt WHERE dt.name = '冠心病';

INSERT INTO disease_lab_tests (disease_id, lab_test_id, test_purpose, importance, notes)
SELECT dt.id, (SELECT id FROM lab_tests WHERE name = '心脏彩超' LIMIT 1), 'diagnosis', 4, '诊断时检查', '评估心脏结构和功能' FROM disease_types dt WHERE dt.name = '冠心病';

INSERT INTO disease_lab_tests (disease_id, lab_test_id, test_purpose, importance, notes)
SELECT dt.id, (SELECT id FROM lab_tests WHERE code = 'CCT' LIMIT 1), 'diagnosis', 4, '诊断时检查', '评估冠状动脉钙化积分' FROM disease_types dt WHERE dt.name = '冠心病';

INSERT INTO disease_lab_tests (disease_id, lab_test_id, test_purpose, importance, notes)
SELECT dt.id, (SELECT id FROM lab_tests WHERE name = '冠状动脉造影' LIMIT 1), 'diagnosis', 5, '诊断时检查，金标准', '评估冠状动脉狭窄程度，决定血运重建策略' FROM disease_types dt WHERE dt.name = '冠心病';

INSERT INTO disease_lab_tests (disease_id, lab_test_id, test_purpose, importance, notes)
SELECT dt.id, (SELECT id FROM lab_tests WHERE code = 'EST' LIMIT 1), 'diagnosis', 3, '诊断时检查', '评估运动诱发的心肌缺血' FROM disease_types dt WHERE dt.name = '冠心病';

-- COPD相关检查
INSERT INTO disease_lab_tests (disease_id, lab_test_id, test_purpose, importance, notes)
SELECT dt.id, (SELECT id FROM lab_tests WHERE name = '肺功能检查' LIMIT 1), 'diagnosis', 5, '诊断时检查，定期复查', '评估气流受限程度，诊断及分级' FROM disease_types dt WHERE dt.name = '慢性阻塞性肺疾病';

INSERT INTO disease_lab_tests (disease_id, lab_test_id, test_purpose, importance, notes)
SELECT dt.id, (SELECT id FROM lab_tests WHERE name = '胸部X光' LIMIT 1), 'diagnosis', 3, '诊断时检查，随访时根据需要', '评估肺过度充气、其他病变' FROM disease_types dt WHERE dt.name = '慢性阻塞性肺疾病';

INSERT INTO disease_lab_tests (disease_id, lab_test_id, test_purpose, importance, notes)
SELECT dt.id, (SELECT id FROM lab_tests WHERE name = '胸部CT' LIMIT 1), 'diagnosis', 4, '诊断时检查，随访时根据需要', '详细评估肺部结构' FROM disease_types dt WHERE dt.name = '慢性阻塞性肺疾病';

INSERT INTO disease_lab_tests (disease_id, lab_test_id, test_purpose, importance, notes)
SELECT dt.id, (SELECT id FROM lab_tests WHERE name = '支气管舒张试验' LIMIT 1), 'diagnosis', 3, '诊断时检查', '评估支气管可逆性' FROM disease_types dt WHERE dt.name = '慢性阻塞性肺疾病';

-- 心力衰竭相关检查
INSERT INTO disease_lab_tests (disease_id, lab_test_id, test_purpose, importance, notes)
SELECT dt.id, (SELECT id FROM lab_tests where code = 'ECG' LIMIT 1), 'diagnosis', 4, '诊断及随访时检查', '评估心律失常、心室肥厚' FROM disease_types dt WHERE dt.name = '心力衰竭';

INSERT INTO disease_lab_tests (disease_id, lab_test_id, test_purpose, importance, notes)
SELECT dt.id, (SELECT id FROM lab_tests WHERE name = '心脏彩超' LIMIT 1), 'diagnosis', 5, '诊断及随访时检查', '评估心脏结构和功能，测量LVEF' FROM disease_types dt WHERE dt.name = '心力衰竭';

INSERT INTO disease_lab_tests (disease_id, lab_test_id, test_purpose, importance, notes)
SELECT dt.id, (SELECT id FROM lab_tests where name = '胸部X光' LIMIT 1), 'diagnosis', 3, '诊断时检查，随访时根据需要', '评估肺淤血、心脏大小' FROM disease_types dt WHERE dt.name = '心力衰竭';

INSERT INTO disease_lab_tests (disease_id, lab_test_id, test_purpose, importance, notes)
SELECT dt.id, (SELECT id FROM lab_tests WHERE code = 'BNP' LIMIT 1), 'diagnosis', 4, '诊断时检查', '评估心力衰竭程度及预后' FROM disease_types dt WHERE dt.name = '心力衰竭';

-- ============================================================================
-- 3. 疾病并发症数据 (disease_complications)
-- ============================================================================

-- 高血压并发症
INSERT INTO disease_complications (disease_id, complication_name, description, probability, risk_factors, prevention_methods, early_symptoms)
SELECT dt.id, '冠心病', '高血压导致冠状动脉粥样硬化，引发冠心病', 'high', '血压控制不良、血脂异常、吸烟、糖尿病', '控制血压、调脂、戒烟、控制血糖', '胸痛、活动后气短' FROM disease_types dt WHERE dt.name = '高血压';

INSERT INTO disease_complications (disease_id, complication_name, description, probability, risk_factors, prevention_methods, early_symptoms)
SELECT dt.id, '心力衰竭', '长期高血压导致心脏负荷增加，引发心力衰竭', 'medium', '血压控制不良、合并其他心脏病', '控制血压、定期心脏检查', '活动后气短、下肢水肿' FROM disease_types dt WHERE dt.name = '高血压';

INSERT INTO disease_complications (disease_id, complication_name, description, probability, risk_factors, prevention_methods, early_symptoms)
SELECT dt.id, '脑卒中', '高血压导致脑血管病变，引发脑卒中', 'medium', '血压控制不良、房颤、颈动脉狭窄', '控制血压、抗血小板治疗', '突发肢体无力、言语障碍' FROM disease_types dt WHERE dt.name = '高血压';

INSERT INTO disease_complications (disease_id, complication_name, description, probability, risk_factors, prevention_methods, early_symptoms)
SELECT dt.id, '肾病', '高血压导致肾小动脉硬化，引发慢性肾病', 'medium', '血压控制不良、糖尿病、长期高血压', '控制血压、定期肾功能检查', '夜尿增多、水肿' FROM disease_types dt WHERE dt.name = '高血压';

INSERT INTO disease_complications (disease_id, complication_name, description, probability, risk_factors, prevention_methods, early_symptoms)
SELECT dt.id, '视网膜病变', '高血压导致眼底血管病变', 'low', '血压控制不良、糖尿病', '控制血压、血糖，定期眼科检查', '视力模糊、眼底出血' FROM disease_types dt WHERE dt.name = '高血压';

-- 糖尿病并发症
INSERT INTO disease_complications (disease_id, complication_name, description, probability, risk_factors, prevention_methods, early_symptoms)
SELECT dt.id, '糖尿病肾病', '糖尿病导致微血管病变，累及肾脏', 'high', '血糖控制不良、病程长、高血压、吸烟', '严格控制血糖、血压、血脂', '微量白蛋白尿、水肿' FROM disease_types dt WHERE dt.name = '糖尿病';

INSERT INTO disease_complications (disease_id, complication_name, description, probability, risk_factors, prevention_methods, early_symptoms)
SELECT dt.id, '糖尿病视网膜病变', '糖尿病导致眼底微血管病变', 'high', '血糖控制不良、病程长、高血压', '严格控制血糖、血压，定期眼科检查', '视力模糊、眼底出血' FROM disease_types dt WHERE dt.name = '糖尿病';

INSERT INTO disease_complications (disease_id, complication_name, description, probability, risk_factors, prevention_methods, early_symptoms)
SELECT dt.id, '糖尿病神经病变', '糖尿病导致周围神经病变', 'medium', '血糖控制不良、病程长', '严格控制血糖', '四肢麻木、刺痛' FROM disease_types dt WHERE dt.name = '糖尿病';

INSERT INTO disease_complications (disease_id, complication_name, description, probability, risk_factors, prevention_methods, early_symptoms)
SELECT dt.id, '糖尿病足', '糖尿病导致下肢血管神经病变，易形成溃疡', 'medium', '血糖控制不良、周围神经病变、外周动脉疾病', '足部护理、严格控制血糖', '足部溃疡、感染' FROM disease_types dt WHERE dt.name = '糖尿病';

-- 冠心病并发症
INSERT INTO disease_complications (disease_id, complication_name, description, probability, risk_factors, prevention_methods, early_symptoms)
SELECT dt.id, '心律失常', '冠心病导致心肌缺血，引发心律失常', 'medium', '心肌缺血范围大、心肌梗死史', '血运重建、药物治疗', '心悸、头晕' FROM disease_types dt WHERE dt.name = '冠心病';

INSERT INTO disease_complications (disease_id, complication_name, description, probability, risk_factors, prevention_methods, early_symptoms)
SELECT dt.id, '心力衰竭', '冠心病导致心肌收缩功能减退', 'high', '广泛心肌梗死、长期缺血', '血运重建、药物治疗', '活动后气短、水肿' FROM disease_types dt WHERE dt.name = '冠心病';

INSERT INTO disease_complications (disease_id, complication_name, description, probability, risk_factors, prevention_methods, early_symptoms)
SELECT dt.id, '心源性猝死', '冠心病导致恶性心律失常，引发猝死', 'low', '广泛心肌梗死、室性心律失常', '血运重建、ICD植入', '突发意识丧失' FROM disease_types dt WHERE dt.name = '冠心病';

-- COPD并发症
INSERT INTO disease_complications (disease_id, complication_name, description, probability, risk_factors, prevention_methods, early_symptoms)
SELECT dt.id, '慢性呼吸衰竭', 'COPD导致肺功能进行性下降', 'high', '重度COPD、急性加重频繁', '戒烟、规范治疗、康复训练', '严重气短、发绀' FROM disease_types dt WHERE dt.name = '慢性阻塞性肺疾病';

INSERT INTO disease_complications (disease_id, complication_name, description, probability, risk_factors, prevention_methods, early_symptoms)
SELECT dt.id, '肺动脉高压', 'COPD导致肺动脉压力增高', 'medium', '重度COPD、长期缺氧', '长期氧疗、治疗原发病', '气短加重、水肿' FROM disease_types dt WHERE dt.name = '慢性阻塞性肺疾病';

INSERT INTO disease_complications (disease_id, complication_name, description, probability, risk_factors, prevention_methods, early_symptoms)
SELECT dt.id, '肺源性心脏病', 'COPD导致肺动脉高压，累及右心', 'medium', '重度COPD、长期缺氧', '治疗原发病、氧疗', '下肢水肿、颈静脉怒张' FROM disease_types dt WHERE dt.name = '慢性阻塞性肺疾病';

-- 心力衰竭并发症
INSERT INTO disease_complications (disease_id, complication_name, description, probability, risk_factors, prevention_methods, early_symptoms)
SELECT dt.id, '肾功能不全', '心衰导致肾脏灌注不足', 'medium', '严重心衰、低血压、老年人', '治疗心衰、维持肾脏灌注', '尿量减少、血肌酐升高' FROM disease_types dt WHERE dt.name = '心力衰竭';

INSERT INTO disease_complications (disease_id, complication_name, description, probability, risk_factors, prevention_methods, early_symptoms)
SELECT dt.id, '肝淤血', '右心衰导致肝静脉淤血', 'low', '重度右心衰', '治疗右心衰', '肝大、黄疸' FROM disease_types dt WHERE dt.name = '心力衰竭';

SELECT 'Disease relations data inserted successfully!' as status;
