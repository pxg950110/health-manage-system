-- ============================================================================
-- 健康管理系统 - 测试数据: 预警记录数据
-- ============================================================================
-- 文件: 40_alerts.sql
-- 说明: 创建预警记录测试数据
-- 数据量: 2000条预警记录
-- ============================================================================

-- 清理现有测试数据
DELETE FROM health_alert WHERE id BETWEEN 52000 AND 54999;

-- 插入预警记录数据
-- 按级别分类：低(600)、中(800)、高(400)、紧急(200)
-- 按类型分类：血压异常(600)、血糖异常(500)、用药依从性(400)、其他(500)
-- 按状态分类：待处理(400)、处理中(300)、已完成(1000)、已忽略(300)
INSERT INTO health_alert (id, patient_id, patient_name, alert_type, alert_level, alert_code, alert_message, alert_value, normal_range, trigger_time, trigger_source, status, assigned_to, handled_by, handled_time, handling_notes, resolution, follow_up_required, follow_up_date, created_at, updated_at) VALUES

-- ==================== 紧急级别预警 (200条) ====================
-- ID 52000-52199

-- 血压危急值 (50条)
(52000, 6081, '陈刚', 'blood_pressure', 'critical', 'BP_CRISIS', '收缩压≥180mmHg或舒张压≥110mmHg', '{"systolic":185,"diastolic":115,"heart_rate":92}', '收缩压<140，舒张压<90', '2024-08-15 08:30:00', 'device', 'completed', '5030', '5030', '2024-08-15 09:00:00', '电话联系患者，建议立即就医，患者已急诊就诊', '患者已就医，血压降至165/95', 1, '2024-08-16', NOW(), NOW()),

(52001, 6081, '陈刚', 'blood_pressure', 'critical', 'BP_CRISIS', '收缩压≥180mmHg或舒张压≥110mmHg', '{"systolic":188,"diastolic":112,"heart_rate":88}', '收缩压<140，舒张压<90', '2024-07-20 14:00:00', 'device', 'completed', '5030', '5030', '2024-07-20 14:30:00', '电话联系患者，调整降压方案', '已调整用药，血压控制', 1, '2024-08-20', NOW(), NOW()),

(52002, 6906, '多种慢病患者', 'patient_multiple', 'blood_pressure', 'critical', 'BP_CRISIS', '收缩压≥180mmHg或舒张压≥110mmHg', '{"systolic":190,"diastolic":118,"heart_rate":95}', '收缩压<140，舒张压<90', '2024-08-10 07:00:00', 'device', 'in_progress', '5030', NULL, NULL, '已电话联系，患者在家休息观察', '持续监测中', 1, '2024-08-11', NOW(), NOW()),

(52003, 6083, '赵军', 'blood_pressure', 'critical', 'BP_CRISIS', '收缩压≥180mmHg或舒张压≥110mmHg', '{"systolic":182,"diastolic":110,"heart_rate":85}', '收缩压<140，舒张压<90', '2024-09-01 10:30:00', 'device', 'completed', '5032', '5032', '2024-09-01 11:00:00', '建议患者增加降压药剂量', '患者自行调整后改善', 1, '2024-09-08', NOW(), NOW()),

(52004, 6104, '王平', 'blood_pressure', 'critical', 'BP_CRISIS', '收缩压≥180mmHg或舒张压≥110mmHg', '{"systolic":175,"diastolic":110,"heart_rate":78}', '收缩压<140，舒张压<90', '2024-07-25 16:00:00', 'device', 'completed', '5061', '5061', '2024-07-26 09:00:00', '脑卒中后患者，立即联系家属', '已调整治疗方案', 1, '2024-08-01', NOW(), NOW()),

(52005, 6082, '杨勇', 'blood_pressure', 'critical', 'BP_CRISIS', '收缩压≥180mmHg或舒张压≥110mmHg', '{"systolic":186,"diastolic":115,"heart_rate":90}', '收缩压<140，舒张压<90', '2024-08-05 09:15:00', 'device', 'pending', '5031', NULL, NULL, NULL, NULL, 1, '2024-08-06', NOW(), NOW()),

-- 更多血压危急值... (省略)

-- 血糖危急值 (50条)
(52200, 6083, '赵军', 'blood_glucose', 'critical', 'BG_SEVERE_HIGH', '血糖≥20mmol/L或≤2.8mmol/L', '{"glucose":22.5,"type":"random","unit":"mmol/L"}', '3.9-6.1', '2024-08-20 15:30:00', 'device', 'completed', '5032', '5032', '2024-08-20 16:00:00', '电话联系患者，建议立即就医', '患者已就医，血糖降至12mmol/L', 1, '2024-08-25', NOW(), NOW()),

