# CDR 数据模型文档

## 文档信息

| 项目 | 内容 |
|------|------|
| 文档名称 | CDR数据模型文档 |
| 版本 | V3.0 |
| 更新日期 | 2024年2月 |

---

## 1. 概述

### 1.1 CDR定义

CDR（Clinical Data Repository，临床数据仓库）是医疗机构的临床数据集中存储中心，整合来自HIS、LIS、PACS、EMR等多个业务系统的临床数据，为临床决策、科研分析、质量管理提供数据支撑。

### 1.2 设计原则

1. **以患者为中心**：建立EMPI主索引，统一患者身份识别
2. **数据标准化**：采用国际标准（ICD、LOINC、SNOMED CT）
3. **时序性**：保留数据的时间维度，支持历史追溯
4. **可扩展**：支持新数据类型的接入

---

## 2. 数据模型架构

### 2.1 分层架构

```
┌─────────────────────────────────────────────────────────┐
│                    应用层（Applications）                 │
│     患者管理 | 慢病管理 | 随访管理 | 统计分析 | AI分析    │
├─────────────────────────────────────────────────────────┤
│                    服务层（Services）                     │
│     数据访问服务 | 数据转换服务 | 数据质量服务            │
├─────────────────────────────────────────────────────────┤
│                    CDR核心层（Core）                      │
│  EMPI | 检验 | 检查 | 诊断 | 处方 | 手术 | 病案 | 护理   │
├─────────────────────────────────────────────────────────┤
│                    数据源层（Sources）                    │
│        HIS | LIS | PACS | EMR | 体检系统                 │
└─────────────────────────────────────────────────────────┘
```

### 2.2 数据域划分

| 数据域 | 说明 | 主要实体 |
|--------|------|----------|
| 患者域 | 患者基本信息 | Patient, EMPI |
| 诊疗域 | 门诊住院诊疗 | Visit, Diagnosis |
| 检验域 | 实验室检验 | LabOrder, LabReport, LabResult |
| 检查域 | 影像检查 | ExamOrder, ExamReport |
| 处方域 | 药品处方 | Prescription, PrescriptionItem |
| 手术域 | 手术麻醉 | Surgery, Anesthesia |
| 病案域 | 病案首页 | MedicalRecord |
| 护理域 | 护理记录 | NursingRecord |
| 费用域 | 费用明细 | Cost, Billing |

---

## 3. 核心实体模型

### 3.1 患者主索引（EMPI）

```
┌──────────────────────────────────────────────────┐
│                  cdr_patient_master               │
├──────────────────────────────────────────────────┤
│ id          │ BIGSERIAL │ 主键                   │
│ empi        │ VARCHAR(50) │ EMPI编号（唯一）      │
│ name        │ VARCHAR(100) │ 姓名                 │
│ gender      │ VARCHAR(10) │ 性别                  │
│ birth_date  │ DATE │ 出生日期                    │
│ id_card     │ VARCHAR(18) │ 身份证号              │
│ phone       │ VARCHAR(20) │ 手机号                │
│ address     │ TEXT │ 地址                        │
│ source_system│ VARCHAR(50) │ 来源系统             │
│ created_at  │ TIMESTAMP │ 创建时间               │
└──────────────────────────────────────────────────┘
```

### 3.2 检验数据模型

```
┌──────────────────────────────────────────────────┐
│                   cdr_lab_order                   │
├──────────────────────────────────────────────────┤
│ id          │ BIGSERIAL │ 主键                   │
│ empi        │ VARCHAR(50) │ EMPI编号              │
│ order_id    │ VARCHAR(50) │ 申请单号（唯一）      │
│ order_no    │ VARCHAR(50) │ 申请单流水号          │
│ order_date  │ TIMESTAMP │ 申请时间               │
│ exam_type   │ VARCHAR(50) │ 检验类型              │
│ specimen_type│ VARCHAR(50) │ 标本类型             │
│ dept_code   │ VARCHAR(20) │ 申请科室              │
│ doctor_name │ VARCHAR(50) │ 申请医生              │
│ status      │ VARCHAR(20) │ 状态                  │
└──────────────────────────────────────────────────┘
           │
           │ 1:N
           ▼
┌──────────────────────────────────────────────────┐
│                  cdr_lab_report                   │
├──────────────────────────────────────────────────┤
│ id          │ BIGSERIAL │ 主键                   │
│ empi        │ VARCHAR(50) │ EMPI编号              │
│ order_id    │ VARCHAR(50) │ 申请单号              │
│ report_id   │ VARCHAR(50) │ 报告ID（唯一）        │
│ report_no   │ VARCHAR(50) │ 报告编号              │
│ report_date │ TIMESTAMP │ 报告时间               │
│ report_status│ VARCHAR(20) │ 报告状态             │
│ reporter_name│ VARCHAR(50) │ 报告人               │
│ reviewer_name│ VARCHAR(50) │ 审核人               │
└──────────────────────────────────────────────────┘
           │
           │ 1:N
           ▼
┌──────────────────────────────────────────────────┐
│                  cdr_lab_result                   │
├──────────────────────────────────────────────────┤
│ id          │ BIGSERIAL │ 主键                   │
│ report_id   │ BIGINT │ 报告ID（外键）            │
│ item_code   │ VARCHAR(20) │ 项目代码              │
│ item_name   │ VARCHAR(100) │ 项目名称             │
│ result_value│ VARCHAR(100) │ 结果值               │
│ result_unit │ VARCHAR(20) │ 单位                  │
│ reference_range│ VARCHAR(50) │ 参考范围           │
│ abnormal_flag│ VARCHAR(5) │ 异常标志              │
└──────────────────────────────────────────────────┘
```

