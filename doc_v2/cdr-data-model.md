# 临床数据中心 CDR 表模型设计

> 版本：v1.0
> 创建日期：2026-02-24
> 数据库：PostgreSQL 16.x

---

## 1. CDR 概述

### 1.1 什么是 CDR

CDR（Clinical Data Repository，临床数据仓库）是医院信息化建设的核心数据中心，用于整合、存储和管理来自不同业务系统（HIS、LIS、PACS、EMR等）的临床数据，实现数据的统一存储、标准化和共享。

### 1.2 CDR 的核心价值

- **数据整合**：打破信息孤岛，实现多系统数据融合
- **标准化存储**：统一数据标准，支持互操作
- **数据共享**：为临床决策、科研分析提供数据支撑
- **数据追溯**：完整记录患者诊疗历史

### 1.3 数据来源

| 数据源 | 说明 | 主要数据类型 |
|--------|------|--------------|
| HIS | 医院信息系统 | 患者基本信息、挂号、住院、费用 |
| LIS | 实验室信息系统 | 检验报告、检验项目 |
| PACS | 影像归档系统 | 检查报告、影像数据 |
| EMR | 电子病历系统 | 病历文书、诊断、医嘱 |
| RIS | 放射信息系统 | 放射检查、报告 |
| 手麻系统 | 手术麻醉系统 | 手术记录、麻醉记录 |

---

## 2. CDR 表模型架构

### 2.1 整体架构

```
┌─────────────────────────────────────────────────────────────────┐
│                      CDR 数据中心架构                            │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │                    基础数据域                             │   │
│  │  患者主索引(EMPI) │ 机构信息 │ 科室信息 │ 人员信息        │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │                    诊疗数据域                             │   │
│  │  门诊就诊 │ 住院就诊 │ 诊断信息 │ 处方医嘱 │ 手术记录    │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │                    检查检验域                             │   │
│  │  检验报告 │ 检查报告 │ 病理报告 │ 影像数据              │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │                    体征监测域                             │   │
│  │  生命体征 │ 护理记录 │ 体温单 │ 出入量记录              │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │                    扩展数据域                             │   │
│  │  健康档案 │ 随访记录 │ 慢病管理 │ 健康评估              │   │
│  └─────────────────────────────────────────────────────────┘   │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

---

## 3. 核心表设计

### 3.1 基础数据域

#### 3.1.1 患者主索引表 (cdr_patient_master)

> EMPI（Enterprise Master Patient Index），患者唯一标识，跨系统关联

```sql
CREATE TABLE cdr_patient_master (
    patient_id BIGSERIAL PRIMARY KEY,                    -- 患者内部ID
    empi VARCHAR(64) NOT NULL UNIQUE,                    -- EMPI唯一标识
    id_card VARCHAR(18),                                 -- 身份证号
    patient_name VARCHAR(100) NOT NULL,                  -- 患者姓名
    gender CHAR(1) NOT NULL,                             -- 性别 M/F/U
    birth_date DATE,                                     -- 出生日期
    phone VARCHAR(20),                                   -- 联系电话
    address VARCHAR(500),                                -- 居住地址
    nationality VARCHAR(50),                             -- 民族
    marital_status VARCHAR(20),                          -- 婚姻状况
    occupation VARCHAR(50),                              -- 职业
    blood_type VARCHAR(5),                               -- 血型
    allergy_history TEXT,                                -- 过敏史
    source_system VARCHAR(50) NOT NULL,                  -- 数据来源系统
    source_patient_id VARCHAR(64),                       -- 源系统患者ID
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_active SMALLINT NOT NULL DEFAULT 1                -- 是否有效
);

-- 索引
CREATE INDEX idx_patient_empi ON cdr_patient_master(empi);
CREATE INDEX idx_patient_id_card ON cdr_patient_master(id_card);
CREATE INDEX idx_patient_phone ON cdr_patient_master(phone);
CREATE INDEX idx_patient_source ON cdr_patient_master(source_system, source_patient_id);