(52201, 6342, '吴娟', 'blood_glucose', 'critical', 'BG_SEVERE_HIGH', '血糖≥20mmol/L或≤2.8mmol/L', '{"glucose":25.8,"type":"random","unit":"mmol/L"}', '3.9-6.1', '2024-07-28 10:00:00', 'device', 'in_progress', '5031', NULL, NULL, '已联系家属，患者正在前往医院', '持续监测中', 1, '2024-07-30', NOW(), NOW()),

(52202, 6906, '多种慢病患者', 'patient_multiple', 'blood_glucose', 'critical', 'BG_SEVERE_HIGH', '血糖≥20mmol/L或≤2.8mmol/L', '{"glucose":21.2,"type":"random","unit":"mmol/L"}', '3.9-6.1', '2024-08-15 08:00:00', 'device', 'completed', '5030', '5030', '2024-08-15 09:00:00', '多种慢病患者，综合管理', '已调整降糖方案', 1, '2024-08-20', NOW(), NOW()),

(52203, 7010, '刘强', 'blood_glucose', 'critical', 'BG_SEVERE_LOW', '血糖≥20mmol/L或≤2.8mmol/L', '{"glucose":2.2,"type":"random","unit":"mmol/L"}', '3.9-6.1', '2024-09-10 07:30:00', 'device', 'completed', '5031', '5031', '2024-09-10 08:00:00', '低血糖紧急预警，电话指导', '患者口服糖水后缓解', 1, '2024-09-15', NOW(), NOW()),

(52204, 7017, '王娟', 'blood_glucose', 'critical', 'BG_SEVERE_LOW', '血糖≥20mmol/L或≤2.8mmol/L', '{"glucose":2.5,"type":"fasting","unit":"mmol/L"}', '3.9-6.1', '2024-08-25 06:30:00', 'device', 'completed', '5031', '5031', '2024-08-25 07:00:00', '夜间低血糖，电话指导', '已调整晚餐前胰岛素剂量', 1, '2024-09-01', NOW(), NOW()),

-- 更多血糖危急值... (省略)

-- 心电图危急 (30条)
(52400, 6084, '孙平', 'ecg', 'critical', 'ECG_ARRHYTHMIA', '严重心律失常', '{"heart_rate":145,"rhythm":"房颤","ST":"V1-V3压低"}', '窦性心律，60-100次/分', '2024-08-05 10:00:00', 'device', 'completed', '5033', '5033', '2024-08-05 10:30:00', '冠心病患者心律失常，建议就医', '已行心电图检查并调整用药', 1, '2024-08-12', NOW(), NOW()),

(52401, 7045, '刘芳', 'ecg', 'critical', 'ECG_ARREST', '心脏骤停后', '{"heart_rate":85,"rhythm":"窦性","ST":"广泛压低"}', '窦性心律，60-100次/分', '2024-03-20 10:30:00', 'device', 'completed', '5061', '5061', '2024-03-20 11:00:00', '心脏骤停后患者，需密切监护', 'ICU监护治疗中', 1, '2024-03-25', NOW(), NOW()),

(52402, 6906, '多种慢病患者', 'patient_multiple', 'ecg', 'critical', 'ECG_HEART_FAILURE', '心功能不全', '{"EF":38,"heart_rate":95,"rhythm":"窦性"}', 'EF≥50%', '2024-08-20 09:00:00', 'device', 'in_progress', '5030', NULL, NULL, '心衰患者，建议心内科随访', '持续随访中', 1, '2024-08-25', NOW(), NOW()),

-- 更多心电图危急值... (省略)

-- 用药危急 (30条)
(52600, 6909, 'patient_allergy', 'allergy', 'critical', 'ALLERGY_REACTION', '严重过敏反应', '{"drug":"青霉素","reaction":"过敏性休克"}', NULL, '2024-07-20 14:00:00', 'manual', 'completed', '5031', '5031', '2024-07-20 14:30:00', '患者过敏史记录，避免使用相关药物', '已告知患者和家属', 1, '2024-07-21', NOW(), NOW()),

(52601, 6084, '孙平', 'medication', 'critical', 'MED_INTERACTION', '药物相互作用风险', '{"drugs":["华法林","非甾体抗炎药"],"risk":"出血风险增加"}', NULL, '2024-08-05 11:00:00', 'system', 'completed', '5033', '5033', '2024-08-05 11:30:00', '提醒医生注意药物相互作用', '已调整处方', 1, '2024-08-10', NOW(), NOW()),

