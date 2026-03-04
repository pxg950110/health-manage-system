-- ============================================
-- 边缘场景预警测试数据
-- 文件: 43_edge_alerts.sql
-- 描述: 各种边界情况和异常场景的预警记录
-- 数据量: 100条
-- ID范围: 57000-57099
-- ============================================

-- 边缘场景预警表
DROP TABLE IF EXISTS edge_alerts;
CREATE TABLE edge_alerts (
    id BIGINT PRIMARY KEY,
    patient_id INT,
    patient_name VARCHAR(50),
    alert_type VARCHAR(50),
    edge_case_type VARCHAR(50),
    description TEXT,
    alert_data JSON,
    expected_action TEXT,
    actual_result TEXT,
    test_scenario VARCHAR(100),
    created_at DATETIME,
    resolved_at DATETIME
);

-- 边缘场景分类：
-- 1. 极值边界: 超出常规范围的极端数值
-- 2. 数据异常: 缺失、无效或格式错误的数据
-- 3. 时序异常: 异常的时间序列模式
-- 4. 并发冲突: 同时发生多个预警
-- 5. 系统边界: 系统容量和性能边界

INSERT INTO edge_alerts (id, patient_id, patient_name, alert_type, edge_case_type, description, alert_data, expected_action, actual_result, test_scenario, created_at, resolved_at) VALUES
-- 极值边界测试 (20条)
(57000, 6001, '张三', 'blood_pressure', 'extreme_high', '收缩压达到记录最高值', '{"systolic":280,"diastolic":150,"heart_rate":120,"measurement_method":"automatic"}', '立即触发最高级别预警并建议紧急就医', '正确触发critical级别预警', '血压极值上限测试', '2024-08-20 06:00:00', '2024-08-20 06:30:00'),
(57001, 6002, '李四', 'blood_pressure', 'extreme_low', '收缩压达到记录最低值', '{"systolic":50,"diastolic":30,"heart_rate":45,"measurement_method":"automatic"}', '触发低血压休克预警', '正确触发critical级别预警', '血压极值下限测试', '2024-08-20 07:00:00', '2024-08-20 07:20:00'),
(57002, 6035, '王秀英', 'blood_glucose', 'extreme_high', '血糖达到危险高值', '{"glucose":45.8,"measurement_type":"post_meal","meal_time":"2h"}', '触发高血糖昏迷预警', '正确触发critical级别预警', '血糖极值上限测试', '2024-08-20 08:00:00', '2024-08-20 08:45:00'),
(57003, 6015, '赵丽', 'blood_glucose', 'extreme_low', '血糖达到危险低值', '{"glucose":1.1,"measurement_type":"fasting","meal_time":"empty"}', '触发严重低血糖预警', '正确触发critical级别预警', '血糖极值下限测试', '2024-08-20 09:00:00', '2024-08-20 09:15:00'),
(57004, 6050, '孙军', 'heart_rate', 'extreme_high', '心率达到极值', '{"heart_rate":220,"blood_pressure_systolic":140,"blood_pressure_diastolic":90,"activity":"resting"}', '触发心动过速预警', '正确触发high级别预警', '心率极值测试', '2024-08-20 10:00:00', '2024-08-20 10:30:00'),
(57005, 6065, '周梅', 'heart_rate', 'extreme_low', '心率低于正常范围', '{"heart_rate":28,"blood_pressure_systolic":90,"blood_pressure_diastolic":60,"activity":"resting"}', '触发心动过缓预警', '正确触发critical级别预警', '心率过低测试', '2024-08-20 11:00:00', '2024-08-20 11:20:00'),
(57006, 6020, '刘强', 'temperature', 'extreme_high', '体温达到危险高值', '{"temperature":42.8,"measurement_method":"oral","symptoms":"convulsion"}', '触发超高热预警', '正确触发critical级别预警', '体温极值测试', '2024-08-20 12:00:00', '2024-08-20 12:30:00'),
(57007, 6040, '吴芳', 'temperature', 'extreme_low', '体温低于正常范围', '{"temperature":32.5,"measurement_method":"oral","symptoms":"shivering"}', '触发体温过低预警', '正确触发high级别预警', '体温过低测试', '2024-08-20 13:00:00', '2024-08-20 13:25:00'),
(57008, 6070, '郑杰', 'spo2', 'extreme_low', '血氧饱和度极低', '{"spo2":58,"heart_rate":110,"breathing_rate":32,"supplemental_oxygen":true}', '触发严重缺氧预警', '正确触发critical级别预警', '血氧极值测试', '2024-08-20 14:00:00', '2024-08-20 14:10:00'),
(57009, 6080, '冯丽', 'weight', 'extreme_change', '体重急剧变化', '{"weight":45.2,"previous_weight":68.5,"change_days":7,"change_percentage":-34}', '触发体重急剧下降预警', '正确触发high级别预警', '体重急剧变化测试', '2024-08-20 15:00:00', '2024-08-20 15:40:00'),
(57010, 6025, '陈明', 'medication', 'extreme_dose', '药物剂量极大', '{"drug_name":"胰岛素","prescribed_dose":60,"actual_dose":120,"unit":"IU","frequency":"daily"}', '触发药物过量预警', '正确触发critical级别预警', '药物过量测试', '2024-08-20 16:00:00', '2024-08-20 16:20:00'),
(57011, 6045, '杨静', 'medication', 'extreme_frequency', '服药频率异常', '{"drug_name":"降压药","prescribed_frequency":"每日1次","actual_taken":"5次","time_window":"24h"}', '触发用药频率异常预警', '正确触发high级别预警', '用药频率异常测试', '2024-08-20 17:00:00', '2024-08-20 17:30:00'),
(57012, 6010, '黄伟', 'blood_pressure', 'boundary_value', '收缩压恰好达到临界值', '{"systolic":140,"diastolic":89,"heart_rate":72}', '触发预警边界值测试', '正确触发medium级别预警', '收缩压临界值测试', '2024-08-20 18:00:00', '2024-08-20 18:15:00'),
(57013, 6030, '朱红', 'blood_pressure', 'boundary_value', '舒张压恰好达到临界值', '{"systolic":138,"diastolic":90,"heart_rate":75}', '触发预警边界值测试', '正确触发medium级别预警', '舒张压临界值测试', '2024-08-20 19:00:00', '2024-08-20 19:20:00'),
(57014, 6055, '林涛', 'blood_glucose', 'boundary_value', '空腹血糖临界值', '{"glucose":7.0,"measurement_type":"fasting","meal_time":"empty"}', '触发糖尿病诊断临界值', '正确触发low级别预警', '空腹血糖临界值测试', '2024-08-20 20:00:00', '2024-08-20 20:30:00'),
(57015, 6075, '徐敏', 'blood_glucose', 'boundary_value', '餐后血糖临界值', '{"glucose":11.0,"measurement_type":"post_meal","meal_time":"2h"}', '触发糖耐量异常临界值', '正确触发medium级别预警', '餐后血糖临界值测试', '2024-08-20 21:00:00', '2024-08-20 21:25:00'),
(57016, 6008, '马超', 'heart_rate', 'boundary_value', '心率临界高值', '{"heart_rate":100,"blood_pressure_systolic":130,"blood_pressure_diastolic":85}', '触发心率临界值', '正确触发low级别预警', '心率临界高值测试', '2024-08-20 22:00:00', '2024-08-20 22:15:00'),
(57017, 6038, '梁娟', 'heart_rate', 'boundary_value', '心率临界低值', '{"heart_rate":60,"blood_pressure_systolic":120,"blood_pressure_diastolic":80}', '触发心率临界值', '正确触发low级别预警', '心率临界低值测试', '2024-08-20 23:00:00', '2024-08-20 23:20:00'),
(57018, 6060, '谢辉', 'spo2', 'boundary_value', '血氧临界值', '{"spo2":90,"heart_rate":85,"breathing_rate":18,"altitude":"sea_level"}', '触发血氧临界值', '正确触发medium级别预警', '血氧临界值测试', '2024-08-21 00:00:00', '2024-08-21 00:30:00'),
(57019, 6085, '韩雪', ' bmi ', 'extreme_value', 'BMI极值', '{"weight":45,"height":1.55,"bmi":18.7,"previous_bmi":28.5}', '触发BMI急剧变化预警', '正确触发medium级别预警', 'BMI极值测试', '2024-08-21 01:00:00', '2024-08-21 01:25:00'),

