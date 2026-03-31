# Web-Admin 设计还原完善计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 将 web-admin 剩余页面与 .pen 设计稿完全对齐，包括统一的 64px 页面标题栏、数据骨架屏、以及 CDR/健康预警/随访页面的布局修正。

**Architecture:** 逐页对齐设计稿，创建统一 PageBar 组件替代各页面不一致的标题实现，添加骨架屏/空状态组件处理后端不可用场景。

**Tech Stack:** Vue 3 + Element Plus + TypeScript + ECharts

---

## File Structure

```
src/
├── components/
│   └── common/
│       ├── PageBar.vue          # 新建: 统一64px页面标题栏
│       └── PageSkeleton.vue     # 新建: 页面骨架屏
├── views/
│   ├── Layout.vue               # 修改: 侧边栏active状态改纯色
│   ├── Dashboard.vue            # 修改: 移除冗余header, 添加骨架屏
│   ├── HealthAlerts.vue         # 修改: 改为卡片列表布局
│   ├── cdr/
│   │   └── index.vue            # 修改: 重构为设计稿布局
│   ├── followup/
│   │   └── index.vue            # 修改: 统一PageBar
│   └── ... (其他页面统一使用PageBar)
```

---

### Task 1: 侧边栏 Active 状态修正

**Files:**
- Modify: `src/views/Layout.vue:696-712`

- [ ] **Step 1: 修改 active 导航项样式**

将 gradient 改为纯色 `#3B82F6`，移除阴影和左侧白色指示条。

```scss
// 替换 Layout.vue 中的 .nav-item.active 样式
.nav-item.active {
  background: #3B82F6;
  color: #fff;
  border-radius: 8px;
}
```

同时删除 `.nav-item.active::before` 伪元素（左侧白色指示条，设计稿中不存在）。

- [ ] **Step 2: 验证浏览器效果**

刷新页面，点击不同导航项，确认 active 状态为纯蓝色背景，无渐变、无阴影、无左侧白条。

- [ ] **Step 3: Commit**

```bash
git add src/views/Layout.vue
git commit -m "style: sidebar active state use solid color matching design"
```

---

### Task 2: 创建统一 PageBar 组件

**Files:**
- Create: `src/components/common/PageBar.vue`

- [ ] **Step 1: 创建 PageBar.vue 组件**

根据设计稿的 64px 页面标题栏模式创建组件：

```vue
<template>
  <div class="page-bar">
    <div class="page-bar-left">
      <el-icon v-if="icon" :size="22" color="#3B82F6">
        <component :is="icon" />
      </el-icon>
      <h1 class="page-bar-title">{{ title }}</h1>
      <slot name="badge" />
    </div>
    <div class="page-bar-right">
      <slot name="actions" />
    </div>
  </div>
</template>

<script setup lang="ts">
defineProps<{
  title: string
  icon?: string
}>()
</script>

<style scoped>
.page-bar {
  height: 64px;
  background: #FFFFFF;
  border-bottom: 1px solid #E5E7EB;
  padding: 0 32px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-shrink: 0;
}

.page-bar-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.page-bar-title {
  font-family: 'Space Grotesk', 'Inter', sans-serif;
  font-size: 20px;
  font-weight: 600;
  color: #1F2937;
  margin: 0;
}

.page-bar-right {
  display: flex;
  align-items: center;
  gap: 12px;
}
</style>
```

- [ ] **Step 2: Commit**

```bash
git add src/components/common/PageBar.vue
git commit -m "feat: add PageBar component matching design 64px header"
```

---

### Task 3: Dashboard 骨架屏与双 Header 修复

**Files:**
- Modify: `src/views/Dashboard.vue`

- [ ] **Step 1: 移除 Dashboard 自定义 header 中的搜索和用户信息**

Dashboard.vue 有自己的 64px header（含搜索、通知、用户头像），这些功能已由 Layout.vue 的 header 提供。移除重复部分，改用 PageBar。

将 `dashboard-top-header` 改为：
```vue
<PageBar title="工作台" icon="HomeFilled" />
```

移除 `dashboard-top-header` 中的搜索框、通知铃铛、用户下拉（这些在 Layout header 已有）。

- [ ] **Step 2: 为统计卡片添加 v-loading**

在 stat cards 行 (`stats-row`) 和 patient table 添加 `v-loading="loading"` 指令。

- [ ] **Step 3: 验证 Dashboard 页面**

刷新页面，确认只有一个标题栏（Layout 的 48px + PageBar 的 64px），统计数据有 loading 效果。

- [ ] **Step 4: Commit**

```bash
git add src/views/Dashboard.vue
git commit -m "fix: remove duplicate dashboard header, add loading states"
```

---

### Task 4: CDR Dashboard 布局重构

**Files:**
- Modify: `src/views/cdr/index.vue`

- [ ] **Step 1: 用 PageBar 替换当前无标题状态**

设计稿期望：64px 标题栏 + 4 个数据类型统计卡片 + 2 个图表（录入趋势 + 数据分布）。

在 CDR index.vue 顶部添加：
```vue
<PageBar title="临床数据中心" icon="DataAnalysis">
  <template #actions>
    <span class="sync-time">数据同步: {{ lastSyncTime }}</span>
  </template>
</PageBar>
```

- [ ] **Step 2: 修改统计卡片内容**

当前卡片显示：今日同步、总患者、检验报告总数、待处理预警。
设计期望：检验报告数、诊断记录数、处方记录数、检查报告数。

修改统计卡片的数据结构和图标。

- [ ] **Step 3: 替换表格/时间轴为图表**