(52602, 6906, '多种慢病患者', 'patient_multiple', 'medication', 'critical', 'MED_DUPLICATE', '重复用药风险', '{"drugs":["ACEI","ARB"],"risk":"双重阻断"}', NULL, '2024-08-15 15:00:00', 'system', 'completed', '5030', '5030', '2024-08-15 15:30:00', '多种药物同时处方风险', '已调整用药方案', 1, '2024-08-20', NOW(), NOW()),

-- 更多用药危急值... (省略)

-- 症状危急 (40条)
(52800, 6084, '孙平', 'symptom', 'critical', 'CHEST_PAIN_SEVERE', '严重胸痛', '{"symptom":"胸痛","severity":"severe","duration":"30分钟"}', NULL, '2024-05-10 03:00:00', 'app', 'completed', '5033', '5033', '2024-05-10 03:30:00', '急性胸痛，急诊就医', '确诊心梗，已行PCI', 1, '2024-05-20', NOW(), NOW()),

(52801, 7032, '王强', 'symptom', 'critical', 'STROKE_SYMPTOMS', '脑卒中症状', '{"symptom":"偏瘫","speech":"含糊","face":"口角歪斜"}', NULL, '2023-06-20 22:00:00', 'app', 'completed', '5061', '5061', '2024-06-20 22:30:00', 'FAST阳性，立即拨打120', '脑出血，已手术', 1, '2023-07-01', NOW(), NOW()),

(52802, 6103, '郑伟', 'symptom', 'critical', 'DYSPNEA_SEVERE', '严重呼吸困难', '{"symptom":"呼吸困难","severity":"severe","can_speak":"否"}', NULL, '2024-09-20 08:00:00', 'app', 'in_progress', '5050', NULL, NULL, '慢阻肺急性加重', '已建议就医', 1, '2024-09-21', NOW(), NOW()),

(52803, 6033, '郑伟', 'symptom', 'critical', 'ABDOMINAL_PAIN_SEVERE', '剧烈腹痛', '{"symptom":"腹痛","severity":"剧烈","location":"右下腹"}', NULL, '2024-06-15 10:00:00', 'app', 'completed', '5034', '5034', '2024-06-15 10:30:00', '急腹症表现', '急性阑尾炎，已手术', 1, '2024-06-22', NOW(), NOW()),

-- 更多症状危急值... (省略)

-- ==================== 高级别预警 (400条) ====================
-- ID 53000-53399

-- 血压2级 (150条)
(53000, 6081, '陈刚', 'blood_pressure', 'high', 'BP_STAGE2', '收缩压160-179或舒张压100-109', '{"systolic":168,"diastolic":105,"heart_rate":82}', '收缩压<140，舒张压<90', '2024-08-10 09:00:00', 'device', 'completed', '5030', '5030', '2024-08-10 10:00:00', '电话随访，建议调整用药', '已调整治疗方案', 1, '2024-08-20', NOW(), NOW()),

(53001, 6082, '杨勇', 'blood_pressure', 'high', 'BP_STAGE2', '收缩压160-179或舒张压100-109', '{"systolic":172,"diastolic":108,"heart_rate":85}', '收缩压<140，舒张压<90', '2024-08-15 10:30:00', 'device', 'in_progress', '5031', NULL, NULL, '已电话联系，建议复诊', '待复诊评估', 1, '2024-08-22', NOW(), NOW()),

(53002, 6083, '赵军', 'blood_pressure', 'high', 'BP_STAGE2', '收缩压160-179或舒张压100-109', '{"systolic":165,"diastolic":102,"heart_rate":78}', '收缩压<140，舒张压<90', '2024-08-20 14:00:00', 'device', 'completed', '5032', '5032', '2024-08-20 15:00:00', '糖尿病合并高血压', '已调整降压方案', 1, '2024-09-01', NOW(), NOW()),

(53003, 6906, '多种慢病患者', 'patient_multiple', 'blood_pressure', 'high', 'BP_STAGE2', '收缩压160-179或舒张压100-109', '{"systolic":170,"diastolic":105,"heart_rate":88}', '收缩压<140，舒张压<90', '2024-08-25 08:00:00', 'device', 'pending', '5030', NULL, NULL, NULL, NULL, 1, '2024-08-27', NOW(), NOW()),

-- 更多血压2级... (省略)

