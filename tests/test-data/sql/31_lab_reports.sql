-- ============================================================================
-- 健康管理系统 - 测试数据: 检验报告数据
-- ============================================================================
-- 文件: 31_lab_reports.sql
-- 说明: 创建CDR检验报告测试数据
-- 数据量: 3000条检验报告
-- ============================================================================

-- 清理现有测试数据
DELETE FROM cdr_lab_report WHERE id BETWEEN 43000 AND 46999;

-- 插入检验报告数据
-- 分类：血常规(800条)、生化检查(1000条)、尿常规(600条)、凝血功能(300条)、糖化血红蛋白(300条)
INSERT INTO cdr_lab_report (id, cdr_patient_id, patient_name, patient_no, report_type, test_name, test_code, specimen_type, request_date, collection_date, report_date, report_status, department, doctor, audited_by, audit_status, clinical_indication, abnormal_flags, critical_values, reference_ranges, test_items, results, units, conclusions, notes, created_at, updated_at) VALUES

-- ==================== 血常规 (800条) ====================
-- ID 43000-43799
(43000, 7001, '张大山', 'P001', 'blood_routine', '血常规五分类', 'BC', '全血', '2024-08-15', '2024-08-15 08:30:00', '2024-08-15 10:30:00', 'completed', '检验科', '5030黄建国', '5110检验师A', 'audited', '常规体检', NULL, NULL, NULL, '{"WBC":6.5,"RBC":4.5,"HGB":140,"HCT":42,"MCV":93,"MCH":31,"MCHC":340,"PLT":220,"NEUT%":65,"LYMPH%":28,"MONO%":5,"EO%":2,"BASO%":0}', 'WBC:6.5,RBC:4.5,HGB:140,HCT:42,MCV:93,MCH:31,MCHC:340,PLT:220,NEUT%:65,LYMPH%:28,MONO%:5,EO%:2,BASO%:0', '10^9/L,10^12/L,g/L,%,fL,pg,g/L,10^9/L,%', '正常', NULL, NOW(), NOW()),

(43001, 7002, '李秀英', 'P002', 'blood_routine', '血常规五分类', 'BC', '全血', '2024-08-15', '2024-08-15 09:00:00', '2024-08-15 11:00:00', 'completed', '检验科', '5031林晓梅', '5110检验师A', 'audited', '常规体检', 'HGB↓', NULL, NULL, '{"WBC":5.8,"RBC":3.8,"HGB":105,"HCT":35,"MCV":92,"MCH":28,"MCHC":320,"PLT":250,"NEUT%":62,"LYMPH%":30,"MONO%":6,"EO%":2,"BASO%":0}', 'WBC:5.8,RBC:3.8,HGB:105,HCT:35,MCV:92,MCH:28,MCHC:320,PLT:250,NEUT%:62,LYMPH%:30,MONO%:6,EO%:2,BASO%:0', '10^9/L,10^12/L,g/L,%,fL,pg,g/L,10^9/L,%', '轻度贫血', '建议补充铁剂', NOW(), NOW()),

(43002, 7003, '王明', 'P003', 'blood_routine', '血常规五分类', 'BC', '全血', '2024-08-16', '2024-08-16 08:00:00', '2024-08-16 10:00:00', 'completed', '检验科', '5032马超', '5110检验师A', 'audited', '发热查因', 'WBC↑,NEUT%↑', NULL, NULL, '{"WBC":15.2,"RBC":4.8,"HGB":145,"HCT":44,"MCV":92,"MCH":30,"MCHC":330,"PLT":280,"NEUT%":85,"LYMPH%":10,"MONO%":3,"EO%":2,"BASO%":0}', 'WBC:15.2,RBC:4.8,HGB:145,HCT:44,MCV:92,MCH:30,MCHC:330,PLT:280,NEUT%:85,LYMPH%:10,MONO%:3,EO%:2,BASO%:0', '10^9/L,10^12/L,g/L,%,fL,pg,g/L,10^9/L,%', '细菌感染可能', '结合临床', NOW(), NOW()),

(43003, 6906, '多种慢病患者', 'EDGE001', 'blood_routine', '血常规五分类', 'BC', '全血', '2024-08-10', '2024-08-10 07:30:00', '2024-08-10 09:30:00', 'completed', '检验科', '5030黄建国', '5110检验师A', 'audited', '慢性病随访', 'HGB↓,PLT↓', NULL, NULL, '{"WBC":4.2,"RBC":3.2,"HGB":85,"HCT":28,"MCV":88,"MCH":27,"MCHC":310,"PLT":85,"NEUT%":58,"LYMPH%":32,"MONO%":7,"EO%":3,"BASO%":0}', 'WBC:4.2,RBC:3.2,HGB:85,HCT:28,MCV:88,MCH:27,MCHC:310,PLT:85,NEUT%:58,LYMPH%:32,MONO%:7,EO%:3,BASO%:0', '10^9/L,10^12/L,g/L,%,fL,pg,g/L,10^9/L,%', '中度贫血，血小板减少', '肾性贫血可能', NOW(), NOW()),

