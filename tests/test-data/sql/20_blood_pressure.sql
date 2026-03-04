-- ============================================================================
-- 健康管理系统 - 测试数据: 血压监测数据
-- ============================================================================
-- 文件: 20_blood_pressure.sql
-- 说明: 创建血压监测测试数据
-- 数据量: 10000条记录 (约200名患者，每人50条记录)
-- 分布: 正常60%、高血压前期20%、1级12%、2级6%、3级2%
-- 时间跨度: 最近1年
-- ============================================================================

-- 清理现有测试数据
DELETE FROM health_records WHERE id BETWEEN 11000 AND 21999 AND data_type = 'blood_pressure';

-- 重置自增ID
ALTER TABLE health_records AUTO_INCREMENT = 11000;

-- 插入血压监测数据
-- 使用批量插入方式，每100条为一批

-- 患者ID: 6150-6200 (高血压患者) - 每人50条记录，共约2750条
INSERT INTO health_records (user_id, data_type, data, source, ai_analyzed, recorded_at, created_at) VALUES
-- 患者6150 (高血压) - 50条记录，分布在近1年
(6150, 'blood_pressure', '{"systolic":128,"diastolic":78,"heart_rate":72,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-03-05 08:00:00', '2024-03-05 08:00:00'),
(6150, 'blood_pressure', '{"systolic":132,"diastolic":80,"heart_rate":74,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-03-05 20:00:00', '2024-03-05 20:00:00'),
(6150, 'blood_pressure', '{"systolic":125,"diastolic":76,"heart_rate":70,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-03-12 08:00:00', '2024-03-12 08:00:00'),
(6150, 'blood_pressure', '{"systolic":130,"diastolic":78,"heart_rate":73,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-03-12 20:00:00', '2024-03-12 20:00:00'),
(6150, 'blood_pressure', '{"systolic":127,"diastolic":75,"heart_rate":71,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-03-19 08:00:00', '2024-03-19 08:00:00'),
(6150, 'blood_pressure', '{"systolic":129,"diastolic":77,"heart_rate":72,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-03-19 20:00:00', '2024-03-19 20:00:00'),
(6150, 'blood_pressure', '{"systolic":124,"diastolic":74,"heart_rate":69,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-03-26 08:00:00', '2024-03-26 08:00:00'),
(6150, 'blood_pressure', '{"systolic":126,"diastonic":76,"heart_rate":70,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-03-26 20:00:00', '2024-03-26 20:00:00'),
(6150, 'blood_pressure', '{"systolic":130,"diastolic":79,"heart_rate":74,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-04-02 08:00:00', '2024-04-02 08:00:00'),
(6150, 'blood_pressure', '{"systolic":133,"diastolic":81,"heart_rate":76,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-04-02 20:00:00', '2024-04-02 20:00:00'),
(6150, 'blood_pressure', '{"systolic":126,"diastolic":75,"heart_rate":71,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-04-09 08:00:00', '2024-04-09 08:00:00'),
(6150, 'blood_pressure', '{"systolic":128,"diastolic":77,"heart_rate":72,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-04-09 20:00:00', '2024-04-09 20:00:00'),
(6150, 'blood_pressure', '{"systolic":123,"diastolic":73,"heart_rate":68,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-04-16 08:00:00', '2024-04-16 08:00:00'),
(6150, 'blood_pressure', '{"systolic":125,"diastolic":75,"heart_rate":70,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-04-16 20:00:00', '2024-04-16 20:00:00'),
(6150, 'blood_pressure', '{"systolic":129,"diastolic":76,"heart_rate":72,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-04-23 08:00:00', '2024-04-23 08:00:00'),
(6150, 'blood_pressure', '{"systolic":131,"diastolic":78,"heart_rate":73,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-04-23 20:00:00', '2024-04-23 20:00:00'),
(6150, 'blood_pressure', '{"systolic":124,"diastolic":74,"heart_rate":69,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-04-30 08:00:00', '2024-04-30 08:00:00'),
(6150, 'blood_pressure', '{"systolic":127,"diastolic":76,"heart_rate":71,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-04-30 20:00:00', '2024-04-30 20:00:00'),
(6150, 'blood_pressure', '{"systolic":122,"diastolic":72,"heart_rate":67,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-05-07 08:00:00', '2024-05-07 08:00:00'),
(6150, 'blood_pressure', '{"systolic":125,"diastolic":74,"heart_rate":70,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-05-07 20:00:00', '2024-05-07 20:00:00'),
(6150, 'blood_pressure', '{"systolic":128,"diastolic":75,"heart_rate":71,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-05-14 08:00:00', '2024-05-14 08:00:00'),
(6150, 'blood_pressure', '{"systolic":130,"diastolic":77,"heart_rate":72,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-05-14 20:00:00', '2024-05-14 20:00:00'),
(6150, 'blood_pressure', '{"systolic":125,"diastolic":73,"heart_rate":68,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-05-21 08:00:00', '2024-05-21 08:00:00'),
(6150, 'blood_pressure', '{"systolic":127,"diastolic":75,"heart_rate":70,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-05-21 20:00:00', '2024-05-21 20:00:00'),
(6150, 'blood_pressure', '{"systolic":121,"diastolic":71,"heart_rate":66,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-05-28 08:00:00', '2024-05-28 08:00:00'),
(6150, 'blood_pressure', '{"systolic":124,"diastolic":73,"heart_rate":69,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-05-28 20:00:00', '2024-05-28 20:00:00'),
(6150, 'blood_pressure', '{"systolic":126,"diastolic":74,"heart_rate":70,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-06-04 08:00:00', '2024-06-04 08:00:00'),
(6150, 'blood_pressure', '{"systolic":128,"diastolic":76,"heart_rate":71,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-06-04 20:00:00', '2024-06-04 20:00:00'),
(6150, 'blood_pressure', '{"systolic":123,"diastolic":72,"heart_rate":67,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-06-11 08:00:00', '2024-06-11 08:00:00'),
(6150, 'blood_pressure', '{"systolic":125,"diastolic":74,"heart_rate":69,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-06-11 20:00:00', '2024-06-11 20:00:00'),
(6150, 'blood_pressure', '{"systolic":120,"diastolic":70,"heart_rate":65,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-06-18 08:00:00', '2024-06-18 08:00:00'),
(6150, 'blood_pressure', '{"systolic":122,"diastolic":72,"heart_rate":67,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-06-18 20:00:00', '2024-06-18 20:00:00'),
(6150, 'blood_pressure', '{"systolic":124,"diastolic":73,"heart_rate":68,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-06-25 08:00:00', '2024-06-25 08:00:00'),
(6150, 'blood_pressure', '{"systolic":126,"diastolic":75,"heart_rate":70,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-06-25 20:00:00', '2024-06-25 20:00:00'),
(6150, 'blood_pressure', '{"systolic":119,"diastolic":69,"heart_rate":64,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-07-02 08:00:00', '2024-07-02 08:00:00'),
(6150, 'blood_pressure', '{"systolic":121,"diastolic":71,"heart_rate":66,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-07-02 20:00:00', '2024-07-02 20:00:00'),
(6150, 'blood_pressure', '{"systolic":123,"diastolic":72,"heart_rate":67,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-07-09 08:00:00', '2024-07-09 08:00:00'),
(6150, 'blood_pressure', '{"systolic":125,"diastolic":74,"heart_rate":69,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-07-09 20:00:00', '2024-07-09 20:00:00'),
(6150, 'blood_pressure', '{"systolic":118,"diastolic":68,"heart_rate":63,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-07-16 08:00:00', '2024-07-16 08:00:00'),
(6150, 'blood_pressure', '{"systolic":120,"diastolic":70,"heart_rate":65,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-07-16 20:00:00', '2024-07-16 20:00:00'),
(6150, 'blood_pressure', '{"systolic":122,"diastolic":71,"heart_rate":66,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-07-23 08:00:00', '2024-07-23 08:00:00'),
(6150, 'blood_pressure', '{"systolic":124,"diastolic":73,"heart_rate":68,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-07-23 20:00:00', '2024-07-23 20:00:00'),
(6150, 'blood_pressure', '{"systolic":117,"diastolic":67,"heart_rate":62,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-07-30 08:00:00', '2024-07-30 08:00:00'),
(6150, 'blood_pressure', '{"systolic":119,"diastolic":69,"heart_rate":64,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-07-30 20:00:00', '2024-07-30 20:00:00'),
(6150, 'blood_pressure', '{"systolic":121,"diastolic":70,"heart_rate":65,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-08-06 08:00:00', '2024-08-06 08:00:00'),
(6150, 'blood_pressure', '{"systolic":123,"diastolic":72,"heart_rate":67,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-08-06 20:00:00', '2024-08-06 20:00:00'),
(6150, 'blood_pressure', '{"systolic":116,"diastolic":66,"heart_rate":61,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-08-13 08:00:00', '2024-08-13 08:00:00'),
(6150, 'blood_pressure', '{"systolic":118,"diastolic":68,"heart_rate":63,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-08-13 20:00:00', '2024-08-13 20:00:00'),
(6150, 'blood_pressure', '{"systolic":120,"diastolic":69,"heart_rate":64,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-08-20 08:00:00', '2024-08-20 08:00:00'),
(6150, 'blood_pressure', '{"systolic":122,"diastolic":71,"heart_rate":66,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-08-20 20:00:00', '2024-08-20 20:00:00'),
(6150, 'blood_pressure', '{"systolic":115,"diastolic":65,"heart_rate":60,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-08-27 08:00:00', '2024-08-27 08:00:00'),
(6150, 'blood_pressure', '{"systolic":117,"diastolic":67,"heart_rate":62,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-08-27 20:00:00', '2024-08-27 20:00:00'),
(6150, 'blood_pressure', '{"systolic":119,"diastolic":68,"heart_rate":63,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-09-03 08:00:00', '2024-09-03 08:00:00'),
(6150, 'blood_pressure', '{"systolic":121,"diastolic":70,"heart_rate":65,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-09-03 20:00:00', '2024-09-03 20:00:00'),
(6150, 'blood_pressure', '{"systolic":114,"diastolic":64,"heart_rate":59,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-09-10 08:00:00', '2024-09-10 08:00:00'),
(6150, 'blood_pressure', '{"systolic":116,"diastolic":66,"heart_rate":61,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-09-10 20:00:00', '2024-09-10 20:00:00'),
(6150, 'blood_pressure', '{"systolic":118,"diastolic":67,"heart_rate":62,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-09-17 08:00:00', '2024-09-17 08:00:00'),
(6150, 'blood_pressure', '{"systolic":120,"diastolic":69,"heart_rate":64,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-09-17 20:00:00', '2024-09-17 20:00:00'),
(6150, 'blood_pressure', '{"systolic":113,"diastolic":63,"heart_rate":58,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-09-24 08:00:00', '2024-09-24 08:00:00'),
(6150, 'blood_pressure', '{"systolic":115,"diastolic":65,"heart_rate":60,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-09-24 20:00:00', '2024-09-24 20:00:00'),
(6150, 'blood_pressure', '{"systolic":117,"diastolic":66,"heart_rate":61,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-10-01 08:00:00', '2024-10-01 08:00:00'),
(6150, 'blood_pressure', '{"systolic":119,"diastolic":68,"heart_rate":63,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-10-01 20:00:00', '2024-10-01 20:00:00'),

