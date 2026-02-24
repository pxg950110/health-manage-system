-- 药品库测试数据
-- Medications Data
-- 共100+种药品，按药理分类

-- ============================================================================
-- 1. 心血管系统用药 (20种)
-- ============================================================================

-- 降压药 (10种)
INSERT INTO medications (name, generic_name, category, dosage_form, strength, description, indications, contraindications, side_effects) VALUES
('硝苯地平', 'Nifedipine', 'cardiovascular', 'tablet', '10mg', '钙通道阻滞剂降压药', '高血压、心绞痛', '严重低血压、心源性休克、妊娠早期', '头痛、面部潮红、踝部水肿、心悸'),
('氨氯地平', 'Amlodipine', 'cardiovascular', 'tablet', '5mg', '长效钙通道阻滞剂', '高血压、心绞痛', '严重低血压、对本品过敏', '水肿、头痛、疲劳、恶心'),
('厄贝沙坦', 'Irbesartan', 'cardiovascular', 'tablet', '150mg', '血管紧张素II受体拮抗剂', '高血压、糖尿病肾病', '妊娠、双侧肾动脉狭窄', '头晕、高钾血症'),
('缬沙坦', 'Valsartan', 'cardiovascular', 'tablet', '80mg', 'ARB类降压药', '高血压、心力衰竭', '妊娠、严重肾功能不全', '头晕、低血压'),
('氯沙坦', 'Losartan', 'cardiovascular', 'tablet', '50mg', '第一代ARB降压药', '高血压、糖尿病肾病', '妊娠、双侧肾动脉狭窄', '高钾血症、低血压'),
('培哚普利', 'Perindopril', 'cardiovascular', 'tablet', '4mg', 'ACEI类降压药', '高血压、心力衰竭', '妊娠、血管神经性水肿、双侧肾动脉狭窄', '干咳、低血压、高钾血症'),
('贝那普利', 'Benazepril', 'cardiovascular', 'tablet', '10mg', 'ACEI类长效降压药', '高血压、心力衰竭', '妊娠、血管神经性水肿', '干咳、头晕、疲劳'),
('依那普利', 'Enalapril', 'cardiovascular', 'tablet', '10mg', 'ACEI类经典降压药', '高血压、心力衰竭', '妊娠、双侧肾动脉狭窄', '干咳、低血压、肾功能损害'),
('氢氯噻嗪', 'Hydrochlorothiazide', 'cardiovascular', 'tablet', '25mg', '噻嗪类利尿剂', '高血压、水肿', '严重肾功能不全、无尿、妊娠', '低钾血症、高尿酸血症、高血糖'),
('螺内酯', 'Spironolactone', 'cardiovascular', 'tablet', '20mg', '保钾利尿剂', '高血压、心力衰竭', '高钾血症、肾功能不全', '高钾血症、胃肠道反应');

-- 降脂药 (5种)
INSERT INTO medications (name, generic_name, category, dosage_form, description, contraindications, side_effects) VALUES
('阿托伐他汀', 'Atorvastatin', 'cardiovascular', 'tablet', 'HMG-CoA还原酶抑制剂降脂药', '活动性肝病、妊娠、哺乳期', '肝功能异常、肌痛、胃肠道反应'),
('辛伐他汀', 'Simvastatin', 'cardiovascular', 'tablet', '降脂药', '活动性肝病、妊娠、哺乳期', '肝功能异常、肌痛、头痛'),
('瑞舒伐他汀', 'Rosuvastatin', 'cardiovascular', 'tablet', '强效降脂药', '活动性肝病、妊娠、哺乳期', '肌痛、肝功能异常、糖尿病'),
('非诺贝特', 'Fenofibrate', 'cardiovascular', 'tablet', '贝特类降脂药', '严重肾功能不全、肝病、妊娠', '胃肠道反应、肌病、胆石症'),
('依折麦布', 'Ezetimibe', 'cardiovascular', 'tablet', '胆固醇吸收抑制剂', '对本品过敏、妊娠', '头痛、腹痛、肝功能异常');

