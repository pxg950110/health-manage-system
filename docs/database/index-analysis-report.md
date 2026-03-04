# 健康管理系统 - 数据库索引分析报告

**报告日期**: 2026-03-04
**数据库**: PostgreSQL 16
**版本**: v2.4.0

---

## 1. 概述

本报告详细分析健康管理系统的数据库索引配置，包括现有索引、索引使用情况、缺失索引建议和冗余索引分析。

---

## 2. 现有索引清单

### 2.1 用户相关索引

| 索引名称 | 表名 | 索引字段 | 索引类型 | 说明 |
|----------|------|----------|----------|------|
| idx_users_username | users | username | B-tree | 用户名唯一索引 |
| idx_users_email | users | email | B-tree | 邮箱唯一索引 |
| idx_refresh_tokens_user | refresh_tokens | user_id | B-tree | 用户ID索引 |

**检查结果**:
- [x] 用户名和邮箱有唯一索引
- [x] 刷新令牌表有用户ID索引
- [x] 索引命名规范统一

---

### 2.2 患者相关索引

| 索引名称 | 表名 | 索引字段 | 索引类型 | 说明 |
|----------|------|----------|----------|------|
| idx_patients_patient_no | patients | patient_no | B-tree | 患者编号唯一索引 |
| idx_patients_name | patients | name | B-tree | 姓名索引 |
| idx_patients_id_card | patients | id_card | B-tree | 身份证索引 |
| idx_patients_empi_id | patients | empi_id | B-tree | EMPI ID索引 |
| idx_patients_phone | patients | phone | B-tree | 手机号索引 |
| idx_empi_master_empi_id | empi_master | empi_id | B-tree | EMPI ID唯一索引 |
| idx_empi_master_id_card_hash | empi_master | id_card_hash | B-tree | 身份证哈希索引 |
| idx_empi_master_phone_hash | empi_master | phone_hash | B-tree | 手机号哈希索引 |
| idx_empi_master_name | empi_master | name | B-tree | 姓名索引 |
| idx_empi_cross_ref_empi_id | empi_cross_reference | empi_id | B-tree | EMPI ID索引 |
| idx_empi_cross_ref_source | empi_cross_reference | source_system, source_patient_id | B-tree | 来源系统联合索引 |

**检查结果**:
- [x] 患者编号、EMPI ID有唯一索引
- [x] 姓名、身份证、手机号有索引
- [x] EMPI交叉引用表有复合索引
- [x] 索引覆盖主要查询场景

---

### 2.3 慢病管理索引

| 索引名称 | 表名 | 索引字段 | 索引类型 | 说明 |
|----------|------|----------|----------|------|
| idx_chronic_disease_patient | chronic_disease_records | patient_id | B-tree | 患者ID索引 |
| idx_chronic_disease_name | chronic_disease_records | disease_name | B-tree | 疾病名称索引 |
| idx_chronic_status | chronic_disease_records | status | B-tree | 状态索引 |
| idx_follow_up_patient | follow_up_records | patient_id | B-tree | 患者ID索引 |
| idx_follow_up_date | follow_up_records | follow_up_date | B-tree | 随访日期索引 |
| idx_follow_up_records_patient_id | follow_up_records | patient_id | B-tree | 患者ID索引 |

**检查结果**:
- [x] 患者ID有索引
- [x] 状态字段有索引
- [x] 随访日期有索引
- [!] 存在重复索引: idx_follow_up_patient 和 idx_follow_up_records_patient_id

**问题**: follow_up_records表有两个患者ID索引，存在冗余。

---

### 2.4 健康记录索引

| 索引名称 | 表名 | 索引字段 | 索引类型 | 说明 |
|----------|------|----------|----------|------|
| idx_health_exam_empi | health_exam | empi_id | B-tree | EMPI ID索引 |
| idx_health_exam_date | health_exam | exam_date | B-tree | 体检日期索引 |
| idx_cdr_diagnosis_empi | cdr_diagnosis | empi | B-tree | EMPI索引 |
| idx_cdr_diagnosis_date | cdr_diagnosis | diagnosis_date | B-tree | 诊断日期索引 |
| idx_cdr_lab_report_empi | cdr_lab_report | empi | B-tree | EMPI索引 |
| idx_cdr_lab_result_report | cdr_lab_result | report_id | B-tree | 报告ID索引 |

**检查结果**:
- [x] EMPI字段有索引
- [x] 日期字段有索引
- [x] 外键关系有索引

**建议**: 考虑添加复合索引 (empi, date) 优化时间范围查询。

---

### 2.5 预警相关索引

