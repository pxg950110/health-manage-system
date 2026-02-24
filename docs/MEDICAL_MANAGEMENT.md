# 医疗管理模块开发文档

## 概述

本文档描述健康管理系统的医疗管理模块，面向医生、护士和运营人员，提供患者管理、慢病管理、术语管理和标签管理功能。

> **功能列表**: 详细的API功能列表请参考 [医疗管理模块功能列表](./MEDICAL_MANAGEMENT_FEATURES.md)

---

## 一、需求背景

### 1.1 目标用户

| 角色 | 主要职责 |
|------|----------|
| 医生 | 患者诊疗、慢病管理、健康评估 |
| 护士 | 患者随访、健康监测、护理记录 |
| 运营人员 | 数据统计、标签管理、系统配置 |

### 1.2 核心功能

1. **患者管理** - 患者档案、就诊记录、状态跟踪
2. **慢病管理** - 慢病档案、随访计划、监测数据
3. **术语管理** - 医学术语、标准编码（ICD/SNOMED CT）
4. **标签管理** - 患者标签、风险等级、分类标记

---

## 二、数据库设计

### 2.1 ER 关系图

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                              医疗管理数据模型                                 │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│  ┌──────────────┐     ┌──────────────────┐     ┌──────────────────┐        │
│  │  patients    │────<│ patient_visits   │     │  departments     │        │
│  │  (患者表)    │     │  (就诊记录)       │     │  (科室表)        │        │
│  └──────┬───────┘     └──────────────────┘     └──────────────────┘        │
│         │                                                                   │
│         │1:N                                                                │
│         ▼                                                                   │
│  ┌──────────────────┐     ┌──────────────────┐                             │
│  │chronic_disease   │────<│ follow_up_records │                             │
│  │  _records        │     │  (随访记录)       │                             │
│  │  (慢病档案)      │     └──────────────────┘                             │
│  └──────────────────┘                                                       │
│                                                                             │
│  ┌──────────────────┐     ┌──────────────────┐     ┌──────────────────┐    │
│  │ terminology_     │────<│  terminologies   │     │ terminology_     │    │
│  │  categories      │     │  (术语表)        │     │  categories      │    │
│  │  (术语分类)      │     └──────────────────┘     │  (术语分类)      │    │
│  └──────────────────┘                              └──────────────────┘    │
│                                                                             │
│  ┌──────────────────┐     ┌──────────────────┐     ┌──────────────────┐    │
│  │  tag_categories  │────<│      tags        │────<│   entity_tags    │    │
│  │  (标签分类)      │     │  (标签表)        │     │  (标签关联)      │    │
│  └──────────────────┘     └──────────────────┘     └──────────────────┘    │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

### 2.2 核心表结构

#### 患者表 (patients)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | SERIAL | 主键 |
| patient_no | VARCHAR(50) | 患者编号/病历号 |
| name | VARCHAR(100) | 姓名 |
| id_card | VARCHAR(18) | 身份证号 |
| gender | VARCHAR(10) | 性别 |
| birth_date | DATE | 出生日期 |
| phone | VARCHAR(20) | 手机号 |
| blood_type | VARCHAR(10) | 血型 |
| allergies | JSONB | 过敏史 |
| medical_history | JSONB | 既往病史 |
| family_history | JSONB | 家族病史 |
| primary_doctor_id | INTEGER | 主治医生ID |
| primary_nurse_id | INTEGER | 责任护士ID |
| department_id | INTEGER | 所属科室 |
| status | VARCHAR(20) | 状态 |
| risk_level | VARCHAR(20) | 风险等级 |
| tags | JSONB | 标签列表 |

#### 慢病档案表 (chronic_disease_records)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | SERIAL | 主键 |
| patient_id | INTEGER | 患者ID |
| disease_type_id | INTEGER | 疾病类型ID |
| diagnosis_date | DATE | 确诊日期 |
| icd_code | VARCHAR(20) | ICD编码 |
| severity | VARCHAR(20) | 严重程度 |
| stage | VARCHAR(50) | 分期 |
| management_plan | TEXT | 管理方案 |
| follow_up_frequency | INTEGER | 随访频率(天) |
| next_follow_up | DATE | 下次随访日期 |
| status | VARCHAR(20) | 状态 |