### 3.3 检查数据模型

```
┌──────────────────────────────────────────────────┐
│                  cdr_exam_order                   │
├──────────────────────────────────────────────────┤
│ id          │ BIGSERIAL │ 主键                   │
│ empi        │ VARCHAR(50) │ EMPI编号              │
│ order_id    │ VARCHAR(50) │ 申请单号（唯一）      │
│ order_no    │ VARCHAR(50) │ 申请单流水号          │
│ order_date  │ TIMESTAMP │ 申请时间               │
│ exam_type   │ VARCHAR(50) │ 检查类型（CT/MRI等）  │
│ exam_part   │ VARCHAR(50) │ 检查部位              │
│ dept_code   │ VARCHAR(20) │ 申请科室              │
│ doctor_name │ VARCHAR(50) │ 申请医生              │
│ status      │ VARCHAR(20) │ 状态                  │
└──────────────────────────────────────────────────┘
           │
           │ 1:1
           ▼
┌──────────────────────────────────────────────────┐
│                  cdr_exam_report                  │
├──────────────────────────────────────────────────┤
│ id          │ BIGSERIAL │ 主键                   │
│ empi        │ VARCHAR(50) │ EMPI编号              │
│ order_id    │ VARCHAR(50) │ 申请单号              │
│ exam_date   │ TIMESTAMP │ 检查时间               │
│ exam_type   │ VARCHAR(50) │ 检查类型              │
│ exam_part   │ VARCHAR(50) │ 检查部位              │
│ report_id   │ VARCHAR(50) │ 报告ID（唯一）        │
│ report_no   │ VARCHAR(50) │ 报告编号              │
│ report_date │ TIMESTAMP │ 报告时间               │
│ report_text │ TEXT │ 报告正文                   │
│ conclusion  │ TEXT │ 检查结论                   │
│ reporter_name│ VARCHAR(50) │ 报告人               │
│ reviewer_name│ VARCHAR(50) │ 审核人               │
│ image_urls  │ TEXT[] │ 影像URL列表              │
└──────────────────────────────────────────────────┘
```

### 3.4 处方数据模型

```
┌──────────────────────────────────────────────────┐
│                 cdr_prescription                  │
├──────────────────────────────────────────────────┤
│ id          │ BIGSERIAL │ 主键                   │
│ empi        │ VARCHAR(50) │ EMPI编号              │
│ prescription_id│ VARCHAR(50) │ 处方ID（唯一）     │
│ prescription_no│ VARCHAR(50) │ 处方编号           │
│ prescription_date│ TIMESTAMP │ 开方时间          │
│ dept_code   │ VARCHAR(20) │ 开方科室              │
│ dept_name   │ VARCHAR(100) │ 科室名称             │
│ doctor_id   │ VARCHAR(50) │ 医生ID                │
│ doctor_name │ VARCHAR(50) │ 医生姓名              │
│ total_amount│ DECIMAL(10,2) │ 总金额              │
│ status      │ VARCHAR(20) │ 状态                  │
└──────────────────────────────────────────────────┘
           │
           │ 1:N
           ▼
┌──────────────────────────────────────────────────┐
│              cdr_prescription_item                │
├──────────────────────────────────────────────────┤
│ id          │ BIGSERIAL │ 主键                   │
│ prescription_id│ BIGINT │ 处方ID（外键）         │
│ drug_code   │ VARCHAR(20) │ 药品代码              │
│ drug_name   │ VARCHAR(100) │ 药品名称             │
│ specification│ VARCHAR(50) │ 规格                 │
│ dosage      │ DECIMAL(10,2) │ 剂量               │
│ unit        │ VARCHAR(10) │ 单位                  │
│ frequency   │ VARCHAR(20) │ 用药频次              │
│ usage_method│ VARCHAR(20) │ 用法                  │
│ days        │ INTEGER │ 天数                    │
│ quantity    │ DECIMAL(10,2) │ 数量               │
│ price       │ DECIMAL(10,2) │ 单价               │
│ amount      │ DECIMAL(10,2) │ 金额               │
└──────────────────────────────────────────────────┘
```

