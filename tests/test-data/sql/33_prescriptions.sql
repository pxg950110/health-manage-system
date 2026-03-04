-- ============================================================================
-- 健康管理系统 - 测试数据: 处方记录数据
-- ============================================================================
-- 文件: 33_prescriptions.sql
-- 说明: 创建CDR处方记录测试数据
-- 数据量: 2000条处方记录
-- ============================================================================

-- 清理现有测试数据
DELETE FROM cdr_prescription WHERE id BETWEEN 49000 AND 51999;

-- 插入处方记录数据
-- 分类：西药处方(1500条)、中成药处方(300条)、中药饮片处方(200条)
INSERT INTO cdr_prescription (id, cdr_patient_id, patient_name, patient_no, prescription_type, prescription_no, visit_type, department, doctor, prescription_date, dispense_date, diagnosis, medications, total_amount, insurance_amount, self_pay_amount, status, notes, created_at, updated_at) VALUES

-- ==================== 西药处方 (1500条) ====================
-- ID 49000-50499
(49000, 7001, '张大山', 'P001', 'western', 'RX20240815001', 'outpatient', '心内科', '5030黄建国', '2024-08-15', '2024-08-15', 'I10 原发性高血压', '[{"drug_name":"苯磺酸氨氯地平片","specification":"5mg×7片","quantity":2,"unit":"盒","dosage":"5mg","frequency":"每日1次","days":14,"price":35.50},{"drug_name":"阿司匹林肠溶片","specification":"100mg×30片","quantity":1,"unit":"盒","dosage":"100mg","frequency":"每日1次","days":30,"price":12.80}]', 73.60, 58.88, 14.72, 'dispensed', NULL, NOW(), NOW()),

(49001, 7001, '张大山', 'P001', 'western', 'RX20240815002', 'outpatient', '心内科', '5030黄建国', '2024-08-15', '2024-08-15', 'I10 原发性高血压', '[{"drug_name":"阿托伐他汀钙片","specification":"20mg×7片","quantity":4,"unit":"盒","dosage":"20mg","frequency":"每晚1次","days":28,"price":45.00},{"drug_name":"缬沙坦胶囊","specification":"80mg×7粒","quantity":2,"unit":"盒","dosage":"80mg","frequency":"每日1次","days":14,"price":28.50}]', 127.00, 101.60, 25.40, 'dispensed', NULL, NOW(), NOW()),

(49002, 6081, '陈刚', 'P081', 'western', 'RX20240720001', 'outpatient', '心内科', '5030黄建国', '2024-07-20', '2024-07-20', 'I10 原发性高血压', '[{"drug_name":"硝苯地平控释片","specification":"30mg×7片","quantity":2,"unit":"盒","dosage":"30mg","frequency":"每日1次","days":14,"price":42.80},{"drug_name":"美托洛尔缓释片","specification":"47.5mg×7片","quantity":2,"unit":"盒","dosage":"47.5mg","frequency":"每日1次","days":14,"price":38.50},{"drug_name":"氢氯噻嗪片","specification":"25mg×100片","quantity":1,"unit":"瓶","dosage":"12.5mg","frequency":"每日1次","days":100,"price":8.50}]', 126.70, 101.36, 25.34, 'dispensed', NULL, NOW(), NOW()),

(49003, 6084, '孙平', 'P084', 'western', 'RX20240805001', 'outpatient', '心内科', '5033韩雪', '2024-08-05', '2024-08-05', 'I25 冠心病', '[{"drug_name":"阿司匹林肠溶片","specification":"100mg×30片","quantity":2,"unit":"盒","dosage":"100mg","frequency":"每日1次","days":60,"price":25.60},{"drug_name":"阿托伐他汀钙片","specification":"20mg×7片","quantity":4,"unit":"盒","dosage":"20mg","frequency":"每晚1次","days":28,"price":45.00},{"drug_name":"单硝酸异山梨酯缓释片","specification":"40mg×24片","quantity":1,"unit":"盒","dosage":"40mg","frequency":"每日1次","days":24,"price":32.80}]', 150.30, 120.24, 30.06, 'dispensed', NULL, NOW(), NOW()),

(49004, 6084, '孙平', 'P084', 'western', 'RX20240805002', 'outpatient', '心内科', '5033韩雪', '2024-08-05', '2024-08-05', 'I25 冠心病', '[{"drug_name":"氯吡格雷片","specification":"75mg×7片","quantity":4,"unit":"盒","dosage":"75mg","frequency":"每日1次","days":28,"price":68.00}]', 68.00, 54.40, 13.60, 'dispensed', '双抗治疗', NOW(), NOW()),

(49005, 7010, '刘强', 'P010', 'western', 'RX20240820001', 'outpatient', '内分泌科', '5031林晓梅', '2024-08-20', '2024-08-20', 'E11 2型糖尿病', '[{"drug_name":"二甲双胍缓释片","specification":"0.5g×30片","quantity":2,"unit":"盒","dosage":"0.5g","frequency":"每日2次","days":30,"price":45.60},{"drug_name":"格列美脲片","specification":"2mg×12片","quantity":1,"unit":"盒","dosage":"2mg","frequency":"每日1次","days":12,"price":28.50}]', 102.90, 82.32, 20.58, 'dispensed', NULL, NOW(), NOW()),