#### 随访记录表 (follow_up_records)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | SERIAL | 主键 |
| chronic_record_id | INTEGER | 慢病档案ID |
| patient_id | INTEGER | 患者ID |
| follow_up_type | VARCHAR(50) | 随访类型 |
| follow_up_date | TIMESTAMP | 随访日期 |
| symptoms | TEXT | 症状描述 |
| vital_signs | JSONB | 生命体征 |
| condition_assessment | VARCHAR(20) | 病情评估 |
| intervention | TEXT | 干预措施 |

#### 术语表 (terminologies)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | SERIAL | 主键 |
| category_id | INTEGER | 分类ID |
| code | VARCHAR(100) | 术语编码 |
| name | VARCHAR(200) | 术语名称 |
| english_name | VARCHAR(200) | 英文名称 |
| icd_code | VARCHAR(20) | ICD编码 |
| snomed_ct_id | VARCHAR(50) | SNOMED CT ID |
| loinc_code | VARCHAR(50) | LOINC编码 |
| definition | TEXT | 定义 |

#### 标签表 (tags)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | SERIAL | 主键 |
| category_id | INTEGER | 分类ID |
| code | VARCHAR(100) | 标签编码 |
| name | VARCHAR(100) | 标签名称 |
| color | VARCHAR(20) | 颜色 |
| applicable_to | JSONB | 适用范围 |
| is_system | BOOLEAN | 是否系统标签 |

### 2.3 初始数据

系统预置以下数据：

**术语分类**:
- 诊断术语
- 症状术语
- 检查术语
- 药物术语
- 手术术语
- 护理术语

**标签分类及标签**:
- 患者状态: 新患者、随访中、住院中、已出院
- 风险等级: 低风险、中风险、高风险、危重
- 慢病类型: 高血压、糖尿病、心脏病

**科室**:
- 内科、外科、心内科、内分泌科、呼吸内科、神经内科、全科、社区健康

---

## 三、后端服务

### 3.1 服务架构

```
health-management-service (端口: 8086)
├── controller/
│   ├── PatientController.java        # 患者管理接口
│   ├── ChronicDiseaseController.java # 慢病管理接口
│   └── TerminologyController.java    # 术语/标签接口
├── service/
│   ├── PatientService.java
│   └── impl/PatientServiceImpl.java
├── repository/
│   ├── PatientRepository.java
│   ├── ChronicDiseaseRecordRepository.java
│   ├── FollowUpRecordRepository.java
│   ├── TerminologyRepository.java
│   └── TagRepository.java
├── entity/
│   ├── Patient.java
│   ├── ChronicDiseaseRecord.java
│   ├── FollowUpRecord.java
│   ├── Terminology.java
│   ├── Tag.java
│   └── Department.java
└── dto/
    ├── PatientDTO.java
    ├── ChronicDiseaseDTO.java
    └── TagDTO.java
```

### 3.2 API 接口

#### 患者管理 API

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/management/patients` | 创建患者 |
| PUT | `/management/patients/{id}` | 更新患者 |
| GET | `/management/patients/{id}` | 获取患者详情 |
| GET | `/management/patients/search` | 搜索患者 |
| PATCH | `/management/patients/{id}/status` | 更新状态 |
| PATCH | `/management/patients/{id}/risk-level` | 更新风险等级 |
| POST | `/management/patients/{id}/tags` | 添加标签 |
| GET | `/management/patients/statistics` | 统计数据 |

#### 慢病管理 API

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/management/chronic` | 创建慢病档案 |
| GET | `/management/chronic/patient/{patientId}` | 获取患者慢病列表 |
| GET | `/management/chronic/follow-up/pending` | 待随访列表 |
| POST | `/management/chronic/{id}/follow-ups` | 创建随访记录 |

#### 术语标签 API

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/management/terminologies/search` | 搜索术语 |
| POST | `/management/terminologies` | 创建术语 |
| GET | `/management/tags/active` | 获取激活标签 |
| POST | `/management/tags` | 创建标签 |

---

## 四、前端页面

### 4.1 页面结构

```
frontend/src/views/
├── PatientManagement.vue      # 患者管理页面
├── ChronicManagement.vue      # 慢病管理页面
├── TerminologyManagement.vue  # 术语管理页面
└── TagManagement.vue          # 标签管理页面
```

### 4.2 路由配置

| 路径 | 页面 | 说明 |
|------|------|------|
| `/patient-management` | PatientManagement | 患者管理 |
| `/chronic-management` | ChronicManagement | 慢病管理 |
| `/terminology` | TerminologyManagement | 术语管理 |
| `/tag-management` | TagManagement | 标签管理 |

### 4.3 患者管理页面功能

- **统计卡片**: 患者总数、在院患者、住院患者、高风险患者
- **搜索筛选**: 姓名、病历号、手机号、状态、风险等级
- **患者列表**: 分页表格，显示基本信息、状态、风险等级、标签
- **操作功能**: 查看、编辑、慢病记录、随访、标签管理、归档
- **新增/编辑**: 弹窗表单，包含基本信息、联系方式、医疗信息

---

## 五、部署说明

### 5.1 数据库初始化

```bash
# 连接数据库
psql -h localhost -p 35432 -U postgres -d health_db