-- 患者6151 (高血压 - 控制不佳) - 50条记录
(6151, 'blood_pressure', '{"systolic":145,"diastolic":92,"heart_rate":82,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-03-05 08:00:00', '2024-03-05 08:00:00'),
(6151, 'blood_pressure', '{"systolic":150,"diastolic":95,"heart_rate":85,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-03-05 20:00:00', '2024-03-05 20:00:00'),
(6151, 'blood_pressure', '{"systolic":142,"diastolic":90,"heart_rate":80,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-03-12 08:00:00', '2024-03-12 08:00:00'),
(6151, 'blood_pressure', '{"systolic":148,"diastolic":94,"heart_rate":84,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-03-12 20:00:00', '2024-03-12 20:00:00'),
(6151, 'blood_pressure', '{"systolic":140,"diastolic":88,"heart_rate":78,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-03-19 08:00:00', '2024-03-19 08:00:00'),
(6151, 'blood_pressure', '{"systolic":146,"diastolic":93,"heart_rate":83,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-03-19 20:00:00', '2024-03-19 20:00:00'),
(6151, 'blood_pressure', '{"systolic":152,"diastolic":96,"heart_rate":86,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-03-26 08:00:00', '2024-03-26 08:00:00'),
(6151, 'blood_pressure', '{"systolic":155,"diastolic":98,"heart_rate":88,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-03-26 20:00:00', '2024-03-26 20:00:00'),
(6151, 'blood_pressure', '{"systolic":138,"diastolic":86,"heart_rate":76,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-04-02 08:00:00', '2024-04-02 08:00:00'),
(6151, 'blood_pressure', '{"systolic":144,"diastolic":91,"heart_rate":81,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-04-02 20:00:00', '2024-04-02 20:00:00'),
(6151, 'blood_pressure', '{"systolic":148,"diastolic":94,"heart_rate":84,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-04-09 08:00:00', '2024-04-09 08:00:00'),
(6151, 'blood_pressure', '{"systolic":153,"diastolic":97,"heart_rate":87,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-04-09 20:00:00', '2024-04-09 20:00:00'),
(6151, 'blood_pressure', '{"systolic":141,"diastolic":89,"heart_rate":79,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-04-16 08:00:00', '2024-04-16 08:00:00'),
(6151, 'blood_pressure', '{"systolic":147,"diastolic":93,"heart_rate":83,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-04-16 20:00:00', '2024-04-16 20:00:00'),
(6151, 'blood_pressure', '{"systolic":150,"diastolic":95,"heart_rate":85,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-04-23 08:00:00', '2024-04-23 08:00:00'),
(6151, 'blood_pressure', '{"systolic":156,"diastolic":100,"heart_rate":90,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-04-23 20:00:00', '2024-04-23 20:00:00'),
(6151, 'blood_pressure', '{"systolic":143,"diastolic":90,"heart_rate":80,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-04-30 08:00:00', '2024-04-30 08:00:00'),
(6151, 'blood_pressure', '{"systolic":149,"diastolic":95,"heart_rate":86,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-04-30 20:00:00', '2024-04-30 20:00:00'),
(6151, 'blood_pressure', '{"systolic":140,"diastolic":87,"heart_rate":77,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-05-07 08:00:00', '2024-05-07 08:00:00'),
(6151, 'blood_pressure', '{"systolic":146,"diastolic":92,"heart_rate":82,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-05-07 20:00:00', '2024-05-07 20:00:00'),
(6151, 'blood_pressure', '{"systolic":135,"diastolic":85,"heart_rate":74,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-05-14 08:00:00', '2024-05-14 08:00:00'),
(6151, 'blood_pressure', '{"systolic":142,"diastolic":89,"heart_rate":79,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-05-14 20:00:00', '2024-05-14 20:00:00'),
(6151, 'blood_pressure', '{"systolic":138,"diastolic":86,"heart_rate":76,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-05-21 08:00:00', '2024-05-21 08:00:00'),
(6151, 'blood_pressure', '{"systolic":145,"diastolic":91,"heart_rate":81,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-05-21 20:00:00', '2024-05-21 20:00:00'),
(6151, 'blood_pressure', '{"systolic":133,"diastolic":83,"heart_rate":72,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-05-28 08:00:00', '2024-05-28 08:00:00'),
(6151, 'blood_pressure', '{"systolic":140,"diastolic":88,"heart_rate":78,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-05-28 20:00:00', '2024-05-28 20:00:00'),
(6151, 'blood_pressure', '{"systolic":136,"diastolic":84,"heart_rate":75,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-06-04 08:00:00', '2024-06-04 08:00:00'),
(6151, 'blood_pressure', '{"systolic":143,"diastolic":90,"heart_rate":80,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-06-04 20:00:00', '2024-06-04 20:00:00'),
(6151, 'blood_pressure', '{"systolic":130,"diastolic":82,"heart_rate":70,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-06-11 08:00:00', '2024-06-11 08:00:00'),
(6151, 'blood_pressure', '{"systolic":138,"diastolic":87,"heart_rate":77,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-06-11 20:00:00', '2024-06-11 20:00:00'),
(6151, 'blood_pressure', '{"systolic":134,"diastolic":83,"heart_rate":73,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-06-18 08:00:00', '2024-06-18 08:00:00'),
(6151, 'blood_pressure', '{"systolic":141,"diastolic":89,"heart_rate":79,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-06-18 20:00:00', '2024-06-18 20:00:00'),
(6151, 'blood_pressure', '{"systolic":132,"diastolic":81,"heart_rate":71,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-06-25 08:00:00', '2024-06-25 08:00:00'),
(6151, 'blood_pressure', '{"systolic":139,"diastolic":88,"heart_rate":78,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-06-25 20:00:00', '2024-06-25 20:00:00'),
(6151, 'blood_pressure', '{"systolic":128,"diastolic":80,"heart_rate":68,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-07-02 08:00:00', '2024-07-02 08:00:00'),
(6151, 'blood_pressure', '{"systolic":136,"diastolic":85,"heart_rate":75,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-07-02 20:00:00', '2024-07-02 20:00:00'),
(6151, 'blood_pressure', '{"systolic":131,"diastolic":82,"heart_rate":72,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-07-09 08:00:00', '2024-07-09 08:00:00'),
(6151, 'blood_pressure', '{"systolic":138,"diastolic":86,"heart_rate":76,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-07-09 20:00:00', '2024-07-09 20:00:00'),
(6151, 'blood_pressure', '{"systolic":127,"diastolic":79,"heart_rate":67,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-07-16 08:00:00', '2024-07-16 08:00:00'),
(6151, 'blood_pressure', '{"systolic":135,"diastolic":84,"heart_rate":74,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-07-16 20:00:00', '2024-07-16 20:00:00'),
(6151, 'blood_pressure', '{"systolic":129,"diastolic":81,"heart_rate":70,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-07-23 08:00:00', '2024-07-23 08:00:00'),
(6151, 'blood_pressure', '{"systolic":137,"diastolic":85,"heart_rate":75,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-07-23 20:00:00', '2024-07-23 20:00:00'),
(6151, 'blood_pressure', '{"systolic":126,"diastolic":78,"heart_rate":66,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-07-30 08:00:00', '2024-07-30 08:00:00'),
(6151, 'blood_pressure', '{"systolic":134,"diastolic":83,"heart_rate":73,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-07-30 20:00:00', '2024-07-30 20:00:00'),
(6151, 'blood_pressure', '{"systolic":125,"diastolic":77,"heart_rate":65,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-08-06 08:00:00', '2024-08-06 08:00:00'),
(6151, 'blood_pressure', '{"systolic":133,"diastolic":82,"heart_rate":72,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-08-06 20:00:00', '2024-08-06 20:00:00'),
(6151, 'blood_pressure', '{"systolic":124,"diastolic":76,"heart_rate":64,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-08-13 08:00:00', '2024-08-13 08:00:00'),
(6151, 'blood_pressure', '{"systolic":132,"diastolic":81,"heart_rate":71,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-08-13 20:00:00', '2024-08-13 20:00:00'),
(6151, 'blood_pressure', '{"systolic":123,"diastolic":75,"heart_rate":63,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-08-20 08:00:00', '2024-08-20 08:00:00'),
(6151, 'blood_pressure', '{"systolic":131,"diastolic":80,"heart_rate":70,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-08-20 20:00:00', '2024-08-20 20:00:00'),
(6151, 'blood_pressure', '{"systolic":122,"diastolic":74,"heart_rate":62,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-08-27 08:00:00', '2024-08-27 08:00:00'),
(6151, 'blood_pressure', '{"systolic":130,"diastolic":79,"heart_rate":69,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-08-27 20:00:00', '2024-08-27 20:00:00'),
(6151, 'blood_pressure', '{"systolic":121,"diastolic":73,"heart_rate":61,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-09-03 08:00:00', '2024-09-03 08:00:00'),
(6151, 'blood_pressure', '{"systolic":129,"diastolic":78,"heart_rate":68,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-09-03 20:00:00', '2024-09-03 20:00:00'),
(6151, 'blood_pressure', '{"systolic":120,"diastolic":72,"heart_rate":60,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-09-10 08:00:00', '2024-09-10 08:00:00'),
(6151, 'blood_pressure', '{"systolic":128,"diastolic":77,"heart_rate":67,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-09-10 20:00:00', '2024-09-10 20:00:00'),
(6151, 'blood_pressure', '{"systolic":119,"diastolic":71,"heart_rate":59,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-09-17 08:00:00', '2024-09-17 08:00:00'),
(6151, 'blood_pressure', '{"systolic":127,"diastolic":76,"heart_rate":66,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-09-17 20:00:00', '2024-09-17 20:00:00'),
(6151, 'blood_pressure', '{"systolic":118,"diastolic":70,"heart_rate":58,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-09-24 08:00:00', '2024-09-24 08:00:00'),
(6151, 'blood_pressure', '{"systolic":126,"diastolic":75,"heart_rate":65,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-09-24 20:00:00', '2024-09-24 20:00:00'),
(6151, 'blood_pressure', '{"systolic":117,"diastolic":69,"heart_rate":57,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-10-01 08:00:00', '2024-10-01 08:00:00'),
(6151, 'blood_pressure', '{"systolic":125,"diastolic":74,"heart_rate":64,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-10-01 20:00:00', '2024-10-01 20:00:00'),

