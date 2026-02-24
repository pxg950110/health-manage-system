-- 症状库测试数据
-- Symptoms Data
-- 按身体系统分类，共200+条症状数据

-- ============================================================================
-- 1. 全身症状 (20条)
-- ============================================================================
INSERT INTO symptoms (name, name_en, category, description, severity_levels, related_diseases) VALUES
('发热', 'Fever', 'general', '体温升高超过正常范围', '["低热", "中度发热", "高热"]'::jsonb, '[]'::jsonb),
('乏力', 'Fatigue', 'general', '全身无力，精神不振', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb),
('体重下降', 'Weight loss', 'general', '不明原因的体重减轻', '["轻度", "中度", "重度"]'::jsonb, '[]'::jsonb),
('盗汗', 'Night sweats', 'general', '夜间出汗过多', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb),
('消瘦', 'Emaciation', 'general', '体重明显低于正常标准', '["轻度", "中度", "重度"]'::jsonb, '[]'::jsonb),
('食欲不振', 'Loss of appetite', 'general', '进食欲望减退或消失', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb),
('体重增加', 'Weight gain', 'general', '体重异常增加', '["轻度", "中度", "重度"]'::jsonb, '[]'::jsonb),
('淋巴结肿大', 'Lymphadenopathy', 'general', '淋巴结异常增大', '["轻度", "中度", "重度"]'::jsonb, '[]'::jsonb),
('关节痛', 'Joint pain', 'general', '关节部位疼痛', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb),
('肌肉痛', 'Muscle pain', 'general', '肌肉组织疼痛', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb),
('皮疹', 'Rash', 'general', '皮肤出现异常疹子', '["轻度", "中度", "严重"]'::jsonb, '[]'::jsonb),
('皮肤瘙痒', 'Pruritus', 'general', '皮肤瘙痒难忍', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb),
('面色苍白', 'Pallor', 'general', '皮肤黏膜颜色苍白', '["轻度", "中度", "重度"]'::jsonb, '[]'::jsonb),
('黄疸', 'Jaundice', 'general', '皮肤黏膜黄染', '["轻度", "中度", "重度"]'::jsonb, '[]'::jsonb),
('水肿', 'Edema', 'general', '组织间隙过多液体积聚', '["轻度", "中度", "重度"]'::jsonb, '[]'::jsonb),
('贫血', 'Anemia', 'general', '血红蛋白含量降低', '["轻度", "中度", "重度"]'::jsonb, '[]'::jsonb),
('出血倾向', 'Bleeding tendency', 'general', '容易出血不止', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb),
('易疲劳', 'Easy fatigue', 'general', '活动后容易疲劳', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb),
('睡眠障碍', 'Sleep disorder', 'general', '入睡困难或睡眠质量差', '["轻度", "中度", "严重"]'::jsonb, '[]'::jsonb),
('多汗', 'Hyperhidrosis', 'general', '出汗异常增多', '["轻微", "中度", "严重"]'::jsonb, '[]'::jsonb);

