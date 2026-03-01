// 健康管理系统知识图谱数据导入脚本
// 导入日期: 2026-03-01

// ============================================================================
// 1. 创建疾病节点
// ============================================================================

// 心血管疾病
CREATE (d1:Disease {
  code: 'I10',
  name: '高血压',
  category: '心血管疾病',
  description: '血液在血管中流动时对血管壁造成的压力值持续高于正常值的疾病',
  severity: '中度',
  isChronic: true,
  isInfectious: false,
  commonSymptoms: '头痛、头晕、耳鸣、心悸',
  treatment: '药物治疗、生活方式干预',
  prevention: '低盐饮食、适量运动、控制体重',
  complications: '心脏病、脑卒中、肾病'
})

CREATE (d2:Disease {
  code: 'I25',
  name: '冠心病',
  category: '心血管疾病',
  description: '冠状动脉粥样硬化性心脏病，冠状动脉狭窄导致心肌缺血',
  severity: '重度',
  isChronic: true,
  isInfectious: false,
  commonSymptoms: '胸痛、胸闷、心悸、气短',
  treatment: '药物治疗、介入治疗、搭桥手术',
  prevention: '控制血压、血脂、血糖，戒烟限酒',
  complications: '心肌梗死、心力衰竭、心律失常'
})

CREATE (d3:Disease {
  code: 'I50',
  name: '心力衰竭',
  category: '心血管疾病',
  description: '心脏泵血功能减退，无法满足身体代谢需要',
  severity: '重度',
  isChronic: true,
  isInfectious: false,
  commonSymptoms: '呼吸困难、乏力、水肿、咳嗽',
  treatment: '药物治疗、器械治疗、心脏移植',
  prevention: '控制高血压、冠心病，避免感染',
  complications: '肺水肿、肾衰竭、心律失常'
})

// 代谢疾病
CREATE (d4:Disease {
  code: 'E11',
  name: '2型糖尿病',
  category: '代谢疾病',
  description: '胰岛素抵抗和胰岛素分泌不足导致的血糖升高',
  severity: '中度',
  isChronic: true,
  isInfectious: false,
  commonSymptoms: '多饮、多尿、多食、体重下降',
  treatment: '口服降糖药、胰岛素、生活方式干预',
  prevention: '控制体重、健康饮食、规律运动',
  complications: '糖尿病足、肾病、视网膜病变'
})

CREATE (d5:Disease {
  code: 'E78',
  name: '高脂血症',
  category: '代谢疾病',
  description: '血液中胆固醇或甘油三酯水平升高',
  severity: '轻度',
  isChronic: true,
  isInfectious: false,
  commonSymptoms: '通常无症状，可能有黄色瘤',
  treatment: '药物治疗、饮食控制、运动',
  prevention: '低脂饮食、控制体重、戒烟限酒',
  complications: '动脉粥样硬化、冠心病、脑卒中'
})

CREATE (d6:Disease {
  code: 'M10',
  name: '痛风',
  category: '代谢疾病',
  description: '嘌呤代谢紊乱导致尿酸升高，尿酸盐沉积关节',
  severity: '中度',
  isChronic: true,
  isInfectious: false,
  commonSymptoms: '关节剧痛、红肿、发热',
  treatment: '急性期止痛、降尿酸治疗、饮食控制',
  prevention: '低嘌呤饮食、多饮水、控制体重',
  complications: '痛风石、肾结石、肾损害'
})

// 呼吸疾病
CREATE (d7:Disease {
  code: 'J44',
  name: '慢阻肺',
  category: '呼吸疾病',
  description: '慢性阻塞性肺疾病，气流受限不可逆',
  severity: '重度',
  isChronic: true,
  isInfectious: false,
  commonSymptoms: '慢性咳嗽、咳痰、气短、呼吸困难',
  treatment: '支气管扩张剂、糖皮质激素、氧疗',
  prevention: '戒烟、避免空气污染、预防感染',
  complications: '肺心病、呼吸衰竭、气胸'
})

CREATE (d8:Disease {
  code: 'J45',
  name: '哮喘',
  category: '呼吸疾病',
  description: '气道慢性炎症导致气道高反应性和可逆性气流受限',
  severity: '中度',
  isChronic: true,
  isInfectious: false,
  commonSymptoms: '喘息、呼吸困难、胸闷、咳嗽',
  treatment: '吸入糖皮质激素、支气管扩张剂、避免诱因',
  prevention: '避免过敏原、预防感染、规律用药',
  complications: '气胸、呼吸衰竭、肺部感染'
})

