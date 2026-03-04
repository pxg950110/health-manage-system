-- ============================================
-- 知识库分类测试数据
-- 文件: 51_knowledge_categories.sql
-- 描述: 知识库分类体系数据
-- 数据量: 50条分类
-- ID范围: 1000-1049
-- ============================================

-- 知识库分类表
DROP TABLE IF EXISTS knowledge_categories;
CREATE TABLE knowledge_categories (
    id INT PRIMARY KEY,
    parent_id INT DEFAULT NULL,
    category_code VARCHAR(50) UNIQUE,
    category_name VARCHAR(100) NOT NULL,
    category_level INT NOT NULL,
    category_path VARCHAR(500),
    icon VARCHAR(100),
    description TEXT,
    sort_order INT DEFAULT 0,
    knowledge_count INT DEFAULT 0,
    is_active TINYINT(1) DEFAULT 1,
    created_at DATETIME,
    updated_at DATETIME
);

-- 一级分类 (10个)
INSERT INTO knowledge_categories (id, parent_id, category_code, category_name, category_level, category_path, icon, description, sort_order, knowledge_count, is_active, created_at, updated_at) VALUES
(1000, NULL, 'DISEASE', '疾病知识', 1, '/DISEASE', 'disease', '各类疾病的定义、病因、症状、诊断、治疗等知识', 1, 200, 1, NOW(), NOW()),
(1001, NULL, 'MEDICATION', '用药知识', 1, '/MEDICATION', 'medication', '药品信息、用法用量、不良反应、注意事项等', 2, 150, 1, NOW(), NOW()),
(1002, NULL, 'EXAMINATION', '检验检查', 1, '/EXAMINATION', 'examination', '各种检验检查项目的意义、正常值、异常结果解读', 3, 100, 1, NOW(), NOW()),
(1003, NULL, 'LIFESTYLE', '健康生活方式', 1, '/LIFESTYLE', 'lifestyle', '饮食、运动、睡眠、心理等健康生活方式指导', 4, 50, 1, NOW(), NOW()),
(1004, NULL, 'SYMPTOM', '症状知识', 1, '/SYMPTOM', 'symptom', '常见症状的识别、原因、处理方法', 5, 80, 1, NOW(), NOW()),
(1005, NULL, 'PREVENTION', '预防保健', 1, '/PREVENTION', 'prevention', '疾病预防、健康体检、疫苗接种等知识', 6, 60, 1, NOW(), NOW()),
(1006, NULL, 'EMERGENCY', '急救知识', 1, '/EMERGENCY', 'emergency', '常见急症的识别与急救处理方法', 7, 40, 1, NOW(), NOW()),
(1007, NULL, 'REHABILITATION', '康复知识', 1, '/REHABILITATION', 'rehabilitation', '疾病康复、功能锻炼、康复护理等知识', 8, 30, 1, NOW(), NOW()),
(1008, NULL, 'NUTRITION', '营养膳食', 1, '/NUTRITION', 'nutrition', '营养知识、膳食指南、特殊人群营养需求', 9, 45, 1, NOW(), NOW()),
(1009, NULL, 'MENTAL', '心理健康', 1, '/MENTAL', 'mental', '心理健康知识、心理调适方法', 10, 35, 1, NOW(), NOW());

