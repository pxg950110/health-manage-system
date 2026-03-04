# 健康管理系统 - 测试数据架构设计

> **文档版本**: 1.0.0
> **创建日期**: 2026-03-04
> **任务编号**: TEST-DATA-001-01-02

## 1. 概述

本文档定义测试数据的分层结构和组织方式，确保测试数据的可维护性和可扩展性。

## 2. 数据分层架构

```
tests/test-data/
├── 00-foundational/          # 基础数据 (必须首先加载)
│   ├── 01_departments.sql
│   ├── 02_roles.sql
│   ├── 03_permissions.sql
│   ├── 04_role_permissions.sql
│   └── 05_dict_data.sql      # 字典数据
│
├── 01-users/                 # 用户和员工数据
│   ├── 01_staff.sql
│   ├── 02_users.sql
│   ├── 03_user_roles.sql
│   └── edge_users.sql        # 边界用户数据
│
├── 02-patients/              # 患者档案数据
│   ├── 01_patient_profiles.sql
│   ├── 02_chronic_diseases.sql
│   ├── 03_follow_ups.sql
│   └── edge_patients.sql     # 边界患者数据
│
├── 03-health-data/           # 健康监测数据
│   ├── 01_blood_pressure.sql
│   ├── 02_blood_glucose.sql
│   ├── 03_medications.sql
│   ├── 04_symptoms.sql
│   └── 05_health_exams.sql
│
├── 04-cdr/                   # CDR临床数据
│   ├── 01_patient_master.sql
│   ├── 02_outpatient_visits.sql
│   ├── 03_inpatient_visits.sql
│   ├── 04_diagnoses.sql
│   ├── 05_lab_reports.sql
│   ├── 06_lab_results.sql
│   ├── 07_exam_reports.sql
│   ├── 08_prescriptions.sql
│   └── 09_prescription_items.sql
│
├── 05-alerts/                # 预警数据
│   ├── 01_alert_rules.sql
│   ├── 02_alerts.sql
│   ├── 03_alert_handlings.sql
│   └── edge_alerts.sql
│
├── 06-gamification/          # 激励系统数据
│   ├── 01_points_records.sql
│   ├── 02_badges.sql
│   ├── 03_user_badges.sql
│   ├── 04_tasks.sql
│   └── 05_task_completions.sql
│
├── 07-questionnaire/         # 问卷数据
│   ├── 01_templates.sql
│   ├── 02_questions.sql
│   └── 03_responses.sql
│
├── 08-knowledge/             # 知识图谱数据
│   ├── 01_disease_nodes.sql
│   ├── 02_symptom_nodes.sql
│   ├── 03_medication_nodes.sql
│   ├── 04_examination_nodes.sql
│   └── 05_relationships.sql
│
└── 99-cleanup/               # 清理脚本
    ├── 00_cleanup_all.sql
    └── 00_reset_sequences.sql
```

## 3. 数据分类

### 3.1 基础数据 (Foundational Data)

**特点**:
- 系统运行的必要数据
- 数据量相对固定
- 变更频率低
- 需要首先加载

**包含**:
- 科室数据 (20个科室)
- 角色数据 (7种角色)
- 权限数据 (约200条)
- 字典数据 (疾病、药品、检验项目等)

### 3.2 业务数据 (Business Data)

**特点**:
- 模拟真实业务场景
- 数据量大
- 有时间序列特征
- 遵循业务规则

**包含**:
- 用户和员工数据 (100人)
- 患者档案数据 (500人)
- 健康监测数据 (10,000+条)
- CDR临床数据 (3,000+条)
- 随访记录 (1,000条)
- 问卷响应 (500条)

### 3.3 边界数据 (Edge Case Data)

**特点**:
- 测试极端场景
- 覆盖异常情况
- 验证边界条件
- 数据量少但重要

**包含**:
- 禁用/过期用户
- 无权限用户
- 极端异常值 (血压 > 200, 血糖 > 20)
- 危急值预警
- 重复记录处理

### 3.4 历史数据 (Historical Data)

**特点**:
- 有时间跨度
- 用于测试趋势分析
- 测试数据归档功能

**包含**:
- 1年前的健康记录
- 已关闭的慢病记录
- 已完成的随访
- 已解决的预警

## 4. 数据加载顺序

