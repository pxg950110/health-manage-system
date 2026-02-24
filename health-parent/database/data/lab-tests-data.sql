-- 检查项目库测试数据
-- Lab Tests Data
-- 共80+项检查，按检查类型分类

-- ============================================================================
-- 1. 血液检查 (30项)
-- ============================================================================

-- 血常规 (12项)
INSERT INTO lab_tests (name, name_en, code, category, subcategory, description, sample_type, unit, normal_ranges) VALUES
('白细胞计数', 'White Blood Cell', 'WBC', 'blood', 'hematology', '血液中白细胞总数', 'blood', '10^9/L',
 '[{"group":"成人","range":"4-10","note":"10^9/L"},{"group":"儿童","range":"5-12","note":"10^9/L"}]'::jsonb),
('红细胞计数', 'Red Blood Cell', 'RBC', 'blood', 'hematology', '血液中红细胞总数', 'blood', '10^12/L',
 '[{"group":"男性","range":"4.3-5.9","note":"10^12/L"},{"group":"女性","range":"3.9-5.2","note":"10^12/L"}]'::jsonb),
('血红蛋白', 'Hemoglobin', 'HGB', 'blood', 'hematology', '血液中血红蛋白含量', 'blood', 'g/L',
 '[{"group":"男性","range":"130-175","note":"g/L"},{"group":"女性","range":"115-150","note":"g/L"}]'::jsonb),
('血细胞比容', 'Hematocrit', 'HCT', 'blood', 'hematology', '红细胞占血液体积百分比', 'blood', '%',
 '[{"group":"男性","range":"40-50","note":"%"},{"group":"女性","range":"37-48","note":"%"}]'::jsonb),
('平均红细胞体积', 'Mean Corpuscular Volume', 'MCV', 'blood', 'hematology', '单个红细胞平均体积', 'blood', 'fL',
 '[{"group":"成人","range":"80-100","note":"fL"}]'::jsonb),
('平均血红蛋白含量', 'Mean Corpuscular Hemoglobin', 'MCH', 'blood', 'hematology', '单个红细胞平均血红蛋白量', 'blood', 'pg',
 '[{"group":"成人","range":"27-34","note":"pg"}]'::jsonb),
('平均血红蛋白浓度', 'MCHC', 'blood', 'hematology', '单个红细胞平均血红蛋白浓度', 'blood', 'g/L',
 '[{"group":"成人","range":"316-354","note":"g/L"}]'::jsonb),
('血小板计数', 'Platelet', 'PLT', 'blood', 'hematology', '血液中血小板总数', 'blood', '10^9/L',
 '[{"group":"成人","range":"100-300","note":"10^9/L"}]'::jsonb),
('平均血小板体积', 'Mean Platelet Volume', 'MPV', 'blood', 'hematology', '单个血小板平均体积', 'blood', 'fL',
 '[{"group":"成人","range":"7-11","note":"fL"}]'::jsonb),
('中性粒细胞百分比', 'Neutrophil%', 'NEUT%', 'blood', 'hematology', '中性粒细胞占白细胞百分比', 'blood', '%',
 '[{"group":"成人","range":"50-70","note":"%"}]'::jsonb),
('淋巴细胞百分比', 'Lymphocyte%', 'LYMPH%', 'blood', 'hematology', '淋巴细胞占白细胞百分比', 'blood', '%',
 '[{"group":"成人","range":"20-40","note":"%"}]'::jsonb),
('单核细胞百分比', 'Monocyte%', 'MONO%', 'blood', 'hematology', '单核细胞占白细胞百分比', 'blood', '%',
 '[{"group":"成人","range":"3-8","note":"%"}]'::jsonb);

-- 生化检查 (15项)
INSERT INTO lab_tests (name, name_en, code, category, subcategory, description, sample_type, unit, normal_ranges) VALUES
('空腹血糖', 'Fasting Blood Glucose', 'FBG', 'blood', 'biochemistry', '空腹8小时以上血糖值', 'blood', 'mmol/L',
 '[{"group":"成人","range":"3.9-6.1","note":"mmol/L"}]'::jsonb),