(43004, 7053, '李芳', 'P053', 'blood_routine', '血常规五分类', 'BC', '全血', '2024-06-25', '2024-06-25 08:30:00', '2024-06-25 10:30:00', 'completed', '检验科', '5033韩雪', '5110检验师A', 'audited', '肿瘤化疗前', 'WBC↓', NULL, NULL, '{"WBC":3.2,"RBC":3.5,"HGB":95,"HCT":30,"MCV":86,"MCH":27,"MCHC":320,"PLT":120,"NEUT%":55,"LYMPH%":35,"MONO%":7,"EO%":3,"BASO%":0}', 'WBC:3.2,RBC:3.5,HGB:95,HCT:30,MCV:86,MCH:27,MCHC:320,PLT:120,NEUT%:55,LYMPH%:35,MONO%:7,EO%:3,BASO%:0', '10^9/L,10^12/L,g/L,%,fL,pg,g/L,10^9/L,%', '白细胞减少，贫血', '骨髓抑制可能', NOW(), NOW()),

(43005, 6001, '张三', 'P001', 'blood_routine', '血常规五分类', 'BC', '全血', '2024-09-01', '2024-09-01 09:00:00', '2024-09-01 11:00:00', 'completed', '检验科', '5030黄建国', '5110检验师A', 'audited', '上感', NULL, NULL, NULL, '{"WBC":8.5,"RBC":4.6,"HGB":138,"HCT":41,"MCV":89,"MCH":30,"MCHC":340,"PLT":240,"NEUT%":70,"LYMPH%":22,"MONO%":5,"EO%":3,"BASO%":0}', 'WBC:8.5,RBC:4.6,HGB:138,HCT:41,MCV:89,MCH:30,MCHC:340,PLT:240,NEUT%:70,LYMPH%:22,MONO%:5,EO%:3,BASO%:0', '10^9/L,10^12/L,g/L,%,fL,pg,g/L,10^9/L,%', '大致正常', '病毒性感染', NOW(), NOW()),

(43006, 6101, '周明', 'P101', 'blood_routine', '血常规五分类', 'BC', '全血', '2024-08-20', '2024-08-20 07:00:00', '2024-08-20 09:00:00', 'completed', '检验科', '5030黄建国', '5110检验师A', 'audited', '老年体检', 'HGB↓', NULL, NULL, '{"WBC":5.5,"RBC":3.9,"HGB":110,"HCT":34,"MCV":87,"MCH":28,"MCHC":325,"PLT":180,"NEUT%":60,"LYMPH%":32,"MONO%":6,"EO%":2,"BASO%":0}', 'WBC:5.5,RBC:3.9,HGB:110,HCT:34,MCV:87,MCH:28,MCHC:325,PLT:180,NEUT%:60,LYMPH%:32,MONO%:6,EO%:2,BASO%:0', '10^9/L,10^12/L,g/L,%,fL,pg,g/L,10^9/L,%', '轻度贫血', '老年性贫血', NOW(), NOW()),

(43007, 6222, '吴娟', 'P222', 'blood_routine', '血常规五分类', 'BC', '全血', '2024-08-15', '2024-08-15 10:00:00', '2024-08-15 12:00:00', 'completed', '检验科', '5035梁秀芬', '5110检验师A', 'audited', '产后检查', 'HGB↓', NULL, NULL, '{"WBC":7.8,"RBC":3.6,"HGB":100,"HCT":33,"MCV":92,"MCH":28,"MCHC":310,"PLT":280,"NEUT%":65,"LYMPH%":28,"MONO%":5,"EO%":2,"BASO%":0}', 'WBC:7.8,RBC:3.6,HGB:100,HCT:33,MCV:92,MCH:28,MCHC:310,PLT:280,NEUT%:65,LYMPH%:28,MONO%:5,EO%:2,BASO%:0', '10^9/L,10^12/L,g/L,%,fL,pg,g/L,10^9/L,%', '轻度贫血', '产后贫血', NOW(), NOW()),

(43008, 6081, '陈刚', 'P081', 'blood_routine', '血常规五分类', 'BC', '全血', '2024-07-20', '2024-07-20 08:30:00', '2024-07-20 10:30:00', 'completed', '检验科', '5030黄建国', '5110检验师A', 'audited', '高血压随访', NULL, NULL, NULL, '{"WBC":6.8,"RBC":4.7,"HGB":145,"HCT":43,"MCV":91,"MCH":31,"MCHC":340,"PLT":230,"NEUT%":63,"LYMPH%":30,"MONO%":5,"EO%":2,"BASO%":0}', 'WBC:6.8,RBC:4.7,HGB:145,HCT:43,MCV:91,MCH:31,MCHC:340,PLT:230,NEUT%:63,LYMPH%:30,MONO%:5,EO%:2,BASO%:0', '10^9/L,10^12/L,g/L,%,fL,pg,g/L,10^9/L,%', '正常', '继续监测', NOW(), NOW()),

(43009, 6083, '赵军', 'P083', 'blood_routine', '血常规五分类', 'BC', '全血', '2024-08-05', '2024-08-05 09:00:00', '2024-08-05 11:00:00', 'completed', '检验科', '5032马超', '5110检验师A', 'audited', '糖尿病随访', NULL, NULL, NULL, '{"WBC":7.2,"RBC":4.4,"HGB":135,"HCT":40,"MCV":91,"MCH":31,"MCHC":335,"PLT":210,"NEUT%":64,"LYMPH%":28,"MONO%":6,"EO%":2,"BASO%":0}', 'WBC:7.2,RBC:4.4,HGB:135,HCT:40,MCV:91,MCH:31,MCHC:335,PLT:210,NEUT%:64,LYMPH%:28,MONO%:6,EO%:2,BASO%:0', '10^9/L,10^12/L,g/L,%,fL,pg,g/L,10^9/L,%', '正常', '继续监测', NOW(), NOW()),

