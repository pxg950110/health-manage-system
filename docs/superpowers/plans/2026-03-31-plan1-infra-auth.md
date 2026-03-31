# Plan 1: 基础设施 + 认证页面 (P0)

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 建立共享组件库、完善设计Token、优化Layout布局、微调Login/Register页面使其与设计稿完全一致。

**Architecture:** 在现有代码基础上补充缺失的CSS变量、创建3个全局可复用组件（StatCard、PageHeader、SearchBar）、创建Mock数据基础设施、微调Layout侧边栏菜单以匹配设计稿的导航结构、确认Login/Register已匹配设计稿。

**Tech Stack:** Vue 3 + TypeScript, Element Plus, Lucide Icons, CSS Variables

**Design Reference:** `design-pencil/web-admin.pen` — Layout frames (gN26t, kZHJt), Login (WRghf), Register (oEJDL)

---

## File Structure

| Action | File | Responsibility |
|--------|------|---------------|
| Modify | `frontend/web-admin/src/styles/theme.css` | 补全 sidebar-hover、sidebar-active 变量 |
| Create | `frontend/web-admin/src/components/common/StatCard.vue` | 统计卡片组件 |
| Create | `frontend/web-admin/src/components/common/PageHeader.vue` | 页面标题区域组件 |
| Create | `frontend/web-admin/src/components/common/SearchBar.vue` | 搜索栏组件 |
| Create | `frontend/web-admin/src/mock/index.ts` | Mock数据基础设施 |
| Create | `frontend/web-admin/src/mock/dashboard.ts` | Dashboard Mock数据 |
| Modify | `frontend/web-admin/src/views/Layout.vue` | 微调侧边栏菜单样式 |
| Modify | `frontend/web-admin/src/views/Login.vue` | 微调确保匹配设计稿 |
| Modify | `frontend/web-admin/src/views/Register.vue` | 微调确保匹配设计稿 |
| Modify | `frontend/web-admin/src/router/index.ts` | 确保路由与设计稿菜单一致 |

---

### Task 1: 补全 CSS 变量

**Files:**
- Modify: `frontend/web-admin/src/styles/theme.css`

- [ ] **Step 1: 添加缺失的 CSS 变量**

在 `:root` 块的 Layout 特定变量区域，添加：

```css
/* Sidebar 额外变量 */
--sidebar-hover: #253A5E;
--sidebar-active: #3B82F6;
--sidebar-text: rgba(255, 255, 255, 0.85);
--sidebar-text-muted: rgba(255, 255, 255, 0.5);
--sidebar-border: rgba(255, 255, 255, 0.08);
--sidebar-scrollbar-thumb: rgba(255, 255, 255, 0.15);
--sidebar-scrollbar-thumb-hover: rgba(255, 255, 255, 0.25);
--sidebar-item-hover: rgba(255, 255, 255, 0.08);
```

在 `[data-theme='dark']` 块添加对应暗色值：

```css
--sidebar-hover: #1e293b;
--sidebar-active: #3B82F6;
```

- [ ] **Step 2: 验证 dev server 启动正常**

Run: `cd frontend/web-admin && npm run dev`
Expected: 页面正常加载，无样式错误

- [ ] **Step 3: Commit**

```bash
git add frontend/web-admin/src/styles/theme.css
git commit -m "feat: add sidebar CSS variables for design system"
```

---

### Task 2: 创建 StatCard 组件

**Files:**
- Create: `frontend/web-admin/src/components/common/StatCard.vue`

- [ ] **Step 1: 创建 StatCard 组件**