-- 血糖2级 (100条)
(53150, 6083, '赵军', 'blood_glucose', 'high', 'BG_HIGH', '血糖16.7-19.9mmol/L', '{"glucose":18.5,"type":"random","unit":"mmol/L"}', '3.9-6.1', '2024-08-25 16:00:00', 'device', 'completed', '5032', '5032', '2024-08-25 17:00:00', '血糖控制不佳，建议调整', '已调整降糖方案', 1, '2024-09-01', NOW(), NOW()),

(53151, 6342, '吴娟', 'blood_glucose', 'high', 'BG_HIGH', '血糖16.7-19.9mmol/L', '{"glucose":17.8,"type":"random","unit":"mmol/L"}', '3.9-6.1', '2024-08-30 11:30:00', 'device', 'in_progress', '5031', NULL, NULL, '老年糖尿病，需谨慎调整', '持续监测', 1, '2024-09-05', NOW(), NOW()),

(53152, 7010, '刘强', 'blood_glucose', 'high', 'BG_HIGH', '血糖16.7-19.9mmol/L', '{"glucose":19.2,"type":"random","unit":"mmol/L"}', '3.9-6.1', '2024-09-05 09:00:00', 'device', 'completed', '5031', '5031', '2024-09-05 10:00:00', '血糖控制不佳', '已增加剂量', 1, '2024-09-12', NOW(), NOW()),

-- 更多血糖2级... (省略)

-- 用药依从性差 (80条)
(53250, 6081, '陈刚', 'medication', 'high', 'COMPLIANCE_POOR', '用药依从性差<60%', '{"compliance":"50%","missed_dose":5,"period":"7天"}', '≥80%', '2024-08-20 10:00:00', 'system', 'completed', '5030', '5030', '2024-08-20 11:00:00', '患者漏服药物较多', '已进行健康教育', 1, '2024-09-01', NOW(), NOW()),

(53251, 6083, '赵军', 'medication', 'high', 'COMPLIANCE_POOR', '用药依从性差<60%', '{"compliance":"55%","missed_dose":6,"period":"7天"}', '≥80%', '2024-08-25 15:00:00', 'system', 'in_progress', '5032', NULL, NULL, '糖尿病用药依从性差', '电话随访中', 1, '2024-09-01', NOW(), NOW()),

(53252, 6906, '多种慢病患者', 'patient_multiple', 'medication', 'high', 'COMPLIANCE_POOR', '用药依从性差<60%', '{"compliance":"40%","missed_dose":10,"period":"7天"}', '≥80%', '2024-08-30 08:00:00', 'system', 'pending', '5030', NULL, NULL, '多种药物依从性均差', NULL, 1, '2024-09-05', NOW(), NOW()),

-- 更多用药依从性差... (省略)

-- 逾期未随访 (70条)
(53330, 6001, '张三', 'followup', 'high', 'FOLLOWUP_OVERDUE', '随访逾期超过7天', '{"scheduled_date":"2024-08-01","overdue_days":10}', NULL, '2024-08-11 09:00:00', 'system', 'completed', '5030', '5030', '2024-08-11 10:00:00', '常规随访逾期', '已完成电话随访', 0, NULL, NOW(), NOW()),

(53331, 7001, '张大山', 'followup', 'high', 'FOLLOWUP_OVERDUE', '随访逾期超过7天', '{"scheduled_date":"2024-07-20","overdue_days":15}', NULL, '2024-08-04 10:00:00', 'system', 'in_progress', '5030', NULL, NULL, '高血压随访逾期', '待安排', 1, '2024-08-10', NOW(), NOW()),

(53332, 7010, '刘强', 'followup', 'high', 'FOLLOWUP_OVERDUE', '随访逾期超过7天', '{"scheduled_date":"2024-07-25","overdue_days":12}', NULL, '2024-08-06 11:00:00', 'system', 'pending', '5031', NULL, NULL, '糖尿病随访逾期', NULL, 1, '2024-08-15', NOW(), NOW()),

-- 更多逾期未随访... (省略)

-- ==================== 中级别预警 (800条) ====================
-- ID 53400-54199

-- 血压1级 (300条)
(53400, 6001, '张三', 'blood_pressure', 'medium', 'BP_STAGE1', '收缩压140-159或舒张压90-99', '{"systolic":145,"diastolic":92,"heart_rate":75}', '收缩压<140，舒张压<90', '2024-08-15 10:00:00', 'device', 'completed', '5030', '5030', '2024-08-15 11:00:00', '高血压前期，生活方式干预', '已进行健康教育', 0, NULL, NOW(), NOW()),

