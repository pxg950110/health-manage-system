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

## 文件命名说明

> 注意：目录结构中的 `[id]` 和 `[code]` 是**逻辑占位符**，不是实际文件名。
> Vue Router 通过路由配置的 `:id`/`:code` 参数匹配，而非文件系统约定。
> 实际文件命名为 `Detail.vue`、`DiseaseDetail.vue` 等标准 Vue 命名。

## 路由模块定义

创建 `router/modules/special-disease.ts`（替代 `chronic-disease.ts`）：

```typescript
export default [
  {
    path: '/special-disease',
    component: () => import('@/layouts/MainLayout.vue'),
    children: [
      { path: '', name: 'SpecialDiseaseIndex', component: () => import('@/views/special-disease/index.vue'), meta: { title: '专病管理中心' } },
      { path: 'records', name: 'SpecialDiseaseRecords', component: () => import('@/views/special-disease/records/index.vue'), meta: { title: '专病档案' } },
      { path: 'records/:id', name: 'SpecialDiseaseRecordDetail', component: () => import('@/views/special-disease/records/Detail.vue'), meta: { title: '档案详情' } },
      { path: 'types', name: 'SpecialDiseaseTypes', component: () => import('@/views/special-disease/types/index.vue'), meta: { title: '类型配置' } },
      { path: 'disease/:code', name: 'SpecialDiseaseByType', component: () => import('@/views/special-disease/disease/DiseaseDetail.vue'), meta: { title: '病种详情' } },
    ]
  }
]
```

旧路由兼容：在 `chronic-disease.ts` 中设置重定向到新路径。

## API 策略

### 保留的 API
- `@/api/special-disease` — 专病档案、类型、评估、指标的 CRUD API，保持不变

### chronic-disease API 处理
`api/chronic-disease/` 下有 15 个文件（config.ts, patient.ts, types.ts, research.ts, stroke.ts, copd.ts 等）：
- **方案**: 保留 `api/chronic-disease/` 目录不动，通用病种详情页通过配置决定调用哪个 API 模块
- 病种配置 (`diseaseConfigs.ts`) 中指定每个病种的 API 基路径：
  ```typescript
  diabetesConfig.apiBase = '/management/special-disease'  // 使用 special-disease API
  strokeConfig.apiBase = '/management/chronic-disease/stroke'  // 部分病种可能仍用 chronic-disease API
  ```
- 后续逐步将 chronic-disease API 整合到 special-disease 后端，前端同步迁移

### 新增后端 API（当前缺失）
总览仪表盘的「最近评估动态」和「风险预警摘要」需要以下接口：
- `GET /management/special-disease/recent-assessments?limit=5` — 最近评估记录
- `GET /management/special-disease/risk-summary` — 风险预警汇总

若后端暂未实现，前端先使用现有 API 组合数据 + mock fallback。

## 病种范围

### 第一阶段（本次实现）
5 种预置专病：糖尿病、高血压、冠心病、脑卒中、慢阻肺。在 `diseaseConfigs.ts` 中配置完整指标、评估模板、风险规则。

### 第二阶段（后续）
其他 8 种（高脂血症、痛风、哮喘、慢性支气管炎、肺心病、肺栓塞、乙肝、骨质疏松、类风湿关节炎、甲状腺、慢性肾病）：
- 仅在类型配置页展示，点击进入时显示「即将上线」占位页
- 不创建独立组件，待配置完善后加入 `diseaseConfigs.ts` 即可自动生效

### 患者详情页
现有 `chronic-disease/patient/[empi]/index.vue` 及其子组件（IndicatorsTab, HistoryTab, TrendsTab, FollowUpForm）**保留不动**。
从新的病种详情页点击患者链接时，跳转到 `/chronic-disease/patient/:empi`（兼容现有路径）。

## Composable 接口

### `useSpecialDisease.ts`

```typescript
interface UseSpecialDiseaseReturn {
  // 状态
  loading: Ref<boolean>
  diseaseConfig: ComputedRef<DiseaseConfig | null>
  statistics: Ref<Statistics | null>

  // 方法
  loadStatistics(): Promise<void>
  getDiseaseConfig(code: string): DiseaseConfig | undefined
  getDiseaseColor(code: string): string
  getDiseaseEmoji(code: string): string
  getRiskLevel(level: string): { label: string, color: string, type: string }
  getSeverityInfo(severity: string): { label: string, type: string }
  isOverdue(date: string): boolean
}
```

### `diseaseConfigs.ts`

```typescript
interface DiseaseConfig {
  code: string
  name: string
  color: string
  gradient: string
  emoji: string
  apiBase: string
  coreIndicators: IndicatorConfig[]
  assessmentTemplates: AssessmentConfig[]
  riskRules: RiskRule[]
  managementGuidelines?: string
  followUpDefaultFrequency: number  // 天
}

// 导出所有配置的 Map
export const diseaseConfigMap: Record<string, DiseaseConfig>
```

## 病种详情页组件职责

`disease/[code]/components/` 下的组件是**薄封装层**，委托给 `views/special-disease/components/` 中的通用组件：

```
DiseaseOverview.vue → 调用 StatsCards + IndicatorTrendChart，传入当前病种 config
PatientList.vue → 调用通用 PatientList 组件，传入筛选条件
IndicatorMonitor.vue → 调用 IndicatorTrendChart，传入指标配置和目标区间
AssessmentManager.vue → 调用 AssessmentTimeline + AssessmentForm
FollowUpPlan.vue → 调用通用 FollowUpTable
```

每个封装层仅负责：绑定当前病种的 config 到通用组件的 props。

## 迁移步骤

1. **创建新目录结构** — 建立 `views/special-disease/` 完整目录
2. **创建通用组件** — 在 `components/` 下实现 StatsCards, DiseaseTypeGrid, IndicatorTrendChart 等
3. **创建 composables** — 实现 `useSpecialDisease.ts` 和 `diseaseConfigs.ts`
4. **实现总览仪表盘** — `index.vue`
5. **迁移档案列表** — 从现有 `special-disease/index.vue` 迁移到 `records/index.vue`
6. **迁移档案详情** — 从现有 `special-disease/detail.vue` 迁移到 `records/Detail.vue`，增强图表
7. **实现通用病种详情** — `disease/DiseaseDetail.vue` + 5个封装组件
8. **创建路由** — `router/modules/special-disease.ts`，设置 chronic-disease 重定向
9. **引用审计** — grep 所有 `@/views/chronic-disease` 和 `@/views/special-disease` 导入，确保无遗漏
10. **删除旧文件** — 确认所有引用更新后，删除 `views/chronic-disease/` 目录和旧路由文件

## 依赖

- 现有API: `@/api/special-disease`（保留不变）
- ECharts: 用于指标趋势图
- Element Plus: UI组件库（保持一致）

## 删除清单

- `views/chronic-disease/` 整个目录（迁移完成后）
- `views/special-disease/detail.vue`（迁移到 `records/Detail.vue`）
- `views/management/SpecializedDiseaseDetail.vue`
- `router/modules/chronic-disease.ts`（替换为新路由文件后）