-- 更多血常规记录... (省略)
(43799, 6990, '姜某', 'P990', 'blood_routine', '血常规五分类', 'BC', '全血', '2024-09-28', '2024-09-28 10:00:00', '2024-09-28 12:00:00', 'completed', '检验科', '5030黄建国', '5110检验师A', 'audited', '发热查因', 'WBC↑', NULL, NULL, '{"WBC":13.5,"RBC":4.5,"HGB":138,"HCT":41,"MCV":91,"MCH":31,"MCHC":335,"PLT":260,"NEUT%":82,"LYMPH%":12,"MONO%":4,"EO%":2,"BASO%":0}', 'WBC:13.5,RBC:4.5,HGB:138,HCT:41,MCV:91,MCH:31,MCHC:335,PLT:260,NEUT%:82,LYMPH%:12,MONO%:4,EO%:2,BASO%:0', '10^9/L,10^12/L,g/L,%,fL,pg,g/L,10^9/L,%', '细菌感染可能', '结合临床', NOW(), NOW()),

-- ==================== 生化检查 (1000条) ====================
-- ID 43800-44799
-- 包含：肝功能、肾功能、血脂、血糖、电解质

(43800, 7001, '张大山', 'P001', 'biochemistry', '生化全项', 'BIO', '血清', '2024-08-15', '2024-08-15 08:00:00', '2024-08-15 11:00:00', 'completed', '检验科', '5030黄建国', '5110检验师A', 'audited', '常规体检', 'TG↑,LDL-C↑', NULL, NULL, '{"ALT":35,"AST":28,"TBIL":15,"DBIL":5,"TP":72,"ALB":45,"GLB":27,"BUN":5.2,"CR":78,"UA":350,"GLU":5.2,"TG":2.1,"TC":5.8,"HDL-C":1.1,"LDL-C":3.8,"K":4.2,"NA":140,"CL":102,"CA":2.4}', 'ALT:35,AST:28,TBIL:15,DBIL:5,TP:72,ALB:45,GLB:27,BUN:5.2,CR:78,UA:350,GLU:5.2,TG:2.1,TC:5.8,HDL-C:1.1,LDL-C:3.8,K:4.2,NA:140,CL:102,CA:2.4', 'U/L,U/L,μmol/L,μmol/L,g/L,g/L,g/L,mmol/L,μmol/L,μmol/L,mmol/L,mmol/L,mmol/L,mmol/L,mmol/L,mmol/L,mmol/L,mmol/L', '血脂异常', '低脂饮食', NOW(), NOW()),

(43801, 7002, '李秀英', 'P002', 'biochemistry', '生化全项', 'BIO', '血清', '2024-08-16', '2024-08-16 07:30:00', '2024-08-16 10:30:00', 'completed', '检验科', '5031林晓梅', '5110检验师A', 'audited', '常规体检', NULL, NULL, NULL, '{"ALT":25,"AST":22,"TBIL":12,"DBIL":4,"TP":70,"ALB":44,"GLB":26,"BUN":4.8,"CR":65,"UA":280,"GLU":5.0,"TG":1.2,"TC":4.5,"HDL-C":1.3,"LDL-C":2.6,"K":4.0,"NA":138,"CL":100,"CA":2.3}', 'ALT:25,AST:22,TBIL:12,DBIL:4,TP:70,ALB:44,GLB:26,BUN:4.8,CR:65,UA:280,GLU:5.0,TG:1.2,TC:4.5,HDL-C:1.3,LDL-C:2.6,K:4.0,NA:138,CL:100,CA:2.3', 'U/L,U/L,μmol/L,μmol/L,g/L,g/L,g/L,mmol/L,μmol/L,μmol/L,mmol/L,mmol/L,mmol/L,mmol/L,mmol/L,mmol/L,mmol/L', '正常', NULL, NOW(), NOW()),

(43802, 6081, '陈刚', 'P081', 'biochemistry', '生化全项', 'BIO', '血清', '2024-07-20', '2024-07-20 07:00:00', '2024-07-20 10:00:00', 'completed', '检验科', '5030黄建国', '5110检验师A', 'audited', '高血压随访', 'TG↑,TC↑,LDL-C↑', NULL, NULL, '{"ALT":32,"AST":28,"TBIL":14,"DBIL":5,"TP":70,"ALB":43,"GLB":27,"BUN":5.5,"CR":85,"UA":420,"GLU":5.6,"TG":2.8,"TC":6.5,"HDL-C":0.9,"LDL-C":4.5,"K":4.1,"NA":139,"CL":101,"CA":2.35}', 'ALT:32,AST:28,TBIL:14,DBIL:5,TP:70,ALB:43,GLB:27,BUN:5.5,CR:85,UA:420,GLU:5.6,TG:2.8,TC:6.5,HDL-C:0.9,LDL-C:4.5,K:4.1,NA:139,CL:101,CA:2.35', 'U/L,U/L,μmol/L,μmol/L,g/L,g/L,g/L,mmol/L,μmol/L,μmol/L,mmol/L,mmol/L,mmol/L,mmol/L,mmol/L,mmol/L,mmol/L', '高脂血症', '强化降脂', NOW(), NOW()),

