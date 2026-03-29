# 专病管理重新设计 实施计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 合并 special-disease/ 和 chronic-disease/ 为统一的 special-disease/ 模块，重新设计UI

**Architecture:** 配置驱动的通用病种管理，每个病种通过 config.ts 定义指标、评估模板、风险规则，通用组件读取配置渲染差异化界面。路由统一到 /special-disease 前缀。

**Tech Stack:** Vue 3 + TypeScript + Element Plus + ECharts + Vue Router 4

**Spec:** `docs/superpowers/specs/2026-03-29-special-disease-redesign.md`

---

## File Map

### New Files
| File | Responsibility |
|------|---------------|
| `views/special-disease/index.vue` | 总览仪表盘（重写） |
| `views/special-disease/records/index.vue` | 档案列表（从现有 index.vue 迁移） |
| `views/special-disease/records/Detail.vue` | 档案详情（从现有 detail.vue 增强） |
| `views/special-disease/disease/DiseaseDetail.vue` | 通用病种详情页 |
| `views/special-disease/disease/components/DiseaseOverview.vue` | 病种概览统计 |
| `views/special-disease/disease/components/PatientList.vue` | 患者列表 |
| `views/special-disease/disease/components/IndicatorMonitor.vue` | 指标监测+图表 |
| `views/special-disease/disease/components/AssessmentManager.vue` | 评估管理 |
| `views/special-disease/disease/components/FollowUpPlan.vue` | 随访计划 |
| `views/special-disease/components/StatsCards.vue` | 统计卡片 |
| `views/special-disease/components/DiseaseTypeGrid.vue` | 病种网格入口 |
| `views/special-disease/components/IndicatorTrendChart.vue` | 指标趋势图(ECharts) |
| `views/special-disease/components/RiskBadge.vue` | 风险等级徽章 |
| `views/special-disease/components/AssessmentTimeline.vue` | 评估时间线 |
| `views/special-disease/composables/useSpecialDisease.ts` | 公共逻辑 |
| `views/special-disease/composables/diseaseConfigs.ts` | 5种病种配置 |
| `router/modules/special-disease.ts` | 新路由模块 |

### Modified Files
| File | Change |
|------|-------|
| `router/index.ts` | 导入新路由模块（新增 specialDiseaseRoutes，保留 chronicDiseaseRoutes） |
| `router/modules/chronic-disease.ts` | 精简为仅保留重定向路由 + patient/:empi 路由 |

### Preserved (不改)
| File | Reason |
|------|--------|
| `api/special-disease.ts` | API层保持不变 |
| `api/chronic-disease/` | 15个文件保持不变，第二阶段处理 |
| `views/special-disease/types/index.vue` | 类型配置页保持不变 |
| `views/chronic-disease/patient/[empi]/` | 患者详情页保留，路由保留在 chronic-disease.ts |
| `stores/chronic-disease.ts` | Store 层不动 |
| `composables/useChronicDiseaseData.ts` | 不在本次范围内 |
| `views/config/ChronicDiseaseConfig/` | 配置中心页面不在本次范围内 |

### Deleted Files (最后阶段，仅删除已迁移确认无引用的部分)
| File | Reason |
|------|--------|
| `views/special-disease/detail.vue` | 迁移到 records/Detail.vue |
| `views/management/SpecializedDiseaseDetail.vue` | 废弃 |
| `views/chronic-disease/index.vue` | 已被 special-disease/index.vue 替代 |
| `views/chronic-disease/list/` | 已被 special-disease/records/ 替代 |
| `views/chronic-disease/disease/[code]/` | 已被 special-disease/disease/DiseaseDetail.vue 替代 |
| `views/chronic-disease/DashboardPage.vue` | 已被 special-disease/index.vue 替代 |
| `views/chronic-disease/config/` | 配置页保留在配置中心 |
| `views/chronic-disease/components/` | 41个组件已不再被引用 |
| `views/chronic-disease/widgets/` | Widget 已不再被引用 |

**注意**: `views/chronic-disease/patient/[empi]/` 及其子组件**不删除**，路由保留在 chronic-disease.ts 中。

