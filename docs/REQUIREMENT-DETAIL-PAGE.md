# 明细页面功能及交互需求分析

## 文档信息

| 项目 | 内容 |
|------|------|
| 版本 | v1.0 |
| 创建日期 | 2026-02-25 |
| 分析师 | 需求分析师 |
| 状态 | 需求分析中 |

---

## 一、明细页面清单

### 1.1 患者相关明细

| 页面 | 路由 | 说明 |
|------|------|------|
| 患者详情 | `/patients/:id` | 患者基本信息、健康档案 |
| CDR 患者详情 | `/cdr/patients/:empi` | CDR 域患者完整信息 |

### 1.2 CDR 数据明细

| 页面 | 路由 | 说明 |
|------|------|------|
| 检验报告详情 | `/cdr/lab-report/:id` | 单次检验报告及结果 |
| 检验趋势分析 | `/cdr/lab-trend/:empi/:itemCode` | 某项指标的历次变化 |
| 检查报告详情 | `/cdr/exam-report/:id` | 影像/超声等检查报告 |
| 诊断记录详情 | `/cdr/diagnosis/:id` | 门诊/住院诊断记录 |
| 处方详情 | `/cdr/prescription/:id` | 处方药品明细 |

### 1.3 慢病管理明细

| 页面 | 路由 | 说明 |
|------|------|------|
| 慢病档案详情 | `/chronic/record/:id` | 慢病档案完整信息 |
| 随访记录详情 | `/chronic/followup/:id` | 单次随访详情 |

### 1.4 问卷相关明细

| 页面 | 路由 | 说明 |
|------|------|------|
| 问卷详情 | `/questionnaire/:id` | 问卷模板/答卷详情 |
| 问卷结果 | `/questionnaire/result/:id` | 问卷评估结果 |

---

## 二、患者详情页面

### 2.1 页面布局

```
┌─────────────────────────────────────────────────────────────┐
│  患者详情                                           [返回]   │
├─────────────────────────────────────────────────────────────┤
│  ┌─────────────┐  姓名: 张三                                 │
│  │   头像      │  性别: 男    年龄: 45岁                      │
│  │             │  身份证: 110101197801011234                 │
│  │             │  手机: 138****1234                          │
│  └─────────────┘  EMPI: EMP2023010001                        │
├─────────────────────────────────────────────────────────────┤
│  [基本信息] [健康档案] [检验记录] [检查记录] [诊断记录] [随访]  │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│                      (Tab 内容区域)                          │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

### 2.2 功能模块

#### 基本信息Tab
| 字段 | 类型 | 数据来源 |
|------|------|----------|
| 姓名 | String | Patient.name |
| 性别 | String | Patient.gender |
| 出生日期 | Date | Patient.birthDate |
| 身份证 | String | Patient.idCard |
| 手机号 | String | Patient.phone |
| 地址 | String | Patient.address |
| EMPI | String | Patient.empiId |

#### 健康档案Tab
| 内容 | 数据来源 |
|------|----------|
| 慢病档案列表 | ChronicDiseaseRecord[] |
| 标签列表 | PatientTag[] |
| 体检记录 | HealthExam[] |

#### 检验记录Tab
| 内容 | 数据来源 |
|------|----------|
| 检验报告列表 | CdrLabReport[] |
| 异常结果汇总 | CdrLabResult (abnormalFlag='H'/'L') |

### 2.3 数据获取

#### API 调用

```typescript
// 获取患者基本信息
GET /api/management/patients/{id}
Response: {
  id: number,
  patientNo: string,
  name: string,
  gender: string,
  birthDate: string,
  idCard: string,
  phone: string,
  address: string,
  empiId: string
}

// 获取 CDR 患者信息
GET /api/data/cdr/patients/{empi}
Response: {
  empi: string,
  name: string,
  gender: string,
  birthDate: string,
  // ... 其他 CDR 字段
}

// 获取检验报告列表
GET /api/data/cdr/lab-reports?empi={empi}&page=1&size=10
Response: {
  total: number,
  list: CdrLabReport[]
}

// 获取慢病档案列表
GET /api/management/chronic-records?patientId={id}
Response: ChronicDiseaseRecord[]
```

### 2.4 交互流程

```
1. 用户点击患者列表中的某一行
2. 路由跳转到 /patients/:id
3. 页面加载：
   - 并行请求：患者信息 + 统计数据
   - 默认加载第一个 Tab 数据
4. 用户切换 Tab：
   - 如果数据未加载，请求对应 API
   - 显示加载状态
   - 渲染数据
5. 用户点击子项（如检验报告）：
   - 路由跳转到检验报告详情