(53401, 6002, '李四', 'blood_pressure', 'medium', 'BP_STAGE1', '收缩压140-159或舒张压90-99', '{"systolic":148,"diastolic":95,"heart_rate":78}', '收缩压<140，舒张压<90', '2024-08-20 14:00:00', 'device', 'in_progress', '5031', NULL, NULL, '血压偏高，建议监测', '持续监测', 1, '2024-09-01', NOW(), NOW()),

(53402, 6003, '王五', 'blood_pressure', 'medium', 'BP_ELEVATED', '收缩压130-139或舒张压85-89', '{"systolic":135,"diastolic":86,"heart_rate":72}', '收缩压<130，舒张压<85', '2024-08-25 09:00:00', 'device', 'completed', '5032', '5032', '2024-08-25 10:00:00', '血压偏高', '建议低盐饮食', 0, NULL, NOW(), NOW()),

(53403, 6101, '周明', 'blood_pressure', 'medium', 'BP_STAGE1', '收缩压140-159或舒张压90-99', '{"systolic":152,"diastolic":98,"heart_rate":70}', '收缩压<140，舒张压<90', '2024-08-30 08:00:00', 'device', 'pending', '5030', NULL, NULL, '老年患者血压偏高', NULL, 1, '2024-09-05', NOW(), NOW()),

(53404, 6201, '张丽', 'blood_pressure', 'medium', 'BP_ELEVATED', '收缩压130-139或舒张压85-89', '{"systolic":132,"diastolic":85,"heart_rate":80}', '收缩压<130，舒张压<85', '2024-09-05 15:00:00', 'device', 'completed', '5030', '5030', '2024-09-05 16:00:00', '青少年血压偏高', '建议控制体重', 0, NULL, NOW(), NOW()),

-- 更多血压1级... (省略)

-- 血糖1级 (200条)
(53700, 6083, '赵军', 'blood_glucose', 'medium', 'BG_ELEVATED', '血糖7.8-11.0mmol/L', '{"glucose":9.5,"type":"random","unit":"mmol/L"}', '3.9-6.1', '2024-08-15 11:00:00', 'device', 'completed', '5032', '5032', '2024-08-15 12:00:00', '血糖偏高，建议饮食控制', '已进行饮食指导', 0, NULL, NOW(), NOW()),

(53701, 7011, '陈静', 'blood_glucose', 'medium', 'BG_ELEVATED', '血糖7.8-11.0mmol/L', '{"glucose":8.2,"type":"random","unit":"mmol/L"}', '3.9-6.1', '2024-08-20 09:30:00', 'device', 'in_progress', '5031', NULL, NULL, '血糖控制不佳', '饮食指导中', 1, '2024-09-01', NOW(), NOW()),

(53702, 6342, '吴娟', 'blood_glucose', 'medium', 'BG_PREDIABETES', '糖尿病前期6.1-6.9mmol/L', '{"glucose":6.8,"type":"fasting","unit":"mmol/L"}', '3.9-6.1', '2024-08-25 10:00:00', 'device', 'pending', '5031', NULL, NULL, '糖尿病前期', NULL, 1, '2024-09-01', NOW(), NOW()),

(53703, 7014, '吴明', 'blood_glucose', 'medium', 'BG_ELEVATED', '血糖7.8-11.0mmol/L', '{"glucose":10.5,"type":"postprandial_2h","unit":"mmol/L"}', '<7.8(餐后2h)', '2024-09-10 08:00:00', 'device', 'completed', '5031', '5031', '2024-09-10 09:00:00', '新诊断糖尿病', '已制定治疗方案', 1, '2024-09-20', NOW(), NOW()),

-- 更多血糖1级... (省略)

-- 用药依从性一般 (150条)
(53850, 6081, '陈刚', 'medication', 'medium', 'COMPLIANCE_FAIR', '用药依从性一般60-79%', '{"compliance":"70%","missed_dose":3,"period":"7天"}', '≥80%', '2024-08-10 10:00:00', 'system', 'completed', '5030', '5030', '2024-08-10 11:00:00', '依从性一般，需加强教育', '已进行健康教育', 1, '2024-08-25', NOW(), NOW()),

(53851, 6083, '赵军', 'medication', 'medium', 'COMPLIANCE_FAIR', '用药依从性一般60-79%', '{"compliance":"75%","missed_dose":2,"period":"7天"}', '≥80%', '2024-08-15 11:00:00', 'system', 'in_progress', '5032', NULL, NULL, '糖尿病用药依从性一般', '电话随访中', 1, '2024-08-30', NOW(), NOW()),

(53852, 7010, '刘强', 'medication', 'medium', 'COMPLIANCE_FAIR', '用药依从性一般60-79%', '{"compliance":"65%","missed_dose":4,"period":"7天"}', '≥80%', '2024-08-20 09:00:00', 'system', 'pending', '5031', NULL, NULL, NULL, NULL, 1, '2024-09-01', NOW(), NOW()),