-- 抗心绞痛药 (5种)
INSERT INTO medications (name, generic_name, category, dosage_form, description, contraindications, side_effects) VALUES
('硝酸甘油', 'Nitroglycerin', 'cardiovascular', 'tablet', '速效抗心绞痛药', '严重低血压、青光眼、肥厚性梗阻性心肌病', '头痛、低血压、面部潮红'),
('单硝酸异山梨酯', 'Isosorbide mononitrate', 'cardiovascular', 'tablet', '长效硝酸酯类', '急性心肌梗死、严重低血压、青光眼', '头痛、低血压、心动过速'),
('美托洛尔', 'Metoprolol', 'cardiovascular', 'tablet', 'β受体阻滞剂', '显著心动过缓、房室传导阻滞、哮喘、心源性休克', '心动过缓、低血压、疲劳、支气管痉挛'),
('比索洛尔', 'Bisoprolol', 'cardiovascular', 'tablet', '高选择性β1受体阻滞剂', '显著心动过缓、哮喘、心源性休克', '心动过缓、低血压、疲劳、手脚发冷'),
('地尔硫卓', 'Diltiazem', 'cardiovascular', 'tablet', '非二氢吡啶类钙拮抗剂', '病窦综合征、II度以上房室传导阻滞、严重心力衰竭', '心动过缓、房室传导阻滞、便秘、头痛');

-- ============================================================================
-- 2. 内分泌系统用药 (15种)
-- ============================================================================

-- 降糖药 (10种)
INSERT INTO medications (name, generic_name, category, dosage_form, description, contraindications, side_effects) VALUES
('二甲双胍', 'Metformin', 'endocrine', 'tablet', '双胍类降糖药', '严重肾功能不全、严重肝功能不全、糖尿病酮症酸中毒', '胃肠道反应、乳酸酸中毒、维生素B12吸收不良'),
('格列美脲', 'Glimepiride', 'endocrine', 'tablet', '磺酰脲类降糖药', '1型糖尿病、严重酮症、严重感染、妊娠、哺乳期', '低血糖、体重增加、胃肠道反应'),
('格列齐特', 'Gliquidone', 'endocrine', 'tablet', '磺酰脲类短效降糖药', '1型糖尿病、严重酮症、妊娠、哺乳期', '低血糖、胃肠道反应、血液系统损害'),
('格列吡嗪', 'Glipizide', 'endocrine', 'tablet', '磺酰脲类降糖药', '1型糖尿病、严重酮症、妊娠', '低血糖、体重增加、恶心'),
('瑞格列奈', 'Repaglinide', 'endocrine', 'tablet', '格列奈类降糖药', '1型糖尿病、严重酮症、妊娠', '低血糖、体重增加、胃肠道反应'),
('那格列奈', 'Nateglinide', 'endocrine', 'tablet', 'D-苯丙氨酸衍生物', '1型糖尿病、严重酮症、妊娠', '低血糖、体重增加、上呼吸道感染'),
('阿卡波糖', 'Acarbose', 'endocrine', 'tablet', 'α-糖苷酶抑制剂', '严重肾功能不全、疝气、肠梗阻、妊娠', '胃肠道胀气、腹泻、肝功能异常'),
('伏格列波糖', 'Voglibose', 'endocrine', 'tablet', 'α-糖苷酶抑制剂', '严重肾功能不全、疝气、肠梗阻', '胃肠道反应、肝功能异常'),
('西格列汀', 'Sitagliptin', 'endocrine', 'tablet', 'DPP-4抑制剂', '1型糖尿病、胰腺炎、妊娠', '上呼吸道感染、头痛、胰腺炎'),
('利拉鲁肽', 'Liraglutide', 'endocrine', 'injection', 'GLP-1受体激动剂', '甲状腺髓样癌、多发性内分泌肿瘤综合征2型、妊娠', '恶心、呕吐、腹泻、胰腺炎、低血糖');

