-- ============================================================================
-- 健康管理系统 - 测试数据: 预警规则数据
-- ============================================================================
-- 文件: 41_alert_rules.sql
-- 说明: 创建预警规则测试数据
-- 数据量: 50条预警规则
-- ============================================================================

-- 清理现有测试数据
DELETE FROM alert_rule WHERE id BETWEEN 100 AND 199;

-- 插入预警规则数据
-- 分类：血压预警规则(10条)、血糖预警规则(10条)、用药依从性规则(10条)、
--       体检异常规则(10条)、自定义规则(10条)
-- 状态：启用(40)、禁用(10)
INSERT INTO alert_rule (id, rule_name, rule_code, rule_category, rule_type, condition_config, severity_level, alert_message, notification_channels, response_actions, status, created_by, created_at, updated_by, updated_at, version, description) VALUES

-- ==================== 血压预警规则 (10条) ====================
(101, '血压危急值预警', 'BP_CRISIS', 'blood_pressure', 'threshold', '{"systolic_critical":{"operator":">=","value":180},"diastolic_critical":{"operator":">=","value":110},"logic":"OR"}', 'critical', '收缩压≥180mmHg或舒张压≥110mmHg，请立即就医！', ['app', 'sms', 'phone'], ['立即通知医生', '发送短信提醒', '创建随访任务'], 'enabled', 'system', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '检测到血压危急值时触发紧急预警'),

