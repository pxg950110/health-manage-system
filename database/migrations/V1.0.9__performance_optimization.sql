-- =============================================
-- 性能优化 - 数据库索引
-- 创建日期：2026-02-27
-- 版本：V1.0.9
-- =============================================

-- =============================================
-- 1. 患者表索引优化
-- =============================================

-- 患者姓名索引（模糊搜索优化）
CREATE INDEX IF NOT EXISTS idx_patient_name ON t_patient(name);

-- 患者手机号索引
CREATE INDEX IF NOT EXISTS idx_patient_phone ON t_patient(phone);

-- 患者身份证索引
CREATE INDEX IF NOT EXISTS idx_patient_id_card ON t_patient(id_card);

-- 患者状态索引
CREATE INDEX IF NOT EXISTS idx_patient_status ON t_patient(status);

-- 患者创建时间索引
CREATE INDEX IF NOT EXISTS idx_patient_created_time ON t_patient(created_time);

-- 复合索引：状态 + 创建时间
CREATE INDEX IF NOT EXISTS idx_patient_status_time ON t_patient(status, created_time);

-- =============================================
-- 2. 健康记录表索引优化
-- =============================================

-- 患者ID + 记录时间复合索引（查询患者历史记录）
CREATE INDEX IF NOT EXISTS idx_health_record_patient_time ON t_health_record(patient_id, record_time DESC);

-- 记录类型索引
CREATE INDEX IF NOT EXISTS idx_health_record_type ON t_health_record(record_type);

-- 记录时间索引
CREATE INDEX IF NOT EXISTS idx_health_record_time ON t_health_record(record_time);

-- =============================================
-- 3. 随访表索引优化
-- =============================================

-- 随访计划ID索引
CREATE INDEX IF NOT EXISTS idx_followup_plan_id ON t_followup(plan_id);

-- 患者ID + 随访时间复合索引
CREATE INDEX IF NOT EXISTS idx_followup_patient_time ON t_followup(patient_id, followup_time DESC);

-- 随访状态索引
CREATE INDEX IF NOT EXISTS idx_followup_status ON t_followup(status);

-- 计划随访时间索引
CREATE INDEX IF NOT EXISTS idx_followup_plan_time ON t_followup(plan_time);

-- 复合索引：状态 + 计划时间（待办随访查询）
CREATE INDEX IF NOT EXISTS idx_followup_status_plan_time ON t_followup(status, plan_time);

-- =============================================
-- 4. 问卷表索引优化
-- =============================================

-- 问卷模板ID索引
CREATE INDEX IF NOT EXISTS idx_questionnaire_template_id ON t_questionnaire(template_id);

-- 患者ID + 创建时间复合索引
CREATE INDEX IF NOT EXISTS idx_questionnaire_patient_time ON t_questionnaire(patient_id, created_time DESC);

-- 问卷状态索引
CREATE INDEX IF NOT EXISTS idx_questionnaire_status ON t_questionnaire(status);

-- =============================================
-- 5. AI调用日志表索引优化
-- =============================================

-- 模型ID + 创建时间复合索引
CREATE INDEX IF NOT EXISTS idx_ai_log_model_time ON sys_ai_call_log(model_id, created_time DESC);

-- 用户ID + 创建时间复合索引
CREATE INDEX IF NOT EXISTS idx_ai_log_user_time ON sys_ai_call_log(user_id, created_time DESC);

-- 状态索引
CREATE INDEX IF NOT EXISTS idx_ai_log_status ON sys_ai_call_log(status);

-- =============================================
-- 6. 体检数据表索引优化
-- =============================================

-- 患者ID + 体检日期复合索引
CREATE INDEX IF NOT EXISTS idx_health_exam_patient_date ON t_health_exam(patient_id, exam_date DESC);

-- 体检日期索引
CREATE INDEX IF NOT EXISTS idx_health_exam_date ON t_health_exam(exam_date);

-- =============================================
-- 7. 分析表统计信息更新
-- =============================================

-- 更新所有表的统计信息
ANALYZE t_patient;
ANALYZE t_health_record;
ANALYZE t_followup;
ANALYZE t_questionnaire;
ANALYZE sys_ai_call_log;
ANALYZE t_health_exam;

-- =============================================
-- 完成
-- =============================================
