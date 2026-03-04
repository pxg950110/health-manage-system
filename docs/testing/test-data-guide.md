# 健康管理系统 - 测试数据文档

**版本**: 1.0.0
**生成时间**: 2026-03-04
**维护团队**: 测试数据工程组

---

## 目录

1. [概述](#概述)
2. [测试数据架构](#测试数据架构)
3. [数据文件清单](#数据文件清单)
4. [使用指南](#使用指南)
5. [数据字典](#数据字典)
6. [Mock服务](#mock服务)
7. [工具说明](#工具说明)

---

## 概述

本文档描述健康管理系统的测试数据体系，包括数据架构、文件组织、使用方法等。

### 测试数据目标

- 为开发环境提供完整的测试数据
- 支持自动化测试的数据需求
- 模拟真实业务场景的数据组合
- 便于数据管理和版本控制

### 数据分层

```
tests/test-data/
├── sql/              # SQL测试数据文件
├── tools/            # 数据生成/导入工具
└── docs/             # 测试数据文档
```

---

## 测试数据架构

### 数据模型关系

```
users (用户) → patients (患者) → health_records (健康记录)
                                    ↓
                            diagnoses (诊断)
                                    ↓
                           prescriptions (处方)
                                    ↓
                           lab_reports (检验)
                                    ↓
                           exam_reports (检查)
```

### ID分配规则

| 数据类型 | ID范围 | 说明 |
|----------|--------|------|
| 用户 | 1-999 | 系统用户 |
| 患者 | 1000-9999 | 患者基础信息 |
| 健康记录 | 10000+ | 健康测量记录 |
| 诊断 | 20000+ | 诊断记录 |
| 慢病患者 | 5000+ | 慢病专用 |
| 随访记录 | 6000+ | 随访任务 |
| 问卷 | 7000+ | 问卷模板 |
| 问卷回答 | 8000+ | 问卷回答 |
| 激励 | 9000+ | 积分徽章 |

---

## 数据文件清单

### 核心业务数据

| 文件 | 记录数 | 描述 | 状态 |
|------|--------|------|------|
| 01_users.sql | 100 | 用户数据 | ✅ |
| 02_employees.sql | 50 | 员工数据 | ✅ |
| 03_roles.sql | 10 | 角色数据 | ✅ |
| 04_permissions.sql | 50 | 权限数据 | ✅ |

### 患者相关数据

| 文件 | 记录数 | 描述 | 状态 |
|------|--------|------|------|
| 10_patients.sql | 100 | 患者基础信息 | ✅ |
| 11_health_profiles.sql | 100 | 患者健康档案 | ✅ |
| 12_health_records.sql | 500 | 健康测量记录 | ✅ |

### CDR数据

| 文件 | 记录数 | 描述 | 状态 |
|------|--------|------|------|
| 43_empi_links.sql | 100 | EMPI关联 | ✅ |
| 44_diagnoses.sql | 200 | 诊断记录 | ✅ |
| 45_lab_reports.sql | 150 | 检验报告 | ✅ |
| 46_exam_reports.sql | 120 | 检查报告 | ✅ |
| 47_prescriptions.sql | 200 | 处方记录 | ✅ |

### 预警数据

| 文件 | 记录数 | 描述 | 状态 |
|------|--------|------|------|
| 50_basic_alerts.sql | 1000 | 基础预警 | ✅ |
| 51_alert_rules.sql | 20 | 预警规则 | ✅ |
| 52_alert_handlings.sql | 500 | 预警处理 | ✅ |
| 53_edge_alerts.sql | 100 | 边界情况预警 | ✅ |

### 知识库数据

| 文件 | 记录数 | 描述 | 状态 |
|------|--------|------|------|
| 50_knowledge_items.sql | 500 | 知识条目 | ✅ |
| 51_knowledge_categories.sql | 20 | 知识分类 | ✅ |
| 52_qa_records.sql | 300 | 问答记录 | ✅ |
| 53_knowledge_graph.sql | 1500 | 知识图谱 | ✅ |

### 激励系统数据

| 文件 | 记录数 | 描述 | 状态 |
|------|--------|------|------|
| 60_points_records.sql | 5000 | 积分记录 | ✅ |
| 61_badges.sql | 50 | 徽章定义 | ✅ |
| 62_user_badges.sql | 500 | 用户徽章 | ✅ |
| 63_tasks.sql | 30 | 任务定义 | ✅ |
| 64_task_completions.sql | 2000 | 任务完成 | ✅ |

### 问卷数据

| 文件 | 记录数 | 描述 | 状态 |
|------|--------|------|------|
| 70_questionnaires.sql | 20 | 问卷模板 | ✅ |
| 71_questions.sql | 200 | 问卷问题 | ✅ |
| 72_questionnaire_responses.sql | 500 | 问卷回答 | ✅ |

---

## 使用指南

### 快速开始

1. **准备数据库**
   ```bash
   # 连接到PostgreSQL
   psql -h localhost -U postgres -d health_db
   ```

2. **导入数据**
   ```bash
   # 导入单个文件
   psql -h localhost -U postgres -d health_db -f tests/test-data/sql/01_users.sql

   # 导入所有SQL文件
   for file in tests/test-data/sql/*.sql; do
     psql -h localhost -U postgres -d health_db -f $file
   done
   ```

3. **验证数据**
   ```sql
   -- 检查用户数量
   SELECT COUNT(*) FROM users;

   -- 检查患者数量
   SELECT COUNT(*) FROM patients;

   -- 检查健康记录数量
   SELECT COUNT(*) FROM health_records;
   ```

### 数据清理

```bash
# 清理所有测试数据
psql -h localhost -U postgres -d health_db -c "
  TRUNCATE TABLE health_records, diagnoses, prescriptions CASCADE;
  TRUNCATE TABLE users, employees CASCADE;
"
```

---

## 数据字典

### 用户表 (users)

| 字段 | 类型 | 说明 | 示例 |
|------|------|------|------|
| id | INT | 用户ID | 1 |
| username | VARCHAR | 用户名 | admin |
| password | VARCHAR | 密码(加密) | $2a$... |
| real_name | VARCHAR | 真实姓名 | 张三 |
| email | VARCHAR | 邮箱 | admin@health.com |
| phone | VARCHAR | 手机号 | 13800138000 |
| status | VARCHAR | 状态 | active |

### 患者表 (patients)

| 字段 | 类型 | 说明 | 示例 |
|------|------|------|------|
| id | INT | 患者ID | 1001 |
| patient_code | VARCHAR | 患者编码 | PAT00001 |
| name | VARCHAR | 姓名 | 张三 |
| gender | VARCHAR | 性别 | 男 |
| birth_date | DATE | 出生日期 | 1980-01-01 |
| phone | VARCHAR | 联系电话 | 13800138000 |
| address | VARCHAR | 地址 | 北京市朝阳区 |
| blood_type | VARCHAR | 血型 | A |
| status | VARCHAR | 状态 | active |

### 健康记录表 (health_records)

| 字段 | 类型 | 说明 | 示例 |
|------|------|------|------|
| id | INT | 记录ID | 10001 |
| patient_id | INT | 患者ID | 1001 |
| record_date | DATETIME | 记录时间 | 2024-01-15 10:30:00 |
| systolic_bp | INT | 收缩压 | 120 |
| diastolic_bp | INT | 舒张压 | 80 |
| heart_rate | INT | 心率 | 72 |
| temperature | DECIMAL | 体温 | 36.5 |

---

## Mock服务

### 概述

Mock数据服务提供RESTful API，用于模拟后端服务响应。

### 端点列表

| 端点 | 方法 | 描述 |
|------|------|------|
| /api/mock/patients | GET | 获取患者列表 |
| /api/mock/patients/{id} | GET | 获取患者详情 |
| /api/mock/chronic | GET | 获取慢病患者列表 |
| /api/mock/followup | GET | 获取随访列表 |
| /api/mock/dashboard | GET | 获取仪表板数据 |
| /api/mock/health/records/{id} | GET | 获取健康记录 |

### 使用示例

```bash
# 获取患者列表
curl http://localhost:8080/api/mock/patients?page=0&size=10

# 获取仪表板数据
curl http://localhost:8080/api/mock/dashboard

# 获取慢病患者
curl http://localhost:8080/api/mock/chronic?page=0&size=10
```

---

## 工具说明

### 数据生成器 (DataGenerator.java)

位置: `tests/test-data/tools/DataGenerator.java`

功能:
- 生成随机患者数据
- 生成健康记录
- 生成诊断记录
- 生成药品数据
- 生成任务数据

使用:
```bash
cd tests/test-data/tools
javac DataGenerator.java
java DataGenerator
```

### 数据导入工具 (DataImporter.java)

位置: `tests/test-data/tools/DataImporter.java`

功能:
- SQL文件批量导入
- Excel文件导入
- 导入进度显示
- 错误处理

### 数据清理工具 (DataCleaner.java)

位置: `tests/test-data/tools/DataCleaner.java`

功能:
- 按条件清理数据
- 数据备份
- 清理记录

### 数据验证工具 (DataValidator.java)

位置: `tests/test-data/tools/DataValidator.java`

功能:
- 数据完整性检查
- 数据一致性检查
- 业务规则验证
- 生成验证报告

---

## 版本历史

| 版本 | 日期 | 变更说明 |
|------|------|----------|
| 1.0.0 | 2024-03-04 | 初始版本，包含所有测试数据 |

---

## 附录

### 测试数据统计

| 类别 | 文件数 | 总记录数 |
|------|--------|----------|
| 用户权限 | 4 | 210 |
| 患者相关 | 3 | 700 |
| CDR | 5 | 770 |
| 预警 | 4 | 1620 |
| 知识库 | 4 | 2320 |
| 激励系统 | 5 | 7580 |
| 问卷 | 3 | 720 |
| **总计** | **28** | **13,920** |

### 联系方式

- 维护团队: 测试数据工程组
- 问题反馈: tasks/tasks-test-data.json
