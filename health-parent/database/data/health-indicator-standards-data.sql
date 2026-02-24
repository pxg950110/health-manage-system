-- 健康指标标准库测试数据
-- Health Indicator Standards Data
-- 共26项健康指标标准值

-- ============================================================================
-- 1. 生命体征标准 (6项)
-- ============================================================================

INSERT INTO health_indicator_standards (indicator_name, indicator_code, category, unit, description, normal_ranges, warning_thresholds, danger_thresholds, frequency_recommendation) VALUES
('收缩压', 'SBP', 'vital_signs', 'mmHg', '心脏收缩时动脉血压', '[{"group":"18-60岁","min":"90","max":"140"},{"group":"≥61岁","min":"90","max":"150"}]'::jsonb, '[{"group":"成人","value":"140"}]'::jsonb, '[{"group":"成人","value":"180"}]'::jsonb, '每周至少测量1次，高血压患者每日测量'),
('舒张压', 'DBP', 'vital_signs', 'mmHg', '心脏舒张时动脉血压', '[{"group":"18-60岁","min":"60","max":"90"},{"group":"≥61岁","min":"60","max":"90"}]'::jsonb, '[{"group":"成人","value":"90"}]'::jsonb, '[{"group":"成人","value":"110"}]'::jsonb, '与收缩压同时测量'),
('心率', 'HR', 'vital_signs', 'bpm', '每分钟心跳次数', '[{"group":"静息","min":"60","max":"100"},{"group":"运动","min":"100","max":"160"}]'::jsonb, '[{"group":"静息","min":"50","max":"100"}]'::jsonb, '[{"group":"静息","min":"40","max":"50"},{"group":"静息","max":"180"}]'::jsonb, '每日测量，健康人定期监测'),
('体温', 'TEMP', 'vital_signs', '℃', '身体核心温度', '[{"group":"腋下","min":"36.0","max":"37.3"},{"group":"口腔","min":"36.3","max":"37.2"},{"group":"直肠","min":"36.5","max":"37.7"}]'::jsonb, '[{"group":"腋下","max":"37.5"},{"group":"口腔","max":"37.5"},{"group":"直肠","max":"38.0"}]'::jsonb, '[{"group":"腋下","min":"39.0"},{"group":"口腔","min":"39.0"},{"group":"直肠","min":"39.5"}]'::jsonb, '发热时每日监测3-4次'),
('呼吸频率', 'RR', 'vital_signs', 'bpm', '每分钟呼吸次数', '[{"group":"成人","min":"12","max":"20"},{"group":"儿童","min":"20","max":"30"}]'::jsonb, '[{"group":"成人","min":"10","max":"22"},{"group":"成人","max":"25"}]'::jsonb, '[{"group":"成人","min":"8","max":"10"},{"group":"成人","max":"35"}]'::jsonb, '每日监测，呼吸困难时随时监测'),
('血氧饱和度', 'SpO2', 'vital_signs', '%', '动脉血氧饱和度', '[{"group":"成人","min":"95","max":"100"}]'::jsonb, '[{"group":"成人","min":"90","max":"95"}]'::jsonb, '[{"group":"成人","min":"85","max":"90"}]'::jsonb, '呼吸疾病时持续监测');

-- ============================================================================
-- 2. 血液检验标准 (20项)
-- ============================================================================

