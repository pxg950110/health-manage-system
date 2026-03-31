# Plan 2: Dashboard + 患者管理 (P1)

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 重写 Dashboard 仪表盘和患者管理（列表+详情）3个页面，使其与设计稿像素级一致。

**Architecture:** Dashboard 使用 StatCard 组件展示统计、专病快捷入口网格、待办任务列表和数据趋势图。患者列表使用标准列表页模式（PageHeader + SearchBar + 表格 + 分页）。患者详情使用左右分栏布局。

**Tech Stack:** Vue 3 + TypeScript, Element Plus, ECharts, Lucide Icons

**Design Reference:** `design-pencil/web-admin.pen` — Dashboard (ZOiQU), Patient List (zEAFj), Patient Detail (va2JM)

**Prerequisites:** Plan 1 已完成（StatCard、PageHeader、SearchBar 组件可用）

---

## File Structure

| Action | File | Responsibility |
|--------|------|---------------|
| Modify | `frontend/web-admin/src/views/Dashboard.vue` | 主仪表盘页面 |
| Create | `frontend/web-admin/src/mock/patient.ts` | 患者 Mock 数据 |
| Modify | `frontend/web-admin/src/views/patient/index.vue` | 患者列表页 |
| Modify | `frontend/web-admin/src/views/patient/detail.vue` | 患者详情页 |

---

### Task 1: 创建患者 Mock 数据

**Files:**
- Create: `frontend/web-admin/src/mock/patient.ts`

- [ ] **Step 1: 创建 Mock 数据**

包含：至少20个患者记录、患者详情数据（基本信息、病历、过敏史、家族史、随访记录）。

关键数据结构：
```typescript
interface MockPatient {
  id: string
  name: string
  gender: '男' | '女'
  age: number
  phone: string
  idCard: string
  diseases: string[]
  riskLevel: 'high' | 'medium' | 'low'
  status: 'active' | 'inactive' | 'discharged'
  lastFollowup: string
  avatar?: string
  address: string
  emergencyContact: string
  emergencyPhone: string
  allergies: string[]
  familyHistory: string[]
  bloodType: string
}
```

- [ ] **Step 2: Commit**

```bash
git add frontend/web-admin/src/mock/patient.ts
git commit -m "feat: add patient mock data"
```

---

### Task 2: 重写 Dashboard 页面

**Files:**
- Modify: `frontend/web-admin/src/views/Dashboard.vue`

- [ ] **Step 1: 实现统计卡片行**

设计稿(ZOiQU)显示4个统计卡片：总患者数(12,846)、活跃随访(342)、健康预警(28)、本月新增(156)。

使用 Plan 1 创建的 StatCard 组件，4个横排：

```vue
<div class="stats-row">
  <StatCard title="总患者数" :value="12846" :icon="Users" :trend="5.2" trend-label="较上月" color="#3B82F6" />
  <StatCard title="活跃随访" :value="342" :icon="ClipboardList" :trend="3.1" trend-label="较上月" color="#22C55E" />
  <StatCard title="健康预警" :value="28" :icon="Bell" :trend="-10" trend-label="较上月" color="#F59E0B" />
  <StatCard title="本月新增" :value="156" :icon="UserPlus" :trend="8.3" trend-label="较上月" color="#8B5CF6" />
</div>
```

样式：`display: grid; grid-template-columns: repeat(4, 1fr); gap: 24px;`

- [ ] **Step 2: 实现专病快捷入口网格**

6个专病卡片（COPD、高血压、糖尿病、脑卒中、冠心病、慢性肾病），每个卡片包含：
- 左侧：图标 + 专病名称
- 右侧：患者数量 + 趋势箭头

使用 `display: grid; grid-template-columns: repeat(3, 1fr); gap: 16px;`

数据来源：`src/mock/dashboard.ts` 的 `diseaseQuickAccess`

- [ ] **Step 3: 实现待办任务列表**

右侧面板显示5条待办任务，每条包含：
- 优先级色点（红/黄/蓝）
- 患者姓名 + 任务描述
- 任务类型标签
- 日期

数据来源：`src/mock/dashboard.ts` 的 `pendingTasks`

- [ ] **Step 4: 实现数据趋势图**

底部左侧：使用 ECharts 折线图展示近6个月患者数和随访数趋势。

图表配置要点：
- 双Y轴（左：患者数，右：随访数）
- 蓝色实线 #3B82F6（患者数）
- 绿色虚线 #22C55E（随访数）
- 圆角区域填充
- 网格线 #E5E7EB

- [ ] **Step 5: 实现最近活动列表**

底部右侧：5条最近活动，每条包含：
- 操作图标
- 用户 + 动作 + 目标
- 时间

- [ ] **Step 6: 页面整体布局**