| 索引名称 | 表名 | 索引字段 | 索引类型 | 说明 |
|----------|------|----------|----------|------|
| idx_alerts_patient_id | alerts | patient_id | B-tree | 患者ID索引 |
| idx_alerts_alert_type | alerts | alert_type | B-tree | 预警类型索引 |
| idx_alerts_severity | alerts | severity | B-tree | 严重程度索引 |
| idx_alerts_status | alerts | status | B-tree | 状态索引 |
| idx_alerts_created_at | alerts | created_at | B-tree | 创建时间索引 |
| idx_alerts_rule_id | alerts | rule_id | B-tree | 规则ID索引 |
| idx_rules_rule_type | alert_rules | rule_type | B-tree | 规则类型索引 |
| idx_rules_is_active | alert_rules | is_active | B-tree | 激活状态索引 |
| idx_handlings_alert_id | alert_handlings | alert_id | B-tree | 预警ID索引 |
| idx_handlings_handled_by | alert_handlings | handled_by | B-tree | 处理人索引 |
| idx_handlings_handling_time | alert_handlings | handling_time | B-tree | 处理时间索引 |

**检查结果**:
- [x] 患者ID有索引
- [x] 状态、严重程度有索引
- [x] 创建时间有索引
- [x] 外键关系有索引
- [x] 索引配置完善

**建议**: 考虑添加复合索引 (patient_id, status, created_at) 优化患者预警查询。

---

### 2.6 问卷相关索引

| 索引名称 | 表名 | 索引字段 | 索引类型 | 说明 |
|----------|------|----------|----------|------|
| idx_questionnaire_templates_name | questionnaire_templates | name | B-tree | 模板名称索引 |
| idx_user_questionnaires_patient | user_questionnaires | patient_id | B-tree | 患者ID索引 |
| idx_ai_analyses_patient | ai_analyses | patient_id | B-tree | 患者ID索引 |
| idx_health_records_patient | health_records | patient_id | B-tree | 患者ID索引 |

**检查结果**:
- [x] 患者ID有索引
- [x] 模板名称有索引

---

### 2.7 数据字典索引

| 索引名称 | 表名 | 索引字段 | 索引类型 | 说明 |
|----------|------|----------|----------|------|
| idx_dict_dept_parent | dict_department | parent_id | B-tree | 父科室索引 |
| idx_dict_dept_type | dict_department | dept_type | B-tree | 科室类型索引 |
| idx_dict_staff_dept | dict_staff | department_id | B-tree | 部门ID索引 |
| idx_dict_staff_type | dict_staff | staff_type | B-tree | 员工类型索引 |
| idx_dict_staff_name | dict_staff | name | B-tree | 姓名索引 |
| idx_dict_diagnosis_code | dict_diagnosis_icd10 | icd_code | B-tree | ICD编码索引 |
| idx_dict_diagnosis_chapter | dict_diagnosis_icd10 | chapter | B-tree | 章节索引 |
| idx_dict_diagnosis_chronic | dict_diagnosis_icd10 | is_chronic | B-tree | 慢病标识索引 |
| idx_dict_op_code | dict_operation_icd9 | op_code | B-tree | 手术编码索引 |
| idx_dict_op_level | dict_operation_icd9 | op_level | B-tree | 手术等级索引 |
| idx_dict_exam_category | dict_exam_item | exam_category | B-tree | 检查分类索引 |
| idx_dict_exam_code | dict_exam_item | exam_code | B-tree | 检查编码索引 |
| idx_dict_lab_category | dict_lab_item | lab_category | B-tree | 检验分类索引 |
| idx_dict_lab_code | dict_lab_item | lab_code | B-tree | 检验编码索引 |
| idx_dict_lab_loinc | dict_lab_item | loinc_code | B-tree | LOINC编码索引 |
| idx_dict_drug_category | dict_drug | drug_category | B-tree | 药品分类索引 |
| idx_dict_drug_code | dict_drug | drug_code | B-tree | 药品编码索引 |
| idx_dict_drug_name | dict_drug | drug_name | B-tree | 药品名称索引 |

**检查结果**:
- [x] 所有字典表编码字段有索引
- [x] 分类字段有索引
- [x] 外键关系有索引
- [x] 索引配置完善

---

### 2.8 标签管理索引