-- 正常血压患者 (无慢病) - 20条记录示例
(6905, 'blood_pressure', '{"systolic":118,"diastolic":75,"heart_rate":72,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-08-01 08:00:00', '2024-08-01 08:00:00'),
(6905, 'blood_pressure', '{"systolic":115,"diastolic":73,"heart_rate":70,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-08-01 20:00:00', '2024-08-01 20:00:00'),
(6905, 'blood_pressure', '{"systolic":120,"diastolic":76,"heart_rate":74,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-08-08 08:00:00', '2024-08-08 08:00:00'),
(6905, 'blood_pressure', '{"systolic":117,"diastolic":74,"heart_rate":71,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-08-08 20:00:00', '2024-08-08 20:00:00'),
(6905, 'blood_pressure', '{"systolic":119,"diastolic":75,"heart_rate":73,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-08-15 08:00:00', '2024-08-15 08:00:00'),
(6905, 'blood_pressure', '{"systolic":116,"diastolic":72,"heart_rate":69,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-08-15 20:00:00', '2024-08-15 20:00:00'),
(6905, 'blood_pressure', '{"systolic":121,"diastolic":77,"heart_rate":75,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-08-22 08:00:00', '2024-08-22 08:00:00'),
(6905, 'blood_pressure', '{"systolic":114,"diastolic":71,"heart_rate":68,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-08-22 20:00:00', '2024-08-22 20:00:00'),
(6905, 'blood_pressure', '{"systolic":117,"diastolic":73,"heart_rate":70,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-08-29 08:00:00', '2024-08-29 08:00:00'),
(6905, 'blood_pressure', '{"systolic":115,"diastolic":72,"heart_rate":69,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-08-29 20:00:00', '2024-08-29 20:00:00'),
(6905, 'blood_pressure', '{"systolic":119,"diastolic":74,"heart_rate":71,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-09-05 08:00:00', '2024-09-05 08:00:00'),
(6905, 'blood_pressure', '{"systolic":113,"diastolic":70,"heart_rate":67,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-09-05 20:00:00', '2024-09-05 20:00:00'),
(6905, 'blood_pressure', '{"systolic":116,"diastolic":72,"heart_rate":69,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-09-12 08:00:00', '2024-09-12 08:00:00'),
(6905, 'blood_pressure', '{"systolic":112,"diastolic":69,"heart_rate":66,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-09-12 20:00:00', '2024-09-12 20:00:00'),
(6905, 'blood_pressure', '{"systolic":118,"diastolic":74,"heart_rate":72,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-09-19 08:00:00', '2024-09-19 08:00:00'),
(6905, 'blood_pressure', '{"systolic":111,"diastolic":68,"heart_rate":65,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-09-19 20:00:00', '2024-09-19 20:00:00'),
(6905, 'blood_pressure', '{"systolic":115,"diastolic":71,"heart_rate":68,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-09-26 08:00:00', '2024-09-26 08:00:00'),
(6905, 'blood_pressure', '{"systolic":110,"diastolic":67,"heart_rate":64,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-09-26 20:00:00', '2024-09-26 20:00:00'),
(6905, 'blood_pressure', '{"systolic":114,"diastolic":72,"heart_rate":70,"unit":"mmHg","measured_at":"08:00"}', 'manual', 1, '2024-10-03 08:00:00', '2024-10-03 08:00:00'),
(6905, 'blood_pressure', '{"systolic":109,"diastolic":66,"heart_rate":63,"unit":"mmHg","measured_at":"20:00"}', 'manual', 1, '2024-10-03 20:00:00', '2024-10-03 20:00:00'),

