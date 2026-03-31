# Web Admin 全页面设计实施规格

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 根据 web-admin.pen 设计稿，全量实现 web-admin 管理系统的24个页面，确保UI与设计稿像素级一致。

**Architecture:** 按模块划分实施，先建立共享基础设施（Layout、设计Token、全局组件），再按优先级逐模块实现各页面。每个模块独立可测试，共享同一套组件和样式规范。所有页面使用 Mock 数据填充，后续再对接真实API。

**Tech Stack:** Vue 3 + TypeScript + Vite, Element Plus, ECharts/Chart.js, Lucide Icons, Pinia, Vue Router 4

---

## 设计Token规范

设计稿变量与现有CSS变量的映射关系（已高度一致）：

| .pen 变量 | 值 | CSS 变量 | 状态 |
|-----------|------|---------|------|
| $primary | #3B82F6 | --color-primary | 已有 |
| $primary-hover | #2563EB | --color-primary-dark | 已有 |
| $primary-light | #EFF6FF | --color-primary-bg | 已有 |
| $page-bg | #F5F7FA | --color-bg-page | 已有 |
| $card-bg | #FFFFFF | --color-bg-elevated | 已有 |
| $sidebar-bg | #1B2A4A | --sidebar-bg | 已有 |
| $sidebar-hover | #253A5E | --sidebar-hover (新增) | 需新增 |
| $sidebar-active | #3B82F6 | --sidebar-active (新增) | 需新增 |
| $text-primary | #1F2937 | --color-text-primary | 已有 |
| $text-secondary | #6B7280 | --color-text-secondary | 已有 |
| $text-muted | #9CA3AF | --color-text-tertiary | 已有 |
| $border-color | #E5E7EB | --color-border-medium | 已有 |
| $border-light | #F3F4F6 | --color-border-light | 已有 |
| $success | #22C55E | --color-success | 已有 |
| $warning | #F59E0B | --color-warning | 已有 |
| $error | #EF4444 | --color-danger | 已有 |
| $info | #3B82F6 | --color-info | 已有 |
| $radius-sm | 4px | --radius-sm | 已有 |
| $radius-md | 8px | --radius-md | 已有 |
| $radius-lg | 12px | --radius-lg | 已有 |
| $font-heading | Space Grotesk | 直接使用 | 已有 |
| $font-body | Inter | body font | 已有 |

## 共享布局规范

### 侧边栏（Sidebar）
- 宽度：240px（展开）/ 56px（折叠）
- 背景：#1B2A4A
- Logo区域：56px高，32x32蓝色圆角Logo
- 菜单项：40px高，圆角8px，hover rgba(255,255,255,0.06)
- 激活菜单项：#3B82F6背景，白色文字
- 分组子菜单：左侧2px白色border，缩进12px

### 顶部栏（Header）
- 高度：48px
- 背景：rgba(255,255,255,0.95) + backdrop-filter: blur(12px)
- 组成：面包屑(左) + Tab页签(中) + 操作按钮(右)
- Tab页签：28px高药丸形状，active蓝色渐变
- 操作按钮：通知、全屏、主题、语言、用户头像

### 主内容区
- 内边距：24px
- 背景：#F5F7FA
- 页面过渡动画：fade + translateY

### 通知弹出层
- 宽度：420px
- 圆角：12px
- 结构：标题栏 + 筛选标签 + 通知列表 + 底部操作

## 全局组件规范

### 统计卡片（StatCard）
- 背景：白色
- 圆角：12px
- 阴影：0 1px 3px rgba(0,0,0,0.08)
- 内容：图标 + 数值 + 标签 + 趋势指示
- Hover：阴影加深

### 数据表格
- 背景：白色
- 表头：#F5F7FA背景，文字#6B7280
- 行高：~56px
- Hover：#F5F7FA背景
- 边框：底部1px #E5E7EB

### 搜索栏
- 高度：40px
- 圆角：8px
- 边框：1px #E5E7EB
- Focus：蓝色边框 + 3px蓝色光晕

