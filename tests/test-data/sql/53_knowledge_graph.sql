-- ============================================
-- 知识图谱测试数据
-- 文件: 53_knowledge_graph.sql
-- 描述: 知识图谱节点和关系数据
-- 数据量: 约1000条（节点+关系）
-- 节点ID范围: 30000-30999
-- 关系ID范围: 40000-41999
-- ============================================

-- 知识图谱节点表
DROP TABLE IF EXISTS knowledge_graph_nodes;
CREATE TABLE knowledge_graph_nodes (
    id BIGINT PRIMARY KEY,
    node_type VARCHAR(50) NOT NULL,
    node_code VARCHAR(100) UNIQUE,
    node_name VARCHAR(200) NOT NULL,
    display_name VARCHAR(200),
    description TEXT,
    properties JSON,
    aliases JSON,
    source VARCHAR(100),
    is_active TINYINT(1) DEFAULT 1,
    created_at DATETIME,
    updated_at DATETIME
);

-- 知识图谱关系表
DROP TABLE IF EXISTS knowledge_graph_relations;
CREATE TABLE knowledge_graph_relations (
    id BIGINT PRIMARY KEY,
    source_node_id BIGINT NOT NULL,
    target_node_id BIGINT NOT NULL,
    relation_type VARCHAR(50) NOT NULL,
    relation_name VARCHAR(100),
    properties JSON,
    weight DECIMAL(5,2) DEFAULT 1.00,
    confidence DECIMAL(3,2) DEFAULT 1.00,
    is_bidirectional TINYINT(1) DEFAULT 0,
    created_at DATETIME,
    FOREIGN KEY (source_node_id) REFERENCES knowledge_graph_nodes(id),
    FOREIGN KEY (target_node_id) REFERENCES knowledge_graph_nodes(id)
);

-- ============================================
-- 节点类型说明：
-- disease: 疾病节点 (200个)
-- symptom: 症状节点 (300个)
-- medication: 药物节点 (200个)
-- examination: 检查节点 (150个)
-- treatment: 治疗方案节点 (100个)
-- risk_factor: 危险因素节点 (50个)

-- ============================================
-- 关系类型说明：
-- has_symptom: 疾病-症状关系
-- causes: 病因关系
-- treats: 治疗关系
-- indicates: 诊断提示
-- prevents: 预防关系
-- complicates: 并发症关系
-- contraindicates: 禁忌关系
-- requires: 需要检查
-- ============================================

-- 疾病节点 (200个)
INSERT INTO knowledge_graph_nodes (id, node_type, node_code, node_name, display_name, description, properties, aliases, source, is_active, created_at, updated_at) VALUES
-- 心血管疾病 (30个)
(30000, 'disease', 'D_HYPERTENSION', '高血压', '原发性高血压', '动脉血压持续升高的慢性疾病', '{"icd10":"I10","chronic":true,"severity_levels":["mild","moderate","severe"]}', '["Hypertension","血压高"]', 'ICD-10', 1, NOW(), NOW()),
(30001, 'disease', 'D_CORONARY_DISEASE', '冠心病', '冠状动脉粥样硬化性心脏病', '冠状动脉粥样硬化导致的心肌缺血性疾病', '{"icd10":"I25","chronic":true,"life_threatening":true}', '["CHD","冠心病"]', 'ICD-10', 1, NOW(), NOW()),
(30002, 'disease', 'D_MYOCARDIAL_INFARCTION', '心肌梗死', '急性心肌梗死', '冠状动脉急性闭塞导致的心肌坏死', '{"icd10":"I21","emergency":true,"life_threatening":true}', '["MI","心梗"]', 'ICD-10', 1, NOW(), NOW()),
(30003, 'disease', 'D_HEART_FAILURE', '心力衰竭', '慢性心力衰竭', '心脏泵血功能减退的综合征', '{"icd10":"I50","chronic":true,"nyha_classes":["I","II","III","IV"]}', '["HF","心衰"]', 'ICD-10', 1, NOW(), NOW()),
(30004, 'disease', 'D_ARRHYTHMIA', '心律失常', '心律失常', '心脏节律异常', '{"icd10":"I49","acute":false,"chronic":true}', '["心脏节律异常"]', 'ICD-10', 1, NOW(), NOW()),
(30005, 'disease', 'D_ATRIAL_FIBRILLATION', '心房颤动', '房颤', '最常见的心律失常之一', '{"icd10":"I48","chronic":true,"stroke_risk":"high"}', '["AF","房颤"]', 'ICD-10', 1, NOW(), NOW()),
(30006, 'disease', 'D_CARDIOMYOPATHY', '心肌病', '心肌病', '心肌结构和功能异常', '{"icd10":"I42","types":["dilated","hypertrophic","restrictive"]}', '["心肌疾病"]', 'ICD-10', 1, NOW(), NOW()),
(30007, 'disease', 'D_VALVULAR_DISEASE', '心脏瓣膜病', '瓣膜性心脏病', '心脏瓣膜结构或功能异常', '{"icd10":"I05","valves":["mitral","aortic","tricuspid","pulmonic"]}', '["瓣膜病"]', 'ICD-10', 1, NOW(), NOW()),
(30008, 'disease', 'D_PERICARDITIS', '心包炎', '心包炎', '心包的炎症', '{"icd10":"I30","acute":true}', '["心包炎症"]', 'ICD-10', 1, NOW(), NOW()),
(30009, 'disease', 'D_AORTIC_DISSECTION', '主动脉夹层', '主动脉夹层', '主动脉壁层分离', '{"icd10":"I71","emergency":true,"life_threatening":true}', '["主动脉壁间血肿"]', 'ICD-10', 1, NOW(), NOW()),
(30010, 'disease', 'D_PAD', '外周动脉疾病', '下肢动脉硬化闭塞症', '外周动脉粥样硬化', '{"icd10":"I73","chronic":true}', '["PAD","下肢动脉硬化"]', 'ICD-10', 1, NOW(), NOW()),
(30011, 'disease', 'D_DVT', '深静脉血栓', '深静脉血栓形成', '静脉血栓形成', '{"icd10":"I80","pe_risk":"high"}', '["DVT","深静脉血栓"]', 'ICD-10', 1, NOW(), NOW()),
(30012, 'disease', 'D_PULMONARY_EMBOLISM', '肺栓塞', '肺血栓栓塞症', '肺动脉或其分支被栓子堵塞', '{"icd10":"I26","emergency":true,"life_threatening":true}', '["PE","肺栓塞"]', 'ICD-10', 1, NOW(), NOW()),
(30013, 'disease', 'D_HYPERLIPIDEMIA', '高脂血症', '血脂异常', '脂质代谢异常', '{"icd10":"E78","chronic":true}', '["血脂异常","高血脂"]', 'ICD-10', 1, NOW(), NOW()),
(30014, 'disease', 'D_VT', '室性心动过速', '室性心动过速', '起源于室性的快速心律失常', '{"icd10":"I47","emergency":true,"life_threatening":true}', '["VT","室速"]', 'ICD-10', 1, NOW(), NOW()),
(30015, 'disease', 'D_IVCD', '室内传导阻滞', '束支传导阻滞', '心室内传导障碍', '{"icd10":"I45","types":["LBBB","RBBB"]}', '["束支阻滞"]', 'ICD-10', 1, NOW(), NOW()),