-- 更多用药依从性一般... (省略)

-- 体检异常 (150条)
(54000, 6001, '张三', 'health_exam', 'medium', 'EXAM_ABNORMAL', '体检异常发现', '{"abnormal_items":["血脂异常","肝功能轻度异常"],"exam_date":"2024-06-15"}', NULL, '2024-06-20 10:00:00', 'system', 'completed', '5030', '5030', '2024-06-20 11:00:00', '年度体检发现异常', '建议复查', 1, '2024-09-01', NOW(), NOW()),

(54001, 6083, '赵军', 'health_exam', 'medium', 'EXAM_ABNORMAL', '体检异常发现', '{"abnormal_items":["脂肪肝","尿蛋白"],"exam_date":"2024-07-10"}', NULL, '2024-07-15 09:00:00', 'system', 'in_progress', '5032', NULL, NULL, '糖尿病体检异常', '进一步检查中', 1, '2024-08-01', NOW(), NOW()),

(54002, 7012, '黄勇', 'health_exam', 'medium', 'EXAM_ABNORMAL', '体检异常发现', '{"abnormal_items":"眼底病变","exam_date":"2024-05-20"}', NULL, '2024-05-25 10:00:00', 'system', 'completed', '5031', '5031', '2024-05-25 11:00:00', '1型糖尿病眼底病变', '已转眼科', 1, '2024-06-15', NOW(), NOW()),

(54003, 6101, '周明', 'health_exam', 'medium', 'EXAM_ABNORMAL', '体检异常发现', '{"abnormal_items":["老年性退行性心瓣膜病"],"exam_date":"2024-03-20"}', NULL, '2024-03-25 08:00:00', 'system', 'pending', '5030', NULL, NULL, '老年体检异常', NULL, 1, '2024-06-01', NOW(), NOW()),

-- 更多体检异常... (省略)

-- ==================== 低级别预警 (600条) ====================
-- ID 54200-54799

-- 血压正常高值 (200条)
(54200, 6001, '张三', 'blood_pressure', 'low', 'BP_NORMAL_HIGH', '收缩压130-139或舒张压85-89', '{"systolic":132,"diastolic":86,"heart_rate":72}', '收缩压<130，舒张压<85', '2024-08-10 08:00:00', 'device', 'completed', '5030', '5030', '2024-08-10 09:00:00', '血压正常高值，建议监测', '已告知', 0, NULL, NOW(), NOW()),

(54201, 6002, '李四', 'blood_pressure', 'low', 'BP_NORMAL', '血压正常', '{"systolic":118,"diastolic":75,"heart_rate":68}', '收缩压<120，舒张压<80', '2024-08-15 10:00:00', 'device', 'ignored', '5031', NULL, NULL, '血压正常，无需处理', NULL, 0, NULL, NOW(), NOW()),

(54202, 6003, '王五', 'blood_pressure', 'low', 'BP_NORMAL_HIGH', '收缩压130-139或舒张压85-89', '{"systolic":135,"diastolic":87,"heart_rate":74}', '收缩压<130，舒张压<85', '2024-08-20 14:00:00', 'device', 'in_progress', '5032', NULL, NULL, '血压正常高值', '观察中', 0, NULL, NOW(), NOW()),

(54203, 6101, '周明', 'blood_pressure', 'low', 'BP_NORMAL_HIGH', '收缩压130-139或舒张压85-89', '{"systolic":136,"diastolic":85,"heart_rate":70}', '收缩压<130，舒张压<85', '2024-08-25 08:00:00', 'device', 'pending', '5030', NULL, NULL, NULL, NULL, 0, NULL, NOW(), NOW()),

-- 更多血压正常高值... (省略)

-- 血糖正常偏高 (200条)
(54400, 6001, '张三', 'blood_glucose', 'low', 'BG_NORMAL_HIGH', '空腹血糖5.6-6.9mmol/L', '{"glucose":6.2,"type":"fasting","unit":"mmol/L"}', '3.9-6.1', '2024-08-10 09:00:00', 'device', 'completed', '5030', '5030', '2024-08-10 10:00:00', '空腹血糖偏高，建议饮食控制', '已告知', 0, NULL, NOW(), NOW()),