-- 甲状腺药物 (5种)
INSERT INTO medications (name, generic_name, category, dosage_form, description, contraindications, side_effects) VALUES
('左甲状腺素', 'Levothyroxine', 'endocrine', 'tablet', '甲状腺激素替代治疗', '急性心肌梗死、未经治疗的肾上腺功能不全、甲状腺毒症', '心悸、心动过速、心律失常、心绞痛、头痛、体重下降、腹泻'),
('甲巯咪唑', 'Methimazole', 'endocrine', 'tablet', '抗甲状腺药物', '严重粒细胞减少、妊娠早期、哺乳期', '粒细胞减少、皮疹、肝功能异常、胃肠道反应'),
('丙硫氧嘧啶', 'Propylthiouracil', 'endocrine', 'tablet', '抗甲状腺药物', '严重粒细胞减少、妊娠早期、哺乳期', '粒细胞减少、皮疹、肝功能异常'),
('碘化钾', 'Potassium iodide', 'endocrine', 'tablet', '含碘抗甲状腺药物', '碘过敏、妊娠、哺乳期、甲状腺炎', '胃肠道反应、过敏反应、甲状腺功能异常'),
('碳酸锂', 'Lithium carbonate', 'endocrine', 'tablet', '抗甲状腺药物（二线）', '严重肾功能不全、心血管疾病、妊娠、哺乳期', '胃肠道反应、神经系统反应、甲状腺功能减退、肾功能损害');

-- 痛风药物 (3种)
INSERT INTO medications (name, generic_name, category, dosage_form, description, contraindications, side_effects) VALUES
('别嘌醇', 'Allopurinol', 'endocrine', 'tablet', '黄嘌呤氧化酶抑制剂', '严重肝肾功能不全、妊娠、哺乳期', '胃肠道反应、皮疹、肝功能异常、痛风急性发作'),
('非布索坦', 'Febuxostat', 'endocrine', 'tablet', '黄嘌呤氧化酶抑制剂', '严重肝功能异常、妊娠、哺乳期', '肝功能异常、恶心、关节痛、皮疹'),
('苯溴马隆', 'Benzbromarone', 'endocrine', 'tablet', '促尿酸排泄药', '严重肾功能不全、泌尿系结石、妊娠、哺乳期', '胃肠道反应、皮疹、肝功能异常、痛风急性发作');

-- ============================================================================
-- 3. 呼吸系统用药 (15种)
-- ============================================================================

-- 支气管扩张剂 (8种)
INSERT INTO medications (name, generic_name, category, dosage_form, description, contraindications, side_effects) VALUES
('沙丁胺醇', 'Salbutamol', 'respiratory', 'inhalation', '短效β2受体激动剂', '对本品过敏', '心悸、心动过速、手抖、低钾血症、头痛'),
('福莫特罗', 'Formoterol', 'respiratory', 'inhalation', '长效β2受体激动剂', '甲状腺毒症、未经治疗的糖尿病、对本品过敏', '心悸、心动过速、手抖、低钾血症、头痛'),
('沙美特罗', 'Salmeterol', 'respiratory', 'inhalation', '长效β2受体激动剂', '甲状腺毒症、未经治疗的糖尿病、对本品过敏', '心悸、心动过速、手抖、低钾血症、头痛'),
('异丙托溴铵', 'Ipratropium bromide', 'respiratory', 'inhalation', '短效抗胆碱能药', '对本品过敏、青光眼、前列腺肥大、妊娠、哺乳期', '口干、排尿困难、瞳孔散大、视物模糊'),
('噻托溴铵', 'Tiotropium bromide', 'respiratory', 'inhalation', '长效抗胆碱能药', '对本品过敏、青光眼、前列腺肥大、妊娠、哺乳期', '口干、排尿困难、便秘、心悸'),
('布地奈德', 'Budesonide', 'respiratory', 'inhalation', '吸入性糖皮质激素', '对本品过敏、活动性肺结核', '口腔念珠菌感染、咳嗽、声嘶'),
('氟替卡松', 'Fluticasone', 'respiratory', 'inhalation', '吸入性糖皮质激素', '对本品过敏、活动性肺结核', '口腔念珠菌感染、咳嗽、声嘶'),
('孟鲁司特钠', 'Montelukast sodium', 'respiratory', 'tablet', '白三烯受体拮抗剂', '对本品过敏、妊娠、哺乳期', '头痛、胃肠道反应、肝功能异常、精神症状');