-- ============================================================================
-- 2. 呼吸系统症状 (30条)
-- ============================================================================
INSERT INTO symptoms (name, name_en, category, body_part, description, related_diseases) VALUES
('咳嗽', 'Cough', 'respiratory', 'chest', '呼吸道保护性反射动作', '[]'::jsonb),
('咳痰', 'Sputum', 'respiratory', 'chest', '咳嗽伴随痰液排出', '[]'::jsonb),
('呼吸困难', 'Dyspnea', 'respiratory', 'chest', '呼吸费力或呼吸急促', '[]'::jsonb),
('喘息', 'Wheezing', 'respiratory', 'chest', '呼吸时发出哮鸣音', '[]'::jsonb),
('胸闷', 'Chest tightness', 'respiratory', 'chest', '胸部压迫感或憋闷感', '[]'::jsonb),
('气短', 'Shortness of breath', 'respiratory', 'chest', '呼吸时感觉空气不足', '[]'::jsonb),
('咳血', 'Hemoptysis', 'respiratory', 'chest', '咳嗽时咳出血液', '[]'::jsonb),
('胸痛', 'Chest pain', 'respiratory', 'chest', '胸部区域疼痛', '[]'::jsonb),
('发绀', 'Cyanosis', 'respiratory', 'chest', '皮肤黏膜呈青紫色', '[]'::jsonb),
('鼻塞', 'Nasal congestion', 'respiratory', 'head', '鼻腔通气不畅', '[]'::jsonb),
('流鼻涕', 'Rhinorrhea', 'respiratory', 'head', '鼻腔分泌物增多', '[]'::jsonb),
('打喷嚏', 'Sneezing', 'respiratory', 'head', '鼻腔保护性反射', '[]'::jsonb),
('咽喉痛', 'Sore throat', 'respiratory', 'chest', '咽部疼痛不适', '[]'::jsonb),
('声音嘶哑', 'Hoarseness', 'respiratory', 'chest', '发声异常或声音改变', '[]'::jsonb),
('呼吸急促', 'Tachypnea', 'respiratory', 'chest', '呼吸频率加快', '[]'::jsonb),
('呼吸减慢', 'Bradypnea', 'respiratory', 'chest', '呼吸频率减慢', '[]'::jsonb),
('潮式呼吸', 'Cheyne-Stokes respiration', 'respiratory', 'chest', '呼吸周期性变化', '[]'::jsonb),
('端坐呼吸', 'Orthopnea', 'respiratory', 'chest', '平卧时呼吸困难加重', '[]'::jsonb),
('夜间阵发性呼吸困难', 'Paroxysmal nocturnal dyspnea', 'respiratory', 'chest', '夜间突然出现的呼吸困难', '[]'::jsonb),
('杵状指', 'Clubbing', 'respiratory', 'limb', '手指或脚趾末端膨大', '[]'::jsonb),
('桶状胸', 'Barrel chest', 'respiratory', 'chest', '胸廓前后径增大', '[]'::jsonb),
('呼吸音减弱', 'Diminished breath sounds', 'respiratory', 'chest', '肺部呼吸音降低', '[]'::jsonb),
('干啰音', 'Dry rales', 'respiratory', 'chest', '呼吸时附加的干性音', '[]'::jsonb),
('湿啰音', 'Moist rales', 'respiratory', 'chest', '呼吸时附加的湿性音', '[]'::jsonb),
('胸膜摩擦音', 'Pleural friction rub', 'respiratory', 'chest', '胸膜摩擦产生的声音', '[]'::jsonb),
('呼吸性酸中毒', 'Respiratory acidosis', 'respiratory', 'chest', '血液pH值降低', '[]'::jsonb),
('低氧血症', 'Hypoxemia', 'respiratory', 'chest', '血液氧含量降低', '[]'::jsonb),
('高碳酸血症', 'Hypercapnia', 'respiratory', 'chest', '血液二氧化碳分压升高', '[]'::jsonb),
('呼吸衰竭', 'Respiratory failure', 'respiratory', 'chest', '呼吸功能严重障碍', '[]'::jsonb),
('肺不张', 'Atelectasis', 'respiratory', 'chest', '肺组织膨胀不全', '[]'::jsonb);