### Preserved (不改)
| File | Reason |
|------|--------|
| `api/special-disease.ts` | API层保持不变 |
| `api/chronic-disease/` | 第二阶段再处理 |
| `views/special-disease/types/index.vue` | 保留现有设计 |

---

## Tasks

### Task 1: 创建 composables 基础层

**Files:**
- Create: `views/special-disease/composables/diseaseConfigs.ts`
- Create: `views/special-disease/composables/useSpecialDisease.ts`

- [ ] **Step 1: 创建 diseaseConfigs.ts**

创建5种预置专病配置文件。 从设计spec中提取配置结构。

```typescript
// views/special-disease/composables/diseaseConfigs.ts
export interface IndicatorConfig {
  code: string
  name: string
  unit: string
  normalRange: string
  targetRange: string
  frequency: 'daily' | 'weekly' | 'monthly' | 'quarterly'
}

export interface AssessmentConfig {
  code: string
  name: string
  type: 'scale' | 'select' | 'multi' | 'text'
}

export interface RiskRule {
  indicator: string
  operator: '>' | '<' | '>=' | '<=' | '=='
  value: number
  level: 'low' | 'medium' | 'high' | 'very_high'
}

export interface DiseaseConfig {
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
  followUpDefaultFrequency: number
}

export const diseaseConfigMap: Record<string, DiseaseConfig> = {
  DIABETES: {
    code: 'DIABETES',
    name: '2型糖尿病',
    color: '#E74C3C',
    gradient: 'linear-gradient(135deg, #E74C3C 0%, #C0392B 100%)',
    emoji: '🩺',
    apiBase: '/management/special-disease',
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
    managementGuidelines: '定期监测血糖，遵医嘱用药，合理饮食,适量运动',
    followUpDefaultFrequency: 30,
  },
  HYPERTENSION: {
    code: 'HYPERTENSION',
    name: '原发性高血压',
    color: '#3498DB',
    gradient: 'linear-gradient(135deg, #3498DB 0%, #2980B9 100%)',
    emoji: '💓',
    apiBase: '/management/special-disease',
    coreIndicators: [
      { code: 'SBP', name: '收缩压', unit: 'mmHg', normalRange: '90-140', targetRange: '<140', frequency: 'daily' },
      { code: 'DBP', name: '舒张压', unit: 'mmHg', normalRange: '60-90', targetRange: '<90', frequency: 'daily' },
      { code: 'HEART_RATE', name: '心率', unit: 'bpm', normalRange: '60-100', targetRange: '60-100', frequency: 'daily' },
    ],
    assessmentTemplates: [
      { code: 'HYPERTENSION_RISK', name: '高血压风险评估', type: 'scale' },
    ],
    riskRules: [
      { indicator: 'SBP', operator: '>', value: 180, level: 'very_high' },
      { indicator: 'SBP', operator: '>', value: 160, level: 'high' },
    ],
    managementGuidelines: '低盐低脂饮食，规律运动,按时服药,定期监测血压',
    followUpDefaultFrequency: 30,
  },
  CHD: {
    code: 'CHD',
    name: '冠状动脉粥样硬化性心脏病',
    color: '#9B59B6',
    gradient: 'linear-gradient(135deg, #9B59B6 0%, #8E44AD 100%)',
    emoji: '❤️',
    apiBase: '/management/special-disease',
    coreIndicators: [
      { code: 'LDL', name: '低密度脂蛋白', unit: 'mmol/L', normalRange: '<3.4', targetRange: '<2.6', frequency: 'monthly' },
      { code: 'TC', name: '总胆固醇', unit: 'mmol/L', normalRange: '<5.2', targetRange: '<4.1', frequency: 'monthly' },
      { code: 'TG', name: '甘油三酯', unit: 'mmol/L', normalRange: '<1.7', targetRange: '<1.7', frequency: 'monthly' },
    ],
    assessmentTemplates: [
      { code: 'CHD_RISK', name: '冠心病风险评估', type: 'scale' },
    ],
    riskRules: [
      { indicator: 'LDL', operator: '>', value: 4.1, level: 'high' },
    ],
    managementGuidelines: '低脂饮食,规律运动,遵医嘱用药,定期复查',
    followUpDefaultFrequency: 30,
  },
  STROKE: {
    code: 'STROKE',
    name: '脑卒中',
    color: '#1ABC9C',
    gradient: 'linear-gradient(135deg, #1ABC9C 0%, #16A085 100%)',
    emoji: '🧠',
    apiBase: '/management/special-disease',
    coreIndicators: [
      { code: 'SBP', name: '收缩压', unit: 'mmHg', normalRange: '90-140', targetRange: '<140', frequency: 'daily' },
      { code: 'NIHSS', name: 'NIHSS评分', unit: '分', normalRange: '0-1', targetRange: '0-1', frequency: 'monthly' },
    ],
    assessmentTemplates: [
      { code: 'STROKE_RISK', name: '脑卒中风险评估', type: 'scale' },
    ],
    riskRules: [
      { indicator: 'NIHSS', operator: '>', value: 15, level: 'very_high' },
      { indicator: 'NIHSS', operator: '>', value: 5, level: 'high' },
    ],
    managementGuidelines: '控制血压,抗凝治疗,康复训练、定期复查',
    followUpDefaultFrequency: 30,
  },
  COPD: {
    code: 'COPD',
    name: '慢性阻塞性肺疾病',
    color: '#F39C12',
    gradient: 'linear-gradient(135deg, #F39C12 0%, #E67E22 100%)',
    emoji: '🫁',
    apiBase: '/management/special-disease',
    coreIndicators: [
      { code: 'FEV1', name: '第一秒用力呼气量', unit: 'L', normalRange: '>2.0', targetRange: '>1.5', frequency: 'quarterly' },
      { code: 'FEV1_FVC', name: 'FEV1/FVC比值', unit: '%', normalRange: '>70', targetRange: '>60', frequency: 'quarterly' },
      { code: 'CAT_SCORE', name: 'CAT评分', unit: '分', normalRange: '<10', targetRange: '<20', frequency: 'monthly' },
    ],
    assessmentTemplates: [
      { code: 'COPD_RISK', name: 'COPD风险评估', type: 'scale' },
    ],
    riskRules: [
      { indicator: 'FEV1_FVC', operator: '<', value: 50, level: 'high' },
    ],
    managementGuidelines: '戒烟,呼吸康复训练,遵医嘱用药预防急性加重',
    followUpDefaultFrequency: 30,
  },
}

export function getDiseaseConfig(code: string): DiseaseConfig | undefined {
  return diseaseConfigMap[code]
}

export function getDiseaseColor(code: string): string {
  return diseaseConfigMap[code]?.color || '#667eea'
}

export function getDiseaseEmoji(code: string): string {
  return diseaseConfigMap[code]?.emoji || '🏥'
}
```

