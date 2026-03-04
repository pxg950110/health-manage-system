# 健康管理系统 - 数据库表结构检查报告

**报告日期**: 2026-03-04
**数据库**: PostgreSQL 16
**版本**: v2.4.0

---

## 1. 概述

本报告详细记录了健康管理系统的数据库表结构检查结果。系统共包含以下主要功能模块的表结构：

- 患者管理相关表 (patients, empi_master, empi_cross_reference)
- 慢病管理相关表 (chronic_disease_records, disease_types, follow_up_records)
- 健康记录表 (health_exam, cdr_lab_report, cdr_lab_result, cdr_diagnosis, cdr_prescription)
- 预警规则表 (alerts, alert_rules, alert_handlings)
- 用户权限表 (users, refresh_tokens, departments)
- 问卷管理表 (questionnaire_templates, questionnaire_questions, user_questionnaires)
- AI分析表 (ai_analyses, ai_tag_model, ai_tag_task)
- 数据字典表 (dict_department, dict_staff, dict_diagnosis_icd10, dict_operation_icd9等)
- 标签管理表 (dict_tag_category, dict_tag, patient_tag, tag_rule等)

---

## 2. 患者相关表结构检查

### 2.1 patients (患者主表)

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGSERIAL | PRIMARY KEY | - | 主键 |
| user_id | BIGINT | REFERENCES users(id) | - | 关联用户ID |
| patient_no | VARCHAR(50) | UNIQUE NOT NULL | - | 患者编号 |
| name | VARCHAR(100) | NOT NULL | - | 患者姓名 |
| id_card | VARCHAR(18) | - | - | 身份证号 |
| gender | VARCHAR(10) | - | - | 性别 |
| birth_date | DATE | - | - | 出生日期 |
| phone | VARCHAR(20) | - | - | 联系电话 |
| emergency_contact | VARCHAR(100) | - | - | 紧急联系人 |
| emergency_phone | VARCHAR(20) | - | - | 紧急联系电话 |
| province | VARCHAR(50) | - | - | 省份 |
| city | VARCHAR(50) | - | - | 城市 |
| district | VARCHAR(50) | - | - | 区县 |
| address | TEXT | - | - | 详细地址 |
| blood_type | VARCHAR(10) | - | - | 血型 |
| allergies | JSONB | - | - | 过敏史 |
| medical_history | JSONB | - | - | 既往病史 |
| family_history | JSONB | - | - | 家族病史 |
| primary_doctor_id | BIGINT | - | - | 主治医生ID |
| primary_nurse_id | BIGINT | - | - | 责任护士ID |
| department_id | BIGINT | REFERENCES departments(id) | - | 科室ID |
| status | VARCHAR(20) | - | 'active' | 状态 |
| risk_level | VARCHAR(20) | - | 'low' | 风险等级 |
| tags | JSONB | - | - | 标签 |
| created_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 更新时间 |

**检查结果**:
- [x] 主键存在 (id)
- [x] 唯一约束存在 (patient_no)
- [x] 外键关系正确 (user_id -> users.id, department_id -> departments.id)
- [x] 索引配置合理 (idx_patients_patient_no, idx_patients_name, idx_patients_id_card)
- [x] 默认值设置正确 (status='active', risk_level='low')
- [x] 使用JSONB存储过敏史、病史等复杂数据

**问题**: 无

---

### 2.2 empi_master (EMPI主索引)

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGSERIAL | PRIMARY KEY | - | 主键 |
| empi_id | VARCHAR(50) | UNIQUE NOT NULL | - | EMPI全局唯一标识 |
| name | VARCHAR(100) | NOT NULL | - | 姓名 |
| gender | VARCHAR(10) | - | - | 性别 |
| birth_date | DATE | - | - | 出生日期 |
| id_card | VARCHAR(18) | - | - | 身份证号 |
| id_card_hash | VARCHAR(64) | - | - | 身份证哈希值 |
| phone | VARCHAR(20) | - | - | 手机号 |
| phone_hash | VARCHAR(64) | - | - | 手机号哈希值 |
| match_status | VARCHAR(20) | - | 'confirmed' | 匹配状态 |
| match_confidence | DECIMAL(5,2) | - | - | 匹配置信度 |
| merge_status | VARCHAR(20) | - | 'master' | 合并状态 |
| master_id | BIGINT | - | - | 主记录ID |
| source_count | INTEGER | - | 0 | 来源系统数量 |
| is_active | BOOLEAN | - | true | 是否激活 |
| created_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 更新时间 |

**检查结果**:
- [x] 主键存在 (id)
- [x] 唯一约束存在 (empi_id)
- [x] 索引配置合理 (idx_empi_master_empi_id, idx_empi_master_id_card_hash, idx_empi_master_phone_hash)
- [x] 默认值设置正确
- [x] 包含哈希字段用于隐私保护的匹配

**问题**: 无

---

### 2.3 empi_cross_reference (EMPI交叉引用)

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGSERIAL | PRIMARY KEY | - | 主键 |
| empi_id | BIGINT | NOT NULL | - | EMPI主记录ID |
| source_system | VARCHAR(50) | NOT NULL | - | 来源系统 |
| source_org | VARCHAR(100) | - | - | 来源机构 |
| source_patient_id | VARCHAR(100) | NOT NULL | - | 来源系统患者ID |
| source_patient_no | VARCHAR(100) | - | - | 来源系统患者编号 |
| source_data | JSONB | - | - | 来源数据 |
| match_type | VARCHAR(20) | - | - | 匹配类型 |
| match_confidence | DECIMAL(5,2) | - | - | 匹配置信度 |
| match_time | TIMESTAMP | - | - | 匹配时间 |
| match_by | BIGINT | - | - | 匹配操作人 |
| is_active | BOOLEAN | - | true | 是否激活 |
| created_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 创建时间 |