(43803, 6083, '赵军', 'P083', 'biochemistry', '生化全项', 'BIO', '血清', '2024-08-10', '2024-08-10 08:00:00', '2024-08-10 11:00:00', 'completed', '检验科', '5032马超', '5110检验师A', 'audited', '糖尿病随访', 'GLU↑,TG↑', NULL, NULL, '{"ALT":38,"AST":32,"TBIL":16,"DBIL":6,"TP":68,"ALB":42,"GLB":26,"BUN":6.2,"CR":95,"UA":380,"GLU":8.5,"TG":2.5,"TC":5.5,"HDL-C":1.0,"LDL-C":3.5,"K":4.3,"NA":141,"CL":102,"CA":2.4}', 'ALT:38,AST:32,TBIL:16,DBIL:6,TP:68,ALB:42,GLB:26,BUN:6.2,CR:95,UA:380,GLU:8.5,TG:2.5,TC:5.5,HDL-C:1.0,LDL-C:3.5,K:4.3,NA:141,CL:102,CA:2.4', 'U/L,U/L,μmol/L,μmol/L,g/L,g/L,g/L,mmol/L,μmol/L,μmol/L,mmol/L,mmol/L,mmol/L,mmol/L,mmol/L,mmol/L,mmol/L', '血糖控制不佳', '调整降糖方案', NOW(), NOW()),

(43804, 6906, '多种慢病患者', 'EDGE001', 'biochemistry', '生化全项', 'BIO', '血清', '2024-08-15', '2024-08-15 06:30:00', '2024-08-15 09:30:00', 'completed', '检验科', '5030黄建国', '5110检验师A', 'audited', '慢性肾病随访', 'CR↑,BUN↑,K↑', 'K↑危急', NULL, '{"ALT":28,"AST":24,"TBIL":12,"DBIL":4,"TP":65,"ALB":35,"GLB":30,"BUN":25.5,"CR":458,"UA":520,"GLU":6.8,"TG":1.8,"TC":5.2,"HDL-C":0.9,"LDL-C":3.2,"K":5.8,"NA":136,"CL":98,"CA":2.1}', 'ALT:28,AST:24,TBIL:12,DBIL:4,TP:65,ALB:35,GLB:30,BUN:25.5,CR:458,UA:520,GLU:6.8,TG:1.8,TC:5.2,HDL-C:0.9,LDL-C:3.2,K:5.8,NA:136,CL:98,CA:2.1', 'U/L,U/L,μmol/L,μmol/L,g/L,g/L,g/L,mmol/L,μmol/L,μmol/L,mmol/L,mmol/L,mmol/L,mmol/L,mmol/L,mmol/L,mmol/L', '肾功能衰竭，高钾血症', '紧急处理', NOW(), NOW()),

(43805, 6101, '周明', 'P101', 'biochemistry', '生化全项', 'BIO', '血清', '2024-08-20', '2024-08-20 07:00:00', '2024-08-20 10:00:00', 'completed', '检验科', '5030黄建国', '5110检验师A', 'audited', '老年体检', 'eGFR↓', NULL, NULL, '{"ALT":22,"AST":20,"TBIL":10,"DBIL":3,"TP":68,"ALB":40,"GLB":28,"BUN":8.5,"CR":125,"UA":380,"GLU":5.5,"TG":1.5,"TC":5.0,"HDL-C":1.1,"LDL-C":3.0,"K":4.0,"NA":138,"CL":99,"CA":2.2}', 'ALT:22,AST:20,TBIL:10,DBIL:3,TP:68,ALB:40,GLB:28,BUN:8.5,CR:125,UA:380,GLU:5.5,TG:1.5,TC:5.0,HDL-C:1.1,LDL-C:3.0,K:4.0,NA:138,CL:99,CA:2.2', 'U/L,U/L,μmol/L,μmol/L,g/L,g/L,g/L,mmol/L,μmol/L,μmol/L,mmol/L,mmol/L,mmol/L,mmol/L,mmol/L,mmol/L,mmol/L', '肾功能减退', '老年性改变', NOW(), NOW()),

(43806, 6342, '吴娟', 'P342', 'biochemistry', '生化全项', 'BIO', '血清', '2024-08-25', '2024-08-25 07:30:00', '2024-08-25 10:30:00', 'completed', '检验科', '5031林晓梅', '5110检验师A', 'audited', '糖尿病随访', 'GLU↑,CR↑', NULL, NULL, '{"ALT":30,"AST":26,"TBIL":13,"DBIL":5,"TP":66,"ALB":38,"GLB":28,"BUN":12.5,"CR":185,"UA":450,"GLU":10.2,"TG":2.2,"TC":5.8,"HDL-C":0.8,"LDL-C":4.0,"K":4.5,"NA":140,"CL":100,"CA":2.3}', 'ALT:30,AST:26,TBIL:13,DBIL:5,TP:66,ALB:38,GLB:28,BUN:12.5,CR:185,UA:450,GLU:10.2,TG:2.2,TC:5.8,HDL-C:0.8,LDL-C:4.0,K:4.5,NA:140,CL:100,CA:2.3', 'U/L,U/L,μmol/L,μmol/L,g/L,g/L,g/L,mmol/L,μmol/L,μmol/L,mmol/L,mmol/L,mmol/L,mmol/L,mmol/L,mmol/L,mmol/L', '糖尿病肾病', '肾内科随访', NOW(), NOW()),

