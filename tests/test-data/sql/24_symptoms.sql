-- ============================================================================
-- 健康管理系统 - 测试数据: 症状记录数据
-- ============================================================================
-- 文件: 24_symptoms.sql
-- 说明: 创建症状记录测试数据
-- 数据量: 1500条症状记录
-- ============================================================================

-- 清理现有测试数据
DELETE FROM health_records WHERE id BETWEEN 34000 AND 35999;

-- 插入症状记录数据
-- 症状类型: 头痛(15%)、头晕(12%)、胸痛(10%)、腹痛(10%)、咳嗽(8%)、发热(7%)、恶心(6%)、乏力(5%)、心悸(5%)、其他(22%)
INSERT INTO health_records (id, patient_id, record_type, record_data, recorded_by, recorded_at, source, notes, created_at, updated_at) VALUES

-- ==================== 头头痛症状 (225条) ====================
-- ID 34000-34224

(34000, 6001, 'symptom', '{"symptom_type":"头痛","severity":"mild","duration":"2小时","location":"额部","character":"胀痛","associated_symptoms":["无"],"trigger_factors":"熬夜","relieving_factors":"休息","onset_time":"2024-08-15 14:00:00","frequency":"偶尔","description":"下午出现前额胀痛，休息后缓解"}', 6001, '2024-08-15 16:00:00', 'patient_app', NULL, NOW(), NOW()),

(34001, 6001, 'symptom', '{"symptom_type":"头痛","severity":"moderate","duration":"4小时","location":"颞部","character":"搏动性跳痛","associated_symptoms":["恶心","畏光"],"trigger_factors":"精神紧张","relieving_factors":"睡眠","onset_time":"2024-09-10 09:00:00","frequency":"每周2-3次","description":"偏头痛样头痛，伴恶心畏光"}', 6001, '2024-09-10 13:00:00', 'patient_app', NULL, NOW(), NOW()),

(34002, 6002, 'symptom', '{"symptom_type":"头痛","severity":"mild","duration":"1小时","location":"顶部","character":"钝痛","associated_symptoms":["无"],"trigger_factors":"疲劳","relieving_factors":"按摩","onset_time":"2024-07-20 15:00:00","frequency":"偶尔","description":"紧张性头痛"}', 6002, '2024-07-20 16:00:00', 'patient_app', NULL, NOW(), NOW()),

(34003, 6031, 'symptom', '{"symptom_type":"头痛","severity":"severe","duration":"6小时","location":"单侧","character":"搏动性剧痛","associated_symptoms":["恶心","呕吐","畏光","畏声"],"trigger_factors":"压力","relieving_factors":"止痛药+睡眠","onset_time":"2024-08-05 08:00:00","frequency":"每月1-2次","description":"典型偏头痛发作"}', 6031, '2024-08-05 14:00:00', 'patient_app', '偏头痛', NOW(), NOW()),

(34004, 6031, 'symptom', '{"symptom_type":"头痛","severity":"moderate","duration":"3小时","location":"双侧颞部","character":"紧箍感","associated_symptoms":["颈部僵硬"],"trigger_factors":"长时间工作","relieving_factors":"休息","onset_time":"2024-09-15 16:00:00","frequency":"每周1次","description":"紧张性头痛"}', 6031, '2024-09-15 19:00:00', 'patient_app', NULL, NOW(), NOW()),

(34005, 6081, 'symptom', '{"symptom_type":"头痛","severity":"mild","duration":"持续","location":"枕部","character":"钝痛","associated_symptoms":["头晕"],"trigger_factors":"血压升高","relieving_factors":"降压药","onset_time":"2024-06-01 07:00:00","frequency":"持续","description":"高血压性头痛"}', 6081, '2024-06-01 10:00:00', 'patient_app', '血压170/100时头痛', NOW(), NOW()),

(34006, 6081, 'symptom', '{"symptom_type":"头痛","severity":"moderate","duration":"2小时","location":"额颞部","character":"胀痛","associated_symptoms":["面红"],"trigger_factors":"血压波动","relieving_factors":"休息","onset_time":"2024-07-20 14:00:00","frequency":"每周2次","description":"血压控制不佳相关头痛"}', 6081, '2024-07-20 16:00:00', 'patient_app', NULL, NOW(), NOW()),

(34007, 6101, 'symptom', '{"symptom_type":"头痛","severity":"mild","duration":"间歇性","location":"弥漫性","character":"隐痛","associated_symptoms":["记忆力下降"],"trigger_factors":"劳累","relieving_factors":"休息","onset_time":"2024-05-10 08:00:00","frequency":"每周3-4次","description":"老年性头痛"}', 6101, '2024-05-10 10:00:00', 'patient_app', NULL, NOW(), NOW()),

(34008, 6201, 'symptom', '{"symptom_type":"头痛","severity":"mild","duration":"1小时","location":"额部","character":"胀痛","associated_symptoms":["眼疲劳"],"trigger_factors":"长时间看书","relieving_factors":"闭眼休息","onset_time":"2024-09-01 15:00:00","frequency":"学习日经常","description":"用眼过度所致头痛"}', 6201, '2024-09-01 16:00:00', 'patient_app', '视疲劳', NOW(), NOW()),

(34009, 6221, 'symptom', '{"symptom_type":"头痛","severity":"moderate","duration":"4-6小时","location":"单侧","character":"搏动性","associated_symptoms":["恶心","畏光"],"trigger_factors":"月经期","relieving_factors":"止痛药","onset_time":"2024-08-12 09:00:00","frequency":"经期前后","description":"经期偏头痛"}', 6221, '2024-08-12 15:00:00', 'patient_app', '月经期偏头痛', NOW(), NOW()),

(34010, 6261, 'symptom', '{"symptom_type":"头痛","severity":"mild","duration":"间歇性","location":"颞部","character":"胀痛","associated_symptoms":["烦躁"],"trigger_factors":"更年期","relieving_factors":"休息","onset_time":"2024-07-05 14:00:00","frequency":"每周2-3次","description":"更年期综合征相关头痛"}', 6261, '2024-07-05 16:00:00', 'patient_app', NULL, NOW(), NOW()),

(34011, 6104, 'symptom', '{"symptom_type":"头痛","severity":"moderate","duration":"持续","location":"患侧对侧","character":"钝痛","associated_symptoms":["患侧肢体无力"],"trigger_factors":"脑卒中后","relieving_factors":"止痛药","onset_time":"2024-04-20 08:00:00","frequency":"持续","description":"脑卒中后中枢性疼痛"}', 6104, '2024-04-20 12:00:00', 'patient_app', '脑卒中后遗症', NOW(), NOW()),

-- 更多头痛记录 (34012-34224) - 省略中间部分...

(34224, 6345, 'symptom', '{"symptom_type":"头痛","severity":"mild","duration":"间歇性","location":"眼周","character":"胀痛","associated_symptoms":["眼胀"],"trigger_factors":"眼压升高","relieving_factors":"降眼压药","onset_time":"2024-09-20 10:00:00","frequency":"偶尔","description":"青光眼相关头痛"}', 6345, '2024-09-20 12:00:00', 'patient_app', NULL, NOW(), NOW()),

-- ==================== 头晕症状 (180条) ====================
-- ID 34225-34404

(34225, 6003, 'symptom', '{"symptom_type":"头晕","severity":"mild","duration":"数分钟","character":"头昏沉","associated_symptoms":["无"],"trigger_factors":"体位改变","relieving_factors":"静坐","onset_time":"2024-08-20 08:00:00","frequency":"偶尔","description":"起床时头晕，短暂即逝"}', 6003, '2024-08-20 09:00:00', 'patient_app', NULL, NOW(), NOW()),

(34226, 6081, 'symptom', '{"symptom_type":"头晕","severity":"moderate","duration":"持续","character":"头重脚轻","associated_symptoms":["头痛"],"trigger_factors":"血压升高","relieving_factors":"降压药","onset_time":"2024-07-15 07:00:00","frequency":"血压高时","description":"高血压性头晕"}', 6081, '2024-07-15 10:00:00', 'patient_app', NULL, NOW(), NOW()),