(102, '血压2级预警', 'BP_STAGE2', 'blood_pressure', 'threshold', '{"systolic_stage2":{"operator":">=","value":160},"diastolic_stage2":{"operator":">=","value":100},"systolic_upper":{"operator":"<","value":180},"diastolic_upper":{"operator":"<","value":110},"logic":"AND"}', 'high', '血压2级(160-179/100-109mmHg)，请及时就医', ['app', 'phone'], ['电话随访', '创建随访任务'], 'enabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '检测到血压2级时触发高等级预警'),

(103, '血压1级预警', 'BP_STAGE1', 'blood_pressure', 'threshold', '{"systolic_stage1":{"operator":">=","value":140},"diastolic_stage1":{"operator":">=","value":90},"systolic_stage2":{"operator":"<","value":160},"diastolic_stage2":{"operator":"<","value":100},"logic":"AND"}', 'medium', '血压1级(140-159/90-99mmHg)，建议监测血压', ['app', 'push'], ['发送提醒通知', '记录监测建议'], 'enabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '检测到血压1级时触发中等级预警'),

(104, '血压正常高值预警', 'BP_ELEVATED', 'blood_pressure', 'threshold', '{"systolic_elevated":{"operator":">=","value":130},"diastolic_elevated":{"operator":">=","value":85},"systolic_stage1":{"operator":"<","value":140},"diastolic_stage1":{"operator":"<","value":90},"logic":"AND"}', 'low', '血压正常高值(130-139/85-89mmHg)，建议健康生活方式', ['app'], ['记录健康建议'], 'enabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '检测到血压正常高值时触发低等级预警'),

(105, '低血压预警', 'BP_LOW', 'blood_pressure', 'threshold', '{"systolic_low":{"operator":"<=","value":90},"diastolic_low":{"operator":"<=","value":60},"logic":"OR"}', 'medium', '低血压(收缩压≤90或舒张压≤60mmHg)，请注意体位变化', ['app', 'phone'], ['电话随访'], 'enabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '检测到低血压时触发预警'),

(106, '血压波动预警', 'BP_FLUCTUATION', 'blood_pressure', 'pattern', '{"variance_threshold":20,"measurement_count":3,"time_window_hours":24,"logic":"连续3次测量波动超过20mmHg"}', 'medium', '血压波动较大，请规律监测', ['app', 'push'], ['发送提醒'], 'enabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '检测到血压波动过大时触发预警'),

(107, '夜间高血压预警', 'BP_NIGHT', 'blood_pressure', 'pattern', '{"night_avg_high":">135/85","night_hours":[22,23,0,1,2,3,4,5,6],"consecutive_days":3}', 'high', '夜间血压控制不佳，建议调整用药时间', ['app', 'phone'], ['医生评估'], 'enabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '检测到夜间高血压时触发预警'),

(108, '清晨高血压预警', 'BP_MORNING_SURGE', 'blood_pressure', 'pattern', '{"morning_avg":">140/90","morning_hours":[6,7,8],"consecutive_days":5}', 'medium', '清晨血压升高，注意晨峰现象', ['app', 'push'], ['健康指导'], 'enabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '检测到清晨高血压时触发预警'),

(109, '血压持续升高预警', 'BP_PERSISTENT_HIGH', 'blood_pressure', 'pattern', '{"duration_days":7,"avg_threshold":">140/90","measurements_per_day":1}', 'high', '血压持续升高7天以上，请及时就医', ['app', 'sms', 'phone'], ['电话随访'], 'enabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '检测到血压持续升高时触发预警'),

(110, '靶器官损害预警', 'BP_ORGAN_DAMAGE', 'blood_pressure', 'combination', '{"bp_condition":">140/90","ecg_abnormal":true,"eye_abnormal":true,"kidney_abnormal":true}', 'critical', '高血压伴靶器官损害，请立即就医', ['app', 'sms', 'phone'], ['立即通知医生', '紧急随访'], 'enabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '检测到高血压伴靶器官损害时触发预警'),

-- ==================== 血糖预警规则 (10条) ====================
(111, '血糖严重高值预警', 'BG_SEVERE_HIGH', 'blood_glucose', 'threshold', '{"severe_high":{"operator":">=","value":20},"unit":"mmol/L"}', 'critical', '血糖严重升高(≥20mmol/L)，请立即就医！', ['app', 'sms', 'phone'], ['立即通知医生', '创建随访任务'], 'enabled', '5031', '2024-01-01 00:00:00', '5031', '2024-06-01 00:00:00', 1, '检测到血糖严重高值时触发紧急预警'),

(112, '血糖严重低值预警', 'BG_SEVERE_LOW', 'blood_glucose', 'threshold', '{"severe_low":{"operator":"<=","value":2.8},"unit":"mmol/L"}', 'critical', '血糖严重降低(≤2.8mmol/L)，有低血糖风险！', ['app', 'sms', 'phone'], ['发送急救指导', '通知家属'], 'enabled', '5031', '2024-01-01 00:00:00', '5031', '2024-06-01 00:00:00', 1, '检测到血糖严重低值时触发紧急预警'),

(113, '血糖高值预警', 'BG_HIGH', 'blood_glucose', 'threshold', '{"high":{"operator":">=","value":11.1},"upper":{"operator":"<","value":20},"unit":"mmol/L"}', 'high', '血糖偏高(11.1-19.9mmol/L)，请调整用药', ['app', 'push', 'phone'], ['电话随访'], 'enabled', '5031', '2024-01-01 00:00:00', '5031', '2024-06-01 00:00:00', 1, '检测到血糖高值时触发高等级预警'),

(114, '空腹血糖受损预警', 'BG_IFG', 'blood_glucose', 'threshold', '{"ifg_low":{"operator":">=","value":6.1},"ifg_high":{"operator":"<","value":7.0},"type":"fasting"}', 'medium', '空腹血糖受损(6.1-6.9mmol/L)，糖尿病前期', ['app', 'push'], ['发送健康指导'], 'enabled', '5031', '2024-01-01 00:00:00', '5031', '2024-06-01 00:00:00', 1, '检测到空腹血糖受损时触发预警'),

(115, '餐后血糖升高预警', 'BG_POSTPRANDIAL_HIGH', 'blood_glucose', 'threshold', '{"postprandial_high":{"operator":">=","value":11.1},"type":"postprandial_2h"}', 'medium', '餐后2小时血糖升高(≥11.1mmol/L)', ['app', 'push'], ['发送提醒'], 'enabled', '5031', '2024-01-01 00:00:00', '5031', '2024-06-01 00:00:00', 1, '检测到餐后血糖升高时触发预警'),

(116, '夜间低血糖预警', 'BG_NIGHT_LOW', 'blood_glucose', 'pattern', '{"night_low":{"operator":"<","value":3.9},"night_hours":[0,1,2,3],"consecutive_days":2}', 'high', '夜间低血糖风险，请调整晚餐前用药', ['app', 'sms', 'phone'], ['医生评估'], 'enabled', '5031', '2024-01-01 00:00:00', '5031', '2024-06-01 00:00:00', 1, '检测到夜间低血糖时触发预警'),

(117, '血糖波动预警', 'BG_FLUCTUATION', 'blood_glucose', 'pattern', '{"cv_threshold":30,"measurement_count":5,"time_window_days":3,"logic":"变异系数>30%"}', 'medium', '血糖波动较大，请规律监测', ['app', 'push'], ['发送提醒'], 'enabled', '5031', '2024-01-01 00:00:00', '5031', '2024-06-01 00:00:00', 1, '检测到血糖波动过大时触发预警'),

(118, 'HbA1c升高预警', 'HBA1C_HIGH', 'blood_glucose', 'threshold', '{"hba1c_poor":{"operator":">=","value":8.0},"hba1c_fair":{"operator":">=","value":7.0},"unit":"%"}', 'high', '糖化血红蛋白升高(≥7.0%)，血糖控制不佳', ['app', 'phone'], ['电话随访'], 'enabled', '5031', '2024-01-01 00:00:00', '5031', '2024-06-01 00:00:00', 1, '检测到HbA1c升高时触发预警'),

(119, '低血糖反复预警', 'BG_RECURRENT_LOW', 'blood_glucose', 'pattern', '{"low_threshold":3.9,"frequency_count":3,"time_window_days":7}', 'high', '一周内反复出现低血糖，请调整治疗方案', ['app', 'sms', 'phone'], ['医生评估'], 'enabled', '5031', '2024-01-01 00:00:00', '5031', '2024-06-01 00:00:00', 1, '检测到反复低血糖时触发预警'),

(120, '血糖持续达标预警', 'BG_TARGET_ACHIEVED', 'blood_glucose', 'pattern', '{"target_duration_days":90,"target_range_fasting":"3.9-6.1","target_range_postprandial":"<7.8"}', 'low', '血糖持续达标90天，控制良好！', ['app'], ['发送祝贺信息'], 'enabled', '5031', '2024-01-01 00:00:00', '5031', '2024-06-01 00:00:00', 1, '检测到血糖持续达标时触发正向反馈'),

-- ==================== 用药依从性规则 (10条) ====================
(121, '用药依从性差预警', 'COMPLIANCE_POOR', 'medication', 'threshold', '{"poor_threshold":{"operator":"<","value":0.6},"time_window_days":7}', 'high', '用药依从性差(<60%)，请按时服药', ['app', 'push', 'phone'], ['电话干预'], 'enabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '检测到用药依从性差时触发预警'),

(122, '用药依从性一般预警', 'COMPLIANCE_FAIR', 'medication', 'threshold', '{"fair_threshold_low":{"operator":">=","value":0.6},"fair_threshold_high":{"operator":"<","value":0.8},"time_window_days":7}', 'medium', '用药依从性一般(60-79%)，请按时服药', ['app', 'push'], ['发送提醒'], 'enabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '检测到用药依从性一般时触发预警'),

(123, '漏服药物预警', 'MED_MISS_DOSE', 'medication', 'pattern', '{"missed_count":{"operator":">=","value":3},"time_window_days":3,"same_medication":true}', 'medium', '连续3次漏服同一药物，请注意', ['app', 'push'], ['发送提醒'], 'enabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '检测到连续漏服时触发预警'),

(124, '药物用尽提醒', 'MED_REFILL_REMINDER', 'medication', 'threshold', '{"remaining_days":{"operator":"<=","value":7}}', 'low', '药物即将用尽，请及时复诊取药', ['app', 'push'], ['发送提醒'], 'enabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '检测到药物即将用尽时触发提醒'),

(125, '停药预警', 'MED_STOP', 'medication', 'pattern', '{"stop_duration_days":7,"chronic_medication":true}', 'high', '慢性病药物停用超过7天，请及时复诊', ['app', 'sms', 'phone'], ['电话随访'], 'enabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '检测到慢性病药物停用时触发预警'),

(126, '重复用药预警', 'MED_DUPLICATE', 'medication', 'pattern', '{"duplicate_count":{"operator":">=","value":2},"same_class":true,"time_window_days":30}', 'high', '存在重复用药风险，请医生审核', ['app', 'phone'], ['通知医生'], 'enabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '检测到重复用药时触发预警'),

(127, '药物相互作用预警', 'MED_INTERACTION', 'medication', 'knowledge', '{"interaction_risk":"high","interaction_check":"automatic"}', 'high', '存在严重药物相互作用风险', ['app', 'phone'], ['通知医生', '建议调整'], 'enabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '检测到高风险药物相互作用时触发预警'),

(128, '过敏用药预警', 'MED_ALLERGY', 'medication', 'knowledge', '{"allergy_check":"automatic","severity":"severe"}', 'critical', '处方药物与过敏史不符，请立即停止！', ['app', 'sms', 'phone'], ['紧急通知'], 'enabled', '5031', '2024-01-01 00:00:00', '5031', '2024-06-01 00:00:00', 1, '检测到过敏用药时触发紧急预警'),

(129, '用药依从性良好表扬', 'COMPLIANCE_GOOD', 'medication', 'threshold', '{"good_threshold":{"operator":">=","value":0.9},"time_window_days":30}', 'low', '用药依从性良好(≥90%)，继续保持！', ['app'], ['发送祝贺'], 'enabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '检测到用药依从性良好时触发正向反馈'),

(130, '服药时间不规律预警', 'MED_IRREGULAR', 'medication', 'pattern', '{"time_variance_threshold":2,"hour","variance_count":5,"time_window_days":7}', 'medium', '服药时间不规律，请按时服药', ['app', 'push'], ['发送提醒'], 'enabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '检测到服药时间不规律时触发预警'),

-- ==================== 体检异常规则 (10条) ====================
(131, '危急值预警', 'EXAM_CRITICAL', 'health_exam', 'threshold', '{"critical_items":["心肌梗死","脑出血","恶性肿瘤"],"value":"positive"}', 'critical', '体检发现危急值，请立即就医！', ['app', 'sms', 'phone'], ['立即通知医生', '创建随访任务'], 'enabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '检测到体检危急值时触发紧急预警'),

(132, '重要异常预警', 'EXAM_IMPORTANT_ABNORMAL', 'health_exam', 'threshold', '{"important_items":["心电图异常","胸片异常","肿瘤标志物升高"],"value":"abnormal"}', 'high', '体检发现重要异常，请及时复查', ['app', 'phone'], ['电话随访'], 'enabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '检测到体检重要异常时触发预警'),

(133, '血脂异常预警', 'EXAM_LIPID_ABNORMAL', 'health_exam', 'threshold', '{"tc_abnormal":">=6.2","ldl_c_abnormal":">=4.1,"tg_abnormal":">=2.3,"logic":"OR"}', 'medium', '血脂异常，建议饮食控制并复查', ['app', 'push'], ['发送健康指导'], 'enabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '检测到血脂异常时触发预警'),

(134, '肝功能异常预警', 'EXAM_LIVER_ABNORMAL', 'health_exam', 'threshold', '{"alt_abnormal":">=80,"ast_abnormal":">=80,"bilirubin_abnormal":">=34,"logic":"OR"}', 'medium', '肝功能异常，建议进一步检查', ['app', 'push'], ['发送提醒'], 'enabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '检测到肝功能异常时触发预警'),

(135, '肾功能异常预警', 'EXAM_KIDNEY_ABNORMAL', 'health_exam', 'threshold', '{"creatinine_abnormal":">=133,"egfr_abnormal":"<60","logic":"OR"}', 'medium', '肾功能异常，建议肾内科就诊', ['app', 'push'], ['发送提醒'], 'enabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '检测到肾功能异常时触发预警'),

(136, '尿蛋白异常预警', 'EXAM_URINE_PROTEIN', 'health_exam', 'threshold', '{"urine_protein":">="+"} antibody', 'medium', '尿蛋白异常，建议进一步检查', ['app', 'push'], ['发送提醒'], 'enabled', '5031', '2024-01-01 00:00:00', '5031', '2024-06-01 00:00:00', 1, '检测到尿蛋白异常时触发预警'),

(137, '心电图异常预警', 'EXAM_ECG_ABNORMAL', 'health_exam', 'threshold', '{"ecg_abnormal_items":["心律失常","心肌缺血","心肌梗死"],"value":"abnormal"}', 'high', '心电图异常，建议心内科就诊', ['app', 'phone'], ['医生评估'], 'enabled', '5033', '2024-01-01 00:00:00', '5033', '2024-06-01 00:00:00', 1, '检测到心电图异常时触发预警'),

(138, '超声异常预警', 'EXAM_ULTRASOUND_ABNORMAL', 'health_exam', 'threshold', '{"ultrasound_abnormal_items":["占位性病变","结石","积液"],"value":"abnormal"}', 'medium', '超声检查异常，建议专科就诊', ['app', 'push'], ['发送提醒'], 'enabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '检测到超声异常时触发预警'),

(139, '血常规异常预警', 'EXAM_BLOOD_ABNORMAL', 'health_exam', 'threshold', '{"hemoglobin_low":"<90","hemoglobin_high":">170,"white_cell_low":"<3.5","white_cell_high":">10,"platelet_low":"<80,"platelet_high":">400,"logic":"OR"}', 'low', '血常规异常，建议复查', ['app', 'push'], ['发送提醒'], 'enabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '检测到血常规异常时触发预警'),

(140, '肿瘤标志物预警', 'EXAM_TUMOR_MARKER', 'health_exam', 'threshold', '{"tumor_marker_abnormal":"elevated","specific_markers":["CEA","AFP","CA125","CA19-9"],"times":">=2}', 'high', '肿瘤标志物异常升高，建议进一步检查', ['app', 'phone'], ['医生评估'], 'enabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '检测到肿瘤标志物异常时触发预警'),

-- ==================== 自定义规则 (10条) ====================
(141, '综合评估风险预警', 'COMPREHENSIVE_RISK', 'custom', 'combination', '{"bp_risk":"high","bg_risk":"high","compliance_risk":"poor","logic":"AND"}', 'critical', '综合评估高风险，请立即干预！', ['app', 'sms', 'phone'], ['立即通知医生', '紧急随访'], 'enabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '检测到综合高风险时触发紧急预警'),

(142, '冬季心脑血管风险预警', 'WINTER_CARDIOVASCULAR_RISK', 'custom', 'pattern', '{"season":"winter","age_threshold":">=60","bp_history":"true","temperature_low":"<5"}', 'high', '冬季寒冷天气，老年高血压患者注意保暖', ['app', 'push'], ['发送提醒'], 'enabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '冬季心脑血管高风险预警'),

(143, '节假日饮食提醒', 'HOLIDAY_DIET_REMINDER', 'custom', 'pattern', '{"holiday":["春节","国庆","中秋"],"patient_with_diabetes":true,"holiday_days":3}', 'low', '节假日期间请注意饮食控制', ['app', 'push'], ['发送提醒'], 'enabled', '5031', '2024-01-01 00:00:00', '5031', '2024-06-01 00:00:00', 1, '节假日期间糖尿病患者饮食提醒'),

(144, '疫苗接种提醒', 'VACCINATION_REMINDER', 'custom', 'threshold', '{"age":">=65,"vaccine_status":"incomplete","current_season":"fall"}', 'medium', '老年患者建议接种流感疫苗', ['app', 'push'], ['发送提醒'], 'enabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '老年患者流感疫苗接种提醒'),

(145, '极端天气提醒', 'EXTREME_WEATHER', 'custom', 'pattern', '{"weather_condition":"extreme","patient_with_cvd":true,"temperature_hot":">=35,"temperature_cold":"<=-5"}', 'medium', '极端天气，心血管患者请注意', ['app', 'push'], ['发送提醒'], 'enabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '极端天气心血管患者预警'),

(146, '体重增加提醒', 'WEIGHT_GAIN', 'custom', 'threshold', '{"weight_gain_percent":">=5,"weight_gain_kg":">=3,"time_window_days":90}', 'medium', '体重增加明显，注意控制饮食和运动', ['app', 'push'], ['发送提醒'], 'enabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '检测到体重明显增加时触发预警'),

(147, '久坐提醒', 'SEDENTARY_REMINDER', 'custom', 'pattern', '{"sedentary_hours":">=2,"activity_level":"low","reminder_interval":60}', 'low', '长时间久坐，请起身活动', ['app'], ['发送提醒'], 'enabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '久坐健康提醒'),

(148, '饮水不足提醒', 'HYDRATION_REMINDER', 'custom', 'pattern', '{"water_intake_ml":"<1500","current_date":"summer","temperature":">=30}', 'low', '天气炎热，请注意补充水分', ['app'], ['发送提醒'], 'enabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '夏季饮水提醒'),

(149, '压力监测预警', 'STRESS_MONITORING', 'custom', 'pattern', '{"heart_rate_variability_low":true,"sleep_quality_poor":true,"consecutive_days":7}', 'medium', '连续7天睡眠质量差，注意休息', ['app', 'push'], ['发送提醒'], 'enabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '压力监测预警'),

(150, '空气质量预警', 'AIR_QUALITY', 'custom', 'threshold', '{"aqi":">=150,"patient_with_respiratory":true}', 'medium', '空气质量不佳，呼吸道疾病患者请注意', ['app', 'push'], ['发送提醒'], 'enabled', '5050', '2024-01-01 00:00:00', '5050', '2024-06-01 00:00:00', 1, '空气质量预警', // 已禁用，空气质量预警暂时停用

-- 禁用规则示例
(151, '家庭血压监测提醒', 'HOME_BP_MONITORING', 'blood_pressure', 'pattern', '{"monitoring_frequency":"weekly","last_monitoring_days":">7"}', 'low', '已超过7天未测量血压，请测量', ['app'], ['发送提醒'], 'disabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '暂时禁用，待功能完善后启用'),

(152, '社区活动通知', 'COMMUNITY_ACTIVITY', 'lifestyle', 'pattern', '{"activity_available":true,"patient_location":"community","activity_type":"health_education"}', 'low', '社区健康教育活动通知', ['app'], ['发送通知'], 'disabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '功能开发中'),

(153, '季节流感预警', 'FLU_SEASON', 'custom', 'pattern', '{"flu_season":true,"patient_with_chronic":true,"local_incidence":"high"}', 'medium', '流感季节，慢性病患者请注意防护', ['app', 'push'], ['发送提醒'], 'disabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '流感季结束后重新启用'),

(154, '生日健康提醒', 'BIRTHDAY_REMINDER', 'lifestyle', 'pattern', '{"birthday":true,"age_increment":1,"decade_birthday":true}', 'low', '生日快乐，关注健康变化', ['app'], ['发送祝福'], 'disabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '功能优化中'),

(155, '远程监测设备离线', 'DEVICE_OFFLINE', 'device', 'pattern', '{"device_type":"bp_monitor","offline_hours":">=72} antibody', 'medium', '监测设备离线超过72小时，请检查', ['app', 'phone'], ['通知检查'], 'disabled', '5030', '2024-01-01 00:00:00', '5030', '2024-06-01 00:00:00', 1, '待完善设备监控功能');

-- 验证插入结果
SELECT
    '预警规则数据统计' as description,
    COUNT(*) as total_rules,
    SUM(CASE WHEN rule_category = 'blood_pressure' THEN 1 ELSE 0 END) as bp_rules,
    SUM(CASE WHEN rule_category = 'blood_glucose' THEN 1 ELSE 0 END) as bg_rules,
    SUM(CASE WHEN rule_category = 'medication' THEN 1 ELSE 0 END) as med_rules,
    SUM(CASE WHEN rule_category = 'health_exam' THEN 1 ELSE 0 END) as exam_rules,
    SUM(CASE WHEN rule_category = 'custom' THEN 1 ELSE 0 END) as custom_rules,
    SUM(CASE WHEN severity_level = 'critical' THEN 1 ELSE 0 END) as critical,
    SUM(CASE WHEN severity_level = 'high' THEN 1 ELSE 0 END) as high,
    SUM(CASE WHEN severity_level = 'medium' THEN 1 ELSE 0 END) as medium,
    SUM(CASE WHEN severity_level = 'low' THEN 1 ELSE 0 END) as low,
    SUM(CASE WHEN status = 'enabled' THEN 1 ELSE 0 END) as enabled,
    SUM(CASE WHEN status = 'disabled' THEN 1 ELSE 0 END) as disabled
FROM alert_rule
WHERE id BETWEEN 100 AND 199;
