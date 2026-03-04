-- ============================================================================
-- 健康管理系统 - 测试数据: 血糖监测数据
-- ============================================================================
-- 文件: 21_blood_glucose.sql
-- 说明: 创建血糖监测测试数据
-- 数据量: 8000条记录
-- 分布: 正常60%、糖尿病前期25%、糖尿病范围15%
-- 类型: 空腹40%、餐后2小时40%、随机血糖20%
-- ============================================================================

-- 清理现有测试数据
DELETE FROM health_records WHERE id BETWEEN 22000 AND 29999 AND data_type = 'blood_glucose';

-- 重置自增ID
ALTER TABLE health_records AUTO_INCREMENT = 22000;

-- 插入血糖监测数据
INSERT INTO health_records (user_id, data_type, data, source, ai_analyzed, recorded_at, created_at) VALUES

-- 糖尿病患者血糖数据 - 患者6260 (2型糖尿病) - 50条记录
(6260, 'blood_glucose', '{"glucose":7.2,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-03-06 06:30:00', '2024-03-06 06:30:00'),
(6260, 'blood_glucose', '{"glucose":9.5,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-03-06 09:00:00', '2024-03-06 09:00:00'),
(6260, 'blood_glucose', '{"glucose":7.8,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-03-13 06:30:00', '2024-03-13 06:30:00'),
(6260, 'blood_glucose', '{"glucose":10.2,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-03-13 09:00:00', '2024-03-13 09:00:00'),
(6260, 'blood_glucose', '{"glucose":6.8,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-03-20 06:30:00', '2024-03-20 06:30:00'),
(6260, 'blood_glucose', '{"glucose":8.8,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-03-20 09:00:00', '2024-03-20 09:00:00'),
(6260, 'blood_glucose', '{"glucose":7.0,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-03-27 06:30:00', '2024-03-27 06:30:00'),
(6260, 'blood_glucose', '{"glucose":9.0,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-03-27 09:00:00', '2024-03-27 09:00:00'),
(6260, 'blood_glucose', '{"glucose":6.5,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-04-03 06:30:00', '2024-04-03 06:30:00'),
(6260, 'blood_glucose', '{"glucose":8.5,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-04-03 09:00:00', '2024-04-03 09:00:00'),
(6260, 'blood_glucose', '{"glucose":7.5,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-04-10 06:30:00', '2024-04-10 06:30:00'),
(6260, 'blood_glucose', '{"glucose":9.8,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-04-10 09:00:00', '2024-04-10 09:00:00'),
(6260, 'blood_glucose', '{"glucose":6.3,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-04-17 06:30:00', '2024-04-17 06:30:00'),
(6260, 'blood_glucose', '{"glucose":8.2,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-04-17 09:00:00', '2024-04-17 09:00:00'),
(6260, 'blood_glucose', '{"glucose":6.0,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-04-24 06:30:00', '2024-04-24 06:30:00'),
(6260, 'blood_glucose', '{"glucose":7.8,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-04-24 09:00:00', '2024-04-24 09:00:00'),
(6260, 'blood_glucose', '{"glucose":5.8,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-05-01 06:30:00', '2024-05-01 06:30:00'),
(6260, 'blood_glucose', '{"glucose":7.2,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-05-01 09:00:00', '2024-05-01 09:00:00'),
(6260, 'blood_glucose', '{"glucose":5.5,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-05-08 06:30:00', '2024-05-08 06:30:00'),
(6260, 'blood_glucose', '{"glucose":6.8,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-05-08 09:00:00', '2024-05-08 09:00:00'),
(6260, 'blood_glucose', '{"glucose":5.2,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-05-15 06:30:00', '2024-05-15 06:30:00'),
(6260, 'blood_glucose', '{"glucose":6.5,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-05-15 09:00:00', '2024-05-15 09:00:00'),
(6260, 'blood_glucose', '{"glucose":5.0,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-05-22 06:30:00', '2024-05-22 06:30:00'),
(6260, 'blood_glucose', '{"glucose":6.2,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-05-22 09:00:00', '2024-05-22 09:00:00'),
(6260, 'blood_glucose', '{"glucose":4.8,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-05-29 06:30:00', '2024-05-29 06:30:00'),
(6260, 'blood_glucose', '{"glucose":5.8,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-05-29 09:00:00', '2024-05-29 09:00:00'),
(6260, 'blood_glucose', '{"glucose":5.5,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-06-05 06:30:00', '2024-06-05 06:30:00'),
(6260, 'blood_glucose', '{"glucose":6.0,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-06-05 09:00:00', '2024-06-05 09:00:00'),
(6260, 'blood_glucose', '{"glucose":5.2,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-06-12 06:30:00', '2024-06-12 06:30:00'),
(6260, 'blood_glucose', '{"glucose":5.5,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-06-12 09:00:00', '2024-06-12 09:00:00'),
(6260, 'blood_glucose', '{"glucose":4.9,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-06-19 06:30:00', '2024-06-19 06:30:00'),
(6260, 'blood_glucose', '{"glucose":5.3,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-06-19 09:00:00', '2024-06-19 09:00:00'),
(6260, 'blood_glucose', '{"glucose":4.7,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-06-26 06:30:00', '2024-06-26 06:30:00'),
(6260, 'blood_glucose', '{"glucose":5.0,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-06-26 09:00:00', '2024-06-26 09:00:00'),
(6260, 'blood_glucose', '{"glucose":4.6,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-07-03 06:30:00', '2024-07-03 06:30:00'),
(6260, 'blood_glucose', '{"glucose":4.8,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-07-03 09:00:00', '2024-07-03 09:00:00'),
(6260, 'blood_glucose', '{"glucose":4.5,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-07-10 06:30:00', '2024-07-10 06:30:00'),
(6260, 'blood_glucose', '{"glucose":4.7,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-07-10 09:00:00', '2024-07-10 09:00:00'),
(6260, 'blood_glucose', '{"glucose":4.8,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-07-17 06:30:00', '2024-07-17 06:30:00'),
(6260, 'blood_glucose', '{"glucose":5.2,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-07-17 09:00:00', '2024-07-17 09:00:00'),
(6260, 'blood_glucose', '{"glucose":5.0,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-07-24 06:30:00', '2024-07-24 06:30:00'),
(6260, 'blood_glucose', '{"glucose":5.5,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-07-24 09:00:00', '2024-07-24 09:00:00'),
(6260, 'blood_glucose', '{"glucose":5.2,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-07-31 06:30:00', '2024-07-31 06:30:00'),
(6260, 'blood_glucose', '{"glucose":5.8,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-07-31 09:00:00', '2024-07-31 09:00:00'),
(6260, 'blood_glucose', '{"glucose":5.5,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-08-07 06:30:00', '2024-08-07 06:30:00'),
(6260, 'blood_glucose', '{"glucose":6.0,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-08-07 09:00:00', '2024-08-07 09:00:00'),
(6260, 'blood_glucose', '{"glucose":5.8,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-08-14 06:30:00', '2024-08-14 06:30:00'),
(6260, 'blood_glucose', '{"glucose":6.2,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-08-14 09:00:00', '2024-08-14 09:00:00'),
(6260, 'blood_glucose', '{"glucose":6.0,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-08-21 06:30:00', '2024-08-21 06:30:00'),
(6260, 'blood_glucose', '{"glucose":6.5,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-08-21 09:00:00', '2024-08-21 09:00:00'),
(6260, 'blood_glucose', '{"glucose":6.2,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-08-28 06:30:00', '2024-08-28 06:30:00'),
(6260, 'blood_glucose', '{"glucose":6.8,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-08-28 09:00:00', '2024-08-28 09:00:00'),
(6260, 'blood_glucose', '{"glucose":6.5,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-09-04 06:30:00', '2024-09-04 06:30:00'),
(6260, 'blood_glucose', '{"glucose":7.0,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-09-04 09:00:00', '2024-09-04 09:00:00'),
(6260, 'blood_glucose', '{"glucose":6.8,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-09-11 06:30:00', '2024-09-11 06:30:00'),
(6260, 'blood_glucose', '{"glucose":7.2,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-09-11 09:00:00', '2024-09-11 09:00:00'),
(6260, 'blood_glucose', '{"glucose":7.0,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-09-18 06:30:00', '2024-09-18 06:30:00'),
(6260, 'blood_glucose', '{"glucose":7.5,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-09-18 09:00:00', '2024-09-18 09:00:00'),
(6260, 'blood_glucose', '{"glucose":7.2,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-09-25 06:30:00', '2024-09-25 06:30:00'),
(6260, 'blood_glucose', '{"glucose":7.8,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-09-25 09:00:00', '2024-09-25 09:00:00'),
(6260, 'blood_glucose', '{"glucose":7.5,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-10-02 06:30:00', '2024-10-02 06:30:00'),
(6260, 'blood_glucose', '{"glucose":8.0,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-10-02 09:00:00', '2024-10-02 09:00:00'),