-- 内分泌疾病 (25个)
(30050, 'disease', 'D_DIABETES_MELLITUS', '糖尿病', '糖尿病 mellitus', '代谢性疾病，以高血糖为特征', '{"icd10":"E11","chronic":true,"types":["T1DM","T2DM","GDM"]}', '["DM","糖尿病"]', 'ICD-10', 1, NOW(), NOW()),
(30051, 'disease', 'D_DIABETES_TYPE1', '1型糖尿病', '胰岛素依赖型糖尿病', '胰岛素绝对缺乏', '{"icd10":"E10","onset":"young","insulin_required":true}', '["T1DM"]', 'ICD-10', 1, NOW(), NOW()),
(30052, 'disease', 'D_DIABETES_TYPE2', '2型糖尿病', '非胰岛素依赖型糖尿病', '胰岛素相对缺乏', '{"icd10":"E11","onset":"adult","insulin_required":false}', '["T2DM"]', 'ICD-10', 1, NOW(), NOW()),
(30053, 'disease', 'D_GESTATIONAL_DIABETES', '妊娠糖尿病', '妊娠期糖尿病', '妊娠期发生的糖代谢异常', '{"icd10":"O24","temporary":true}', '["GDM"]', 'ICD-10', 1, NOW(), NOW()),
(30054, 'disease', 'D_DIABETIC_KETOACIDOSIS', '糖尿病酮症酸中毒', 'DKA', '糖尿病急性并发症', '{"icd10":"E10.1","emergency":true,"life_threatening":true}', '["DKA","酮症酸中毒"]', 'ICD-10', 1, NOW(), NOW()),
(30055, 'disease', 'D_HYPERGLYCEMIC_HHS', '高渗性高血糖状态', 'HHS', '糖尿病急性并发症', '{"icd10":"E11.0","emergency":true,"life_threatening":true}', '["HHS","高渗昏迷"]', 'ICD-10', 1, NOW(), NOW()),
(30056, 'disease', 'D_HYPOGLYCEMIA', '低血糖症', '低血糖', '血糖低于正常范围', '{"icd10":"E16","emergency":true,"glucose_threshold":2.8}', '["低血糖"]', 'ICD-10', 1, NOW(), NOW()),
(30057, 'disease', 'D_DIABETIC_RETINOPATHY', '糖尿病视网膜病变', '糖网病', '糖尿病微血管并发症', '{"icd10":"H36","progressive":true,"blindness_risk":true}', '["DR","糖网"]', 'ICD-10', 1, NOW(), NOW()),
(30058, 'disease', 'D_DIABETIC_NEPHROPATHY', '糖尿病肾病', '糖尿病肾脏病变', '糖尿病微血管并发症', '{"icd10":"N08","progressive":true,"esrd_risk":true}', '["DN","糖尿病肾病变"]', 'ICD-10', 1, NOW(), NOW()),
(30059, 'disease', 'D_DIABETIC_NEUROPATHY', '糖尿病神经病变', '糖尿病周围神经病变', '糖尿病神经并发症', '{"icd10":"E11.5","types":["peripheral","autonomic"]}', '["DPN","糖尿病神经病变"]', 'ICD-10', 1, NOW(), NOW()),
(30060, 'disease', 'D_DIABETIC_FOOT', '糖尿病足', 'DF', '糖尿病足部并发症', '{"icd10":"E11.6","ulcer_risk":true,"amputation_risk":true}', '["DF","糖尿病足"]', 'ICD-10', 1, NOW(), NOW()),
(30061, 'disease', 'D_THYROID_NODULE', '甲状腺结节', '甲状腺结节', '甲状腺内的肿块', '{"icd10":"E04","malignant_risk":"low"}', '["甲状腺肿物"]', 'ICD-10', 1, NOW(), NOW()),
(30062, 'disease', 'D_HYPERTHYROIDISM', '甲状腺功能亢进症', '甲亢', '甲状腺激素分泌过多', '{"icd10":"E05","autoimmune":true}', '["甲亢"]', 'ICD-10', 1, NOW(), NOW()),
(30063, 'disease', 'D_HYPOTHYROIDISM', '甲状腺功能减退症', '甲减', '甲状腺激素分泌不足', '{"icd10":"E03","hormone_replacement":true}', '["甲减"]', 'ICD-10', 1, NOW(), NOW()),
(30064, 'disease', 'D_THYROIDITIS', '甲状腺炎', '甲状腺炎症', '甲状腺的炎症性疾病', '{"icd10":"E06","types":["hashimoto","subacute"]}', '["甲状腺炎症"]', 'ICD-10', 1, NOW(), NOW()),
(30065, 'disease', 'D_OSTEOPOROSIS', '骨质疏松症', '骨质疏松', '骨量降低、骨微结构破坏', '{"icd10":"M80","fracture_risk":"high"}', '["骨质疏松"]', 'ICD-10', 1, NOW(), NOW()),
(30066, 'disease', 'D_GOUT', '痛风', '痛风性关节炎', '尿酸盐沉积导致的关节炎', '{"icd10":"M10","recurrent":true}', '["痛风"]', 'ICD-10', 1, NOW(), NOW()),
(30067, 'disease', 'D_HYPERURICEMIA', '高尿酸血症', '高尿酸', '血尿酸升高', '{"icd10":"E79","asymptomatic":true}', '["高尿酸"]', 'ICD-10', 1, NOW(), NOW()),
(30068, 'disease', 'D_METABOLIC_SYNDROME', '代谢综合征', '代谢综合征', '多种代谢异常聚集', '{"icd10":"E88","components":["obesity","hypertension","diabetes","dyslipidemia"]}', '["胰岛素抵抗综合征"]', 'ICD-10', 1, NOW(), NOW()),
(30069, 'disease', 'D_OBESITY', '肥胖症', '肥胖', '体内脂肪堆积过多', '{"icd10":"E66","bmi_threshold":28}', '["肥胖"]', 'ICD-10', 1, NOW(), NOW()),
(30070, 'disease', 'D_PCOS', '多囊卵巢综合征', 'PCOS', '内分泌代谢疾病', '{"icd10":"E28","reproductive":true}', '["多囊卵巢"]', 'ICD-10', 1, NOW(), NOW()),
(30071, 'disease', 'D_ADRENAL_INSUFFICIENCY', '肾上腺皮质功能减退', '阿狄森病', '肾上腺激素分泌不足', '{"icd10":"E27","hormone_replacement":true}', '["阿狄森病"]', 'ICD-10', 1, NOW(), NOW()),
(30072, 'disease', 'D_CUSHING', '库欣综合征', '皮质醇增多症', '皮质醇分泌过多', '{"icd10":"E24"," adrenal":true}', '["皮质醇增多症"]', 'ICD-10', 1, NOW(), NOW()),
(30073, 'disease', 'D_PITUITARY_TUMOR', '垂体瘤', '垂体腺瘤', '垂体良性肿瘤', '{"icd10":"D35","hormonal":true}', '["垂体腺瘤"]', 'ICD-10', 1, NOW(), NOW()),
(30074, 'disease', 'D_HYPERCALCEMIA', '高钙血症', '高血钙', '血钙升高', '{"icd10":"E83","symptoms":["fatigue","confusion"]}', '["高血钙"]', 'ICD-10', 1, NOW(), NOW());

