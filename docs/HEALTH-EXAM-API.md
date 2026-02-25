# 体检数据 API 设计

## 概述

体检数据模块提供体检记录的查询、详情展示和数据分析功能。

---

## 一、数据模型

### 1.1 体检主表 (health_exams)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键 |
| exam_no | String | 体检编号 |
| patient_id | Long | 患者ID |
| empi | String | EMPI |
| exam_type | String | 体检类型 |
| exam_date | Date | 体检日期 |
| exam_org | String | 体检机构 |
| examiner | String | 检查医生 |
| status | String | 状态 |
| total_score | Decimal | 综合评分 |
| health_assessment | String | 健康评估 |
| suggestions | String | 建议 |

### 1.2 检验结果表 (health_exam_lab_results)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键 |
| exam_id | Long | 体检ID |
| lab_category | String | 检验分类 |
| lab_item_name | String | 项目名称 |
| lab_item_code | String | 项目编码 |
| result_value | Decimal | 结果值 |
| result_unit | String | 单位 |
| reference_min | Decimal | 参考下限 |
| reference_max | Decimal | 参考上限 |
| is_abnormal | Boolean | 是否异常 |
| abnormal_flag | String | 异常标志 (H/L/N) |

### 1.3 检查结果表 (health_exam_exam_results)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键 |
| exam_id | Long | 体检ID |
| exam_category | String | 检查分类 |
| exam_item_name | String | 项目名称 |
| exam_item_code | String | 项目编码 |
| result_value | String | 结果描述 |
| is_abnormal | Boolean | 是否异常 |
| examiner_comment | String | 检查意见 |

---

## 二、API 接口

### 2.1 体检列表

```typescript
GET /api/management/health-exams

// 请求参数
interface HealthExamListParams {
  patientId?: number    // 患者ID
  empi?: string         // EMPI
  examType?: string     // 体检类型
  startDate?: string    // 开始日期
  endDate?: string      // 结束日期
  page?: number         // 页码
  size?: number         // 每页数量
}

// 响应
interface HealthExamListResult {
  total: number
  list: HealthExam[]
}

interface HealthExam {
  id: number
  examNo: string
  patientId: number
  patientName: string
  empi: string
  examType: string
  examDate: string
  examOrg: string
  status: string
  totalScore: number
  abnormalCount: number  // 异常项数
}
```

### 2.2 体检详情

```typescript
GET /api/management/health-exams/{id}

// 响应
interface HealthExamDetail {
  id: number
  examNo: string
  patientId: number
  patientName: string
  empi: string
  examType: string
  examDate: string
  examOrg: string
  examiner: string
  status: string
  totalScore: number
  healthAssessment: string
  suggestions: string
  labResults: LabResult[]      // 检验结果
  examResults: ExamResult[]    // 检查结果
}

interface LabResult {
  id: number
  labCategory: string
  labItemName: string
  labItemCode: string
  resultValue: number
  resultUnit: string
  referenceMin: number
  referenceMax: number
  referenceRange: string
  isAbnormal: boolean
  abnormalFlag: string
}

interface ExamResult {
  id: number
  examCategory: string
  examItemName: string
  examItemCode: string
  resultValue: string
  isAbnormal: boolean
  examinerComment: string
}
```

### 2.3 检验结果趋势

```typescript
GET /api/management/health-exams/lab-trend

// 请求参数
interface LabTrendParams {
  patientId?: number
  empi?: string
  itemCode: string      // 检验项目编码
  startDate?: string
  endDate?: string
}

// 响应
interface LabTrendResult {
  itemCode: string
  itemName: string
  unit: string
  referenceMin: number
  referenceMax: number
  data: LabTrendDataPoint[]
}

interface LabTrendDataPoint {
  examId: number
  examDate: string
  resultValue: number
  isAbnormal: boolean
  abnormalFlag: string
}
```

### 2.4 体检统计