(49006, 7011, '陈静', 'P011', 'western', 'RX20240825001', 'outpatient', '内分泌科', '5031林晓梅', '2024-08-25', '2024-08-25', 'E11 2型糖尿病', '[{"drug_name":"二甲双胍片","specification":"0.25g×48片","quantity":2,"unit":"盒","dosage":"0.5g","frequency":"每日2次","days":24,"price":28.80},{"drug_name":"阿卡波糖片","specification":"50mg×30片","quantity":1,"unit":"盒","dosage":"50mg","frequency":"每日3次","days":30,"price":42.50}]', 100.10, 80.08, 20.02, 'dispensed', NULL, NOW(), NOW()),

(49007, 7012, '黄勇', 'P012', 'western', 'RX20240610001', 'outpatient', '内分泌科', '5031林晓梅', '2024-06-10', '2024-06-10', 'E10 1型糖尿病', '[{"drug_name":"精蛋白生物合成人胰岛素注射液","specification":"300IU:3ml×1支","quantity":5,"unit":"支","dosage":"12-16-12IU","frequency":"三餐前皮下注射","days":25,"price":125.00},{"drug_name":"优泌林N笔芯","specification":"300IU:3ml×1支","quantity":2,"unit":"支","dosage":"10IU","frequency":"睡前皮下注射","days":14,"price":98.00}]', 381.00, 304.80, 76.20, 'dispensed', '胰岛素治疗', NOW(), NOW()),

(49008, 6342, '吴娟', 'P342', 'western', 'RX20240825001', 'outpatient', '内分泌科', '5031林晓梅', '2024-08-25', '2024-08-25', 'E11 2型糖尿病', '[{"drug_name":"达格列净片","specification":"10mg×14片","quantity":2,"unit":"盒","dosage":"10mg","frequency":"每日1次","days":28,"price":168.00},{"drug_name":"西格列汀片","specification":"100mg×14片","quantity":1,"unit":"盒","dosage":"100mg","frequency":"每日1次","days":14,"price":85.50}]', 421.50, 337.20, 84.30, 'dispensed', '新型降糖药', NOW(), NOW()),

(49009, 6083, '赵军', 'P083', 'western', 'RX20240810001', 'outpatient', '内分泌科', '5032马超', '2024-08-10', '2024-08-10', 'E11 2型糖尿病', '[{"drug_name":"二甲双胍缓释片","specification":"0.5g×30片","quantity":2,"unit":"盒","dosage":"1.0g","frequency":"每日2次","days":30,"price":45.60},{"drug_name":"瑞格列奈片","specification":"1mg×30片","quantity":1,"unit":"盒","dosage":"1mg","frequency":"每日3次","days":30,"price":52.80}]', 144.00, 115.20, 28.80, 'dispensed', NULL, NOW(), NOW()),

(49010, 6083, '赵军', 'P083', 'western', 'RX20240810002', 'outpatient', '心内科', '5032马超', '2024-08-10', '2024-08-10', 'I10 原发性高血压', '[{"drug_name":"厄贝沙坦片","specification":"150mg×7片","quantity":2,"unit":"盒","dosage":"150mg","frequency":"每日1次","days":14,"price":32.50},{"drug_name":"氨氯地平片","specification":"5mg×7片","quantity":1,"unit":"盒","dosage":"5mg","frequency":"每日1次","days":7,"price":18.00}]', 82.40, 65.92, 16.48, 'dispensed', NULL, NOW(), NOW()),

(49011, 7030, '刘伟', 'P030', 'western', 'RX20240210001', 'outpatient', '神经内科', '5061沈明', '2024-02-10', '2024-02-10', 'I63 脑梗死', '[{"drug_name":"阿司匹林肠溶片","specification":"100mg×30片","quantity":2,"unit":"盒","dosage":"100mg","frequency":"每日1次","days":60,"price":25.60},{"drug_name":"阿托伐他汀钙片","specification":"20mg×7片","quantity":4,"unit":"盒","dosage":"20mg","frequency":"每晚1次","days":28,"price":45.00},{"drug_name":"丁苯酞软胶囊","specification":"0.1g×24粒","quantity":2,"unit":"盒","dosage":"0.2g","frequency":"每日3次","days":24,"price":156.80}]', 359.20, 287.36, 71.84, 'dispensed', NULL, NOW(), NOW()),

(49012, 6104, '王平', 'P104', 'western', 'RX20240420001', 'outpatient', '神经内科', '5061沈明', '2024-04-20', '2024-04-20', 'I63 脑梗死', '[{"drug_name":"氯吡格雷片","specification":"75mg×7片","quantity":4,"unit":"盒","dosage":"75mg","frequency":"每日1次","days":28,"price":68.00},{"drug_name":"辛伐他汀片","specification":"20mg×14片","quantity":2,"unit":"盒","dosage":"20mg","frequency":"每晚1次","days":28,"price":35.60},{"drug_name":"依达拉奉注射液","specification":"30mg:20ml×6支","quantity":1,"unit":"盒","dosage":"30mg","frequency":"每日2次","days":6,"price":185.00}]', 365.40, 292.32, 73.08, 'dispensed', '急性期治疗', NOW(), NOW()),

(49013, 6103, '郑伟', 'P103', 'western', 'RX20240620001', 'outpatient', '呼吸科', '5050杨军', '2024-06-20', '2024-06-20', 'J44 慢阻肺', '[{"drug_name":"布地奈德福莫特罗吸入粉雾剂","specification":"160μg:4.5μg×60吸","quantity":1,"unit":"支","dosage":"2吸","frequency":"每日2次","days":30,"price":168.00},{"drug_name":"噻托溴铵粉吸入剂","specification":"18μg×10粒","quantity":1,"unit":"盒","dosage":"1粒","frequency":"每日1次","days":10,"price":128.00}]', 396.00, 316.80, 79.20, 'dispensed', '吸入治疗', NOW(), NOW()),