- [ ] **Step 2: 创建 useSpecialDisease.ts composable**

```typescript
// views/special-disease/composables/useSpecialDisease.ts
import { ref, computed, type Ref } from 'vue'
import {
  specialDiseaseApi,
  specialDiseaseTypeApi,
  specialDiseaseAssessmentApi,
  type SpecialDiseaseStatistics,
  type SpecialDiseaseType,
} from '@/api/special-disease'
import { getDiseaseConfig, getDiseaseColor, getDiseaseEmoji, type DiseaseConfig } from './diseaseConfigs'

interface RiskLevelInfo {
  label: string
  color: string
  type: 'success' | 'warning' | 'danger' | 'info'
}

interface SeverityInfo {
  label: string
  type: 'success' | 'warning' | 'danger' | 'info'
}

export function useSpecialDisease() {
  const loading = ref(false)
  const statistics = ref<SpecialDiseaseStatistics | null>(null)
  const diseaseTypes = ref<SpecialDiseaseType[]>([])
  const diseaseConfig = ref<DiseaseConfig | null>(null)

  async function loadStatistics(): Promise<void> {
    try {
      const response = await specialDiseaseApi.getStatistics()
      statistics.value = response.data
    } catch (error) {
      console.error('Failed to load statistics:', error)
    }
  }

  async function loadDiseaseTypes(): Promise<void> {
    try {
      const response = await specialDiseaseTypeApi.getTypes({ status: 'active' })
      diseaseTypes.value = response.data || []
    } catch (error) {
      console.error('Failed to load disease types:', error)
    }
  }

  function getRiskLevel(level: string): RiskLevelInfo {
    const map: Record<string, RiskLevelInfo> = {
      low: { label: '低危', color: '#67c23a', type: 'success' },
      medium: { label: '中危', color: '#e6a23c', type: 'warning' },
      high: { label: '高危', color: '#f56c6c', type: 'danger' },
      very_high: { label: '极高危', color: '#c45656', type: 'danger' },
    }
    return map[level] || { label: level, color: '#909399', type: 'info' as const }
  }

  function getSeverityInfo(severity: string): SeverityInfo {
    const map: Record<string, SeverityInfo> = {
      mild: { label: '轻度', type: 'success' },
      moderate: { label: '中度', type: 'warning' },
      severe: { label: '重度', type: 'danger' },
    }
    return map[severity] || { label: severity, type: 'info' as const }
  }

  function isOverdue(date: string): boolean {
    if (!date) return false
    return new Date(date) < new Date()
  }

  return {
    loading,
    diseaseConfig,
    statistics,
    diseaseTypes,
    loadStatistics,
    loadDiseaseTypes,
    getRiskLevel,
    getSeverityInfo,
    isOverdue,
  }
}
```