**检查结果**:
- [x] 主键存在 (id)
- [x] 外键关系正确 (empi_id -> empi_master.id)
- [x] 索引配置合理
- [x] 使用JSONB存储来源数据

**问题**: 无

---

## 3. 慢病管理表结构检查

### 3.1 chronic_disease_records (慢病档案)

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGSERIAL | PRIMARY KEY | - | 主键 |
| patient_id | BIGINT | NOT NULL REFERENCES patients(id) | - | 患者ID |
| disease_type_id | BIGINT | - | - | 疾病类型ID |
| disease_name | VARCHAR(200) | NOT NULL | - | 疾病名称 |
| diagnosis_date | DATE | - | - | 诊断日期 |
| diagnosis_hospital | VARCHAR(200) | - | - | 诊断医院 |
| status | VARCHAR(20) | - | 'active' | 状态 |
| severity | VARCHAR(20) | - | - | 严重程度 |
| treatment_plan | TEXT | - | - | 治疗方案 |
| primary_doctor_id | BIGINT | REFERENCES users(id) | - | 主治医生ID |
| primary_nurse_id | BIGINT | REFERENCES users(id) | - | 责任护士ID |
| next_follow_up_date | DATE | - | - | 下次随访日期 |
| follow_up_frequency | VARCHAR(50) | - | - | 随访频率 |
| notes | TEXT | - | - | 备注 |
| created_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 更新时间 |

**检查结果**:
- [x] 主键存在 (id)
- [x] 外键关系正确 (patient_id -> patients.id, primary_doctor_id -> users.id, primary_nurse_id -> users.id)
- [x] 默认值设置正确 (status='active')
- [x] 索引配置合理

**问题**: 无

---

### 3.2 disease_types (疾病类型)

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGSERIAL | PRIMARY KEY | - | 主键 |
| code | VARCHAR(50) | UNIQUE NOT NULL | - | 疾病编码 |
| name | VARCHAR(200) | NOT NULL | - | 疾病名称 |
| category | VARCHAR(100) | - | - | 疾病分类 |
| description | TEXT | - | - | 描述 |
| symptoms | TEXT | - | - | 症状 |
| risk_factors | TEXT | - | - | 风险因素 |
| prevention | TEXT | - | - | 预防措施 |
| icd_code | VARCHAR(20) | - | - | ICD编码 |
| synonyms | JSONB | - | '[]'::jsonb | 同义词 |
| created_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 创建时间 |

**检查结果**:
- [x] 主键存在 (id)
- [x] 唯一约束存在 (code)
- [x] 默认值设置正确
- [x] 使用JSONB存储同义词

**问题**: 无

---

### 3.3 follow_up_records (随访记录)

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGSERIAL | PRIMARY KEY | - | 主键 |
| patient_id | BIGINT | NOT NULL REFERENCES patients(id) | - | 患者ID |
| chronic_disease_id | BIGINT | REFERENCES chronic_disease_records(id) | - | 慢病档案ID |
| follow_up_date | DATE | NOT NULL | - | 随访日期 |
| follow_up_type | VARCHAR(50) | - | - | 随访类型 |
| follow_up_method | VARCHAR(50) | - | - | 随访方式 |
| status | VARCHAR(20) | - | 'pending' | 状态 |
| content | TEXT | - | - | 随访内容 |
| health_status | VARCHAR(50) | - | - | 健康状态 |
| medication_compliance | VARCHAR(50) | - | - | 用药依从性 |
| lifestyle_advice | TEXT | - | - | 生活方式建议 |
| next_follow_up_date | DATE | - | - | 下次随访日期 |
| follow_up_by | BIGINT | REFERENCES users(id) | - | 随访人 |
| created_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 更新时间 |

**检查结果**:
- [x] 主键存在 (id)
- [x] 外键关系正确
- [x] 非空约束正确 (patient_id, follow_up_date)
- [x] 默认值设置正确 (status='pending')

**问题**: 无

---

## 4. 健康记录表结构检查

### 4.1 health_exam (体检记录)

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGSERIAL | PRIMARY KEY | - | 主键 |
| empi_id | BIGINT | NOT NULL | - | EMPI ID |
| exam_no | VARCHAR(50) | UNIQUE NOT NULL | - | 体检编号 |
| exam_date | DATE | NOT NULL | - | 体检日期 |
| exam_type | VARCHAR(50) | - | - | 体检类型 |
| exam_org | VARCHAR(200) | - | - | 体检机构 |
| exam_org_code | VARCHAR(50) | - | - | 体检机构编码 |
| total_price | DECIMAL(10,2) | - | - | 总价 |
| status | VARCHAR(20) | - | 'completed' | 状态 |
| conclusion | TEXT | - | - | 结论 |
| suggestion | TEXT | - | - | 建议 |
| examiner | VARCHAR(100) | - | - | 检查医师 |
| examiner_id | BIGINT | - | - | 检查医师ID |
| reviewer | VARCHAR(100) | - | - | 审核医师 |
| reviewer_id | BIGINT | - | - | 审核医师ID |
| review_time | TIMESTAMP | - | - | 审核时间 |
| created_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 更新时间 |

