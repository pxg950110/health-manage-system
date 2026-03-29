# 专病管理重新设计方案

## 背景

当前专病管理模块存在两个独立目录 `special-disease/` 和 `chronic-disease/`，功能重叠、路由混乱、部分页面空白。需要统一目录结构、重新设计UI，合并为一个清晰的模块。

## 目标

1. 合并 `special-disease/` 和 `chronic-disease/` 到统一的 `special-disease/` 目录
2. 重新设计UI，提升用户体验
3. 通用组件复用，消灭12种专病的重复代码
4. 修复路由注册问题

## 目录结构

```
views/special-disease/
├── index.vue                           # 总览仪表盘
├── records/
│   ├── index.vue                        # 档案列表
│   └── [id].vue                          # 档案详情
├── types/
│   └── index.vue                         # 类型配置
├── disease/
│   └── [code]/
│       ├── index.vue                     # 病种总览（通用）
│       ├── components/
│       │   ├── DiseaseOverview.vue       # 病种概览统计
│       │   ├── PatientList.vue           # 患者列表
│       │   ├── IndicatorMonitor.vue      # 指标监测+图表
│       │   ├── AssessmentManager.vue     # 评估管理
│       │   └── FollowUpPlan.vue          # 随访计划
│       └── config.ts                     # 病种专属配置
├── components/
│   ├── StatsCards.vue                    # 统计卡片
│   ├── DiseaseTypeGrid.vue              # 病种网格入口
│   ├── IndicatorTrendChart.vue          # 指标趋势图（ECharts）
│   ├── RiskBadge.vue                    # 风险等级徽章
│   └── AssessmentTimeline.vue           # 评估时间线
└── composables/
    ├── useSpecialDisease.ts              # 公共逻辑
    └── diseaseConfigs.ts                # 所有病种配置汇总
```

## 路由

```
/special-disease             → index.vue（总览仪表盘）
/special-disease/records     → records/index.vue（档案列表）
/special-disease/records/:id → records/[id].vue（档案详情）
/special-disease/types      → types/index.vue（类型配置）
/special-disease/disease/:code → disease/[code]/index.vue（病种详情）
```

旧路由 `/chronic-disease/*` 全部重定向到 `/special-disease/*` 对应路径。

## 页面设计

### 1. 总览仪表盘 (`/special-disease`)

**布局：**

```
┌─────────────────────────────────────────────────┐
│  PageHeader: 专病管理中心  [+ 新建档案] [类型配置] │
├─────────┬──────────┬──────────┬──────────────────┤
│ 总档案数 │ 活跃管理中 │ 高危患者  │ 待随访          │
├─────────┴──────────┴──────────┴──────────────────┤
│  病种入口网格（5个卡片，2行展示）                    │
│  每个卡片：图标 + 病种名 + 患者数 + 点击进入详情    │
├───────────────────────────────────────────────────┤
│  最近评估动态（时间线，最新5条）                      │
├───────────────────────────────────────────────────┤
│  风险预警摘要                                       │
│  🔴 高危未随访  🟡 指标异常  🟠 即将到期             │
└───────────────────────────────────────────────────┘
```

**数据来源：**
- 统计卡片：`specialDiseaseApi.getStatistics()`
- 病种列表：`specialDiseaseTypeApi.getTypes()`
- 评估动态：`specialDiseaseAssessmentApi.getRecent()`
- 风险预警：`specialDiseaseApi.getRiskAlerts()`

### 2. 档案列表 (`/special-disease/records`)

**布局：**

```
┌─────────────────────────────────────────────────┐
│  筛选栏: [搜索患者] [病种▼] [风险▼] [状态▼] [搜索] │
├───────────────────────────────────────────────────┤
│  表格列：                                          │
│  患者信息 │ 病种标签 │ 确诊日期 │ 严重度 │ 风险等级  │
│  下次随访 │ 最近指标 │ 操作                     │
│                                                   │
│  改进：新增「最近指标」列，展示最近异常指标 mini 标签  │
│  随访超期行红色高亮                                  │
├───────────────────────────────────────────────────┤
│  分页器                                            │
└───────────────────────────────────────────────────┘
```

**数据来源：** `specialDiseaseApi.getRecords()`

### 3. 档案详情 (`/special-disease/records/:id`)

**布局：**