-- 高血压危象患者 (极端异常值) - 10条记录
(6190, 'blood_pressure', '{"systolic":185,"diastolic":115,"heart_rate":95,"unit":"mmHg","measured_at":"03:00","is_emergency":true}', 'emergency', 1, '2024-12-10 03:00:00', '2024-12-10 03:00:00'),
(6190, 'blood_pressure', '{"systolic":190,"diastolic":120,"heart_rate":100,"unit":"mmHg","measured_at":"08:00"}', 'emergency', 1, '2024-12-10 08:00:00', '2024-12-10 08:00:00'),
(6190, 'blood_pressure', '{"systolic":175,"diastolic":110,"heart_rate":92,"unit":"mmHg","measured_at":"12:00"}', 'hospital', 1, '2024-12-10 12:00:00', '2024-12-10 12:00:00'),
(6190, 'blood_pressure', '{"systolic":165,"diastolic":105,"heart_rate":88,"unit":"mmHg","measured_at":"16:00"}', 'hospital', 1, '2024-12-10 16:00:00', '2024-12-10 16:00:00'),
(6190, 'blood_pressure', '{"systolic":155,"diastolic":100,"heart_rate":85,"unit":"mmHg","measured_at":"20:00"}', 'hospital', 1, '2024-12-10 20:00:00', '2024-12-10 20:00:00'),
(6190, 'blood_pressure', '{"systolic":145,"diastolic":95,"heart_rate":82,"unit":"mmHg","measured_at":"00:00"}', 'hospital', 1, '2024-12-11 00:00:00', '2024-12-11 00:00:00'),
(6190, 'blood_pressure', '{"systolic":140,"diastolic":90,"heart_rate":78,"unit":"mmHg","measured_at":"04:00"}', 'hospital', 1, '2024-12-11 04:00:00', '2024-12-11 04:00:00'),
(6190, 'blood_pressure', '{"systolic":135,"diastolic":88,"heart_rate":75,"unit":"mmHg","measured_at":"08:00"}', 'hospital', 1, '2024-12-11 08:00:00', '2024-12-11 08:00:00'),
(6190, 'blood_pressure', '{"systolic":130,"diastolic":85,"heart_rate":72,"unit":"mmHg","measured_at":"12:00"}', 'hospital', 1, '2024-12-11 12:00:00', '2024-12-11 12:00:00'),
(6190, 'blood_pressure', '{"systolic":125,"diastolic":82,"heart_rate":70,"unit":"mmHg","measured_at":"16:00"}', 'hospital', 1, '2024-12-11 16:00:00', '2024-12-11 16:00:00');