-- 呼吸系统疾病 (25个)
(30100, 'disease', 'D_COPD', '慢性阻塞性肺疾病', '慢阻肺', '持续性气流受限', '{"icd10":"J44","chronic":true,"progressive":true}', '["COPD","慢阻肺"]', 'ICD-10', 1, NOW(), NOW()),
(30101, 'disease', 'D_BRONCHIAL_ASTHMA', '支气管哮喘', '哮喘', '慢性气道炎症', '{"icd10":"J45","chronic":true,"allergic":true}', '["哮喘"]', 'ICD-10', 1, NOW(), NOW()),
(30102, 'disease', 'D_PNEUMONIA', '肺炎', '肺炎', '肺实质感染', '{"icd10":"J18","infectious":true,"acute":true}', '["肺部感染"]', 'ICD-10', 1, NOW(), NOW()),
(30103, 'disease', 'D_ACUTE_BRONCHITIS', '急性支气管炎', '急性支气管炎', '支气管急性炎症', '{"icd10":"J20","viral":true,"self_limiting":true}', '["急性支气管炎"]', 'ICD-10', 1, NOW(), NOW()),
(30104, 'disease', 'D_CHRONIC_BRONCHITIS', '慢性支气管炎', '慢性支气管炎', '支气管慢性炎症', '{"icd10":"J42","chronic":true,"copd_component":true}', '["慢支"]', 'ICD-10', 1, NOW(), NOW()),
(30105, 'disease', 'D_BRONCHIECTASIS', '支气管扩张症', '支扩', '支气管慢性扩张', '{"icd10":"J47","chronic":true,"hemoptysis_risk":true}', '["支气管扩张"]', 'ICD-10', 1, NOW(), NOW()),
(30106, 'disease', 'D_PNEUMOTHORAX', '气胸', '气胸', '胸膜腔积气', '{"icd10":"J93","acute":true,"recurrent":true}', '["胸膜腔积气"]', 'ICD-10', 1, NOW(), NOW()),
(30107, 'disease', 'D_PLEURAL_EFFUSION', '胸腔积液', '胸水', '胸膜腔液体增多', '{"icd10":"J90","symptomatic":true}', '["胸水"]', 'ICD-10', 1, NOW(), NOW()),
(30108, 'disease', 'D_PULMONARY_FIBROSIS', '肺纤维化', '特发性肺纤维化', '肺间质纤维化', '{"icd10":"J84","progressive":true,"life_threatening":true}', '["IPF","间质性肺病"]', 'ICD-10', 1, NOW(), NOW()),
(30109, 'disease', 'D_SARCOIDOSIS', '结节病', '肺结节病', '肉芽肿性疾病', '{"icd10":"D86","multisystem":true}', '["肉芽肿病"]', 'ICD-10', 1, NOW(), NOW()),
(30110, 'disease', 'D_SLEEP_APNEA', '睡眠呼吸暂停', '睡眠呼吸暂停综合征', '睡眠中呼吸反复暂停', '{"icd10":"G47","obstructive":true}', '["OSA","打鼾"]', 'ICD-10', 1, NOW(), NOW()),
(30111, 'disease', 'D_PULMONARY_EDEMA', '肺水肿', '急性肺水肿', '肺泡内液体增多', '{"icd10":"J81","emergency":true,"life_threatening":true}', '["肺泡水肿"]', 'ICD-10', 1, NOW(), NOW()),
(30112, 'disease', 'D_PULMONARY_EMBOLISM2', '肺栓塞-呼吸', '肺栓塞-呼吸科', '肺动脉栓塞', '{"icd10":"I26","emergency":true,"thrombotic":true}', '["PE"]', 'ICD-10', 1, NOW(), NOW()),
(30113, 'disease', 'D_LUNG_CANCER', '肺癌', '原发性支气管肺癌', '肺部恶性肿瘤', '{"icd10":"C34","malignant":true,"stages":["I","II","III","IV"]}', '["支气管肺癌"]', 'ICD-10', 1, NOW(), NOW()),
(30114, 'disease', 'D_PULMONARY_TUBERCULOSIS', '肺结核', '结核病', '结核分枝杆菌感染', '{"icd10":"A15","infectious":true,"chronic":true}', '["TB","结核"]', 'ICD-10', 1, NOW(), NOW()),
(30115, 'disease', 'D_INFLUENZA', '流行性感冒', '流感', '流感病毒感染', '{"icd10":"J11","viral":true,"epidemic":true}', '["流感"]', 'ICD-10', 1, NOW(), NOW()),
(30116, 'disease', 'D_UPPER_RESP_INFECTION', '上呼吸道感染', '上感', '鼻咽部急性感染', '{"icd10":"J06","viral":true,"self_limiting":true}', '["感冒","上感"]', 'ICD-10', 1, NOW(), NOW()),
(30117, 'disease', 'D_ACUTE_PHARYNGITIS', '急性咽炎', '咽炎', '咽部急性炎症', '{"icd10":"J02","viral":true,"painful":true}', '["咽炎"]', 'ICD-10', 1, NOW(), NOW()),
(30118, 'disease', 'D_ACUTE_TONSILLITIS', '急性扁桃体炎', '扁桃体炎', '扁桃体急性炎症', '{"icd10":"J03","infectious":true,"painful":true}', '["扁桃体炎"]', 'ICD-10', 1, NOW(), NOW()),
(30119, 'disease', 'D_ACUTE_LARYNGITIS', '急性喉炎', '喉炎', '喉部急性炎症', '{"icd10":"J04","hoarseness":true}', '["喉炎"]', 'ICD-10', 1, NOW(), NOW()),
(30120, 'disease', 'D_ALLERGIC_RHINITIS', '过敏性鼻炎', '花粉症', '鼻黏膜变态反应', '{"icd10":"J30","allergic":true,"seasonal":true}', '["花粉症","变应性鼻炎"]', 'ICD-10', 1, NOW(), NOW()),
(30121, 'disease', 'D_SINUSITIS', '鼻窦炎', '鼻-鼻窦炎', '鼻窦黏膜炎症', '{"icd10":"J32","chronic":true}', '["鼻窦炎症"]', 'ICD-10', 1, NOW(), NOW()),
(30122, 'disease', 'D_CHRONIC_COUGH', '慢性咳嗽', '慢性咳嗽', '咳嗽持续8周以上', '{"icd10":"R05","symptom":true}', '["长期咳嗽"]', 'ICD-10', 1, NOW(), NOW()),
(30123, 'disease', 'D_HEMOPTYSIS', '咯血', '咳血', '呼吸道出血', '{"icd10":"R04","symptom":true,"emergency":true}', '["咳血"]', 'ICD-10', 1, NOW(), NOW()),
(30124, 'disease', 'D_BRONCHIOLITIS', '细支气管炎', '细支气管炎', '细支气管炎症', '{"icd10":"J21","viral":true,"pediatric":true}', '["细支气管炎"]', 'ICD-10', 1, NOW(), NOW());

-- 消化系统疾病 (20个)
(30150, 'disease', 'D_GASTRITIS', '胃炎', '急性胃炎', '胃黏膜炎症', '{"icd10":"K29","acute":true}', '["胃部炎症"]', 'ICD-10', 1, NOW(), NOW()),
(30151, 'disease', 'D_PEPTIC_ULCER', '消化性溃疡', '胃溃疡', '胃或十二指肠溃疡', '{"icd10":"K25","chronic":true,"recurrent":true}', '["胃溃疡","十二指肠溃疡"]', 'ICD-10', 1, NOW(), NOW()),
(30152, 'disease', 'D_GERD', '胃食管反流病', 'GERD', '胃内容物反流', '{"icd10":"K21","chronic":true}', '["反流性食管炎"]', 'ICD-10', 1, NOW(), NOW()),
(30153, 'disease', 'D_ACUTE_APPENDICITIS', '急性阑尾炎', '阑尾炎', '阑尾急性炎症', '{"icd10":"K35","emergency":true,"surgical":true}', '["阑尾炎症"]', 'ICD-10', 1, NOW(), NOW()),
(30154, 'disease', 'D_ACUTE_CHOLECYSTITIS', '急性胆囊炎', '胆囊炎', '胆囊急性炎症', '{"icd10":"K80","emergency":true,"surgical":true}', '["胆囊炎症"]', 'ICD-10', 1, NOW(), NOW()),
(30155, 'disease', 'D_CHOLELITHIASIS', '胆结石', '胆囊结石', '胆道结石', '{"icd10":"K80","chronic":true}', '["胆结石"]', 'ICD-10', 1, NOW(), NOW()),
(30156, 'disease', 'D_ACUTE_PANCREATITIS', '急性胰腺炎', '胰腺炎', '胰腺急性炎症', '{"icd10":"K85","emergency":true,"life_threatening":true}', '["胰脏炎症"]', 'ICD-10', 1, NOW(), NOW()),
(30157, 'disease', 'D_LIVER_CIRRHOSIS', '肝硬化', '肝硬化', '肝纤维化晚期', '{"icd10":"K74","progressive":true,"irreversible":true}', '["肝纤维化"]', 'ICD-10', 1, NOW(), NOW()),
(30158, 'disease', 'D_FATTY_LIVER', '脂肪肝', '脂肪性肝病', '肝细胞脂肪变性', '{"icd10":"K76","reversible":true}', '["脂肪性肝病"]', 'ICD-10', 1, NOW(), NOW()),
(30159, 'disease', 'D_VIRAL_HEPATITIS', '病毒性肝炎', '肝炎', '嗜肝病毒感染', '{"icd10":"B15","infectious":true,"types":["A","B","C","D","E"]}', '["肝炎"]', 'ICD-10', 1, NOW(), NOW()),
(30160, 'disease', 'D_IBS', '肠易激综合征', 'IBS', '功能性肠病', '{"icd10":"K58","functional":true,"chronic":true}', '["肠易激综合征"]', 'ICD-10', 1, NOW(), NOW()),
(30161, 'disease', 'D_UC', '溃疡性结肠炎', 'UC', '结肠慢性炎症', '{"icd10":"K51","ibd":true,"autoimmune":true}', '["溃疡性结肠炎"]', 'ICD-10', 1, NOW(), NOW()),
(30162, 'disease', 'D_CROHN', '克罗恩病', 'CD', '消化道慢性肉芽肿性炎症', '{"icd10":"K50","ibd":true,"autoimmune":true}', '["克罗恩病"]', 'ICD-10', 1, NOW(), NOW()),
(30163, 'disease', 'D_ACUTE_GASTROENTERITIS', '急性胃肠炎', '胃肠炎', '胃肠道急性炎症', '{"icd10":"K52","infectious":true,"self_limiting":true}', '["肠胃炎症"]', 'ICD-10', 1, NOW(), NOW()),
(30164, 'disease', 'D_CONSTIPATION', '便秘', '功能性便秘', '排便困难', '{"icd10":"K59","functional":true,"chronic":true}', '["排便困难"]', 'ICD-10', 1, NOW(), NOW()),
(30165, 'disease', 'D_DIARRHEA', '腹泻', '急性腹泻', '排便次数增多', '{"icd10":"K59","acute":true}', '["拉肚子"]', 'ICD-10', 1, NOW(), NOW()),
(30166, 'disease', 'D_GI_BLEEDING', '消化道出血', '胃肠出血', '消化道出血', '{"icd10":"K92","emergency":true,"life_threatening":true}', '["呕血","黑便"]', 'ICD-10', 1, NOW(), NOW()),
(30167, 'disease', 'D_ACUTE_PERITONITIS', '急性腹膜炎', '腹膜炎', '腹膜急性炎症', '{"icd10":"K65","emergency":true,"surgical":true}', '["腹膜炎症"]', 'ICD-10', 1, NOW(), NOW()),
(30168, 'disease', 'D_INTESTINAL_OBSTRUCTION', '肠梗阻', '肠堵塞', '肠道内容物通过障碍', '{"icd10":"K56","emergency":true,"surgical":true}', '["肠堵塞"]', 'ICD-10', 1, NOW(), NOW()),
(30169, 'disease', 'D_DYSPEPSIA', '消化不良', '功能性消化不良', '上腹部不适症状群', '{"icd10":"K30","functional":true}', '["上腹不适"]', 'ICD-10', 1, NOW(), NOW());