```

---

## 三、检验报告详情页面

### 3.1 页面布局

```
┌─────────────────────────────────────────────────────────────┐
│  检验报告详情                                     [返回]     │
├─────────────────────────────────────────────────────────────┤
│  报告编号: LAB2023010001                                     │
│  患者姓名: 张三    性别: 男    年龄: 45岁                     │
│  检验类型: 血常规                                            │
│  标本类型: 静脉血                                            │
│  采样时间: 2023-01-15 08:30                                  │
│  报告时间: 2023-01-15 10:30                                  │
│  检验机构: 北京协和医院检验科                                 │
├─────────────────────────────────────────────────────────────┤
│  检验结果                                                    │
│  ┌─────────┬────────┬────────┬──────────┬────────┐         │
│  │ 项目    │ 结果   │ 单位   │ 参考范围  │ 状态   │         │
│  ├─────────┼────────┼────────┼──────────┼────────┤         │
│  │ 白细胞  │ 8.5    │ 10^9/L │ 4.0-10.0 │ 正常   │         │
│  │ 红细胞  │ 3.8 ↓  │ 10^12/L│ 4.0-5.5  │ 偏低   │         │
│  │ 血红蛋白│ 125    │ g/L    │ 120-160  │ 正常   │         │
│  │ 血小板  │ 280    │ 10^9/L │ 100-300  │ 正常   │         │
│  └─────────┴────────┴────────┴──────────┴────────┘         │
├─────────────────────────────────────────────────────────────┤
│  [查看趋势]  [导出报告]  [打印]                               │
└─────────────────────────────────────────────────────────────┘
```

### 3.2 功能需求

| 功能 | 说明 |
|------|------|
| 显示报告基本信息 | 报告编号、患者信息、检验类型等 |
| 显示检验结果列表 | 项目、结果、单位、参考范围、异常标记 |
| 异常结果高亮 | 偏高(红色↑)、偏低(蓝色↓) |
| 趋势分析入口 | 点击项目名称查看历史趋势 |
| 导出/打印 | 支持导出 PDF、打印 |

### 3.3 数据获取

```typescript
// 获取检验报告详情
GET /api/data/cdr/lab-reports/{id}
Response: {
  id: number,
  reportId: string,
  reportNo: string,
  empi: string,
  patientName: string,
  gender: string,
  age: number,
  examType: string,
  specimenType: string,
  orderDate: string,
  reportDate: string,
  reportStatus: string,
  deptName: string,
  reporterName: string,
  reviewerName: string
}

// 获取检验结果列表
GET /api/data/cdr/lab-results?reportId={id}
Response: [
  {
    id: number,
    itemCode: string,
    itemName: string,
    resultValue: string,
    resultUnit: string,
    referenceRange: string,
    abnormalFlag: string, // 'N'-正常, 'H'-偏高, 'L'-偏低
    resultIndicator: string
  }
]
```

---

## 四、检验趋势分析页面

### 4.1 页面布局

```
┌─────────────────────────────────────────────────────────────┐
│  检验趋势分析 - 血糖                              [返回]     │
├─────────────────────────────────────────────────────────────┤
│  患者: 张三    指标: 血糖 (GLU)                              │
│  时间范围: [近3个月 ▼]  [2023-01-01] ~ [2023-03-31]          │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│    ↑                                                        │
│ 10 │                    ●                                   │
│  8 │         ●    ●         ●    参考上限 (7.0)             │
│  6 │    ●                   ●                               │
│  4 │────────────────────────────参考下限 (3.9)              │
│  2 │                                                        │
│    └──────────────────────────────────────→                 │
│      01-01  01-15  02-01  02-15  03-01  03-15               │
│                                                             │
├─────────────────────────────────────────────────────────────┤
│  历史记录                                                    │
│  ┌──────────┬────────┬────────┬────────┐                    │
│  │ 日期     │ 结果   │ 单位   │ 状态   │                    │
│  ├──────────┼────────┼────────┼────────┤                    │
│  │ 03-15    │ 6.8    │ mmol/L │ 正常   │                    │
│  │ 03-01    │ 7.2 ↑  │ mmol/L │ 偏高   │                    │
│  │ 02-15    │ 6.5    │ mmol/L │ 正常   │                    │
│  └──────────┴────────┴────────┴────────┘                    │
└─────────────────────────────────────────────────────────────┘
```

### 4.2 功能需求

| 功能 | 说明 |
|------|------|
| 趋势图表 | 折线图展示历次检验结果 |
| 参考范围线 | 显示正常范围上下限 |
| 时间筛选 | 支持选择时间范围 |
| 异常标记 | 图表上标记异常点 |
| 历史列表 | 表格展示历次结果 |

### 4.3 数据获取

```typescript
// 获取某项指标的历次结果
GET /api/data/cdr/lab-trend?empi={empi}&itemCode={itemCode}&startDate={start}&endDate={end}
Response: {
  itemCode: string,
  itemName: string,
  unit: string,
  referenceMin: number,
  referenceMax: number,
  data: [
    {
      date: string,
      value: number,
      abnormalFlag: string,
      reportId: number
    }
  ]
}
```

---

## 五、慢病档案详情页面

### 5.1 页面布局

```
┌─────────────────────────────────────────────────────────────┐
│  慢病档案详情                                     [返回]     │
├─────────────────────────────────────────────────────────────┤
│  患者: 张三    档案编号: CDR2023010001                       │
│  疾病类型: 2型糖尿病                                         │
│  诊断日期: 2020-05-15                                        │
│  诊断医院: 北京协和医院                                       │
│  病情程度: 中度                                               │
│  管理状态: 稳定                                               │
├─────────────────────────────────────────────────────────────┤
│  [基本信息] [随访记录] [用药情况] [检查检验] [健康评估]      │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│                      (Tab 内容区域)                          │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