-- ============================================================================
-- 3. 心血管系统症状 (25条)
-- ============================================================================
INSERT INTO symptoms (name, name_en, category, body_part, description, related_diseases) VALUES
('心悸', 'Palpitations', 'cardiovascular', 'chest', '心跳异常感觉', '[]'::jsonb),
('心动过速', 'Tachycardia', 'cardiovascular', 'chest', '心率超过100次/分', '[]'::jsonb),
('心动过缓', 'Bradycardia', 'cardiovascular', 'chest', '心率低于60次/分', '[]'::jsonb),
('心律不齐', 'Arrhythmia', 'cardiovascular', 'chest', '心跳节律异常', '[]'::jsonb),
('心绞痛', 'Angina', 'cardiovascular', 'chest', '心肌缺血引起的胸痛', '[]'::jsonb),
('心肌梗死', 'Myocardial infarction', 'cardiovascular', 'chest', '心肌坏死性改变', '[]'::jsonb),
('心脏杂音', 'Heart murmur', 'cardiovascular', 'chest', '心音异常附加音', '[]'::jsonb),
('心包摩擦音', 'Pericardial friction rub', 'cardiovascular', 'chest', '心包摩擦产生的声音', '[]'::jsonb),
('颈静脉怒张', 'Jugular vein distention', 'cardiovascular', 'head', '颈静脉异常充盈', '[]'::jsonb),
('肝颈静脉回流征阳性', 'Hepatojugular reflux', 'cardiovascular', 'abdomen', '按压肝区颈静脉怒张加重', '[]'::jsonb),
('周围水肿', 'Peripheral edema', 'cardiovascular', 'limb', '四肢末端水肿', '[]'::jsonb),
('肺水肿', 'Pulmonary edema', 'cardiovascular', 'chest', '肺组织液体积聚', '[]'::jsonb),
('端坐呼吸', 'Orthopnea', 'cardiovascular', 'chest', '需坐起才能缓解呼吸困难', '[]'::jsonb),
('阵发性夜间呼吸困难', 'PND', 'cardiovascular', 'chest', '睡眠中突然憋醒', '[]'::jsonb),
('心源性休克', 'Cardiogenic shock', 'cardiovascular', 'chest', '心泵功能衰竭', '[]'::jsonb),
('心力衰竭', 'Heart failure', 'cardiovascular', 'chest', '心脏泵血功能减退', '[]'::jsonb),
('心房颤动', 'Atrial fibrillation', 'cardiovascular', 'chest', '房性心律失常', '[]'::jsonb),
('心室颤动', 'Ventricular fibrillation', 'cardiovascular', 'chest', '室性致命性心律失常', '[]'::jsonb),
('心脏扩大', 'Cardiomegaly', 'cardiovascular', 'chest', '心脏体积增大', '[]'::jsonb),
('心包积液', 'Pericardial effusion', 'cardiovascular', 'chest', '心包腔液体增多', '[]'::jsonb),
('心内膜炎', 'Endocarditis', 'cardiovascular', 'chest', '心内膜感染性炎症', '[]'::jsonb),
('心包炎', 'Pericarditis', 'cardiovascular', 'chest', '心包炎症', '[]'::jsonb),
('主动脉瓣狭窄', 'Aortic stenosis', 'cardiovascular', 'chest', '主动脉瓣口狭窄', '[]'::jsonb),
('二尖瓣关闭不全', 'Mitral regurgitation', 'cardiovascular', 'chest', '二尖瓣关闭异常', '[]'::jsonb),
('三尖瓣狭窄', 'Tricuspid stenosis', 'cardiovascular', 'chest', '三尖瓣口狭窄', '[]'::jsonb);