('餐后2小时血糖', '2h Postprandial Glucose', '2hPG', 'blood', 'biochemistry', '餐后2小时血糖值', 'blood', 'mmol/L',
 '[{"group":"成人","range":"<7.8","note":"mmol/L"}]'::jsonb),
('糖化血红蛋白', 'HbA1c', 'HBA1C', 'blood', 'biochemistry', '近3个月平均血糖水平', 'blood', '%',
 '[{"group":"成人","range":"4-6","note":"%"}]'::jsonb),
('总胆固醇', 'Total Cholesterol', 'TC', 'blood', 'biochemistry', '血液中胆固醇总量', 'blood', 'mmol/L',
 '[{"group":"成人","range":"<5.2","note":"mmol/L"}]'::jsonb),
('甘油三酯', 'Triglyceride', 'TG', 'blood', 'biochemistry', '血液中甘油三酯含量', 'blood', 'mmol/L',
 '[{"group":"男性","range":"0.45-1.70","note":"mmol/L"},{"group":"女性","range":"0.40-1.53","note":"mmol/L"}]'::jsonb),
('高密度脂蛋白胆固醇', 'HDL-C', 'HDL', 'blood', 'biochemistry', '好胆固醇含量', 'blood', 'mmol/L',
 '[{"group":"男性","range":"≥1.04","note":"mmol/L"},{"group":"女性","range":"≥1.30","note":"mmol/L"}]'::jsonb),
('低密度脂蛋白胆固醇', 'LDL-C', 'LDL', 'blood', 'biochemistry', '坏胆固醇含量', 'blood', 'mmol/L',
 '[{"group":"成人","range":"<3.4","note":"mmol/L"}]'::jsonb),
('丙氨酸氨基转移酶', 'ALT', 'ALT', 'blood', 'biochemistry', '肝功能指标', 'blood', 'U/L',
 '[{"group":"男性","range":"9-50","note":"U/L"},{"group":"女性","range":"7-35","note":"U/L"}]'::jsonb),
('天门冬氨酸氨基转移酶', 'AST', 'AST', 'blood', 'biochemistry', '肝功能指标', 'blood', 'U/L',
 '[{"group":"成人","range":"15-40","note":"U/L"}]'::jsonb),
('谷氨酰转肽酶', 'GGT', 'GGT', 'blood', 'biochemistry', '肝胆指标', 'blood', 'U/L',
 '[{"group":"男性","range":"10-60","note":"U/L"},{"group":"女性","range":"7-45","note":"U/L"}]'::jsonb),
('总胆红素', 'Total Bilirubin', 'TBIL', 'blood', 'biochemistry', '胆红素总量', 'blood', 'μmol/L',
 '[{"group":"成人","range":"3.4-20.5","note":"μmol/L"}]'::jsonb),
('直接胆红素', 'Direct Bilirubin', 'DBIL', 'blood', 'biochemistry', '结合胆红素', 'blood', 'μmol/L',
 '[{"group":"成人","range":"0-6.8","note":"μmol/L"}]'::jsonb),
('白蛋白', 'Albumin', 'ALB', 'blood', 'biochemistry', '肝脏合成蛋白', 'blood', 'g/L',
 '[{"group":"成人","range":"35-55","note":"g/L"}]'::jsonb),
('球蛋白', 'Globulin', 'GLB', 'blood', 'biochemistry', '免疫蛋白', 'blood', 'g/L',
 '[{"group":"成人","range":"20-40","note":"g/L"}]'::jsonb),
('血肌酐', 'Serum Creatinine', 'Cr', 'blood', 'biochemistry', '肾功能指标', 'blood', 'μmol/L',
 '[{"group":"男性","range":"53-106","note":"μmol/L"},{"group":"女性","range":"44-97","note":"μmol/L"}]'::jsonb),