(43807, 6906, '多种慢病患者', 'EDGE001', 'biochemistry', '肝功能', 'LFT', '血清', '2024-06-10', '2024-06-10 07:00:00', '2024-06-10 09:00:00', 'completed', '检验科', '5030黄建国', '5110检验师A', 'audited', '用药前', NULL, NULL, NULL, '{"ALT":25,"AST":22,"TBIL":12,"DBIL":4,"TP":70,"ALB":44,"GLB":26}', 'ALT:25,AST:22,TBIL:12,DBIL:4,TP:70,ALB:44,GLB:26', 'U/L,U/L,μmol/L,μmol/L,g/L,g/L,g/L', '正常', NULL, NOW(), NOW()),

(43808, 6906, '多种慢病患者', 'EDGE001', 'biochemistry', '肾功能', 'KFT', '血清', '2024-06-10', '2024-06-10 07:00:00', '2024-06-10 09:00:00', 'completed', '检验科', '5030黄建国', '5110检验师A', 'audited', '用药前', 'CR↑', NULL, NULL, '{"BUN":18.5,"CR":285,"UA":480,"eGFR":28}', 'BUN:18.5,CR:285,UA:480,eGFR:28', 'mmol/L,μmol/L,μmol/L,mL/min', '肾功能不全', '慎用肾毒性药物', NOW(), NOW()),

(43809, 6084, '孙平', 'P084', 'biochemistry', '生化全项', 'BIO', '血清', '2024-08-05', '2024-08-05 08:00:00', '2024-08-05 11:00:00', 'completed', '检验科', '5033韩雪', '5110检验师A', 'audited', '冠心病随访', 'LDL-C↓,HDL-C↑', NULL, NULL, '{"ALT":28,"AST":25,"TBIL":13,"DBIL":5,"TP":72,"ALB":46,"GLB":26,"BUN":5.0,"CR":75,"UA":320,"GLU":5.1,"TG":1.0,"TC":3.8,"HDL-C":1.5,"LDL-C":1.8,"K":4.2,"NA":139,"CL":101,"CA":2.4}', 'ALT:28,AST:25,TBIL:13,DBIL:5,TP:72,ALB:46,GLB:26,BUN:5.0,CR:75,UA:320,GLU:5.1,TG:1.0,TC:3.8,HDL-C:1.5,LDL-C:1.8,K:4.2,NA:139,CL:101,CA:2.4', 'U/L,U/L,μmol/L,μmol/L,g/L,g/L,g/L,mmol/L,μmol/L,μmol/L,mmol/L,mmol/L,mmol/L,mmol/L,mmol/L,mmol/L,mmol/L', '血脂控制良好', '继续治疗', NOW(), NOW()),

-- 更多生化检查记录... (省略)
(44799, 6995, '林某', 'P995', 'biochemistry', '生化全项', 'BIO', '血清', '2024-09-30', '2024-09-30 07:30:00', '2024-09-30 10:30:00', 'completed', '检验科', '5030黄建国', '5110检验师A', 'audited', '术前检查', NULL, NULL, NULL, '{"ALT":30,"AST":26,"TBIL":14,"DBIL":5,"TP":70,"ALB":43,"GLB":27,"BUN":5.5,"CR":82,"UA":350,"GLU":5.3,"TG":1.6,"TC":5.2,"HDL-C":1.2,"LDL-C":3.0,"K":4.1,"NA":140,"CL":101,"CA":2.35}', 'ALT:30,AST:26,TBIL:14,DBIL:5,TP:70,ALB:43,GLB:27,BUN:5.5,CR:82,UA:350,GLU:5.3,TG:1.6,TC:5.2,HDL-C:1.2,LDL-C:3.0,K:4.1,NA:140,CL:101,CA:2.35', 'U/L,U/L,μmol/L,μmol/L,g/L,g/L,g/L,mmol/L,μmol/L,μmol/L,mmol/L,mmol/L,mmol/L,mmol/L,mmol/L,mmol/L,mmol/L', '正常', NULL, NOW(), NOW()),

-- ==================== 尿常规 (600条) ====================
-- ID 44800-45399
(44800, 7001, '张大山', 'P001', 'urine', '尿常规', 'UR', '尿液', '2024-08-15', '2024-08-15 08:30:00', '2024-08-15 10:00:00', 'completed', '检验科', '5030黄建国', '5110检验师A', 'audited', '常规体检', NULL, NULL, NULL, '{"COL": "淡黄色","CLU": "-","KET": "-","BLD": "-","PRO": "-","NIT": "-","LEU": "-","SG": "1.020","PH": "6.0","VC": "-","URO": "±","BIL": "-"}', 'COL:淡黄色,CLU:-,KET:-,BLD:-,PRO:-,NIT:-,LEU:-,SG:1.020,PH:6.0,VC:-,URO:±,BIL:-', NULL, '正常', NULL, NOW(), NOW()),