```css
.dashboard {
  padding: 0; /* 由 Layout 的 app-main 提供 24px */
}
.stats-row { margin-bottom: 24px; }
.main-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 24px;
  margin-bottom: 24px;
}
.bottom-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
}
```

- [ ] **Step 7: 验证页面渲染**

Run: `cd frontend/web-admin && npm run dev`
浏览器访问 http://localhost:3000/，对比设计稿截图

- [ ] **Step 8: Commit**

```bash
git add frontend/web-admin/src/views/Dashboard.vue
git commit -m "feat: rewrite Dashboard page to match design spec"
```

---

### Task 3: 重写患者列表页

**Files:**
- Modify: `frontend/web-admin/src/views/patient/index.vue`

- [ ] **Step 1: 实现页面标题区域**

使用 PageHeader 组件：
- 标题：患者管理
- 描述：管理所有患者的基本信息和健康档案
- 操作按钮：新增患者(主按钮) + 导入(次按钮)

- [ ] **Step 2: 实现筛选栏**

搜索框 + 筛选条件行：
- SearchBar 组件（搜索姓名/手机号）
- 性别下拉筛选（el-select）
- 病种下拉筛选（多选）
- 风险等级筛选（高/中/低）
- 状态筛选（在管/停管/出院）

- [ ] **Step 3: 实现数据表格**

设计稿(zEAFj)表格列：
1. 姓名 - 含圆形头像 + 姓名 + ID
2. 性别 - 标签显示
3. 年龄 - 数字
4. 联系方式 - 手机号
5. 主要病种 - 多个标签(el-tag)
6. 风险等级 - 彩色标签(高/中/低)
7. 最近随访 - 日期
8. 状态 - 彩色标签
9. 操作 - 查看/编辑/删除按钮

使用 Element Plus `<el-table>` 组件，数据来源 `src/mock/patient.ts`。

- [ ] **Step 4: 实现分页器**

`<el-pagination>` 组件，总条数20+条，每页10条。

- [ ] **Step 5: 实现筛选交互**

- 搜索框输入时过滤患者列表
- 下拉筛选时过滤对应字段
- 重置按钮清空所有筛选

- [ ] **Step 6: 验证页面渲染**

浏览器访问 http://localhost:3000/patient，对比设计稿截图

- [ ] **Step 7: Commit**

```bash
git add frontend/web-admin/src/views/patient/index.vue
git commit -m "feat: rewrite Patient List page to match design spec"
```

---

### Task 4: 重写患者详情页

**Files:**
- Modify: `frontend/web-admin/src/views/patient/detail.vue`

- [ ] **Step 1: 实现顶部信息栏**

- 返回按钮(左箭头 + "返回列表")
- 患者姓名(h2)
- 状态标签(el-tag)
- 右侧操作按钮(编辑 + 新增随访 + 导出)

- [ ] **Step 2: 实现左右分栏布局**

```css
.patient-detail {
  display: grid;
  grid-template-columns: 320px 1fr;
  gap: 24px;
}
```

- [ ] **Step 3: 实现左侧信息卡片**

白色卡片包含：
- 头像(80px圆形)
- 姓名(h3) + ID
- 基本信息列表（性别、年龄、联系方式、身份证、地址、血型）
- 标签区域（病种标签、过敏标签）
- 紧急联系人信息

- [ ] **Step 4: 实现右侧 Tab 区域**

使用 `<el-tabs>` 组件，Tab 列表：
1. **概览** - 关键指标卡片（最近血压、血糖、体重）+ 最近随访摘要
2. **病历记录** - 时间线形式的病历列表
3. **过敏史** - 过敏原列表 + 过敏类型 + 严重程度
4. **家族史** - 家族疾病记录列表
5. **随访记录** - 随访记录时间线

- [ ] **Step 5: 实现概览 Tab 内容**

3个指标卡片横排：
- 最近血压（如 138/86 mmHg）
- 最近血糖（如 7.2 mmol/L）
- 最近体重（如 72.5 kg）

每个卡片：指标名 + 数值(大字) + 日期 + 趋势箭头

- [ ] **Step 6: 验证页面渲染**

浏览器访问 http://localhost:3000/patient/P001，对比设计稿截图

- [ ] **Step 7: Commit**

```bash
git add frontend/web-admin/src/views/patient/detail.vue
git commit -m "feat: rewrite Patient Detail page to match design spec"
```

---

### Task 5: 最终验证

- [ ] **Step 1: 完整走查所有3个页面**

1. Dashboard：统计卡片、专病入口、待办任务、趋势图、最近活动
2. 患者列表：搜索筛选、表格数据、分页、操作按钮
3. 患者详情：信息卡片、Tab切换、各Tab内容

- [ ] **Step 2: 最终 commit**

```bash
git add -A
git commit -m "feat: complete Plan 2 - Dashboard and Patient pages aligned with design"
```