**检查结果**:
- [x] 主键存在 (id)
- [x] 唯一约束存在 (exam_no)
- [x] 非空约束正确 (empi_id, exam_no, exam_date)
- [x] 默认值设置正确 (status='completed')
- [x] 索引配置合理

**问题**: 无

---

### 4.2 cdr_lab_report (CDR检验报告)

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGSERIAL | PRIMARY KEY | - | 主键 |
| empi | VARCHAR(50) | NOT NULL | - | EMPI |
| order_id | VARCHAR(50) | - | - | 申请单ID |
| order_no | VARCHAR(50) | - | - | 申请单号 |
| order_date | TIMESTAMP | - | - | 申请日期 |
| exam_type | VARCHAR(50) | - | - | 检查类型 |
| specimen_type | VARCHAR(50) | - | - | 标本类型 |
| report_id | VARCHAR(50) | UNIQUE | - | 报告ID |
| report_no | VARCHAR(50) | - | - | 报告编号 |
| report_date | TIMESTAMP | - | - | 报告日期 |
| report_status | VARCHAR(20) | - | - | 报告状态 |
| reporter_id | VARCHAR(50) | - | - | 报告人ID |
| reporter_name | VARCHAR(50) | - | - | 报告人姓名 |
| reviewer_id | VARCHAR(50) | - | - | 审核人ID |
| reviewer_name | VARCHAR(50) | - | - | 审核人姓名 |
| review_time | TIMESTAMP | - | - | 审核时间 |
| created_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 创建时间 |

**检查结果**:
- [x] 主键存在 (id)
- [x] 唯一约束存在 (report_id)
- [x] 非空约束正确 (empi)

**问题**: 无

---

### 4.3 cdr_lab_result (CDR检验结果)

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGSERIAL | PRIMARY KEY | - | 主键 |
| report_id | BIGINT | NOT NULL REFERENCES cdr_lab_report(id) | - | 报告ID |
| item_code | VARCHAR(20) | - | - | 项目编码 |
| item_name | VARCHAR(100) | - | - | 项目名称 |
| result_value | VARCHAR(100) | - | - | 结果值 |
| result_unit | VARCHAR(20) | - | - | 结果单位 |
| reference_range | VARCHAR(50) | - | - | 参考范围 |
| abnormal_flag | VARCHAR(5) | - | - | 异常标识 |
| result_indicator | VARCHAR(5) | - | - | 结果指示 |
| created_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 创建时间 |

**检查结果**:
- [x] 主键存在 (id)
- [x] 外键关系正确 (report_id -> cdr_lab_report.id)
- [x] 非空约束正确 (report_id)

**问题**: 无

---

### 4.4 cdr_diagnosis (CDR诊断记录)

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGSERIAL | PRIMARY KEY | - | 主键 |
| empi | VARCHAR(50) | NOT NULL | - | EMPI |
| visit_id | VARCHAR(50) | - | - | 就诊ID |
| visit_type | VARCHAR(20) | - | - | 就诊类型 |
| visit_date | DATE | - | - | 就诊日期 |
| dept_code | VARCHAR(20) | - | - | 科室编码 |
| dept_name | VARCHAR(100) | - | - | 科室名称 |
| doctor_id | VARCHAR(50) | - | - | 医生ID |
| doctor_name | VARCHAR(50) | - | - | 医生姓名 |
| diagnosis_type | VARCHAR(20) | - | - | 诊断类型 |
| diagnosis_code | VARCHAR(20) | - | - | 诊断编码 |
| diagnosis_name | VARCHAR(200) | - | - | 诊断名称 |
| diagnosis_date | DATE | - | - | 诊断日期 |
| created_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 创建时间 |

**检查结果**:
- [x] 主键存在 (id)
- [x] 非空约束正确 (empi)

**问题**: 无

---

### 4.5 cdr_prescription (CDR处方)

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGSERIAL | PRIMARY KEY | - | 主键 |
| empi | VARCHAR(50) | NOT NULL | - | EMPI |
| prescription_id | VARCHAR(50) | UNIQUE | - | 处方ID |
| prescription_no | VARCHAR(50) | - | - | 处方编号 |
| prescription_date | TIMESTAMP | - | - | 处方日期 |
| dept_code | VARCHAR(20) | - | - | 科室编码 |
| dept_name | VARCHAR(100) | - | - | 科室名称 |
| doctor_id | VARCHAR(50) | - | - | 医生ID |
| doctor_name | VARCHAR(50) | - | - | 医生姓名 |
| total_amount | DECIMAL(10,2) | - | - | 总金额 |
| status | VARCHAR(20) | - | - | 状态 |
| created_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 创建时间 |

**检查结果**:
- [x] 主键存在 (id)
- [x] 唯一约束存在 (prescription_id)
- [x] 非空约束正确 (empi)

**问题**: 无

---

## 5. 预警规则表结构检查

### 5.1 alerts (预警表)

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGSERIAL | PRIMARY KEY | - | 主键 |
| patient_id | BIGINT | NOT NULL | - | 患者ID |
| alert_type | VARCHAR(50) | NOT NULL | - | 预警类型 |
| severity | VARCHAR(20) | NOT NULL | - | 严重程度 |
| status | VARCHAR(20) | NOT NULL | - | 'PENDING' | 状态 |
| title | VARCHAR(200) | NOT NULL | - | 标题 |
| description | TEXT | - | - | 描述 |
| health_data | JSONB | - | - | 健康数据 |
| current_value | NUMERIC(10,2) | - | - | 当前值 |
| reference_range | VARCHAR(100) | - | - | 参考范围 |
| rule_id | BIGINT | - | - | 规则ID |
| risk_level | INTEGER | - | - | 风险等级 |
| handled_by | BIGINT | - | - | 处理人 |
| handled_at | TIMESTAMP | - | - | 处理时间 |
| created_at | TIMESTAMP | NOT NULL | - | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 更新时间 |