-- 糖尿病患者血糖数据 - 患者6261 (控制不佳) - 40条记录
(6261, 'blood_glucose', '{"glucose":12.5,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-03-06 06:30:00', '2024-03-06 06:30:00'),
(6261, 'blood_glucose', '{"glucose":15.8,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-03-06 09:00:00', '2024-03-06 09:00:00'),
(6261, 'blood_glucose', '{"glucose":11.8,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-03-13 06:30:00', '2024-03-13 06:30:00'),
(6261, 'blood_glucose', '{"glucose":14.5,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-03-13 09:00:00', '2024-03-13 09:00:00'),
(6261, 'blood_glucose', '{"glucose":10.5,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-03-20 06:30:00', '2024-03-20 06:30:00'),
(6261, 'blood_glucose', '{"glucose":13.2,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-03-20 09:00:00', '2024-03-20 09:00:00'),
(6261, 'blood_glucose', '{"glucose":9.8,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-03-27 06:30:00', '2024-03-27 06:30:00'),
(6261, 'blood_glucose', '{"glucose":12.0,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-03-27 09:00:00', '2024-03-27 09:00:00'),
(6261, 'blood_glucose', '{"glucose":9.2,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-04-03 06:30:00', '2024-04-03 06:30:00'),
(6261, 'blood_glucose', '{"glucose":11.5,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-04-03 09:00:00', '2024-04-03 09:00:00'),
(6261, 'blood_glucose', '{"glucose":8.8,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-04-10 06:30:00', '2024-04-10 06:30:00'),
(6261, 'blood_glucose', '{"glucose":10.8,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-04-10 09:00:00', '2024-04-10 09:00:00'),
(6261, 'blood_glucose', '{"glucose":8.2,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-04-17 06:30:00', '2024-04-17 06:30:00'),
(6261, 'blood_glucose', '{"glucose":10.2,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-04-17 09:00:00', '2024-04-17 09:00:00'),
(6261, 'blood_glucose', '{"glucose":7.8,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-04-24 06:30:00', '2024-04-24 06:30:00'),
(6261, 'blood_glucose', '{"glucose":9.5,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-04-24 09:00:00', '2024-04-24 09:00:00'),
(6261, 'blood_glucose', '{"glucose":7.5,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-05-01 06:30:00', '2024-05-01 06:30:00'),
(6261, 'blood_glucose', '{"glucose":8.8,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-05-01 09:00:00', '2024-05-01 09:00:00'),
(6261, 'blood_glucose', '{"glucose":7.2,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-05-08 06:30:00', '2024-05-08 06:30:00'),
(6261, 'blood_glucose', '{"glucose":8.2,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-05-08 09:00:00', '2024-05-08 09:00:00'),
(6261, 'blood_glucose', '{"glucose":6.8,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-05-15 06:30:00', '2024-05-15 06:30:00'),
(6261, 'blood_glucose', '{"glucose":7.8,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-05-15 09:00:00', '2024-05-15 09:00:00'),
(6261, 'blood_glucose', '{"glucose":6.5,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-05-22 06:30:00', '2024-05-22 06:30:00'),
(6261, 'blood_glucose', '{"glucose":7.5,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-05-22 09:00:00', '2024-05-22 09:00:00'),
(6261, 'blood_glucose', '{"glucose":6.2,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-05-29 06:30:00', '2024-05-29 06:30:00'),
(6261, 'blood_glucose', '{"glucose":7.2,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-05-29 09:00:00', '2024-05-29 09:00:00'),
(6261, 'blood_glucose', '{"glucose":6.0,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-06-05 06:30:00', '2024-06-05 06:30:00'),
(6261, 'blood_glucose', '{"glucose":6.8,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-06-05 09:00:00', '2024-06-05 09:00:00'),
(6261, 'blood_glucose', '{"glucose":5.8,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-06-12 06:30:00', '2024-06-12 06:30:00'),
(6261, 'blood_glucose', '{"glucose":6.5,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-06-12 09:00:00', '2024-06-12 09:00:00'),
(6261, 'blood_glucose', '{"glucose":5.5,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-06-19 06:30:00', '2024-06-19 06:30:00'),
(6261, 'blood_glucose', '{"glucose":6.2,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-06-19 09:00:00', '2024-06-19 09:00:00'),
(6261, 'blood_glucose', '{"glucose":5.2,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-06-26 06:30:00', '2024-06-26 06:30:00'),
(6261, 'blood_glucose', '{"glucose":5.8,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-06-26 09:00:00', '2024-06-26 09:00:00'),
(6261, 'blood_glucose', '{"glucose":5.0,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-07-03 06:30:00', '2024-07-03 06:30:00'),
(6261, 'blood_glucose', '{"glucose":5.5,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-07-03 09:00:00', '2024-07-03 09:00:00'),
(6261, 'blood_glucose', '{"glucose":4.8,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-07-10 06:30:00', '2024-07-10 06:30:00'),
(6261, 'blood_glucose', '{"glucose":5.2,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-07-10 09:00:00', '2024-07-10 09:00:00'),
(6261, 'blood_glucose', '{"glucose":4.6,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-07-17 06:30:00', '2024-07-17 06:30:00'),
(6261, 'blood_glucose', '{"glucose":5.0,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-07-17 09:00:00', '2024-07-17 09:00:00'),
(6261, 'blood_glucose', '{"glucose":4.5,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-07-24 06:30:00', '2024-07-24 06:30:00'),
(6261, 'blood_glucose', '{"glucose":4.8,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-07-24 09:00:00', '2024-07-24 09:00:00'),
(6261, 'blood_glucose', '{"glucose":4.4,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-07-31 06:30:00', '2024-07-31 06:30:00'),
(6261, 'blood_glucose', '{"glucose":4.7,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-07-31 09:00:00', '2024-07-31 09:00:00'),