### 3.5 诊断数据模型

```
┌──────────────────────────────────────────────────┐
│                  cdr_diagnosis                    │
├──────────────────────────────────────────────────┤
│ id          │ BIGSERIAL │ 主键                   │
│ empi        │ VARCHAR(50) │ EMPI编号              │
│ visit_id    │ VARCHAR(50) │ 就诊ID                │
│ visit_type  │ VARCHAR(20) │ 就诊类型（门诊/住院） │
│ visit_date  │ DATE │ 就诊日期                   │
│ dept_code   │ VARCHAR(20) │ 科室代码              │
│ dept_name   │ VARCHAR(100) │ 科室名称             │
│ doctor_id   │ VARCHAR(50) │ 医生ID                │
│ doctor_name │ VARCHAR(50) │ 医生姓名              │
│ diagnosis_type│ VARCHAR(20) │ 诊断类型            │
│ diagnosis_code│ VARCHAR(20) │ 诊断编码（ICD）     │
│ diagnosis_name│ VARCHAR(200) │ 诊断名称          │
│ diagnosis_date│ DATE │ 诊断日期                │
└──────────────────────────────────────────────────┘
```

### 3.6 手术数据模型

```
┌──────────────────────────────────────────────────┐
│                cdr_surgery_record                 │
├──────────────────────────────────────────────────┤
│ id          │ BIGSERIAL │ 主键                   │
│ empi        │ VARCHAR(50) │ EMPI编号              │
│ visit_id    │ VARCHAR(50) │ 就诊ID                │
│ surgery_no  │ VARCHAR(50) │ 手术编号              │
│ surgery_date│ TIMESTAMP │ 手术时间               │
│ surgery_name│ VARCHAR(200) │ 手术名称             │
│ surgery_code│ VARCHAR(20) │ 手术代码（ICD-9-CM）  │
│ surgery_type│ VARCHAR(50) │ 手术类型              │
│ surgery_level│ VARCHAR(20) │ 手术等级             │
│ incision_type│ VARCHAR(20) │ 切口类型             │
│ wound_healing│ VARCHAR(20) │ 伤口愈合等级         │
│ anesthesia_method│ VARCHAR(50) │ 麻醉方式        │
│ surgeon     │ VARCHAR(50) │ 术者                  │
│ anesthesia_doctor│ VARCHAR(50) │ 麻醉医师        │
│ surgery_duration│ INTEGER │ 手术时长（分钟）     │
│ intraoperative_blood_loss│ INTEGER │ 术中出血  │
│ preoperative_diagnosis│ TEXT │ 术前诊断          │
│ postoperative_diagnosis│ TEXT │ 术后诊断         │
│ surgery_findings│ TEXT │ 术中所见              │
│ surgery_process│ TEXT │ 手术过程               │
│ surgery_outcome│ VARCHAR(50) │ 手术结局          │
│ complication│ TEXT │ 并发症                   │
│ dept_code   │ VARCHAR(20) │ 科室代码              │
│ dept_name   │ VARCHAR(100) │ 科室名称             │
│ operating_room│ VARCHAR(50) │ 手术室              │
└──────────────────────────────────────────────────┘
```

### 3.7 病案首页数据模型

```
┌──────────────────────────────────────────────────┐
│               cdr_medical_record                  │
├──────────────────────────────────────────────────┤
│ id          │ BIGSERIAL │ 主键                   │
│ empi        │ VARCHAR(50) │ EMPI编号              │
│ visit_id    │ VARCHAR(50) │ 就诊ID                │
│ visit_type  │ VARCHAR(20) │ 就诊类型              │
│ record_no   │ VARCHAR(50) │ 病案号                │
│ admission_date│ TIMESTAMP │ 入院时间             │
│ discharge_date│ TIMESTAMP │ 出院时间             │
│ dept_code   │ VARCHAR(20) │ 科室代码              │
│ dept_name   │ VARCHAR(100) │ 科室名称             │
│ ward_name   │ VARCHAR(50) │ 病区名称              │
│ bed_no      │ VARCHAR(20) │ 床号                  │
│ attending_doctor│ VARCHAR(50) │ 主治医师         │
│ chief_doctor│ VARCHAR(50) │ 主任医师              │
│ admission_diagnosis│ TEXT │ 入院诊断             │
│ discharge_diagnosis│ TEXT │ 出院诊断             │
│ discharge_diagnosis_icd│ TEXT │ 出院诊断ICD      │
│ chief_complaint│ TEXT │ 主诉                   │
│ present_illness│ TEXT │ 现病史                 │
│ past_history│ TEXT │ 既往史                   │
│ personal_history│ TEXT │ 个人史                │
│ family_history│ TEXT │ 家族史                  │
│ physical_exam│ TEXT │ 体格检查                │
│ auxiliary_exam│ TEXT │ 辅助检查               │
│ treatment_summary│ TEXT │ 治疗经过              │
│ discharge_instruction│ TEXT │ 出院医嘱           │
│ discharge_condition│ VARCHAR(50) │ 出院情况      │
│ total_cost  │ DECIMAL(12,2) │ 总费用              │
│ record_status│ VARCHAR(20) │ 病案状态             │
│ quality_score│ INTEGER │ 质控评分               │
└──────────────────────────────────────────────────┘
```