-- 数据异常测试 (20条)
(57020, 6005, '王建国', 'data_quality', 'missing_value', '血压数据缺失关键字段', '{"systolic":null,"diastolic":85,"heart_rate":72,"device":"BP_monitor_001"}', '触发数据缺失预警', '正确识别并触发data_quality预警', '缺失值测试', '2024-08-21 02:00:00', '2024-08-21 02:15:00'),
(57021, 6012, '李娜', 'data_quality', 'invalid_value', '血压值超出生理可能范围', '{"systolic":350,"diastolic":200,"heart_rate":80}', '触发无效数据预警', '正确识别异常数据并标记', '无效值测试', '2024-08-21 03:00:00', '2024-08-21 03:20:00'),
(57022, 6028, '孙刚', 'data_quality', 'negative_value', '出现负数的生理指标', '{"weight":-5.2,"height":1.75,"age":45}', '触发数据格式异常预警', '正确识别负值异常', '负值测试', '2024-08-21 04:00:00', '2024-08-21 04:15:00'),
(57023, 6042, '周艳', 'data_quality', 'zero_value', '心率为零但患者有活动记录', '{"heart_rate":0,"blood_pressure_systolic":120,"blood_pressure_diastolic":80,"activity":"walking"}', '触发数据矛盾预警', '正确识别逻辑矛盾', '零值矛盾测试', '2024-08-21 05:00:00', '2024-08-21 05:20:00'),
(57024, 6058, '吴强', 'data_quality', 'format_error', '日期格式异常', '{"measurement_date":"2024-13-45","blood_pressure":"120/80"}', '触发日期格式错误预警', '正确识别日期格式异常', '日期格式测试', '2024-08-21 06:00:00', '2024-08-21 06:25:00'),
(57025, 6072, '郑红', 'data_quality', 'null_json', 'JSON数据解析失败', '{"raw_data":"<corrupted_data>","parse_error":"unexpected_token"}', '触发数据解析异常预警', '正确处理JSON解析错误', 'JSON解析测试', '2024-08-21 07:00:00', '2024-08-21 07:15:00'),
(57026, 6003, '冯涛', 'data_quality', 'duplicate_record', '短时间内重复提交相同数据', '{"records":[{"timestamp":"2024-08-21 08:00:00","bp":"120/80"},{"timestamp":"2024-08-21 08:00:00","bp":"120/80"}]}', '触发重复数据预警', '正确识别并去重', '重复数据测试', '2024-08-21 08:00:00', '2024-08-21 08:10:00'),
(57027, 6018, '陈霞', 'data_quality', 'future_timestamp', '数据时间戳为未来时间', '{"measurement_date":"2025-12-31","blood_pressure":"130/85"}', '触发时间异常预警', '正确识别未来时间戳', '未来时间测试', '2024-08-21 09:00:00', '2024-08-21 09:15:00'),
(57028, 6032, '杨军', 'data_quality', 'stale_data', '使用过期的历史数据', '{"data_date":"2023-01-01","current_date":"2024-08-21","age_days":603}', '触发数据过期预警', '正确识别过期数据', '过期数据测试', '2024-08-21 10:00:00', '2024-08-21 10:20:00'),
(57029, 6048, '朱丽', 'data_quality', 'inconsistent_unit', '单位混用导致数据异常', '{"glucose_value":120,"unit":"mg/dL","expected_unit":"mmol/L","converted":6.68}', '触发单位不一致预警', '正确处理单位转换', '单位不一致测试', '2024-08-21 11:00:00', '2024-08-21 11:30:00'),
(57030, 6062, '林峰', 'data_quality', 'out_of_order', '时间序列数据乱序', '{"readings":[{"time":"08:00","value":120},{"time":"07:00","value":125},{"time":"09:00","value":118}]}', '触发时序异常预警', '正确处理乱序数据', '时序乱序测试', '2024-08-21 12:00:00', '2024-08-21 12:15:00'),
(57031, 6078, '徐芳', 'data_quality', 'special_characters', '数据包含特殊字符', '{"patient_name":"患者<script>alert(1)</script>","diagnosis":"HTML注入"}', '触发安全异常预警', '正确过滤特殊字符', '特殊字符测试', '2024-08-21 13:00:00', '2024-08-21 13:20:00'),
(57032, 6002, '马明', 'data_quality', 'overflow_value', '数值溢出', '{"value":999999999999999999999,"field":"glucose"}', '触发数值溢出预警', '正确处理溢出', '数值溢出测试', '2024-08-21 14:00:00', '2024-08-21 14:25:00'),
(57033, 6022, '梁伟', 'data_quality', 'encoding_error', '字符编码异常', '{"name":"æ‚¨å¥½","encoding_detected":"UTF-8","expected":"GBK"}', '触发编码异常预警', '正确处理编码问题', '编码错误测试', '2024-08-21 15:00:00', '2024-08-21 15:15:00'),
(57034, 6038, '谢静', 'data_quality', 'truncated_data', '数据截断不完整', '{"glucose":"7.","incomplete":true}', '触发数据不完整预警', '正确识别截断数据', '数据截断测试', '2024-08-21 16:00:00', '2024-08-21 16:20:00'),
(57035, 6052, '韩强', 'data_quality', 'mismatched_type', '数据类型不匹配', '{"blood_pressure":"one hundred twenty","expected_type":"number"}', '触发类型不匹配预警', '正确处理类型错误', '类型不匹配测试', '2024-08-21 17:00:00', '2024-08-21 17:25:00'),
(57036, 6068, '唐红', 'data_quality', 'null_array', '数组字段为空', '{"medications":[],"prescription_id":12345}', '触发空数组预警', '正确处理空数组', '空数组测试', '2024-08-21 18:00:00', '2024-08-21 18:15:00'),
(57037, 6082, '董伟', 'data_quality', 'circular_reference', '循环引用数据', '{"patient_id":6082,"referrer_id":6082}', '触发循环引用预警', '正确检测循环引用', '循环引用测试', '2024-08-21 19:00:00', '2024-08-21 19:20:00'),
(57038, 6007, '邓芳', 'data_quality', 'malformed_json', 'JSON格式错误', '{"glucose":120,"timestamp":"2024-08-21"', '触发JSON格式错误预警', '正确处理格式错误', 'JSON格式测试', '2024-08-21 20:00:00', '2024-08-21 20:15:00'),
(57039, 6025, '许刚', 'data_quality', 'empty_string', '关键字段为空字符串', '{"diagnosis":"","treatment":"normal"}', '触发空字段预警', '正确识别空字符串', '空字符串测试', '2024-08-21 21:00:00', '2024-08-21 21:25:00'),