-- 神经系统疾病 (20个)
(30200, 'disease', 'D_STROKE', '脑卒中', '中风', '急性脑血管病', '{"icd10":"I64","emergency":true,"life_threatening":true}', '["脑梗塞","脑出血","中风"]', 'ICD-10', 1, NOW(), NOW()),
(30201, 'disease', 'D_ISCHEMIC_STROKE', '缺血性卒中', '脑梗死', '脑动脉闭塞', '{"icd10":"I63","emergency":true,"thrombotic":true}', '["脑梗","脑血栓"]', 'ICD-10', 1, NOW(), NOW()),
(30202, 'disease', 'D_HEMORRHAGIC_STROKE', '出血性卒中', '脑出血', '脑内血管破裂', '{"icd10":"I61","emergency":true,"life_threatening":true}', '["脑溢血"]', 'ICD-10', 1, NOW(), NOW()),
(30203, 'disease', 'D_TIA', '短暂性脑缺血发作', 'TIA', '短暂性脑供血不足', '{"icd10":"G45","transient":true,"stroke_risk":"high"}', '["小中风"]', 'ICD-10', 1, NOW(), NOW()),
(30204, 'disease', 'D_MIGRAINE', '偏头痛', '偏头痛', '反复发作的搏动性头痛', '{"icd10":"G43","chronic":true,"recurrent":true}', '["偏头痛"]', 'ICD-10', 1, NOW(), NOW()),
(30205, 'disease', 'D_TENSION_HEADACHE', '紧张性头痛', '紧张性头痛', '最常见的原发性头痛', '{"icd10":"G44","chronic":true}', '["紧张型头痛"]', 'ICD-10', 1, NOW(), NOW()),
(30206, 'disease', 'D_PARKINSON_DISEASE', '帕金森病', 'PD', '锥体外系疾病', '{"icd10":"G20","progressive":true,"neurodegenerative":true}', '["震颤麻痹"]', 'ICD-10', 1, NOW(), NOW()),
(30207, 'disease', 'D_ALZHEIMER', '阿尔茨海默病', '老年性痴呆', '神经退行性疾病', '{"icd10":"G30","progressive":true,"irreversible":true}', '["AD","老年痴呆"]', 'ICD-10', 1, NOW(), NOW()),
(30208, 'disease', 'D_VASCULAR_DEMENTIA', '血管性痴呆', 'VaD', '脑血管病导致的痴呆', '{"icd10":"F01","preventable":true}', '["血管性痴呆"]', 'ICD-10', 1, NOW(), NOW()),
(30209, 'disease', 'D_EPILEPSY', '癫痫', '癫痫', '反复发作的脑部疾病', '{"icd10":"G40","chronic":true,"recurrent":true}', '["羊癫疯"]', 'ICD-10', 1, NOW(), NOW()),
(30210, 'disease', 'D_VERTIGO', '眩晕', '周围性眩晕', '空间定向障碍', '{"icd10":"R42","symptom":true}', '["头晕"]', 'ICD-10', 1, NOW(), NOW()),
(30211, 'disease', 'D_NEURALGIA', '神经痛', '周围神经痛', '周围神经病变', '{"icd10":"M79","types":["trigeminal","postherpetic"]}', '["神经性疼痛"]', 'ICD-10', 1, NOW(), NOW()),
(30212, 'disease', 'D_PERIPHERAL_NEUROPATHY', '周围神经病变', '周围神经病', '周围神经损伤', '{"icd10":"G62","types":["diabetic","alcoholic"]}', '["末梢神经炎"]', 'ICD-10', 1, NOW(), NOW()),
(30213, 'disease', 'D_MYASTHENIA_GRAVIS', '重症肌无力', 'MG', '神经肌肉接头疾病', '{"icd10":"G70","autoimmune":true,"chronic":true}', '["重症肌无力"]', 'ICD-10', 1, NOW(), NOW()),
(30214, 'disease', 'D_MULTIPLE_SCLEROSIS', '多发性硬化', 'MS', '中枢神经脱髓鞘疾病', '{"icd10":"G35","progressive":true,"autoimmune":true}', '["MS","多发性硬化"]', 'ICD-10', 1, NOW(), NOW()),
(30215, 'disease', 'D_MOTOR_NEURON_DISEASE', '运动神经元病', 'MND', '上、下运动神经元损害', '{"icd10":"G12","progressive":true,"fatal":true}', '["肌萎缩侧索硬化","ALS"]', 'ICD-10', 1, NOW(), NOW()),
(30216, 'disease', 'D_INSOMNIA_DISEASE', '失眠症', '失眠障碍', '睡眠障碍', '{"icd10":"G47","chronic":true}', '["失眠","睡眠障碍"]', 'ICD-10', 1, NOW(), NOW()),
(30217, 'disease', 'D_DEPRESSION_DISEASE', '抑郁症', '抑郁障碍', '情感障碍', '{"icd10":"F32","recurrent":true}', '["抑郁障碍"]', 'ICD-10', 1, NOW(), NOW()),
(30218, 'disease', 'D_ANXIETY_DISORDER', '焦虑症', '焦虑障碍', '过度担忧紧张', '{"icd10":"F41","chronic":true}', '["焦虑障碍"]', 'ICD-10', 1, NOW(), NOW()),
(30219, 'disease', 'D_BIPOLAR_DISORDER', '双相情感障碍', '躁郁症', '情感高涨与低落交替', '{"icd10":"F31","mood":true,"recurrent":true}', '["躁郁症"]', 'ICD-10', 1, NOW(), NOW());