```vue
<template>
  <div class="stat-card" :style="{ borderTopColor: resolvedColor }">
    <div class="stat-card-header">
      <span class="stat-card-title">{{ title }}</span>
      <div class="stat-card-icon" :style="{ background: resolvedColor + '15', color: resolvedColor }">
        <el-icon :size="20"><component :is="icon" /></el-icon>
      </div>
    </div>
    <div class="stat-card-value">{{ value }}</div>
    <div v-if="trend !== undefined" class="stat-card-trend" :class="trendClass">
      <el-icon :size="14"><component :is="trendIcon" /></el-icon>
      <span>{{ Math.abs(trend) }}%</span>
      <span v-if="trendLabel" class="trend-label">{{ trendLabel }}</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'

const props = withDefaults(defineProps<{
  title: string
  value: number | string
  icon: any
  trend?: number
  trendLabel?: string
  color?: string
}>(), {
  color: '#3B82F6'
})

const resolvedColor = computed(() => props.color)
const trendClass = computed(() => props.trend && props.trend >= 0 ? 'trend-up' : 'trend-down')
const trendIcon = computed(() => props.trend && props.trend >= 0 ? 'Top' : 'Bottom')
</script>

<style scoped>
.stat-card {
  background: var(--color-bg-elevated);
  border-radius: var(--radius-lg);
  padding: 20px;
  border-top: 3px solid var(--color-primary);
  box-shadow: var(--shadow-sm);
  transition: all 0.2s;
}
.stat-card:hover {
  box-shadow: var(--shadow-md);
}
.stat-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}
.stat-card-title {
  font-size: 14px;
  color: var(--color-text-secondary);
  font-weight: 500;
}
.stat-card-icon {
  width: 40px;
  height: 40px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
}
.stat-card-value {
  font-family: 'Space Grotesk', sans-serif;
  font-size: 28px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin-bottom: 8px;
}
.stat-card-trend {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  font-weight: 500;
}
.trend-up { color: var(--color-success); }
.trend-down { color: var(--color-danger); }
.trend-label { color: var(--color-text-tertiary); margin-left: 4px; }
</style>
```

- [ ] **Step 2: 验证组件可导入无报错**

Run: `cd frontend/web-admin && npx vue-tsc --noEmit`
Expected: 无类型错误

- [ ] **Step 3: Commit**

```bash
git add frontend/web-admin/src/components/common/StatCard.vue
git commit -m "feat: add StatCard global component"
```

---

### Task 3: 创建 PageHeader 组件

**Files:**
- Create: `frontend/web-admin/src/components/common/PageHeader.vue`

- [ ] **Step 1: 创建 PageHeader 组件**

```vue
<template>
  <div class="page-header">
    <div class="page-header-text">
      <h1 class="page-title">{{ title }}</h1>
      <p v-if="subtitle" class="page-subtitle">{{ subtitle }}</p>
    </div>
    <div class="page-header-actions">
      <slot />
    </div>
  </div>
</template>

<script setup lang="ts">
defineProps<{
  title: string
  subtitle?: string
}>()
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}
.page-header-text {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.page-title {
  font-family: 'Space Grotesk', sans-serif;
  font-size: 24px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}
.page-subtitle {
  font-size: 14px;
  color: var(--color-text-secondary);
  margin: 0;
}
.page-header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}
</style>
```

- [ ] **Step 2: Commit**

```bash
git add frontend/web-admin/src/components/common/PageHeader.vue
git commit -m "feat: add PageHeader global component"
```

---

### Task 4: 创建 SearchBar 组件

**Files:**
- Create: `frontend/web-admin/src/components/common/SearchBar.vue`

- [ ] **Step 1: 创建 SearchBar 组件**

```vue
<template>
  <el-input
    :model-value="modelValue"
    :placeholder="placeholder"
    prefix-icon="Search"
    clearable
    class="search-bar"
    @update:model-value="$emit('update:modelValue', $event)"
    @keyup.enter="$emit('search', modelValue)"
    @clear="$emit('search', '')"
  />
</template>

<script setup lang="ts">
defineProps<{
  modelValue: string
  placeholder?: string
}>()

defineEmits<{
  'update:modelValue': [value: string]
  'search': [value: string]
}>()
</script>

<style scoped>
.search-bar :deep(.el-input__wrapper) {
  height: 40px;
  border-radius: var(--radius-md);
  border: 1px solid var(--color-border-medium);
  box-shadow: none;
}
.search-bar :deep(.el-input__wrapper.is-focus) {
  border-color: var(--color-primary);
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
}
</style>
```

- [ ] **Step 2: Commit**

```bash
git add frontend/web-admin/src/components/common/SearchBar.vue
git commit -m "feat: add SearchBar global component"
```