-- 祛痰药 (3种)
INSERT INTO medications (name, generic_name, category, dosage_form, description, contraindications, side_effects) VALUES
('氨溴索', 'Ambroxol', 'respiratory', 'tablet', '黏液溶解剂', '对本品过敏、妊娠早期', '胃肠道反应、过敏反应'),
('溴己新', 'Bromhexine', 'respiratory', 'tablet', '黏液溶解剂', '对本品过敏、妊娠早期、严重肝功能不全', '胃肠道反应、肝功能异常'),
('乙酰半胱氨酸', 'Acetylcysteine', 'respiratory', 'tablet', '黏液溶解剂', '对本品过敏、活动性消化性溃疡、严重肝功能不全、妊娠', '胃肠道反应、支气管痉挛、过敏反应');

-- 其他呼吸系统药 (4种)
INSERT INTO medications (name, generic_name, category, dosage_form, description, contraindications, side_effects) VALUES
('茶碱', 'Theophylline', 'respiratory', 'tablet', '磷酸二酯酶抑制剂', '活动性消化性溃疡、未控制的癫痫、严重心血管疾病、妊娠、哺乳期', '胃肠道反应、心律失常、癫痫发作、头痛、失眠'),
('氨茶碱', 'Aminophylline', 'respiratory', 'injection', '磷酸二酯酶抑制剂', '活动性消化性溃疡、未控制的癫痫、严重心血管疾病、妊娠、哺乳期', '胃肠道反应、心律失常、癫痫发作、头痛、失眠'),
('色甘酸钠', 'Sodium cromoglicate', 'respiratory', 'inhalation', '肥大细胞膜稳定剂', '对本品过敏、妊娠、哺乳期', '咳嗽、咽喉刺激、头痛、味觉异常'),
('酮替芬', 'Ketotifen', 'respiratory', 'tablet', 'H1受体拮抗剂', '对本品过敏、妊娠、哺乳期、癫痫', '镇静、体重增加、口干、胃肠道反应');

-- ============================================================================
-- 4. 消化系统用药 (15种)
-- ============================================================================

-- 抗酸药 (5种)
INSERT INTO medications (name, generic_name, category, dosage_form, description, contraindications, side_effects) VALUES
('奥美拉唑', 'Omeprazole', 'digestive', 'tablet', '质子泵抑制剂', '对本品过敏、妊娠、哺乳期', '头痛、胃肠道反应、肝功能异常、皮疹'),
('雷尼替丁', 'Ranitidine', 'digestive', 'tablet', 'H2受体拮抗剂', '对本品过敏、妊娠、哺乳期', '头痛、胃肠道反应、肝功能异常、粒细胞减少'),
('法莫替丁', 'Famotidine', 'digestive', 'tablet', 'H2受体拮抗剂', '对本品过敏、妊娠、哺乳期', '便秘、头痛、胃肠道反应、肝功能异常'),
('铝碳酸镁', 'Aluminum magnesium carbonate', 'digestive', 'tablet', '抗酸药', '严重肾功能不全、低磷血症', '便秘、高镁血症、铝中毒'),
('硫糖铝', 'Sucralfate', 'digestive', 'tablet', '胃黏膜保护剂', '对本品过敏、妊娠、哺乳期', '便秘、口干、皮疹');

