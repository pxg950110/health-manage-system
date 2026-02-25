-- =============================================
-- 清理测试数据脚本
-- 执行此脚本将清空所有测试数据
-- 警告: 此操作不可恢复！
-- =============================================

-- 开始事务
BEGIN;

-- 禁用外键检查
SET CONSTRAINTS ALL DEFERRED;

-- AI分析域
DELETE FROM ai_tag_task;
DELETE FROM ai_tag_model;
DELETE FROM ai_analyses;

-- 问卷域
DELETE FROM user_questionnaires;
DELETE FROM questionnaire_templates;

-- 患者相关
DELETE FROM patient_tags;
DELETE FROM follow_up_records;
DELETE FROM chronic_disease_records;
DELETE FROM health_exam;

-- CDR域
DELETE FROM cdr_health_profile_link;
DELETE FROM cdr_outpatient_visit;
DELETE FROM cdr_inpatient_visit;
DELETE FROM cdr_exam_report;
DELETE FROM cdr_exam_order;
DELETE FROM cdr_prescription_item;
DELETE FROM cdr_prescription;
DELETE FROM cdr_lab_result;
DELETE FROM cdr_lab_report;
DELETE FROM cdr_lab_order;
DELETE FROM cdr_diagnosis;
DELETE FROM cdr_patient_master;

-- EMPI域
DELETE FROM empi_cross_reference;
DELETE FROM empi_master;

-- 患者主表
DELETE FROM patients;

-- 字典数据
DELETE FROM dict_tag;
DELETE FROM dict_tag_category;
DELETE FROM dict_staff;
DELETE FROM dict_department;
DELETE FROM disease_types;

-- 用户数据
DELETE FROM user_roles;
DELETE FROM role_permissions;
DELETE FROM permissions;
DELETE FROM roles;
DELETE FROM users;

-- 提交事务
COMMIT;

-- 重置序列
ALTER SEQUENCE patients_id_seq RESTART WITH 1;
ALTER SEQUENCE empi_master_id_seq RESTART WITH 1;
ALTER SEQUENCE chronic_disease_records_id_seq RESTART WITH 1;
ALTER SEQUENCE follow_up_records_id_seq RESTART WITH 1;
ALTER SEQUENCE health_exam_id_seq RESTART WITH 1;

SELECT '测试数据已清理完成！' AS status;