('血尿素氮', 'Blood Urea Nitrogen', 'BUN', 'blood', 'biochemistry', '蛋白质代谢产物', 'blood', 'mmol/L',
 '[{"group":"成人","range":"2.9-8.2","note":"mmol/L"}]'::jsonb),
('血尿酸', 'Uric Acid', 'UA', 'blood', 'biochemistry', '嘌呤代谢产物', 'blood', 'μmol/L',
 '[{"group":"男性","range":"202-416","note":"μmol/L"},{"group":"女性","range":"143-339","note":"μmol/L"}]'::jsonb);

-- 凝血功能 (5项)
INSERT INTO lab_tests (name, name_en, code, category, subcategory, description, sample_type, unit, normal_ranges) VALUES
('凝血酶原时间', 'Prothrombin Time', 'PT', 'blood', 'coagulation', '外源性凝血途径指标', 'blood', 's',
 '[{"group":"成人","range":"11-15","note":"s"}]'::jsonb),
('APTT', 'Activated Partial Thromboplastin Time', 'APTT', 'blood', 'coagulation', '内源性凝血途径指标', 'blood', 's',
 '[{"group":"成人","range":"31-43","note":"s"}]'::jsonb),
('纤维蛋白原', 'Fibrinogen', 'FIB', 'blood', 'coagulation', '凝血蛋白含量', 'blood', 'g/L',
 '[{"group":"成人","range":"2-4","note":"g/L"}]'::jsonb),
('凝血酶时间', 'Thrombin Time', 'TT', 'blood', 'coagulation', '共同凝血途径指标', 'blood', 's',
 '[{"group":"成人","range":"14-21","note":"s"}]'::jsonb),
('D-二聚体', 'D-Dimer', 'D-Dimer', 'blood', 'coagulation', '纤溶活性指标', 'blood', 'μg/L',
 '[{"group":"成人","range":"<0.5","note":"μg/L"}]'::jsonb);

-- ============================================================================
-- 2. 尿液检查 (10项)
-- ============================================================================
INSERT INTO lab_tests (name, name_en, code, category, subcategory, description, sample_type, unit, normal_ranges) VALUES
('尿比重', 'Urine Specific Gravity', 'USG', 'urine', 'routine', '尿液密度', 'urine', null,
 '[{"group":"成人","range":"1.010-1.030","note":"随机尿"}]'::jsonb),
('尿pH值', 'Urine pH', 'UPH', 'urine', 'routine', '尿液酸碱度', 'urine', null,
 '[{"group":"成人","range":"5.0-7.0","note":"随机尿"}]'::jsonb),
('尿蛋白', 'Urine Protein', 'UPRO', 'urine', 'routine', '尿液蛋白质含量', 'urine', null,
 '[{"group":"成人","range":"阴性或<0.15g/24h","note":"定性或定量"}]'::jsonb),
('尿葡萄糖', 'Urine Glucose', 'UGLU', 'urine', 'routine', '尿液葡萄糖含量', 'urine', null,
 '[{"group":"成人","range":"阴性","note":"定性"}]'::jsonb),
('尿酮体', 'Urine Ketone', 'UKET', 'urine', 'routine', '尿液酮体含量', 'urine', null,
 '[{"group":"成人","range":"阴性","note":"定性"}]'::jsonb),
('尿潜血', 'Urine Occult Blood', 'UBLO', 'urine', 'routine', '尿液红细胞', 'urine', null,
 '[{"group":"成人","range":"阴性","note":"定性"}]'::jsonb),
('尿白细胞', 'Urine Leukocyte', 'ULEU', 'urine', 'routine', '尿液白细胞', 'urine', null,
 '[{"group":"成人","range":"阴性","note":"定性"}]'::jsonb),
('尿亚硝酸盐', 'Urine Nitrite', 'UNIT', 'urine', 'routine', '尿液亚硝酸盐', 'urine', null,
 '[{"group":"成人","range":"阴性","note":"定性"}]'::jsonb),