### 状态标签（StatusTag）
- 圆角：10px (pill shape)
- 内边距：4px 12px
- 字号：12px
- 成功：绿色背景 + 绿色文字
- 警告：黄色背景 + 黄色文字
- 危险：红色背景 + 红色文字
- 信息：蓝色背景 + 蓝色文字

### 页面标题区域
- 标题：Space Grotesk, 24px, 600weight, #1F2937
- 描述：Inter, 14px, normal, #6B7280
- 操作按钮在右侧

---

## 模块规划

### 模块 1：基础设施 (P0)
**范围：** Layout.vue 优化、设计Token补全、全局组件创建
**文件：**
- `src/styles/theme.css` - 补全缺失的CSS变量
- `src/views/Layout.vue` - 微调侧边栏和Header
- `src/components/` - 创建全局可复用组件

**关键决策：** 现有Layout已基本匹配设计稿，只需微调

### 模块 2：认证页面 (P0)
**范围：** Login、Register
**文件：**
- `src/views/Login.vue` - 已有，微调
- `src/views/Register.vue` - 已有，微调

**设计稿特征：**
- 左右50/50分栏
- 左侧蓝色品牌区：Logo + "智能健康管理系统" + 描述
- 右侧白色表单区：标题 + 副标题 + 表单字段 + 按钮 + 底部链接

### 模块 3：Dashboard (P1)
**范围：** 主仪表盘页面
**文件：**
- `src/views/Dashboard.vue` - 重写

**设计稿特征：**
- 顶部：4个统计卡片（总患者数、活跃随访、健康预警、本月新增）
- 中左：专病快捷入口网格（6个卡片，每个有图标+名称+数量）
- 中右：待办任务列表
- 底左：数据趋势图（折线图）
- 底右：最近活动列表

### 模块 4：患者管理 (P1)
**范围：** Patient List、Patient Detail
**文件：**
- `src/views/patient/index.vue` - 重写
- `src/views/patient/detail.vue` - 重写

**Patient List 设计稿特征：**
- 顶部：标题行 + 新增按钮 + 导入按钮
- 筛选栏：搜索框 + 性别筛选 + 病种筛选 + 状态筛选
- 表格列：姓名(含头像)、性别、年龄、联系方式、主要病种、风险等级、最近随访、状态、操作
- 底部：分页器

**Patient Detail 设计稿特征：**
- 顶部：返回按钮 + 患者姓名 + 状态标签 + 操作按钮
- 左侧卡片：头像 + 基本信息 + 标签
- 右侧Tab区域：概览、病历、过敏史、家族史、随访记录

### 模块 5：随访管理 (P2)
**范围：** Followup List、Followup Detail、Followup Templates
**文件：**
- `src/views/followup/index.vue` - 重写
- `src/views/followup/record.vue` - 重写
- 新增随访模板页面

**Followup List 设计稿特征：**
- 筛选栏：搜索 + 状态筛选 + 日期范围 + 病种筛选
- 表格列：患者姓名、随访类型、计划日期、状态、执行人、结果摘要、操作
- 状态：待随访、进行中、已完成、已超期

**Followup Detail 设计稿特征：**
- 顶部：患者信息摘要
- 中部：随访表单区域（可编辑）
- 底部：历史随访记录时间线

**Followup Templates 设计稿特征：**
- 左侧：模板分类列表
- 右侧：模板卡片网格
- 每个模板卡片：名称、描述、适用病种、问题数量

### 模块 6：专病管理 (P2)
**范围：** Dashboard、Records、Assessment、Detail
**文件：**
- `src/views/special-disease/` 下相关页面

**Special Disease Dashboard 设计稿特征：**
- 统计卡片行：总专病数、在管患者、本月评估、高危患者
- 专病类型网格：6个专病卡片（COPD、哮喘、脑卒中等），每个有图标+名称+患者数+趋势
- 右侧：高危患者预警列表