// 肾脏疾病
CREATE (d9:Disease {
  code: 'N18',
  name: '慢性肾病',
  category: '肾脏疾病',
  description: '肾小球滤过率持续降低，肾功能进行性下降',
  severity: '重度',
  isChronic: true,
  isInfectious: false,
  commonSymptoms: '乏力、食欲不振、水肿、贫血',
  treatment: '延缓进展、控制血压血糖、透析、移植',
  prevention: '控制血压血糖、避免肾毒性药物、定期检查',
  complications: '尿毒症、心血管疾病、贫血'
})

// 神经疾病
CREATE (d10:Disease {
  code: 'I69',
  name: '脑卒中后遗症',
  category: '神经疾病',
  description: '脑卒中后遗留的神经功能缺损症状',
  severity: '重度',
  isChronic: true,
  isInfectious: false,
  commonSymptoms: '偏瘫、失语、吞咽困难、认知障碍',
  treatment: '康复治疗、药物治疗、预防复发',
  prevention: '控制高血压、房颤抗凝、健康生活方式',
  complications: '肺炎、压疮、深静脉血栓'
})

// ============================================================================
// 2. 创建药物节点
// ============================================================================

// 降压药
CREATE (m1:Medication {
  code: 'M001',
  genericName: '氨氯地平',
  brandName: '络活喜',
  category: '降压药',
  dosageForm: '片剂',
  description: '钙离子拮抗剂，用于高血压和冠心病',
  indications: '高血压、冠心病、心绞痛',
  contraindications: '严重低血压、心源性休克',
  dosage: '5-10mg，每日1次',
  precautions: '肝功能不全慎用，避免葡萄柚汁',
  isPrescription: true
})

CREATE (m2:Medication {
  code: 'M002',
  genericName: '缬沙坦',
  brandName: '代文',
  category: '降压药',
  dosageForm: '胶囊',
  description: '血管紧张素II受体拮抗剂，用于高血压',
  indications: '高血压、心力衰竭',
  contraindications: '妊娠、严重肝肾功能不全',
  dosage: '80-160mg，每日1次',
  precautions: '定期监测肾功能和血钾',
  isPrescription: true
})

// 降糖药
CREATE (m3:Medication {
  code: 'M003',
  genericName: '二甲双胍',
  brandName: '格华止',
  category: '降糖药',
  dosageForm: '片剂',
  description: '双胍类降糖药，2型糖尿病一线用药',
  indications: '2型糖尿病',
  contraindications: '肾功能不全、肝功能不全、缺氧',
  dosage: '500-2000mg，分2-3次服用',
  precautions: '餐中或餐后服用，监测肾功能',
  isPrescription: true
})

CREATE (m4:Medication {
  code: 'M004',
  genericName: '胰岛素',
  brandName: '诺和灵',
  category: '降糖药',
  dosageForm: '注射液',
  description: '胰岛素制剂，用于1型和2型糖尿病',
  indications: '1型糖尿病、2型糖尿病、妊娠糖尿病',
  contraindications: '低血糖',
  dosage: '根据血糖调整剂量',
  precautions: '冷藏保存，避免冻结，定期监测血糖',
  isPrescription: true
})

// 降脂药
CREATE (m5:Medication {
  code: 'M005',
  genericName: '阿托伐他汀',
  brandName: '立普妥',
  category: '降脂药',
  dosageForm: '片剂',
  description: '他汀类降脂药，降低胆固醇',
  indications: '高胆固醇血症、冠心病预防',
  contraindications: '活动性肝病、妊娠',
  dosage: '10-80mg，每日1次',
  precautions: '晚餐时服用，定期监测肝功能',
  isPrescription: true
})

// 抗血小板药
CREATE (m6:Medication {
  code: 'M006',
  genericName: '阿司匹林',
  brandName: '拜阿司匹灵',
  category: '抗血小板药',
  dosageForm: '肠溶片',
  description: '抗血小板药物，预防血栓形成',
  indications: '心脑血管疾病预防',
  contraindications: '消化道溃疡、出血倾向',
  dosage: '75-100mg，每日1次',
  precautions: '餐后服用，注意出血风险',
  isPrescription: true
})

// ============================================================================
// 3. 创建症状节点
// ============================================================================

CREATE (s1:Symptom {
  code: 'S001',
  name: '头痛',
  description: '头部疼痛不适',
  severity: '轻度至重度',
  bodyPart: '头部'
})

CREATE (s2:Symptom {
  code: 'S002',
  name: '头晕',
  description: '头昏眼花，站立不稳',
  severity: '轻度至中度',
  bodyPart: '头部'
})

CREATE (s3:Symptom {
  code: 'S003',
  name: '胸痛',
  description: '胸部疼痛不适',
  severity: '中度至重度',
  bodyPart: '胸部'
})