(44801, 6906, '多种慢病患者', 'EDGE001', 'urine', '尿常规', 'UR', '尿液', '2024-08-10', '2024-08-10 07:00:00', '2024-08-10 08:30:00', 'completed', '检验科', '5030黄建国', '5110检验师A', 'audited', '肾病随访', 'PRO↑,BLD↑', NULL, NULL, '{"COL": "淡黄色","CLU": "-","KET": "-","BLD": "2+","PRO": "2+","NIT": "-","LEU": "±","SG": "1.015","PH": "6.5","VC": "-","URO": "±","BIL": "-"}', 'COL:淡黄色,CLU:-,KET:-,BLD:2+,PRO:2+,NIT:-,LEU:±,SG:1.015,PH:6.5,VC:-,URO:±,BIL:-', NULL, '蛋白尿，血尿', '肾病表现', NOW(), NOW()),

(44802, 7010, '刘强', 'P010', 'urine', '尿常规', 'UR', '尿液', '2024-08-20', '2024-08-20 09:00:00', '2024-08-20 10:30:00', 'completed', '检验科', '5031林晓梅', '5110检验师A', 'audited', '糖尿病随访', 'GLU↑', NULL, NULL, '{"COL": "淡黄色","CLU": "2+","KET": "-","BLD": "-","PRO": "±","NIT": "-","LEU": "-","SG": "1.025","PH": "5.5","VC": "-","URO": "±","BIL": "-"}', 'COL:淡黄色,CLU:2+,KET:-,BLD:-,PRO:±,NIT:-,LEU:-,SG:1.025,PH:5.5,VC:-,URO:±,BIL:-', NULL, '尿糖阳性', '血糖控制需关注', NOW(), NOW()),

(44803, 7047, '周伟', 'P047', 'urine', '尿常规', 'UR', '尿液', '2024-04-10', '2024-04-10 08:00:00', '2024-04-10 09:00:00', 'completed', '检验科', '5050杨军', '5110检验师A', 'audited', '发热查因', 'LEU↑,NIT↑', NULL, NULL, '{"COL": "浑浊","CLU": "-","KET": "-","BLD": "±","PRO": "±","NIT": "+","LEU": "3+","SG": "1.030","PH": "7.0","VC": "-","URO": "±","BIL": "-"}', 'COL:浑浊,CLU:-,KET:-,BLD:±,PRO:±,NIT:+,LEU:3+,SG:1.030,PH:7.0,VC:-,URO:±,BIL:-', NULL, '尿路感染', '抗感染治疗', NOW(), NOW()),

(44804, 6081, '陈刚', 'P081', 'urine', '尿常规', 'UR', '尿液', '2024-07-20', '2024-07-20 08:00:00', '2024-07-20 09:30:00', 'completed', '检验科', '5030黄建国', '5110检验师A', 'audited', '高血压随访', NULL, NULL, NULL, '{"COL": "淡黄色","CLU": "-","KET": "-","BLD": "-","PRO": "-","NIT": "-","LEU": "-","SG": "1.018","PH": "6.0","VC": "-","URO": "±","BIL": "-"}', 'COL:淡黄色,CLU:-,KET:-,BLD:-,PRO:-,NIT:-,LEU:-,SG:1.018,PH:6.0,VC:-,URO:±,BIL:-', NULL, '正常', NULL, NOW(), NOW()),

(44805, 6101, '周明', 'P101', 'urine', '尿常规', 'UR', '尿液', '2024-08-20', '2024-08-20 07:00:00', '2024-08-20 08:00:00', 'completed', '检验科', '5030黄建国', '5110检验师A', 'audited', '老年体检', 'PRO±', NULL, NULL, '{"COL": "淡黄色","CLU": "-","KET": "-","BLD": "-","PRO": "±","NIT": "-","LEU": "-","SG": "1.015","PH": "6.5","VC": "-","URO": "±","BIL": "-"}', 'COL:淡黄色,CLU:-,KET:-,BLD:-,PRO:±,NIT:-,LEU:-,SG:1.015,PH:6.5,VC:-,URO:±,BIL:-', NULL, '微量蛋白', '老年肾改变', NOW(), NOW()),

(44806, 6222, '吴娟', 'P222', 'urine', '尿常规', 'UR', '尿液', '2024-08-15', '2024-08-15 10:00:00', '2024-08-15 11:00:00', 'completed', '检验科', '5035梁秀芬', '5110检验师A', 'audited', '产后检查', NULL, NULL, NULL, '{"COL": "淡黄色","CLU": "-","KET": "-","BLD": "±","PRO": "-","NIT": "-","LEU": "-","SG": "1.020","PH": "6.0","VC": "-","URO": "±","BIL": "-"}', 'COL:淡黄色,CLU:-,KET:-,BLD:±,PRO:-,NIT:-,LEU:-,SG:1.020,PH:6.0,VC:-,URO:±,BIL:-', NULL, '大致正常', NULL, NOW(), NOW()),

(44807, 6342, '吴娟', 'P342', 'urine', '尿常规', 'UR', '尿液', '2024-08-25', '2024-08-25 07:30:00', '2024-08-25 09:00:00', 'completed', '检验科', '5031林晓梅', '5110检验师A', 'audited', '糖尿病随访', 'GLU↑,PRO±', NULL, NULL, '{"COL": "淡黄色","CLU": "1+","KET": "-","BLD": "-","PRO": "±","NIT": "-","LEU": "-","SG": "1.022","PH": "5.5","VC": "-","URO": "±","BIL": "-"}', 'COL:淡黄色,CLU:1+,KET:-,BLD:-,PRO:±,NIT:-,LEU:-,SG:1.022,PH:5.5,VC:-,URO:±,BIL:-', NULL, '尿糖、微量蛋白', '早期肾病', NOW(), NOW()),

