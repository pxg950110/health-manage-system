-- =============================================
-- 测试数据主执行脚本
-- 执行顺序: 1. 基础数据 -> 2. CDR数据 -> 3. 扩展数据
-- =============================================

-- 执行基础测试数据
\i test-data-1000-patients.sql

-- 执行CDR测试数据
\i test-data-cdr.sql

-- 执行扩展测试数据（标签、问卷、健康记录、就诊记录）
\i test-data-extended.sql

-- 显示最终统计
SELECT '===== 测试数据生成完成 =====' AS summary;

SELECT
    '基础数据' AS category,
    '' AS table_name,
    '' AS count
UNION ALL
SELECT '', '科室', COUNT(*) FROM dict_department
UNION ALL
SELECT '', '员工', COUNT(*) FROM dict_staff
UNION ALL
SELECT '', '用户', COUNT(*) FROM users
UNION ALL
SELECT '', '疾病类型', COUNT(*) FROM disease_types
UNION ALL
SELECT '', '患者', COUNT(*) FROM patients
UNION ALL
SELECT '', 'EMPI主索引', COUNT(*) FROM empi_master
UNION ALL
SELECT '', '慢病档案', COUNT(*) FROM chronic_disease_records
UNION ALL
SELECT '', '随访记录', COUNT(*) FROM follow_up_records
UNION ALL
SELECT '', '体检记录', COUNT(*) FROM health_exam
UNION ALL
SELECT '', '患者标签', COUNT(*) FROM patient_tags
UNION ALL
SELECT '', '问卷模板', COUNT(*) FROM questionnaire_templates
UNION ALL
SELECT '', '用户问卷', COUNT(*) FROM user_questionnaires
UNION ALL
SELECT '', 'AI分析', COUNT(*) FROM ai_analyses
UNION ALL
SELECT '扩展数据', '', ''
UNION ALL
SELECT '', '标签分类', COUNT(*) FROM dict_tag_category
UNION ALL
SELECT '', '标签', COUNT(*) FROM dict_tag
UNION ALL
SELECT '', '问卷模板', COUNT(*) FROM questionnaire_templates
UNION ALL
SELECT '', '用户问卷记录', COUNT(*) FROM user_questionnaires
UNION ALL
SELECT '', '患者疾病记录', COUNT(*) FROM patient_diseases
UNION ALL
SELECT '', '健康记录', COUNT(*) FROM health_records
UNION ALL
SELECT '', '门诊就诊记录', COUNT(*) FROM outpatient_visits
UNION ALL
SELECT '', '住院记录', COUNT(*) FROM inpatient_admission
UNION ALL
SELECT 'CDR数据', '', ''
UNION ALL
SELECT '', 'CDR患者主索引', COUNT(*) FROM cdr_patient_master
UNION ALL
SELECT '', 'CDR诊断记录', COUNT(*) FROM cdr_diagnosis
UNION ALL
SELECT '', 'CDR检验申请', COUNT(*) FROM cdr_lab_order
UNION ALL
SELECT '', 'CDR检验报告', COUNT(*) FROM cdr_lab_report
UNION ALL
SELECT '', 'CDR检验结果', COUNT(*) FROM cdr_lab_result
UNION ALL
SELECT '', 'CDR处方', COUNT(*) FROM cdr_prescription
UNION ALL
SELECT '', 'CDR处方明细', COUNT(*) FROM cdr_prescription_item
UNION ALL
SELECT '', 'CDR检查申请', COUNT(*) FROM cdr_exam_order
UNION ALL
SELECT '', 'CDR检查报告', COUNT(*) FROM cdr_exam_report
UNION ALL
SELECT '', 'CDR住院记录', COUNT(*) FROM cdr_inpatient_visit
UNION ALL
SELECT '', 'CDR门诊记录', COUNT(*) FROM cdr_outpatient_visit
UNION ALL
SELECT '', 'CDR档案关联', COUNT(*) FROM cdr_health_profile_link;