| 索引名称 | 表名 | 索引字段 | 索引类型 | 说明 |
|----------|------|----------|----------|------|
| idx_dict_tag_category | dict_tag | category_id | B-tree | 分类ID索引 |
| idx_dict_tag_code | dict_tag | tag_code | B-tree | 标签编码索引 |
| idx_dict_tag_value_tag | dict_tag_value | tag_id | B-tree | 标签ID索引 |
| idx_tag_rule_tag | tag_rule | tag_id | B-tree | 标签ID索引 |
| idx_tag_rule_auto | tag_rule | is_auto_execute | B-tree | 自动执行索引 |
| idx_tag_rule_cond_rule | tag_rule_condition | rule_id | B-tree | 规则ID索引 |
| idx_tag_rule_action_rule | tag_rule_action | rule_id | B-tree | 规则ID索引 |
| idx_patient_tag_empi | patient_tag | empi_id | B-tree | EMPI ID索引 |
| idx_patient_tag_tag | patient_tag | tag_id | B-tree | 标签ID索引 |
| idx_patient_tag_current | patient_tag | empi_id, is_current | B-tree | 当前标签复合索引 |
| idx_tag_history_empi | tag_history | empi_id | B-tree | EMPI ID索引 |
| idx_empi_merge_log_master | empi_merge_log | master_empi_id | B-tree | 主EMPI索引 |
| idx_empi_merge_log_merged | empi_merge_log | merged_empi_id | B-tree | 被合并EMPI索引 |

**检查结果**:
- [x] EMPI ID有索引
- [x] 标签ID有索引
- [x] 复合索引配置合理
- [x] 外键关系有索引

---

### 2.9 门诊住院索引

| 索引名称 | 表名 | 索引字段 | 索引类型 | 说明 |
|----------|------|----------|----------|------|
| idx_outpatient_visit_empi | outpatient_visit | empi_id | B-tree | EMPI ID索引 |
| idx_outpatient_visit_date | outpatient_visit | visit_date | B-tree | 就诊日期索引 |
| idx_inpatient_admission_empi | inpatient_admission | empi_id | B-tree | EMPI ID索引 |
| idx_inpatient_admission_date | inpatient_admission | admission_date | B-tree | 入院日期索引 |

**检查结果**:
- [x] EMPI ID有索引
- [x] 日期字段有索引

**建议**: 考虑添加复合索引 (empi_id, date) 优化患者就诊历史查询。

---

### 2.10 AI标签模型索引

| 索引名称 | 表名 | 索引字段 | 索引类型 | 说明 |
|----------|------|----------|----------|------|
| idx_ai_tag_model_code | ai_tag_model | model_code | B-tree | 模型编码索引 |
| idx_ai_tag_model_type | ai_tag_model | model_type | B-tree | 模型类型索引 |
| idx_ai_tag_task_model | ai_tag_task | model_id | B-tree | 模型ID索引 |
| idx_ai_tag_task_status | ai_tag_task | status | B-tree | 状态索引 |

**检查结果**:
- [x] 模型编码有索引
- [x] 状态字段有索引
- [x] 外键关系有索引

---

## 3. JSONB字段索引建议

### 3.1 需要添加GIN索引的JSONB字段

| 表名 | 字段名 | 建议索引类型 | 原因 |
|------|--------|--------------|------|
| patients | allergies | GIN | 需要查询过敏史 |
| patients | medical_history | GIN | 需要查询既往病史 |
| patients | family_history | GIN | 需要查询家族病史 |
| patients | tags | GIN | 需要查询患者标签 |
| alerts | health_data | GIN | 需要查询健康数据 |
| alert_rules | conditions | GIN | 需要查询规则条件 |
| alert_rules | notification_channels | GIN | 需要查询通知渠道 |
| ai_analyses | input_data | GIN | 需要查询输入数据 |
| ai_analyses | result | GIN | 需要查询分析结果 |
| patient_tag | evidence | GIN | 需要查询标签证据 |

### 3.2 GIN索引创建SQL

```sql
-- 患者表JSONB索引
CREATE INDEX IF NOT EXISTS idx_patients_allergies_gin ON patients USING GIN (allergies);
CREATE INDEX IF NOT EXISTS idx_patients_medical_history_gin ON patients USING GIN (medical_history);
CREATE INDEX IF NOT EXISTS idx_patients_family_history_gin ON patients USING GIN (family_history);
CREATE INDEX IF NOT EXISTS idx_patients_tags_gin ON patients USING GIN (tags);

-- 预警表JSONB索引
CREATE INDEX IF NOT EXISTS idx_alerts_health_data_gin ON alerts USING GIN (health_data);

-- 预警规则表JSONB索引
CREATE INDEX IF NOT EXISTS idx_alert_rules_conditions_gin ON alert_rules USING GIN (conditions);
CREATE INDEX IF NOT EXISTS idx_alert_rules_notification_channels_gin ON alert_rules USING GIN (notification_channels);

-- AI分析表JSONB索引
CREATE INDEX IF NOT EXISTS idx_ai_analyses_input_data_gin ON ai_analyses USING GIN (input_data);
CREATE INDEX IF NOT EXISTS idx_ai_analyses_result_gin ON ai_analyses USING GIN (result);

-- 患者标签表JSONB索引
CREATE INDEX IF NOT EXISTS idx_patient_tag_evidence_gin ON patient_tag USING GIN (evidence);
```