('24小时尿蛋白定量', '24h Urine Protein', '24hUP', 'urine', 'quantitative', '24小时尿蛋白总量', 'urine', 'g/24h',
 '[{"group":"成人","range":"<0.15","note":"g/24h"}]'::jsonb),
('尿微量白蛋白', 'Urine Microalbumin', 'UMA', 'urine', 'quantitative', '尿微量白蛋白排泄', 'urine', 'mg/L',
 '[{"group":"成人","range":"<20","note":"mg/L"}]'::jsonb);

-- ============================================================================
-- 3. 影像学检查 (15项)
-- ============================================================================
INSERT INTO lab_tests (name, name_en, code, category, subcategory, description, preparation_instructions) VALUES
('胸部X光', 'Chest X-ray', 'CXR', 'imaging', 'X-ray', '胸部常规影像检查', '无需特殊准备'),
('胸部CT', 'Chest CT', 'CCT', 'imaging', 'CT', '胸部横断面影像', '去除金属物品'),
('腹部超声', 'Abdominal Ultrasound', 'ABDUS', 'imaging', 'ultrasound', '腹部脏器超声检查', '空腹8小时以上'),
('心脏彩超', 'Echocardiography', 'ECHO', 'imaging', 'ultrasound', '心脏结构和功能检查', '无需特殊准备'),
('颈部血管彩超', 'Carotid Ultrasound', 'CARUS', 'imaging', 'ultrasound', '颈部血管检查', '无需特殊准备'),
('腹部CT', 'Abdominal CT', 'ABDCT', 'imaging', 'CT', '腹部横断面影像', '空腹4-6小时，口服对比剂'),
('头颅CT', 'Head CT', 'HCT', 'imaging', 'CT', '颅内结构检查', '无需特殊准备'),
('头颅MRI', 'Head MRI', 'HMRI', 'imaging', 'MRI', '颅内结构详细检查', '去除金属物品，幽闭恐惧者慎用'),
('脊柱MRI', 'Spine MRI', 'SMRI', 'imaging', 'MRI', '脊柱结构详细检查', '去除金属物品，幽闭恐惧者慎用'),
('骨密度检查', 'Bone Mineral Density', 'BMD', 'imaging', 'X-ray', '骨矿物质密度测定', '近期未行钡餐检查，去除金属物品'),
('冠状动脉造影', 'Coronary Angiography', 'CAG', 'imaging', 'angiography', '冠状动脉显影', '碘过敏试验，空腹4-6小时，肾功能评估'),
('头颅CTA', 'Head CTA', 'HCTA', 'imaging', 'angiography', '头颈部血管显影', '碘过敏试验，去除金属物品'),
('肺功能检查', 'Pulmonary Function Test', 'PFT', 'imaging', 'function', '肺通气功能测定', '检查前2小时禁烟，避免剧烈运动'),
('心电图', 'Electrocardiogram', 'ECG', 'imaging', 'function', '心脏电活动检查', '休息10分钟，避免饱餐、咖啡、吸烟'),
('动态心电图', 'Holter ECG', 'HOLTER', 'imaging', 'function', '24-48小时心电监测', '避免洗澡、剧烈活动，记录活动日志'),
('动态血压监测', 'Ambulatory BP', 'ABPM', 'imaging', 'function', '24小时血压监测', '保持日常活动，记录日志');

