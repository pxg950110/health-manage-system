# 健康管理系统 - 测试数据关系与依赖

> **文档版本**: 1.0.0
> **创建日期**: 2026-03-04
> **任务编号**: TEST-DATA-001-01-03

## 1. 概述

本文档详细说明测试数据之间的关系和依赖，确保数据加载的正确顺序和完整性。

## 2. 实体关系图 (ERD)

```
┌─────────────────┐       ┌─────────────────┐       ┌─────────────────┐
│   Department    │───────│      Staff      │───────│      User       │
│   (科室)         │ 1    N │   (员工)         │ 1    N │    (用户)       │
└─────────────────┘       └─────────────────┘       └────────┬────────┘
                                                              │ 1
                                                              │
                                                              │ 1
                                                       ┌──────┴────────┐
                                                       │PatientProfile │
                                                       │  (患者档案)     │
                                                       └──────┬────────┘
                                                              │ 1
                                    ┌─────────────────────────┼─────────────────────────┐
                                    │ 1                       │ 1                       │ 1
                              ┌─────┴─────┐           ┌─────┴─────┐             ┌───────┴──────┐
                        │ChronicDiseaseRecord│  │  HealthRecord  │         │UserQuestionnaire│
                        │    (慢病记录)        │  │  (健康记录)     │         │   (问卷回答)    │
                        └─────┬─────┘           └─────┬─────┘             └────────────────┘
                              │ 1                       │
                              │                         │
                        │ 1 N│                       │ 1 N
                  ┌─────────┴──────────┐     ┌────────┴─────────┐
                  │  FollowUpRecord    │     │  AnomalyAlert    │
                  │    (随访记录)        │     │    (异常预警)     │
                  └────────────────────┘     └──────────────────┘
```

```
┌─────────────────┐       ┌─────────────────┐       ┌─────────────────┐
│ CdrPatientMaster│───────│CdrOutpatientVisit│───────│  CdrDiagnosis   │
│  (CDR患者主索引) │ 1    N │  (门诊就诊)       │ 1    N │   (诊断记录)     │
└─────────────────┘       └─────────┬───────┘       └─────────────────┘
                                     │ 1
                                     │
                                     │ 1 N
                           ┌─────────┴──────────┐
                           │ CdrPrescription    │
                           │   (处方记录)        │
                           └────────────────────┘
                           ┌─────────┬──────────┐
                           │         │          │
                           │ 1       │ 1        │ 1
                  ┌────────┴───┐ ┌──┴────────┐ ┌┴────────────┐
                  │CdrLabReport│ │CdrExamReport││CdrPrescriptionItem│
                  │ (检验报告)  │ │ (检查报告)  ││  (处方明细)  │
                  └────────────┘ └────────────┘└─────────────┘
```

## 3. 数据依赖矩阵

| 目标表 | 依赖表 | 依赖字段 | 加载顺序 |
|--------|--------|----------|----------|
| sys_user | - | - | 1 |
| sys_role | - | - | 1 |
| sys_permission | - | - | 1 |
| sys_user_role | sys_user, sys_role | user_id, role_id | 2 |
| sys_role_permission | sys_role, sys_permission | role_id, permission_id | 2 |
| sys_staff | sys_department | department_id | 2 |
| patient_profiles | sys_user | user_id | 3 |
| chronic_disease_records | patient_profiles | patient_id | 4 |
| follow_up_records | chronic_disease_records | chronic_record_id | 5 |
| health_records | sys_user | user_id | 3 |
| health_anomaly_alerts | health_records | health_record_id | 4 |
| cdr_patient_master | patient_profiles | patient_id | 3 |
| cdr_outpatient_visit | cdr_patient_master | patient_id | 4 |
| cdr_inpatient_visit | cdr_patient_master | patient_id | 4 |
| cdr_diagnosis | cdr_outpatient_visit, cdr_inpatient_visit | visit_id | 5 |
| cdr_lab_report | cdr_outpatient_visit, cdr_inpatient_visit | order_id | 5 |
| cdr_exam_report | cdr_outpatient_visit, cdr_inpatient_visit | order_id | 5 |
| cdr_prescription | cdr_outpatient_visit | visit_id | 5 |
| cdr_prescription_item | cdr_prescription | prescription_id | 6 |
| user_points | patient_profiles | patient_id | 4 |
| points_records | user_points | patient_id | 5 |
| user_badges | user_points, badges | patient_id, badge_id | 5 |
| user_questionnaires | questionnaire_templates, patient_profiles | template_id, patient_id | 4 |
| questionnaire_responses | user_questionnaires | response_id | 5 |

