# Plan 4: CDR + 预警 + 配置中心 + 其他页面 (P3)

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 实现9个页面：CDR模块（仪表盘、检验报告、处方、诊断记录）、预警管理（列表、详情）、配置中心（首页、字典详情、员工管理）、AI分析、个人中心。

**Architecture:** 所有页面遵循 Plan 2/3 建立的设计模式。CDR模块使用 Dashboard + 列表页模式。预警使用列表+详情模式。配置中心使用子菜单布局+列表+详情。AI分析使用左右分栏。个人中心使用左侧信息卡片+右侧Tab。

**Tech Stack:** Vue 3 + TypeScript, Element Plus, ECharts, Lucide Icons

**Design Reference:** `design-pencil/web-admin.pen` — CDR Dashboard (ObYOV), CDR Lab Reports (l2BuV), CDR Prescriptions (23SId), CDR Diagnosis (ufzFf), Health Alerts (wE2X5), Alert Detail (DgKBh), Config Center (XHIhu), Config Dictionary (0leVz), Config Staff (BDOo9), AI Analysis (3XDR8), Profile (lTtf7)

**Prerequisites:** Plan 1 已完成（StatCard、PageHeader、SearchBar 组件可用）

---

## File Structure

| Action | File | Responsibility |
|--------|------|---------------|
| Create | `frontend/web-admin/src/mock/cdr.ts` | CDR Mock 数据 |
| Create | `frontend/web-admin/src/mock/alert.ts` | 预警 Mock 数据 |
| Create | `frontend/web-admin/src/mock/config.ts` | 配置 Mock 数据 |
| Modify | `frontend/web-admin/src/views/cdr/index.vue` | CDR 仪表盘 |
| Modify | `frontend/web-admin/src/views/cdr/lab-report/index.vue` | 检验报告列表 |
| Modify | `frontend/web-admin/src/views/cdr/prescription.vue` | 处方管理 |
| Modify | `frontend/web-admin/src/views/cdr/diagnosis.vue` | 诊断记录 |
| Modify | `frontend/web-admin/src/views/HealthAlerts.vue` → 移动到 `frontend/web-admin/src/views/alert/index.vue` | 预警列表 |
| Modify | `frontend/web-admin/src/views/alert/detail.vue` | 预警详情 |
| Modify | `frontend/web-admin/src/views/config-center/layout/ConfigCenterLayout.vue` | 配置中心布局 |
| Modify | `frontend/web-admin/src/views/config-center/dictionary/list/index.vue` | 字典详情 |
| Create | `frontend/web-admin/src/views/config-center/staff/index.vue` | 员工管理 |
| Create | `frontend/web-admin/src/views/ai/index.vue` | AI 分析 |
| Create | `frontend/web-admin/src/views/profile/index.vue` | 个人中心 |
| Modify | `frontend/web-admin/src/router/index.ts` | 添加新路由 |

---

### Task 1: 创建 CDR/预警/配置 Mock 数据

**Files:**
- Create: `frontend/web-admin/src/mock/cdr.ts`
- Create: `frontend/web-admin/src/mock/alert.ts`
- Create: `frontend/web-admin/src/mock/config.ts`

- [ ] **Step 1: 创建 CDR Mock 数据**

```typescript
// CDR统计
export const cdrStats = { totalLabs: 45623, abnormalReports: 342, prescriptions: 12893, diagnosisRecords: 23456 }
// 检验报告列表(20+条)
export const labReports: MockLabReport[]
// 处方列表(20+条)
export const prescriptions: MockPrescription[]
// 诊断记录列表(20+条)
export const diagnosisRecords: MockDiagnosisRecord[]
// 检验趋势数据
export const labTrendData
// 常用检验项目排行
export const topLabItems
```

- [ ] **Step 2: 创建预警 Mock 数据**

```typescript
// 预警统计
export const alertStats = { total: 28, pending: 12, processed: 16, todayNew: 5 }
// 预警列表(20+条)
export const alertList: MockAlert[]
// 预警详情
export const alertDetailData
```

- [ ] **Step 3: 创建配置 Mock 数据**

```typescript
// 员工列表(20+条)
export const staffList: MockStaff[]
// 字典列表和详情
export const dictionaryData
```

- [ ] **Step 4: Commit**

```bash
git add frontend/web-admin/src/mock/cdr.ts frontend/web-admin/src/mock/alert.ts frontend/web-admin/src/mock/config.ts
git commit -m "feat: add CDR, Alert, Config mock data"
```

---

### Task 2: 重写 CDR 仪表盘

**Files:**
- Modify: `frontend/web-admin/src/views/cdr/index.vue`

- [ ] **Step 1: 实现统计卡片**

设计稿(ObYOV)：4个统计卡片
- 总检验数(45,623)
- 异常报告(342) - 红色
- 处方数(12,893)
- 诊断记录(23,456)