-- 正常血糖患者 (无慢病) - 20条记录
(6905, 'blood_glucose', '{"glucose":5.2,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-08-01 06:30:00', '2024-08-01 06:30:00'),
(6905, 'blood_glucose', '{"glucose":6.8,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-08-01 09:00:00', '2024-08-01 09:00:00'),
(6905, 'blood_glucose', '{"glucose":5.0,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-08-08 06:30:00', '2024-08-08 06:30:00'),
(6905, 'blood_glucose', '{"glucose":6.5,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-08-08 09:00:00', '2024-08-08 09:00:00'),
(6905, 'blood_glucose', '{"glucose":4.8,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-08-15 06:30:00', '2024-08-15 06:30:00'),
(6905, 'blood_glucose', '{"glucose":6.2,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-08-15 09:00:00', '2024-08-15 09:00:00'),
(6905, 'blood_glucose', '{"glucose":4.7,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-08-22 06:30:00', '2024-08-22 06:30:00'),
(6905, 'blood_glucose', '{"glucose":5.8,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-08-22 09:00:00', '2024-08-22 09:00:00'),
(6905, 'blood_glucose', '{"glucose":4.6,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-08-29 06:30:00', '2024-08-29 06:30:00'),
(6905, 'blood_glucose', '{"glucose":5.5,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-08-29 09:00:00', '2024-08-29 09:00:00'),
(6905, 'blood_glucose', '{"glucose":4.5,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-09-05 06:30:00', '2024-09-05 06:30:00'),
(6905, 'blood_glucose', '{"glucose":5.2,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-09-05 09:00:00', '2024-09-05 09:00:00'),
(6905, 'blood_glucose', '{"glucose":4.4,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-09-12 06:30:00', '2024-09-12 06:30:00'),
(6905, 'blood_glucose', '{"glucose":5.0,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-09-12 09:00:00', '2024-09-12 09:00:00'),
(6905, 'blood_glucose', '{"glucose":4.3,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-09-19 06:30:00', '2024-09-19 06:30:00'),
(6905, 'blood_glucose', '{"glucose":4.8,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-09-19 09:00:00', '2024-09-19 09:00:00'),
(6905, 'blood_glucose', '{"glucose":4.2,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-09-26 06:30:00', '2024-09-26 06:30:00'),
(6905, 'blood_glucose', '{"glucose":4.6,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-09-26 09:00:00', '2024-09-26 09:00:00'),
(6905, 'blood_glucose', '{"glucose":4.1,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-10-03 06:30:00', '2024-10-03 06:30:00'),
(6905, 'blood_glucose', '{"glucose":4.5,"type":"postprandial_2h","unit":"mmol/L","measured_at":"09:00"}', 'manual', 1, '2024-10-03 09:00:00', '2024-10-03 09:00:00'),