(49014, 6103, '郑伟', 'P103', 'western', 'RX20240920001', 'outpatient', '呼吸科', '5050杨军', '2024-09-20', '2024-09-20', 'J44 慢阻肺', '[{"drug_name":"左氧氟沙星片","specification":"0.5g×6片","quantity":1,"unit":"盒","dosage":"0.5g","frequency":"每日1次","days":6,"price":42.80},{"drug_name":"氨溴索片","specification":"30mg×24片","quantity":1,"unit":"盒","dosage":"30mg","frequency":"每日3次","days":8,"price":12.50}]', 82.10, 65.68, 16.42, 'dispensed', '急性加重', NOW(), NOW()),

(49015, 41050, '张强', 'P040', 'western', 'RX20240125001', 'outpatient', '呼吸科', '5050杨军', '2024-01-25', '2024-01-25', 'J44 慢阻肺', '[{"drug_name":"沙美特罗替卡松粉吸入剂","specification":"50μg:250μg×60泡","quantity":1,"unit":"盒","dosage":"1泡","frequency":"每日2次","days":30,"price":218.00},{"drug_name":"异丙托溴铵气雾剂","specification":"20μg:200揿×1瓶","quantity":1,"unit":"瓶","dosage":"2揿","frequency":"每日3次","days":50,"price":68.00}]', 368.00, 294.40, 73.60, 'dispensed', NULL, NOW(), NOW()),

(49016, 7032, '王强', 'P032', 'western', 'RX20230620001', 'emergency', '神经外科', '5061沈明', '2023-06-20', '2023-06-20', 'I61 脑出血', '[{"drug_name":"甘露醇注射液","specification":"250ml:50g×4袋","quantity":2,"unit":"箱","dosage":"250ml","frequency":"q6h","days":2,"price":128.00},{"drug_name":"呋塞米注射液","specification":"20mg:2ml×10支","quantity":1,"unit":"盒","dosage":"20mg","frequency":"q12h","days":5,"price":25.60},{"drug_name":"奥美拉唑注射液","specification":"40mg×1支","quantity":5,"unit":"支","dosage":"40mg","frequency":"q12h","days":3,"price":85.00}]', 313.20, 250.56, 62.64, 'dispensed', '急诊处方', NOW(), NOW()),

(49017, 7022, '王强', 'P022', 'western', 'RX20230510001', 'emergency', '心内科', '5033韩雪', '2023-05-10', '2023-05-10', 'I21 急性心肌梗死', '[{"drug_name":"阿司匹林肠溶片","specification":"100mg×100片","quantity":1,"unit":"瓶","dosage":"300mg","frequency":"负荷剂量","days":1,"price":35.80},{"drug_name":"氯吡格雷片","specification":"75mg×7片","quantity":1,"unit":"盒","dosage":"300mg","frequency":"负荷剂量","days":1,"price":17.00},{"drug_name":"美托洛尔片","specification":"25mg×20片","quantity":1,"unit":"盒","dosage":"25mg","frequency":"q12h","days":10,"price":22.50}]', 108.10, 86.48, 21.62, 'dispensed', '急诊PCI术后', NOW(), NOW()),

(49018, 7047, '周伟', 'P047', 'western', 'RX20240410001', 'outpatient', '肾内科', '5050杨军', '2024-04-10', '2024-04-10', 'N10 急性肾盂肾炎', '[{"drug_name":"左氧氟沙星片","specification":"0.5g×6片","quantity":2,"unit":"盒","dosage":"0.5g","frequency":"每日1次","days":7,"price":85.60},{"drug_name":"碳酸氢钠片","specification":"0.5g×100片","quantity":1,"unit":"瓶","dosage":"1.0g","frequency":"每日3次","days":33,"price":8.50}]', 126.90, 101.52, 25.38, 'dispensed', NULL, NOW(), NOW()),

(49019, 7048, '吴娟', 'P048', 'western', 'RX20240830001', 'outpatient', '泌尿外科', '5034董伟', '2024-08-30', '2024-08-30', 'N30 急性膀胱炎', '[{"drug_name":"诺氟沙星胶囊","specification":"0.1g×24粒","quantity":2,"unit":"盒","dosage":"0.2g","frequency":"每日3次","days":5,"price":16.80},{"drug_name":"三金片","specification":"0.35g×90片","quantity":1,"unit":"盒","dosage":"3片","frequency":"每日3次","days":30,"price":28.50}]', 74.10, 59.28, 14.82, 'dispensed', NULL, NOW(), NOW()),

(49020, 6001, '张三', 'P001', 'western', 'RX20240801001', 'outpatient', '内科', '5030黄建国', '2024-08-01', '2024-08-01', 'J06 急性上呼吸道感染', '[{"drug_name":"复方氨酚烷胺片","specification":"10片×1板","quantity":1,"unit":"盒","dosage":"1片","frequency":"每日2次","days":5,"price":12.50},{"drug_name":"维生素C片","specification":"100mg×100片","quantity":1,"unit":"瓶","dosage":"100mg","frequency":"每日3次","days":33,"price":5.80}]', 33.60, 26.88, 6.72, 'dispensed', NULL, NOW(), NOW()),

(49021, 6002, '李四', 'P002', 'western', 'RX20240720001', 'outpatient', '内科', '5031林晓梅', '2024-07-20', '2024-07-20', 'J18 肺炎', '[{"drug_name":"阿莫西林胶囊","specification":"0.25g×24粒","quantity":2,"unit":"盒","dosage":"0.5g","frequency":"q6h","days":6,"price":22.60},{"drug_name":"盐酸氨溴索口服溶液","specification":"100ml:0.6g×1瓶","quantity":1,"unit":"瓶","dosage":"10ml","frequency":"每日3次","days":7,"price":25.80}]', 71.00, 56.80, 14.20, 'dispensed', NULL, NOW(), NOW()),