```
┌───────────────────────────────────────────────────┐
│ [← 返回] [编辑] [新增评估] [记录指标]               │
├───────────────────────────────────────────────────┤
│  档案头部卡片                                      │
│  [疾病图标] 2型糖尿病 │中度│ ⚠高危                  │
│  患者：张三 (P20240001)                             │
│  确诊：2024-03-15  诊断医院：XX医院                │
│  ┌────────┐ ┌────────┐ ┌────────┐               │
│  │评分 72  │ │下次随访  │ │频率 30天│               │
│  └────────┘ └────────┘ └────────┘               │
├───────────────────────────┬────────────────────────┤
│  Tab: 基本信息│评估│指标│随访   │ 侧边栏              │
│                            │                      │
│  【指标监测Tab】            │ 管理指南              │
│  ┌─────────┬─────────┐  │                      │
│  │指标趋势图 │ 指标趋势图 │  │ 快捷操作              │
│  │(折线+区间)│(折线+区间)│  │ [新增评估]            │
│  └─────────┴─────────┘  │ [记录指标]            │
│  ⚠ 异常指标预警条         │ [新增随访]            │
│  指标记录表格             │ [导出档案]            │
│                            │                      │
│                            │ 状态更新              │
│                            │ [▼ 活动期]            │
└───────────────────────────┴────────────────────────┘
```

**指标监测Tab改进：**
- ECharts折线图 + 目标区间阴影带
- 异常指标独立高亮预警区
- 指标记录表格增加异常标记

**数据来源：**
- 档案信息：`specialDiseaseApi.getRecord(id)`
- 病种类型：`specialDiseaseTypeApi.getType(typeId)`
- 评估记录：`specialDiseaseAssessmentApi.getAssessments(id)`
- 指标记录：`specialDiseaseIndicatorApi.getIndicators(id)`

### 4. 病种详情 (`/special-disease/disease/:code`)

**通用组件 + 病种配置驱动：**

```
┌─────────────────────────────────────────────────┐
│ [← 返回]  2型糖尿病管理                    [配置]  │
├─────────────────────────────────────────────────┤
│ Tab: [概览] [患者列表] [指标监测] [评估管理] [随访计划] │
├─────────────────────────────────────────────────┤
│  【概览】统计概览 + 核心指标趋势图 + 近期预警        │
│  【患者列表】搜索筛选 + 患者表格                     │
│  【指标监测】指标选择器 + 趋势图 + 异常汇总          │
│  【评估管理】新增评估 + 评估时间线                    │
│  【随访计划】随访计划表 + 待随访列表                  │
└─────────────────────────────────────────────────┘
```

**病种配置文件 `config.ts` 示例：**

```typescript
export const diabetesConfig = {
  code: 'DIABETES',
  name: '2型糖尿病',
  color: '#E74C3C',
  gradient: 'linear-gradient(135deg, #E74C3C 0%, #C0392B 100%)',
  emoji: '🩺',
  coreIndicators: [
    { code: 'FBG', name: '空腹血糖', unit: 'mmol/L', normalRange: '3.9-6.1', targetRange: '4.4-7.0', frequency: 'daily' },
    { code: 'HBA1C', name: '糖化血红蛋白', unit: '%', normalRange: '4.0-6.0', targetRange: '<7.0', frequency: 'monthly' },
    { code: 'PBG', name: '餐后血糖', unit: 'mmol/L', normalRange: '3.9-7.8', targetRange: '<10.0', frequency: 'daily' },
    { code: 'BMI', name: '体质指数', unit: 'kg/m²', normalRange: '18.5-24.0', targetRange: '18.5-24.0', frequency: 'monthly' },
  ],
  assessmentTemplates: [
    { code: 'DIABETES_RISK', name: '糖尿病风险评估', type: 'scale' },
  ],
  riskRules: [
    { indicator: 'HBA1C', operator: '>', value: 9.0, level: 'very_high' },
    { indicator: 'HBA1C', operator: '>', value: 7.0, level: 'high' },
  ],
}
```

### 5. 类型配置 (`/special-disease/types`)

保留现有 `special-disease/types/index.vue` 设计，增强：
- 预置类型卡片增加「已配置患者数」
- 指标配置增加「频率」字段
- 评估配置增加评分规则（自动计算风险等级）

## 病种配置汇总 (`diseaseConfigs.ts`)

将5种预置专病（糖尿病/高血压/冠心病/脑卒中/慢阻肺）的配置集中管理，替代 `chronic-disease/components/` 下的12个独立目录。

## 删除清单

- `views/chronic-disease/` 整个目录
- `views/special-disease/detail.vue`（迁移到 `records/[id].vue`）
- `views/management/SpecializedDiseaseDetail.vue`
- `router/modules/chronic-disease.ts`（替换为新路由文件）

## 依赖

- 现有API: `@/api/special-disease`（保留不变）
- ECharts: 用于指标趋势图
- Element Plus: UI组件库（保持一致）