-- 胃动力药 (3种)
INSERT INTO medications (name, generic_name, category, dosage_form, description, contraindications, side_effects) VALUES
('多潘立酮', 'Domperidone', 'digestive', 'tablet', '多巴胺受体拮抗剂', '胃肠道出血、机械性肠梗阻、嗜铬细胞瘤、妊娠、哺乳期', '头痛、口干、腹痛、腹泻、泌乳素升高'),
('莫沙必利', 'Mosapride', 'digestive', 'tablet', '5-HT4受体激动剂', '胃肠道出血、机械性肠梗阻、妊娠、哺乳期', '腹泻、腹痛、头痛、肝功能异常、Q-T间期延长'),
('甲氧氯普胺', 'Metoclopramide', 'digestive', 'tablet', '多巴胺受体拮抗剂', '胃肠道出血、机械性肠梗阻、嗜铬细胞瘤、癫痫、妊娠、哺乳期', '嗜睡、疲劳、锥体外系症状、泌乳素升高');

-- 其他消化系统药 (7种)
INSERT INTO medications (name, generic_name, category, dosage_form, description, contraindications, side_effects) VALUES
('泮托拉唑', 'Pantoprazole', 'digestive', 'tablet', '质子泵抑制剂', '对本品过敏、妊娠、哺乳期', '头痛、胃肠道反应、肝功能异常'),
('兰索拉唑', 'Lansoprazole', 'digestive', 'tablet', '质子泵抑制剂', '对本品过敏、妊娠、哺乳期', '头痛、胃肠道反应、肝功能异常'),
('埃索美拉唑', 'Esomeprazole', 'digestive', 'tablet', '质子泵抑制剂', '对本品过敏、妊娠、哺乳期', '头痛、胃肠道反应、肝功能异常'),
('西咪替丁', 'Cimetidine', 'digestive', 'tablet', 'H2受体拮抗剂', '对本品过敏、妊娠、哺乳期', '头痛、胃肠道反应、肝功能异常、男性乳房发育、性功能障碍'),
('尼扎替丁', 'Nizatidine', 'digestive', 'tablet', 'H2受体拮抗剂', '对本品过敏、妊娠、哺乳期', '头痛、胃肠道反应、肝功能异常'),
('铋剂', 'Bismuth agent', 'digestive', 'tablet', '胃黏膜保护剂', '严重肾功能不全、妊娠、哺乳期', '便秘、黑便、铋中毒'),
('蒙脱石散', 'Dioctahedral smectite', 'digestive', 'powder', '肠道黏膜保护剂', '对本品过敏、肠梗阻', '便秘');

-- ============================================================================
-- 5. 神经系统用药 (20种)
-- ============================================================================

-- 抗血小板药 (5种)
INSERT INTO medications (name, generic_name, category, dosage_form, description, contraindications, side_effects) VALUES
('阿司匹林', 'Aspirin', 'nervous', 'tablet', '环氧酶抑制剂', '活动性消化性溃疡、严重肝肾功能不全、出血性疾病、妊娠、哺乳期', '胃肠道反应、出血、过敏反应、肝肾功能损害'),
('氯吡格雷', 'Clopidogrel', 'nervous', 'tablet', 'ADP受体拮抗剂', '严重肝功能不全、活动性出血、妊娠、哺乳期', '胃肠道反应、出血、皮疹、肝功能异常'),
('西洛他唑', 'Cilostazol', 'nervous', 'tablet', '磷酸二酯酶III抑制剂', '出血性疾病、充血性心力衰竭、妊娠、哺乳期', '头痛、头晕、胃肠道反应、出血、心悸'),
('双嘧达莫', 'Dipyridamole', 'nervous', 'tablet', '磷酸二酯酶抑制剂', '出血性疾病、心肌梗死、妊娠、哺乳期', '头痛、头晕、胃肠道反应、低血压、心悸'),
('替罗非班', 'Tirofiban', 'nervous', 'injection', 'GP IIb/IIIa受体拮抗剂', '活动性出血、严重高血压、近期大手术、妊娠、哺乳期', '出血、血小板减少、胃肠道反应');