# 执行初始化脚本
\i services/database/medical_management.sql
```

### 5.2 后端服务启动

```bash
# 编译服务
cd services/health-management-service
mvn clean package -DskipTests

# 启动服务
java -jar target/health-management-service-1.0.0.jar
```

### 5.3 网关配置

已在 `health-gateway` 中添加路由配置：

```yaml
# 医疗管理服务路由
- id: health-management-service
  uri: lb://health-management-service
  predicates:
    - Path=/api/management/**
  filters:
    - StripPrefix=1
```

---

## 六、功能实现状态

### 6.1 已完成功能

| 模块 | 功能数量 | 完成率 |
|------|----------|--------|
| EMPI患者主索引 | 10 | 100% ✅ |
| 患者档案管理 | 16 | 100% ✅ |
| 慢病档案管理 | 6 | 100% ✅ |
| 随访管理 | 4 | 100% ✅ |
| 数据字典 | 46 | 100% ✅ |
| 标签管理 | 18 | 100% ✅ |
| 健康数据 | 24 | 100% ✅ |
| AI标签 | 11 | 100% ✅ |
| **总计** | **130** | **100%** ✅ |

详细功能列表请参考 [医疗管理模块功能列表](./MEDICAL_MANAGEMENT_FEATURES.md)

### 6.2 后续优化建议

1. **权限控制**: 基于角色的访问控制（RBAC）
2. **数据校验**: 前后端数据格式校验
3. **日志记录**: 操作日志、审计日志
4. **缓存优化**: 热点数据缓存
5. **消息通知**: 随访提醒、预警通知

---

## 七、文件清单

### 7.1 后端文件

```
services/health-management-service/
├── pom.xml
├── src/main/java/com/health/management/
│   ├── ManagementApplication.java
│   ├── controller/
│   │   ├── PatientController.java
│   │   ├── ChronicDiseaseController.java
│   │   └── TerminologyController.java
│   ├── service/
│   │   ├── PatientService.java
│   │   └── impl/PatientServiceImpl.java
│   ├── repository/
│   │   ├── PatientRepository.java
│   │   ├── ChronicDiseaseRecordRepository.java
│   │   ├── FollowUpRecordRepository.java
│   │   ├── TerminologyRepository.java
│   │   ├── TagRepository.java
│   │   └── DepartmentRepository.java
│   ├── entity/
│   │   ├── Patient.java
│   │   ├── ChronicDiseaseRecord.java
│   │   ├── FollowUpRecord.java
│   │   ├── Terminology.java
│   │   ├── Tag.java
│   │   └── Department.java
│   └── dto/
│       ├── CreatePatientRequest.java
│       ├── PatientDTO.java
│       ├── CreateChronicRecordRequest.java
│       ├── ChronicDiseaseDTO.java
│       └── TagDTO.java
└── src/main/resources/
    └── application.yaml
```

### 7.2 前端文件

```
frontend/src/
├── api/management.ts                    # API 接口
├── views/
│   ├── PatientManagement.vue            # 患者管理
│   ├── ChronicManagement.vue            # 慢病管理
│   ├── TerminologyManagement.vue        # 术语管理
│   └── TagManagement.vue                # 标签管理
├── router/index.ts                      # 路由配置 (已更新)
├── views/Layout.vue                     # 布局组件 (已更新菜单)
└── locales/
    ├── zh-CN.ts                         # 中文 (已更新)
    └── en-US.ts                         # 英文 (已更新)
```

### 7.3 数据库文件

```
services/database/
└── medical_management.sql               # 数据库初始化脚本
```

---

## 八、版本记录

| 版本 | 日期 | 说明 |
|------|------|------|
| v1.0.0 | 2026-02-14 | 初始版本，包含患者管理、慢病管理、术语管理、标签管理基础功能 |
| v1.1.0 | 2026-02-22 | 完成所有功能开发，新增功能列表文档，共计130个API接口 |

---

## 九、联系方式

如有问题，请联系开发团队。
