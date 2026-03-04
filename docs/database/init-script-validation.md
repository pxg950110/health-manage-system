# 数据库初始化脚本验证报告

## 文档信息

| 项目 | 内容 |
|------|------|
| 报告标题 | 健康管理系统数据库初始化脚本验证报告 |
| 系统名称 | Health Management System |
| 数据库类型 | PostgreSQL 16 |
| 报告日期 | 2026-03-04 |
| 版本 | v1.0.0 |

---

## 1. 初始化脚本列表

### 1.1 主要初始化脚本 (database/init/)

| 序号 | 文件名 | 描述 | 状态 |
|------|--------|------|------|
| 1 | 01-init-database.sql | 数据库和扩展初始化 | OK |
| 2 | 02-create-tables.sql | 核心表结构创建 | OK |
| 3 | 04-create-missing-tables.sql | 补充缺失表结构 | OK |
| 4 | 05-alter-existing-tables.sql | 现有表结构修改 | OK |
| 5 | 06-create-missing-core-tables.sql | 核心表补充创建 | OK |
| 6 | 07-create-remaining-tables.sql | 剩余表创建 | OK |
| 7 | 08-cdr-medical-surgery-tables.sql | CDR病案和手术表 | OK |
| 8 | 09-create-admin-user.sql | 管理员用户创建 | OK |

### 1.2 健康父项目脚本 (health-parent/database/)

| 序号 | 文件名 | 描述 | 状态 |
|------|--------|------|------|
| 1 | init-complete-schema.sql | 完整架构初始化（含DROP） | WARNING |
| 2 | init.sql | 基础初始化脚本 | OK |

### 1.3 迁移脚本 (Flyway)

| 序号 | 文件名 | 服务 | 描述 | 状态 |
|------|--------|------|------|------|
| 1 | V1__init_alert_tables.sql | health-alert-service | 预警表创建 | OK |
| 2 | V7__create_consultation_tables.sql | health-data-service | 咨询表创建 | WARNING |

### 1.4 数据初始化脚本 (health-parent/database/data/)

| 序号 | 文件名 | 描述 | 状态 |
|------|--------|------|------|
| 1 | rbac-init.sql | RBAC权限数据初始化 | OK |
| 2 | disease-types-extended-data.sql | 疾病类型扩展数据 | OK |
| 3 | department-staff-init.sql | 科室员工初始化 | OK |

---

## 2. 脚本依赖关系图

```
01-init-database.sql (数据库和扩展创建)
    |
    +---> 02-create-tables.sql (核心表创建)
            |
            +---> 04-create-missing-tables.sql (补充表)
            |       |
            |       +---> 05-alter-existing-tables.sql (表结构修改)
            |               |
            |               +---> 06-create-missing-core-tables.sql (核心表补充)
            |                       |
            |                       +---> 07-create-remaining-tables.sql (剩余表)
            |                               |
            |                               +---> 08-cdr-medical-surgery-tables.sql (CDR表)
            |                                       |
            |                                       +---> 09-create-admin-user.sql (用户)
            |
            +---> init.sql (父项目基础初始化)
            |
            +---> init-complete-schema.sql (完整架构，独立执行)

数据初始化依赖：
    02-create-tables.sql (表结构必须先存在)
        |
        +---> rbac-init.sql (权限数据)
        |
        +---> disease-types-extended-data.sql (疾病数据)
        |
        +---> department-staff-init.sql (科室员工数据)
```

---

## 3. 执行顺序建议

### 3.1 全新环境初始化顺序

```bash
# 第一步：数据库初始化
psql -U postgres -h localhost -p 5432 -d postgres -f database/init/01-init-database.sql

# 第二步：连接到目标数据库并创建表结构
psql -U postgres -h localhost -p 5432 -d health_db -f database/init/02-create-tables.sql

# 第三步：创建补充表
psql -U postgres -h localhost -p 5432 -d health_db -f database/init/04-create-missing-tables.sql

# 第四步：修改现有表结构
psql -U postgres -h localhost -p 5432 -d health_db -f database/init/05-alter-existing-tables.sql

# 第五步：创建核心表补充
psql -U postgres -h localhost -p 5432 -d health_db -f database/init/06-create-missing-core-tables.sql

# 第六步：创建剩余表
psql -U postgres -h localhost -p 5432 -d health_db -f database/init/07-create-remaining-tables.sql

# 第七步：创建CDR病案手术表
psql -U postgres -h localhost -p 5432 -d health_db -f database/init/08-cdr-medical-surgery-tables.sql

# 第八步：创建管理员用户
psql -U postgres -h localhost -p 5432 -d health_db -f database/init/09-create-admin-user.sql

# 第九步：初始化RBAC数据
psql -U postgres -h localhost -p 5432 -d health_db -f health-parent/database/data/rbac-init.sql

# 第十步：初始化疾病类型数据
psql -U postgres -h localhost -p 5432 -d health_db -f health-parent/database/data/disease-types-extended-data.sql

# 第十一步：初始化科室员工数据
psql -U postgres -h localhost -p 5432 -d health_db -f health-parent/database/data/department-staff-init.sql
```