CREATE (s4:Symptom {
  code: 'S004',
  name: '呼吸困难',
  description: '气短、呼吸费力',
  severity: '中度至重度',
  bodyPart: '呼吸系统'
})

CREATE (s5:Symptom {
  code: 'S005',
  name: '多饮多尿',
  description: '口渴多饮、尿量增多',
  severity: '轻度至中度',
  bodyPart: '全身'
})

CREATE (s6:Symptom {
  code: 'S006',
  name: '乏力',
  description: '全身无力、疲劳',
  severity: '轻度至中度',
  bodyPart: '全身'
})

CREATE (s7:Symptom {
  code: 'S007',
  name: '水肿',
  description: '组织液积聚导致肿胀',
  severity: '轻度至重度',
  bodyPart: '下肢、眼睑'
})

CREATE (s8:Symptom {
  code: 'S008',
  name: '关节痛',
  description: '关节疼痛肿胀',
  severity: '中度至重度',
  bodyPart: '关节'
})

// ============================================================================
// 4. 创建检查节点
// ============================================================================

CREATE (e1:Examination {
  code: 'E001',
  name: '血压测量',
  category: '生命体征',
  description: '测量动脉血压',
  purpose: '评估血压水平，诊断高血压',
  method: '使用血压计测量肱动脉血压',
  frequency: '每日1-2次',
  preparation: '休息5分钟，避免咖啡和吸烟'
})

CREATE (e2:Examination {
  code: 'E002',
  name: '血糖检测',
  category: '血液检查',
  description: '测量血液葡萄糖水平',
  purpose: '评估血糖水平，诊断和监测糖尿病',
  method: '空腹血糖、餐后血糖、糖化血红蛋白',
  frequency: '根据病情，每日1-4次',
  preparation: '空腹血糖需空腹8-10小时'
})

CREATE (e3:Examination {
  code: 'E003',
  name: '血脂检测',
  category: '血液检查',
  description: '测量血液脂质水平',
  purpose: '评估血脂水平，诊断高脂血症',
  method: '抽血检测总胆固醇、甘油三酯、LDL-C、HDL-C',
  frequency: '每3-6个月1次',
  preparation: '空腹12小时'
})

CREATE (e4:Examination {
  code: 'E004',
  name: '肾功能检测',
  category: '血液检查',
  description: '评估肾脏功能',
  purpose: '评估肾功能，诊断肾病',
  method: '检测血肌酐、尿素氮、eGFR',
  frequency: '每3-6个月1次',
  preparation: '无需特殊准备'
})

CREATE (e5:Examination {
  code: 'E005',
  name: '心电图',
  category: '心脏检查',
  description: '记录心脏电活动',
  purpose: '诊断心律失常、心肌缺血',
  method: '体表电极记录心脏电信号',
  frequency: '根据病情，每年1-2次',
  preparation: '避免剧烈运动'
})

// ============================================================================
// 5. 创建指标节点
// ============================================================================

CREATE (i1:Indicator {
  code: 'I001',
  name: '收缩压',
  description: '心脏收缩时的血压',
  unit: 'mmHg',
  normalRange: '<120',
  abnormalHigh: '≥140',
  clinicalSignificance: '收缩压升高提示高血压'
})

CREATE (i2:Indicator {
  code: 'I002',
  name: '舒张压',
  description: '心脏舒张时的血压',
  unit: 'mmHg',
  normalRange: '<80',
  abnormalHigh: '≥90',
  clinicalSignificance: '舒张压升高提示高血压'
})

CREATE (i3:Indicator {
  code: 'I003',
  name: '空腹血糖',
  description: '空腹状态下的血糖水平',
  unit: 'mmol/L',
  normalRange: '3.9-6.1',
  abnormalHigh: '≥7.0',
  clinicalSignificance: '空腹血糖升高提示糖尿病'
})

CREATE (i4:Indicator {
  code: 'I004',
  name: '糖化血红蛋白',
  description: '反映近2-3个月血糖控制情况',
  unit: '%',
  normalRange: '<6.0',
  abnormalHigh: '≥6.5',
  clinicalSignificance: '评估长期血糖控制'
})

CREATE (i5:Indicator {
  code: 'I005',
  name: '总胆固醇',
  description: '血液中总胆固醇水平',
  unit: 'mmol/L',
  normalRange: '<5.18',
  abnormalHigh: '≥6.22',
  clinicalSignificance: '胆固醇升高增加心血管风险'
})