```typescript
GET /api/management/health-exams/statistics

// 请求参数
interface ExamStatsParams {
  patientId?: number
  empi?: string
}

// 响应
interface ExamStatistics {
  totalExams: number          // 总体检次数
  latestExamDate: string      // 最近体检日期
  avgScore: number            // 平均评分
  abnormalItems: AbnormalItem[] // 异常项目汇总
  examTypeDistribution: {     // 体检类型分布
    type: string
    count: number
  }[]
}

interface AbnormalItem {
  itemName: string
  category: string
  abnormalCount: number
  latestValue: string
  trend: 'up' | 'down' | 'stable'
}
```

---

## 三、页面设计

### 3.1 体检记录列表

```
┌─────────────────────────────────────────────────────────────┐
│ 体检记录                                     [筛选] [导出]  │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│  ┌────────────────────────────────────────────────────────┐│
│  │ 体检编号: EXAM2024010001                               ││
│  │ 体检日期: 2024-01-15    类型: 常规体检                  ││
│  │ 体检机构: 北京协和医院体检中心                          ││
│  │ 综合评分: 85.5分    异常项: 0项                         ││
│  │                                          [查看详情]    ││
│  └────────────────────────────────────────────────────────┘│
│                                                             │
│  ┌────────────────────────────────────────────────────────┐│
│  │ 体检编号: EXAM2024020001                               ││
│  │ 体检日期: 2024-02-20    类型: 年度体检                  ││
│  │ 体检机构: 北京协和医院体检中心                          ││
│  │ 综合评分: 83.0分    异常项: 1项 ⚠️                      ││
│  │                                          [查看详情]    ││
│  └────────────────────────────────────────────────────────┘│
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

### 3.2 体检详情页面

```
┌─────────────────────────────────────────────────────────────┐
│ 体检详情 - EXAM2024010001                         [返回]    │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│  基本信息                                                   │
│  ┌────────────────────────────────────────────────────────┐│
│  │ 体检日期: 2024-01-15                                   ││
│  │ 体检类型: 常规体检                                     ││
│  │ 体检机构: 北京协和医院体检中心                         ││
│  │ 检查医生: 张医生                                       ││
│  │ 综合评分: 85.5分                                       ││
│  └────────────────────────────────────────────────────────┘│
│                                                             │
│  健康评估                                                   │
│  ┌────────────────────────────────────────────────────────┐│
│  │ 整体健康状况良好，部分指标需关注                       ││
│  │                                                        ││
│  │ 建议：                                                 ││
│  │ 1. 建议适当控制饮食，增加运动量                        ││
│  └────────────────────────────────────────────────────────┘│
│                                                             │
│  [检验结果] [检查结果] [趋势分析]                           │
├─────────────────────────────────────────────────────────────┤
│  检验结果 (10项)                                            │
│  ┌──────────┬────────┬────────┬────────────┬────────┐      │
│  │ 项目     │ 结果   │ 单位   │ 参考范围   │ 状态   │      │
│  ├──────────┼────────┼────────┼────────────┼────────┤      │
│  │ 白细胞   │ 6.8    │ 10^9/L │ 4.0-10.0   │ 🟢正常 │      │
│  │ 红细胞   │ 4.5    │10^12/L │ 4.0-5.5    │ 🟢正常 │      │
│  │ 血红蛋白 │ 145    │ g/L    │ 120-160    │ 🟢正常 │      │
│  │ 血糖     │ 5.8    │ mmol/L │ 3.9-6.1    │ 🟢正常 │      │
│  └──────────┴────────┴────────┴────────────┴────────┘      │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

---

## 四、数据统计

### 当前数据量

| 表 | 记录数 |
|------|--------|
| health_exams | 10 |
| health_exam_lab_results | 53 |
| health_exam_exam_results | 34 |

### 检验分类

| 分类 | 项目数 |
|------|--------|
| 血常规 | 4 |
| 生化 | 8 |
| 肝功能 | 3 |

### 检查分类

| 分类 | 项目数 |
|------|--------|
| 腹部超声 | 3 |
| 泌尿系超声 | 1 |
| 心电图 | 1 |
| 胸部X光 | 1 |

---

## 五、后续扩展

1. **体检报告生成** - PDF 导出
2. **体检预约** - 在线预约体检
3. **体检提醒** - 定期体检提醒
4. **健康趋势** - 多年体检数据对比

---

*文档版本: v1.0*
*创建日期: 2026-02-26*