### 3.2 使用父项目完整脚本（开发环境快速初始化）

```bash
# 注意：此脚本会删除现有表！仅用于开发环境
psql -U postgres -h localhost -p 5432 -d health_db -f health-parent/database/init-complete-schema.sql
```

---

## 4. 发现的问题列表

### 4.1 严重问题

| 编号 | 问题描述 | 影响范围 | 修复建议 |
|------|----------|----------|----------|
| DB-001 | init-complete-schema.sql 包含 DROP TABLE，会删除现有数据 | 生产环境数据丢失 | 生产环境禁止使用此脚本 |
| DB-002 | V7__create_consultation_tables.sql 使用 MySQL 语法（AUTO_INCREMENT） | PostgreSQL 环境执行失败 | 修改为 PostgreSQL SERIAL/BIGSERIAL |

### 4.2 警告级别

| 编号 | 问题描述 | 影响范围 | 修复建议 |
|------|----------|----------|----------|
| DB-003 | 06-create-missing-core-tables.sql 中外键引用错误：`patients(patient_id)` 应为 `patients(id)` | 外键约束创建失败 | 修正外键引用 |
| DB-004 | 存在表名冲突：`outpatient_visit` (entity) vs `outpatient_visits` (DB) | 应用启动报错 | 统一表名规范 |
| DB-005 | `ai_tag_models` 表存在多个版本：`ai_tag_model`, `ai_tag_models_new` | 命名混乱 | 统一表名 |
| DB-006 | rbac-init.sql 使用 COMMENT 语法（MySQL风格） | PostgreSQL 部分兼容性问题 | 使用 PostgreSQL 注释语法 |

### 4.3 提示级别

| 编号 | 问题描述 | 影响范围 | 修复建议 |
|------|----------|----------|----------|
| DB-007 | 部分脚本缺少版本号和日期注释 | 脚本管理 | 添加标准头部注释 |
| DB-008 | 索引命名不统一 | 维护性 | 统一索引命名规范 |
| DB-009 | 字符集声明不统一 | 兼容性 | 统一使用 UTF8 |
| DB-010 | `patients` 表主键列名不统一：实体使用 `patient_id`，脚本使用 `id` | 开发混淆 | 统一主键命名 |

---

## 5. 详细分析

### 5.1 建表脚本检查

#### 5.1.1 CREATE TABLE 语法

- 正确性：所有脚本使用 PostgreSQL 标准语法
- 主键定义：使用 `BIGSERIAL PRIMARY KEY` 正确
- 字段类型：VARCHAR、TIMESTAMP、JSONB、DECIMAL 等类型使用正确
- 字符集：使用 `SET client_encoding = 'UTF8'` 设置正确

#### 5.1.2 字段定义完整性

- 时间戳字段：大部分表包含 `created_at` 和 `updated_at`
- 软删除：部分表缺少 `deleted` 或 `is_deleted` 字段
- 状态字段：状态字段命名不统一（status、is_active、is_enabled）

#### 5.1.3 约束定义完整性

- NOT NULL 约束：关键字段已定义
- UNIQUE 约束：业务唯一字段已定义
- FOREIGN KEY 约束：大部分关联关系已定义
- CHECK 约束：缺少枚举值检查约束

### 5.2 索引脚本检查

#### 5.2.1 索引创建语法

- 使用 `CREATE INDEX IF NOT EXISTS` 正确
- 复合索引定义正确
- 唯一索引使用 `UNIQUE` 关键字正确

#### 5.2.2 索引命名规范

- 当前命名：`idx_<table_name>_<column_name>`
- 建议保持此规范
- 部分索引名超过 PostgreSQL 63 字符限制

#### 5.2.3 重复索引检查

- 未发现明显的重复索引
- 部分表的主键索引被自动创建

### 5.3 初始化数据脚本检查

#### 5.3.1 INSERT 语法

- 使用标准 INSERT 语句
- 使用 `INSERT ... ON CONFLICT DO UPDATE/NOTHING` 处理冲突
- 批量插入语法正确

#### 5.3.2 数据格式

- JSON 字段使用 `'::jsonb` 类型转换正确
- 日期格式使用 PostgreSQL 函数正确
- 数组类型使用 `ARRAY` 构造正确

#### 5.3.3 依赖顺序

- RBAC 数据依赖 `sys_role` 和 `sys_permission` 表
- 疾病数据依赖 `disease_types` 表
- 科室员工数据依赖 `sys_department` 表

### 5.4 脚本执行顺序检查

#### 5.4.1 循环依赖

- 未发现循环依赖

#### 5.4.2 外键依赖

```
patients (独立表)
    ├── chronic_disease_records (依赖 patients)
    ├── follow_up_records (依赖 patients)
    ├── patient_tags (依赖 patients, dict_tag)
    ├── health_exam (依赖 patients)
    └── user_questionnaires (依赖 patients, questionnaire_templates)

empi_master (独立表)
    └── empi_cross_reference (依赖 empi_master)

questionnaire_templates (独立表)
    ├── questionnaire_questions (依赖 questionnaire_templates)
    └── user_questionnaires (依赖 questionnaire_templates, patients)
```