-- ============================================================================
-- 4. 消化系统症状 (35条)
-- ============================================================================
INSERT INTO symptoms (name, name_en, category, body_part, description, related_diseases) VALUES
('恶心', 'Nausea', 'digestive', 'abdomen', '上腹部不适想吐感', '[]'::jsonb),
('呕吐', 'Vomiting', 'digestive', 'abdomen', '胃内容物反流排出', '[]'::jsonb),
('腹痛', 'Abdominal pain', 'digestive', 'abdomen', '腹部区域疼痛', '[]'::jsonb),
('腹泻', 'Diarrhea', 'digestive', 'abdomen', '大便次数增多且稀薄', '[]'::jsonb),
('便秘', 'Constipation', 'digestive', 'abdomen', '排便困难或次数减少', '[]'::jsonb),
('腹胀', 'Abdominal distension', 'digestive', 'abdomen', '腹部膨隆不适', '[]'::jsonb),
('反酸', 'Acid reflux', 'digestive', 'abdomen', '胃酸反流至食管', '[]'::jsonb),
('烧心', 'Heartburn', 'digestive', 'abdomen', '胸骨后烧灼感', '[]'::jsonb),
('吞咽困难', 'Dysphagia', 'digestive', 'abdomen', '吞咽食物时受阻', '[]'::jsonb),
('食欲不振', 'Anorexia', 'digestive', 'abdomen', '进食欲望减退', '[]'::jsonb),
('早饱', 'Early satiety', 'digestive', 'abdomen', '进食少量即感饱胀', '[]'::jsonb),
('嗳气', 'Belching', 'digestive', 'abdomen', '胃内气体排出', '[]'::jsonb),
('呕血', 'Hematemesis', 'digestive', 'abdomen', '呕吐物含血液', '[]'::jsonb),
('黑便', 'Melena', 'digestive', 'abdomen', '大便呈柏油样黑色', '[]'::jsonb),
('便血', 'Hematochezia', 'digestive', 'abdomen', '大便带血', '[]'::jsonb),
('黄疸', 'Jaundice', 'digestive', 'abdomen', '皮肤巩膜黄染', '[]'::jsonb),
('肝区疼痛', 'Hepatic pain', 'digestive', 'abdomen', '右上腹疼痛', '[]'::jsonb),
('脾大', 'Splenomegaly', 'digestive', 'abdomen', '脾脏肿大', '[]'::jsonb),
('腹水', 'Ascites', 'digestive', 'abdomen', '腹腔积液', '[]'::jsonb),
('肝掌', 'Palmar erythema', 'digestive', 'limb', '手掌红斑', '[]'::jsonb),
('蜘蛛痣', 'Spider angioma', 'digestive', 'body', '皮肤蜘蛛状血管痣', '[]'::jsonb),
('厌油腻', 'Fatty food intolerance', 'digestive', 'abdomen', '厌恶油腻食物', '[]'::jsonb),
('口苦', 'Bitter taste', 'digestive', 'head', '口腔有苦味感', '[]'::jsonb),
('口臭', 'Halitosis', 'digestive', 'head', '口腔异味', '[]'::jsonb),
('胃痛', 'Gastralgia', 'digestive', 'abdomen', '上腹部疼痛', '[]'::jsonb),
('胃胀', 'Gastric distension', 'digestive', 'abdomen', '上腹部饱胀感', '[]'::jsonb),
('胃酸过多', 'Gastric acidity', 'digestive', 'abdomen', '胃酸分泌增多', '[]'::jsonb),
('消化不良', 'Dyspepsia', 'digestive', 'abdomen', '消化功能障碍', '[]'::jsonb),
('肠鸣', 'Borborygmus', 'digestive', 'abdomen', '肠蠕动音亢进', '[]'::jsonb),
('里急后重', 'Tenesmus', 'digestive', 'abdomen', '排便后仍感便意', '[]'::jsonb),
('粘液脓血便', 'Mucopurulent stool', 'digestive', 'abdomen', '大便含粘液脓血', '[]'::jsonb),
('脂肪泻', 'Steatorrhea', 'digestive', 'abdomen', '大便含过多脂肪', '[]'::jsonb),
('乳糖不耐症', 'Lactose intolerance', 'digestive', 'abdomen', '乳糖消化障碍', '[]'::jsonb),
('胃炎', 'Gastritis', 'digestive', 'abdomen', '胃黏膜炎症', '[]'::jsonb),
('胃溃疡', 'Gastric ulcer', 'digestive', 'abdomen', '胃黏膜溃疡', '[]'::jsonb),
('十二指肠溃疡', 'Duodenal ulcer', 'digestive', 'abdomen', '十二指肠黏膜溃疡', '[]'::jsonb);