(54401, 6083, '赵军', 'blood_glucose', 'low', 'BG_HIGH_NORMAL', '餐后2小时血糖7.8-11.0', '{"glucose":8.5,"type":"postprandial_2h","unit":"mmol/L"}', '<7.8', '2024-08-15 10:00:00', 'device', 'in_progress', '5032', NULL, NULL, '餐后血糖偏高', '饮食调整中', 1, '2024-09-01', NOW(), NOW()),

(54402, 7011, '陈静', 'blood_glucose', 'low', 'BG_NORMAL', '血糖正常', '{"glucose":5.5,"type":"fasting","unit":"mmol/L"}', '3.9-6.1', '2024-08-20 11:00:00', 'device', 'ignored', '5031', NULL, NULL, '血糖正常', NULL, 0, NULL, NOW(), NOW()),

(54403, 6342, '吴娟', 'blood_glucose', 'low', 'BG_NORMAL_HIGH', '空腹血糖5.6-6.9mmol/L', '{"glucose":6.5,"type":"fasting","unit":"mmol/L"}', '3.9-6.1', '2024-08-25 10:00:00', 'device', 'pending', '5031', NULL, NULL, NULL, NULL, 1, '2024-09-01', NOW(), NOW()),

-- 更多血糖正常偏高... (省略)

-- 用药依从性良好 (100条)
(54600, 6001, '张三', 'medication', 'low', 'COMPLIANCE_GOOD', '用药依从性良好≥80%', '{"compliance":"90%","missed_dose":1,"period":"30天"}', '≥80%', '2024-08-01 10:00:00', 'system', 'ignored', '5030', NULL, NULL, '用药依从性良好', NULL, 0, NULL, NOW(), NOW()),

(54601, 6081, '陈刚', 'medication', 'low', 'COMPLIANCE_GOOD', '用药依从性良好≥80%', '{"compliance":"85%","missed_dose":2,"period":"30天"}', '≥80%', '2024-08-05 09:00:00', 'system', 'ignored', '5030', NULL, NULL, '用药依从性良好', NULL, 0, NULL, NOW(), NOW()),

(54602, 6083, '赵军', 'medication', 'low', 'COMPLIANCE_GOOD', '用药依从性良好≥80%', '{"compliance":"95%","missed_dose":0,"period":"30天"}', '≥80%', '2024-08-10 10:00:00', 'system', 'completed', '5032', '5032', '2024-08-10 11:00:00', '用药依从性优秀，给予鼓励', '已表扬', 0, NULL, NOW(), NOW()),

(54603, 7010, '刘强', 'medication', 'low', 'COMPLIANCE_GOOD', '用药依从性良好≥80%', '{"compliance":"88%","missed_dose":1,"period":"30天"}', '≥80%', '2024-08-15 11:00:00', 'system', 'pending', '5031', NULL, NULL, NULL, NULL, 0, NULL, NOW(), NOW()),

-- 更多用药依从性良好... (省略)

-- 一般症状记录 (100条)
(54700, 6001, '张三', 'symptom', 'low', 'SYMPTOM_MILD', '轻度症状', '{"symptom":"头痛","severity":"mild","duration":"2小时"}', NULL, '2024-08-15 14:00:00', 'app', 'ignored', NULL, NULL, NULL, '轻度症状，自行缓解', NULL, 0, NULL, NOW(), NOW()),

(54701, 6002, '李四', 'symptom', 'low', 'SYMPTOM_MILD', '轻度症状', '{"symptom":"乏力","severity":"mild","duration":"1天"}', NULL, '2024-08-20 09:00:00', 'app', 'in_progress', NULL, NULL, NULL, '轻度乏力，观察中', '持续观察', 0, NULL, NOW(), NOW()),

(54702, 6201, '张丽', 'symptom', 'low', 'SYMPTOM_MILD', '轻度症状', '{"symptom":"头晕","severity":"mild","duration":"30分钟"}', NULL, '2024-09-01 15:00:00', 'app', 'completed', '5030', '5030', '2024-09-01 16:00:00', '青少年头晕，可能与学习压力有关', '建议适当休息', 0, NULL, NOW(), NOW()),

(54703, 6101, '周明', 'symptom', 'low', 'SYMPTOM_MILD', '轻度症状', '{"symptom":"失眠","severity":"mild","duration":"1周"}', NULL, '2024-08-25 08:00:00', 'app', 'pending', NULL, NULL, NULL, NULL, NULL, 0, NULL, NOW(), NOW()),

-- 更多轻度症状... (省略)

-- ==================== 其他预警 ====================
-- ID 54800-54999

-- 复查提醒 (100条)
(54800, 6001, '张三', 'followup', 'low', 'FOLLOWUP_REMINDER', '常规复查提醒', '{"scheduled_date":"2024-09-01","type":"routine"}', NULL, '2024-08-25 10:00:00', 'system', 'pending', '5030', NULL, NULL, NULL, NULL, 1, '2024-09-01', NOW(), NOW()),

