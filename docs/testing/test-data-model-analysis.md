# 健康管理系统 - 测试数据模型分析

> **文档版本**: 1.0.0
> **创建日期**: 2026-03-04
> **任务编号**: TEST-DATA-001-01-01

## 1. 概述

本文档分析健康管理系统的业务数据模型，为测试数据构建提供基础。

## 2. 核心数据模型

### 2.1 用户权限模块 (User & Auth)

| 实体 | 表名 | 主键 | 关键字段 |
|------|------|------|----------|
| User | sys_user | id | username, email, hashed_password, is_active |
| Role | sys_role | id | name, code, description, is_enabled |
| Permission | sys_permission | id | name, code, resource, action |
| UserRole | sys_user_role | (user_id, role_id) | user_id, role_id |
| RolePermission | sys_role_permission | (role_id, permission_id) | role_id, permission_id |
| Staff | sys_staff | id | employee_no, name, department_id, position, title |
| Department | sys_department | id | name, code, parent_id, type |

**数据关系**:
```
User (1) ←→ (N) UserRole ←→ (1) Role
Role (1) ←→ (N) RolePermission ←→ (1) Permission
Staff (N) ←→ (1) Department
```

### 2.2 患者档案模块 (Patient)

| 实体 | 表名 | 主键 | 关键字段 |
|------|------|------|----------|
| PatientProfile | patient_profiles | id | user_id, blood_type, allergies, chronic_diseases |
| ChronicDiseaseRecord | chronic_disease_records | id | patient_id, disease_name, disease_category, severity, stage, status |
| FollowUpRecord | follow_up_records | id | chronic_record_id, patient_id, follow_up_type, status |

**数据关系**:
```
User (1) ←→ (1) PatientProfile
PatientProfile (1) ←→ (N) ChronicDiseaseRecord
ChronicDiseaseRecord (1) ←→ (N) FollowUpRecord
```

### 2.3 健康数据模块 (Health)

| 实体 | 表名 | 主键 | 关键字段 |
|------|------|------|----------|
| HealthRecord | health_records | id | user_id, data_type, data, source, ai_analyzed |
| Medication | medications | id | name, generic_name, category, dosage_form, strength |
| LabTest | lab_tests | id | name, category, specimen_type, reference_range |
| Symptom | symptoms | id | name, category, severity_level |
| HealthExam | health_exams | id | patient_id, exam_date, exam_type |

### 2.4 CDR数据模块 (Clinical Data Repository)

| 实体 | 表名 | 主键 | 关键字段 |
|------|------|------|----------|
| CdrPatientMaster | cdr_patient_master | id | patient_id, name, birth_date, gender |
| CdrOutpatientVisit | cdr_outpatient_visit | id | visit_id, patient_id, visit_date, dept_code |
| CdrInpatientVisit | cdr_inpatient_visit | id | admission_id, patient_id, admission_date, discharge_date |
| CdrDiagnosis | cdr_diagnosis | id | diagnosis_id, patient_id, visit_id, diagnosis_code, diagnosis_type |
| CdrLabReport | cdr_lab_report | id | report_id, patient_id, order_id, report_date, exam_type |
| CdrLabResult | cdr_lab_result | id | report_id, item_code, result_value, unit |
| CdrExamReport | cdr_exam_report | id | report_id, patient_id, order_id, exam_date, modality |
| CdrPrescription | cdr_prescription | id | prescription_id, patient_id, visit_id, prescription_date |
| CdrPrescriptionItem | cdr_prescription_item | id | prescription_id, drug_code, dosage, quantity |

### 2.5 预警模块 (Alert)

| 实体 | 表名 | 主键 | 关键字段 |
|------|------|------|----------|
| AnomalyAlert | health_anomaly_alerts | id | user_id, data_type, metric_name, alert_type, severity, is_resolved |
| AlertRule | alert_rules | id | name, rule_type, condition_config, severity, is_enabled |
| AlertPreference | alert_preferences | id | user_id, alert_types, notification_methods |

### 2.6 激励系统模块 (Gamification)

| 实体 | 表名 | 主键 | 关键字段 |
|------|------|------|----------|
| UserPoints | user_points | id | patient_id, total_points, available_points, current_level |
| PointsRecord | points_records | id | patient_id, points, source, type |
| Badge | badges | id | name, description, category, icon_url |
| UserBadge | user_badges | id | patient_id, badge_id, earned_at |
| Task | gamification_tasks | id | name, type, points, category |
| TaskCompletion | task_completions | id | patient_id, task_id, completed_at |