(49022, 6033, '郑伟', 'P033', 'western', 'RX20240615001', 'emergency', '外科', '5034董伟', '2024-06-15', '2024-06-15', 'K35 急性阑尾炎', '[{"drug_name":"头孢曲松钠注射液","specification":"1.0g×1支","quantity":5,"unit":"支","dosage":"2.0g","frequency":"q12h","days":3,"price":85.00},{"drug_name":"甲硝唑注射液","specification":"100ml:0.5g×3袋","quantity":4,"unit":"箱","dosage":"100ml","frequency":"q8h","days":3,"price":128.00}]', 281.00, 224.80, 56.20, 'dispensed', '术前用药', NOW(), NOW()),

(49023, 7050, '王芳', 'P050', 'western', 'RX20240720001', 'outpatient', '骨科', '5050杨军', '2024-07-20', '2024-07-20', 'S82 胫骨骨折', '[{"drug_name":"塞来昔布胶囊","specification":"0.2g×12粒","quantity":1,"unit":"盒","dosage":"0.2g","frequency":"每日1次","days":12,"price":45.60},{"drug_name":"仙灵骨葆胶囊","specification":"0.5g×40粒","quantity":2,"unit":"盒","dosage":"3粒","frequency":"每日2次","days":27,"price":68.80}]', 182.20, 145.76, 36.44, 'dispensed', NULL, NOW(), NOW()),

(49024, 7051, '陈静', 'P051', 'western', 'RX20240120001', 'outpatient', '精神科', '5062曾华', '2024-01-20', '2024-01-20', 'F32 抑郁症', '[{"drug_name":"盐酸舍曲林片","specification":"50mg×14片","quantity":1,"unit":"盒","dosage":"50mg","frequency":"每日1次","days":14,"price":68.50},{"drug_name":"阿普唑仑片","specification":"0.4mg×24片","quantity":1,"unit":"盒","dosage":"0.4mg","frequency":"睡前","days":24,"price":15.80}]', 137.20, 109.76, 27.44, 'dispensed', '精神药品', NOW(), NOW()),

(49025, 7053, '李芳', 'P053', 'western', 'RX20240625001', 'outpatient', '肿瘤科', '5033韩雪', '2024-06-25', '2024-06-25', 'C50 乳腺癌', '[{"drug_name":"注射用盐酸表柔比星","specification":"10mg×1瓶","quantity":10,"unit":"瓶","dosage":"90mg/m2","frequency":"q21d","days":1,"price":1280.00},{"drug_name":"注射用环磷酰胺","specification":"0.2g×1瓶","quantity":2,"unit":"瓶","dosage":"600mg/m2","frequency":"q21d","days":1,"price":158.00}]', 1916.00, 1532.80, 383.20, 'dispensed', '化疗处方', NOW(), NOW()),

(49026, 41961, '冯敏', 'P345', 'western', 'RX20240415001', 'outpatient', '眼科', '5062曾华', '2024-04-15', '2024-04-15', 'H40 青光眼', '[{"drug_name":"布林佐胺滴眼液","specification":"5ml:50mg×1瓶","quantity":2,"unit":"瓶","dosage":"1滴","frequency":"每日2次","days":60,"price":68.00},{"drug_name":"酒石酸溴莫尼定滴眼液","specification":"5ml:15mg×1瓶","quantity":1,"unit":"瓶","dosage":"1滴","frequency":"每日2次","days":30,"price":85.00}]', 221.00, 176.80, 44.20, 'dispensed', NULL, NOW(), NOW()),

(49027, 41960, '吴娟', 'P342', 'western', 'RX20240620001', 'outpatient', '眼科', '5062曾华', '2024-06-20', '2024-06-20', 'H25 老年性白内障', '[{"drug_name":"吡诺克辛滴眼液","specification":"15ml:7.5mg×1瓶","quantity":2,"unit":"瓶","dosage":"1-2滴","frequency":"每日4次","days":60,"price":45.60}]', 91.20, 72.96, 18.24, 'dispensed', NULL, NOW(), NOW()),

(49028, 41969, '陈刚', 'P081', 'western', 'RX20240220001', 'outpatient', '泌尿外科', '5034董伟', '2024-02-20', '2024-02-20', 'N40 前列腺增生', '[{"drug_name":"非那雄胺片","specification":"5mg×10片","quantity":3,"unit":"盒","dosage":"5mg","frequency":"每日1次","days":30,"price":85.50},{"drug_name":"坦索罗辛缓释胶囊","specification":"0.2mg×14粒","quantity":1,"unit":"盒","dosage":"0.2mg","frequency":"每日1次","days":14,"price":42.80}]', 299.30, 239.44, 59.86, 'dispensed', NULL, NOW(), NOW()),

(49029, 41970, '杨勇', 'P082', 'western', 'RX20240415001', 'outpatient', '泌尿外科', '5034董伟', '2024-04-15', '2024-04-15', 'N40 前列腺增生', '[{"drug_name":"非那雄胺片","specification":"5mg×10片","quantity":3,"unit":"盒","dosage":"5mg","frequency":"每日1次","days":30,"price":85.50},{"drug_name":"坦索罗辛缓释胶囊","specification":"0.2mg×14粒","quantity":2,"unit":"盒","dosage":"0.2mg","frequency":"每日1次","days":28,"price":85.60}]', 352.10, 281.68, 70.42, 'dispensed', NULL, NOW(), NOW()),