---

## 4. 缺失索引建议

### 4.1 患者查询场景

| 查询场景 | 建议索引 | SQL |
|----------|----------|-----|
| 按状态和风险等级查询患者 | (status, risk_level) | CREATE INDEX idx_patients_status_risk ON patients(status, risk_level); |
| 按科室查询患者 | (department_id) | CREATE INDEX idx_patients_department ON patients(department_id); |
| 按创建时间范围查询患者 | (created_at) | CREATE INDEX idx_patients_created_at ON patients(created_at); |

### 4.2 随访查询场景

| 查询场景 | 建议索引 | SQL |
|----------|----------|-----|
| 按患者和日期查询随访 | (patient_id, follow_up_date DESC) | CREATE INDEX idx_followup_patient_date ON follow_up_records(patient_id, follow_up_date DESC); |
| 按状态查询待随访 | (status, follow_up_date) | CREATE INDEX idx_followup_status_date ON follow_up_records(status, follow_up_date); |

### 4.3 预警查询场景

| 查询场景 | 建议索引 | SQL |
|----------|----------|-----|
| 按患者和状态查询预警 | (patient_id, status, created_at DESC) | CREATE INDEX idx_alerts_patient_status_time ON alerts(patient_id, status, created_at DESC); |
| 按类型和状态查询预警 | (alert_type, status) | CREATE INDEX idx_alerts_type_status ON alerts(alert_type, status); |
| 按严重程度查询预警 | (severity, status) | CREATE INDEX idx_alerts_severity_status ON alerts(severity, status); |

### 4.4 健康记录查询场景

| 查询场景 | 建议索引 | SQL |
|----------|----------|-----|
| 按EMPI和日期查询体检 | (empi_id, exam_date DESC) | CREATE INDEX idx_health_exam_empi_date ON health_exam(empi_id, exam_date DESC); |
| 按EMPI和日期查询诊断 | (empi, diagnosis_date DESC) | CREATE INDEX idx_cdr_diagnosis_empi_date ON cdr_diagnosis(empi, diagnosis_date DESC); |

### 4.5 门诊住院查询场景

| 查询场景 | 建议索引 | SQL |
|----------|----------|-----|
| 按EMPI和日期查询门诊 | (empi_id, visit_date DESC) | CREATE INDEX idx_outpatient_empi_date ON outpatient_visit(empi_id, visit_date DESC); |
| 按EMPI和日期查询住院 | (empi_id, admission_date DESC) | CREATE INDEX idx_inpatient_empi_date ON inpatient_admission(empi_id, admission_date DESC); |

---

## 5. 冗余索引分析

### 5.1 重复索引

| 索引1 | 索引2 | 说明 | 建议 |
|-------|-------|------|------|
| idx_follow_up_patient | idx_follow_up_records_patient_id | 同一表的两个患者ID索引 | 删除其中一个 |

### 5.2 可合并索引

| 现有索引 | 建议合并为 | 说明 |
|----------|------------|------|
| idx_alerts_status, idx_alerts_severity | idx_alerts_status_severity(status, severity) | 经常按状态和严重程度同时查询 |
| idx_alerts_patient_id, idx_alerts_status | idx_alerts_patient_status(patient_id, status) | 经常查询患者的特定状态预警 |
| idx_patients_status, idx_patients_risk_level | idx_patients_status_risk(status, risk_level) | 经常按状态和风险等级同时查询 |

---

## 6. 索引优化SQL脚本