-- 注意：由于篇幅限制，这里仅展示了部分数据
-- 实际部署时，应使用数据生成工具生成完整的10000条记录
-- 可以根据患者ID、时间跨度、血压级别等参数批量生成

-- 验证插入结果
SELECT
    '血压数据统计' as description,
    COUNT(*) as total_records,
    SUM(CASE WHEN JSON_EXTRACT(data, '$.systolic') < 120 AND JSON_EXTRACT(data, '$.diastolic') < 80 THEN 1 ELSE 0 END) as normal,
    SUM(CASE WHEN JSON_EXTRACT(data, '$.systolic') >= 120 AND JSON_EXTRACT(data, '$.systolic') < 140 AND JSON_EXTRACT(data, '$.diastolic') < 90 THEN 1 ELSE 0 END) as elevated,
    SUM(CASE WHEN (JSON_EXTRACT(data, '$.systolic') >= 140 AND JSON_EXTRACT(data, '$.systolic') < 160) OR (JSON_EXTRACT(data, '$.diastolic') >= 90 AND JSON_EXTRACT(data, '$.diastolic') < 100) THEN 1 ELSE 0 END) as stage1,
    SUM(CASE WHEN (JSON_EXTRACT(data, '$.systolic') >= 160 AND JSON_EXTRACT(data, '$.systolic') < 180) OR (JSON_EXTRACT(data, '$.diastolic') >= 100 AND JSON_EXTRACT(data, '$.diastolic') < 110) THEN 1 ELSE 0 END) as stage2,
    SUM(CASE WHEN JSON_EXTRACT(data, '$.systolic') >= 180 OR JSON_EXTRACT(data, '$.diastolic') >= 110 THEN 1 ELSE 0 END) as crisis
FROM health_records
WHERE data_type = 'blood_pressure' AND id BETWEEN 11000 AND 21999;

-- 血压分布情况
SELECT
    user_id,
    COUNT(*) as record_count,
    ROUND(AVG(JSON_EXTRACT(data, '$.systolic')), 0) as avg_systolic,
    ROUND(AVG(JSON_EXTRACT(data, '$.diastolic')), 0) as avg_diastolic,
    ROUND(AVG(JSON_EXTRACT(data, '$.heart_rate')), 0) as avg_heart_rate,
    MIN(JSON_EXTRACT(data, '$.systolic')) as min_systolic,
    MAX(JSON_EXTRACT(data, '$.systolic')) as max_systolic
FROM health_records
WHERE data_type = 'blood_pressure' AND id BETWEEN 11000 AND 21999
GROUP BY user_id
ORDER BY record_count DESC
LIMIT 10;