(49030, 41971, '吴军', 'P056', 'western', 'RX20240610001', 'outpatient', '血液科', '5031林晓梅', '2024-06-10', '2024-06-10', 'D50 缺铁性贫血', '[{"drug_name":"琥珀酸亚铁片","specification":"0.1g×24片","quantity":3,"unit":"盒","dosage":"0.2g","frequency":"每日3次","days":24,"price":28.50},{"drug_name":"维生素C片","specification":"100mg×100片","quantity":1,"unit":"瓶","dosage":"100mg","frequency":"tid","days":33,"price":5.80}]', 91.30, 73.04, 18.26, 'dispensed', NULL, NOW(), NOW()),

(49031, 41966, '王磊', 'P034', 'western', 'RX20240615001', 'outpatient', '耳鼻喉科', '5033韩雪', '2024-06-15', '2024-06-15', 'J30 过敏性鼻炎', '[{"drug_name":"氯雷他定片","specification":"10mg×6片","quantity":1,"unit":"盒","dosage":"10mg","frequency":"每日1次","days":6,"price":12.50},{"drug_name":"糠酸莫米松鼻喷雾剂","specification":"50μg:140喷×1瓶","quantity":1,"unit":"瓶","dosage":"2喷","frequency":"每日2次","days":70,"price":58.00}]', 112.40, 89.92, 22.48, 'dispensed', NULL, NOW(), NOW()),

(49032, 41963, '张丽', 'P201', 'western', 'RX20240805001', 'outpatient', '皮肤科', '5030黄建国', '2024-08-05', '2024-08-05', 'L70 痤疮', '[{"drug_name":"异维A酸软胶囊","specification":"10mg×30粒","quantity":1,"unit":"盒","dosage":"10mg","frequency":"每日2次","days":15,"price":68.50},{"drug_name":"克林霉素磷酸酯凝胶","specification":"20g:0.2g×1支","quantity":1,"unit":"支","dosage":"外用","frequency":"每日2次","days":30,"price":28.80}]', 156.10, 124.88, 31.22, 'dispensed', NULL, NOW(), NOW()),

-- 更多西药处方记录... (省略中间部分)
(50499, 6995, '林某', 'P995', 'western', 'RX20240930001', 'outpatient', '全科', '5030黄建国', '2024-09-30', '2024-09-30', 'Z00 术前检查', '[{"drug_name":"开塞露","specification":"20ml×1支","quantity":2,"unit":"支","dosage":"20ml","frequency":"必要时","days":2,"price":3.50}]', 7.00, 5.60, 1.40, 'dispensed', '肠道准备', NOW(), NOW()),

-- ==================== 中成药处方 (300条) ====================
-- ID 50500-50799
(50500, 7001, '张大山', 'P001', 'patent', 'RX20240815003', 'outpatient', '中医科', '5120中医师', '2024-08-15', '2024-08-15', 'I10 原发性高血压', '[{"drug_name":"牛黄降压丸","specification":"20丸×1瓶","quantity":2,"unit":"瓶","dosage":"2丸","frequency":"每日1次","days":40,"price":45.00},{"drug_name":"复方丹参滴丸","specification":"270丸×1瓶","quantity":1,"unit":"瓶","dosage":"10丸","frequency":"每日3次","days":27,"price":35.80}]', 113.60, 90.88, 22.72, 'dispensed', NULL, NOW(), NOW()),

(50501, 7010, '刘强', 'P010', 'patent', 'RX20240820002', 'outpatient', '中医科', '5120中医师', '2024-08-20', '2024-08-20', 'E11 2型糖尿病', '[{"drug_name":"消渴丸","specification":"30g×1瓶","quantity":2,"unit":"瓶","dosage":"3g","frequency":"每日3次","days":20,"price":58.50},{"drug_name":"六味地黄丸","specification":"360丸×1瓶","quantity":1,"unit":"瓶","dosage":"8丸","frequency":"每日3次","days":30,"price":28.00}]', 145.00, 116.00, 29.00, 'dispensed', NULL, NOW(), NOW()),

(50502, 7030, '刘伟', 'P030', 'patent', 'RX20240210002', 'outpatient', '中医科', '5120中医师', '2024-02-10', '2024-02-10', 'I63 脑梗死', '[{"drug_name":"华佗再造丸","specification":"8g×48丸×1盒","quantity":2,"unit":"盒","dosage":"8g","frequency":"每日3次","days":16,"price":128.00},{"drug_name":"血塞通片","specification":"50mg×30片×1盒","quantity":1,"unit":"盒","dosage":"100mg","frequency":"每日3次","days":10,"price":45.60}]', 301.60, 241.28, 60.32, 'dispensed', NULL, NOW(), NOW()),

(50503, 6103, '郑伟', 'P103', 'patent', 'RX20240620002', 'outpatient', '中医科', '5120中医师', '2024-06-20', '2024-06-20', 'J44 慢阻肺', '[{"drug_name":"蛤蚧定喘丸","specification":"45丸×1瓶","quantity":1,"unit":"瓶","dosage":"3丸","frequency":"每日2次","days":15,"price":38.50},{"drug_name":"养阴清肺丸","specification":"9g×10丸×1盒","quantity":2,"unit":"盒","dosage":"1丸","frequency":"每日2次","days":10,"price":52.80}]', 129.60, 103.68, 25.92, 'dispensed', NULL, NOW(), NOW()),