```sql
-- ============================================================================
-- 索引优化脚本
-- ============================================================================

-- 1. 删除冗余索引
DROP INDEX IF EXISTS idx_follow_up_records_patient_id;

-- 2. 创建复合索引
-- 患者查询优化
CREATE INDEX IF NOT EXISTS idx_patients_status_risk ON patients(status, risk_level);
CREATE INDEX IF NOT EXISTS idx_patients_department ON patients(department_id);
CREATE INDEX IF NOT EXISTS idx_patients_created_at ON patients(created_at);

-- 随访查询优化
CREATE INDEX IF NOT EXISTS idx_followup_patient_date ON follow_up_records(patient_id, follow_up_date DESC);
CREATE INDEX IF NOT EXISTS idx_followup_status_date ON follow_up_records(status, follow_up_date);

-- 预警查询优化
CREATE INDEX IF NOT EXISTS idx_alerts_patient_status_time ON alerts(patient_id, status, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_alerts_type_status ON alerts(alert_type, status);
CREATE INDEX IF NOT EXISTS idx_alerts_severity_status ON alerts(severity, status);

-- 健康记录查询优化
CREATE INDEX IF NOT EXISTS idx_health_exam_empi_date ON health_exam(empi_id, exam_date DESC);
CREATE INDEX IF NOT EXISTS idx_cdr_diagnosis_empi_date ON cdr_diagnosis(empi, diagnosis_date DESC);

-- 门诊住院查询优化
CREATE INDEX IF NOT EXISTS idx_outpatient_empi_date ON outpatient_visit(empi_id, visit_date DESC);
CREATE INDEX IF NOT EXISTS idx_inpatient_empi_date ON inpatient_admission(empi_id, admission_date DESC);

-- 3. 创建JSONB字段GIN索引
-- 患者表JSONB索引
CREATE INDEX IF NOT EXISTS idx_patients_allergies_gin ON patients USING GIN (allergies);
CREATE INDEX IF NOT EXISTS idx_patients_medical_history_gin ON patients USING GIN (medical_history);
CREATE INDEX IF NOT EXISTS idx_patients_family_history_gin ON patients USING GIN (family_history);
CREATE INDEX IF NOT EXISTS idx_patients_tags_gin ON patients USING GIN (tags);

-- 预警表JSONB索引
CREATE INDEX IF NOT EXISTS idx_alerts_health_data_gin ON alerts USING GIN (health_data);

-- 预警规则表JSONB索引
CREATE INDEX IF NOT EXISTS idx_alert_rules_conditions_gin ON alert_rules USING GIN (conditions);
CREATE INDEX IF NOT EXISTS idx_alert_rules_notification_channels_gin ON alert_rules USING GIN (notification_channels);

-- AI分析表JSONB索引
CREATE INDEX IF NOT EXISTS idx_ai_analyses_input_data_gin ON ai_analyses USING GIN (input_data);
CREATE INDEX IF NOT EXISTS idx_ai_analyses_result_gin ON ai_analyses USING GIN (result);

-- 患者标签表JSONB索引
CREATE INDEX IF NOT EXISTS idx_patient_tag_evidence_gin ON patient_tag USING GIN (evidence);
```

---

## 7. 索引监控建议

### 7.1 索引使用情况监控

```sql
-- 查询未使用的索引
SELECT
    schemaname,
    tablename,
    indexname,
    idx_scan as index_scans,
    idx_tup_read as tuples_read,
    idx_tup_fetch as tuples_fetched
FROM pg_stat_user_indexes
WHERE idx_scan = 0
    AND indexname NOT LIKE '%_pkey'
ORDER BY schemaname, tablename, indexname;

-- 查询索引大小
SELECT
    schemaname,
    tablename,
    indexname,
    pg_size_pretty(pg_relation_size(indexrelid)) as index_size
FROM pg_stat_user_indexes
ORDER BY pg_relation_size(indexrelid) DESC;

-- 查询索引效率
SELECT
    schemaname,
    tablename,
    indexname,
    idx_scan,
    idx_tup_read,
    idx_tup_fetch,
    CASE WHEN idx_scan > 0 THEN idx_tup_read::float / idx_scan ELSE 0 END as tuples_per_scan
FROM pg_stat_user_indexes
WHERE idx_scan > 0
ORDER BY tuples_per_scan DESC;
```

### 7.2 索引维护建议

1. **定期重建索引**: 对于频繁更新的表，定期执行REINDEX
2. **并发索引创建**: 使用CREATE INDEX CONCURRENTLY避免锁表
3. **部分索引**: 对于数据量大但查询条件固定的场景，考虑使用WHERE子句创建部分索引

---

## 8. 结论

健康管理系统数据库索引配置总体合理，主要优点包括：

1. 所有主键和唯一约束都有对应索引
2. 外键关系都有索引支持
3. 常用查询字段有索引覆盖

主要改进建议：

1. 添加JSONB字段的GIN索引
2. 创建复合索引优化多条件查询
3. 删除冗余索引
4. 添加时间范围查询的复合索引

---

**报告生成日期**: 2026-03-04
**报告版本**: 1.0