**Special Disease Records 设计稿特征：**
- 筛选栏：搜索 + 专病类型 + 风险等级
- 表格列：患者姓名、专病类型、确诊日期、风险等级、最近评估、依从性评分、操作

**Special Disease Assessment 设计稿特征：**
- 顶部：患者信息 + 评估类型选择
- 中部：评估表单（动态表单组件）
- 底部：评估结果展示（雷达图 + 风险评分）

**Special Disease Detail 设计稿特征：**
- 顶部：患者信息 + 专病标签
- Tab区域：概览、指标趋势、随访记录、用药记录
- 指标趋势：折线图 + 关键指标列表

### 模块 7：问卷管理 (P2)
**范围：** Questionnaire List
**文件：**
- `src/views/questionnaire/index.vue` - 重写

**设计稿特征：**
- 筛选栏：搜索 + 类型筛选 + 状态筛选
- 表格列：问卷名称、类型、问题数、创建日期、状态、填写数、操作
- 操作：编辑、复制、预览、删除

### 模块 8：CDR 模块 (P3)
**范围：** CDR Dashboard、Lab Reports、Prescriptions、Diagnosis Records
**文件：**
- `src/views/cdr/` 下相关页面

**CDR Dashboard 设计稿特征：**
- 统计卡片：总检验、异常报告、处方数、诊断记录
- 检验趋势图
- 最近异常报告列表
- 常用检验项目排行

**CDR Lab Reports 设计稿特征：**
- 筛选：患者搜索 + 日期范围 + 异常标记
- 表格列：报告编号、患者、检验项目、结果、参考值、异常标记、日期、操作
- 异常标记用红色标签高亮

**CDR Prescriptions 设计稿特征：**
- 筛选：搜索 + 科室 + 日期
- 表格列：处方号、患者、药品、剂量、频次、开方医生、日期

**CDR Diagnosis Records 设计稿特征：**
- 筛选：搜索 + 诊断类型 + 日期
- 表格列：诊断ID、患者、诊断名称、ICD编码、诊断类型、医生、日期

### 模块 9：预警管理 (P3)
**范围：** Health Alerts、Alert Detail
**文件：**
- `src/views/alert/` 下相关页面

**Health Alerts 设计稿特征：**
- 统计行：总预警、待处理、已处理、今日新增
- 筛选：搜索 + 级别(高/中/低) + 状态 + 类型
- 表格列：预警标题、患者、级别(颜色标签)、类型、状态、触发时间、操作

**Alert Detail 设计稿特征：**
- 预警信息卡片：标题、级别、状态、触发时间
- 患者信息摘要
- 预警内容详情
- 处理记录时间线
- 处理操作表单

### 模块 10：配置中心 (P3)
**范围：** Config Center、Dictionary Detail、Staff Management
**文件：**
- `src/views/config-center/` 下相关页面

**Config Center 设计稿特征：**
- 左侧子菜单导航
- 仪表盘概览：配置项统计 + 最近变更
- 快捷入口卡片

**Config Dictionary Detail 设计稿特征：**
- 顶部：字典名称 + 操作按钮
- 左侧：字典条目列表
- 右侧：选中条目的详情编辑

**Config Staff Management 设计稿特征：**
- 筛选：搜索 + 科室 + 角色 + 状态
- 表格列：姓名(含头像)、工号、科室、角色、状态、操作
- 新增/编辑对话框

### 模块 11：其他页面 (P3)
**范围：** AI Analysis、Profile
**文件：**
- AI Analysis 页面
- Profile 页面

**AI Analysis 设计稿特征：**
- 左侧：对话式交互界面
- 右侧：分析结果面板（图表 + 建议）

**Profile 设计稿特征：**
- 左侧：用户信息卡片（头像、姓名、角色）
- 右侧Tab区域：基本信息、安全设置、通知偏好

---

## 文件结构总览