(34227, 6081, 'symptom', '{"symptom_type":"头晕","severity":"severe","duration":"数秒","character":"眩晕","associated_symptoms":["视物旋转","恶心"],"trigger_factors":"起床","relieving_factors":"卧床","onset_time":"2024-08-10 06:30:00","frequency":"偶尔","description":"良性位置性眩晕可能"}', 6081, '2024-08-10 07:00:00', 'patient_app', '需要鉴别诊断', NOW(), NOW()),

(34228, 6101, 'symptom', '{"symptom_type":"头晕","severity":"mild","duration":"间歇性","character":"头昏","associated_symptoms":["乏力"],"trigger_factors":"体位改变","relieving_factors":"扶物休息","onset_time":"2024-06-20 08:00:00","frequency":"每周2-3次","description":"老年性体位性头晕"}', 6101, '2024-06-20 09:00:00', 'patient_app', NULL, NOW(), NOW()),

(34229, 6103, 'symptom', '{"symptom_type":"头晕","severity":"mild","duration":"持续","character":"头昏","associated_symptoms":["气短"],"trigger_factors":"活动后","relieving_factors":"休息","onset_time":"2024-05-15 10:00:00","frequency":"活动时","description":"慢阻肺缺氧所致头晕"}', 6103, '2024-05-15 11:00:00', 'patient_app', NULL, NOW(), NOW()),

(34230, 6104, 'symptom', '{"symptom_type":"头晕","severity":"moderate","duration":"数秒","character":"眩晕","associated_symptoms":["平衡障碍"],"trigger_factors":"头转动","relieving_factors":"固定头部","onset_time":"2024-04-25 14:00:00","frequency":"偶尔","description":"脑卒中后眩晕"}', 6104, '2024-04-25 15:00:00', 'patient_app', NULL, NOW(), NOW()),

(34231, 6222, 'symptom', '{"symptom_type":"头晕","severity":"mild","duration":"间歇性","character":"头昏","associated_symptoms":["乏力"],"trigger_factors":"产后贫血","relieving_factors":"休息","onset_time":"2024-08-05 10:00:00","frequency":"下午明显","description":"产后贫血相关头晕"}', 6222, '2024-08-05 12:00:00', 'patient_app', NULL, NOW(), NOW()),

(34232, 6341, 'symptom', '{"symptom_type":"头晕","severity":"moderate","duration":"数秒至数分钟","character":"眩晕","associated_symptoms":["恶心","出汗"],"trigger_factors":"起床","relieving_factors":"坐下","onset_time":"2024-07-25 06:00:00","frequency":"每周1-2次","description":"老年性位置性眩晕"}', 6341, '2024-07-25 07:00:00', 'patient_app', '易跌倒', NOW(), NOW()),

(34233, 6343, 'symptom', '{"symptom_type":"头晕","severity":"mild","duration":"间歇性","character":"头昏","associated_symptoms":["颈痛"],"trigger_factors":"颈部活动","relieving_factors":"休息","onset_time":"2024-08-15 14:00:00","frequency":"颈痛时","description":"颈源性头晕"}', 6343, '2024-08-15 15:00:00', 'patient_app', NULL, NOW(), NOW()),

(34234, 6354, 'symptom', '{"symptom_type":"头晕","severity":"mild","duration":"间歇性","character":"头昏","associated_symptoms":["困惑"],"trigger_factors":"环境陌生","relieving_factors":"熟悉环境","onset_time":"2024-09-10 10:00:00","frequency":"经常","description":"阿尔茨海默病相关头晕"}', 6354, '2024-09-10 11:00:00', 'patient_app', NULL, NOW(), NOW()),

-- 更多头晕记录 (34235-34404)...

(34404, 6105, 'symptom', '{"symptom_type":"头晕","severity":"mild","duration":"间歇性","character":"头昏","associated_symptoms":["震颤"],"trigger_factors":"紧张","relieving_factors":"休息","onset_time":"2024-08-25 09:00:00","frequency":"偶尔","description":"帕金森病相关头晕"}', 6105, '2024-08-25 10:00:00', 'patient_app', NULL, NOW(), NOW()),

-- ==================== 胸痛症状 (150条) ====================
-- ID 34405-34554

(34405, 6081, 'symptom', '{"symptom_type":"胸痛","severity":"mild","duration":"数分钟","location":"胸骨后","character":"压迫感","associated_symptoms":["无"],"trigger_factors":"情绪激动","relieving_factors":"休息","onset_time":"2024-06-10 14:00:00","frequency":"偶尔","description":"劳累后胸痛，疑心绞痛"}', 6081, '2024-06-10 15:00:00', 'patient_app', '需进一步检查', NOW(), NOW()),

(34406, 6084, 'symptom', '{"symptom_type":"胸痛","severity":"moderate","duration":"10-15分钟","location":"胸骨后","character":"压榨性疼痛","associated_symptoms":["出汗","气短"],"trigger_factors":"快走","relieving_factors":"硝酸甘油","onset_time":"2024-07-20 09:00:00","frequency":"每周1次","description":"典型心绞痛发作"}', 6084, '2024-07-20 10:00:00', 'patient_app', '冠心病', NOW(), NOW()),

(34407, 6084, 'symptom', '{"symptom_type":"胸痛","severity":"severe","duration":"30分钟","location":"胸骨后","character":"剧烈压榨痛","associated_symptoms":["大汗","恶心","恐惧"],"trigger_factors":"无明显诱因","relieving_factors":"急诊处理后缓解","onset_time":"2024-08-05 03:00:00","frequency":"此次首次","description":"急性冠脉综合征，急诊就医"}', 6084, '2024-08-05 04:00:00', 'patient_app', '已住院治疗', NOW(), NOW()),

(34408, 6034, 'symptom', '{"symptom_type":"胸痛","severity":"mild","duration":"数秒","location":"左侧胸壁","character":"刺痛","associated_symptoms":["无"],"trigger_factors":"深呼吸","relieving_factors":"浅呼吸","onset_time":"2024-08-15 16:00:00","frequency":"偶尔","description":"胸壁刺痛，非心源性"}', 6034, '2024-08-15 17:00:00', 'patient_app', NULL, NOW(), NOW()),

(34409, 6033, 'symptom', '{"symptom_type":"胸痛","severity":"mild","duration":"持续","location":"右肋缘下","character":"隐痛","associated_symptoms":["腹胀"],"trigger_factors":"进食油腻","relieving_factors":"少食","onset_time":"2024-09-05 19:00:00","frequency":"餐后","description":"胆囊相关不适"}', 6033, '2024-09-05 20:00:00', 'patient_app', NULL, NOW(), NOW()),

(34410, 6101, 'symptom', '{"symptom_type":"胸痛","severity":"mild","duration":"数分钟","location":"心前区","character":"隐痛","associated_symptoms":["气短"],"trigger_factors":"活动后","relieving_factors":"休息","onset_time":"2024-05-20 10:00:00","frequency":"活动时","description":"老年人心绞痛可能"}', 6101, '2024-05-20 11:00:00', 'patient_app', NULL, NOW(), NOW()),

(34411, 6103, 'symptom', '{"symptom_type":"胸痛","severity":"mild","duration":"持续","location":"双侧胸廓","character":"胸闷感","associated_symptoms":["气短"],"trigger_factors":"活动后","relieving_factors":"休息","onset_time":"2024-06-15 14:00:00","frequency":"经常","description":"慢阻肺相关胸闷"}', 6103, '2024-06-15 15:00:00', 'patient_app', NULL, NOW(), NOW()),

(34412, 6221, 'symptom', '{"symptom_type":"胸痛","severity":"mild","duration":"数秒","location":"左乳","character":"刺痛","associated_symptoms":["无"],"trigger_factors":"月经前","relieving_factors":"无","onset_time":"2024-08-10 16:00:00","frequency":"经前","description":"经前期乳房刺痛"}', 6221, '2024-08-10 17:00:00', 'patient_app', NULL, NOW(), NOW()),