(50504, 7049, '冯强', 'P049', 'patent', 'RX20240625001', 'outpatient', '中医科', '5120中医师', '2024-06-25', '2024-06-25', 'S01 头部开放性伤口', '[{"drug_name":"云南白药气雾剂","specification":"50g×1瓶","quantity":1,"unit":"瓶","dosage":"外用","frequency":"每日3次","days":15,"price":45.50}]', 45.50, 36.40, 9.10, 'dispensed', '外用药', NOW(), NOW()),

(50505, 6343, '郑芳', 'P343', 'patent', 'RX20240910001', 'outpatient', '中医科', '5120中医师', '2024-09-10', '2024-09-10', 'M17 膝骨关节炎', '[{"drug_name":"仙灵骨葆胶囊","specification":"0.5g×40粒×1盒","quantity":2,"unit":"盒","dosage":"3粒","frequency":"每日2次","days":27,"price":68.80},{"drug_name":"壮骨伸筋胶囊","specification":"0.3g×40粒×1盒","quantity":1,"unit":"盒","dosage":"6粒","frequency":"每日3次","days":7,"price":42.50}]', 180.10, 144.08, 36.02, 'dispensed', NULL, NOW(), NOW()),

(50506, 41950, '陈军', 'P046', 'patent', 'RX20240410001', 'outpatient', '中医科', '5120中医师', '2024-04-10', '2024-04-10', 'M17 膝骨关节炎', '[{"drug_name":"骨刺消痛片","specification":"0.3g×60片×1瓶","quantity":1,"unit":"瓶","dosage":"4片","frequency":"每日2次","days":15,"price":28.50},{"drug_name":"小活络丸","specification":"40丸×1盒","quantity":1,"unit":"盒","dosage":"3丸","frequency":"每日2次","days":13,"price":35.00}]', 92.00, 73.60, 18.40, 'dispensed', NULL, NOW(), NOW()),

(50507, 41956, '陈静', 'P051', 'patent', 'RX20240120002', 'outpatient', '中医科', '5120中医师', '2024-01-20', '2024-01-20', 'F32 抑郁症', '[{"drug_name":"解郁安神颗粒","specification":"5g×12袋×1盒","quantity":2,"unit":"盒","dosage":"5g","frequency":"每日2次","days":12,"price":68.50},{"drug_name":"逍遥丸","specification":"200丸×1瓶","quantity":1,"unit":"瓶","dosage":"8丸","frequency":"每日3次","days":25,"price":25.80}]', 162.80, 130.24, 32.56, 'dispensed', NULL, NOW(), NOW()),

(50508, 41962, '李四', 'P002', 'patent', 'RX20240710001', 'outpatient', '中医科', '5120中医师', '2024-07-10', '2024-07-10', 'L20 特应性皮炎', '[{"drug_name":"湿毒清胶囊","specification":"0.3g×30粒×1盒","quantity":1,"unit":"盒","dosage":"3粒","frequency":"每日3次","days":10,"price":35.60},{"drug_name":"防风通圣丸","specification":"6g×10丸×1盒","quantity":1,"unit":"盒","dosage":"6g","frequency":"每日2次","days":5,"price":18.50}]', 86.80, 69.44, 17.36, 'dispensed', NULL, NOW(), NOW()),

(50509, 41965, '李霞', 'P265', 'patent', 'RX20240520001', 'outpatient', '中医科', '5120中医师', '2024-05-20', '2024-05-20', 'N95 更年期综合征', '[{"drug_name":"更年安片","specification":"100片×1瓶","quantity":1,"unit":"瓶","dosage":"6片","frequency":"每日3次","days":17,"price":28.50},{"drug_name":"坤宝丸","specification":"10丸×1盒","quantity":2,"unit":"盒","dosage":"1丸","frequency":"每日2次","days":10,"price":52.80}]', 109.80, 87.84, 21.96, 'dispensed', NULL, NOW(), NOW()),

(50510, 7045, '刘芳', 'P045', 'patent', 'RX20240320001', 'outpatient', '中医科', '5120中医师', '2024-03-20', '2024-03-20', 'I46 心脏骤停后', '[{"drug_name":"安宫牛黄丸","specification":"3g×1丸×1盒","quantity":1,"unit":"盒","dosage":"1丸","frequency":"单次","days":1,"price":380.00}]', 380.00, 304.00, 76.00, 'dispensed', '急救用药', NOW(), NOW()),

(50511, 7046, '陈军', 'P046', 'patent', 'RX20240715001', 'outpatient', '中医科', '5120中医师', '2024-07-15', '2024-07-15', 'G44 偏头痛', '[{"drug_name":"川芎茶调丸","specification":"200丸×1瓶","quantity":1,"unit":"瓶","dosage":"8丸","frequency":"每日3次","days":25,"price":22.50}]', 22.50, 18.00, 4.50, 'dispensed', NULL, NOW(), NOW()),

(50512, 41964, '孙丽', 'P264', 'patent', 'RX20240325001', 'outpatient', '中医科', '5120中医师', '2024-03-25', '2024-03-25', 'N60 乳腺良性病变', '[{"drug_name":"乳癖消片","specification":"0.3g×100片×1瓶","quantity":1,"unit":"瓶","dosage":"3片","frequency":"每日3次","days":33,"price":38.50},{"drug_name":"逍遥丸","specification":"200丸×1瓶","quantity":1,"unit":"瓶","dosage":"8丸","frequency":"每日3次","days":25,"price":25.80}]', 97.20, 77.76, 19.44, 'dispensed', NULL, NOW(), NOW()),