- [ ] **Step 3: 验证文件创建正确**

Run: `ls -la frontend/web-admin/src/views/special-disease/composables/`
Expected: 看到 `diseaseConfigs.ts` 和 `useSpecialDisease.ts`

- [ ] **Step 4: Commit**

```bash
git add frontend/web-admin/src/views/special-disease/composables/diseaseConfigs.ts frontend/web-admin/src/views/special-disease/composables/useSpecialDisease.ts
git commit -m "feat(special-disease): add composables base layer - diseaseConfigs + useSpecialDisease"
```

---

### Task 2: 创建通用组件

**Files:**
- Create: `views/special-disease/components/StatsCards.vue`
- Create: `views/special-disease/components/DiseaseTypeGrid.vue`
- Create: `views/special-disease/components/RiskBadge.vue`
- Create: `views/special-disease/components/AssessmentTimeline.vue`

- [ ] **Step 1: 创建 StatsCards.vue**

统计卡片组件，接受 statistics prop，展示4个指标（总档案数/活跃管理中/高危患者/待随访）。

- Props: `statistics: SpecialDiseaseStatistics | null`
- Emits: `@click(key: string)` 事件
- 4个渐变色卡片，使用 el-card + 图标

- [ ] **Step 2: 创建 DiseaseTypeGrid.vue**

病种网格入口组件，接受 diseaseTypes prop，展示5个病种卡片。

- Props: `diseaseTypes: SpecialDiseaseType[]`, `statistics: SpecialDiseaseStatistics | null`
- Emits: `@select(type: SpecialDiseaseType)` 事件
- 每个卡片: emoji图标 + 病种名 + 患者数 + 箭头
- 5列网格，响应式3列/2列

- [ ] **Step 3: 创建 RiskBadge.vue**

风险等级徽章，纯展示组件。

- Props: `level: string` (low/medium/high/very_high)
- 带颜色圆点 + 文字的 inline-flex 组件
- 复用 composable 中的 getRiskLevel 逻辑

- [ ] **Step 4: 创建 AssessmentTimeline.vue**

评估时间线组件。

- Props: `assessments: SpecialDiseaseAssessment[]`
- 使用 el-timeline + el-card 展示评估历史
- 每项: 日期 + 类型 + 评分 + 风险标签 + 建议

- [ ] **Step 5: 验证组件无编译错误**

Run: `cd frontend/web-admin && npx vue-tsc --noEmit 2>&1 | head -20`
Expected: 无 special-disease 相关错误

- [ ] **Step 6: Commit**

```bash
git add frontend/web-admin/src/views/special-disease/components/StatsCards.vue frontend/web-admin/src/views/special-disease/components/DiseaseTypeGrid.vue frontend/web-admin/src/views/special-disease/components/RiskBadge.vue frontend/web-admin/src/views/special-disease/components/AssessmentTimeline.vue
git commit -m "feat(special-disease): add shared components - StatsCards, DiseaseTypeGrid, RiskBadge, AssessmentTimeline"
```