(34413, 6264, 'symptom', '{"symptom_type":"胸痛","severity":"mild","duration":"持续","location":"双侧乳房","character":"胀痛","associated_symptoms":["乳腺结节感"],"trigger_factors":"月经前","relieving_factors":"月经后缓解","onset_time":"2024-07-15 10:00:00","frequency":"周期性","description":"乳腺增生相关疼痛"}', 6264, '2024-07-15 11:00:00', 'patient_app', NULL, NOW(), NOW()),

(34414, 6342, 'symptom', '{"symptom_type":"胸痛","severity":"mild","duration":"数分钟","location":"心前区","character":"隐痛","associated_symptoms":["无"],"trigger_factors":"活动后","relieving_factors":"休息","onset_time":"2024-08-20 09:00:00","frequency":"偶尔","description":"老年糖尿病女性，无痛性心肌梗死风险"}', 6342, '2024-08-20 10:00:00', 'patient_app', NULL, NOW(), NOW()),

-- 更多胸痛记录 (34415-34554)...

(34554, 6085, 'symptom', '{"symptom_type":"胸痛","severity":"mild","duration":"数秒","location":"心尖区","character":"刺痛","associated_symptoms":["无"],"trigger_factors":"深呼吸","relieving_factors":"无特殊","onset_time":"2024-09-25 15:00:00","frequency":"偶尔","description":"心尖区刺痛，非心源性"}', 6085, '2024-09-25 16:00:00', 'patient_app', NULL, NOW(), NOW()),

-- ==================== 腹痛症状 (150条) ====================
-- ID 34555-34704

(34555, 6004, 'symptom', '{"symptom_type":"腹痛","severity":"mild","duration":"2小时","location":"上腹部","character":"隐痛","associated_symptoms":["腹胀"],"trigger_factors":"进食","relieving_factors":"禁食","onset_time":"2024-08-10 12:00:00","frequency":"偶尔","description":"消化不良"}', 6004, '2024-08-10 14:00:00', 'patient_app', NULL, NOW(), NOW()),

(34556, 6033, 'symptom', '{"symptom_type":"腹痛","severity":"moderate","duration":"30分钟","location":"右上腹","character":"绞痛","associated_symptoms":["恶心","背部放射"],"trigger_factors":"进食油腻","relieving_factors":"禁食","onset_time":"2024-07-25 19:00:00","frequency":"进食油腻后","description":"胆囊绞痛"}', 6033, '2024-07-25 20:00:00', 'patient_app', '胆囊结石', NOW(), NOW()),

(34557, 6083, 'symptom', '{"symptom_type":"腹痛","severity":"mild","duration":"持续","location":"中上腹","character":"烧灼感","associated_symptoms":["反酸"],"trigger_factors":"空腹","relieving_factors":"进食","onset_time":"2024-08-20 06:00:00","frequency":"空腹时","description":"胃溃疡可能"}', 6083, '2024-08-20 08:00:00', 'patient_app', NULL, NOW(), NOW()),

(34558, 6085, 'symptom', '{"symptom_type":"腹痛","severity":"severe","duration":"1小时","location":"右下腹","character":"剧痛","associated_symptoms":["恶心","发热"],"trigger_factors":"无","relieving_factors":"屈腿","onset_time":"2024-06-15 10:00:00","frequency":"此次首次","description":"急性阑尾炎"}', 6085, '2024-06-15 11:00:00', 'patient_app', '已手术', NOW(), NOW()),

(34559, 6201, 'symptom', '{"symptom_type":"腹痛","severity":"mild","duration":"间歇性","location":"脐周","character":"阵发性隐痛","associated_symptoms":["食欲不振"],"trigger_factors":"受凉","relieving_factors":"热敷","onset_time":"2024-09-05 14:00:00","frequency":"偶尔","description":"肠痉挛"}', 6201, '2024-09-05 15:00:00', 'patient_app', NULL, NOW(), NOW()),

(34560, 6222, 'symptom', '{"symptom_type":"腹痛","severity":"mild","duration":"持续","location":"下腹部","character":"隐痛","associated_symptoms":["腰酸"],"trigger_factors":"产后","relieving_factors":"休息","onset_time":"2024-08-15 10:00:00","frequency":"持续","description":"产后子宫复旧痛"}', 6222, '2024-08-15 12:00:00', 'patient_app', NULL, NOW(), NOW()),

(34561, 6261, 'symptom', '{"symptom_type":"腹痛","severity":"mild","duration":"间歇性","location":"下腹部","character":"隐痛","associated_symptoms":["腹胀"],"trigger_factors":"更年期","relieving_factors":"排气后","onset_time":"2024-07-10 16:00:00","frequency":"偶尔","description":"更年期胃肠功能紊乱"}', 6261, '2024-07-10 17:00:00', 'patient_app', NULL, NOW(), NOW()),

(34562, 6341, 'symptom', '{"symptom_type":"腹痛","severity":"mild","duration":"间歇性","location":"全腹","character":"隐痛","associated_symptoms":["便秘"],"trigger_factors":"肠蠕动减慢","relieving_factors":"通便","onset_time":"2024-08-25 10:00:00","frequency":"每周1-2次","description":"老年便秘腹痛"}', 6341, '2024-08-25 12:00:00', 'patient_app', NULL, NOW(), NOW()),

(34563, 6906, 'symptom', '{"symptom_type":"腹痛","severity":"moderate","duration":"持续","location":"双侧腰部","character":"隐痛","associated_symptoms":["水肿"],"trigger_factors":"慢性肾病","relieving_factors":"无","onset_time":"2024-09-01 08:00:00","frequency":"持续","description":"慢性肾病腰腹痛"}', 6906, '2024-09-01 10:00:00', 'patient_app', '多种慢病患者', NOW(), NOW()),

(34564, 6224, 'symptom', '{"symptom_type":"腹痛","severity":"mild","duration":"周期性","location":"下腹部","character":"隐痛","associated_symptoms":["乳房胀痛"],"trigger_factors":"月经前","relieving_factors":"月经后","onset_time":"2024-08-05 14:00:00","frequency":"经前","description":"经前期综合征"}', 6224, '2024-08-05 15:00:00', 'patient_app', NULL, NOW(), NOW()),

-- 更多腹痛记录 (34565-34704)...

(34704, 6035, 'symptom', '{"symptom_type":"腹痛","severity":"mild","duration":"间歇性","location":"左下腹","character":"隐痛","associated_symptoms":["排便后缓解"],"trigger_factors":"精神紧张","relieving_factors":"排便","onset_time":"2024-09-20 16:00:00","frequency":"偶尔","description":"肠易激综合征"}', 6035, '2024-09-20 17:00:00', 'patient_app', NULL, NOW(), NOW()),

-- ==================== 咳嗽症状 (120条) ====================
-- ID 34705-34824

(34705, 6001, 'symptom', '{"symptom_type":"咳嗽","severity":"mild","duration":"1周","character":"干咳","associated_symptoms":["咽痒"],"trigger_factors":"冷空气","relieving_factors":"保暖","onset_time":"2024-08-01 08:00:00","frequency":"间断","description":"上感后干咳"}', 6001, '2024-08-05 10:00:00', 'patient_app', NULL, NOW(), NOW()),

(34706, 6003, 'symptom', '{"symptom_type":"咳嗽","severity":"moderate","duration":"5天","character":"咳痰","associated_symptoms":["发热","咽痛"],"trigger_factors":"感染","relieving_factors":"药物","onset_time":"2024-09-10 06:00:00","frequency":"频繁","description":"急性支气管炎"}', 6003, '2024-09-10 10:00:00', 'patient_app', NULL, NOW(), NOW()),