### 2.7 问卷模块 (Questionnaire)

| 实体 | 表名 | 主键 | 关键字段 |
|------|------|------|----------|
| QuestionnaireTemplate | questionnaire_templates | id | title, description, category, status |
| QuestionnaireQuestion | questionnaire_questions | id | template_id, question_text, question_type, options |
| UserQuestionnaire | user_questionnaires | id | template_id, patient_id, status, submitted_at |

### 2.8 知识图谱模块 (Knowledge)

| 实体 | 表名 | 主键 | 关键字段 |
|------|------|------|----------|
| DiseaseNode | disease_nodes | id | name, icd_code, category, description |
| SymptomNode | symptom_nodes | id | name, category, description |
| MedicationNode | medication_nodes | id | name, generic_name, category |
| ExaminationNode | examination_nodes | id | name, type, description |
| PatientNode | patient_nodes | id | patient_id, node_type, properties |

## 3. 数据量估算

| 模块 | 表数量 | 核心表 | 建议测试数据量 |
|------|--------|--------|----------------|
| 用户权限 | 6 | sys_user, sys_role, sys_staff | 100-500用户 |
| 患者档案 | 3 | patient_profiles, chronic_disease_records | 200-500患者 |
| 健康数据 | 5 | health_records, medications | 10,000+条记录 |
| CDR | 9 | cdr_diagnosis, cdr_lab_report | 3,000+条记录 |
| 预警 | 3 | health_anomaly_alerts | 1,000+条记录 |
| 激励 | 6 | user_points, points_records | 2,000+条记录 |
| 问卷 | 3 | questionnaire_templates | 10-50模板 |
| 知识图谱 | 5 | disease_nodes, symptom_nodes | 500+节点 |

## 4. 数据类型分布

### 4.1 基础数据类型

| 类型 | 说明 | 示例值 |
|------|------|--------|
| 字符串 | 名称、编码、描述 | "高血压", "I10" |
| 整数 | 数量、状态、级别 | 1, 100, 0 |
| 小数 | 金额、数值指标 | 120.5, 98.6 |
| 日期 | 出生日期、诊断日期 | 1990-01-01 |
| 日期时间 | 创建时间、更新时间 | 2026-03-04 10:00:00 |
| 布尔 | 是否启用、是否解决 | true, false |
| JSONB | 复杂结构数据 | {"key": "value"} |
| TEXT | 长文本 | 备注、说明 |

### 4.2 枚举值类型

| 枚举 | 可选值 |
|------|--------|
| gender | M, F |
| is_active / is_enabled | 0, 1 |
| user_type | admin, doctor, nurse, patient |
| department_type | clinical, medical_tech, administrative, support |
| disease_category | hypertension, diabetes, coronary_disease, stroke, copd |
| severity | mild, moderate, severe, critical |
| follow_up_type | phone, outpatient, home_visit, online |
| alert_severity | low, medium, high, critical |
| alert_status | pending, resolved, ignored |
| prescription_type | western, chinese_patent, chinese_herbal |

## 5. 数据依赖关系

```
Department (科室)
    ↓
Staff (员工) → Role (角色) → Permission (权限)
    ↓
User (用户) → PatientProfile (患者档案)
    ↓                      ↓
ChronicDiseaseRecord ←─────┘
    ↓
FollowUpRecord (随访记录)

HealthRecord (健康记录)
    ↓
AnomalyAlert (预警)

CdrPatientMaster (CDR患者主索引)
    ↓
CdrOutpatientVisit / CdrInpatientVisit
    ↓                              ↓
CdrDiagnosis               CdrLabReport / CdrExamReport
    ↓                              ↓
CdrPrescription ←─────────────────┘
```

## 6. 特殊数据要求

### 6.1 时间相关数据

- **跨度**: 测试数据应覆盖最近1-2年时间范围
- **频率**: 健康数据每日多次，随访数据每月/季度

### 6.2 医疗编码标准

- **ICD-10**: 疾病诊断编码
- **药品编码**: 标准药品目录编码
- **检验项目编码**: LOINC标准

### 6.3 数据质量要求

- 唯一性约束: username, email, employee_no
- 外键约束: department_id, user_id, patient_id
- 数据一致性: 诊断记录与慢病记录对应
- 业务规则: 随访日期必须晚于诊断日期