-- ============================================================================
-- 5. 神经系统症状 (30条)
-- ============================================================================
INSERT INTO symptoms (name, name_en, category, body_part, description, related_diseases) VALUES
('头痛', 'Headache', 'nervous', 'head', '头部疼痛不适', '[]'::jsonb),
('头晕', 'Dizziness', 'nervous', 'head', '头重脚轻感', '[]'::jsonb),
('眩晕', 'Vertigo', 'nervous', 'head', '自身旋转感', '[]'::jsonb),
('失眠', 'Insomnia', 'nervous', 'head', '入睡困难或睡眠障碍', '[]'::jsonb),
('嗜睡', 'Somnolence', 'nervous', 'head', '白天过度困倦', '[]'::jsonb),
('意识障碍', 'Consciousness disturbance', 'nervous', 'head', '意识清晰度下降', '[]'::jsonb),
('昏迷', 'Coma', 'nervous', 'head', '意识完全丧失', '[]'::jsonb),
('谵妄', 'Delirium', 'nervous', 'head', '意识内容障碍', '[]'::jsonb),
('记忆力减退', 'Memory impairment', 'nervous', 'head', '记忆功能下降', '[]'::jsonb),
('认知障碍', 'Cognitive impairment', 'nervous', 'head', '认知功能损害', '[]'::jsonb),
('失语', 'Aphasia', 'nervous', 'head', '语言功能丧失', '[]'::jsonb),
('偏瘫', 'Hemiplegia', 'nervous', 'limb', '半侧肢体瘫痪', '[]'::jsonb),
('截瘫', 'Paraplegia', 'nervous', 'limb', '双下肢瘫痪', '[]'::jsonb),
('四肢瘫', 'Quadriplegia', 'nervous', 'limb', '四肢瘫痪', '[]'::jsonb),
('单瘫', 'Monoplegia', 'nervous', 'limb', '单一肢体瘫痪', '[]'::jsonb),
('震颤', 'Tremor', 'nervous', 'limb', '不自主节律性抖动', '[]'::jsonb),
('肌张力增高', 'Hypertonia', 'nervous', 'limb', '肌肉紧张度增加', '[]'::jsonb),
('肌张力降低', 'Hypotonia', 'nervous', 'limb', '肌肉紧张度降低', '[]'::jsonb),
('共济失调', 'Ataxia', 'nervous', 'limb', '协调运动障碍', '[]'::jsonb),
('感觉障碍', 'Sensory disturbance', 'nervous', 'limb', '感觉功能异常', '[]'::jsonb),
('麻木', 'Numbness', 'nervous', 'limb', '感觉减退或缺失', '[]'::jsonb),
('刺痛', 'Tingling', 'nervous', 'limb', '针刺样感觉', '[]'::jsonb),
('癫痫发作', 'Seizure', 'nervous', 'head', '异常放电导致的发作', '[]'::jsonb),
('抽搐', 'Convulsion', 'nervous', 'limb', '肌肉不自主收缩', '[]'::jsonb),
('面瘫', 'Facial paralysis', 'nervous', 'head', '面部肌肉瘫痪', '[]'::jsonb),
('复视', 'Diplopia', 'nervous', 'head', '视物重影', '[]'::jsonb),
('视野缺损', 'Visual field defect', 'nervous', 'head', '视野范围缩小', '[]'::jsonb),
('吞咽困难', 'Swallowing difficulty', 'nervous', 'head', '吞咽功能障碍', '[]'::jsonb),
('构音障碍', 'Dysarthria', 'nervous', 'head', '发音功能障碍', '[]'::jsonb),
('步态异常', 'Gait abnormality', 'nervous', 'limb', '行走姿势异常', '[]'::jsonb);

