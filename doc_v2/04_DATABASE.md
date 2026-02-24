# 数据库设计文档

## 文档信息

| 项目 | 内容 |
|------|------|
| 数据库类型 | PostgreSQL 16 |
| Schema | health |
| 文档版本 | v2.0 |
| 更新日期 | 2026-02-24 |

---

## 1. 数据库概览

### 1.1 表统计

| 数据域 | 表数量 | 说明 |
|--------|--------|------|
| 用户权限 | 6 | 用户、角色、权限、科室 |
| 患者管理 | 8 | 患者、EMPI、标签 |
| 业务数据 | 12 | 慢病、随访、体检、门诊 |
| 数据字典 | 15 | 科室、员工、诊断、手术、药品等 |
| 问卷管理 | 5 | 模板、问题、答案 |
| AI分析 | 5 | 分析记录、标签模型 |
| **总计** | **51** | - |

### 1.2 ER图概览

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                              数据域关系图                                     │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│   ┌─────────┐     ┌─────────┐     ┌─────────┐     ┌─────────┐             │
│   │ users   │────>│  roles  │────>│ perms   │     │ depts   │             │
│   └─────────┘     └─────────┘     └─────────┘     └─────────┘             │
│        │                                                                    │
│        │                                                                    │
│        ▼                                                                    │
│   ┌─────────┐     ┌─────────────┐     ┌─────────────┐                      │
│   │patients │────>│empi_master  │────>│empi_cross   │                      │
│   └─────────┘     └─────────────┘     └─────────────┘                      │
│        │                                                                    │
│        ├───────────────────────┬───────────────────────┐                   │
│        ▼                       ▼                       ▼                   │
│   ┌─────────────┐     ┌─────────────┐     ┌─────────────┐                  │
│   │ chronic_*   │     │ followup_*  │     │ health_exam │                  │
│   └─────────────┘     └─────────────┘     └─────────────┘                  │
│        │                    │                   │                           │
│        └────────────────────┴───────────────────┘                           │
│                             │                                               │
│                             ▼                                               │
│                       ┌───────────┐                                        │
│                       │  dict_*   │                                        │
│                       └───────────┘                                        │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

---

## 2. 用户权限域

### 2.1 users 用户表