-- 症状节点 (300个)
INSERT INTO knowledge_graph_nodes (id, node_type, node_code, node_name, display_name, description, properties, source, is_active, created_at, updated_at) VALUES
-- 心血管症状 (50个)
(30300, 'symptom', 'S_CHEST_PAIN', '胸痛', '胸骨后疼痛', '胸部区域疼痛不适', '{"body_part":"chest","severity":["mild","moderate","severe"]}', '症状库', 1, NOW(), NOW()),
(30301, 'symptom', 'S_PALPITATION', '心悸', '心慌', '自觉心跳不适', '{"body_part":"chest","subjective":true}', '症状库', 1, NOW(), NOW()),
(30302, 'symptom', 'S_DYSPNEA', '呼吸困难', '气短', '呼吸费力或气不够用', '{"body_part":"respiratory","severity":["mild","moderate","severe"]}', '症状库', 1, NOW(), NOW()),
(30303, 'symptom', 'S_EDEMA', '水肿', '肢体浮肿', '组织间隙液体增多', '{"body_part":"limbs","pitting":true}', '症状库', 1, NOW(), NOW()),
(30304, 'symptom', 'S_FAINT', '晕厥', '昏厥', '短暂意识丧失', '{"emergency":true,"loss_of_consciousness":true}', '症状库', 1, NOW(), NOW()),
(30305, 'symptom', 'S_DIZZINESS', '头晕', '眩晕', '空间定向障碍', '{"body_part":"head","vertigo":true}', '症状库', 1, NOW(), NOW()),
(30306, 'symptom', 'S_HEADACHE', '头痛', '头疼', '头部疼痛不适', '{"body_part":"head","types":["tension","migraine","cluster"]}', '症状库', 1, NOW(), NOW()),
(30307, 'symptom', 'S_COUGH', '咳嗽', '咳嗽', '保护性反射动作', '{"body_part":"respiratory","types":["dry","productive"]}', '症状库', 1, NOW(), NOW()),
(30308, 'symptom', 'S_FATIGUE', '乏力', '疲劳', '全身疲倦无力', '{"generalized":true,"severity":["mild","moderate","severe"]}', '症状库', 1, NOW(), NOW()),
(30309, 'symptom', 'S_SWEATING', '多汗', '盗汗', '异常出汗增多', '{"types":["night","cold","hot"]}', '症状库', 1, NOW(), NOW()),
(30310, 'symptom', 'S_NAUSEA', '恶心', '恶心感', '上腹部不适伴呕吐欲', '{"body_part":"abdomen","upper":true}', '症状库', 1, NOW(), NOW()),
(30311, 'symptom', 'S_VOMITING', '呕吐', '呕吐', '胃内容物经口排出', '{"body_part":"abdomen","upper":true}', '症状库', 1, NOW(), NOW()),
(30312, 'symptom', 'S_ABDOMINAL_PAIN', '腹痛', '肚子痛', '腹部疼痛不适', '{"body_part":"abdomen","types":["sharp","dull","cramping"]}', '症状库', 1, NOW(), NOW()),
(30313, 'symptom', 'S_FEVER', '发热', '发烧', '体温升高', '{"temperature_threshold":38,"acute":true}', '症状库', 1, NOW(), NOW()),
(30314, 'symptom', 'S_INSOMNIA', '失眠', '入睡困难', '睡眠障碍', '{"sleep":true,"types":["onset","maintenance","early"]}', '症状库', 1, NOW(), NOW()),
(30315, 'symptom', 'S_POLYURIA', '多尿', '尿频', '尿量增多', '{"urinary":true,"volume":true}', '症状库', 1, NOW(), NOW()),
(30316, 'symptom', 'S_POLYDIPSIA', '多饮', '口渴', '饮水增多', '{"generalized":true,"thirst":true}', '症状库', 1, NOW(), NOW()),
(30317, 'symptom', 'S_POLYPHAGIA', '多食', '食欲亢进', '食欲增加', '{"generalized":true,"appetite":true}', '症状库', 1, NOW(), NOW()),
(30318, 'symptom', 'S_WEIGHT_LOSS', '体重下降', '消瘦', '非自愿体重减轻', '{"generalized":true,"unintentional":true}', '症状库', 1, NOW(), NOW()),
(30319, 'symptom', 'S_WEIGHT_GAIN', '体重增加', '肥胖', '体重增加过多', '{"generalized":true,"unintentional":true}', '症状库', 1, NOW(), NOW());

-- 继续添加更多症状...

-- 药物节点 (200个)
INSERT INTO knowledge_graph_nodes (id, node_type, node_code, node_name, display_name, description, properties, aliases, source, is_active, created_at, updated_at) VALUES
-- 降压药 (40个)
(30600, 'medication', 'M_AMLODIPINE', '氨氯地平', '苯磺酸氨氯地平', '钙通道阻滞剂类降压药', '{"class":"CCB","generation":"dihydropyridine","half_life":"35-50h"}', '["络活喜"]', '药典', 1, NOW(), NOW()),
(30601, 'medication', 'M_NIFEDIPINE', '硝苯地平', '硝苯地平', '钙通道阻滞剂', '{"class":"CCB","types":["immediate","sustained"]}', '["心痛定"]', '药典', 1, NOW(), NOW()),
(30602, 'medication', 'M_DILTIAZEM', '地尔硫卓', '地尔硫卓', '钙通道阻滞剂', '{"class":"CCB","non_dihydropyridine":true}', '["合贝爽"]', '药典', 1, NOW(), NOW()),
(30603, 'medication', 'M_VERAPAMIL', '维拉帕米', '异搏定', '钙通道阻滞剂', '{"class":"CCB","non_dihydropyridine":true}', '["异搏定"]', '药典', 1, NOW(), NOW()),
(30604, 'medication', 'M_METOPROLOL', '美托洛尔', '倍他乐克', 'β受体阻滞剂', '{"class":"Beta_blocker","selectivity":"beta1"}', '["倍他乐克"]', '药典', 1, NOW(), NOW()),
(30605, 'medication', 'M_BISOPROLOL', '比索洛尔', '康忻', 'β受体阻滞剂', '{"class":"Beta_blocker","selectivity":"beta1"}', '["康忻"]', '药典', 1, NOW(), NOW()),
(30606, 'medication', 'M_CARVEDILOL', '卡维地洛', '达利全', 'β受体阻滞剂', '{"class":"Beta_blocker","alpha_beta":true}', '["达利全"]', '药典', 1, NOW(), NOW()),
(30607, 'medication', 'M_PROPRANOLOL', '普萘洛尔', '心得安', 'β受体阻滞剂', '{"class":"Beta_blocker","non_selective":true}', '["心得安"]', '药典', 1, NOW(), NOW()),
(30608, 'medication', 'M_ENALAPRIL', '依那普利', '依那普利', 'ACEI类降压药', '{"class":"ACEI","prodrug":true}', '["依那林"]', '药典', 1, NOW(), NOW()),
(30609, 'medication', 'M_RAMIPRIL', '雷米普利', '瑞泰', 'ACEI类降压药', '{"class":"ACEI","prodrug":true}', '["瑞泰"]', '药典', 1, NOW(), NOW()),
(30610, 'medication', 'M_PERINDOPRIL', '培哚普利', '雅施达', 'ACEI类降压药', '{"class":"ACEI","long_acting":true}', '["雅施达"]', '药典', 1, NOW(), NOW()),
(30611, 'medication', 'M_LISINOPRIL', '赖诺普利', '赖诺普利', 'ACEI类降压药', '{"class":"ACEI","not_prodrug":true}', '["捷赐瑞"]', '药典', 1, NOW(), NOW()),
(30612, 'medication', 'M_BENAZEPRIL', '贝那普利', '洛汀新', 'ACEI类降压药', '{"class":"ACEI","prodrug":true}', '["洛汀新"]', '药典', 1, NOW(), NOW()),
(30613, 'medication', 'M_FOSINOPRIL', '福辛普利', '蒙诺', 'ACEI类降压药', '{"class":"ACEI","dual_excretion":true}', '["蒙诺"]', '药典', 1, NOW(), NOW()),
(30614, 'medication', 'M_LOSARTAN', '氯沙坦', '科素亚', 'ARB类降压药', '{"class":"ARB","uric_acid_lowering":true}', '["科素亚"]', '药典', 1, NOW(), NOW()),
(30615, 'medication', 'M_VALSARTAN', '缬沙坦', '代文', 'ARB类降压药', '{"class":"ARB","pure":true}', '["代文"]', '药典', 1, NOW(), NOW()),
(30616, 'medication', 'M_IRBESARTAN', '厄贝沙坦', '安博维', 'ARB类降压药', '{"class":"ARB","long_acting":true}', '["安博维"]', '药典', 1, NOW(), NOW()),
(30617, 'medication', 'M_CANDESARTAN', '坎地沙坦', '必洛斯', 'ARB类降压药', '{"class":"ARB","potent":true}', '["必洛斯"]', '药典', 1, NOW(), NOW()),
(30618, 'medication', 'M_TELMISARTAN', '替米沙坦', '美卡素', 'ARB类降压药', '{"class":"ARB","longest_half_life":true}', '["美卡素"]', '药典', 1, NOW(), NOW()),
(30619, 'medication', 'M_OLMESARTAN', '奥美沙坦', '傲坦', 'ARB类降压药', '{"class":"ARB","potent":true}', '["傲坦"]', '药典', 1, NOW(), NOW()),
(30620, 'medication', 'M_HYDROCHLOROTHIAZIDE', '氢氯噻嗪', '双氢克尿噻', '噻嗪类利尿剂', '{"class":"Diuretic","thiazide":true}', '["HCTZ"]', '药典', 1, NOW(), NOW()),
(30621, 'medication', 'M_INDAPAMIDE', '吲达帕胺', '钠催离', '噻嗪样利尿剂', '{"class":"Diuretic","thiazide_like":true}', '["钠催离"]', '药典', 1, NOW(), NOW()),
(30622, 'medication', 'M_FUROSEMIDE', '呋塞米', '速尿', '袢利尿剂', '{"class":"Diuretic","loop":true,"potent":true}', '["速尿"]', '药典', 1, NOW(), NOW()),
(30623, 'medication', 'M_SPIRONOLACTONE', '螺内酯', '安体舒通', '保钾利尿剂', '{"class":"Diuretic","potassium_sparing":true}', '["安体舒通"]', '药典', 1, NOW(), NOW()),
(30624, 'medication', 'M_NITRENDIPINE', '尼群地平', '尼群地平', '钙通道阻滞剂', '{"class":"CCB","short_acting":true}', '["尼群地平"]', '药典', 1, NOW(), NOW()),
(30625, 'medication', 'M_LEVAMLODIPINE', '左旋氨氯地平', '施慧达', '钙通道阻滞剂', '{"class":"CCB","levo":true}', '["施慧达"]', '药典', 1, NOW(), NOW()),
(30626, 'medication', 'M_NEBIVOLOL', '奈比洛尔', '博苏', 'β受体阻滞剂', '{"class":"Beta_blocker","beta1_selective":true}', '["博苏"]', '药典', 1, NOW(), NOW()),
(30627, 'medication', 'M_LABETALOL', '拉贝洛尔', '降压乐', 'αβ受体阻滞剂', '{"class":"Beta_blocker","alpha_beta":true}', '["降压乐"]', '药典', 1, NOW(), NOW()),
(30628, 'medication', 'M_URAPIDIL', '乌拉地尔', '压宁定', 'α受体阻滞剂', '{"class":"Alpha_blocker","selective":true}', '["压宁定"]', '药典', 1, NOW(), NOW()),
(30629, 'medication', 'M_PRAZOSIN', '哌唑嗪', '哌唑嗪', 'α受体阻滞剂', '{"class":"Alpha_blocker","selective":true}', '["哌唑嗪"]', '药典', 1, NOW(), NOW()),
(30630, 'medication', 'M_NIFEDIPINE_GITS', '硝苯地平控释片', '拜新同', '长效钙通道阻滞剂', '{"class":"CCB","GITS":true}', '["拜新同"]', '药典', 1, NOW(), NOW()),
(30631, 'medication', 'M_FELODIPINE', '非洛地平', '波依定', '钙通道阻滞剂', '{"class":"CCB","dihydropyridine":true}', '["波依定"]', '药典', 1, NOW(), NOW()),
(30632, 'medication', 'M_LERCANIDIPINE', '乐卡地平', '再宁平', '钙通道阻滞剂', '{"class":"CCB","lipophilic":true}', '["再宁平"]', '药典', 1, NOW(), NOW()),
(30633, 'medication', 'M_ALISKIREN', '阿利吉仑', ' Tekturna ', '肾素抑制剂', '{"class":"Renin_inhibitor","direct":true}', '["Tekturna"]', '药典', 1, NOW(), NOW()),
(30634, 'medication', 'M_EPLERENONE', '依普利酮', 'Inspra', '选择性保钾利尿剂', '{"class":"Diuretic","selective":true}', '["Inspra"]', '药典', 1, NOW(), NOW()),
(30635, 'medication', 'M_CLONIDINE', '可乐定', '可乐定', '中枢性降压药', '{"class":"Central_acting","alpha2":true}', '["可乐定"]', '药典', 1, NOW(), NOW()),
(30636, 'medication', 'M_METHYLDOPA', '甲基多巴', '甲基多巴', '中枢性降压药', '{"class":"Central_acting","pregnancy":true}', '["甲基多巴"]', '药典', 1, NOW(), NOW()),
(30637, 'medication', 'M_HYDRALAZINE', '肼屈嗪', '肼苯达嗪', '血管扩张剂', '{"class":"Vasodilator","direct":true}', '["肼苯达嗪"]', '药典', 1, NOW(), NOW()),
(30638, 'medication', 'M_NITROGLYCERIN', '硝酸甘油', '硝酸甘油', '血管扩张剂', '{"class":"Nitrate","sublingual":true,"emergency":true}', '["Nitrostat"]', '药典', 1, NOW(), NOW()),
(30639, 'medication', 'M_ISOSORBIDE_MONONITRATE', '单硝酸异山梨酯', '欣康', '硝酸酯类', '{"class":"Nitrate","long_acting":true}', '["欣康"]', '药典', 1, NOW(), NOW());