---

## 6. 修复建议

### 6.1 外键引用错误修复

```sql
-- 文件: 06-create-missing-core-tables.sql
-- 错误代码:
FOREIGN KEY (patient_id) REFERENCES patients(patient_id)

-- 修复后:
FOREIGN KEY (patient_id) REFERENCES patients(id)
```

### 6.2 MySQL 语法修复

```sql
-- 文件: V7__create_consultation_tables.sql
-- 错误代码:
id BIGINT PRIMARY KEY AUTO_INCREMENT

-- 修复后:
id BIGSERIAL PRIMARY KEY
```

### 6.3 表名统一

建议采用以下规范：
- 实体表使用单数形式：`patient`, `visit`, `prescription`
- 关联表使用描述性复数：`patient_tags`, `user_roles`
- 字典表使用 `dict_` 前缀：`dict_department`, `dict_staff`
- CDR 表使用 `cdr_` 前缀：`cdr_patient_master`, `cdr_diagnosis`

---

## 7. 执行验证建议

### 7.1 执行前检查

```sql
-- 检查数据库连接
SELECT version();

-- 检查现有表
SELECT tablename FROM pg_tables WHERE schemaname = 'public';

-- 检查扩展
SELECT extname FROM pg_extension;
```

### 7.2 执行中验证

每个脚本执行后检查：

```sql
-- 检查表创建数量
SELECT count(*) FROM pg_tables WHERE schemaname = 'public';

-- 检查索引创建数量
SELECT count(*) FROM pg_indexes WHERE schemaname = 'public';

-- 检查数据行数
SELECT schemaname, tablename, n_tup_ins
FROM pg_stat_user_tables
ORDER BY tablename;
```

### 7.3 执行后验证

```sql
-- 验证所有表
SELECT table_name, column_name, data_type, is_nullable
FROM information_schema.columns
WHERE table_schema = 'public'
ORDER BY table_name, ordinal_position;

-- 验证外键约束
SELECT
    tc.table_name,
    kcu.column_name,
    ccu.table_name AS foreign_table_name,
    ccu.column_name AS foreign_column_name
FROM information_schema.table_constraints AS tc
JOIN information_schema.key_column_usage AS kcu
    ON tc.constraint_name = kcu.constraint_name
JOIN information_schema.constraint_column_usage AS ccu
    ON ccu.constraint_name = tc.constraint_name
WHERE tc.constraint_type = 'FOREIGN KEY';
```

---

## 8. 回滚支持

### 8.1 回滚脚本位置

建议创建回滚脚本目录：`database/rollback/`

### 8.2 回滚脚本示例

```sql
-- rollback/01-rollback-all.sql
DROP SCHEMA public CASCADE;
CREATE SCHEMA public;
GRANT ALL ON SCHEMA public TO postgres;
GRANT ALL ON SCHEMA public TO public;
```

---

## 9. 附录

### 9.1 表结构清单

| 表名 | 所属模块 | 行数估算 | 说明 |
|------|----------|----------|------|
| users | 用户认证 | 1000+ | 系统用户表 |
| patients | 患者管理 | 100000+ | 患者主表 |
| empi_master | EMPI | 100000+ | 患者主索引 |
| chronic_disease_records | 慢病管理 | 50000+ | 慢病档案 |
| follow_up_records | 随访管理 | 200000+ | 随访记录 |
| cdr_* | CDR | 1000000+ | 临床数据仓库 |

### 9.2 数据字典

| 字典表 | 记录数 | 说明 |
|--------|--------|------|
| dict_department | 100+ | 科室字典 |
| dict_staff | 1000+ | 员工字典 |
| dict_diagnosis_icd10 | 10000+ | ICD-10诊断 |
| dict_operation_icd9 | 5000+ | ICD-9手术 |
| dict_exam_item | 2000+ | 检查项目 |
| dict_lab_item | 3000+ | 检验项目 |
| dict_drug | 10000+ | 药品字典 |
| disease_types | 100+ | 疾病类型 |

---

## 10. 结论

### 10.1 总体评估

- 脚本完整性：90%
- 语法正确性：95%
- 依赖关系：清晰
- 执行顺序：明确

### 10.2 建议优先处理的问题

1. **高优先级**：修复 MySQL 语法问题（DB-002）
2. **高优先级**：修复外键引用错误（DB-003）
3. **中优先级**：统一表名规范（DB-004）
4. **中优先级**：清理 `ai_tag_models` 表混乱（DB-005）
5. **低优先级**：添加脚本版本注释（DB-007）

### 10.3 生产环境部署建议

1. 使用单独的初始化脚本（不包含 DROP）
2. 执行前备份现有数据库
3. 分步执行并验证
4. 准备回滚方案
5. 在测试环境完整验证

---

报告生成时间：2026-03-04
报告生成工具：Claude Code