- [ ] **Step 2: 实现检验趋势图**

左侧折线图：近12个月检验量和异常率。

- [ ] **Step 3: 实现最近异常报告列表**

右侧：5条最近异常报告，每条含：
- 患者姓名 + 检验项目
- 异常值(红色) vs 参考值
- 报告日期

- [ ] **Step 4: 实现常用检验项目排行**

底部：5个常用检验项目，进度条展示占比。

- [ ] **Step 5: Commit**

```bash
git add frontend/web-admin/src/views/cdr/index.vue
git commit -m "feat: rewrite CDR Dashboard to match design spec"
```

---

### Task 3: 重写 CDR 检验报告列表

**Files:**
- Modify: `frontend/web-admin/src/views/cdr/lab-report/index.vue`

- [ ] **Step 1: 实现标准列表页**

设计稿(l2BuV)：
- PageHeader：标题"检验报告"
- 筛选栏：搜索 + 日期范围 + 异常标记筛选
- 表格列：报告编号、患者姓名、检验项目、结果、参考值、异常标记(红色标签)、报告日期、操作
- 分页器

异常标记列使用红色 `<el-tag type="danger">` 高亮异常值。

- [ ] **Step 2: Commit**

```bash
git add frontend/web-admin/src/views/cdr/lab-report/index.vue
git commit -m "feat: rewrite CDR Lab Reports to match design spec"
```

---

### Task 4: 重写 CDR 处方管理

**Files:**
- Modify: `frontend/web-admin/src/views/cdr/prescription.vue`

- [ ] **Step 1: 实现标准列表页**

设计稿(23SId)：
- 筛选栏：搜索 + 科室 + 日期范围
- 表格列：处方号、患者姓名、药品名称、剂量、频次、开方医生、日期
- 分页器

- [ ] **Step 2: Commit**

```bash
git add frontend/web-admin/src/views/cdr/prescription.vue
git commit -m "feat: rewrite CDR Prescriptions to match design spec"
```

---

### Task 5: 重写 CDR 诊断记录

**Files:**
- Modify: `frontend/web-admin/src/views/cdr/diagnosis.vue`

- [ ] **Step 1: 实现标准列表页**

设计稿(ufzFf)：
- 筛选栏：搜索 + 诊断类型 + 日期范围
- 表格列：诊断ID、患者姓名、诊断名称、ICD编码、诊断类型(标签)、诊断医生、日期
- 分页器

- [ ] **Step 2: Commit**

```bash
git add frontend/web-admin/src/views/cdr/diagnosis.vue
git commit -m "feat: rewrite CDR Diagnosis Records to match design spec"
```

---

### Task 6: 重写健康预警列表

**Files:**
- 修改或新建: `frontend/web-admin/src/views/alert/index.vue`
- 也可保持现有: `frontend/web-admin/src/views/HealthAlerts.vue`（根据路由配置选择）

- [ ] **Step 1: 实现统计行 + 列表页**

设计稿(wE2X5)：
- 4个统计卡片：总预警(28)、待处理(12)、已处理(16)、今日新增(5)
- 筛选栏：搜索 + 级别(高/中/低) + 状态 + 类型
- 表格列：预警标题、患者姓名、级别(彩色标签)、类型、状态(标签)、触发时间、操作

级别颜色：
- 高：红色 #EF4444
- 中：黄色 #F59E0B
- 低：蓝色 #3B82F6

- [ ] **Step 2: Commit**

```bash
git add frontend/web-admin/src/views/alert/index.vue
git commit -m "feat: rewrite Health Alerts page to match design spec"
```

---

### Task 7: 重写预警详情页

**Files:**
- Modify: `frontend/web-admin/src/views/alert/detail.vue`

- [ ] **Step 1: 实现预警详情页**

设计稿(DgKBh)：
- 顶部：预警信息卡片（标题、级别徽章、状态、触发时间）
- 中部左：患者信息摘要卡片
- 中部右：预警内容详情
- 底部：处理记录时间线 + 处理操作表单

- [ ] **Step 2: Commit**

```bash
git add frontend/web-admin/src/views/alert/detail.vue
git commit -m "feat: rewrite Alert Detail page to match design spec"
```

---

### Task 8: 重写配置中心首页

**Files:**
- Modify: `frontend/web-admin/src/views/config-center/layout/ConfigCenterLayout.vue`

- [ ] **Step 1: 确认配置中心子菜单结构**

设计稿(XHIhu)子菜单项：
- 系统概览（Dashboard）
- 字典管理
- 临床指南
- 术语管理
- 员工管理
- 科室管理
- 标签管理
- AI模型配置

左侧子菜单 + 右侧内容区布局已实现。确认子菜单与设计稿一致。