CREATE (i6:Indicator {
  code: 'I006',
  name: 'LDL-C',
  description: '低密度脂蛋白胆固醇',
  unit: 'mmol/L',
  normalRange: '<3.37',
  abnormalHigh: '≥4.14',
  clinicalSignificance: '坏胆固醇，升高导致动脉粥样硬化'
})

CREATE (i7:Indicator {
  code: 'I007',
  name: '肌酐',
  description: '肌肉代谢产物，反映肾功能',
  unit: 'μmol/L',
  normalRange: '44-133',
  abnormalHigh: '>133',
  clinicalSignificance: '肌酐升高提示肾功能损害'
})

CREATE (i8:Indicator {
  code: 'I008',
  name: 'eGFR',
  description: '估算肾小球滤过率',
  unit: 'ml/min/1.73m²',
  normalRange: '≥90',
  abnormalLow: '<60',
  clinicalSignificance: 'eGFR降低提示肾功能下降'
})

// ============================================================================
// 6. 创建关系
// ============================================================================

// 疾病-症状关系
MATCH (d:Disease {code: 'I10'}), (s:Symptom {code: 'S001'}) CREATE (d)-[:CAUSES_SYMPTOM {probability: 0.8}]->(s);
MATCH (d:Disease {code: 'I10'}), (s:Symptom {code: 'S002'}) CREATE (d)-[:CAUSES_SYMPTOM {probability: 0.7}]->(s);
MATCH (d:Disease {code: 'I25'}), (s:Symptom {code: 'S003'}) CREATE (d)-[:CAUSES_SYMPTOM {probability: 0.9}]->(s);
MATCH (d:Disease {code: 'I50'}), (s:Symptom {code: 'S004'}) CREATE (d)-[:CAUSES_SYMPTOM {probability: 0.9}]->(s);
MATCH (d:Disease {code: 'E11'}), (s:Symptom {code: 'S005'}) CREATE (d)-[:CAUSES_SYMPTOM {probability: 0.8}]->(s);
MATCH (d:Disease {code: 'N18'}), (s:Symptom {code: 'S006'}) CREATE (d)-[:CAUSES_SYMPTOM {probability: 0.7}]->(s);
MATCH (d:Disease {code: 'N18'}), (s:Symptom {code: 'S007'}) CREATE (d)-[:CAUSES_SYMPTOM {probability: 0.6}]->(s);
MATCH (d:Disease {code: 'M10'}), (s:Symptom {code: 'S008'}) CREATE (d)-[:CAUSES_SYMPTOM {probability: 0.9}]->(s);

// 疾病-药物关系
MATCH (d:Disease {code: 'I10'}), (m:Medication {code: 'M001'}) CREATE (d)-[:TREATED_BY {efficacy: 'high'}]->(m);
MATCH (d:Disease {code: 'I10'}), (m:Medication {code: 'M002'}) CREATE (d)-[:TREATED_BY {efficacy: 'high'}]->(m);
MATCH (d:Disease {code: 'I25'}), (m:Medication {code: 'M001'}) CREATE (d)-[:TREATED_BY {efficacy: 'medium'}]->(m);
MATCH (d:Disease {code: 'I50'}), (m:Medication {code: 'M002'}) CREATE (d)-[:TREATED_BY {efficacy: 'medium'}]->(m);
MATCH (d:Disease {code: 'E11'}), (m:Medication {code: 'M003'}) CREATE (d)-[:TREATED_BY {efficacy: 'high'}]->(m);
MATCH (d:Disease {code: 'E11'}), (m:Medication {code: 'M004'}) CREATE (d)-[:TREATED_BY {efficacy: 'high'}]->(m);
MATCH (d:Disease {code: 'E78'}), (m:Medication {code: 'M005'}) CREATE (d)-[:TREATED_BY {efficacy: 'high'}]->(m);

// 疾病-检查关系
MATCH (d:Disease {code: 'I10'}), (e:Examination {code: 'E001'}) CREATE (d)-[:REQUIRES_EXAMINATION {priority: 'high'}]->(e);
MATCH (d:Disease {code: 'E11'}), (e:Examination {code: 'E002'}) CREATE (d)-[:REQUIRES_EXAMINATION {priority: 'high'}]->(e);
MATCH (d:Disease {code: 'E78'}), (e:Examination {code: 'E003'}) CREATE (d)-[:REQUIRES_EXAMINATION {priority: 'high'}]->(e);
MATCH (d:Disease {code: 'N18'}), (e:Examination {code: 'E004'}) CREATE (d)-[:REQUIRES_EXAMINATION {priority: 'high'}]->(e);
MATCH (d:Disease {code: 'I25'}), (e:Examination {code: 'E005'}) CREATE (d)-[:REQUIRES_EXAMINATION {priority: 'high'}]->(e);