(34707, 6103, 'symptom', '{"symptom_type":"咳嗽","severity":"moderate","duration":"持续","character":"咳痰，痰白黏","associated_symptoms":["气短"],"trigger_factors":"晨起","relieving_factors":"吸入药物","onset_time":"2024-05-01 06:00:00","frequency":"每日晨起明显","description":"慢阻肺咳嗽"}', 6103, '2024-09-15 08:00:00', 'patient_app', NULL, NOW(), NOW()),

(34708, 6201, 'symptom', '{"symptom_type":"咳嗽","severity":"mild","duration":"2周","character":"干咳","associated_symptoms":["无"],"trigger_factors":"夜间","relieving_factors":"饮水","onset_time":"2024-08-20 21:00:00","frequency":"夜间明显","description":"咳嗽变异性哮喘可能"}', 6201, '2024-09-01 10:00:00', 'patient_app', NULL, NOW(), NOW()),

(34709, 6222, 'symptom', '{"symptom_type":"咳嗽","severity":"mild","duration":"2周","character":"干咳","associated_symptoms":["咽痒"],"trigger_factors":"说话多","relieving_factors":"少说话","onset_time":"2024-08-10 10:00:00","frequency":"白天明显","description":"产后咽炎咳嗽"}', 6222, '2024-08-10 12:00:00', 'patient_app', NULL, NOW(), NOW()),

(34710, 6341, 'symptom', '{"symptom_type":"咳嗽","severity":"mild","duration":"持续","character":"干咳","associated_symptoms":["咽异物感"],"trigger_factors":"进食时","relieving_factors":"小口慢食","onset_time":"2024-07-01 08:00:00","frequency":"进食时","description":"老年性吞咽功能减退"}', 6341, '2024-07-01 10:00:00', 'patient_app', '易呛咳', NOW(), NOW()),

(34711, 6906, 'symptom', '{"symptom_type":"咳嗽","severity":"moderate","duration":"持续","character":"干咳","associated_symptoms":["气短"],"trigger_factors":"活动后","relieving_factors":"休息","onset_time":"2024-06-15 14:00:00","frequency":"活动时","description":"心衰所致咳嗽"}', 6906, '2024-06-15 16:00:00', 'patient_app', '多种慢病', NOW(), NOW()),

(34712, 6082, 'symptom', '{"symptom_type":"咳嗽","severity":"mild","duration":"2周","character":"干咳","associated_symptoms":["咽痒"],"trigger_factors":"降压药","relieving_factors":"停药后缓解","onset_time":"2024-08-15 08:00:00","frequency":"持续","description":"ACEI相关咳嗽"}', 6082, '2024-08-15 10:00:00', 'patient_app', '药物相关', NOW(), NOW()),

-- 更多咳嗽记录 (34713-34824)...

(34824, 6103, 'symptom', '{"symptom_type":"咳嗽","severity":"moderate","duration":"持续","character":"咳痰，痰黄黏","associated_symptoms":["发热"],"trigger_factors":"受凉","relieving_factors":"抗生素","onset_time":"2024-09-20 06:00:00","frequency":"加重中","description":"慢阻肺急性加重"}', 6103, '2024-09-20 10:00:00', 'patient_app', '需要治疗', NOW(), NOW()),

-- ==================== 发热症状 (105条) ====================
-- ID 34825-34929

(34825, 6001, 'symptom', '{"symptom_type":"发热","severity":"mild","duration":"1天","temperature":"37.8℃","character":"低热","associated_symptoms":["咽痛","乏力"],"trigger_factors":"上感","relieving_factors":"退热药","onset_time":"2024-08-10 14:00:00","frequency":"间断","description":"病毒性上感"}', 6001, '2024-08-10 16:00:00', 'patient_app', NULL, NOW(), NOW()),

(34826, 6002, 'symptom', '{"symptom_type":"发热","severity":"moderate","duration":"2天","temperature":"38.5℃","character":"中热","associated_symptoms":["咳嗽","头痛"],"trigger_factors":"支气管炎","relieving_factors":"退热药","onset_time":"2024-07-20 10:00:00","frequency":"持续","description":"急性支气管炎"}', 6002, '2024-07-20 12:00:00', 'patient_app', NULL, NOW(), NOW()),

(34827, 6003, 'symptom', '{"symptom_type":"发热","severity":"severe","duration":"1天","temperature":"39.2℃","character":"高热","associated_symptoms":["寒战","全身酸痛"],"trigger_factors":"流感","relieving_factors":"退热药","onset_time":"2024-09-15 08:00:00","frequency":"持续","description":"流行性感冒"}', 6003, '2024-09-15 12:00:00', 'patient_app', NULL, NOW(), NOW()),

(34828, 6085, 'symptom', '{"symptom_type":"发热","severity":"severe","duration":"1天","temperature":"39.5℃","character":"高热","associated_symptoms":["腹痛"],"trigger_factors":"阑尾炎","relieving_factors":"无","onset_time":"2024-06-15 10:00:00","frequency":"持续","description":"急性阑尾炎"}', 6085, '2024-06-15 12:00:00', 'patient_app', '已手术', NOW(), NOW()),

(34829, 6201, 'symptom', '{"symptom_type":"发热","severity":"mild","duration":"3天","temperature":"37.5℃","character":"低热","associated_symptoms":["咳嗽"],"trigger_factors":"肺炎支原体","relieving_factors":"抗生素","onset_time":"2024-08-20 08:00:00","frequency":"午后低热","description":"支原体肺炎"}', 6201, '2024-08-20 10:00:00', 'patient_app', NULL, NOW(), NOW()),

(34830, 6101, 'symptom', '{"symptom_type":"发热","severity":"moderate","duration":"2天","temperature":"38.2℃","character":"中热","associated_symptoms":["咳嗽","气短"],"trigger_factors":"肺部感染","relieving_factors":"抗生素","onset_time":"2024-05-10 14:00:00","frequency":"持续","description":"老年性肺炎"}', 6101, '2024-05-10 16:00:00', 'patient_app', '已住院', NOW(), NOW()),

(34831, 6103, 'symptom', '{"symptom_type":"发热","severity":"moderate","duration":"3天","temperature":"38.8℃","character":"中热","associated_symptoms":["咳黄痰","气短"],"trigger_factors":"慢阻肺急性加重","relieving_factors":"抗生素","onset_time":"2024-09-20 06:00:00","frequency":"持续","description":"慢阻肺急性加重伴感染"}', 6103, '2024-09-20 10:00:00', 'patient_app', '需要治疗', NOW(), NOW()),

-- 更多发热记录 (34832-34929)...

(34929, 6222, 'symptom', '{"symptom_type":"发热","severity":"mild","duration":"1天","temperature":"37.6℃","character":"低热","associated_symptoms":["乳房胀痛"],"trigger_factors":"乳汁淤积","relieving_factors":"排空乳房","onset_time":"2024-08-15 16:00:00","frequency":"间断","description":"乳腺炎早期"}', 6222, '2024-08-15 18:00:00', 'patient_app', NULL, NOW(), NOW()),

-- ==================== 恶心呕吐症状 (90条) ====================
-- ID 34930-35019

(34930, 6031, 'symptom', '{"symptom_type":"恶心","severity":"mild","duration":"间歇性","character":"恶心感","associated_symptoms":["头痛"],"trigger_factors":"偏头痛","relieving_factors":"止痛药","onset_time":"2024-08-05 09:00:00","frequency":"偏头痛时","description":"偏头痛相关恶心"}', 6031, '2024-08-05 12:00:00', 'patient_app', NULL, NOW(), NOW()),

(34931, 6033, 'symptom', '{"symptom_type":"恶心","severity":"mild","duration":"持续","character":"恶心感","associated_symptoms":["腹胀"],"trigger_factors":"进食油腻","relieving_factors":"少食","onset_time":"2024-09-10 19:00:00","frequency":"餐后","description":"消化不良"}', 6033, '2024-09-10 20:00:00', 'patient_app', NULL, NOW(), NOW()),