---

### Task 5: 创建 Mock 数据基础设施

**Files:**
- Create: `frontend/web-admin/src/mock/index.ts`
- Create: `frontend/web-admin/src/mock/dashboard.ts`

- [ ] **Step 1: 创建 Mock 工具函数**

```typescript
// src/mock/index.ts

/** 生成模拟分页数据 */
export function createPaginatedData<T>(items: T[], page = 1, pageSize = 10) {
  const start = (page - 1) * pageSize
  const end = start + pageSize
  return {
    items: items.slice(start, end),
    total: items.length,
    page,
    pageSize,
    totalPages: Math.ceil(items.length / pageSize)
  }
}

/** 延迟模拟异步请求 */
export function mockDelay(ms = 300): Promise<void> {
  return new Promise(resolve => setTimeout(resolve, ms))
}

/** 从数组中随机选择 */
export function randomPick<T>(arr: T[]): T {
  return arr[Math.floor(Math.random() * arr.length)]
}

/** 生成随机ID */
export function mockId(): string {
  return Math.random().toString(36).substring(2, 10)
}
```

- [ ] **Step 2: 创建 Dashboard Mock 数据**

```typescript
// src/mock/dashboard.ts

export const dashboardStats = {
  totalPatients: 12846,
  activeFollowups: 342,
  healthAlerts: 28,
  monthlyNew: 156
}

export const diseaseQuickAccess = [
  { id: 'copd', name: '慢阻肺', icon: 'Wind', count: 1826, trend: 5.2 },
  { id: 'hypertension', name: '高血压', icon: 'Heart', count: 3241, trend: 3.1 },
  { id: 'diabetes', name: '糖尿病', icon: 'Droplet', count: 2893, trend: -1.2 },
  { id: 'stroke', name: '脑卒中', icon: 'Brain', count: 856, trend: 2.4 },
  { id: 'chd', name: '冠心病', icon: 'Activity', count: 1247, trend: 1.8 },
  { id: 'kidney', name: '慢性肾病', icon: 'Zap', count: 783, trend: 4.6 }
]

export const pendingTasks = [
  { id: 1, patient: '张三', type: '随访', desc: '高血压随访计划到期', priority: 'high', date: '2026-03-31' },
  { id: 2, patient: '李四', type: '评估', desc: '糖尿病风险评估待完成', priority: 'medium', date: '2026-03-31' },
  { id: 3, patient: '王五', type: '预警', desc: '血压异常预警需处理', priority: 'high', date: '2026-03-30' },
  { id: 4, patient: '赵六', type: '随访', desc: '慢阻肺季度随访', priority: 'low', date: '2026-04-01' },
  { id: 5, patient: '钱七', type: '评估', desc: '脑卒中复评', priority: 'medium', date: '2026-04-02' }
]

export const recentActivities = [
  { id: 1, user: '王医生', action: '完成了', target: '张三的随访记录', time: '5分钟前', icon: 'ClipboardCheck' },
  { id: 2, user: '李护士', action: '创建了', target: '高血压随访计划', time: '15分钟前', icon: 'Plus' },
  { id: 3, user: '张医生', action: '处理了', target: '血压异常预警', time: '30分钟前', icon: 'Bell' },
  { id: 4, user: '系统', action: '生成了', target: '糖尿病分析报告', time: '1小时前', icon: 'FileText' },
  { id: 5, user: '陈医生', action: '更新了', target: '患者李四的用药方案', time: '2小时前', icon: 'Pencil' }
]

export const trendData = {
  months: ['10月', '11月', '12月', '1月', '2月', '3月'],
  patients: [11200, 11450, 11800, 12100, 12500, 12846],
  followups: [280, 310, 295, 330, 355, 342],
  alerts: [35, 28, 32, 25, 30, 28]
}
```

- [ ] **Step 3: Commit**

```bash
git add frontend/web-admin/src/mock/index.ts frontend/web-admin/src/mock/dashboard.ts
git commit -m "feat: add mock data infrastructure and dashboard data"
```

---

### Task 6: 微调 Login 页面

**Files:**
- Modify: `frontend/web-admin/src/views/Login.vue`