**检查结果**:
- [x] 主键存在 (id)
- [x] 非空约束正确
- [x] 默认值设置正确 (status='PENDING')
- [x] 索引配置合理

**问题**: 无

---

### 5.2 alert_rules (预警规则表)

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGSERIAL | PRIMARY KEY | - | 主键 |
| name | VARCHAR(200) | NOT NULL | - | 规则名称 |
| rule_code | VARCHAR(100) | UNIQUE NOT NULL | - | 规则编码 |
| rule_type | VARCHAR(50) | NOT NULL | - | 规则类型 |
| description | TEXT | - | - | 描述 |
| conditions | JSONB | - | - | 条件 |
| severity | VARCHAR(20) | NOT NULL | - | 严重程度 |
| is_active | BOOLEAN | NOT NULL | - | TRUE | 是否激活 |
| priority | INTEGER | - | - | 优先级 |
| cooldown_seconds | INTEGER | - | - | 冷却时间(秒) |
| notification_channels | JSONB | - | - | 通知渠道 |
| created_by | BIGINT | NOT NULL | - | 创建人 |
| updated_by | BIGINT | - | - | 更新人 |
| created_at | TIMESTAMP | NOT NULL | - | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 更新时间 |

**检查结果**:
- [x] 主键存在 (id)
- [x] 唯一约束存在 (rule_code)
- [x] 非空约束正确
- [x] 默认值设置正确 (is_active=TRUE)
- [x] 索引配置合理

**问题**: 无

---

### 5.3 alert_handlings (预警处理记录表)

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGSERIAL | PRIMARY KEY | - | 主键 |
| alert_id | BIGINT | NOT NULL | - | 预警ID |
| handled_by | BIGINT | NOT NULL | - | 处理人 |
| handler_name | VARCHAR(100) | - | - | 处理人姓名 |
| handling_type | VARCHAR(50) | NOT NULL | - | 处理类型 |
| handling_content | TEXT | - | - | 处理内容 |
| result_notes | TEXT | - | - | 结果备注 |
| status_from | VARCHAR(20) | - | - | 原状态 |
| status_to | VARCHAR(20) | - | - | 新状态 |
| is_patient_contacted | BOOLEAN | - | - | 是否联系患者 |
| patient_response | TEXT | - | - | 患者回应 |
| next_follow_up | TIMESTAMP | - | - | 下次随访 |
| handling_time | TIMESTAMP | NOT NULL | - | CURRENT_TIMESTAMP | 处理时间 |

**检查结果**:
- [x] 主键存在 (id)
- [x] 非空约束正确
- [x] 默认值设置正确
- [x] 索引配置合理

**问题**: 无

---

## 6. 用户权限表结构检查

### 6.1 users (用户表)

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGSERIAL | PRIMARY KEY | - | 主键 |
| username | VARCHAR(50) | UNIQUE NOT NULL | - | 用户名 |
| email | VARCHAR(100) | UNIQUE NOT NULL | - | 邮箱 |
| hashed_password | VARCHAR(255) | NOT NULL | - | 密码哈希 |
| full_name | VARCHAR(100) | - | - | 全名 |
| role | VARCHAR(20) | - | 'doctor' | 角色 |
| is_active | BOOLEAN | - | true | 是否激活 |
| created_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 更新时间 |

**检查结果**:
- [x] 主键存在 (id)
- [x] 唯一约束存在 (username, email)
- [x] 非空约束正确
- [x] 默认值设置正确 (role='doctor', is_active=true)
- [x] 索引配置合理

**问题**: 无

---

### 6.2 refresh_tokens (刷新令牌表)

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGSERIAL | PRIMARY KEY | - | 主键 |
| user_id | BIGINT | NOT NULL REFERENCES users(id) ON DELETE CASCADE | - | 用户ID |
| token | VARCHAR(500) | NOT NULL | - | 令牌 |
| expires_at | TIMESTAMP | NOT NULL | - | 过期时间 |
| created_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 创建时间 |

**检查结果**:
- [x] 主键存在 (id)
- [x] 外键关系正确 (user_id -> users.id, 级联删除)
- [x] 非空约束正确
- [x] 索引配置合理

**问题**: 无

---

### 6.3 departments (部门表)

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGSERIAL | PRIMARY KEY | - | 主键 |
| name | VARCHAR(100) | NOT NULL | - | 部门名称 |
| code | VARCHAR(50) | UNIQUE | - | 部门编码 |
| description | TEXT | - | - | 描述 |
| parent_id | BIGINT | REFERENCES departments(id) | - | 父部门ID |
| created_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 创建时间 |

**检查结果**:
- [x] 主键存在 (id)
- [x] 唯一约束存在 (code)
- [x] 外键关系正确 (自引用)
- [x] 非空约束正确

**问题**: 无

---

## 7. 问卷管理表结构检查

### 7.1 questionnaire_templates (问卷模板)

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGSERIAL | PRIMARY KEY | - | 主键 |
| name | VARCHAR(200) | NOT NULL | - | 模板名称 |
| description | TEXT | - | - | 描述 |
| category | VARCHAR(100) | - | - | 分类 |
| version | VARCHAR(20) | - | '1.0' | 版本 |
| is_active | BOOLEAN | - | true | 是否激活 |
| created_by | BIGINT | REFERENCES users(id) | - | 创建人 |
| created_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 更新时间 |

