# 健康管理系统前端设计文档

## 文档信息

| 项目 | 内容 |
|------|------|
| 项目名称 | 健康管理系统前端 |
| 技术栈 | Vue 3 + Vite + Element Plus + TypeScript |
| 版本 | v1.0.0 |
| 文档日期 | 2026-02-23 |
| 文档状态 | 设计方案 |

---

## 目录

- [1. 技术架构](#1-技术架构)
- [2. 项目初始化](#2-项目初始化)
- [3. 目录结构](#3-目录结构)
- [4. 公共组件清单](#4-公共组件清单)
- [5. 页面路由规划](#5-页面路由规划)
- [6. 状态管理设计](#6-状态管理设计)
- [7. API层设计](#7-api层设计)
- [8. 开发规范](#8-开发规范)
- [9. 待开发任务](#9-待开发任务)

---

## 1. 技术架构

### 1.1 技术栈选型

| 技术领域 | 选型 | 版本 | 说明 |
|----------|------|------|------|
| 开发语言 | TypeScript | 5.3.x | 类型安全，提升代码质量 |
| 前端框架 | Vue | 3.4.x | 渐进式框架，Composition API |
| 构建工具 | Vite | 5.0.x | 极速开发体验，HMR |
| UI组件库 | Element Plus | 2.5.x | Vue3 企业级组件库 |
| 状态管理 | Pinia | 2.1.x | Vue3 官方推荐状态管理 |
| 路由 | Vue Router | 4.2.x | SPA 路由管理 |
| HTTP客户端 | Axios | 1.6.x | HTTP 请求库 |
| 图表库 | Chart.js | 4.4.x + vue-chartjs | 数据可视化 |
| 国际化 | Vue I18n | 9.9.x | 多语言支持 |

### 1.2 架构图

```
┌─────────────────────────────────────────────────────────────────────────┐
│                           前端应用架构                                    │
├─────────────────────────────────────────────────────────────────────────┤
│                                                                         │
│  ┌─────────────────────────────────────────────────────────────────┐   │
│  │                       视图层 (Views)                             │   │
│  │  Dashboard / PatientManagement / HealthRecords / AIAnalysis...  │   │
│  └─────────────────────────────────────────────────────────────────┘   │
│                                    │                                    │
│                                    ▼                                    │
│  ┌─────────────────────────────────────────────────────────────────┐   │
│  │                     组件层 (Components)                          │   │
│  │  ┌─────────────────┐    ┌─────────────────┐                     │   │
│  │  │  Common 组件     │    │  Business 组件   │                     │   │
│  │  │  PageContainer   │    │  PatientInfoCard │                     │   │
│  │  │  DataTable       │    │  FollowUpTimeline│                     │   │
│  │  │  SearchBar       │    │  ChronicDiseaseTag│                    │   │
│  │  │  StatCard        │    │  ExamResultItem  │                     │   │
│  │  └─────────────────┘    └─────────────────┘                     │   │
│  └─────────────────────────────────────────────────────────────────┘   │
│                                    │                                    │
│                                    ▼                                    │
│  ┌─────────────────────────────────────────────────────────────────┐   │
│  │                    状态管理层 (Pinia Stores)                     │   │
│  │  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐           │   │
│  │  │  authStore   │  │   tabsStore  │  │  (未来扩展)   │           │   │
│  │  │  用户认证状态  │  │  标签页状态   │  │              │           │   │
│  │  └──────────────┘  └──────────────┘  └──────────────┘           │   │
│  └─────────────────────────────────────────────────────────────────┘   │
│                                    │                                    │
│                                    ▼                                    │
│  ┌─────────────────────────────────────────────────────────────────┐   │
│  │                       API 层 (Services)                          │   │
│  │  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐            │   │
│  │  │ auth.ts  │ │ user.ts  │ │ health.ts │ │ management│           │   │
│  │  └──────────┘ └──────────┘ └──────────┘ └──────────┘            │   │
│  │                    client.ts (Axios封装)                         │   │
│  └─────────────────────────────────────────────────────────────────┘   │
│                                    │                                    │
│                                    ▼                                    │
│  ┌─────────────────────────────────────────────────────────────────┐   │
│  │                        后端 API Gateway                          │   │
│  │                         (localhost:8080)                         │   │
│  └─────────────────────────────────────────────────────────────────┘   │
│                                                                         │
└─────────────────────────────────────────────────────────────────────────┘
```

---

## 2. 项目初始化

### 2.1 环境要求

- Node.js >= 18.x
- pnpm >= 8.x (推荐) 或 npm >= 9.x
- VS Code + Volar 插件

### 2.2 初始化脚本/步骤

```powershell
# 1. 创建项目目录
mkdir health-management-frontend
cd health-management-frontend

# 2. 使用 Vite 创建 Vue 3 + TypeScript 项目
npm create vite@latest . -- --template vue-ts

# 3. 安装核心依赖
npm install vue@^3.4.0 vue-router@^4.2.5 pinia@^2.1.7

# 4. 安装 UI 组件库
npm install element-plus@^2.5.0 @element-plus/icons-vue

# 5. 安装 HTTP 和工具库
npm install axios@^1.6.5

# 6. 安装图表库
npm install chart.js@^4.4.1 vue-chartjs@^5.3.0

# 7. 安装国际化
npm install vue-i18n@^9.9.1

# 8. 安装开发依赖
npm install -D @vitejs/plugin-vue@^5.0.0 vue-tsc@^1.8.27

# 9. 启动开发服务器
npm run dev
```

### 2.3 项目配置文件

#### 2.3.1 package.json

```json
{
  "name": "health-management-frontend",
  "version": "1.0.0",
  "type": "module",
  "scripts": {
    "dev": "vite",
    "build": "vue-tsc && vite build",
    "preview": "vite preview",
    "lint": "eslint src --ext .vue,.ts,.tsx",
    "format": "prettier --write src/**/*.{vue,ts,tsx,css}"
  },
  "dependencies": {
    "vue": "^3.4.0",
    "vue-router": "^4.2.5",
    "pinia": "^2.1.7",
    "axios": "^1.6.5",
    "element-plus": "^2.5.0",
    "@element-plus/icons-vue": "^2.3.1",
    "chart.js": "^4.4.1",
    "vue-chartjs": "^5.3.0",
    "vue-i18n": "^9.9.1"
  },
  "devDependencies": {
    "@vitejs/plugin-vue": "^5.0.0",
    "typescript": "^5.3.0",
    "vite": "^5.0.0",
    "vue-tsc": "^1.8.27"
  }
}
```

#### 2.3.2 vite.config.ts

```typescript
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src')
    }
  },
  server: {
    port: 3000,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  },
  build: {
    rollupOptions: {
      output: {
        manualChunks: {
          'element-plus': ['element-plus'],
          'vue-vendor': ['vue', 'vue-router', 'pinia'],
          'chart': ['chart.js', 'vue-chartjs']
        }
      }
    }
  }
})
```

#### 2.3.3 tsconfig.json

```json
{
  "compilerOptions": {
    "target": "ES2020",
    "useDefineForClassFields": true,
    "module": "ESNext",
    "lib": ["ES2020", "DOM", "DOM.Iterable"],
    "skipLibCheck": true,
    "moduleResolution": "bundler",
    "allowImportingTsExtensions": true,
    "resolveJsonModule": true,
    "isolatedModules": true,
    "noEmit": true,
    "jsx": "preserve",
    "strict": true,
    "noUnusedLocals": true,
    "noUnusedParameters": true,
    "noFallthroughCasesInSwitch": true,
    "baseUrl": ".",
    "paths": {
      "@/*": ["src/*"]
    }
  },
  "include": ["src/**/*.ts", "src/**/*.d.ts", "src/**/*.tsx", "src/**/*.vue"],
  "references": [{ "path": "./tsconfig.node.json" }]
}
```

#### 2.3.4 main.ts 入口文件

```typescript
import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import 'element-plus/dist/index.css'

import App from './App.vue'
import router from './router'
import i18n from './locales'

const app = createApp(App)

// 注册所有 Element Plus 图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

app.use(createPinia())
app.use(router)
app.use(i18n)
app.use(ElementPlus, { locale: zhCn })

app.mount('#app')
```

---

## 3. 目录结构

### 3.1 完整目录结构

```
frontend/
├── public/                          # 静态资源目录
│   └── favicon.ico
│
├── src/                             # 源代码目录
│   ├── api/                         # API 接口层
│   │   ├── client.ts               # Axios 封装，请求/响应拦截器
│   │   ├── auth.ts                 # 认证相关 API
│   │   ├── user.ts                 # 用户管理 API
│   │   ├── health.ts               # 健康记录 API
│   │   ├── healthData.ts           # 健康数据 API
│   │   ├── healthAlert.ts          # 健康预警 API
│   │   ├── questionnaires.ts       # 问卷管理 API
│   │   ├── management.ts           # 医疗管理 API
│   │   ├── empi.ts                 # EMPI 管理 API
│   │   ├── terminology.ts          # 术语管理 API
│   │   ├── diagnosis.ts            # 诊断字典 API
│   │   ├── operation.ts            # 手术字典 API
│   │   ├── tag.ts                  # 标签管理 API
│   │   ├── department.ts           # 科室管理 API
│   │   ├── staff.ts                # 员工管理 API
│   │   ├── rbac.ts                 # 权限管理 API
│   │   └── statistics.ts           # 统计分析 API
│   │
│   ├── components/                  # 组件目录
│   │   ├── common/                 # 通用组件
│   │   │   ├── PageContainer.vue   # 页面容器
│   │   │   ├── PageHeader.vue      # 页面头部
│   │   │   ├── CardPanel.vue       # 卡片面版
│   │   │   ├── StatCard.vue        # 统计卡片
│   │   │   ├── DataTable.vue       # 数据表格
│   │   │   ├── SearchBar.vue       # 搜索栏
│   │   │   ├── FormDialog.vue      # 表单弹窗
│   │   │   ├── InfoDescriptions.vue # 信息描述
│   │   │   └── index.ts            # 组件导出
│   │   │
│   │   ├── business/               # 业务组件
│   │   │   ├── PatientInfoCard.vue # 患者信息卡片
│   │   │   ├── FollowUpTimeline.vue # 随访时间线
│   │   │   ├── ChronicDiseaseTag.vue # 慢病标签
│   │   │   ├── ExamResultItem.vue  # 检查结果项
│   │   │   └── index.ts            # 组件导出
│   │   │
│   │   ├── LanguageSwitcher.vue    # 语言切换器
│   │   └── index.ts                # 组件统一导出
│   │
│   ├── hooks/                       # 自定义 Hooks
│   │   ├── useDebounce.ts          # 防抖 Hook
│   │   ├── useThrottle.ts          # 节流 Hook
│   │   ├── useRequestCache.ts      # 请求缓存 Hook
│   │   └── index.ts                # Hooks 导出
│   │
│   ├── locales/                     # 国际化文件
│   │   ├── index.ts                # i18n 配置
│   │   ├── zh-CN.ts                # 简体中文
│   │   └── en-US.ts                # 英文
│   │
│   ├── router/                      # 路由配置
│   │   └── index.ts                # 路由定义
│   │
│   ├── stores/                      # 状态管理
│   │   ├── auth.ts                 # 认证状态
│   │   ├── tabs.ts                 # 标签页状态
│   │   └── (未来扩展)
│   │
│   ├── types/                       # TypeScript 类型定义
│   │   └── index.ts                # 全局类型
│   │
│   ├── views/                       # 页面组件
│   │   ├── Layout.vue              # 布局组件
│   │   ├── Login.vue               # 登录页
│   │   ├── Register.vue            # 注册页
│   │   ├── Dashboard.vue           # 仪表板
│   │   ├── PatientManagement.vue   # 患者管理
│   │   ├── ChronicManagement.vue   # 慢病管理
│   │   ├── HealthRecords.vue       # 健康记录
│   │   ├── HealthExamPage.vue      # 健康体检
│   │   ├── HealthAlerts.vue        # 健康预警
│   │   ├── AIAnalysis.vue          # AI 分析
│   │   ├── Questionnaires.vue      # 问卷列表
│   │   ├── QuestionnaireDetail.vue # 问卷详情
│   │   ├── Profile.vue             # 个人中心
│   │   ├── ChangePassword.vue      # 修改密码
│   │   ├── DiseaseCenter.vue       # 疾病中心
│   │   │
│   │   │── 设置子模块
│   │   ├── TerminologyManagement.vue # 术语管理
│   │   ├── TagManagementPage.vue    # 标签管理
│   │   ├── DepartmentManagement.vue # 科室管理
│   │   ├── StaffManagement.vue      # 员工管理
│   │   ├── DiagnosisDictionary.vue  # 诊断字典
│   │   ├── OperationDictionary.vue  # 手术字典
│   │   ├── EmpiManagement.vue       # EMPI管理
│   │   ├── StatisticsPage.vue       # 统计分析
│   │   ├── RbacManagement.vue       # 权限管理
│   │   └── SystemSettings.vue       # 系统设置
│   │
│   ├── App.vue                      # 根组件
│   ├── main.ts                      # 入口文件
│   └── vite-env.d.ts               # Vite 类型声明
│
├── index.html                       # HTML 模板
├── package.json                     # 项目配置
├── tsconfig.json                    # TypeScript 配置
├── tsconfig.node.json               # Node TypeScript 配置
├── vite.config.ts                   # Vite 配置
├── Dockerfile                       # Docker 构建文件
└── nginx.conf                       # Nginx 配置
```

### 3.2 目录职责说明

| 目录 | 职责 | 说明 |
|------|------|------|
| `api/` | API 接口层 | 封装所有后端 API 调用，统一管理请求 |
| `components/common/` | 通用组件 | 与业务无关的可复用组件 |
| `components/business/` | 业务组件 | 包含业务逻辑的专用组件 |
| `hooks/` | 自定义 Hooks | 封装可复用的逻辑 |
| `locales/` | 国际化 | 多语言资源文件 |
| `router/` | 路由配置 | 页面路由定义和导航守卫 |
| `stores/` | 状态管理 | Pinia 状态管理模块 |
| `types/` | 类型定义 | TypeScript 接口和类型 |
| `views/` | 页面组件 | 各功能页面的 Vue 组件 |

---

## 4. 公共组件清单

### 4.1 通用组件 (Common Components)

#### 4.1.1 PageContainer 页面容器

| 属性 | 说明 |
|------|------|
| 用途 | 统一页面布局容器 |
| 功能 | 提供统一的页面内边距、背景色 |
| Props | `title?: string`, `loading?: boolean` |
| Slots | `default`, `header`, `footer` |

```vue
<PageContainer title="页面标题" :loading="loading">
  <!-- 页面内容 -->
</PageContainer>
```

#### 4.1.2 PageHeader 页面头部

| 属性 | 说明 |
|------|------|
| 用途 | 页面标题和操作区 |
| 功能 | 面包屑导航、标题、操作按钮区 |
| Props | `title: string`, `subtitle?: string` |
| Slots | `extra` (操作按钮区) |

```vue
<PageHeader title="患者管理" subtitle="共 128 条记录">
  <template #extra>
    <el-button type="primary">新增患者</el-button>
  </template>
</PageHeader>
```

#### 4.1.3 CardPanel 卡片面版

| 属性 | 说明 |
|------|------|
| 用途 | 通用卡片容器 |
| 功能 | 统一卡片样式、悬停效果 |
| Props | `title?: string`, `shadow?: 'always' | 'hover' | 'never'` |
| Slots | `default`, `header`, `footer` |

```vue
<CardPanel title="统计信息">
  <!-- 卡片内容 -->
</CardPanel>
```

#### 4.1.4 StatCard 统计卡片

| 属性 | 说明 |
|------|------|
| 用途 | 数据统计展示 |
| 功能 | 显示数值、趋势、图标 |
| Props | `title: string`, `value: number`, `icon?: string`, `trend?: 'up' | 'down'`, `color?: string` |

```vue
<StatCard
  title="总患者数"
  :value="128"
  icon="User"
  trend="up"
  color="#00d4aa"
/>
```

#### 4.1.5 DataTable 数据表格

| 属性 | 说明 |
|------|------|
| 用途 | 通用数据表格 |
| 功能 | 封装 Element Plus Table，支持分页、排序、加载状态 |
| Props | `columns: Column[]`, `data: any[]`, `loading?: boolean`, `pagination?: Pagination` |
| Events | `@selection-change`, `@sort-change`, `@page-change` |

```vue
<DataTable
  :columns="columns"
  :data="tableData"
  :loading="loading"
  :pagination="{ total: 100, pageSize: 10 }"
  @page-change="handlePageChange"
/>
```

#### 4.1.6 SearchBar 搜索栏

| 属性 | 说明 |
|------|------|
| 用途 | 列表页搜索筛选 |
| 功能 | 关键词搜索、筛选条件、搜索/重置按钮 |
| Props | `fields: SearchField[]`, `loading?: boolean` |
| Events | `@search`, `@reset` |

```vue
<SearchBar
  :fields="[
    { name: 'keyword', label: '关键词', type: 'input' },
    { name: 'status', label: '状态', type: 'select', options: [...] }
  ]"
  @search="handleSearch"
  @reset="handleReset"
/>
```

#### 4.1.7 FormDialog 表单弹窗

| 属性 | 说明 |
|------|------|
| 用途 | 通用表单弹窗 |
| 功能 | 新增/编辑表单弹窗，支持表单验证 |
| Props | `visible: boolean`, `title: string`, `fields: FormField[]`, `data?: object` |
| Events | `@submit`, `@cancel` |

```vue
<FormDialog
  v-model:visible="dialogVisible"
  title="新增患者"
  :fields="formFields"
  @submit="handleSubmit"
/>
```

#### 4.1.8 InfoDescriptions 信息描述

| 属性 | 说明 |
|------|------|
| 用途 | 详情信息展示 |
| 功能 | 以描述列表形式展示信息 |
| Props | `data: object`, `columns: Column[]` |

```vue
<InfoDescriptions :data="patientInfo" :columns="infoColumns" />
```

### 4.2 业务组件 (Business Components)

#### 4.2.1 PatientInfoCard 患者信息卡片

| 属性 | 说明 |
|------|------|
| 用途 | 患者基本信息展示 |
| 功能 | 显示患者头像、姓名、基本信息、慢病标签 |
| Props | `patient: Patient` |

```vue
<PatientInfoCard :patient="currentPatient" />
```

#### 4.2.2 FollowUpTimeline 随访时间线

| 属性 | 说明 |
|------|------|
| 用途 | 随访记录展示 |
| 功能 | 以时间线形式展示随访历史 |
| Props | `records: FollowUpRecord[]` |

```vue
<FollowUpTimeline :records="followUpRecords" />
```

#### 4.2.3 ChronicDiseaseTag 慢病标签

| 属性 | 说明 |
|------|------|
| 用途 | 慢性疾病标签展示 |
| 功能 | 显示疾病名称、状态、颜色标识 |
| Props | `disease: ChronicDisease`, `size?: 'small' | 'default' | 'large'` |

```vue
<ChronicDiseaseTag :disease="disease" size="small" />
```

#### 4.2.4 ExamResultItem 检查结果项

| 属性 | 说明 |
|------|------|
| 用途 | 检查/检验结果展示 |
| 功能 | 显示检查项目、结果值、参考范围、异常标识 |
| Props | `result: ExamResult` |

```vue
<ExamResultItem :result="examResult" />
```

### 4.3 组件索引

```typescript
// components/index.ts
export * from './common'
export * from './business'
export { default as LanguageSwitcher } from './LanguageSwitcher.vue'

// components/common/index.ts
export { default as PageContainer } from './PageContainer.vue'
export { default as PageHeader } from './PageHeader.vue'
export { default as CardPanel } from './CardPanel.vue'
export { default as StatCard } from './StatCard.vue'
export { default as DataTable } from './DataTable.vue'
export { default as SearchBar } from './SearchBar.vue'
export { default as FormDialog } from './FormDialog.vue'
export { default as InfoDescriptions } from './InfoDescriptions.vue'

// components/business/index.ts
export { default as PatientInfoCard } from './PatientInfoCard.vue'
export { default as FollowUpTimeline } from './FollowUpTimeline.vue'
export { default as ChronicDiseaseTag } from './ChronicDiseaseTag.vue'
export { default as ExamResultItem } from './ExamResultItem.vue'
```

---

## 5. 页面路由规划

### 5.1 路由结构总览

```
/                                   # Layout 布局
├── /                               # Dashboard 仪表板
├── /patient-management             # 患者管理
├── /chronic-management             # 慢病管理
├── /health-exam                    # 健康体检
├── /health-records                 # 健康记录
├── /ai-analysis                    # AI 分析
├── /rbac-management                # 权限管理
├── /settings                       # 设置（子菜单）
│   ├── /settings/terminology       # 术语管理
│   ├── /settings/tag-management    # 标签管理
│   ├── /settings/department-management  # 科室管理
│   ├── /settings/staff-management  # 员工管理
│   ├── /settings/diagnosis-dictionary   # 诊断字典
│   ├── /settings/operation-dictionary   # 手术字典
│   ├── /settings/empi-management   # EMPI 管理
│   ├── /settings/statistics        # 统计分析
│   └── /settings/system-settings   # 系统设置
├── /profile                        # 个人中心（隐藏）
├── /questionnaires                 # 问卷列表（隐藏）
├── /questionnaire/:id              # 问卷详情（隐藏）
├── /disease-center/:disease        # 疾病中心（隐藏）
├── /change-password                # 修改密码（隐藏）
└── /health-alerts                  # 健康预警（隐藏）

/login                              # 登录页（无布局）
/register                           # 注册页（无布局）
```

### 5.2 路由配置详情

```typescript
import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'

export interface MenuRoute extends RouteRecordRaw {
  meta?: {
    title?: string        // 国际化 key
    icon?: string         // Element Plus 图标名
    showInMenu?: boolean  // 是否显示在菜单
    order?: number        // 菜单排序
    requiresAuth?: boolean // 需要登录
  }
}

const routes: MenuRoute[] = [
  // ========== 公开页面 ==========
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { showInMenu: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { showInMenu: false }
  },

  // ========== 需要认证的页面 ==========
  {
    path: '/',
    component: () => import('@/views/Layout.vue'),
    meta: { requiresAuth: true },
    children: [
      // 主导航
      {
        path: '',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: 'nav.dashboard', icon: 'HomeFilled', showInMenu: true, order: 1 }
      },
      {
        path: 'patient-management',
        name: 'PatientManagement',
        component: () => import('@/views/PatientManagement.vue'),
        meta: { title: 'nav.patientManagement', icon: 'User', showInMenu: true, order: 2 }
      },
      {
        path: 'chronic-management',
        name: 'ChronicManagement',
        component: () => import('@/views/ChronicManagement.vue'),
        meta: { title: 'nav.chronicManagement', icon: 'FirstAidKit', showInMenu: true, order: 3 }
      },
      {
        path: 'health-exam',
        name: 'HealthExam',
        component: () => import('@/views/HealthExamPage.vue'),
        meta: { title: 'nav.patientRecords', icon: 'DocumentChecked', showInMenu: true, order: 4 }
      },
      {
        path: 'health-records',
        name: 'HealthRecords',
        component: () => import('@/views/HealthRecords.vue'),
        meta: { title: 'nav.healthRecords', icon: 'Files', showInMenu: true, order: 5 }
      },
      {
        path: 'ai-analysis',
        name: 'AIAnalysis',
        component: () => import('@/views/AIAnalysis.vue'),
        meta: { title: 'nav.aiAnalysis', icon: 'MagicStick', showInMenu: true, order: 6 }
      },
      {
        path: 'rbac-management',
        name: 'RbacManagement',
        component: () => import('@/views/RbacManagement.vue'),
        meta: { title: 'nav.rbacManagement', icon: 'UserFilled', showInMenu: true, order: 7 }
      },

      // 设置子菜单
      {
        path: 'settings',
        name: 'Settings',
        meta: { title: 'nav.settings', icon: 'Setting', showInMenu: true, order: 8 },
        children: [
          {
            path: 'terminology',
            name: 'Terminology',
            component: () => import('@/views/TerminologyManagement.vue'),
            meta: { title: 'nav.terminology', icon: 'Collection', showInMenu: true, order: 1 }
          },
          {
            path: 'tag-management',
            name: 'TagManagementPage',
            component: () => import('@/views/TagManagementPage.vue'),
            meta: { title: 'nav.tagManagement', icon: 'PriceTag', showInMenu: true, order: 2 }
          },
          {
            path: 'department-management',
            name: 'DepartmentManagement',
            component: () => import('@/views/DepartmentManagement.vue'),
            meta: { title: 'nav.departmentManagement', icon: 'OfficeBuilding', showInMenu: true, order: 3 }
          },
          {
            path: 'staff-management',
            name: 'StaffManagement',
            component: () => import('@/views/StaffManagement.vue'),
            meta: { title: 'nav.staffManagement', icon: 'Avatar', showInMenu: true, order: 4 }
          },
          {
            path: 'diagnosis-dictionary',
            name: 'DiagnosisDictionary',
            component: () => import('@/views/DiagnosisDictionary.vue'),
            meta: { title: 'nav.diagnosisDictionary', icon: 'Document', showInMenu: true, order: 5 }
          },
          {
            path: 'operation-dictionary',
            name: 'OperationDictionary',
            component: () => import('@/views/OperationDictionary.vue'),
            meta: { title: 'nav.operationDictionary', icon: 'Edit', showInMenu: true, order: 6 }
          },
          {
            path: 'empi-management',
            name: 'EmpiManagement',
            component: () => import('@/views/EmpiManagement.vue'),
            meta: { title: 'nav.empiManagement', icon: 'UserFilled', showInMenu: true, order: 7 }
          },
          {
            path: 'statistics',
            name: 'Statistics',
            component: () => import('@/views/StatisticsPage.vue'),
            meta: { title: 'nav.statistics', icon: 'TrendCharts', showInMenu: true, order: 8 }
          },
          {
            path: 'system-settings',
            name: 'SystemSettings',
            component: () => import('@/views/SystemSettings.vue'),
            meta: { title: 'nav.systemSettings', icon: 'Tools', showInMenu: true, order: 9 }
          }
        ]
      },

      // 隐藏页面
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/Profile.vue'),
        meta: { title: 'nav.userCenter', showInMenu: false }
      },
      {
        path: 'questionnaires',
        name: 'Questionnaires',
        component: () => import('@/views/Questionnaires.vue'),
        meta: { showInMenu: false }
      },
      {
        path: 'questionnaire/:id',
        name: 'QuestionnaireDetail',
        component: () => import('@/views/QuestionnaireDetail.vue'),
        meta: { showInMenu: false }
      },
      {
        path: 'disease-center/:disease',
        name: 'DiseaseCenter',
        component: () => import('@/views/DiseaseCenter.vue'),
        meta: { showInMenu: false }
      },
      {
        path: 'change-password',
        name: 'ChangePassword',
        component: () => import('@/views/ChangePassword.vue'),
        meta: { showInMenu: false }
      },
      {
        path: 'health-alerts',
        name: 'HealthAlerts',
        component: () => import('@/views/HealthAlerts.vue'),
        meta: { showInMenu: false }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()

  if (to.meta.requiresAuth && !authStore.isAuthenticated) {
    next('/login')
  } else if ((to.name === 'Login' || to.name === 'Register') && authStore.isAuthenticated) {
    next('/')
  } else {
    next()
  }
})

export default router
```

### 5.3 菜单配置

| 菜单项 | 路由 | 图标 | 说明 |
|--------|------|------|------|
| 仪表板 | `/` | HomeFilled | 系统概览、统计 |
| 患者管理 | `/patient-management` | User | 患者信息 CRUD |
| 慢病管理 | `/chronic-management` | FirstAidKit | 慢病随访管理 |
| 健康体检 | `/health-exam` | DocumentChecked | 体检记录管理 |
| 健康记录 | `/health-records` | Files | 健康数据记录 |
| AI 分析 | `/ai-analysis` | MagicStick | AI 风险评估 |
| 权限管理 | `/rbac-management` | UserFilled | RBAC 权限配置 |
| **设置** | `/settings` | Setting | 子菜单入口 |
| ├ 术语管理 | `/settings/terminology` | Collection | 医学术语字典 |
| ├ 标签管理 | `/settings/tag-management` | PriceTag | 患者标签分类 |
| ├ 科室管理 | `/settings/department-management` | OfficeBuilding | 科室字典 |
| ├ 员工管理 | `/settings/staff-management` | Avatar | 员工信息 |
| ├ 诊断字典 | `/settings/diagnosis-dictionary` | Document | ICD 诊断编码 |
| ├ 手术字典 | `/settings/operation-dictionary` | Edit | ICD-9-CM-3 编码 |
| ├ EMPI管理 | `/settings/empi-management` | UserFilled | 患者主索引 |
| ├ 统计分析 | `/settings/statistics` | TrendCharts | 数据统计报表 |
| └ 系统设置 | `/settings/system-settings` | Tools | 系统参数配置 |

---

## 6. 状态管理设计

### 6.1 Store 模块

#### 6.1.1 authStore 认证状态

```typescript
// stores/auth.ts
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login, logout, refreshToken, getUserInfo } from '@/api/auth'

export const useAuthStore = defineStore('auth', () => {
  // State
  const token = ref<string | null>(localStorage.getItem('token'))
  const refreshToken = ref<string | null>(localStorage.getItem('refreshToken'))
  const user = ref<User | null>(null)

  // Getters
  const isAuthenticated = computed(() => !!token.value)
  const userRole = computed(() => user.value?.role || 'guest')

  // Actions
  async function login(credentials: LoginCredentials) {
    const response = await login(credentials)
    token.value = response.accessToken
    refreshToken.value = response.refreshToken
    user.value = response.user
    // 持久化
    localStorage.setItem('token', response.accessToken)
    localStorage.setItem('refreshToken', response.refreshToken)
  }

  async function logout() {
    await logout()
    token.value = null
    refreshToken.value = null
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('refreshToken')
  }

  async function fetchUserInfo() {
    const response = await getUserInfo()
    user.value = response
  }

  return {
    token,
    refreshToken,
    user,
    isAuthenticated,
    userRole,
    login,
    logout,
    fetchUserInfo
  }
})
```

#### 6.1.2 tabsStore 标签页状态

```typescript
// stores/tabs.ts
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export interface Tab {
  path: string
  title: string
  icon?: string
  closable: boolean
}

export const useTabsStore = defineStore('tabs', () => {
  // State
  const tabs = ref<Tab[]>([
    { path: '/', title: 'nav.dashboard', icon: 'HomeFilled', closable: false }
  ])
  const activeTab = ref('/')

  // Actions
  function addTab(tab: Tab) {
    if (!tabs.value.find(t => t.path === tab.path)) {
      tabs.value.push({ ...tab, closable: tab.path !== '/' })
    }
    activeTab.value = tab.path
  }

  function removeTab(path: string) {
    const index = tabs.value.findIndex(t => t.path === path)
    if (index > -1 && tabs.value[index].closable) {
      tabs.value.splice(index, 1)
      if (activeTab.value === path) {
        activeTab.value = tabs.value[Math.min(index, tabs.value.length - 1)].path
      }
    }
  }

  function closeOtherTabs(path: string) {
    tabs.value = tabs.value.filter(t => t.path === '/' || t.path === path)
  }

  function closeRightTabs(path: string) {
    const index = tabs.value.findIndex(t => t.path === path)
    tabs.value = tabs.value.filter((t, i) => t.path === '/' || i <= index)
  }

  return {
    tabs,
    activeTab,
    addTab,
    removeTab,
    closeOtherTabs,
    closeRightTabs
  }
})
```

---

## 7. API层设计

### 7.1 Axios 封装

```typescript
// api/client.ts
import axios, { type AxiosInstance, type AxiosRequestConfig, type AxiosResponse } from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const client: AxiosInstance = axios.create({
  baseURL: '/api',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
client.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

// 响应拦截器
client.interceptors.response.use(
  (response: AxiosResponse) => response.data,
  (error) => {
    const { response } = error
    if (response) {
      switch (response.status) {
        case 401:
          localStorage.removeItem('token')
          router.push('/login')
          ElMessage.error('登录已过期，请重新登录')
          break
        case 403:
          ElMessage.error('没有权限访问')
          break
        case 404:
          ElMessage.error('请求的资源不存在')
          break
        case 500:
          ElMessage.error('服务器错误')
          break
        default:
          ElMessage.error(response.data?.message || '请求失败')
      }
    } else {
      ElMessage.error('网络错误，请检查网络连接')
    }
    return Promise.reject(error)
  }
)

export default client
```

### 7.2 API 模块列表

| 模块 | 文件 | 功能 |
|------|------|------|
| 认证 | `auth.ts` | 登录、注册、登出、刷新令牌 |
| 用户 | `user.ts` | 用户信息、个人资料 |
| 健康 | `health.ts` | 健康记录 CRUD |
| 健康数据 | `healthData.ts` | 健康数据管理 |
| 健康预警 | `healthAlert.ts` | 预警规则、预警记录 |
| 问卷 | `questionnaires.ts` | 问卷模板、答案提交 |
| 医疗管理 | `management.ts` | 患者管理、慢病管理、随访 |
| EMPI | `empi.ts` | 患者主索引管理 |
| 术语 | `terminology.ts` | 医学术语字典 |
| 诊断 | `diagnosis.ts` | ICD-10 诊断编码 |
| 手术 | `operation.ts` | ICD-9-CM-3 手术编码 |
| 标签 | `tag.ts` | 患者标签管理 |
| 科室 | `department.ts` | 科室字典 |
| 员工 | `staff.ts` | 员工信息管理 |
| RBAC | `rbac.ts` | 角色权限管理 |
| 统计 | `statistics.ts` | 统计分析数据 |

---

## 8. 开发规范

### 8.1 命名规范

| 类型 | 规范 | 示例 |
|------|------|------|
| 组件文件 | PascalCase | `PatientManagement.vue` |
| 组件名 | PascalCase | `<PatientManagement />` |
| 页面路由 | kebab-case | `/patient-management` |
| 变量/函数 | camelCase | `patientList`, `fetchPatients` |
| 常量 | UPPER_SNAKE_CASE | `API_BASE_URL` |
| 类型/接口 | PascalCase | `interface PatientInfo` |
| CSS 类 | kebab-case | `.patient-card` |

### 8.2 组件规范

```vue
<template>
  <!-- 模板内容 -->
</template>

<script setup lang="ts">
// 1. 导入
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'

// 2. Props & Emits
const props = defineProps<{
  title: string
}>()

const emit = defineEmits<{
  (e: 'update', value: string): void
}>()

// 3. 响应式状态
const loading = ref(false)

// 4. 计算属性
const displayTitle = computed(() => props.title.toUpperCase())

// 5. 方法
function handleClick() {
  emit('update', 'value')
}

// 6. 生命周期
onMounted(() => {
  // 初始化
})
</script>

<style scoped>
/* 样式 */
</style>
```

### 8.3 Git 提交规范

```
feat: 新功能
fix: 修复 bug
docs: 文档更新
style: 代码格式调整
refactor: 重构
perf: 性能优化
test: 测试相关
chore: 构建/工具相关

示例：
feat(patient): 新增患者批量导入功能
fix(auth): 修复登录状态丢失问题
docs(api): 更新 API 文档
```

---

## 9. 待开发任务

### 9.1 已完成 ✅

- [x] 项目初始化
- [x] 路由配置
- [x] 认证状态管理
- [x] 标签页状态管理
- [x] API 层封装
- [x] 国际化支持
- [x] 通用组件库
- [x] 业务组件库
- [x] 登录/注册页面
- [x] 仪表板页面
- [x] 患者管理页面
- [x] AI 分析页面
- [x] 问卷管理页面
- [x] 术语字典管理
- [x] 标签管理
- [x] 科室管理
- [x] 员工管理
- [x] 诊断字典
- [x] 手术字典
- [x] EMPI 管理
- [x] 权限管理
- [x] 系统设置

### 9.2 待开发 🚧

- [ ] 慢病管理完善
- [ ] 健康体检功能完善
- [ ] 健康预警完善
- [ ] 统计分析图表
- [ ] 移动端适配优化
- [ ] 性能优化
- [ ] 单元测试
- [ ] E2E 测试

---

## 附录

### A. 参考资源

- [Vue 3 文档](https://vuejs.org/)
- [Vite 文档](https://vitejs.dev/)
- [Element Plus 文档](https://element-plus.org/)
- [Pinia 文档](https://pinia.vuejs.org/)
- [TypeScript 文档](https://www.typescriptlang.org/)
- [Vue Router 文档](https://router.vuejs.org/)

### B. 相关文档

- [架构设计文档](./architecture-and-plan.md)
- [产品需求文档](./PRD.md)
- [前端设计规范](../health-web-admin/DESIGN.md)
- [开发计划](./development-plan.md)

---

*文档由前端开发智能体生成，等待收到开发指令后再生成具体代码。*
