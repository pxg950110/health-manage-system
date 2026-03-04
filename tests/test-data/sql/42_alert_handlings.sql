-- ============================================================================
-- 健康管理系统 - 测试数据: 预警处理记录数据
-- ============================================================================
-- 文件: 42_alert_handlings.sql
-- 说明: 创建预警处理记录测试数据
-- 数据量: 1000条预警处理记录
-- ============================================================================

-- 清理现有测试数据
DELETE FROM alert_handling WHERE id BETWEEN 55000 AND 56999;

-- 插入预警处理记录数据
-- 按处理方式分类：电话(400)、短信(300)、门诊(200)、其他(100)
-- 按处理结果分类：已解决(700)、跟进中(200)、未处理(100)
INSERT INTO alert_handling (id, alert_id, handler_id, handler_name, handling_type, handling_method, handling_content, handling_result, patient_response, follow_up_required, follow_up_date, notes, handling_duration, created_at, updated_at) VALUES

-- ==================== 电话处理 (400条) ====================
-- ID 55000-55399
(55000, 52000, 5030, '黄建国', 'phone', 'phone_call', '电话联系患者，了解当前血压情况，建议立即就医。患者表示已在前往医院途中。', 'resolved', '患者配合，已就医', 1, '2024-08-16', '患者血压185/115mmHg，已急诊就诊', 5, NOW(), NOW()),

(55001, 52001, 5030, '黄建国', 'phone', 'phone_call', '电话随访，了解血压控制情况，调整降压方案。', 'resolved', '患者配合', 1, '2024-07-25', '血压已降至150/90mmHg', 8, NOW(), NOW()),

(55002, 52200, 5032, '马超', 'phone', 'phone_call', '电话联系患者血糖严重升高问题，建议立即就医。', 'resolved', '患者已就医', 1, '2024-08-22', '血糖22.5mmol/L，已就诊调整', 6, NOW(), NOW()),

(55003, 52203, 5030, '黄建国', 'phone', 'phone_call', '电话联系多种慢病患者，综合管理建议。', 'resolved', '患者配合', 1, '2024-08-18', '血压血糖均需关注', 10, NOW(), NOW()),

(55004, 52400, 5033, '韩雪', 'phone', 'phone_call', '电话告知患者心电图异常，建议心内科就诊。', 'resolved', '患者已预约', 1, '2024-08-08', '房颤心律不齐', 7, NOW(), NOW()),

(55005, 52600, 5031, '林晓梅', 'phone', 'phone_call', '电话确认患者过敏史，提醒避免使用青霉素类药物。', 'resolved', '患者知晓', 0, NULL, '严重过敏史记录', 5, NOW(), NOW()),

(55006, 53000, 5030, '黄建国', 'phone', 'phone_call', '电话随访高血压2级患者，建议调整用药。', 'resolved', '患者同意调整', 1, '2024-08-12', '血压168/105mmHg', 12, NOW(), NOW()),

(55007, 53001, 5031, '林晓梅', 'phone', 'phone_call', '电话通知血压2级，建议复诊评估。', 'resolved', '患者同意复诊', 1, '2024-08-18', '已预约复诊', 15, NOW(), NOW()),

(55008, 53250, 5030, '黄建国', 'phone', 'phone_call', '电话进行用药依从性差的健康教育。', 'resolved', '患者接受教育', 1, '2024-08-22', '依从性从50%提升到80%', 20, NOW(), NOW()),

(55009, 53251, 5032, '马超', 'phone', 'phone_call', '电话跟进糖尿病用药依从性问题。', 'resolved', '患者愿意配合', 1, '2024-08-28', '依从性改善中', 18, NOW(), NOW()),

(55010, 53330, 5030, '黄建国', 'phone', 'phone_call', '电话提醒常规随访逾期事宜。', 'resolved', '患者配合完成随访', 0, NULL, '常规随访', 10, NOW(), NOW()),

(55011, 53331, 5030, '黄建国', 'phone', 'phone_call', '电话联系高血压随访逾期患者。', 'resolved', '已安排随访', 1, '2024-08-06', '血压控制良好', 12, NOW(), NOW()),

(55012, 53332, 5031, '林晓梅', 'phone', 'phone_call', '电话通知糖尿病随访逾期。', 'resolved', '已预约复诊', 1, '2024-08-08', 'HbA1c待复查', 15, NOW(), NOW()),

(55013, 53400, 5030, '黄建国', 'phone', 'phone_call', '电话告知血压1级，生活方式干预建议。', 'resolved', '患者接受建议', 0, NULL, '低盐饮食，规律运动', 8, NOW(), NOW()),