-- 时序异常测试 (20条)
(57040, 6015, '何丽', 'time_series', 'rapid_fluctuation', '血压在短时间内剧烈波动', '{"readings":[{"time":"08:00","systolic":120},{"time":"09:00","systolic":180},{"time":"10:00","systolic":115}],"change_rate":50}', '触发快速波动预警', '正确检测异常波动', '快速波动测试', '2024-08-21 22:00:00', '2024-08-21 22:30:00'),
(57041, 6035, '吕强', 'time_series', 'sustained_elevation', '血压持续升高超过24小时', '{"duration_hours":30,"elevated_readings":15,"threshold_systolic":140}', '触发持续升高预警', '正确识别持续异常', '持续升高测试', '2024-08-21 23:00:00', '2024-08-22 00:00:00'),
(57042, 6045, '苏娟', 'time_series', 'diurnal_pattern', '夜间血压异常升高', '{"daytime_avg":125,"nighttime_avg":145,"dip_percentage":-16,"expected_dip":10}', '触发昼夜节律异常预警', '正确识别节律异常', '昼夜节律测试', '2024-08-22 01:00:00', '2024-08-22 01:30:00'),
(57043, 6060, '卢伟', 'time_series', 'no_variation', '心率完全无变化', '{"readings":[72,72,72,72,72,72],"duration_hours":6,"std_dev":0}', '触发数据无变化预警', '正确识别无变化异常', '无变化测试', '2024-08-22 02:00:00', '2024-08-22 02:20:00'),
(57044, 6075, '蒋敏', 'time_series', 'step_change', '血糖突然出现阶梯式变化', '{"before_avg":7.5,"after_avg":12.5,"change_time":"2024-08-22 03:00","change_magnitude":5}', '触发阶梯变化预警', '正确检测阶梯变化', '阶梯变化测试', '2024-08-22 03:00:00', '2024-08-22 03:30:00'),
(57045, 6005, '蔡芳', 'time_series', 'oscillation', '数值持续震荡', '{"readings":[120,150,115,145,110,148],"amplitude":38,"frequency_minutes":30}', '触发震荡预警', '正确识别震荡模式', '震荡模式测试', '2024-08-22 04:00:00', '2024-08-22 04:25:00'),
(57046, 6020, '贾刚', 'time_series', 'intermittent_missing', '间歇性数据缺失', '{"expected_readings":24,"actual_readings":12,"missing_pattern":"every_other"}', '触发间歇性缺失预警', '正确识别缺失模式', '间歇性缺失测试', '2024-08-22 05:00:00', '2024-08-22 05:20:00'),
(57047, 6035, '丁静', 'time_series', 'post_meal_spike', '餐后血糖异常飙升', '{"fasting":6.5,"peak_1h":18.5,"peak_2h":15.2,"expected_max":11.1}', '触发餐后飙升预警', '正确识别异常飙升', '餐后飙升测试', '2024-08-22 06:00:00', '2024-08-22 06:30:00'),
(57048, 6050, '薛伟', 'time_series', 'early_morning_surge', '清晨血压激增', '{"sleeping_avg":110,"morning_surge":175,"surge_time":"06:00","increase_percentage":59}', '触发清晨激增预警', '正确识别晨峰现象', '晨峰测试', '2024-08-22 07:00:00', '2024-08-22 07:25:00'),
(57049, 6065, '叶红', 'time_series', 'delayed_response', '血糖对药物反应延迟', '{"medication_time":"08:00","effect_start_time":"12:00","delay_hours":4,"expected_delay":1}', '触发延迟反应预警', '正确识别延迟响应', '延迟反应测试', '2024-08-22 08:00:00', '2024-08-22 08:30:00'),
(57050, 6080, '阎强', 'time_series', 'rebound', '停药后反跳现象', '{"before_stop":125,"after_stop":165,"rebound_time":"48h","medication":"降压药"}', '触发反跳预警', '正确识别反跳现象', '反跳测试', '2024-08-22 09:00:00', '2024-08-22 09:30:00'),
(57051, 6008, '余丽', 'time_series', 'pseudo_regular', '过度规律的数据模式', '{"readings":[120,120,120,121,120,120,120],"variance":0.1}', '触发伪规律预警', '正确识别人工数据特征', '伪规律测试', '2024-08-22 10:00:00', '2024-08-22 10:20:00'),
(57052, 6022, '潘刚', 'time_series', 'weekend_effect', '周末与工作日模式差异', '{"weekday_avg_bp":130,"weekend_avg_bp":150,"difference":20}', '触发周末效应预警', '正确识别周末模式', '周末效应测试', '2024-08-22 11:00:00', '2024-08-22 11:25:00'),
(57053, 6042, '金芳', 'time_series', 'seasonal_pattern', '季节性血压变化', '{"winter_avg":145,"summer_avg":125,"season":"winter","change_from_baseline":20}', '触发季节性预警', '正确识别季节模式', '季节性测试', '2024-08-22 12:00:00', '2024-08-22 12:30:00'),
(57054, 6058, '魏伟', 'time_series', 'exercise_response', '运动后异常反应', '{"pre_exercise":130,"post_exercise":180,"recovery_time_minutes":60}', '触发运动反应异常预警', '正确识别异常反应', '运动反应测试', '2024-08-22 13:00:00', '2024-08-22 13:20:00'),
(57055, 6072, '陶娟', 'time_series', 'stress_pattern', '压力相关变化', '{"stress_event":"工作_deadline","bp_before":120,"bp_during":155,"bp_after":125}', '触发压力预警', '正确识别压力影响', '压力模式测试', '2024-08-22 14:00:00', '2024-08-22 14:25:00'),
(57056, 6002, '姜强', 'time_series', 'medication_timing', '服药时间不规律', '{"scheduled_times":["08:00","20:00"],"actual_times":["08:05","21:30","07:45","20:00"],"std_dev":45}', '触发服药不规律预警', '正确识别时间不规律', '服药时间测试', '2024-08-22 15:00:00', '2024-08-22 15:30:00'),
(57057, 6018, '范敏', 'time_series', 'white_coat', '白大衣高血压现象', '{"clinic_bp":155,"home_bp":125,"difference":30}', '触发白大衣效应预警', '正确识别白大衣效应', '白大衣效应测试', '2024-08-22 16:00:00', '2024-08-22 16:20:00'),
(57058, 6032, '方伟', 'time_series', 'masked_hypertension', '隐匿性高血压', '{"clinic_bp":130,"home_bp":150,"difference":-20}', '触发隐匿性高血压预警', '正确识别隐匿性高血压', '隐匿性高血压测试', '2024-08-22 17:00:00', '2024-08-22 17:30:00'),
(57059, 6048, '石芳', 'time_series', 'circadian_disruption', '昼夜节律紊乱', '{"sleep_time":"02:00","wake_time":"10:00","night_bp":140,"day_bp":135,"dip_percentage":-3.7}', '触发节律紊乱预警', '正确识别节律紊乱', '节律紊乱测试', '2024-08-22 18:00:00', '2024-08-22 18:25:00'),