-- ============================================================================
-- 6. 泌尿系统症状 (20条)
-- ============================================================================
INSERT INTO symptoms (name, name_en, category, body_part, description, related_diseases) VALUES
('尿频', 'Urinary frequency', 'urinary', 'abdomen', '排尿次数增多', '[]'::jsonb),
('尿急', 'Urinary urgency', 'urinary', 'abdomen', '突然强烈尿意', '[]'::jsonb),
('尿痛', 'Dysuria', 'urinary', 'abdomen', '排尿时疼痛', '[]'::jsonb),
('尿潴留', 'Urinary retention', 'urinary', 'abdomen', '膀胱不能排空', '[]'::jsonb),
('尿失禁', 'Urinary incontinence', 'urinary', 'abdomen', '不能自主控制排尿', '[]'::jsonb),
('少尿', 'Oliguria', 'urinary', 'abdomen', '尿量减少', '[]'::jsonb),
('无尿', 'Anuria', 'urinary', 'abdomen', '完全无尿', '[]'::jsonb),
('多尿', 'Polyuria', 'urinary', 'abdomen', '尿量增多', '[]'::jsonb),
('夜尿增多', 'Nocturia', 'urinary', 'abdomen', '夜间尿量增多', '[]'::jsonb),
('血尿', 'Hematuria', 'urinary', 'abdomen', '尿液含血液', '[]'::jsonb),
('蛋白尿', 'Proteinuria', 'urinary', 'abdomen', '尿液含蛋白', '[]'::jsonb),
('脓尿', 'Pyuria', 'urinary', 'abdomen', '尿液含脓细胞', '[]'::jsonb),
('菌尿', 'Bacteriuria', 'urinary', 'abdomen', '尿液含细菌', '[]'::jsonb),
('管型尿', 'Cylindruria', 'urinary', 'abdomen', '尿液含管型', '[]'::jsonb),
('乳糜尿', 'Chyluria', 'urinary', 'abdomen', '尿液呈乳白色', '[]'::jsonb),
('肾区叩击痛', 'Renal percussion tenderness', 'urinary', 'abdomen', '肾区叩击疼痛', '[]'::jsonb),
('肋脊角压痛', 'Costovertebral angle tenderness', 'urinary', 'abdomen', '肋脊角压痛', '[]'::jsonb),
('膀胱刺激征', 'Bladder irritation', 'urinary', 'abdomen', '尿频尿急尿痛', '[]'::jsonb),
('排尿困难', 'Difficulty urinating', 'urinary', 'abdomen', '排尿费力', '[]'::jsonb),
('尿流变细', 'Weak urinary stream', 'urinary', 'abdomen', '尿流强度减弱', '[]'::jsonb);

-- ============================================================================
-- 7. 内分泌系统症状 (15条)
-- ============================================================================
INSERT INTO symptoms (name, name_en, category, description, related_diseases) VALUES
('多饮', 'Polydipsia', 'endocrine', '饮水异常增多', '[]'::jsonb),
('多尿', 'Polyuria', 'endocrine', '尿量异常增多', '[]'::jsonb),
('多食', 'Polyphagia', 'endocrine', '食欲异常增加', '[]'::jsonb),
('体重下降', 'Weight loss', 'endocrine', '体重不明原因下降', '[]'::jsonb),
('疲劳', 'Fatigue', 'endocrine', '持续疲乏无力', '[]'::jsonb),
('视力模糊', 'Blurred vision', 'endocrine', '视物不清', '[]'::jsonb),
('皮肤干燥', 'Dry skin', 'endocrine', '皮肤干燥脱屑', '[]'::jsonb),
('伤口愈合慢', 'Slow wound healing', 'endocrine', '创口愈合延迟', '[]'::jsonb),
('易感染', 'Recurrent infections', 'endocrine', '反复发生感染', '[]'::jsonb),
('手足发麻', 'Hand and foot numbness', 'endocrine', '四肢末端麻木', '[]'::jsonb),
('怕热', 'Heat intolerance', 'endocrine', '耐热能力下降', '[]'::jsonb),
('怕冷', 'Cold intolerance', 'endocrine', '耐寒能力下降', '[]'::jsonb),
('脱发', 'Hair loss', 'endocrine', '头发异常脱落', '[]'::jsonb),
('月经紊乱', 'Menstrual disorder', 'endocrine', '月经周期异常', '[]'::jsonb),
('性欲减退', 'Decreased libido', 'endocrine', '性功能减退', '[]'::jsonb);