-- 抗凝药 (5种)
INSERT INTO medications (name, generic_name, category, dosage_form, description, contraindications, side_effects) VALUES
('华法林', 'Warfarin', 'nervous', 'tablet', '维生素K拮抗剂', '活动性出血、严重肝肾功能不全、妊娠、哺乳期、近期手术', '出血、胃肠道反应、皮肤坏死、紫趾综合征'),
('肝素', 'Heparin', 'nervous', 'injection', '抗凝血酶III药', '活动性出血、严重肝功能不全、血小板减少症、妊娠、哺乳期', '出血、肝素诱导的血小板减少、过敏反应、骨质疏松'),
('依诺肝素', 'Enoxaparin', 'nervous', 'injection', '低分子肝素', '活动性出血、严重肝功能不全、血小板减少症、妊娠、哺乳期', '出血、血小板减少、过敏反应、骨质疏松'),
('达肝素钠', 'Danaparoid sodium', 'nervous', 'injection', '抗凝血酶药', '活动性出血、严重肝功能不全、血小板减少症、妊娠、哺乳期', '出血、血小板减少、过敏反应'),
('利伐沙班', 'Rivaroxaban', 'nervous', 'tablet', '直接Xa因子抑制剂', '活动性出血、严重肝功能不全、妊娠、哺乳期', '出血、肝功能异常、胃肠道反应');

-- 改善脑循环药 (10种)
INSERT INTO medications (name, generic_name, category, dosage_form, description, contraindications, side_effects) VALUES
('尼莫地平', 'Nimodipine', 'nervous', 'tablet', '钙通道阻滞剂', '严重肝功能下降、颅内压增高、妊娠、哺乳期', '血压下降、头痛、面部潮红、胃肠道反应'),
('长春西汀', 'Vinpocetine', 'nervous', 'tablet', '脑血管扩张剂', '颅内出血急性期、心肌梗死后期、妊娠、哺乳期', '胃肠道反应、头晕、低血压、肝功能异常'),
('银杏叶提取物', 'Ginkgo biloba extract', 'nervous', 'tablet', '脑血管扩张剂', '出血性疾病、妊娠、哺乳期', '头痛、胃肠道反应、过敏反应、出血'),
('胞二磷胆碱', 'Citicoline', 'nervous', 'injection', '脑代谢改善药', '对胆碱类过敏、癫痫、严重肝功能不全', '胃肠道反应、头痛、失眠、低血压'),
('丁基苯酞', 'Butylphthalide', 'nervous', 'tablet', '脑代谢改善药', '对本品过敏、妊娠、哺乳期', '胃肠道反应、头痛、头晕、肝功能异常'),
('奥拉西坦', 'Oxiracetam', 'nervous', 'tablet', '促智药', '对本品过敏、严重肾功能不全、妊娠、哺乳期', '胃肠道反应、头痛、头晕、失眠、肝功能异常'),
('吡拉西坦', 'Piracetam', 'nervous', 'tablet', '促智药', '对本品过敏、严重肾功能不全、 Huntington舞蹈症、妊娠、哺乳期', '胃肠道反应、头痛、头晕、失眠、体重增加'),
('茴拉西坦', 'Aniracetam', 'nervous', 'tablet', '促智药', '对本品过敏、严重肾功能不全、妊娠、哺乳期', '胃肠道反应、头痛、头晕、失眠、体重增加'),
('艾地苯醌', 'Idebenone', 'nervous', 'tablet', '脑代谢改善药', '对本品过敏、妊娠、哺乳期', '胃肠道反应、头痛、过敏反应、肝功能异常'),
('长春胺', 'Vincamine', 'nervous', 'tablet', '脑血管扩张剂', '颅内出血急性期、心肌梗死后期、妊娠、哺乳期', '胃肠道反应、头晕、低血压、心动过缓');

-- ============================================================================
-- 6. 其他常用药 (15种)
-- ============================================================================