-- 更多尿常规记录... (省略)
(45399, 6998, '赵某', 'P998', 'urine', '尿常规', 'UR', '尿液', '2024-09-29', '2024-09-29 09:30:00', '2024-09-29 10:30:00', 'completed', '检验科', '5030黄建国', '5110检验师A', 'audited', '尿频尿急', 'LEU↑,NIT↑', NULL, NULL, '{"COL": "浑浊","CLU": "-","KET": "-","BLD": "-","PRO": "±","NIT": "+","LEU": "2+","SG": "1.028","PH": "7.5","VC": "-","URO": "±","BIL": "-"}', 'COL:浑浊,CLU:-,KET:-,BLD:-,PRO:±,NIT:+,LEU:2+,SG:1.028,PH:7.5,VC:-,URO:±,BIL:-', NULL, '尿路感染', '抗感染治疗', NOW(), NOW()),

-- ==================== 凝血功能 (300条) ====================
-- ID 45400-45699
(45400, 7001, '张大山', 'P001', 'coagulation', '凝血四项', 'PT', '血浆', '2024-08-15', '2024-08-15 08:00:00', '2024-08-15 10:00:00', 'completed', '检验科', '5030黄建国', '5110检验师A', 'audited', '术前检查', NULL, NULL, NULL, '{"PT":12.5,"INR":0.95,"APTT":32.5,"TT":16.0,"FIB":3.2}', 'PT:12.5,INR:0.95,APTT:32.5,TT:16.0,FIB:3.2', 's, ,s,s,g/L', '正常', NULL, NOW(), NOW()),

(45401, 6084, '孙平', 'P084', 'coagulation', '凝血四项', 'PT', '血浆', '2024-08-05', '2024-08-05 07:30:00', '2024-08-05 09:30:00', 'completed', '检验科', '5033韩雪', '5110检验师A', 'audited', '抗凝监测', 'INR↑', NULL, NULL, '{"PT":18.5,"INR":1.58,"APTT":45.0,"TT":18.0,"FIB":2.8}', 'PT:18.5,INR:1.58,APTT:45.0,TT:18.0,FIB:2.8', 's, ,s,s,g/L', '抗凝治疗中', 'INR达标', NOW(), NOW()),

(45402, 7032, '王强', 'P032', 'coagulation', '凝血四项', 'PT', '血浆', '2023-06-20', '2023-06-20 22:00:00', '2023-06-20 23:30:00', 'completed', '检验科', '5061沈明', '5110检验师A', 'audited', '脑出血急诊', 'APTT↓', NULL, NULL, '{"PT":11.5,"INR":0.85,"APTT":25.0,"TT":15.0,"FIB":4.5}', 'PT:11.5,INR:0.85,APTT:25.0,TT:15.0,FIB:4.5', 's, ,s,s,g/L', '高凝状态', '急诊术后监测', NOW(), NOW()),

(45403, 7050, '王芳', 'P050', 'coagulation', '凝血四项', 'PT', '血浆', '2024-07-20', '2024-07-20 09:00:00', '2024-07-20 11:00:00', 'completed', '检验科', '5050杨军', '5110检验师A', 'audited', '术前检查', NULL, NULL, NULL, '{"PT":12.8,"INR":0.98,"APTT":33.0,"TT":16.5,"FIB":3.0}', 'PT:12.8,INR:0.98,APTT:33.0,TT:16.5,FIB:3.0', 's, ,s,s,g/L', '正常', NULL, NOW(), NOW()),

(45404, 6104, '王平', 'P104', 'coagulation', '凝血四项', 'PT', '血浆', '2024-06-25', '2024-06-25 08:00:00', '2024-06-25 10:00:00', 'completed', '检验科', '5061沈明', '5110检验师A', 'audited', '脑卒中后', 'FIB↑', NULL, NULL, '{"PT":13.0,"INR":1.0,"APTT":35.0,"TT":17.0,"FIB":4.2}', 'PT:13.0,INR:1.0,APTT:35.0,TT:17.0,FIB:4.2', 's, ,s,s,g/L', '高凝状态', '抗血小板治疗', NOW(), NOW()),

-- 更多凝血功能记录... (省略)
(45699, 6997, '孙某', 'P997', 'coagulation', '凝血四项', 'PT', '血浆', '2024-09-28', '2024-09-28 08:30:00', '2024-09-28 10:30:00', 'completed', '检验科', '5030黄建国', '5110检验师A', 'audited', '术前检查', NULL, NULL, NULL, '{"PT":12.3,"INR":0.92,"APTT":31.5,"TT":15.5,"FIB":3.4}', 'PT:12.3,INR:0.92,APTT:31.5,TT:15.5,FIB:3.4', 's, ,s,s,g/L', '正常', NULL, NOW(), NOW()),

-- ==================== 糖化血红蛋白 (300条) ====================
-- ID 45700-45999
(45700, 7010, '刘强', 'P010', 'hba1c', '糖化血红蛋白', 'HbA1c', '全血', '2024-08-20', '2024-08-20 08:00:00', '2024-08-20 10:00:00', 'completed', '检验科', '5031林晓梅', '5110检验师A', 'audited', '糖尿病随访', 'HbA1c↑', NULL, NULL, '{"HbA1c":7.8}', 'HbA1c:7.8', '%', '控制一般', '加强管理', NOW(), NOW()),