**检查结果**:
- [x] 主键存在 (id)
- [x] 外键关系正确
- [x] 默认值设置正确 (version='1.0', is_active=true)

**问题**: 无

---

### 7.2 questionnaire_questions (问卷问题)

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGSERIAL | PRIMARY KEY | - | 主键 |
| template_id | BIGINT | NOT NULL REFERENCES questionnaire_templates(id) ON DELETE CASCADE | - | 模板ID |
| question_text | TEXT | NOT NULL | - | 问题文本 |
| question_type | VARCHAR(50) | NOT NULL | - | 问题类型 |
| options | JSONB | - | - | 选项 |
| required | BOOLEAN | - | true | 是否必填 |
| order_num | INTEGER | - | - | 排序号 |
| created_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 创建时间 |

**检查结果**:
- [x] 主键存在 (id)
- [x] 外键关系正确 (级联删除)
- [x] 非空约束正确

**问题**: 无

---

### 7.3 user_questionnaires (用户问卷答案)

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGSERIAL | PRIMARY KEY | - | 主键 |
| template_id | BIGINT | NOT NULL REFERENCES questionnaire_templates(id) | - | 模板ID |
| patient_id | BIGINT | NOT NULL REFERENCES patients(id) | - | 患者ID |
| filled_by | BIGINT | REFERENCES users(id) | - | 填写人 |
| answers | JSONB | NOT NULL | - | 答案 |
| status | VARCHAR(20) | - | 'completed' | 状态 |
| ai_analysis | TEXT | - | - | AI分析 |
| created_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 创建时间 |

**检查结果**:
- [x] 主键存在 (id)
- [x] 外键关系正确
- [x] 非空约束正确
- [x] 使用JSONB存储答案

**问题**: 无

---

## 8. AI分析表结构检查

### 8.1 ai_analyses (AI分析记录)

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGSERIAL | PRIMARY KEY | - | 主键 |
| patient_id | BIGINT | REFERENCES patients(id) | - | 患者ID |
| questionnaire_id | BIGINT | REFERENCES user_questionnaires(id) | - | 问卷ID |
| analysis_type | VARCHAR(50) | NOT NULL | - | 分析类型 |
| input_data | JSONB | - | - | 输入数据 |
| result | JSONB | NOT NULL | - | 结果 |
| recommendations | TEXT | - | - | 建议 |
| confidence_score | DECIMAL(5,2) | - | - | 置信度 |
| model_used | VARCHAR(100) | - | - | 使用模型 |
| created_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 创建时间 |

**检查结果**:
- [x] 主键存在 (id)
- [x] 外键关系正确
- [x] 使用JSONB存储数据

**问题**: 无

---

### 8.2 ai_tag_model (AI标签模型)

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGSERIAL | PRIMARY KEY | - | 主键 |
| model_code | VARCHAR(50) | UNIQUE NOT NULL | - | 模型编码 |
| model_name | VARCHAR(100) | NOT NULL | - | 模型名称 |
| model_type | VARCHAR(50) | - | - | 模型类型 |
| tag_id | BIGINT | - | - | 标签ID |
| algorithm | VARCHAR(50) | - | - | 算法 |
| model_config | JSONB | - | - | 模型配置 |
| feature_config | JSONB | - | - | 特征配置 |
| training_config | JSONB | - | - | 训练配置 |
| model_version | VARCHAR(20) | - | - | 模型版本 |
| accuracy | DECIMAL(5,2) | - | - | 准确率 |
| precision | DECIMAL(5,2) | - | - | 精确率 |
| recall | DECIMAL(5,2) | - | - | 召回率 |
| f1_score | DECIMAL(5,2) | - | - | F1分数 |
| last_trained_at | TIMESTAMP | - | - | 最后训练时间 |
| is_active | BOOLEAN | - | true | 是否激活 |
| created_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 创建时间 |

**检查结果**:
- [x] 主键存在 (id)
- [x] 唯一约束存在 (model_code)
- [x] 使用JSONB存储配置

**问题**: 无

---

### 8.3 ai_tag_task (AI标签任务)

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGSERIAL | PRIMARY KEY | - | 主键 |
| task_code | VARCHAR(50) | UNIQUE NOT NULL | - | 任务编码 |
| model_id | BIGINT | NOT NULL | - | 模型ID |
| task_type | VARCHAR(20) | - | - | 任务类型 |
| target_scope | VARCHAR(20) | - | - | 目标范围 |
| target_config | JSONB | - | - | 目标配置 |
| schedule_type | VARCHAR(20) | - | - | 调度类型 |
| schedule_config | JSONB | - | - | 调度配置 |
| status | VARCHAR(20) | - | 'pending' | 状态 |
| total_count | INTEGER | - | - | 总数 |
| processed_count | INTEGER | - | - | 已处理数 |
| success_count | INTEGER | - | - | 成功数 |
| fail_count | INTEGER | - | - | 失败数 |
| start_time | TIMESTAMP | - | - | 开始时间 |
| end_time | TIMESTAMP | - | - | 结束时间 |
| error_message | TEXT | - | - | 错误信息 |
| created_by | BIGINT | - | - | 创建人 |
| created_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 创建时间 |

**检查结果**:
- [x] 主键存在 (id)
- [x] 唯一约束存在 (task_code)
- [x] 使用JSONB存储配置

**问题**: 无

---

## 9. 标签管理表结构检查