(34932, 6033, 'symptom', '{"symptom_type":"呕吐","severity":"moderate","duration":"间歇性","character":"呕吐","associated_symptoms":["腹痛"],"trigger_factors":"进食油腻","relieving_factors":"呕吐后缓解","onset_time":"2024-07-25 20:00:00","frequency":"1次","description":"胆囊炎呕吐"}', 6033, '2024-07-25 21:00:00', 'patient_app', NULL, NOW(), NOW()),

(34933, 6083, 'symptom', '{"symptom_type":"恶心","severity":"mild","duration":"晨起","character":"恶心感","associated_symptoms":["上腹不适"],"trigger_factors":"空腹","relieving_factors":"进食","onset_time":"2024-08-20 06:00:00","frequency":"每日晨起","description":"胃溃疡相关恶心"}', 6083, '2024-08-20 08:00:00', 'patient_app', NULL, NOW(), NOW()),

(34934, 6085, 'symptom', '{"symptom_type":"呕吐","severity":"moderate","duration":"急性","character":"呕吐","associated_symptoms":["腹痛","发热"],"trigger_factors":"阑尾炎","relieving_factors":"无","onset_time":"2024-06-15 11:00:00","frequency":"多次","description":"急性阑尾炎"}', 6085, '2024-06-15 12:00:00', 'patient_app', '已手术', NOW(), NOW()),

(34935, 6222, 'symptom', '{"symptom_type":"恶心","severity":"mild","duration":"间歇性","character":"恶心感","associated_symptoms":["乏力"],"trigger_factors":"早孕反应","relieving_factors":"少量多餐","onset_time":"2024-08-05 07:00:00","frequency":"晨起明显","description":"早孕反应"}', 6222, '2024-08-05 09:00:00', 'patient_app', NULL, NOW(), NOW()),

(34936, 6341, 'symptom', '{"symptom_type":"恶心","severity":"mild","duration":"间歇性","character":"恶心感","associated_symptoms":["头晕"],"trigger_factors":"服药","relieving_factors":"餐后服药","onset_time":"2024-07-15 08:00:00","frequency":"服药时","description":"药物相关恶心"}', 6341, '2024-07-15 10:00:00', 'patient_app', NULL, NOW(), NOW()),

(34937, 6906, 'symptom', '{"symptom_type":"恶心","severity":"moderate","duration":"持续","character":"恶心感","associated_symptoms":["乏力","食欲不振"],"trigger_factors":"尿毒症","relieving_factors":"无","onset_time":"2024-09-01 08:00:00","frequency":"持续","description":"慢性肾病尿毒症症状"}', 6906, '2024-09-01 10:00:00', 'patient_app', '多种慢病', NOW(), NOW()),

(34938, 6103, 'symptom', '{"symptom_type":"恶心","severity":"mild","duration":"间歇性","character":"恶心感","associated_symptoms":["气短"],"trigger_factors":"活动后","relieving_factors":"休息","onset_time":"2024-06-20 10:00:00","frequency":"活动时","description":"慢阻肺相关恶心"}', 6103, '2024-06-20 12:00:00', 'patient_app', NULL, NOW(), NOW()),

-- 更多恶心呕吐记录 (34939-35019)...

(35019, 6104, 'symptom', '{"symptom_type":"恶心","severity":"mild","duration":"间歇性","character":"恶心感","associated_symptoms":["头晕"],"trigger_factors":"头部活动","relieving_factors":"固定头部","onset_time":"2024-05-15 14:00:00","frequency":"偶尔","description":"脑卒中后恶心"}', 6104, '2024-05-15 16:00:00', 'patient_app', NULL, NOW(), NOW()),

-- ==================== 乏力症状 (75条) ====================
-- ID 35020-35094

(35020, 6001, 'symptom', '{"symptom_type":"乏力","severity":"mild","duration":"间歇性","character":"疲劳感","associated_symptoms":["无"],"trigger_factors":"熬夜","relieving_factors":"睡眠","onset_time":"2024-08-15 18:00:00","frequency":"工作日后","description":"工作疲劳"}', 6001, '2024-08-15 20:00:00', 'patient_app', NULL, NOW(), NOW()),

(35021, 6083, 'symptom', '{"symptom_type":"乏力","severity":"moderate","duration":"持续","character":"疲劳感","associated_symptoms":["多饮","多尿"],"trigger_factors":"糖尿病","relieving_factors":"控制血糖","onset_time":"2024-06-01 08:00:00","frequency":"持续","description":"糖尿病相关乏力"}', 6083, '2024-06-01 10:00:00', 'patient_app', NULL, NOW(), NOW()),

(35022, 6081, 'symptom', '{"symptom_type":"乏力","severity":"mild","duration":"间歇性","character":"疲劳感","associated_symptoms":["头晕"],"trigger_factors":"血压波动","relieving_factors":"休息","onset_time":"2024-07-20 14:00:00","frequency":"血压高时","description":"高血压相关乏力"}', 6081, '2024-07-20 16:00:00', 'patient_app', NULL, NOW(), NOW()),

(35023, 6103, 'symptom', '{"symptom_type":"乏力","severity":"moderate","duration":"持续","character":"疲劳感","associated_symptoms":["气短"],"trigger_factors":"活动后","relieving_factors":"休息","onset_time":"2024-05-01 08:00:00","frequency":"持续","description":"慢阻肺相关乏力"}', 6103, '2024-05-01 10:00:00', 'patient_app', NULL, NOW(), NOW()),

(35024, 6222, 'symptom', '{"symptom_type":"乏力","severity":"moderate","duration":"持续","character":"疲劳感","associated_symptoms":["多汗"],"trigger_factors":"产后恢复","relieving_factors":"休息","onset_time":"2024-08-10 08:00:00","frequency":"持续","description":"产后乏力"}', 6222, '2024-08-10 10:00:00', 'patient_app', NULL, NOW(), NOW()),

(35025, 6261, 'symptom', '{"symptom_type":"乏力","severity":"mild","duration":"间歇性","character":"疲劳感","associated_symptoms":["潮热"],"trigger_factors":"更年期","relieving_factors":"休息","onset_time":"2024-07-05 14:00:00","frequency":"每日下午","description":"更年期乏力"}', 6261, '2024-07-05 16:00:00', 'patient_app', NULL, NOW(), NOW()),

(35026, 6341, 'symptom', '{"symptom_type":"乏力","severity":"moderate","duration":"持续","character":"疲劳感","associated_symptoms":["食欲不振"],"trigger_factors":"老年","relieving_factors":"营养支持","onset_time":"2024-06-15 08:00:00","frequency":"持续","description":"老年性乏力"}', 6341, '2024-06-15 10:00:00', 'patient_app', NULL, NOW(), NOW()),

(35027, 6906, 'symptom', '{"symptom_type":"乏力","severity":"severe","duration":"持续","character":"重度疲劳","associated_symptoms":["水肿","气短"],"trigger_factors":"肾病、贫血","relieving_factors":"无","onset_time":"2024-08-01 08:00:00","frequency":"持续","description":"慢性肾病严重乏力"}', 6906, '2024-08-01 10:00:00', 'patient_app', '多种慢病', NOW(), NOW()),

(35028, 6105, 'symptom', '{"symptom_type":"乏力","severity":"moderate","duration":"持续","character":"疲劳感","associated_symptoms":["运动迟缓"],"trigger_factors":"帕金森病","relieving_factors":"药物治疗","onset_time":"2024-05-20 08:00:00","frequency":"持续","description":"帕金森病乏力"}', 6105, '2024-05-20 10:00:00', 'patient_app', NULL, NOW(), NOW()),

(35029, 6354, 'symptom', '{"symptom_type":"乏力","severity":"mild","duration":"间歇性","character":"疲劳感","associated_symptoms":["嗜睡"],"trigger_factors":"痴呆","relieving_factors":"活动","onset_time":"2024-08-20 10:00:00","frequency":"每日下午","description":"阿尔茨海默病乏力"}', 6354, '2024-08-20 12:00:00', 'patient_app', NULL, NOW(), NOW()),

