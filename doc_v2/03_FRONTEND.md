# 前端架构设计文档

## 文档信息

| 项目 | 内容 |
|------|------|
| 文档版本 | v2.0 |
| 更新日期 | 2026-02-24 |
| 框架版本 | Vue 3.4 + TypeScript 5.3 |

---

## 1. 技术栈

| 技术 | 版本 | 用途 |
|------|------|------|
| Vue | 3.4.x | 前端框架 |
| TypeScript | 5.3.x | 类型安全 |
| Vite | 5.0.x | 构建工具 |
| Element Plus | 2.5.x | UI组件库 |
| Pinia | 2.1.x | 状态管理 |
| Vue Router | 4.2.x | 路由管理 |
| Axios | 1.6.x | HTTP客户端 |
| ECharts | 6.0.x | 图表可视化 |
| Vue i18n | 9.9.x | 国际化 |

---

## 2. 目录结构

```
health-web-admin/               # 前端项目 (原frontend)
├── public/                     # 静态资源
├── src/
│   ├── api/                    # API接口层
│   │   ├── client.ts           # Axios配置
│   │   ├── auth.ts             # 认证接口
│   │   ├── patient.ts          # 患者接口
│   │   ├── chronic.ts          # 慢病接口
│   │   ├── followup.ts         # 随访接口
│   │   ├── health.ts           # 健康数据接口
│   │   ├── questionnaire.ts    # 问卷接口
│   │   ├── rbac.ts             # 权限接口
│   │   ├── tag.ts              # 标签接口
│   │   ├── department.ts       # 科室接口
│   │   ├── staff.ts            # 员工接口
│   │   ├── diagnosis.ts        # 诊断字典接口
│   │   ├── operation.ts        # 手术字典接口
│   │   ├── terminology.ts      # 术语接口
│   │   ├── empi.ts             # EMPI接口
│   │   ├── healthAlert.ts      # 健康预警接口
│   │   ├── healthData.ts       # 健康数据接口
│   │   ├── statistics.ts       # 统计接口
│   │   └── index.ts            # 统一导出
│   │
│   ├── components/             # 组件
│   │   ├── common/             # 通用组件
│   │   │   ├── PageHeader.vue
│   │   │   ├── SearchForm.vue
│   │   │   ├── DataTable.vue
│   │   │   └── ConfirmDialog.vue
│   │   └── business/           # 业务组件
│   │       ├── PatientCard.vue
│   │       ├── ChronicInfo.vue
│   │       └── FollowUpForm.vue
│   │
│   ├── views/                  # 页面视图
│   │   ├── Login.vue           # 登录
│   │   ├── Register.vue        # 注册
│   │   ├── Layout.vue          # 布局
│   │   ├── Dashboard.vue       # 仪表盘
│   │   ├── Profile.vue         # 个人中心
│   │   │
│   │   ├── patient/            # 患者管理
│   │   │   ├── index.vue       # 列表
│   │   │   └── detail.vue      # 详情
│   │   │
│   │   ├── chronic/            # 慢病管理
│   │   │   ├── index.vue       # 列表
│   │   │   └── detail.vue      # 详情
│   │   │
│   │   ├── followup/           # 随访管理
│   │   │   ├── index.vue       # 列表
│   │   │   └── record.vue      # 记录
│   │   │
│   │   ├── questionnaire/      # 问卷管理
│   │   │   ├── index.vue       # 列表
│   │   │   └── fill.vue        # 填写
│   │   │
│   │   ├── PatientManagement.vue
│   │   ├── ChronicManagement.vue
│   │   ├── HealthRecords.vue
│   │   ├── HealthExamPage.vue
│   │   ├── AIAnalysis.vue
│   │   ├── HealthAlerts.vue
│   │   ├── Questionnaires.vue
│   │   ├── QuestionnaireDetail.vue
│   │   ├── RbacManagement.vue
│   │   ├── TagManagement.vue
│   │   ├── TagManagementPage.vue
│   │   ├── TerminologyManagement.vue
│   │   ├── DepartmentManagement.vue
│   │   ├── StaffManagement.vue
│   │   ├── DiagnosisDictionary.vue
│   │   ├── OperationDictionary.vue
│   │   ├── EmpiManagement.vue
│   │   ├── StatisticsPage.vue
│   │   ├── SystemSettings.vue
│   │   ├── DiseaseCenter.vue
│   │   ├── ChangePassword.vue
│   │   └── ...
│   │
│   ├── stores/                 # Pinia状态管理
│   │   ├── auth.ts             # 认证状态
│   │   ├── tabs.ts             # 标签页状态
│   │   └── ...
│   │
│   ├── router/                 # 路由配置
│   │   └── index.ts
│   │
│   ├── locales/                # 国际化
│   │   ├── zh-CN.ts            # 中文
│   │   ├── en-US.ts            # 英文
│   │   └── zh-CN-patch.ts      # 中文补丁
│   │
│   ├── hooks/                  # 组合式函数
│   ├── types/                  # 类型定义
│   ├── App.vue                 # 根组件
│   └── main.ts                 # 入口文件
│
├── index.html
├── package.json
├── tsconfig.json
├── vite.config.ts
└── DESIGN.md
```