---

## 4. 费用数据模型

### 4.1 费用明细

```
┌──────────────────────────────────────────────────┐
│                    cdr_cost                       │
├──────────────────────────────────────────────────┤
│ id          │ BIGSERIAL │ 主键                   │
│ empi        │ VARCHAR(50) │ EMPI编号              │
│ visit_id    │ VARCHAR(50) │ 就诊ID                │
│ visit_type  │ VARCHAR(20) │ 就诊类型              │
│ cost_date   │ TIMESTAMP │ 费用发生时间           │
│ item_code   │ VARCHAR(20) │ 项目代码              │
│ item_name   │ VARCHAR(200) │ 项目名称             │
│ item_class  │ VARCHAR(50) │ 项目分类              │
│ price       │ DECIMAL(10,4) │ 单价               │
│ quantity    │ DECIMAL(10,2) │ 数量               │
│ unit        │ VARCHAR(10) │ 单位                  │
│ amount      │ DECIMAL(10,2) │ 金额               │
│ dept_code   │ VARCHAR(20) │ 科室代码              │
│ dept_name   │ VARCHAR(100) │ 科室名称             │
│ doctor_name │ VARCHAR(50) │ 医生姓名              │
│ pay_type    │ VARCHAR(20) │ 支付类型              │
│ created_at  │ TIMESTAMP │ 创建时间               │
└──────────────────────────────────────────────────┘
```

---

## 5. 数据字典

### 5.1 性别代码

| 代码 | 名称 |
|------|------|
| M | 男性 |
| F | 女性 |
| U | 未知 |

### 5.2 就诊类型

| 代码 | 名称 |
|------|------|
| 1 | 门诊 |
| 2 | 住院 |
| 3 | 急诊 |

### 5.3 诊断类型

| 代码 | 名称 |
|------|------|
| 1 | 主诊断 |
| 2 | 副诊断 |
| 3 | 并发症诊断 |
| 4 | 伴随诊断 |

### 5.4 检验状态

| 代码 | 名称 |
|------|------|
| 10 | 已申请 |
| 20 | 已采样 |
| 30 | 检验中 |
| 40 | 已报告 |
| 50 | 已审核 |

### 5.5 处方状态

| 代码 | 名称 |
|------|------|
| 10 | 已开立 |
| 20 | 已收费 |
| 30 | 已发药 |
| 40 | 已执行 |
| 50 | 已退费 |

---

## 6. 索引设计

### 6.1 索引策略

| 表名 | 索引名 | 索引字段 | 类型 |
|------|--------|----------|------|
| cdr_patient_master | idx_empi | empi | UNIQUE |
| cdr_lab_order | idx_order_empi | empi | BTREE |
| cdr_lab_order | idx_order_date | order_date | BTREE |
| cdr_lab_result | idx_result_report | report_id | BTREE |
| cdr_diagnosis | idx_diag_empi | empi | BTREE |
| cdr_diagnosis | idx_diag_date | diagnosis_date | BTREE |

---

## 7. 数据同步

### 7.1 同步策略

| 数据源 | 同步方式 | 频率 | 接口类型 |
|--------|----------|------|----------|
| HIS | 增量同步 | 实时 | WebService |
| LIS | 增量同步 | 实时 | REST API |
| PACS | 增量同步 | 实时 | REST API |
| EMR | 全量+增量 | 每日 | 数据库直连 |

### 7.2 数据质量

1. **完整性检查**：必填字段非空校验
2. **一致性检查**：关联数据完整性
3. **准确性检查**：数据格式、范围校验
4. **时效性检查**：数据更新时间监控

---

## 8. 安全与隐私

### 8.1 数据脱敏

| 字段 | 脱敏规则 |
|------|----------|
| 姓名 | 张** |
| 身份证 | 310***********1234 |
| 手机号 | 138****8000 |
| 地址 | 上海市**区**路**号 |

### 8.2 访问控制

- 基于角色的数据访问控制
- 敏感操作审计日志
- 数据导出审批流程

---

*文档结束*