COMMENT ON TABLE cdr_patient_master IS '患者主索引表(EMPI)';
```

#### 3.1.2 患者标识交叉表 (cdr_patient_identifier)

> 存储患者在不同系统中的标识，用于关联查询

```sql
CREATE TABLE cdr_patient_identifier (
    id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,                          -- 患者ID
    identifier_type VARCHAR(50) NOT NULL,                -- 标识类型(HIS号/住院号/门诊号等)
    identifier_value VARCHAR(64) NOT NULL,               -- 标识值
    org_code VARCHAR(50) NOT NULL,                       -- 机构编码
    source_system VARCHAR(50) NOT NULL,                  -- 来源系统
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(identifier_type, identifier_value, org_code)
);

CREATE INDEX idx_patient_identifier_patient ON cdr_patient_identifier(patient_id);

COMMENT ON TABLE cdr_patient_identifier IS '患者标识交叉表';
```

#### 3.1.3 医疗机构表 (cdr_organization)

```sql
CREATE TABLE cdr_organization (
    org_code VARCHAR(50) PRIMARY KEY,                    -- 机构编码
    org_name VARCHAR(200) NOT NULL,                      -- 机构名称
    org_type VARCHAR(50),                                -- 机构类型
    org_level VARCHAR(20),                               -- 机构等级(三甲/三乙等)
    province VARCHAR(50),                                -- 省份
    city VARCHAR(50),                                    -- 城市
    district VARCHAR(50),                                -- 区县
    address VARCHAR(500),                                -- 详细地址
    contact_phone VARCHAR(20),                           -- 联系电话
    parent_org_code VARCHAR(50),                         -- 上级机构
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_active SMALLINT NOT NULL DEFAULT 1
);

COMMENT ON TABLE cdr_organization IS '医疗机构表';
```

#### 3.1.4 科室信息表 (cdr_department)

```sql
CREATE TABLE cdr_department (
    dept_code VARCHAR(50) PRIMARY KEY,                   -- 科室编码
    dept_name VARCHAR(100) NOT NULL,                     -- 科室名称
    dept_type VARCHAR(50),                               -- 科室类型(临床/医技/行政)
    org_code VARCHAR(50) NOT NULL,                       -- 所属机构
    parent_dept_code VARCHAR(50),                        -- 上级科室
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_active SMALLINT NOT NULL DEFAULT 1,
    FOREIGN KEY (org_code) REFERENCES cdr_organization(org_code)
);

CREATE INDEX idx_dept_org ON cdr_department(org_code);

COMMENT ON TABLE cdr_department IS '科室信息表';
```

#### 3.1.5 医护人员表 (cdr_staff)

```sql
CREATE TABLE cdr_staff (
    staff_id BIGSERIAL PRIMARY KEY,                      -- 人员ID
    staff_code VARCHAR(50) NOT NULL,                     -- 工号
    staff_name VARCHAR(100) NOT NULL,                    -- 姓名
    gender CHAR(1),                                      -- 性别
    id_card VARCHAR(18),                                 -- 身份证
    title VARCHAR(50),                                   -- 职称
    dept_code VARCHAR(50),                               -- 所属科室
    org_code VARCHAR(50),                                -- 所属机构
    specialty VARCHAR(200),                              -- 专业特长
    phone VARCHAR(20),                                   -- 联系电话
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_active SMALLINT NOT NULL DEFAULT 1
);

CREATE INDEX idx_staff_code ON cdr_staff(staff_code);
CREATE INDEX idx_staff_dept ON cdr_staff(dept_code);