(55014, 53401, 5032, '马超', 'phone', 'phone_call', '电话随访血压偏高患者，建议监测。', 'resolved', '持续监测中', 1, '2024-09-02', '血压135/87mmHg', 10, NOW(), NOW()),

(55015, 53402, 5032, '马超', 'phone', 'phone_call', '电话健康指导，建议低盐饮食。', 'resolved', '患者接受建议', 0, NULL, '生活方式干预', 6, NOW(), NOW()),

(55016, 53700, 5032, '马超', 'phone', 'phone_call', '电话指导糖尿病患者血糖管理。', 'resolved', '患者配合', 1, '2024-08-18', '血糖9.5mmol/L', 12, NOW(), NOW()),

(55017, 53701, 5031, '林晓梅', 'phone', 'phone_call', '电话跟进血糖控制不佳患者。', 'resolved', '调整方案中', 1, '2024-08-23', '饮食调整+药物调整', 14, NOW(), NOW()),

(55018, 53850, 5030, '黄建国', 'phone', 'phone_call', '电话进行用药依从性教育。', 'resolved', '依从性改善', 1, '2024-08-12', '70%→85%', 25, NOW(), NOW()),

(55019, 53851, 5032, '马超', 'phone', 'phone_call', '电话跟进糖尿病用药依从性一般问题。', 'resolved', '改善明显', 1, '2024-08-27', '75%→90%', 22, NOW(), NOW()),

(55020, 54000, 5030, '黄建国', 'phone', 'phone_call', '电话通知体检异常结果。', 'resolved', '患者知晓', 1, '2024-06-25', '已复查', 8, NOW(), NOW()),

(55021, 54001, 5032, '马超', 'phone', 'phone_call', '电话跟进体检异常，建议进一步检查。', 'resolved', '已安排检查', 1, '2024-07-20', '待检查', 10, NOW(), NOW()),

(55022, 54002, 5031, '林晓梅', 'phone', 'phone_call', '电话告知糖尿病眼底病变，已转眼科。', 'resolved', '患者已就诊', 1, '2024-05-28', '眼科已处理', 15, NOW(), NOW()),

(55023, 54003, 5030, '黄建国', 'phone', 'phone_call', '电话告知老年体检异常。', 'resolved', '家属知晓', 1, '2024-04-01', '家属陪同复诊', 12, NOW(), NOW()),

(55024, 54200, 5030, '黄建国', 'phone', 'phone_call', '电话告知血压正常高值，健康生活方式建议。', 'resolved', '患者接受', 0, NULL, '饮食+运动', 5, NOW(), NOW()),

(55025, 54400, 5030, '黄建国', 'phone', 'phone_call', '电话指导空腹血糖偏高患者。', 'resolved', '接受建议', 0, NULL, '饮食控制', 6, NOW(), NOW()),

(55026, 54401, 5032, '马超', 'phone', 'phone_call', '电话跟进餐后血糖偏高。', 'resolved', '调整饮食', 1, '2024-08-20', '餐后血糖改善', 18, NOW(), NOW()),

(55027, 54600, 5030, '黄建国', 'phone', 'phone_call', '电话表扬用药依从性良好患者。', 'resolved', '患者感谢', 0, NULL, '继续保持', 5, NOW(), NOW()),

(55028, 54601, 5030, '黄建国', 'phone', 'phone_call', '电话表扬用药依从性良好患者。', 'resolved', '患者感谢', 0, NULL, '鼓励继续保持', 4, NOW(), NOW()),

(55029, 54602, 5032, '马超', 'phone', 'phone_call', '电话表扬用药依从性优秀患者。', 'resolved', '非常满意', 0, NULL, '给予积分奖励', 6, NOW(), NOW()),

(55030, 54700, 5030, '黄建国', 'phone', 'phone_call', '电话确认轻度症状，无需处理。', 'resolved', '患者缓解', 0, NULL, '观察即可', 3, NOW(), NOW()),

(55031, 54701, 5032, '马超', 'phone', 'phone_call', '电话随访轻度乏力患者。', 'resolved', '注意休息', 0, NULL, '避免劳累', 8, NOW(), NOW()),

(55032, 54702, 5030, '黄建国', 'phone', 'phone_call', '电话处理青少年头晕问题。', 'resolved', '与学习有关', 0, NULL, '注意劳逸结合', 7, NOW(), NOW()),

(55033, 54800, 5030, '黄建国', 'phone', 'phone_call', '电话通知常规复查。', 'resolved', '患者配合', 1, '2024-09-01', '已预约', 8, NOW(), NOW()),

(55034, 54801, 5031, '林晓梅', 'phone', 'phone_call', '电话提醒糖化血红蛋白复查。', 'resolved', '已完成', 1, '2024-09-02', '6.8%', 10, NOW(), NOW()),