-- 解热镇痛药 (5种)
INSERT INTO medications (name, generic_name, category, dosage_form, description, contraindications, side_effects) VALUES
('对乙酰氨基酚', 'Paracetamol', 'other', 'tablet', '解热镇痛药', '严重肝肾功能不全、对本品过敏', '胃肠道反应、肝肾功能损害、皮疹'),
('布洛芬', 'Ibuprofen', 'other', 'tablet', 'NSAID', '活动性消化性溃疡、严重肝肾功能不全、妊娠、哺乳期', '胃肠道反应、肝肾功能损害、皮疹'),
('双氯芬酸钠', 'Diclofenac sodium', 'other', 'tablet', 'NSAID', '活动性消化性溃疡、严重肝肾功能不全、妊娠、哺乳期', '胃肠道反应、肝肾功能损害、头痛、头晕'),
('塞来昔布', 'Celecoxib', 'other', 'tablet', '选择性COX-2抑制剂', '活动性消化性溃疡、严重肝功能不全、对磺胺过敏、妊娠、哺乳期', '胃肠道反应、肝功能异常、心血管事件、头痛'),
('阿司匹林', 'Aspirin', 'other', 'tablet', 'NSAID', '活动性消化性溃疡、出血性疾病、严重肝肾功能不全、妊娠、哺乳期', '胃肠道反应、出血、过敏反应、肝肾功能损害');

-- 抗生素 (5种)
INSERT INTO medications (name, generic_name, category, dosage_form, description, contraindications, side_effects) VALUES
('阿莫西林', 'Amoxicillin', 'other', 'capsule', '青霉素类抗生素', '对青霉素类过敏、传染性单核细胞增多症、妊娠、哺乳期', '过敏反应、胃肠道反应、肝功能异常、二重感染'),
('头孢拉定', 'Cefradine', 'other', 'capsule', '第一代头孢菌素', '对头孢菌素类过敏、妊娠、哺乳期', '过敏反应、胃肠道反应、肝功能异常、肾功能损害'),
('阿奇霉素', 'Azithromycin', 'other', 'tablet', '大环内酯类抗生素', '对大环内酯类过敏、严重肝功能不全、妊娠、哺乳期', '胃肠道反应、肝功能异常、听力损害、Q-T间期延长'),
('左氧氟沙星', 'Levofloxacin', 'other', 'tablet', '喹诺酮类抗生素', '对喹诺酮类过敏、癫痫、妊娠、哺乳期、<18岁', '胃肠道反应、中枢神经系统反应、光敏反应、Q-T间期延长、肌腱炎'),
('莫西沙星', 'Moxifloxacin', 'other', 'tablet', '第四代喹诺酮类抗生素', '对喹诺酮类过敏、癫痫、妊娠、哺乳期、<18岁', '胃肠道反应、中枢神经系统反应、光敏反应、Q-T间期延长、肌腱炎');

-- 利尿剂 (5种)
INSERT INTO medications (name, generic_name, category, dosage_form, description, contraindications, side_effects) VALUES
('呋塞米', 'Furosemide', 'other', 'tablet', '袢利尿剂', '无尿、严重肾功能不全、低钠血症、低钾血症、妊娠、哺乳期', '水电解质紊乱、胃肠道反应、肝肾功能损害、听力损害'),
('托拉塞米', 'Torsemide', 'other', 'tablet', '袢利尿剂', '无尿、严重肾功能不全、低钠血症、低钾血症、妊娠、哺乳期', '水电解质紊乱、胃肠道反应、肝肾功能损害、听力损害'),
('吲达帕胺', 'Indapamide', 'other', 'tablet', '噻嗪类利尿剂', '严重肾功能不全、肝性脑病、低钠血症、妊娠、哺乳期', '水电解质紊乱、胃肠道反应、肝肾功能损害、皮疹'),
('氨苯喋啶', 'Triamterene', 'other', 'tablet', '保钾利尿剂', '严重肾功能不全、高钾血症、妊娠、哺乳期', '高钾血症、胃肠道反应、肝肾功能损害、皮疹'),
('乙酰唑胺', 'Acetazolamide', 'other', 'tablet', '碳酸酐酶抑制剂', '严重肾功能不全、代谢性酸中毒、低钠血症、低钾血症、妊娠、哺乳期', '胃肠道反应、代谢性酸中毒、低钾血症、感觉异常、肾结石');

SELECT 'Medications data inserted successfully!' as status;
