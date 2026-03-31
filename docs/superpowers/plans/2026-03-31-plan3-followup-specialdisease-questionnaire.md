# Plan 3: 随访 + 专病 + 问卷管理 (P2)

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 实现8个页面：随访管理（列表、详情、模板）、专病管理（仪表盘、记录、评估、详情）、问卷管理（列表），使其与设计稿像素级一致。

**Architecture:** 随访和专病管理使用列表页+详情页模式。专病仪表盘使用Dashboard模式（统计卡片+网格+列表）。问卷使用标准列表页。所有页面使用 Plan 1 的全局组件。

**Tech Stack:** Vue 3 + TypeScript, Element Plus, ECharts, Lucide Icons

**Design Reference:** `design-pencil/web-admin.pen` — Followup List (8U6A7), Followup Detail (tIKoR), Followup Templates (KlOvV), Special Disease Dashboard (j3Ohs), Special Disease Records (1bWJu), Special Disease Assessment (AftAY), Special Disease Detail (Hbw6m), Questionnaire List (7oMT7)

**Prerequisites:** Plan 1 已完成（StatCard、PageHeader、SearchBar 组件可用）

---

## File Structure

| Action | File | Responsibility |
|--------|------|---------------|
| Create | `frontend/web-admin/src/mock/followup.ts` | 随访 Mock 数据 |
| Create | `frontend/web-admin/src/mock/special-disease.ts` | 专病 Mock 数据 |
| Create | `frontend/web-admin/src/mock/questionnaire.ts` | 问卷 Mock 数据 |
| Modify | `frontend/web-admin/src/views/followup/index.vue` | 随访列表页 |
| Modify | `frontend/web-admin/src/views/followup/record.vue` | 随访详情页 |
| Create/Modify | `frontend/web-admin/src/views/followup/templates.vue` | 随访模板页 |
| Create/Modify | `frontend/web-admin/src/views/special-disease/dashboard.vue` | 专病仪表盘 |
| Create/Modify | `frontend/web-admin/src/views/special-disease/records.vue` | 专病记录页 |
| Create/Modify | `frontend/web-admin/src/views/special-disease/assessment.vue` | 专病评估页 |
| Create/Modify | `frontend/web-admin/src/views/special-disease/detail.vue` | 专病详情页 |
| Modify | `frontend/web-admin/src/views/questionnaire/index.vue` | 问卷列表页 |

---

### Task 1: 创建随访 Mock 数据

**Files:**
- Create: `frontend/web-admin/src/mock/followup.ts`

- [ ] **Step 1: 创建随访 Mock 数据**

包含：
- 随访计划列表（20+条，含患者名、随访类型、计划日期、状态、执行人、结果摘要）
- 随访详情（患者信息、随访表单、历史记录）
- 随访模板列表（10+个模板，含名称、描述、适用病种、问题数）

状态：待随访、进行中、已完成、已超期

- [ ] **Step 2: Commit**

```bash
git add frontend/web-admin/src/mock/followup.ts
git commit -m "feat: add followup mock data"
```

---

### Task 2: 重写随访列表页

**Files:**
- Modify: `frontend/web-admin/src/views/followup/index.vue`

- [ ] **Step 1: 实现页面结构**

设计稿(8U6A7)布局：
- PageHeader：标题"随访管理" + 新增随访按钮
- 筛选栏：搜索 + 状态筛选(待随访/进行中/已完成/已超期) + 日期范围 + 病种筛选
- 数据表格：患者姓名、随访类型、计划日期、状态(彩色标签)、执行人、结果摘要、操作
- 分页器

- [ ] **Step 2: 实现状态标签颜色**

- 待随访：蓝色 el-tag type="info"
- 进行中：橙色 el-tag type="warning"
- 已完成：绿色 el-tag type="success"
- 已超期：红色 el-tag type="danger"

- [ ] **Step 3: 实现筛选交互**

搜索 + 各下拉筛选联动过滤 Mock 数据。

- [ ] **Step 4: Commit**

```bash
git add frontend/web-admin/src/views/followup/index.vue
git commit -m "feat: rewrite Followup List page to match design spec"
```

---

### Task 3: 重写随访详情页

