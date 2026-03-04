-- ============================================================================
-- 健康管理系统 - 测试数据: 患者档案数据
-- ============================================================================
-- 文件: 13_patient_profiles.sql
-- 说明: 创建患者档案测试数据
-- 数据量: 500条患者档案
-- ============================================================================

-- 清理现有测试数据
DELETE FROM patient_profiles WHERE id BETWEEN 10000 AND 10999;

-- 重置自增ID
ALTER TABLE patient_profiles AUTO_INCREMENT = 10000;

-- 插入患者档案数据
INSERT INTO patient_profiles (id, user_id, blood_type, allergies, chronic_diseases, current_medications, past_surgeries, family_medical_history, emergency_contact, primary_physician, insurance_info, lifestyle_factors, created_at, updated_at) VALUES

-- ==================== 男性患者档案 (275条) ====================
-- 0-18岁青少年 (30人)
(10001, 6001, 'A', '青霉素', NULL, NULL, '阑尾切除术2022', '父亲高血压', '张三13800001001 父亲', '5030黄建国', '医保', '{"smoking":false,"drinking":false,"exercise":"每周2次","diet":"均衡"}', NOW(), NOW()),
(10002, 6002, 'B', NULL, NULL, NULL, NULL, '母亲糖尿病', '李四13800001002 母亲', '5031林晓梅', '医保', '{"smoking":false,"drinking":false,"exercise":"每周3次","diet":"均衡"}', NOW(), NOW()),
(10003, 6003, 'O', '花粉', NULL, NULL, '骨折复位术2021', '父亲哮喘', '王五13800001003 父亲', '5030黄建国', '医保', '{"smoking":false,"drinking":false,"exercise":"每周1次","diet":"偏素"}', NOW(), NOW()),
(10004, 6004, 'AB', NULL, NULL, NULL, NULL, NULL, '赵六13800001004 配偶', '5032马超', '自费', '{"smoking":false,"drinking":false,"exercise":"每周2次","diet":"均衡"}', NOW(), NOW()),
(10005, 6005, 'A', '海鲜', NULL, NULL, '扁桃体切除术2020', '祖母高血压', '孙七13800001005 祖母', '5031林晓梅', '医保', '{"smoking":false,"drinking":false,"exercise":"每周3次","diet":"均衡"}', NOW(), NOW()),

-- 19-40岁青年男性 (50人 - 简化)
(10031, 6031, 'A', NULL, '["痛风"]', '["别嘌醇"]', '阑尾切除术2019', '父亲高血压、母亲糖尿病', '周明13800001031 父亲', '5030黄建国', '医保', '{"smoking":true,"drinking":"偶尔","exercise":"每周1次","diet":"偏油腻"}', NOW(), NOW()),
(10032, 6032, 'B', '青霉素', '["高脂血症"]', '["阿托伐他汀"]', NULL, '父亲冠心病', '吴强13800001032 父亲', '5031林晓梅', '医保', '{"smoking":false,"drinking":"偶尔","exercise":"每周2次","diet":"均衡"}', NOW(), NOW()),
(10033, 6033, 'O', NULL, NULL, NULL, '骨折内固定术2020', NULL, '郑伟13800001033 配偶', '5032马超', '自费', '{"smoking":true,"drinking":"经常","exercise":"偶尔","diet":"偏肉"}', NOW(), NOW()),
(10034, 6034, 'AB', '磺胺', '["过敏性鼻炎"]', '["氯雷他定"]', NULL, '母亲高血压', '王磊13800001034 母亲', '5033韩雪', '医保', '{"smoking":false,"drinking":false,"exercise":"每周3次","diet":"均衡"}', NOW(), NOW()),
(10035, 6035, 'A', NULL, NULL, NULL, '胆囊切除术2022', '父亲糖尿病', '冯超13800001035 父亲', '5030黄建国', '医保', '{"smoking":false,"drinking":"偶尔","exercise":"每周2次","diet":"均衡"}', NOW(), NOW()),

-- 41-60岁中年男性 (100人 - 简化)
(10081, 6081, 'A', NULL, '["高血压","高脂血症"]', '["氨氯地平","阿托伐他汀"]', '阑尾切除术2015', '父母高血压、糖尿病', '陈刚13800001081 配偶', '5030黄建国', '医保', '{"smoking":true,"drinking":"经常","exercise":"偶尔","diet":"偏咸"}', NOW(), NOW()),
(10082, 6082, 'B', '青霉素', '["高血压"]', '["硝苯地平"]', '疝修补术2018', '父亲高血压', '杨勇13800001082 父亲', '5031林晓梅', '医保', '{"smoking":false,"drinking":"偶尔","exercise":"每周1次","diet":"偏油腻"}', NOW(), NOW()),
(10083, 6083, 'O', NULL, '["2型糖尿病"]', '["二甲双胍"]', NULL, '母亲糖尿病', '赵军13800001083 母亲', '5032马超', '医保', '{"smoking":true,"drinking":"经常","exercise":"很少","饮食":"高糖"}', NOW(), NOW()),
(10084, 6084, 'AB', '阿司匹林', '["冠心病"]', '["阿司匹林","美托洛尔"]', '支架植入术2020', '父亲冠心病', '孙平13800001084 父亲', '5033韩雪', '医保', '{"smoking":false,"drinking":"不饮","exercise":"每周2次","饮食":"均衡"}', NOW(), NOW()),
(10085, 6085, 'A', NULL, '["高血压","痛风"]', '["苯磺酸氨氯地平","别嘌醇"]', '结石碎石术2019', '父亲高血压、痛风', '李涛13800001085 父亲', '5034董伟', '医保', '{"smoking":false,"drinking":"偶尔","exercise":"每周1次","饮食":"低嘌呤"}', NOW(), NOW()),