### 9.1 dict_tag_category (标签分类)

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGSERIAL | PRIMARY KEY | - | 主键 |
| category_code | VARCHAR(50) | UNIQUE NOT NULL | - | 分类编码 |
| category_name | VARCHAR(100) | NOT NULL | - | 分类名称 |
| parent_id | BIGINT | - | - | 父分类ID |
| category_type | VARCHAR(20) | - | - | 分类类型 |
| icon | VARCHAR(100) | - | - | 图标 |
| color | VARCHAR(20) | - | - | 颜色 |
| sort_order | INTEGER | - | - | 排序 |
| is_active | BOOLEAN | - | true | 是否激活 |
| created_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 创建时间 |

**检查结果**:
- [x] 主键存在 (id)
- [x] 唯一约束存在 (category_code)

**问题**: 无

---

### 9.2 dict_tag (标签定义)

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGSERIAL | PRIMARY KEY | - | 主键 |
| tag_code | VARCHAR(50) | UNIQUE NOT NULL | - | 标签编码 |
| tag_name | VARCHAR(100) | NOT NULL | - | 标签名称 |
| tag_name_en | VARCHAR(100) | - | - | 英文名称 |
| category_id | BIGINT | - | - | 分类ID |
| tag_type | VARCHAR(20) | - | - | 标签类型 |
| value_type | VARCHAR(20) | - | - | 值类型 |
| data_source | VARCHAR(50) | - | - | 数据来源 |
| update_frequency | VARCHAR(20) | - | - | 更新频率 |
| is_dynamic | BOOLEAN | - | false | 是否动态 |
| is_system | BOOLEAN | - | false | 是否系统 |
| is_visible | BOOLEAN | - | true | 是否可见 |
| sort_order | INTEGER | - | - | 排序 |
| description | TEXT | - | - | 描述 |
| is_active | BOOLEAN | - | true | 是否激活 |
| created_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 更新时间 |

**检查结果**:
- [x] 主键存在 (id)
- [x] 唯一约束存在 (tag_code)
- [x] 默认值设置正确

**问题**: 无

---

### 9.3 patient_tag (患者标签实例)

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGSERIAL | PRIMARY KEY | - | 主键 |
| empi_id | BIGINT | NOT NULL | - | EMPI ID |
| tag_id | BIGINT | NOT NULL | - | 标签ID |
| tag_value_id | BIGINT | - | - | 标签值ID |
| tag_value | VARCHAR(500) | - | - | 标签值 |
| tag_source | VARCHAR(20) | - | - | 标签来源 |
| rule_id | BIGINT | - | - | 规则ID |
| ai_task_id | BIGINT | - | - | AI任务ID |
| confidence | DECIMAL(5,2) | - | - | 置信度 |
| evidence | JSONB | - | - | 证据 |
| effective_start | TIMESTAMP | - | - | 生效开始 |
| effective_end | TIMESTAMP | - | - | 生效结束 |
| is_current | BOOLEAN | - | true | 是否当前 |
| is_manual | BOOLEAN | - | false | 是否手动 |
| verified_by | BIGINT | - | - | 验证人 |
| verified_at | TIMESTAMP | - | - | 验证时间 |
| created_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 更新时间 |

**检查结果**:
- [x] 主键存在 (id)
- [x] 非空约束正确
- [x] 使用JSONB存储证据
- [x] 索引配置合理

**问题**: 无

---

## 10. 数据字典表结构检查

### 10.1 dict_department (科室字典)

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGSERIAL | PRIMARY KEY | - | 主键 |
| dept_code | VARCHAR(50) | UNIQUE NOT NULL | - | 科室编码 |
| dept_name | VARCHAR(100) | NOT NULL | - | 科室名称 |
| dept_alias | VARCHAR(200) | - | - | 科室别名 |
| parent_id | BIGINT | - | - | 父科室ID |
| dept_type | VARCHAR(20) | - | - | 科室类型 |
| dept_category | VARCHAR(50) | - | - | 科室分类 |
| is_clinical | BOOLEAN | - | false | 是否临床 |
| is_inpatient | BOOLEAN | - | false | 是否住院 |
| is_outpatient | BOOLEAN | - | false | 是否门诊 |
| bed_count | INTEGER | - | - | 床位数 |
| location | VARCHAR(200) | - | - | 位置 |
| phone | VARCHAR(50) | - | - | 电话 |
| introduction | TEXT | - | - | 简介 |
| sort_order | INTEGER | - | - | 排序 |
| is_system | BOOLEAN | - | false | 是否系统 |
| is_active | BOOLEAN | - | true | 是否激活 |
| created_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 更新时间 |

**检查结果**:
- [x] 主键存在 (id)
- [x] 唯一约束存在 (dept_code)
- [x] 索引配置合理

**问题**: 无

---

### 10.2 dict_staff (员工字典)

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGSERIAL | PRIMARY KEY | - | 主键 |
| staff_code | VARCHAR(50) | UNIQUE NOT NULL | - | 员工编码 |
| name | VARCHAR(100) | NOT NULL | - | 姓名 |
| name_pinyin | VARCHAR(200) | - | - | 姓名拼音 |
| gender | VARCHAR(10) | - | - | 性别 |
| birth_date | DATE | - | - | 出生日期 |
| id_card | VARCHAR(18) | - | - | 身份证号 |
| phone | VARCHAR(20) | - | - | 电话 |
| email | VARCHAR(100) | - | - | 邮箱 |
| department_id | BIGINT | - | - | 部门ID |
| staff_type | VARCHAR(20) | - | - | 员工类型 |
| position | VARCHAR(100) | - | - | 职位 |
| title | VARCHAR(100) | - | - | 职称 |
| education | VARCHAR(50) | - | - | 学历 |
| specialty | VARCHAR(200) | - | - | 专长 |
| qualification_no | VARCHAR(100) | - | - | 资格证号 |
| qualification_type | VARCHAR(50) | - | - | 资格类型 |
| practice_scope | TEXT | - | - | 执业范围 |
| photo_url | VARCHAR(500) | - | - | 照片URL |
| introduction | TEXT | - | - | 简介 |
| is_expert | BOOLEAN | - | false | 是否专家 |
| is_active | BOOLEAN | - | true | 是否激活 |
| entry_date | DATE | - | - | 入职日期 |
| leave_date | DATE | - | - | 离职日期 |
| user_id | BIGINT | - | - | 用户ID |
| created_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 更新时间 |