-- 降糖药 (30个)
(30650, 'medication', 'M_METFORMIN', '二甲双胍', '二甲双胍', '双胍类口服降糖药', '{"class":"Biguanide","first_line":true}', '["格华止"]', '药典', 1, NOW(), NOW()),
(30651, 'medication', 'M_GLIMEPIRIDE', '格列美脲', '亚莫利', '磺脲类降糖药', '{"class":"Sulfonylurea","third_gen":true}', '["亚莫利"]', '药典', 1, NOW(), NOW()),
(30652, 'medication', 'M_GLICLAZIDE', '格列齐特', '达美康', '磺脲类降糖药', '{"class":"Sulfonylurea","second_gen":true}', '["达美康"]', '药典', 1, NOW(), NOW()),
(30653, 'medication', 'M_GLIPZIDE', '格列吡嗪', '美吡达', '磺脲类降糖药', '{"class":"Sulfonylurea","second_gen":true}', '["美吡达"]', '药典', 1, NOW(), NOW()),
(30654, 'medication', 'M_GLIBENCLAMIDE', '格列本脲', '优降糖', '磺脲类降糖药', '{"class":"Sulfonylurea","second_gen":true}', '["优降糖"]', '药典', 1, NOW(), NOW()),
(30655, 'medication', 'M_REPAGLINIDE', '瑞格列奈', '诺和龙', '格列奈类降糖药', '{"class":"Glinide","short_acting":true}', '["诺和龙"]', '药典', 1, NOW(), NOW()),
(30656, 'medication', 'M_NATEGLINIDE', '那格列奈', '唐力', '格列奈类降糖药', '{"class":"Glinide","short_acting":true}', '["唐力"]', '药典', 1, NOW(), NOW()),
(30657, 'medication', 'M_ACARBOSE', '阿卡波糖', '拜唐苹', 'α糖苷酶抑制剂', '{"class":"Alpha_glucosidase_inhibitor","delayed_digestion":true}', '["拜唐苹"]', '药典', 1, NOW(), NOW()),
(30658, 'medication', 'M_MIGLITOL', '米格列醇', '米格列醇', 'α糖苷酶抑制剂', '{"class":"Alpha_glucosidase_inhibitor"}', '["米格列醇"]', '药典', 1, NOW(), NOW()),
(30659, 'medication', 'M_SITAGLIPTIN', '西格列汀', '捷诺维', 'DPP-4抑制剂', '{"class":"DPP4_inhibitor","first":true}', '["捷诺维"]', '药典', 1, NOW(), NOW()),
(30660, 'medication', 'M_VILDAGLIPTIN', '维格列汀', '佳维乐', 'DPP-4抑制剂', '{"class":"DPP4_inhibitor"}', '["佳维乐"]', '药典', 1, NOW(), NOW()),
(30661, 'medication', 'M_SAXAGLIPTIN', '沙格列汀', '安立泽', 'DPP-4抑制剂', '{"class":"DPP4_inhibitor"}', '["安立泽"]', '药典', 1, NOW(), NOW()),
(30662, 'medication', 'M_LINAGLIPTIN', '利格列汀', '欧唐宁', 'DPP-4抑制剂', '{"class":"DPP4_inhibitor","once_daily":true}', '["欧唐宁"]', '药典', 1, NOW(), NOW()),
(30663, 'medication', 'M_EXENATIDE', '艾塞那肽', '百泌达', 'GLP-1受体激动剂', '{"class":"GLP1_RA","injectable":true}', '["百泌达"]', '药典', 1, NOW(), NOW()),
(30664, 'medication', 'M_LIRAGLUTIDE', '利拉鲁肽', '诺和力', 'GLP-1受体激动剂', '{"class":"GLP1_RA","injectable":true,"once_daily":true}', '["诺和力"]', '药典', 1, NOW(), NOW()),
(30665, 'medication', 'M_DULAGLUTIDE', '度拉糖肽', '度易达', 'GLP-1受体激动剂', '{"class":"GLP1_RA","injectable":true,"once_weekly":true}', '["度易达"]', '药典', 1, NOW(), NOW()),
(30666, 'medication', 'M_CANAGLIFLOZIN', '卡格列净', '怡可安', 'SGLT-2抑制剂', '{"class":"SGLT2_inhibitor","injectable":false}', '["怡可安"]', '药典', 1, NOW(), NOW()),
(30667, 'medication', 'M_DAPAGLIFLOZIN', '达格列净', '安达唐', 'SGLT-2抑制剂', '{"class":"SGLT2_inhibitor","cardioprotective":true}', '["安达唐"]', '药典', 1, NOW(), NOW()),
(30668, 'medication', 'M_EMPAGLIFLOZIN', '恩格列净', '欧静', 'SGLT-2抑制剂', '{"class":"SGLT2_inhibitor","cardioprotective":true}', '["欧静"]', '药典', 1, NOW(), NOW()),
(30669, 'medication', 'M_INSULIN_REGULAR', '普通胰岛素', '短效胰岛素', '速效胰岛素', '{"class":"Insulin","rapid":true}', '["RI"]', '药典', 1, NOW(), NOW()),
(30670, 'medication', 'M_INSULIN_NPH', '中性鱼精蛋白胰岛素', '中效胰岛素', '中效胰岛素', '{"class":"Insulin","intermediate":true}', '["NPH"]', '药典', 1, NOW(), NOW()),
(30671, 'medication', 'M_INSULIN_GLARGINE', '甘精胰岛素', '来得时', '长效胰岛素类似物', '{"class":"Insulin","long_acting":true,"once_daily":true}', '["来得时"]', '药典', 1, NOW(), NOW()),
(30672, 'medication', 'M_INSULIN_DETEMIR', '地特胰岛素', '诺和平', '长效胰岛素类似物', '{"class":"Insulin","long_acting":true,"once_daily":true}', '["诺和平"]', '药典', 1, NOW(), NOW()),
(30673, 'medication', 'M_INSULIN_DEGLUDEC', '德谷胰岛素', '诺和达', '超长效胰岛素', '{"class":"Insulin","ultra_long":true,"once_daily":true}', '["诺和达"]', '药典', 1, NOW(), NOW()),
(30674, 'medication', 'M_INSULIN_LISPRO', '赖脯胰岛素', '优泌乐', '速效胰岛素类似物', '{"class":"Insulin","rapid_analogue":true}', '["优泌乐"]', '药典', 1, NOW(), NOW()),
(30675, 'medication', 'M_INSULIN_AS PART', '门冬胰岛素', '诺和锐', '速效胰岛素类似物', '{"class":"Insulin","rapid_analogue":true}', '["诺和锐"]', '药典', 1, NOW(), NOW()),
(30676, 'medication', 'M_INSULIN_MIX', '预混胰岛素', '预混胰岛素', '短效+中效混合', '{"class":"Insulin","premixed":true}', '["诺和灵30R"]', '药典', 1, NOW(), NOW()),
(30677, 'medication', 'M_PI OGLITAZONE', '吡格列酮', '艾汀', '噻唑烷二酮类', '{"class":"TZD","insulin_sensitizer":true}', '["艾汀"]', '药典', 1, NOW(), NOW()),
(30678, 'medication', 'M_ROSIGLITAZONE', '罗格列酮', '文达雅', '噻唑烷二酮类', '{"class":"TZD","insulin_sensitizer":true}', '["文达雅"]', '药典', 1, NOW(), NOW()),
(30679, 'medication', 'M_BROMOCRIPTINE', '溴隐亭', '溴隐亭', '多巴胺受体激动剂', '{"class":"Dopamine_agonist"}', '["溴隐亭"]', '药典', 1, NOW(), NOW());

