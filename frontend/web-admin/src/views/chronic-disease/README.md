# 专病管理模块

## 概述

专病管理模块是一个基于 CDR（临床数据仓库）的慢性病管理系统，支持动态配置多种专病，提供患者识别、指标监测、随访管理和科研汇总等功能。

## 架构设计

```
┌─────────────────────────────────────────────────────────────────┐
│                        配置管理                                  │
│  - 专病基本信息（名称、代码、ICD范围、颜色、图标）                  │
│  - CDR 数据绑定（诊断ICD、检验项目）                              │
│  - 指标定义（代码、单位、参考范围、阈值告警）                       │
│  - 患者识别规则（主要ICD、检验标准）                              │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                        专病管理                                  │
│  - 统一专病列表                                                  │
│  - 专病详情页（患者统计、指标概览）                               │
│  - 患者明细页（指标趋势、病史记录、随访管理）                      │
│  - 科研汇总页（人群统计、指标分析、数据导出）                      │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                        CDR 数据层                                │
│  - 患者识别服务（基于ICD代码识别专病患者）                         │
│  - 指标计算服务（从检验结果计算专病指标）                          │
│  - 趋势聚合服务（历史数据趋势分析）                               │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                        CDR 核心数据                              │
│  CdrDiagnosis │ CdrLabReport │ CdrPrescription │ CdrExamReport  │
└─────────────────────────────────────────────────────────────────┘
```

## 目录结构

```
src/views/chronic-disease/
├── list/                      # 统一专病列表
│   └── index.vue
├── disease/
│   └── [code]/               # 动态专病详情页
│       └── index.vue
├── patient/
│   └── [empi]/               # 患者明细页
│       ├── index.vue         # 主页面
│       ├── IndicatorsTab.vue # 指标概览
│       ├── HistoryTab.vue    # 病史记录
│       ├── TrendsTab.vue     # 趋势分析
│       └── FollowUpForm.vue  # 随访表单
├── research/                  # 科研汇总页
│   └── index.vue
├── config/                    # 专病配置（旧）
│   └── index.vue
└── component-library/         # 组件库管理
    └── index.vue
```

## 路由配置

| 路由 | 组件 | 说明 |
|------|------|------|
| `/chronic-disease/list` | list/index.vue | 专病列表（菜单显示） |
| `/chronic-disease/:code` | disease/[code]/index.vue | 专病详情 |
| `/chronic-disease/patient/:empi` | patient/[empi]/index.vue | 患者明细 |
| `/chronic-disease/research` | research/index.vue | 科研汇总（菜单显示） |

## API 接口

### 配置管理 API (`/api/chronic-disease-configs`)

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/` | 获取配置列表 |
| GET | `/{id}` | 获取配置详情 |
| POST | `/` | 创建配置 |
| PUT | `/{id}` | 更新配置 |
| DELETE | `/{id}` | 删除配置 |
| GET | `/code/{code}` | 通过代码获取配置 |

### 患者管理 API (`/api/chronic-disease-patients`)

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/` | 获取患者列表 |
| GET | `/{empi}` | 获取患者详情 |
| GET | `/{empi}/indicators` | 获取当前指标 |
| GET | `/{empi}/indicators/{code}/history` | 获取指标历史 |
| POST | `/{empi}/trends/batch` | 批量获取指标趋势 |
| GET | `/{empi}/history` | 获取患者CDR历史 |
| GET | `/{empi}/follow-ups` | 获取随访列表 |
| POST | `/{empi}/follow-ups` | 创建随访记录 |
| PUT | `/{empi}/follow-ups/{id}` | 更新随访记录 |
| DELETE | `/{empi}/follow-ups/{id}` | 删除随访记录 |
| POST | `/scan` | 扫描新患者 |
| GET | `/statistics` | 获取统计数据 |

## 数据类型

### 专病配置 (ChronicDiseaseConfigV2)

```typescript
interface ChronicDiseaseConfigV2 {
  id: string
  name: string              // 专病名称
  code: string              // 专病代码
  description: string       // 描述
  icon: string              // 图标
  color: string             // 颜色
  cdrBindings: CdrDataBinding[]           // CDR绑定
  indicators: IndicatorDefinition[]       // 指标定义
  patientIdentification: PatientIdentificationRules  // 患者识别规则
  status: 'DRAFT' | 'PUBLISHED' | 'ARCHIVED'
  version: string
}
```

### 指标定义 (IndicatorDefinition)

```typescript
interface IndicatorDefinition {
  id: string
  name: string              // 指标名称
  code: string              // 指标代码
  dataSource: 'lab' | 'exam' | 'calculated'  // 数据来源
  labItemCode?: string      // 检验项目代码
  unit?: string             // 单位
  referenceRange: {         // 参考范围
    min?: number
    max?: number
  }
  thresholds?: Array<{      // 告警阈值
    level: 'warning' | 'critical'
    operator: '<' | '>' | '<=' | '>='
    value: number
    message: string
  }>
}
```

### 患者识别规则 (PatientIdentificationRules)

```typescript
interface PatientIdentificationRules {
  primaryIcdRanges: string[]  // 主要ICD范围
  labCriteria?: Array<{       // 次要检验标准
    itemCode: string
    operator: '>' | '<' | '>=' | '<='
    value: number
  }>
  minCriteriaCount: number    // 最少满足条件数
}
```

## 使用指南

### 创建新专病

1. 进入配置管理页面
2. 点击"新建专病配置"
3. 填写基本信息（名称、代码、图标、颜色）
4. 配置 CDR 绑定（ICD 代码范围）
5. 定义监测指标（名称、单位、参考范围、阈值）
6. 设置患者识别规则
7. 发布配置

### 患者管理

1. 系统根据 ICD 代码自动识别患者
2. 在专病详情页查看患者列表
3. 点击患者进入明细页
4. 查看指标趋势、病史记录
5. 创建随访记录

### 科研分析

1. 进入科研汇总页
2. 选择专病和时间范围
3. 查看人群统计、指标分析
4. 导出 CSV 数据

## 开发指南

### 添加新指标

1. 在专病配置中添加指标定义
2. 确保检验项目代码与 CDR 中的代码一致
3. 设置参考范围和告警阈值
4. 发布配置

### 自定义组件

专病模块支持自定义显示组件：

1. 在组件库中定义组件
2. 配置组件属性
3. 在专病配置中引用组件

## 注意事项

1. ICD 代码范围配置要准确，避免误识别
2. 指标阈值设置要合理，避免过多误报
3. 随访记录会影响患者的下次随访日期
4. 科研数据导出仅包含脱敏数据

## 版本历史

- **v2.0** - 重构为配置驱动架构，集成 CDR 数据
- **v1.0** - 初始版本，硬编码专病页面