-- 血常规指标 (8项)
INSERT INTO health_indicator_standards (indicator_name, indicator_code, category, unit, description, normal_ranges, warning_thresholds, danger_thresholds, influencing_factors, measurement_method) VALUES
('白细胞计数', 'WBC', 'blood_test', '10^9/L', '血液白细胞总数', '[{"group":"成人","min":"4.0","max":"10.0"}]'::jsonb, '[{"group":"成人","min":"3.5","max":"4.0"},{"group":"成人","max":"11.0"}]'::jsonb, null, '感染、应激、药物', '全自动血细胞分析仪'),
('红细胞计数', 'RBC', 'blood_test', '10^12/L', '血液红细胞总数', '[{"group":"男性","min":"4.3","max":"5.9"},{"group":"女性","min":"3.9","max":"5.2"}]'::jsonb, '[{"group":"男性","min":"4.0"},{"group":"男性","max":"6.5"},{"group":"女性","min":"3.5"},{"group":"女性","max":"5.5"}]'::jsonb, null, '贫血、失水、高原居住', '全自动血细胞分析仪'),
('血红蛋白', 'HGB', 'blood_test', 'g/L', '血液血红蛋白含量', '[{"group":"男性","min":"130","max":"175"},{"group":"女性","min":"115","max":"150"}]'::jsonb, '[{"group":"男性","min":"110"},{"group":"男性","max":"130"},{"group":"女性","min":"105"},{"group":"女性","max":"115"}]'::jsonb, null, '贫血、营养不良、慢性病', '全自动血细胞分析仪'),
('血细胞比容', 'HCT', 'blood_test', '%', '红细胞体积百分比', '[{"group":"男性","min":"40","max":"50"},{"group":"女性","min":"37","max":"48"}]'::jsonb, null, null, '贫血、失水', '全自动血细胞分析仪'),
('血小板计数', 'PLT', 'blood_test', '10^9/L', '血液血小板总数', '[{"group":"成人","min":"100","max":"300"}]'::jsonb, '[{"group":"成人","min":"75","max":"100"},{"group":"成人","max":"450"}]'::jsonb, null, '感染、药物、骨髓疾病', '全自动血细胞分析仪'),
('中性粒细胞百分比', 'NEUT%', 'blood_test', '%', '中性粒细胞比例', '[{"group":"成人","min":"50","max":"70"}]'::jsonb, null, null, '细菌感染、应激', '全自动血细胞分析仪'),
('淋巴细胞百分比', 'LYMPH%', 'blood_test', '%', '淋巴细胞比例', '[{"group":"成人","min":"20","max":"40"}]'::jsonb, null, null, '病毒感染、免疫疾病', '全自动血细胞分析仪'),
('单核细胞百分比', 'MONO%', 'blood_test', '%', '单核细胞比例', '[{"group":"成人","min":"3","max":"8"}]'::jsonb, null, null, '感染、血液病', '全自动血细胞分析仪');