**Files:**
- Modify: `frontend/web-admin/src/views/followup/record.vue`

- [ ] **Step 1: 实现顶部患者信息摘要**

设计稿(tIKoR)：
- 返回按钮 + "随访详情"标题
- 患者信息行：头像 + 姓名 + 病种标签 + 随访类型

- [ ] **Step 2: 实现随访表单区域**

可编辑的随访表单：
- 基本情况：身高、体重、BMI（自动计算）
- 生命体征：血压(收缩压/舒张压)、心率、体温
- 专科指标：根据病种动态展示
- 生活方式：吸烟、饮酒、运动、饮食
- 用药情况：当前用药列表
- 医生建议：文本区域

- [ ] **Step 3: 实现底部随访历史时间线**

使用 `<el-timeline>` 组件，显示历史随访记录。

- [ ] **Step 4: Commit**

```bash
git add frontend/web-admin/src/views/followup/record.vue
git commit -m "feat: rewrite Followup Detail page to match design spec"
```

---

### Task 4: 实现随访模板页

**Files:**
- Create/Modify: `frontend/web-admin/src/views/followup/templates.vue`

- [ ] **Step 1: 实现模板列表页**

设计稿(KlOvV)：
- PageHeader：标题"随访模板" + 新建模板按钮
- 左侧分类列表：通用模板、高血压模板、糖尿病模板、COPD模板等
- 右侧模板卡片网格：每个卡片包含模板名称、描述、适用病种标签、问题数、编辑/预览按钮

使用 `grid-template-columns: repeat(3, 1fr)` 布局。

- [ ] **Step 2: Commit**

```bash
git add frontend/web-admin/src/views/followup/templates.vue
git commit -m "feat: implement Followup Templates page"
```

---

### Task 5: 创建专病 Mock 数据

**Files:**
- Create: `frontend/web-admin/src/mock/special-disease.ts`

- [ ] **Step 1: 创建专病 Mock 数据**

包含：
- 专病统计（总专病数、在管患者、本月评估、高危患者）
- 6种专病概览（COPD、哮喘、高血压、糖尿病、脑卒中、冠心病）
- 专病患者记录列表（20+条）
- 评估数据（表单 + 雷达图数据）
- 指标趋势数据（折线图数据）

- [ ] **Step 2: Commit**

```bash
git add frontend/web-admin/src/mock/special-disease.ts
git commit -m "feat: add special disease mock data"
```

---

### Task 6: 重写专病仪表盘

**Files:**
- Create/Modify: `frontend/web-admin/src/views/special-disease/dashboard.vue`

- [ ] **Step 1: 实现统计卡片行**

设计稿(j3Ohs)：4个统计卡片
- 总专病数(6种) - Database 图标
- 在管患者(10,846) - Users 图标
- 本月评估(328) - ClipboardCheck 图标
- 高危患者(156) - AlertTriangle 图标

- [ ] **Step 2: 实现专病类型网格**

6个专病卡片，每个包含：
- 左侧图标(对应颜色圆形背景)
- 专病名称 + 患者数量
- 右侧趋势百分比

卡片使用 `grid-template-columns: repeat(3, 1fr)` 布局。

- [ ] **Step 3: 实现高危患者预警列表**

右侧面板，显示高危患者列表：
- 患者姓名 + 专病类型
- 风险指标 + 变化趋势
- 操作按钮(查看/评估)

- [ ] **Step 4: Commit**

```bash
git add frontend/web-admin/src/views/special-disease/dashboard.vue
git commit -m "feat: rewrite Special Disease Dashboard to match design spec"
```

---

### Task 7: 重写专病记录页

**Files:**
- Create/Modify: `frontend/web-admin/src/views/special-disease/records.vue`

- [ ] **Step 1: 实现标准列表页模式**

设计稿(1bWJu)：
- PageHeader：标题"专病记录"
- 筛选栏：搜索 + 专病类型(下拉) + 风险等级(高/中/低)
- 表格列：患者姓名、专病类型(彩色标签)、确诊日期、风险等级(彩色标签)、最近评估日期、依从性评分(进度条)、操作
- 分页器

- [ ] **Step 2: 实现风险等级颜色**