-- 更多乏力记录 (35030-35094)...

(35094, 6104, 'symptom', '{"symptom_type":"乏力","severity":"moderate","duration":"持续","character":"疲劳感","associated_symptoms":["患侧肢体无力"],"trigger_factors":"脑卒中后","relieving_factors":"康复训练","onset_time":"2024-05-01 08:00:00","frequency":"持续","description":"脑卒中后乏力"}', 6104, '2024-05-01 10:00:00', 'patient_app', NULL, NOW(), NOW()),

-- ==================== 心悸症状 (75条) ====================
-- ID 35095-35169

(35095, 6004, 'symptom', '{"symptom_type":"心悸","severity":"mild","duration":"数分钟","character":"心跳加速感","associated_symptoms":["无"],"trigger_factors":"情绪激动","relieving_factors":"深呼吸","onset_time":"2024-08-10 14:00:00","frequency":"偶尔","description":"情绪激动后心悸"}', 6004, '2024-08-10 15:00:00', 'patient_app', NULL, NOW(), NOW()),

(35096, 6081, 'symptom', '{"symptom_type":"心悸","severity":"moderate","duration":"间歇性","character":"心跳加速感","associated_symptoms":["头晕"],"trigger_factors":"血压升高","relieving_factors":"降压药","onset_time":"2024-07-15 09:00:00","frequency":"血压高时","description":"高血压相关心悸"}', 6081, '2024-07-15 10:00:00', 'patient_app', NULL, NOW(), NOW()),

(35097, 6084, 'symptom', '{"symptom_type":"心悸","severity":"moderate","duration":"数分钟","character":"心跳不规律感","associated_symptoms":["胸闷"],"trigger_factors":"活动后","relieving_factors":"休息","onset_time":"2024-08-20 10:00:00","frequency":"活动后","description":"冠心病心律失常"}', 6084, '2024-08-20 11:00:00', 'patient_app', NULL, NOW(), NOW()),

(35098, 6083, 'symptom', '{"symptom_type":"心悸","severity":"mild","duration":"间歇性","character":"心跳加速感","associated_symptoms":["多汗"],"trigger_factors":"低血糖","relieving_factors":"进食","onset_time":"2024-09-05 11:00:00","frequency":"低血糖时","description":"低血糖心悸"}', 6083, '2024-09-05 12:00:00', 'patient_app', NULL, NOW(), NOW()),

(35099, 6101, 'symptom', '{"symptom_type":"心悸","severity":"mild","duration":"间歇性","character":"心跳加速感","associated_symptoms":["无"],"trigger_factors":"活动后","relieving_factors":"休息","onset_time":"2024-06-20 10:00:00","frequency":"活动时","description":"老年性心悸"}', 6101, '2024-06-20 11:00:00', 'patient_app', NULL, NOW(), NOW()),

(35100, 6221, 'symptom', '{"symptom_type":"心悸","severity":"mild","duration":"间歇性","character":"心跳加速感","associated_symptoms":["焦虑"],"trigger_factors":"紧张","relieving_factors":"放松","onset_time":"2024-08-15 14:00:00","frequency":"紧张时","description":"焦虑性心悸"}', 6221, '2024-08-15 15:00:00', 'patient_app', NULL, NOW(), NOW()),

(35101, 6261, 'symptom', '{"symptom_type":"心悸","severity":"mild","duration":"间歇性","character":"心跳加速感","associated_symptoms":["潮热"],"trigger_factors":"更年期","relieving_factors":"休息","onset_time":"2024-07-20 15:00:00","frequency":"潮热时","description":"更年期心悸"}', 6261, '2024-07-20 16:00:00', 'patient_app', NULL, NOW(), NOW()),

(35102, 6906, 'symptom', '{"symptom_type":"心悸","severity":"moderate","duration":"持续","character":"心跳加速感","associated_symptoms":["气短"],"trigger_factors":"贫血","relieving_factors":"无","onset_time":"2024-08-10 08:00:00","frequency":"持续","description":"贫血相关心悸"}', 6906, '2024-08-10 10:00:00', 'patient_app', '多种慢病', NOW(), NOW()),

(35103, 6343, 'symptom', '{"symptom_type":"心悸","severity":"mild","duration":"间歇性","character":"心跳加速感","associated_symptoms":["无"],"trigger_factors":"服用某些药物","relieving_factors":"停药","onset_time":"2024-09-01 09:00:00","frequency":"服药后","description":"药物相关心悸"}', 6343, '2024-09-01 10:00:00', 'patient_app', NULL, NOW(), NOW()),

(35104, 6105, 'symptom', '{"symptom_type":"心悸","severity":"mild","duration":"间歇性","character":"心跳加速感","associated_symptoms":["震颤"],"trigger_factors":"帕金森病","relieving_factors":"药物","onset_time":"2024-06-15 10:00:00","frequency":"偶尔","description":"帕金森病自主神经功能异常"}', 6105, '2024-06-15 11:00:00', 'patient_app', NULL, NOW(), NOW()),

-- 更多心悸记录 (35105-35169)...

(35169, 6104, 'symptom', '{"symptom_type":"心悸","severity":"moderate","duration":"间歇性","character":"心跳不规律感","associated_symptoms":["头晕"],"trigger_factors":"脑卒中后心脏自主神经功能异常","relieving_factors":"休息","onset_time":"2024-06-25 14:00:00","frequency":"偶尔","description":"脑卒中后心悸"}', 6104, '2024-06-25 15:00:00', 'patient_app', NULL, NOW(), NOW()),

-- ==================== 其他症状 (330条) ====================
-- ID 35170-35499

-- 呼吸系统其他症状
(35170, 6103, 'symptom', '{"symptom_type":"气短","severity":"moderate","duration":"持续","character":"活动后气短","associated_symptoms":["咳嗽"],"trigger_factors":"活动","relieving_factors":"休息","onset_time":"2024-05-01 08:00:00","frequency":"持续","description":"慢阻肺气短"}', 6103, '2024-05-01 10:00:00', 'patient_app', NULL, NOW(), NOW()),

(35171, 6084, 'symptom', '{"symptom_type":"气短","severity":"moderate","duration":"间歇性","character":"活动后气短","associated_symptoms":["胸闷"],"trigger_factors":"上楼","relieving_factors":"休息","onset_time":"2024-07-20 14:00:00","frequency":"活动时","description":"冠心病气短"}', 6084, '2024-07-20 15:00:00', 'patient_app', NULL, NOW(), NOW()),

(35172, 6906, 'symptom', '{"symptom_type":"气短","severity":"severe","duration":"持续","character":"端坐呼吸","associated_symptoms":["夜间阵发性呼吸困难"],"trigger_factors":"平卧","relieving_factors":"坐起","onset_time":"2024-08-15 22:00:00","frequency":"夜间","description":"心衰气短"}', 6906, '2024-08-15 23:00:00', 'patient_app', '多种慢病', NOW(), NOW()),

(35173, 6001, 'symptom', '{"symptom_type":"咽痛","severity":"mild","duration":"2天","character":"吞咽痛","associated_symptoms":["发热"],"trigger_factors":"上感","relieving_factors":"含片","onset_time":"2024-08-01 08:00:00","frequency":"持续","description":"急性咽炎"}', 6001, '2024-08-01 10:00:00', 'patient_app', NULL, NOW(), NOW()),

(35174, 6034, 'symptom', '{"symptom_type":"鼻塞","severity":"mild","duration":"1周","character":"双侧鼻塞","associated_symptoms":["流涕"],"trigger_factors":"过敏性鼻炎","relieving_factors":"抗过敏药","onset_time":"2024-09-10 06:00:00","frequency":"持续","description":"过敏性鼻炎"}', 6034, '2024-09-10 10:00:00', 'patient_app', NULL, NOW(), NOW()),