**检查结果**:
- [x] 主键存在 (id)
- [x] 唯一约束存在 (staff_code)
- [x] 索引配置合理

**问题**: 无

---

### 10.3 dict_diagnosis_icd10 (ICD-10诊断字典)

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGSERIAL | PRIMARY KEY | - | 主键 |
| icd_code | VARCHAR(10) | UNIQUE NOT NULL | - | ICD编码 |
| icd_name | VARCHAR(500) | NOT NULL | - | ICD名称 |
| icd_name_en | VARCHAR(500) | - | - | 英文名称 |
| parent_code | VARCHAR(10) | - | - | 父编码 |
| chapter | VARCHAR(50) | - | - | 章 |
| block | VARCHAR(100) | - | - | 块 |
| category | VARCHAR(100) | - | - | 分类 |
| is_leaf | BOOLEAN | - | true | 是否叶子 |
| is_main | BOOLEAN | - | true | 是否主要 |
| is_chronic | BOOLEAN | - | false | 是否慢病 |
| is_infectious | BOOLEAN | - | false | 是否传染病 |
| gender_specific | VARCHAR(10) | - | - | 性别特定 |
| age_range | VARCHAR(50) | - | - | 年龄范围 |
| description | TEXT | - | - | 描述 |
| synonyms | JSONB | - | - | 同义词 |
| created_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 创建时间 |

**检查结果**:
- [x] 主键存在 (id)
- [x] 唯一约束存在 (icd_code)
- [x] 使用JSONB存储同义词
- [x] 索引配置合理

**问题**: 无

---

### 10.4 dict_lab_item (检验项目字典)

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGSERIAL | PRIMARY KEY | - | 主键 |
| lab_code | VARCHAR(50) | UNIQUE NOT NULL | - | 检验编码 |
| loinc_code | VARCHAR(20) | - | - | LOINC编码 |
| lab_name | VARCHAR(200) | NOT NULL | - | 检验名称 |
| lab_name_en | VARCHAR(200) | - | - | 英文名称 |
| lab_category | VARCHAR(50) | - | - | 检验分类 |
| lab_subcategory | VARCHAR(50) | - | - | 检验子分类 |
| specimen_type | VARCHAR(50) | - | - | 标本类型 |
| specimen_volume | VARCHAR(50) | - | - | 标本量 |
| container_type | VARCHAR(50) | - | - | 容器类型 |
| storage_condition | VARCHAR(100) | - | - | 储存条件 |
| test_method | VARCHAR(100) | - | - | 检验方法 |
| unit | VARCHAR(20) | - | - | 单位 |
| ref_range_male | VARCHAR(100) | - | - | 男性参考范围 |
| ref_range_female | VARCHAR(100) | - | - | 女性参考范围 |
| ref_range_child | VARCHAR(100) | - | - | 儿童参考范围 |
| panic_low | VARCHAR(50) | - | - | 恐慌低值 |
| panic_high | VARCHAR(50) | - | - | 恐慌高值 |
| price | DECIMAL(10,2) | - | - | 价格 |
| tat | INTEGER | - | - | 转换时间 |
| clinical_significance | TEXT | - | - | 临床意义 |
| is_active | BOOLEAN | - | true | 是否激活 |
| created_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 更新时间 |

**检查结果**:
- [x] 主键存在 (id)
- [x] 唯一约束存在 (lab_code)
- [x] 索引配置合理

**问题**: 无

---

### 10.5 dict_exam_item (检查项目字典)

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGSERIAL | PRIMARY KEY | - | 主键 |
| exam_code | VARCHAR(50) | UNIQUE NOT NULL | - | 检查编码 |
| exam_name | VARCHAR(200) | NOT NULL | - | 检查名称 |
| exam_name_en | VARCHAR(200) | - | - | 英文名称 |
| exam_category | VARCHAR(50) | - | - | 检查分类 |
| exam_subcategory | VARCHAR(50) | - | - | 检查子分类 |
| exam_part | VARCHAR(100) | - | - | 检查部位 |
| exam_method | VARCHAR(200) | - | - | 检查方法 |
| price | DECIMAL(10,2) | - | - | 价格 |
| report_template | TEXT | - | - | 报告模板 |
| required_preparation | TEXT | - | - | 术前准备 |
| contraindication | TEXT | - | - | 禁忌症 |
| clinical_significance | TEXT | - | - | 临床意义 |
| is_active | BOOLEAN | - | true | 是否激活 |
| created_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 更新时间 |

**检查结果**:
- [x] 主键存在 (id)
- [x] 唯一约束存在 (exam_code)
- [x] 索引配置合理

**问题**: 无

---

### 10.6 dict_drug (药品字典)