```
src/
├── styles/
│   └── theme.css                    # 设计Token（补全变量）
├── views/
│   ├── Login.vue                    # 登录页（微调）
│   ├── Register.vue                 # 注册页（微调）
│   ├── Layout.vue                   # 布局框架（微调）
│   ├── Dashboard.vue                # 主仪表盘（重写）
│   ├── patient/
│   │   ├── index.vue                # 患者列表（重写）
│   │   └── detail.vue               # 患者详情（重写）
│   ├── followup/
│   │   ├── index.vue                # 随访列表（重写）
│   │   ├── record.vue               # 随访详情（重写）
│   │   └── templates.vue            # 随访模板（新增）
│   ├── special-disease/
│   │   ├── dashboard.vue            # 专病仪表盘（重写）
│   │   ├── records.vue              # 专病记录（重写）
│   │   ├── assessment.vue           # 专病评估（重写）
│   │   └── detail.vue               # 专病详情（重写）
│   ├── questionnaire/
│   │   └── index.vue                # 问卷列表（重写）
│   ├── cdr/
│   │   ├── index.vue                # CDR仪表盘（重写）
│   │   ├── lab-report/
│   │   │   ├── index.vue            # 检验报告列表（重写）
│   │   │   └── detail.vue           # 检验报告详情（重写）
│   │   ├── prescription.vue         # 处方管理（重写）
│   │   └── diagnosis.vue            # 诊断记录（重写）
│   ├── alert/
│   │   ├── index.vue                # 预警列表（新增/重写）
│   │   └── detail.vue               # 预警详情（重写）
│   ├── config-center/
│   │   ├── index.vue                # 配置中心首页（重写）
│   │   ├── dictionary/
│   │   │   └── list/index.vue       # 字典详情（重写）
│   │   ├── staff.vue                # 员工管理（新增/重写）
│   │   └── layout/                  # 配置中心布局（已有）
│   ├── ai/
│   │   └── index.vue                # AI分析（新增/重写）
│   └── profile/
│       └── index.vue                # 个人中心（新增/重写）
├── components/
│   ├── common/
│   │   ├── StatCard.vue             # 统计卡片组件（新增）
│   │   ├── PageHeader.vue           # 页面标题组件（新增）
│   │   └── SearchBar.vue            # 搜索栏组件（新增）
│   └── charts/
│       └── LineChart.vue            # 折线图组件（新增/复用）
├── mock/
│   ├── dashboard.ts                 # Dashboard Mock数据
│   ├── patient.ts                   # 患者Mock数据
│   ├── followup.ts                  # 随访Mock数据
│   ├── special-disease.ts           # 专病Mock数据
│   ├── cdr.ts                       # CDR Mock数据
│   ├── alert.ts                     # 预警Mock数据
│   └── config.ts                    # 配置Mock数据
└── router/
    └── index.ts                     # 路由配置（更新）
```

---

## 通用设计模式

### 列表页模式
```
┌─────────────────────────────────────┐
│ PageHeader (标题 + 描述 + 操作按钮) │
├─────────────────────────────────────┤
│ 筛选栏 (搜索 + 下拉筛选 + 日期)     │
├─────────────────────────────────────┤
│ 数据表格 (表头 + 行 + 操作列)       │
├─────────────────────────────────────┤
│ 分页器                              │
└─────────────────────────────────────┘
```

### 详情页模式
```
┌─────────────────────────────────────┐
│ 顶部信息卡 (返回 + 标题 + 状态 + 操作)│
├──────────┬──────────────────────────┤
│ 左侧信息  │ 右侧Tab内容区域          │
│ 卡片      │ (概览/详情/记录/...)     │
│ (基本信息  │                          │
│  + 标签)  │                          │
└──────────┴──────────────────────────┘
```

### Dashboard模式
```
┌─────────────────────────────────────┐
│ 统计卡片行 (4个横排StatCard)        │
├──────────────────┬──────────────────┤
│ 主内容区域        │ 侧边内容区域     │
│ (卡片/图表/网格)  │ (列表/快捷操作)  │
├──────────────────┴──────────────────┤
│ 底部内容区域 (图表 + 列表)          │
└─────────────────────────────────────┘
```