---

### Task 3: 创建指标趋势图组件

**Files:**
- Create: `views/special-disease/components/IndicatorTrendChart.vue`

- [ ] **Step 1: 创建 IndicatorTrendChart.vue**

ECharts 指标趋势图组件：

- Props:
  - `indicatorCode: string`
  - `indicatorName: string`
  - `unit: string`
  - `data: Array<{ date: string, value: number }>`
  - `normalRange: string` (如 "3.9-6.1")
  - `targetRange: string` (如 "4.4-7.0")
  - `height?: number` (默认 200)
- 使用 ECharts 折线图
- 解析 normalRange 为 [min, max] 数值，绘制目标区间阴影带 (markArea)
- 异常点用红色散点标记
- 需要 `npm list echarts` 确认已安装。如未安装，先 `npm install echarts`

- [ ] **Step 2: 验证图表组件能渲染**

在浏览器中临时访问一个使用 IndicatorTrendChart 的测试页面，确认折线图+阴影带正常显示。

- [ ] **Step 3: Commit**

```bash
git add frontend/web-admin/src/views/special-disease/components/IndicatorTrendChart.vue
git commit -m "feat(special-disease): add IndicatorTrendChart with ECharts + target range band"
```

---

### Task 4: 重写总览仪表盘

**Files:**
- Create: `views/special-disease/index.vue` (替换旧的 index.vue — 先备份)

- [ ] **Step 1: 备份现有 index.vue**

```bash
cp frontend/web-admin/src/views/special-disease/index.vue frontend/web-admin/src/views/special-disease/index.vue.bak
```

- [ ] **Step 2: 编写新 index.vue**

总览仪表盘页面，使用已创建的通用组件组合:

- 引入: StatsCards, DiseaseTypeGrid, useSpecialDisease
- 引入: specialDiseaseAssessmentApi, specialDiseaseApi
- 页面结构:
  1. PageHeader: "专病管理中心" + [新建档案] + [类型配置] 按钮
  2. StatsCards: 传入 statistics
  3. DiseaseTypeGrid: 传入 diseaseTypes + statistics, @select 跳转 disease/:code
  4. 最近评估动态区: el-timeline 展示5条最近评估（调用 getLatestAssessment 或组合现有API）
  5. 风险预警摘要: 3个数字卡片（高危未随访/指标异常/即将到期）
- onMounted 中调用 loadStatistics + loadDiseaseTypes
- 点击病种卡片 → `router.push(\`/special-disease/disease/${type.diseaseCode}\`)`
- 点击「新建档案」→ `router.push('/special-disease/records?action=create')`
- 点击「类型配置」→ `router.push('/special-disease/types')`
- **评估动态和风险预警**: `getRecent()` 和 `getRiskAlerts()` API 尚不存在
  - 使用 `specialDiseaseApi.getStatistics()` 中已有的 `highRisk` 和 `pendingFollowUp` 字段组合展示风险预警
  - 评估动态暂时显示空状态，或从 `specialDiseaseAssessmentApi.getLatestAssessment()` 遍历已有患者获取

> **注意**: Tasks 4-6 为代码编写任务，浏览器测试延迟到 Task 7（路由注册）完成后进行。

- [ ] **Step 3: 验证页面渲染**

在浏览器中访问 `http://localhost:3000/special-disease`（需要路由先配置，或临时在 chronic-disease 路由指向新页面测试）。先确认无编译错误。

- [ ] **Step 4: Commit**

```bash
git add frontend/web-admin/src/views/special-disease/index.vue
git commit -m "feat(special-disease): rewrite dashboard with StatsCards + DiseaseTypeGrid + activity feed"
```

---

### Task 5: 迁移档案列表和详情页

**Files:**
- Create: `views/special-disease/records/index.vue` (从现有 special-disease/index.vue 迁移)
- Create: `views/special-disease/records/Detail.vue` (从现有 special-disease/detail.vue 增强)

- [ ] **Step 1: 创建 records/ 目录并迁移列表**

```bash
mkdir -p frontend/web-admin/src/views/special-disease/records
```