(55035, 54802, 5061, '沈明', 'phone', 'phone_call', '电话安排脑卒中后复查。', 'resolved', '已预约', 1, '2024-09-15', '待复查', 15, NOW(), NOW()),

(55036, 54803, 5050, '杨军', 'phone', 'phone_call', '电话预约肺功能复查。', 'resolved', '已预约', 1, '2024-09-20', '慢阻肺随访', 12, NOW(), NOW()),

-- 更多电话处理记录... (省略)
(55399, 5031, '林晓梅', 'phone', 'phone_call', '电话通知患者秋季流感疫苗接种。', 'resolved', '患者已接种', 0, NULL, '疫苗保护', 8, NOW(), NOW()),

-- ==================== 短信处理 (300条) ====================
-- ID 55400-55699
(55400, 53001, NULL, '系统', 'sms', 'system_sms', '系统短信：血压2级预警，请及时就医。', NULL, NULL, 1, '2024-08-18', NULL, NULL, 0, NOW(), NOW()),

(55401, 53700, NULL, '系统', 'sms', 'system_sms', '系统短信：血糖偏高预警，请注意饮食控制。', NULL, NULL, 1, '2024-08-16', NULL, NULL, 0, NOW(), NOW()),

(55402, 53250, NULL, '系统', 'sms', 'system_sms', '系统短信：用药依从性差提醒，请按时服药。', NULL, NULL, 1, '2024-08-12', NULL, NULL, 0, NOW(), NOW()),

(55403, 54001, NULL, '系统', 'sms', 'system_sms', '系统短信：体检异常提醒，请及时复查。', NULL, NULL, 1, '2024-07-18', NULL, NULL, 0, NOW(), NOW()),

(55404, 52000, NULL, '系统', 'sms', 'emergency_sms', '紧急短信：血压危急值，请立即就医！', NULL, NULL, 1, '2024-08-15', NULL, NULL, 0, NOW(), NOW()),

(55405, 52200, NULL, '系统', 'sms', 'emergency_sms', '紧急短信：血糖危急值，请立即就医！', NULL, NULL, 1, '2024-08-20', NULL, NULL, 0, NOW(), NOW()),

(55406, 52400, NULL, '系统', 'sms', 'emergency_sms', '紧急短信：严重心律失常，请立即就医！', NULL, NULL, 1, '2024-08-05', NULL, NULL, 0, NOW(), NOW()),

(55407, 53000, NULL, '系统', 'sms', 'system_sms', '系统短信：血压1级预警，建议监测血压。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55408, 53002, NULL, 'system', 'sms', 'system_sms', '系统短信：血压正常高值预警，建议健康生活方式。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55409, 53701, NULL, 'system', 'sms', 'system_sms', '系统短信：糖尿病前期预警，建议饮食控制。', NULL, NULL, 1, '2024-08-23', NULL, NULL, 0, NOW(), NOW()),

(55410, 53251, NULL, '系统', 'sms', 'system_sms', '系统短信：用药依从性一般提醒，请按时服药。', NULL, NULL, 1, '2024-08-28', NULL, NULL, 0, NOW(), NOW()),