```sql
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE,
    hashed_password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100),
    role VARCHAR(20) DEFAULT 'doctor',
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### 2.2 departments 科室表

```sql
CREATE TABLE departments (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    code VARCHAR(50) UNIQUE,
    description TEXT,
    parent_id BIGINT REFERENCES departments(id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

---

## 3. 患者管理域

### 3.1 patients 患者表

```sql
CREATE TABLE patients (
    id BIGSERIAL PRIMARY KEY,
    patient_no VARCHAR(50) UNIQUE NOT NULL,
    empi_id VARCHAR(50),
    name VARCHAR(100) NOT NULL,
    gender VARCHAR(10),
    birth_date DATE,
    id_card VARCHAR(20),
    phone VARCHAR(20),
    address TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### 3.2 empi_master EMPI主索引

```sql
CREATE TABLE empi_master (
    id BIGSERIAL PRIMARY KEY,
    empi_id VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    gender VARCHAR(10),
    birth_date DATE,
    id_card VARCHAR(20),
    phone VARCHAR(20),
    source_system VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### 3.3 patient_tags 患者标签关联

```sql
CREATE TABLE patient_tags (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL REFERENCES patients(id),
    tag_id BIGINT NOT NULL REFERENCES dict_tag(id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(patient_id, tag_id)
);
```

---

## 4. 业务数据域

### 4.1 chronic_disease_records 慢病档案

```sql
CREATE TABLE chronic_disease_records (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    patient_name VARCHAR(100),
    patient_no VARCHAR(50),
    disease_type_id BIGINT,
    disease_name VARCHAR(100),
    disease_category VARCHAR(50),
    diagnosis_date DATE,
    diagnosis_hospital VARCHAR(200),
    diagnosis_doctor VARCHAR(100),
    icd_code VARCHAR(20),
    severity VARCHAR(20),          -- mild/moderate/severe
    stage VARCHAR(50),
    complications JSONB,
    management_plan TEXT,
    target_values JSONB,
    follow_up_frequency INT DEFAULT 30,
    next_follow_up DATE,
    medications JSONB,
    status VARCHAR(20) DEFAULT 'active',  -- active/stable/controlled/worsening
    last_follow_up_date DATE,
    follow_up_count INT DEFAULT 0,
    risk_score INT,
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_chronic_patient ON chronic_disease_records(patient_id);
CREATE INDEX idx_chronic_status ON chronic_disease_records(status);
CREATE INDEX idx_chronic_next_followup ON chronic_disease_records(next_follow_up);
```

### 4.2 follow_up_records 随访记录

```sql
CREATE TABLE follow_up_records (
    id BIGSERIAL PRIMARY KEY,
    chronic_record_id BIGINT NOT NULL,
    patient_id BIGINT NOT NULL,
    follow_up_type VARCHAR(50),    -- outpatient/phone/home/wechat/video
    follow_up_date TIMESTAMP,
    follower_id BIGINT,
    symptoms TEXT,
    vital_signs JSONB,             -- 血压、心率、血糖等
    medication_compliance VARCHAR(20),
    lifestyle JSONB,               -- 饮食、运动、吸烟等
    lab_results JSONB,
    condition_assessment VARCHAR(20), -- improved/stable/worsened
    intervention TEXT,
    next_plan TEXT,
    attachments JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_followup_patient ON follow_up_records(patient_id);
CREATE INDEX idx_followup_chronic ON follow_up_records(chronic_record_id);
```

### 4.3 health_exam 体检记录

```sql
CREATE TABLE health_exam (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    exam_no VARCHAR(50),
    exam_date DATE,
    exam_type VARCHAR(50),
    exam_org VARCHAR(200),
    conclusion TEXT,
    suggestion TEXT,
    reviewer VARCHAR(100),
    reviewer_id BIGINT,
    review_time TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### 4.4 disease_types 疾病类型字典

```sql
CREATE TABLE disease_types (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(50),
    icd_code VARCHAR(20),
    description TEXT,
    follow_up_template TEXT,
    sort_order INT DEFAULT 0,
    status INT DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

---

## 5. 数据字典域

### 5.1 dict_department 科室字典

```sql
CREATE TABLE dict_department (
    id BIGSERIAL PRIMARY KEY,
    dept_code VARCHAR(50) UNIQUE NOT NULL,
    dept_name VARCHAR(100) NOT NULL,
    dept_alias VARCHAR(100),
    parent_code VARCHAR(50),
    dept_type VARCHAR(20),
    sort_order INT DEFAULT 0,
    status INT DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### 5.2 dict_staff 员工字典

```sql
CREATE TABLE dict_staff (
    id BIGSERIAL PRIMARY KEY,
    staff_code VARCHAR(50) UNIQUE NOT NULL,
    staff_name VARCHAR(100) NOT NULL,
    gender VARCHAR(10),
    dept_code VARCHAR(50),
    title VARCHAR(50),
    phone VARCHAR(20),
    id_card VARCHAR(20),
    status INT DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### 5.3 dict_diagnosis_icd10 诊断字典

```sql
CREATE TABLE dict_diagnosis_icd10 (
    id BIGSERIAL PRIMARY KEY,
    icd_code VARCHAR(20) NOT NULL,
    icd_name VARCHAR(500) NOT NULL,
    icd_name_en VARCHAR(500),
    chapter VARCHAR(10),
    category VARCHAR(50),
    subcategory VARCHAR(50),
    parent_code VARCHAR(20),
    sort_order INT DEFAULT 0,
    status INT DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_icd10_code ON dict_diagnosis_icd10(icd_code);
```

### 5.4 dict_operation_icd9 手术字典

```sql
CREATE TABLE dict_operation_icd9 (
    id BIGSERIAL PRIMARY KEY,
    op_code VARCHAR(20) NOT NULL,
    op_name VARCHAR(500) NOT NULL,
    op_name_en VARCHAR(500),
    chapter VARCHAR(10),
    category VARCHAR(50),
    parent_code VARCHAR(20),
    sort_order INT DEFAULT 0,
    status INT DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### 5.5 dict_drug 药品字典

```sql
CREATE TABLE dict_drug (
    id BIGSERIAL PRIMARY KEY,
    drug_code VARCHAR(50) UNIQUE NOT NULL,
    drug_name VARCHAR(200) NOT NULL,
    drug_spec VARCHAR(100),
    drug_form VARCHAR(50),
    drug_class VARCHAR(50),
    unit VARCHAR(20),
    manufacturer VARCHAR(200),
    price DECIMAL(10,2),
    status INT DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### 5.6 dict_tag / dict_tag_category 标签

```sql
CREATE TABLE dict_tag_category (
    id BIGSERIAL PRIMARY KEY,
    category_code VARCHAR(50) UNIQUE NOT NULL,
    category_name VARCHAR(100) NOT NULL,
    description TEXT,
    sort_order INT DEFAULT 0,
    status INT DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE dict_tag (
    id BIGSERIAL PRIMARY KEY,
    tag_code VARCHAR(50) UNIQUE NOT NULL,
    tag_name VARCHAR(100) NOT NULL,
    category_id BIGINT REFERENCES dict_tag_category(id),
    color VARCHAR(20),
    icon VARCHAR(100),
    description TEXT,
    is_system BOOLEAN DEFAULT false,
    sort_order INT DEFAULT 0,
    status INT DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

---

## 6. 问卷域

### 6.1 questionnaire_templates 问卷模板

```sql
CREATE TABLE questionnaire_templates (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    category VARCHAR(50),
    questions JSONB NOT NULL,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### 6.2 user_questionnaires 用户问卷

```sql
CREATE TABLE user_questionnaires (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    template_id BIGINT NOT NULL,
    answers JSONB NOT NULL,
    score INT,
    status VARCHAR(20) DEFAULT 'pending',
    submitted_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

---

## 7. AI分析域

### 7.1 ai_analyses AI分析记录

```sql
CREATE TABLE ai_analyses (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,
    analysis_type VARCHAR(50),
    input_data JSONB,
    result JSONB,
    suggestions TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### 7.2 ai_tag_model / ai_tag_task AI标签

```sql
CREATE TABLE ai_tag_model (
    id BIGSERIAL PRIMARY KEY,
    model_name VARCHAR(100) NOT NULL,
    model_type VARCHAR(50),
    config JSONB,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE ai_tag_task (
    id BIGSERIAL PRIMARY KEY,
    model_id BIGINT REFERENCES ai_tag_model(id),
    patient_id BIGINT,
    status VARCHAR(20) DEFAULT 'pending',
    result JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP
);
```

---

## 8. 索引策略

### 8.1 主要索引

```sql
-- 患者相关
CREATE INDEX idx_patients_no ON patients(patient_no);
CREATE INDEX idx_patients_name ON patients(name);
CREATE INDEX idx_patients_phone ON patients(phone);

-- 慢病相关
CREATE INDEX idx_chronic_patient ON chronic_disease_records(patient_id);
CREATE INDEX idx_chronic_status ON chronic_disease_records(status);
CREATE INDEX idx_chronic_next_followup ON chronic_disease_records(next_follow_up);

-- 随访相关
CREATE INDEX idx_followup_patient ON follow_up_records(patient_id);
CREATE INDEX idx_followup_chronic ON follow_up_records(chronic_record_id);
CREATE INDEX idx_followup_date ON follow_up_records(follow_up_date);

-- 字典相关
CREATE INDEX idx_icd10_code ON dict_diagnosis_icd10(icd_code);
CREATE INDEX idx_icd9_code ON dict_operation_icd9(op_code);
CREATE INDEX idx_drug_code ON dict_drug(drug_code);
```

---

## 9. 数据迁移

### 9.1 初始化脚本

- `init-complete-schema.sql` - 完整建表脚本
- `test-data.sql` - 测试数据
- `icd10-complete-dict-data.sql` - ICD10字典数据
- `icd9cm3-complete-dict-data.sql` - ICD9手术字典数据

---

*文档维护：数据库组*