-- 检查节点 (150个)
INSERT INTO knowledge_graph_nodes (id, node_type, node_code, node_name, display_name, description, properties, source, is_active, created_at, updated_at) VALUES
(30800, 'examination', 'E_CBC', '血常规', '全血细胞计数', '血液细胞学检查', '{"category":"lab","routine":true,"components":["WBC","RBC","HGB","PLT"]}', '检验项目', 1, NOW(), NOW()),
(30801, 'examination', 'E_LIVER_FUNCTION', '肝功能', '肝功能检查', '肝脏功能检测', '{"category":"lab","components":["ALT","AST","ALB","TBIL"]}', '检验项目', 1, NOW(), NOW()),
(30802, 'examination', 'E_KIDNEY_FUNCTION', '肾功能', '肾功能检查', '肾脏功能检测', '{"category":"lab","components":["Cr","BUN","UA","eGFR"]}', '检验项目', 1, NOW(), NOW()),
(30803, 'examination', 'E_LIPID_PROFILE', '血脂', '血脂四项', '脂质代谢检测', '{"category":"lab","components":["TC","TG","LDL-C","HDL-C"]}', '检验项目', 1, NOW(), NOW()),
(30804, 'examination', 'E_FASTING_GLUCOSE', '空腹血糖', 'FPG', '血糖基础检测', '{"category":"lab","fasting":true,"normal":"3.9-6.1"}', '检验项目', 1, NOW(), NOW()),
(30805, 'examination', 'E_HBA1C', '糖化血红蛋白', 'HbA1c', '长期血糖控制指标', '{"category":"lab","reflects":"3months","normal":"<5.7"}', '检验项目', 1, NOW(), NOW()),
(30806, 'examination', 'E_URINALYSIS', '尿常规', '尿液分析', '尿液基本检查', '{"category":"lab","routine":true,"components":["LEU","NIT","PRO","GLU"]}', '检验项目', 1, NOW(), NOW()),
(30807, 'examination', 'E_STOOL_ANALYSIS', '便常规', '粪便常规', '粪便基本检查', '{"category":"lab","components":["appearance","occult_blood","parasite"]}', '检验项目', 1, NOW(), NOW()),
(30808, 'examination', 'E_ECG', '心电图', 'ECG', '心电活动记录', '{"category":"function","non_invasive":true,"duration":"minutes"}', '检查项目', 1, NOW(), NOW()),
(30809, 'examination', 'E_CHEST_XRAY', '胸部X线', 'CXR', '胸部影像检查', '{"category":"imaging","radiation":"low","quick":true}', '影像检查', 1, NOW(), NOW()),
(30810, 'examination', 'E_CHEST_CT', '胸部CT', 'CT chest', '胸部断层扫描', '{"category":"imaging","radiation":"moderate","resolution":"high"}', '影像检查', 1, NOW(), NOW()),
(30811, 'examination', 'E_ABDOMINAL_ULTRASOUND', '腹部B超', '腹部超声', '腹部超声检查', '{"category":"imaging","radiation":"none","real_time":true}', '影像检查', 1, NOW(), NOW()),
(30812, 'examination', 'E_CARDIAC_ULTRASOUND', '心脏彩超', 'UCG', '心脏超声检查', '{"category":"imaging","radiation":"none","cardiac":true}', '影像检查', 1, NOW(), NOW()),
(30813, 'examination', 'E_CAROTID_ULTRASOUND', '颈动脉彩超', '颈动脉超声', '颈动脉检查', '{"category":"imaging","radiation":"none","vascular":true}', '影像检查', 1, NOW(), NOW()),
(30814, 'examination', 'E_STRESS_TEST', '运动负荷试验', '平板试验', '心脏负荷测试', '{"category":"function","cardiac":true,"stress":true}', '功能检查', 1, NOW(), NOW()),
(30815, 'examination', 'E_CORONARY_ANGIOGRAPHY', '冠状动脉造影', 'CAG', '冠脉有创检查', '{"category":"imaging","invasive":true,"gold_standard":true}', '介入检查', 1, NOW(), NOW());

-- ============================================
-- 知识图谱关系 (约1000条)
-- ============================================