-- ============================================================================
-- 8. 骨骼肌肉系统症状 (25条)
-- ============================================================================
INSERT INTO symptoms (name, name_en, category, body_part, description, related_diseases) VALUES
('关节痛', 'Arthralgia', 'musculoskeletal', 'limb', '关节疼痛', '[]'::jsonb),
('关节肿胀', 'Joint swelling', 'musculoskeletal', 'limb', '关节体积增大', '[]'::jsonb),
('关节红肿', 'Joint redness', 'musculoskeletal', 'limb', '关节发红肿胀', '[]'::jsonb),
('关节僵硬', 'Joint stiffness', 'musculoskeletal', 'limb', '关节活动受限', '[]'::jsonb),
('晨僵', 'Morning stiffness', 'musculoskeletal', 'limb', '晨起关节僵硬', '[]'::jsonb),
('肌肉痛', 'Myalgia', 'musculoskeletal', 'limb', '肌肉组织疼痛', '[]'::jsonb),
('肌无力', 'Muscle weakness', 'musculoskeletal', 'limb', '肌肉力量减退', '[]'::jsonb),
('肌肉萎缩', 'Muscle atrophy', 'musculoskeletal', 'limb', '肌肉体积缩小', '[]'::jsonb),
('背痛', 'Back pain', 'musculoskeletal', 'back', '背部疼痛', '[]'::jsonb),
('腰痛', 'Low back pain', 'musculoskeletal', 'back', '腰部疼痛', '[]'::jsonb),
('颈痛', 'Neck pain', 'musculoskeletal', 'head', '颈部疼痛', '[]'::jsonb),
('肩痛', 'Shoulder pain', 'musculoskeletal', 'limb', '肩部疼痛', '[]'::jsonb),
('膝痛', 'Knee pain', 'musculoskeletal', 'limb', '膝关节疼痛', '[]'::jsonb),
('髋痛', 'Hip pain', 'musculoskeletal', 'limb', '髋关节疼痛', '[]'::jsonb),
('骨痛', 'Bone pain', 'musculoskeletal', 'limb', '骨骼疼痛', '[]'::jsonb),
('骨质疏松', 'Osteoporosis', 'musculoskeletal', 'limb', '骨密度降低', '[]'::jsonb),
('骨折', 'Fracture', 'musculoskeletal', 'limb', '骨连续性中断', '[]'::jsonb),
('脱位', 'Dislocation', 'musculoskeletal', 'limb', '关节面失去正常关系', '[]'::jsonb),
('扭伤', 'Sprain', 'musculoskeletal', 'limb', '关节韧带损伤', '[]'::jsonb),
('肌腱炎', 'Tendonitis', 'musculoskeletal', 'limb', '肌腱炎症', '[]'::jsonb),
('滑膜炎', 'Synovitis', 'musculoskeletal', 'limb', '关节滑膜炎症', '[]'::jsonb),
('骨关节炎', 'Osteoarthritis', 'musculoskeletal', 'limb', '退行性关节病变', '[]'::jsonb),
('类风湿关节炎', 'Rheumatoid arthritis', 'musculoskeletal', 'limb', '自身免疫性关节炎', '[]'::jsonb),
('痛风性关节炎', 'Gouty arthritis', 'musculoskeletal', 'limb', '尿酸盐沉积关节炎', '[]'::jsonb),
('强直性脊柱炎', 'Ankylosing spondylitis', 'musculoskeletal', 'back', '脊柱炎症性疾病', '[]'::jsonb);

SELECT 'Symptoms data inserted successfully!' as status;