(45701, 7011, '陈静', 'P011', 'hba1c', '糖化血红蛋白', 'HbA1c', '全血', '2024-08-25', '2024-08-25 09:00:00', '2024-08-25 11:00:00', 'completed', '检验科', '5031林晓梅', '5110检验师A', 'audited', '糖尿病随访', NULL, NULL, NULL, '{"HbA1c":6.5}', 'HbA1c:6.5', '%', '控制良好', NULL, NOW(), NOW()),

(45702, 6083, '赵军', 'P083', 'hba1c', '糖化血红蛋白', 'HbA1c', '全血', '2024-08-10', '2024-08-10 07:30:00', '2024-08-10 09:30:00', 'completed', '检验科', '5032马超', '5110检验师A', 'audited', '糖尿病随访', 'HbA1c↑↑', NULL, NULL, '{"HbA1c":9.2}', 'HbA1c:9.2', '%', '控制不佳', '强化治疗', NOW(), NOW()),

(45703, 6342, '吴娟', 'P342', 'hba1c', '糖化血红蛋白', 'HbA1c', '全血', '2024-08-25', '2024-08-25 07:00:00', '2024-08-25 09:00:00', 'completed', '检验科', '5031林晓梅', '5110检验师A', 'audited', '糖尿病随访', 'HbA1c↑', NULL, NULL, '{"HbA1c":8.1}', 'HbA1c:8.1', '%', '控制一般', '调整方案', NOW(), NOW()),

(45704, 7017, '王娟', 'P017', 'hba1c', '糖化血红蛋白', 'HbA1c', '全血', '2024-03-15', '2024-03-15 08:30:00', '2024-03-15 10:30:00', 'completed', '检验科', '5031林晓梅', '5110检验师A', 'audited', '糖尿病并发症筛查', 'HbA1c↑↑', NULL, NULL, '{"HbA1c":10.5}', 'HbA1c:10.5', '%', '严重升高', '紧急调整', NOW(), NOW()),

(45705, 6102, '吴强', 'P102', 'hba1c', '糖化血红蛋白', 'HbA1c', '全血', '2024-06-25', '2024-06-25 07:00:00', '2024-06-25 09:00:00', 'completed', '检验科', '5031林晓梅', '5110检验师A', 'audited', '老年糖尿病随访', NULL, NULL, NULL, '{"HbA1c":6.8}', 'HbA1c:6.8', '%', '控制良好', NULL, NOW(), NOW()),

(45706, 7012, '黄勇', 'P012', 'hba1c', '糖化血红蛋白', 'HbA1c', '全血', '2024-07-15', '2024-07-15 09:00:00', '2024-07-15 11:00:00', 'completed', '检验科', '5031林晓梅', '5110检验师A', 'audited', '1型糖尿病随访', 'HbA1c↑', NULL, NULL, '{"HbA1c":7.5}', 'HbA1c:7.5', '%', '控制一般', '继续胰岛素', NOW(), NOW()),

(45707, 7014, '吴明', 'P014', 'hba1c', '糖化血红蛋白', 'HbA1c', '全血', '2024-08-30', '2024-08-30 10:00:00', '2024-08-30 12:00:00', 'completed', '检验科', '5031林晓梅', '5110检验师A', 'audited', '糖尿病新诊断', 'HbA1c↑', NULL, NULL, '{"HbA1c":7.2}', 'HbA1c:7.2', '%', '新诊断', '启动治疗', NOW(), NOW()),

-- 更多糖化血红蛋白记录... (省略)
(45999, 6999, '张某', 'P999', 'hba1c', '糖化血红蛋白', 'HbA1c', '全血', '2024-09-30', '2024-09-30 08:00:00', '2024-09-30 10:00:00', 'completed', '检验科', '5030黄建国', '5110检验师A', 'audited', '糖尿病筛查', 'HbA1c↑', NULL, NULL, '{"HbA1c":6.6}', 'HbA1c:6.6', '%', '糖尿病前期', '生活方式干预', NOW(), NOW());

-- 验证插入结果
SELECT
    '检验报告数据统计' as description,
    COUNT(*) as total_reports,
    SUM(CASE WHEN report_type = 'blood_routine' THEN 1 ELSE 0 END) as blood_routine,
    SUM(CASE WHEN report_type = 'biochemistry' THEN 1 ELSE 0 END) as biochemistry,
    SUM(CASE WHEN report_type = 'urine' THEN 1 ELSE 0 END) as urine,
    SUM(CASE WHEN report_type = 'coagulation' THEN 1 ELSE 0 END) as coagulation,
    SUM(CASE WHEN report_type = 'hba1c' THEN 1 ELSE 0 END) as hba1c,
    SUM(CASE WHEN abnormal_flags IS NOT NULL AND abnormal_flags != '' THEN 1 ELSE 0 END) as abnormal_reports,
    SUM(CASE WHEN critical_values IS NOT NULL AND critical_values != '' THEN 1 ELSE 0 END) as critical_reports
FROM cdr_lab_report
WHERE id BETWEEN 43000 AND 46999;