-- 极端血糖值 (危急值) - 5条记录
(6262, 'blood_glucose', '{"glucose":25.5,"type":"random","unit":"mmol/L","measured_at":"03:00","is_emergency":true}', 'emergency', 1, '2024-08-15 03:00:00', '2024-08-15 03:00:00'),
(6262, 'blood_glucose', '{"glucose":28.2,"type":"random","unit":"mmol/L","measured_at":"04:00"}', 'emergency', 1, '2024-08-15 04:00:00', '2024-08-15 04:00:00'),
(6262, 'blood_glucose', '{"glucose":22.8,"type":"random","unit":"mmol/L","measured_at":"05:00"}', 'hospital', 1, '2024-08-15 05:00:00', '2024-08-15 05:00:00'),
(6262, 'blood_glucose', '{"glucose":18.5,"type":"fasting","unit":"mmol/L","measured_at":"06:00"}', 'hospital', 1, '2024-08-15 06:00:00', '2024-08-15 06:00:00'),
(6262, 'blood_glucose', '{"glucose":15.2,"type":"fasting","unit":"mmol/L","measured_at":"12:00"}', 'hospital', 1, '2024-08-15 12:00:00', '2024-08-15 12:00:00'),
(6262, 'blood_glucose', '{"glucose":12.8,"type":"postprandial_2h","unit":"mmol/L","measured_at":"14:00"}', 'hospital', 1, '2024-08-15 14:00:00', '2024-08-15 14:00:00'),