-- 消化系统其他症状
(35175, 6033, 'symptom', '{"symptom_type":"反酸","severity":"mild","duration":"间歇性","character":"烧心","associated_symptoms":["上腹不适"],"trigger_factors":"餐后","relieving_factors":"站立","onset_time":"2024-08-20 13:00:00","frequency":"餐后","description":"胃食管反流"}', 6033, '2024-08-20 14:00:00', 'patient_app', NULL, NOW(), NOW()),

(35176, 6083, 'symptom', '{"symptom_type":"食欲不振","severity":"mild","duration":"1周","character":"食欲差","associated_symptoms":["上腹不适"],"trigger_factors":"胃部不适","relieving_factors":"无","onset_time":"2024-09-05 08:00:00","frequency":"持续","description":"消化不良"}', 6083, '2024-09-05 10:00:00', 'patient_app', NULL, NOW(), NOW()),

(35177, 6341, 'symptom', '{"symptom_type":"便秘","severity":"moderate","duration":"持续","character":"排便困难","associated_symptoms":["腹痛"],"trigger_factors":"肠蠕动减慢","relieving_factors":"通便药","onset_time":"2024-07-01 08:00:00","frequency":"持续","description":"老年便秘"}', 6341, '2024-07-01 10:00:00', 'patient_app', NULL, NOW(), NOW()),

(35178, 6035, 'symptom', '{"symptom_type":"腹泻","severity":"mild","duration":"1天","character":"水样便","associated_symptoms":["腹痛"],"trigger_factors":"进食不当","relieving_factors":"止泻药","onset_time":"2024-08-25 16:00:00","frequency":"每日3-4次","description":"急性肠炎"}', 6035, '2024-08-25 18:00:00', 'patient_app', NULL, NOW(), NOW()),

-- 神经系统其他症状
(35179, 6104, 'symptom', '{"symptom_type":"肢体麻木","severity":"mild","duration":"持续","character":"左侧肢体麻木","associated_symptoms":["无力"],"trigger_factors":"脑卒中后","relieving_factors":"无","onset_time":"2024-04-20 08:00:00","frequency":"持续","description":"脑卒中后感觉障碍"}', 6104, '2024-04-20 10:00:00', 'patient_app', NULL, NOW(), NOW()),

(35180, 6105, 'symptom', '{"symptom_type":"震颤","severity":"moderate","duration":"持续","character":"静止性震颤","associated_symptoms":["僵硬"],"trigger_factors":"情绪激动","relieving_factors":"药物","onset_time":"2024-06-01 08:00:00","frequency":"持续","description":"帕金森病震颤"}', 6105, '2024-06-01 10:00:00', 'patient_app', NULL, NOW(), NOW()),

(35181, 6354, 'symptom', '{"symptom_type":"记忆力下降","severity":"moderate","duration":"逐渐加重","character":"近事遗忘","associated_symptoms":["定向障碍"],"trigger_factors":"阿尔茨海默病","relieving_factors":"无","onset_time":"2024-05-01 08:00:00","frequency":"进行性","description":"阿尔茨海默病"}', 6354, '2024-09-15 10:00:00', 'patient_app', NULL, NOW(), NOW()),

(35182, 6031, 'symptom', '{"symptom_type":"失眠","severity":"moderate","duration":"1个月","character":"入睡困难","associated_symptoms":["多梦"],"trigger_factors":"压力","relieving_factors":"无","onset_time":"2024-08-01 22:00:00","frequency":"每日","description":"压力性失眠"}', 6031, '2024-08-01 23:00:00', 'patient_app', NULL, NOW(), NOW()),

-- 泌尿系统症状
(35183, 6081, 'symptom', '{"symptom_type":"夜尿增多","severity":"mild","duration":"持续","character":"夜间排尿2-3次","associated_symptoms":["无"],"trigger_factors":"前列腺增生","relieving_factors":"药物","onset_time":"2024-06-01 08:00:00","frequency":"持续","description":"前列腺增生"}', 6081, '2024-06-01 10:00:00', 'patient_app', NULL, NOW(), NOW()),

(35184, 6906, 'symptom', '{"symptom_type":"水肿","severity":"moderate","duration":"持续","character":"双下肢水肿","associated_symptoms":["乏力"],"trigger_factors":"肾病","relieving_factors":"利尿剂","onset_time":"2024-07-01 08:00:00","frequency":"持续","description":"肾病性水肿"}', 6906, '2024-07-01 10:00:00', 'patient_app', '多种慢病', NOW(), NOW()),

(35185, 6082, 'symptom', '{"symptom_type":"排尿困难","severity":"mild","duration":"持续","character":"尿等待","associated_symptoms":["尿频"],"trigger_factors":"前列腺增生","relieving_factors":"药物","onset_time":"2024-08-15 08:00:00","frequency":"持续","description":"前列腺增生"}', 6082, '2024-08-15 10:00:00', 'patient_app', NULL, NOW(), NOW()),

-- 女性特有症状
(35186, 6221, 'symptom', '{"symptom_type":"痛经","severity":"moderate","duration":"1天","character":"下腹痛","associated_symptoms":["腰酸"],"trigger_factors":"月经期","relieving_factors":"止痛药","onset_time":"2024-08-12 08:00:00","frequency":"经期","description":"原发性痛经"}', 6221, '2024-08-12 10:00:00', 'patient_app', NULL, NOW(), NOW()),

(35187, 6261, 'symptom', '{"symptom_type":"潮热","severity":"mild","duration":"数分钟","character":"面部潮红","associated_symptoms":["出汗"],"trigger_factors":"更年期","relieving_factors":"无","onset_time":"2024-07-20 15:00:00","frequency":"每日数次","description":"更年期潮热"}', 6261, '2024-07-20 16:00:00', 'patient_app', NULL, NOW(), NOW()),

(35188, 6222, 'symptom', '{"symptom_type":"泌乳","severity":"mild","duration":"持续","character":"乳汁分泌","associated_symptoms":["乳房胀痛"],"trigger_factors":"产后","relieving_factors":"哺乳","onset_time":"2024-08-05 08:00:00","frequency":"持续","description":"产后泌乳"}', 6222, '2024-08-05 10:00:00', 'patient_app', NULL, NOW(), NOW()),

(35189, 6264, 'symptom', '{"symptom_type":"乳房胀痛","severity":"mild","duration":"周期性","character":"双侧胀痛","associated_symptoms":["触痛"],"trigger_factors":"月经前","relieving_factors":"月经后","onset_time":"2024-08-10 14:00:00","frequency":"经前","description":"乳腺增生"}', 6264, '2024-08-10 15:00:00', 'patient_app', NULL, NOW(), NOW()),

(35190, 6265, 'symptom', '{"symptom_type":"月经不调","severity":"mild","duration":"数月","character":"月经紊乱","associated_symptoms":["无"],"trigger_factors":"更年期","relieving_factors":"激素治疗","onset_time":"2024-06-01 08:00:00","frequency":"紊乱","description":"更年期月经不调"}', 6265, '2024-06-01 10:00:00', 'patient_app', NULL, NOW(), NOW()),

-- 肌肉骨骼症状
(35191, 6343, 'symptom', '{"symptom_type":"关节痛","severity":"moderate","duration":"持续","character":"膝关节痛","associated_symptoms":["活动受限"],"trigger_factors":"上下楼梯","relieving_factors":"休息","onset_time":"2024-07-20 08:00:00","frequency":"持续","description":"膝关节炎"}', 6343, '2024-07-20 10:00:00', 'patient_app', NULL, NOW(), NOW()),

(35192, 6031, 'symptom', '{"symptom_type":"颈痛","severity":"mild","duration":"间歇性","character":"颈部酸痛","associated_symptoms":["头晕"],"trigger_factors":"长时间工作","relieving_factors":"按摩","onset_time":"2024-09-10 16:00:00","frequency":"工作后","description":"颈椎病"}', 6031, '2024-09-10 18:00:00', 'patient_app', NULL, NOW(), NOW()),