从现有 `views/special-disease/index.vue`（原始档案列表，已在Task 4 备份）复制到 `records/index.vue`，调整：
- 移除统计卡片和病种快捷入口（已在总览页）
- 保留搜索筛选 + 数据表格 + 分页
- 新增「最近指标」列（mini 标签展示异常指标）
- 随访超期行加红色高亮 class
- 路由点击 → `/special-disease/records/${id}`

- [ ] **Step 2: 创建 records/Detail.vue（增强版）**

从现有 `views/special-disease/detail.vue` 迁移并增强：
- 保留头部卡片（疾病图标 + 名称 + 严重度 + 风险等级 + 统计数据）
- 保留 Tab 结构（基本信息/评估/指标/随访）
- **指标监测 Tab 增强**:
  - 引入 IndicatorTrendChart 替换占位符
  - 每个核心指标一个折线图（2x2网格）
  - 保留异常指标预警条
  - 保留指标记录表格
- 侧边栏保持：管理指南 + 快捷操作 + 状态更新

- [ ] **Step 3: 验证两个页面无编译错误**

Run: `cd frontend/web-admin && npx vue-tsc --noEmit 2>&1 | head -20`

- [ ] **Step 4: Commit**

```bash
git add frontend/web-admin/src/views/special-disease/records/
git commit -m "feat(special-disease): migrate records list + enhanced detail with IndicatorTrendChart"
```

---

### Task 6: 创建通用病种详情页

**Files:**
- Create: `views/special-disease/disease/DiseaseDetail.vue`
- Create: `views/special-disease/disease/components/DiseaseOverview.vue`
- Create: `views/special-disease/disease/components/PatientList.vue`
- Create: `views/special-disease/disease/components/IndicatorMonitor.vue`
- Create: `views/special-disease/disease/components/AssessmentManager.vue`
- Create: `views/special-disease/disease/components/FollowUpPlan.vue`

- [ ] **Step 1: 创建 DiseaseDetail.vue 主页面**

通用病种详情页（替代 chronic-disease/disease/[code]/index.vue）：
- 从路由 `:code` 参数获取病种编码
- 调用 `getDiseaseConfig(code)` 获取配置
- 页面头部: [← 返回] + emoji + 病种名 + [配置]按钮
- Tab 结构: [概览] [患者列表] [指标监测] [评估管理] [随访计划]
- Tab 懒加载组件
- 配置按钮 → `/special-disease/types`

- [ ] **Step 2: 创建 DiseaseOverview.vue**

概览 Tab 组件:
- 4个统计卡片（管理患者/活跃管理/高危/待随访）
- 核心指标最近趋势图（2x2网格 IndicatorTrendChart）
- 近期预警摘要
- Props: `diseaseCode: string`, `diseaseConfig: DiseaseConfig`

- [ ] **Step 3: 创建 PatientList.vue**

患者列表 Tab 组件:
- 搜索 + 筛选（风险等级/状态/随访状态）
- 患者表格: 姓名/编号/风险/最近指标/下次随访/操作
- Props: `diseaseCode: string`, `diseaseConfig: DiseaseConfig`
- 使用 specialDiseaseApi.getRecords + diseaseTypeId 筛选

- [ ] **Step 4: 创建 IndicatorMonitor.vue**

指标监测 Tab 组件:
- 指标选择器（多选，从 diseaseConfig.coreIndicators）
- 趋势图表区（选中指标的折线图）
- 异常指标汇总
- 指标记录表格
- Props: `diseaseCode: string`, `diseaseConfig: DiseaseConfig`

- [ ] **Step 5: 创建 AssessmentManager.vue**

评估管理 Tab 组件:
- 新增评估按钮
- 评估时间线（使用 AssessmentTimeline 组件）
- Props: `diseaseCode: string`, `diseaseConfig: DiseaseConfig`

- [ ] **Step 6: 创建 FollowUpPlan.vue**

随访计划 Tab 组件:
- 随访计划表格
- 待随访患者列表
- Props: `diseaseCode: string`, `diseaseConfig: DiseaseConfig`

- [ ] **Step 7: 验证 DiseaseDetail 无编译错误**

- [ ] **Step 8: Commit**