- [ ] **Step 2: 实现配置中心首页内容**

统计概览：配置项数量 + 最近变更列表

- [ ] **Step 3: Commit**

```bash
git add frontend/web-admin/src/views/config-center/
git commit -m "feat: update Config Center to match design spec"
```

---

### Task 9: 重写字典详情页

**Files:**
- Modify: `frontend/web-admin/src/views/config-center/dictionary/list/index.vue`

- [ ] **Step 1: 实现字典管理页面**

设计稿(0leVz)：
- 顶部：字典名称 + 返回按钮 + 操作按钮(新增条目/导入/导出)
- 左侧：字典条目列表（可搜索）
- 右侧：选中条目的详情编辑表单

- [ ] **Step 2: Commit**

```bash
git add frontend/web-admin/src/views/config-center/dictionary/list/index.vue
git commit -m "feat: rewrite Config Dictionary Detail to match design spec"
```

---

### Task 10: 实现员工管理页

**Files:**
- Create: `frontend/web-admin/src/views/config-center/staff/index.vue`

- [ ] **Step 1: 实现标准列表页**

设计稿(BDOo9)：
- PageHeader：标题"员工管理" + 新增员工按钮
- 筛选栏：搜索 + 科室 + 角色 + 状态
- 表格列：姓名(含头像)、工号、科室、角色(标签)、状态(标签)、入职日期、操作(编辑/删除)
- 分页器

- [ ] **Step 2: Commit**

```bash
git add frontend/web-admin/src/views/config-center/staff/index.vue
git commit -m "feat: implement Config Staff Management page"
```

---

### Task 11: 实现 AI 分析页

**Files:**
- Create: `frontend/web-admin/src/views/ai/index.vue`

- [ ] **Step 1: 实现 AI 分析页**

设计稿(3XDR8)：
- 左侧(60%)：对话式交互界面
  - 消息列表（用户提问 + AI回答）
  - 底部输入框 + 发送按钮
- 右侧(40%)：分析结果面板
  - 图表展示（饼图/柱图）
  - 建议列表
  - 导出报告按钮

使用 Mock 数据展示预设的对话和分析结果。

- [ ] **Step 2: Commit**

```bash
git add frontend/web-admin/src/views/ai/index.vue
git commit -m "feat: implement AI Analysis page"
```

---

### Task 12: 实现个人中心页

**Files:**
- Create: `frontend/web-admin/src/views/profile/index.vue`

- [ ] **Step 1: 实现个人中心页**

设计稿(lTtf7)：
- 左侧：用户信息卡片
  - 头像(80px圆形) + 姓名 + 角色
  - 基本信息（部门、邮箱、电话、入职日期）
  - 编辑按钮
- 右侧 Tab 区域：
  1. **基本信息** - 可编辑的个人信息表单
  2. **安全设置** - 修改密码 + 两步验证开关
  3. **通知偏好** - 邮件/短信/站内通知开关

- [ ] **Step 2: Commit**

```bash
git add frontend/web-admin/src/views/profile/index.vue
git commit -m "feat: implement Profile page"
```

---

### Task 13: 更新路由配置

**Files:**
- Modify: `frontend/web-admin/src/router/index.ts`

- [ ] **Step 1: 添加/更新新页面的路由**

需要确认的路由：
- `/ai` → `src/views/ai/index.vue`
- `/profile` → `src/views/profile/index.vue`
- 确认预警列表路由指向正确的组件
- 确认配置中心子路由

确保路由 meta 包含正确的 title、icon、showInMenu、order。

- [ ] **Step 2: Commit**

```bash
git add frontend/web-admin/src/router/index.ts
git commit -m "fix: update routes for new pages"
```

---

### Task 14: 最终验证

- [ ] **Step 1: 完整走查所有9个页面**

1. CDR 仪表盘 - 统计卡片、趋势图、异常报告
2. CDR 检验报告 - 列表、筛选、异常高亮
3. CDR 处方 - 列表、筛选
4. CDR 诊断记录 - 列表、筛选
5. 健康预警 - 统计、列表、筛选
6. 预警详情 - 信息卡片、时间线、处理表单
7. 配置中心 - 子菜单、首页
8. 字典详情 - 左右分栏
9. 员工管理 - 列表、筛选
10. AI 分析 - 对话界面、结果面板
11. 个人中心 - 信息卡片、Tab

- [ ] **Step 2: 全局验证**

1. 所有页面从侧边栏可正常导航
2. 所有页面暗色模式正常
3. 侧边栏折叠时所有页面布局正常
4. Mock 数据正常加载

- [ ] **Step 3: 最终 commit**

```bash
git add -A
git commit -m "feat: complete Plan 4 - CDR, Alerts, Config, AI, Profile pages aligned with design"
```