// 检查-指标关系
MATCH (e:Examination {code: 'E001'}), (i:Indicator {code: 'I001'}) CREATE (e)-[:MEASURES]->(i);
MATCH (e:Examination {code: 'E001'}), (i:Indicator {code: 'I002'}) CREATE (e)-[:MEASURES]->(i);
MATCH (e:Examination {code: 'E002'}), (i:Indicator {code: 'I003'}) CREATE (e)-[:MEASURES]->(i);
MATCH (e:Examination {code: 'E002'}), (i:Indicator {code: 'I004'}) CREATE (e)-[:MEASURES]->(i);
MATCH (e:Examination {code: 'E003'}), (i:Indicator {code: 'I005'}) CREATE (e)-[:MEASURES]->(i);
MATCH (e:Examination {code: 'E003'}), (i:Indicator {code: 'I006'}) CREATE (e)-[:MEASURES]->(i);
MATCH (e:Examination {code: 'E004'}), (i:Indicator {code: 'I007'}) CREATE (e)-[:MEASURES]->(i);
MATCH (e:Examination {code: 'E004'}), (i:Indicator {code: 'I008'}) CREATE (e)-[:MEASURES]->(i);

// 疾病-相关疾病关系（并发症）
MATCH (d1:Disease {code: 'I10'}), (d2:Disease {code: 'I25'}) CREATE (d1)-[:RELATED_TO {type: '并发症', risk: 'high'}]->(d2);
MATCH (d1:Disease {code: 'I10'}), (d2:Disease {code: 'I50'}) CREATE (d1)-[:RELATED_TO {type: '并发症', risk: 'medium'}]->(d2);
MATCH (d1:Disease {code: 'I10'}), (d2:Disease {code: 'N18'}) CREATE (d1)-[:RELATED_TO {type: '并发症', risk: 'medium'}]->(d2);
MATCH (d1:Disease {code: 'E11'}), (d2:Disease {code: 'N18'}) CREATE (d1)-[:RELATED_TO {type: '并发症', risk: 'high'}]->(d2);
MATCH (d1:Disease {code: 'E78'}), (d2:Disease {code: 'I25'}) CREATE (d1)-[:RELATED_TO {type: '危险因素', risk: 'high'}]->(d2);

// 药物-缓解症状关系
MATCH (m:Medication {code: 'M001'}), (s:Symptom {code: 'S001'}) CREATE (m)-[:RELIEVES {efficacy: 'medium'}]->(s);
MATCH (m:Medication {code: 'M001'}), (s:Symptom {code: 'S002'}) CREATE (m)-[:RELIEVES {efficacy: 'medium'}]->(s);
MATCH (m:Medication {code: 'M003'}), (s:Symptom {code: 'S005'}) CREATE (m)-[:RELIEVES {efficacy: 'high'}]->(s);
MATCH (m:Medication {code: 'M004'}), (s:Symptom {code: 'S005'}) CREATE (m)-[:RELIEVES {efficacy: 'high'}]->(s);

// ============================================================================
// 7. 创建索引
// ============================================================================

CREATE INDEX disease_code_index FOR (d:Disease) ON (d.code);
CREATE INDEX disease_name_index FOR (d:Disease) ON (d.name);
CREATE INDEX disease_category_index FOR (d:Disease) ON (d.category);

CREATE INDEX medication_code_index FOR (m:Medication) ON (m.code);
CREATE INDEX medication_name_index FOR (m:Medication) ON (m.genericName);
CREATE INDEX medication_category_index FOR (m:Medication) ON (m.category);

CREATE INDEX symptom_code_index FOR (s:Symptom) ON (s.code);
CREATE INDEX symptom_name_index FOR (s:Symptom) ON (s.name);

CREATE INDEX examination_code_index FOR (e:Examination) ON (e.code);
CREATE INDEX examination_name_index FOR (e:Examination) ON (e.name);

CREATE INDEX indicator_code_index FOR (i:Indicator) ON (i.code);
CREATE INDEX indicator_name_index FOR (i:Indicator) ON (i.name);

// ============================================================================
// 完成
// ============================================================================

// 查询统计
MATCH (d:Disease) RETURN '疾病节点' as type, count(d) as count
UNION
MATCH (m:Medication) RETURN '药物节点' as type, count(m) as count
UNION
MATCH (s:Symptom) RETURN '症状节点' as type, count(s) as count
UNION
MATCH (e:Examination) RETURN '检查节点' as type, count(e) as count
UNION
MATCH (i:Indicator) RETURN '指标节点' as type, count(i) as count;