-- 并发冲突测试 (20条)
(57060, 6060, '任刚', 'concurrent', 'multiple_alerts', '同时触发多个预警', '{"alerts":[{"type":"blood_pressure","severity":"high"},{"type":"blood_glucose","severity":"medium"},{"type":"heart_rate","severity":"low"}]}', '触发多预警并发处理', '正确处理多个并发预警', '多预警并发测试', '2024-08-22 19:00:00', '2024-08-22 19:40:00'),
(57061, 6075, '姚丽', 'concurrent', 'critical_race', '同一患者同一时间多个critical预警', '{"critical_alerts":[{"type":"bp","value":"185/115"},{"type":"glucose","value":"3.2"},{"type":"spo2","value":85}]}', '触发紧急优先级处理', '正确按优先级处理', '多critical并发测试', '2024-08-22 20:00:00', '2024-08-22 20:15:00'),
(57062, 6005, '邵伟', 'concurrent', 'notification_flood', '短时间内大量预警通知', '{"alert_count_24h":50,"notification_count":50,"threshold":10}', '触发通知洪水预警', '正确启用通知限流', '通知洪水测试', '2024-08-22 21:00:00', '2024-08-22 21:30:00'),
(57063, 6020, '邹芳', 'concurrent', 'device_conflict', '多个设备同时上报数据冲突', '{"devices":["watch_001","bp_monitor_002","glucometer_003"],"conflicting_values":[125,140,132]}', '触发设备冲突预警', '正确处理设备冲突', '设备冲突测试', '2024-08-22 22:00:00', '2024-08-22 22:20:00'),
(57064, 6035, '熊强', 'concurrent', 'caregiver_conflict', '多个医生同时干预同一患者', '{"caregivers":["5030","5035","5040"],"interventions":3,"time_window":"5min"}', '触发干预冲突预警', '正确协调多医生干预', '医生冲突测试', '2024-08-22 23:00:00', '2024-08-22 23:25:00'),
(57065, 6050, '金敏', 'concurrent', 'medication_interaction', '多种药物同时使用风险', '{"medications":["阿司匹林","华法林","硝酸甘油"],"interaction_risk":"high","bleeding_risk":"very_high"}', '触发药物相互作用预警', '正确识别药物相互作用', '药物相互作用测试', '2024-08-22 23:30:00', '2024-08-23 00:00:00'),
(57066, 6065, '陆伟', 'concurrent', 'diagnosis_conflict', '相互冲突的诊断结果', '{"diagnosis1":"低血糖","diagnosis2":"高血糖","conflict_type":"contradictory"}', '触发诊断冲突预警', '正确标记诊断冲突', '诊断冲突测试', '2024-08-23 01:00:00', '2024-08-23 01:30:00'),
(57067, 6080, '郝娟', 'concurrent', 'treatment_conflict', '治疗方案冲突', '{"treatments":[{"type":"increase_bp","drug":"升压药"},{"type":"decrease_bp","drug":"降压药"}]}', '触发治疗冲突预警', '正确识别治疗冲突', '治疗冲突测试', '2024-08-23 02:00:00', '2024-08-23 02:25:00'),
(57068, 6008, '孔刚', 'concurrent', 'alert_storm', '预警风暴-连续触发', '{"consecutive_alerts":20,"time_span_minutes":30,"same_type":true}', '触发预警风暴处理', '正确启用风暴保护', '预警风暴测试', '2024-08-23 03:00:00', '2024-08-23 03:20:00'),
(57069, 6022, '白丽', 'concurrent', 'resource_limit', '系统资源达到限制', '{"active_alerts":10000,"pending_notifications":5000,"system_load":95}', '触发资源限制预警', '正确启用资源保护', '资源限制测试', '2024-08-23 04:00:00', '2024-08-23 04:15:00'),
(57070, 6038, '崔芳', 'concurrent', 'duplicate_intervention', '重复干预同一预警', '{"alert_id":52000,"interventions":["5030","5030","5035"],"duplicates":1}', '触发重复干预预警', '正确去重干预', '重复干预测试', '2024-08-23 05:00:00', '2024-08-23 05:20:00'),
(57071, 6052, '康伟', 'concurrent', 'escalation_conflict', '预警升级与降级同时发生', '{"alert_id":52001,"actions":["escalate_to_critical","downgrade_to_medium"]}'}', '触发升级冲突预警', '正确处理升级冲突', '升级冲突测试', '2024-08-23 06:00:00', '2024-08-23 06:25:00'),
(57072, 6068, '毛敏', 'concurrent', 'status_conflict', '同一预警状态不一致', '{"alert_statuses":["pending","in_progress","completed"],"sources":["web","mobile","api"]}', '触发状态不一致预警', '正确解决状态冲突', '状态冲突测试', '2024-08-23 07:00:00', '2024-08-23 07:20:00'),
(57073, 6082, '邱刚', 'concurrent', 'priority_conflict', '预警优先级冲突', '{"priorities":{"system_auto":"critical","doctor_override":"low","patient_feedback":"medium"}}', '触发优先级冲突预警', '正确处理优先级冲突', '优先级冲突测试', '2024-08-23 08:00:00', '2024-08-23 08:30:00'),
(57074, 6002, '秦丽', 'concurrent', 'patient_merge', '患者合并过程中的预警冲突', '{"patients_to_merge":[6001,6002],"affected_alerts":[52000,52001,53000]}', '触发合并冲突预警', '正确处理合并冲突', '患者合并测试', '2024-08-23 09:00:00', '2024-08-23 09:40:00'),
(57075, 6018, '江伟', 'concurrent', 'batch_operation', '批量操作中的预警冲突', '{"batch_size":1000,"conflicts":25,"operation_type":"batch_update"}', '触发批量操作冲突', '正确处理批量冲突', '批量操作测试', '2024-08-23 10:00:00', '2024-08-23 10:30:00'),
(57076, 6032, '史芳', 'concurrent', 'sync_conflict', '多系统同步冲突', '{"systems":["hospital","health_center","insurance"],"sync_conflicts":8}', '触发同步冲突预警', '正确处理同步冲突', '同步冲突测试', '2024-08-23 11:00:00', '2024-08-23 11:25:00'),
(57077, 6048, '顾刚', 'concurrent', 'version_conflict', '数据版本冲突', '{"alert_versions":[{"id":52000,"version":3},{"id":52000,"version":5}]}', '触发版本冲突预警', '正确解决版本冲突', '版本冲突测试', '2024-08-23 12:00:00', '2024-08-23 12:20:00'),
(57078, 6062, '喻敏', 'concurrent', 'lock_timeout', '预警处理锁超时', '{"locked_by":"5030","lock_duration":"30min","timeout_reached":true}', '触发锁超时预警', '正确处理锁超时', '锁超时测试', '2024-08-23 13:00:00', '2024-08-23 13:15:00'),
(57079, 6078, '伯格', 'concurrent', 'cascade_failure', '级联预警失败', '{"primary_alert":52000,"dependent_alerts":[53000,54000,55000],"failed_count":3}', '触发级联失败预警', '正确处理级联失败', '级联失败测试', '2024-08-23 14:00:00', '2024-08-23 14:30:00'),