-- 二级分类 - 疾病知识 (15个)
INSERT INTO knowledge_categories (id, parent_id, category_code, category_name, category_level, category_path, icon, description, sort_order, knowledge_count, is_active, created_at, updated_at) VALUES
(1010, 1000, 'DISEASE_CHRONIC', '慢性疾病', 2, '/DISEASE/CHRONIC', 'chronic', '高血压、糖尿病、冠心病等慢性疾病知识', 1, 50, 1, NOW(), NOW()),
(1011, 1000, 'DISEASE_RESPIRATORY', '呼吸系统疾病', 2, '/DISEASE/RESPIRATORY', 'respiratory', '感冒、肺炎、哮喘、慢阻肺等呼吸系统疾病', 2, 30, 1, NOW(), NOW()),
(1012, 1000, 'DISEASE_CARDIOVASCULAR', '心血管疾病', 2, '/DISEASE/CARDIOVASCULAR', 'cardiovascular', '冠心病、心律失常、心力衰竭等心血管疾病', 3, 40, 1, NOW(), NOW()),
(1013, 1000, 'DISEASE_DIGESTIVE', '消化系统疾病', 2, '/DISEASE/DIGESTIVE', 'digestive', '胃炎、胃溃疡、肝炎、肝硬化等消化系统疾病', 4, 25, 1, NOW(), NOW()),
(1014, 1000, 'DISEASE_ENDOCRINE', '内分泌疾病', 2, '/DISEASE/ENDOCRINE', 'endocrine', '糖尿病、甲状腺疾病、骨质疏松等内分泌疾病', 5, 30, 1, NOW(), NOW()),
(1015, 1000, 'DISEASE_NERVOUS', '神经系统疾病', 2, '/DISEASE/NERVOUS', 'nervous', '头痛、失眠、脑卒中、帕金森等神经系统疾病', 6, 25, 1, NOW(), NOW()),
(1016, 1000, 'DISEASE_URINARY', '泌尿系统疾病', 2, '/DISEASE/URINARY', 'urinary', '肾炎、肾结石、尿路感染等泌尿系统疾病', 7, 15, 1, NOW(), NOW()),
(1017, 1000, 'DISEASE_IMMUNE', '免疫与风湿', 2, '/DISEASE/IMMUNE', 'immune', '类风湿关节炎、红斑狼疮等免疫风湿疾病', 8, 10, 1, NOW(), NOW()),
(1018, 1000, 'DISEASE_INFECTIOUS', '感染性疾病', 2, '/DISEASE/INFECTIOUS', 'infectious', '流感、结核、肝炎等感染性疾病', 9, 20, 1, NOW(), NOW()),
(1019, 1000, 'DISEASE_TUMOR', '肿瘤疾病', 2, '/DISEASE/TUMOR', 'tumor', '良恶性肿瘤的预防、诊断、治疗知识', 10, 15, 1, NOW(), NOW()),
(1020, 1000, 'DISEASE_DERMOLOGY', '皮肤疾病', 2, '/DISEASE/DERMOLOGY', 'dermology', '湿疹、皮炎、痤疮等常见皮肤疾病', 11, 15, 1, NOW(), NOW()),
(1021, 1000, 'DISEASE_EYE', '眼科疾病', 2, '/DISEASE/EYE', 'eye', '近视、白内障、青光眼等眼科疾病', 12, 12, 1, NOW(), NOW()),
(1022, 1000, 'DISEASE_ENT', '耳鼻喉疾病', 2, '/DISEASE/ENT', 'ent', '中耳炎、鼻炎、咽炎等耳鼻喉科疾病', 13, 12, 1, NOW(), NOW()),
(1023, 1000, 'DISEASE_ORTHOPEDIC', '骨科疾病', 2, '/DISEASE/ORTHOPEDIC', 'orthopedic', '骨折、关节炎、颈椎病等骨科疾病', 14, 18, 1, NOW(), NOW()),
(1024, 1000, 'DISEASE_GYNECOLOGY', '妇产科疾病', 2, '/DISEASE/GYNECOLOGY', 'gynecology', '月经不调、子宫肌瘤、更年期等妇科疾病', 15, 13, 1, NOW(), NOW());

-- 二级分类 - 用药知识 (8个)
INSERT INTO knowledge_categories (id, parent_id, category_code, category_name, category_level, category_path, icon, description, sort_order, knowledge_count, is_active, created_at, updated_at) VALUES
(1025, 1001, 'MED_CARDIO', '心血管药物', 2, '/MEDICATION/CARDIO', 'cardio_med', '降压药、降脂药、抗心律失常药等', 1, 35, 1, NOW(), NOW()),
(1026, 1001, 'MED_ENDOCRINE', '内分泌药物', 2, '/MEDICATION/ENDOCRINE', 'endo_med', '降糖药、甲状腺药物、激素类药物等', 2, 30, 1, NOW(), NOW()),
(1027, 1001, 'MED_ANTIBIOTIC', '抗菌药物', 2, '/MEDICATION/ANTIBIOTIC', 'antibiotic', '各类抗生素的用法、注意事项', 3, 25, 1, NOW(), NOW()),
(1028, 1001, 'MED_ANALGESIC', '止痛药物', 2, '/MEDICATION/ANALGESIC', 'analgesic', '解热镇痛药、麻醉性镇痛药等', 4, 20, 1, NOW(), NOW()),
(1029, 1001, 'MED_RESPIRATORY', '呼吸系统药物', 2, '/MEDICATION/RESPIRATORY', 'resp_med', '止咳药、平喘药、祛痰药等', 5, 15, 1, NOW(), NOW()),
(1030, 1001, 'MED_DIGESTIVE', '消化系统药物', 2, '/MEDICATION/DIGESTIVE', 'digest_med', '胃药、止泻药、通便药等', 6, 12, 1, NOW(), NOW()),
(1031, 1001, 'MED_TCM', '中成药', 2, '/MEDICATION/TCM', 'tcm', '常用中成药的适应症、用法', 7, 18, 1, NOW(), NOW()),
(1032, 1001, 'MED_USAGE', '用药指导', 2, '/MEDICATION/USAGE', 'med_usage', '正确用药方法、服药时间、药物相互作用等', 8, 25, 1, NOW(), NOW());