```bash
git add frontend/web-admin/src/views/special-disease/disease/
git commit -m "feat(special-disease): add config-driven disease detail page with 5 tab components"
```

---

### Task 7: 创建路由并注册

**Files:**
- Create: `router/modules/special-disease.ts`
- Modify: `router/index.ts` (替换 chronicDiseaseRoutes)
- Modify: `router/modules/chronic-disease.ts` (添加重定向)

- [ ] **Step 1: 创建 router/modules/special-disease.ts**

```typescript
// 遵循现有 chronic-disease.ts 的约定：相对路径，无独立 Layout 导入
import type { RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: 'special-disease',
    name: 'SpecialDisease',
    meta: { title: '专病管理', icon: 'special-disease' },
    redirect: '/special-disease',
    children: [
      {
        path: '',
        name: 'SpecialDiseaseIndex',
        component: () => import('@/views/special-disease/index.vue'),
        meta: { title: '专病管理中心', showInMenu: true },
      },
      {
        path: 'records',
        name: 'SpecialDiseaseRecords',
        component: () => import('@/views/special-disease/records/index.vue'),
        meta: { title: '专病档案', showInMenu: true },
      },
      {
        path: 'records/:id',
        name: 'SpecialDiseaseRecordDetail',
        component: () => import('@/views/special-disease/records/Detail.vue'),
        meta: { title: '档案详情', showInMenu: false },
      },
      {
        path: 'types',
        name: 'SpecialDiseaseTypes',
        component: () => import('@/views/special-disease/types/index.vue'),
        meta: { title: '专病类型配置', showInMenu: true },
      },
      {
        path: 'disease/:code',
        name: 'SpecialDiseaseByType',
        component: () => import('@/views/special-disease/disease/DiseaseDetail.vue'),
        meta: { title: '病种详情', showInMenu: false },
      },
    ],
  },
]

export default routes
```

> **重要**: 使用相对路径 `special-disease`（无前导 `/`），不导入 Layout.vue。
> 这与现有 `chronic-disease.ts` 约定一致，路由通过 `router/index.ts` 中的根路由 Layout 包裹。

- [ ] **Step 2: 修改 router/index.ts**

在 router/index.ts 中：
- 新增导入 `specialDiseaseRoutes from './modules/special-disease'`
- 在 `...chronicDiseaseRoutes` **之后**添加 `...specialDiseaseRoutes`
- 保留 `chronicDiseaseRoutes` 导入（仍需重定向和 patient 路由）

- [ ] **Step 3: 精简 chronic-disease.ts（保留重定向 + patient 路由）**

修改 `router/modules/chronic-disease.ts`：
- **保留**: `patient/:empi` 路由及其子组件（IndicatorsTab, HistoryTab, TrendsTab, FollowUpForm）
- **添加重定向**: `/chronic-disease` → `/special-disease`, `/chronic-disease/list` → `/special-disease`, `/chronic-disease/disease/:code` → `/special-disease/disease/:code`
- **删除**: 13个独立病种路由（stroke, copd, gout 等），这些已由 DiseaseDetail.vue 统一处理
- **保留**: config, component-library, research 路由（暂不移除）

> **注意**: chronic-disease.ts **不删除**，仅精简。patient 页面路由继续使用。

- [ ] **Step 4: 验证路由工作**

在浏览器中访问:
- `http://localhost:3000/special-disease` → 总览仪表盘
- `http://localhost:3000/special-disease/records` → 档案列表
- `http://localhost:3000/special-disease/disease/DIABETES` → 糖尿病详情
- `http://localhost:3000/chronic-disease/list` → 重定向到 /special-disease

- [ ] **Step 5: Commit**

```bash
git add frontend/web-admin/src/router/
git commit -m "feat(special-disease): add unified route module with chronic-disease redirects"
```

---

### Task 8: 引用审计和旧文件清理

**Files:**
- Delete: `views/chronic-disease/` 目录
- Delete: `views/special-disease/detail.vue`（已迁移到 records/Detail.vue）
- Delete: `views/management/SpecializedDiseaseDetail.vue`
- Delete: `views/special-disease/index.vue.bak`
- Delete: `router/modules/chronic-disease.ts`（重定向已在 special-disease.ts 中）