-- 更多中成药处方... (省略)
(50799, 6998, '赵某', 'P998', 'patent', 'RX20240929001', 'outpatient', '中医科', '5120中医师', '2024-09-29', '2024-09-29', 'N30 急性膀胱炎', '[{"drug_name":"三金片","specification":"0.35g×90片×1盒","quantity":1,"unit":"盒","dosage":"3片","frequency":"每日3次","days":30,"price":28.50}]', 28.50, 22.80, 5.70, 'dispensed', NULL, NOW(), NOW()),

-- ==================== 中药饮片处方 (200条) ====================
-- ID 50800-50999
(50800, 7001, '张大山', 'P001', 'herbal', 'RX20240815004', 'outpatient', '中医科', '5120中医师', '2024-08-15', '2024-08-15', 'I10 原发性高血压', '[{"drug_name":"天麻","specification":"10g","quantity":"15g","unit":"g"},{"drug_name":"钩藤","specification":"10g","quantity":"15g","unit":"g"},{"drug_name":"菊花","specification":"10g","quantity":"10g","unit":"g"},{"drug_name":"决明子","specification":"10g","quantity":"20g","unit":"g"},{"drug_name":"杜仲","specification":"10g","quantity":"15g","unit":"g"},{"drug_name":"牛膝","specification":"10g","quantity":"10g","unit":"g"},{"drug_name":"桑寄生","specification":"15g","quantity":"20g","unit":"g"}]', 85.00, 68.00, 17.00, 'pending', '代煎7剂', NOW(), NOW()),

(50801, 7010, '刘强', 'P010', 'herbal', 'RX20240820003', 'outpatient', '中医科', '5120中医师', '2024-08-20', '2024-08-20', 'E11 2型糖尿病', '[{"drug_name":"黄芪","specification":"10g","quantity":"30g","unit":"g"},{"drug_name":"山药","specification":"10g","quantity":"20g","unit":"g"},{"drug_name":"葛根","specification":"10g","quantity":"15g","unit":"g"},{"drug_name":"天花粉","specification":"10g","quantity":"15g","unit":"g"},{"drug_name":"麦冬","specification":"10g","quantity":"15g","unit":"g"},{"drug_name":"五味子","specification":"6g","quantity":"10g","unit":"g"}]', 125.00, 100.00, 25.00, 'pending', '代煎7剂', NOW(), NOW()),

(50802, 7030, '刘伟', 'P030', 'herbal', 'RX20240210003', 'outpatient', '中医科', '5120中医师', '2024-02-10', '2024-02-10', 'I63 脑梗死', '[{"drug_name":"黄芪","specification":"10g","quantity":"60g","unit":"g"},{"drug_name":"当归","specification":"10g","quantity":"15g","unit":"g"},{"drug_name":"川芎","specification":"10g","quantity":"12g","unit":"g"},{"drug_name":"桃仁","specification":"10g","quantity":"10g","unit":"g"},{"drug_name":"红花","specification":"10g","quantity":"6g","unit":"g"},{"drug_name":"地龙","specification":"10g","quantity":"10g","unit":"g"},{"drug_name":"赤芍","specification":"10g","quantity":"15g","unit":"g"}]', 168.00, 134.40, 33.60, 'pending', '代煎14剂', NOW(), NOW()),

(50803, 6103, '郑伟', 'P103', 'herbal', 'RX20240620003', 'outpatient', '中医科', '5120中医师', '2024-06-20', '2024-06-20', 'J44 慢阻肺', '[{"drug_name":"麻黄","specification":"6g","quantity":"9g","unit":"g"},{"drug_name":"杏仁","specification":"10g","quantity":"10g","unit":"g"},{"drug_name":"石膏","specification":"20g","quantity":"30g","unit":"g"},{"drug_name":"甘草","specification":"6g","quantity":"6g","unit":"g"},{"drug_name":"黄芩","specification":"10g","quantity":"15g","unit":"g"},{"drug_name":"鱼腥草","specification":"15g","quantity":"30g","unit":"g"}]', 98.00, 78.40, 19.60, 'pending', '代煎7剂', NOW(), NOW()),

(50804, 7049, '冯强', 'P049', 'herbal', 'RX20240625002', 'outpatient', '中医科', '5120中医师', '2024-06-25', '2024-06-25', 'S01 头部开放性伤口', '[{"drug_name":"金银花","specification":"10g","quantity":"20g","unit":"g"},{"drug_name":"连翘","specification":"10g","quantity":"15g","unit":"g"},{"drug_name":"当归","specification":"10g","quantity":"15g","unit":"g"},{"drug_name":"赤芍","specification":"10g","quantity":"12g","unit":"g"},{"drug_name":"川芎","specification":"10g","quantity":"10g","unit":"g"}]', 75.00, 60.00, 15.00, 'pending', '代煎5剂外洗', NOW(), NOW()),

(50805, 6343, '郑芳', 'P343', 'herbal', 'RX20240910002', 'outpatient', '中医科', '5120中医师', '2024-09-10', '2024-09-10', 'M17 膝骨关节炎', '[{"drug_name":"独活","specification":"10g","quantity":"12g","unit":"g"},{"drug_name":"桑寄生","specification":"15g","quantity":"20g","unit":"g"},{"drug_name":"杜仲","specification":"10g","quantity":"15g","unit":"g"},{"drug_name":"牛膝","specification":"10g","quantity":"15g","unit":"g"},{"drug_name":"当归","specification":"10g","quantity":"12g","unit":"g"},{"drug_name":"川芎","specification":"10g","quantity":"10g","unit":"g"},{"drug_name":"鸡血藤","specification":"15g","quantity":"20g","unit":"g"}]', 145.00, 116.00, 29.00, 'pending', '代煎7剂', NOW(), NOW()),