COMMENT ON TABLE cdr_staff IS '医护人员表';
```

### 3.2 诊疗数据域

#### 3.2.1 门诊就诊记录表 (cdr_outpatient_visit)

```sql
CREATE TABLE cdr_outpatient_visit (
    visit_id BIGSERIAL PRIMARY KEY,                      -- 就诊ID
    patient_id BIGINT NOT NULL,                          -- 患者ID
    org_code VARCHAR(50) NOT NULL,                       -- 就诊机构
    dept_code VARCHAR(50),                               -- 就诊科室
    doctor_id BIGINT,                                    -- 接诊医生
    visit_type VARCHAR(20),                              -- 就诊类型(初诊/复诊)
    visit_date DATE NOT NULL,                            -- 就诊日期
    visit_no VARCHAR(50),                                -- 门诊号
    registration_no VARCHAR(50),                         -- 挂号流水号
    chief_complaint TEXT,                                -- 主诉
    present_illness TEXT,                                -- 现病史
    past_history TEXT,                                   -- 既往史
    physical_exam TEXT,                                  -- 体格检查
    diagnosis_text TEXT,                                 -- 诊断描述
    treatment_plan TEXT,                                 -- 治疗方案
    visit_status VARCHAR(20),                            -- 就诊状态
    source_system VARCHAR(50) NOT NULL,                  -- 来源系统
    source_visit_id VARCHAR(64),                         -- 源系统就诊ID
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_outpatient_patient ON cdr_outpatient_visit(patient_id);
CREATE INDEX idx_outpatient_date ON cdr_outpatient_visit(visit_date);
CREATE INDEX idx_outpatient_org ON cdr_outpatient_visit(org_code);
CREATE INDEX idx_outpatient_source ON cdr_outpatient_visit(source_system, source_visit_id);

COMMENT ON TABLE cdr_outpatient_visit IS '门诊就诊记录表';
```

#### 3.2.2 住院就诊记录表 (cdr_inpatient_visit)

```sql
CREATE TABLE cdr_inpatient_visit (
    visit_id BIGSERIAL PRIMARY KEY,                      -- 住院ID
    patient_id BIGINT NOT NULL,                          -- 患者ID
    org_code VARCHAR(50) NOT NULL,                       -- 住院机构
    inpatient_no VARCHAR(50),                            -- 住院号
    admission_no VARCHAR(50),                            -- 住院流水号
    admission_date TIMESTAMPTZ,                          -- 入院日期
    admission_dept_code VARCHAR(50),                     -- 入院科室
    admission_ward_code VARCHAR(50),                     -- 入院病区
    bed_no VARCHAR(20),                                  -- 床号
    admission_diagnosis TEXT,                            -- 入院诊断
    discharge_date TIMESTAMPTZ,                          -- 出院日期
    discharge_dept_code VARCHAR(50),                     -- 出院科室
    discharge_diagnosis TEXT,                            -- 出院诊断
    discharge_type VARCHAR(20),                          -- 出院方式(医嘱出院/自动出院等)
    attending_doctor_id BIGINT,                          -- 主治医师
    director_doctor_id BIGINT,                           -- 主任医生
    nurse_id BIGINT,                                     -- 责任护士
    total_cost DECIMAL(12,2),                            -- 总费用
    visit_status VARCHAR(20),                            -- 住院状态(在院/出院)
    source_system VARCHAR(50) NOT NULL,                  -- 来源系统
    source_visit_id VARCHAR(64),                         -- 源系统住院ID
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_inpatient_patient ON cdr_inpatient_visit(patient_id);
CREATE INDEX idx_inpatient_dates ON cdr_inpatient_visit(admission_date, discharge_date);
CREATE INDEX idx_inpatient_status ON cdr_inpatient_visit(visit_status);

COMMENT ON TABLE cdr_inpatient_visit IS '住院就诊记录表';
```

#### 3.2.3 诊断信息表 (cdr_diagnosis)

```sql
CREATE TABLE cdr_diagnosis (
    diagnosis_id BIGSERIAL PRIMARY KEY,                  -- 诊断ID
    patient_id BIGINT NOT NULL,                          -- 患者ID
    visit_id BIGINT NOT NULL,                            -- 就诊ID
    visit_type VARCHAR(20) NOT NULL,                     -- 就诊类型(门诊/住院)
    diagnosis_type VARCHAR(20) NOT NULL,                 -- 诊断类型(主诊断/副诊断)
    diagnosis_order INT,                                 -- 诊断序号
    diagnosis_code VARCHAR(20),                          -- 诊断编码(ICD-10)
    diagnosis_name VARCHAR(200) NOT NULL,                -- 诊断名称
    diagnosis_date DATE,                                 -- 诊断日期
    doctor_id BIGINT,                                    -- 诊断医生
    org_code VARCHAR(50),                                -- 机构编码
    source_system VARCHAR(50) NOT NULL,                  -- 来源系统
    source_diagnosis_id VARCHAR(64),                     -- 源系统诊断ID
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_diagnosis_patient ON cdr_diagnosis(patient_id);
CREATE INDEX idx_diagnosis_visit ON cdr_diagnosis(visit_id);
CREATE INDEX idx_diagnosis_code ON cdr_diagnosis(diagnosis_code);

COMMENT ON TABLE cdr_diagnosis IS '诊断信息表';
```

#### 3.2.4 处方信息表 (cdr_prescription)

```sql
CREATE TABLE cdr_prescription (
    prescription_id BIGSERIAL PRIMARY KEY,               -- 处方ID
    patient_id BIGINT NOT NULL,                          -- 患者ID
    visit_id BIGINT NOT NULL,                            -- 就诊ID
    visit_type VARCHAR(20) NOT NULL,                     -- 就诊类型
    prescription_no VARCHAR(50) NOT NULL,                -- 处方编号
    prescription_type VARCHAR(20),                       -- 处方类型(西药/中药/草药)
    prescription_date TIMESTAMPTZ,                       -- 开方日期
    doctor_id BIGINT,                                    -- 开方医生
    dept_code VARCHAR(50),                               -- 开方科室
    org_code VARCHAR(50),                                -- 开方机构
    prescription_status VARCHAR(20),                     -- 处方状态
    total_amount DECIMAL(10,2),                          -- 处方金额
    source_system VARCHAR(50) NOT NULL,                  -- 来源系统
    source_prescription_id VARCHAR(64),                  -- 源系统处方ID
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_prescription_patient ON cdr_prescription(patient_id);
CREATE INDEX idx_prescription_date ON cdr_prescription(prescription_date);

COMMENT ON TABLE cdr_prescription IS '处方信息表';
```

#### 3.2.5 处方明细表 (cdr_prescription_item)

```sql
CREATE TABLE cdr_prescription_item (
    item_id BIGSERIAL PRIMARY KEY,                       -- 明细ID
    prescription_id BIGINT NOT NULL,                     -- 处方ID
    item_code VARCHAR(50) NOT NULL,                      -- 药品编码
    item_name VARCHAR(200) NOT NULL,                     -- 药品名称
    specification VARCHAR(100),                          -- 规格
    dosage VARCHAR(50),                                  -- 剂量
    dosage_unit VARCHAR(20),                             -- 剂量单位
    frequency VARCHAR(50),                               -- 用药频次
    route VARCHAR(50),                                   -- 给药途径
    duration VARCHAR(50),                                -- 用药天数
    quantity DECIMAL(10,2),                              -- 数量
    quantity_unit VARCHAR(20),                           -- 数量单位
    unit_price DECIMAL(10,4),                            -- 单价
    amount DECIMAL(10,2),                                -- 金额
    instructions TEXT,                                   -- 用法说明
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_prescription_item_presc ON cdr_prescription_item(prescription_id);

COMMENT ON TABLE cdr_prescription_item IS '处方明细表';
```

#### 3.2.6 手术记录表 (cdr_surgery_record)

```sql
CREATE TABLE cdr_surgery_record (
    surgery_id BIGSERIAL PRIMARY KEY,                    -- 手术ID
    patient_id BIGINT NOT NULL,                          -- 患者ID
    visit_id BIGINT NOT NULL,                            -- 住院ID
    surgery_no VARCHAR(50),                              -- 手术编号
    surgery_name VARCHAR(200) NOT NULL,                  -- 手术名称
    surgery_code VARCHAR(20),                            -- 手术编码
    surgery_date TIMESTAMPTZ,                            -- 手术日期
    start_time TIMESTAMPTZ,                              -- 开始时间
    end_time TIMESTAMPTZ,                                -- 结束时间
    surgery_type VARCHAR(20),                            -- 手术类型(择期/急诊)
    incision_type VARCHAR(20),                           -- 切口类型
    anesthesia_method VARCHAR(50),                       -- 麻醉方式
    chief_surgeon_id BIGINT,                             -- 主刀医生
    assistant_surgeon_id BIGINT,                         -- 助手医生
    anesthesiologist_id BIGINT,                          -- 麻醉医师
    nurse_id BIGINT,                                     -- 器械护士
    surgery_dept_code VARCHAR(50),                       -- 手术科室
    org_code VARCHAR(50),                                -- 机构编码
    preoperative_diagnosis TEXT,                         -- 术前诊断
    postoperative_diagnosis TEXT,                        -- 术后诊断
    surgery_findings TEXT,                               -- 术中所见
    surgery_process TEXT,                                -- 手术过程
    source_system VARCHAR(50) NOT NULL,                  -- 来源系统
    source_surgery_id VARCHAR(64),                       -- 源系统手术ID
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_surgery_patient ON cdr_surgery_record(patient_id);
CREATE INDEX idx_surgery_date ON cdr_surgery_record(surgery_date);

COMMENT ON TABLE cdr_surgery_record IS '手术记录表';
```

### 3.3 检查检验域

#### 3.3.1 检验申请表 (cdr_lab_order)

```sql
CREATE TABLE cdr_lab_order (
    order_id BIGSERIAL PRIMARY KEY,                      -- 申请ID
    patient_id BIGINT NOT NULL,                          -- 患者ID
    visit_id BIGINT,                                     -- 就诊ID
    visit_type VARCHAR(20),                              -- 就诊类型
    order_no VARCHAR(50) NOT NULL,                       -- 申请单号
    order_date TIMESTAMPTZ,                              -- 申请日期
    order_dept_code VARCHAR(50),                         -- 申请科室
    order_doctor_id BIGINT,                              -- 申请医生
    exam_type VARCHAR(50),                               -- 检验类型(血常规/生化等)
    exam_name VARCHAR(100),                              -- 检验名称
    specimen_type VARCHAR(50),                           -- 标本类型
    specimen_collect_time TIMESTAMPTZ,                   -- 采集时间
    specimen_receive_time TIMESTAMPTZ,                   -- 接收时间
    org_code VARCHAR(50),                                -- 机构编码
    order_status VARCHAR(20),                            -- 申请状态
    source_system VARCHAR(50) NOT NULL,                  -- 来源系统
    source_order_id VARCHAR(64),                         -- 源系统申请ID
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_lab_order_patient ON cdr_lab_order(patient_id);
CREATE INDEX idx_lab_order_date ON cdr_lab_order(order_date);

COMMENT ON TABLE cdr_lab_order IS '检验申请表';
```

#### 3.3.2 检验报告表 (cdr_lab_report)

```sql
CREATE TABLE cdr_lab_report (
    report_id BIGSERIAL PRIMARY KEY,                     -- 报告ID
    order_id BIGINT NOT NULL,                            -- 申请ID
    patient_id BIGINT NOT NULL,                          -- 患者ID
    report_no VARCHAR(50) NOT NULL,                      -- 报告编号
    report_date TIMESTAMPTZ,                             -- 报告日期
    exam_type VARCHAR(50),                               -- 检验类型
    exam_name VARCHAR(100),                              -- 检验名称
    specimen_type VARCHAR(50),                           -- 标本类型
    report_result TEXT,                                  -- 报告结论
    reporter_id BIGINT,                                  -- 报告人
    reviewer_id BIGINT,                                  -- 审核人
    review_time TIMESTAMPTZ,                             -- 审核时间
    report_status VARCHAR(20),                           -- 报告状态
    org_code VARCHAR(50),                                -- 机构编码
    source_system VARCHAR(50) NOT NULL,                  -- 来源系统
    source_report_id VARCHAR(64),                        -- 源系统报告ID
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_lab_report_order ON cdr_lab_report(order_id);
CREATE INDEX idx_lab_report_patient ON cdr_lab_report(patient_id);
CREATE INDEX idx_lab_report_date ON cdr_lab_report(report_date);

COMMENT ON TABLE cdr_lab_report IS '检验报告表';
```

#### 3.3.3 检验结果明细表 (cdr_lab_result)

```sql
CREATE TABLE cdr_lab_result (
    result_id BIGSERIAL PRIMARY KEY,                     -- 结果ID
    report_id BIGINT NOT NULL,                           -- 报告ID
    item_code VARCHAR(50),                               -- 项目编码
    item_name VARCHAR(100) NOT NULL,                     -- 项目名称
    item_short_name VARCHAR(50),                         -- 项目简称
    result_value VARCHAR(100),                           -- 结果值
    result_unit VARCHAR(20),                             -- 结果单位
    reference_range VARCHAR(100),                        -- 参考范围
    abnormal_flag VARCHAR(10),                           -- 异常标志(H/L/N)
    result_indicator VARCHAR(50),                        -- 结果提示(↑↓等)
    display_order INT,                                   -- 显示顺序
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_lab_result_report ON cdr_lab_result(report_id);

COMMENT ON TABLE cdr_lab_result IS '检验结果明细表';
```

#### 3.3.4 检查申请表 (cdr_exam_order)

```sql
CREATE TABLE cdr_exam_order (
    order_id BIGSERIAL PRIMARY KEY,                      -- 申请ID
    patient_id BIGINT NOT NULL,                          -- 患者ID
    visit_id BIGINT,                                     -- 就诊ID
    visit_type VARCHAR(20),                              -- 就诊类型
    order_no VARCHAR(50) NOT NULL,                       -- 申请单号
    order_date TIMESTAMPTZ,                              -- 申请日期
    order_dept_code VARCHAR(50),                         -- 申请科室
    order_doctor_id BIGINT,                              -- 申请医生
    exam_class VARCHAR(50),                              -- 检查类别(CT/MRI/X光等)
    exam_part VARCHAR(100),                              -- 检查部位
    exam_name VARCHAR(100),                              -- 检查名称
    exam_purpose TEXT,                                   -- 检查目的
    org_code VARCHAR(50),                                -- 机构编码
    order_status VARCHAR(20),                            -- 申请状态
    source_system VARCHAR(50) NOT NULL,                  -- 来源系统
    source_order_id VARCHAR(64),                         -- 源系统申请ID
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_exam_order_patient ON cdr_exam_order(patient_id);
CREATE INDEX idx_exam_order_date ON cdr_exam_order(order_date);

COMMENT ON TABLE cdr_exam_order IS '检查申请表';
```

#### 3.3.5 检查报告表 (cdr_exam_report)

```sql
CREATE TABLE cdr_exam_report (
    report_id BIGSERIAL PRIMARY KEY,                     -- 报告ID
    order_id BIGINT NOT NULL,                            -- 申请ID
    patient_id BIGINT NOT NULL,                          -- 患者ID
    report_no VARCHAR(50) NOT NULL,                      -- 报告编号
    report_date TIMESTAMPTZ,                             -- 报告日期
    exam_class VARCHAR(50),                              -- 检查类别
    exam_part VARCHAR(100),                              -- 检查部位
    exam_name VARCHAR(100),                              -- 检查名称
    exam_findings TEXT,                                  -- 检查所见
    diagnosis_opinion TEXT,                              -- 诊断意见
    reporter_id BIGINT,                                  -- 报告人
    reviewer_id BIGINT,                                  -- 审核人
    review_time TIMESTAMPTZ,                             -- 审核时间
    report_status VARCHAR(20),                           -- 报告状态
    org_code VARCHAR(50),                                -- 机构编码
    image_url VARCHAR(500),                              -- 影像链接
    source_system VARCHAR(50) NOT NULL,                  -- 来源系统
    source_report_id VARCHAR(64),                        -- 源系统报告ID
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_exam_report_order ON cdr_exam_report(order_id);
CREATE INDEX idx_exam_report_patient ON cdr_exam_report(patient_id);
CREATE INDEX idx_exam_report_date ON cdr_exam_report(report_date);

COMMENT ON TABLE cdr_exam_report IS '检查报告表';
```

### 3.4 体征监测域

#### 3.4.1 生命体征记录表 (cdr_vital_sign)

```sql
CREATE TABLE cdr_vital_sign (
    sign_id BIGSERIAL PRIMARY KEY,                       -- 体征ID
    patient_id BIGINT NOT NULL,                          -- 患者ID
    visit_id BIGINT,                                     -- 就诊ID
    visit_type VARCHAR(20),                              -- 就诊类型
    measure_time TIMESTAMPTZ NOT NULL,                   -- 测量时间
    temperature DECIMAL(4,1),                            -- 体温(℃)
    pulse INT,                                           -- 脉搏(次/分)
    respiration INT,                                     -- 呼吸(次/分)
    systolic_bp INT,                                     -- 收缩压(mmHg)
    diastolic_bp INT,                                    -- 舒张压(mmHg)
    blood_oxygen INT,                                    -- 血氧饱和度(%)
    height DECIMAL(5,1),                                 -- 身高(cm)
    weight DECIMAL(5,2),                                 -- 体重(kg)
    bmi DECIMAL(4,2),                                    -- BMI
    pain_score INT,                                      -- 疼痛评分
    consciousness VARCHAR(20),                           -- 意识状态
    measure_nurse_id BIGINT,                             -- 测量护士
    org_code VARCHAR(50),                                -- 机构编码
    source_system VARCHAR(50) NOT NULL,                  -- 来源系统
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_vital_sign_patient ON cdr_vital_sign(patient_id);
CREATE INDEX idx_vital_sign_time ON cdr_vital_sign(measure_time);

COMMENT ON TABLE cdr_vital_sign IS '生命体征记录表';
```

### 3.5 扩展数据域（与健康管理系统关联）

#### 3.5.1 健康档案关联表 (cdr_health_profile_link)

```sql
CREATE TABLE cdr_health_profile_link (
    link_id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,                          -- CDR患者ID
    health_profile_id BIGINT NOT NULL,                   -- 健康管理系统档案ID
    link_type VARCHAR(20) NOT NULL,                      -- 关联类型(本人/家属)
    link_status VARCHAR(20) DEFAULT 'active',            -- 关联状态
    verified SMALLINT DEFAULT 0,                         -- 是否已验证
    verified_time TIMESTAMPTZ,                           -- 验证时间
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(patient_id, health_profile_id)
);

CREATE INDEX idx_health_link_patient ON cdr_health_profile_link(patient_id);
CREATE INDEX idx_health_link_profile ON cdr_health_profile_link(health_profile_id);

COMMENT ON TABLE cdr_health_profile_link IS '健康档案关联表';
```

#### 3.5.2 慢病管理档案表 (cdr_chronic_disease_profile)

```sql
CREATE TABLE cdr_chronic_disease_profile (
    profile_id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,                          -- 患者ID
    disease_code VARCHAR(20) NOT NULL,                   -- 疾病编码(ICD-10)
    disease_name VARCHAR(200) NOT NULL,                  -- 疾病名称
    confirm_date DATE,                                   -- 确诊日期
    disease_stage VARCHAR(50),                           -- 疾病分期
    disease_grade VARCHAR(50),                           -- 疾病分级
    risk_level VARCHAR(20),                              -- 风险等级(高/中/低)
    management_status VARCHAR(20),                       -- 管理状态(在管/失访/死亡)
    manage_doctor_id BIGINT,                             -- 管理医生
    manage_nurse_id BIGINT,                              -- 管理护士
    org_code VARCHAR(50),                                -- 管理机构
    first_visit_date DATE,                               -- 首次就诊日期
    latest_visit_date DATE,                              -- 最近就诊日期
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_chronic_patient ON cdr_chronic_disease_profile(patient_id);
CREATE INDEX idx_chronic_disease ON cdr_chronic_disease_profile(disease_code);

COMMENT ON TABLE cdr_chronic_disease_profile IS '慢病管理档案表';
```

#### 3.5.3 随访记录表 (cdr_followup_record)

```sql
CREATE TABLE cdr_followup_record (
    followup_id BIGSERIAL PRIMARY KEY,
    patient_id BIGINT NOT NULL,                          -- 患者ID
    chronic_profile_id BIGINT,                           -- 慢病档案ID
    followup_type VARCHAR(50) NOT NULL,                  -- 随访类型(门诊/电话/上门)
    followup_date DATE NOT NULL,                         -- 随访日期
    followup_doctor_id BIGINT,                           -- 随访医生
    followup_nurse_id BIGINT,                            -- 随访护士
    followup_content TEXT,                               -- 随访内容
    health_assessment TEXT,                              -- 健康评估
    medication_compliance VARCHAR(20),                   -- 用药依从性
    lifestyle_advice TEXT,                               -- 生活方式建议
    next_followup_date DATE,                             -- 下次随访日期
    org_code VARCHAR(50),                                -- 机构编码
    source_system VARCHAR(50) NOT NULL,                  -- 来源系统
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_followup_patient ON cdr_followup_record(patient_id);
CREATE INDEX idx_followup_date ON cdr_followup_record(followup_date);

COMMENT ON TABLE cdr_followup_record IS '随访记录表';
```

---

## 4. 表关系图

```
                    ┌─────────────────────┐
                    │ cdr_patient_master  │
                    │     (EMPI)          │
                    └──────────┬──────────┘
                               │
        ┌──────────────────────┼──────────────────────┐
        │                      │                      │
        ▼                      ▼                      ▼
┌───────────────┐    ┌─────────────────┐    ┌───────────────┐
│cdr_patient_   │    │ cdr_outpatient_ │    │cdr_inpatient_ │
│ identifier    │    │     visit       │    │    visit      │
└───────────────┘    └────────┬────────┘    └───────┬───────┘
                              │                      │
              ┌───────────────┼──────────────────────┤
              │               │                      │
              ▼               ▼                      ▼
     ┌─────────────┐  ┌───────────────┐    ┌───────────────┐
     │cdr_diagnosis│  │cdr_prescription│   │cdr_surgery_   │
     └─────────────┘  └───────┬───────┘    │    record     │
                              │            └───────────────┘
                              ▼
                     ┌─────────────────┐
                     │cdr_prescription_│
                     │      item       │
                     └─────────────────┘

        ┌─────────────────────────────────────────┐
        │            检查检验域                    │
        │                                         │
        │  cdr_lab_order ──▶ cdr_lab_report      │
        │                           │             │
        │                           ▼             │
        │                    cdr_lab_result      │
        │                                         │
        │  cdr_exam_order ──▶ cdr_exam_report    │
        │                                         │
        └─────────────────────────────────────────┘

        ┌─────────────────────────────────────────┐
        │          扩展数据域（健康管理关联）       │
        │                                         │
        │  cdr_health_profile_link               │
        │  cdr_chronic_disease_profile           │
        │  cdr_followup_record                   │
        │                                         │
        └─────────────────────────────────────────┘
```

---

## 5. 数据标准规范

### 5.1 编码标准

| 数据类型 | 推荐标准 | 说明 |
|----------|----------|------|
| 诊断编码 | ICD-10 | 国际疾病分类 |
| 手术编码 | ICD-9-CM-3 | 手术操作分类 |
| 药品编码 | 国家医保编码 / ATC | 药品分类编码 |
| 检验项目 | LOINC | 检验项目标准编码 |
| 科室编码 | 医院自定义 | 统一科室编码体系 |
| 人员编码 | 医院工号 | 统一人员编码体系 |

### 5.2 数据质量要求

| 维度 | 要求 |
|------|------|
| 完整性 | 必填字段完整率 ≥ 95% |
| 准确性 | 数据准确率 ≥ 98% |
| 一致性 | 跨系统数据一致性 ≥ 95% |
| 及时性 | 数据同步延迟 ≤ 5分钟 |
| 唯一性 | EMPI 唯一，无重复患者 |

---

## 6. 数据同步策略

### 6.1 同步方式

| 场景 | 同步方式 | 说明 |
|------|----------|------|
| 实时数据 | CDC (Change Data Capture) | 就诊、诊断、处方等 |
| 准实时数据 | 消息队列 | 检验报告、检查报告 |
| 批量数据 | 定时任务 | 历史数据迁移、统计汇总 |

### 6.2 数据同步流程

```
┌──────────┐    ┌──────────┐    ┌──────────┐    ┌──────────┐
│  HIS     │    │  LIS     │    │  PACS    │    │  EMR     │
└────┬─────┘    └────┬─────┘    └────┬─────┘    └────┬─────┘
     │               │               │               │
     └───────────────┴───────────────┴───────────────┘
                           │
                           ▼
                    ┌──────────────┐
                    │  数据采集层   │
                    │ (ETL/CDC)    │
                    └──────┬───────┘
                           │
                           ▼
                    ┌──────────────┐
                    │  数据清洗层   │
                    │ (标准化转换)  │
                    └──────┬───────┘
                           │
                           ▼
                    ┌──────────────┐
                    │     CDR      │
                    │  (PostgreSQL)│
                    └──────────────┘
```

---

*文档版本: v1.0*
*创建日期: 2026-02-24*