### 5.2 功能模块

| Tab | 内容 |
|-----|------|
| 基本信息 | 疾病信息、诊断信息、管理计划 |
| 随访记录 | 随访列表、随访详情 |
| 用药情况 | 当前用药、历史用药 |
| 检查检验 | 相关检验报告、趋势分析 |
| 健康评估 | 风险评分、健康建议 |

### 5.3 数据获取

```typescript
// 获取慢病档案详情
GET /api/management/chronic-records/{id}
Response: {
  id: number,
  patientId: number,
  patientName: string,
  patientNo: string,
  diseaseName: string,
  diseaseCategory: string,
  diagnosisDate: string,
  diagnosisHospital: string,
  icdCode: string,
  severity: string,
  managementPlan: string,
  followUpFrequency: number,
  nextFollowUp: string,
  status: string,
  lastFollowUpDate: string,
  followUpCount: number,
  riskScore: number
}

// 获取随访记录
GET /api/management/follow-up-records?chronicRecordId={id}
Response: FollowUpRecord[]
```

---

## 六、数据获取规范

### 6.1 API 调用规范

| 规范 | 说明 |
|------|------|
| 认证 | 所有 API 需携带 Token |
| 分页 | 使用 page/size 参数 |
| 错误处理 | 统一返回 { code, message, data } |
| 加载状态 | 显示 Loading 动画 |

### 6.2 数据缓存策略

| 数据类型 | 缓存策略 |
|----------|----------|
| 患者基本信息 | 内存缓存 5 分钟 |
| 字典数据 | 本地存储，每日更新 |
| 检验报告 | 不缓存，实时请求 |
| 趋势数据 | 内存缓存 10 分钟 |

### 6.3 并行请求

```typescript
// 详情页面加载时并行请求
async function loadPatientDetail(id: string) {
  const [patient, chronicRecords, labReports] = await Promise.all([
    api.getPatient(id),
    api.getChronicRecords(id),
    api.getLabReports(id)
  ]);
  return { patient, chronicRecords, labReports };
}
```

---

## 七、交互规范

### 7.1 页面跳转

| 操作 | 跳转 |
|------|------|
| 点击患者行 | → 患者详情 |
| 点击检验报告 | → 检验报告详情 |
| 点击趋势按钮 | → 趋势分析 |
| 点击随访记录 | → 随访详情 |

### 7.2 返回操作

| 场景 | 操作 |
|------|------|
| 从详情返回列表 | 浏览器返回 / 面包屑 / 返回按钮 |
| 保持列表状态 | 使用 keep-alive 缓存列表页 |

### 7.3 加载状态

| 状态 | 显示 |
|------|------|
| 首次加载 | 全屏 Loading |
| Tab 切换 | 局部 Loading |
| 分页加载 | 底部 Loading |

---

## 八、待确认事项

| 序号 | 问题 | 需确认 |
|------|------|--------|
| 1 | 患者详情页面是否需要编辑功能 | 产品经理 |
| 2 | 检验趋势是否支持多项指标对比 | 产品经理 |
| 3 | 导出报告格式要求 (PDF/Word) | 产品经理 |
| 4 | 是否需要打印功能 | 产品经理 |
| 5 | 数据权限控制规则 | 架构师 |

---

*文档版本: v1.0*
*最后更新: 2026-02-25*