## 4. 加载层级

### Level 0: 独立基础数据

```sql
-- 无依赖，可独立加载
INSERT INTO sys_department ...;
INSERT INTO sys_role ...;
INSERT INTO sys_permission ...;
INSERT INTO questionnaire_templates ...;
INSERT INTO badges ...;
```

### Level 1: 用户和员工

```sql
-- 依赖 Level 0
INSERT INTO sys_staff ...;          -- 依赖 department
INSERT INTO sys_user ...;           -- 无直接依赖
INSERT INTO sys_user_role ...;      -- 依赖 user, role
INSERT INTO sys_role_permission ...;-- 依赖 role, permission
```

### Level 2: 患者档案

```sql
-- 依赖 Level 1
INSERT INTO patient_profiles ...;   -- 依赖 user
```

### Level 3: 业务记录

```sql
-- 依赖 Level 2
INSERT INTO chronic_disease_records ...;  -- 依赖 patient
INSERT INTO health_records ...;           -- 依赖 user/patient
INSERT INTO cdr_patient_master ...;       -- 依赖 patient
INSERT INTO user_points ...;              -- 依赖 patient
INSERT INTO user_questionnaires ...;      -- 依赖 patient, template
```

### Level 4: 明细和关联

```sql
-- 依赖 Level 3
INSERT INTO follow_up_records ...;        -- 依赖 chronic_disease
INSERT INTO health_anomaly_alerts ...;    -- 依赖 health_records
INSERT INTO cdr_outpatient_visit ...;     -- 依赖 cdr_patient
INSERT INTO cdr_inpatient_visit ...;      -- 依赖 cdr_patient
```

### Level 5: CDR详细记录

```sql
-- 依赖 Level 4
INSERT INTO cdr_diagnosis ...;            -- 依赖 visit
INSERT INTO cdr_lab_report ...;           -- 依赖 visit
INSERT INTO cdr_exam_report ...;          -- 依赖 visit
INSERT INTO cdr_prescription ...;         -- 依赖 visit
INSERT INTO points_records ...;           -- 依赖 user_points
INSERT INTO user_badges ...;              -- 依赖 badges, user_points
```

### Level 6: CDR明细项

```sql
-- 依赖 Level 5
INSERT INTO cdr_lab_result ...;           -- 依赖 lab_report
INSERT INTO cdr_prescription_item ...;    -- 依赖 prescription
```

## 5. 关键业务规则

### 5.1 时间约束

```sql
-- 随访日期 >= 诊断日期
UPDATE follow_up_records f
SET status = 'INVALID'
WHERE follow_up_date < (
    SELECT diagnosis_date
    FROM chronic_disease_records c
    WHERE c.id = f.chronic_record_id
);

-- 预警解决时间 >= 创建时间
UPDATE health_anomaly_alerts
SET resolved_at = created_at
WHERE resolved_at < created_at;
```

### 5.2 数据完整性

```sql
-- 患者必须有档案
DELETE FROM chronic_disease_records
WHERE patient_id NOT IN (SELECT id FROM patient_profiles);

-- 处方必须有就诊记录
DELETE FROM cdr_prescription
WHERE visit_id NOT IN (
    SELECT visit_id FROM cdr_outpatient_visit
    UNION
    SELECT admission_id FROM cdr_inpatient_visit
);
```