-- 生化指标 (12项)
INSERT INTO health_indicator_standards (indicator_name, indicator_code, category, unit, description, normal_ranges, warning_thresholds, danger_thresholds, influencing_factors, frequency_recommendation) VALUES
('空腹血糖', 'FBG', 'blood_test', 'mmol/L', '空腹8小时以上血糖值', '[{"group":"成人","min":"3.9","max":"6.1"}]'::jsonb, '[{"group":"成人","min":"6.1","max":"6.9"},{"group":"成人","max":"7.0"}]'::jsonb, '[{"group":"成人","min":"7.0","max":"7.8"}]'::jsonb, '饮食、应激、运动、药物', '空腹血糖异常时每年检测2-4次'),
('餐后2小时血糖', '2hPG', 'blood_test', 'mmol/L', '餐后2小时血糖值', '[{"group":"成人","max":"7.8"}]'::jsonb, '[{"group":"成人","min":"7.8","max":"11.0"}]'::jsonb, '[{"group":"成人","min":"11.0"}]'::jsonb, '饮食、胰岛素分泌', '糖尿病患者每3-6月检测'),
('糖化血红蛋白', 'HbA1c', 'blood_test', '%', '近3个月平均血糖水平', '[{"group":"成人","min":"4.0","max":"6.0"}]'::jsonb, '[{"group":"成人","min":"6.0","max":"6.4"}]'::jsonb, '[{"group":"成人","min":"6.5"}]'::jsonb, '血糖控制、贫血、血红蛋白病', '糖尿病患者每3-6月检测'),
('总胆固醇', 'TC', 'blood_test', 'mmol/L', '血液胆固醇总量', '[{"group":"成人","max":"5.2"}]'::jsonb, '[{"group":"成人","min":"5.2","max":"6.2"}]'::jsonb, '[{"group":"成人","min":"6.2"}]'::jsonb, '饮食、遗传、肝肾功能', '每年检测1次'),
('甘油三酯', 'TG', 'blood_test', 'mmol/L', '血液甘油三酯含量', '[{"group":"男性","min":"0.45","max":"1.70"},{"group":"女性","min":"0.40","max":"1.53"}]'::jsonb, '[{"group":"男性","min":"1.71","max":"2.26"},{"group":"女性","min":"1.54","max":"2.03"}]'::jsonb, '[{"group":"男性","min":"2.27"},{"group":"女性","min":"2.04"}]'::jsonb, '饮食、肥胖、饮酒、糖尿病', '每年检测1次'),
('高密度脂蛋白胆固醇', 'HDL-C', 'blood_test', 'mmol/L', '好胆固醇含量', '[{"group":"男性","min":"1.04"},{"group":"女性","min":"1.30"}]'::jsonb, null, null, '遗传、饮食、运动、药物', '每年检测1次'),
('低密度脂蛋白胆固醇', 'LDL-C', 'blood_test', 'mmol/L', '坏胆固醇含量', '[{"group":"成人","max":"3.4"}]'::jsonb, '[{"group":"成人","min":"3.4","max":"4.1"}]'::jsonb, '[{"group":"成人","min":"4.1"}]'::jsonb, '饮食、遗传、肝肾功能', '每年检测1次'),
('丙氨酸氨基转移酶', 'ALT', 'blood_test', 'U/L', '肝功能指标', '[{"group":"男性","min":"9","max":"50"},{"group":"女性","min":"7","max":"35"}]'::jsonb, '[{"group":"男性","min":"50","max":"70"},{"group":"女性","min":"35","max":"60"}]'::jsonb, '[{"group":"男性","min":"70"},{"group":"女性","min":"60"}]'::jsonb, '肝损伤、药物、酒精、病毒感染', '肝病患者每3月检测'),
('天门冬氨酸氨基转移酶', 'AST', 'blood_test', 'U/L', '肝功能指标', '[{"group":"成人","min":"15","max":"40"}]'::jsonb, '[{"group":"成人","min":"40","max":"60"}]'::jsonb, '[{"group":"成人","min":"60"}]'::jsonb, '肝损伤、心肌损伤、药物', '肝病患者每3月检测'),
('谷氨酰转肽酶', 'GGT', 'blood_test', 'U/L', '肝胆指标', '[{"group":"男性","min":"10","max":"60"},{"group":"女性","min":"7","max":"45"}]'::jsonb, '[{"group":"男性","min":"60","max":"80"},{"group":"女性","min":"45","max":"70"}]'::jsonb, null, '肝胆疾病、饮酒、药物', '肝胆疾病患者定期检测'),
('总胆红素', 'TBIL', 'blood_test', 'μmol/L', '胆红素总量', '[{"group":"成人","min":"3.4","max":"20.5"}]'::jsonb, '[{"group":"成人","min":"20.5","max":"34.2"}]'::jsonb, '[{"group":"成人","min":"34.2"}]'::jsonb, '肝胆疾病、溶血', '肝胆疾病患者定期检测'),
('血肌酐', 'Cr', 'blood_test', 'μmol/L', '肾功能指标', '[{"group":"男性","min":"53","max":"106"},{"group":"女性","min":"44","max":"97"}]'::jsonb, '[{"group":"男性","min":"106"},{"group":"女性","min":"97"}]'::jsonb, null, '肾功能、年龄、肌肉量、蛋白摄入', '肾病患者每月检测'),
('血尿素氮', 'BUN', 'blood_test', 'mmol/L', '蛋白质代谢产物', '[{"group":"成人","min":"2.9","max":"8.2"}]'::jsonb, '[{"group":"成人","min":"8.2","max":"12.5"}]'::jsonb, '[{"group":"成人","min":"12.5"}]'::jsonb, '肾功能、蛋白摄入、脱水、出血', '肾病患者定期检测'),
('血尿酸', 'UA', 'blood_test', 'μmol/L', '嘌呤代谢产物', '[{"group":"男性","min":"202","max":"416"},{"group":"女性","min":"143","max":"339"}]'::jsonb, '[{"group":"男性","min":"416"},{"group":"女性","min":"339"}]'::jsonb, null, '饮食、肾功能、遗传、药物、饮酒', '痛风患者每月检测');

SELECT 'Health indicator standards data inserted successfully!' as status;