---

## Mock数据策略

- 所有页面使用本地Mock数据，文件放在 `src/mock/` 目录
- Mock数据包含合理的中文内容和数值
- 表格数据至少10条记录，确保分页可测试
- 图表数据覆盖最近6-12个月
- 状态标签覆盖所有状态类型（成功/警告/危险/信息）

---

## 路由映射

| 路由路径 | 页面 | 设计稿节点ID |
|----------|------|-------------|
| `/login` | 登录页 | WRghf |
| `/register` | 注册页 | oEJDL |
| `/` | Dashboard仪表盘 | ZOiQU |
| `/patient` | 患者列表 | zEAFj |
| `/patient/:id` | 患者详情 | va2JM |
| `/followup` | 随访列表 | 8U6A7 |
| `/followup/:id` | 随访详情 | tIKoR |
| `/followup/templates` | 随访模板 | KlOvV |
| `/special-disease` | 专病仪表盘 | j3Ohs |
| `/special-disease/records` | 专病记录 | 1bWJu |
| `/special-disease/assessment` | 专病评估 | AftAY |
| `/special-disease/:id` | 专病详情 | Hbw6m |
| `/questionnaire` | 问卷列表 | 7oMT7 |
| `/cdr` | CDR仪表盘 | ObYOV |
| `/cdr/lab-report` | CDR检验报告 | l2BuV |
| `/cdr/prescription` | CDR处方 | 23SId |
| `/cdr/diagnosis` | CDR诊断记录 | ufzFf |
| `/alert` | 健康预警 | wE2X5 |
| `/alert/:id` | 预警详情 | DgKBh |
| `/config-center` | 配置中心 | XHIhu |
| `/config-center/dictionary/:id` | 字典详情 | 0leVz |
| `/config-center/staff` | 员工管理 | BDOo9 |
| `/ai` | AI分析 | 3XDR8 |
| `/profile` | 个人中心 | lTtf7 |

## 全局状态模式

### Loading 状态
- 使用 Element Plus 的 `v-loading` 指令
- 页面首次加载时显示全屏loading
- 表格数据加载时显示表格内loading
- 卡片组件内置skeleton loading

### Error 状态
- API错误使用 ElMessage.error() 提示
- 页面级错误显示错误卡片（图标 + 错误信息 + 重试按钮）
- 表格无数据显示 ElEmpty 组件

### Empty 状态
- 使用 Element Plus 的 `<el-empty>` 组件
- 描述文字根据页面类型定制（如"暂无患者数据"、"暂无预警记录"）
- 部分页面提供操作引导按钮（如"创建第一个随访计划"）

## 关键组件接口

### StatCard
```typescript
interface StatCardProps {
  title: string
  value: number | string
  icon: string        // Lucide icon name
  trend?: number      // 正数上升，负数下降
  trendLabel?: string // 如"较上月"
  color?: string      // 主题色，默认 primary
}
```

### PageHeader
```typescript
interface PageHeaderProps {
  title: string
  subtitle?: string
}
```

### SearchBar
```typescript
interface SearchBarProps {
  modelValue: string
  placeholder?: string
}
interface SearchBarEmits {
  'update:modelValue': [value: string]
  'search': [value: string]
}
```

## 约束

1. **不修改现有API层** - Mock数据通过本地函数提供，不修改 `src/api/` 下的文件
2. **保持现有路由结构** - 在现有路由基础上添加新路由，不删除已有路由
3. **使用Element Plus组件** - 优先使用Element Plus组件，减少自定义组件
4. **保持暗色主题兼容** - 所有样式使用CSS变量，确保暗色模式正常
5. **响应式设计** - 侧边栏可折叠，主内容区自适应
6. **Mock数据独立** - Mock数据放在 `src/mock/` 目录，与业务代码隔离，便于后续替换为真实API