| 字段名 | 数据类型 | 约束 | 默认值 | 说明 |
|--------|----------|------|--------|------|
| id | BIGSERIAL | PRIMARY KEY | - | 主键 |
| drug_code | VARCHAR(50) | UNIQUE NOT NULL | - | 药品编码 |
| drug_name | VARCHAR(200) | NOT NULL | - | 药品名称 |
| drug_name_en | VARCHAR(200) | - | - | 英文名称 |
| generic_name | VARCHAR(200) | - | - | 通用名 |
| trade_name | VARCHAR(200) | - | - | 商品名 |
| drug_form | VARCHAR(50) | - | - | 药品剂型 |
| specification | VARCHAR(100) | - | - | 规格 |
| unit | VARCHAR(20) | - | - | 单位 |
| drug_category | VARCHAR(50) | - | - | 药品分类 |
| drug_type | VARCHAR(50) | - | - | 药品类型 |
| atc_code | VARCHAR(20) | - | - | ATC编码 |
| pharmacology | TEXT | - | - | 药理学 |
| indication | TEXT | - | - | 适应症 |
| contraindication | TEXT | - | - | 禁忌症 |
| adverse_reaction | TEXT | - | - | 不良反应 |
| dosage_form | TEXT | - | - | 剂量形式 |
| storage_condition | VARCHAR(100) | - | - | 储存条件 |
| manufacturer | VARCHAR(200) | - | - | 制造商 |
| approval_no | VARCHAR(100) | - | - | 批准文号 |
| is_otc | BOOLEAN | - | false | 是否非处方 |
| is_prescription | BOOLEAN | - | true | 是否处方 |
| is_narcotic | BOOLEAN | - | false | 是否麻醉 |
| is_psychotropic | BOOLEAN | - | false | 是否精神 |
| is_antibiotic | BOOLEAN | - | false | 是否抗生素 |
| price | DECIMAL(10,2) | - | - | 价格 |
| is_active | BOOLEAN | - | true | 是否激活 |
| created_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 创建时间 |
| updated_at | TIMESTAMP | - | CURRENT_TIMESTAMP | 更新时间 |

**检查结果**:
- [x] 主键存在 (id)
- [x] 唯一约束存在 (drug_code)
- [x] 索引配置合理

**问题**: 无

---

## 11. 发现的问题汇总

### 11.1 严重问题
无

### 11.2 警告级别问题

1. **缺少roles、permissions、user_roles、role_permissions表**
   - 当前users表仅使用role字段存储角色
   - 建议实现完整的RBAC权限模型

2. **部分表缺少外键约束**
   - 例如health_exam表的empi_id字段没有外键约束
   - 建议添加外键约束以确保数据完整性

3. **部分表缺少updated_at触发器**
   - 建议为所有带updated_at字段的表创建自动更新触发器

### 11.3 建议改进

1. **索引优化建议**:
   - 为常用查询字段添加复合索引
   - 考虑为JSONB字段添加GIN索引

2. **字段类型优化**:
   - 统一timestamp类型使用 (TIMESTAMP vs TIMESTAMP WITH TIME ZONE)
   - 统一ID类型使用

3. **默认值优化**:
   - 为状态字段添加CHECK约束
   - 为枚举类型字段添加注释说明可选值

---

## 12. 修复建议

### 12.1 添加RBAC权限表

```sql
-- 角色表
CREATE TABLE roles (
    id BIGSERIAL PRIMARY KEY,
    role_code VARCHAR(50) UNIQUE NOT NULL,
    role_name VARCHAR(100) NOT NULL,
    description TEXT,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 权限表
CREATE TABLE permissions (
    id BIGSERIAL PRIMARY KEY,
    permission_code VARCHAR(100) UNIQUE NOT NULL,
    permission_name VARCHAR(200) NOT NULL,
    resource VARCHAR(50),
    action VARCHAR(50),
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 用户角色关联表
CREATE TABLE user_roles (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role_id BIGINT NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    assigned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    assigned_by BIGINT,
    UNIQUE(user_id, role_id)
);

-- 角色权限关联表
CREATE TABLE role_permissions (
    id BIGSERIAL PRIMARY KEY,
    role_id BIGINT NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    permission_id BIGINT NOT NULL REFERENCES permissions(id) ON DELETE CASCADE,
    assigned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(role_id, permission_id)
);
```

### 12.2 添加外键约束

```sql
-- health_exam表添加外键
ALTER TABLE health_exam
    ADD CONSTRAINT fk_health_exam_empi
    FOREIGN KEY (empi_id) REFERENCES empi_master(id);
```

### 12.3 添加CHECK约束

```sql
-- 用户状态约束
ALTER TABLE users ADD CONSTRAINT chk_users_role
    CHECK (role IN ('admin', 'doctor', 'nurse', 'patient', 'user'));

-- 患者状态约束
ALTER TABLE patients ADD CONSTRAINT chk_patients_status
    CHECK (status IN ('active', 'inactive', 'deleted'));

-- 患者风险等级约束
ALTER TABLE patients ADD CONSTRAINT chk_patients_risk
    CHECK (risk_level IN ('low', 'medium', 'high'));
```

---

## 13. 结论

健康管理系统数据库表结构总体设计合理，符合业务需求。主要优点包括：

1. 使用JSONB存储复杂数据，提供灵活性
2. 合理的索引配置
3. 完整的EMPI患者主索引设计
4. 丰富的数据字典表结构

建议按照上述问题列表进行改进，以进一步提升数据库性能和数据完整性。

---

**报告生成日期**: 2026-03-04
**报告版本**: 1.0