将当前的"同步状态表格"和"最近同步时间轴"替换为：
- 左侧：柱状图 - 数据录入趋势（按月）
- 右侧：水平条形图 - 数据类型分布

使用 ECharts 实现，参考 Dashboard.vue 中的图表代码模式。

- [ ] **Step 4: 验证 CDR 页面**

确认标题栏、统计卡片、图表布局与设计稿节点 `ObYOV` 一致。

- [ ] **Step 5: Commit**

```bash
git add src/views/cdr/index.vue
git commit -m "refactor: CDR dashboard layout to match design"
```

---

### Task 5: 健康预警页面卡片布局

**Files:**
- Modify: `src/views/HealthAlerts.vue`

- [ ] **Step 1: 用 PageBar 替换 PageHeader**

```vue
<PageBar title="健康预警" icon="Bell">
  <template #badge>
    <span class="alert-count-badge">{{ pendingCount }} 条待处理</span>
  </template>
</PageBar>
```

- [ ] **Step 2: 添加待处理数量红色 badge 样式**

```css
.alert-count-badge {
  background: #FEF2F2;
  color: #EF4444;
  padding: 2px 10px;
  border-radius: 4px;
  font-size: 13px;
  font-weight: 500;
}
```

- [ ] **Step 3: 将 el-table 预警列表改为卡片列表**

设计稿每个预警是一张卡片，左侧有 4px 彩色条（红/黄/蓝表示严重程度）。创建预警卡片组件：

```vue
<div class="alert-card" :class="'severity-' + alert.severity">
  <div class="alert-card-color-bar" />
  <div class="alert-card-body">
    <div class="alert-card-header">
      <span class="alert-indicator">{{ alert.indicatorName }}</span>
      <span class="alert-severity-tag">{{ severityLabel }}</span>
    </div>
    <div class="alert-card-info">
      <span>患者: {{ alert.patientName }}</span>
      <span>检测值: {{ alert.value }}</span>
      <span>正常范围: {{ alert.normalRange }}</span>
    </div>
    <div class="alert-card-footer">
      <span class="alert-time">{{ alert.time }}</span>
      <el-button size="small" type="primary" @click="handleAlert(alert)">处理</el-button>
    </div>
  </div>
</div>
```

- [ ] **Step 4: 验证健康预警页面**

确认标题栏有红色 badge、预警列表为卡片式、每张卡片有左侧颜色条。

- [ ] **Step 5: Commit**

```bash
git add src/views/HealthAlerts.vue
git commit -m "refactor: health alerts to card-based layout matching design"
```

---

### Task 6: 随访列表页面统一

**Files:**
- Modify: `src/views/followup/index.vue`

- [ ] **Step 1: 替换页面标题为 PageBar**

```vue
<PageBar title="随访管理" icon="Calendar">
  <template #actions>
    <el-button @click="$router.push('/followup/templates')">
      <el-icon><Tickets /></el-icon>
      模板管理
    </el-button>
    <el-button type="primary" @click="handleCreate">
      <el-icon><Plus /></el-icon>
      新建随访
    </el-button>
  </template>
</PageBar>
```

- [ ] **Step 2: 验证页面**

确认标题栏与设计稿节点 `8U6A7` 的 header 结构一致。

- [ ] **Step 3: Commit**

```bash
git add src/views/followup/index.vue
git commit -m "style: followup list page header use PageBar"
```

---

### Task 7: 其他页面统一使用 PageBar

**Files:**
- Modify: `src/views/patient/index.vue`
- Modify: `src/views/questionnaire/index.vue`
- Modify: `src/views/special-disease/index.vue`
- Modify: `src/views/AIAnalysis.vue`
- Modify: `src/views/Profile.vue`

- [ ] **Step 1: 逐个替换各页面的标题实现**

每个页面替换现有的 `PageHeader` 或内联 `.page-header` 为 `PageBar`，使用对应的图标和标题文本。确保右侧操作按钮也放入 `#actions` slot。

涉及页面和图标：
- 患者管理: `icon="User"`, title 来自 i18n
- 问卷管理: `icon="Document"`, title 来自 i18n
- 专病管理: `icon="Stethoscope"`, title 来自 i18n
- AI 分析: `icon="MagicStick"`, title 来自 i18n
- 个人中心: `icon="User"`, title 来自 i18n

- [ ] **Step 2: 验证所有页面**

逐页导航，确认每个页面都有统一的 64px 标题栏。

- [ ] **Step 3: Commit**

```bash
git add src/views/patient/index.vue src/views/questionnaire/index.vue src/views/special-disease/index.vue src/views/AIAnalysis.vue src/views/Profile.vue
git commit -m "style: unify all page headers with PageBar component"
```

---

### Task 8: 全局构建验证与最终检查

**Files:**
- All modified files

- [ ] **Step 1: 运行构建验证**

```bash
cd frontend/web-admin && npx vite build --mode development
```

确保无编译错误。

- [ ] **Step 2: 浏览器逐页验证**

在浏览器中逐个访问以下页面，确认设计一致性：
1. `/` Dashboard - 骨架屏 + 统一标题
2. `/patient` - PageBar 标题
3. `/special-disease` - PageBar 标题
4. `/followup` - PageBar + 模板管理按钮
5. `/cdr` - 新布局 + 图表
6. `/questionnaire` - PageBar 标题
7. `/health-alerts` - 卡片布局 + 红色 badge
8. `/ai-analysis` - PageBar 标题
9. `/config-center` - PageBar 标题

- [ ] **Step 3: Final commit**

```bash
git add -A
git commit -m "style: complete design implementation alignment"
```