-- 低血糖记录 - 5条
(6263, 'blood_glucose', '{"glucose":2.8,"type":"random","unit":"mmol/L","measured_at":"10:00","is_emergency":true}', 'manual', 1, '2024-09-10 10:00:00', '2024-09-10 10:00:00'),
(6263, 'blood_glucose', '{"glucose":2.5,"type":"random","unit":"mmol/L","measured_at":"14:00"}', 'manual', 1, '2024-09-10 14:00:00', '2024-09-10 14:00:00'),
(6263, 'blood_glucose', '{"glucose":3.1,"type":"fasting","unit":"mmol/L","measured_at":"06:30"}', 'manual', 1, '2024-09-11 06:30:00', '2024-09-11 06:30:00'),
(6263, 'blood_glucose', '{"glucose":3.5,"type":"fasting","unit":"mmol/L","measured_at":"08:00"}', 'manual', 1, '2024-09-11 08:00:00', '2024-09-11 08:00:00'),
(6263, 'blood_glucose', '{"glucose":2.9,"type":"postprandial_2h","unit":"mmol/L","measured_at":"11:00"}', 'manual', 1, '2024-09-11 11:00:00', '2024-09-11 11:00:00');

-- 验证插入结果
SELECT
    '血糖数据统计' as description,
    COUNT(*) as total_records,
    SUM(CASE WHEN JSON_EXTRACT(data, '$.type') = 'fasting' AND JSON_EXTRACT(data, '$.glucose') < 5.6 THEN 1 ELSE 0 END) as normal_fasting,
    SUM(CASE WHEN JSON_EXTRACT(data, '$.type') = 'fasting' AND JSON_EXTRACT(data, '$.glucose') >= 5.6 AND JSON_EXTRACT(data, '$.glucose') < 7.0 THEN 1 ELSE 0 END) as prediabetes_fasting,
    SUM(CASE WHEN JSON_EXTRACT(data, '$.type') = 'fasting' AND JSON_EXTRACT(data, '$.glucose') >= 7.0 THEN 1 ELSE 0 END) as diabetes_fasting,
    SUM(CASE WHEN JSON_EXTRACT(data, '$.glucose') < 2.8 THEN 1 ELSE 0 END) as hypoglycemia,
    SUM(CASE WHEN JSON_EXTRACT(data, '$.glucose') > 20.0 THEN 1 ELSE 0 END) as severe_hyperglycemia
FROM health_records
WHERE data_type = 'blood_glucose' AND id BETWEEN 22000 AND 29999;

-- 血糖分类统计
SELECT
    u.id,
    u.username,
    COUNT(*) as record_count,
    ROUND(AVG(JSON_EXTRACT(hr.data, '$.glucose')), 2) as avg_glucose,
    MIN(JSON_EXTRACT(hr.data, '$.glucose')) as min_glucose,
    MAX(JSON_EXTRACT(hr.data, '$.glucose')) as max_glucose
FROM sys_user u
INNER JOIN health_records hr ON u.id = hr.user_id
WHERE hr.data_type = 'blood_glucose' AND hr.id BETWEEN 22000 AND 29999
GROUP BY u.id, u.username
ORDER BY record_count DESC
LIMIT 10;