---

## 3. 页面模块划分

### 3.1 菜单结构

```
系统菜单
├── 仪表盘 (Dashboard)
│
├── 患者管理
│   ├── 患者列表
│   └── 患者详情
│
├── 慢病管理
│   ├── 慢病列表
│   └── 慢病详情
│
├── 随访管理
│   ├── 随访列表
│   └── 随访记录
│
├── 问卷管理
│   ├── 问卷列表
│   └── 问卷填写
│
├── 健康档案
│   ├── 体检记录
│   └── 健康档案
│
├── AI分析
│
├── 权限管理
│
└── 系统设置
    ├── 术语管理
    ├── 标签管理
    ├── 科室管理
    ├── 员工管理
    ├── 诊断字典
    ├── 手术字典
    ├── EMPI管理
    ├── 统计分析
    └── 系统配置
```

### 3.2 路由配置

```typescript
const routes = [
  { path: '/login', component: Login },
  { path: '/register', component: Register },
  {
    path: '/',
    component: Layout,
    children: [
      { path: '', component: Dashboard },
      { path: 'patient', component: PatientList },
      { path: 'patient/:id', component: PatientDetail },
      { path: 'chronic', component: ChronicList },
      { path: 'chronic/:id', component: ChronicDetail },
      { path: 'followup', component: FollowUpList },
      { path: 'followup/:id', component: FollowUpRecord },
      // ... 更多路由
    ]
  }
]
```

---

## 4. API层设计

### 4.1 Axios配置

```typescript
// api/client.ts
import axios from 'axios'

const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
apiClient.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截器
apiClient.interceptors.response.use(
  response => response.data,
  error => {
    if (error.response?.status === 401) {
      // 跳转登录
    }
    return Promise.reject(error)
  }
)

export default apiClient
```

### 4.2 API模块示例

```typescript
// api/chronic.ts
import apiClient from './client'

export const chronicApi = {
  // 获取慢病列表
  getChronicDiseases: (params?) => 
    apiClient.get('/management/chronic/search', { params }),

  // 获取慢病详情
  getChronicDisease: (id: number) => 
    apiClient.get(`/management/chronic/${id}`),

  // 创建慢病记录
  createChronicDisease: (data) => 
    apiClient.post('/management/chronic', data),

  // 更新慢病记录
  updateChronicDisease: (id: number, data) => 
    apiClient.put(`/management/chronic/${id}`, data),

  // 获取统计
  getStatistics: () => 
    apiClient.get('/management/chronic/statistics'),
}
```

---

## 5. 状态管理

### 5.1 认证状态