```mermaid
graph TD
    A[1. 基础数据] --> B[2. 用户数据]
    B --> C[3. 患者档案]
    C --> D[4. 健康数据]
    C --> E[5. CDR数据]
    D --> F[6. 预警数据]
    C --> G[7. 问卷数据]
    D --> H[8. 激励数据]
    C --> I[9. 知识图谱]
```

**加载规则**:
1. 按目录编号顺序加载
2. 目录内按文件编号顺序
3. 跨目录依赖通过外键引用
4. 边界数据可选加载

## 5. 数据生成策略

### 5.1 随机数据生成

```yaml
user_names:
  - source: "china_names.csv"
  - format: "{family_name}{given_name}"
  - unique: true

phone_numbers:
  - pattern: "13[0-9]{9}|15[0-9]{9}|18[0-9]{9}"
  - unique: true

id_cards:
  - pattern: "[1-9]{1}[0-9]{16}[0-9X]{1}"
  - validation: "luhn_algorithm"
```

### 5.2 规则驱动生成

```yaml
blood_pressure:
  distribution:
    normal: 60%       # < 120/80
    elevated: 20%     # 120-129/<80
    stage1: 12%       # 130-139/80-89
    stage2: 6%        # >= 140/90
    crisis: 2%        # >= 180/120
  correlation:
    - age: positive
    - chronic_disease: hypertension

blood_glucose:
  distribution:
    normal: 60%       # < 5.6
    prediabetes: 25%  # 5.6-6.9
    diabetes: 15%     # >= 7.0
  timing:
    - fasting: 40%
    - postprandial: 40%
    - random: 20%
```

### 5.3 关联数据生成

```yaml
patient_to_chronic_disease:
  ratio: 0.4          # 40%患者有慢病
  distribution:
    hypertension: 40%
    diabetes: 30%
    coronary: 15%
    stroke: 10%
    copd: 5%
  multiple: 0.2       # 20%患者有多种慢病

health_records:
  per_patient:
    min: 10
    max: 100
    avg: 50
  frequency:
    daily: 70%
    weekly: 20%
    monthly: 10%
```

## 6. 数据隔离策略

### 6.1 环境隔离

```
test-data/                # 通用测试数据
├── common/              # 所有环境共用
├── unit/                # 单元测试专用
├── integration/         # 集成测试专用
└── e2e/                 # 端到端测试专用
```

### 6.2 数据标记

```sql
-- 添加测试数据标记
ALTER TABLE sys_user ADD COLUMN is_test_data BOOLEAN DEFAULT FALSE;
ALTER TABLE patient_profiles ADD COLUMN is_test_data BOOLEAN DEFAULT FALSE;

-- 便于清理
DELETE FROM sys_user WHERE is_test_data = TRUE;
DELETE FROM patient_profiles WHERE is_test_data = TRUE;
```

### 6.3 ID范围规划

```yaml
id_ranges:
  test_data:
    users: 10000-19999
    patients: 20000-29999
    staff: 30000-39999
  production:
    users: 1-9999
```

## 7. 数据一致性保障

### 7.1 外键约束

```sql
-- 加载数据前临时禁用约束
SET FOREIGN_KEY_CHECKS = 0;
-- 加载数据...
SET FOREIGN_KEY_CHECKS = 1;
```

### 7.2 事务控制

```sql
-- 每个目录一个事务
BEGIN;
-- 加载 00-foundational/*.sql
COMMIT;

BEGIN;
-- 加载 01-users/*.sql
COMMIT;
```

### 7.3 数据验证

```sql
-- 验证数据完整性
SELECT
    'users' as table_name,
    COUNT(*) as count,
    COUNT(DISTINCT username) as unique_username
FROM sys_user
WHERE is_test_data = TRUE;
```

## 8. 性能优化

### 8.1 批量插入

```sql
-- 使用批量插入语法
INSERT INTO sys_staff (employee_no, name, department_id) VALUES
    ('S001', '张三', 1),
    ('S002', '李四', 2),
    ('S003', '王五', 3);
```

### 8.2 索引策略

```sql
-- 数据加载后重建索引
ALTER TABLE sys_user DROP INDEX idx_username;
-- 加载数据...
ALTER TABLE sys_user ADD INDEX idx_username(username);
```

### 8.3 并行加载

```bash
# 无依赖的数据可并行加载
load 01-users/*.sql &
load 02-patients/*.sql &
wait
```