- [ ] **Step 1: 对比设计稿截图验证 Login 页面**

设计稿节点 ID: `WRghf`

对比要点：
- 左侧品牌区背景色 #3B82F6，宽度 50%
- Logo 32px 圆角 + "HealthManager" Space Grotesk 28px
- 标题 "智能健康管理系统" 36px Space Grotesk
- 右侧表单区宽度 400px
- 输入框高度 44px，border #E5E7EB，圆角 8px
- 按钮高度 48px，全宽，圆角 8px

**如果现有 Login.vue 已匹配（当前代码已高度一致），则跳过修改。**

Run: `cd frontend/web-admin && npm run dev`，浏览器访问 http://localhost:3000/login 验证

- [ ] **Step 2: 如需调整，修改对应样式；如已匹配，直接 commit**

```bash
git add frontend/web-admin/src/views/Login.vue
git commit -m "style: align Login page with design spec"
```

---

### Task 7: 微调 Register 页面

**Files:**
- Modify: `frontend/web-admin/src/views/Register.vue`

- [ ] **Step 1: 对比设计稿截图验证 Register 页面**

设计稿节点 ID: `oEJDL`

与 Login 结构一致（左右分栏），验证：
- 左侧品牌区与 Login 一致
- 右侧表单包含：用户名、邮箱、密码、确认密码
- 底部有 "已有账号？去登录" 链接
- 注册按钮样式与登录一致

- [ ] **Step 2: 修改并验证**

```bash
git add frontend/web-admin/src/views/Register.vue
git commit -m "style: align Register page with design spec"
```

---

### Task 8: 验证 Layout 侧边栏与设计稿一致

**Files:**
- Modify: `frontend/web-admin/src/views/Layout.vue`

- [ ] **Step 1: 验证侧边栏菜单结构**

设计稿节点 ID: `gN26t` (展开), `kZHJ0` (折叠)

对比要点：
- Logo区域：32x32蓝色圆角图标 + "HealthManager" 白色文字
- 菜单项高度40px，圆角8px
- 激活项 #3B82F6 蓝色背景
- 折叠按钮在底部
- 顶部栏48px高

- [ ] **Step 2: 如需调整样式，修改 Layout.vue**

当前代码已高度一致，仅需微调细节。

```bash
git add frontend/web-admin/src/views/Layout.vue
git commit -m "style: fine-tune Layout sidebar to match design spec"
```

---

### Task 9: 确认路由与设计稿菜单一致

**Files:**
- Modify: `frontend/web-admin/src/router/index.ts`

- [ ] **Step 1: 确认侧边栏菜单项**

设计稿侧边栏显示的菜单项：
1. 仪表盘 (Dashboard) - LayoutDashboard 图标
2. 患者管理 (Patient) - Users 图标
3. 随访管理 (Followup) - ClipboardList 图标
4. 专病管理 (Special Disease) - Heart 图标
5. CDR数据中心 (CDR) - Database 图标
6. 问卷管理 (Questionnaire) - FileText 图标
7. 健康预警 (Alerts) - Bell 图标
8. 配置中心 (Config) - Settings 图标
9. AI分析 (AI) - Brain 图标

当前路由已包含所有这些页面。确认 showInMenu 和 order 值正确。

- [ ] **Step 2: 如需调整路由 meta，修改 router/index.ts**

```bash
git add frontend/web-admin/src/router/index.ts
git commit -m "fix: ensure sidebar menu matches design spec order"
```

---

### Task 10: 最终验证

- [ ] **Step 1: 启动 dev server 并逐一检查**

Run: `cd frontend/web-admin && npm run dev`

检查项：
1. http://localhost:3000/login - 登录页与设计稿一致
2. http://localhost:3000/register - 注册页与设计稿一致
3. 登录后侧边栏菜单项与设计稿一致
4. 侧边栏折叠/展开动画正常
5. 全局组件（StatCard、PageHeader、SearchBar）可正常导入

- [ ] **Step 2: 最终 commit**

```bash
git add -A
git commit -m "feat: complete Plan 1 - infrastructure and auth pages aligned with design"
```