### 5.3 状态一致性

```sql
-- 慢病记录状态与随访状态
UPDATE chronic_disease_records c
SET status = 'closed'
WHERE status = 'active'
AND NOT EXISTS (
    SELECT 1 FROM follow_up_records f
    WHERE f.chronic_record_id = c.id
    AND f.status = 'pending'
);
```

### 5.4 数值范围

```sql
-- 血压合理范围
UPDATE health_records
SET data = JSON_SET(data, '$.systolic', 120)
WHERE JSON_EXTRACT(data, '$.systolic') > 300 OR JSON_EXTRACT(data, '$.systolic') < 50;

-- 血糖合理范围 (mmol/L)
UPDATE health_records
SET data = JSON_SET(data, '$.glucose', 5.5)
WHERE JSON_EXTRACT(data, '$.glucose') > 30 OR JSON_EXTRACT(data, '$.glucose') < 1;
```

## 6. 级联删除规则

```sql
-- 用户删除时级联处理
-- 1. 删除用户角色关联
DELETE FROM sys_user_role WHERE user_id = ?;

-- 2. 删除患者档案
DELETE FROM patient_profiles WHERE user_id = ?;

-- 3. 删除健康记录
DELETE FROM health_records WHERE user_id = ?;

-- 4. 删除预警
DELETE FROM health_anomaly_alerts WHERE user_id = ?;

-- 最后删除用户
DELETE FROM sys_user WHERE id = ?;
```

## 7. 数据验证检查

### 7.1 引用完整性检查

```sql
-- 检查孤立记录
SELECT 'orphaned_users' AS check_type, COUNT(*)
FROM sys_user u
LEFT JOIN sys_user_role ur ON u.id = ur.user_id
WHERE ur.user_id IS NULL
AND u.id NOT IN (SELECT id FROM patient_profiles WHERE user_id = u.id);

SELECT 'orphaned_patients' AS check_type, COUNT(*)
FROM patient_profiles p
LEFT JOIN chronic_disease_records c ON p.id = c.patient_id
LEFT JOIN health_records h ON p.user_id = h.user_id
WHERE c.patient_id IS NULL AND h.user_id IS NULL;
```

### 7.2 业务规则验证

```sql
-- 检查无效的随访日期
SELECT 'invalid_followup_dates' AS check_type, COUNT(*)
FROM follow_up_records f
JOIN chronic_disease_records c ON f.chronic_record_id = c.id
WHERE f.follow_up_date < c.diagnosis_date;

-- 检查异常的数值
SELECT 'abnormal_blood_pressure' AS check_type, COUNT(*)
FROM health_records
WHERE JSON_EXTRACT(data, '$.systolic') > 250
OR JSON_EXTRACT(data, '$.diastolic') > 150;
```

## 8. 加载脚本模板

```bash
#!/bin/bash
# load-test-data.sh

set -e

DB_HOST=${DB_HOST:-localhost}
DB_PORT=${DB_PORT:-3306}
DB_NAME=${DB_NAME:-health_test}
DB_USER=${DB_USER:-root}
DB_PASS=${DB_PASS:-}

echo "开始加载测试数据..."

# 按层级加载数据
for level in 00 01 02 03 04 05 06; do
    echo "加载 Level $level 数据..."
    for file in tests/test-data/${level}-*/*.sql; do
        if [ -f "$file" ]; then
            echo "  - $(basename $file)"
            mysql -h$DB_HOST -P$DB_PORT -u$DB_USER -p$DB_PASS $DB_NAME < $file
        fi
    done
done

echo "数据加载完成!"

# 运行验证脚本
echo "验证数据完整性..."
mysql -h$DB_HOST -P$DB_PORT -u$DB_USER -p$DB_PASS $DB_NAME < tests/test-data/99-cleanup/validate.sql
```