- [ ] **Step 1: 引用审计（全面扫描）**

```bash
cd frontend/web-admin/src && grep -rn "chronic-disease" --include="*.vue" --include="*.ts" | grep -v "api/chronic-disease" | grep -v "node_modules" > /tmp/chronic-refs.txt && cat /tmp/chronic-refs.txt
```

审计范围说明：
- **在范围内（需处理）**: `views/chronic-disease/` 下的页面视图
- **不在范围内（保留）**: `api/chronic-disease/`（15个文件保留）、`stores/chronic-disease.ts`、`composables/useChronicDiseaseData.ts`、`views/config/ChronicDiseaseConfig/`、`views/config-center/chronic-disease/`
- **路由**: `router/modules/chronic-disease.ts` 精简（保留重定向和 patient 路由）

- [ ] **Step 2: 修复发现的引用**

如果有其他文件引用 chronic-disease 视图，更新为 special-disease。

- [ ] **Step 3: 删除旧文件（排除 patient/ 目录）**

```bash
# 删除已迁移的 chronic-disease 子目录（保留 patient/ 和 research/）
rm -rf frontend/web-admin/src/views/chronic-disease/index.vue
rm -rf frontend/web-admin/src/views/chronic-disease/list/
rm -rf frontend/web-admin/src/views/chronic-disease/disease/
rm -rf frontend/web-admin/src/views/chronic-disease/DashboardPage.vue
rm -rf frontend/web-admin/src/views/chronic-disease/config/
rm -rf frontend/web-admin/src/views/chronic-disease/components/
rm -rf frontend/web-admin/src/views/chronic-disease/widgets/
rm -rf frontend/web-admin/src/views/chronic-disease/README.md

# 删除旧 special-disease 文件
rm -f frontend/web-admin/src/views/special-disease/detail.vue
rm -f frontend/web-admin/src/views/special-disease/index.vue.bak

# 删除废弃文件
ls frontend/web-admin/src/views/management/SpecializedDiseaseDetail.vue 2>/dev/null && rm frontend/web-admin/src/views/management/SpecializedDiseaseDetail.vue
```

> **不删除**: `views/chronic-disease/patient/`、`api/chronic-disease/`、`stores/chronic-disease.ts`、`router/modules/chronic-disease.ts`（保留重定向和 patient 路由）

- [ ] **Step 4: 验证编译通过**

Run: `cd frontend/web-admin && npx vue-tsc --noEmit 2>&1 | head -20`
Expected: 无错误

- [ ] **Step 5: 验证所有路由正常工作**

在浏览器中逐一访问所有5个路由，确认无404或空白页。

- [ ] **Step 6: Commit**

```bash
git add -A
git commit -m "refactor(special-disease): remove migrated chronic-disease views, clean up old files"
```

---

### Task 9: 最终验证和浏览器测试

- [ ] **Step 1: 导航到总览页**

访问 `http://localhost:3000/special-disease`，验证:
- 4个统计卡片正确显示
- 5个病种卡片网格正确渲染
- 点击病种卡片跳转到 /special-disease/disease/DIABETES 等

- [ ] **Step 2: 导航到档案列表**

访问 `http://localhost:3000/special-disease/records`，验证:
- 搜索筛选工作
- 表格正常渲染
- 点击行跳转到详情

- [ ] **Step 3: 导航到病种详情**

访问 `http://localhost:3000/special-disease/disease/DIABETES`，验证:
- 病种头部信息正确（名称、图标、颜色）
- 5个Tab可切换
- 指标图表区显示折线图（非占位符）
- 患者列表表格

- [ ] **Step 4: 验证旧路由重定向**

访问 `http://localhost:3000/chronic-disease/list`，确认重定向到 `/special-disease`

- [ ] **Step 5: 导航到类型配置**

访问 `http://localhost:3000/special-disease/types`，验证:
- 预置类型卡片正确显示
- 新建/编辑功能正常

- [ ] **Step 6: 修复发现的问题**

如果有任何渲染问题或功能问题，立即修复。

- [ ] **Step 7: Final commit**

```bash
git add -A
git commit -m "fix(special-disease): final fixes after browser verification"
```