-- ============================================================================
-- 4. 功能检查 (15项)
-- ============================================================================
INSERT INTO lab_tests (name, name_en, code, category, subcategory, description, preparation_instructions) VALUES
('神经传导速度', 'Nerve Conduction Velocity', 'NCV', 'function', 'neurological', '周围神经传导功能', '检查前避免咖啡因，清洁皮肤'),
('肌电图', 'Electromyography', 'EMG', 'function', 'neurological', '肌肉电活动', '检查前避免剧烈运动，清洁皮肤'),
('脑电图', 'Electroencephalogram', 'EEG', 'function', 'neurological', '脑电活动', '检查前洗头，避免咖啡因，可能需要睡眠剥夺'),
('脑干听觉诱发电位', 'BAEP', 'function', 'neurological', '脑干听觉通路', '检查前避免咖啡因，放松状态'),
('视觉诱发电位', 'VEP', 'function', 'neurological', '视觉通路', '检查前避免咖啡因，放松状态'),
('体感诱发电位', 'SEP', 'function', 'neurological', '体感通路', '检查前避免咖啡因，放松状态'),
('眼底检查', 'Fundoscopy', 'FUNDUS', 'function', 'specialist', '视网膜血管检查', '散瞳后检查，避免驾驶'),
('视野检查', 'Visual Field', 'VF', 'function', 'specialist', '视野范围测定', '检查前避免疲劳，遮盖单眼'),
('眼压检查', 'Intraocular Pressure', 'IOP', 'function', 'specialist', '眼内压测定', '无需特殊准备'),
('听力测定', 'Audiometry', 'AUDIO', 'function', 'specialist', '听力功能测定', '检查前避免噪音暴露'),
('肺功能测试全套', 'Full PFT', 'FULLPFT', 'function', 'respiratory', '肺通气、换气功能', '检查前2小时禁烟，避免剧烈运动'),
('支气管舒张试验', 'Bronchodilator Test', 'BDT', 'function', 'respiratory', '支气管可逆性', '检查前停用支气管扩张剂'),
('运动负荷试验', 'Exercise Stress Test', 'EST', 'function', 'cardiovascular', '运动时心脏功能', '空腹，穿运动服，监测血压心电'),
('心脏负荷核素扫描', 'Myocardial Perfusion Scan', 'MPS', 'function', 'cardiovascular', '心肌灌注显像', '空腹，停用某些药物'),
('颈动脉超声', 'Carotid Doppler', 'CARUS', 'function', 'cardiovascular', '颈动脉血流', '无需特殊准备');

-- ============================================================================
-- 5. 专科检查 (10项)
-- ============================================================================
INSERT INTO lab_tests (name, name_en, code, category, subcategory, description, preparation_instructions) VALUES
('胃镜检查', 'Gastroscopy', 'GASTRO', 'specialist', 'digestive', '食管、胃、十二指肠内镜', '空腹8-12小时，局部麻醉'),
('结肠镜检查', 'Colonoscopy', 'COLON', 'specialist', 'digestive', '结肠内镜检查', '清肠饮食，口服泻药清肠'),
('肠镜检查', 'Enteroscopy', 'ENTERO', 'specialist', 'digestive', '小肠内镜检查', '空腹8小时以上'),
('支气管镜检查', 'Bronchoscopy', 'BRONCHO', 'specialist', 'respiratory', '支气管内镜检查', '空腹4-6小时，局部麻醉'),
('膀胱镜检查', 'Cystoscopy', 'CYSTO', 'specialist', 'urinary', '膀胱内镜检查', '憋尿，局部麻醉'),
('肾穿刺活检', 'Renal Biopsy', 'RENALBX', 'specialist', 'urinary', '肾组织病理检查', '评估凝血功能，停用抗凝药'),
('肝穿刺活检', 'Liver Biopsy', 'LIVERBX', 'specialist', 'digestive', '肝组织病理检查', '评估凝血功能，停用抗凝药，禁食'),
('骨髓穿刺检查', 'Bone Marrow Aspiration', 'BMASP', 'specialist', 'hematology', '骨髓细胞学检查', '评估凝血功能，局部麻醉'),
('腰椎穿刺', 'Lumbar Puncture', 'LP', 'specialist', 'nervous', '脑脊液检查', '评估凝血功能，停用抗凝药'),
('关节腔穿刺', 'Arthrocentesis', 'ARTHRO', 'specialist', 'musculoskeletal', '关节液分析', '评估凝血功能，局部麻醉');

SELECT 'Lab tests data inserted successfully!' as status;