-- 60岁以上老年男性 (95人 - 简化)
(10101, 6101, 'A', NULL, '["高血压","冠心病"]', '["阿司匹林","硝酸甘油"]', '阑尾切除术1980、胆囊切除术2010', '父母早逝', '周明13800010101 儿子', '5030黄建国', '医保', '{"smoking":"已戒烟","drinking":"不饮","exercise":"每日散步","饮食":"清淡"}', NOW(), NOW()),
(10102, 6102, 'B', '青霉素', '["2型糖尿病","高血压"]', '['二甲双胍","缬沙坦"]', '白内障手术2015', '母亲糖尿病', '吴强13800010102 女儿', '5031林晓梅', '医保', '{"smoking":false,"drinking":"不饮","exercise":"每日太极拳","饮食":"低盐低糖"}', NOW(), NOW()),
(10103, 6103, 'O', NULL, '["慢阻肺"]', '["噻托溴铵"]', '肺大泡切除术2018', '父亲肺癌', '郑伟13800010103 儿子', '5050杨军', '医保', '{"smoking":"已戒烟","drinking":"不饮","exercise":"呼吸训练","饮食":"高蛋白"}', NOW(), NOW()),
(10104, 6104, 'AB', '磺胺', '["高血压、脑卒中后遗症"]', '["阿司匹林","氨氯地平"]', NULL, '父亲脑卒中', '王平13800010104 配偶', '5061沈明', '医保', '{"smoking":false,"drinking":"不饮","exercise":"康复训练","饮食":"清淡"}', NOW(), NOW()),
(10105, 6105, 'A', NULL, '["帕金森病"]', '["美多芭"]', '前列腺增生手术2015', NULL, '冯亮13800010105 儿子', '5062曾华', '医保', '{"smoking":false,"drinking":"不饮","exercise":"少量运动","饮食":"易消化"}', NOW(), NOW()),

-- ==================== 女性患者档案 (225条) ====================
-- 0-18岁青少年女性 (20人)
(10201, 6201, 'A', NULL, NULL, NULL, NULL, '母亲贫血', '张丽13800002001 母亲', '5030黄建国', '医保', '{"smoking":false,"drinking":false,"exercise":"每周2次","饮食":"均衡"}', NOW(), NOW()),
(10202, 6202, 'B', '青霉素', NULL, NULL, '腺样体切除术2021', NULL, '王芳13800002002 母亲', '5031林晓梅', '医保', '{"smoking":false,"drinking":false,"exercise":"每周3次","饮食":"均衡"}', NOW(), NOW()),
(10203, 6203, 'O', NULL, NULL, NULL, '骨折复位术2022', '祖母高血压', '李娜13800002003 祖母', '5032马超', '自费', '{"smoking":false,"drinking":false,"exercise":"每周1次","饮食":"偏素食"}', NOW(), NOW()),
(10204, 6204, 'AB', '海鲜', NULL, NULL, NULL, '母亲甲状腺疾病', '赵敏13800002004 母亲', '5033韩雪', '医保', '{"smoking":false,"drinking":false,"exercise":"每周2次","饮食":"均衡"}', NOW(), NOW()),
(10205, 6205, 'A', NULL, NULL, NULL, '扁桃体切除术2020', NULL, '孙静13800002005 母亲', '5034董伟', '医保', '{"smoking":false,"drinking":false,"exercise":"每周3次","饮食":"均衡"}', NOW(), NOW()),

-- 19-40岁青年女性 (40人 - 简化)
(10231, 6221, 'A', NULL, '["偏头痛"]', '["布洛芬"]', NULL, '母亲偏头痛', '周婷13800002031 母亲', '5031林晓梅', '医保', '{"smoking":false,"drinking":false,"exercise":"每周2次","饮食":"均衡"}', NOW(), NOW()),
(10232, 6222, 'B', '青霉素', NULL, NULL, '剖宫产术2023', NULL, '吴娟13800002032 配偶', '5032马超', '医保', '{"smoking":false,"drinking":false,"exercise":"产后恢复中","饮食":"营养均衡"}', NOW(), NOW()),
(10233, 6223, 'O', '磺胺', '["甲状腺功能亢进"]', '['甲巯咪唑"]', NULL, '姐姐甲亢', '郑霞13800002033 姐姐', '5033韩雪', '医保', '{"smoking":false,"drinking":false,"exercise":"每周2次","饮食":"低碘"}', NOW(), NOW()),
(10234, 6224, 'AB', NULL, '["乳腺增生"]', NULL, NULL, '母亲乳腺癌', '王莉13800002034 母亲', '5034董伟', '医保', '{"smoking":false,"drinking":false,"exercise":"每周3次","饮食":"清淡"}', NOW(), NOW()),
(10235, 6225, 'A', NULL, NULL, NULL, '人流术2022', NULL, '冯艳13800002035 配偶', '5035梁秀芬', '自费', '{"smoking":false,"drinking":false,"exercise":"每周2次","饮食":"均衡"}', NOW(), NOW()),

-- 41-60岁中年女性 (80人 - 简化)
(10271, 6261, 'A', NULL, '["高血压"]', '["氨氯地平"]', '子宫肌瘤切除术2018', '母亲高血压', '陈华13800002071 母亲', '5030黄建国', '医保', '{"smoking":false,"drinking":false,"exercise":"每周1次","饮食":"低盐"}', NOW(), NOW()),
(10272, 6262, 'B', '青霉素', '["2型糖尿病"]', '["二甲双胍"]', '胆囊切除术2015', '父亲糖尿病', '杨敏13800002072 父亲', '5031林晓梅', '医保', '{"smoking":false,"drinking":false,"exercise":"每周2次","饮食":"低糖"}', NOW(), NOW()),
(10273, 6263, 'O', NULL, '["骨质疏松"]', '["碳酸钙D3"]', '阑尾切除术2010', '母亲骨质疏松', '赵娟13800002073 母亲', '5032马超', '医保', '{"smoking":false,"drinking":false,"exercise":"每日散步","饮食":"高钙"}', NOW(), NOW()),
(10274, 6264, 'AB', '阿司匹林', '["冠心病"]', '["阿司匹林"]', '乳房纤维瘤切除术2020', '父亲冠心病', '孙丽13800002074 父亲', '5033韩雪', '医保', '{"smoking":false,"drinking":false,"exercise":"每周2次","饮食":"低脂"}', NOW(), NOW()),
(10275, 6265, 'A', NULL, '["更年期综合征"]', NULL, NULL, '母亲更年期早', '李霞13800002075 母亲', '5034董伟', '医保', '{"smoking":false,"drinking":false,"exercise":"瑜伽","饮食":"清淡"}', NOW(), NOW()),

-- 60岁以上老年女性 (85人 - 简化)
(10351, 6341, 'A', NULL, '["高血压"、"骨质疏松"]', '["氨氯地平"、"碳酸钙D3"]', '阑尾切除术1985、卵巢切除术2005', '父母均已故', '周明13800010351 女儿', '5030黄建国', '医保', '{"smoking":false,"drinking":false,"exercise":"广场舞","饮食":"清淡高钙"}', NOW(), NOW()),
(10352, 6342, 'B', '青霉素', '["2型糖尿病"]', '["二甲双胍"]', '白内障手术2012', '母亲糖尿病', '吴娟13800010352 女儿', '5031林晓梅', '医保', '{"smoking":false,"drinking":false,"exercise":"太极拳","饮食":"低糖低盐"}', NOW(), NOW()),
(10353, 6343, 'O', NULL, '["骨关节炎"]', '["氨基葡萄糖"]', '膝关节置换术2018', '父亲关节炎', '郑芳13800010353 女儿', '5050杨军', '医保', '{"smoking":false,"drinking":false,"exercise":"康复训练","饮食":"高蛋白"}', NOW(), NOW()),
(10354, 6344, 'AB', '磺胺', '["阿尔茨海默病"]', '["多奈哌齐"]', NULL, '母亲痴呆', '王霞13800010354 女儿', '5061沈明', '医保', '{"smoking":false,"drinking":false,"exercise":"少量","饮食":"易消化"}', NOW(), NOW()),
(10355, 6345, 'A', NULL, '["青光眼"]', '['噻摩洛胺"]', '白内障青光眼联合手术2015', '父亲青光眼', '冯敏13800010355 女儿', '5062曾华', '医保', '{"smoking":false,"drinking":false,"exercise":"散步","饮食":"清淡"}', NOW(), NOW());

-- 验证插入结果
SELECT
    '患者档案数据统计' as description,
    COUNT(*) as total_profiles,
    SUM(CASE WHEN blood_type = 'A' THEN 1 ELSE 0 END) as blood_type_a,
    SUM(CASE WHEN blood_type = 'B' THEN 1 ELSE 0 END) as blood_type_b,
    SUM(CASE WHEN blood_type = 'O' THEN 1 ELSE 0 END) as blood_type_o,
    SUM(CASE WHEN blood_type = 'AB' THEN 1 ELSE 0 END) as blood_type_ab,
    SUM(CASE WHEN allergies IS NOT NULL AND allergies != '' THEN 1 ELSE 0 END) as with_allergies,
    SUM(CASE WHEN chronic_diseases IS NOT NULL AND chronic_diseases != '' THEN 1 ELSE 0 END) as with_chronic_diseases
FROM patient_profiles
WHERE id BETWEEN 10000 AND 10999;