-- 二级分类 - 检验检查 (8个)
INSERT INTO knowledge_categories (id, parent_id, category_code, category_name, category_level, category_path, icon, description, sort_order, knowledge_count, is_active, created_at, updated_at) VALUES
(1033, 1002, 'EXAM_BLOOD', '血液检查', 2, '/EXAMINATION/BLOOD', 'blood_exam', '血常规、凝血功能、血流变等血液检查', 1, 30, 1, NOW(), NOW()),
(1034, 1002, 'EXAM_BIOCHEM', '生化检查', 2, '/EXAMINATION/BIOCHEM', 'biochem', '肝肾功能、血脂、血糖、电解质等生化检查', 2, 30, 1, NOW(), NOW()),
(1035, 1002, 'EXAM_IMMUNE', '免疫检查', 2, '/EXAMINATION/IMMUNE', 'immune_exam', '免疫球蛋白、自身抗体等免疫检查', 3, 10, 1, NOW(), NOW()),
(1036, 1002, 'EXAM_URINE', '尿液检查', 2, '/EXAMINATION/URINE', 'urine_exam', '尿常规、尿蛋白等尿液检查', 4, 10, 1, NOW(), NOW()),
(1037, 1002, 'EXAM_STOOL', '粪便检查', 2, '/EXAMINATION/STOOL', 'stool_exam', '便常规、潜血试验等粪便检查', 5, 8, 1, NOW(), NOW()),
(1038, 1002, 'EXAM_IMAGING', '影像检查', 2, '/EXAMINATION/IMAGING', 'imaging', 'X线、CT、MRI、超声等影像检查', 6, 20, 1, NOW(), NOW()),
(1039, 1002, 'EXAM_FUNCTION', '功能检查', 2, '/EXAMINATION/FUNCTION', 'function_exam', '心电图、肺功能、脑电图等功能检查', 7, 15, 1, NOW(), NOW()),
(1040, 1002, 'EXAM_OTHER', '其他检查', 2, '/EXAMINATION/OTHER', 'other_exam', '内镜检查、病理检查等其他检查', 8, 12, 1, NOW(), NOW());

-- 二级分类 - 健康生活方式 (4个)
INSERT INTO knowledge_categories (id, parent_id, category_code, category_name, category_level, category_path, icon, description, sort_order, knowledge_count, is_active, created_at, updated_at) VALUES
(1041, 1003, 'LIFE_DIET', '饮食健康', 2, '/LIFESTYLE/DIET', 'diet', '均衡饮食、膳食搭配、饮食习惯', 1, 20, 1, NOW(), NOW()),
(1042, 1003, 'LIFE_EXERCISE', '运动健身', 2, '/LIFESTYLE/EXERCISE', 'exercise', '运动方式、运动强度、运动注意事项', 2, 15, 1, NOW(), NOW()),
(1043, 1003, 'LIFE_SLEEP', '睡眠健康', 2, '/LIFESTYLE/SLEEP', 'sleep', '睡眠习惯、睡眠障碍改善', 3, 10, 1, NOW(), NOW()),
(1044, 1003, 'LIFE_HABIT', '生活习惯', 2, '/LIFESTYLE/HABIT', 'habit', '戒烟限酒、作息规律、压力管理等', 4, 15, 1, NOW(), NOW());

-- 二级分类 - 其他 (5个)
INSERT INTO knowledge_categories (id, parent_id, category_code, category_name, category_level, category_path, icon, description, sort_order, knowledge_count, is_active, created_at, updated_at) VALUES
(1045, 1004, 'SYMPTOM_COMMON', '常见症状', 2, '/SYMPTOM/COMMON', 'common_symptom', '发热、咳嗽、头痛等常见症状', 1, 40, 1, NOW(), NOW()),
(1046, 1004, 'SYMPTOM_CHRONIC', '慢性症状', 2, '/SYMPTOM/CHRONIC', 'chronic_symptom', '慢性疾病相关症状', 2, 25, 1, NOW(), NOW()),
(1047, 1005, 'PREVENT_SCREENING', '健康体检', 2, '/PREVENTION/SCREENING', 'screening', '体检项目选择、体检结果解读', 1, 30, 1, NOW(), NOW()),
(1048, 1006, 'EMERG_COMMON', '常见急症', 2, '/EMERGENCY/COMMON', 'common_emerg', '心梗、卒中、外伤等常见急症急救', 1, 25, 1, NOW(), NOW()),
(1049, 1007, 'REHAB_METHOD', '康复方法', 2, '/REHABILITATION/METHOD', 'rehab_method', '运动康复、作业治疗、康复护理', 1, 18, 1, NOW(), NOW());

-- 创建索引
CREATE INDEX idx_category_parent ON knowledge_categories(parent_id);
CREATE INDEX idx_category_level ON knowledge_categories(category_level);
CREATE INDEX idx_category_path ON knowledge_categories(category_path);
CREATE INDEX idx_category_active ON knowledge_categories(is_active);

-- 添加注释
ALTER TABLE knowledge_categories COMMENT = '知识库分类表';