-- 系统边界测试 (20条)
(57080, 6005, '艾伟', 'system_boundary', 'max_alerts', '单个患者预警数量达到上限', '{"patient_alert_count":999,"max_allowed":1000,"alert_types":["bp","glucose","medication"]}': '触发预警数量上限', '正确处理数量限制', '预警数量上限测试', '2024-08-23 15:00:00', '2024-08-23 15:25:00'),
(57081, 6020, '易芳', 'system_boundary', 'long_handling_time', '预警处理时间超长', '{"handling_duration_hours":72,"expected_hours":24,"alert_age":72}', '触发处理超时预警', '正确标记处理超时', '处理超时测试', '2024-08-23 16:00:00', '2024-08-23 16:30:00'),
(57082, 6035, '乔刚', 'system_boundary', 'deep_hierarchy', '预警层级过深', '{"hierarchy_level":15,"max_level":10,"parent_chain":[52000,52100,52200,52300,52400,52500]}', '触发层级过深预警', '正确限制层级深度', '层级深度测试', '2024-08-23 17:00:00', '2024-08-23 17:20:00'),
(57083, 6050, '穆敏', 'system_boundary', 'large_payload', '预警数据负载过大', '{"payload_size_mb":12,"max_size_mb":10,"data_fields":150}', '触发负载过大预警', '正确处理大负载', '负载过大测试', '2024-08-23 18:00:00', '2024-08-23 18:25:00'),
(57084, 6065, '文伟', 'system_boundary', 'high_frequency', '高频预警触发', '{"frequency_per_minute":10,"max_frequency":5,"duration_minutes":30}', '触发高频预警限制', '正确启用频率限制', '高频触发测试', '2024-08-23 19:00:00', '2024-08-23 19:20:00'),
(57085, 6080, '尤文', 'system_boundary', 'concurrent_users', '多用户并发处理同一预警', '{"concurrent_users":50,"alert_id":52000,"conflicts":12}', '触发并发冲突预警', '正确处理多用户并发', '多用户并发测试', '2024-08-23 20:00:00', '2024-08-23 20:30:00'),
(57086, 6008, '安丽', 'system_boundary', 'memory_limit', '内存使用接近上限', '{"memory_usage_mb":4800,"max_memory_mb":5000,"percentage":96}', '触发内存限制预警', '正确处理内存压力', '内存限制测试', '2024-08-23 21:00:00', '2024-08-23 21:20:00'),
(57087, 6022, '常刚', 'system_boundary', 'database_timeout', '数据库操作超时', '{"query_duration_sec":65,"timeout_sec":60,"query_type":"alert_update"}', '触发数据库超时预警', '正确处理超时', '数据库超时测试', '2024-08-23 22:00:00', '2024-08-23 22:25:00'),
(57088, 6038, '殷芳', 'system_boundary', 'network_partition', '网络分区导致同步失败', '{"partition_duration_min":15,"affected_services":["alert_service","notification_service"],"sync_failures":45}', '触发网络分区预警', '正确处理分区情况', '网络分区测试', '2024-08-23 23:00:00', '2024-08-23 23:30:00'),
(57089, 6052, '袁伟', 'system_boundary', 'disk_full', '磁盘空间不足', '{"disk_usage_percentage":95,"free_space_gb":25,"required_space_gb":50}', '触发磁盘空间预警', '正确处理空间不足', '磁盘空间测试', '2024-08-24 00:00:00', '2024-08-24 00:20:00'),
(57090, 6068, '禹敏', 'system_boundary', 'ssl_expiry', 'SSL证书即将过期', '{"certificate_expiry_days":7,"service":"alert_api","domain":"api.health.com"}', '触发证书过期预警', '正确提醒证书更新', '证书过期测试', '2024-08-24 01:00:00', '2024-08-24 01:15:00'),
(57091, 6082, '许刚', 'system_boundary', 'api_deprecation', '使用已弃用的API', '{"api_version":"v1","deprecated_since":"2024-01-01","sunset_date":"2024-12-31"}', '触发API弃用预警', '正确记录API弃用', 'API弃用测试', '2024-08-24 02:00:00', '2024-08-24 02:25:00'),
(57092, 6002, '姬丽', 'system_boundary', 'charset_mismatch', '字符集不匹配', '{"input_charset":"GBK","system_charset":"UTF-8","conversion_errors":15}', '触发字符集预警', '正确处理字符集问题', '字符集测试', '2024-08-24 03:00:00', '2024-08-24 03:20:00'),
(57093, 6018, '雷伟', 'system_boundary', 'timezone_issue', '时区处理问题', '{"event_time":"2024-08-24 04:00:00","timezone":"Asia/Shanghai","display_timezone":"UTC","offset_hours":8}', '触发时区预警', '正确处理时区转换', '时区问题测试', '2024-08-24 04:00:00', '2024-08-24 04:25:00'),
(57094, 6032, '霍芳', 'system_boundary', 'date_boundary', '日期边界问题', '{"date":"2024-02-29","year":2024,"is_leap_year":true}', '触发日期边界预警', '正确处理闰年', '日期边界测试', '2024-08-24 05:00:00', '2024-08-24 05:20:00'),
(57095, 6048, '虞刚', 'system_boundary', 'floating_point', '浮点数精度问题', '{"value":0.1,"accumulated":0.30000000000000004,"operations":10}', '触发精度问题预警', '正确处理精度误差', '浮点精度测试', '2024-08-24 06:00:00', '2024-08-24 06:25:00'),
(57096, 6062, '黎敏', 'system_boundary', 'null_pointer', '空指针风险', '{"object":null,"access_attempt":true,"field":"patient.name"}', '触发空指针预警', '正确处理空对象', '空指针测试', '2024-08-24 07:00:00', '2024-08-24 07:20:00'),
(57097, 6078, '傅伟', 'system_boundary', 'integer_overflow', '整数溢出风险', '{"counter":2147483647,"operation":"increment","next_value":-2147483648}', '触发整数溢出预警', '正确处理溢出', '整数溢出测试', '2024-08-24 08:00:00', '2024-08-24 08:25:00'),
(57098, 6005, '段丽', 'system_boundary', 'string_truncation', '字符串截断风险', '{"input_length":500,"max_length":255,"truncated":true}', '触发截断预警', '正确处理超长字符串', '字符串截断测试', '2024-08-24 09:00:00', '2024-08-24 09:20:00'),
(57099, 6020, '向刚', 'system_boundary', 'transaction_limit', '事务数量达到上限', '{"active_transactions":950,"max_transactions":1000,"queue_depth":100}', '触发事务上限预警', '正确处理事务队列', '事务上限测试', '2024-08-24 10:00:00', '2024-08-24 10:30:00');

-- 创建索引
CREATE INDEX idx_edge_alerts_patient ON edge_alerts(patient_id);
CREATE INDEX idx_edge_alerts_type ON edge_alerts(alert_type);
CREATE INDEX idx_edge_alerts_edge_case ON edge_alerts(edge_case_type);
CREATE INDEX idx_edge_alerts_scenario ON edge_alerts(test_scenario);

-- 添加注释
ALTER TABLE edge_alerts COMMENT = '边缘场景预警测试数据表';