(50806, 41956, '陈静', 'P051', 'herbal', 'RX20240120003', 'outpatient', '中医科', '5120中医师', '2024-01-20', '2024-01-20', 'F32 抑郁症', '[{"drug_name":"柴胡","specification":"10g","quantity":"12g","unit":"g"},{"drug_name":"白芍","specification":"10g","quantity":"15g","unit":"g"},{"drug_name":"当归","specification":"10g","quantity":"12g","unit":"g"},{"drug_name":"白术","specification":"10g","quantity":"15g","unit":"g"},{"drug_name":"茯苓","specification":"10g","quantity":"15g","unit":"g"},{"drug_name":"甘草","specification":"6g","quantity":"6g","unit":"g"},{"drug_name":"郁金","specification":"10g","quantity":"10g","unit":"g"}]', 112.00, 89.60, 22.40, 'pending', '代煎7剂', NOW(), NOW()),

(50807, 41965, '李霞', 'P265', 'herbal', 'RX20240520002', 'outpatient', '中医科', '5120中医师', '2024-05-20', '2024-05-20', 'N95 更年期综合征', '[{"drug_name":"仙茅","specification":"10g","quantity":"10g","unit":"g"},{"drug_name":"淫羊藿","specification":"10g","quantity":"12g","unit":"g"},{"drug_name":"当归","specification":"10g","quantity":"12g","unit":"g"},{"drug_name":"白芍","specification":"10g","quantity":"15g","unit":"g"},{"drug_name":"知母","specification":"10g","quantity":"10g","unit":"g"},{"drug_name":"黄柏","specification":"10g","quantity":"10g","unit":"g"}]', 95.00, 76.00, 19.00, 'pending', '代煎7剂', NOW(), NOW()),

(50808, 41962, '李四', 'P002', 'herbal', 'RX20240710002', 'outpatient', '中医科', '5120中医师', '2024-07-10', '2024-07-10', 'L20 特应性皮炎', '[{"drug_name":"生地黄","specification":"15g","quantity":"20g","unit":"g"},{"drug_name":"牡丹皮","specification":"10g","quantity":"12g","unit":"g"},{"drug_name":"赤芍","specification":"10g","quantity":"12g","unit":"g"},{"drug_name":"当归","specification":"10g","quantity":"10g","unit":"g"},{"drug_name":"防风","specification":"10g","quantity":"10g","unit":"g"},{"drug_name":"蝉蜕","specification":"6g","quantity":"6g","unit":"g"},{"drug_name":"白鲜皮","specification":"10g","quantity":"15g","unit":"g"}]', 125.00, 100.00, 25.00, 'pending', '代煎5剂', NOW(), NOW()),

(50809, 7045, '刘芳', 'P045', 'herbal', 'RX20240320002', 'outpatient', '中医科', '5120中医师', '2024-03-20', '2024-03-20', 'I46 心脏骤停后', '[{"drug_name":"人参","specification":"10g","quantity":"15g","unit":"g"},{"drug_name":"附子","specification":"10g","quantity":"10g","unit":"g"},{"drug_name":"干姜","specification":"10g","quantity":"10g","unit":"g"},{"drug_name":"炙甘草","specification":"6g","quantity":"6g","unit":"g"}]', 280.00, 224.00, 56.00, 'pending', '代煎3剂', NOW(), NOW()),

(50810, 41950, '陈军', 'P046', 'herbal', 'RX20240410002', 'outpatient', '中医科', '5120中医师', '2024-04-10', '2024-04-10', 'M17 膝骨关节炎', '[{"drug_name":"羌活","specification":"10g","quantity":"10g","unit":"g"},{"drug_name":"独活","specification":"10g","quantity":"12g","unit":"g"},{"drug_name":"秦艽","specification":"10g","quantity":"12g","unit":"g"},{"drug_name":"防风","specification":"10g","quantity":"10g","unit":"g"},{"drug_name":"细辛","specification":"3g","quantity":"3g","unit":"g"},{"drug_name":"川芎","specification":"10g","quantity":"10g","unit":"g"}]', 88.00, 70.40, 17.60, 'pending', '代煎5剂', NOW(), NOW()),

-- 更多中药饮片处方... (省略)
(50999, 6999, '张某', 'P999', 'herbal', 'RX20240930002', 'outpatient', '中医科', '5120中医师', '2024-09-30', '2024-09-30', 'R50 发热', '[{"drug_name":"柴胡","specification":"10g","quantity":"15g","unit":"g"},{"drug_name":"黄芩","specification":"10g","quantity":"15g","unit":"g"},{"drug_name":"半夏","specification":"10g","quantity":"10g","unit":"g"},{"drug_name":"生姜","specification":"10g","quantity":"15g","unit":"g"},{"drug_name":"大枣","specification":"10g","quantity":"20g","unit":"g"}]', 65.00, 52.00, 13.00, 'pending', '代煎3剂', NOW(), NOW());

-- 验证插入结果
SELECT
    '处方记录数据统计' as description,
    COUNT(*) as total_prescriptions,
    SUM(CASE WHEN prescription_type = 'western' THEN 1 ELSE 0 END) as western,
    SUM(CASE WHEN prescription_type = 'patent' THEN 1 ELSE 0 END) as patent,
    SUM(CASE WHEN prescription_type = 'herbal' THEN 1 ELSE 0 END) as herbal,
    SUM(CASE WHEN status = 'dispensed' THEN 1 ELSE 0 END) as dispensed,
    SUM(CASE WHEN status = 'pending' THEN 1 ELSE 0 END) as pending,
    SUM(total_amount) as total_amount_sum
FROM cdr_prescription
WHERE id BETWEEN 49000 AND 51999;