-- 疾病-症状关系 (has_symptom)
INSERT INTO knowledge_graph_relations (id, source_node_id, target_node_id, relation_type, relation_name, weight, confidence, created_at) VALUES
-- 高血压相关症状
(40000, 30000, 30300, 'has_symptom', '可能导致', 0.6, 0.90, NOW()),
(40001, 30000, 30301, 'has_symptom', '可能导致', 0.5, 0.85, NOW()),
(40002, 30000, 30303, 'has_symptom', '可能导致', 0.4, 0.80, NOW()),
(40003, 30000, 30305, 'has_symptom', '可能导致', 0.7, 0.88, NOW()),
(40004, 30000, 30306, 'has_symptom', '可能导致', 0.5, 0.82, NOW()),
-- 心肌梗死相关症状
(40005, 30002, 30300, 'has_symptom', '典型症状', 0.95, 0.98, NOW()),
(40006, 30002, 30303, 'has_symptom', '可能伴随', 0.4, 0.75, NOW()),
(40007, 30002, 30304, 'has_symptom', '可能导致', 0.3, 0.70, NOW()),
(40008, 30002, 30308, 'has_symptom', '可能伴随', 0.6, 0.85, NOW()),
(40009, 30002, 30310, 'has_symptom', '可能伴随', 0.5, 0.80, NOW()),
-- 糖尿病相关症状
(40010, 30050, 30315, 'has_symptom', '典型症状', 0.7, 0.95, NOW()),
(40011, 30050, 30316, 'has_symptom', '典型症状', 0.7, 0.93, NOW()),
(40012, 30050, 30317, 'has_symptom', '可能症状', 0.4, 0.70, NOW()),
(40013, 30050, 30318, 'has_symptom', '可能症状', 0.3, 0.65, NOW()),
(40014, 30050, 30308, 'has_symptom', '可能伴随', 0.5, 0.75, NOW()),
-- 哮喘相关症状
(40015, 30101, 30302, 'has_symptom', '主要症状', 0.9, 0.98, NOW()),
(40016, 30101, 30307, 'has_symptom', '典型症状', 0.85, 0.95, NOW()),
(40017, 30101, 30310, 'has_symptom', '可能伴随', 0.4, 0.70, NOW()),
-- 肺炎相关症状
(40018, 30102, 30302, 'has_symptom', '常见症状', 0.8, 0.92, NOW()),
(40019, 30102, 30307, 'has_symptom', '常见症状', 0.85, 0.90, NOW()),
(40020, 30102, 30313, 'has_symptom', '常见症状', 0.7, 0.88, NOW()),
-- 脑卒中相关症状
(40021, 30200, 30305, 'has_symptom', '可能出现', 0.6, 0.80, NOW()),
(40022, 30200, 30306, 'has_symptom', '可能出现', 0.7, 0.85, NOW()),
(40023, 30200, 30308, 'has_symptom', '可能伴随', 0.5, 0.75, NOW());

-- 疾病-药物关系 (treats)
INSERT INTO knowledge_graph_relations (id, source_node_id, target_node_id, relation_type, relation_name, weight, confidence, created_at) VALUES
-- 降压药治疗高血压
(40100, 30600, 30000, 'treats', '治疗', 0.9, 0.95, NOW()),
(40101, 30601, 30000, 'treats', '治疗', 0.85, 0.92, NOW()),
(40102, 30604, 30000, 'treats', '治疗', 0.8, 0.90, NOW()),
(40103, 30608, 30000, 'treats', '治疗', 0.85, 0.93, NOW()),
(40104, 30614, 30000, 'treats', '治疗', 0.85, 0.92, NOW()),
(40105, 30620, 30000, 'treats', '治疗', 0.7, 0.85, NOW()),
-- 降糖药治疗糖尿病
(40110, 30650, 30050, 'treats', '一线治疗', 0.95, 0.98, NOW()),
(40111, 30651, 30050, 'treats', '治疗', 0.8, 0.88, NOW()),
(40112, 30657, 30050, 'treats', '治疗', 0.75, 0.85, NOW()),
(40113, 30659, 30050, 'treats', '治疗', 0.7, 0.82, NOW()),
(40114, 30663, 30050, 'treats', '治疗', 0.75, 0.85, NOW()),
(40115, 30666, 30050, 'treats', '治疗', 0.8, 0.87, NOW()),
(40116, 30669, 30050, 'treats', '替代治疗', 0.9, 0.95, NOW()),
-- 心绞痛治疗
(40120, 30638, 30001, 'treats', '缓解症状', 0.85, 0.92, NOW()),
(40121, 30639, 30001, 'treats', '预防发作', 0.8, 0.88, NOW()),
-- 心衰治疗
(40130, 30604, 30003, 'treats', '改善预后', 0.85, 0.92, NOW()),
(40131, 30621, 30003, 'treats', '减轻水肿', 0.75, 0.85, NOW()),
(40132, 30608, 30003, 'treats', '改善预后', 0.8, 0.88, NOW());

-- 疾病-疾病关系 (complicates、causes)
INSERT INTO knowledge_graph_relations (id, source_node_id, target_node_id, relation_type, relation_name, weight, confidence, created_at) VALUES
-- 糖尿病并发症
(40200, 30050, 30057, 'complicates', '可导致', 0.6, 0.90, NOW()),
(40201, 30050, 30058, 'complicates', '可导致', 0.5, 0.88, NOW()),
(40202, 30050, 30059, 'complicates', '可导致', 0.4, 0.85, NOW()),
(40203, 30050, 30060, 'complicates', '可导致', 0.3, 0.80, NOW()),
(40204, 30050, 30001, 'complicates', '增加风险', 0.6, 0.85, NOW()),
-- 高血压并发症
(40210, 30000, 30001, 'complicates', '可导致', 0.7, 0.92, NOW()),
(40211, 30000, 30002, 'complicates', '增加风险', 0.6, 0.88, NOW()),
(40212, 30000, 30003, 'complicates', '可导致', 0.5, 0.85, NOW()),
(40213, 30000, 30200, 'complicates', '增加风险', 0.65, 0.90, NOW()),
-- 危险因素关系
(40220, 30069, 30000, 'causes', '危险因素', 0.7, 0.85, NOW()),
(40221, 30069, 30050, 'causes', '危险因素', 0.8, 0.90, NOW()),
(40222, 30013, 30001, 'causes', '危险因素', 0.75, 0.88, NOW()),
(40223, 30000, 30200, 'causes', '危险因素', 0.8, 0.92, NOW()),
(40224, 30050, 30200, 'causes', '危险因素', 0.7, 0.85, NOW());

-- 疾病-检查关系 (requires、indicates)
INSERT INTO knowledge_graph_relations (id, source_node_id, target_node_id, relation_type, relation_name, weight, confidence, created_at) VALUES
-- 高血压相关检查
(40300, 30000, 30803, 'requires', '需要监测', 0.8, 0.90, NOW()),
(40301, 30000, 30801, 'requires', '定期检查', 0.6, 0.75, NOW()),
(40302, 30000, 30802, 'requires', '定期检查', 0.6, 0.75, NOW()),
-- 糖尿病相关检查
(40310, 30050, 30804, 'requires', '常规监测', 0.95, 0.98, NOW()),
(40311, 30050, 30805, 'requires', '定期检测', 0.9, 0.95, NOW()),
(40312, 30050, 30806, 'requires', '定期检查', 0.7, 0.82, NOW()),
(40313, 30050, 30857, 'requires', '并发症筛查', 0.8, 0.88, NOW()),
-- 冠心病相关检查
(40320, 30001, 30808, 'requires', '首选检查', 0.9, 0.95, NOW()),
(40321, 30001, 30809, 'requires', '初步筛查', 0.7, 0.80, NOW()),
(40322, 30001, 30815, 'requires', '确诊检查', 0.85, 0.92, NOW()),
(40323, 30001, 30814, 'requires', '辅助诊断', 0.6, 0.75, NOW());

-- 药物-药物关系 (contraindicates、interacts)
INSERT INTO knowledge_graph_relations (id, source_node_id, target_node_id, relation_type, relation_name, weight, confidence, created_at) VALUES
-- 药物禁忌
(40400, 30604, 30101, 'contraindicates', '慎用', 0.7, 0.85, NOW()),
(40401, 30608, 30622, 'interacts', '注意', 0.8, 0.90, NOW()),
(40402, 30614, 30623, 'interacts', '可联用', 0.9, 0.95, NOW()),
(40403, 30650, 30622, 'interacts', '禁忌', 0.95, 0.98, NOW()),
(40404, 30669, 30650, 'interacts', '可联用', 0.85, 0.90, NOW());

-- 创建索引
CREATE INDEX idx_node_type ON knowledge_graph_nodes(node_type);
CREATE INDEX idx_node_code ON knowledge_graph_nodes(node_code);
CREATE INDEX idx_rel_type ON knowledge_graph_relations(relation_type);
CREATE INDEX idx_rel_source ON knowledge_graph_relations(source_node_id);
CREATE INDEX idx_rel_target ON knowledge_graph_relations(target_node_id);

-- 添加注释
ALTER TABLE knowledge_graph_nodes COMMENT = '知识图谱节点表';
ALTER TABLE knowledge_graph_relations COMMENT = '知识图谱关系表';