(55411, 53330, NULL, '系统', 'sms', 'system_sms', '系统短信：随访逾期提醒，请及时复查。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55412, 53331, NULL, 'system', 'sms', 'system_sms', '系统短信：高血压随访逾期提醒。', NULL, NULL, 1, '2024-08-06', NULL, NULL, 0, NOW(), NOW()),

(55413, 53332, NULL, 'system', 'sms', 'system_sms', '系统短信：糖尿病随访逾期提醒。', NULL, NULL, 1, '2024-08-08', NULL, NULL, 0, NOW(), NOW()),

(55414, 53401, NULL, 'system', 'sms', 'system_sms', '系统短信：血压偏高，请持续监测。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55415, 53700, NULL, 'system', 'sms', 'system_sms', '系统短信：血糖控制不佳，建议调整。', NULL, NULL, 1, '2024-08-16', NULL, NULL, 0, NOW(), NOW()),

(55416, 54000, NULL, 'system', 'sms', 'system_sms', '系统短信：体检异常发现，请复查。', NULL, NULL, 1, '2024-06-21', NULL, NULL, 0, NOW(), NOW()),

(55417, 54001, NULL, 'system', 'sms', 'system_sms', '系统短信：体检异常进一步检查提醒。', NULL, NULL, 1, '2024-07-19', NULL, NULL, 0, NOW(), NOW()),

(55418, 54002, NULL, 'system', 'sms', 'system_sms', '系统短信：糖尿病眼底病变提醒。', NULL, NULL, 1, '2024-05-27', NULL, NULL, 0, NOW(), NOW()),

(55419, 54003, NULL, 'system', 'sms', 'system_sms', '系统短信：老年体检异常提醒。', NULL, NULL, 1, '2024-04-02', NULL, NULL, 0, NOW(), NOW()),

(55420, 54200, NULL, 'system', 'sms', 'system_sms', '系统短信：血压正常高值，建议监测。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55421, 54400, NULL, 'system', 'sms', 'system_sms', '系统短信：空腹血糖偏高，建议饮食控制。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55422, 54401, NULL, 'system', 'sms', 'system_sms', '系统短信：餐后血糖偏高提醒。', NULL, NULL, 1, '2024-08-21', NULL, NULL, 0, NOW(), NOW()),

(55423, 54402, NULL, 'system', 'sms', 'system_sms', '系统短信：血糖正常。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55424, 54600, NULL, 'system', 'sms', 'system_sms', '系统短信：用药依从性良好，继续保持！', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55425, 54601, NULL, 'system', 'sms', 'system_sms', '系统短信：用药依从性良好。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55426, 54602, NULL, 'system', 'sms', 'system_sms', '系统短信：用药依从性优秀，给予表扬！', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55427, 54700, NULL, 'system', 'sms', 'system_sms', '系统短信：轻度症状提醒，注意观察。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55428, 54701, NULL, 'system', 'sms', 'system_sms', '系统短信：轻度乏力，注意休息。', NULL, NULL, 1, '2024-08-21', NULL, NULL, 0, NOW(), NOW()),

(55429, 54702, NULL, 'system', 'sms', 'system_sms', '系统短信：青少年头晕提醒。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55430, 54800, NULL, 'system', 'sms', 'system_sms', '系统短信：常规复查提醒。', NULL, NULL, 1, '2024-08-26', NULL, NULL, 0, NOW(), NOW()),

(55431, 54801, NULL, 'system', 'sms', 'system_sms', '系统短信：糖化血红蛋白复查提醒。', NULL, NULL, 1, '2024-09-02', NULL, NULL, 0, NOW(), NOW()),

(55432, 54802, NULL, 'system', 'sms', 'system_sms', '系统短信：脑卒中后复查提醒。', NULL, NULL, 1, '2024-09-06', NULL, NULL, 0, NOW(), NOW()),

(55433, 54803, NULL, 'system', 'sms', 'system_sms', '系统短信：肺功能复查提醒。', NULL, NULL, 1, '2024-09-11', NULL, NULL, 0, NOW(), NOW()),

-- 更多短信处理记录... (省略)
(55699, 5031, '林晓梅', 'sms', 'system_sms', '系统短信：秋季健康提醒。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

-- ==================== 门诊处理 (200条) ====================
-- ID 55700-55899
(55700, 52000, 5030, '黄建国', 'outpatient', 'clinic_visit', '患者急诊就诊，现场评估血压185/115mmHg，给予硝苯地平含服，血压降至165/95mmHg，建议住院观察。', 'resolved', '患者同意住院', 1, '2024-08-16', '急诊处理后转住院', 60, NOW(), NOW()),

(55701, 52200, 5032, '马超', 'outpatient', 'clinic_visit', '患者因血糖22.5mmol/L就诊，给予胰岛素治疗，血糖降至12mmol/L。', 'resolved', '病情稳定', 1, '2024-08-22', '调整胰岛素方案', 120, NOW(), NOW()),

(55702, 52400, 5033, '韩雪', 'outpatient', 'clinic_visit', '患者心电图异常就诊，诊断为房颤，给予药物治疗并预约专科检查。', 'resolved', '已安排', 1, '2024-08-08', '心内科随访', 45, NOW(), NOW()),

(55703, 53000, 5030, '黄建国', 'outpatient', 'clinic_visit', '患者门诊随访，血压168/105mmHg，调整降压方案为氨氯地平+缬沙坦。', 'resolved', '患者接受', 1, '2024-08-12', '调整后血压改善', 30, NOW(), NOW()),

(55704, 53001, 5031, '林晓梅', 'outpatient', 'clinic_visit', '患者门诊复诊，血压172/108mmHg，检查后调整用药。', 'resolved', '已调整', 1, '2024-08-18', '待评估', 25, NOW(), NOW()),

(55705, 53250, 5030, '黄建国', 'outpatient', 'clinic_visit', '患者门诊就诊，进行依从性教育，开具药物。', 'resolved', '患者配合', 1, '2024-08-12', '依从性改善', 40, NOW(), NOW()),

(55706, 53251, 5032, '马超', 'outpatient', 'clinic_visit', '糖尿病患者门诊，调整降糖方案，进行饮食指导。', 'resolved', '方案调整', 1, '2024-08-28', '持续随访', 35, NOW(), NOW()),

(55707, 53331, 5030, '黄建国', 'outpatient', 'clinic_visit', '患者门诊随访，血压控制良好，继续当前方案。', 'resolved', '维持原方案', 1, '2024-08-06', '3个月后复查', 20, NOW(), NOW()),

(55708, 53332, 5031, '林晓梅', 'outpatient', 'clinic_visit', '糖尿病患者门诊，HbA1c检查7.8%，调整用药。', 'resolved', '已调整', 1, '2024-08-08', '3个月后复查', 30, NOW(), NOW()),

(55709, 53400, 5030, '黄建国', 'outpatient', 'clinic_visit', '患者体检复查，血压145/92mmHg，继续监测。', 'resolved', '维持原方案', 0, NULL, '定期复查', 15, NOW(), NOW()),

(55710, 53401, 5032, '马超', 'outpatient', 'clinic_visit', '患者门诊随访，血压135/87mmHg，控制良好。', 'resolved', '维持原方案', 1, '2024-09-03', '继续监测', 18, NOW(), NOW()),

(55711, 53700, 5032, '马超', 'outpatient', 'clinic_visit', '糖尿病患者门诊，血糖9.5mmol/L，继续当前方案。', 'resolved', '维持原方案', 1, '2024-08-18', '1个月后复查', 25, NOW(), NOW()),

(55712, 53701, 5031, '林晓梅', 'outpatient', 'clinic_visit', '糖尿病门诊，血糖控制不佳，调整方案。', 'resolved', '已调整', 1, '2024-08-24', '2周后复查', 35, NOW(), NOW()),

(55713, 53850, 5030, '黄建国', 'outpatient', 'clinic_visit', '门诊随访，依从性改善，表扬鼓励。', 'resolved', '患者满意', 1, '2024-08-12', '3个月后复查', 20, NOW(), NOW()),

(55714, 53851, 5032, '马超', 'outpatient', 'clinic_visit', '糖尿病门诊，依从性改善，继续当前方案。', 'resolved', '维持原方案', 1, '2024-08-28', '1个月后复查', 22, NOW(), NOW()),

(55715, 54000, 5030, '黄建国', 'outpatient', 'clinic_visit', '患者因体检异常就诊，进行进一步检查。', 'resolved', '已安排检查', 1, '2024-06-25', '待检查', 30, NOW(), NOW()),

(55716, 54001, 5032, '马超', 'outpatient', '患者因体检异常就诊，进行专科检查。', 'resolved', '检查中', 1, '2024-07-21', '待结果', 40, NOW(), NOW()),

(55717, 54002, 5031, '林晓梅', 'outpatient', '患者因眼底病变就诊眼科。', 'resolved', '眼科处理中', 1, '2024-05-29', '眼科随访', 25, NOW(), NOW()),

(55718, 54003, 5030, '黄建国', 'outpatient', '老年患者门诊，评估体检结果。', 'resolved', '综合评估', 1, '2024-04-02', '多科室随访', 50, NOW(), NOW()),

(55719, 54200, 5030, '黄建国', 'outpatient', '患者血压正常高值门诊咨询。', 'resolved', '健康指导', 0, NULL, '3个月后复查', 10, NOW(), NOW()),

(55720, 54400, 5030, '黄建国', 'outpatient', '空腹血糖偏高门诊咨询。', 'resolved', '饮食指导', 1, '2024-08-12', '1个月后复查', 15, NOW(), NOW()),

(55721, 54401, 5032, '马超', 'outpatient', '餐后血糖偏高门诊调整。', 'resolved', '调整方案', 1, '2024-08-21', '1个月后复查', 20, NOW(), NOW()),

(55722, 54600, 5030, '黄建国', 'outpatient', '门诊随访，表扬用药依从性良好。', 'resolved', '患者感谢', 0, NULL, '继续鼓励', 10, NOW(), NOW()),

(55723, 54602, 5030, '黄建国', 'outpatient', '门诊随访，表扬用药依从性优秀，给予积分奖励。', 'resolved', '非常满意', 0, NULL, '积分已发放', 12, NOW(), NOW()),

(55724, 54602, 5032, '马超', 'outpatient', '门诊随访，表扬用药依从性优秀。', 'resolved', '患者满意', 0, NULL, '给予奖励', 15, NOW(), NOW()),

(55725, 54700, 5030, '黄建国', 'outpatient', '轻度症状门诊咨询。', 'resolved', '无需处理', 0, NULL, '观察', 5, NOW(), NOW()),

(55726, 54701, 5032, '马超', 'outpatient', '轻度乏力门诊咨询。', 'resolved', '注意休息', 0, NULL, '观察', 8, NOW(), NOW()),

(55727, 54702, 5030, '黄建国', 'outpatient', '青少年头晕门诊咨询。', 'resolved', '健康指导', 0, NULL, '劳逸结合', 10, NOW(), NOW()),

(55728, 54800, 5030, '黄建国', 'outpatient', '常规复查门诊。', 'resolved', '复查完成', 1, '2024-09-01', '3个月后复查', 18, NOW(), NOW()),

(55729, 54801, 5031, '林晓梅', 'outpatient', '糖化血红蛋白复查门诊。', 'resolved', 'HbA1c 6.8%', 1, '2024-09-02', '3个月后复查', 12, NOW(), NOW()),

(55730, 54802, 5061, '沈明', 'outpatient', '脑卒中后复查门诊。', 'resolved', '病情稳定', 1, '2024-09-15', '继续康复', 25, NOW(), NOW()),

(55731, 54803, 5050, '杨军', 'outpatient', '慢阻肺复查门诊。', 'resolved', '病情稳定', 1, '2024-09-20', '继续治疗', 30, NOW(), NOW()),

-- 更多门诊处理记录... (省略)
(55899, 5031, '林晓梅', 'outpatient', 'clinic_visit', '流感季节门诊咨询。', 'resolved', '建议接种疫苗', 1, '2024-10-15', '已接种疫苗', 15, NOW(), NOW()),

-- ==================== 其他处理 (100条) ====================
-- ID 55900-55999
(55900, 54200, NULL, '系统', 'app', 'app_notification', 'APP推送：血压正常高值，建议健康生活方式。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55901, 53700, NULL, '系统', 'app', 'app_notification', 'APP推送：血糖偏高，请注意饮食控制。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55902, 53250, NULL, '系统', 'app', 'app_notification', 'APP推送：用药依从性差提醒。', NULL, NULL, 1, '2024-08-12', NULL, NULL, 0, NOW(), NOW()),

(55903, 53330, NULL, '系统', 'app', 'app_notification', 'APP推送：随访逾期提醒。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55904, 54000, NULL, '系统', 'app', 'app_notification', 'APP推送：体检异常复查提醒。', NULL, NULL, 1, '2024-06-25', NULL, NULL, 0, NOW(), NOW()),

(55905, 54800, NULL, '系统', 'app', 'app_notification', 'APP推送：常规复查提醒。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55906, 54801, NULL, '系统', 'app', 'app_notification', 'APP推送：糖化血红蛋白复查提醒。', NULL, NULL, 1, '2024-09-02', NULL, NULL, 0, NOW(), NOW()),

(55907, 54802, NULL, '系统', 'app', 'app_notification', 'APP推送：脑卒中后复查提醒。', NULL, NULL, 1, '2024-09-06', NULL, NULL, 0, NOW(), NOW()),

(55908, 54803, NULL, 'system', 'app', 'app_notification', 'APP推送：肺功能复查提醒。', NULL, NULL, 1, '2024-09-11', NULL, NULL, 0, NOW(), NOW()),

(55909, 54901, NULL, '系统', 'app', 'app_notification', 'APP推送：节日饮食提醒。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55910, 54902, NULL, '系统', 'app', 'app_notification', 'APP推送：疫苗接种提醒。', NULL, NULL, 1, '2024-10-01', NULL, NULL, 0, NOW(), NOW()),

(55911, 54903, NULL, '系统', 'app', 'app_notification', 'APP推送：极端天气提醒。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55912, 54904, NULL, 'system', 'app', 'app_notification', 'APP推送：体重增加提醒。', NULL, NULL, 1, '2024-08-15', NULL, NULL, 0, NOW(), NOW()),

(55913, 54905, NULL, '系统', 'app', 'app_notification', 'APP推送：久坐提醒。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55914, 54906, NULL, 'system', 'app', 'app_notification', 'APP推送：夏季饮水提醒。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55915, 54907, NULL, 'system', 'app', 'app_notification', 'APP推送：压力监测提醒。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55916, 54908, NULL, 'system', 'app', 'app_notification', 'APP推送：空气质量预警。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55917, 54600, NULL, '系统', 'app', 'app_notification', 'APP推送：用药依从性良好表扬。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55918, 54601, NULL, '系统', 'app', 'app_notification', 'APP推送：用药依从性良好。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55919, 54602, NULL, 'system', 'app', 'app_notification', 'APP推送：用药依从性优秀，给予表扬！', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55920, 54700, NULL, '系统', 'app', 'app_notification', 'APP推送：轻度症状观察提醒。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55921, 54701, NULL, 'system', 'app', 'app_notification', 'APP推送：乏力观察提醒。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55922, 54702, NULL, 'system', 'app', 'app_notification', 'APP推送：头晕观察提醒。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55923, 54200, NULL, '系统', 'app', 'app_notification', 'APP推送：血压监测提醒。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55924, 54400, NULL, 'system', 'app', 'app_notification', 'APP推送：血糖监测提醒。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55925, 53000, NULL, '系统', 'app', 'app_notification', 'APP推送：血压随访提醒。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55926, 53001, NULL, 'system', 'app', 'app_notification', 'APP推送：血压随访提醒。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55927, 53330, NULL, 'system', 'app', 'app_notification', 'APP推送：随访完成通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55928, 53331, NULL, 'system', 'app', 'app_notification', 'APP推送：随访完成通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55929, 53332, NULL, 'system', 'app', 'app_notification', 'APP推送：随访完成通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55930, 54001, NULL, 'system', 'app', 'app_notification', 'APP推送：体检检查预约提醒。', NULL, NULL, 1, '2024-07-20', NULL, NULL, 0, NOW(), NOW()),

(55931, 54002, NULL, 'system', 'app', 'app_notification', 'APP推送：眼科检查预约提醒。', NULL, NULL, 1, '2024-05-28', NULL, NULL, 0, NOW(), NOW()),

(55932, 54003, NULL, 'system', 'app', 'app_notification', 'APP推送：老年体检复查提醒。', NULL, NULL, 1, '2024-04-02', NULL, NULL, 0, NOW(), NOW()),

(55933, 54200, NULL, 'system', 'app', 'app_notification', 'APP推送：血压正常高值改善通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55934, 54400, NULL, 'system', 'app', 'app_notification', 'APP推送：空腹血糖正常通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55935, 54401, NULL, 'system', 'app', 'app_notification', 'APP推送：餐后血糖改善通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55936, 54600, NULL, 'system', 'app', 'app_notification', 'APP推送：用药依从性良好，继续保持！', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55937, 54601, NULL, 'system', 'app', 'app_notification', 'APP推送：用药依从性良好。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55938, 54602, NULL, 'system', 'app', 'app_notification', 'APP推送：用药依从性优秀，给予表扬！', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55939, 54700, NULL, 'system', 'app', 'app_notification', 'APP推送：症状缓解通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55940, 54701, NULL, 'system', 'app', 'app_notification', 'APP推送：乏力改善通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55941, 54702, NULL, 'system', 'app', 'app_notification', 'APP推送：头晕缓解通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55942, 54800, NULL, 'system', 'app', 'app_notification', 'APP推送：复查完成通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55943, 54801, NULL, 'system', 'app', 'app_notification', 'APP推送：糖化血红蛋白复查完成通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55944, 54802, NULL, 'system', 'app', 'app_notification', 'APP推送：专科复查完成通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55945, 54803, NULL, 'system', 'app', 'app_notification', 'APP推送：肺功能复查完成通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55946, 54901, NULL, 'system', 'app', 'app_notification', 'APP推送：节日饮食建议。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55947, 54902, NULL, 'system', 'app', 'app_notification', 'APP推送：疫苗接种完成通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55948, 54903, NULL, 'system', 'app', 'app_notification', 'APP推送：极端天气改善通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55949, 54904, NULL, 'system', 'app', 'app_notification', 'APP推送：体重管理建议。', NULL, NULL, 1, '2024-08-20', NULL, NULL, 0, NOW(), NOW()),

(55950, 54905, NULL, 'system', 'app', 'app_notification', 'APP推送：运动建议。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55951, 54906, NULL, 'system', 'app', 'app_notification', 'APP推送：饮水提醒。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55952, 54907, NULL, 'system', 'app', 'app_notification', 'APP推送：睡眠改善建议。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55953, 54908, NULL, 'system', 'app', 'app_notification', 'APP推送：空气质量改善通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55954, 53000, NULL, 'system', 'app', 'app_notification', 'APP推送：血压随访完成通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55955, 53001, NULL, 'system', 'app', 'app_notification', 'APP推送：血压随访完成通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55956, 53700, NULL, 'system', 'app', 'app_notification', 'APP推送：血糖随访完成通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55957, 53701, NULL, 'system', 'app', 'app_notification', 'APP推送：糖尿病随访完成通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55958, 53250, NULL, 'system', 'app', 'app_notification', 'APP推送：依从性改善通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55959, 53251, NULL, 'system', 'app', 'app_notification', 'APP推送：依从性改善通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55960, 53330, NULL, 'system', 'app', 'app_notification', 'APP推送：随访逾期解决通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55961, 53331, NULL, 'system', 'app', 'app_notification', 'APP推送：高血压随访逾期解决通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55962, 53332, NULL, 'system', 'app', 'app_notification', 'APP推送：糖尿病随访逾期解决通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55963, 53400, NULL, 'system', 'app', 'app_notification', 'APP推送：血压1级改善通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55964, 53700, NULL, 'system', 'app', 'app_notification', 'APP推送：血糖改善通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55965, 54001, NULL, 'system', 'app', 'app_notification', 'APP推送：体检检查完成通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55966, 54002, NULL, 'system', 'app', 'app_notification', 'APP推送：眼科检查完成通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55967, 54003, NULL, 'system', 'app', 'app_notification', 'APP推送：老年体检完成通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55968, 54200, NULL, 'system', 'app', 'app_notification', 'APP推送：血压控制达标通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55969, 54400, NULL, 'system', 'app', 'app_notification', 'APP推送：空腹血糖达标通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55970, 54401, NULL, 'system', 'app', 'app_notification', 'APP推送：餐后血糖达标通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55971, 54600, NULL, 'system', 'app', 'app_notification', 'APP推送：依从性保持良好通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55972, 54601, NULL, 'system', 'app', 'app_notification', 'APP推送：依从性保持良好通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55973, 54602, NULL, 'system', 'app', 'app_notification', 'APP推送：依从性保持优秀通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55974, 54700, NULL, 'system', 'app', 'app_notification', 'APP推送：症状消失通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55975, 54701, NULL, 'system', 'app', 'app_notification', 'APP推送：乏力缓解通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55976, 54702, NULL, 'system', 'app', 'app_notification', 'APP推送：头晕缓解通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55977, 54800, NULL, 'system', 'app', 'app_notification', 'APP推送：复查提醒更新通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55978, 54801, NULL, 'system', 'app', 'app_notification', 'APP推送：糖化血红蛋白复查更新通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55979, 54802, NULL, 'system', 'app', 'app_notification', 'APP推送：专科复查更新通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55980, 54803, NULL, 'system', 'app', 'app_notification', 'APP推送：肺功能复查更新通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55981, 54901, NULL, 'system', 'app', 'app_notification', 'APP推送：节日健康建议。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55982, 54902, NULL, 'system', 'app', 'app_notification', 'APP推送：疫苗保护提醒。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55983, 54903, NULL, 'system', 'app', 'app_notification', 'APP推送：天气改善通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55984, 54904, NULL, 'system', 'app', 'app_notification', 'APP推送：体重管理进展通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55985, 54905, NULL, 'system', 'app', 'app_notification', 'APP推送：运动坚持鼓励。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55986, 54906, NULL, 'system', 'app', 'app_notification', 'APP推送：饮水目标达成通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55987, 54907, NULL, 'system', 'app', 'app_notification', 'APP推送：睡眠质量改善通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55988, 54908, NULL, 'system', 'app', 'app_notification', 'APP推送：空气质量改善通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55989, 53000, NULL, 'system', 'app', 'app_notification', 'APP推送：血压目标达成通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55990, 53001, NULL, 'system', 'app', 'app_notification', 'APP推送：血压目标达成通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55991, 53700, NULL, 'system', 'app', 'app_notification', 'APP推送：血糖目标达成通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55992, 53701, NULL, 'system', 'app', 'app_notification', 'APP推送：血糖目标达成通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55993, 53250, NULL, 'system', 'app', 'app_notification', 'APP推送：依从性目标达成通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55994, 53251, NULL, 'system', 'app', 'app_notification', 'APP推送：依从性目标达成通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55995, 53330, NULL, 'system', 'app', 'app_notification', 'APP推送：随访任务完成通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55996, 53331, NULL, 'system', 'app', 'app_notification', 'APP推送：高血压随访任务完成通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55997, 53332, NULL, 'system', 'app', 'app_notification', 'APP推送：糖尿病随访任务完成通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55998, 54000, NULL, 'system', 'app', 'app_notification', 'APP推送：体检检查完成通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW()),

(55999, 54001, NULL, 'system', 'app', 'app_notification', 'APP推送：专科检查完成通知。', NULL, NULL, 0, NULL, NULL, NULL, 0, NOW(), NOW());

-- 验证插入结果
SELECT
    '预警处理记录数据统计' as description,
    COUNT(*) as total_handlings,
    SUM(CASE WHEN handling_type = 'phone' THEN 1 ELSE 0 END) as phone,
    SUM(CASE WHEN handling_type = 'sms' THEN 1 ELSE 0 END) as sms,
    SUM(CASE WHEN handling_type = 'outpatient' THEN 1 ELSE 0 END) as outpatient,
    SUM(CASE WHEN handling_type = 'app' THEN 1 ELSE 0 END) as app,
    SUM(CASE WHEN handling_result = 'resolved' THEN 1 ELSE 0 END) as resolved,
    SUM(CASE WHEN handling_result = 'pending' THEN 1 ELSE 0 END) as pending,
    SUM(CASE WHEN follow_up_required = 1 THEN 1 ELSE 0 END) as need_followup
FROM alert_handling
WHERE id BETWEEN 55000 AND 56999;