- 高风险：红色 #EF4444
- 中风险：黄色 #F59E0B
- 低风险：绿色 #22C55E

- [ ] **Step 3: Commit**

```bash
git add frontend/web-admin/src/views/special-disease/records.vue
git commit -m "feat: rewrite Special Disease Records page to match design spec"
```

---

### Task 8: 重写专病评估页

**Files:**
- Create/Modify: `frontend/web-admin/src/views/special-disease/assessment.vue`

- [ ] **Step 1: 实现评估页面结构**

设计稿(AftAY)：
- 顶部：患者信息卡片(头像+姓名+专病标签) + 评估类型选择
- 中部：评估表单（动态表单，根据专病类型展示不同指标）
- 底部左：评估结果雷达图(ECharts)
- 底部右：风险评分 + 建议列表

- [ ] **Step 2: 实现雷达图**

使用 ECharts radar 类型图表，展示6维评估指标：
- 症状控制、用药依从、生活方式、心理状态、自我管理、并发症风险

- [ ] **Step 3: Commit**

```bash
git add frontend/web-admin/src/views/special-disease/assessment.vue
git commit -m "feat: rewrite Special Disease Assessment page to match design spec"
```

---

### Task 9: 重写专病详情页

**Files:**
- Create/Modify: `frontend/web-admin/src/views/special-disease/detail.vue`

- [ ] **Step 1: 实现患者专病详情页**

设计稿(Hbw6m)：
- 顶部：返回按钮 + 患者姓名 + 专病标签 + 操作按钮
- 左侧：患者基本信息卡片
- 右侧 Tab 区域：
  1. **概览** - 专病摘要 + 关键指标
  2. **指标趋势** - 折线图(近12个月) + 关键指标列表
  3. **随访记录** - 随访时间线
  4. **用药记录** - 当前用药 + 历史用药

- [ ] **Step 2: 实现指标趋势 Tab**

ECharts 折线图，展示专病相关指标趋势：
- 双Y轴（如：血压值 + 心率）
- 带圆点标记的线条
- 工具提示显示具体数值

- [ ] **Step 3: Commit**

```bash
git add frontend/web-admin/src/views/special-disease/detail.vue
git commit -m "feat: rewrite Special Disease Detail page to match design spec"
```

---

### Task 10: 创建问卷 Mock 数据 + 重写问卷列表页

**Files:**
- Create: `frontend/web-admin/src/mock/questionnaire.ts`
- Modify: `frontend/web-admin/src/views/questionnaire/index.vue`

- [ ] **Step 1: 创建问卷 Mock 数据**

包含10+个问卷记录：
```typescript
interface MockQuestionnaire {
  id: string
  name: string
  type: '随访' | '评估' | '筛查' | '满意度'
  questionCount: number
  createDate: string
  status: 'active' | 'draft' | 'archived'
  responseCount: number
}
```

- [ ] **Step 2: 实现问卷列表页**

设计稿(7oMT7)：
- PageHeader：标题"问卷管理" + 新建问卷按钮
- 筛选栏：搜索 + 类型筛选 + 状态筛选
- 表格列：问卷名称、类型(标签)、问题数、创建日期、状态(标签)、填写数、操作(编辑/复制/预览/删除)
- 分页器

- [ ] **Step 3: Commit**

```bash
git add frontend/web-admin/src/mock/questionnaire.ts frontend/web-admin/src/views/questionnaire/index.vue
git commit -m "feat: rewrite Questionnaire List page to match design spec"
```

---

### Task 11: 最终验证

- [ ] **Step 1: 完整走查所有8个页面**

1. 随访列表 - 筛选、表格、分页
2. 随访详情 - 表单、时间线
3. 随访模板 - 分类、卡片网格
4. 专病仪表盘 - 统计卡片、专病网格、预警列表
5. 专病记录 - 筛选、表格
6. 专病评估 - 表单、雷达图
7. 专病详情 - Tab切换、指标趋势
8. 问卷列表 - 筛选、表格

- [ ] **Step 2: 最终 commit**

```bash
git add -A
git commit -m "feat: complete Plan 3 - Followup, Special Disease, Questionnaire pages aligned with design"
```