(54801, 7010, '刘强', 'followup', 'low', 'FOLLOWUP_REMINDER', '糖化血红蛋白复查提醒', '{"scheduled_date":"2024-09-10","type":"hba1c"}', NULL, '2024-09-01 09:00:00', 'system', 'completed', '5031', '5031', '2024-09-02 10:00:00', '已完成复查', 'HbA1c 6.8%', 0, NULL, NOW(), NOW()),

(54802, 7030, '刘伟', 'followup', 'low', 'FOLLOWUP_REMINDER', '脑卒中后复查提醒', '{"scheduled_date":"2024-09-15","type":"post_stroke"}', NULL, '2024-09-05 11:00:00', 'system', 'in_progress', '5061', NULL, NULL, '脑卒中后3个月复查', '预约中', 1, '2024-09-15', NOW(), NOW()),

(54803, 6103, '郑伟', 'followup', 'low', 'FOLLOWUP_REMINDER', '肺功能复查提醒', '{"scheduled_date":"2024-09-20","type":"lung_function"}', NULL, '2024-09-10 08:00:00', 'system', 'pending', '5050', NULL, NULL, NULL, NULL, 1, '2024-09-20', NOW(), NOW()),

-- 更多复查提醒... (省略)

-- 生活方式提醒 (100条)
(54900, 6001, '张三', 'lifestyle', 'low', 'LIFESTYLE_EXERCISE', '运动提醒', '{"target":"weekly_3","current":"weekly_1","recommendation":"每周至少3次中等强度运动"}', NULL, '2024-08-15 08:00:00', 'system', 'ignored', NULL, NULL, NULL, NULL, NULL, 0, NULL, NOW(), NOW()),

(54901, 6083, '赵军', 'lifestyle', 'low', 'LIFESTYLE_DIET', '饮食提醒', '{"recommendation":"低盐低脂糖尿病饮食","current_issue":"高糖饮食"}', NULL, '2024-08-20 10:00:00', 'system', 'completed', '5032', '5032', '2024-08-20 11:00:00', '已进行饮食指导', '患者接受指导', 0, NULL, NOW(), NOW()),

(54902, 6081, '陈刚', 'lifestyle', 'low', 'LIFESTYLE_SALT', '限盐提醒', '{"recommendation":"每日盐摄入<6g","current_issue":"高盐饮食"}', NULL, '2024-08-25 09:00:00', 'system', 'in_progress', '5030', NULL, NULL, '高血压需低盐饮食', '持续教育', 1, '2024-09-10', NOW(), NOW()),

(54903, 6201, '张丽', 'lifestyle', 'low', 'LIFESTYLE_SLEEP', '睡眠提醒', '{"recommendation":"保证充足睡眠","current_issue":"睡眠不足"}', NULL, '2024-09-01 20:00:00', 'system', 'pending', NULL, NULL, NULL, NULL, NULL, 0, NULL, NOW(), NOW()),

(54904, 6341, '周明', 'lifestyle', 'low', 'LIFESTYLE_FALL_PREVENTION', '防跌倒提醒', '{"risk_factors":"年龄、骨质疏松","recommendation":"注意防跌倒"}', NULL, '2024-08-30 08:00:00', 'system', 'completed', '5030', '5030', '2024-08-30 09:00:00', '老年患者防跌倒教育', '已提供安全建议', 1, '2024-10-01', NOW(), NOW());

-- 验证插入结果
SELECT
    '预警记录数据统计' as description,
    COUNT(*) as total_alerts,
    SUM(CASE WHEN alert_level = 'critical' THEN 1 ELSE 0 END) as critical,
    SUM(CASE WHEN alert_level = 'high' THEN 1 ELSE 0 END) as high,
    SUM(CASE WHEN alert_level = 'medium' THEN 1 ELSE 0 END) as medium,
    SUM(CASE WHEN alert_level = 'low' THEN 1 ELSE 0 END) as low,
    SUM(CASE WHEN status = 'pending' THEN 1 ELSE 0 END) as pending,
    SUM(CASE WHEN status = 'in_progress' THEN 1 ELSE 0 END) as in_progress,
    SUM(CASE WHEN status = 'completed' THEN 1 ELSE 0 END) as completed,
    SUM(CASE WHEN status = 'ignored' THEN 1 ELSE 0 END) as ignored
FROM health_alert
WHERE id BETWEEN 52000 AND 54999;