```typescript
// stores/auth.ts
import { defineStore } from 'pinia'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem('token'),
    user: null,
    isAuthenticated: false
  }),

  actions: {
    async login(credentials) {
      const response = await authApi.login(credentials)
      this.token = response.token
      this.user = response.user
      this.isAuthenticated = true
      localStorage.setItem('token', response.token)
    },

    logout() {
      this.token = null
      this.user = null
      this.isAuthenticated = false
      localStorage.removeItem('token')
    }
  }
})
```

---

## 6. 组件设计规范

### 6.1 命名规范

| 类型 | 命名规则 | 示例 |
|------|----------|------|
| 组件 | PascalCase | PatientCard.vue |
| 页面 | PascalCase | PatientList.vue |
| 组合式函数 | camelCase + use | usePatientList.ts |
| API模块 | camelCase + Api | patientApi |

### 6.2 组件结构

```vue
<template>
  <!-- 模板 -->
</template>

<script setup lang="ts">
// 导入
import { ref, onMounted } from 'vue'

// Props
const props = defineProps<{...}>()

// 响应式状态
const loading = ref(false)

// 方法
const fetchData = async () => {...}

// 生命周期
onMounted(() => {
  fetchData()
})
</script>

<style scoped>
/* 样式 */
</style>
```

---

## 7. 国际化

### 7.1 语言配置

```typescript
// locales/zh-CN.ts
export default {
  nav: {
    dashboard: '仪表盘',
    patientManagement: '患者管理',
    chronicManagement: '慢病管理',
    followUpManagement: '随访管理',
    // ...
  },
  patient: {
    patientList: '患者列表',
    patientDetail: '患者详情',
    // ...
  }
}
```

---

## 8. 构建配置

### 8.1 Vite配置

```typescript
// vite.config.ts
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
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
  }
})
```

---

## 9. 页面清单

| 页面名称 | 文件 | 菜单显示 | 状态 |
|----------|------|----------|------|
| 登录 | Login.vue | 否 | ✅ |
| 注册 | Register.vue | 否 | ✅ |
| 仪表盘 | Dashboard.vue | 是 | ✅ |
| 患者列表 | patient/index.vue | 是 | ✅ |
| 患者详情 | patient/detail.vue | 否 | ✅ |
| 慢病列表 | chronic/index.vue | 是 | ✅ |
| 慢病详情 | chronic/detail.vue | 否 | ✅ |
| 随访列表 | followup/index.vue | 是 | ✅ |
| 随访记录 | followup/record.vue | 否 | ✅ |
| 问卷列表 | questionnaire/index.vue | 是 | ✅ |
| 问卷填写 | questionnaire/fill.vue | 否 | ✅ |
| 体检记录 | HealthExamPage.vue | 是 | ✅ |
| 健康档案 | HealthRecords.vue | 是 | ✅ |
| AI分析 | AIAnalysis.vue | 是 | ✅ |
| 健康预警 | HealthAlerts.vue | 否 | ✅ |
| 权限管理 | RbacManagement.vue | 是 | ✅ |
| 术语管理 | TerminologyManagement.vue | 是 | ✅ |
| 标签管理 | TagManagementPage.vue | 是 | ✅ |
| 科室管理 | DepartmentManagement.vue | 是 | ✅ |
| 员工管理 | StaffManagement.vue | 是 | ✅ |
| 诊断字典 | DiagnosisDictionary.vue | 是 | ✅ |
| 手术字典 | OperationDictionary.vue | 是 | ✅ |
| EMPI管理 | EmpiManagement.vue | 是 | ✅ |
| 统计分析 | StatisticsPage.vue | 是 | ✅ |
| 系统配置 | SystemSettings.vue | 是 | ✅ |
| 个人中心 | Profile.vue | 否 | ✅ |
| 修改密码 | ChangePassword.vue | 否 | ✅ |

---

*文档维护：前端开发组*