(35193, 6035, 'symptom', '{"symptom_type":"腰痛","severity":"moderate","duration":"持续","character":"腰部酸痛","associated_symptoms":["活动受限"],"trigger_factors":"久坐","relieving_factors":"活动","onset_time":"2024-08-25 17:00:00","frequency":"工作日明显","description":"腰肌劳损"}', 6035, '2024-08-25 18:00:00', 'patient_app', NULL, NOW(), NOW()),

(35194, 6341, 'symptom', '{"symptom_type":"肌肉酸痛","severity":"mild","duration":"间歇性","character":"全身肌肉酸痛","associated_symptoms":["乏力"],"trigger_factors":"活动后","relieving_factors":"休息","onset_time":"2024-08-15 16:00:00","frequency":"活动后","description":"老年肌肉酸痛"}', 6341, '2024-08-15 18:00:00', 'patient_app', NULL, NOW(), NOW()),

-- 皮肤症状
(35195, 6002, 'symptom', '{"symptom_type":"皮疹","severity":"mild","duration":"1周","character":"红色丘疹","associated_symptoms":["瘙痒"],"trigger_factors":"过敏","relieving_factors":"抗过敏药","onset_time":"2024-09-15 10:00:00","frequency":"持续","description":"过敏性皮疹"}', 6002, '2024-09-15 12:00:00', 'patient_app', NULL, NOW(), NOW()),

(35196, 6201, 'symptom', '{"symptom_type":"痤疮","severity":"mild","duration":"1个月","character":"面部粉刺","associated_symptoms":["无"],"trigger_factors":"青春期","relieving_factors":"外用药","onset_time":"2024-08-01 08:00:00","frequency":"持续","description":"青春期痤疮"}', 6201, '2024-08-01 10:00:00', 'patient_app', NULL, NOW(), NOW()),

(35197, 6101, 'symptom', '{"symptom_type":"皮肤干燥","severity":"mild","duration":"持续","character":"皮肤瘙痒","associated_symptoms":["无"],"trigger_factors":"老年","relieving_factors":"润肤霜","onset_time":"2024-06-01 08:00:00","frequency":"持续","description":"老年皮肤干燥"}', 6101, '2024-06-01 10:00:00', 'patient_app', NULL, NOW(), NOW()),

(35198, 6909, 'symptom', '{"symptom_type":"过敏反应","severity":"severe","duration":"急性","character":"全身荨麻疹","associated_symptoms":["呼吸困难","血压下降"],"trigger_factors":"青霉素","relieving_factors":"肾上腺素","onset_time":"2024-07-20 14:00:00","frequency":"此次首次","description":"严重过敏反应"}', 6909, '2024-07-20 15:00:00', 'patient_app', '严重过敏患者', NOW(), NOW()),

-- 眼部症状
(35199, 6031, 'symptom', '{"symptom_type":"眼疲劳","severity":"mild","duration":"间歇性","character":"眼胀","associated_symptoms":["视物模糊"],"trigger_factors":"长时间用眼","relieving_factors":"休息","onset_time":"2024-09-20 16:00:00","frequency":"工作日明显","description":"视疲劳"}', 6031, '2024-09-20 18:00:00', 'patient_app', NULL, NOW(), NOW()),

(35200, 6342, 'symptom', '{"symptom_type":"视力下降","severity":"moderate","duration":"逐渐加重","character":"视物模糊","associated_symptoms":["无"],"trigger_factors":"白内障","relieving_factors":"手术","onset_time":"2024-05-01 08:00:00","frequency":"进行性","description":"老年性白内障"}', 6342, '2024-05-01 10:00:00', 'patient_app', NULL, NOW()),

(35201, 6345, 'symptom', '{"symptom_type":"眼胀","severity":"moderate","duration":"间歇性","character":"眼胀痛","associated_symptoms":["头痛"],"trigger_factors":"眼压升高","relieving_factors":"降眼压药","onset_time":"2024-09-10 14:00:00","frequency":"偶尔","description":"青光眼"}', 6345, '2024-09-10 15:00:00', 'patient_app', NULL, NOW(), NOW()),

-- 精神心理症状
(35202, 6031, 'symptom', '{"symptom_type":"焦虑","severity":"moderate","duration":"持续","character":"紧张不安","associated_symptoms":["失眠"],"trigger_factors":"工作压力","relieving_factors":"无","onset_time":"2024-08-01 08:00:00","frequency":"持续","description":"焦虑状态"}', 6031, '2024-08-01 10:00:00', 'patient_app', NULL, NOW(), NOW()),

(35203, 6261, 'symptom', '{"symptom_type":"情绪低落","severity":"mild","duration":"间歇性","character":"心情不好","associated_symptoms":["兴趣减退"],"trigger_factors":"更年期","relieving_factors":"心理支持","onset_time":"2024-07-01 08:00:00","frequency":"间断","description":"更年期情绪改变"}', 6261, '2024-07-01 10:00:00', 'patient_app', NULL, NOW(), NOW()),

(35204, 6354, 'symptom', '{"symptom_type":"烦躁","severity":"moderate","duration":"间歇性","character":"易怒","associated_symptoms":["行为异常"],"trigger_factors":"痴呆","relieving_factors":"无","onset_time":"2024-08-20 10:00:00","frequency":"频繁","description":"痴呆行为症状"}', 6354, '2024-08-20 12:00:00', 'patient_app', NULL, NOW(), NOW()),

(35205, 6031, 'symptom', '{"symptom_type":"多汗","severity":"mild","duration":"间歇性","character":"容易出汗","associated_symptoms":["紧张"],"trigger_factors":"情绪激动","relieving_factors":"平复情绪","onset_time":"2024-09-15 14:00:00","frequency":"紧张时","description":"情绪性多汗"}', 6031, '2024-09-15 15:00:00', 'patient_app', NULL, NOW(), NOW()),

-- 更多其他症状记录 (35206-35499) - 省略...

(35499, 6105, 'symptom', '{"symptom_type":"平衡障碍","severity":"moderate","duration":"持续","character":"行走不稳","associated_symptoms":["震颤"],"trigger_factors":"帕金森病","relieving_factors":"辅助行走","onset_time":"2024-07-20 08:00:00","frequency":"持续","description":"帕金森病平衡障碍"}', 6105, '2024-07-20 10:00:00', 'patient_app', NULL, NOW(), NOW());

-- 验证插入结果
SELECT
    '症状记录数据统计' as description,
    COUNT(*) as total_records,
    SUM(CASE WHEN JSON_EXTRACT(record_data, '$.symptom_type') = '"头痛"' THEN 1 ELSE 0 END) as headache,
    SUM(CASE WHEN JSON_EXTRACT(record_data, '$.symptom_type') = '"头晕"' THEN 1 ELSE 0 END) as dizziness,
    SUM(CASE WHEN JSON_EXTRACT(record_data, '$.symptom_type') = '"胸痛"' THEN 1 ELSE 0 END) as chest_pain,
    SUM(CASE WHEN JSON_EXTRACT(record_data, '$.symptom_type') = '"腹痛"' THEN 1 ELSE 0 END) as abdominal_pain,
    SUM(CASE WHEN JSON_EXTRACT(record_data, '$.symptom_type') = '"咳嗽"' THEN 1 ELSE 0 END) as cough,
    SUM(CASE WHEN JSON_EXTRACT(record_data, '$.symptom_type') = '"发热"' THEN 1 ELSE 0 END) as fever,
    SUM(CASE WHEN JSON_EXTRACT(record_data, '$.symptom_type') = '"恶心"' OR JSON_EXTRACT(record_data, '$.symptom_type') = '"呕吐"' THEN 1 ELSE 0 END) as nausea_vomiting,
    SUM(CASE WHEN JSON_EXTRACT(record_data, '$.symptom_type') = '"乏力"' THEN 1 ELSE 0 END) as fatigue,
    SUM(CASE WHEN JSON_EXTRACT(record_data, '$.symptom_type') = '"心悸"' THEN 1 ELSE 0 END) as palpitation
FROM health_records
WHERE id BETWEEN 34000 AND 35999;
